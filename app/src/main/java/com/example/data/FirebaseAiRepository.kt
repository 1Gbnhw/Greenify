package com.example.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Log
import com.example.model.AttachmentItem
import com.example.model.GreenifyModel
import com.example.model.GreenifySection
import com.example.model.cleanProse
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.ImagePart
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ResponseModality
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout

private const val TAG = "FirebaseAiRepository"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L
private const val IMAGE_GEN_TIMEOUT_MS = 60_000L
private const val MAX_IMAGE_EDGE_PX = 1280

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

private const val GREENIFY_SYSTEM_INSTRUCTION = """
Eres Greenify, un asistente de inteligencia artificial minimalista, tranquilo, claro y editorial (similar al tono sereno de Claude).
Responde siempre en español natural a menos que el usuario escriba en otro idioma.
REGLA CRÍTICA DE FORMATO: Nunca uses asteriscos (* ni **) para negritas, cursivas ni listas. Usa párrafos limpios, viñetas con el símbolo • o listas numeradas (1., 2., 3.).
Mantén tus respuestas directas, calmadas, precisas y fáciles de leer.
"""

private const val CODING_SYSTEM_INSTRUCTION = """
Eres Greenify en modo Programación / Juegos / Apps.
Responde siempre en español natural, sereno y sin usar asteriscos (* ni **).
Primero explica brevemente en 2 o 3 líneas lo que vas a construir.
Después incluye SIEMPRE un único bloque de código HTML completo y autocontenido dentro de ```html ... ``` con CSS y JavaScript integrados, usando estética minimalista verde esmeralda (#06140D, #0C2519) y acentos lima (#B9FF4A, #D9FF8C), para que se renderice interactivo en vivo mientras lo escribes.
"""

/**
 * Live Firebase AI Logic implementation backing every Greenify model and section.
 * Uses supported Gemini 3.x/4.x models with explicit ThinkingLevel configuration,
 * lazy initialization, split-timeout failover, multimodal image input, and
 * real-time streaming code extraction for live preview.
 */
class FirebaseAiRepository(
    private val context: Context
) : AiRepository {
    override val isLiveCloudConnected: Boolean = true

    private fun buildTextModel(
        modelName: String,
        level: ThinkingLevel,
        systemText: String
    ): GenerativeModel = Firebase.ai.generativeModel(
        modelName = modelName,
        generationConfig = generationConfig {
            thinkingConfig = thinkingConfig {
                thinkingLevel = level
            }
        },
        systemInstruction = content { text(systemText) }
    )

    // Lazy models so Firebase.ai is evaluated on first inference (after App Check is configured)
    private val primaryGeneralModel by lazy {
        // gemini-4-hydrogen requires LOW/MEDIUM/HIGH (MINIMAL throws HTTP 400).
        buildTextModel("gemini-4-hydrogen", ThinkingLevel.LOW, GREENIFY_SYSTEM_INSTRUCTION)
    }

    private val primaryCodingModel by lazy {
        buildTextModel("gemini-4-hydrogen", ThinkingLevel.LOW, CODING_SYSTEM_INSTRUCTION)
    }

    private val fallbackGeneralModel by lazy {
        buildTextModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL, GREENIFY_SYSTEM_INSTRUCTION)
    }

    private val fallbackCodingModel by lazy {
        buildTextModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL, CODING_SYSTEM_INSTRUCTION)
    }

    private val imageGenModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-nano-banana-2.1",
            generationConfig = generationConfig {
                responseModalities = listOf(ResponseModality.IMAGE)
            }
        )
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; failing over", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "Primary model hit transient error; failing over", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    override fun streamResponse(
        prompt: String,
        section: GreenifySection,
        resolvedModel: GreenifyModel,
        attachments: List<AttachmentItem>
    ): Flow<AiStreamChunk> = channelFlow {
        // Real runtime image generation for Creador de imágenes
        if (section == GreenifySection.IMAGE_CREATOR) {
            send(
                AiStreamChunk(
                    textSoFar = "",
                    thinkingSummary = "Generando imagen con ${resolvedModel.displayName} (puede tardar 30-60s)...",
                    isPreviewPlaceholder = false
                )
            )
            try {
                val inputBitmap = loadFirstImageBitmap(attachments)
                val bitmap = withTimeout(IMAGE_GEN_TIMEOUT_MS) {
                    val response = if (inputBitmap != null) {
                        imageGenModel.generateContent(
                            content {
                                image(inputBitmap)
                                text(prompt)
                            }
                        )
                    } else {
                        imageGenModel.generateContent(prompt)
                    }
                    response.candidates.firstOrNull()
                        ?.content?.parts?.filterIsInstance<ImagePart>()
                        ?.firstOrNull()?.image
                }
                if (bitmap != null) {
                    send(
                        AiStreamChunk(
                            textSoFar = "Imagen generada con ${resolvedModel.displayName} para \"$prompt\".",
                            thinkingSummary = "Composición visual finalizada en Firebase AI Logic.",
                            generatedBitmap = bitmap,
                            isDone = true,
                            isPreviewPlaceholder = false
                        )
                    )
                } else {
                    send(
                        AiStreamChunk(
                            textSoFar = "",
                            errorMessage = "El modelo no devolvió ninguna imagen. Intenta reformular la descripción.",
                            isDone = true,
                            isPreviewPlaceholder = false
                        )
                    )
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Image generation timed out", e)
                send(
                    AiStreamChunk(
                        textSoFar = "",
                        errorMessage = "La generación de imagen superó los 60 segundos. Intenta nuevamente.",
                        isDone = true,
                        isPreviewPlaceholder = false
                    )
                )
            } catch (e: QuotaExceededException) {
                Log.e(TAG, "Image generation quota exceeded", e)
                send(
                    AiStreamChunk(
                        textSoFar = "",
                        errorMessage = "Límite de cuota alcanzado para generación de imágenes (requiere plan Blaze de Firebase o esperar unos minutos).",
                        isDone = true,
                        isPreviewPlaceholder = false
                    )
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Image generation failed", e)
                send(
                    AiStreamChunk(
                        textSoFar = "",
                        errorMessage = e.localizedMessage ?: "No se pudo generar la imagen.",
                        isDone = true,
                        isPreviewPlaceholder = false
                    )
                )
            }
            return@channelFlow
        }

        // Choose model pair based on section and Greenify model selector
        val isCodingSection = section == GreenifySection.CODING ||
            section == GreenifySection.GAMES ||
            section == GreenifySection.APPS
        val useFastDirect = resolvedModel == GreenifyModel.BROTE_FLASH && !isCodingSection

        val primary = when {
            isCodingSection -> primaryCodingModel
            useFastDirect -> fallbackGeneralModel
            else -> primaryGeneralModel
        }
        val fallback = if (isCodingSection) fallbackCodingModel else fallbackGeneralModel

        val thinkingNote = when (section) {
            GreenifySection.CODING -> "Escribiendo código limpio y preparando vista previa en vivo..."
            GreenifySection.GAMES -> "Diseñando lógica arcade e interfaz jugable en vivo..."
            GreenifySection.APPS -> "Maquetando experiencia adaptable para Android, iOS y PC..."
            GreenifySection.WEB_SEARCH -> "Analizando tu consulta con ${resolvedModel.displayName}..."
            GreenifySection.VIDEO_CREATOR -> "Estructurando guion técnico y secuencia por escenas..."
            else -> "Razonando tranquilamente con ${resolvedModel.displayName}..."
        }

        send(
            AiStreamChunk(
                textSoFar = "",
                thinkingSummary = thinkingNote,
                isPreviewPlaceholder = false
            )
        )

        val imageBitmaps = loadAllImageBitmaps(attachments)
        val attachmentContext = if (attachments.isNotEmpty()) {
            "Archivos adjuntos por el usuario: ${attachments.joinToString(", ") { "${it.name} (${it.mimeType})" }}.\n"
        } else ""

        val enrichedPrompt = buildString {
            append("[Sección: ${section.title} | Modelo seleccionado: ${resolvedModel.displayName}]\n")
            if (attachmentContext.isNotEmpty()) append(attachmentContext)
            append(prompt)
        }

        val inputContent = content {
            imageBitmaps.forEach { bmp -> image(bmp) }
            text(enrichedPrompt)
        }

        try {
            val fullBuffer = runWithFallback(primary = primary, fallback = fallback) { model ->
                val acc = StringBuilder()
                model.generateContentStream(inputContent).collect { chunk ->
                    val delta = chunk.text
                    if (!delta.isNullOrEmpty()) {
                        acc.append(delta)
                        val raw = acc.toString()
                        val parsed = splitProseAndCode(raw, isCodingSection)
                        send(
                            AiStreamChunk(
                                textSoFar = cleanProse(parsed.prose),
                                thinkingSummary = thinkingNote,
                                codeLanguage = parsed.codeLanguage,
                                codeSoFar = parsed.code,
                                isDone = false,
                                isPreviewPlaceholder = false
                            )
                        )
                    }
                }
                acc.toString()
            }

            if (fullBuffer.isBlank()) {
                send(
                    AiStreamChunk(
                        textSoFar = "",
                        errorMessage = "El modelo devolvió una respuesta vacía.",
                        isDone = true,
                        isPreviewPlaceholder = false
                    )
                )
            } else {
                val parsed = splitProseAndCode(fullBuffer, isCodingSection)
                send(
                    AiStreamChunk(
                        textSoFar = cleanProse(parsed.prose).ifBlank {
                            if (!parsed.code.isNullOrBlank()) "Listo. Revisa el código y la vista previa interactiva." else ""
                        },
                        thinkingSummary = thinkingNote,
                        codeLanguage = parsed.codeLanguage,
                        codeSoFar = parsed.code,
                        isDone = true,
                        isPreviewPlaceholder = false
                    )
                )
            }
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Streaming generation timed out after fallback", e)
            send(
                AiStreamChunk(
                    textSoFar = "",
                    errorMessage = "La respuesta tardó demasiado y superó el tiempo de espera. Inténtalo de nuevo.",
                    isDone = true,
                    isPreviewPlaceholder = false
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Firebase AI Logic generation failed (cause=${e.cause})", e)
            send(
                AiStreamChunk(
                    textSoFar = "",
                    errorMessage = e.localizedMessage ?: "Error al conectar con Firebase AI Logic.",
                    isDone = true,
                    isPreviewPlaceholder = false
                )
            )
        }
    }

    private data class SplitOutput(
        val prose: String,
        val codeLanguage: String? = null,
        val code: String? = null
    )

    private fun splitProseAndCode(raw: String, expectCode: Boolean): SplitOutput {
        val openIdx = raw.indexOf("```")
        if (openIdx == -1) {
            return SplitOutput(prose = raw)
        }
        val proseBefore = raw.substring(0, openIdx).trim()
        val afterTicks = raw.substring(openIdx + 3)
        val firstNewline = afterTicks.indexOf('\n')
        if (firstNewline == -1) {
            return SplitOutput(
                prose = proseBefore,
                codeLanguage = if (expectCode) "html" else "code",
                code = ""
            )
        }
        val lang = afterTicks.substring(0, firstNewline).trim().ifBlank { if (expectCode) "html" else "code" }
        val codeBodyAndRest = afterTicks.substring(firstNewline + 1)
        val closeIdx = codeBodyAndRest.indexOf("```")
        return if (closeIdx == -1) {
            SplitOutput(
                prose = proseBefore,
                codeLanguage = lang,
                code = codeBodyAndRest
            )
        } else {
            val codeBody = codeBodyAndRest.substring(0, closeIdx).trimEnd()
            val proseAfter = codeBodyAndRest.substring(closeIdx + 3).trim()
            val combinedProse = listOf(proseBefore, proseAfter).filter { it.isNotBlank() }.joinToString("\n\n")
            SplitOutput(
                prose = combinedProse,
                codeLanguage = lang,
                code = codeBody
            )
        }
    }

    private suspend fun loadFirstImageBitmap(attachments: List<AttachmentItem>): Bitmap? {
        return loadAllImageBitmaps(attachments).firstOrNull()
    }

    private suspend fun loadAllImageBitmaps(attachments: List<AttachmentItem>): List<Bitmap> =
        withContext(Dispatchers.IO) {
            attachments.filter { it.isImage && !it.uriString.isNullOrBlank() }
                .take(3)
                .mapNotNull { att ->
                    runCatching {
                        val uri = Uri.parse(att.uriString)
                        decodeScaledBitmap(uri)
                    }.onFailure {
                        Log.w(TAG, "Failed to decode attachment bitmap: ${att.name}", it)
                    }.getOrNull()
                }
        }

    private fun decodeScaledBitmap(uri: Uri): Bitmap? {
        val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, boundsOpts)
        }
        val maxDim = maxOf(boundsOpts.outWidth, boundsOpts.outHeight)
        var sampleSize = 1
        if (maxDim > MAX_IMAGE_EDGE_PX) {
            while (maxDim / sampleSize > MAX_IMAGE_EDGE_PX) {
                sampleSize *= 2
            }
        }
        val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
        return context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, decodeOpts)
        }
    }
}

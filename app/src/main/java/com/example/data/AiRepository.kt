package com.example.data

import com.example.model.AttachmentItem
import com.example.model.GreenifyModel
import com.example.model.GreenifySection
import com.example.model.cleanProse
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

data class AiStreamChunk(
    val textSoFar: String,
    val thinkingSummary: String = "",
    val codeLanguage: String? = null,
    val codeSoFar: String? = null,
    val sources: List<String> = emptyList(),
    val generatedBitmap: android.graphics.Bitmap? = null,
    val errorMessage: String? = null,
    val isDone: Boolean = false,
    val isPreviewPlaceholder: Boolean = false
)

interface AiRepository {
    val isLiveCloudConnected: Boolean
    fun streamResponse(
        prompt: String,
        section: GreenifySection,
        resolvedModel: GreenifyModel,
        attachments: List<AttachmentItem>
    ): Flow<AiStreamChunk>
}

/**
 * Sample-response implementation used while Firebase AI Logic is not yet connected.
 * Every response is clearly flagged with isPreviewPlaceholder = true so the UI
 * displays a calm notice that live cloud responses require enabling Firebase.
 */
class PlaceholderAiRepository : AiRepository {
    override val isLiveCloudConnected: Boolean = false

    override fun streamResponse(
        prompt: String,
        section: GreenifySection,
        resolvedModel: GreenifyModel,
        attachments: List<AttachmentItem>
    ): Flow<AiStreamChunk> = flow {
        val thinkingNote = when (section) {
            GreenifySection.CODING -> "Estructurando componentes limpios, estilos en verde/lima y lógica interactiva en vivo..."
            GreenifySection.GAMES -> "Calculando bucle arcade, controles táctiles y renderizado en canvas a 60 fps..."
            GreenifySection.APPS -> "Diseñando vista adaptable para Android, iOS y PC con espaciado minimalista..."
            GreenifySection.WEB_SEARCH -> "Organizando fuentes relevantes y sintetizando la respuesta sin ruido visual..."
            GreenifySection.IMAGE_CREATOR -> "Definiendo iluminación, paleta esmeralda y encuadre equilibrado..."
            GreenifySection.VIDEO_CREATOR -> "Planificando planos, ritmo visual y transiciones suaves por escena..."
            else -> "Analizando tu solicitud con ${resolvedModel.displayName} en tono sereno y directo..."
        }

        // Brief calm thinking phase so the Claude-style elapsed timer shines
        emit(
            AiStreamChunk(
                textSoFar = "",
                thinkingSummary = thinkingNote,
                isPreviewPlaceholder = true
            )
        )
        delay(650)

        val generated = buildSampleOutput(prompt, section, resolvedModel, attachments)
        val cleanText = cleanProse(generated.prose)
        val words = cleanText.split(" ")
        val textBuilder = StringBuilder()

        // Stream prose gently first
        for (i in words.indices) {
            if (i > 0) textBuilder.append(' ')
            textBuilder.append(words[i])
            if (i % 3 == 0 || i == words.lastIndex) {
                emit(
                    AiStreamChunk(
                        textSoFar = textBuilder.toString(),
                        thinkingSummary = thinkingNote,
                        codeLanguage = generated.codeLanguage,
                        codeSoFar = if (generated.code != null) "" else null,
                        sources = generated.sources,
                        isPreviewPlaceholder = true
                    )
                )
                delay(42)
            }
        }

        // Stream live code progressively so the Live Preview renders AS IT IS WRITTEN
        val fullCode = generated.code
        if (fullCode != null) {
            var cursor = 0
            val step = (fullCode.length / 38).coerceIn(22, 75)
            while (cursor < fullCode.length) {
                cursor = (cursor + step).coerceAtMost(fullCode.length)
                emit(
                    AiStreamChunk(
                        textSoFar = cleanText,
                        thinkingSummary = thinkingNote,
                        codeLanguage = generated.codeLanguage,
                        codeSoFar = fullCode.substring(0, cursor),
                        sources = generated.sources,
                        isDone = cursor == fullCode.length,
                        isPreviewPlaceholder = true
                    )
                )
                delay(85)
            }
        } else {
            emit(
                AiStreamChunk(
                    textSoFar = cleanText,
                    thinkingSummary = thinkingNote,
                    sources = generated.sources,
                    isDone = true,
                    isPreviewPlaceholder = true
                )
            )
        }
    }

    private data class SamplePayload(
        val prose: String,
        val codeLanguage: String? = null,
        val code: String? = null,
        val sources: List<String> = emptyList()
    )

    private fun buildSampleOutput(
        prompt: String,
        section: GreenifySection,
        model: GreenifyModel,
        attachments: List<AttachmentItem>
    ): SamplePayload {
        val attachmentLine = if (attachments.isNotEmpty()) {
            "Adjuntos detectados: ${attachments.joinToString(", ") { it.name }}.\n\n"
        } else ""

        return when (section) {
            GreenifySection.CODING -> SamplePayload(
                prose = "${attachmentLine}Respuesta de vista previa generada con ${model.displayName}.\n\n" +
                    "He preparado una interfaz minimalista en verde y lima para tu solicitud: \"$prompt\". " +
                    "Observa el panel de vista previa en vivo mientras el código se va escribiendo línea por línea.\n\n" +
                    "• Diseño limpio con contraste calmado y tipografía monoespaciada.\n" +
                    "• Interacción directa lista para probar en PC, Android e iOS.\n" +
                    "• Sin asteriscos ni bloques recargados.",
                codeLanguage = "html",
                code = buildLiveCodingDemoHtml(prompt)
            )

            GreenifySection.GAMES -> SamplePayload(
                prose = "${attachmentLine}Respuesta de vista previa generada con ${model.displayName}.\n\n" +
                    "Construí un prototipo arcade interactivo inspirado en \"$prompt\". " +
                    "Toca el panel de vista previa en vivo para atrapar pulsos lima y sumar puntos mientras termina de escribirse.",
                codeLanguage = "html",
                code = buildLiveGameDemoHtml(prompt)
            )

            GreenifySection.APPS -> SamplePayload(
                prose = "${attachmentLine}Respuesta de vista previa generada con ${model.displayName}.\n\n" +
                    "Aquí tienes un prototipo adaptable para Android, iOS y PC basado en \"$prompt\". " +
                    "Incluye navegación minimalista, tarjetas suaves y estado interactivo en tiempo real.",
                codeLanguage = "html",
                code = buildLiveAppDemoHtml(prompt)
            )

            GreenifySection.WEB_SEARCH -> SamplePayload(
                prose = "${attachmentLine}Síntesis de muestra (${model.displayName}). Para consultas reales en internet, activa Firebase AI Logic.\n\n" +
                    "Sobre \"$prompt\":\n" +
                    "• La tendencia actual prioriza interfaces serenas con animaciones físicas discretas y alto contraste en modo oscuro.\n" +
                    "• En desarrollo multiplataforma, compartir lógica y tokens de diseño permite mantener coherencia entre Android, iOS y PC.\n" +
                    "• Combinar modelos rápidos con uno de razonamiento profundo reduce los tiempos de espera.",
                sources = listOf(
                    "developer.android.com/compose",
                    "m3.material.io/styles",
                    "jetbrains.com/compose-multiplatform"
                )
            )

            GreenifySection.IMAGE_CREATOR -> SamplePayload(
                prose = "${attachmentLine}Propuesta visual de muestra (${model.displayName}). La generación real de imágenes requiere conectar Firebase AI Logic.\n\n" +
                    "Dirección artística sugerida para \"$prompt\":\n" +
                    "• Paleta: verde bosque profundo (#06140D), esmeralda suave (#123323) y luz de acento lima (#B9FF4A).\n" +
                    "• Iluminación: contraluz difuso con bordes nítidos y atmósfera calmada.\n" +
                    "• Composición: sujeto centrado con aire lateral para funcionar bien en formato móvil y escritorio."
            )

            GreenifySection.VIDEO_CREATOR -> SamplePayload(
                prose = "${attachmentLine}Storyboard de muestra (${model.displayName}).\n\n" +
                    "Secuencia recomendada para \"$prompt\":\n" +
                    "1. Plano inicial (0s - 3s): entrada suave desde negro esmeralda con desenfoque de movimiento que se aclara rápido.\n" +
                    "2. Desarrollo (3s - 7s): recorrido lateral fluido resaltando detalles en color lima.\n" +
                    "3. Cierre (7s - 10s): pausa tranquila sobre el elemento principal con respiración luminosa sutil."
            )

            GreenifySection.CAMERA, GreenifySection.GALLERY -> SamplePayload(
                prose = "${attachmentLine}Vista previa visual (${model.displayName}). Para analizar fotos o videos reales con IA, conecta Firebase AI Logic.\n\n" +
                    "Tu media está lista en el chat para que puedas hacer preguntas sobre composición, texto visible, colores o contexto."
            )

            GreenifySection.FILES -> SamplePayload(
                prose = "${attachmentLine}Vista previa documental (${model.displayName}).\n\n" +
                    "Cuando conectes Firebase AI Logic podrás resumir PDFs, comparar código y transformar notas largas en listas de acción limpias."
            )

            GreenifySection.CHAT -> SamplePayload(
                prose = "${attachmentLine}Hola, soy Greenify operando en modo vista previa con ${model.displayName}.\n\n" +
                    "Recibí tu mensaje: \"$prompt\".\n\n" +
                    "• Todo está diseñado para sentirse tranquilo, nítido y libre de asteriscos innecesarios.\n" +
                    "• Prueba la sección Programación para ver el fondo hacker y la vista previa en vivo mientras escribo el código.\n" +
                    "• Explora Juegos, Apps o el Chat de voz con 5 voces distintas probables."
            )
        }
    }

    private fun buildLiveCodingDemoHtml(prompt: String): String {
        val safeTitle = prompt.take(36).replace("<", "").replace(">", "").replace("\"", "")
            .ifBlank { "Greenify Live Lab" }
        return """
<!DOCTYPE html>
<html lang="es">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width,initial-scale=1">
<style>
  * { box-sizing: border-box; margin: 0; padding: 0; }
  body {
    background: radial-gradient(circle at top left, #103824, #05130C);
    color: #D9FF8C;
    font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', sans-serif;
    min-height: 100vh;
    display: flex;
    align-items: center;
    justify-content: center;
    padding: 16px;
  }
  .card {
    width: 100%;
    max-width: 340px;
    background: rgba(12, 37, 25, 0.85);
    border: 1px solid rgba(185, 255, 74, 0.35);
    border-radius: 22px;
    padding: 22px;
    text-align: center;
    box-shadow: 0 18px 42px rgba(0, 0, 0, 0.45);
  }
  .badge {
    display: inline-block;
    font-size: 10px;
    letter-spacing: 1.5px;
    text-transform: uppercase;
    padding: 4px 10px;
    border-radius: 99px;
    background: rgba(185, 255, 74, 0.14);
    color: #B9FF4A;
    margin-bottom: 12px;
  }
  #clock {
    font-size: 40px;
    font-weight: 700;
    letter-spacing: 1px;
    color: #B9FF4A;
    margin: 8px 0;
  }
  p { font-size: 12px; color: #9CCB6E; margin-bottom: 16px; }
  button {
    background: #B9FF4A;
    color: #06160D;
    border: none;
    border-radius: 14px;
    padding: 11px 20px;
    font-weight: 700;
    font-size: 13px;
    cursor: pointer;
    transition: transform 0.18s ease, box-shadow 0.18s ease;
  }
  button:active { transform: scale(0.95); }
  .pulse { box-shadow: 0 0 24px rgba(185, 255, 74, 0.45); }
</style>
</head>
<body>
  <div class="card">
    <div class="badge">Vista previa en vivo</div>
    <div id="clock">00:00:00</div>
    <p>$safeTitle</p>
    <button id="btn" onclick="boost()">Pulsar energía · <span id="n">0</span></button>
  </div>
  <script>
    let count = 0;
    function tick() {
      const d = new Date();
      document.getElementById('clock').textContent =
        d.toTimeString().slice(0, 8);
    }
    function boost() {
      count++;
      document.getElementById('n').textContent = count;
      const b = document.getElementById('btn');
      b.classList.add('pulse');
      setTimeout(() => b.classList.remove('pulse'), 280);
    }
    tick();
    setInterval(tick, 1000);
  </script>
</body>
</html>
""".trimIndent()
    }

    private fun buildLiveGameDemoHtml(prompt: String): String {
        val safeTitle = prompt.take(28).replace("<", "").replace(">", "").ifBlank { "Pulso Arcade" }
        return """
<!DOCTYPE html>
<html lang="es">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width,initial-scale=1">
<style>
  body {
    margin: 0;
    background: #041510;
    color: #C8FF3E;
    font-family: monospace;
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    height: 100vh;
    overflow: hidden;
  }
  .hud {
    display: flex;
    gap: 18px;
    font-size: 13px;
    margin-bottom: 8px;
    color: #B9FF4A;
  }
  canvas {
    border: 1px solid rgba(200, 255, 62, 0.45);
    border-radius: 16px;
    background: linear-gradient(180deg, #061D15, #0B3021);
    touch-action: manipulation;
  }
  .hint { font-size: 11px; color: #9CCB6E; margin-top: 8px; }
</style>
</head>
<body>
  <div class="hud"><span>$safeTitle</span><span>PUNTOS: <b id="s">0</b></span></div>
  <canvas id="c" width="280" height="190"></canvas>
  <div class="hint">Toca el orbe lima para sumar puntos</div>
  <script>
    const cv = document.getElementById('c');
    const ctx = cv.getContext('2d');
    let score = 0;
    let orb = { x: 140, y: 95, r: 18, vx: 2.1, vy: 1.7 };
    function draw() {
      ctx.clearRect(0, 0, cv.width, cv.height);
      ctx.strokeStyle = 'rgba(25,240,184,0.16)';
      for (let i = 0; i < cv.width; i += 28) {
        ctx.beginPath(); ctx.moveTo(i, 0); ctx.lineTo(i, cv.height); ctx.stroke();
      }
      orb.x += orb.vx; orb.y += orb.vy;
      if (orb.x < orb.r || orb.x > cv.width - orb.r) orb.vx *= -1;
      if (orb.y < orb.r || orb.y > cv.height - orb.r) orb.vy *= -1;
      ctx.beginPath();
      ctx.arc(orb.x, orb.y, orb.r + 7, 0, Math.PI * 2);
      ctx.fillStyle = 'rgba(185,255,74,0.18)';
      ctx.fill();
      ctx.beginPath();
      ctx.arc(orb.x, orb.y, orb.r, 0, Math.PI * 2);
      ctx.fillStyle = '#B9FF4A';
      ctx.fill();
      requestAnimationFrame(draw);
    }
    cv.addEventListener('pointerdown', (e) => {
      const r = cv.getBoundingClientRect();
      const px = (e.clientX - r.left) * (cv.width / r.width);
      const py = (e.clientY - r.top) * (cv.height / r.height);
      if (Math.hypot(px - orb.x, py - orb.y) <= orb.r + 16) {
        score += 10;
        document.getElementById('s').textContent = score;
        orb.vx = (Math.random() > 0.5 ? 1 : -1) * (2 + Math.min(score/30, 3));
        orb.vy = (Math.random() > 0.5 ? 1 : -1) * (1.8 + Math.min(score/40, 3));
      }
    });
    draw();
  </script>
</body>
</html>
""".trimIndent()
    }

    private fun buildLiveAppDemoHtml(prompt: String): String {
        val safeTitle = prompt.take(30).replace("<", "").replace(">", "").ifBlank { "App Greenify" }
        return """
<!DOCTYPE html>
<html lang="es">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width,initial-scale=1">
<style>
  * { box-sizing: border-box; margin: 0; padding: 0; font-family: sans-serif; }
  body { background: #061A13; color: #D9FF8C; padding: 14px; }
  .shell {
    border: 1px solid #215238;
    border-radius: 18px;
    background: #0C2519;
    padding: 14px;
  }
  .top { display: flex; justify-content: space-between; align-items: center; margin-bottom: 12px; }
  .chips span {
    font-size: 10px;
    padding: 3px 8px;
    border-radius: 99px;
    border: 1px solid rgba(185,255,74,0.3);
    margin-left: 4px;
    color: #B9FF4A;
  }
  .item {
    display: flex; align-items: center; justify-content: space-between;
    background: #123323; border-radius: 12px; padding: 10px 12px; margin-bottom: 8px;
    cursor: pointer; font-size: 13px;
  }
  .done { opacity: 0.55; text-decoration: line-through; }
  .dot { width: 12px; height: 12px; border-radius: 99px; border: 2px solid #B9FF4A; }
  .item.done .dot { background: #B9FF4A; }
</style>
</head>
<body>
  <div class="shell">
    <div class="top">
      <strong>$safeTitle</strong>
      <div class="chips"><span>PC</span><span>Android</span><span>iOS</span></div>
    </div>
    <div class="item" onclick="this.classList.toggle('done')"><span>Enfoque matutino</span><div class="dot"></div></div>
    <div class="item done" onclick="this.classList.toggle('done')"><span>Revisar arquitectura</span><div class="dot"></div></div>
    <div class="item" onclick="this.classList.toggle('done')"><span>Probar vista en vivo</span><div class="dot"></div></div>
  </div>
</body>
</html>
""".trimIndent()
    }
}

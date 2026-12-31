package com.example.model

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.Devices
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.MovieCreation
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.SportsEsports
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Devices
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.MovieCreation
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.ui.graphics.vector.ImageVector
import java.util.UUID

enum class GreenifySection(
    val id: String,
    val title: String,
    val shortTitle: String,
    val subtitle: String,
    val placeholder: String,
    val icon: ImageVector,
    val selectedIcon: ImageVector,
    val quickPrompts: List<String>
) {
    CHAT(
        id = "chat",
        title = "Inicio",
        shortTitle = "Inicio",
        subtitle = "Conversación tranquila, clara y sin asteriscos",
        placeholder = "Pregúntale algo a Greenify...",
        icon = Icons.Outlined.AutoAwesome,
        selectedIcon = Icons.Rounded.AutoAwesome,
        quickPrompts = listOf(
            "Explícame cómo funciona una red neuronal de forma sencilla",
            "Organiza mi semana para aprender Kotlin y diseño UI",
            "Dame 5 ideas de proyectos minimalistas y útiles"
        )
    ),
    CAMERA(
        id = "camera",
        title = "Cámara",
        shortTitle = "Cámara",
        subtitle = "Foto y video para analizar al instante",
        placeholder = "Describe qué quieres revisar en la foto o video...",
        icon = Icons.Outlined.CameraAlt,
        selectedIcon = Icons.Rounded.CameraAlt,
        quickPrompts = listOf(
            "¿Qué objeto aparece en esta captura?",
            "Resume el texto visible en la imagen",
            "Analiza la iluminación y encuadre"
        )
    ),
    GALLERY(
        id = "gallery",
        title = "Galería",
        shortTitle = "Galería",
        subtitle = "Abre tu galería sin permisos amplios",
        placeholder = "Pregunta sobre las fotos o videos elegidos...",
        icon = Icons.Outlined.PhotoLibrary,
        selectedIcon = Icons.Rounded.PhotoLibrary,
        quickPrompts = listOf(
            "Extrae una paleta de colores de esta imagen",
            "Crea una descripción minimalista para compartirla",
            "Sugiere mejoras de composición"
        )
    ),
    FILES(
        id = "files",
        title = "Archivos",
        shortTitle = "Archivos",
        subtitle = "Documentos, notas y código local",
        placeholder = "Pide un resumen o análisis del archivo...",
        icon = Icons.Outlined.FolderOpen,
        selectedIcon = Icons.Rounded.FolderOpen,
        quickPrompts = listOf(
            "Resume los puntos clave de este documento",
            "Convierte estas notas en tareas claras",
            "Detecta errores o mejoras en el texto"
        )
    ),
    IMAGE_CREATOR(
        id = "image_creator",
        title = "Creador de imágenes",
        shortTitle = "Imágenes",
        subtitle = "Conceptos, estilos y composición visual",
        placeholder = "Describe la imagen que quieres imaginar...",
        icon = Icons.Outlined.Image,
        selectedIcon = Icons.Rounded.Image,
        quickPrompts = listOf(
            "Invernadero futurista iluminado con luz lima al anochecer",
            "Logotipo minimalista de una hoja geométrica en verde esmeralda",
            "Escritorio limpio con monitor curvo y plantas naturales"
        )
    ),
    VIDEO_CREATOR(
        id = "video_creator",
        title = "Creador de videos",
        shortTitle = "Videos",
        subtitle = "Guiones, escenas y dirección visual",
        placeholder = "Describe la idea o secuencia del video...",
        icon = Icons.Outlined.MovieCreation,
        selectedIcon = Icons.Rounded.MovieCreation,
        quickPrompts = listOf(
            "Plano cinematográfico recorriendo un bosque digital en lima",
            "Intro de 10 segundos para app tecnológica minimalista",
            "Storyboard de tres escenas con transición fluida"
        )
    ),
    WEB_SEARCH(
        id = "web_search",
        title = "Búsqueda en la web",
        shortTitle = "Web",
        subtitle = "Síntesis clara y fuentes ordenadas",
        placeholder = "Busca cualquier tema en la web...",
        icon = Icons.Outlined.Language,
        selectedIcon = Icons.Rounded.Language,
        quickPrompts = listOf(
            "Últimas novedades de Compose Multiplatform para PC, Android e iOS",
            "Mejores prácticas de accesibilidad en interfaces oscuras",
            "Comparativa entre modelos ligeros y de razonamiento profundo"
        )
    ),
    CODING(
        id = "coding",
        title = "Programación",
        shortTitle = "Código",
        subtitle = "Fondo hacker y vista previa en vivo mientras escribe",
        placeholder = "Escribe el código o interfaz que quieres construir...",
        icon = Icons.Outlined.Code,
        selectedIcon = Icons.Rounded.Code,
        quickPrompts = listOf(
            "Crea un reloj digital minimalista verde y lima en HTML/CSS/JS",
            "Haz una tarjeta de perfil con efecto glassmorphism y contador",
            "Diseña un botón interactivo con ondas y cambio de estado"
        )
    ),
    GAMES(
        id = "games",
        title = "Juegos",
        shortTitle = "Juegos",
        subtitle = "Prototipos arcade con vista previa jugable",
        placeholder = "Describe el juego o mecánica que quieres crear...",
        icon = Icons.Outlined.SportsEsports,
        selectedIcon = Icons.Rounded.SportsEsports,
        quickPrompts = listOf(
            "Crea un mini juego espacial arcade jugable en el navegador",
            "Diseña un mini juego de reflejos con puntuación en lima",
            "Propón la mecánica principal para un roguelike minimalista"
        )
    ),
    APPS(
        id = "apps",
        title = "Apps",
        shortTitle = "Apps",
        subtitle = "Diseño compatible con PC, Android e iOS",
        placeholder = "Describe la app multiplataforma que imaginas...",
        icon = Icons.Outlined.Devices,
        selectedIcon = Icons.Rounded.Devices,
        quickPrompts = listOf(
            "Maqueta una app de hábitos diaria minimalista en verde",
            "Crea un panel de control financiero adaptable a PC y móvil",
            "Diseña una pantalla de reproductor de música en lima"
        )
    )
}

enum class GreenifyModel(
    val id: String,
    val displayName: String,
    val shortBadge: String,
    val description: String,
    val speedLabel: String
) {
    AUTO(
        id = "auto",
        displayName = "Greenify Auto",
        shortBadge = "Auto",
        description = "Elige el mejor modelo según tu tarea o sección",
        speedLabel = "Adaptativo"
    ),
    BROTE_FLASH(
        id = "brote_flash",
        displayName = "Brote Flash",
        shortBadge = "Brote",
        description = "Respuestas veloces, breves y gratuitas al instante",
        speedLabel = "Ultra rápido"
    ),
    SECUOYA_PRO(
        id = "secuoya_pro",
        displayName = "Secuoya Pro",
        shortBadge = "Secuoya",
        description = "Pensamiento sereno y análisis profundo estilo editorial",
        speedLabel = "Profundo"
    ),
    NEXO_CODE(
        id = "nexo_code",
        displayName = "Nexo Code",
        shortBadge = "Nexo",
        description = "Especializado en arquitectura y vista previa de código en vivo",
        speedLabel = "Preciso"
    ),
    VERTICE_PLAY(
        id = "vertice_play",
        displayName = "Vértice Play",
        shortBadge = "Vértice",
        description = "Lógica de videojuegos, físicas, canvases e interacción",
        speedLabel = "Creativo"
    ),
    FLORA_VISION(
        id = "flora_vision",
        displayName = "Flora Vision",
        shortBadge = "Flora",
        description = "Dirección artística, prompts visuales y análisis de fotos",
        speedLabel = "Visual"
    ),
    PULSO_CINEMA(
        id = "pulso_cinema",
        displayName = "Pulso Cinema",
        shortBadge = "Pulso",
        description = "Secuencias de video, guiones técnicos y storyboards",
        speedLabel = "Narrativo"
    ),
    RAIZ_SEARCH(
        id = "raiz_search",
        displayName = "Raíz Search",
        shortBadge = "Raíz",
        description = "Búsqueda estructurada en la web con fuentes claras",
        speedLabel = "Conectado"
    );

    companion object {
        fun resolveAuto(section: GreenifySection, prompt: String): GreenifyModel {
            val lower = prompt.lowercase()
            return when {
                section == GreenifySection.CODING ||
                    listOf("código", "codigo", "html", "css", "kotlin", "python", "script", "web", "función", "api", "bug").any { it in lower } -> NEXO_CODE
                section == GreenifySection.GAMES ||
                    listOf("juego", "game", "arcade", "nivel", "enemigo", "puntuación", "fps", "shader").any { it in lower } -> VERTICE_PLAY
                section == GreenifySection.IMAGE_CREATOR || section == GreenifySection.CAMERA || section == GreenifySection.GALLERY ||
                    listOf("imagen", "foto", "dibuja", "ilustra", "logo", "póster", "poster").any { it in lower } -> FLORA_VISION
                section == GreenifySection.VIDEO_CREATOR ||
                    listOf("video", "vídeo", "película", "escena", "storyboard", "guion", "animación").any { it in lower } -> PULSO_CINEMA
                section == GreenifySection.WEB_SEARCH ||
                    listOf("busca", "buscar", "noticias", "actualidad", "precio", "hoy", "2026", "compara").any { it in lower } -> RAIZ_SEARCH
                section == GreenifySection.APPS ||
                    listOf("app", "aplicación", "android", "ios", "pc", "escritorio", "interfaz").any { it in lower } -> NEXO_CODE
                prompt.length > 120 || listOf("explica", "analiza", "estrategia", "plan", "ensayo", "arquitectura").any { it in lower } -> SECUOYA_PRO
                else -> BROTE_FLASH
            }
        }
    }
}

data class VoiceProfile(
    val id: String,
    val name: String,
    val tone: String,
    val pitch: Float,
    val speechRate: Float,
    val samplePhrase: String
)

val GreenifyVoices = listOf(
    VoiceProfile(
        id = "selva",
        name = "Selva",
        tone = "Calmada y equilibrada",
        pitch = 1.0f,
        speechRate = 0.96f,
        samplePhrase = "Hola, soy Selva. Te acompaño con respuestas claras y sin prisas."
    ),
    VoiceProfile(
        id = "brisa",
        name = "Brisa",
        tone = "Ligera y expresiva",
        pitch = 1.18f,
        speechRate = 1.04f,
        samplePhrase = "Hola, soy Brisa. Lista para explorar ideas rápidas y creativas contigo."
    ),
    VoiceProfile(
        id = "eco",
        name = "Eco",
        tone = "Profunda y serena",
        pitch = 0.80f,
        speechRate = 0.90f,
        samplePhrase = "Soy Eco. Vamos paso a paso, con enfoque y precisión."
    ),
    VoiceProfile(
        id = "musgo",
        name = "Musgo",
        tone = "Cercana y natural",
        pitch = 0.94f,
        speechRate = 1.00f,
        samplePhrase = "Qué tal, soy Musgo. Puedo leer código, notas o resumir lo que necesites."
    ),
    VoiceProfile(
        id = "cima",
        name = "Cima",
        tone = "Ágil y nítida",
        pitch = 1.08f,
        speechRate = 1.14f,
        samplePhrase = "Soy Cima. Respuestas directas y dinámicas cuando vas con prisa."
    )
)

enum class MotionBlurLevel(val label: String, val multiplier: Float, val description: String) {
    OFF("Apagado", 0f, "Sin desenfoque al desplazar"),
    SOFT("Suave", 0.55f, "Difuminación sutil al mover rápido"),
    DYNAMIC("Dinámico", 1.0f, "Poco blur lento y pantalla completa en gestos bruscos")
}

enum class PreviewMode(val label: String) {
    SPLIT("Dividido"),
    CODE("Código"),
    PREVIEW("Vista previa")
}

data class AttachmentItem(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val mimeType: String,
    val sizeLabel: String,
    val uriString: String? = null,
    val isImage: Boolean = false,
    val isVideo: Boolean = false,
    val previewSnippet: String? = null
)

data class ChatMessage(
    val id: String = UUID.randomUUID().toString(),
    val isUser: Boolean,
    val text: String,
    val section: GreenifySection,
    val modelUsed: GreenifyModel,
    val wasAutoRouted: Boolean = false,
    val timestampMs: Long = System.currentTimeMillis(),
    val thinkingDurationSec: Float = 0f,
    val thinkingSummary: String = "",
    val isStreaming: Boolean = false,
    val liveCodeLanguage: String? = null,
    val liveCodeContent: String? = null,
    val attachments: List<AttachmentItem> = emptyList(),
    val sources: List<String> = emptyList(),
    val generatedBitmap: android.graphics.Bitmap? = null,
    val errorMessage: String? = null,
    val isPreviewPlaceholder: Boolean = false
)

data class GreenifySettings(
    val notificationsEnabled: Boolean = false,
    val longResponseThresholdSec: Int = 4,
    val motionBlurLevel: MotionBlurLevel = MotionBlurLevel.DYNAMIC,
    val selectedVoiceId: String = "selva",
    val autoSpeakReplies: Boolean = false,
    val calmTypographyEnabled: Boolean = true,
    val showThinkingTimer: Boolean = true,
    val activePlatformLabel: String = "Android"
)

/**
 * Strips chaotic markdown asterisks so responses read calmly like an editorial assistant.
 */
fun cleanProse(raw: String): String {
    return raw
        .replace(Regex("""\*\*(.*?)\*\*"""), "$1")
        .replace(Regex("""\*(.*?)\*"""), "$1")
        .replace(Regex("""^\s*\*\s+""", RegexOption.MULTILINE), "• ")
        .replace(Regex("""^#{1,4}\s+""", RegexOption.MULTILINE), "")
        .replace("*", "")
        .trim()
}

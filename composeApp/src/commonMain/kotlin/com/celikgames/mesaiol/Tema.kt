package com.celikgames.mesaiol

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

object Renk {
    val Ana = Color(0xFF4F46E5)
    val Mesai = Color(0xFF6D5DF6)
    val Gelir = Color(0xFF12A150)
    val Gider = Color(0xFFE5484D)
    val Izin = Color(0xFF0EA5E9)
    val Rapor = Color(0xFFF59E0B)
    val Eksik = Color(0xFFEF4444)
    val Ek = Color(0xFF10B981)
    val Tatil = Color(0xFFDB2777)

    val anaGecis = Brush.linearGradient(listOf(Color(0xFF6366F1), Color(0xFF4F46E5), Color(0xFF312E81)))
    val mesaiGecis = Brush.linearGradient(listOf(Color(0xFF8B7CFF), Color(0xFF5B4BE0)))
    val yesilGecis = Brush.linearGradient(listOf(Color(0xFF34D399), Color(0xFF059669)))

    fun tur(t: KayitTuru): Color = when (t) {
        KayitTuru.MESAI -> Mesai
        KayitTuru.CALISMA -> Ana
        KayitTuru.IZIN -> Izin
        KayitTuru.RAPOR -> Rapor
        KayitTuru.EKSIK_GUN, KayitTuru.EKSIK_SAAT -> Eksik
        KayitTuru.EK -> Ek
        KayitTuru.KESINTI -> Gider
    }
}

private val acik = lightColorScheme(
    primary = Renk.Ana, onPrimary = Color.White,
    primaryContainer = Color(0xFFE3E4FF), onPrimaryContainer = Color(0xFF1E1B5C),
    secondary = Renk.Mesai, tertiary = Renk.Rapor,
    background = Color(0xFFF4F5FA), onBackground = Color(0xFF161827),
    surface = Color.White, onSurface = Color(0xFF161827),
    surfaceVariant = Color(0xFFECEDF5), onSurfaceVariant = Color(0xFF5D6178),
    outline = Color(0xFFD7D9E6),
)

private val koyu = darkColorScheme(
    primary = Color(0xFF9EA2FF), onPrimary = Color(0xFF14124A),
    primaryContainer = Color(0xFF2E2A7A), onPrimaryContainer = Color(0xFFE3E4FF),
    secondary = Color(0xFFB3A9FF), tertiary = Color(0xFFFFC15E),
    background = Color(0xFF0E0F17), onBackground = Color(0xFFE7E8F2),
    surface = Color(0xFF181A26), onSurface = Color(0xFFE7E8F2),
    surfaceVariant = Color(0xFF242737), onSurfaceVariant = Color(0xFFA9ADC4),
    outline = Color(0xFF33364A),
)

@Composable
fun MesaiTema(tema: String, icerik: @Composable () -> Unit) {
    val k = when (tema) { "koyu" -> true; "acik" -> false; else -> isSystemInDarkTheme() }
    MaterialTheme(colorScheme = if (k) koyu else acik, content = icerik)
}

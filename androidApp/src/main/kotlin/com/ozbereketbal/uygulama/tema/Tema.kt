package com.ozbereketbal.uygulama.tema

import android.os.Build
import android.provider.Settings
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ozbereketbal.uygulama.R

@Immutable
data class BalRenkTokens(
    val kagit: Color,
    val kagitIki: Color,
    val balAltin: Color,
    val balKoyu: Color,
    val balAcik: Color,
    val kestane: Color,
    val murekkep: Color,
    val murekkepIkincil: Color,
    val yesil: Color,
    val iyzicoMavi: Color,
)

val AcikBalTokens = BalRenkTokens(
    kagit = Color(0xFFF6EEDD),
    kagitIki = Color(0xFFEFE2C8),
    balAltin = Color(0xFFE3A21A),
    balKoyu = Color(0xFFB86E12),
    balAcik = Color(0xFFF7D276),
    kestane = Color(0xFF4A230B),
    murekkep = Color(0xFF2B1A0B),
    murekkepIkincil = Color(0xFF5B4128),
    yesil = Color(0xFF4D6B3C),
    iyzicoMavi = Color(0xFF1E64FF),
)

val KoyuBalTokens = BalRenkTokens(
    kagit = Color(0xFF1B1209),
    kagitIki = Color(0xFF261A0E),
    balAltin = Color(0xFFE9AD2B),
    balKoyu = Color(0xFFF3CC6C),
    balAcik = Color(0xFFFFDF8E),
    kestane = Color(0xFF331908),
    murekkep = Color(0xFFF6EEDD),
    murekkepIkincil = Color(0xFFD9C4A2),
    yesil = Color(0xFF7EA368),
    iyzicoMavi = Color(0xFF4B83FF),
)

val LocalBalRenkleri = staticCompositionLocalOf { AcikBalTokens }
val LocalAzaltilmisHareket = staticCompositionLocalOf { false }

private val BalAcikSemasi = lightColorScheme(
    primary = Color(0xFFB86E12),
    onPrimary = Color(0xFFFFFAF0),
    primaryContainer = Color(0xFFF7D276),
    onPrimaryContainer = Color(0xFF2B1A0B),
    secondary = Color(0xFF4D6B3C),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFEFE2C8),
    onSecondaryContainer = Color(0xFF2B1A0B),
    tertiary = Color(0xFF4A230B),
    onTertiary = Color(0xFFF6EEDD),
    background = Color(0xFFF6EEDD),
    onBackground = Color(0xFF2B1A0B),
    surface = Color(0xFFFBF6EA),
    onSurface = Color(0xFF2B1A0B),
    surfaceVariant = Color(0xFFEFE2C8),
    onSurfaceVariant = Color(0xFF5B4128),
    outline = Color(0x402B1A0B),
    error = Color(0xFFA8401C),
    onError = Color(0xFFFFFFFF),
)

private val BalKoyuSemasi = darkColorScheme(
    primary = Color(0xFFE9AD2B),
    onPrimary = Color(0xFF2B1A0B),
    primaryContainer = Color(0xFF5A3409),
    onPrimaryContainer = Color(0xFFF7D276),
    secondary = Color(0xFF8AB173),
    onSecondary = Color(0xFF14210C),
    secondaryContainer = Color(0xFF2E2012),
    onSecondaryContainer = Color(0xFFEFE2C8),
    tertiary = Color(0xFFE3A21A),
    onTertiary = Color(0xFF2B1A0B),
    background = Color(0xFF1B1209),
    onBackground = Color(0xFFF6EEDD),
    surface = Color(0xFF24170C),
    onSurface = Color(0xFFF6EEDD),
    surfaceVariant = Color(0xFF332214),
    onSurfaceVariant = Color(0xFFD9C4A2),
    outline = Color(0x55D9C4A2),
    error = Color(0xFFFF8966),
    onError = Color(0xFF3A1004),
)

// Başlıklar: Fraunces (sıcak, yumuşak serif). Metinler: Plus Jakarta Sans (modern, okunaklı).
// İkisi de SIL Open Font License ile ücretsiz; Türkçe karakterlerin tamamını içerir.
private val Fraunces = FontFamily(
    Font(R.font.fraunces_semibold, FontWeight.SemiBold),
    Font(R.font.fraunces_bold, FontWeight.Bold),
)

private val Jakarta = FontFamily(
    Font(R.font.jakarta_regular, FontWeight.Normal),
    Font(R.font.jakarta_medium, FontWeight.Medium),
    Font(R.font.jakarta_semibold, FontWeight.SemiBold),
    Font(R.font.jakarta_bold, FontWeight.Bold),
    Font(R.font.jakarta_extrabold, FontWeight.ExtraBold),
)

private fun baslik(boyut: Int, satir: Int, agirlik: FontWeight = FontWeight.SemiBold, aralik: Double = 0.0) = TextStyle(
    fontFamily = Fraunces,
    fontWeight = agirlik,
    fontSize = boyut.sp,
    lineHeight = satir.sp,
    letterSpacing = aralik.sp,
)

private fun metin(boyut: Int, satir: Int, agirlik: FontWeight = FontWeight.Normal, aralik: Double = 0.0) = TextStyle(
    fontFamily = Jakarta,
    fontWeight = agirlik,
    fontSize = boyut.sp,
    lineHeight = satir.sp,
    letterSpacing = aralik.sp,
)

private val BalTipografi = Typography(
    displayLarge = baslik(52, 56, aralik = -1.0),
    displayMedium = baslik(42, 46, aralik = -0.8),
    displaySmall = baslik(35, 39, aralik = -0.6),
    headlineLarge = baslik(30, 35, aralik = -0.4),
    headlineMedium = baslik(26, 31, aralik = -0.3),
    headlineSmall = baslik(23, 28, aralik = -0.2),
    titleLarge = baslik(21, 26, aralik = -0.1),
    titleMedium = metin(16, 22, FontWeight.Bold),
    titleSmall = metin(14, 20, FontWeight.Bold),
    bodyLarge = metin(16, 24),
    bodyMedium = metin(14, 21),
    bodySmall = metin(12, 17),
    labelLarge = metin(14, 20, FontWeight.Bold, 0.1),
    labelMedium = metin(12, 16, FontWeight.SemiBold, 0.2),
    labelSmall = metin(11, 15, FontWeight.Bold, 0.8),
)

private val BalSekiller = Shapes(
    extraSmall = RoundedCornerShape(14.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(32.dp),
)

@Composable
fun OzbereketbalTema(
    dinamikRenk: Boolean = false,
    koyuTema: Boolean = isSystemInDarkTheme(),
    icerik: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val renkSemasi = when {
        dinamikRenk && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val sistem = if (koyuTema) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
            // Material You dinamik yüzeyleri sıcak bal birincil tonuyla harmanlanır
            sistem.copy(
                primary = if (koyuTema) BalKoyuSemasi.primary else BalAcikSemasi.primary,
                onPrimary = if (koyuTema) BalKoyuSemasi.onPrimary else BalAcikSemasi.onPrimary,
                primaryContainer = if (koyuTema) BalKoyuSemasi.primaryContainer else BalAcikSemasi.primaryContainer,
                onPrimaryContainer = if (koyuTema) BalKoyuSemasi.onPrimaryContainer else BalAcikSemasi.onPrimaryContainer,
            )
        }
        koyuTema -> BalKoyuSemasi
        else -> BalAcikSemasi
    }
    val balTokens = if (koyuTema) KoyuBalTokens else AcikBalTokens
    val azaltilmisHareket = runCatching {
        Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f
    }.getOrDefault(false)

    CompositionLocalProvider(
        LocalBalRenkleri provides balTokens,
        LocalAzaltilmisHareket provides azaltilmisHareket,
    ) {
        MaterialTheme(
            colorScheme = renkSemasi,
            typography = BalTipografi,
            shapes = BalSekiller,
            content = icerik,
        )
    }
}

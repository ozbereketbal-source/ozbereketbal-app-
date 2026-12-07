package com.ozbereketbal.uygulama.efekt

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.ozbereketbal.uygulama.tema.LocalAzaltilmisHareket
import com.ozbereketbal.uygulama.tema.LocalBalRenkleri
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Altıgen bal peteği dokusu (arka planlar için).
 */
@Composable
fun PetekArkaPlan(
    modifier: Modifier = Modifier,
    alfa: Float = 0.08f,
) {
    val renk = LocalBalRenkleri.current.balKoyu.copy(alpha = alfa)
    Canvas(modifier = modifier.fillMaxSize()) {
        val r = 24.dp.toPx()
        val dx = r * 1.5f
        val dy = r * 1.732f
        val sutunlar = (size.width / dx).toInt() + 2
        val satirlar = (size.height / dy).toInt() + 2

        for (c in 0..sutunlar) {
            for (s in 0..satirlar) {
                val cx = c * dx
                val cy = s * dy + if (c % 2 == 1) dy / 2f else 0f
                val path = Path()
                for (i in 0..5) {
                    val aci = (PI / 3.0) * i
                    val px = cx + r * cos(aci).toFloat()
                    val py = cy + r * sin(aci).toFloat()
                    if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
                }
                path.close()
                drawPath(path = path, color = renk, style = Stroke(width = 1.1.dp.toPx()))
            }
        }
    }
}

/**
 * Üst kenardan akan bal çizgisi ve düşen bal damlaları.
 */
@Composable
fun BalAkanKenar(
    modifier: Modifier = Modifier,
    yukseklik: Dp = 44.dp,
    ustRenk: Color = LocalBalRenkleri.current.balAltin,
) {
    val azalt = LocalAzaltilmisHareket.current
    val faz = if (azalt) {
        0f
    } else {
        val gecis = rememberInfiniteTransition(label = "balAkanKenar")
        val deger by gecis.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 4800, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "damlaFaz",
        )
        deger
    }

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(yukseklik),
    ) {
        val w = size.width
        val h = size.height
        val dalgaY = h * 0.28f

        val balYolu = Path().apply {
            moveTo(0f, 0f)
            lineTo(w, 0f)
            lineTo(w, dalgaY)
            val adim = w / 6f
            for (i in 5 downTo 0) {
                val x1 = (i + 0.7f) * adim
                val x2 = (i + 0.35f) * adim
                val x0 = i * adim
                val sarkma = if (i % 2 == 0) h * 0.68f else h * 0.42f
                cubicTo(x1, dalgaY, x2, sarkma, x0, dalgaY)
            }
            close()
        }
        drawPath(
            path = balYolu,
            brush = Brush.verticalGradient(
                colors = listOf(ustRenk, ustRenk.copy(alpha = 0.92f)),
                startY = 0f,
                endY = h * 0.75f,
            ),
        )

        if (!azalt) {
            val damlaKonumlari = listOf(0.18f, 0.52f, 0.82f)
            damlaKonumlari.forEachIndexed { idx, oran ->
                val t = (faz + idx * 0.33f) % 1f
                val damlaX = w * oran
                val damlaY = dalgaY + t * (h * 0.68f)
                val damlaAlfa = (1f - t).coerceIn(0f, 1f)
                val r = (3.6f + (idx % 2) * 1.2f).dp.toPx()
                drawCircle(
                    color = ustRenk.copy(alpha = damlaAlfa),
                    radius = r,
                    center = Offset(damlaX, damlaY),
                )
            }
        }
    }
}

/**
 * Sıvı bal dalgalı, dolan animasyonlu cam kavanoz (Hero ve Sepet ekranında).
 */
@Composable
fun BalKavanozuAnimasyonu(
    doluluk: Float,
    balRenk: Color = LocalBalRenkleri.current.balAltin,
    balAcikRenk: Color = LocalBalRenkleri.current.balAcik,
    modifier: Modifier = Modifier,
) {
    val azalt = LocalAzaltilmisHareket.current
    val hedeflenenDoluluk by animateFloatAsState(
        targetValue = doluluk.coerceIn(0.05f, 0.94f),
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow,
        ),
        label = "kavanozDoluluk",
    )

    val dalgaFazi = if (azalt) {
        0f
    } else {
        val gecis = rememberInfiniteTransition(label = "kavanozDalga")
        val f by gecis.animateFloat(
            initialValue = 0f,
            targetValue = (2 * PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 3200, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "dalgaFaz",
        )
        f
    }

    val murekkep = LocalBalRenkleri.current.murekkep

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val kapakW = w * 0.54f
        val kapakH = h * 0.13f
        val kapakX = (w - kapakW) / 2f
        val govdeTop = kapakH * 0.92f
        val govdePath = Path().apply {
            moveTo(w * 0.28f, govdeTop)
            lineTo(w * 0.72f, govdeTop)
            lineTo(w * 0.74f, h * 0.22f)
            cubicTo(w * 0.88f, h * 0.26f, w * 0.88f, h * 0.34f, w * 0.88f, h * 0.42f)
            lineTo(w * 0.88f, h * 0.84f)
            cubicTo(w * 0.88f, h * 0.94f, w * 0.80f, h * 0.96f, w * 0.68f, h * 0.96f)
            lineTo(w * 0.32f, h * 0.96f)
            cubicTo(w * 0.20f, h * 0.96f, w * 0.12f, h * 0.94f, w * 0.12f, h * 0.84f)
            lineTo(w * 0.12f, h * 0.42f)
            cubicTo(w * 0.12f, h * 0.34f, w * 0.12f, h * 0.26f, w * 0.26f, h * 0.22f)
            close()
        }

        // Cam kavanoz hafif parlak iç zemin
        drawPath(path = govdePath, color = Color(0xFFFFFAF0).copy(alpha = 0.45f))

        clipPath(govdePath) {
            val tabanY = h * 0.96f
            val tavanY = h * 0.24f
            val seviyeY = tabanY - (tabanY - tavanY) * hedeflenenDoluluk
            val genlik = if (azalt) 0f else h * 0.024f

            val siviYolu = Path().apply {
                moveTo(0f, h)
                lineTo(0f, seviyeY)
                val adimSay = 24
                for (i in 0..adimSay) {
                    val x = (w / adimSay) * i
                    val y = seviyeY + sin(dalgaFazi + i * 0.45f) * genlik
                    lineTo(x, y)
                }
                lineTo(w, h)
                close()
            }
            drawPath(
                path = siviYolu,
                brush = Brush.verticalGradient(
                    colors = listOf(balAcikRenk, balRenk, balRenk.copy(alpha = 0.95f)),
                    startY = seviyeY,
                    endY = tabanY,
                ),
            )

            // Yükselen kabarcık / parıltı
            if (!azalt && hedeflenenDoluluk > 0.2f) {
                val kabarcikY = tabanY - ((dalgaFazi / (2 * PI).toFloat()) * (tabanY - seviyeY - 12f))
                drawCircle(
                    color = Color.White.copy(alpha = 0.28f),
                    radius = w * 0.025f,
                    center = Offset(w * 0.62f, kabarcikY.coerceAtLeast(seviyeY + 8f)),
                )
            }

            // Cam yansıması
            drawRoundRect(
                color = Color.White.copy(alpha = 0.36f),
                topLeft = Offset(w * 0.19f, h * 0.28f),
                size = Size(w * 0.06f, h * 0.56f),
                cornerRadius = CornerRadius(8f, 8f),
            )
        }

        // Kavanoz dış çizgisi
        drawPath(
            path = govdePath,
            color = murekkep.copy(alpha = 0.42f),
            style = Stroke(width = 2.dp.toPx()),
        )

        // Altın metal kapak
        drawRoundRect(
            brush = Brush.horizontalGradient(
                colors = listOf(Color(0xFFC28E28), Color(0xFFF3CC6C), Color(0xFFA87118)),
                startX = kapakX,
                endX = kapakX + kapakW,
            ),
            topLeft = Offset(kapakX, 4f),
            size = Size(kapakW, kapakH),
            cornerRadius = CornerRadius(12f, 12f),
        )
    }
}

/**
 * better-ui kurallarına uygun: basıldığında 0.96 ölçeğine inen bal altını birincil buton.
 */
@Composable
fun BalDamlasiButon(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    renk: Color = LocalBalRenkleri.current.balAltin,
    yaziRenk: Color = Color(0xFF2B1A0B),
    icerik: @Composable RowScope.() -> Unit,
) {
    val etkilesim = remember { MutableInteractionSource() }
    val basili by etkilesim.collectIsPressedAsState()
    val azalt = LocalAzaltilmisHareket.current
    val olcek by animateFloatAsState(
        targetValue = if (basili && enabled && !azalt) 0.96f else 1f,
        animationSpec = tween(durationMillis = 150, easing = FastOutSlowInEasing),
        label = "butonOlcek",
    )

    Button(
        onClick = onClick,
        enabled = enabled,
        interactionSource = etkilesim,
        shape = RoundedCornerShape(999.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = renk,
            contentColor = yaziRenk,
            disabledContainerColor = renk.copy(alpha = 0.42f),
            disabledContentColor = yaziRenk.copy(alpha = 0.55f),
        ),
        contentPadding = PaddingValues(horizontal = 22.dp, vertical = 14.dp),
        modifier = modifier
            .heightIn(min = 48.dp)
            .graphicsLayer {
                scaleX = olcek
                scaleY = olcek
            },
        content = icerik,
    )
}

/**
 * Kart yüzeyleri için yumuşak bal vurgulu çerçeve kapsayıcı.
 */
@Composable
fun BalYuzeyKarti(
    modifier: Modifier = Modifier,
    icerik: @Composable () -> Unit,
) {
    val bal = LocalBalRenkleri.current
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(22.dp))
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(bal.kagitIki.copy(alpha = 0.72f), bal.kagit),
                ),
            ),
    ) {
        icerik()
    }
}

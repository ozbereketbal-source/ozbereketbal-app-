package com.ozbereketbal.uygulama.efekt

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.compose.AsyncImagePainter
import com.ozbereketbal.uygulama.tema.LocalAzaltilmisHareket

/**
 * Uygulamadaki tüm ürün ve galeri fotoğrafları için ortak görsel.
 * Yüklenirken bal tonlarında parıltı gösterir, yüklenince yumuşakça belirir,
 * yüklenemezse boş kutu yerine sade bir simge gösterir.
 *
 * Not: [modifier] görsele bir boyut vermelidir (ör. fillMaxSize, height, aspectRatio).
 */
@Composable
fun BalGorsel(
    model: Any?,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
) {
    var yukleniyor by remember(model) { mutableStateOf(true) }
    var hata by remember(model) { mutableStateOf(false) }

    Box(modifier = modifier) {
        if (yukleniyor) {
            Box(modifier = Modifier.matchParentSize().balParilti())
        }
        AsyncImage(
            model = model,
            contentDescription = contentDescription,
            contentScale = contentScale,
            onState = { durum ->
                yukleniyor = durum is AsyncImagePainter.State.Loading
                hata = durum is AsyncImagePainter.State.Error
            },
            modifier = Modifier.matchParentSize(),
        )
        if (hata) {
            Icon(
                imageVector = Icons.Rounded.Image,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f),
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(36.dp),
            )
        }
    }
}

/** Yükleme sırasında soldan sağa kayan yumuşak bal parıltısı. */
fun Modifier.balParilti(): Modifier = composed {
    val zemin = MaterialTheme.colorScheme.surfaceVariant
    val azalt = LocalAzaltilmisHareket.current
    if (azalt) {
        return@composed this.drawBehind { drawRect(zemin) }
    }
    val gecis = rememberInfiniteTransition(label = "parilti")
    val konum by gecis.animateFloat(
        initialValue = -0.6f,
        targetValue = 1.6f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1300, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "pariltiKonum",
    )
    this.drawBehind {
        drawRect(zemin)
        val genislik = size.width
        val merkez = genislik * konum
        drawRect(
            brush = Brush.linearGradient(
                colors = listOf(
                    Color.Transparent,
                    Color(0xFFFFF4D6).copy(alpha = 0.55f),
                    Color.Transparent,
                ),
                start = Offset(merkez - genislik * 0.35f, 0f),
                end = Offset(merkez + genislik * 0.35f, size.height),
            ),
        )
    }
}

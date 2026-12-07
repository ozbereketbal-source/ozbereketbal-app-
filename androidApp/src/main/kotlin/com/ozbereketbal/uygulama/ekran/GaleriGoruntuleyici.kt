package com.ozbereketbal.uygulama.ekran

import android.widget.MediaController
import android.widget.VideoView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.horizontalScroll
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChanged
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.ozbereketbal.paylasilan.model.GaleriOgesi
import com.ozbereketbal.uygulama.efekt.BalGorsel
import com.ozbereketbal.uygulama.tema.LocalBalRenkleri
import kotlinx.coroutines.launch

private val KoyuZemin = Color(0xFF120A04)
private val KremYazi = Color(0xFFF6EEDD)

/**
 * Tam ekran galeri: sağa-sola kaydırarak fotoğraflar ve videolar arasında gezinilir.
 * Fotoğraflar iki parmakla yakınlaştırılır, çift dokunuşla 2x / sıfırlanır.
 * Alttaki küçük resimlere dokunarak doğrudan istenen kareye gidilir.
 */
@Composable
fun GaleriGoruntuleyici(
    medyalar: List<GaleriOgesi>,
    baslangic: Int,
    onKapat: () -> Unit,
) {
    if (medyalar.isEmpty()) return
    val bal = LocalBalRenkleri.current
    val sayfa = rememberPagerState(
        initialPage = baslangic.coerceIn(0, medyalar.lastIndex),
        pageCount = { medyalar.size },
    )
    val kapsam = rememberCoroutineScope()
    var yakinlastirildi by remember { mutableStateOf(false) }
    val gorunur = remember { MutableTransitionState(false).apply { targetState = true } }

    Dialog(
        onDismissRequest = onKapat,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false),
    ) {
        AnimatedVisibility(
            visibleState = gorunur,
            enter = fadeIn(tween(200)) + scaleIn(initialScale = 0.96f, animationSpec = tween(240)),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(KoyuZemin)
                    .systemBarsPadding(),
            ) {
                // Üst çubuk: sayaç ve kapat
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "${sayfa.currentPage + 1} / ${medyalar.size}",
                        style = MaterialTheme.typography.labelLarge,
                        color = KremYazi,
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(Color.White.copy(alpha = 0.12f))
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                    )
                    Spacer(Modifier.weight(1f))
                    IconButton(
                        onClick = onKapat,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.12f)),
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = "Kapat", tint = Color.White)
                    }
                }

                // Kaydırılabilir sayfalar
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                ) {
                    HorizontalPager(
                        state = sayfa,
                        userScrollEnabled = !yakinlastirildi,
                        beyondViewportPageCount = 1,
                        key = { idx -> medyalar[idx].url.ifBlank { idx.toString() } + "#" + idx },
                        modifier = Modifier.fillMaxSize(),
                    ) { idx ->
                        val oge = medyalar[idx]
                        val aktif = idx == sayfa.currentPage
                        if (oge.tur == "video") {
                            VideoSayfasi(oge = oge, aktif = aktif)
                        } else {
                            YakinlastirilabilirFoto(
                                oge = oge,
                                aktif = aktif,
                                onYakinlastirma = { if (aktif) yakinlastirildi = it },
                            )
                        }
                    }

                    // Büyük ekranlarda (tablet) ok düğmeleri
                    if (medyalar.size > 1) {
                        if (sayfa.currentPage > 0) {
                            YonDugmesi(
                                sol = true,
                                onClick = { kapsam.launch { sayfa.animateScrollToPage(sayfa.currentPage - 1) } },
                                modifier = Modifier.align(Alignment.CenterStart),
                            )
                        }
                        if (sayfa.currentPage < medyalar.lastIndex) {
                            YonDugmesi(
                                sol = false,
                                onClick = { kapsam.launch { sayfa.animateScrollToPage(sayfa.currentPage + 1) } },
                                modifier = Modifier.align(Alignment.CenterEnd),
                            )
                        }
                    }
                }

                // Başlık
                val aktifOge = medyalar[sayfa.currentPage]
                Text(
                    text = aktifOge.baslik.ifBlank { aktifOge.alt },
                    style = MaterialTheme.typography.titleMedium,
                    color = KremYazi,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 8.dp),
                )

                // Küçük resim şeridi
                if (medyalar.size > 1) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        medyalar.forEachIndexed { idx, oge ->
                            val secili = idx == sayfa.currentPage
                            val cerceve by animateColorAsState(
                                if (secili) bal.balAltin else Color.Transparent,
                                label = "kucukResimCerceve",
                            )
                            val boy by animateDpAsState(if (secili) 64.dp else 56.dp, label = "kucukResimBoy")
                            Box(
                                modifier = Modifier
                                    .size(boy)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(cerceve)
                                    .padding(2.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { kapsam.launch { sayfa.animateScrollToPage(idx) } },
                            ) {
                                BalGorsel(
                                    model = if (oge.tur == "video") oge.posterUrl ?: oge.url else oge.url,
                                    contentDescription = null,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .graphicsLayer { alpha = if (secili) 1f else 0.6f },
                                )
                                if (oge.tur == "video") {
                                    Icon(
                                        Icons.Rounded.PlayArrow,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier
                                            .align(Alignment.Center)
                                            .size(22.dp),
                                    )
                                }
                            }
                        }
                    }
                } else {
                    Spacer(Modifier.height(12.dp))
                }

                if (aktifOge.tur != "video") {
                    Text(
                        text = "Kaydırarak gezinin · iki parmakla yakınlaştırın",
                        style = MaterialTheme.typography.bodySmall,
                        color = KremYazi.copy(alpha = 0.55f),
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 10.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun YonDugmesi(sol: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    IconButton(
        onClick = onClick,
        modifier = modifier
            .padding(horizontal = 8.dp)
            .size(44.dp)
            .clip(CircleShape)
            .background(Color.Black.copy(alpha = 0.35f)),
    ) {
        Icon(
            imageVector = if (sol) Icons.AutoMirrored.Rounded.KeyboardArrowLeft else Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = if (sol) "Önceki" else "Sonraki",
            tint = Color.White,
        )
    }
}

@Composable
private fun YakinlastirilabilirFoto(
    oge: GaleriOgesi,
    aktif: Boolean,
    onYakinlastirma: (Boolean) -> Unit,
) {
    var olcek by remember(oge.url) { mutableFloatStateOf(1f) }
    var kayma by remember(oge.url) { mutableStateOf(Offset.Zero) }

    // Başka sayfaya geçilince yakınlaştırma sıfırlanır
    LaunchedEffect(aktif) {
        if (!aktif) {
            olcek = 1f
            kayma = Offset.Zero
        }
    }
    LaunchedEffect(olcek > 1.01f, aktif) {
        if (aktif) onYakinlastirma(olcek > 1.01f)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(oge.url) {
                detectTapGestures(
                    onDoubleTap = {
                        if (olcek > 1.01f) {
                            olcek = 1f
                            kayma = Offset.Zero
                        } else {
                            olcek = 2.2f
                        }
                    },
                )
            }
            .pointerInput(oge.url) {
                // Tek parmakla kaydırma, fotoğraf yakınlaştırılmamışsa sayfa değiştirmeye bırakılır
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false)
                    do {
                        val olay = awaitPointerEvent()
                        val cokParmak = olay.changes.count { it.pressed } > 1
                        if (cokParmak || olcek > 1.01f) {
                            val yeniOlcek = (olcek * olay.calculateZoom()).coerceIn(1f, 5f)
                            val sinirX = size.width * (yeniOlcek - 1f) / 2f
                            val sinirY = size.height * (yeniOlcek - 1f) / 2f
                            val yeniKayma = kayma + olay.calculatePan()
                            olcek = yeniOlcek
                            kayma = if (yeniOlcek <= 1.01f) {
                                Offset.Zero
                            } else {
                                Offset(
                                    yeniKayma.x.coerceIn(-sinirX, sinirX),
                                    yeniKayma.y.coerceIn(-sinirY, sinirY),
                                )
                            }
                            olay.changes.forEach { if (it.positionChanged()) it.consume() }
                        }
                    } while (olay.changes.any { it.pressed })
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        BalGorsel(
            model = oge.url,
            contentDescription = oge.alt.ifBlank { oge.baslik },
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp)
                .graphicsLayer {
                    scaleX = olcek
                    scaleY = olcek
                    translationX = kayma.x
                    translationY = kayma.y
                },
        )
    }
}

@Composable
private fun VideoSayfasi(oge: GaleriOgesi, aktif: Boolean) {
    val bal = LocalBalRenkleri.current
    var oynat by remember(oge.url) { mutableStateOf(false) }
    // Sayfadan çıkılınca video durur, geri dönülünce kapak resmi görünür
    LaunchedEffect(aktif) { if (!aktif) oynat = false }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        if (oynat && aktif) {
            AndroidView(
                factory = { ctx ->
                    VideoView(ctx).apply {
                        setVideoPath(oge.url)
                        setMediaController(MediaController(ctx).also { it.setAnchorView(this) })
                        setOnPreparedListener { mp ->
                            mp.isLooping = true
                            start()
                        }
                    }
                },
                onRelease = { it.stopPlayback() },
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            BalGorsel(
                model = oge.posterUrl ?: oge.url,
                contentDescription = oge.alt.ifBlank { oge.baslik },
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize(),
            )
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(bal.balAltin.copy(alpha = 0.95f))
                    .clickable { oynat = true },
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.PlayArrow,
                    contentDescription = "Videoyu oynat",
                    tint = Color(0xFF2B1A0B),
                    modifier = Modifier.size(40.dp),
                )
            }
        }
    }
}

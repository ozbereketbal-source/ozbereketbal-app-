package com.ozbereketbal.uygulama.ekran

import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.geometry.Offset
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.animation.scaleIn
import androidx.compose.animation.fadeIn
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.Crossfade
import androidx.compose.animation.AnimatedVisibility
import android.widget.MediaController
import android.widget.VideoView
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddShoppingCart
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.ozbereketbal.paylasilan.islem.SepetHesaplayici
import com.ozbereketbal.paylasilan.model.GaleriOgesi
import com.ozbereketbal.paylasilan.model.Urun
import com.ozbereketbal.uygulama.durum.BalUiDurumu
import com.ozbereketbal.uygulama.efekt.BalDamlasiButon
import com.ozbereketbal.uygulama.efekt.BalKavanozuAnimasyonu
import com.ozbereketbal.uygulama.efekt.BalGorsel
import com.ozbereketbal.uygulama.tema.LocalBalRenkleri
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun UrunlerEkran(
    durum: BalUiDurumu,
    onSepeteEkle: (String, Int) -> Unit,
    modifier: Modifier = Modifier,
    listeDurumu: LazyListState = rememberLazyListState(),
    islenenOdak: Int = 0,
    onOdakIslendi: (Int) -> Unit = {},
) {
    val bal = LocalBalRenkleri.current
    val urunler = durum.katalog.urunler
    val kapsam = rememberCoroutineScope()
    var acikGaleriOgesi by remember { mutableStateOf<GaleriOgesi?>(null) }
    var galeriFiltre by remember { mutableStateOf("tumu") }

    // Vitrin'den bir ürüne dokunulduysa o ürüne bir kez kaydır; sekmeye
    // sonradan dönüldüğünde kullanıcının kaldığı yer korunur.
    LaunchedEffect(durum.urunOdakIstegi, urunler.size) {
        if (durum.urunOdakIstegi == islenenOdak) return@LaunchedEffect
        val hedefId = durum.seciliUrunId ?: return@LaunchedEffect
        val idx = urunler.indexOfFirst { it.id == hedefId }
        if (idx >= 0) {
            onOdakIslendi(durum.urunOdakIstegi)
            listeDurumu.animateScrollToItem(idx + 1)
        }
    }

    LazyColumn(
        state = listeDurumu,
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Renk skalası ve başlık
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
            ) {
                Text(
                    text = "ALTIN SKALA · ${urunler.size} ÇEŞİT",
                    style = MaterialTheme.typography.labelSmall,
                    color = bal.balKoyu,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "${cesitSayisiYazi(urunler.size)} çeşit, aynı saflık.",
                    style = MaterialTheme.typography.headlineMedium,
                )
                Spacer(Modifier.height(10.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(14.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    Color(0xFFF6E7A8),
                                    Color(0xFFE9B949),
                                    Color(0xFFD08A1C),
                                    Color(0xFF8A4B14),
                                    Color(0xFF4A230B),
                                ),
                            ),
                        ),
                )
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    urunler.forEachIndexed { i, u ->
                        FilterChip(
                            selected = durum.seciliUrunId == u.id,
                            onClick = {
                                kapsam.launch { listeDurumu.animateScrollToItem(i + 1) }
                            },
                            label = { Text(u.ad.replace(" Balı", "")) },
                            leadingIcon = {
                                Box(
                                    modifier = Modifier
                                        .size(12.dp)
                                        .clip(CircleShape)
                                        .background(parseHexRenk(u.renk, bal.balAltin)),
                                )
                            },
                        )
                    }
                }
            }
        }

        // Ürün Kartları
        items(urunler, key = { it.id }) { urun ->
            UrunDetayKarti(
                urun = urun,
                kargoUcreti = durum.katalog.magaza.kargoUcreti,
                esik = durum.katalog.magaza.ucretsizKargoEsigi,
                ekGaleri = durum.katalog.galeri.filter { urun.id in it.urunler },
                onSepeteEkle = onSepeteEkle,
                onMedyaAc = { acikGaleriOgesi = it },
            )
        }

        // Tam Galeri & Videolar Bölümü
        if (durum.katalog.galeri.isNotEmpty()) {
            item {
                val filtreli = when (galeriFiltre) {
                    "cicek" -> durum.katalog.galeri.filter { "cicek" in it.urunler && it.kategori != "petek" }
                    "cam" -> durum.katalog.galeri.filter { "cam" in it.urunler && it.kategori != "petek" }
                    "petek" -> durum.katalog.galeri.filter { it.kategori == "petek" }
                    "video" -> durum.katalog.galeri.filter { it.tur == "video" }
                    else -> durum.katalog.galeri
                }
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                    Text(
                        text = "HASADIMIZDAN KARELER & VİDEOLAR",
                        style = MaterialTheme.typography.labelSmall,
                        color = bal.balKoyu,
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Kavanozdan peteğe gerçek görüntüler",
                        style = MaterialTheme.typography.titleLarge,
                    )
                    Spacer(Modifier.height(10.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        listOf(
                            "tumu" to "Tümü (${durum.katalog.galeri.size})",
                            "cicek" to "Çiçek Balı",
                            "cam" to "Çam Balı",
                            "petek" to "Petek & Karakovan",
                            "video" to "Videolar",
                        ).forEach { (id, etiket) ->
                            FilterChip(
                                selected = galeriFiltre == id,
                                onClick = { galeriFiltre = id },
                                label = { Text(etiket) },
                            )
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    filtreli.chunked(2).forEach { ikili ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 10.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            ikili.forEach { oge ->
                                GaleriKareKarti(
                                    oge = oge,
                                    onClick = { acikGaleriOgesi = oge },
                                    modifier = Modifier.weight(1f),
                                )
                            }
                            if (ikili.size == 1) Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }

    acikGaleriOgesi?.let { secili ->
        MedyaOnizlemeDialog(
            oge = secili,
            onKapat = { acikGaleriOgesi = null },
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun UrunDetayKarti(
    urun: Urun,
    kargoUcreti: Double?,
    esik: Double?,
    ekGaleri: List<GaleriOgesi>,
    onSepeteEkle: (String, Int) -> Unit,
    onMedyaAc: (GaleriOgesi) -> Unit,
) {
    val bal = LocalBalRenkleri.current
    var seciliIdx by remember(urun.id) { mutableIntStateOf(0) }
    val boyutlar = urun.boyutlar
    val seciliBoyut = boyutlar.getOrNull(seciliIdx) ?: boyutlar.firstOrNull()
    val aktifGorselUrl = seciliBoyut?.gorselUrl ?: urun.gorselUrl

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(20.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .then(
                        if (aktifGorselUrl != null) {
                            Modifier.clickable {
                                onMedyaAc(GaleriOgesi(tur = "foto", url = aktifGorselUrl, baslik = urun.tamAd))
                            }
                        } else {
                            Modifier
                        },
                    ),
                contentAlignment = Alignment.Center,
            ) {
                if (aktifGorselUrl != null) {
                    Crossfade(targetState = aktifGorselUrl, label = "urunGorsel") { adres ->
                        BalGorsel(
                            model = adres,
                            contentDescription = urun.tamAd,
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
                } else {
                    BalKavanozuAnimasyonu(
                        doluluk = 0.85f,
                        balRenk = parseHexRenk(urun.renk, bal.balAltin),
                        balAcikRenk = parseHexRenk(urun.renkAcik, bal.balAcik),
                        modifier = Modifier
                            .size(180.dp)
                            .padding(12.dp),
                    )
                }
            }

            Spacer(Modifier.height(14.dp))
            Text(
                text = "HASAT · ${urun.hasat.trBuyuk()}",
                style = MaterialTheme.typography.labelSmall,
                color = bal.balKoyu,
                fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.height(4.dp))
            Text(text = urun.ad, style = MaterialTheme.typography.headlineMedium)
            Text(
                text = urun.kisa,
                style = MaterialTheme.typography.bodyMedium,
                fontStyle = FontStyle.Italic,
                color = bal.balKoyu,
            )
            Spacer(Modifier.height(8.dp))
            Text(text = urun.anlatim, style = MaterialTheme.typography.bodyMedium)

            Spacer(Modifier.height(12.dp))
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    OzellikSatir("Tadı", urun.tat)
                    OzellikSatir("Kristalleşme", urun.kristal)
                    OzellikSatir("Bölge", urun.bolge)
                }
            }

            if (boyutlar.size > 1) {
                Spacer(Modifier.height(14.dp))
                Text(
                    text = "Gramaj Seçimi",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    boyutlar.forEachIndexed { idx, b ->
                        val secili = idx == seciliIdx
                        FilterChip(
                            selected = secili,
                            onClick = { seciliIdx = idx },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = bal.murekkep,
                                selectedLabelColor = bal.kagit,
                            ),
                            label = {
                                val etiket = if (b.gram >= 1000) "${SepetHesaplayici.gramBicimle(b.gram)} Teneke"
                                else "${SepetHesaplayici.gramBicimle(b.gram)} Kavanoz"
                                val fiyatEk = b.fiyat?.let { " · ${SepetHesaplayici.tlBicimle(it)}" }.orEmpty()
                                Text(etiket + fiyatEk)
                            },
                            modifier = Modifier.heightIn(min = 48.dp),
                        )
                    }
                }
            }

            Spacer(Modifier.height(14.dp))
            if (seciliBoyut != null && seciliBoyut.fiyat != null) {
                val ucretsiz = esik != null && seciliBoyut.fiyat!! >= esik
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = SepetHesaplayici.tlBicimle(seciliBoyut.fiyat!!),
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = buildString {
                                append(SepetHesaplayici.gramBicimle(seciliBoyut.gram))
                                append(" · KDV dahil")
                                if (ucretsiz) append(" · Ücretsiz kargo")
                                else if (kargoUcreti != null) append(" · Kargo ${SepetHesaplayici.tlBicimle(kargoUcreti)}")
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    BalDamlasiButon(onClick = { onSepeteEkle(urun.id, seciliBoyut.gram) }) {
                        Icon(Icons.Rounded.AddShoppingCart, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Sepete Ekle")
                    }
                }
            }

            if (ekGaleri.size > 1) {
                Spacer(Modifier.height(14.dp))
                Text(
                    text = "GERÇEK KARELER VE VİDEOLAR (${ekGaleri.size})",
                    style = MaterialTheme.typography.labelSmall,
                    color = bal.balKoyu,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(ekGaleri) { oge ->
                        Box(
                            modifier = Modifier
                                .size(width = 78.dp, height = 104.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp))
                                .clickable { onMedyaAc(oge) },
                        ) {
                            BalGorsel(
                                model = if (oge.tur == "video") oge.posterUrl ?: oge.url else oge.url,
                                contentDescription = oge.alt.ifBlank { oge.baslik },
                                modifier = Modifier.fillMaxSize(),
                            )
                            if (oge.tur == "video") {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.Center)
                                        .size(30.dp)
                                        .clip(CircleShape)
                                        .background(bal.balAltin.copy(alpha = 0.92f)),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.PlayArrow,
                                        contentDescription = "Videoyu oynat",
                                        tint = Color(0xFF2B1A0B),
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OzellikSatir(baslik: String, deger: String) {
    val bal = LocalBalRenkleri.current
    Column {
        Text(
            text = baslik.trBuyuk(),
            style = MaterialTheme.typography.labelSmall,
            color = bal.balKoyu,
            fontWeight = FontWeight.Bold,
        )
        Text(text = deger, style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun GaleriKareKarti(
    oge: GaleriOgesi,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val bal = LocalBalRenkleri.current
    Box(
        modifier = modifier
            .aspectRatio(0.75f)
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .clickable(onClick = onClick),
    ) {
        BalGorsel(
            model = if (oge.tur == "video") oge.posterUrl ?: oge.url else oge.url,
            contentDescription = oge.alt.ifBlank { oge.baslik },
            modifier = Modifier.fillMaxSize(),
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Transparent, Color(0xCC180D05)),
                    ),
                )
                .padding(10.dp),
        ) {
            Text(
                text = oge.baslik,
                style = MaterialTheme.typography.labelMedium,
                color = Color(0xFFFFFAF0),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (oge.tur == "video") {
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(bal.balAltin.copy(alpha = 0.92f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.PlayArrow,
                    contentDescription = "Videoyu oynat",
                    tint = Color(0xFF2B1A0B),
                    modifier = Modifier.size(26.dp),
                )
            }
        }
    }
}

@Composable
private fun MedyaOnizlemeDialog(
    oge: GaleriOgesi,
    onKapat: () -> Unit,
) {
    Dialog(
        onDismissRequest = onKapat,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        val gorunur = remember { MutableTransitionState(false).apply { targetState = true } }
        AnimatedVisibility(
            visibleState = gorunur,
            enter = fadeIn(tween(220)) + scaleIn(initialScale = 0.94f, animationSpec = tween(260)),
        ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xF2140B04))
                .padding(16.dp),
        ) {
            IconButton(
                onClick = onKapat,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.16f)),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Kapat",
                    tint = Color.White,
                )
            }

            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                if (oge.tur == "video") {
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
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(480.dp)
                            .clip(RoundedCornerShape(18.dp)),
                    )
                } else {
                    YakinlastirilabilirGorsel(
                        model = oge.url,
                        contentDescription = oge.alt.ifBlank { oge.baslik },
                    )
                }
                Spacer(Modifier.height(14.dp))
                Text(
                    text = oge.baslik,
                    style = MaterialTheme.typography.titleMedium,
                    color = Color(0xFFF6EEDD),
                )
                if (oge.tur != "video") {
                    Text(
                        text = "İki parmakla yakınlaştırın, çift dokunarak sıfırlayın",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFE4CFAE).copy(alpha = 0.7f),
                    )
                }
            }
        }
        }
    }
}

/** Tam ekran fotoğraf: iki parmakla yakınlaştırma/kaydırma, çift dokunuşla 2x / sıfırla. */
@Composable
private fun YakinlastirilabilirGorsel(model: String, contentDescription: String) {
    var olcek by remember(model) { mutableFloatStateOf(1f) }
    var kayma by remember(model) { mutableStateOf(Offset.Zero) }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(max = 560.dp)
            .aspectRatio(0.8f)
            .clip(RoundedCornerShape(18.dp))
            .pointerInput(model) {
                detectTapGestures(
                    onDoubleTap = {
                        if (olcek > 1.05f) {
                            olcek = 1f
                            kayma = Offset.Zero
                        } else {
                            olcek = 2.2f
                        }
                    },
                )
            }
            .pointerInput(model) {
                detectTransformGestures { _, pan, zoom, _ ->
                    olcek = (olcek * zoom).coerceIn(1f, 5f)
                    kayma = if (olcek <= 1.01f) Offset.Zero else kayma + pan
                }
            },
    ) {
        BalGorsel(
            model = model,
            contentDescription = contentDescription,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = olcek
                    scaleY = olcek
                    translationX = kayma.x
                    translationY = kayma.y
                },
        )
    }
}

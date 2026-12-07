package com.ozbereketbal.uygulama.ekran

import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.Image
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Hexagon
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.ozbereketbal.paylasilan.islem.SepetHesaplayici
import com.ozbereketbal.paylasilan.model.MagazaBilgi
import com.ozbereketbal.paylasilan.model.Urun
import com.ozbereketbal.paylasilan.model.WhatsAppHat
import com.ozbereketbal.uygulama.R
import com.ozbereketbal.uygulama.durum.BalUiDurumu
import com.ozbereketbal.uygulama.efekt.BalAkanKenar
import com.ozbereketbal.uygulama.efekt.BalDamlasiButon
import com.ozbereketbal.uygulama.efekt.BalKavanozuAnimasyonu
import com.ozbereketbal.uygulama.efekt.PetekArkaPlan
import com.ozbereketbal.uygulama.efekt.BalGorsel
import com.ozbereketbal.uygulama.tema.LocalBalRenkleri

@Composable
fun AnaEkran(
    durum: BalUiDurumu,
    onUrunSec: (String) -> Unit,
    onTumBallar: () -> Unit,
    onYenile: () -> Unit,
    modifier: Modifier = Modifier,
    listeDurumu: LazyListState = rememberLazyListState(),
) {
    val bal = LocalBalRenkleri.current
    val urunler = durum.katalog.urunler

    LazyColumn(
        state = listeDurumu,
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 28.dp),
    ) {
        // 1. Kovan Hero + Akan Bal Efektleri
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(bal.kestane, Color(0xFF24150A)),
                        ),
                    ),
            ) {
                PetekArkaPlan(alfa = 0.08f)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 24.dp),
                ) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = bal.balAltin.copy(alpha = 0.16f),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Hexagon,
                                contentDescription = null,
                                tint = bal.balAcik,
                                modifier = Modifier.size(13.dp),
                            )
                            Text(
                                text = "ŞEKER İLAVESİZ · ANALİZLİ HAM BAL",
                                style = MaterialTheme.typography.labelSmall,
                                color = bal.balAcik,
                            )
                        }
                    }
                    Spacer(Modifier.height(18.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Column(modifier = Modifier.weight(1.25f)) {
                            Text(
                                text = "Kovandan\nkapınıza\nham bal.",
                                style = MaterialTheme.typography.displaySmall,
                                color = Color(0xFFF6EEDD),
                            )
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = durum.katalog.magaza.slogan.ifBlank {
                                    "Doğanın binbir çiçeğinden ve çam ormanlarından gelen eşsiz lezzet sofralarınızda."
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(0xFFE4CFAE),
                            )
                            Spacer(Modifier.height(18.dp))
                            BalDamlasiButon(onClick = onTumBallar) {
                                Text("Ballarımızı Tanıyın")
                                Spacer(Modifier.width(8.dp))
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }

                        MarkaRozeti(
                            modifier = Modifier
                                .weight(0.85f)
                                .aspectRatio(1f),
                        )
                    }
                }
            }
            BalAkanKenar(yukseklik = 36.dp, ustRenk = bal.balAltin)
        }

        // Duyuru bandı (sunucudan gelen "duyuru" alanı; yeni hasat, kampanya vb.)
        durum.katalog.duyuru?.takeIf { it.baslik.isNotBlank() || it.mesaj.isNotBlank() }?.let { duyuru ->
            item {
                DuyuruBandi(baslik = duyuru.baslik, mesaj = duyuru.mesaj)
            }
        }

        // 2. Vaatler
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min)
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                VaatKutusu(
                    ikon = Icons.Rounded.Verified,
                    baslik = "Analizli",
                    alt = "Şeker ilavesiz ham bal",
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                )
                VaatKutusu(
                    ikon = Icons.Rounded.LocalShipping,
                    baslik = kargoKisaBaslik(durum.katalog.magaza),
                    alt = kargoKisaAlt(durum.katalog.magaza),
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                )
                VaatKutusu(
                    ikon = Icons.Rounded.Shield,
                    baslik = "Güvenli",
                    alt = "iyzico ile ödeme",
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                )
            }
        }

        // Yükleniyor / Hata durumu
        if (durum.yukleniyor && urunler.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(36.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator(color = bal.balKoyu)
                }
            }
        } else if (durum.hataMesaji != null && urunler.isEmpty()) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text(
                            text = durum.hataMesaji,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                        )
                        OutlinedButton(onClick = onYenile) {
                            Icon(Icons.Rounded.Refresh, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Tekrar Dene")
                        }
                    }
                }
            }
        }

        // 3. Tüm Ürünler Vitrin Izgarası
        if (urunler.isNotEmpty()) {
            item {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
                    Text(
                        text = "${cesitSayisiYazi(urunler.size).trBuyuk()} ÇEŞİT, DOĞAL HASAT",
                        style = MaterialTheme.typography.labelSmall,
                        color = bal.balKoyu,
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Hangi bal sizin balınız?",
                        style = MaterialTheme.typography.headlineMedium,
                    )
                    Spacer(Modifier.height(14.dp))

                    val satirlar = urunler.chunked(2)
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        satirlar.forEach { ikili ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                ikili.forEach { urun ->
                                    VitrinUrunKarti(
                                        urun = urun,
                                        onClick = { onUrunSec(urun.id) },
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                                if (ikili.size == 1) {
                                    Spacer(Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }
        }

        // 4. Kovandan Kavanoza Kısa Yolculuk + Hasat Takvimi
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                shape = RoundedCornerShape(24.dp),
                color = bal.kestane,
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = "KOVANDAN KAVANOZA",
                        style = MaterialTheme.typography.labelSmall,
                        color = bal.balAcik,
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Bir kavanoz balın uzun yolculuğu",
                        style = MaterialTheme.typography.titleLarge,
                        color = Color(0xFFFFF4DC),
                    )
                    Spacer(Modifier.height(14.dp))
                    val adimlar = listOf(
                        "1. Mevsimin peşinde kovanlar: narenciye, yayla ve çam ormanları.",
                        "2. Arılar nektarı toplar, doğal enzimlerle balı olgunlaştırır.",
                        "3. Sadece balmumu ile sırlanmış olgun çerçeveler hasat edilir.",
                        "4. Ham bal süzülür; şeker, şurup veya katkı maddesi eklenmez.",
                        "5. Laboratuvar analizinden geçer, korunaklı şekilde paketlenir.",
                    )
                    adimlar.forEach { satir ->
                        Text(
                            text = satir,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFFE4CFAE),
                            modifier = Modifier.padding(vertical = 4.dp),
                        )
                    }
                }
            }
        }

        // 5. Hasat Takvimi
        if (urunler.isNotEmpty()) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text(
                            text = "HASAT TAKVİMİ",
                            style = MaterialTheme.typography.labelSmall,
                            color = bal.balKoyu,
                            fontWeight = FontWeight.Bold,
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Her balın bir mevsimi var",
                            style = MaterialTheme.typography.titleLarge,
                        )
                        Spacer(Modifier.height(14.dp))
                        urunler.forEach { u ->
                            val bas = (u.aylar.getOrNull(0) ?: 1).coerceIn(1, 12)
                            val bit = (u.aylar.getOrNull(1) ?: 12).coerceIn(bas, 12)
                            val renk = parseHexRenk(u.renk, bal.balAltin)
                            Column(modifier = Modifier.padding(vertical = 5.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text(u.ad, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                    Text(u.hasat, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Spacer(Modifier.height(4.dp))
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(10.dp)
                                        .clip(RoundedCornerShape(999.dp))
                                        .background(MaterialTheme.colorScheme.surfaceVariant),
                                ) {
                                    Row(modifier = Modifier.fillMaxSize()) {
                                        if (bas > 1) Spacer(Modifier.weight((bas - 1).toFloat()))
                                        Box(
                                            modifier = Modifier
                                                .weight((bit - bas + 1).toFloat())
                                                .height(10.dp)
                                                .clip(RoundedCornerShape(999.dp))
                                                .background(renk),
                                        )
                                        if (bit < 12) Spacer(Modifier.weight((12 - bit).toFloat()))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // 6. Laboratuvar analiz raporları (katalogdaki "analizler" listesi doluysa görünür)
        if (durum.katalog.analizler.isNotEmpty()) {
            item {
                AnalizKarti(analizler = durum.katalog.analizler)
            }
        }

        // 7. Bize Ulaşın: WhatsApp hatları ve Instagram (dokununca uygulama açılır)
        item {
            IletisimKarti(magaza = durum.katalog.magaza)
        }
    }
}

@Composable
private fun DuyuruBandi(baslik: String, mesaj: String) {
    val bal = LocalBalRenkleri.current
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        shape = RoundedCornerShape(18.dp),
        color = bal.balAcik.copy(alpha = 0.55f),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.Campaign,
                contentDescription = null,
                tint = bal.murekkep,
            )
            Column {
                if (baslik.isNotBlank()) {
                    Text(
                        text = baslik,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = bal.murekkep,
                    )
                }
                if (mesaj.isNotBlank()) {
                    Text(
                        text = mesaj,
                        style = MaterialTheme.typography.bodySmall,
                        color = bal.murekkep,
                    )
                }
            }
        }
    }
}

/** Katalogdaki analiz kaydını tam bağlantıya çevirir. */
private fun analizBaglantisi(kayit: String): String {
    val temiz = kayit.trim()
    return when {
        temiz.startsWith("http://") || temiz.startsWith("https://") -> temiz
        temiz.startsWith("/") -> "https://ozbereketbal.com$temiz"
        else -> "https://ozbereketbal.com/gorseller/$temiz"
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AnalizKarti(analizler: List<String>) {
    val bal = LocalBalRenkleri.current
    val baglantiAcici = LocalUriHandler.current
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(Icons.Rounded.Science, contentDescription = null, tint = bal.balKoyu)
                Text(
                    text = "LABORATUVAR ANALİZLERİ",
                    style = MaterialTheme.typography.labelSmall,
                    color = bal.balKoyu,
                    fontWeight = FontWeight.Bold,
                )
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Analiz raporlarımızı kendiniz inceleyin",
                style = MaterialTheme.typography.titleLarge,
            )
            Spacer(Modifier.height(12.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                analizler.forEachIndexed { idx, kayit ->
                    OutlinedButton(
                        onClick = { runCatching { baglantiAcici.openUri(analizBaglantisi(kayit)) } },
                        modifier = Modifier.heightIn(min = 48.dp),
                    ) {
                        Icon(Icons.Rounded.Description, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Rapor ${idx + 1}")
                    }
                }
            }
        }
    }
}

@Composable
private fun IletisimKarti(magaza: MagazaBilgi) {
    val bal = LocalBalRenkleri.current
    val baglantiAcici = LocalUriHandler.current
    val hatlar = magaza.whatsapp.filter { it.numara.isNotBlank() }.ifEmpty {
        listOf(WhatsAppHat(ad = "WhatsApp Sipariş Hattı", numara = "05522905228"))
    }
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        shape = RoundedCornerShape(24.dp),
        color = bal.kestane,
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                text = "BİZE ULAŞIN",
                style = MaterialTheme.typography.labelSmall,
                color = bal.balAcik,
                fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Sorunuz mu var? Arıcıya doğrudan yazın.",
                style = MaterialTheme.typography.titleLarge,
                color = Color(0xFFFFF4DC),
            )
            Spacer(Modifier.height(14.dp))
            hatlar.forEach { hat ->
                val baglanti = whatsappBaglantisi(hat.numara)
                IletisimSatiri(
                    ikon = Icons.Rounded.ChatBubble,
                    baslik = hat.ad.ifBlank { "WhatsApp Sipariş Hattı" },
                    alt = hat.gorunen.ifBlank { numaraGorunumu(hat.numara) },
                    onClick = {
                        if (baglanti != null) runCatching { baglantiAcici.openUri(baglanti) }
                    },
                )
            }
            val instagram = magaza.instagram.trim().removePrefix("@")
            if (instagram.isNotBlank()) {
                IletisimSatiri(
                    ikon = Icons.Rounded.PhotoCamera,
                    baslik = "Instagram",
                    alt = "@$instagram",
                    onClick = { runCatching { baglantiAcici.openUri("https://instagram.com/$instagram") } },
                )
            }
        }
    }
}

@Composable
private fun IletisimSatiri(
    ikon: androidx.compose.ui.graphics.vector.ImageVector,
    baslik: String,
    alt: String,
    onClick: () -> Unit,
) {
    val bal = LocalBalRenkleri.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(bal.balAltin),
            contentAlignment = Alignment.Center,
        ) {
            Icon(ikon, contentDescription = null, tint = Color(0xFF2B1A0B), modifier = Modifier.size(20.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(baslik, style = MaterialTheme.typography.titleSmall, color = Color(0xFFFFF4DC))
            Text(alt, style = MaterialTheme.typography.bodySmall, color = Color(0xFFE4CFAE))
        }
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
            contentDescription = null,
            tint = bal.balAcik,
            modifier = Modifier.size(18.dp),
        )
    }
}

@Composable
private fun MarkaRozeti(modifier: Modifier = Modifier) {
    val bal = LocalBalRenkleri.current
    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(
                Brush.radialGradient(
                    colors = listOf(Color(0xFFFFFBF0), Color(0xFFF7E3B5)),
                ),
            )
            .border(3.dp, bal.balAltin, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Image(
            painter = painterResource(R.drawable.marka_logo),
            contentDescription = "Öz Bereket Bal logosu",
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
        )
    }
}

@Composable
private fun VaatKutusu(
    ikon: androidx.compose.ui.graphics.vector.ImageVector,
    baslik: String,
    alt: String,
    modifier: Modifier = Modifier,
) {
    val bal = LocalBalRenkleri.current
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, bal.balAltin.copy(alpha = 0.22f)),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(bal.balAltin.copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = ikon,
                    contentDescription = null,
                    tint = bal.balKoyu,
                    modifier = Modifier.size(20.dp),
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = baslik,
                style = MaterialTheme.typography.titleSmall,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = alt,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun VitrinUrunKarti(
    urun: Urun,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val bal = LocalBalRenkleri.current
    val ilk = urun.boyutlar.firstOrNull()
    val fiyatYazi = ilk?.fiyat?.let { SepetHesaplayici.tlBicimle(it) } ?: "Fiyat için yazın"
    val cokBoy = urun.boyutlar.size > 1

    Card(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(0.86f)
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center,
            ) {
                if (urun.gorselUrl != null) {
                    BalGorsel(
                        model = urun.gorselUrl,
                        contentDescription = urun.ad,
                        modifier = Modifier.fillMaxSize(),
                    )
                } else {
                    BalKavanozuAnimasyonu(
                        doluluk = 0.82f,
                        balRenk = parseHexRenk(urun.renk, bal.balAltin),
                        balAcikRenk = parseHexRenk(urun.renkAcik, bal.balAcik),
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(14.dp),
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = urun.ad,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = urun.kisa,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.height(34.dp),
            )
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = if (cokBoy && ilk != null) {
                        "${SepetHesaplayici.gramBicimle(ilk.gram)} – ${SepetHesaplayici.gramBicimle(urun.boyutlar.last().gram)}"
                    } else {
                        ilk?.let { SepetHesaplayici.gramBicimle(it.gram) }.orEmpty()
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = bal.balKoyu,
                )
                Text(
                    text = if (cokBoy) "$fiyatYazi'dan" else fiyatYazi,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}

fun parseHexRenk(hex: String, yedek: Color): Color {
    return runCatching {
        Color(android.graphics.Color.parseColor(hex))
    }.getOrDefault(yedek)
}

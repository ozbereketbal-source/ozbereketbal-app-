package com.ozbereketbal.uygulama.ekran

import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.LazyListState
import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.ozbereketbal.paylasilan.islem.SepetHesaplayici
import com.ozbereketbal.paylasilan.model.TeslimatBilgisi
import com.ozbereketbal.uygulama.OzbereketbalUygulama
import com.ozbereketbal.uygulama.durum.BalUiDurumu
import com.ozbereketbal.uygulama.efekt.BalDamlasiButon
import com.ozbereketbal.uygulama.efekt.BalKavanozuAnimasyonu
import com.ozbereketbal.uygulama.efekt.BalGorsel
import com.ozbereketbal.uygulama.tema.LocalBalRenkleri

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SepetEkran(
    durum: BalUiDurumu,
    onAdetDegistir: (String, Int, Int) -> Unit,
    onSil: (String, Int) -> Unit,
    onKuponDegistir: (String) -> Unit,
    onKuponDogrula: () -> Unit,
    onTeslimatGuncelle: (TeslimatBilgisi) -> Unit,
    onSozlesmeOnay: (Boolean) -> Unit,
    onIyzicoOdemeBaslat: () -> Unit,
    onOdemeKapat: (String?) -> Unit,
    onTakipYenile: () -> Unit,
    onMusteriBildirim: (Boolean) -> Unit,
    onAdminBildirim: (Boolean) -> Unit,
    onAdminGiris: (String) -> Unit,
    onAdminCikis: () -> Unit,
    onArkaPlanSimdi: () -> Unit,
    onDinamikRenkDegistir: (Boolean) -> Unit,
    onBallaraGit: () -> Unit,
    modifier: Modifier = Modifier,
    listeDurumu: LazyListState = rememberLazyListState(),
) {
    val bal = LocalBalRenkleri.current
    val ozet = durum.sepetOzeti
    val context = LocalContext.current
    val app = context.applicationContext as OzbereketbalUygulama
    var izinVar by remember { mutableStateOf(app.bildirimYoneticisi.izinVarMi()) }
    val izinIsteyici = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { kabul ->
        izinVar = kabul
        if (kabul) onArkaPlanSimdi()
    }
    var adminSifre by remember { mutableStateOf("") }
    val baglantiAcici = LocalUriHandler.current
    // Yönetici alanı müşterilere görünmez: "Bildirim Ayarları" başlığına 7 kez dokununca açılır.
    var gizliDokunma by remember { mutableIntStateOf(0) }
    var yoneticiAlaniAcik by rememberSaveable { mutableStateOf(false) }
    val yoneticiGorunur = yoneticiAlaniAcik || durum.adminGirisli

    LazyColumn(
        state = listeDurumu,
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // 1. Sepet Başlık + Dolan Bal Kavanozu İlerlemesi
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    val esik = durum.katalog.magaza.ucretsizKargoEsigi ?: 2500.0
                    val doluluk = if (ozet.satirlar.isEmpty()) 0.08f
                    else (ozet.araToplam / esik).toFloat().coerceIn(0.18f, 0.94f)

                    BalKavanozuAnimasyonu(
                        doluluk = doluluk,
                        balRenk = bal.balAltin,
                        balAcikRenk = bal.balAcik,
                        modifier = Modifier.size(width = 72.dp, height = 88.dp),
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (ozet.satirlar.isEmpty()) "Sepetiniz Şimdilik Boş" else "Sepetiniz (${durum.toplamSepetAdedi} ürün)",
                            style = MaterialTheme.typography.titleLarge,
                        )
                        Spacer(Modifier.height(4.dp))
                        val kalan = ozet.ucretsizKargoKalan
                        Text(
                            text = when {
                                ozet.satirlar.isEmpty() -> "Doğal ham ballarımızı ekleyerek kavanozu doldurun."
                                kalan != null && kalan > 0 -> "${SepetHesaplayici.tlBicimle(kalan)} daha ekleyin, kargo ücretsiz olsun."
                                else -> "Tebrikler! Kargonuz ücretsiz."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        if (ozet.satirlar.isNotEmpty()) {
                            Spacer(Modifier.height(8.dp))
                            LinearProgressIndicator(
                                progress = { (ozet.araToplam / esik).toFloat().coerceIn(0f, 1f) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(999.dp)),
                                color = bal.balAltin,
                                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                            )
                        }
                    }
                }
            }
        }

        // 2. Sepet Kalemleri veya Boş Sepet Çağrısı
        if (ozet.satirlar.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text("Kavanoz boş kaldı.", style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(10.dp))
                        BalDamlasiButon(onClick = onBallaraGit) {
                            Text("Balları İncele")
                        }
                    }
                }
            }
        } else {
            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        ozet.satirlar.forEachIndexed { idx, s ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(64.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(MaterialTheme.colorScheme.surfaceVariant),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    if (s.gorselUrl != null) {
                                        BalGorsel(
                                            model = s.gorselUrl,
                                            contentDescription = s.urun.ad,
                                            modifier = Modifier.fillMaxSize(),
                                        )
                                    } else {
                                        BalKavanozuAnimasyonu(
                                            doluluk = 0.8f,
                                            balRenk = parseHexRenk(s.urun.renk, bal.balAltin),
                                            modifier = Modifier.size(44.dp),
                                        )
                                    }
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(s.urun.tamAd, style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        text = "${SepetHesaplayici.gramBicimle(s.kalem.gram)} · ${SepetHesaplayici.tlBicimle(s.birimFiyat)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        IconButton(
                                            onClick = { onAdetDegistir(s.kalem.urunId, s.kalem.gram, s.kalem.adet - 1) },
                                            modifier = Modifier.size(48.dp),
                                        ) {
                                            Icon(Icons.Rounded.Remove, contentDescription = "Adet azalt")
                                        }
                                        Text(
                                            text = s.kalem.adet.toString(),
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                        )
                                        IconButton(
                                            onClick = { onAdetDegistir(s.kalem.urunId, s.kalem.gram, s.kalem.adet + 1) },
                                            modifier = Modifier.size(48.dp),
                                        ) {
                                            Icon(Icons.Rounded.Add, contentDescription = "Adet artır")
                                        }
                                    }
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = SepetHesaplayici.tlBicimle(s.tutar),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                    )
                                    IconButton(
                                        onClick = { onSil(s.kalem.urunId, s.kalem.gram) },
                                        modifier = Modifier.size(48.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.DeleteOutline,
                                            contentDescription = "Ürünü kaldır",
                                            tint = MaterialTheme.colorScheme.error,
                                        )
                                    }
                                }
                            }
                            if (idx < ozet.satirlar.lastIndex) HorizontalDivider()
                        }
                    }
                }
            }

            // 3. Kupon, Özet ve Sadece iyzico ile Öde
            item {
                val t = durum.teslimat
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text("Kupon & Teslimat", style = MaterialTheme.typography.titleLarge)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            OutlinedTextField(
                                value = durum.kuponKod,
                                onValueChange = onKuponDegistir,
                                label = { Text("Kupon Kodu") },
                                placeholder = { Text("BAL-...") },
                                singleLine = true,
                                modifier = Modifier.weight(1f),
                            )
                            OutlinedButton(
                                onClick = onKuponDogrula,
                                modifier = Modifier.height(54.dp),
                            ) {
                                Text("Uygula")
                            }
                        }
                        if (durum.kuponHata != null) {
                            Text(
                                text = durum.kuponHata,
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodySmall,
                            )
                        }

                        HorizontalDivider()
                        OzetSatir("Ara toplam", SepetHesaplayici.tlBicimle(ozet.araToplam))
                        OzetSatir(
                            "Kargo ücreti",
                            ozet.kargoUcreti?.let { if (it == 0.0) "Ücretsiz" else SepetHesaplayici.tlBicimle(it) } ?: "Bilgilendirilir",
                        )
                        if (ozet.indirimTl > 0) {
                            OzetSatir("Kupon (${durum.kuponKod})", "−${SepetHesaplayici.tlBicimle(ozet.indirimTl)}")
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text("Toplam (KDV dahil)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(
                                text = SepetHesaplayici.tlBicimle(ozet.genelToplam),
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.ExtraBold,
                            )
                        }

                        HorizontalDivider()
                        Text("Teslimat Adresi", style = MaterialTheme.typography.titleMedium)

                        OutlinedTextField(
                            value = t.ad,
                            onValueChange = { onTeslimatGuncelle(t.copy(ad = it)) },
                            label = { Text("Ad Soyad") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        OutlinedTextField(
                            value = t.telefon,
                            onValueChange = { onTeslimatGuncelle(t.copy(telefon = it)) },
                            label = { Text("Telefon (05xx...)") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            modifier = Modifier.fillMaxWidth(),
                        )
                        OutlinedTextField(
                            value = t.eposta,
                            onValueChange = { onTeslimatGuncelle(t.copy(eposta = it)) },
                            label = { Text("E-posta") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            modifier = Modifier.fillMaxWidth(),
                        )
                        OutlinedTextField(
                            value = t.il,
                            onValueChange = { onTeslimatGuncelle(t.copy(il = it)) },
                            label = { Text("İl / İlçe") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        OutlinedTextField(
                            value = t.adres,
                            onValueChange = { onTeslimatGuncelle(t.copy(adres = it)) },
                            label = { Text("Açık Adres") },
                            minLines = 2,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        OutlinedTextField(
                            value = t.not,
                            onValueChange = { onTeslimatGuncelle(t.copy(not = it)) },
                            label = { Text("Sipariş Notu (isteğe bağlı)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                        )

                        // Yasal onay: ödeme öncesi sözleşme ve bilgilendirme metinleri
                        val magaza = durum.katalog.magaza
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(modifier = Modifier.padding(start = 4.dp, end = 10.dp, top = 4.dp, bottom = 8.dp)) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onSozlesmeOnay(!durum.sozlesmeOnayli) },
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Checkbox(
                                        checked = durum.sozlesmeOnayli,
                                        onCheckedChange = onSozlesmeOnay,
                                    )
                                    Text(
                                        text = "Satış sözleşmesini, ön bilgilendirme ve teslimat/iade koşullarını okudum, onaylıyorum. " +
                                            "KVKK aydınlatma metnini okudum.",
                                        style = MaterialTheme.typography.bodySmall,
                                    )
                                }
                                FlowRow(
                                    modifier = Modifier.padding(start = 8.dp),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    listOf(
                                        "Ön Bilgilendirme Formu" to magaza.onBilgilendirmeUrl,
                                        "Satış Sözleşmesi" to magaza.sozlesmeUrl,
                                        "Teslimat ve İade" to magaza.teslimatIadeUrl,
                                        "KVKK Aydınlatma Metni" to magaza.kvkkUrl,
                                    ).filter { it.second.isNotBlank() }.forEach { (etiket, adres) ->
                                        TextButton(onClick = { runCatching { baglantiAcici.openUri(adres) } }) {
                                            Text(etiket, style = MaterialTheme.typography.labelMedium)
                                        }
                                    }
                                }
                            }
                        }

                        if (durum.odemeHatasi != null) {
                            Text(
                                text = durum.odemeHatasi,
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodySmall,
                            )
                        }

                        // SADECE iyzico ile Öde
                        BalDamlasiButon(
                            onClick = onIyzicoOdemeBaslat,
                            enabled = !durum.odemeYukleniyor,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            if (durum.odemeYukleniyor) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp,
                                    color = Color(0xFF2B1A0B),
                                )
                                Spacer(Modifier.width(10.dp))
                            } else {
                                Icon(Icons.Rounded.Lock, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                            }
                            Text("Güvenli Öde · ${SepetHesaplayici.tlBicimle(ozet.genelToplam)}")
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Shield,
                                contentDescription = null,
                                tint = bal.balKoyu,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = "Ödemeniz iyzico güvencesiyle, kart bilgileriniz bizde saklanmadan alınır.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }

        // 4. Takip Edilen Siparişler
        if (durum.takipSiparisler.isNotEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.AutoMirrored.Rounded.ReceiptLong, contentDescription = null, tint = bal.balKoyu)
                                Text("Siparişlerim", style = MaterialTheme.typography.titleLarge)
                            }
                            TextButton(onClick = onTakipYenile) {
                                Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Yenile")
                            }
                        }
                        durum.takipSiparisler.forEach { s ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                    ) {
                                        Text(s.durumEtiket, fontWeight = FontWeight.Bold, color = bal.balKoyu)
                                        Text(SepetHesaplayici.kurusTlBicimle(s.kurus), fontWeight = FontWeight.Bold)
                                    }
                                    Text(
                                        text = "Kod: ${s.paymentId.ifBlank { s.konusma }}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 5. Bildirimler, Arka Plan Servisi, Tema ve Yönetici (Admin) Modu
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                        ) {
                            gizliDokunma++
                            if (gizliDokunma >= 7) yoneticiAlaniAcik = true
                        },
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(Icons.Rounded.NotificationsActive, contentDescription = null, tint = bal.balKoyu)
                        Text("Bildirim Ayarları", style = MaterialTheme.typography.titleLarge)
                    }

                    if (!izinVar && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        OutlinedButton(
                            onClick = { izinIsteyici.launch(Manifest.permission.POST_NOTIFICATIONS) },
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text("Bildirim İznini Etkinleştir")
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Müşteri Sipariş Bildirimleri", style = MaterialTheme.typography.titleSmall)
                            Text("Sipariş durumu ve kampanyalarda bildirim al", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(checked = durum.musteriBildirimAcik, onCheckedChange = onMusteriBildirim)
                    }

                    if (yoneticiGorunur) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(Icons.Rounded.Palette, contentDescription = null, tint = bal.balKoyu)
                                Column {
                                    Text("Material You Dinamik Renk", style = MaterialTheme.typography.titleSmall)
                                    Text("Duvar kağıdı tonlarını bal temasıyla harmanla", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                            Switch(checked = durum.dinamikMaterialYou, onCheckedChange = onDinamikRenkDegistir)
                        }

                        OutlinedButton(
                            onClick = onArkaPlanSimdi,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Arka Plan Kontrolünü Şimdi Çalıştır")
                        }

                        HorizontalDivider()

                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Rounded.AdminPanelSettings, contentDescription = null, tint = bal.balKoyu)
                            Text("Yönetici (Admin) Bildirimleri", style = MaterialTheme.typography.titleMedium)
                        }

                        if (!durum.adminGirisli) {
                            OutlinedTextField(
                                value = adminSifre,
                                onValueChange = { adminSifre = it },
                                label = { Text("Panel Şifresi") },
                                visualTransformation = PasswordVisualTransformation(),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                            )
                            if (durum.adminHata != null) {
                                Text(
                                    text = durum.adminHata,
                                    color = MaterialTheme.colorScheme.error,
                                    style = MaterialTheme.typography.bodySmall,
                                )
                            }
                            OutlinedButton(
                                onClick = {
                                    onAdminGiris(adminSifre)
                                    adminSifre = ""
                                },
                                enabled = !durum.adminYukleniyor && adminSifre.isNotBlank(),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text("Yönetici Girişi Yap")
                            }
                        } else {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text("Yeni & Ödenen Sipariş Bildirimleri", style = MaterialTheme.typography.bodyMedium)
                                Switch(checked = durum.adminBildirimAcik, onCheckedChange = onAdminBildirim)
                            }
                            durum.adminOzet?.let { o ->
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = bal.kagitIki,
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                    ) {
                                        Text("Ödenen: ${o.odendi}", fontWeight = FontWeight.Bold)
                                        Text("Bekleyen: ${o.bekliyor}")
                                        Text("Ciro: ${SepetHesaplayici.kurusTlBicimle(o.ciroKurus)}", fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                            durum.adminBildirimleri.take(5).forEach { b ->
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Column(modifier = Modifier.padding(10.dp)) {
                                        Text(b.baslik, style = MaterialTheme.typography.labelLarge)
                                        Text(b.mesaj, style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                            }
                            TextButton(onClick = onAdminCikis) {
                                Text("Yönetici Çıkışı Yap", color = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }
        }
    }

    durum.aktifOdemeOturumu?.let { oturum ->
        IyzicoOdemeDialog(
            oturum = oturum,
            onTamamlandi = onOdemeKapat,
        )
    }
}

@Composable
private fun OzetSatir(sol: String, sag: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(sol, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(sag, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
    }
}

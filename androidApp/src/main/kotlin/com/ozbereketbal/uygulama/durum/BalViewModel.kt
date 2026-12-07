package com.ozbereketbal.uygulama.durum

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.ozbereketbal.paylasilan.islem.ArkaPlanSenkronizasyonu
import com.ozbereketbal.paylasilan.islem.SepetHesaplayici
import com.ozbereketbal.paylasilan.model.AdminOzet
import com.ozbereketbal.paylasilan.model.BildirimOlayi
import com.ozbereketbal.paylasilan.model.KatalogYaniti
import com.ozbereketbal.paylasilan.model.KuponYaniti
import com.ozbereketbal.paylasilan.model.OdemeBaslatIstek
import com.ozbereketbal.paylasilan.model.OdemeBaslatYaniti
import com.ozbereketbal.paylasilan.model.OdemeKalemiIstek
import com.ozbereketbal.paylasilan.model.SepetKalemi
import com.ozbereketbal.paylasilan.model.SepetOzeti
import com.ozbereketbal.paylasilan.model.SiparisDurumu
import com.ozbereketbal.paylasilan.model.SohbetMesaji
import com.ozbereketbal.paylasilan.model.TeslimatBilgisi
import com.ozbereketbal.uygulama.OzbereketbalUygulama
import com.ozbereketbal.uygulama.altyapi.ServisYoneticisi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class AnaSekme(val etiket: String, val anahtar: String) {
    VITRIN("Vitrin", "vitrin"),
    BALLAR("Ballar", "ballar"),
    FIRSATLAR("Fırsatlar", "firsatlar"),
    SEPET("Sepet", "sepet"),
}

data class BalUiDurumu(
    val aktifSekme: AnaSekme = AnaSekme.VITRIN,
    val seciliUrunId: String? = null,
    val urunOdakIstegi: Int = 0,
    val yukleniyor: Boolean = true,
    val katalog: KatalogYaniti = KatalogYaniti(),
    val hataMesaji: String? = null,
    val sepetKalemleri: List<SepetKalemi> = emptyList(),
    val sepetOzeti: SepetOzeti = SepetOzeti(emptyList(), 0.0, 0.0, 0.0, 0.0, null),
    val teslimat: TeslimatBilgisi = TeslimatBilgisi(),
    val kuponKod: String = "",
    val kuponTl: Int = 0,
    val sozlesmeOnayli: Boolean = false,
    val kuponHata: String? = null,
    val carkYaniti: KuponYaniti = KuponYaniti(),
    val carkCevriliyor: Boolean = false,
    val odemeYukleniyor: Boolean = false,
    val aktifOdemeOturumu: OdemeBaslatYaniti? = null,
    val odemeHatasi: String? = null,
    val takipSiparisler: List<SiparisDurumu> = emptyList(),
    val sohbetMesajlari: List<SohbetMesaji> = listOf(
        SohbetMesaji(
            rol = "model",
            metin = "Merhaba! Ben Öz Bereket Bal'ın arıcı asistanıyım. Ballarımız, gramajlar veya siparişiniz hakkında dilediğinizi sorabilirsiniz.",
        ),
    ),
    val sohbetYaziyor: Boolean = false,
    val musteriBildirimAcik: Boolean = true,
    val adminGirisli: Boolean = false,
    val adminBildirimAcik: Boolean = true,
    val adminYukleniyor: Boolean = false,
    val adminHata: String? = null,
    val adminOzet: AdminOzet? = null,
    val adminBildirimleri: List<BildirimOlayi> = emptyList(),
    val dinamikMaterialYou: Boolean = false,
    val anlikUyari: String? = null,
    val balSicramaSayaci: Int = 0,
) {
    val toplamSepetAdedi: Int get() = sepetKalemleri.sumOf { it.adet }
}

private const val SOZLESME_UYARISI =
    "Ödemeye geçmek için sözleşme ve bilgilendirme metinlerini onaylayın."

class BalViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as OzbereketbalUygulama
    private val depo = app.yerelDepo
    private val istemci = app.apiIstemcisi
    private val cihazId = depo.cihazIdAlVeyaUret()

    private val _durum = MutableStateFlow(
        BalUiDurumu(
            katalog = depo.katalogOnbellekOku() ?: KatalogYaniti(),
            sepetKalemleri = depo.sepetOku(),
            teslimat = depo.teslimatOku(),
            kuponKod = depo.kuponKodOku(),
            musteriBildirimAcik = depo.musteriBildirimAcik(),
            adminGirisli = depo.adminJetonOku().isNotBlank(),
            adminBildirimAcik = depo.adminBildirimAcik(),
        ),
    )
    val durum: StateFlow<BalUiDurumu> = _durum.asStateFlow()

    init {
        sepetiYenidenHesapla()
        katalogYenile()
        carkDurumunuCek()
        takipSiparisleriYenile()
        if (depo.adminJetonOku().isNotBlank()) {
            adminAkisiniYenile()
        }
        cihaziSunucuyaKaydet()
    }

    fun sekmeSec(sekme: AnaSekme, urunId: String? = null) {
        _durum.update {
            it.copy(
                aktifSekme = sekme,
                seciliUrunId = urunId ?: it.seciliUrunId,
                urunOdakIstegi = if (urunId != null) it.urunOdakIstegi + 1 else it.urunOdakIstegi,
            )
        }
    }

    fun hedefSekmeYonlendir(anahtar: String?) {
        val hedef = AnaSekme.entries.firstOrNull { it.anahtar == anahtar } ?: return
        _durum.update { it.copy(aktifSekme = hedef) }
    }

    fun uyariTemizle() {
        _durum.update { it.copy(anlikUyari = null) }
    }

    fun dinamikRenkDegistir(acik: Boolean) {
        _durum.update { it.copy(dinamikMaterialYou = acik) }
    }

    fun katalogYenile() {
        viewModelScope.launch {
            _durum.update { it.copy(yukleniyor = it.katalog.urunler.isEmpty(), hataMesaji = null) }
            runCatching { istemci.katalogGetir() }
                .onSuccess { yeni ->
                    depo.katalogOnbellekKaydet(yeni)
                    _durum.update { it.copy(katalog = yeni, yukleniyor = false, hataMesaji = null) }
                    sepetiYenidenHesapla()
                    if (_durum.value.kuponKod.isNotBlank()) {
                        kuponDogrula(_durum.value.kuponKod)
                    }
                }
                .onFailure { hata ->
                    _durum.update {
                        it.copy(
                            yukleniyor = false,
                            hataMesaji = if (it.katalog.urunler.isEmpty()) hata.message ?: "Bağlantı kurulamadı." else null,
                        )
                    }
                }
        }
    }

    private fun sepetiYenidenHesapla() {
        val d = _durum.value
        val ozet = SepetHesaplayici.hesapla(
            kalemler = d.sepetKalemleri,
            urunler = d.katalog.urunler,
            magaza = d.katalog.magaza,
            kuponTl = if (d.kuponHata == null) d.kuponTl else 0,
        )
        _durum.update { it.copy(sepetOzeti = ozet) }
    }

    fun sepeteEkle(urunId: String, gram: Int, adet: Int = 1) {
        val mevcut = _durum.value.sepetKalemleri.toMutableList()
        val idx = mevcut.indexOfFirst { it.urunId == urunId && it.gram == gram }
        if (idx >= 0) {
            val guncelAdet = (mevcut[idx].adet + adet).coerceAtMost(50)
            mevcut[idx] = mevcut[idx].copy(adet = guncelAdet)
        } else {
            mevcut.add(SepetKalemi(urunId, gram, adet.coerceIn(1, 50)))
        }
        depo.sepetKaydet(mevcut)
        val urunAd = _durum.value.katalog.urunler.firstOrNull { it.id == urunId }?.ad ?: "Bal"
        _durum.update {
            it.copy(
                sepetKalemleri = mevcut,
                anlikUyari = "$urunAd (${SepetHesaplayici.gramBicimle(gram)}) sepete eklendi",
                balSicramaSayaci = it.balSicramaSayaci + 1,
            )
        }
        sepetiYenidenHesapla()
    }

    fun sepetAdetDegistir(urunId: String, gram: Int, yeniAdet: Int) {
        val guncel = _durum.value.sepetKalemleri.mapNotNull { k ->
            if (k.urunId == urunId && k.gram == gram) {
                if (yeniAdet <= 0) null else k.copy(adet = yeniAdet.coerceAtMost(50))
            } else k
        }
        depo.sepetKaydet(guncel)
        _durum.update { it.copy(sepetKalemleri = guncel) }
        sepetiYenidenHesapla()
    }

    fun sepetSil(urunId: String, gram: Int) {
        sepetAdetDegistir(urunId, gram, 0)
    }

    fun sozlesmeOnayla(onay: Boolean) {
        _durum.update {
            it.copy(
                sozlesmeOnayli = onay,
                odemeHatasi = if (onay && it.odemeHatasi == SOZLESME_UYARISI) null else it.odemeHatasi,
            )
        }
    }

    fun teslimatGuncelle(bilgi: TeslimatBilgisi) {
        depo.teslimatKaydet(bilgi)
        _durum.update { it.copy(teslimat = bilgi) }
    }

    fun carkDurumunuCek() {
        viewModelScope.launch {
            runCatching { istemci.kuponBak(cihazId) }
                .onSuccess { y ->
                    _durum.update {
                        it.copy(
                            carkYaniti = y,
                            kuponKod = if (it.kuponKod.isBlank() && y.kod.isNotBlank()) y.kod else it.kuponKod,
                            kuponTl = if (it.kuponKod.isBlank() && y.kod.isNotBlank()) y.tl else it.kuponTl,
                        )
                    }
                    if (y.kod.isNotBlank() && depo.kuponKodOku().isBlank()) {
                        depo.kuponKodKaydet(y.kod)
                    }
                    sepetiYenidenHesapla()
                }
        }
    }

    fun carkCevir(onucTamamlandi: (KuponYaniti) -> Unit) {
        if (_durum.value.carkCevriliyor) return
        viewModelScope.launch {
            _durum.update { it.copy(carkCevriliyor = true, kuponHata = null) }
            runCatching { istemci.kuponCevir(cihazId) }
                .onSuccess { y ->
                    if (y.kod.isNotBlank()) {
                        depo.kuponKodKaydet(y.kod)
                    }
                    _durum.update {
                        it.copy(
                            carkCevriliyor = false,
                            carkYaniti = y,
                            kuponKod = y.kod,
                            kuponTl = y.tl,
                            kuponHata = null,
                        )
                    }
                    sepetiYenidenHesapla()
                    onucTamamlandi(y)
                }
                .onFailure { hata ->
                    _durum.update {
                        it.copy(
                            carkCevriliyor = false,
                            anlikUyari = hata.message ?: "Çark şu an çevrilemedi.",
                        )
                    }
                }
        }
    }

    fun kuponKoduGuncelle(yeniKod: String) {
        val temiz = yeniKod.trim().uppercase()
        if (temiz.isBlank()) {
            depo.kuponKodSil()
            _durum.update { it.copy(kuponKod = "", kuponTl = 0, kuponHata = null) }
            sepetiYenidenHesapla()
        } else {
            _durum.update { it.copy(kuponKod = temiz) }
        }
    }

    fun kuponDogrula(kod: String = _durum.value.kuponKod) {
        val temiz = kod.trim().uppercase()
        if (temiz.isBlank()) {
            depo.kuponKodSil()
            _durum.update { it.copy(kuponKod = "", kuponTl = 0, kuponHata = null) }
            sepetiYenidenHesapla()
            return
        }
        viewModelScope.launch {
            runCatching { istemci.kuponDogrula(temiz) }
                .onSuccess { y ->
                    depo.kuponKodKaydet(y.kod)
                    _durum.update {
                        it.copy(
                            kuponKod = y.kod,
                            kuponTl = y.tl,
                            kuponHata = null,
                            anlikUyari = "${y.kod} kuponu uygulandı (${y.tl} TL indirim)",
                        )
                    }
                    sepetiYenidenHesapla()
                }
                .onFailure { hata ->
                    _durum.update {
                        it.copy(
                            kuponTl = 0,
                            kuponHata = hata.message ?: "Kupon geçersiz.",
                        )
                    }
                    sepetiYenidenHesapla()
                }
        }
    }

    fun iyzicoIleOdemeBaslat() {
        val d = _durum.value
        if (d.odemeYukleniyor || d.sepetOzeti.satirlar.isEmpty()) return
        val t = d.teslimat
        val eksik = buildList {
            if (t.ad.trim().length < 3) add("ad soyad")
            if (t.telefon.filter { it.isDigit() }.length < 10) add("telefon")
            if (!t.eposta.contains("@") || !t.eposta.contains(".")) add("e-posta")
            if (t.il.trim().length < 2) add("il/ilçe")
            if (t.adres.trim().length < 10) add("açık adres")
        }
        if (eksik.isNotEmpty()) {
            _durum.update { it.copy(odemeHatasi = "Eksik teslimat bilgisi: ${eksik.joinToString(", ")}") }
            return
        }
        if (!d.sozlesmeOnayli) {
            _durum.update { it.copy(odemeHatasi = SOZLESME_UYARISI) }
            return
        }

        viewModelScope.launch {
            _durum.update { it.copy(odemeYukleniyor = true, odemeHatasi = null) }
            val istek = OdemeBaslatIstek(
                ad = t.ad.trim(),
                telefon = t.telefon.trim(),
                eposta = t.eposta.trim(),
                il = t.il.trim(),
                adres = t.adres.trim(),
                not = t.not.trim(),
                kupon = if (d.kuponHata == null && d.kuponTl > 0) d.kuponKod else "",
                cihazId = cihazId,
                kalemler = d.sepetOzeti.satirlar.map {
                    OdemeKalemiIstek(id = it.kalem.urunId, gram = it.kalem.gram, adet = it.kalem.adet)
                },
                sozlesmeOnay = true,
            )
            runCatching { istemci.odemeBaslat(istek) }
                .onSuccess { yanit ->
                    depo.takipSiparisEkle(yanit.konusma)
                    cihaziSunucuyaKaydet()
                    ServisYoneticisi.aktifOdemeIzlemeyiBaslat(app)
                    _durum.update {
                        it.copy(
                            odemeYukleniyor = false,
                            aktifOdemeOturumu = yanit,
                            odemeHatasi = null,
                        )
                    }
                    takipSiparisleriYenile()
                }
                .onFailure { hata ->
                    _durum.update {
                        it.copy(
                            odemeYukleniyor = false,
                            odemeHatasi = hata.message ?: "iyzico ile Öde başlatılamadı.",
                        )
                    }
                }
        }
    }

    fun odemePenceresiniKapat(konusma: String?) {
        _durum.update { it.copy(aktifOdemeOturumu = null) }
        if (!konusma.isNullOrBlank()) {
            viewModelScope.launch {
                runCatching { istemci.siparisDurumlariGetir(listOf(konusma)) }
                    .onSuccess { y ->
                        val siparis = y.siparisler.firstOrNull()
                        if (siparis != null && (siparis.durum == "odendi" || siparis.durum == "inceleniyor")) {
                            depo.sepetKaydet(emptyList())
                            depo.kuponKodSil()
                            _durum.update {
                                it.copy(
                                    sepetKalemleri = emptyList(),
                                    kuponKod = "",
                                    kuponTl = 0,
                                    kuponHata = null,
                                    sozlesmeOnayli = false,
                                    anlikUyari = if (siparis.durum == "odendi") {
                                        "Ödemeniz iyzico ile alındı! Ref: ${siparis.paymentId.ifBlank { siparis.konusma }}"
                                    } else {
                                        "Ödemeniz banka incelemesinde."
                                    },
                                )
                            }
                            sepetiYenidenHesapla()
                        }
                        takipSiparisleriYenile()
                        arkaPlanSimdiCalistir()
                    }
            }
        }
    }

    fun takipSiparisleriYenile() {
        val kodlar = depo.takipSiparislerOku()
        if (kodlar.isEmpty()) return
        viewModelScope.launch {
            runCatching { istemci.siparisDurumlariGetir(kodlar) }
                .onSuccess { y ->
                    _durum.update { it.copy(takipSiparisler = y.siparisler) }
                }
        }
    }

    fun ariciyaSorGonder(metin: String) {
        val temiz = metin.trim().take(600)
        if (temiz.isBlank() || _durum.value.sohbetYaziyor) return
        val yeniListe = _durum.value.sohbetMesajlari + SohbetMesaji("user", temiz)
        _durum.update { it.copy(sohbetMesajlari = yeniListe, sohbetYaziyor = true) }
        viewModelScope.launch {
            runCatching { istemci.ariciyaSor(yeniListe) }
                .onSuccess { cevap ->
                    _durum.update {
                        it.copy(
                            sohbetMesajlari = it.sohbetMesajlari + SohbetMesaji("model", cevap),
                            sohbetYaziyor = false,
                        )
                    }
                }
                .onFailure { hata ->
                    _durum.update {
                        it.copy(
                            sohbetMesajlari = it.sohbetMesajlari + SohbetMesaji(
                                "model",
                                hata.message ?: "Şu an yanıt veremiyorum. Sipariş için WhatsApp: 0552 290 52 28",
                            ),
                            sohbetYaziyor = false,
                        )
                    }
                }
        }
    }

    fun musteriBildirimAyarla(acik: Boolean) {
        depo.musteriBildirimAyarla(acik)
        _durum.update { it.copy(musteriBildirimAcik = acik) }
        cihaziSunucuyaKaydet()
    }

    fun adminBildirimAyarla(acik: Boolean) {
        depo.adminBildirimAyarla(acik)
        _durum.update { it.copy(adminBildirimAcik = acik) }
        cihaziSunucuyaKaydet()
    }

    fun adminGirisYap(sifre: String) {
        if (sifre.isBlank() || _durum.value.adminYukleniyor) return
        viewModelScope.launch {
            _durum.update { it.copy(adminYukleniyor = true, adminHata = null) }
            runCatching { istemci.adminGiris(sifre, cihazId) }
                .onSuccess { yanit ->
                    depo.adminJetonKaydet(yanit.jeton)
                    _durum.update {
                        it.copy(
                            adminGirisli = true,
                            adminYukleniyor = false,
                            adminHata = null,
                            anlikUyari = "Yönetici bildirimleri etkinleştirildi",
                        )
                    }
                    cihaziSunucuyaKaydet()
                    adminAkisiniYenile()
                    arkaPlanSimdiCalistir()
                }
                .onFailure { hata ->
                    _durum.update {
                        it.copy(
                            adminYukleniyor = false,
                            adminHata = hata.message ?: "Giriş başarısız.",
                        )
                    }
                }
        }
    }

    fun adminCikisYap() {
        val jeton = depo.adminJetonOku()
        depo.adminJetonSil()
        _durum.update {
            it.copy(
                adminGirisli = false,
                adminOzet = null,
                adminBildirimleri = emptyList(),
                anlikUyari = "Yönetici oturumu kapatıldı",
            )
        }
        viewModelScope.launch {
            istemci.adminCikis(jeton)
            cihaziSunucuyaKaydet()
        }
    }

    fun adminAkisiniYenile() {
        val jeton = depo.adminJetonOku()
        if (jeton.isBlank()) return
        viewModelScope.launch {
            runCatching {
                istemci.bildirimleriGetir(
                    rol = "admin",
                    takipSiparisler = emptyList(),
                    sonZaman = "",
                    adminJeton = jeton,
                )
            }.onSuccess { akis ->
                _durum.update {
                    it.copy(
                        adminOzet = akis.ozet,
                        adminBildirimleri = akis.bildirimler,
                    )
                }
            }.onFailure {
                // Oturum süresi dolduysa temizle
                if (it.message?.contains("giriş", ignoreCase = true) == true) {
                    depo.adminJetonSil()
                    _durum.update { d -> d.copy(adminGirisli = false) }
                }
            }
        }
    }

    fun arkaPlanSimdiCalistir() {
        ServisYoneticisi.simdiCalistir(app)
        viewModelScope.launch {
            val senkron = ArkaPlanSenkronizasyonu(istemci, depo, app.bildirimYoneticisi)
            val sonuc = runCatching { senkron.senkronizeEt() }.getOrNull()
            if (sonuc != null) {
                _durum.update {
                    it.copy(
                        adminOzet = sonuc.adminOzet ?: it.adminOzet,
                        adminBildirimleri = if (sonuc.adminOlaylar.isNotEmpty()) sonuc.adminOlaylar else it.adminBildirimleri,
                    )
                }
            }
            takipSiparisleriYenile()
        }
    }

    private fun cihaziSunucuyaKaydet() {
        viewModelScope.launch {
            val adminJeton = depo.adminJetonOku()
            val rol = if (adminJeton.isNotBlank()) "admin" else "musteri"
            runCatching {
                istemci.cihazKaydet(
                    cihazId = cihazId,
                    platform = "android",
                    rol = rol,
                    takipSiparisler = depo.takipSiparislerOku(),
                    bildirimAcik = depo.musteriBildirimAcik(),
                    adminJeton = adminJeton,
                )
            }
        }
    }
}

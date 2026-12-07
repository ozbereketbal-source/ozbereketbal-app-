package com.ozbereketbal.paylasilan.model

import kotlinx.serialization.Serializable

@Serializable
data class WhatsAppHat(
    val ad: String = "",
    val numara: String = "",
    val gorunen: String = "",
)

@Serializable
data class MagazaBilgi(
    val ad: String = "Öz Bereket Bal",
    val slogan: String = "",
    val vaatler: List<String> = emptyList(),
    val kargoUcreti: Double? = 100.0,
    val ucretsizKargoEsigi: Double? = 2500.0,
    val kargoNotu: String = "",
    val instagram: String = "ozbereketbal",
    val whatsapp: List<WhatsAppHat> = emptyList(),
    val odemeYontemi: String = "sadece_iyzico_ile_ode",
    // Yasal metin bağlantıları. Sunucu katalogda gönderirse onlar kullanılır,
    // göndermezse sitedeki mevcut sayfalar açılır. Boş bırakılan bağlantı gösterilmez.
    val sozlesmeUrl: String = "https://ozbereketbal.com/yasal.html#sozlesme",
    val onBilgilendirmeUrl: String = "",
    val teslimatIadeUrl: String = "https://ozbereketbal.com/yasal.html#teslimat",
    val kvkkUrl: String = "https://ozbereketbal.com/yasal.html#kvkk",
)

@Serializable
data class Boyut(
    val gram: Int,
    val fiyat: Double? = null,
    val gorselUrl: String? = null,
)

@Serializable
data class Urun(
    val id: String,
    val ad: String,
    val tamAd: String,
    val kisa: String,
    val boyutlar: List<Boyut> = emptyList(),
    val renk: String = "#d08a1c",
    val renkAcik: String = "#eab54a",
    val bolge: String = "",
    val hasat: String = "",
    val aylar: List<Int> = listOf(1, 12),
    val renkSkalasi: Int = 50,
    val tat: String = "",
    val kristal: String = "",
    val anlatim: String = "",
    val gorselUrl: String? = null,
    val ortamUrl: String? = null,
)

@Serializable
data class GaleriOgesi(
    val tur: String = "foto",
    val dosya: String = "",
    val url: String = "",
    val posterUrl: String? = null,
    val kategori: String = "cicek",
    val urunler: List<String> = emptyList(),
    val baslik: String = "",
    val alt: String = "",
)

@Serializable
data class Duyuru(
    val id: String = "",
    val baslik: String = "",
    val mesaj: String = "",
)

@Serializable
data class KatalogYaniti(
    val surum: String = "",
    val zaman: String = "",
    val magaza: MagazaBilgi = MagazaBilgi(),
    val urunler: List<Urun> = emptyList(),
    val galeri: List<GaleriOgesi> = emptyList(),
    val analizler: List<String> = emptyList(),
    val duyuru: Duyuru? = null,
)

@Serializable
data class SepetKalemi(
    val urunId: String,
    val gram: Int,
    val adet: Int,
)

data class SepetSatiri(
    val kalem: SepetKalemi,
    val urun: Urun,
    val birimFiyat: Double,
    val tutar: Double,
    val gorselUrl: String?,
)

data class SepetOzeti(
    val satirlar: List<SepetSatiri>,
    val araToplam: Double,
    val kargoUcreti: Double?,
    val indirimTl: Double,
    val genelToplam: Double,
    val ucretsizKargoKalan: Double?,
)

@Serializable
data class TeslimatBilgisi(
    val ad: String = "",
    val telefon: String = "",
    val eposta: String = "",
    val il: String = "",
    val adres: String = "",
    val not: String = "",
)

@Serializable
data class KuponYaniti(
    val kod: String = "",
    val tl: Int = 0,
    val dilim: Int? = null,
    val dilimler: List<Int> = listOf(10, 25, 50, 100, 75, 20),
    val yeni: Boolean = false,
)

@Serializable
data class OdemeKalemiIstek(
    val id: String,
    val gram: Int,
    val adet: Int,
)

@Serializable
data class OdemeBaslatIstek(
    val ad: String,
    val telefon: String,
    val eposta: String,
    val il: String,
    val adres: String,
    val not: String,
    val kupon: String,
    val cihazId: String,
    val kalemler: List<OdemeKalemiIstek>,
    // Müşteri ödeme öncesi sözleşme ve bilgilendirme metinlerini onayladı mı?
    // Sunucu bunu siparişle birlikte kaydetmeli (ispat için).
    val sozlesmeOnay: Boolean = false,
)

@Serializable
data class OdemeBaslatYaniti(
    val url: String = "",
    val konusma: String = "",
    val sepetNo: String = "",
    val odenecekKurus: Long = 0L,
    val callbackUrl: String = "",
)

@Serializable
data class SiparisKalemBilgi(
    val id: String = "",
    val ad: String = "",
    val adet: Int = 1,
    val kurus: Long = 0L,
)

@Serializable
data class SiparisDurumu(
    val konusma: String,
    val sepetNo: String = "",
    val durum: String = "bekliyor",
    val durumEtiket: String = "Ödeme Bekleniyor",
    val paymentId: String = "",
    val kurus: Long = 0L,
    val kargoKurus: Long = 0L,
    val kupon: String = "",
    val zaman: String = "",
    val sepet: List<SiparisKalemBilgi> = emptyList(),
)

@Serializable
data class SiparisDurumYaniti(
    val siparisler: List<SiparisDurumu> = emptyList(),
)

@Serializable
data class AdminGirisYaniti(
    val jeton: String = "",
    val bitis: String = "",
)

@Serializable
data class AdminOzet(
    val toplam: Int = 0,
    val odendi: Int = 0,
    val bekliyor: Int = 0,
    val inceleniyor: Int = 0,
    val ciroKurus: Long = 0L,
)

@Serializable
data class BildirimOlayi(
    val id: String,
    val tur: String,
    val baslik: String,
    val mesaj: String,
    val konusma: String = "",
    val durum: String = "",
    val kurus: Long = 0L,
    val zaman: String = "",
    val yeni: Boolean = true,
)

@Serializable
data class BildirimAkisiYaniti(
    val rol: String = "musteri",
    val sunucuZamani: String = "",
    val ozet: AdminOzet? = null,
    val bildirimler: List<BildirimOlayi> = emptyList(),
)

@Serializable
data class SohbetMesaji(
    val rol: String,
    val metin: String,
)

@Serializable
data class SohbetYaniti(
    val cevap: String = "",
    val hata: String = "",
)

@Serializable
data class HataYaniti(
    val hata: String = "",
)

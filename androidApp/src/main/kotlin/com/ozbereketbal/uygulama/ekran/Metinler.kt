package com.ozbereketbal.uygulama.ekran

import com.ozbereketbal.paylasilan.islem.SepetHesaplayici
import com.ozbereketbal.paylasilan.model.MagazaBilgi
import java.util.Locale

/** Ekranlarda ortak kullanılan metin yardımcıları. */

private val TURKCE = Locale.forLanguageTag("tr-TR")

/** Türkçe kurallarıyla büyük harf: "Kristalleşme" -> "KRİSTALLEŞME" (İ/I doğru çıkar). */
fun String.trBuyuk(): String = uppercase(TURKCE)

private val sayiYazilari = listOf(
    "Sıfır", "Bir", "İki", "Üç", "Dört", "Beş", "Altı", "Yedi", "Sekiz", "Dokuz", "On",
)

/** Ürün sayısını yazıyla verir: 6 -> "Altı". 10'dan büyükse rakamla yazar. */
fun cesitSayisiYazi(adet: Int): String = sayiYazilari.getOrNull(adet) ?: adet.toString()

/** Kargo vaadini katalogdaki gerçek değerlerden üretir (sabit yazı yerine). */
fun kargoVaadiMetni(magaza: MagazaBilgi): String {
    val ucret = magaza.kargoUcreti
    val esik = magaza.ucretsizKargoEsigi
    return when {
        ucret == null -> "Kargo ücreti sipariş sırasında bildirilir"
        ucret == 0.0 -> "Tüm siparişlerde ücretsiz kargo"
        esik != null -> "Kargo ${SepetHesaplayici.tlBicimle(ucret)} · ${SepetHesaplayici.tlBicimle(esik)} ve üzeri ücretsiz"
        else -> "Kargo ${SepetHesaplayici.tlBicimle(ucret)}"
    }
}

/**
 * Telefon numarasını wa.me bağlantısına çevirir.
 * "0552 290 52 28", "+90 552..." ya da "552..." gibi her yazımı kabul eder.
 */
fun whatsappBaglantisi(numara: String): String? {
    var rakamlar = numara.filter { it.isDigit() }
    if (rakamlar.startsWith("0")) rakamlar = rakamlar.drop(1)
    if (rakamlar.length == 10 && rakamlar.startsWith("5")) rakamlar = "90$rakamlar"
    if (rakamlar.length < 11) return null
    return "https://wa.me/$rakamlar"
}

/** "0552 290 52 28" biçiminde okunur numara. */
fun numaraGorunumu(numara: String): String {
    var r = numara.filter { it.isDigit() }
    if (r.startsWith("90") && r.length == 12) r = r.drop(2)
    if (r.length == 10) r = "0$r"
    return if (r.length == 11) "${r.substring(0, 4)} ${r.substring(4, 7)} ${r.substring(7, 9)} ${r.substring(9)}" else numara
}

/** Vitrin'deki küçük kargo kutusunun başlığı. */
fun kargoKisaBaslik(magaza: MagazaBilgi): String = when {
    magaza.kargoUcreti == 0.0 -> "Ücretsiz"
    magaza.ucretsizKargoEsigi != null && magaza.kargoUcreti != null -> "Ücretsiz"
    else -> "Hızlı Kargo"
}

/** Vitrin'deki küçük kargo kutusunun alt yazısı. */
fun kargoKisaAlt(magaza: MagazaBilgi): String {
    val ucret = magaza.kargoUcreti
    val esik = magaza.ucretsizKargoEsigi
    return when {
        ucret == 0.0 -> "Tüm siparişlerde kargo"
        ucret != null && esik != null -> "${SepetHesaplayici.tlBicimle(esik)} üzeri kargo"
        ucret != null -> "Kargo ${SepetHesaplayici.tlBicimle(ucret)}"
        else -> "Özenle paketlenir"
    }
}

package com.ozbereketbal.paylasilan.depo

import com.ozbereketbal.paylasilan.ag.JsonYardimci
import com.ozbereketbal.paylasilan.model.KatalogYaniti
import com.ozbereketbal.paylasilan.model.SepetKalemi
import com.ozbereketbal.paylasilan.model.TeslimatBilgisi
import kotlinx.serialization.encodeToString
import kotlin.random.Random

/**
 * Platform-bağımsız anahtar-değer deposu.
 * Android'de SharedPreferences, iOS'ta NSUserDefaults ile uygulanır.
 */
interface YerelDepo {
    fun oku(anahtar: String): String?
    fun yaz(anahtar: String, deger: String)
    fun sil(anahtar: String)
}

class BalYerelDepo(private val depo: YerelDepo) {
    private val json = JsonYardimci.ayarli

    fun cihazIdAlVeyaUret(): String {
        val mevcut = depo.oku("cihaz_id")
        if (!mevcut.isNullOrBlank()) return mevcut
        val harfler = "abcdefghijklmnopqrstuvwxyz0123456789"
        val uretilen = "ozb-" + (1..16).map { harfler[Random.nextInt(harfler.length)] }.joinToString("")
        depo.yaz("cihaz_id", uretilen)
        return uretilen
    }

    fun sepetOku(): List<SepetKalemi> {
        val ham = depo.oku("sepet") ?: return emptyList()
        return runCatching { json.decodeFromString<List<SepetKalemi>>(ham) }.getOrDefault(emptyList())
    }

    fun sepetKaydet(liste: List<SepetKalemi>) {
        depo.yaz("sepet", json.encodeToString(liste))
    }

    fun teslimatOku(): TeslimatBilgisi {
        val ham = depo.oku("teslimat") ?: return TeslimatBilgisi()
        return runCatching { json.decodeFromString<TeslimatBilgisi>(ham) }.getOrDefault(TeslimatBilgisi())
    }

    fun teslimatKaydet(bilgi: TeslimatBilgisi) {
        depo.yaz("teslimat", json.encodeToString(bilgi))
    }

    fun kuponKodOku(): String = depo.oku("kupon_kod").orEmpty()
    fun kuponKodKaydet(kod: String) = depo.yaz("kupon_kod", kod)
    fun kuponKodSil() = depo.sil("kupon_kod")

    fun takipSiparislerOku(): List<String> {
        val ham = depo.oku("takip_siparisler") ?: return emptyList()
        return runCatching { json.decodeFromString<List<String>>(ham) }.getOrDefault(emptyList())
    }

    fun takipSiparisEkle(konusma: String) {
        if (konusma.isBlank()) return
        val guncel = (listOf(konusma) + takipSiparislerOku()).distinct().take(20)
        depo.yaz("takip_siparisler", json.encodeToString(guncel))
    }

    fun musteriBildirimAcik(): Boolean = depo.oku("musteri_bildirim") != "0"
    fun musteriBildirimAyarla(acik: Boolean) = depo.yaz("musteri_bildirim", if (acik) "1" else "0")

    fun adminJetonOku(): String = depo.oku("admin_jeton").orEmpty()
    fun adminJetonKaydet(jeton: String) = depo.yaz("admin_jeton", jeton)
    fun adminJetonSil() = depo.sil("admin_jeton")

    fun adminBildirimAcik(): Boolean = depo.oku("admin_bildirim") != "0"
    fun adminBildirimAyarla(acik: Boolean) = depo.yaz("admin_bildirim", if (acik) "1" else "0")

    fun sonGorulenBildirimIdleri(): Set<String> {
        val ham = depo.oku("gorulen_bildirimler") ?: return emptySet()
        return runCatching { json.decodeFromString<Set<String>>(ham) }.getOrDefault(emptySet())
    }

    fun gorulenBildirimleriKaydet(idler: Set<String>) {
        depo.yaz("gorulen_bildirimler", json.encodeToString(idler.take(200).toSet()))
    }

    fun sonSenkronZamaniOku(): String = depo.oku("son_senkron_zamani").orEmpty()
    fun sonSenkronZamaniKaydet(zaman: String) = depo.yaz("son_senkron_zamani", zaman)

    fun katalogOnbellekOku(): KatalogYaniti? {
        val ham = depo.oku("katalog_onbellek") ?: return null
        return runCatching { json.decodeFromString<KatalogYaniti>(ham) }.getOrNull()
    }

    fun katalogOnbellekKaydet(katalog: KatalogYaniti) {
        depo.yaz("katalog_onbellek", json.encodeToString(katalog))
    }
}

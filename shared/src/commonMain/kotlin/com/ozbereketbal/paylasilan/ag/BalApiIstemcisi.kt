package com.ozbereketbal.paylasilan.ag

import com.ozbereketbal.paylasilan.model.AdminGirisYaniti
import com.ozbereketbal.paylasilan.model.BildirimAkisiYaniti
import com.ozbereketbal.paylasilan.model.HataYaniti
import com.ozbereketbal.paylasilan.model.KatalogYaniti
import com.ozbereketbal.paylasilan.model.KuponYaniti
import com.ozbereketbal.paylasilan.model.OdemeBaslatIstek
import com.ozbereketbal.paylasilan.model.OdemeBaslatYaniti
import com.ozbereketbal.paylasilan.model.SiparisDurumYaniti
import com.ozbereketbal.paylasilan.model.SohbetMesaji
import com.ozbereketbal.paylasilan.model.SohbetYaniti
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

class BalApiHatasi(message: String) : Exception(message)

class BalApiIstemcisi(
    private val tasima: HttpTasima,
    private val tabanUrl: String = "https://ozbereketbal.com",
) {
    private val json = JsonYardimci.ayarli

    private inline fun <reified T> cozumle(yanit: HttpYanit, varsayilanHata: String): T {
        if (yanit.kod in 200..299) {
            return json.decodeFromString<T>(yanit.govde)
        }
        val hataMesaji = runCatching {
            json.decodeFromString<HataYaniti>(yanit.govde).hata
        }.getOrNull().orEmpty().ifBlank { varsayilanHata }
        throw BalApiHatasi(hataMesaji)
    }

    suspend fun katalogGetir(): KatalogYaniti {
        val yanit = tasima.get("$tabanUrl/api/mobil/katalog.php")
        return cozumle(yanit, "Katalog sunucudan alınamadı.")
    }

    suspend fun kuponBak(cihazId: String): KuponYaniti {
        val govde = buildJsonObject {
            put("islem", "bak")
            put("cihazId", cihazId)
        }.toString()
        val yanit = tasima.postJson("$tabanUrl/api/mobil/kupon.php", govde)
        return cozumle(yanit, "Kupon durumu okunamadı.")
    }

    suspend fun kuponCevir(cihazId: String): KuponYaniti {
        val govde = buildJsonObject {
            put("islem", "cevir")
            put("cihazId", cihazId)
        }.toString()
        val yanit = tasima.postJson("$tabanUrl/api/mobil/kupon.php", govde)
        return cozumle(yanit, "Çark şu an çevrilemedi.")
    }

    suspend fun kuponDogrula(kod: String): KuponYaniti {
        val govde = buildJsonObject {
            put("islem", "dogrula")
            put("kod", kod)
        }.toString()
        val yanit = tasima.postJson("$tabanUrl/api/mobil/kupon.php", govde)
        return cozumle(yanit, "Kupon doğrulanamadı.")
    }

    suspend fun odemeBaslat(istek: OdemeBaslatIstek): OdemeBaslatYaniti {
        val govde = json.encodeToString(istek)
        val yanit = tasima.postJson("$tabanUrl/api/mobil/odeme.php", govde)
        return cozumle(yanit, "iyzico ile Öde sayfası açılamadı.")
    }

    suspend fun siparisDurumlariGetir(konusmalar: List<String>): SiparisDurumYaniti {
        if (konusmalar.isEmpty()) return SiparisDurumYaniti()
        val sorgu = konusmalar.joinToString(",")
        val yanit = tasima.get("$tabanUrl/api/mobil/siparis-durum.php?konusmalar=$sorgu")
        return cozumle(yanit, "Sipariş durumu alınamadı.")
    }

    suspend fun adminGiris(sifre: String, cihazId: String): AdminGirisYaniti {
        val govde = buildJsonObject {
            put("islem", "giris")
            put("sifre", sifre)
            put("cihazId", cihazId)
        }.toString()
        val yanit = tasima.postJson("$tabanUrl/api/mobil/admin-giris.php", govde)
        return cozumle(yanit, "Yönetici girişi başarısız.")
    }

    suspend fun adminCikis(jeton: String) {
        if (jeton.isBlank()) return
        val govde = JsonObject(mapOf("islem" to JsonPrimitive("cikis"))).toString()
        runCatching {
            tasima.postJson(
                "$tabanUrl/api/mobil/admin-giris.php",
                govde,
                mapOf("Authorization" to "Bearer $jeton"),
            )
        }
    }

    suspend fun cihazKaydet(
        cihazId: String,
        platform: String,
        rol: String,
        takipSiparisler: List<String>,
        bildirimAcik: Boolean,
        adminJeton: String = "",
    ) {
        val govde = buildJsonObject {
            put("cihazId", cihazId)
            put("platform", platform)
            put("rol", rol)
            put("bildirimAcik", bildirimAcik)
            put("takipSiparisler", buildJsonArray {
                takipSiparisler.forEach { add(JsonPrimitive(it)) }
            })
        }.toString()
        val basliklar = if (adminJeton.isNotBlank()) {
            mapOf("Authorization" to "Bearer $adminJeton")
        } else {
            emptyMap()
        }
        val yanit = tasima.postJson("$tabanUrl/api/mobil/cihaz.php", govde, basliklar)
        if (yanit.kod !in 200..299) {
            cozumle<JsonObject>(yanit, "Cihaz kaydı yapılamadı.")
        }
    }

    suspend fun bildirimleriGetir(
        rol: String,
        takipSiparisler: List<String>,
        sonZaman: String,
        adminJeton: String = "",
    ): BildirimAkisiYaniti {
        val params = buildList {
            add("rol=$rol")
            if (takipSiparisler.isNotEmpty()) add("siparisler=${takipSiparisler.joinToString(",")}")
            if (sonZaman.isNotBlank()) add("sonZaman=$sonZaman")
        }.joinToString("&")
        val basliklar = if (adminJeton.isNotBlank()) {
            mapOf("Authorization" to "Bearer $adminJeton")
        } else {
            emptyMap()
        }
        val yanit = tasima.get("$tabanUrl/api/mobil/bildirimler.php?$params", basliklar)
        return cozumle(yanit, "Bildirimler alınamadı.")
    }

    suspend fun ariciyaSor(mesajlar: List<SohbetMesaji>): String {
        val govde = buildJsonObject {
            put("mesajlar", buildJsonArray {
                mesajlar.takeLast(12).forEach { m ->
                    add(buildJsonObject {
                        put("rol", m.rol)
                        put("metin", m.metin)
                    })
                }
            })
        }.toString()
        val yanit = tasima.postJson("$tabanUrl/api/chat.php", govde)
        val parsed = cozumle<SohbetYaniti>(yanit, "Arıcı asistanı şu an yanıt veremiyor.")
        if (parsed.cevap.isBlank()) {
            throw BalApiHatasi(parsed.hata.ifBlank { "Yanıt alınamadı." })
        }
        return parsed.cevap
    }
}

package com.ozbereketbal.paylasilan.islem

import com.ozbereketbal.paylasilan.ag.BalApiIstemcisi
import com.ozbereketbal.paylasilan.depo.BalYerelDepo
import com.ozbereketbal.paylasilan.model.AdminOzet
import com.ozbereketbal.paylasilan.model.BildirimOlayi

data class SenkronSonucu(
    val gonderilenBildirimSayisi: Int,
    val adminOzet: AdminOzet? = null,
    val adminOlaylar: List<BildirimOlayi> = emptyList(),
)

/**
 * Hem arka plan işçisi (WorkManager / BGTaskScheduler) hem ön plan servisi tarafından
 * çağrılan ortak senkronizasyon motoru.
 */
class ArkaPlanSenkronizasyonu(
    private val istemci: BalApiIstemcisi,
    private val depo: BalYerelDepo,
    private val bildirimGonderici: BildirimGonderici,
) {
    suspend fun senkronizeEt(): SenkronSonucu {
        val gorulmus = depo.sonGorulenBildirimIdleri().toMutableSet()
        val sonZaman = depo.sonSenkronZamaniOku()
        val takip = depo.takipSiparislerOku()
        val musteriAcik = depo.musteriBildirimAcik()
        val adminJeton = depo.adminJetonOku()
        val adminAcik = depo.adminBildirimAcik() && adminJeton.isNotBlank()

        var gonderilen = 0
        var adminOzet: AdminOzet? = null
        var adminOlaylar: List<BildirimOlayi> = emptyList()
        var yeniSunucuZamani = sonZaman

        // 1. Müşteri bildirimleri (sipariş durumu + kampanyalar)
        if (musteriAcik) {
            runCatching {
                istemci.bildirimleriGetir(
                    rol = "musteri",
                    takipSiparisler = takip,
                    sonZaman = sonZaman,
                )
            }.onSuccess { akis ->
                if (akis.sunucuZamani.isNotBlank()) yeniSunucuZamani = akis.sunucuZamani
                val (mesajlar, guncel) = BildirimMotoru.yeniBildirimleriSuz(
                    gelenler = akis.bildirimler,
                    gorulmusIdler = gorulmus,
                    musteriAcik = true,
                    adminAcik = false,
                )
                mesajlar.forEach { bildirimGonderici.gonder(it) }
                gonderilen += mesajlar.size
                gorulmus.addAll(guncel)
            }
        }

        // 2. Yönetici (Admin) bildirimleri
        if (adminAcik) {
            runCatching {
                istemci.bildirimleriGetir(
                    rol = "admin",
                    takipSiparisler = emptyList(),
                    sonZaman = sonZaman,
                    adminJeton = adminJeton,
                )
            }.onSuccess { akis ->
                if (akis.sunucuZamani.isNotBlank()) yeniSunucuZamani = akis.sunucuZamani
                adminOzet = akis.ozet
                adminOlaylar = akis.bildirimler
                val (mesajlar, guncel) = BildirimMotoru.yeniBildirimleriSuz(
                    gelenler = akis.bildirimler,
                    gorulmusIdler = gorulmus,
                    musteriAcik = false,
                    adminAcik = true,
                )
                mesajlar.forEach { bildirimGonderici.gonder(it) }
                gonderilen += mesajlar.size
                gorulmus.addAll(guncel)
            }
        }

        depo.gorulenBildirimleriKaydet(gorulmus)
        if (yeniSunucuZamani.isNotBlank()) depo.sonSenkronZamaniKaydet(yeniSunucuZamani)

        return SenkronSonucu(
            gonderilenBildirimSayisi = gonderilen,
            adminOzet = adminOzet,
            adminOlaylar = adminOlaylar,
        )
    }
}

package com.ozbereketbal.paylasilan.islem

import com.ozbereketbal.paylasilan.model.BildirimOlayi

enum class BildirimKanali {
    MUSTERI_SIPARIS,
    MUSTERI_KAMPANYA,
    ADMIN_SIPARIS,
}

data class YerelBildirimMesaji(
    val id: Int,
    val kanal: BildirimKanali,
    val baslik: String,
    val icerik: String,
    val hedefSekme: String,
    val konusma: String = "",
)

/**
 * Platform-bağımsız bildirim gönderici arayüzü.
 * Android'de NotificationManagerCompat, iOS'ta UNUserNotificationCenter kullanır.
 */
interface BildirimGonderici {
    fun gonder(mesaj: YerelBildirimMesaji)
}

object BildirimMotoru {

    fun yeniBildirimleriSuz(
        gelenler: List<BildirimOlayi>,
        gorulmusIdler: Set<String>,
        musteriAcik: Boolean,
        adminAcik: Boolean,
    ): Pair<List<YerelBildirimMesaji>, Set<String>> {
        val cikti = mutableListOf<YerelBildirimMesaji>()
        val yeniGorulenler = gorulmusIdler.toMutableSet()

        for (olay in gelenler) {
            if (!olay.yeni || olay.id in yeniGorulenler) continue
            val kanal = when (olay.tur) {
                "admin_siparis" -> if (adminAcik) BildirimKanali.ADMIN_SIPARIS else null
                "musteri_siparis" -> if (musteriAcik) BildirimKanali.MUSTERI_SIPARIS else null
                "musteri_kampanya" -> if (musteriAcik) BildirimKanali.MUSTERI_KAMPANYA else null
                else -> null
            } ?: continue

            val hedefSekme = if (kanal == BildirimKanali.MUSTERI_KAMPANYA) "firsatlar" else "sepet"
            cikti.add(
                YerelBildirimMesaji(
                    id = olay.id.hashCode(),
                    kanal = kanal,
                    baslik = olay.baslik,
                    icerik = olay.mesaj,
                    hedefSekme = hedefSekme,
                    konusma = olay.konusma,
                )
            )
            yeniGorulenler.add(olay.id)
        }
        return cikti to yeniGorulenler
    }
}

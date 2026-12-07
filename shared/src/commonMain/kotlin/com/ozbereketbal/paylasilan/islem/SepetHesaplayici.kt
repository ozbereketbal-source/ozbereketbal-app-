package com.ozbereketbal.paylasilan.islem

import com.ozbereketbal.paylasilan.model.MagazaBilgi
import com.ozbereketbal.paylasilan.model.SepetKalemi
import com.ozbereketbal.paylasilan.model.SepetOzeti
import com.ozbereketbal.paylasilan.model.SepetSatiri
import com.ozbereketbal.paylasilan.model.Urun
import kotlin.math.max
import kotlin.math.roundToLong

object SepetHesaplayici {

    fun gramBicimle(gram: Int): String {
        if (gram < 1000) return "$gram g"
        return if (gram % 1000 == 0) "${gram / 1000} kg"
        else "${(gram / 1000.0).toString().replace('.', ',')} kg"
    }

    fun tlBicimle(tutar: Double): String {
        val kurus = (tutar * 100.0).roundToLong()
        val tam = kurus / 100
        val ondalik = (kurus % 100).toInt()
        val tamStr = tam.toString().reversed().chunked(3).joinToString(".").reversed()
        return if (ondalik == 0) "$tamStr ₺"
        else "$tamStr,${ondalik.toString().padStart(2, '0')} ₺"
    }

    fun kurusTlBicimle(kurus: Long): String = tlBicimle(kurus / 100.0)

    fun hesapla(
        kalemler: List<SepetKalemi>,
        urunler: List<Urun>,
        magaza: MagazaBilgi,
        kuponTl: Int,
    ): SepetOzeti {
        val harita = urunler.associateBy { it.id }
        val satirlar = kalemler.mapNotNull { k ->
            val u = harita[k.urunId] ?: return@mapNotNull null
            val b = u.boyutlar.firstOrNull { it.gram == k.gram } ?: return@mapNotNull null
            val fiyat = b.fiyat ?: return@mapNotNull null
            val adet = k.adet.coerceIn(1, 50)
            SepetSatiri(
                kalem = k.copy(adet = adet),
                urun = u,
                birimFiyat = fiyat,
                tutar = fiyat * adet,
                gorselUrl = b.gorselUrl ?: u.gorselUrl,
            )
        }
        val ara = satirlar.sumOf { it.tutar }
        val esik = magaza.ucretsizKargoEsigi
        val bazKargo = magaza.kargoUcreti
        val kargo = when {
            bazKargo == null -> null
            satirlar.isEmpty() -> 0.0
            esik != null && ara >= esik -> 0.0
            else -> bazKargo
        }
        val kargoKalan = if (esik != null && satirlar.isNotEmpty() && ara < esik) {
            max(0.0, esik - ara)
        } else null
        val toplamHam = ara + (kargo ?: 0.0)
        val uygulanabilirIndirim = if (satirlar.isEmpty() || kuponTl <= 0) 0.0
        else minOf(kuponTl.toDouble(), max(0.0, toplamHam - 1.0))
        val genelToplam = max(0.0, toplamHam - uygulanabilirIndirim)
        return SepetOzeti(
            satirlar = satirlar,
            araToplam = ara,
            kargoUcreti = kargo,
            indirimTl = uygulanabilirIndirim,
            genelToplam = genelToplam,
            ucretsizKargoKalan = kargoKalan,
        )
    }
}

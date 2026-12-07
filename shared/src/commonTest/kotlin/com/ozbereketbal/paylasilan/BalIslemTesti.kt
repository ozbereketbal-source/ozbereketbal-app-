package com.ozbereketbal.paylasilan

import com.ozbereketbal.paylasilan.ag.BalApiIstemcisi
import com.ozbereketbal.paylasilan.ag.HttpTasima
import com.ozbereketbal.paylasilan.ag.HttpYanit
import com.ozbereketbal.paylasilan.depo.BalYerelDepo
import com.ozbereketbal.paylasilan.depo.YerelDepo
import com.ozbereketbal.paylasilan.islem.ArkaPlanSenkronizasyonu
import com.ozbereketbal.paylasilan.islem.BildirimGonderici
import com.ozbereketbal.paylasilan.islem.BildirimKanali
import com.ozbereketbal.paylasilan.islem.SepetHesaplayici
import com.ozbereketbal.paylasilan.islem.YerelBildirimMesaji
import com.ozbereketbal.paylasilan.model.Boyut
import com.ozbereketbal.paylasilan.model.MagazaBilgi
import com.ozbereketbal.paylasilan.model.SepetKalemi
import com.ozbereketbal.paylasilan.model.Urun
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class BalIslemTesti {

    private class SahteDepo : YerelDepo {
        private val harita = mutableMapOf<String, String>()
        override fun oku(anahtar: String): String? = harita[anahtar]
        override fun yaz(anahtar: String, deger: String) { harita[anahtar] = deger }
        override fun sil(anahtar: String) { harita.remove(anahtar) }
    }

    @Test
    fun sepetKargoEsigiVeKuponHesabiDogruCalisir() {
        val urunler = listOf(
            Urun(
                id = "cicek",
                ad = "Çiçek Balı",
                tamAd = "Yöresel Ham Çiçek Balı",
                kisa = "Kır çiçeklerinden",
                boyutlar = listOf(Boyut(850, 879.0), Boyut(3000, 2650.0)),
            ),
        )
        val magaza = MagazaBilgi(kargoUcreti = 100.0, ucretsizKargoEsigi = 2500.0)

        // 850g + 100 TL kargo - 50 TL kupon = 929 TL
        val kucuk = SepetHesaplayici.hesapla(
            kalemler = listOf(SepetKalemi("cicek", 850, 1)),
            urunler = urunler,
            magaza = magaza,
            kuponTl = 50,
        )
        assertEquals(879.0, kucuk.araToplam, 0.01)
        assertEquals(100.0, kargoOrNull(kucuk.kargoUcreti))
        assertEquals(929.0, kucuk.genelToplam, 0.01)
        assertEquals(1621.0, kucuk.ucretsizKargoKalan ?: 0.0, 0.01)

        // 3 kg (2650 TL) >= 2500 TL -> ücretsiz kargo
        val buyuk = SepetHesaplayici.hesapla(
            kalemler = listOf(SepetKalemi("cicek", 3000, 1)),
            urunler = urunler,
            magaza = magaza,
            kuponTl = 100,
        )
        assertEquals(0.0, buyuk.kargoUcreti ?: -1.0, 0.01)
        assertEquals(2550.0, buyuk.genelToplam, 0.01)
        assertNull(buyuk.ucretsizKargoKalan)
    }

    private fun kargoOrNull(v: Double?): Double = v ?: -1.0

    @Test
    fun gramVeTlBicimlemeTurkceKurallaraUyar() {
        assertEquals("850 g", SepetHesaplayici.gramBicimle(850))
        assertEquals("1 kg", SepetHesaplayici.gramBicimle(1000))
        assertEquals("5 kg", SepetHesaplayici.gramBicimle(5000))
        assertEquals("2.650 ₺", SepetHesaplayici.tlBicimle(2650.0))
        assertEquals("2.399,99 ₺", SepetHesaplayici.tlBicimle(2399.99))
    }

    @Test
    fun arkaPlanSenkronizasyonuMusteriVeAdminBildirimleriniAyristirir() = runTest {
        val sahteHttp = object : HttpTasima {
            override suspend fun get(url: String, basliklar: Map<String, String>): HttpYanit {
                return if (url.contains("rol=admin")) {
                    HttpYanit(
                        200,
                        """{"rol":"admin","sunucuZamani":"2026-12-06T21:40:00+03:00","ozet":{"toplam":2,"odendi":1,"bekliyor":1,"inceleniyor":0,"ciroKurus":97900},"bildirimler":[{"id":"ozb123:odendi","tur":"admin_siparis","baslik":"Ödenen Sipariş · 979,00 TL","mesaj":"Ahmet (Ordu) — Ödendi","konusma":"ozb123","durum":"odendi","kurus":97900,"zaman":"2026-12-06T21:39:00+03:00","yeni":true}]}""",
                    )
                } else {
                    HttpYanit(
                        200,
                        """{"rol":"musteri","sunucuZamani":"2026-12-06T21:40:00+03:00","bildirimler":[{"id":"ozb999:odendi","tur":"musteri_siparis","baslik":"Sipariş Durumu: Ödendi","mesaj":"Hazırlanıyor","konusma":"ozb999","durum":"odendi","kurus":87900,"zaman":"2026-12-06T21:38:00+03:00","yeni":true}]}""",
                    )
                }
            }

            override suspend fun postJson(url: String, govde: String, basliklar: Map<String, String>): HttpYanit {
                return HttpYanit(200, "{}")
            }
        }
        val depo = BalYerelDepo(SahteDepo()).apply {
            takipSiparisEkle("ozb999")
            adminJetonKaydet("gizli-test-jeton")
            musteriBildirimAyarla(true)
            adminBildirimAyarla(true)
        }
        val gonderilenler = mutableListOf<YerelBildirimMesaji>()
        val senkron = ArkaPlanSenkronizasyonu(
            istemci = BalApiIstemcisi(sahteHttp),
            depo = depo,
            bildirimGonderici = object : BildirimGonderici {
                override fun gonder(mesaj: YerelBildirimMesaji) { gonderilenler.add(mesaj) }
            },
        )

        val ilk = senkron.senkronizeEt()
        assertEquals(2, ilk.gonderilenBildirimSayisi)
        assertTrue(gonderilenler.any { it.kanal == BildirimKanali.MUSTERI_SIPARIS })
        assertTrue(gonderilenler.any { it.kanal == BildirimKanali.ADMIN_SIPARIS })

        // Aynı olaylar tekrar bildirime dönüşmemeli
        val ikinci = senkron.senkronizeEt()
        assertEquals(0, ikinci.gonderilenBildirimSayisi)
    }
}

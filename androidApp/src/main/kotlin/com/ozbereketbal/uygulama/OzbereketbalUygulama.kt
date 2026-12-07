package com.ozbereketbal.uygulama

import android.app.Application
import coil.ImageLoader
import coil.ImageLoaderFactory
import coil.disk.DiskCache
import coil.memory.MemoryCache
import com.ozbereketbal.paylasilan.ag.BalApiIstemcisi
import com.ozbereketbal.paylasilan.depo.BalYerelDepo
import com.ozbereketbal.uygulama.altyapi.AndroidHttpTasima
import com.ozbereketbal.uygulama.altyapi.AndroidYerelDepo
import com.ozbereketbal.uygulama.altyapi.BildirimYoneticisi
import com.ozbereketbal.uygulama.altyapi.ServisYoneticisi

class OzbereketbalUygulama : Application(), ImageLoaderFactory {

    lateinit var yerelDepo: BalYerelDepo
        private set
    lateinit var apiIstemcisi: BalApiIstemcisi
        private set
    lateinit var bildirimYoneticisi: BildirimYoneticisi
        private set

    override fun onCreate() {
        super.onCreate()
        yerelDepo = BalYerelDepo(AndroidYerelDepo(this))
        apiIstemcisi = BalApiIstemcisi(AndroidHttpTasima())
        bildirimYoneticisi = BildirimYoneticisi(this)
        bildirimYoneticisi.kanallariOlustur()
        ServisYoneticisi.periyodikSenkronPlanla(this)
    }

    /**
     * Fotoğraflar telefonda 200 MB'a kadar saklanır; uygulama ikinci kez açıldığında
     * internetten tekrar inmez, anında görünür. Yüklenen fotoğraf yumuşakça belirir.
     */
    override fun newImageLoader(): ImageLoader =
        ImageLoader.Builder(this)
            .crossfade(320)
            .respectCacheHeaders(false)
            .memoryCache {
                MemoryCache.Builder(this)
                    .maxSizePercent(0.25)
                    .build()
            }
            .diskCache {
                DiskCache.Builder()
                    .directory(cacheDir.resolve("gorseller"))
                    .maxSizeBytes(200L * 1024 * 1024)
                    .build()
            }
            .build()
}

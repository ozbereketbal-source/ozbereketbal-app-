package com.ozbereketbal.uygulama

import android.app.Application
import com.ozbereketbal.paylasilan.ag.BalApiIstemcisi
import com.ozbereketbal.paylasilan.depo.BalYerelDepo
import com.ozbereketbal.uygulama.altyapi.AndroidHttpTasima
import com.ozbereketbal.uygulama.altyapi.AndroidYerelDepo
import com.ozbereketbal.uygulama.altyapi.BildirimYoneticisi
import com.ozbereketbal.uygulama.altyapi.ServisYoneticisi

class OzbereketbalUygulama : Application() {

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
}

package com.ozbereketbal.uygulama.altyapi

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.ozbereketbal.paylasilan.ag.BalApiIstemcisi
import com.ozbereketbal.paylasilan.ag.HttpTasima
import com.ozbereketbal.paylasilan.ag.HttpYanit
import com.ozbereketbal.paylasilan.depo.BalYerelDepo
import com.ozbereketbal.paylasilan.depo.YerelDepo
import com.ozbereketbal.paylasilan.islem.ArkaPlanSenkronizasyonu
import com.ozbereketbal.paylasilan.islem.BildirimGonderici
import com.ozbereketbal.paylasilan.islem.BildirimKanali
import com.ozbereketbal.paylasilan.islem.YerelBildirimMesaji
import com.ozbereketbal.uygulama.MainActivity
import com.ozbereketbal.uygulama.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.TimeUnit

class AndroidHttpTasima : HttpTasima {
    override suspend fun get(url: String, basliklar: Map<String, String>): HttpYanit =
        istekYap("GET", url, null, basliklar)

    override suspend fun postJson(
        url: String,
        govde: String,
        basliklar: Map<String, String>,
    ): HttpYanit = istekYap("POST", url, govde, basliklar)

    private suspend fun istekYap(
        metot: String,
        url: String,
        govde: String?,
        basliklar: Map<String, String>,
    ): HttpYanit = withContext(Dispatchers.IO) {
        val baglanti = (URL(url).openConnection() as HttpURLConnection).apply {
            requestMethod = metot
            connectTimeout = 15_000
            readTimeout = 25_000
            setRequestProperty("Accept", "application/json")
            setRequestProperty("User-Agent", "OzbereketbalAndroid/1.0")
            basliklar.forEach { (k, v) -> setRequestProperty(k, v) }
            if (govde != null) {
                doOutput = true
                setRequestProperty("Content-Type", "application/json; charset=utf-8")
            }
        }
        try {
            if (govde != null) {
                OutputStreamWriter(baglanti.outputStream, Charsets.UTF_8).use { it.write(govde) }
            }
            val kod = baglanti.responseCode
            val akis = if (kod in 200..299) baglanti.inputStream else baglanti.errorStream
            val yanitMetni = akis?.let {
                BufferedReader(InputStreamReader(it, Charsets.UTF_8)).use { br -> br.readText() }
            }.orEmpty()
            HttpYanit(kod = kod, govde = yanitMetni)
        } finally {
            baglanti.disconnect()
        }
    }
}

class AndroidYerelDepo(context: Context) : YerelDepo {
    private val prefs = context.applicationContext.getSharedPreferences("ozbereketbal_depo", Context.MODE_PRIVATE)

    override fun oku(anahtar: String): String? = prefs.getString(anahtar, null)
    override fun yaz(anahtar: String, deger: String) {
        prefs.edit().putString(anahtar, deger).apply()
    }
    override fun sil(anahtar: String) {
        prefs.edit().remove(anahtar).apply()
    }
}

class BildirimYoneticisi(private val context: Context) : BildirimGonderici {

    companion object {
        const val KANAL_MUSTERI_SIPARIS = "ozb_musteri_siparis"
        const val KANAL_MUSTERI_KAMPANYA = "ozb_musteri_kampanya"
        const val KANAL_ADMIN_SIPARIS = "ozb_admin_siparis"
        const val KANAL_SERVIS_DURUM = "ozb_servis_durum"
    }

    fun kanallariOlustur() {
        val yonetici = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val kanallar = listOf(
            NotificationChannel(
                KANAL_MUSTERI_SIPARIS,
                "Sipariş Güncellemeleri",
                NotificationManager.IMPORTANCE_HIGH,
            ).apply {
                description = "Sipariş ve iyzico ödeme durumu bildirimleri"
            },
            NotificationChannel(
                KANAL_MUSTERI_KAMPANYA,
                "Hasat ve Fırsatlar",
                NotificationManager.IMPORTANCE_DEFAULT,
            ).apply {
                description = "Yeni hasat duyuruları ve indirim çarkı hatırlatmaları"
            },
            NotificationChannel(
                KANAL_ADMIN_SIPARIS,
                "Yönetici Sipariş Bildirimleri",
                NotificationManager.IMPORTANCE_HIGH,
            ).apply {
                description = "Yeni gelen ve ödenen siparişler için yönetici uyarıları"
            },
            NotificationChannel(
                KANAL_SERVIS_DURUM,
                "Arka Plan Sipariş Takibi",
                NotificationManager.IMPORTANCE_LOW,
            ).apply {
                description = "Ödeme sırasında canlı sipariş durumu izleme servisi"
            },
        )
        yonetici.createNotificationChannels(kanallar)
    }

    fun izinVarMi(): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return true
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.POST_NOTIFICATIONS,
        ) == PackageManager.PERMISSION_GRANTED
    }

    override fun gonder(mesaj: YerelBildirimMesaji) {
        if (!izinVarMi()) return
        val kanalId = when (mesaj.kanal) {
            BildirimKanali.MUSTERI_SIPARIS -> KANAL_MUSTERI_SIPARIS
            BildirimKanali.MUSTERI_KAMPANYA -> KANAL_MUSTERI_KAMPANYA
            BildirimKanali.ADMIN_SIPARIS -> KANAL_ADMIN_SIPARIS
        }
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra("hedefSekme", mesaj.hedefSekme)
            if (mesaj.konusma.isNotBlank()) putExtra("konusma", mesaj.konusma)
        }
        val pi = PendingIntent.getActivity(
            context,
            mesaj.id,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val bildirim = NotificationCompat.Builder(context, kanalId)
            .setSmallIcon(R.drawable.ic_bildirim)
            .setColor(0xFFE3A21A.toInt())
            .setContentTitle(mesaj.baslik)
            .setContentText(mesaj.icerik)
            .setStyle(NotificationCompat.BigTextStyle().bigText(mesaj.icerik))
            .setPriority(
                if (mesaj.kanal == BildirimKanali.MUSTERI_KAMPANYA) {
                    NotificationCompat.PRIORITY_DEFAULT
                } else {
                    NotificationCompat.PRIORITY_HIGH
                },
            )
            .setAutoCancel(true)
            .setContentIntent(pi)
            .build()

        runCatching {
            NotificationManagerCompat.from(context).notify(mesaj.id, bildirim)
        }
    }

    fun servisBildirimiOlustur(): Notification {
        val intent = Intent(context, MainActivity::class.java).apply {
            putExtra("hedefSekme", "sepet")
        }
        val pi = PendingIntent.getActivity(
            context,
            9001,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        return NotificationCompat.Builder(context, KANAL_SERVIS_DURUM)
            .setSmallIcon(R.drawable.ic_bildirim)
            .setColor(0xFFE3A21A.toInt())
            .setContentTitle("Öz Bereket Bal Sipariş Takibi")
            .setContentText("iyzico ödeme sonucu sunucudan izleniyor…")
            .setOngoing(true)
            .setContentIntent(pi)
            .build()
    }
}

class BalArkaPlanIscisi(
    appContext: Context,
    params: WorkerParameters,
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val depo = BalYerelDepo(AndroidYerelDepo(applicationContext))
        val istemci = BalApiIstemcisi(AndroidHttpTasima())
        val bildirim = BildirimYoneticisi(applicationContext).also { it.kanallariOlustur() }
        val senkron = ArkaPlanSenkronizasyonu(istemci, depo, bildirim)
        return try {
            senkron.senkronizeEt()
            Result.success()
        } catch (_: Throwable) {
            Result.retry()
        }
    }
}

class BalSenkronServisi : Service() {
    private val kapsam = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val bildirimYonetici = BildirimYoneticisi(this).also { it.kanallariOlustur() }
        val bildirim = bildirimYonetici.servisBildirimiOlustur()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(9001, bildirim, ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC)
        } else {
            startForeground(9001, bildirim)
        }

        kapsam.launch {
            val depo = BalYerelDepo(AndroidYerelDepo(applicationContext))
            val istemci = BalApiIstemcisi(AndroidHttpTasima())
            val senkron = ArkaPlanSenkronizasyonu(istemci, depo, bildirimYonetici)
            // Aktif ödeme sonrası kısa süre (6 x 10 sn) sunucuyu izle ve kapat
            repeat(6) {
                runCatching { senkron.senkronizeEt() }
                delay(10_000L)
            }
            stopSelf(startId)
        }
        return START_NOT_STICKY
    }

    override fun onDestroy() {
        kapsam.cancel()
        super.onDestroy()
    }
}

class AcilisAlicisi : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            ServisYoneticisi.periyodikSenkronPlanla(context)
        }
    }
}

object ServisYoneticisi {
    private const val PERIYODIK_AD = "ozb_periyodik_senkron"
    private const val ANLIK_AD = "ozb_anlik_senkron"

    fun periyodikSenkronPlanla(context: Context) {
        val kisitlar = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()
        val istek = PeriodicWorkRequestBuilder<BalArkaPlanIscisi>(15, TimeUnit.MINUTES)
            .setConstraints(kisitlar)
            .build()
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            PERIYODIK_AD,
            ExistingPeriodicWorkPolicy.KEEP,
            istek,
        )
    }

    fun simdiCalistir(context: Context) {
        val istek = OneTimeWorkRequestBuilder<BalArkaPlanIscisi>().build()
        WorkManager.getInstance(context).enqueueUniqueWork(
            ANLIK_AD,
            ExistingWorkPolicy.REPLACE,
            istek,
        )
    }

    fun aktifOdemeIzlemeyiBaslat(context: Context) {
        val intent = Intent(context, BalSenkronServisi::class.java)
        runCatching {
            ContextCompat.startForegroundService(context, intent)
        }
    }
}

package com.ozbereketbal.uygulama

import kotlinx.coroutines.launch
import com.ozbereketbal.uygulama.tema.LocalAzaltilmisHareket
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.animation.togetherWith
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.fadeOut
import androidx.compose.animation.fadeIn
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.AnimatedContent
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.LocalFlorist
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ozbereketbal.uygulama.durum.AnaSekme
import com.ozbereketbal.uygulama.durum.BalViewModel
import com.ozbereketbal.uygulama.ekran.AnaEkran
import com.ozbereketbal.uygulama.ekran.FirsatlarEkran
import com.ozbereketbal.uygulama.ekran.SepetEkran
import com.ozbereketbal.uygulama.ekran.UrunlerEkran
import com.ozbereketbal.uygulama.tema.LocalBalRenkleri
import com.ozbereketbal.uygulama.tema.OzbereketbalTema

class MainActivity : ComponentActivity() {
    private val viewModel: BalViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        viewModel.hedefSekmeYonlendir(intent?.getStringExtra("hedefSekme"))

        setContent {
            val durum by viewModel.durum.collectAsStateWithLifecycle()
            val snackbarDurumu = remember { SnackbarHostState() }

            LaunchedEffect(durum.anlikUyari) {
                val mesaj = durum.anlikUyari ?: return@LaunchedEffect
                snackbarDurumu.showSnackbar(mesaj)
                viewModel.uyariTemizle()
            }

            // Geri tuşu: Vitrin dışındaki bir sekmedeyken önce Vitrin'e döner,
            // Vitrin'deyken uygulama normal şekilde kapanır.
            BackHandler(enabled = durum.aktifSekme != AnaSekme.VITRIN) {
                viewModel.sekmeSec(AnaSekme.VITRIN)
            }

            // Her sekmenin kaydırma konumu burada tutulur: sekme değişip geri
            // dönüldüğünde kullanıcı kaldığı yerden devam eder.
            val vitrinListe = rememberLazyListState()
            val ballarListe = rememberLazyListState()
            val firsatlarListe = rememberLazyListState()
            val sepetListe = rememberLazyListState()
            var islenenOdak by rememberSaveable { mutableIntStateOf(0) }
            val kapsam = rememberCoroutineScope()

            OzbereketbalTema(dinamikRenk = durum.dinamikMaterialYou) {
                val bal = LocalBalRenkleri.current
                val azalt = LocalAzaltilmisHareket.current
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    containerColor = MaterialTheme.colorScheme.background,
                    snackbarHost = { SnackbarHost(snackbarDurumu) },
                    bottomBar = {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                        ) {
                            AnaSekme.entries.forEach { sekme ->
                                val ikon = when (sekme) {
                                    AnaSekme.VITRIN -> Icons.Rounded.Storefront
                                    AnaSekme.BALLAR -> Icons.Rounded.LocalFlorist
                                    AnaSekme.FIRSATLAR -> Icons.Rounded.Casino
                                    AnaSekme.SEPET -> Icons.Rounded.ShoppingBag
                                }
                                val secili = durum.aktifSekme == sekme
                                NavigationBarItem(
                                    selected = secili,
                                    onClick = {
                                        if (secili) {
                                            // Açık sekmeye tekrar dokununca en başa kaydır
                                            val liste = when (sekme) {
                                                AnaSekme.VITRIN -> vitrinListe
                                                AnaSekme.BALLAR -> ballarListe
                                                AnaSekme.FIRSATLAR -> firsatlarListe
                                                AnaSekme.SEPET -> sepetListe
                                            }
                                            kapsam.launch { liste.animateScrollToItem(0) }
                                        } else {
                                            viewModel.sekmeSec(sekme)
                                        }
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = bal.murekkep,
                                        selectedTextColor = bal.balKoyu,
                                        indicatorColor = bal.balAcik.copy(alpha = 0.55f),
                                    ),
                                    icon = {
                                        if (sekme == AnaSekme.SEPET && durum.toplamSepetAdedi > 0) {
                                            BadgedBox(
                                                badge = {
                                                    Badge(containerColor = bal.balAltin, contentColor = bal.murekkep) {
                                                        Text(durum.toplamSepetAdedi.toString())
                                                    }
                                                },
                                            ) {
                                                Icon(imageVector = ikon, contentDescription = sekme.etiket)
                                            }
                                        } else {
                                            Icon(imageVector = ikon, contentDescription = sekme.etiket)
                                        }
                                    },
                                    label = { Text(sekme.etiket) },
                                )
                            }
                        }
                    },
                ) { icBosluk ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(icBosluk),
                    ) {
                        AnimatedContent(
                            targetState = durum.aktifSekme,
                            transitionSpec = {
                                if (azalt) {
                                    fadeIn(tween(0)) togetherWith fadeOut(tween(0))
                                } else {
                                    // Sağdaki sekmeye geçerken içerik sağdan, soldakine geçerken soldan gelir
                                    val yon = if (targetState.ordinal > initialState.ordinal) 1 else -1
                                    (
                                        fadeIn(tween(durationMillis = 220, delayMillis = 70)) +
                                            slideInHorizontally(tween(300, easing = FastOutSlowInEasing)) { genislik -> yon * genislik / 12 }
                                        ) togetherWith (
                                        fadeOut(tween(durationMillis = 110)) +
                                            slideOutHorizontally(tween(300, easing = FastOutSlowInEasing)) { genislik -> -yon * genislik / 12 }
                                        )
                                }
                            },
                            label = "sekmeGecis",
                        ) { sekme ->
                            when (sekme) {
                                AnaSekme.VITRIN -> AnaEkran(
                                    durum = durum,
                                    onUrunSec = { id -> viewModel.sekmeSec(AnaSekme.BALLAR, id) },
                                    onTumBallar = { viewModel.sekmeSec(AnaSekme.BALLAR) },
                                    onYenile = viewModel::katalogYenile,
                                    listeDurumu = vitrinListe,
                                )
                                AnaSekme.BALLAR -> UrunlerEkran(
                                    durum = durum,
                                    onSepeteEkle = { id, gram -> viewModel.sepeteEkle(id, gram) },
                                    listeDurumu = ballarListe,
                                    islenenOdak = islenenOdak,
                                    onOdakIslendi = { islenenOdak = it },
                                )
                                AnaSekme.FIRSATLAR -> FirsatlarEkran(
                                    durum = durum,
                                    onCarkCevir = viewModel::carkCevir,
                                    onSepeteGit = { viewModel.sekmeSec(AnaSekme.SEPET) },
                                    onSoruGonder = viewModel::ariciyaSorGonder,
                                    listeDurumu = firsatlarListe,
                                )
                                AnaSekme.SEPET -> SepetEkran(
                                    durum = durum,
                                    onAdetDegistir = viewModel::sepetAdetDegistir,
                                    onSil = viewModel::sepetSil,
                                    onKuponDegistir = viewModel::kuponKoduGuncelle,
                                    onKuponDogrula = { viewModel.kuponDogrula() },
                                    onTeslimatGuncelle = viewModel::teslimatGuncelle,
                                    onSozlesmeOnay = viewModel::sozlesmeOnayla,
                                    onIyzicoOdemeBaslat = viewModel::iyzicoIleOdemeBaslat,
                                    onOdemeKapat = viewModel::odemePenceresiniKapat,
                                    onTakipYenile = viewModel::takipSiparisleriYenile,
                                    onMusteriBildirim = viewModel::musteriBildirimAyarla,
                                    onAdminBildirim = viewModel::adminBildirimAyarla,
                                    onAdminGiris = viewModel::adminGirisYap,
                                    onAdminCikis = viewModel::adminCikisYap,
                                    onArkaPlanSimdi = viewModel::arkaPlanSimdiCalistir,
                                    onDinamikRenkDegistir = viewModel::dinamikRenkDegistir,
                                    onBallaraGit = { viewModel.sekmeSec(AnaSekme.BALLAR) },
                                    listeDurumu = sepetListe,
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        viewModel.hedefSekmeYonlendir(intent.getStringExtra("hedefSekme"))
    }
}

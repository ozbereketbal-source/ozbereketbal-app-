package com.ozbereketbal.uygulama.ekran

import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.LazyListState
import android.graphics.Paint
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ozbereketbal.paylasilan.model.KuponYaniti
import com.ozbereketbal.uygulama.durum.BalUiDurumu
import com.ozbereketbal.uygulama.efekt.BalDamlasiButon
import com.ozbereketbal.uygulama.efekt.PetekArkaPlan
import com.ozbereketbal.uygulama.tema.LocalAzaltilmisHareket
import com.ozbereketbal.uygulama.tema.LocalBalRenkleri
import kotlinx.coroutines.launch
import kotlin.math.cos
import kotlin.math.sin

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FirsatlarEkran(
    durum: BalUiDurumu,
    onCarkCevir: ((KuponYaniti) -> Unit) -> Unit,
    onSepeteGit: () -> Unit,
    onSoruGonder: (String) -> Unit,
    modifier: Modifier = Modifier,
    listeDurumu: LazyListState = rememberLazyListState(),
) {
    val bal = LocalBalRenkleri.current
    val azalt = LocalAzaltilmisHareket.current
    val kapsam = rememberCoroutineScope()
    val aci = remember { Animatable(0f) }
    var soruMetni by remember { mutableStateOf("") }

    val dilimler = durum.carkYaniti.dilimler.ifEmpty { listOf(10, 25, 50, 100, 75, 20) }

    LazyColumn(
        state = listeDurumu,
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        // 1. Bal Peteği Fırsat Çarkı
        item {
            Card(
                shape = RoundedCornerShape(26.dp),
                colors = CardDefaults.cardColors(containerColor = bal.kagitIki),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    PetekArkaPlan(alfa = 0.14f)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Casino,
                                contentDescription = null,
                                tint = bal.balKoyu,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                text = "BAL PETEĞİ ÇARKI",
                                style = MaterialTheme.typography.labelSmall,
                                color = bal.balKoyu,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Çarkı çevirin, kupon kazanın",
                            style = MaterialTheme.typography.headlineMedium,
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "10 TL ile 100 TL arasında indirim kuponu anında hesabınıza tanımlanır ve iyzico ile Öde'de otomatik düşer.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(Modifier.height(18.dp))

                        Box(
                            modifier = Modifier.size(250.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            PetekCarkiCanvas(
                                dilimler = dilimler,
                                donusAcisi = aci.value,
                                modifier = Modifier.fillMaxSize(),
                            )
                            // Üst işaretçi ok
                            Canvas(
                                modifier = Modifier
                                    .align(Alignment.TopCenter)
                                    .size(28.dp),
                            ) {
                                val ok = Path().apply {
                                    moveTo(size.width * 0.15f, 0f)
                                    lineTo(size.width * 0.85f, 0f)
                                    lineTo(size.width * 0.5f, size.height)
                                    close()
                                }
                                drawPath(ok, color = bal.murekkep)
                            }
                        }

                        Spacer(Modifier.height(16.dp))

                        val kazandi = durum.carkYaniti.kod.isNotBlank()
                        if (!kazandi) {
                            BalDamlasiButon(
                                enabled = !durum.carkCevriliyor,
                                onClick = {
                                    onCarkCevir { sonuc ->
                                        val idx = (sonuc.dilim ?: 0).coerceIn(0, dilimler.lastIndex)
                                        val dilimAcisi = 360f / dilimler.size
                                        val hedef = 360f * 5f + (360f - (idx * dilimAcisi + dilimAcisi / 2f))
                                        kapsam.launch {
                                            if (azalt) {
                                                aci.snapTo(hedef % 360f)
                                            } else {
                                                aci.animateTo(
                                                    targetValue = hedef,
                                                    animationSpec = tween(durationMillis = 3200, easing = FastOutSlowInEasing),
                                                )
                                            }
                                        }
                                    }
                                },
                            ) {
                                if (durum.carkCevriliyor) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(18.dp),
                                        strokeWidth = 2.dp,
                                        color = Color(0xFF2B1A0B),
                                    )
                                    Spacer(Modifier.width(8.dp))
                                }
                                Text("Çarkı Çevir")
                            }
                        } else {
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = MaterialTheme.colorScheme.surface,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                ) {
                                    Text(
                                        text = "${durum.carkYaniti.tl} ₺ İndirim Kuponunuz Hazır",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = bal.balKoyu,
                                        fontWeight = FontWeight.Bold,
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = durum.carkYaniti.kod,
                                        style = MaterialTheme.typography.headlineMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                    )
                                    Spacer(Modifier.height(10.dp))
                                    BalDamlasiButon(onClick = onSepeteGit) {
                                        Text("Sepete Uygula ve Öde")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // 2. Arıcıya Sor Asistanı
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(bal.balAltin),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.SupportAgent,
                                contentDescription = null,
                                tint = Color(0xFF2B1A0B),
                            )
                        }
                        Column {
                            Text("Arıcıya Sor", style = MaterialTheme.typography.titleLarge)
                            Text(
                                text = "Hangi balı seçeceğinize birlikte karar verelim",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }

                    Spacer(Modifier.height(12.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        listOf(
                            "Az tatlı hangi balı önerirsiniz?",
                            "3 kg ve 5 kg teneke fiyatları neler?",
                            "Bal donarsa bozulur mu?",
                        ).forEach { ornek ->
                            AssistChip(
                                onClick = { onSoruGonder(ornek) },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Rounded.AutoAwesome,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp),
                                    )
                                },
                                label = { Text(ornek) },
                            )
                        }
                    }

                    Spacer(Modifier.height(12.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        durum.sohbetMesajlari.takeLast(8).forEach { msj ->
                            val kullanici = msj.rol == "user"
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = if (kullanici) Arrangement.End else Arrangement.Start,
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = if (kullanici) bal.murekkep else MaterialTheme.colorScheme.surfaceVariant,
                                    modifier = Modifier.fillMaxWidth(0.86f),
                                ) {
                                    Text(
                                        text = msj.metin.replace("**", ""),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = if (kullanici) bal.kagit else MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.padding(12.dp),
                                    )
                                }
                            }
                        }
                        if (durum.sohbetYaziyor) {
                            Text(
                                text = "Arıcı yanıt hazırlıyor…",
                                style = MaterialTheme.typography.bodySmall,
                                color = bal.balKoyu,
                            )
                        }
                    }

                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        OutlinedTextField(
                            value = soruMetni,
                            onValueChange = { soruMetni = it },
                            placeholder = { Text("Sorunuzu yazın…") },
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                        )
                        IconButton(
                            onClick = {
                                if (soruMetni.isNotBlank()) {
                                    onSoruGonder(soruMetni)
                                    soruMetni = ""
                                }
                            },
                            enabled = !durum.sohbetYaziyor && soruMetni.isNotBlank(),
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(bal.balAltin),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Send,
                                contentDescription = "Soruyu gönder",
                                tint = Color(0xFF2B1A0B),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PetekCarkiCanvas(
    dilimler: List<Int>,
    donusAcisi: Float,
    modifier: Modifier = Modifier,
) {
    val palet = listOf(
        Color(0xFFF7D276),
        Color(0xFFE3A21A),
        Color(0xFFC47916),
        Color(0xFF4A230B),
        Color(0xFFE6BA4C),
        Color(0xFFB86E12),
    )
    val yaziPaint = remember {
        Paint().apply {
            isAntiAlias = true
            textAlign = Paint.Align.CENTER
            textSize = 38f
            isFakeBoldText = true
        }
    }

    Canvas(modifier = modifier) {
        val cap = size.minDimension
        val r = cap / 2f
        val dilimAcisi = 360f / dilimler.size
        rotate(degrees = donusAcisi, pivot = center) {
            dilimler.forEachIndexed { idx, tutar ->
                val basAci = -90f + idx * dilimAcisi
                val renk = palet[idx % palet.size]
                drawArc(
                    color = renk,
                    startAngle = basAci,
                    sweepAngle = dilimAcisi,
                    useCenter = true,
                    topLeft = Offset(center.x - r, center.y - r),
                    size = Size(cap, cap),
                )
                drawArc(
                    color = Color(0xFF2B1A0B),
                    startAngle = basAci,
                    sweepAngle = dilimAcisi,
                    useCenter = true,
                    topLeft = Offset(center.x - r, center.y - r),
                    size = Size(cap, cap),
                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = 3f),
                )
                val ortaRadyan = Math.toRadians((basAci + dilimAcisi / 2f).toDouble())
                val tx = center.x + (r * 0.62f * cos(ortaRadyan)).toFloat()
                val ty = center.y + (r * 0.62f * sin(ortaRadyan)).toFloat() + 12f
                yaziPaint.color = if (renk == Color(0xFF4A230B)) Color(0xFFF7D276).toArgb() else Color(0xFF2B1A0B).toArgb()
                drawContext.canvas.nativeCanvas.drawText("${tutar}₺", tx, ty, yaziPaint)
            }
            drawCircle(
                color = Color(0xFF2B1A0B),
                radius = r * 0.20f,
                center = center,
            )
            drawCircle(
                color = Color(0xFFF7D276),
                radius = r * 0.16f,
                center = center,
            )
        }
    }
}

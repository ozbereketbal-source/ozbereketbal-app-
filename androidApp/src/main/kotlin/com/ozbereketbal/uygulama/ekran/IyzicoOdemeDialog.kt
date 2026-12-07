package com.ozbereketbal.uygulama.ekran

import android.annotation.SuppressLint
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.ozbereketbal.paylasilan.islem.SepetHesaplayici
import com.ozbereketbal.paylasilan.model.OdemeBaslatYaniti
import com.ozbereketbal.uygulama.tema.LocalBalRenkleri

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun IyzicoOdemeDialog(
    oturum: OdemeBaslatYaniti,
    onTamamlandi: (String) -> Unit,
) {
    val bal = LocalBalRenkleri.current
    var yukleniyor by remember { mutableStateOf(true) }

    Dialog(
        onDismissRequest = { onTamamlandi(oturum.konusma) },
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background,
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Üst güvenli başlık çubuğu
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(bal.iyzicoMavi)
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "iyzico ile Öde",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = "Tutar: ${SepetHesaplayici.kurusTlBicimle(oturum.odenecekKurus)} · Korumalı Alışveriş",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.88f),
                            )
                        }
                    }
                    IconButton(
                        onClick = { onTamamlandi(oturum.konusma) },
                        modifier = Modifier.size(48.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Ödeme penceresini kapat",
                            tint = Color.White,
                        )
                    }
                }

                if (yukleniyor) {
                    LinearProgressIndicator(
                        modifier = Modifier.fillMaxWidth(),
                        color = bal.iyzicoMavi,
                    )
                }

                Box(modifier = Modifier.weight(1f)) {
                    AndroidView(
                        factory = { ctx ->
                            WebView(ctx).apply {
                                settings.javaScriptEnabled = true
                                settings.domStorageEnabled = true
                                webViewClient = object : WebViewClient() {
                                    override fun onPageStarted(view: WebView?, url: String?, favicon: android.graphics.Bitmap?) {
                                        yukleniyor = true
                                    }

                                    override fun onPageFinished(view: WebView?, url: String?) {
                                        yukleniyor = false
                                        if (url != null && url.contains("/api/odeme-sonuc.php")) {
                                            // Sunucu ödeme sonucunu doğruladıktan sonra kısa gecikmeyle durumu yenile
                                            postDelayed({ onTamamlandi(oturum.konusma) }, 1400L)
                                        }
                                    }

                                    override fun shouldOverrideUrlLoading(
                                        view: WebView?,
                                        request: WebResourceRequest?,
                                    ): Boolean {
                                        val hedef = request?.url?.toString().orEmpty()
                                        return !(hedef.startsWith("https://"))
                                    }
                                }
                                loadUrl(oturum.url)
                            }
                        },
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }
        }
    }
}

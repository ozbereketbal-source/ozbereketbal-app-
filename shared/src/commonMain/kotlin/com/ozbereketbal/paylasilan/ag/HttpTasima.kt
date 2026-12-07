package com.ozbereketbal.paylasilan.ag

import kotlinx.serialization.json.Json

data class HttpYanit(
    val kod: Int,
    val govde: String,
)

/**
 * Platform-bağımsız HTTP taşıma sözleşmesi.
 * Android'de HttpURLConnection, gelecekte iOS'ta NSURLSession ile uygulanır.
 */
interface HttpTasima {
    suspend fun get(url: String, basliklar: Map<String, String> = emptyMap()): HttpYanit
    suspend fun postJson(
        url: String,
        govde: String,
        basliklar: Map<String, String> = emptyMap(),
    ): HttpYanit
}

object JsonYardimci {
    val ayarli: Json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        encodeDefaults = true
        coerceInputValues = true
    }
}

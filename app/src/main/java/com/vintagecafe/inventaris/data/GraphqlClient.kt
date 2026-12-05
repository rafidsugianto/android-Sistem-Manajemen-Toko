package com.vintagecafe.inventaris.data

import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.util.concurrent.TimeUnit

object GraphqlClient {
    /**
     * Emulator Android: http://10.0.2.2:3000/graphql
     * HP Android asli (1 Wi-Fi): ganti ke IP laptop, misal http://192.168.1.10:3000/graphql
     */
    const val BASE_URL = "http://10.0.2.2:3000/graphql"

    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .build()

    private val JSON_MEDIA = "application/json; charset=utf-8".toMediaType()

    fun execute(query: String, variables: JSONObject? = null, token: String? = null): JSONObject {
        val payload = JSONObject().apply {
            put("query", query)
            if (variables != null) put("variables", variables)
        }

        val req = Request.Builder()
            .url(BASE_URL)
            .post(payload.toString().toRequestBody(JSON_MEDIA))
            .addHeader("Content-Type", "application/json")
            .apply {
                if (!token.isNullOrBlank()) addHeader("Authorization", "Bearer $token")
            }
            .build()

        client.newCall(req).execute().use { res ->
            val raw = res.body?.string().orEmpty().ifBlank { "{}" }
            val json = JSONObject(raw)
            val errors = json.optJSONArray("errors")
            if (errors != null && errors.length() > 0) {
                val msg = errors.optJSONObject(0)?.optString("message") ?: "Permintaan GraphQL gagal."
                throw IllegalStateException(msg)
            }
            if (!res.isSuccessful) {
                throw IllegalStateException("Server error (${res.code})")
            }
            return json.optJSONObject("data") ?: JSONObject()
        }
    }
}

package com.tuapp.poker

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request

object RemoteJsonHelper {
    private const val URL =
        "https://raw.githubusercontent.com/LandyOlmedo/instrucciones/main/manos_poker.json"

    private val client by lazy { OkHttpClient() }
    private val gson by lazy { Gson() }

    suspend fun cargarManosDesdeGitHub(): List<ManoPoker> = withContext(Dispatchers.IO) {
        val request = Request.Builder().url(URL).build()
        client.newCall(request).execute().use { resp ->
            if (!resp.isSuccessful) throw IllegalStateException("HTTP ${resp.code}")
            val body = resp.body?.string() ?: throw IllegalStateException("Respuesta vacía")
            val tipoLista = object : TypeToken<List<ManoPoker>>() {}.type
            gson.fromJson<List<ManoPoker>>(body, tipoLista)
        }
    }
}

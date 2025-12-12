package com.tuapp.poker

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.io.IOException
import java.io.InputStream
import java.nio.charset.Charset

/**
 * Helper para leer y parsear el JSON de manos de poker
 */
object JsonHelper {
    
    /**
     * Lee el archivo JSON desde assets y devuelve una lista de ManoPoker
     * 
     * @param context Context de la aplicación
     * @param fileName Nombre del archivo JSON (ej: "manos_poker.json")
     * @return Lista de ManoPoker o null si hay error
     */
    fun cargarManosDesdeAssets(context: Context, fileName: String = "manos_poker.json"): List<ManoPoker>? {
        return try {
            val json = leerJsonDesdeAssets(context, fileName)
            val gson = Gson()
            val tipoLista = object : TypeToken<List<ManoPoker>>() {}.type
            gson.fromJson(json, tipoLista)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
    
    /**
     * Lee el contenido de un archivo desde assets
     */
    private fun leerJsonDesdeAssets(context: Context, fileName: String): String {
        var inputStream: InputStream? = null
        return try {
            inputStream = context.assets.open(fileName)
            val size = inputStream.available()
            val buffer = ByteArray(size)
            inputStream.read(buffer)
            String(buffer, Charset.forName("UTF-8"))
        } catch (e: IOException) {
            e.printStackTrace()
            ""
        } finally {
            inputStream?.close()
        }
    }
}

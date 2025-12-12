package com.tuapp.poker

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity

/**
 * Ejemplo de cómo usar el JsonHelper para cargar las manos de poker
 */
class EjemploActivity : AppCompatActivity() {
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Cargar las manos desde el JSON
        val manos = JsonHelper.cargarManosDesdeAssets(this)
        
        // Usar las manos
        manos?.forEach { mano ->
            println("${mano.mano}: ${mano.puntos} puntos")
        }
        
        // Ejemplo: Buscar una mano específica
        val escalera = manos?.find { it.mano == "Escalera" }
        escalera?.let {
            println("La escalera vale ${it.puntos} puntos")
        }
        
        // Ejemplo: Ordenar por puntos
        val manosOrdenadas = manos?.sortedByDescending { it.puntos }
        
        // Ejemplo: Filtrar manos con más de 3 puntos
        val manosAltas = manos?.filter { it.puntos > 3 }
    }
}

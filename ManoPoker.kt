package com.tuapp.poker

import com.google.gson.annotations.SerializedName

/**
 * Clase de datos que representa una mano de poker
 */
data class ManoPoker(
    @SerializedName("mano")
    val mano: String,
    
    @SerializedName("puntos")
    val puntos: Int
)

package com.example.actividad2_tema4

import androidx.annotation.DrawableRes

data class Tienda(
    val nombre: String,
    val calle: String,
    val productoPrincipal: String,
    val latitud: Double,
    val longitud: Double,
    val descripcion: String,
    val oferta: Boolean,
    @DrawableRes val foto: Int
)

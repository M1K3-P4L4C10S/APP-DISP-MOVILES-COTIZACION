package com.example.cotizacion

data class Solicitud(
    val nombre_cliente: String? = null,
    val telefono: String? = null,
    val servicio: String? = null,
    val mensaje: String? = null,
    val timestamp: Long? = null,
    val uid_cliente: String? = null
)
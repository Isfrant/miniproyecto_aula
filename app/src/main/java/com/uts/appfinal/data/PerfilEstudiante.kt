package com.uts.appfinal.data

 data class PerfilEstudiante (

val nombre: String = "",
val codigo: String = "",
val facultad: Facultad? = null,
val correoInstitucional: String = ""
) {
    val estaCompleto: Boolean
    get() = nombre.isNotBlank() && codigo.isNotBlank() && facultad != null
}

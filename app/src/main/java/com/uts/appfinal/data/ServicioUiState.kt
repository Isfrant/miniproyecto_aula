package com.uts.appfinal.data

data class ServiciosUiState(
    // Módulo 1: Registro y Perfil Académico
    val nombreInput: String = "",
    val codigoInput: String = "",
    val facultadSeleccionada: Facultad? = null,
    val perfilGuardado: PerfilEstudiante = PerfilEstudiante(),
    val perfilesGuardados: List<PerfilEstudiante> = emptyList(),
    val mensajePerfil: String? = null,

    // Módulo 2: Liquidación
    val cursosDisponibles: List<CursoLibre> = emptyList(),
    val cursoSeleccionado: CursoLibre? = null,
    val tieneBecaUts: Boolean = false,
    val financiaIcetex: Boolean = false,
    val mensajeLiquidacion: String? = null,

    // Módulo 3: Historial separado por código de estudiante
    val liquidacionesPorEstudiante: Map<String, List<Liquidacion>> = emptyMap()
) {
    val historialLiquidaciones: List<Liquidacion>
        get() = liquidacionesPorEstudiante[perfilGuardado.codigo].orEmpty()

    val puedeLiquidar: Boolean
        get() = perfilGuardado.estaCompleto && cursoSeleccionado != null

    val totalAcumulado: Double
        get() = historialLiquidaciones.sumOf { it.totalPagar }
}
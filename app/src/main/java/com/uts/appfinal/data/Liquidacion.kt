package com.uts.appfinal.data

public class Liquidacion (
    val id: Int,
    val curso: CursoLibre,
    val tieneBecaUts: Boolean,
    val financiaIcetex: Boolean,
    val costoBase: Double,
    val montoDescuentoBeca: Double,
    val montoRecargoIcetex: Double,
    val totalPagar: Double
)
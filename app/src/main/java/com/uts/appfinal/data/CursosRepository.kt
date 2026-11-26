package com.uts.appfinal.data

class CursosRepository {
    fun obtenerCursosLibres(): List<CursoLibre> = listOf(
        CursoLibre(id = "ing-tec", nombre = "Inglés Técnico", costoBase = 320_000.0),
        CursoLibre(id = "prog-web", nombre = "Programación Web", costoBase = 450_000.0),
        CursoLibre(id = "ciberseg", nombre = "Ciberseguridad", costoBase = 520_000.0)
    )

}
package com.uts.appfinal.viewmodel

import androidx.lifecycle.ViewModel
import androidx.room.util.copy
import com.uts.appfinal.data.CursosRepository
import com.uts.appfinal.data.CursoLibre
import com.uts.appfinal.data.Facultad
import com.uts.appfinal.data.PerfilEstudiante
import com.uts.appfinal.data.ServiciosUiState
import com.uts.appfinal.data.Liquidacion
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.text.Normalizer

class ServiciosViewModel(
    private val repository: CursosRepository = CursosRepository()
) : ViewModel() {
    private val cursosIniciales = repository.obtenerCursosLibres()
    private val _uiState = MutableStateFlow(
        ServiciosUiState(
            cursosDisponibles = cursosIniciales,
            cursoSeleccionado = cursosIniciales.firstOrNull()
        )
    )
    val uiState: StateFlow<ServiciosUiState> = _uiState.asStateFlow()

    fun onNombreChange(nuevoNombre: String) {
        _uiState.update { it.copy(nombreInput = nuevoNombre, mensajePerfil = null) }
    }

    fun onCodigoChange(nuevoCodigo: String) {
        val soloDigitos = nuevoCodigo.filter { it.isDigit() }
        _uiState.update { it.copy(codigoInput = soloDigitos, mensajePerfil = null) }
    }

    fun onFacultadChange(facultad: Facultad) {
        _uiState.update { it.copy(facultadSeleccionada = facultad, mensajePerfil = null) }
    }

    fun guardarPerfil() {
        val current = _uiState.value
        val nombreLimpio = current.nombreInput.trim()
        val codigoLimpio = current.codigoInput.trim()
        val facultad = current.facultadSeleccionada

        if (nombreLimpio.isBlank() || codigoLimpio.isBlank() || facultad == null) {
            _uiState.update {
                it.copy(mensajePerfil = "Completa nombre, código estudiantil y facultad.")
            }
            return
        }

        val correoGenerado = generarCorreoInstitucional(nombreLimpio, codigoLimpio)
        val nuevoPerfil = PerfilEstudiante(
            nombre = nombreLimpio,
            codigo = codigoLimpio,
            facultad = facultad,
            correoInstitucional = correoGenerado
        )

        _uiState.update { state ->
            val listaActualizada = listOf(nuevoPerfil) + state.perfilesGuardados.filterNot { it.codigo == codigoLimpio }
            state.copy(
                perfilGuardado = nuevoPerfil,
                perfilesGuardados = listaActualizada,
                nombreInput = "",
                codigoInput = "",
                mensajePerfil = "Perfil guardado (${listaActualizada.size} registrados)."
            )
        }
    }


    fun seleccionarPerfil(perfil: PerfilEstudiante) {
        _uiState.update {
            it.copy(
                perfilGuardado = perfil,
                nombreInput = perfil.nombre,
                codigoInput = perfil.codigo,
                facultadSeleccionada = perfil.facultad,
                mensajePerfil = "Perfil activo: ${perfil.nombre}",
                tieneBecaUts = false,
                financiaIcetex = false,
                mensajeLiquidacion = null
            )
        }
    }
    private fun generarCorreoInstitucional(nombre: String, codigo: String): String {
        val sinAcentos = Normalizer.normalize(nombre.lowercase().trim(), Normalizer.Form.NFD)
            .replace("\\p{InCombiningDiacriticalMarks}+".toRegex(), "")
        val partesNombre = sinAcentos
            .split("\\s+".toRegex())
            .filter { it.isNotBlank() }
            .joinToString(".")
        return "$partesNombre.$codigo@uts.edu.co"
    }

    fun onCursoSeleccionado(curso: CursoLibre) {
        _uiState.update { it.copy(cursoSeleccionado = curso, mensajeLiquidacion = null) }
    }

    fun onBecaUtsChange(activa: Boolean) {
        _uiState.update { it.copy(tieneBecaUts = activa, mensajeLiquidacion = null) }
    }

    fun onIcetexChange(activo: Boolean) {
        _uiState.update { it.copy(financiaIcetex = activo, mensajeLiquidacion = null) }
    }

    fun liquidarMatricula() {
        val current = _uiState.value
        val curso = current.cursoSeleccionado

        if (!current.perfilGuardado.estaCompleto) {
            _uiState.update {
                it.copy(mensajeLiquidacion = "Primero registra y guarda tu perfil en el Módulo 1.")
            }
            return
        }
        if (curso == null) return

        val codigoEstudiante = current.perfilGuardado.codigo
        val historialActual = current.liquidacionesPorEstudiante[codigoEstudiante].orEmpty()

        val base = curso.costoBase
        val descuentoBeca = if (current.tieneBecaUts) base * 0.50 else 0.0
        val subtotal = base - descuentoBeca
        val recargoIcetex = if (current.financiaIcetex) subtotal * 0.05 else 0.0
        val total = subtotal + recargoIcetex

        val nuevaLiquidacion = Liquidacion(
            id = historialActual.size + 1, // Numeración independiente (#1, #2...) por estudiante
            curso = curso,
            tieneBecaUts = current.tieneBecaUts,
            financiaIcetex = current.financiaIcetex,
            costoBase = base,
            montoDescuentoBeca = descuentoBeca,
            montoRecargoIcetex = recargoIcetex,
            totalPagar = total
        )

        val nuevoHistorialEstudiante = listOf(nuevaLiquidacion) + historialActual

        _uiState.update {
            it.copy(
                liquidacionesPorEstudiante = it.liquidacionesPorEstudiante + (codigoEstudiante to nuevoHistorialEstudiante),
                mensajeLiquidacion = "Liquidación #${nuevaLiquidacion.id} agregada a ${current.perfilGuardado.nombre}."
            )
        }
    }
}
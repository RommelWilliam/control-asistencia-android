package com.example.proyectoaplicacion.data

import androidx.room.*

@Dao
interface RegistroDao {
    @Insert
    suspend fun insertar(registro: Registro)

    @Query("SELECT * FROM registro WHERE idEmpleado = :idEmpleado")
    suspend fun obtenerPorEmpleado(idEmpleado: Int): List<Registro>
    @Query("SELECT * FROM registro WHERE idEmpleado = :idEmpleado ORDER BY id DESC LIMIT 1")
    suspend fun obtenerUltimoRegistro(idEmpleado: Int): Registro?
}
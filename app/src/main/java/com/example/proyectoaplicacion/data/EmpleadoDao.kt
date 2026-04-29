package com.example.proyectoaplicacion.data



import androidx.room.*

@Dao
interface EmpleadoDao {
    @Insert
    suspend fun insertar(empleado: Empleado)

    @Query("SELECT * FROM empleado WHERE correo = :correo AND contrasena = :contrasena")
    suspend fun login(correo: String, contrasena: String): Empleado?

    @Query("SELECT * FROM empleado WHERE correo = :correo LIMIT 1")
    suspend fun buscarPorCorreo(correo: String): Empleado?

    @Query("SELECT * FROM empleado")
    suspend fun obtenerTodos(): List<Empleado>
}
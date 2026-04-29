package com.example.proyectoaplicacion.data
import androidx.room.Entity
import androidx.room.PrimaryKey
@Entity(tableName = "empleado")
data class Empleado(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val nombre: String,
    val correo: String,
    val contrasena: String


)

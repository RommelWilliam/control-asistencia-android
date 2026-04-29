package com.example.proyectoaplicacion.data
import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.*
@Entity(tableName = "registro")

data class Registro(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val idEmpleado: Int,
    val tipo: String, // "Entrada" o "Salida"
    val fechaHora: String



)

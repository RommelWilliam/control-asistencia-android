package com.example.proyectoaplicacion.activities

import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.proyectoaplicacion.R
import com.example.proyectoaplicacion.data.AppDatabase
import com.example.proyectoaplicacion.data.Empleado
import kotlinx.coroutines.launch
import es.dmoral.toasty.Toasty

class LoginActivity : AppCompatActivity() {

    private lateinit var etCorreo: EditText
    private lateinit var etContrasena: EditText
    private lateinit var btnIniciarSesion: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        etCorreo = findViewById(R.id.etCorreo)
        etContrasena = findViewById(R.id.etContrasena)
        btnIniciarSesion = findViewById(R.id.btnIniciarSesion)

        val db = AppDatabase.getDatabase(this)
        val dao = db.empleadoDao()

        // Insertar usuario de prueba si no existe
        lifecycleScope.launch {
            val usuarioExistente = dao.buscarPorCorreo("rommel@gmail.com")
            if (usuarioExistente == null) {
                dao.insertar(
                    Empleado(
                        nombre = "Rommel Cubias",
                        correo = "rommel@gmail.com",
                        contrasena = "abc"
                    )
                )
            }
        }

        btnIniciarSesion.setOnClickListener {
            val correo = etCorreo.text.toString()
            val contrasena = etContrasena.text.toString()

            if (correo.isNotBlank() && contrasena.isNotBlank()) {
                lifecycleScope.launch {
                    val empleado = dao.login(correo, contrasena)

                    if (empleado != null) {
                        Toasty.success(this@LoginActivity, "Bienvenido, ${empleado.nombre}", Toasty.LENGTH_SHORT).show()
                        val intent = Intent(this@LoginActivity, MainActivity::class.java)
                        intent.putExtra("idEmpleado", empleado.id)
                        startActivity(intent)
                        finish()
                    } else {
                        Toasty.info(this@LoginActivity, "Credenciales incorrectas", Toasty.LENGTH_SHORT).show()
                    }
                }
            } else {
                Toast.makeText(this, "Llená todos los campos", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
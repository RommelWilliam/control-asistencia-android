package com.example.proyectoaplicacion.activities

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.proyectoaplicacion.R
import com.example.proyectoaplicacion.data.AppDatabase
import com.example.proyectoaplicacion.data.Registro
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : AppCompatActivity() {

    private val REQUEST_CODE_QR = 1001
    private var idEmpleado: Int = -1

    private lateinit var tvUltimaMarcacion: TextView
    private lateinit var btnEscanearQR: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        idEmpleado = intent.getIntExtra("idEmpleado", -1)

        tvUltimaMarcacion = findViewById(R.id.tvUltimaMarcacion)
        btnEscanearQR = findViewById(R.id.btnEscanearQR)

        btnEscanearQR.setOnClickListener {
            val intent = Intent(this@MainActivity, EscanerQRActivity::class.java)
            intent.putExtra("idEmpleado", idEmpleado)
            startActivityForResult(intent, REQUEST_CODE_QR)
        }

        mostrarUltimaMarcacion()
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == REQUEST_CODE_QR && resultCode == Activity.RESULT_OK) {
            val contenidoQR = data?.getStringExtra("qrContenido")

            if (contenidoQR != null && idEmpleado != -1) {
                val tipo = if (contenidoQR.contains("entrada", ignoreCase = true)) {
                    "Entrada"
                } else {
                    "Salida"
                }

                val fechaHora = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())

                val registro = Registro(
                    idEmpleado = idEmpleado,
                    tipo = tipo,
                    fechaHora = fechaHora
                )

                val db = AppDatabase.getDatabase(applicationContext)

                CoroutineScope(Dispatchers.IO).launch {
                    db.registroDao().insertar(registro)
                    withContext(Dispatchers.Main) {
                        Toast.makeText(this@MainActivity, "Marcación registrada como $tipo", Toast.LENGTH_SHORT).show()
                        mostrarUltimaMarcacion()
                    }
                }
            } else {
                Toast.makeText(this, "Error al registrar la marcación", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun mostrarUltimaMarcacion() {
        val db = AppDatabase.getDatabase(applicationContext)

        CoroutineScope(Dispatchers.IO).launch {
            val ultimo = db.registroDao().obtenerUltimoRegistro(idEmpleado)
            withContext(Dispatchers.Main) {
                if (ultimo != null) {
                    tvUltimaMarcacion.text = "Última marcación: ${ultimo.tipo} - ${ultimo.fechaHora}"
                } else {
                    tvUltimaMarcacion.text = "No hay marcaciones registradas."
                }
            }
        }
    }
}

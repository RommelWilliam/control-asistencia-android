package com.example.proyectoaplicacion.activities

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.NotificationCompat
import androidx.lifecycle.lifecycleScope
import com.example.proyectoaplicacion.R
import com.example.proyectoaplicacion.data.AppDatabase
import com.example.proyectoaplicacion.data.Registro
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*
import com.google.zxing.integration.android.IntentIntegrator
import es.dmoral.toasty.Toasty

class EscanerQRActivity : AppCompatActivity() {

    private var idEmpleado: Int = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        idEmpleado = intent.getIntExtra("idEmpleado", -1)

        val integrator = IntentIntegrator(this)
        integrator.setDesiredBarcodeFormats(IntentIntegrator.QR_CODE)
        integrator.setPrompt("Escaneá el código QR")
        integrator.setCameraId(0)
        integrator.setBeepEnabled(true)
        integrator.setBarcodeImageEnabled(true)
        integrator.setOrientationLocked(false)
        integrator.initiateScan()
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        val result = IntentIntegrator.parseActivityResult(requestCode, resultCode, data)
        if (result != null) {
            val contenidoQR = result.contents?.trim()?.lowercase()
            if (contenidoQR == "marcar") {
                Toasty.success(this, "QR escaneado correctamente", Toasty.LENGTH_SHORT).show()

                val fechaHora = obtenerFechaHoraActual()

                lifecycleScope.launch {
                    val db = AppDatabase.getDatabase(this@EscanerQRActivity)
                    val registros = db.registroDao().obtenerPorEmpleado(idEmpleado)

                    val tipo = if (registros.isEmpty() || registros.last().tipo == "Salida") {
                        "Entrada"
                    } else {
                        "Salida"
                    }

                    val nuevoRegistro = Registro(
                        idEmpleado = idEmpleado,
                        tipo = tipo,
                        fechaHora = fechaHora
                    )

                    db.registroDao().insertar(nuevoRegistro)
                    mostrarNotificacion(tipo)

                    Toast.makeText(
                        this@EscanerQRActivity,
                        "Marcación de $tipo registrada",
                        Toast.LENGTH_LONG
                    ).show()

                    finish()
                }
            } else {
                Toasty.warning(this, "QR inválido. Solo se aceptan códigos con la palabra 'marcar'.", Toasty.LENGTH_SHORT).show()
                setResult(RESULT_CANCELED)
                finish()
            }
        } else {
            super.onActivityResult(requestCode, resultCode, data)
        }
    }

    private fun obtenerFechaHoraActual(): String {
        val formato = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
        return formato.format(Date())
    }

    private fun mostrarNotificacion(tipo: String) {
        val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channelId = "marcacion_channel"

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Canal de Marcación",
                NotificationManager.IMPORTANCE_DEFAULT
            )
            manager.createNotificationChannel(channel)
        }

        val builder = NotificationCompat.Builder(this, channelId)
            .setSmallIcon(R.drawable.ic_marcacion)
            .setContentTitle("Marcación registrada")
            .setContentText("Tu ${tipo.lowercase()} fue registrada correctamente.")
            .setAutoCancel(true)

        manager.notify(1, builder.build())
    }
}

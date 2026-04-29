package com.example.proyectoaplicacion.activities

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity
import com.airbnb.lottie.LottieAnimationView
import com.example.proyectoaplicacion.R

class SplashActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)
        val lottieAnim = findViewById<LottieAnimationView>(R.id.lottieAnimacion)
        lottieAnim.setAnimation(R.raw.loading)
        lottieAnim.playAnimation()


        Handler(Looper.getMainLooper()).postDelayed({
            val sharedPref = getSharedPreferences("sesion_empleado", MODE_PRIVATE)
            val idEmpleado = sharedPref.getInt("idEmpleado", -1)

            if (idEmpleado != -1) {
                val intent = Intent(this, MainActivity::class.java)
                intent.putExtra("idEmpleado", idEmpleado)
                startActivity(intent)
            } else {
                startActivity(Intent(this, LoginActivity::class.java))
            }

            finish()
        }, 3000)
    }
}
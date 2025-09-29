package com.example.cotizacion

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth


class AdminMenuActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin_menu)

        auth = FirebaseAuth.getInstance()

        val btnCotizaciones: Button = findViewById(R.id.btnCotizaciones)
        val btnRegistrar: Button = findViewById(R.id.btnRegistrar)
        val btnFechas: Button = findViewById(R.id.btnFechas)
        val btnCerrarSesion: Button = findViewById(R.id.btnCerrarSesion)

        btnCotizaciones.setOnClickListener {
            startActivity(Intent(this, SolicitudesActivity::class.java))
        }

        btnRegistrar.setOnClickListener {
            startActivity(Intent(this, AdminActivity::class.java))
        }

        btnFechas.setOnClickListener {
            startActivity(Intent( this, AdminCalendarActivity::class.java))
        }


        btnCerrarSesion.setOnClickListener {
            auth.signOut()
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }
}

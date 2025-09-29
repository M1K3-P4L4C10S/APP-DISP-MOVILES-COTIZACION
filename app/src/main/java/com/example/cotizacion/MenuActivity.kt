package com.example.cotizacion

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth

class MenuActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_menu)

        val btnCerrarSesion = findViewById<Button>(R.id.btnCerrarSesion)
        val boton1 = findViewById<Button>(R.id.boton1)
        val boton2 = findViewById<Button>(R.id.boton2)
        val boton3 = findViewById<Button>(R.id.boton3)
        val btnFechas = findViewById<Button>(R.id.btnFechas)

        boton1.setOnClickListener {
            startActivity(Intent(this, MenuOpcionUnoActivity::class.java))
        }

        boton2.setOnClickListener {
            startActivity(Intent(this, MenuOpcionDosActivity::class.java))
        }

        boton3.setOnClickListener {
            startActivity(Intent(this, MenuOpcionTresActivity::class.java))
        }

        btnFechas.setOnClickListener {
            startActivity(Intent(this, ClienteCalendarActivity::class.java))
        }

        btnCerrarSesion.setOnClickListener {
            FirebaseAuth.getInstance().signOut()
            val intent = Intent(this, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }
    }
}
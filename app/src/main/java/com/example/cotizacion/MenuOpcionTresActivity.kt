package com.example.cotizacion

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*

class MenuOpcionTresActivity : AppCompatActivity() {

    private val database = FirebaseDatabase.getInstance().reference
    private val auth = FirebaseAuth.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_menu_opcion_tres)

        val textoCaja3 = findViewById<TextView>(R.id.textoCaja)
        val btnSolicitar3 = findViewById<Button>(R.id.btnSolicitar)
        val btnRegresar3 = findViewById<Button>(R.id.btnRegresar)
        val contactoInfoNumero = findViewById<TextView>(R.id.contactoInfoNumero)

        contactoInfoNumero.setOnClickListener {
            val clipboard = getSystemService(CLIPBOARD_SERVICE) as android.content.ClipboardManager
            val clip = android.content.ClipData.newPlainText("Número de contacto", contactoInfoNumero.text)
            clipboard.setPrimaryClip(clip)
            Toast.makeText(this, "Número copiado al portapapeles", Toast.LENGTH_SHORT).show()
        }

        btnSolicitar3.setOnClickListener { val uid = auth.currentUser?.uid ?: return@setOnClickListener

            database.child("usuarios").child(uid).addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val nombreCliente = snapshot.child("nombre").getValue(String::class.java) ?: "Cliente desconocido"
                    val telefono = snapshot.child("telefono").getValue(String::class.java) ?: "No disponible"
                    val servicio = textoCaja3.text.toString()

                    val solicitud = mapOf(
                        "uid_cliente" to uid,
                        "nombre_cliente" to nombreCliente,
                        "telefono" to telefono,
                        "servicio" to servicio,
                        "timestamp" to System.currentTimeMillis()
                    )

                    val solicitudId = database.child("solicitudes").push().key
                    database.child("solicitudes").child(solicitudId!!).setValue(solicitud)

                    Toast.makeText(applicationContext, "Solicitud enviada", Toast.LENGTH_SHORT).show()
                }

                override fun onCancelled(error: DatabaseError) {
                    Toast.makeText(applicationContext, "Error al enviar solicitud", Toast.LENGTH_SHORT).show()
                }
            })
        }

        btnRegresar3.setOnClickListener {
            finish()
        }
    }
}
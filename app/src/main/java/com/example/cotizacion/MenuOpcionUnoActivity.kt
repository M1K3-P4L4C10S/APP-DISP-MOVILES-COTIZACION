package com.example.cotizacion

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*
import okhttp3.*
import org.json.JSONObject
import java.io.IOException
import okhttp3.MediaType.Companion.toMediaTypeOrNull

class MenuOpcionUnoActivity : AppCompatActivity() {

    private val database = FirebaseDatabase.getInstance().reference
    private val auth = FirebaseAuth.getInstance()
    private val serverKey = "AAAA...TU_SERVER_KEY..." // 🔐 Reemplaza con tu Server Key real

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_menu_opcion_uno)

        val textoCaja = findViewById<TextView>(R.id.textoCaja)
        val btnSolicitar = findViewById<Button>(R.id.btnSolicitar)
        val btnRegresar = findViewById<Button>(R.id.btnRegresar)
        val contactoInfoNumero = findViewById<TextView>(R.id.contactoInfoNumero)

        contactoInfoNumero.setOnClickListener {
            val clipboard = getSystemService(CLIPBOARD_SERVICE) as android.content.ClipboardManager
            val clip = android.content.ClipData.newPlainText("Número de contacto", contactoInfoNumero.text)
            clipboard.setPrimaryClip(clip)
            Toast.makeText(this, "Número copiado al portapapeles", Toast.LENGTH_SHORT).show()
        }

        btnSolicitar.setOnClickListener {
            val uidCliente = auth.currentUser?.uid ?: return@setOnClickListener

            database.child("usuarios").child(uidCliente)
                .addListenerForSingleValueEvent(object : ValueEventListener {
                    override fun onDataChange(snapshot: DataSnapshot) {
                        val nombreCliente = snapshot.child("nombre").getValue(String::class.java) ?: "Cliente desconocido"
                        val numero = snapshot.child("telefono").getValue(String::class.java) ?: "Sin número"
                        val servicio = textoCaja.text.toString()
                        val mensaje = "El cliente solicita una cotización."

                        val solicitudRef = database.child("solicitudes").push()
                        val datos = mapOf(
                            "nombre_cliente" to nombreCliente,
                            "telefono" to numero,
                            "servicio" to servicio,
                            "mensaje" to mensaje,
                            "timestamp" to System.currentTimeMillis(),
                            "uid_cliente" to uidCliente
                        )
                        solicitudRef.setValue(datos)

                        database.child("usuarios").orderByChild("rol").equalTo("admin")
                            .addListenerForSingleValueEvent(object : ValueEventListener {
                                override fun onDataChange(adminSnapshot: DataSnapshot) {
                                    for (admin in adminSnapshot.children) {
                                        val token = admin.child("token").getValue(String::class.java)
                                        if (!token.isNullOrEmpty()) {
                                            enviarNotificacion(
                                                token,
                                                "Nueva solicitud",
                                                "$nombreCliente solicita una cotización de: $servicio"
                                            )
                                        }
                                    }
                                    Toast.makeText(applicationContext, "Solicitud enviada", Toast.LENGTH_SHORT).show()
                                }

                                override fun onCancelled(error: DatabaseError) {}
                            })
                    }

                    override fun onCancelled(error: DatabaseError) {}
                })
        }

        btnRegresar.setOnClickListener {
            finish()
        }
    }

    private fun enviarNotificacion(token: String, titulo: String, mensaje: String) {
        val client = OkHttpClient()
        val json = JSONObject()
        val notification = JSONObject()

        notification.put("title", titulo)
        notification.put("body", mensaje)
        json.put("to", token)
        json.put("notification", notification)

        val body = RequestBody.create("application/json; charset=utf-8".toMediaTypeOrNull(), json.toString())
        val request = Request.Builder()
            .url("https://fcm.googleapis.com/fcm/send")
            .addHeader("Authorization", "key=$serverKey")
            .addHeader("Content-Type", "application/json")
            .post(body)
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {}
            override fun onResponse(call: Call, response: Response) {}
        })
    }
}
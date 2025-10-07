package com.example.cotizacion

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.materialswitch.MaterialSwitch
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import org.json.JSONObject
import java.io.IOException

class MenuOpcionUnoActivity : AppCompatActivity() {

    private val database = FirebaseDatabase.getInstance().reference
    private val auth = FirebaseAuth.getInstance()
    private val serverKey = "AAAA...TU_SERVER_KEY..." // 🔐

    private val http = OkHttpClient()

    // ======== CONFIG PAGO ========
    private val precioTotal = 150000            // $1,500.00 MXN => centavos
    private val porcentajeAnticipo = 0.20       // 20% anticipo
    private val backendCreateCheckout =
        "https://pdf.sunderteck.com/crear_checkout_session.php"   // cambia por tu URL
    // ==============================

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_menu_opcion_uno)
        handleDeepLink(intent)

        val textoCaja = findViewById<TextView>(R.id.textoCaja)
        val btnSolicitar = findViewById<Button>(R.id.btnSolicitar)
        val btnRegresar = findViewById<Button>(R.id.btnRegresar)
        val contactoInfoNumero = findViewById<TextView>(R.id.contactoInfoNumero)

        // NUEVOS (para Stripe)
        val switchAnticipo = findViewById<MaterialSwitch>(R.id.switchAnticipo)
        val tvMonto = findViewById<TextView>(R.id.tvMonto)
        val btnPagarStripe = findViewById<Button>(R.id.btnPagarStripe)

        // Copiar teléfono
        contactoInfoNumero.setOnClickListener {
            val clipboard = getSystemService(CLIPBOARD_SERVICE) as android.content.ClipboardManager
            val clip = android.content.ClipData.newPlainText("Número de contacto", contactoInfoNumero.text)
            clipboard.setPrimaryClip(clip)
            Toast.makeText(this, "Número copiado al portapapeles", Toast.LENGTH_SHORT).show()
        }

        // Tu flujo actual: crea solicitud y notifica admins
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

        btnRegresar.setOnClickListener { finish() }

        // ======== UI de pago ========
        fun montoActualCentavos(): Int =
            if (switchAnticipo?.isChecked == true) (precioTotal * porcentajeAnticipo).toInt() else precioTotal

        fun actualizarMonto() {
            tvMonto?.let {
                val m = montoActualCentavos() / 100.0
                it.text = "Monto a pagar: $${"%,.2f".format(m)}"
            }
            btnPagarStripe?.text =
                if (switchAnticipo?.isChecked == true) "Pagar anticipo (Stripe)" else "Pagar total (Stripe)"
        }
        switchAnticipo?.setOnCheckedChangeListener { _, _ -> actualizarMonto() }
        actualizarMonto()

        btnPagarStripe?.setOnClickListener {
            val uidCliente = auth.currentUser?.uid
            if (uidCliente == null) {
                Toast.makeText(this, "Inicia sesión para pagar", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            crearCheckoutYLanzar(montoActualCentavos(), anticipo = switchAnticipo?.isChecked == true)
        }
        // ============================
    }

    private fun crearCheckoutYLanzar(montoCentavos: Int, anticipo: Boolean) {
        // Recupera (opcional) datos del usuario para metadata
        val user = auth.currentUser
        val nombre = user?.displayName ?: "Cliente"
        val telefono = "" // si lo tienes en pantalla/DB, pásalo

        val email = FirebaseAuth.getInstance().currentUser?.email ?: ""
        val json = JSONObject().apply {
            put("amount", montoCentavos)
            put("currency", "mxn")
            put("description", if (anticipo) "Anticipo Paquete Básico" else "Pago total Paquete Básico")
            put("paquete_id", "basico")
            put("cliente_nombre", nombre)
            put("cliente_tel", telefono)
            put("tipo", if (anticipo) "ANTICIPO" else "TOTAL")
            put("customer_email", email)
        }.toString()

        val req = Request.Builder()
            .url(backendCreateCheckout)
            .post(RequestBody.create("application/json; charset=utf-8".toMediaTypeOrNull(), json))
            .build()

        http.newCall(req).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                runOnUiThread { Toast.makeText(this@MenuOpcionUnoActivity, "Error creando pago", Toast.LENGTH_LONG).show() }
            }
            override fun onResponse(call: Call, response: Response) {
                response.use {
                    if (!it.isSuccessful) {
                        runOnUiThread { Toast.makeText(this@MenuOpcionUnoActivity, "Error del servidor", Toast.LENGTH_LONG).show() }
                        return
                    }
                    val url = JSONObject(it.body!!.string()).getString("checkout_url")
                    startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                }
            }
        })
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

    // Recibir deep links: com.example.cotizacion://checkout/success?session_id=...
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleDeepLink(intent)
    }
    private fun handleDeepLink(intent: Intent) {
        intent.data?.let { data ->
            if (data.host == "checkout" && data.path == "/success") {
                val sessionId = data.getQueryParameter("session_id")
                Toast.makeText(this, "Pago realizado. Confirmando…", Toast.LENGTH_LONG).show()
                // TODO: consultar a tu backend o esperar webhook
            } else if (data.host == "checkout" && data.path == "/cancel") {
                Toast.makeText(this, "Pago cancelado", Toast.LENGTH_SHORT).show()
            }
        }
    }

}

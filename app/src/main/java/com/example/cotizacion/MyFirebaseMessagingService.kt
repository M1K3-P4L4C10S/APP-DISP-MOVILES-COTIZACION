package com.example.cotizacion

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

class MyFirebaseMessagingService : FirebaseMessagingService() {

    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        val titulo = remoteMessage.notification?.title ?: "Notificación"
        val mensaje = remoteMessage.notification?.body ?: ""
        val timestamp = System.currentTimeMillis()

        // Mostrar como push
        mostrarNotificacion(titulo, mensaje)

        // Guardar en la base de datos en el nodo notificaciones
        guardarNotificacionEnFirebase(titulo, mensaje, timestamp)
    }

    private fun mostrarNotificacion(titulo: String, mensaje: String) {
        val intent = Intent(this, MenuOpcionUnoActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(this, 0, intent, PendingIntent.FLAG_IMMUTABLE)

        val builder = NotificationCompat.Builder(this, "default_channel")
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(titulo)
            .setContentText(mensaje)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)

        val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel("default_channel", "Notificaciones", NotificationManager.IMPORTANCE_DEFAULT)
            manager.createNotificationChannel(channel)
        }

        manager.notify(0, builder.build())
    }

    private fun guardarNotificacionEnFirebase(titulo: String, mensaje: String, timestamp: Long) {
        val uid = FirebaseAuth.getInstance().currentUser?.uid

        if (uid != null) {
            val ref = FirebaseDatabase.getInstance().reference
            val notificacion = mapOf(
                "titulo" to titulo,
                "mensaje" to mensaje,
                "timestamp" to timestamp
            )
            ref.child("notificaciones").child(uid).push().setValue(notificacion)
        }
    }

    override fun onNewToken(token: String) {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
        val database = FirebaseDatabase.getInstance().reference
        database.child("usuarios").child(uid).child("token").setValue(token)
    }
}
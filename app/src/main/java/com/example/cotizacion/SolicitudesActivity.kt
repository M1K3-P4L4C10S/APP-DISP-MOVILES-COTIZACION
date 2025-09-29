package com.example.cotizacion

import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.cotizacion.SolicitudAdapter
import com.example.cotizacion.Solicitud
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*

class SolicitudesActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: SolicitudAdapter
    private val lista = mutableListOf<Solicitud>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_solicitudes)

        recyclerView = findViewById(R.id.recyclerViewSolicitudes)
        recyclerView.layoutManager = LinearLayoutManager(this)
        adapter = SolicitudAdapter(lista)
        recyclerView.adapter = adapter

        val btnLimpiar = findViewById<Button>(R.id.btnLimpiar)
        btnLimpiar.setOnClickListener {
            eliminarSolicitudesDeFirebase()
        }

        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
        val db = FirebaseDatabase.getInstance()
        val refUsuario = db.getReference("usuarios").child(uid)

        refUsuario.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val rol = snapshot.child("rol").getValue(String::class.java)
                if (rol == "admin") {
                    cargarSolicitudes()
                } else {
                    finish()
                }
            }

            override fun onCancelled(error: DatabaseError) {}
        })
    }

    private fun cargarSolicitudes() {
        val refSolicitudes = FirebaseDatabase.getInstance().getReference("solicitudes")
        refSolicitudes.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                lista.clear()
                for (dato in snapshot.children) {
                    val solicitud = dato.getValue(Solicitud::class.java)
                    solicitud?.let { lista.add(it) }
                }
                adapter.notifyDataSetChanged()
            }

            override fun onCancelled(error: DatabaseError) {}
        })
    }

    private fun eliminarSolicitudesDeFirebase() {
        val ref = FirebaseDatabase.getInstance().getReference("solicitudes")
        ref.removeValue().addOnCompleteListener { task ->
            if (task.isSuccessful) {
                lista.clear()
                adapter.notifyDataSetChanged()
                Toast.makeText(this, "Solicitudes eliminadas", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "Error al eliminar", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
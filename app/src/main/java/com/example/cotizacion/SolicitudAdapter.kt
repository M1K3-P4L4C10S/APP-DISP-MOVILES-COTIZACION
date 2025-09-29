package com.example.cotizacion

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.cotizacion.R
import com.example.cotizacion.Solicitud
import java.text.SimpleDateFormat
import java.util.*

class SolicitudAdapter(private val lista: List<Solicitud>) :
    RecyclerView.Adapter<SolicitudAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val nombre: TextView = view.findViewById(R.id.txtNombre)
        val telefono: TextView = view.findViewById(R.id.txtTelefono)
        val servicio: TextView = view.findViewById(R.id.txtServicio)
        val mensaje: TextView = view.findViewById(R.id.txtMensaje)
        val fecha: TextView = view.findViewById(R.id.txtFecha)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val vista = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_solicitud, parent, false)
        return ViewHolder(vista)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val solicitud = lista[position]
        holder.nombre.text = solicitud.nombre_cliente ?: "Cliente"
        holder.telefono.text = "Tel: ${solicitud.telefono ?: "Sin número"}"
        holder.servicio.text = solicitud.servicio ?: "Servicio"
        holder.mensaje.text = solicitud.mensaje ?: "Mensaje"

        val fecha = solicitud.timestamp?.let {
            SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date(it))
        } ?: "Sin fecha"

        holder.fecha.text = fecha
    }

    override fun getItemCount(): Int = lista.size
}
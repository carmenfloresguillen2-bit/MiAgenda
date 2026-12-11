package com.example.proyectofinal

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.ListView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.bottomsheet.BottomSheetDialog

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        findViewById<View>(R.id.btnAgregar).setOnClickListener {
            startActivity(Intent(this, AgregarActivity::class.java))
        }
        findViewById<View>(R.id.menuMas).setOnClickListener {
            mostrarMenuMas()
        }
    }

    override fun onResume() {
        super.onResume()
        mostrarLista()
    }

    private fun mostrarLista() {
        val lista = Datos.leer(this)
        val adaptador = object : ArrayAdapter<Actividad>(this, R.layout.item_actividad, lista) {
            override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
                val vista = convertView ?: layoutInflater.inflate(R.layout.item_actividad, parent, false)
                val a = lista[position]
                vista.findViewById<TextView>(R.id.tvNombre).text = a.titulo
                vista.findViewById<TextView>(R.id.tvDetalle).text = "${a.fecha}  ${a.hora}"
                vista.findViewById<View>(R.id.btnEditar).setOnClickListener {
                    startActivity(Intent(context, AgregarActivity::class.java).putExtra("posicion", position))
                }
                vista.findViewById<View>(R.id.btnEliminar).setOnClickListener { eliminar(position) }
                return vista
            }
        }
        findViewById<ListView>(R.id.lvActividades).adapter = adaptador
    }

    private fun eliminar(posicion: Int) {
        AlertDialog.Builder(this)
            .setMessage(R.string.confirmar_eliminar)
            .setPositiveButton(R.string.eliminar) { _, _ ->
                val lista = Datos.leer(this)
                lista.removeAt(posicion)
                Datos.guardar(this, lista)
                mostrarLista()
            }
            .setNegativeButton(R.string.cancelar, null)
            .show()
    }

    private fun mostrarMenuMas() {
        val dialog = BottomSheetDialog(this)
        val vista = layoutInflater.inflate(R.layout.dialog_mas_opciones, null)
        vista.findViewById<View>(R.id.opcionAgregar).setOnClickListener {
            dialog.dismiss()
            startActivity(Intent(this, AgregarActivity::class.java))
        }
        vista.findViewById<View>(R.id.opcionAcerca).setOnClickListener {
            dialog.dismiss()
            AlertDialog.Builder(this)
                .setTitle(R.string.acerca_de_nosotros)
                .setMessage(R.string.acerca_de_mensaje)
                .setMessage(R.string.acerca_de_mensaje)
                .setPositiveButton(android.R.string.ok, null)
                .show()
        }
        vista.findViewById<View>(R.id.btnCancelarMenu).setOnClickListener {
            dialog.dismiss()
        }
        dialog.setContentView(vista)
        dialog.show()
    }
}
package com.example.proyectofinal

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import java.io.File
import java.io.FileOutputStream
import java.util.Calendar

class AgregarActivity : AppCompatActivity() {

    private var imagenUriSeleccionada: String = ""
    private lateinit var ivPreview: ImageView

    private val seleccionarImagenLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let {
            try {
                contentResolver.takePersistableUriPermission(it, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            } catch (e: Exception) {
                e.printStackTrace()
            }
            imagenUriSeleccionada = it.toString()
            ivPreview.setImageURI(it)
        }
    }

    private val tomarFotoLauncher = registerForActivityResult(ActivityResultContracts.TakePicturePreview()) { bitmap: Bitmap? ->
        bitmap?.let {
            val uriStr = guardarBitmap(it)
            imagenUriSeleccionada = uriStr
            ivPreview.setImageBitmap(it)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_agregar)

        val etTitulo = findViewById<EditText>(R.id.etTitulo)
        val etFecha = findViewById<EditText>(R.id.etFecha)
        val etHora = findViewById<EditText>(R.id.etHora)
        val etNotas = findViewById<EditText>(R.id.etNotas)
        ivPreview = findViewById(R.id.ivPreview)
        val btnSeleccionar = findViewById<View>(R.id.btnSeleccionarImagen)

        val lista = Datos.leer(this)
        val posicion = intent.getIntExtra("posicion", -1)

        if (posicion >= 0) {
            findViewById<TextView>(R.id.tvEncabezado).setText(R.string.actualizar_actividad)
            val a = lista[posicion]
            etTitulo.setText(a.titulo)
            etFecha.setText(a.fecha)
            etHora.setText(a.hora)
            etNotas.setText(a.notas)
            if (a.imagenUri.isNotEmpty()) {
                imagenUriSeleccionada = a.imagenUri
                try {
                    ivPreview.setImageURI(Uri.parse(a.imagenUri))
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }

        btnSeleccionar.setOnClickListener {
            val opciones = arrayOf("Galería", "Cámara")
            AlertDialog.Builder(this)
                .setTitle(R.string.label_imagen)
                .setItems(opciones) { _, which ->
                    if (which == 0) {
                        seleccionarImagenLauncher.launch("image/*")
                    } else {
                        tomarFotoLauncher.launch(null)
                    }
                }
                .show()
        }

        val hoy = Calendar.getInstance()
        etFecha.setOnClickListener {
            DatePickerDialog(this, { _, anio, mes, dia ->
                etFecha.setText("%02d/%02d/%d".format(dia, mes + 1, anio))
            }, hoy.get(Calendar.YEAR), hoy.get(Calendar.MONTH), hoy.get(Calendar.DAY_OF_MONTH)).show()
        }
        etHora.setOnClickListener {
            TimePickerDialog(this, { _, h, m ->
                etHora.setText("%02d:%02d".format(h, m))
            }, hoy.get(Calendar.HOUR_OF_DAY), hoy.get(Calendar.MINUTE), true).show()
        }

        findViewById<Button>(R.id.btnGuardar).setOnClickListener {
            val titulo = etTitulo.text.toString().trim()
            if (titulo.isEmpty()) {
                etTitulo.error = getString(R.string.error_titulo)
                return@setOnClickListener
            }
            val nueva = Actividad(titulo, etFecha.text.toString(), etHora.text.toString(), etNotas.text.toString(), imagenUriSeleccionada)
            if (posicion >= 0) lista[posicion] = nueva else lista.add(nueva)
            Datos.guardar(this, lista)
            finish()
        }
        findViewById<Button>(R.id.btnCancelar).setOnClickListener { finish() }
    }

    private fun guardarBitmap(bitmap: Bitmap): String {
        val archivo = File(filesDir, "img_${System.currentTimeMillis()}.jpg")
        FileOutputStream(archivo).use { out ->
            bitmap.compress(Bitmap.CompressFormat.JPEG, 90, out)
        }
        return Uri.fromFile(archivo).toString()
    }
}
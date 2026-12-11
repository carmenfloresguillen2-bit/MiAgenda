package com.example.proyectofinal

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

data class Actividad(
    val titulo: String,
    val fecha: String,
    val hora: String,
    val notas: String,
    val imagenUri: String = ""
)

object Datos {
    private fun prefs(c: Context) = c.getSharedPreferences("agenda", Context.MODE_PRIVATE)

    fun leer(c: Context): MutableList<Actividad> {
        val json = JSONArray(prefs(c).getString("lista", "[]"))
        return MutableList(json.length()) { i ->
            val o = json.getJSONObject(i)
            Actividad(
                o.getString("titulo"),
                o.getString("fecha"),
                o.getString("hora"),
                o.getString("notas"),
                if (o.has("imagenUri")) o.getString("imagenUri") else ""
            )
        }
    }

    fun guardar(c: Context, lista: List<Actividad>) {
        val json = JSONArray()
        lista.forEach {
            json.put(
                JSONObject()
                    .put("titulo", it.titulo)
                    .put("fecha", it.fecha)
                    .put("hora", it.hora)
                    .put("notas", it.notas)
                    .put("imagenUri", it.imagenUri)
            )
        }
        prefs(c).edit().putString("lista", json.toString()).apply()
    }
}
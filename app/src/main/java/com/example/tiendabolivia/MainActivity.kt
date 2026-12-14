package com.example.tiendabolivia

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

// Menú principal: 3 botones, uno por cada algoritmo
class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        findViewById<Button>(R.id.btnBuscar).setOnClickListener { abrir("BuscarActivity") }
        findViewById<Button>(R.id.btnConexion).setOnClickListener { abrir("ConexionActivity") }
        findViewById<Button>(R.id.btnRuta).setOnClickListener { abrir("RutaActivity") }
    }

    // Abre una pantalla por su nombre.
    // Si esa pantalla todavía no existe (porque la está haciendo el compañero),
    // muestra un aviso en vez de cerrar la app.
    private fun abrir(nombrePantalla: String) {
        val nombreCompleto = "com.example.tiendabolivia.$nombrePantalla"
        try {
            Class.forName(nombreCompleto)
            startActivity(Intent().setClassName(this, nombreCompleto))
        } catch (e: ClassNotFoundException) {
            Toast.makeText(this, "Pantalla en construcción", Toast.LENGTH_SHORT).show()
        }
    }
}
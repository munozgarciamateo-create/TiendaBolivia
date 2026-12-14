package com.example.tiendabolivia

import android.graphics.Color
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

// Pantalla 1: buscar un producto con BÚSQUEDA BINARIA y animar cada paso
class BuscarActivity : AppCompatActivity() {

    private val catalogo = Algoritmos.catalogoDeEjemplo()   // ya viene ordenado A-Z
    private val cajas = mutableListOf<TextView>()            // una caja por producto
    private val handler = Handler(Looper.getMainLooper())    // para esperar entre pasos
    private lateinit var tvExplicacion: TextView

    // Colores de la animación
    private val blanco = Color.parseColor("#FFFFFF")    // todavía se puede buscar ahí
    private val gris = Color.parseColor("#BDBDBD")      // mitad descartada
    private val amarillo = Color.parseColor("#FFE082")  // el del medio que estamos mirando
    private val verde = Color.parseColor("#A5D6A7")     // encontrado

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_buscar)

        tvExplicacion = findViewById(R.id.tvExplicacion)
        val lista = findViewById<LinearLayout>(R.id.listaProductos)
        val etBuscar = findViewById<EditText>(R.id.etBuscar)

        // Dibujar el catálogo: una caja por producto, con su posición
        catalogo.forEachIndexed { i, producto ->
            val caja = TextView(this).apply {
                text = "$i.   ${producto.nombre}   —   Bs ${producto.precio}"
                textSize = 18f
                setTextColor(Color.BLACK)
                setPadding(32, 24, 32, 24)
                setBackgroundColor(blanco)
            }
            val margenes = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            margenes.setMargins(0, 6, 0, 6)
            lista.addView(caja, margenes)
            cajas.add(caja)
        }

        findViewById<Button>(R.id.btnBuscar).setOnClickListener {
            val nombre = etBuscar.text.toString().trim()
            if (nombre.isEmpty()) {
                Toast.makeText(this, "Escribe un producto", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            handler.removeCallbacksAndMessages(null)   // corta una animación anterior
            val resultado = Algoritmos.busquedaBinaria(catalogo, nombre)
            mostrarPaso(resultado, nombre, 0)
        }
    }

    // Muestra el paso número i y programa el siguiente después de 1.2 segundos
    private fun mostrarPaso(resultado: ResultadoBusqueda, nombre: String, i: Int) {
        // Terminó la animación: mostrar el resultado final
        if (i == resultado.pasos.size) {
            cajas.forEach { it.setBackgroundColor(gris) }
            if (resultado.indice >= 0) {
                val p = catalogo[resultado.indice]
                cajas[resultado.indice].setBackgroundColor(verde)
                tvExplicacion.text = "¡Encontrado! ${p.nombre} cuesta Bs ${p.precio}.\n" +
                    "Solo hicieron falta ${resultado.pasos.size} pasos para ${catalogo.size} productos."
            } else {
                tvExplicacion.text = "\"$nombre\" no está en el catálogo.\n" +
                    "Se revisaron ${resultado.pasos.size} productos de ${catalogo.size}."
            }
            return
        }

        val paso = resultado.pasos[i]

        // Pintar: amarillo el del medio, blanco lo que queda por buscar, gris lo descartado
        cajas.forEachIndexed { j, caja ->
            val color = when {
                j == paso.medio -> amarillo
                j in paso.inicio..paso.fin -> blanco
                else -> gris
            }
            caja.setBackgroundColor(color)
        }

        // Explicar con palabras lo que hace el algoritmo en este paso
        val delMedio = catalogo[paso.medio].nombre
        val comparacion = delMedio.compareTo(nombre, ignoreCase = true)
        val decision = when {
            comparacion == 0 -> "¡es el que buscamos!"
            comparacion < 0 -> "\"$nombre\" va después, descartamos la parte de arriba."
            else -> "\"$nombre\" va antes, descartamos la parte de abajo."
        }
        tvExplicacion.text = "Paso ${i + 1}: buscamos entre la posición ${paso.inicio} y la ${paso.fin}.\n" +
            "El del medio es $delMedio (posición ${paso.medio}): $decision"

        handler.postDelayed({ mostrarPaso(resultado, nombre, i + 1) }, 1200)
    }

    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)
        super.onDestroy()
    }
}

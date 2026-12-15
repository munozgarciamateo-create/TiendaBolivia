package com.example.tiendabolivia

import android.graphics.Color
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

// Pantalla del catálogo: el cliente busca un producto.
// Por detrás se usa la búsqueda binaria de Algoritmos.kt
class BuscarActivity : AppCompatActivity() {

    private val catalogo = Algoritmos.catalogoDeEjemplo()   // ordenado de la A a la Z
    private val cajas = mutableListOf<TextView>()
    private val handler = Handler(Looper.getMainLooper())
    private lateinit var tvResultado: TextView
    private lateinit var scroll: ScrollView

    private val blanco = Color.parseColor("#FFFFFF")
    private val apagado = Color.parseColor("#E0E0E0")   // parte que ya no se revisa
    private val marcado = Color.parseColor("#FFE082")   // producto que se está revisando
    private val verde = Color.parseColor("#A5D6A7")     // producto encontrado

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_buscar)

        tvResultado = findViewById(R.id.tvResultado)
        scroll = findViewById(R.id.scroll)
        val lista = findViewById<LinearLayout>(R.id.listaProductos)
        val etBuscar = findViewById<EditText>(R.id.etBuscar)

        // Mostrar el catálogo
        for (producto in catalogo) {
            val caja = TextView(this).apply {
                text = "${producto.nombre}\nBs %.2f".format(producto.precio)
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
            handler.removeCallbacksAndMessages(null)
            tvResultado.visibility = View.GONE
            val resultado = Algoritmos.busquedaBinaria(catalogo, nombre)
            animar(resultado, nombre, 0)
        }
    }

    // Animación: en cada paso se marca el producto del medio y se apaga
    // la parte de la lista que la búsqueda binaria ya descartó.
    private fun animar(resultado: ResultadoBusqueda, nombre: String, i: Int) {
        if (i == resultado.pasos.size) {
            mostrarResultado(resultado, nombre)
            return
        }
        val paso = resultado.pasos[i]
        cajas.forEachIndexed { j, caja ->
            caja.setBackgroundColor(
                when {
                    j == paso.medio -> marcado
                    j in paso.inicio..paso.fin -> blanco
                    else -> apagado
                }
            )
        }
        handler.postDelayed({ animar(resultado, nombre, i + 1) }, 450)
    }

    private fun mostrarResultado(resultado: ResultadoBusqueda, nombre: String) {
        cajas.forEach { it.setBackgroundColor(blanco) }
        tvResultado.visibility = View.VISIBLE

        if (resultado.indice >= 0) {
            val producto = catalogo[resultado.indice]
            val caja = cajas[resultado.indice]
            caja.setBackgroundColor(verde)
            scroll.smoothScrollTo(0, caja.top)
            tvResultado.text = "${producto.nombre}: Bs %.2f · Disponible".format(producto.precio)
        } else {
            tvResultado.text = "Por ahora no tenemos \"$nombre\""
        }
    }

    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)
        super.onDestroy()
    }
}

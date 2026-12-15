package com.example.tiendabolivia

import android.content.Context
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import java.util.Locale

// Búsqueda binaria: los pasos se obtienen exclusivamente de Algoritmos.kt.
class BuscarActivity : AppCompatActivity() {

    private val catalogo = Algoritmos.catalogoDeEjemplo()
    private val cajas = mutableListOf<TextView>()
    private val handler = Handler(Looper.getMainLooper())
    private lateinit var tvExplicacion: TextView
    private lateinit var scrollLista: ScrollView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_buscar)
        findViewById<View>(R.id.root).aplicarInsets()

        tvExplicacion = findViewById(R.id.tvExplicacion)
        scrollLista = findViewById(R.id.scrollLista)
        val lista = findViewById<LinearLayout>(R.id.listaProductos)
        val etBuscar = findViewById<EditText>(R.id.etBuscar)
        val btnBuscar = findViewById<Button>(R.id.btnBuscar)

        catalogo.forEachIndexed { i, p ->
            val tarjeta = layoutInflater.inflate(R.layout.fila_producto, lista, false)
            val fila = tarjeta.findViewById<TextView>(R.id.nombre)
            fila.text = "${i + 1}.  ${p.nombre}"
            tarjeta.findViewById<android.widget.ImageView>(R.id.foto).setImageResource(p.ilustracion())
            tarjeta.findViewById<TextView>(R.id.precio).text = p.precioBs()
            lista.addView(tarjeta)
            tarjeta.setOnClickListener {
                etBuscar.setText(p.nombre)
                etBuscar.setSelection(p.nombre.length)
                buscar(etBuscar)
            }
            tarjeta.contentDescription = "${p.nombre}, ${p.precioBs()}. Toca para buscar."
            cajas.add(fila)
        }

        findViewById<Button>(R.id.btnVolver).setOnClickListener { finish() }
        btnBuscar.setOnClickListener { buscar(etBuscar) }
        if (savedInstanceState == null) intent.getStringExtra("producto")?.let { nombre ->
            etBuscar.setText(nombre)
            etBuscar.post { if (!isDestroyed) buscar(etBuscar) }
        }
        etBuscar.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                buscar(etBuscar)
                true
            } else false
        }
    }

    private fun buscar(campo: EditText) {
        val nombre = campo.text.toString().trim()
        if (nombre.isEmpty()) {
            campo.error = "Escribe un producto"
            return
        }
        campo.error = null
        val teclado = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        teclado.hideSoftInputFromWindow(campo.windowToken, 0)
        campo.clearFocus()
        handler.removeCallbacksAndMessages(null)
        val resultado = Algoritmos.busquedaBinaria(catalogo, nombre)
        mostrarPaso(resultado, nombre, 0)
    }

    private fun mostrarPaso(resultado: ResultadoBusqueda, nombre: String, i: Int) {
        avanzar(i, resultado.pasos.size)
        if (i == resultado.pasos.size) {
            cajas.forEach { it.pintarFila(R.color.tienda_inactive) }
            if (resultado.indice >= 0) {
                val p = catalogo[resultado.indice]
                val precio = String.format(Locale.US, "%.2f", p.precio)
                val caja = cajas[resultado.indice]
                caja.pintarFila(R.color.tienda_success)
                caja.animarResaltado()
                scrollLista.smoothScrollTo(0, (caja.parent as View).top)
                tvExplicacion.text = "¡Encontrado! ${p.nombre} · Bs $precio\n${resultado.pasos.size} comparaciones en un catálogo de ${catalogo.size} productos."
                tvExplicacion.pintarFila(R.color.tienda_success)
            } else {
                tvExplicacion.text = "No se encontró «$nombre».\n${resultado.pasos.size} comparaciones realizadas."
                tvExplicacion.pintarFila(R.color.tienda_error)
            }
            tvExplicacion.animarResaltado()
            return
        }

        val paso = resultado.pasos[i]
        cajas.forEachIndexed { j, caja ->
            caja.pintarFila(when {
                j == paso.medio -> R.color.tienda_active
                j in paso.inicio..paso.fin -> R.color.tienda_card
                else -> R.color.tienda_inactive
            })
        }
        (cajas[paso.medio].parent as View).animarResaltado()
        scrollLista.smoothScrollTo(0, (cajas[paso.medio].parent as View).top)

        val medio = catalogo[paso.medio].nombre
        val decision = when {
            medio.equals(nombre, ignoreCase = true) -> "Coincide con el nombre buscado."
            medio.compareTo(nombre, ignoreCase = true) < 0 -> "Descartamos la mitad izquierda."
            else -> "Descartamos la mitad derecha."
        }
        tvExplicacion.pintarFila(R.color.tienda_active)
        tvExplicacion.text = "Paso ${i + 1} de ${resultado.pasos.size} · posiciones ${paso.inicio + 1}–${paso.fin + 1}\n$medio (posición ${paso.medio + 1}). $decision"
        handler.postDelayed({ mostrarPaso(resultado, nombre, i + 1) }, 850)
    }

    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)
        super.onDestroy()
    }
}

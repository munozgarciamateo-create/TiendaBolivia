package com.example.tiendabolivia

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Spinner
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

// Pantalla común de envíos: comparte controles, tarjetas y temporizador.
abstract class EnvioActivity : AppCompatActivity() {
    protected lateinit var estado: TextView
    protected lateinit var detalle: TextView
    protected lateinit var lista: LinearLayout
    protected lateinit var desplazamiento: ScrollView
    protected val filas = mutableListOf<TextView>()
    protected val handler = Handler(Looper.getMainLooper())
    private lateinit var origen: Spinner
    private lateinit var destino: Spinner
    private lateinit var boton: Button
    protected abstract val titulo: String
    protected abstract val subtitulo: String
    protected abstract val accion: String
    protected abstract val etiquetaLista: String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_envio)
        findViewById<View>(R.id.root).aplicarInsets()

        findViewById<TextView>(R.id.tvTitulo).text = titulo
        findViewById<TextView>(R.id.tvSubtitulo).text = subtitulo
        detalle = findViewById(R.id.tvDetalle)
        detalle.text = etiquetaLista
        estado = findViewById(R.id.tvEstado)
        lista = findViewById(R.id.listaPasos)
        desplazamiento = findViewById(R.id.scrollLista)
        origen = findViewById(R.id.spOrigen)
        destino = findViewById(R.id.spDestino)
        boton = findViewById(R.id.btnEjecutar)
        boton.text = accion

        val adaptador = ArrayAdapter(this, R.layout.ciudad_elegida, Algoritmos.ciudades)
        adaptador.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        origen.adapter = adaptador
        destino.adapter = adaptador
        origen.setSelection(0)
        destino.setSelection(4)
        Algoritmos.ciudades.forEach { filas.add(lista.agregarFila(it).apply {
            val icono = context.getDrawable(R.drawable.tb_pin)?.mutate()
            icono?.setTint(context.getColor(R.color.tienda_primary))
            setCompoundDrawablesRelativeWithIntrinsicBounds(icono, null, null, null)
            compoundDrawablePadding = dp(12)
            gravity = android.view.Gravity.CENTER_VERTICAL
        }) }

        findViewById<Button>(R.id.btnVolver).setOnClickListener { finish() }
        findViewById<View>(R.id.invertir).setOnClickListener {
            val anterior = origen.selectedItemPosition
            origen.setSelection(destino.selectedItemPosition)
            destino.setSelection(anterior)
            it.animate().rotationBy(180f).setDuration(220).start()
            mostrarEstado("Ciudades intercambiadas. Vuelve a consultar.", R.color.tienda_soft)
            findViewById<View>(R.id.avance).visibility = View.GONE
            detalle.text = etiquetaLista
            filas.forEachIndexed { i, fila ->
                fila.text = Algoritmos.ciudades[i]
                fila.pintarFila(R.color.tienda_card)
            }
        }
        boton.setOnClickListener {
            handler.removeCallbacksAndMessages(null)
            cambiarEjecucion(true)
            ejecutar(origen.selectedItemPosition, destino.selectedItemPosition)
        }
    }

    protected abstract fun ejecutar(origen: Int, destino: Int)

    protected fun cambiarEjecucion(enCurso: Boolean) {
        findViewById<View>(R.id.invertir).isEnabled = !enCurso
        origen.isEnabled = !enCurso
        destino.isEnabled = !enCurso
        boton.isEnabled = !enCurso
        boton.text = if (enCurso) "Procesando…" else accion
    }

    protected fun mostrarEstado(texto: String, color: Int) {
        estado.text = texto
        estado.pintarFila(color)
        estado.animarResaltado()
    }

    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)
        super.onDestroy()
    }
}

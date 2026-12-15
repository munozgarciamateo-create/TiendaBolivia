package com.example.tiendabolivia

import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton

class RutaActivity : AppCompatActivity() {
    private val nombres = Algoritmos.ciudades
    private val pasos = mutableListOf<IntArray>()
    private lateinit var resultado: ResultadoDijkstra
    private lateinit var grafo: GrafoRutas
    private lateinit var estado: TextView
    private lateinit var anterior: Button
    private lateinit var siguiente: Button
    private lateinit var reproducir: Button
    private var paso = 0
    private var auto = false
    private var origen = -1
    private var destino = -1
    private val reloj = Runnable { if (auto) mostrar(paso + 1) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val scroll = ScrollView(this)
        setContentView(scroll)
        scroll.aplicarInsets()
        val panel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(8), dp(16), dp(20))
        }
        scroll.addView(panel)
        fun texto(s: String, tam: Float) = TextView(this).apply {
            text = s
            textSize = tam
            setTextColor(context.getColor(R.color.tienda_text))
            setPadding(dp(4),dp(5),dp(4),dp(5))
            panel.addView(this, -1, -2)
        }
        fun fila() = LinearLayout(this).apply {
            gravity = Gravity.CENTER_VERTICAL
            panel.addView(this, -1, -2)
        }
        fun boton(s: String) = MaterialButton(this).apply {
            text = s
            isAllCaps = false
            textSize = 14f
            minWidth = 0
            setPadding(dp(5),0,dp(5),0)
        }
        fun peso(n: Float) = LinearLayout.LayoutParams(0,-2,n).apply {
            setMargins(panel.dp(3),0,panel.dp(3),0)
        }
        texto("‹  Inicio",16f).apply {
            minHeight = dp(46)
            gravity = Gravity.CENTER_VERTICAL
            setTextColor(context.getColor(R.color.tienda_primary))
            setOnClickListener { finish() }
        }
        texto("Ruta más corta",26f).setTypeface(null, android.graphics.Typeface.BOLD)
        texto("Dijkstra  ·  Origen y destino",15f)
        val opciones = fila()
        val adaptador = ArrayAdapter(this,R.layout.ciudad_elegida,nombres)
        adaptador.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        fun selector(etiqueta: String, i: Int) = Spinner(this).apply {
            contentDescription = etiqueta
            adapter = adaptador
            setSelection(i)
            minimumHeight = dp(50)
        }
        val desde = selector("Origen", savedInstanceState?.getInt("origen") ?: 0)
        val hasta = selector("Destino", savedInstanceState?.getInt("destino") ?: 4)
        opciones.addView(desde,peso(1f))
        val invertir = ImageButton(this).apply {
            setImageResource(R.drawable.tb_swap)
            setBackgroundResource(R.drawable.bg_soft)
            setColorFilter(context.getColor(R.color.tienda_primary))
            contentDescription = "Intercambiar ciudades"
        }
        opciones.addView(invertir,panel.dp(44),panel.dp(44))
        opciones.addView(hasta,peso(1f))
        grafo = GrafoRutas(this)
        grafo.setBackgroundResource(R.drawable.bg_card)
        panel.addView(grafo,-1,-2)
        texto("Líneas: km por tramo. Nodos: km desde el origen.\n∞ = sin distancia conocida.",13f)
        val controles = fila()
        anterior = boton("‹").apply { contentDescription = "Paso anterior" }
        siguiente = boton("›").apply { contentDescription = "Paso siguiente" }
        reproducir = boton("Calcular ruta")
        controles.addView(anterior,peso(1f))
        controles.addView(reproducir,peso(3f))
        controles.addView(siguiente,peso(1f))
        estado = texto("",15f).apply {
            setPadding(dp(12),dp(10),dp(12),dp(10))
            accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
        }
        texto("Naranja: ciudad actual y mejoras · Azul: distancia definitiva · Verde: ruta mínima",14f)
        texto("Distancias desde el origen",18f).setTypeface(null, android.graphics.Typeface.BOLD)
        nombres.forEach { panel.agregarFila(it) }
        tabla = panel

        fun preparar() {
            val a = desde.selectedItemPosition
            val b = hasta.selectedItemPosition
            if (a < 0 || b < 0 || (a == origen && b == destino)) return
            origen = a
            destino = b
            auto = false
            pasos.clear()
            pasos.add(IntArray(nombres.size) { if (it == a) 0 else Int.MAX_VALUE })
            resultado = Algoritmos.dijkstra(a,b) { _, distancias -> pasos.add(distancias) }
            mostrar(0)
        }
        val cambio = object : AdapterView.OnItemSelectedListener {
            override fun onNothingSelected(parent: AdapterView<*>?) {}
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                preparar()
            }
        }
        desde.onItemSelectedListener = cambio
        hasta.onItemSelectedListener = cambio
        invertir.setOnClickListener {
            val a = desde.selectedItemPosition
            desde.setSelection(hasta.selectedItemPosition)
            hasta.setSelection(a)
            preparar()
        }
        anterior.setOnClickListener { auto = false; mostrar(paso - 1) }
        siguiente.setOnClickListener { auto = false; mostrar(paso + 1) }
        reproducir.setOnClickListener {
            auto = !auto
            mostrar(if (auto && paso == pasos.size) 0 else paso)
        }
        preparar()
        if (savedInstanceState != null) mostrar(savedInstanceState.getInt("paso"))
    }

    private lateinit var tabla: LinearLayout

    private fun mostrar(indice: Int) {
        grafo.removeCallbacks(reloj)
        paso = indice.coerceIn(0,pasos.size)
        val fin = paso == pasos.size
        if (fin) auto = false
        val d = pasos[minOf(paso,pasos.lastIndex)]
        val actual = resultado.ordenVisita.getOrNull(paso-1) ?: -1
        val fijos = resultado.ordenVisita.take(paso).toSet()
        val cambios = if (actual < 0) emptySet<Int>() else
            d.indices.filter { d[it] < pasos[paso-1][it] }.toSet()
        val ruta = if (fin) resultado.ruta else emptyList()
        grafo.mostrar(d,actual,fijos,ruta,cambios)
        anterior.isEnabled = paso > 0
        siguiente.isEnabled = !fin
        reproducir.text = when {
            auto -> "Pausar"
            fin -> "Repetir"
            paso == 0 -> "Calcular ruta"
            else -> "Continuar"
        }
        estado.text = when {
            fin && ruta.isEmpty() -> "Sin ruta entre ${nombres[origen]} y ${nombres[destino]}."
            fin -> "Ruta mínima: ${d[destino]} km\n" + ruta.joinToString(" → ") { nombres[it] }
            paso == 0 -> "Partimos de ${nombres[origen]} con 0 km. Elegimos siempre la menor distancia pendiente."
            else -> {
                val detalle = cambios.joinToString("\n") {
                    val antes = pasos[paso-1][it]
                    val previo = if (antes == Int.MAX_VALUE) "∞" else antes.toString()
                    "${nombres[it]}: ${d[actual]} + ${d[it]-d[actual]} = ${d[it]} km (antes: $previo)"
                }
                "Paso $paso/${pasos.lastIndex} · Se fija ${nombres[actual]} en ${d[actual]} km.\n" +
                    detalle.ifEmpty { "Ninguna distancia mejora." }
            }
        }
        estado.pintarFila(when {
            !fin -> R.color.tienda_soft
            ruta.isEmpty() -> R.color.tienda_error
            else -> R.color.tienda_success
        })
        estado.animarResaltado()
        nombres.indices.forEach { i ->
            val fila = tabla.getChildAt(tabla.childCount - nombres.size + i) as TextView
            val valor = if (d[i] == Int.MAX_VALUE) "∞" else "${d[i]} km"
            val tipo = when {
                i in fijos -> "definitiva"
                fin -> "sin conexión"
                else -> "provisional"
            }
            fila.text = "${nombres[i]} · $valor · $tipo"
            fila.pintarFila(when {
                i in ruta -> R.color.tienda_success
                i == actual -> R.color.tienda_active
                i in fijos -> R.color.tienda_soft
                else -> R.color.tienda_card
            })
        }
        if (auto) grafo.postDelayed(reloj, 1900L)
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putInt("origen",origen)
        outState.putInt("destino",destino)
        outState.putInt("paso",paso)
        super.onSaveInstanceState(outState)
    }

    override fun onPause() {
        if (auto) { auto = false; mostrar(paso) }
        super.onPause()
    }
}

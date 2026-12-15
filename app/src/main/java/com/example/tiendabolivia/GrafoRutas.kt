package com.example.tiendabolivia

import android.content.Context
import android.graphics.*
import android.view.View

// Esquema de la red de ejemplo: no son coordenadas geográficas.
class GrafoRutas(context: Context) : View(context) {
    private val x = intArrayOf(54,180,306,180,54,180,306,306,54)
    private val y = intArrayOf(34,34,34,138,242,242,138,242,138)
    private val tinta = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
        typeface = Typeface.DEFAULT_BOLD
    }
    private val azul = Color.rgb(46,73,192)
    private val verde = Color.rgb(0,119,91)
    private val naranja = Color.rgb(255,184,62)
    private val oscuro = Color.rgb(21,31,65)
    private val gris = Color.rgb(163,177,207)
    private var dist = IntArray(x.size) { Int.MAX_VALUE }
    private var actual = -1
    private var fijos = emptySet<Int>()
    private var camino = emptyList<Int>()
    private var mejoras = emptySet<Int>()

    fun mostrar(d: IntArray, nodo: Int, vistos: Set<Int>, ruta: List<Int>, cambios: Set<Int>) {
        dist = d
        actual = nodo
        fijos = vistos
        camino = ruta
        mejoras = cambios
        contentDescription = Algoritmos.ciudades.indices.joinToString(". ") {
            Algoritmos.ciudades[it] + ": " + valor(it) + when {
                it in camino -> ", ruta final"
                it == actual -> ", actual"
                it in fijos -> ", definitiva"
                else -> ", provisional"
            }
        }
        invalidate()
    }

    private fun valor(i: Int) = if (dist[i] == Int.MAX_VALUE) "∞" else "${dist[i]} km"

    override fun onMeasure(w: Int, h: Int) {
        val ancho = MeasureSpec.getSize(w)
        setMeasuredDimension(ancho, (ancho * 276f / 360f).toInt())
    }

    private fun caja(c: Canvas, a: Float, b: Float, w: Float, h: Float, color: Int) {
        tinta.color = color
        c.drawRoundRect(a-w, b-h, a+w, b+h, 9f, 9f, tinta)
    }

    private fun texto(c: Canvas, s: String, a: Float, b: Float, tam: Float, color: Int) {
        tinta.color = color
        tinta.textSize = tam
        c.drawText(s, a, b, tinta)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        canvas.save()
        canvas.scale(width / 360f, width / 360f)
        val tramos = camino.zipWithNext()
        for ((a,b,km) in Algoritmos.carreteras) {
            val esRuta = (a to b) in tramos || (b to a) in tramos
            val mejora = (a == actual && b in mejoras) || (b == actual && a in mejoras)
            val color = when {
                esRuta -> verde
                mejora -> naranja
                else -> gris
            }
            tinta.color = color
            tinta.strokeWidth = if (esRuta || mejora) 5f else 2f
            canvas.drawLine(x[a].toFloat(),y[a].toFloat(),x[b].toFloat(),y[b].toFloat(),tinta)
            val mx = (x[a]+x[b])/2f
            val my = (y[a]+y[b])/2f
            caja(canvas,mx,my,16f,10f,if (esRuta || mejora) color else Color.rgb(226,233,249))
            texto(canvas,km.toString(),mx,my+4,12f,if (esRuta) Color.WHITE else oscuro)
        }
        for (i in x.indices) {
            val a = x[i].toFloat()
            val b = y[i].toFloat()
            val fondo = when {
                i in camino -> verde
                i == actual -> naranja
                i in fijos -> azul
                else -> Color.WHITE
            }
            val letra = if (fondo == verde || fondo == azul) Color.WHITE else oscuro
            caja(canvas,a,b,45f,24f,if (i in mejoras) naranja else gris)
            val borde = if (i in mejoras) 3f else 1f
            caja(canvas,a,b,45f-borde,24f-borde,fondo)
            texto(canvas,Algoritmos.ciudades[i],a,b-4,12f,letra)
            texto(canvas,valor(i),a,b+13,14f,letra)
        }
        canvas.restore()
    }
}

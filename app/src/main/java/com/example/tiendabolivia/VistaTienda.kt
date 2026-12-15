package com.example.tiendabolivia

import android.graphics.drawable.GradientDrawable
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import kotlin.math.max
import kotlin.math.roundToInt

// Pequeñas funciones de interfaz compartidas por las tres pantallas.
internal fun View.dp(valor: Int): Int = (valor * resources.displayMetrics.density).roundToInt()

internal fun View.aplicarInsets() {
    val izquierda = paddingLeft
    val arriba = paddingTop
    val derecha = paddingRight
    val abajo = paddingBottom
    ViewCompat.setOnApplyWindowInsetsListener(this) { vista, insets ->
        val barras = insets.getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout())
        val teclado = insets.getInsets(WindowInsetsCompat.Type.ime())
        vista.setPadding(izquierda + barras.left, arriba + barras.top,
            derecha + barras.right, abajo + max(barras.bottom, teclado.bottom))
        insets
    }
    ViewCompat.requestApplyInsets(this)
}

internal fun TextView.pintarFila(color: Int) {
    val tarjeta = if (tag == "producto") parent as View else this
    tarjeta.background = GradientDrawable().apply {
        cornerRadius = dp(12).toFloat()
        setColor(context.getColor(color))
        setStroke(dp(1), context.getColor(R.color.tienda_border))
    }
    setTextColor(context.getColor(R.color.tienda_text))
}

internal fun LinearLayout.agregarFila(contenido: String): TextView {
    val fila = TextView(context).apply {
        text = contenido
        textSize = 16f
        setPadding(dp(14), dp(12), dp(14), dp(12))
        pintarFila(R.color.tienda_card)
    }
    val parametros = LinearLayout.LayoutParams(
        LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
    ).apply { bottomMargin = dp(7) }
    addView(fila, parametros)
    return fila
}

internal fun View.animarResaltado() {
    animate().cancel()
    alpha = 0.65f
    scaleX = 0.98f
    scaleY = 0.98f
    animate().alpha(1f).scaleX(1f).scaleY(1f).setDuration(230).start()
}

internal fun Producto.precioBs() = String.format(java.util.Locale.US, "Bs %.2f", precio)

internal fun Producto.ilustracion() = when (nombre) {
    "Arroz" -> R.drawable.tb_food_0
    "Azúcar" -> R.drawable.tb_food_1
    "Café" -> R.drawable.tb_food_2
    "Fideo" -> R.drawable.tb_food_3
    "Galletas" -> R.drawable.tb_food_4
    "Harina" -> R.drawable.tb_food_5
    "Leche" -> R.drawable.tb_food_6
    "Pan" -> R.drawable.tb_food_7
    "Quinua" -> R.drawable.tb_food_8
    "Yogurt" -> R.drawable.tb_food_9
    else -> R.drawable.tb_bag
}

internal fun android.app.Activity.avanzar(paso: Int, total: Int) {
    val barra = findViewById<android.widget.ProgressBar>(R.id.avance)
    barra.visibility = View.VISIBLE
    barra.setProgress(100 * paso / total.coerceAtLeast(1), true)
}

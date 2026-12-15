package com.example.tiendabolivia

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity

// Menú de acceso a los tres algoritmos.
class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        findViewById<View>(R.id.root).aplicarInsets()
        val productos = findViewById<LinearLayout>(R.id.productos)
        val catalogo = Algoritmos.catalogoDeEjemplo()
        catalogo.sortedBy { listOf("Café", "Leche", "Pan").indexOf(it.nombre).let { pos -> if (pos < 0) 3 else pos } }
            .forEachIndexed { i, producto ->
                val tarjeta = layoutInflater.inflate(R.layout.tarjeta_producto, productos, false)
                tarjeta.findViewById<ImageView>(R.id.foto).setImageResource(producto.ilustracion())
                tarjeta.findViewById<TextView>(R.id.nombre).text = producto.nombre
                tarjeta.findViewById<TextView>(R.id.precio).text = producto.precioBs()
                tarjeta.setOnClickListener {
                    startActivity(Intent(this, BuscarActivity::class.java).putExtra("producto", producto.nombre))
                }
                productos.addView(tarjeta)
                tarjeta.translationY = tarjeta.dp(14).toFloat()
                tarjeta.animate().translationY(0f).setStartDelay(i * 45L).setDuration(300).start()
            }
        val contenido = findViewById<View>(R.id.contenido)
        contenido.alpha = 0f
        contenido.translationY = contenido.dp(12).toFloat()
        contenido.animate().alpha(1f).translationY(0f).setDuration(350).start()

        findViewById<View>(R.id.btnBuscar).setOnClickListener {
            startActivity(Intent(this, BuscarActivity::class.java))
        }
        findViewById<View>(R.id.btnConexion).setOnClickListener {
            startActivity(Intent(this, ConexionActivity::class.java))
        }
        findViewById<View>(R.id.btnRuta).setOnClickListener {
            startActivity(Intent(this, RutaActivity::class.java))
        }
    }
}

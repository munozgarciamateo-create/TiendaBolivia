package com.example.tiendabolivia

// Dijkstra: muestra el orden en que se fijan las distancias mínimas.
class RutaActivity : EnvioActivity() {
    override val titulo = "Ruta de entrega"
    override val subtitulo = "Dijkstra · distancias de ejemplo en kilómetros"
    override val accion = "Calcular ruta"
    override val etiquetaLista = "Distancias desde el origen"

    override fun ejecutar(origen: Int, destino: Int) {
        val resultado = Algoritmos.dijkstra(origen, destino)
        detalle.text = "Ciudades y distancias desde ${Algoritmos.ciudades[origen]}"
        mostrarVisita(resultado, origen, destino, 0)
    }

    private fun mostrarVisita(resultado: ResultadoDijkstra, origen: Int, destino: Int, paso: Int) {
        avanzar(paso, resultado.ordenVisita.size)
        if (paso == resultado.ordenVisita.size) {
            filas.forEachIndexed { ciudad, fila ->
                val km = resultado.distancia[ciudad]
                val distancia = if (km == Int.MAX_VALUE) "Sin conexión" else "$km km"
                fila.text = "${Algoritmos.ciudades[ciudad]} · $distancia"
                fila.pintarFila(when {
                    ciudad in resultado.ruta -> R.color.tienda_success
                    km == Int.MAX_VALUE -> R.color.tienda_inactive
                    else -> R.color.tienda_card
                })
            }
            if (resultado.ruta.isEmpty()) {
                mostrarEstado("No existe una ruta de ${Algoritmos.ciudades[origen]} a ${Algoritmos.ciudades[destino]}.",
                    R.color.tienda_error)
            } else {
                val camino = resultado.ruta.joinToString(" → ") { Algoritmos.ciudades[it] }
                mostrarEstado("Distancia mínima: ${resultado.distancia[destino]} km\n$camino", R.color.tienda_success)
                filas[destino].animarResaltado()
            }
            cambiarEjecucion(false)
            return
        }

        val actual = resultado.ordenVisita[paso]
        val visitadas = resultado.ordenVisita.take(paso + 1)
        filas.forEachIndexed { ciudad, fila ->
            val visitada = ciudad in visitadas
            val distancia = if (visitada) "${resultado.distancia[ciudad]} km" else "Pendiente"
            fila.text = "${Algoritmos.ciudades[ciudad]} · $distancia"
            fila.pintarFila(when {
                ciudad == actual -> R.color.tienda_active
                visitada -> R.color.tienda_soft
                else -> R.color.tienda_card
            })
        }
        mostrarEstado("Paso ${paso + 1} de ${resultado.ordenVisita.size}\nSe fija ${Algoritmos.ciudades[actual]}: ${resultado.distancia[actual]} km.",
            R.color.tienda_active)
        filas[actual].animarResaltado()
        desplazamiento.smoothScrollTo(0, filas[actual].top)
        handler.postDelayed({ mostrarVisita(resultado, origen, destino, paso + 1) }, 720)
    }
}

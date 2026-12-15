package com.example.tiendabolivia

// Union-Find: cada carretera une los grupos de las ciudades que conecta.
class ConexionActivity : EnvioActivity() {
    override val titulo = "Cobertura de envíos"
    override val subtitulo = "Union-Find · conexiones por carretera"
    override val accion = "Comprobar conexión"
    override val etiquetaLista = "Grupos de ciudades"

    override fun ejecutar(origen: Int, destino: Int) {
        avanzar(0, Algoritmos.carreteras.size)
        val uf = Algoritmos.UnionFind(Algoritmos.ciudades.size)
        dibujarGrupos(uf, origen)
        mostrarEstado("Al inicio, cada ciudad forma su propio grupo.", R.color.tienda_soft)
        desplazamiento.smoothScrollTo(0, 0)
        handler.postDelayed({ unirSiguiente(uf, origen, destino, 0) }, 500)
    }

    private fun unirSiguiente(uf: Algoritmos.UnionFind, origen: Int, destino: Int, i: Int) {
        if (i == Algoritmos.carreteras.size) {
            val conectado = uf.estanConectadas(origen, destino)
            dibujarGrupos(uf, origen)
            val mensaje = if (conectado) "Envío disponible: las ciudades pertenecen al mismo grupo."
                else "Envío no disponible: las ciudades pertenecen a grupos distintos."
            mostrarEstado("${Algoritmos.ciudades[origen]} → ${Algoritmos.ciudades[destino]}\n$mensaje",
                if (conectado) R.color.tienda_success else R.color.tienda_error)
            cambiarEjecucion(false)
            return
        }

        val carretera = Algoritmos.carreteras[i]
        avanzar(i + 1, Algoritmos.carreteras.size)
        uf.unir(carretera.desde, carretera.hasta)
        dibujarGrupos(uf, origen, carretera.desde, carretera.hasta)
        mostrarEstado("Carretera ${i + 1} de ${Algoritmos.carreteras.size}\n${uf.pasos.last()}",
            R.color.tienda_active)
        filas[carretera.desde].animarResaltado()
        filas[carretera.hasta].animarResaltado()
        desplazamiento.smoothScrollTo(0, filas[carretera.hasta].top)
        handler.postDelayed({ unirSiguiente(uf, origen, destino, i + 1) }, 620)
    }

    private fun dibujarGrupos(uf: Algoritmos.UnionFind, origen: Int, a: Int = -1, b: Int = -1) {
        filas.forEachIndexed { ciudad, fila ->
            val grupo = uf.buscar(ciudad)
            val conectado = uf.estanConectadas(origen, ciudad)
            fila.text = "${Algoritmos.ciudades[ciudad]}\nGrupo ${Algoritmos.ciudades[grupo]}"
            fila.pintarFila(when {
                ciudad == a || ciudad == b -> R.color.tienda_active
                conectado -> R.color.tienda_success
                else -> R.color.tienda_card
            })
        }
    }
}

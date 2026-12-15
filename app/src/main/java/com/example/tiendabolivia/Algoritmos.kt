package com.example.tiendabolivia
import java.util.PriorityQueue

/*
 * ============================================================
 *  TODOS LOS ALGORITMOS DEL PROYECTO ESTÁN EN ESTE ARCHIVO
 *  1. Union-Find      -> ¿qué ciudades están conectadas?
 *  2. Búsqueda binaria -> buscar un producto en el catálogo
 *  3. Dijkstra        -> ruta más corta para el envío
 *
 *  Cada algoritmo guarda sus "pasos" para poder animarlos
 *  en la pantalla.
 * ============================================================
 */

// ---------- Datos simples que usa la tienda ----------
data class Producto(val nombre: String, val precio: Double)
data class Carretera(val desde: Int, val hasta: Int, val km: Int)

// Pasos para animar cada algoritmo
data class PasoBusqueda(val inicio: Int, val medio: Int, val fin: Int)
data class ResultadoBusqueda(val indice: Int, val pasos: List<PasoBusqueda>)
data class ResultadoDijkstra(
    val distancia: IntArray,       // km más cortos desde el origen a cada ciudad
    val ruta: List<Int>,           // ciudades del camino, en orden
    val ordenVisita: List<Int>     // en qué orden Dijkstra "cerró" cada ciudad
)

object Algoritmos {

    // Ciudades de ejemplo (el número es su posición en la lista)
    val ciudades = listOf(
        "La Paz", "El Alto", "Oruro", "Cochabamba",
        "Santa Cruz", "Sucre", "Potosí", "Tarija", "Cobija"
    )

    // Carreteras de ejemplo (km aproximados). Cobija queda sin carretera a propósito,
    // así Union-Find puede mostrar una ciudad a la que NO llegan los envíos.
    val carreteras = listOf(
        Carretera(0, 1, 15),    // La Paz - El Alto
        Carretera(1, 2, 215),   // El Alto - Oruro
        Carretera(2, 3, 210),   // Oruro - Cochabamba
        Carretera(3, 4, 470),   // Cochabamba - Santa Cruz
        Carretera(2, 6, 310),   // Oruro - Potosí
        Carretera(6, 5, 160),   // Potosí - Sucre
        Carretera(5, 4, 560),   // Sucre - Santa Cruz
        Carretera(6, 7, 370),   // Potosí - Tarija
        Carretera(3, 5, 360)    // Cochabamba - Sucre
    )

    // =========================================================
    // 1. UNION-FIND (conjuntos disjuntos)
    //    Idea: cada ciudad empieza sola en su grupo. Cada carretera
    //    une dos grupos. Si dos ciudades tienen el mismo "jefe",
    //    están conectadas y el envío puede llegar.
    //    Complejidad: casi O(1) por operación (con compresión de
    //    camino y unión por rango).
    // =========================================================
    class UnionFind(n: Int) {
        val padre = IntArray(n) { it }   // al inicio cada ciudad es su propio jefe
        val rango = IntArray(n)          // "altura" aproximada de cada árbol
        val pasos = mutableListOf<String>()

        // Busca el jefe del grupo. De paso, apunta a todos directo al jefe
        // (compresión de camino) para que la próxima vez sea más rápido.
        fun buscar(x: Int): Int {
            if (padre[x] != x) {
                padre[x] = buscar(padre[x])
            }
            return padre[x]
        }

        // Une los grupos de a y b. El árbol más bajo se cuelga del más alto.
        fun unir(a: Int, b: Int): Boolean {
            val jefeA = buscar(a)
            val jefeB = buscar(b)
            if (jefeA == jefeB) {
                pasos.add("${ciudades[a]} y ${ciudades[b]} ya estaban conectadas")
                return false
            }
            when {
                rango[jefeA] < rango[jefeB] -> padre[jefeA] = jefeB
                rango[jefeA] > rango[jefeB] -> padre[jefeB] = jefeA
                else -> {
                    padre[jefeB] = jefeA
                    rango[jefeA]++
                }
            }
            pasos.add("Se unen ${ciudades[a]} y ${ciudades[b]}")
            return true
        }

        fun estanConectadas(a: Int, b: Int): Boolean = buscar(a) == buscar(b)
    }

    // Arma el Union-Find con todas las carreteras de la tienda
    fun crearRedDeCiudades(): UnionFind {
        val uf = UnionFind(ciudades.size)
        for (c in carreteras) {
            uf.unir(c.desde, c.hasta)
        }
        return uf
    }

    // =========================================================
    // 2. BÚSQUEDA BINARIA
    //    Idea: el catálogo está ordenado por nombre. Miramos el
    //    producto del medio: si es el buscado, listo; si el nombre
    //    buscado va antes, descartamos la mitad derecha; si va
    //    después, la mitad izquierda.
    //    Complejidad: O(log n), porque cada vuelta parte la lista
    //    por la mitad.
    //    OJO: la lista DEBE estar ordenada por nombre.
    // =========================================================
    fun busquedaBinaria(catalogo: List<Producto>, nombreBuscado: String): ResultadoBusqueda {
        val pasos = mutableListOf<PasoBusqueda>()
        var inicio = 0
        var fin = catalogo.size - 1

        while (inicio <= fin) {
            val medio = (inicio + fin) / 2
            pasos.add(PasoBusqueda(inicio, medio, fin))

            val comparacion = catalogo[medio].nombre.compareTo(nombreBuscado, ignoreCase = true)
            when {
                comparacion == 0 -> return ResultadoBusqueda(medio, pasos)  // encontrado
                comparacion < 0 -> inicio = medio + 1   // el buscado está a la derecha
                else -> fin = medio - 1                 // el buscado está a la izquierda
            }
        }
        return ResultadoBusqueda(-1, pasos)  // -1 = no existe
    }

    // Catálogo de ejemplo, ya ordenado por nombre
    fun catalogoDeEjemplo(): List<Producto> = listOf(
        Producto("Arroz", 12.0),
        Producto("Azúcar", 9.5),
        Producto("Café", 35.0),
        Producto("Fideo", 8.0),
        Producto("Galletas", 6.5),
        Producto("Harina", 11.0),
        Producto("Leche", 7.0),
        Producto("Pan", 1.0),
        Producto("Quinua", 25.0),
        Producto("Yogurt", 10.0)
    ).sortedWith(compareBy(String.CASE_INSENSITIVE_ORDER) { it.nombre })

    // =========================================================
    // 3. DIJKSTRA (camino más corto)
    //    Idea: empezamos en el almacén con distancia 0. Siempre
    //    sacamos la ciudad más cercana que aún no cerramos y
    //    probamos si pasando por ella llegamos más rápido a sus
    //    vecinas. Al final tenemos la menor distancia a todas.
    //    Complejidad: O((V + E) log V) con cola de prioridad
    //    (V = ciudades, E = carreteras).
    // =========================================================
    fun dijkstra(origen: Int, destino: Int, alFijar: ((Int, IntArray) -> Unit)? = null): ResultadoDijkstra {
        val n = ciudades.size

        // Lista de vecinos: para cada ciudad, (vecina, km)
        val vecinos = List(n) { mutableListOf<Pair<Int, Int>>() }
        for (c in carreteras) {
            vecinos[c.desde].add(Pair(c.hasta, c.km))
            vecinos[c.hasta].add(Pair(c.desde, c.km))   // las carreteras van en los dos sentidos
        }

        val distancia = IntArray(n) { Int.MAX_VALUE }
        val anterior = IntArray(n) { -1 }      // de qué ciudad venimos (para armar la ruta)
        val cerrada = BooleanArray(n)
        val ordenVisita = mutableListOf<Int>()

        // Cola que siempre entrega la ciudad con menor distancia: (distancia, ciudad)
        val cola = PriorityQueue<Pair<Int, Int>>(compareBy { it.first })
        distancia[origen] = 0
        cola.add(Pair(0, origen))

        while (cola.isNotEmpty()) {
            val (dist, ciudad) = cola.poll()!!
            if (cerrada[ciudad]) continue
            cerrada[ciudad] = true
            ordenVisita.add(ciudad)

            for ((vecina, km) in vecinos[ciudad]) {
                val nuevaDistancia = dist + km
                if (nuevaDistancia < distancia[vecina]) {
                    distancia[vecina] = nuevaDistancia
                    anterior[vecina] = ciudad
                    cola.add(Pair(nuevaDistancia, vecina))
                }
            }
            // La pantalla guarda una copia solo cuando se pide una animación.
            alFijar?.invoke(ciudad, distancia.copyOf())
        }

        // Armar la ruta yendo hacia atrás desde el destino
        val ruta = mutableListOf<Int>()
        if (distancia[destino] != Int.MAX_VALUE) {
            var actual = destino
            while (actual != -1) {
                ruta.add(0, actual)
                actual = anterior[actual]
            }
        }
        return ResultadoDijkstra(distancia, ruta, ordenVisita)
    }
}
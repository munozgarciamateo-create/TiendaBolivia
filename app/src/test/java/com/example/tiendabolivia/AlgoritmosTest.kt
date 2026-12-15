package com.example.tiendabolivia

import org.junit.Assert.*
import org.junit.Test

class AlgoritmosTest {
    @Test
    fun unionFindAgrupaCiudadesYDetectaAisladas() {
        val uf = Algoritmos.crearRedDeCiudades()
        assertTrue(uf.estanConectadas(0, 4))
        assertTrue(uf.estanConectadas(7, 5))
        assertFalse(uf.estanConectadas(0, 8))
        assertTrue(uf.estanConectadas(8, 8))
        assertEquals(9, uf.pasos.size)
    }

    @Test
    fun unionFindUneGruposSoloUnaVez() {
        val uf = Algoritmos.UnionFind(3)
        assertTrue(uf.unir(0, 1))
        assertTrue(uf.unir(1, 2))
        assertFalse(uf.unir(0, 2))
        assertEquals(uf.buscar(0), uf.buscar(2))
    }

    @Test
    fun busquedaBinariaEncuentraTodosLosProductos() {
        val catalogo = Algoritmos.catalogoDeEjemplo()
        catalogo.forEachIndexed { i, producto ->
            val resultado = Algoritmos.busquedaBinaria(catalogo, producto.nombre.lowercase())
            assertEquals(i, resultado.indice)
            assertTrue(resultado.pasos.size in 1..4)
            assertEquals(i, resultado.pasos.last().medio)
        }
    }

    @Test
    fun busquedaBinariaManejaAusentesYCatalogoVacio() {
        val catalogo = Algoritmos.catalogoDeEjemplo()
        assertEquals(-1, Algoritmos.busquedaBinaria(catalogo, "Chocolate").indice)
        assertEquals(-1, Algoritmos.busquedaBinaria(emptyList(), "Leche").indice)
        assertTrue(Algoritmos.busquedaBinaria(emptyList(), "Leche").pasos.isEmpty())
    }

    @Test
    fun dijkstraEncuentraRutaMasCorta() {
        val resultado = Algoritmos.dijkstra(0, 4)
        assertEquals(910, resultado.distancia[4])
        assertEquals(listOf(0, 1, 2, 3, 4), resultado.ruta)
        assertEquals(0, resultado.ordenVisita.first())
        assertEquals(resultado.ordenVisita.size, resultado.ordenVisita.distinct().size)
    }

    @Test
    fun dijkstraManejaCiudadAisladaYOriGenIgualDestino() {
        val aislada = Algoritmos.dijkstra(0, 8)
        assertEquals(Int.MAX_VALUE, aislada.distancia[8])
        assertTrue(aislada.ruta.isEmpty())
        val misma = Algoritmos.dijkstra(8, 8)
        assertEquals(0, misma.distancia[8])
        assertEquals(listOf(8), misma.ruta)
    }
}

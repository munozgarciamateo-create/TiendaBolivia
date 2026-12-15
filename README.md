# TiendaBolivia

Proyecto de Algorítmica II en Kotlin para Android. Simula un catálogo de productos y una red de envíos entre ciudades de Bolivia.

## Algoritmos

- **Búsqueda binaria:** busca un producto por su nombre exacto, sin importar mayúsculas/minúsculas. El catálogo se ordena una vez y se visualizan las comparaciones.
- **Union-Find:** une los grupos de ciudades por carretera y comprueba si origen y destino tienen el mismo representante. Cobija se dejó aislada intencionalmente en el ejemplo.
- **Dijkstra:** calcula las distancias mínimas y reconstruye la ruta entre dos ciudades. Se muestra el orden en que el algoritmo fija las distancias.

Toda la lógica algorítmica está centralizada en `Algoritmos.kt`. Las actividades utilizan sus resultados para animar los pasos.

## Ejecución

Abrir el proyecto existente en Android Studio, sincronizar Gradle y ejecutar el módulo `app` en un dispositivo o emulador. Se conserva la configuración del SDK y Gradle del repositorio original.

## Ejemplos de demostración

| Pantalla | Entrada | Resultado esperado |
| --- | --- | --- |
| Catálogo | Leche | Bs 7.00 |
| Catálogo | Chocolate | No encontrado |
| Cobertura | La Paz a Santa Cruz | Conectadas |
| Cobertura | La Paz a Cobija | Sin conexión |
| Ruta | La Paz a Santa Cruz | 910 km: La Paz → El Alto → Oruro → Cochabamba → Santa Cruz |
| Ruta | La Paz a Cobija | Sin ruta |
| Ruta | Cobija a Cobija | 0 km |

La red y los precios son ilustrativos, no información de envíos reales.

Pruebas unitarias: `gradlew.bat testDebugUnitTest` (Windows) o `./gradlew testDebugUnitTest` (macOS/Linux). Las pruebas cubren conectividad, búsquedas existentes/ausentes y rutas posibles/imposibles.

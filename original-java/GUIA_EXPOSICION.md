# Guía de exposición

## Demostración sugerida
1. Presentar el menú y seleccionar modo individual. Mostrar movimiento, cambio de jugador, pase y disparo.
2. Mostrar pausa y modo local. Terminar un encuentro para comprobar historial.
3. Abrir laboratorio y explicar búsqueda lineal y binaria. Ejecutar inserción, Shell y benchmark.
4. Mostrar las clases y explicar la separación entre modelo, vista y persistencia.

## Preguntas y respuestas
**¿Por qué Swing?** Está incluido en Java y permite dibujar y recibir eventos sin un motor externo.

**¿Cómo funciona la animación?** Un Timer solicita una actualización cada 16 ms; el modelo cambia posiciones y repaint solicita el dibujo.

**¿Qué es POO aquí?** Match contiene jugadores y balón; cada objeto reúne estado y operaciones. GamePanel presenta ese estado sin almacenar otro marcador.

**¿Cómo juega la CPU?** Busca el jugador más cercano, mueve compañeros a posiciones de apoyo, protege la portería y decide pases o disparos según posesión y distancia.

**¿Por qué búsqueda lineal?** Las distancias cambian en cada actualización y no están ordenadas. Se recorren cinco jugadores y se conserva el mínimo.

**¿Por qué ordenar antes de búsqueda binaria?** Solo con datos ordenados se puede descartar correctamente una mitad en cada paso.

**¿Shell siempre gana?** No. Depende de datos, tamaño, gaps y ejecución de la JVM.

**¿Por qué SwingWorker?** Evita bloquear el hilo que atiende la interfaz durante el benchmark.

**¿Qué se guarda?** Resultados y propiedades en archivos locales; no se guarda una partida a mitad de juego.

## Complejidades
| Algoritmo | Tiempo | Espacio auxiliar |
|---|---|---|
| Lineal | O(n) | O(1) |
| Binaria | O(log n) peor caso | O(1) |
| Burbuja optimizada | O(n²) peor caso, O(n) mejor | O(1) |
| Selección | O(n²) | O(1) |
| Inserción | O(n²) peor caso, O(n) mejor | O(1) |
| Shell con mitades | O(n²) cota de peor caso | O(1) |
| Suma iterativa | O(n) | O(1) |
| Suma recursiva | O(n) | O(n) pila |

Las cotas excluyen almacenamiento de trazas. O(1) es acceso directo, O(log n) reducción por mitades, O(n) recorrido, O(n log n) ejemplo de ordenamiento por mezcla (no implementado), O(n²) ciclos anidados. La recursión termina cuando n=0 y suma el último elemento al resultado de la llamada anterior.

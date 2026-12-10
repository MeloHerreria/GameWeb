#  Football Champions – Algorithm Edition

Juego de fútbol arcade 2D de cinco contra cinco, hecho en Java con Swing. Además de jugarse, incluye un **laboratorio de algoritmos** donde se pueden ejecutar, trazar y comparar métodos de búsqueda y ordenamiento sobre datos reales del partido.

El proyecto nació para practicar programación orientada a objetos, simulación, persistencia y análisis de algoritmos dentro de una aplicación gráfica completa, no solo en ejercicios aislados. La cancha se dibuja íntegramente con Java2D, **sin imágenes externas**.

---

## Tabla de contenidos

1. [Características](#-características)
2. [Requisitos](#-requisitos)
3. [Instalación y ejecución](#-instalación-y-ejecución)
4. [Cómo se juega](#-cómo-se-juega)
5. [Modos de juego](#-modos-de-juego)
6. [Configuración](#-configuración)
7. [Laboratorio de algoritmos](#-laboratorio-de-algoritmos)
8. [Arquitectura](#-arquitectura)
9. [Persistencia de datos](#-persistencia-de-datos)
10. [Pruebas](#-pruebas)
11. [Limitaciones](#-limitaciones)
12. [Conclusiones](#-conclusiones)

---

##  Características

- Partidos 5 vs 5 en una cancha de 960 × 540 píxeles con física de balón (fricción, velocidad máxima) y colisiones entre jugadores.
- Tres modos: individual contra la CPU, local para dos personas y torneo de tres equipos.
- CPU que busca al jugador más cercano, apoya en el ataque, protege la portería y decide entre pasar o disparar según posesión y distancia.
- Dificultad y duración del partido configurables.
- Historial de resultados, goles acumulados y clasificación guardados entre sesiones.
- Laboratorio con trazas textuales y benchmark de ocho operaciones algorítmicas.
- El benchmark corre en un `SwingWorker`, por lo que la interfaz no se bloquea.

##  Requisitos

| Herramienta | Versión |
| ----------- | ------- |
| JDK | 21 |
| Maven | Cualquier versión reciente (necesita conexión la primera vez para descargar dependencias) |
| IDE recomendado | IntelliJ IDEA Community o Ultimate |

Dependencia de pruebas: JUnit Jupiter 5.11.4.

## Instalación y ejecución

### Opción 1: IntelliJ IDEA

1. Descomprime el ZIP.
2. **File > Open** y selecciona la carpeta que contiene `pom.xml`.
3. Importa el proyecto como **Maven**.
4. En **Project Structure**, elige **JDK 21**.
5. Abre `Main.java` y pulsa **Run** junto al método `main`.

### Opción 2: JAR incluido

Si solo quieres jugar, el repositorio incluye un ejecutable:

```bash
java -jar FootballChampions.jar
```

### Opción 3: Terminal

**Linux / macOS**

```bash
javac -d out $(find src/main -name "*.java")
java -cp out ec.edu.uce.football.Main
```

**Windows (PowerShell)**

```powershell
javac -d out (Get-ChildItem -Recurse src/main -Filter *.java).FullName
java -cp out ec.edu.uce.football.Main
```

## 🎮 Cómo se juega

| Acción | Equipo azul | Equipo rojo |
| ------ | ----------- | ----------- |
| Mover | `W` `A` `S` `D` | Flechas |
| Cambiar de jugador (dorsal) | `Q` | `U` |
| Pasar | `E` | `I` |
| Disparar | `F` | `O` |

Teclas generales: `P` pausa el partido y `Esc` lo abandona **sin guardar**.

**Consejos:**

- El círculo amarillo marca al jugador que controlas.
- Acércate al balón para tomar posesión; los robos son automáticos.
- Solo puedes disparar con el jugador que tiene la posesión, así que cámbiate a él primero.
- Los disparos apuntan al centro de la portería.

## 🏆 Modos de juego

| Modo | Descripción |
| ---- | ----------- |
| **Individual** | Un jugador contra un rival automático. |
| **Local** | Dos personas en el mismo equipo. Los compañeros no seleccionados se posicionan solos. |
| **Torneo** | Liga de tres equipos con tres partidos. Victoria = 3 puntos, empate = 1, derrota = 0. Si hay empate en puntos, el campeonato es compartido. |

En el torneo los clubes usan los dos uniformes de cancha, por lo que las estadísticas se agregan **por lado** y no por la identidad del club.

## ⚙️ Configuración

Desde el menú de configuración puedes ajustar:

- **Duración del partido:** 60, 120, 180 o 300 segundos.
- **Dificultad:** Fácil, Normal o Difícil. Afecta la velocidad de la CPU y la frecuencia con la que toma decisiones.
- **Sonido de gol:** activado o desactivado.

##  Laboratorio de algoritmos

Se abre desde el menú principal. Selecciona una operación y pulsa **Ejecutar** para ver la traza paso a paso y las métricas. Trabaja con los datos del último partido de la sesión o, si aún no se ha jugado, con una formación inicial.

### Algoritmos implementados

| Algoritmo | Tiempo | Espacio auxiliar |
| --------- | ------ | ---------------- |
| Búsqueda lineal (jugador más cercano) | O(n) | O(1) |
| Búsqueda binaria | O(log n) peor caso | O(1) |
| Ordenamiento burbuja (optimizado) | O(n²) peor caso, O(n) mejor caso | O(1) |
| Ordenamiento por selección | O(n²) | O(1) |
| Ordenamiento por inserción | O(n²) peor caso, O(n) mejor caso | O(1) |
| Ordenamiento Shell (con mitades) | O(n²) cota de peor caso | O(1) |
| Suma iterativa | O(n) | O(1) |
| Suma recursiva | O(n) | O(n) por la pila |

La búsqueda lineal se usa dentro del propio partido: las distancias cambian en cada actualización y no están ordenadas, así que se recorren los cinco jugadores conservando el mínimo. La búsqueda binaria exige datos ordenados, por eso se ejecuta después de un ordenamiento.

### Cómo mide el benchmark

- Datos sintéticos reproducibles (goles) y **tres repeticiones** por prueba.
- Cada algoritmo recibe **copias idénticas** de los datos.
- El resultado se verifica contra `Arrays.sort`.
- Se registran tres métricas: comparaciones, movimientos (escrituras en el arreglo, no asignaciones locales) y tiempo en nanosegundos.
- No se ejecuta durante los partidos.
- Los tiempos son orientativos y dependen de la JVM.

### Resultados de referencia

Promedios de una ejecución de validación (tiempo en ms):

| n | Burbuja | Selección | Inserción | Shell |
| -: | ------: | --------: | --------: | ----: |
| 10 | 0.003 | 0.003 | 0.002 | 0.002 |
| 100 | 0.250 | 0.103 | 0.102 | 0.045 |
| 1 000 | 2.326 | 1.468 | 3.822 | 0.053 |
| 10 000 | 35.428 | 26.432 | 22.177 | 0.740 |

En todos los casos el resultado fue correcto frente a `Arrays.sort`. Shell fue el más rápido en estas mediciones, pero eso depende de los datos, el tamaño y la JVM; no es una garantía general.

## Arquitectura

La aplicación separa modelo, vista y persistencia:

```
original-java/
├── pom.xml
├── FootballChampions.jar
├── GUIA_EXPOSICION.md
├── VALIDACION.txt
└── src/
    ├── main/java/ec/edu/uce/football/
    │   ├── Main.java                    # Ventana, navegación, torneo, estadísticas y configuración
    │   ├── game/Match.java              # Modelo: jugadores, balón, colisiones, goles y decisiones de la CPU
    │   ├── ui/GamePanel.java            # Vista: teclado, temporizador y dibujo con Java2D
    │   ├── algorithms/Algorithms.java   # Búsqueda, ordenamiento, suma y recursión con métricas
    │   ├── laboratory/Laboratory.java   # Trazas y benchmark en SwingWorker
    │   └── persistence/Store.java       # Historial y configuración en archivos locales
    └── test/java/ec/edu/uce/football/
        └── ProjectTest.java             # Pruebas JUnit
```

**Decisiones de diseño:**

- **Swing:** viene incluido en Java y permite dibujar y recibir eventos sin motor externo.
- **Animación:** un `Timer` solicita una actualización cada 16 ms (aprox. 60 FPS); el modelo cambia posiciones y `repaint` pide el dibujo.
- **POO:** `Match` contiene jugadores y balón, y cada objeto reúne su estado y sus operaciones. `GamePanel` solo presenta ese estado y no guarda un marcador propio.
- **`SwingWorker`:** evita bloquear el hilo de la interfaz durante el benchmark.

## Persistencia de datos

La configuración y el historial se guardan en la carpeta `~/.football-champions`:

| Archivo | Contenido |
| ------- | --------- |
| `settings.properties` | Duración, dificultad, sonido y demás opciones |
| `history.txt` | Resultados de los partidos |

No se guarda una partida a medio jugar; al reiniciar se conservan resultados, goles acumulados, configuración y clasificación.

## Pruebas

```bash
mvn test
```

O desde IntelliJ: **Maven > Lifecycle > test**.

`ProjectTest` cubre la lógica sin interfaz gráfica con cuatro pruebas:

1. **Movimiento:** el jugador y el balón cambian de posición.
2. **Gol:** un balón fuera de la línea suma al marcador correcto.
3. **Algoritmos:** los cuatro ordenamientos, la búsqueda binaria y las dos sumas dan resultados correctos.
4. **Persistencia:** el historial y la configuración se guardan y se recuperan.

`VALIDACION.txt` conserva el resultado del benchmark de referencia.

## Limitaciones

Esta es una versión funcional base, no un producto comercial.

- No incluye música, silbato independiente, reasignación de teclas ni animaciones con sprites.
- El sonido de gol depende del sistema.
- El laboratorio muestra trazas textuales completas, no una animación interactiva paso a paso.
- No conserva el estado de un partido en curso al reiniciar.
- El temporizador usa pasos fijos, así que bajo carga el reloj puede retrasarse.

## Conclusiones

El proyecto demuestra cómo integrar algoritmos clásicos de búsqueda y ordenamiento en una aplicación gráfica real, combinando simulación, persistencia y medición de rendimiento. Los resultados del benchmark muestran con datos propios la diferencia entre algoritmos cuadráticos y Shell a medida que crece el tamaño de la entrada.

---

## 👤 Autor

**[Tu nombre]** – [Tu universidad / curso] – [Tu correo o GitHub]

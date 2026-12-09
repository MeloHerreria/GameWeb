# FOOTBALL CHAMPIONS – ALGORITHM EDITION 2.0 WEB

## Ejecución
En esta carpeta ejecutar `python -m http.server 8000` y abrir http://localhost:8000. No abrir index.html directamente: los módulos y workers requieren HTTP. No se necesita Java. Para pruebas: Node.js 18+ y `npm test`.

## Arquitectura
Se inspeccionó el código original y se conserva en original-java con su pom y JUnit. Se trasladó el modelo a JavaScript para evitar duplicación y latencia. No hay backend ni base de datos compartida. js/game.js contiene simulación y Canvas; js/app.js navegación, teclado, controles táctiles, torneo, historial y configuración; js/algorithms.js ordenamientos y trazas; js/worker.js medición independiente. localStorage conserva datos por navegador y origen.

## Laboratorio
Las trazas permiten avanzar, retroceder y cambiar velocidad. La búsqueda de cercanía se aplica en el partido; la visualización usa dorsales. La recursión muestra llamadas y retornos en texto. El tiempo del laboratorio incluye generación de trazas. El benchmark mide datos completos con copias equivalentes y validación contra sort nativo, sin dibujo; las animaciones simultáneas representan muestras de hasta 24 elementos. Las mediciones se realizan secuencialmente en un worker para evitar competencia entre algoritmos. Movimientos son escrituras en arreglo. 50.000 puede tardar; cancelar termina el worker.

## Controles
Azules WASD/Q/E/F; rojos flechas/U/I/O. P pausa; Escape abandona. Controles táctiles equivalentes. Robos por proximidad. Torneo de tres clubes con colores de cancha azul y rojo.

## GitHub y Render
Subir esta carpeta a un repositorio GitHub. Crear Static Site en Render, conectar repositorio, usar directorio de publicación `.` y comando `echo Sin compilacion`. También se incluye render.yaml. Abrir URL asignada y comprobar partido y worker. No se ha publicado.

## Validación y limitaciones
VALIDACION.txt contiene cinco pruebas Node aprobadas. No se completó la prueba gráfica Chromium (agotó el tiempo). Pendiente prueba manual de jugabilidad, persistencia y controles móviles. No hay música, reasignación de teclas, sincronización remota ni importación automática de historial Java. Estadísticas individuales del último partido. La búsqueda no usa tarjetas específicas y la pila recursiva es textual. No se ha validado 50.000 en todos los navegadores. El proyecto Java original no fue recompilado en esta etapa.

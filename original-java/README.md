# FOOTBALL CHAMPIONS – ALGORITHM EDITION

## Descripción y objetivos
Fútbol arcade 2D de cinco contra cinco. Practica programación orientada a objetos, simulación, persistencia, búsqueda y ordenamiento. La cancha se dibuja con Java2D sin imágenes externas.

## Tecnologías y requisitos
JDK 21, Swing, Java2D, Maven y JUnit 5. IntelliJ IDEA Community o Ultimate. Maven necesita conexión para descargar dependencias la primera vez.

## Instalación y ejecución
Descomprime el ZIP. En IntelliJ selecciona File > Open y abre la carpeta que contiene pom.xml. Importa como Maven y selecciona JDK 21 en Project Structure. Abre Main.java y pulsa Run junto a main. Para pruebas usa Maven > Lifecycle > test o `mvn test`. También puedes ejecutar `javac -d out` con todos los archivos Java de src/main y luego `java -cp out ec.edu.uce.football.Main`.

## Controles
Azules: W A S D, Q cambia dorsal, E pasa, F dispara. Rojos: flechas, U cambia dorsal, I pasa, O dispara. P pausa, Esc abandona sin guardar. El círculo amarillo señala al jugador seleccionado. Los disparos apuntan al centro de la portería. Acércate al balón para tomar posesión; los robos son automáticos. Cambia al jugador que tiene la posesión para disparar.

## Modos
Individual: rival automático con dificultad configurable. Local: dos personas; los compañeros no seleccionados se posicionan automáticamente. Torneo: liga de tres equipos con tres partidos y puntos 3/1/0; empate en puntos produce campeonato compartido. Los equipos del torneo usan los dos uniformes de cancha, y las estadísticas se agregan por lado, no por identidad del club.

## Laboratorio
Abre el laboratorio desde el menú y selecciona una operación. Ejecutar muestra trazas textuales y resultados. Usa el último partido de la sesión o una formación inicial si no se ha jugado. Benchmark usa datos sintéticos reproducibles, tres repeticiones y copias idénticas para cada algoritmo; verifica el resultado contra Arrays.sort. Los movimientos cuentan escrituras en el arreglo, no asignaciones locales. Los tiempos son orientativos y dependen de la JVM. No se ejecuta durante partidos.

## Estructura
- Main: ventana, navegación, torneo, estadísticas y configuración.
- game/Match: modelo, jugadores, balón, colisiones y decisiones automáticas.
- ui/GamePanel: teclado, temporizador y dibujo.
- algorithms/Algorithms: búsqueda, ordenamiento, suma y recursión.
- laboratory/Laboratory: trazas y benchmark en SwingWorker.
- persistence/Store: historial y propiedades en ~/.football-champions.
- src/test: pruebas JUnit.

## Limitaciones y conclusiones
Versión funcional base, no producto comercial. No incluye música, silbato independiente, reasignación de teclas ni animaciones de personajes con sprites. El sonido de gol depende del sistema. El laboratorio muestra trazas textuales completas, no animación interactiva por pasos. No conserva el estado del último partido al reiniciar; sí conserva resultados, goles acumulados, configuración y clasificación. El temporizador usa pasos fijos, por lo que bajo carga el reloj puede retrasarse. El proyecto demuestra cómo integrar algoritmos en una aplicación gráfica real. Maven no estaba disponible en el entorno de creación; se compiló con javac 21 y se ejecutó una prueba independiente de lógica y benchmark. Las pruebas JUnit se entregan pero no se ejecutaron aquí.

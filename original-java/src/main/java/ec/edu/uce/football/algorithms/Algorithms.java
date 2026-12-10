
package ec.edu.uce.football.algorithms;

import ec.edu.uce.football.game.Match.Player;

import java.util.Arrays;
import java.util.function.Consumer;

/**
 * Algoritmos de búsqueda, ordenamiento y recursividad.
 * Incluye métricas de comparaciones, movimientos y tiempo.
 */
public class Algorithms {

    // =====================================================
    // BÚSQUEDA LINEAL: JUGADOR MÁS CERCANO
    // =====================================================

    public static Player nearest(Player[] players, double x, double y) {

        if (players == null || players.length == 0) {
            return null;
        }

        Player best = null;
        double min = Double.MAX_VALUE;

        for (Player p : players) {

            if (p == null) {
                continue;
            }

            double distance = Math.hypot(
                    p.x - x,
                    p.y - y
            );

            if (distance < min) {
                min = distance;
                best = p;
            }
        }

        return best;
    }

    // =====================================================
    // BÚSQUEDA BINARIA
    // =====================================================

    /**
     * Busca un elemento en un arreglo previamente ordenado.
     *
     * Devuelve la posición del elemento o -1 si no existe.
     */
    public static int binary(
            int[] a,
            int key,
            Consumer<String> log
    ) {

        if (a == null || a.length == 0) {
            return -1;
        }

        int left = 0;
        int right = a.length - 1;

        while (left <= right) {

            int middle = left + (right - left) / 2;

            if (log != null) {
                log.accept(
                        "Intervalo " + left + "–" + right
                                + ", centro " + middle
                                + ": " + a[middle]
                );
            }

            if (a[middle] == key) {
                if (log != null) {
                    log.accept("Elemento encontrado.");
                }

                return middle;
            }

            if (a[middle] < key) {
                left = middle + 1;
            } else {
                right = middle - 1;
            }
        }

        if (log != null) {
            log.accept("Elemento no encontrado.");
        }

        return -1;
    }

    // =====================================================
    // MÉTRICAS
    // =====================================================

    /**
     * comparisons: comparaciones realizadas.
     * moves: movimientos o escrituras de elementos.
     * nanos: tiempo de ejecución en nanosegundos.
     */
    public record Metrics(
            long comparisons,
            long moves,
            long nanos
    ) {}

    // =====================================================
    // ORDENAMIENTOS
    // =====================================================

    /**
     * type:
     * 0 = Bubble Sort
     * 1 = Selection Sort
     * 2 = Insertion Sort
     * 3 = Shell Sort
     */
    public static Metrics sort(
            int[] a,
            int type,
            Consumer<String> log
    ) {

        if (a == null) {
            throw new IllegalArgumentException(
                    "El arreglo no puede ser nulo."
            );
        }

        if (type < 0 || type > 3) {
            throw new IllegalArgumentException(
                    "Tipo de ordenamiento inválido."
            );
        }

        long comparisons = 0;
        long moves = 0;

        long start = System.nanoTime();

        int n = a.length;

        switch (type) {

            // =============================================
            // 0. BUBBLE SORT
            // =============================================

            case 0 -> {

                for (int i = n - 1; i > 0; i--) {

                    boolean changed = false;

                    for (int j = 0; j < i; j++) {

                        comparisons++;

                        if (a[j] > a[j + 1]) {

                            int temp = a[j];

                            a[j] = a[j + 1];
                            a[j + 1] = temp;

                            moves += 2;
                            changed = true;
                        }
                    }

                    if (log != null) {
                        log.accept(
                                "Pasada " + (n - i)
                                        + ": " + Arrays.toString(a)
                        );
                    }

                    // Si no hubo intercambios, ya está ordenado.
                    if (!changed) {
                        break;
                    }
                }
            }

            // =============================================
            // 1. SELECTION SORT
            // =============================================

            case 1 -> {

                for (int i = 0; i < n - 1; i++) {

                    int min = i;

                    for (int j = i + 1; j < n; j++) {

                        comparisons++;

                        if (a[j] < a[min]) {
                            min = j;
                        }
                    }

                    if (min != i) {

                        int temp = a[i];

                        a[i] = a[min];
                        a[min] = temp;

                        moves += 2;
                    }

                    if (log != null) {
                        log.accept(
                                "Pasada " + (i + 1)
                                        + ": " + Arrays.toString(a)
                        );
                    }
                }
            }

            // =============================================
            // 2. INSERTION SORT
            // =============================================

            case 2 -> {

                for (int i = 1; i < n; i++) {

                    int value = a[i];
                    int j = i - 1;

                    while (j >= 0) {

                        comparisons++;

                        if (a[j] <= value) {
                            break;
                        }

                        a[j + 1] = a[j];

                        moves++;
                        j--;
                    }

                    a[j + 1] = value;
                    moves++;

                    if (log != null) {
                        log.accept(
                                "Pasada " + i
                                        + ": " + Arrays.toString(a)
                        );
                    }
                }
            }

            // =============================================
            // 3. SHELL SORT
            // =============================================

            case 3 -> {

                for (int gap = n / 2; gap > 0; gap /= 2) {

                    if (log != null) {
                        log.accept("Intervalo: " + gap);
                    }

                    for (int i = gap; i < n; i++) {

                        int value = a[i];
                        int j = i;

                        while (j >= gap) {

                            comparisons++;

                            if (a[j - gap] <= value) {
                                break;
                            }

                            a[j] = a[j - gap];

                            moves++;
                            j -= gap;
                        }

                        a[j] = value;
                        moves++;
                    }

                    if (log != null) {
                        log.accept(
                                "Resultado: " + Arrays.toString(a)
                        );
                    }
                }
            }
        }

        long elapsed = System.nanoTime() - start;

        return new Metrics(
                comparisons,
                moves,
                elapsed
        );
    }

    // =====================================================
    // SUMA ITERATIVA
    // =====================================================

    public static int sum(int[] a) {

        if (a == null || a.length == 0) {
            return 0;
        }

        int total = 0;

        for (int value : a) {
            total += value;
        }

        return total;
    }

    // =====================================================
    // SUMA RECURSIVA
    // =====================================================

    public static int recursive(
            int[] a,
            int n,
            Consumer<String> log
    ) {

        if (a == null) {
            throw new IllegalArgumentException(
                    "El arreglo no puede ser nulo."
            );
        }

        if (n < 0 || n > a.length) {
            throw new IllegalArgumentException(
                    "El tamaño indicado no es válido."
            );
        }

        if (log != null) {
            log.accept("Llamada con n = " + n);
        }

        // Caso base.
        if (n == 0) {
            return 0;
        }

        // Caso recursivo.
        return a[n - 1] + recursive(a, n - 1, log);
    }
}

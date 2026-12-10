
package ec.edu.uce.football.laboratory;

import ec.edu.uce.football.algorithms.Algorithms;
import ec.edu.uce.football.game.Match;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.Arrays;
import java.util.Random;

public class Laboratory extends JPanel {

    final JTextArea output = new JTextArea();

    final JComboBox<String> choice = new JComboBox<>(
            new String[]{
                    "Búsqueda lineal",
                    "Búsqueda binaria",
                    "Bubble Sort",
                    "Selection Sort",
                    "Insertion Sort",
                    "Shell Sort",
                    "Iteración",
                    "Recursividad",
                    "Complejidad",
                    "Benchmark"
            }
    );

    private final JButton run = new JButton("▶  Ejecutar");
    private final JButton exit = new JButton("←  Volver");

    private final JLabel status = new JLabel(
            "Selecciona un algoritmo para comenzar"
    );

    private final Color background = new Color(12, 22, 38);
    private final Color panelColor = new Color(22, 37, 57);
    private final Color blue = new Color(40, 130, 255);
    private final Color textColor = new Color(230, 240, 250);

    private final BenchmarkChart chart = new BenchmarkChart();

    private static volatile double[][] benchmarkTimes;

    // =====================================================
    // CONSTRUCTOR
    // =====================================================

    public Laboratory(Match match, Runnable back) {

        setLayout(new BorderLayout(15, 15));
        setBackground(background);
        setBorder(new EmptyBorder(22, 25, 18, 25));

        // ENCABEZADO
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JPanel titles = new JPanel();
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));
        titles.setOpaque(false);

        JLabel title = new JLabel("LABORATORIO DE ALGORITMOS");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("SansSerif", Font.BOLD, 25));

        JLabel subtitle = new JLabel(
                "Análisis, ejecución y comparación de algoritmos"
        );
        subtitle.setForeground(new Color(155, 180, 205));
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 13));

        titles.add(title);
        titles.add(Box.createVerticalStrut(5));
        titles.add(subtitle);

        header.add(titles, BorderLayout.WEST);

        JLabel tag = new JLabel("FOOTBALL CHAMPIONS");
        tag.setForeground(blue);
        tag.setFont(new Font("SansSerif", Font.BOLD, 13));

        header.add(tag, BorderLayout.EAST);

        add(header, BorderLayout.NORTH);

        // PANEL CENTRAL
        JPanel center = new JPanel(new BorderLayout(12, 12));
        center.setOpaque(false);

        // SELECTOR DE ALGORITMOS
        JPanel controls = new JPanel(new BorderLayout(12, 8));
        controls.setBackground(panelColor);
        controls.setBorder(new EmptyBorder(15, 17, 15, 17));

        JLabel selectorTitle = new JLabel("SELECCIONAR ALGORITMO");
        selectorTitle.setForeground(textColor);
        selectorTitle.setFont(new Font("SansSerif", Font.BOLD, 13));

        choice.setFont(new Font("SansSerif", Font.PLAIN, 14));
        choice.setBackground(new Color(35, 53, 75));
        choice.setForeground(Color.WHITE);
        choice.setFocusable(false);

        JPanel selector = new JPanel(new BorderLayout(10, 0));
        selector.setOpaque(false);
        selector.add(choice, BorderLayout.CENTER);

        styleButton(run, blue);
        styleButton(exit, new Color(65, 82, 105));

        JPanel actions = new JPanel(new GridLayout(1, 2, 10, 0));
        actions.setOpaque(false);
        actions.add(run);
        actions.add(exit);

        JPanel controlContent = new JPanel(new BorderLayout(10, 10));
        controlContent.setOpaque(false);
        controlContent.add(selectorTitle, BorderLayout.NORTH);
        controlContent.add(selector, BorderLayout.CENTER);
        controlContent.add(actions, BorderLayout.EAST);

        controls.add(controlContent, BorderLayout.CENTER);

        center.add(controls, BorderLayout.NORTH);

        // PANEL DE RESULTADOS
        JPanel resultPanel = new JPanel(new BorderLayout(0, 10));
        resultPanel.setBackground(panelColor);
        resultPanel.setBorder(new EmptyBorder(15, 17, 15, 17));

        JPanel resultHeader = new JPanel(new BorderLayout());
        resultHeader.setOpaque(false);

        JLabel resultTitle = new JLabel("RESULTADOS DE EJECUCIÓN");
        resultTitle.setForeground(Color.WHITE);
        resultTitle.setFont(new Font("SansSerif", Font.BOLD, 14));

        JLabel resultTag = new JLabel("CONSOLA DE ANÁLISIS");
        resultTag.setForeground(new Color(100, 170, 255));
        resultTag.setFont(new Font("SansSerif", Font.BOLD, 10));

        resultHeader.add(resultTitle, BorderLayout.WEST);
        resultHeader.add(resultTag, BorderLayout.EAST);

        output.setEditable(false);
        output.setLineWrap(true);
        output.setWrapStyleWord(true);
        output.setBackground(new Color(9, 18, 31));
        output.setForeground(new Color(190, 220, 245));
        output.setCaretColor(Color.WHITE);
        output.setFont(new Font("Monospaced", Font.PLAIN, 13));
        output.setMargin(new Insets(15, 15, 15, 15));

        JScrollPane scroll = new JScrollPane(output);

        scroll.setBorder(
                BorderFactory.createLineBorder(
                        new Color(45, 65, 88)
                )
        );

        // GRÁFICA DEL BENCHMARK
        chart.setVisible(false);

        resultPanel.add(resultHeader, BorderLayout.NORTH);
        resultPanel.add(scroll, BorderLayout.CENTER);
        resultPanel.add(chart, BorderLayout.SOUTH);

        center.add(resultPanel, BorderLayout.CENTER);

        add(center, BorderLayout.CENTER);

        // BARRA INFERIOR
        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);

        status.setForeground(new Color(145, 170, 195));
        status.setFont(new Font("SansSerif", Font.PLAIN, 12));

        JLabel footerText = new JLabel(
                "JAVA SWING  |  ALGORITHM EDITION"
        );
        footerText.setForeground(new Color(90, 120, 150));
        footerText.setFont(new Font("SansSerif", Font.BOLD, 10));

        footer.add(status, BorderLayout.WEST);
        footer.add(footerText, BorderLayout.EAST);

        add(footer, BorderLayout.SOUTH);

        // EVENTOS
        exit.addActionListener(e -> back.run());

        run.addActionListener(e -> executeAlgorithm(match));

        choice.addActionListener(e -> {

            status.setText(
                    "Algoritmo seleccionado: " +
                            choice.getSelectedItem()
            );

            chart.setVisible(false);
        });

        output.setText(
                "BIENVENIDO AL LABORATORIO\n\n" +
                        "Aquí puedes ejecutar diferentes algoritmos,\n" +
                        "observar sus resultados y analizar su rendimiento.\n\n" +
                        "Selecciona una opción y presiona EJECUTAR.\n"
        );
    }

    // =====================================================
    // ESTILO DE BOTONES
    // =====================================================

    private void styleButton(JButton button, Color color) {

        button.setFont(new Font("SansSerif", Font.BOLD, 13));
        button.setForeground(Color.WHITE);
        button.setBackground(color);
        button.setFocusPainted(false);
        button.setBorder(new EmptyBorder(11, 17, 11, 17));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setOpaque(true);
    }

    // =====================================================
    // EJECUCIÓN DE ALGORITMOS
    // =====================================================

    private void executeAlgorithm(Match match) {

        output.setText("");

        int mode = choice.getSelectedIndex();

        chart.setVisible(mode == 9);
        chart.repaint();

        // BENCHMARK EN SEGUNDO PLANO
        if (mode == 9) {

            run.setEnabled(false);
            choice.setEnabled(false);

            status.setText("Ejecutando benchmark...");

            output.setText(
                    "ANÁLISIS DE RENDIMIENTO\n\n" +
                            "Se están ejecutando las pruebas.\n" +
                            "Por favor, espera...\n"
            );

            new SwingWorker<String, Void>() {

                @Override
                protected String doInBackground() {
                    return benchmark();
                }

                @Override
                protected void done() {

                    try {

                        output.setText(get());

                        chart.setData(benchmarkTimes);
                        chart.setVisible(true);

                        status.setText(
                                "Benchmark finalizado correctamente."
                        );

                    } catch (Exception ex) {

                        output.setText(
                                "ERROR EN EL BENCHMARK:\n" + ex
                        );

                        chart.setVisible(false);

                        status.setText(
                                "Error durante la ejecución."
                        );
                    }

                    run.setEnabled(true);
                    choice.setEnabled(true);
                }

            }.execute();

            return;
        }

        // DATOS DE LOS JUGADORES
        long start = System.nanoTime();

        int[] a = Arrays.stream(match.teams[0])
                .mapToInt(p -> p.goals)
                .toArray();

        output.append("====================================\n");
        output.append("       LABORATORIO DE ALGORITMOS\n");
        output.append("====================================\n\n");

        switch (mode) {

            // =============================================
            // BÚSQUEDA LINEAL
            // =============================================

            case 0 -> {

                output.append("BÚSQUEDA LINEAL\n\n");
                output.append("Complejidad temporal: O(n)\n");
                output.append("Espacio auxiliar: O(1)\n\n");

                for (var p : match.teams[0]) {

                    double distance = Math.hypot(
                            p.x - match.ball.x,
                            p.y - match.ball.y
                    );

                    output.append(
                            "Jugador " + p.number +
                                    " | Distancia: " +
                                    String.format("%.2f", distance) + "\n"
                    );
                }

                var nearest = match.nearest(0);

                if (nearest != null) {

                    output.append(
                            "\nJugador más cercano: dorsal " +
                                    nearest.number + "\n"
                    );

                } else {

                    output.append(
                            "\nNo se encontraron jugadores.\n"
                    );
                }
            }

            // =============================================
            // BÚSQUEDA BINARIA
            // =============================================

            case 1 -> {

                output.append("BÚSQUEDA BINARIA\n\n");
                output.append("Complejidad temporal: O(log n)\n");
                output.append("Espacio auxiliar: O(1)\n\n");

                int index = Algorithms.binary(
                        new int[]{1, 2, 3, 4, 5},
                        4,
                        s -> output.append(s + "\n")
                );

                output.append(
                        "\nÍndice encontrado: " + index + "\n"
                );
            }

            // =============================================
            // ORDENAMIENTOS
            // =============================================

            case 2, 3, 4, 5 -> {

                int algorithm = mode - 2;

                String[] names = {
                        "Bubble Sort",
                        "Selection Sort",
                        "Insertion Sort",
                        "Shell Sort"
                };

                output.append(names[algorithm] + "\n\n");

                output.append(
                        "Datos originales: " +
                                Arrays.toString(a) + "\n\n"
                );

                output.append("Ejecutando ordenamiento...\n\n");

                var metrics = Algorithms.sort(
                        a,
                        algorithm,
                        s -> output.append(s + "\n")
                );

                output.append("\nRESULTADO FINAL\n");

                output.append(
                        "Datos ordenados: " +
                                Arrays.toString(a) + "\n"
                );

                output.append(
                        "Comparaciones: " +
                                metrics.comparisons() + "\n"
                );

                output.append(
                        "Movimientos: " +
                                metrics.moves() + "\n"
                );

                output.append(
                        "Tiempo del algoritmo: " +
                                metrics.nanos() + " ns\n"
                );
            }

            // =============================================
            // ITERACIÓN
            // =============================================

            case 6 -> {

                output.append("SUMA ITERATIVA\n\n");
                output.append("Complejidad temporal: O(n)\n");
                output.append("Espacio auxiliar: O(1)\n\n");

                for (int v : a) {
                    output.append("Sumar: " + v + "\n");
                }

                output.append(
                        "\nResultado total: " +
                                Algorithms.sum(a) + "\n"
                );
            }

            // =============================================
            // RECURSIVIDAD
            // =============================================

            case 7 -> {

                output.append("SUMA RECURSIVA\n\n");
                output.append("Complejidad temporal: O(n)\n");
                output.append("Espacio de pila: O(n)\n\n");

                int result = Algorithms.recursive(
                        a,
                        a.length,
                        s -> output.append(s + "\n")
                );

                output.append(
                        "\nResultado total: " + result + "\n"
                );
            }

            // =============================================
            // COMPLEJIDAD
            // =============================================

            case 8 -> {

                output.append("ANÁLISIS DE COMPLEJIDAD\n\n");

                output.append(
                        String.format(
                                "%-10s %-12s %-15s %-15s%n",
                                "n",
                                "log2(n)",
                                "n log2(n)",
                                "n²"
                        )
                );

                output.append(
                        "--------------------------------------------\n"
                );

                for (int n : new int[]{10, 100, 1000, 10000}) {

                    double log = Math.log(n) / Math.log(2);

                    output.append(
                            String.format(
                                    "%-10d %-12.2f %-15.2f %-15d%n",
                                    n,
                                    log,
                                    n * log,
                                    n * n
                            )
                    );
                }

                output.append("\n");
                output.append("O(1): constante\n");
                output.append("O(log n): logarítmica\n");
                output.append("O(n): lineal\n");
                output.append("O(n log n): lineal-logarítmica\n");
                output.append("O(n²): cuadrática\n");
            }
        }

        long elapsed = System.nanoTime() - start;

        output.append("\n------------------------------------\n");

        output.append(
                "Tiempo total de demostración: " +
                        elapsed + " ns\n"
        );

        status.setText("Ejecución finalizada correctamente.");
    }

    // =====================================================
    // BENCHMARK DE ORDENAMIENTOS
    // =====================================================

    public static String benchmark() {

        StringBuilder b = new StringBuilder();

        b.append("BENCHMARK DE ORDENAMIENTOS\n");
        b.append("============================================\n\n");

        b.append("Promedio de 3 repeticiones por algoritmo.\n");
        b.append("Datos sintéticos generados aleatoriamente.\n\n");

        Random r = new Random(42);

        String[] names = {
                "Bubble Sort",
                "Selection Sort",
                "Insertion Sort",
                "Shell Sort"
        };

        int[] sizes = {10, 100, 1000, 10000};

        double[][] times = new double[4][sizes.length];

        for (int sizeIndex = 0;
             sizeIndex < sizes.length;
             sizeIndex++) {

            int n = sizes[sizeIndex];

            b.append("\nTAMAÑO DEL ARREGLO: ")
                    .append(n)
                    .append("\n");

            b.append("--------------------------------------------\n");

            int[][] data = new int[3][n];

            for (int[] a : data) {

                for (int i = 0; i < n; i++) {
                    a[i] = r.nextInt(1000);
                }
            }

            for (int type = 0; type < 4; type++) {

                long comparisons = 0;
                long moves = 0;
                long nanos = 0;

                for (int[] original : data) {

                    int[] a = original.clone();
                    int[] expected = original.clone();

                    Arrays.sort(expected);

                    var metrics = Algorithms.sort(
                            a,
                            type,
                            null
                    );

                    if (!Arrays.equals(a, expected)) {

                        throw new IllegalStateException(
                                "Orden incorrecto en " + names[type]
                        );
                    }

                    comparisons += metrics.comparisons();
                    moves += metrics.moves();
                    nanos += metrics.nanos();
                }

                double averageNanos = nanos / 3.0;

                times[type][sizeIndex] = averageNanos;

                b.append(
                        String.format(
                                "%-16s %10.3f ms%n",
                                names[type],
                                averageNanos / 1_000_000.0
                        )
                );

                b.append(
                        String.format(
                                "  Comparaciones: %d%n",
                                comparisons / 3
                        )
                );

                b.append(
                        String.format(
                                "  Movimientos:   %d%n",
                                moves / 3
                        )
                );

                b.append("  Estado: CORRECTO\n\n");
            }
        }

        benchmarkTimes = times;

        b.append("============================================\n");
        b.append("TODAS LAS PRUEBAS FINALIZARON CORRECTAMENTE.\n");

        return b.toString();
    }

    // =====================================================
    // GRÁFICA COMPARATIVA DEL BENCHMARK
    // =====================================================

    private static class BenchmarkChart extends JPanel {

        private double[][] data;

        private final String[] names = {
                "Bubble",
                "Selection",
                "Insertion",
                "Shell"
        };

        private final int[] sizes = {
                10, 100, 1000, 10000
        };

        private final Color[] colors = {
                new Color(255, 95, 95),
                new Color(255, 190, 70),
                new Color(60, 180, 255),
                new Color(80, 220, 150)
        };

        public BenchmarkChart() {

            setBackground(new Color(9, 18, 31));
            setPreferredSize(new Dimension(500, 220));

            setBorder(
                    BorderFactory.createLineBorder(
                            new Color(45, 65, 88)
                    )
            );
        }

        public void setData(double[][] data) {

            this.data = data;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {

            super.paintComponent(g);

            Graphics2D g2 = (Graphics2D) g.create();

            g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
            );

            int width = getWidth();
            int height = getHeight();

            g2.setColor(Color.WHITE);
            g2.setFont(new Font("SansSerif", Font.BOLD, 13));

            g2.drawString(
                    "COMPARACIÓN DE TIEMPOS DE EJECUCIÓN",
                    18,
                    20
            );

            if (data == null) {

                g2.setColor(new Color(160, 180, 200));

                g2.drawString(
                        "Ejecuta el Benchmark para visualizar los resultados.",
                        20,
                        65
                );

                g2.dispose();
                return;
            }

            int left = 65;
            int right = width - 25;
            int top = 42;
            int bottom = height - 48;

            int graphWidth = right - left;
            int graphHeight = bottom - top;

            double max = 0;

            for (double[] algorithm : data) {

                for (double value : algorithm) {
                    max = Math.max(max, value / 1_000_000.0);
                }
            }

            if (max <= 0) {
                max = 1;
            }

            // EJES Y LÍNEAS HORIZONTALES
            g2.setFont(new Font("SansSerif", Font.PLAIN, 10));

            for (int i = 0; i <= 4; i++) {

                int y = bottom - (i * graphHeight / 4);

                g2.setColor(new Color(43, 60, 80));

                g2.drawLine(left, y, right, y);

                double value = max * i / 4.0;

                g2.setColor(new Color(165, 185, 205));

                g2.drawString(
                        String.format("%.2f", value),
                        8,
                        y + 4
                );
            }

            // ETIQUETAS DEL EJE HORIZONTAL
            for (int i = 0; i < sizes.length; i++) {

                int x = left + i * graphWidth / (sizes.length - 1);

                g2.setColor(new Color(165, 185, 205));

                g2.drawString(
                        String.valueOf(sizes[i]),
                        x - 12,
                        bottom + 17
                );
            }

            // DIBUJAR LAS CUATRO LÍNEAS
            for (int algorithm = 0; algorithm < 4; algorithm++) {

                g2.setColor(colors[algorithm]);

                g2.setStroke(
                        new BasicStroke(
                                2.5f,
                                BasicStroke.CAP_ROUND,
                                BasicStroke.JOIN_ROUND
                        )
                );

                for (int i = 0; i < sizes.length - 1; i++) {

                    int x1 = left + i * graphWidth / (sizes.length - 1);
                    int x2 = left + (i + 1) * graphWidth / (sizes.length - 1);

                    double value1 = data[algorithm][i] / 1_000_000.0;
                    double value2 = data[algorithm][i + 1] / 1_000_000.0;

                    int y1 = bottom -
                            (int) (value1 / max * graphHeight);

                    int y2 = bottom -
                            (int) (value2 / max * graphHeight);

                    g2.drawLine(x1, y1, x2, y2);

                    g2.fillOval(x1 - 4, y1 - 4, 8, 8);

                    if (i == sizes.length - 2) {
                        g2.fillOval(x2 - 4, y2 - 4, 8, 8);
                    }
                }
            }

            // LEYENDA
            int legendX = left;

            for (int i = 0; i < names.length; i++) {

                g2.setColor(colors[i]);

                g2.fillOval(
                        legendX,
                        height - 20,
                        8,
                        8
                );

                g2.setColor(Color.WHITE);

                g2.drawString(
                        names[i],
                        legendX + 12,
                        height - 12
                );

                legendX += 105;
            }

            g2.dispose();
        }
    }
}

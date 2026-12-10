
package ec.edu.uce.football;

import ec.edu.uce.football.game.Match;
import ec.edu.uce.football.ui.GamePanel;
import ec.edu.uce.football.persistence.Store;
import ec.edu.uce.football.laboratory.Laboratory;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.nio.file.*;
import java.util.*;

public class Main {

    final JFrame frame = new JFrame(
            "FOOTBALL CHAMPIONS - ALGORITHM EDITION"
    );

    final Store store = new Store(
            Path.of(
                    System.getProperty("user.home"),
                    ".football-champions"
            )
    );

    Match last = new Match(true, 120, 1);

    int round;
    int[] points = new int[3];

    String[] names = {"Azules", "Rojos", "Verdes"};

    final Color BACKGROUND = new Color(10, 19, 32);
    final Color PANEL = new Color(21, 35, 53);
    final Color BLUE = new Color(35, 125, 255);
    final Color GREEN = new Color(38, 190, 120);
    final Color WHITE = new Color(240, 245, 250);
    final Color MUTED = new Color(165, 183, 203);

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Main().menu());
    }

    public Main() {

        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(1050, 720);
        frame.setMinimumSize(new Dimension(850, 620));
        frame.setLocationRelativeTo(null);

        round = Integer.parseInt(
                store.settings.getProperty("round", "0")
        );

        for (int i = 0; i < 3; i++) {
            points[i] = Integer.parseInt(
                    store.settings.getProperty("points" + i, "0")
            );
        }
    }

    // PANEL PRINCIPAL DE CADA PANTALLA
    JPanel base(String title) {

        JPanel p = new JPanel(new BorderLayout(15, 20));
        p.setBackground(BACKGROUND);

        p.setBorder(
                BorderFactory.createEmptyBorder(25, 35, 25, 35)
        );

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JLabel logo = new JLabel("FOOTBALL CHAMPIONS");
        logo.setForeground(WHITE);
        logo.setFont(new Font("SansSerif", Font.BOLD, 29));

        JLabel subtitle = new JLabel(
                "ALGORITHM EDITION  •  2D FOOTBALL EXPERIENCE"
        );
        subtitle.setForeground(GREEN);
        subtitle.setFont(new Font("SansSerif", Font.BOLD, 11));

        JPanel titlePanel = new JPanel();
        titlePanel.setOpaque(false);
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));

        titlePanel.add(logo);
        titlePanel.add(Box.createVerticalStrut(5));
        titlePanel.add(subtitle);

        header.add(titlePanel, BorderLayout.WEST);

        JPanel section = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        section.setOpaque(false);

        JLabel sectionName = new JLabel(title.toUpperCase());
        sectionName.setForeground(MUTED);
        sectionName.setFont(new Font("SansSerif", Font.BOLD, 14));

        section.add(sectionName);
        header.add(section, BorderLayout.EAST);

        p.add(header, BorderLayout.NORTH);

        return p;
    }

    // PANEL PARA ORGANIZAR EL CONTENIDO
    JPanel contentPanel() {

        JPanel panel = new JPanel();
        panel.setOpaque(false);

        panel.setBorder(
                BorderFactory.createEmptyBorder(15, 35, 15, 35)
        );

        return panel;
    }

    // BOTONES MODERNOS
    void button(JPanel p, String name, Runnable action) {

        JButton b = new JButton(name);

        b.setFont(new Font("SansSerif", Font.BOLD, 16));
        b.setForeground(WHITE);
        b.setBackground(PANEL);

        b.setFocusPainted(false);
        b.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                new Color(55, 78, 105), 1
                        ),
                        BorderFactory.createEmptyBorder(15, 18, 15, 18)
                )
        );

        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.setOpaque(true);

        b.addMouseListener(new MouseAdapter() {

            @Override
            public void mouseEntered(MouseEvent e) {
                b.setBackground(new Color(38, 61, 87));
                b.setForeground(new Color(120, 210, 255));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                b.setBackground(PANEL);
                b.setForeground(WHITE);
            }
        });

        b.addActionListener(e -> action.run());

        p.add(b);
    }

    // ETIQUETAS
    JLabel label(String value, int size, Color color) {

        JLabel l = new JLabel(value);
        l.setFont(new Font("SansSerif", Font.BOLD, size));
        l.setForeground(color);

        return l;
    }

    void show(JPanel panel) {

        frame.setContentPane(panel);
        frame.revalidate();
        frame.repaint();
        frame.setVisible(true);

        panel.requestFocusInWindow();
    }

    // MENU PRINCIPAL
    void menu() {

        JPanel p = base("Menú principal");

        JPanel center = new JPanel(new BorderLayout(10, 20));
        center.setOpaque(false);

        JPanel welcome = new JPanel();
        welcome.setOpaque(false);
        welcome.setLayout(new BoxLayout(welcome, BoxLayout.Y_AXIS));

        JLabel title = label(
                "DOMINA LA CANCHA",
                30,
                WHITE
        );

        JLabel description = label(
                "Compite, mejora tus habilidades y demuestra quién es el campeón.",
                14,
                MUTED
        );

        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        description.setAlignmentX(Component.CENTER_ALIGNMENT);

        welcome.add(title);
        welcome.add(Box.createVerticalStrut(8));
        welcome.add(description);

        center.add(welcome, BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(4, 2, 14, 14));
        grid.setOpaque(false);
        grid.setBorder(
                BorderFactory.createEmptyBorder(20, 40, 15, 40)
        );

        button(grid, "⚽  JUGAR PARTIDO", () -> {

            Object[] modes = {
                    "Individual contra CPU",
                    "Dos jugadores"
            };

            int m = JOptionPane.showOptionDialog(
                    frame,
                    "Selecciona la modalidad del partido",
                    "Nuevo partido",
                    JOptionPane.DEFAULT_OPTION,
                    JOptionPane.QUESTION_MESSAGE,
                    null,
                    modes,
                    modes[0]
            );

            if (m >= 0) {
                play(m == 0, false);
            }
        });

        button(grid, "🏆  TORNEO", this::tournament);

        button(grid, "👥  EQUIPOS", () -> text(
                "Equipos",
                "EQUIPOS DISPONIBLES\n\n" +
                        "AZULES\n" +
                        "Equipo local de color azul.\n\n" +
                        "ROJOS\n" +
                        "Equipo rival de color rojo.\n\n" +
                        "VERDES\n" +
                        "Equipo adicional del torneo.\n\n" +
                        "FORMACIÓN DE JUGADORES\n" +
                        "1. Portero\n" +
                        "2. Defensa\n" +
                        "3. Defensa\n" +
                        "4. Delantero\n" +
                        "5. Delantero"
        ));

        button(grid, "📊  ESTADÍSTICAS", this::stats);

        button(grid, "🧪  LABORATORIO", () ->
                show(new Laboratory(last, this::menu))
        );

        button(grid, "📜  HISTORIAL", () -> {

            String history = store.history.isEmpty()
                    ? "Todavía no existen partidos registrados."
                    : String.join("\n\n", store.history);

            text("Historial de partidos", history);
        });

        button(grid, "⚙  CONFIGURACIÓN", this::settings);

        button(grid, "✖  SALIR", () -> {

            store.save();
            frame.dispose();
        });

        center.add(grid, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.CENTER));
        footer.setOpaque(false);

        footer.add(label(
                "FOOTBALL CHAMPIONS  |  JAVA SWING",
                11,
                MUTED
        ));

        center.add(footer, BorderLayout.SOUTH);

        p.add(center, BorderLayout.CENTER);

        show(p);
    }

    // INICIAR PARTIDO
    void play(boolean solo, boolean tournament) {

        JOptionPane.showMessageDialog(
                frame,
                "AZULES: WASD para mover, Q cambiar, E pase, F disparo.\n" +
                        "ROJOS: flechas, U cambiar, I pase, O disparo.\n" +
                        "P: pausa. ESC: abandonar.",
                "Controles del partido",
                JOptionPane.INFORMATION_MESSAGE
        );

        Match m = new Match(
                solo,
                Integer.parseInt(
                        store.settings.getProperty("seconds", "120")
                ),
                Integer.parseInt(
                        store.settings.getProperty("difficulty", "1")
                )
        );

        show(new GamePanel(
                m,
                Boolean.parseBoolean(
                        store.settings.getProperty("sound", "true")
                ),
                result -> {

                    last = result;

                    String entry =
                            java.time.LocalDateTime.now().withNano(0)
                                    + " | " + result.score[0]
                                    + ":" + result.score[1]
                                    + " | " + (solo ? "CPU" : "Local");

                    store.history.add(entry);

                    // GUARDAR GOLES POR JUGADOR
                    for (int s = 0; s < 2; s++) {

                        for (var player : result.teams[s]) {

                            String key = "goals" + s + "_" + player.number;

                            store.settings.setProperty(
                                    key,
                                    "" + (
                                            Integer.parseInt(
                                                    store.settings.getProperty(key, "0")
                                            ) + player.goals
                                    )
                            );
                        }
                    }

                    // ACTUALIZAR TORNEO
                    if (tournament) {

                        int[][] fixtures = {
                                {0, 1},
                                {0, 2},
                                {1, 2}
                        };

                        if (round < 3) {

                            int a = fixtures[round][0];
                            int b = fixtures[round][1];

                            points[a] += result.score[0] > result.score[1]
                                    ? 3
                                    : result.score[0] == result.score[1] ? 1 : 0;

                            points[b] += result.score[1] > result.score[0]
                                    ? 3
                                    : result.score[0] == result.score[1] ? 1 : 0;

                            round++;

                            store.settings.setProperty(
                                    "round",
                                    "" + round
                            );

                            for (int i = 0; i < 3; i++) {
                                store.settings.setProperty(
                                        "points" + i,
                                        "" + points[i]
                                );
                            }
                        }
                    }

                    store.save();

                    JOptionPane.showMessageDialog(
                            frame,
                            "RESULTADO FINAL\n\n" +
                                    "AZULES  " + result.score[0] +
                                    "  -  " + result.score[1] + "  ROJOS",
                            "Final del partido",
                            JOptionPane.INFORMATION_MESSAGE
                    );

                    if (tournament) {
                        tournament();
                    } else {
                        menu();
                    }
                },
                this::menu
        ));
    }

    // PANTALLA DE TEXTO
    void text(String title, String value) {

        JPanel p = base(title);

        JTextArea area = new JTextArea(value);
        area.setEditable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);

        area.setFont(new Font("SansSerif", Font.PLAIN, 16));
        area.setForeground(WHITE);
        area.setBackground(PANEL);
        area.setBorder(
                BorderFactory.createEmptyBorder(20, 20, 20, 20)
        );

        JScrollPane scroll = new JScrollPane(area);
        scroll.setBorder(
                BorderFactory.createLineBorder(
                        new Color(55, 78, 105)
                )
        );

        p.add(scroll, BorderLayout.CENTER);

        JButton back = new JButton("VOLVER AL MENÚ");
        back.setFont(new Font("SansSerif", Font.BOLD, 14));
        back.addActionListener(e -> menu());

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.CENTER));
        bottom.setOpaque(false);
        bottom.add(back);

        p.add(bottom, BorderLayout.SOUTH);

        show(p);
    }

    // ESTADÍSTICAS
    void stats() {

        int w = 0;
        int d = 0;
        int l = 0;
        int g = 0;

        for (String row : store.history) {

            try {

                String[] parts = row.split(" \\| ");

                if (parts.length < 2) continue;

                String[] score = parts[1].split(":");

                if (score.length < 2) continue;

                int x = Integer.parseInt(score[0]);
                int y = Integer.parseInt(score[1]);

                g += x;

                if (x > y) {
                    w++;
                } else if (x == y) {
                    d++;
                } else {
                    l++;
                }

            } catch (Exception ignored) {
                // Ignorar registros antiguos con formato incorrecto.
            }
        }

        StringBuilder b = new StringBuilder();

        b.append("RESUMEN GENERAL\n\n");

        b.append("Partidos jugados: ").append(store.history.size());
        b.append("\nVictorias: ").append(w);
        b.append("\nEmpates: ").append(d);
        b.append("\nDerrotas: ").append(l);
        b.append("\nGoles de los Azules: ").append(g);

        b.append("\n\nGOLEADORES POR EQUIPO\n\n");

        for (int s = 0; s < 2; s++) {

            b.append(s == 0 ? "AZULES\n" : "ROJOS\n");

            for (int i = 1; i <= 5; i++) {

                b.append("Jugador #")
                        .append(i)
                        .append(": ")
                        .append(
                                store.settings.getProperty(
                                        "goals" + s + "_" + i,
                                        "0"
                                )
                        )
                        .append(" goles\n");
            }

            b.append("\n");
        }

        text("Estadísticas", b.toString());
    }

    // TORNEO
    void tournament() {

        JPanel p = base("Torneo de tres equipos");

        JPanel center = new JPanel(new BorderLayout(15, 15));
        center.setOpaque(false);

        JLabel heading = label(
                "LIGA FOOTBALL CHAMPIONS",
                24,
                WHITE
        );

        heading.setHorizontalAlignment(SwingConstants.CENTER);

        center.add(heading, BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(0, 1, 12, 12));
        grid.setOpaque(false);

        Integer[] order = {0, 1, 2};

        Arrays.sort(
                order,
                (a, b) -> Integer.compare(points[b], points[a])
        );

        JPanel ranking = new JPanel(new GridLayout(0, 1, 8, 8));
        ranking.setBackground(PANEL);
        ranking.setBorder(
                BorderFactory.createEmptyBorder(15, 20, 15, 20)
        );

        ranking.add(label("CLASIFICACIÓN", 18, GREEN));

        for (int position = 0; position < 3; position++) {

            int i = order[position];

            JLabel team = label(
                    (position + 1) + ".  " +
                            names[i] + "  —  " + points[i] + " puntos",
                    17,
                    WHITE
            );

            ranking.add(team);
        }

        grid.add(ranking);

        if (round < 3) {

            String[] fixtures = {
                    "Azules - Rojos",
                    "Azules - Verdes",
                    "Rojos - Verdes"
            };

            JLabel next = label(
                    "SIGUIENTE ENCUENTRO: " + fixtures[round],
                    17,
                    WHITE
            );

            next.setHorizontalAlignment(SwingConstants.CENTER);
            grid.add(next);

            button(
                    grid,
                    "⚽  JUGAR ENCUENTRO",
                    () -> play(true, true)
            );

        } else {

            grid.add(label(
                    points[order[0]] == points[order[1]]
                            ? "CAMPEONATO COMPARTIDO"
                            : "CAMPEÓN: " + names[order[0]],
                    21,
                    GREEN
            ));

            button(grid, "🏆  NUEVO TORNEO", () -> {

                round = 0;
                Arrays.fill(points, 0);

                store.settings.setProperty("round", "0");

                for (int i = 0; i < 3; i++) {
                    store.settings.setProperty("points" + i, "0");
                }

                store.save();
                tournament();
            });
        }

        button(grid, "VOLVER AL MENÚ", this::menu);

        center.add(grid, BorderLayout.CENTER);

        p.add(center, BorderLayout.CENTER);

        show(p);
    }

    // CONFIGURACIÓN
    void settings() {

        JPanel p = base("Configuración");

        JPanel grid = new JPanel(new GridLayout(0, 1, 12, 10));
        grid.setBackground(PANEL);

        grid.setBorder(
                BorderFactory.createEmptyBorder(25, 60, 25, 60)
        );

        JComboBox<String> duration = new JComboBox<>(
                new String[]{"60", "120", "180", "300"}
        );

        duration.setSelectedItem(
                store.settings.getProperty("seconds", "120")
        );

        JComboBox<String> difficulty = new JComboBox<>(
                new String[]{"Fácil", "Normal", "Difícil"}
        );

        int difficultyValue = Integer.parseInt(
                store.settings.getProperty("difficulty", "1")
        );

        difficulty.setSelectedIndex(
                Math.max(0, Math.min(2, difficultyValue))
        );

        JCheckBox sound = new JCheckBox(
                "Activar sonido de gol",
                Boolean.parseBoolean(
                        store.settings.getProperty("sound", "true")
                )
        );

        sound.setForeground(WHITE);
        sound.setBackground(PANEL);
        sound.setFont(new Font("SansSerif", Font.BOLD, 15));

        grid.add(label("DURACIÓN DEL PARTIDO", 15, WHITE));
        grid.add(duration);

        grid.add(label("DIFICULTAD DE LA CPU", 15, WHITE));
        grid.add(difficulty);

        grid.add(sound);

        grid.add(label(
                "Controles: WASD / Q / E / F y flechas / U / I / O",
                12,
                MUTED
        ));

        button(grid, "GUARDAR CONFIGURACIÓN", () -> {

            store.settings.setProperty(
                    "seconds",
                    (String) duration.getSelectedItem()
            );

            store.settings.setProperty(
                    "difficulty",
                    "" + difficulty.getSelectedIndex()
            );

            store.settings.setProperty(
                    "sound",
                    "" + sound.isSelected()
            );

            store.save();
            menu();
        });

        button(grid, "VOLVER", this::menu);

        JPanel wrapper = new JPanel(new GridBagLayout());
        wrapper.setOpaque(false);
        wrapper.add(grid);

        p.add(wrapper, BorderLayout.CENTER);

        show(p);
    }
}


package ec.edu.uce.football.ui;

import ec.edu.uce.football.game.Match;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.util.*;
import java.util.function.Consumer;

public class GamePanel extends JPanel {

    public final Match match;
    final Set<Integer> keys = new HashSet<>();
    final javax.swing.Timer timer;
    int lastScore;
    final boolean sound;

    private static final Color BLUE = new Color(35, 125, 255);
    private static final Color RED = new Color(245, 65, 75);
    private static final Color WHITE = Color.WHITE;

    private static final Color[] CROWD_COLORS = {
            new Color(235, 75, 75),
            new Color(245, 195, 65),
            new Color(70, 145, 255),
            new Color(240, 240, 240),
            new Color(60, 190, 125),
            new Color(180, 105, 220),
            new Color(245, 130, 55)
    };

    // Imagen del estadio almacenada en memoria.
    private BufferedImage stadiumBackground;

    public GamePanel(
            Match match,
            boolean sound,
            Consumer<Match> finish,
            Runnable back
    ) {
        this.match = match;
        this.sound = sound;

        setPreferredSize(new Dimension(1000, 650));
        setFocusable(true);
        setBackground(new Color(8, 13, 25));

        // Crear el estadio una sola vez.
        stadiumBackground = createStadiumBackground();

        addKeyListener(new KeyAdapter() {

            @Override
            public void keyPressed(KeyEvent e) {
                int k = e.getKeyCode();

                if (!keys.add(k)) return;

                switch (k) {
                    case KeyEvent.VK_Q -> match.change(0);
                    case KeyEvent.VK_E -> match.kick(0, true);
                    case KeyEvent.VK_F -> match.kick(0, false);

                    case KeyEvent.VK_U -> {
                        if (!match.solo) match.change(1);
                    }

                    case KeyEvent.VK_I -> {
                        if (!match.solo) match.kick(1, true);
                    }

                    case KeyEvent.VK_O -> {
                        if (!match.solo) match.kick(1, false);
                    }

                    case KeyEvent.VK_P -> match.paused = !match.paused;

                    case KeyEvent.VK_ESCAPE -> {
                        timerStop();
                        back.run();
                    }
                }
            }

            @Override
            public void keyReleased(KeyEvent e) {
                keys.remove(e.getKeyCode());
            }
        });

        addFocusListener(new FocusAdapter() {
            @Override
            public void focusLost(FocusEvent e) {
                keys.clear();
            }
        });

        timer = new javax.swing.Timer(16, e -> {

            match.tick(new double[]{
                    axis(68, 65),
                    axis(83, 87),
                    axis(39, 37),
                    axis(40, 38)
            });

            int total = match.score[0] + match.score[1];

            if (total != lastScore) {
                lastScore = total;

                if (sound) {
                    Toolkit.getDefaultToolkit().beep();
                }
            }

            repaint();

            if (match.remaining <= 0) {
                timerStop();
                finish.accept(match);
            }
        });

        timer.start();
    }

    // =====================================================
    // CREAR FONDO DEL ESTADIO
    // =====================================================

    private BufferedImage createStadiumBackground() {

        BufferedImage image = new BufferedImage(
                1000,
                650,
                BufferedImage.TYPE_INT_RGB
        );

        Graphics2D bg = image.createGraphics();

        bg.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
        );

        GradientPaint background = new GradientPaint(
                0, 0, new Color(5, 10, 22),
                0, 650, new Color(19, 31, 48)
        );

        bg.setPaint(background);
        bg.fillRect(0, 0, 1000, 650);

        drawStadium(bg);

        bg.dispose();

        return image;
    }

    void timerStop() {
        timer.stop();
    }

    int axis(int positive, int negative) {
        return (keys.contains(positive) ? 1 : 0)
                - (keys.contains(negative) ? 1 : 0);
    }

    // =====================================================
    // DIBUJO PRINCIPAL
    // =====================================================

    @Override
    protected void paintComponent(Graphics raw) {
        super.paintComponent(raw);

        Graphics2D g = (Graphics2D) raw.create();

        g.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
        );

        g.setRenderingHint(
                RenderingHints.KEY_TEXT_ANTIALIASING,
                RenderingHints.VALUE_TEXT_ANTIALIAS_ON
        );

        g.setRenderingHint(
                RenderingHints.KEY_RENDERING,
                RenderingHints.VALUE_RENDER_SPEED
        );

        g.scale(getWidth() / 1000.0, getHeight() / 650.0);

        // Fondo previamente dibujado.
        g.drawImage(stadiumBackground, 0, 0, null);

        // Marcador.
        drawScoreboard(g);

        // Cancha, jugadores y balón.
        Graphics2D fieldGraphics = (Graphics2D) g.create();

        fieldGraphics.translate(85, 112);
        fieldGraphics.scale(830.0 / 960.0, 467.0 / 540.0);
        fieldGraphics.translate(-20, -95);

        drawField(fieldGraphics);

        for (var team : match.teams) {
            for (var p : team) {
                drawPlayer(fieldGraphics, p);
            }
        }

        drawBall(fieldGraphics);

        fieldGraphics.dispose();

        // Controles.
        drawControls(g);

        // Pausa o celebración.
        if (match.paused || match.celebration > 0) {
            drawOverlay(g);
        }

        g.dispose();
    }

    // =====================================================
    // ESTADIO Y PUBLICO
    // =====================================================

    private void drawStadium(Graphics2D g) {

        // Sombra exterior.
        g.setColor(new Color(0, 0, 0, 150));
        g.fillRoundRect(10, 91, 980, 518, 28, 28);

        // Estructura principal.
        GradientPaint stadiumPaint = new GradientPaint(
                0, 90, new Color(38, 49, 69),
                0, 610, new Color(12, 20, 35)
        );

        g.setPaint(stadiumPaint);
        g.fillRoundRect(12, 88, 976, 520, 25, 25);

        // Graderíos superiores e inferiores.
        drawStandHorizontal(g, 23, 94, 954, 44, false);
        drawStandHorizontal(g, 23, 570, 954, 30, true);

        // Graderíos laterales.
        drawStandVertical(g, 20, 137, 64, 433);
        drawStandVertical(g, 916, 137, 64, 433);

        // Separadores.
        g.setColor(new Color(130, 150, 180, 100));
        g.setStroke(new BasicStroke(2));

        g.drawLine(20, 139, 980, 139);
        g.drawLine(20, 568, 980, 568);

        // Pasillos.
        g.setColor(new Color(28, 37, 52));
        g.fillRoundRect(22, 143, 55, 420, 8, 8);
        g.fillRoundRect(923, 143, 55, 420, 8, 8);

        // Barandales.
        g.setColor(new Color(170, 185, 205, 130));
        g.setStroke(new BasicStroke(2));

        g.drawLine(22, 145, 77, 145);
        g.drawLine(923, 145, 978, 145);
        g.drawLine(22, 562, 77, 562);
        g.drawLine(923, 562, 978, 562);

        // Reflectores.
        drawFloodlight(g, 32, 103);
        drawFloodlight(g, 968, 103);
        drawFloodlight(g, 32, 594);
        drawFloodlight(g, 968, 594);

        // Borde exterior.
        g.setColor(new Color(115, 145, 180, 130));
        g.setStroke(new BasicStroke(2));
        g.drawRoundRect(12, 88, 976, 520, 25, 25);
    }

    private void drawStandHorizontal(
            Graphics2D g,
            int x,
            int y,
            int width,
            int height,
            boolean bottom
    ) {

        GradientPaint paint = new GradientPaint(
                x, y, new Color(48, 58, 79),
                x, y + height, new Color(18, 27, 43)
        );

        g.setPaint(paint);
        g.fillRoundRect(x, y, width, height, 12, 12);

        // Espectadores.
        for (int row = 0; row < 3; row++) {

            int centerY = bottom
                    ? y + 7 + row * 9
                    : y + 7 + row * 10;

            for (int col = 0; col < 95; col++) {

                int centerX = x + 8 + col * 10;

                int colorIndex = Math.floorMod(
                        col * 7 + row * 13,
                        CROWD_COLORS.length
                );

                g.setColor(new Color(0, 0, 0, 100));
                g.fillOval(centerX - 2, centerY + 2, 6, 6);

                g.setColor(CROWD_COLORS[colorIndex]);
                g.fillOval(centerX - 2, centerY - 2, 6, 6);

                g.setColor(new Color(255, 255, 255, 90));
                g.fillOval(centerX - 1, centerY - 1, 2, 2);
            }
        }

        // Filas.
        g.setColor(new Color(190, 205, 225, 45));

        for (int i = 0; i < 3; i++) {
            int lineY = bottom
                    ? y + 15 + i * 8
                    : y + 17 + i * 9;

            g.drawLine(x + 4, lineY, x + width - 4, lineY);
        }
    }

    private void drawStandVertical(
            Graphics2D g,
            int x,
            int y,
            int width,
            int height
    ) {

        GradientPaint paint = new GradientPaint(
                x, y, new Color(48, 58, 79),
                x + width, y, new Color(18, 27, 43)
        );

        g.setPaint(paint);
        g.fillRoundRect(x, y, width, height, 12, 12);

        for (int row = 0; row < 4; row++) {

            int centerX = x + 10 + row * 13;

            for (int col = 0; col < 42; col++) {

                int centerY = y + 7 + col * 10;

                int colorIndex = Math.floorMod(
                        col * 5 + row * 11,
                        CROWD_COLORS.length
                );

                g.setColor(new Color(0, 0, 0, 100));
                g.fillOval(centerX - 2, centerY + 2, 6, 6);

                g.setColor(CROWD_COLORS[colorIndex]);
                g.fillOval(centerX - 2, centerY - 2, 6, 6);

                g.setColor(new Color(255, 255, 255, 80));
                g.fillOval(centerX - 1, centerY - 1, 2, 2);
            }
        }

        g.setColor(new Color(190, 205, 225, 45));

        for (int i = 0; i < 4; i++) {
            int lineX = x + 16 + i * 13;
            g.drawLine(lineX, y + 4, lineX, y + height - 4);
        }
    }

    private void drawFloodlight(Graphics2D g, int x, int y) {

        g.setColor(new Color(255, 245, 190, 20));
        g.fillOval(x - 19, y - 19, 38, 38);

        g.setColor(new Color(255, 245, 205, 75));
        g.fillOval(x - 12, y - 12, 24, 24);

        g.setColor(new Color(220, 230, 245));
        g.fillOval(x - 6, y - 6, 12, 12);

        g.setColor(Color.WHITE);
        g.fillOval(x - 3, y - 3, 6, 6);
    }

    // =====================================================
    // MARCADOR
    // =====================================================

    private void drawScoreboard(Graphics2D g) {

        g.setColor(new Color(0, 0, 0, 120));
        g.fillRoundRect(220, 12, 560, 54, 18, 18);

        GradientPaint panelPaint = new GradientPaint(
                220, 7, new Color(37, 53, 77),
                220, 62, new Color(15, 26, 43)
        );

        g.setPaint(panelPaint);
        g.fillRoundRect(220, 7, 560, 53, 18, 18);

        g.setColor(new Color(125, 155, 190, 120));
        g.setStroke(new BasicStroke(1.5f));
        g.drawRoundRect(220, 7, 560, 53, 18, 18);

        // Equipo azul.
        g.setColor(BLUE);
        g.fillRoundRect(238, 17, 125, 32, 10, 10);

        g.setColor(WHITE);
        g.setFont(new Font("SansSerif", Font.BOLD, 15));
        g.drawString("AZULES", 268, 38);

        // Resultado.
        g.setColor(WHITE);
        g.setFont(new Font("SansSerif", Font.BOLD, 27));

        String score = match.score[0] + "  -  " + match.score[1];
        g.drawString(score, 390, 42);

        // Equipo rojo.
        g.setColor(RED);
        g.fillRoundRect(637, 17, 125, 32, 10, 10);

        g.setColor(WHITE);
        g.setFont(new Font("SansSerif", Font.BOLD, 15));
        g.drawString("ROJOS", 676, 38);

        // Cronómetro.
        int minutes = Math.max(0, (int) match.remaining) / 60;
        int seconds = Math.max(0, (int) match.remaining) % 60;

        String time = String.format("%02d:%02d", minutes, seconds);

        g.setColor(new Color(215, 225, 240));
        g.setFont(new Font("SansSerif", Font.BOLD, 14));

        FontMetrics fm = g.getFontMetrics();
        int timeWidth = fm.stringWidth(time);

        g.drawString(time, 500 - timeWidth / 2, 82);
    }

    // =====================================================
    // CANCHA
    // =====================================================

    private void drawField(Graphics2D g) {

        g.translate(20, 95);

        // Sombra.
        g.setColor(new Color(0, 0, 0, 120));
        g.fillRoundRect(-5, 7, 970, 550, 18, 18);

        // Base del césped.
        GradientPaint grass = new GradientPaint(
                0, 0, new Color(36, 143, 76),
                0, 540, new Color(17, 91, 49)
        );

        g.setPaint(grass);
        g.fillRoundRect(0, 0, 960, 540, 12, 12);

        // Franjas.
        int stripeWidth = 80;

        for (int i = 0; i < 12; i++) {

            if (i % 2 == 0) {
                g.setColor(new Color(43, 150, 82));
            } else {
                g.setColor(new Color(28, 119, 65));
            }

            g.fillRect(i * stripeWidth, 0, stripeWidth, 540);
        }

        // Textura ligera.
        g.setColor(new Color(255, 255, 255, 13));

        for (int y = 12; y < 540; y += 18) {
            g.drawLine(5, y, 955, y);
        }

        // Borde.
        g.setColor(new Color(240, 255, 240));
        g.setStroke(new BasicStroke(3));
        g.drawRoundRect(2, 2, 956, 536, 8, 8);

        // Línea central.
        g.setStroke(new BasicStroke(2));
        g.drawLine(480, 3, 480, 537);

        // Círculo central.
        g.drawOval(415, 205, 130, 130);
        g.fillOval(476, 266, 8, 8);

        // Áreas grandes.
        g.drawRect(0, 140, 125, 260);
        g.drawRect(835, 140, 125, 260);

        // Áreas pequeñas.
        g.drawRect(0, 210, 22, 120);
        g.drawRect(938, 210, 22, 120);

        // Puntos de penal.
        g.fillOval(85, 266, 7, 7);
        g.fillOval(868, 266, 7, 7);

        // Arcos.
        g.drawArc(55, 205, 130, 130, -65, 130);
        g.drawArc(775, 205, 130, 130, 115, 130);

        // Porterías.
        g.setColor(new Color(225, 240, 245));
        g.setStroke(new BasicStroke(4));

        g.drawRect(-12, 210, 12, 120);
        g.drawRect(960, 210, 12, 120);

        // Redes.
        g.setStroke(new BasicStroke(1));
        g.setColor(new Color(255, 255, 255, 125));

        for (int y = 220; y < 330; y += 12) {
            g.drawLine(-12, y, 0, y);
            g.drawLine(960, y, 972, y);
        }

        for (int x = -10; x <= 0; x += 5) {
            g.drawLine(x, 210, x, 330);
        }

        for (int x = 960; x <= 970; x += 5) {
            g.drawLine(x, 210, x, 330);
        }

        g.setColor(new Color(255, 255, 255, 45));
        g.setStroke(new BasicStroke(1));
        g.drawRoundRect(5, 5, 950, 530, 7, 7);

        g.translate(-20, -95);
    }

    // =====================================================
    // MINI FUTBOLISTAS
    // =====================================================

    private void drawPlayer(Graphics2D g, Match.Player p) {

        int x = (int) p.x;
        int y = (int) p.y;

        boolean selected = false;

        if (p.side >= 0 && p.side < match.selected.length) {

            int index = match.selected[p.side];

            if (index >= 0 && index < match.teams[p.side].length) {
                selected = match.teams[p.side][index] == p;
            }
        }

        Color teamColor = p.side == 0 ? BLUE : RED;
        Color skin = new Color(225, 177, 137);
        Color shorts = new Color(25, 32, 43);

        // Sombra.
        g.setColor(new Color(0, 0, 0, 100));
        g.fillOval(x - 13, y - 5, 27, 21);

        // Selección.
        if (selected && !(match.solo && p.side == 1)) {
            g.setColor(new Color(255, 225, 65, 190));
            g.setStroke(new BasicStroke(2.5f));
            g.drawOval(x - 17, y - 18, 34, 38);
        }

        Graphics2D player = (Graphics2D) g.create();

        player.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
        );

        // Piernas.
        player.setColor(skin);
        player.setStroke(new BasicStroke(
                4f,
                BasicStroke.CAP_ROUND,
                BasicStroke.JOIN_ROUND
        ));

        player.drawLine(x - 4, y + 7, x - 6, y + 13);
        player.drawLine(x + 4, y + 7, x + 6, y + 13);

        // Medias.
        player.setColor(WHITE);
        player.setStroke(new BasicStroke(3.5f));

        player.drawLine(x - 6, y + 10, x - 7, y + 14);
        player.drawLine(x + 6, y + 10, x + 7, y + 14);

        // Zapatos.
        player.setColor(new Color(20, 25, 32));
        player.setStroke(new BasicStroke(4f));

        player.drawLine(x - 7, y + 14, x - 10, y + 14);
        player.drawLine(x + 7, y + 14, x + 10, y + 14);

        // Brazos.
        player.setColor(skin);
        player.setStroke(new BasicStroke(5f));

        player.drawLine(x - 7, y - 5, x - 12, y + 2);
        player.drawLine(x + 7, y - 5, x + 12, y + 2);

        // Mangas.
        player.setColor(teamColor.darker());
        player.setStroke(new BasicStroke(5f));

        player.drawLine(x - 7, y - 5, x - 10, y - 1);
        player.drawLine(x + 7, y - 5, x + 10, y - 1);

        // Uniforme.
        player.setColor(teamColor.darker());
        player.fillRoundRect(x - 8, y - 8, 16, 18, 6, 6);

        player.setColor(teamColor);
        player.fillRoundRect(x - 7, y - 9, 14, 15, 5, 5);

        // Número de camiseta.
        player.setColor(WHITE);
        player.setFont(new Font("SansSerif", Font.BOLD, 8));

        String number = String.valueOf(p.number);
        FontMetrics fm = player.getFontMetrics();

        player.drawString(
                number,
                x - fm.stringWidth(number) / 2,
                y + 2
        );

        // Shorts.
        player.setColor(shorts);
        player.fillRoundRect(x - 7, y + 5, 14, 7, 3, 3);

        // Cabeza.
        player.setColor(skin);
        player.fillOval(x - 5, y - 17, 10, 10);

        // Cabello.
        player.setColor(new Color(48, 32, 24));
        player.fillArc(x - 5, y - 18, 10, 8, 0, 180);

        // Brillo.
        player.setColor(new Color(255, 255, 255, 65));
        player.fillOval(x - 4, y - 15, 3, 3);

        player.dispose();

        // Indicador del jugador seleccionado.
        if (selected && !(match.solo && p.side == 1)) {
            g.setColor(new Color(255, 240, 130));
            g.fillOval(x - 3, y - 23, 6, 6);
        }
    }

    // =====================================================
    // BALON
    // =====================================================

    private void drawBall(Graphics2D g) {

        int x = (int) match.ball.x;
        int y = (int) match.ball.y;

        // Sombra.
        g.setColor(new Color(0, 0, 0, 110));
        g.fillOval(x - 7, y - 3, 17, 12);

        // Balón.
        g.setColor(Color.WHITE);
        g.fillOval(x - 7, y - 9, 14, 14);

        // Detalles.
        g.setColor(new Color(25, 30, 38));
        g.fillOval(x - 3, y - 5, 6, 6);
        g.fillOval(x - 5, y - 1, 3, 3);
        g.fillOval(x + 2, y - 1, 3, 3);

        // Borde.
        g.setColor(new Color(190, 200, 210));
        g.setStroke(new BasicStroke(1));
        g.drawOval(x - 7, y - 9, 14, 14);
    }

    // =====================================================
    // CONTROLES
    // =====================================================

    private void drawControls(Graphics2D g) {

        g.setColor(new Color(10, 20, 34, 235));
        g.fillRoundRect(20, 607, 960, 34, 10, 10);

        g.setColor(new Color(105, 140, 175, 130));
        g.setStroke(new BasicStroke(1));
        g.drawRoundRect(20, 607, 960, 34, 10, 10);

        g.setColor(new Color(205, 220, 235));
        g.setFont(new Font("SansSerif", Font.BOLD, 12));

        g.drawString(
                "WASD: MOVER   |   Q: CAMBIAR   |   E: PASE   |   F: DISPARO",
                35, 629
        );

        g.drawString(
                "P: PAUSA   |   ESC: SALIR",
                720, 629
        );
    }

    // =====================================================
    // PAUSA Y CELEBRACION
    // =====================================================

    private void drawOverlay(Graphics2D g) {

        // Oscurecer pantalla.
        g.setColor(new Color(0, 0, 0, 165));
        g.fillRect(0, 0, 1000, 650);

        // Panel central.
        GradientPaint panelPaint = new GradientPaint(
                280, 220, new Color(37, 57, 85),
                280, 370, new Color(13, 25, 44)
        );

        g.setPaint(panelPaint);
        g.fillRoundRect(280, 220, 440, 150, 24, 24);

        // Borde.
        g.setColor(new Color(90, 145, 205));
        g.setStroke(new BasicStroke(2));
        g.drawRoundRect(280, 220, 440, 150, 24, 24);

        // Título.
        String title = match.paused
                ? "PARTIDO PAUSADO"
                : "¡GOOOOL!";

        g.setColor(WHITE);
        g.setFont(new Font("SansSerif", Font.BOLD, 34));

        FontMetrics fm = g.getFontMetrics();
        int width = fm.stringWidth(title);

        g.drawString(title, 500 - width / 2, 280);

        // Mensaje.
        g.setColor(new Color(200, 220, 240));
        g.setFont(new Font("SansSerif", Font.PLAIN, 16));

        String message = match.paused
                ? "Presiona P para continuar"
                : "¡Gran jugada!";

        fm = g.getFontMetrics();
        width = fm.stringWidth(message);

        g.drawString(message, 500 - width / 2, 325);
    }
}

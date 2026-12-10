
package ec.edu.uce.football.game;

import java.util.*;

/**
 * Modelo del encuentro: posiciones, posesion, fisica y marcador.
 * Version mejorada para Football Champions.
 */
public class Match {

    public static final int WIDTH = 960, HEIGHT = 540;

    private static final double PLAYER_RADIUS = 13;
    private static final double BALL_RADIUS = 7;
    private static final double BALL_FRICTION = 0.986;
    private static final double MAX_BALL_SPEED = 16;

    /**
     * Jugador con posicion, direccion y dorsal.
     */
    public static class Player {
        public double x, y, dx = 1, dy;
        public final int side, number;
        public int goals;

        public Player(int side, int number, double x, double y) {
            this.side = side;
            this.number = number;
            this.x = x;
            this.y = y;
            dx = side == 0 ? 1 : -1;
        }

        /**
         * Movimiento direccional para los controles del teclado.
         */
        public void move(double a, double b, double speed) {
            double distance = Math.hypot(a, b);

            if (distance > 0.001) {
                dx = a / distance;
                dy = b / distance;

                x = clamp(x + dx * speed, 18, WIDTH - 18);
                y = clamp(y + dy * speed, 18, HEIGHT - 18);
            }
        }

        /**
         * Movimiento hacia un punto sin sobrepasarlo.
         */
        public void moveToward(double targetX, double targetY, double speed) {
            double a = targetX - x;
            double b = targetY - y;
            double distance = Math.hypot(a, b);

            if (distance > 0.5) {
                double step = Math.min(speed, distance);

                dx = a / distance;
                dy = b / distance;

                x = clamp(x + dx * step, 18, WIDTH - 18);
                y = clamp(y + dy * step, 18, HEIGHT - 18);
            }
        }
    }

    /**
     * Balon con velocidad, friccion y limites de velocidad.
     */
    public static class Ball {
        public double x = 480, y = 270, vx, vy;

        public void move() {
            x += vx;
            y += vy;

            vx *= BALL_FRICTION;
            vy *= BALL_FRICTION;

            double speed = Math.hypot(vx, vy);

            if (speed > MAX_BALL_SPEED) {
                vx = vx / speed * MAX_BALL_SPEED;
                vy = vy / speed * MAX_BALL_SPEED;
            }

            if (Math.abs(vx) < 0.025) vx = 0;
            if (Math.abs(vy) < 0.025) vy = 0;
        }
    }

    public final Player[][] teams = new Player[2][5];
    public final Ball ball = new Ball();

    public final int[] score = new int[2];
    public final int[] selected = {1, 1};

    public Player owner, lastTouch;

    public int cooldown, celebration;
    public boolean paused;

    public double remaining;

    public final boolean solo;
    public final int difficulty;

    public Match(boolean solo, int seconds, int difficulty) {
        this.solo = solo;
        this.remaining = seconds;
        this.difficulty = Math.max(0, Math.min(2, difficulty));

        for (int side = 0; side < 2; side++) {
            for (int i = 0; i < 5; i++) {
                teams[side][i] = new Player(side, i + 1, 0, 0);
            }
        }

        reset();
    }

    /**
     * Reubica a los jugadores y el balon despues de un gol.
     */
    public void reset() {
        int[] xs = {40, 240, 240, 390, 390};
        int[] ys = {270, 130, 410, 190, 350};

        for (int side = 0; side < 2; side++) {
            for (int i = 0; i < 5; i++) {
                Player p = teams[side][i];

                p.x = side == 0 ? xs[i] : WIDTH - xs[i];
                p.y = ys[i];

                p.dx = side == 0 ? 1 : -1;
                p.dy = 0;
            }
        }

        ball.x = WIDTH / 2.0;
        ball.y = HEIGHT / 2.0;
        ball.vx = 0;
        ball.vy = 0;

        owner = null;
        lastTouch = null;
        cooldown = 25;
    }

    /**
     * Busca al jugador mas cercano al balon.
     */
    public Player nearest(int side) {
        return ec.edu.uce.football.algorithms.Algorithms.nearest(
                teams[side], ball.x, ball.y
        );
    }

    /**
     * Cambia el jugador seleccionado.
     */
    public void change(int side) {
        if (side < 0 || side > 1) return;

        selected[side] = (selected[side] + 1) % 5;
    }

    /**
     * Ejecuta un pase o disparo del jugador seleccionado.
     */
    public void kick(int side, boolean pass) {
        if (side < 0 || side > 1) return;

        Player p = teams[side][selected[side]];

        if (owner != p || cooldown > 0) return;

        release(p, pass);
    }

    /**
     * Libera el balon mediante pase o disparo.
     */
    private void release(Player p, boolean pass) {
        double targetX;
        double targetY = HEIGHT / 2.0;

        if (pass) {
            Player best = null;
            double bestScore = Double.MAX_VALUE;

            for (Player teammate : teams[p.side]) {
                if (teammate == p) continue;

                double distance = Math.hypot(
                        teammate.x - p.x,
                        teammate.y - p.y
                );

                // Se favorecen los pases hacia adelante.
                double forward = (teammate.x - p.x)
                        * (p.side == 0 ? 1 : -1);

                double value = distance - forward * 0.30;

                if (value < bestScore) {
                    bestScore = value;
                    best = teammate;
                }
            }

            if (best == null) return;

            targetX = best.x + best.dx * 12;
            targetY = best.y + best.dy * 12;

        } else {
            targetX = p.side == 0 ? WIDTH + 40 : -40;

            // Se apunta hacia una zona de la porteria.
            targetY = HEIGHT / 2.0
                    + (Math.random() - 0.5) * 70;
        }

        double a = targetX - p.x;
        double b = targetY - p.y;
        double distance = Math.max(1, Math.hypot(a, b));

        ball.x = p.x + p.dx * 17;
        ball.y = p.y + p.dy * 17;

        double power = pass ? 8.5 : 13.5;

        ball.vx = a / distance * power;
        ball.vy = b / distance * power;

        owner = null;
        lastTouch = p;
        cooldown = pass ? 13 : 19;
    }

    /**
     * Actualiza la simulacion del partido cada 16 ms.
     */
    public void tick(double[] directions) {
        if (paused || remaining <= 0) return;

        if (celebration > 0) {
            celebration--;
            return;
        }

        remaining = Math.max(0, remaining - 0.016);

        if (cooldown > 0) cooldown--;

        updatePlayers(directions);
        resolveCollisions();
        updateBall();
        checkGoal();
        checkBoundaries();
    }

    /**
     * Actualiza el movimiento de los dos equipos.
     */
    private void updatePlayers(double[] directions) {
        for (int side = 0; side < 2; side++) {
            Player chase = nearest(side);

            for (int i = 0; i < 5; i++) {
                Player p = teams[side][i];

                // Jugador controlado por el usuario.
                if (!(solo && side == 1) && i == selected[side]) {
                    p.move(
                            directions[side * 2],
                            directions[side * 2 + 1],
                            3.8
                    );
                    continue;
                }

                // Portero: se mantiene cerca de su porteria.
                if (i == 0) {
                    double goalX = side == 0 ? 38 : WIDTH - 38;
                    double goalY = clamp(ball.y, 205, 335);

                    p.moveToward(goalX, goalY, 2.7);
                    continue;
                }

                // Jugador que tiene el balon.
                if (p == owner) {
                    double attackDirection = side == 0 ? 1 : -1;

                    p.move(
                            attackDirection,
                            (HEIGHT / 2.0 - p.y) * 0.008,
                            2.6
                    );

                    continue;
                }

                // Jugador que persigue el balon.
                if (p == chase) {
                    double speed = 2.5;

                    if (solo && side == 1) {
                        speed += difficulty * 0.55;
                    }

                    p.moveToward(ball.x, ball.y, speed);
                    continue;
                }

                // Resto del equipo: conserva su formacion.
                double direction = side == 0 ? 1 : -1;

                double formationX = side == 0
                        ? (i < 3 ? 240 : 390)
                        : WIDTH - (i < 3 ? 240 : 390);

                double targetX = formationX
                        + (ball.x - WIDTH / 2.0) * 0.20;

                double targetY = i % 2 == 0 ? 390 : 150;

                p.moveToward(targetX, targetY, 1.8);
            }
        }

        // Inteligencia artificial cuando la CPU tiene el balon.
        if (solo && owner != null && owner.side == 1
                && cooldown == 0) {

            if (owner.x < 300) {
                release(owner, false);
            } else if (Math.random() < 0.008 + difficulty * 0.006) {
                release(owner, true);
            }
        }
    }

    /**
     * Evita que los jugadores se superpongan.
     * Cada pareja se revisa una sola vez.
     */
    private void resolveCollisions() {
        Player[] all = new Player[10];
        int index = 0;

        for (Player[] team : teams) {
            for (Player p : team) {
                all[index++] = p;
            }
        }

        for (int i = 0; i < all.length; i++) {
            for (int j = i + 1; j < all.length; j++) {
                Player a = all[i];
                Player b = all[j];

                double dx = b.x - a.x;
                double dy = b.y - a.y;
                double distance = Math.hypot(dx, dy);

                double minimum = PLAYER_RADIUS * 2;

                if (distance > 0.001 && distance < minimum) {
                    double overlap = (minimum - distance) / 2.0;

                    double nx = dx / distance;
                    double ny = dy / distance;

                    a.x = clamp(a.x - nx * overlap, 18, WIDTH - 18);
                    a.y = clamp(a.y - ny * overlap, 18, HEIGHT - 18);

                    b.x = clamp(b.x + nx * overlap, 18, WIDTH - 18);
                    b.y = clamp(b.y + ny * overlap, 18, HEIGHT - 18);
                }
            }
        }
    }

    /**
     * Actualiza la posicion, posesion y recuperacion del balon.
     */
    private void updateBall() {
        if (owner != null) {
            ball.x = owner.x + owner.dx * 17;
            ball.y = owner.y + owner.dy * 17;


            // Un rival cercano puede recuperar la posesion.
            if (cooldown == 0) {
                search:
                for (Player[] team : teams) {
                    for (Player p : team) {
                        if (p.side != owner.side
                                && Math.hypot(
                                p.x - ball.x,
                                p.y - ball.y
                        ) < 19) {

                            owner = p;
                            lastTouch = p;
                            cooldown = 24;
                            break search;
                        }
                    }
                }
            }


        } else {
            ball.move();

            if (cooldown == 0) {
                Player closest = null;
                double closestDistance = 20;

                for (Player[] team : teams) {
                    for (Player p : team) {
                        double distance = Math.hypot(
                                p.x - ball.x,
                                p.y - ball.y
                        );

                        if (distance < closestDistance) {
                            closestDistance = distance;
                            closest = p;
                        }
                    }
                }

                if (closest != null) {
                    owner = closest;
                    lastTouch = closest;
                    ball.vx = 0;
                    ball.vy = 0;
                    cooldown = 20;
                }
            }
        }
    }

    /**
     * Comprueba si el balon entra en una porteria.
     */
    public boolean checkGoal() {
        if (ball.y > 210 && ball.y < 330
                && (ball.x <= 0 || ball.x >= WIDTH)) {

            int scoringSide = ball.x >= WIDTH ? 0 : 1;

            score[scoringSide]++;

            if (lastTouch != null
                    && lastTouch.side == scoringSide) {
                lastTouch.goals++;
            }

            reset();
            celebration = 95;

            return true;
        }

        return false;
    }

    /**
     * Controla los rebotes en los limites de la cancha.
     */
    private void checkBoundaries() {
        if (ball.y < BALL_RADIUS) {
            ball.y = BALL_RADIUS;
            ball.vy = Math.abs(ball.vy) * 0.82;
        }

        if (ball.y > HEIGHT - BALL_RADIUS) {
            ball.y = HEIGHT - BALL_RADIUS;
            ball.vy = -Math.abs(ball.vy) * 0.82;
        }

        // Si el balon no esta entrando en la porteria,
        // rebota contra los limites laterales.
        if (ball.y <= 210 || ball.y >= 330) {
            if (ball.x < BALL_RADIUS) {
                ball.x = BALL_RADIUS;
                ball.vx = Math.abs(ball.vx) * 0.82;
            }

            if (ball.x > WIDTH - BALL_RADIUS) {
                ball.x = WIDTH - BALL_RADIUS;
                ball.vx = -Math.abs(ball.vx) * 0.82;
            }
        }
    }

    private static double clamp(
            double value,
            double minimum,
            double maximum
    ) {
        return Math.max(minimum, Math.min(maximum, value));
    }
}

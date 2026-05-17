package com.neonshooter;

import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.util.List;
import javax.swing.*;

public class Game extends JPanel implements ActionListener, KeyListener, MouseListener, MouseMotionListener {
    private static final int W = 1000, H = 700;
    private final javax.swing.Timer timer;
    private final Random rand = new Random();

    private Player player;
    private final List<Bullet> bullets = new ArrayList<>();
    private final List<Enemy> enemies = new ArrayList<>();
    private final List<Particle> particles = new ArrayList<>();
    private final List<PowerUp> powerUps = new ArrayList<>();
    private final List<FloatingText> floatingTexts = new ArrayList<>();

    private int score = 0;
    private int wave = 1;
    private int enemiesLeft = 0;
    private int waveDelay = 0;
    private boolean gameOver = false;
    private boolean gameStarted = false;

    private final Set<Integer> keys = new HashSet<>();
    private int mouseX = W / 2, mouseY = H / 2;
    private boolean mouseDown = false;
    private int shootCooldown = 0;
    private int screenShake = 0;
    private int combo = 0;
    private long comboTimer = 0;

    private Color neonBlue = new Color(0, 200, 255);
    private Color neonPink = new Color(255, 50, 150);
    private Color neonGreen = new Color(50, 255, 100);
    private Color neonYellow = new Color(255, 255, 50);
    private Color neonPurple = new Color(180, 50, 255);

    public Game() {
        setPreferredSize(new Dimension(W, H));
        setBackground(new Color(5, 5, 15));
        setDoubleBuffered(true);
        setFocusable(true);

        player = new Player(W / 2, H - 80);

        timer = new javax.swing.Timer(16, this);
        timer.start();

        addKeyListener(this);
        addMouseListener(this);
        addMouseMotionListener(this);

        startWave();
    }

    private void startWave() {
        enemiesLeft = 5 + wave * 3;
        for (int i = 0; i < enemiesLeft; i++) {
            spawnEnemy();
        }
        waveDelay = 0;
    }

    private void spawnEnemy() {
        int type = rand.nextInt(Math.min(4, 1 + wave / 2));
        double x = 50 + rand.nextDouble() * (W - 100);
        double y = -30 - rand.nextDouble() * 200;
        enemies.add(new Enemy(x, y, type, wave));
    }

    private void spawnExplosion(double x, double y, Color color, int count) {
        for (int i = 0; i < count; i++) {
            double angle = rand.nextDouble() * Math.PI * 2;
            double speed = 1 + rand.nextDouble() * 5;
            particles.add(new Particle(x, y, Math.cos(angle) * speed, Math.sin(angle) * speed, color, 20 + rand.nextInt(30)));
        }
    }

    private void spawnFloatingText(double x, double y, String text, Color color) {
        floatingTexts.add(new FloatingText(x, y, text, color));
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (gameOver || !gameStarted) {
            repaint();
            return;
        }

        if (screenShake > 0) screenShake--;
        if (shootCooldown > 0) shootCooldown--;

        player.update(keys, W, H);

        if (mouseDown && shootCooldown <= 0) {
            double angle = Math.atan2(mouseY - player.y, mouseX - player.x);
            double speed = 12;
            bullets.add(new Bullet(player.x, player.y - 15, Math.cos(angle) * speed, Math.sin(angle) * speed, 4, neonBlue, true));
            shootCooldown = player.powerLevel >= 3 ? 4 : player.powerLevel >= 2 ? 6 : 8;

            if (player.powerLevel >= 2) {
                double spread = 0.15;
                bullets.add(new Bullet(player.x, player.y - 15, Math.cos(angle - spread) * speed, Math.sin(angle - spread) * speed, 3, neonBlue, true));
                bullets.add(new Bullet(player.x, player.y - 15, Math.cos(angle + spread) * speed, Math.sin(angle + spread) * speed, 3, neonBlue, true));
            }
        }

        Iterator<Bullet> bit = bullets.iterator();
        while (bit.hasNext()) {
            Bullet b = bit.next();
            b.update();
            if (b.x < -20 || b.x > W + 20 || b.y < -20 || b.y > H + 20) {
                bit.remove();
                continue;
            }

            if (b.playerBullet) {
                Iterator<Enemy> eit = enemies.iterator();
                while (eit.hasNext()) {
                    Enemy en = eit.next();
                    if (b.collidesWith(en)) {
                        en.hp--;
                        bit.remove();
                        spawnExplosion(b.x, b.y, neonBlue, 5);

                        if (en.hp <= 0) {
                            eit.remove();
                            combo++;
                            comboTimer = 120;
                            int points = en.points * (1 + combo / 5);
                            score += points;
                            spawnExplosion(en.x, en.y, en.color, 25);
                            screenShake = 5;

                            String txt = "+" + points;
                            if (combo > 3) txt += " x" + combo;
                            spawnFloatingText(en.x, en.y, txt, en.color);

                            if (rand.nextDouble() < 0.15) {
                                powerUps.add(new PowerUp(en.x, en.y));
                            }
                        }
                        break;
                    }
                }
            } else {
                if (b.collidesWith(player)) {
                    bit.remove();
                    player.hp--;
                    screenShake = 10;
                    spawnExplosion(player.x, player.y, neonPink, 15);
                    if (player.hp <= 0) {
                        gameOver = true;
                        spawnExplosion(player.x, player.y, neonPink, 50);
                    }
                }
            }
        }

        Iterator<Enemy> eit2 = enemies.iterator();
        while (eit2.hasNext()) {
            Enemy en = eit2.next();
            en.update(player, W, H);

            if (en.y > H + 50) {
                eit2.remove();
                continue;
            }

            if (en.collidesWith(player)) {
                player.hp -= 2;
                en.hp = 0;
                spawnExplosion(en.x, en.y, en.color, 20);
                eit2.remove();
                screenShake = 12;
                if (player.hp <= 0) {
                    gameOver = true;
                    spawnExplosion(player.x, player.y, neonPink, 50);
                }
            }

            if (en.shootTimer <= 0 && en.canShoot && en.y > 0 && en.y < H * 0.7) {
                en.shootTimer = en.shootCooldown;
                double angle = Math.atan2(player.y - en.y, player.x - en.x);
                double speed = 4 + wave * 0.3;
                bullets.add(new Bullet(en.x, en.y + 15, Math.cos(angle) * speed, Math.sin(angle) * speed, 5, neonPink, false));

                if (en.type == 3) {
                    for (int i = -1; i <= 1; i += 2) {
                        bullets.add(new Bullet(en.x, en.y + 15, Math.cos(angle + i * 0.3) * speed, Math.sin(angle + i * 0.3) * speed, 4, neonPink, false));
                    }
                }
            }
        }

        Iterator<Particle> pit = particles.iterator();
        while (pit.hasNext()) {
            Particle p = pit.next();
            p.update();
            if (p.life <= 0) pit.remove();
        }

        Iterator<PowerUp> puit = powerUps.iterator();
        while (puit.hasNext()) {
            PowerUp pu = puit.next();
            pu.update();
            if (pu.y > H + 20) {
                puit.remove();
                continue;
            }
            if (pu.collidesWith(player)) {
                puit.remove();
                player.powerLevel = Math.min(3, player.powerLevel + 1);
                player.hp = Math.min(5, player.hp + 1);
                spawnExplosion(pu.x, pu.y, neonGreen, 15);
                spawnFloatingText(pu.x, pu.y, "POWER UP!", neonGreen);
            }
        }

        Iterator<FloatingText> ftit = floatingTexts.iterator();
        while (ftit.hasNext()) {
            FloatingText ft = ftit.next();
            ft.update();
            if (ft.life <= 0) ftit.remove();
        }

        if (comboTimer > 0) comboTimer--;
        else combo = 0;

        if (enemies.isEmpty() && !gameOver) {
            waveDelay++;
            if (waveDelay > 90) {
                wave++;
                startWave();
            }
        }

        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int shakeX = screenShake > 0 ? (rand.nextInt(screenShake * 2) - screenShake) : 0;
        int shakeY = screenShake > 0 ? (rand.nextInt(screenShake * 2) - screenShake) : 0;
        g2.translate(shakeX, shakeY);

        g2.setColor(new Color(5, 5, 15));
        g2.fillRect(-10, -10, W + 20, H + 20);

        g2.setColor(new Color(20, 20, 40));
        for (int i = 0; i < W; i += 50) {
            g2.drawLine(i, 0, i, H);
        }
        for (int i = 0; i < H; i += 50) {
            g2.drawLine(0, i, W, i);
        }

        for (Particle p : particles) {
            float alpha = p.life / (float) p.maxLife;
            g2.setColor(new Color(p.color.getRed(), p.color.getGreen(), p.color.getBlue(), (int)(alpha * 255)));
            g2.fillOval((int)(p.x - p.size / 2), (int)(p.y - p.size / 2), (int)p.size, (int)p.size);
        }

        for (PowerUp pu : powerUps) {
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(neonGreen);
            g2.setStroke(new BasicStroke(2));
            g2.drawOval((int)(pu.x - 12), (int)(pu.y - 12), 24, 24);
            g2.setColor(new Color(50, 255, 100, 50));
            g2.fillOval((int)(pu.x - 12), (int)(pu.y - 12), 24, 24);
            g2.setColor(neonGreen);
            g2.setFont(new Font("Monospace", Font.BOLD, 16));
            g2.drawString("+", (int)(pu.x - 5), (int)(pu.y + 6));
        }

        for (Bullet b : bullets) {
            g2.setColor(b.color);
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.fillOval((int)(b.x - b.radius), (int)(b.y - b.radius), (int)(b.radius * 2), (int)(b.radius * 2));
            g2.setColor(new Color(b.color.getRed(), b.color.getGreen(), b.color.getBlue(), 60));
            g2.fillOval((int)(b.x - b.radius * 2), (int)(b.y - b.radius * 2), (int)(b.radius * 4), (int)(b.radius * 4));
        }

        for (Enemy en : enemies) {
            en.draw(g2);
        }

        if (!gameOver) player.draw(g2);

        for (FloatingText ft : floatingTexts) {
            float alpha = ft.life / (float) ft.maxLife;
            g2.setColor(new Color(ft.color.getRed(), ft.color.getGreen(), ft.color.getBlue(), (int)(alpha * 255)));
            g2.setFont(new Font("Monospace", Font.BOLD, 14));
            g2.drawString(ft.text, (int)ft.x, (int)ft.y);
        }

        g2.setColor(neonBlue);
        g2.setFont(new Font("Monospace", Font.BOLD, 18));
        g2.drawString("SCORE: " + score, 20, 30);
        g2.setColor(neonPurple);
        g2.drawString("WAVE " + wave, 20, 55);

        if (combo > 2) {
            g2.setColor(neonYellow);
            g2.drawString("COMBO x" + combo, 20, 80);
        }

        for (int i = 0; i < 5; i++) {
            if (i < player.hp) {
                g2.setColor(neonPink);
                g2.fillRect(W - 30 - i * 22, 20, 18, 8);
            } else {
                g2.setColor(new Color(50, 20, 30));
                g2.fillRect(W - 30 - i * 22, 20, 18, 8);
            }
        }

        g2.setColor(neonGreen);
        g2.setFont(new Font("Monospace", Font.PLAIN, 14));
        g2.drawString("PWR: " + "█".repeat(player.powerLevel) + "░".repeat(3 - player.powerLevel), W - 100, 45);

        if (waveDelay > 0 && enemies.isEmpty()) {
            g2.setColor(neonYellow);
            g2.setFont(new Font("Monospace", Font.BOLD, 24));
            String txt = "WAVE " + (wave + 1) + " INCOMING";
            int tw = g2.getFontMetrics().stringWidth(txt);
            g2.drawString(txt, W / 2 - tw / 2, H / 2);
        }

        if (!gameStarted) {
            g2.setColor(new Color(5, 5, 15, 200));
            g2.fillRect(0, 0, W, H);

            g2.setColor(neonBlue);
            g2.setFont(new Font("Monospace", Font.BOLD, 48));
            String title = "NEON SHOOTER";
            int tw = g2.getFontMetrics().stringWidth(title);
            g2.drawString(title, W / 2 - tw / 2, H / 2 - 60);

            g2.setColor(neonPink);
            g2.setFont(new Font("Monospace", Font.PLAIN, 20));
            String sub = "Click to Start";
            int sw = g2.getFontMetrics().stringWidth(sub);
            g2.drawString(sub, W / 2 - sw / 2, H / 2 + 10);

            g2.setColor(new Color(150, 150, 200));
            g2.setFont(new Font("Monospace", Font.PLAIN, 16));
            String controls = "WASD to move | Mouse to aim | Click to shoot";
            int cw = g2.getFontMetrics().stringWidth(controls);
            g2.drawString(controls, W / 2 - cw / 2, H / 2 + 60);
        }

        if (gameOver) {
            g2.setColor(new Color(5, 5, 15, 180));
            g2.fillRect(0, 0, W, H);

            g2.setColor(neonPink);
            g2.setFont(new Font("Monospace", Font.BOLD, 48));
            String go = "GAME OVER";
            int gow = g2.getFontMetrics().stringWidth(go);
            g2.drawString(go, W / 2 - gow / 2, H / 2 - 50);

            g2.setColor(neonBlue);
            g2.setFont(new Font("Monospace", Font.PLAIN, 24));
            String fs = "FINAL SCORE: " + score;
            int fsw = g2.getFontMetrics().stringWidth(fs);
            g2.drawString(fs, W / 2 - fsw / 2, H / 2 + 10);

            g2.setColor(neonYellow);
            g2.setFont(new Font("Monospace", Font.PLAIN, 18));
            String restart = "Click to Restart";
            int rw = g2.getFontMetrics().stringWidth(restart);
            g2.drawString(restart, W / 2 - rw / 2, H / 2 + 60);
        }
    }

    @Override
    public void keyPressed(KeyEvent e) { keys.add(e.getKeyCode()); }
    @Override
    public void keyReleased(KeyEvent e) { keys.remove(e.getKeyCode()); }
    @Override
    public void keyTyped(KeyEvent e) {}

    @Override
    public void mousePressed(MouseEvent e) {
        if (!gameStarted) { gameStarted = true; return; }
        if (gameOver) {
            score = 0; wave = 1; combo = 0;
            player = new Player(W / 2, H - 80);
            bullets.clear(); enemies.clear(); particles.clear(); powerUps.clear(); floatingTexts.clear();
            gameOver = false;
            startWave();
            return;
        }
        mouseDown = true;
    }

    @Override
    public void mouseReleased(MouseEvent e) { mouseDown = false; }
    @Override
    public void mouseClicked(MouseEvent e) {}
    @Override
    public void mouseEntered(MouseEvent e) {}
    @Override
    public void mouseExited(MouseEvent e) {}
    @Override
    public void mouseMoved(MouseEvent e) { mouseX = e.getX(); mouseY = e.getY(); }
    @Override
    public void mouseDragged(MouseEvent e) { mouseX = e.getX(); mouseY = e.getY(); }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("NEON SHOOTER");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setResizable(false);
            frame.add(new Game());
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}

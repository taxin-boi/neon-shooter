package com.neonshooter;

import java.awt.*;

public class Enemy {
    double x, y, vx, vy;
    int type, hp, maxHp, points, shootCooldown, shootTimer;
    boolean canShoot;
    Color color;
    double angle = 0;
    double time = 0;

    public Enemy(double x, double y, int type, int wave) {
        this.x = x;
        this.y = y;
        this.type = type;
        this.time = Math.random() * 100;

        switch (type) {
            case 0:
                hp = maxHp = 1;
                points = 10;
                vy = 1.5 + wave * 0.1;
                vx = (Math.random() - 0.5) * 2;
                color = new Color(255, 50, 100);
                canShoot = false;
                break;
            case 1:
                hp = maxHp = 2 + wave / 3;
                points = 25;
                vy = 1 + wave * 0.05;
                vx = Math.sin(time) * 2;
                color = new Color(255, 150, 50);
                canShoot = true;
                shootCooldown = 90 - Math.min(40, wave * 3);
                shootTimer = 30 + (int)(Math.random() * 60);
                break;
            case 2:
                hp = maxHp = 4 + wave / 2;
                points = 50;
                vy = 0.8;
                vx = 0;
                color = new Color(200, 50, 255);
                canShoot = true;
                shootCooldown = 60 - Math.min(25, wave * 2);
                shootTimer = 20 + (int)(Math.random() * 40);
                break;
            case 3:
                hp = maxHp = 3 + wave / 2;
                points = 75;
                vy = 0.6;
                vx = Math.sin(time) * 3;
                color = new Color(255, 255, 50);
                canShoot = true;
                shootCooldown = 100 - Math.min(50, wave * 4);
                shootTimer = 40 + (int)(Math.random() * 60);
                break;
            default:
                hp = maxHp = 1;
                points = 10;
                vy = 2;
                vx = 0;
                color = Color.RED;
                canShoot = false;
        }
    }

    public void update(Player player, int w, int h) {
        time += 0.02;
        angle += 0.05;

        if (type == 1 || type == 3) {
            vx = Math.sin(time * 2) * 2.5;
        }

        if (type == 2 && y > 80 + (x % 200)) {
            vy = 0;
            vx = Math.sin(time) * 1.5;
        }

        x += vx;
        y += vy;

        if (x < 30) { x = 30; vx = Math.abs(vx); }
        if (x > w - 30) { x = w - 30; vx = -Math.abs(vx); }

        if (shootTimer > 0) shootTimer--;
    }

    public boolean collidesWith(Player p) {
        double dx = x - p.x;
        double dy = y - p.y;
        return Math.sqrt(dx * dx + dy * dy) < 25;
    }

    public void draw(Graphics2D g2) {
        g2.setColor(color);
        g2.setStroke(new BasicStroke(2));

        switch (type) {
            case 0:
                int[] t0x = {(int)x, (int)x - 12, (int)x + 12};
                int[] t0y = {(int)y + 15, (int)y - 10, (int)y - 10};
                g2.drawPolygon(t0x, t0y, 3);
                g2.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 30));
                g2.fillPolygon(t0x, t0y, 3);
                break;
            case 1:
                g2.drawRect((int)x - 14, (int)y - 14, 28, 28);
                g2.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 30));
                g2.fillRect((int)x - 14, (int)y - 14, 28, 28);
                break;
            case 2:
                g2.drawOval((int)x - 18, (int)y - 18, 36, 36);
                g2.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 30));
                g2.fillOval((int)x - 18, (int)y - 18, 36, 36);
                g2.setColor(color);
                g2.drawOval((int)x - 8, (int)y - 8, 16, 16);
                break;
            case 3:
                int sides = 5;
                int[] px = new int[sides];
                int[] py = new int[sides];
                for (int i = 0; i < sides; i++) {
                    double a = angle + i * 2 * Math.PI / sides - Math.PI / 2;
                    px[i] = (int)(x + Math.cos(a) * 18);
                    py[i] = (int)(y + Math.sin(a) * 18);
                }
                g2.drawPolygon(px, py, sides);
                g2.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 30));
                g2.fillPolygon(px, py, sides);
                break;
        }

        if (maxHp > 1) {
            double barW = 30;
            double hpRatio = (double)hp / maxHp;
            g2.setColor(new Color(50, 20, 20));
            g2.fillRect((int)(x - barW / 2), (int)(y - 28), (int)barW, 4);
            g2.setColor(color);
            g2.fillRect((int)(x - barW / 2), (int)(y - 28), (int)(barW * hpRatio), 4);
        }
    }
}

package com.neonshooter;

import java.awt.*;

public class Bullet {
    double x, y, vx, vy;
    double radius;
    Color color;
    boolean playerBullet;

    public Bullet(double x, double y, double vx, double vy, double radius, Color color, boolean playerBullet) {
        this.x = x;
        this.y = y;
        this.vx = vx;
        this.vy = vy;
        this.radius = radius;
        this.color = color;
        this.playerBullet = playerBullet;
    }

    public void update() {
        x += vx;
        y += vy;
    }

    public boolean collidesWith(Enemy e) {
        double dx = x - e.x;
        double dy = y - e.y;
        return Math.sqrt(dx * dx + dy * dy) < radius + 18;
    }

    public boolean collidesWith(Player p) {
        double dx = x - p.x;
        double dy = y - p.y;
        return Math.sqrt(dx * dx + dy * dy) < radius + 15;
    }
}

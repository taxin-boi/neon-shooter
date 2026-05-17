package com.neonshooter;

import java.awt.*;

public class Particle {
    double x, y, vx, vy;
    Color color;
    int life, maxLife;
    double size;

    public Particle(double x, double y, double vx, double vy, Color color, int life) {
        this.x = x;
        this.y = y;
        this.vx = vx;
        this.vy = vy;
        this.color = color;
        this.life = life;
        this.maxLife = life;
        this.size = 2 + Math.random() * 4;
    }

    public void update() {
        x += vx;
        y += vy;
        vx *= 0.96;
        vy *= 0.96;
        life--;
        size *= 0.97;
    }
}

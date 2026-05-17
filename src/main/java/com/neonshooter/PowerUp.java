package com.neonshooter;

public class PowerUp {
    double x, y;
    double vy = 1.5;
    double time = 0;

    public PowerUp(double x, double y) {
        this.x = x;
        this.y = y;
    }

    public void update() {
        y += vy;
        time += 0.1;
    }

    public boolean collidesWith(Player p) {
        double dx = x - p.x;
        double dy = y - p.y;
        return Math.sqrt(dx * dx + dy * dy) < 25;
    }
}

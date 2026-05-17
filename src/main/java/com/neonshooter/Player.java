package com.neonshooter;

import java.awt.*;
import java.util.Set;

public class Player {
    double x, y;
    int hp = 5;
    int powerLevel = 1;
    private final double speed = 5;

    public Player(double x, double y) {
        this.x = x;
        this.y = y;
    }

    public void update(Set<Integer> keys, int w, int h) {
        if (keys.contains(87) || keys.contains(38)) y -= speed;
        if (keys.contains(83) || keys.contains(40)) y += speed;
        if (keys.contains(65) || keys.contains(37)) x -= speed;
        if (keys.contains(68) || keys.contains(39)) x += speed;

        x = Math.max(20, Math.min(w - 20, x));
        y = Math.max(20, Math.min(h - 20, y));
    }

    public void draw(Graphics2D g2) {
        Color cyan = new Color(0, 200, 255);

        g2.setColor(cyan);
        g2.setStroke(new BasicStroke(2));

        int[] px = {(int)x, (int)x - 18, (int)x - 12, (int)x + 12, (int)x + 18};
        int[] py = {(int)y - 22, (int)y + 12, (int)y + 18, (int)y + 18, (int)y + 12};
        g2.drawPolygon(px, py, 5);

        g2.setColor(new Color(0, 200, 255, 40));
        g2.fillPolygon(px, py, 5);

        g2.setColor(new Color(0, 255, 255, 150));
        g2.fillOval((int)x - 3, (int)y + 10, 6, 8 + (int)(Math.random() * 6));
    }
}

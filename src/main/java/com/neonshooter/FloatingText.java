package com.neonshooter;

import java.awt.*;

public class FloatingText {
    double x, y;
    String text;
    Color color;
    int life, maxLife;

    public FloatingText(double x, double y, String text, Color color) {
        this.x = x;
        this.y = y;
        this.text = text;
        this.color = color;
        this.life = 60;
        this.maxLife = 60;
    }

    public void update() {
        y -= 1;
        life--;
    }
}

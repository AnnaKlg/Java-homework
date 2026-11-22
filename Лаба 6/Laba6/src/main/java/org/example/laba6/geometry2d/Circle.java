package org.example.laba6.geometry2d;

public class Circle implements Figure {
    private double cx;
    private double cy;
    private final double radius;

    public Circle(double cx, double cy, double radius) {
        this.cx = cx;
        this.cy = cy;
        this.radius = radius;
    }

    @Override
    public void move(double dx, double dy) {
        cx += dx;
        cy += dy;
    }

    @Override
    public boolean contains(double px, double py) {
        double dx = px - cx;
        double dy = py - cy;
        return dx * dx + dy * dy <= radius * radius;
    }

    public double getCx() { return cx; }
    public double getCy() { return cy; }
    public double getRadius() { return radius; }
}

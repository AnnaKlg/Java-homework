package org.example.laba6.geometry2d;

public class Triangle implements Figure {
    private double x1, y1, x2, y2, x3, y3;

    public Triangle(double x1, double y1, double x2, double y2, double x3, double y3) {
        this.x1 = x1; this.y1 = y1;
        this.x2 = x2; this.y2 = y2;
        this.x3 = x3; this.y3 = y3;
    }

    @Override
    public void move(double dx, double dy) {
        x1 += dx; y1 += dy;
        x2 += dx; y2 += dy;
        x3 += dx; y3 += dy;
    }

    @Override
    public boolean contains(double px, double py) {
        double c1 = (x2 - x1) * (py - y1) - (y2 - y1) * (px - x1);
        double c2 = (x3 - x2) * (py - y2) - (y3 - y2) * (px - x2);
        double c3 = (x1 - x3) * (py - y3) - (y1 - y3) * (px - x3);

        boolean hasNeg = (c1 < 0) || (c2 < 0) || (c3 < 0);
        boolean hasPos = (c1 > 0) || (c2 > 0) || (c3 > 0);
        return !(hasNeg && hasPos);
    }

    public double[] getXs() { return new double[]{x1, x2, x3}; }
    public double[] getYs() { return new double[]{y1, y2, y3}; }
}

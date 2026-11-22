package org.example.laba6.geometry2d;

public interface Figure {
    void move(double dx, double dy);
    boolean contains(double px, double py);
}

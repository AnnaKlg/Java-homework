package org.example.laba6.model;

import java.util.Random;

public record Rgb(int red, int green, int blue) {
    public static Rgb random(Random random) {
        return new Rgb(random.nextInt(256), random.nextInt(256), random.nextInt(256));
    }
}

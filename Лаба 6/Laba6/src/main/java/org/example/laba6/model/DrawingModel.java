package org.example.laba6.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Random;

public class DrawingModel {
    private final List<ShapeItem> items = new ArrayList<>();
    private final List<Runnable> listeners = new ArrayList<>();
    private final Random random = new Random();

    public void addListener(Runnable listener) {
        listeners.add(listener);
    }

    private void fireChanged() {
        for (Runnable listener : listeners) {
            listener.run();
        }
    }

    public List<ShapeItem> getItems() {
        return Collections.unmodifiableList(items);
    }

    public void add(ShapeItem item) {
        items.add(item);
        fireChanged();
    }

    // Поиск верхней фигуры под точкой (обход с конца)
    public Optional<ShapeItem> findTopAt(double x, double y) {
        for (int i = items.size() - 1; i >= 0; i--) {
            if (items.get(i).getFigure().contains(x, y)) {
                return Optional.of(items.get(i));
            }
        }
        return Optional.empty();
    }

    // Поднять фигуру наверх без нарушения порядка остальных
    public void bringToFront(ShapeItem item) {
        if (items.remove(item)) {
            items.add(item);
            fireChanged();
        }
    }

    // Сдвинуть фигуру
    public void moveItem(ShapeItem item, double dx, double dy) {
        item.getFigure().move(dx, dy);
        fireChanged();
    }

    // Сменить цвет фигуры на случайный
    public void recolorItem(ShapeItem item) {
        item.setColor(Rgb.random(random));
        fireChanged();
    }
}

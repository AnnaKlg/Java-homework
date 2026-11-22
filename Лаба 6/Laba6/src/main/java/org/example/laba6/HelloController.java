package org.example.laba6;

import javafx.fxml.FXML;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import org.example.laba6.geometry2d.Circle;
import org.example.laba6.geometry2d.Figure;
import org.example.laba6.geometry2d.Rectangle;
import org.example.laba6.geometry2d.Triangle;
import org.example.laba6.model.DrawingModel;
import org.example.laba6.model.Rgb;
import org.example.laba6.model.ShapeItem;

import java.util.Optional;
import java.util.Random;

public class HelloController {
    @FXML private Pane canvasHolder;
    @FXML private Canvas canvas;

    private final DrawingModel model;
    private final Random random = new Random();

    private ShapeItem draggedItem = null;
    private double lastX;
    private double lastY;

    public HelloController(DrawingModel model) {
        this.model = model;
    }

    @FXML
    public void initialize() {
        // Растягиваем холст вместе с окном
        canvas.widthProperty().bind(canvasHolder.widthProperty());
        canvas.heightProperty().bind(canvasHolder.heightProperty());
        canvas.widthProperty().addListener(o -> refresh());
        canvas.heightProperty().addListener(o -> refresh());

        // Подписываемся на изменения модели
        model.addListener(this::refresh);
        refresh();
    }

    @FXML
    private void onAddCircle() {
        double w = canvas.getWidth();
        double h = canvas.getHeight();
        double r = 15 + random.nextDouble() * 35;
        double cx = r + random.nextDouble() * Math.max(1, w - 2 * r);
        double cy = r + random.nextDouble() * Math.max(1, h - 2 * r);

        model.add(new ShapeItem(new Circle(cx, cy, r), Rgb.random(random)));
    }

    @FXML
    private void onAddRectangle() {
        double w = canvas.getWidth();
        double h = canvas.getHeight();
        double rw = 30 + random.nextDouble() * 70;
        double rh = 30 + random.nextDouble() * 70;
        double x = random.nextDouble() * Math.max(1, w - rw);
        double y = random.nextDouble() * Math.max(1, h - rh);

        model.add(new ShapeItem(new Rectangle(x, y, rw, rh), Rgb.random(random)));
    }

    @FXML
    private void onAddTriangle() {
        double w = canvas.getWidth();
        double h = canvas.getHeight();
        double size = 40 + random.nextDouble() * 60;
        double x = random.nextDouble() * Math.max(1, w - size);
        double y = random.nextDouble() * Math.max(1, h - size);

        Triangle triangle = new Triangle(
                x + size / 2, y,
                x, y + size,
                x + size, y + size
        );
        model.add(new ShapeItem(triangle, Rgb.random(random)));
    }

    @FXML
    private void onMousePressed(MouseEvent e) {
        double x = e.getX();
        double y = e.getY();

        Optional<ShapeItem> hit = model.findTopAt(x, y);
        if (hit.isEmpty()) return;

        if (e.getButton() == MouseButton.PRIMARY) {
            draggedItem = hit.get();
            lastX = x;
            lastY = y;
            model.bringToFront(draggedItem);
        } else if (e.getButton() == MouseButton.SECONDARY) {
            model.recolorItem(hit.get());
        }
    }

    @FXML
    private void onMouseDragged(MouseEvent e) {
        if (draggedItem == null) return;

        double dx = e.getX() - lastX;
        double dy = e.getY() - lastY;
        lastX = e.getX();
        lastY = e.getY();

        model.moveItem(draggedItem, dx, dy);
    }

    @FXML
    private void onMouseReleased() {
        draggedItem = null;
    }

    // Единая точка отрисовки
    private void refresh() {
        GraphicsContext gc = canvas.getGraphicsContext2D();

        gc.setFill(Color.WHITE);
        gc.fillRect(0, 0, canvas.getWidth(), canvas.getHeight());

        gc.setStroke(Color.BLACK);
        gc.setLineWidth(1.5);

        for (ShapeItem item : model.getItems()) {
            Rgb rgb = item.getColor();
            gc.setFill(Color.rgb(rgb.red(), rgb.green(), rgb.blue()));

            Figure fig = item.getFigure();
            if (fig instanceof Circle c) {
                gc.fillOval(c.getCx() - c.getRadius(), c.getCy() - c.getRadius(), 2 * c.getRadius(), 2 * c.getRadius());
                gc.strokeOval(c.getCx() - c.getRadius(), c.getCy() - c.getRadius(), 2 * c.getRadius(), 2 * c.getRadius());
            } else if (fig instanceof Rectangle r) {
                gc.fillRect(r.getX(), r.getY(), r.getWidth(), r.getHeight());
                gc.strokeRect(r.getX(), r.getY(), r.getWidth(), r.getHeight());
            } else if (fig instanceof Triangle t) {
                gc.fillPolygon(t.getXs(), t.getYs(), 3);
                gc.strokePolygon(t.getXs(), t.getYs(), 3);
            }
        }
    }
}

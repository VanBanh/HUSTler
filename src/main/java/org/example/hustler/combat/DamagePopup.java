package org.example.hustler.combat;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

/**
 * Hiệu ứng hiển thị chữ số sát thương bay (Damage Popup) khi mục tiêu bị tấn công
 * hoặc nhận sát thương trong giao tranh.
 */
public class DamagePopup {

    private double x;
    private double y;
    private final String text;
    private final Color color;
    private double life;

    public DamagePopup(double x, double y, String text, Color color) {
        this.x = x;
        this.y = y;
        this.text = text;
        this.color = color;
        this.life = 0.6; // Tồn tại 0.6s trước khi biến mất
    }

    public void update(double deltaTime) {
        this.y -= 45.0 * deltaTime; // Bay nhẹ lên trên
        this.life -= deltaTime;
    }

    public void render(GraphicsContext gc) {
        if (!isAlive()) {
            return;
        }
        gc.setFont(Font.font("SansSerif", FontWeight.BOLD, 15));
        gc.setFill(color);
        gc.fillText(text, x, y);
    }

    public boolean isAlive() {
        return life > 0;
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public String getText() {
        return text;
    }

    public Color getColor() {
        return color;
    }

    public double getLife() {
        return life;
    }
}

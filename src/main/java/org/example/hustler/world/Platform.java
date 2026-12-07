package org.example.hustler.world;

import javafx.geometry.Rectangle2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import org.example.hustler.core.Renderable;

/**
 * Bục địa hình (Platform) trong màn chơi Side-Scrolling.
 * Nhân vật và quái vật có thể nhảy lên và đứng trên bề mặt của Platform.
 */
public class Platform implements Renderable {

    private static final Color BODY_FILL = Color.web("#2B2D42");
    private static final Color TOP_FILL = Color.web("#5C677D");
    private static final Color BORDER_STROKE = Color.web("#8D99AE");
    private static final Color LABEL_FILL = Color.web("#A8DADC");
    private static final Font LABEL_FONT = Font.font("Monospaced", FontWeight.BOLD, 12);

    private final double x;
    private final double y;
    private final double width;
    private final double height;
    private final String label;
    private final Rectangle2D bounds;

    public Platform(double x, double y, double width, double height) {
        this(x, y, width, height, null);
    }

    public Platform(double x, double y, double width, double height, String label) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.label = label;
        this.bounds = new Rectangle2D(x, y, width, height);
    }

    public Rectangle2D getBounds() {
        return bounds;
    }

    @Override
    public void render(GraphicsContext gc) {
        if (gc == null) {
            return;
        }
        // Vẽ thân bục tối giản
        gc.setFill(BODY_FILL);
        gc.fillRoundRect(x, y, width, height, 6, 6);

        // Lớp mặt sàn sáng phía trên để dễ nhìn khi nhảy
        gc.setFill(TOP_FILL);
        gc.fillRect(x + 2, y, width - 4, 6);

        gc.setStroke(BORDER_STROKE);
        gc.setLineWidth(1.5);
        gc.strokeRoundRect(x, y, width, height, 6, 6);

        if (label != null && !label.isBlank()) {
            gc.setFill(LABEL_FILL);
            gc.setFont(LABEL_FONT);
            gc.fillText(label, x + 12, y + height - 6);
        }
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public double getWidth() {
        return width;
    }

    public double getHeight() {
        return height;
    }

    public String getLabel() {
        return label;
    }
}

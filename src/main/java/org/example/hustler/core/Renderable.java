package org.example.hustler.core;

import javafx.scene.canvas.GraphicsContext;

/**
 * Interface cho các đối tượng có khả năng hiển thị lên JavaFX Canvas.
 */
public interface Renderable {
    /**
     * Vẽ đối tượng lên màn hình.
     *
     * @param gc Ngữ cảnh đồ họa 2D của JavaFX Canvas.
     */
    void render(GraphicsContext gc);
}

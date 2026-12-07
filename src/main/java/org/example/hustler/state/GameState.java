package org.example.hustler.state;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;

public interface GameState {
    void enter();
    void handleKeyPressed(KeyEvent e);
    default void handleKeyReleased(KeyEvent e) {}
    default void handleMouseMoved(MouseEvent e) {}
    default void onFocusLost() {}
    void handleMouseClicked(MouseEvent e);
    void update(double deltaTime);
    void render(GraphicsContext gc);
    void exit();
}
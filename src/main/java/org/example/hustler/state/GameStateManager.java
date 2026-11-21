package org.example.hustler.state;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;

public class GameStateManager {
    private GameState currentState;
    private int volumePercent = 80;

    public void setState(GameState newState) {
        if (currentState != null) {
            currentState.exit();
        }
        currentState = newState;
        if (currentState != null) {
            currentState.enter();
        }
    }

    public GameState getCurrentState() {
        return currentState;
    }

    public int getVolumePercent() {
        return volumePercent;
    }

    public void setVolumePercent(int volumePercent) {
        this.volumePercent = Math.max(0, Math.min(100, volumePercent));
    }

    public void handleKeyPressed(KeyEvent e) {
        if (currentState != null) currentState.handleKeyPressed(e);
    }

    public void handleKeyReleased(KeyEvent e) {
        if (currentState != null) currentState.handleKeyReleased(e);
    }

    public void handleMouseMoved(MouseEvent e) {
        if (currentState != null) currentState.handleMouseMoved(e);
    }

    public void handleMouseClicked(MouseEvent e) {
        if (currentState != null) currentState.handleMouseClicked(e);
    }

    public void update(double deltaTime) {
        if (currentState != null) currentState.update(deltaTime);
    }

    public void render(GraphicsContext gc) {
        if (currentState != null) currentState.render(gc);
    }
}
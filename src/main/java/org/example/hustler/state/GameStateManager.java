package org.example.hustler.state;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import org.example.hustler.audio.SoundManager;

import java.util.function.Supplier;

public class GameStateManager {
    private GameState currentState;
    private int volumePercent = 80;
    private Supplier<GameState> mainMenuFactory;

    public GameStateManager() {
        SoundManager.getInstance().setMasterVolume(volumePercent / 100.0);
    }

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

    public void setMainMenuFactory(Supplier<GameState> mainMenuFactory) {
        this.mainMenuFactory = mainMenuFactory;
    }

    public GameState createMainMenuState() {
        return (mainMenuFactory != null) ? mainMenuFactory.get() : new MainMenuState(this);
    }

    public int getVolumePercent() {
        return volumePercent;
    }

    public void setVolumePercent(int volumePercent) {
        this.volumePercent = Math.max(0, Math.min(100, volumePercent));
        SoundManager.getInstance().setMasterVolume(this.volumePercent / 100.0);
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

    public void onWindowFocusLost() {
        if (currentState != null) currentState.onFocusLost();
    }

    public void update(double deltaTime) {
        SoundManager.getInstance().update(deltaTime);
        if (currentState != null) currentState.update(deltaTime);
    }

    public void render(GraphicsContext gc) {
        if (currentState != null) currentState.render(gc);
    }
}

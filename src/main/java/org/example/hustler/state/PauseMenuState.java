package org.example.hustler.state;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;

public class PauseMenuState implements GameState {
    private final GameStateManager gsm;
    private final GameState previousPlayingState;
    private int selectedIndex = 0;

    private static final double PANEL_X = 415;
    private static final double PANEL_Y = 165;
    private static final double PANEL_W = 450;
    private static final double PANEL_H = 390;

    public PauseMenuState(GameStateManager gsm, GameState previousPlayingState) {
        this.gsm = gsm;
        this.previousPlayingState = previousPlayingState;
    }

    private String[] getOptions() {
        return new String[]{
                "TIẾP TỤC CHƠI",
                "ÂM LƯỢNG:  ◀  " + gsm.getVolumePercent() + "%  ▶",
                "QUAY VỀ MENU CHÍNH"
        };
    }

    @Override
    public void enter() {}

    @Override
    public void handleKeyPressed(KeyEvent e) {
        KeyCode code = e.getCode();
        String[] options = getOptions();

        if (code == KeyCode.ESCAPE) {
            gsm.setState(previousPlayingState);
        } else if (code == KeyCode.UP || code == KeyCode.W) {
            selectedIndex = (selectedIndex - 1 + options.length) % options.length;
        } else if (code == KeyCode.DOWN || code == KeyCode.S) {
            selectedIndex = (selectedIndex + 1) % options.length;
        } else if (selectedIndex == 1 && (code == KeyCode.LEFT || code == KeyCode.A)) {
            gsm.setVolumePercent(gsm.getVolumePercent() - 10);
        } else if (selectedIndex == 1 && (code == KeyCode.RIGHT || code == KeyCode.D)) {
            gsm.setVolumePercent(gsm.getVolumePercent() + 10);
        } else if (code == KeyCode.ENTER || code == KeyCode.SPACE) {
            executeOption();
        }
    }

    @Override
    public void handleMouseMoved(MouseEvent e) {
        double mx = e.getX();
        double my = e.getY();
        for (int i = 0; i < 3; i++) {
            double btnY = 275 + i * 78;
            if (mx >= 460 && mx <= 820 && my >= btnY && my <= btnY + 58) {
                selectedIndex = i;
                break;
            }
        }
    }

    @Override
    public void handleMouseClicked(MouseEvent e) {
        double mx = e.getX();
        double my = e.getY();
        for (int i = 0; i < 3; i++) {
            double btnY = 275 + i * 78;
            if (mx >= 460 && mx <= 820 && my >= btnY && my <= btnY + 58) {
                selectedIndex = i;
                if (i == 1) {
                    if (mx < 640) gsm.setVolumePercent(gsm.getVolumePercent() - 10);
                    else gsm.setVolumePercent(gsm.getVolumePercent() + 10);
                } else {
                    executeOption();
                }
                break;
            }
        }
    }

    private void executeOption() {
        if (selectedIndex == 0) gsm.setState(previousPlayingState);
        else if (selectedIndex == 2) gsm.setState(new MainMenuState(gsm));
    }

    @Override
    public void update(double deltaTime) {}

    @Override
    public void render(GraphicsContext gc) {
        if (previousPlayingState != null) {
            previousPlayingState.render(gc);
        }

        gc.setFill(Color.rgb(2, 6, 23, 0.78));
        gc.fillRect(0, 0, 1280, 720);

        // Khung bảng Pause
        gc.setFill(Color.web("#0F172A"));
        gc.fillRoundRect(PANEL_X, PANEL_Y, PANEL_W, PANEL_H, 18, 18);
        gc.setStroke(Color.web("#B91C1C"));
        gc.setLineWidth(2.5);
        gc.strokeRoundRect(PANEL_X, PANEL_Y, PANEL_W, PANEL_H, 18, 18);

        gc.setTextAlign(TextAlignment.CENTER);
        gc.setFill(Color.web("#FBBF24"));
        gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, 32));
        gc.fillText("TẠM DỪNG", 640, 230);

        String[] options = getOptions();
        for (int i = 0; i < options.length; i++) {
            double btnY = 275 + i * 78;
            boolean isSelected = (i == selectedIndex);

            gc.setFill(isSelected ? Color.web("#991B1B") : Color.web("#1E293B"));
            gc.fillRoundRect(460, btnY, 360, 58, 12, 12);

            gc.setStroke(isSelected ? Color.web("#FBBF24") : Color.web("#334155"));
            gc.setLineWidth(isSelected ? 2 : 1.2);
            gc.strokeRoundRect(460, btnY, 360, 58, 12, 12);

            gc.setFill(Color.WHITE);
            gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, 18));
            gc.fillText(options[i], 640, btnY + 35);
        }
    }

    @Override
    public void exit() {}
}
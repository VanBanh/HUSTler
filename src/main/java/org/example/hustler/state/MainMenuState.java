package org.example.hustler.state;

import javafx.application.Platform;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import org.example.hustler.graphics.MainMenuRenderer;

import java.util.function.Supplier;

public class MainMenuState implements GameState {
    private final GameStateManager gsm;
    private final Supplier<GameState> startGameFactory;

    private final String[] options = {
            "BẮT ĐẦU",
            "HƯỚNG DẪN",
            "CÀI ĐẶT",
            "THOÁT"
    };
    private final String[] subLabels = {
            "Hành trình 5 năm Bách Khoa — Học Kỳ Cuối (The Last Semester)",
            "Phím di chuyển, nhảy & tương tác NPC",
            "Điều chỉnh âm lượng nhạc nền & hiệu ứng",
            "Đóng trò chơi HUSTler"
    };

    private int selectedIndex = 0;
    private double animTime = 0;
    private boolean showInstructions = false;
    private boolean showSettings = false;

    public MainMenuState(GameStateManager gsm) {
        this(gsm, () -> new IntroStoryState(gsm));
    }

    public MainMenuState(GameStateManager gsm, Supplier<GameState> startGameFactory) {
        this.gsm = gsm;
        this.startGameFactory = startGameFactory;
    }

    @Override
    public void enter() {
        showInstructions = false;
        showSettings = false;
    }

    @Override
    public void handleKeyPressed(KeyEvent e) {
        KeyCode code = e.getCode();

        if (showInstructions || showSettings) {
            if (showSettings) {
                if (code == KeyCode.LEFT || code == KeyCode.A) {
                    gsm.setVolumePercent(gsm.getVolumePercent() - 10);
                } else if (code == KeyCode.RIGHT || code == KeyCode.D) {
                    gsm.setVolumePercent(gsm.getVolumePercent() + 10);
                }
            }
            if (code == KeyCode.ESCAPE || code == KeyCode.ENTER || code == KeyCode.SPACE) {
                showInstructions = false;
                showSettings = false;
            }
            return;
        }

        if (code == KeyCode.UP || code == KeyCode.W) {
            selectedIndex = (selectedIndex - 1 + options.length) % options.length;
        } else if (code == KeyCode.DOWN || code == KeyCode.S) {
            selectedIndex = (selectedIndex + 1) % options.length;
        } else if (code == KeyCode.ENTER || code == KeyCode.SPACE) {
            executeSelectedOption();
        }
    }

    @Override
    public void handleMouseMoved(MouseEvent e) {
        if (showInstructions || showSettings) return;
        double mx = e.getX();
        double my = e.getY();
        double hitLeft = MainMenuRenderer.MENU_CENTER_X - MainMenuRenderer.MENU_HIT_W / 2.0;
        for (int i = 0; i < options.length; i++) {
            double by = MainMenuRenderer.MENU_START_Y + i * MainMenuRenderer.MENU_GAP;
            if (mx >= hitLeft && mx <= hitLeft + MainMenuRenderer.MENU_HIT_W
                    && my >= by && my <= by + MainMenuRenderer.MENU_ROW_H) {
                selectedIndex = i;
                break;
            }
        }
    }

    @Override
    public void handleMouseClicked(MouseEvent e) {
        double mx = e.getX();
        double my = e.getY();

        if (showSettings) {
            if (mx >= 440 && mx <= 840 && my >= 335 && my <= 385) {
                int pct = (int) Math.round(((mx - 440) / 400.0) * 10) * 10;
                gsm.setVolumePercent(pct);
                return;
            }
            if ((mx >= 530 && mx <= 750 && my >= 445 && my <= 495)
                    || mx < 280 || mx > 1000 || my < 125 || my > 595) {
                showSettings = false;
            }
            return;
        }

        if (showInstructions) {
            showInstructions = false;
            return;
        }

        double hitLeft = MainMenuRenderer.MENU_CENTER_X - MainMenuRenderer.MENU_HIT_W / 2.0;
        for (int i = 0; i < options.length; i++) {
            double by = MainMenuRenderer.MENU_START_Y + i * MainMenuRenderer.MENU_GAP;
            if (mx >= hitLeft && mx <= hitLeft + MainMenuRenderer.MENU_HIT_W
                    && my >= by && my <= by + MainMenuRenderer.MENU_ROW_H) {
                selectedIndex = i;
                executeSelectedOption();
                break;
            }
        }
    }

    public int getSelectedIndex() {
        return selectedIndex;
    }

    public boolean isShowingInstructions() {
        return showInstructions;
    }

    public boolean isShowingSettings() {
        return showSettings;
    }

    private void executeSelectedOption() {
        switch (selectedIndex) {
            case 0 -> {
                GameState next = (startGameFactory != null)
                        ? startGameFactory.get()
                        : new IntroStoryState(gsm);
                gsm.setState(next);
            }
            case 1 -> showInstructions = true;
            case 2 -> showSettings = true;
            case 3 -> Platform.exit();
        }
    }

    @Override
    public void update(double deltaTime) {
        animTime += deltaTime;
    }

    @Override
    public void render(GraphicsContext gc) {
        MainMenuRenderer.render(
                gc,
                options,
                subLabels,
                selectedIndex,
                animTime,
                showInstructions,
                showSettings,
                gsm.getVolumePercent()
        );
    }

    @Override
    public void exit() {
    }
}

package org.example.hustler.state;

import javafx.application.Platform;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import org.example.hustler.audio.SoundManager;
import org.example.hustler.core.GameSettings;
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
            "Phím di chuyển, combo chiến đấu, kỹ năng & tương tác NPC",
            "Điều chỉnh âm lượng & 4 mức độ khó (Dễ → Ác Mộng)",
            "Đóng trò chơi HUSTler"
    };

    private int selectedIndex = 0;
    private int settingsRow = 0; // 0 = Âm lượng, 1 = Độ khó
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
        settingsRow = 0;
        SoundManager.getInstance().playBgm("bgm_menu");
    }

    @Override
    public void handleKeyPressed(KeyEvent e) {
        KeyCode code = e.getCode();

        if (showInstructions || showSettings) {
            if (showSettings) {
                if (code == KeyCode.UP || code == KeyCode.W) {
                    settingsRow = (settingsRow + 1) % 2;
                    return;
                } else if (code == KeyCode.DOWN || code == KeyCode.S) {
                    settingsRow = (settingsRow + 1) % 2;
                    return;
                } else if (code == KeyCode.LEFT || code == KeyCode.A) {
                    if (settingsRow == 0) {
                        gsm.setVolumePercent(gsm.getVolumePercent() - 10);
                    } else {
                        GameSettings.shiftDifficulty(-1);
                    }
                    return;
                } else if (code == KeyCode.RIGHT || code == KeyCode.D) {
                    if (settingsRow == 0) {
                        gsm.setVolumePercent(gsm.getVolumePercent() + 10);
                    } else {
                        GameSettings.shiftDifficulty(1);
                    }
                    return;
                } else if (code == KeyCode.DIGIT1 || code == KeyCode.NUMPAD1) {
                    GameSettings.setDifficulty(GameSettings.Difficulty.EASY);
                    return;
                } else if (code == KeyCode.DIGIT2 || code == KeyCode.NUMPAD2) {
                    GameSettings.setDifficulty(GameSettings.Difficulty.NORMAL);
                    return;
                } else if (code == KeyCode.DIGIT3 || code == KeyCode.NUMPAD3) {
                    GameSettings.setDifficulty(GameSettings.Difficulty.HARD);
                    return;
                } else if (code == KeyCode.DIGIT4 || code == KeyCode.NUMPAD4) {
                    GameSettings.setDifficulty(GameSettings.Difficulty.NIGHTMARE);
                    return;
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
            // Thanh trượt âm lượng (x: 420..860, y: 274..316)
            if (mx >= 420 && mx <= 860 && my >= 274 && my <= 316) {
                settingsRow = 0;
                int pct = (int) Math.round(((mx - 420) / 440.0) * 10) * 10;
                gsm.setVolumePercent(pct);
                return;
            }
            // 4 nút chọn Độ khó (x: 344..936, y: 378..424)
            GameSettings.Difficulty[] levels = GameSettings.Difficulty.getBarLevels();
            double diffStartX = 344.0;
            double diffBtnW = 140.0;
            double diffGap = 10.0;
            if (my >= 378 && my <= 424) {
                for (int i = 0; i < levels.length; i++) {
                    double bx = diffStartX + i * (diffBtnW + diffGap);
                    if (mx >= bx && mx <= bx + diffBtnW) {
                        settingsRow = 1;
                        GameSettings.setDifficulty(levels[i]);
                        return;
                    }
                }
            }
            // Nút Xác nhận hoặc click ra ngoài khung
            if ((mx >= 530 && mx <= 750 && my >= 468 && my <= 516)
                    || mx < 280 || mx > 1000 || my < 115 || my > 605) {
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
            case 2 -> {
                settingsRow = 0;
                showSettings = true;
            }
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
                gsm.getVolumePercent(),
                settingsRow
        );
    }

    @Override
    public void exit() {
    }
}

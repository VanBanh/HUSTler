package org.example.hustler.state;

import javafx.application.Platform;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;
import org.example.hustler.ui.HustCharacterRenderer;
import org.example.hustler.ui.HustWorldRenderer;

public class MainMenuState implements GameState {
    private final GameStateManager gsm;
    private final String[] options = {
            "BẮT ĐẦU",
            "HƯỚNG DẪN",
            "CÀI ĐẶT",
            "THOÁT"
    };
    private final String[] subLabels = {
            "Bước qua Cổng Parabol & giải mã bí ẩn HUST",
            "Phím di chuyển, nhảy & tương tác NPC",
            "Điều chỉnh âm lượng nhạc nền & hiệu ứng",
            "Đóng trò chơi HUSTler"
    };
    private int selectedIndex = 0;
    private double animTime = 0;

    private boolean showInstructions = false;
    private boolean showSettings = false;

    private static final double BTN_X = 85;
    private static final double BTN_START_Y = 285;
    private static final double BTN_W = 400;
    private static final double BTN_H = 68;
    private static final double BTN_GAP = 82;

    public MainMenuState(GameStateManager gsm) {
        this.gsm = gsm;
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
        for (int i = 0; i < options.length; i++) {
            double by = BTN_START_Y + i * BTN_GAP;
            if (mx >= BTN_X && mx <= BTN_X + BTN_W && my >= by && my <= by + BTN_H) {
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
            if ((mx >= 540 && mx <= 740 && my >= 445 && my <= 495)
                    || mx < 340 || mx > 940 || my < 195 || my > 525) {
                showSettings = false;
            }
            return;
        }

        if (showInstructions) {
            showInstructions = false;
            return;
        }

        for (int i = 0; i < options.length; i++) {
            double by = BTN_START_Y + i * BTN_GAP;
            if (mx >= BTN_X && mx <= BTN_X + BTN_W && my >= by && my <= by + BTN_H) {
                selectedIndex = i;
                executeSelectedOption();
                break;
            }
        }
    }

    private void executeSelectedOption() {
        switch (selectedIndex) {
            case 0 -> gsm.setState(new PlayingDemoState(gsm));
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
        // Nền Đại học Bách Khoa Hà Nội (Cổng Parabol + Tòa nhà C1 + Cây xanh)
        HustWorldRenderer.renderParabolGateScene(gc, 895, 605, 225, 395, animTime, true);

        // Quảng trường lát đá phía trước cổng
        gc.setFill(Color.web("#334155"));
        gc.fillRect(0, 605, 1280, 115);
        gc.setFill(Color.web("#94A3B8"));
        gc.fillRect(0, 605, 1280, 12);

        // Nhân vật chính mặc áo khoác HUST trùm mũ, đeo kính cận & khẩu trang đứng dưới Cổng Parabol
        HustCharacterRenderer.render(gc, 872, 529, 46, 76, -1, false, true, animTime);

        renderHeaderBrand(gc);
        renderMenuButtons(gc);
        renderFooterHint(gc);

        if (showInstructions) {
            renderInstructionsModal(gc);
        } else if (showSettings) {
            renderSettingsModal(gc);
        }
    }

    private void renderHeaderBrand(GraphicsContext gc) {
        gc.setFill(Color.rgb(15, 23, 42, 0.86));
        gc.fillRoundRect(58, 46, 455, 628, 22, 22);
        gc.setStroke(Color.web("#B91C1C"));
        gc.setLineWidth(2.2);
        gc.strokeRoundRect(58, 46, 455, 628, 22, 22);

        gc.setFill(Color.web("#991B1B"));
        gc.fillRoundRect(BTN_X, 74, 285, 30, 15, 15);
        gc.setStroke(Color.web("#F87171"));
        gc.setLineWidth(1.2);
        gc.strokeRoundRect(BTN_X, 74, 285, 30, 15, 15);

        gc.setTextAlign(TextAlignment.CENTER);
        gc.setFill(Color.WHITE);
        gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, 12));
        gc.fillText("ĐẠI HỌC BÁCH KHOA HÀ NỘI • HUST", BTN_X + 142.5, 93);

        gc.setTextAlign(TextAlignment.LEFT);
        gc.setFill(Color.rgb(0, 0, 0, 0.55));
        gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, 76));
        gc.fillText("HUSTler", BTN_X + 3, 184);

        gc.setFill(Color.WHITE);
        gc.fillText("HUSTler", BTN_X, 181);

        gc.setFill(Color.web("#FBBF24"));
        gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, 17));
        gc.fillText("MẬT MÃ BÁCH KHOA & KỲ THI TỬ THẦN", BTN_X, 215);

        gc.setFill(Color.web("#CBD5E1"));
        gc.setFont(Font.font("Segoe UI", 14));
        gc.fillText("Khám phá bí ẩn giảng đường qua từng chặng hành trình.", BTN_X, 242);
    }

    private void renderMenuButtons(GraphicsContext gc) {
        for (int i = 0; i < options.length; i++) {
            double by = BTN_START_Y + i * BTN_GAP;
            boolean selected = (i == selectedIndex);
            double offsetX = selected ? 10 : 0;

            if (selected) {
                LinearGradient btnGrad = new LinearGradient(0, 0, 1, 0, true, CycleMethod.NO_CYCLE,
                        new Stop(0, Color.web("#991B1B")),
                        new Stop(1, Color.web("#1E293B")));
                gc.setFill(btnGrad);
            } else {
                gc.setFill(Color.web("#1E293B"));
            }
            gc.fillRoundRect(BTN_X + offsetX, by, BTN_W, BTN_H, 14, 14);

            gc.setStroke(selected ? Color.web("#FBBF24") : Color.web("#334155"));
            gc.setLineWidth(selected ? 2.0 : 1.2);
            gc.strokeRoundRect(BTN_X + offsetX, by, BTN_W, BTN_H, 14, 14);

            gc.setFill(selected ? Color.web("#FBBF24") : Color.web("#B91C1C"));
            gc.fillRoundRect(BTN_X + offsetX + 10, by + 12, 5, BTN_H - 24, 3, 3);

            gc.setTextAlign(TextAlignment.LEFT);
            gc.setFill(Color.WHITE);
            gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, 19));
            gc.fillText(options[i], BTN_X + offsetX + 28, by + 30);

            gc.setFill(selected ? Color.web("#FDE68A") : Color.web("#94A3B8"));
            gc.setFont(Font.font("Segoe UI", 12.5));
            gc.fillText(subLabels[i], BTN_X + offsetX + 28, by + 51);

            if (selected) {
                gc.setTextAlign(TextAlignment.RIGHT);
                gc.setFill(Color.web("#FBBF24"));
                gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, 20));
                gc.fillText("▶", BTN_X + offsetX + BTN_W - 18, by + 42);
            }
        }
    }

    private void renderFooterHint(GraphicsContext gc) {
        gc.setTextAlign(TextAlignment.LEFT);
        gc.setFill(Color.web("#94A3B8"));
        gc.setFont(Font.font("Segoe UI", 13));
        gc.fillText("Dùng chuột hoặc phím ↑ / ↓ và ENTER để chọn", BTN_X, 648);
    }

    private void renderInstructionsModal(GraphicsContext gc) {
        gc.setFill(Color.rgb(2, 6, 23, 0.82));
        gc.fillRect(0, 0, 1280, 720);

        gc.setFill(Color.web("#0F172A"));
        gc.fillRoundRect(310, 145, 660, 430, 18, 18);
        gc.setStroke(Color.web("#B91C1C"));
        gc.setLineWidth(2.5);
        gc.strokeRoundRect(310, 145, 660, 430, 18, 18);

        gc.setTextAlign(TextAlignment.CENTER);
        gc.setFill(Color.web("#FBBF24"));
        gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, 26));
        gc.fillText("HƯỚNG DẪN ĐIỀU KHIỂN", 640, 205);

        String[][] controls = {
                {"A / D  hoặc  ◀ / ▶", "Chạy mượt mà trên mặt đất và điều hướng trên không"},
                {"SPACE", "Nhảy vượt chướng ngại vật (hỗ trợ Coyote Time)"},
                {"E", "Tương tác với NPC mở khóa chương truyện & Vào Cổng"},
                {"Phím 1 - 4 / Mũi tên + ENTER", "Chọn phương án trả lời trong hộp thoại phân nhánh"},
                {"ESC", "Mở Menu tạm dừng & chỉnh âm lượng"}
        };

        for (int i = 0; i < controls.length; i++) {
            double rowY = 245 + i * 48;
            gc.setFill(Color.web("#1E293B"));
            gc.fillRoundRect(350, rowY, 580, 38, 8, 8);

            gc.setTextAlign(TextAlignment.LEFT);
            gc.setFill(Color.web("#38BDF8"));
            gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, 15));
            gc.fillText(controls[i][0], 370, rowY + 24);

            gc.setFill(Color.web("#E2E8F0"));
            gc.setFont(Font.font("Segoe UI", 15));
            gc.fillText(controls[i][1], 565, rowY + 24);
        }

        gc.setTextAlign(TextAlignment.CENTER);
        gc.setFill(Color.web("#94A3B8"));
        gc.setFont(Font.font("Segoe UI", 15));
        gc.fillText("Nhấn ESC, ENTER hoặc Click chuột bất kỳ để đóng", 640, 535);
    }

    private void renderSettingsModal(GraphicsContext gc) {
        gc.setFill(Color.rgb(2, 6, 23, 0.82));
        gc.fillRect(0, 0, 1280, 720);

        gc.setFill(Color.web("#0F172A"));
        gc.fillRoundRect(340, 195, 600, 330, 18, 18);
        gc.setStroke(Color.web("#B91C1C"));
        gc.setLineWidth(2.5);
        gc.strokeRoundRect(340, 195, 600, 330, 18, 18);

        gc.setTextAlign(TextAlignment.CENTER);
        gc.setFill(Color.web("#FBBF24"));
        gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, 26));
        gc.fillText("CÀI ĐẶT ÂM THANH", 640, 255);

        int vol = gsm.getVolumePercent();
        gc.setFill(Color.WHITE);
        gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, 20));
        gc.fillText("Âm lượng tổng (BGM & SFX): " + vol + "%", 640, 312);

        gc.setFill(Color.web("#1E293B"));
        gc.fillRoundRect(440, 348, 400, 20, 10, 10);

        gc.setFill(Color.web("#DC2626"));
        gc.fillRoundRect(440, 348, 400 * (vol / 100.0), 20, 10, 10);

        gc.setFill(Color.web("#FBBF24"));
        gc.fillOval(440 + 400 * (vol / 100.0) - 12, 344, 28, 28);

        gc.setFill(Color.web("#94A3B8"));
        gc.setFont(Font.font("Segoe UI", 14));
        gc.fillText("Bấm phím ◀ / ▶ hoặc Click trực tiếp lên thanh âm lượng", 640, 410);

        gc.setFill(Color.web("#991B1B"));
        gc.fillRoundRect(540, 445, 200, 46, 12, 12);
        gc.setFill(Color.WHITE);
        gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, 17));
        gc.fillText("XÁC NHẬN", 640, 474);

        gc.setFill(Color.web("#94A3B8"));
        gc.setFont(Font.font("Segoe UI", 13));
        gc.fillText("Nhấn ESC, ENTER hoặc Click [XÁC NHẬN] để lưu & quay lại", 640, 514);
    }

    @Override
    public void exit() {}
}
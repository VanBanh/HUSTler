package org.example.hustler.state;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.effect.DropShadow;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.ArcType;
import javafx.scene.text.Font;
import javafx.scene.text.FontPosture;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;
import org.example.hustler.core.GameSettings;

public class PauseMenuState implements GameState {
    private final GameStateManager gsm;
    private final GameState previousPlayingState;
    private final Runnable onDifficultyChanged;
    private int selectedIndex = 0;
    private double animTime = 0;

    private static final double CENTER_X = 640;
    private static final double PANEL_X = 300;
    private static final double PANEL_Y = 90;
    private static final double PANEL_W = 680;
    private static final double PANEL_H = 540;

    private static final double ROW_START_Y = 248;
    private static final double ROW_GAP = 74;
    private static final double ROW_H = 58;
    private static final double HIT_LEFT = 350;
    private static final double HIT_RIGHT = 930;

    private static final String[] PAUSE_FORMULAS = {
            "∫ e⁻ˣ² dx = √π",
            "∇ × B = μ₀J + μ₀ε₀ ∂E/∂t",
            "iℏ ∂ψ/∂t = Ĥψ",
            "e^{iπ} + 1 = 0",
            "F = q(E + v × B)",
            "det(A - λI) = 0",
            "∇²φ = -ρ / ε₀",
            "E² = (pc)² + (m₀c²)²",
            "∑ 1/n² = π² / 6",
            "∮ B · dl = μ₀I",
            "∂²u/∂t² = c²∇²u",
            "∀ε > 0, ∃δ > 0",
            "ΔS = ∫ dQ / T ≥ 0",
            "λ = h / p"
    };

    public PauseMenuState(GameStateManager gsm, GameState previousPlayingState) {
        this(gsm, previousPlayingState, null);
    }

    public PauseMenuState(GameStateManager gsm, GameState previousPlayingState, Runnable onDifficultyChanged) {
        this.gsm = gsm;
        this.previousPlayingState = previousPlayingState;
        this.onDifficultyChanged = onDifficultyChanged;
    }

    private String[] getOptions() {
        return new String[]{
                "TIẾP TỤC CHƠI",
                "ÂM LƯỢNG:  ◀  " + gsm.getVolumePercent() + "%  ▶",
                "ĐỘ KHÓ:  ◀  " + GameSettings.getCurrentDifficulty().getDisplayName() + "  ▶",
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
        } else if (selectedIndex == 2 && (code == KeyCode.LEFT || code == KeyCode.A)) {
            GameSettings.shiftDifficulty(-1);
            notifyDifficultyChanged();
        } else if (selectedIndex == 2 && (code == KeyCode.RIGHT || code == KeyCode.D)) {
            GameSettings.shiftDifficulty(1);
            notifyDifficultyChanged();
        } else if (code == KeyCode.DIGIT1 || code == KeyCode.NUMPAD1) {
            GameSettings.setDifficulty(GameSettings.Difficulty.EASY);
            notifyDifficultyChanged();
        } else if (code == KeyCode.DIGIT2 || code == KeyCode.NUMPAD2) {
            GameSettings.setDifficulty(GameSettings.Difficulty.NORMAL);
            notifyDifficultyChanged();
        } else if (code == KeyCode.DIGIT3 || code == KeyCode.NUMPAD3) {
            GameSettings.setDifficulty(GameSettings.Difficulty.HARD);
            notifyDifficultyChanged();
        } else if (code == KeyCode.DIGIT4 || code == KeyCode.NUMPAD4) {
            GameSettings.setDifficulty(GameSettings.Difficulty.NIGHTMARE);
            notifyDifficultyChanged();
        } else if (code == KeyCode.ENTER || code == KeyCode.SPACE) {
            executeOption();
        }
    }

    private void notifyDifficultyChanged() {
        if (onDifficultyChanged != null) {
            onDifficultyChanged.run();
        }
    }

    @Override
    public void handleMouseMoved(MouseEvent e) {
        double mx = e.getX();
        double my = e.getY();
        int count = getOptions().length;
        for (int i = 0; i < count; i++) {
            double btnY = ROW_START_Y + i * ROW_GAP;
            if (mx >= HIT_LEFT && mx <= HIT_RIGHT && my >= btnY && my <= btnY + ROW_H) {
                selectedIndex = i;
                break;
            }
        }
    }

    @Override
    public void handleMouseClicked(MouseEvent e) {
        double mx = e.getX();
        double my = e.getY();
        int count = getOptions().length;
        for (int i = 0; i < count; i++) {
            double btnY = ROW_START_Y + i * ROW_GAP;
            if (mx >= HIT_LEFT && mx <= HIT_RIGHT && my >= btnY && my <= btnY + ROW_H) {
                selectedIndex = i;
                if (i == 1) {
                    if (mx < CENTER_X) gsm.setVolumePercent(gsm.getVolumePercent() - 10);
                    else gsm.setVolumePercent(gsm.getVolumePercent() + 10);
                } else if (i == 2) {
                    GameSettings.shiftDifficulty(mx < CENTER_X ? -1 : 1);
                    notifyDifficultyChanged();
                } else {
                    executeOption();
                }
                break;
            }
        }
    }

    private void executeOption() {
        if (selectedIndex == 0) {
            gsm.setState(previousPlayingState);
        } else if (selectedIndex == 2) {
            GameSettings.cycleDifficulty();
            notifyDifficultyChanged();
        } else if (selectedIndex == 3) {
            gsm.setState(gsm.createMainMenuState());
        }
    }

    @Override
    public void update(double deltaTime) {
        animTime += deltaTime;
    }

    @Override
    public void render(GraphicsContext gc) {
        if (previousPlayingState != null) {
            previousPlayingState.render(gc);
        }

        gc.setFill(Color.rgb(4, 6, 14, 0.84));
        gc.fillRect(0, 0, 1280, 720);

        double pulse = 0.88 + 0.12 * Math.sin(animTime * 2.4);
        RadialGradient leftGlow = new RadialGradient(
                0, 0, 220, 360, 380, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.rgb(220, 38, 38, 0.30 * pulse)),
                new Stop(1.0, Color.TRANSPARENT)
        );
        gc.setFill(leftGlow);
        gc.fillRect(0, 0, 640, 720);

        RadialGradient rightGlow = new RadialGradient(
                0, 0, 1060, 360, 380, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.rgb(245, 158, 11, 0.30 * pulse)),
                new Stop(1.0, Color.TRANSPARENT)
        );
        gc.setFill(rightGlow);
        gc.fillRect(640, 0, 640, 720);

        renderPauseFloatingFormulas(gc, true);
        renderOrnatePausePanel(gc);
        renderPauseFloatingFormulas(gc, false);

        renderPauseHeader(gc);
        renderPauseOptions(gc);
        renderPauseFooter(gc);
    }

    private void renderPauseFloatingFormulas(GraphicsContext gc, boolean outerArea) {
        gc.setTextAlign(TextAlignment.LEFT);
        for (int i = 0; i < PAUSE_FORMULAS.length; i++) {
            double speed = 0.095 + (i % 4) * 0.025;
            double cycle = (animTime * speed + i * 0.17) % 1.0;

            double baseX;
            double fy;
            if (outerArea) {
                baseX = (i % 2 == 0)
                        ? (24 + ((i * 43) % 210))
                        : (1005 + ((i * 47) % 210));
                fy = 685 - cycle * 645;
            } else {
                baseX = (i % 2 == 0)
                        ? (PANEL_X + 18 + ((i * 31) % 135))
                        : (PANEL_X + PANEL_W - 210 + ((i * 29) % 135));
                fy = (PANEL_Y + PANEL_H - 22) - cycle * (PANEL_H - 46);
            }

            double bounceX = Math.sin(animTime * (1.5 + (i % 3) * 0.35) + i * 1.2) * (outerArea ? 15.0 : 8.0);
            double bounceY = Math.cos(animTime * (1.9 + (i % 4) * 0.3) + i) * (outerArea ? 8.0 : 4.5);

            double fade = Math.sin(cycle * Math.PI);
            double alpha = (outerArea ? 0.22 : 0.12) + (outerArea ? 0.34 : 0.18) * fade;

            gc.setFont(Font.font("Consolas", FontWeight.BOLD, FontPosture.ITALIC, outerArea ? (13 + (i % 2) * 2) : 12));
            if (i % 3 == 0) {
                gc.setFill(Color.rgb(253, 224, 71, alpha));
            } else if (i % 3 == 1) {
                gc.setFill(Color.rgb(248, 113, 113, alpha));
            } else {
                gc.setFill(Color.rgb(125, 211, 252, alpha));
            }
            gc.fillText(PAUSE_FORMULAS[i], baseX + bounceX, fy + bounceY);
        }
    }

    private void renderOrnatePausePanel(GraphicsContext gc) {
        LinearGradient panelBg = new LinearGradient(
                0, PANEL_Y, 0, PANEL_Y + PANEL_H, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.rgb(10, 14, 26, 0.94)),
                new Stop(0.5, Color.rgb(6, 9, 18, 0.96)),
                new Stop(1.0, Color.rgb(10, 14, 26, 0.94))
        );
        gc.setFill(panelBg);
        gc.fillRect(PANEL_X, PANEL_Y, PANEL_W, PANEL_H);

        gc.setStroke(Color.rgb(251, 191, 36, 0.045));
        gc.setLineWidth(1.0);
        for (double x = PANEL_X + 20; x < PANEL_X + PANEL_W; x += 32) {
            gc.strokeLine(x, PANEL_Y + 8, x, PANEL_Y + PANEL_H - 8);
        }
        for (double y = PANEL_Y + 20; y < PANEL_Y + PANEL_H; y += 32) {
            gc.strokeLine(PANEL_X + 8, y, PANEL_X + PANEL_W - 8, y);
        }

        gc.setStroke(Color.rgb(253, 224, 71, 0.09));
        gc.setLineWidth(14);
        gc.strokeArc(475, 225, 330, 420, 0, 180, ArcType.OPEN);

        gc.setStroke(Color.rgb(220, 38, 38, 0.14));
        gc.setLineWidth(2.5);
        gc.strokeArc(466, 216, 348, 438, 0, 180, ArcType.OPEN);
        gc.strokeArc(484, 234, 312, 402, 0, 180, ArcType.OPEN);

        for (int deg = 24; deg <= 156; deg += 22) {
            double rad = Math.toRadians(deg);
            double hx = CENTER_X + 165 * Math.cos(rad);
            double hy = 435 - 210 * Math.sin(rad);
            gc.setFill(Color.rgb(254, 240, 138, 0.12));
            gc.fillOval(hx - 5, hy - 5, 10, 10);
        }

        gc.setStroke(Color.rgb(245, 158, 11, 0.55));
        gc.setLineWidth(2.0);
        gc.strokeRect(PANEL_X, PANEL_Y, PANEL_W, PANEL_H);

        gc.setStroke(Color.rgb(220, 38, 38, 0.45));
        gc.setLineWidth(1.2);
        gc.strokeRect(PANEL_X + 6, PANEL_Y + 6, PANEL_W - 12, PANEL_H - 12);

        drawCornerOrnament(gc, PANEL_X, PANEL_Y, 1, 1);
        drawCornerOrnament(gc, PANEL_X + PANEL_W, PANEL_Y, -1, 1);
        drawCornerOrnament(gc, PANEL_X, PANEL_Y + PANEL_H, 1, -1);
        drawCornerOrnament(gc, PANEL_X + PANEL_W, PANEL_Y + PANEL_H, -1, -1);
    }

    private void drawCornerOrnament(GraphicsContext gc, double x, double y, int dx, int dy) {
        gc.setStroke(Color.web("#FBBF24"));
        gc.setLineWidth(2.4);
        gc.strokeLine(x, y, x + dx * 34, y);
        gc.strokeLine(x, y, x, y + dy * 34);
        gc.strokeLine(x + dx * 9, y + dy * 9, x + dx * 22, y + dy * 9);
        gc.strokeLine(x + dx * 9, y + dy * 9, x + dx * 9, y + dy * 22);

        gc.setFill(Color.web("#EF4444"));
        gc.fillPolygon(
                new double[]{x + dx * 9, x + dx * 14, x + dx * 9, x + dx * 4},
                new double[]{y + dy * 4, y + dy * 9, y + dy * 14, y + dy * 9},
                4
        );
    }

    private void renderPauseHeader(GraphicsContext gc) {
        gc.setFill(Color.rgb(127, 29, 29, 0.85));
        gc.fillRoundRect(480, 130, 320, 22, 11, 11);
        gc.setStroke(Color.web("#FBBF24"));
        gc.setLineWidth(1.1);
        gc.strokeRoundRect(480, 130, 320, 22, 11, 11);

        gc.setTextAlign(TextAlignment.CENTER);
        gc.setFill(Color.web("#FEF08A"));
        gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, FontPosture.ITALIC, 11.5));
        gc.fillText("◆  HUSTLER • TẠM DỪNG TRÒ CHƠI  ◆", CENTER_X, 145);

        DropShadow titleShadow = new DropShadow();
        titleShadow.setColor(Color.rgb(0, 0, 0, 0.85));
        titleShadow.setRadius(5);
        titleShadow.setSpread(0.0);
        titleShadow.setOffsetY(2);

        gc.save();
        gc.setEffect(titleShadow);
        gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, FontPosture.ITALIC, 38));
        gc.setTextAlign(TextAlignment.CENTER);

        gc.setStroke(Color.web("#1C0A00"));
        gc.setLineWidth(2.2);
        gc.strokeText("TẠM DỪNG", CENTER_X, 204);

        LinearGradient titleGrad = new LinearGradient(
                500, 160, 780, 210, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.web("#FCA5A5")),
                new Stop(0.38, Color.web("#EF4444")),
                new Stop(0.65, Color.web("#FACC15")),
                new Stop(1.0, Color.web("#FEF08A"))
        );
        gc.setFill(titleGrad);
        gc.fillText("TẠM DỪNG", CENTER_X, 204);
        gc.restore();

        LinearGradient dividerGrad = new LinearGradient(
                360, 0, 920, 0, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.TRANSPARENT),
                new Stop(0.25, Color.rgb(245, 158, 11, 0.55)),
                new Stop(0.75, Color.rgb(245, 158, 11, 0.55)),
                new Stop(1.0, Color.TRANSPARENT)
        );
        gc.setFill(dividerGrad);
        gc.fillRect(360, 224, 560, 1.5);
    }

    private void renderPauseOptions(GraphicsContext gc) {
        DropShadow crispShadow = new DropShadow();
        crispShadow.setColor(Color.rgb(0, 0, 0, 0.85));
        crispShadow.setRadius(4);
        crispShadow.setSpread(0.0);
        crispShadow.setOffsetY(2);

        String[] options = getOptions();
        for (int i = 0; i < options.length; i++) {
            double btnY = ROW_START_Y + i * ROW_GAP;
            boolean isSelected = (i == selectedIndex);
            double textY = (i == 1 || i == 2) ? (btnY + 30) : (btnY + 36);

            if (isSelected) {
                LinearGradient barGrad = new LinearGradient(
                        330, 0, 950, 0, false, CycleMethod.NO_CYCLE,
                        new Stop(0.0, Color.TRANSPARENT),
                        new Stop(0.14, Color.rgb(185, 28, 28, 0.88)),
                        new Stop(0.50, Color.rgb(217, 119, 6, 0.95)),
                        new Stop(0.86, Color.rgb(185, 28, 28, 0.88)),
                        new Stop(1.0, Color.TRANSPARENT)
                );
                gc.setFill(barGrad);
                gc.fillRect(330, btnY + 2, 620, ROW_H - 4);

                double glintX = 390 + ((animTime * 200) % 500);
                LinearGradient glintGrad = new LinearGradient(
                        glintX - 55, 0, glintX + 55, 0, false, CycleMethod.NO_CYCLE,
                        new Stop(0.0, Color.TRANSPARENT),
                        new Stop(0.5, Color.rgb(255, 255, 255, 0.22)),
                        new Stop(1.0, Color.TRANSPARENT)
                );
                gc.setFill(glintGrad);
                gc.fillRect(350, btnY + 2, 580, ROW_H - 4);

                LinearGradient lineGrad = new LinearGradient(
                        345, 0, 935, 0, false, CycleMethod.NO_CYCLE,
                        new Stop(0.0, Color.TRANSPARENT),
                        new Stop(0.20, Color.web("#FEF08A")),
                        new Stop(0.80, Color.web("#F59E0B")),
                        new Stop(1.0, Color.TRANSPARENT)
                );
                gc.setFill(lineGrad);
                gc.fillRect(345, btnY + 2, 590, 2.0);
                gc.fillRect(345, btnY + ROW_H - 4, 590, 2.0);

                gc.setFill(Color.web("#FEF08A"));
                gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, FontPosture.ITALIC, 15));
                gc.setTextAlign(TextAlignment.CENTER);
                gc.fillText("◆ ▶", 402, btnY + 37);
                gc.fillText("◀ ◆", 878, btnY + 37);
            } else {
                LinearGradient idleGrad = new LinearGradient(
                        380, 0, 900, 0, false, CycleMethod.NO_CYCLE,
                        new Stop(0.0, Color.TRANSPARENT),
                        new Stop(0.18, Color.rgb(15, 23, 42, 0.72)),
                        new Stop(0.82, Color.rgb(15, 23, 42, 0.72)),
                        new Stop(1.0, Color.TRANSPARENT)
                );
                gc.setFill(idleGrad);
                gc.fillRect(380, btnY + 5, 520, ROW_H - 10);

                gc.setStroke(Color.rgb(245, 158, 11, 0.22));
                gc.setLineWidth(1.0);
                gc.strokeLine(430, btnY + ROW_H - 5, 850, btnY + ROW_H - 5);
            }

            gc.save();
            gc.setEffect(crispShadow);
            gc.setTextAlign(TextAlignment.CENTER);
            gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, FontPosture.ITALIC, isSelected ? 22 : 19.5));

            gc.setStroke(Color.web("#1C0A00"));
            gc.setLineWidth(1.6);
            gc.strokeText(options[i], CENTER_X, textY);

            LinearGradient labelGrad = isSelected
                    ? new LinearGradient(0, btnY, 0, btnY + 40, false, CycleMethod.NO_CYCLE,
                    new Stop(0, Color.web("#FFFFFF")),
                    new Stop(0.55, Color.web("#FEF08A")),
                    new Stop(1, Color.web("#F59E0B")))
                    : new LinearGradient(0, btnY, 0, btnY + 40, false, CycleMethod.NO_CYCLE,
                    new Stop(0, Color.web("#FDE68A")),
                    new Stop(0.60, Color.web("#F59E0B")),
                    new Stop(1, Color.web("#D97706")));
            gc.setFill(labelGrad);
            gc.fillText(options[i], CENTER_X, textY);
            gc.restore();

            if (i == 1) {
                double barW = 220;
                double barH = 5;
                double barX = CENTER_X - barW / 2.0;
                double barY = btnY + 42;
                double pct = Math.max(0, Math.min(100, gsm.getVolumePercent())) / 100.0;

                gc.setFill(Color.rgb(15, 23, 42, 0.9));
                gc.fillRoundRect(barX, barY, barW, barH, 3, 3);

                gc.setFill(isSelected ? Color.web("#FEF08A") : Color.web("#F59E0B"));
                gc.fillRoundRect(barX, barY, barW * pct, barH, 3, 3);
            } else if (i == 2) {
                double segW = 48;
                double segGap = 8;
                double totalW = 4 * segW + 3 * segGap;
                double startX = CENTER_X - totalW / 2.0;
                double barY = btnY + 42;
                int activeIdx = GameSettings.getCurrentBarIndex();
                Color[] segColors = {
                        Color.web("#22C55E"), Color.web("#38BDF8"), Color.web("#F59E0B"), Color.web("#EF4444")
                };
                for (int s = 0; s < 4; s++) {
                    gc.setFill(s <= activeIdx ? segColors[activeIdx] : Color.rgb(15, 23, 42, 0.9));
                    gc.fillRoundRect(startX + s * (segW + segGap), barY, segW, 5, 3, 3);
                }
            }
        }
    }

    private void renderPauseFooter(GraphicsContext gc) {
        gc.setTextAlign(TextAlignment.CENTER);
        gc.setFill(Color.web("#CBD5E1"));
        gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, 12.5));
        gc.fillText("◆  ↑ / ↓ chọn  •  ◀ / ▶ chỉnh âm lượng & độ khó  •  1–4 chọn nhanh độ khó  •  ESC quay lại  ◆", CENTER_X, 594);
    }

    @Override
    public void exit() {}
}
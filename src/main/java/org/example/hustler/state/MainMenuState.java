package org.example.hustler.state;

import javafx.application.Platform;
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

    private static final double MENU_CENTER_X = 640;
    private static final double MENU_START_Y = 238;
    private static final double MENU_HIT_W = 500;
    private static final double MENU_ROW_H = 74;
    private static final double MENU_GAP = 92;

    private static final String[] MATH_PHYSICS_FORMULAS = {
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
            "F(ω) = ∫ f(t)e⁻ⁱʷᵗ dt",
            "∀ε > 0, ∃δ > 0",
            "ΔS = ∫ dQ / T ≥ 0",
            "λ = h / p",
            "lim (1 + 1/n)ⁿ = e",
            "∮ F · dr = ∬ (∇×F) · dS",
            "O(n log n)"
    };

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
        double hitLeft = MENU_CENTER_X - MENU_HIT_W / 2.0;
        for (int i = 0; i < options.length; i++) {
            double by = MENU_START_Y + i * MENU_GAP;
            if (mx >= hitLeft && mx <= hitLeft + MENU_HIT_W && my >= by && my <= by + MENU_ROW_H) {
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

        double hitLeft = MENU_CENTER_X - MENU_HIT_W / 2.0;
        for (int i = 0; i < options.length; i++) {
            double by = MENU_START_Y + i * MENU_GAP;
            if (mx >= hitLeft && mx <= hitLeft + MENU_HIT_W && my >= by && my <= by + MENU_ROW_H) {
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
        renderAtmosphericBackdrop(gc);
        renderBlueprintAndParabolMotifs(gc);
        renderFloatingAcademicFormulas(gc);
        renderLeftHustStudentFront(gc);
        renderRightHustStudentBackLook(gc);
        renderCenterContrastVignette(gc);
        renderOrnateFrame(gc);
        renderHustlerTitleHeader(gc);
        renderMenuOptions(gc);
        renderFooterHint(gc);

        if (showInstructions) {
            renderInstructionsModal(gc);
        } else if (showSettings) {
            renderSettingsModal(gc);
        }
    }

    private void renderAtmosphericBackdrop(GraphicsContext gc) {
        LinearGradient baseBg = new LinearGradient(
                0, 0, 0, 720, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.web("#060811")),
                new Stop(0.5, Color.web("#0A0D18")),
                new Stop(1.0, Color.web("#05060C"))
        );
        gc.setFill(baseBg);
        gc.fillRect(0, 0, 1280, 720);

        double pulse = 0.88 + 0.12 * Math.sin(animTime * 2.4);

        RadialGradient leftAura = new RadialGradient(
                0, 0, 165, 385, 450, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.rgb(220, 38, 38, 0.46 * pulse)),
                new Stop(0.45, Color.rgb(127, 29, 29, 0.26 * pulse)),
                new Stop(0.78, Color.rgb(30, 58, 138, 0.14)),
                new Stop(1.0, Color.TRANSPARENT)
        );
        gc.setFill(leftAura);
        gc.fillRect(0, 0, 620, 720);

        RadialGradient rightAura = new RadialGradient(
                0, 0, 1115, 385, 450, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.rgb(245, 158, 11, 0.42 * pulse)),
                new Stop(0.42, Color.rgb(185, 28, 28, 0.28 * pulse)),
                new Stop(0.78, Color.rgb(120, 53, 15, 0.14)),
                new Stop(1.0, Color.TRANSPARENT)
        );
        gc.setFill(rightAura);
        gc.fillRect(660, 0, 620, 720);
    }

    private void renderBlueprintAndParabolMotifs(GraphicsContext gc) {
        gc.setStroke(Color.rgb(251, 191, 36, 0.045));
        gc.setLineWidth(1.0);
        for (int x = 0; x <= 1280; x += 40) {
            gc.strokeLine(x, 20, x, 700);
        }
        for (int y = 40; y <= 680; y += 40) {
            gc.strokeLine(0, y, 1280, y);
        }

        gc.setStroke(Color.rgb(56, 189, 248, 0.06));
        for (int x = 160; x < 1280; x += 160) {
            gc.strokeLine(x, 20, x, 700);
        }
        for (int y = 160; y < 720; y += 160) {
            gc.strokeLine(0, y, 1280, y);
        }

        gc.setStroke(Color.rgb(56, 189, 248, 0.14));
        gc.setLineWidth(1.5);
        for (int x = 24; x < 1256; x += 8) {
            double y1 = 195 + Math.sin(x * 0.015 + animTime * 2.2) * 16;
            double y2 = 195 + Math.sin((x + 8) * 0.015 + animTime * 2.2) * 16;
            gc.strokeLine(x, y1, x + 8, y2);

            double by1 = 625 + Math.cos(x * 0.014 - animTime * 1.9) * 14;
            double by2 = 625 + Math.cos((x + 8) * 0.014 - animTime * 1.9) * 14;
            gc.strokeLine(x, by1, x + 8, by2);
        }

        gc.setStroke(Color.rgb(251, 191, 36, 0.09));
        gc.setLineWidth(1.5);
        gc.strokeOval(360, 130, 560, 560);
        gc.strokeOval(410, 180, 460, 460);

        gc.save();
        gc.translate(640, 410);
        gc.rotate(28 + animTime * 6);
        gc.setStroke(Color.rgb(248, 113, 113, 0.11));
        gc.strokeOval(-290, -95, 580, 190);
        gc.rotate(-56 - animTime * 12);
        gc.setStroke(Color.rgb(56, 189, 248, 0.11));
        gc.strokeOval(-290, -95, 580, 190);
        gc.restore();

        gc.setStroke(Color.rgb(253, 224, 71, 0.14));
        gc.setLineWidth(18);
        gc.strokeArc(435, 195, 410, 560, 0, 180, ArcType.OPEN);

        gc.setStroke(Color.rgb(220, 38, 38, 0.18));
        gc.setLineWidth(4);
        gc.strokeArc(424, 184, 432, 582, 0, 180, ArcType.OPEN);
        gc.strokeArc(446, 206, 388, 538, 0, 180, ArcType.OPEN);

        double cx = 640;
        double cy = 475;
        double rx = 205;
        double ry = 280;
        for (int deg = 18; deg <= 162; deg += 16) {
            double rad = Math.toRadians(deg);
            double hx = cx + rx * Math.cos(rad);
            double hy = cy - ry * Math.sin(rad);
            gc.setFill(Color.rgb(254, 240, 138, 0.16));
            gc.fillOval(hx - 7, hy - 7, 14, 14);
            gc.setStroke(Color.rgb(245, 158, 11, 0.28));
            gc.setLineWidth(1.2);
            gc.strokeOval(hx - 7, hy - 7, 14, 14);
        }
    }

    private void renderFloatingAcademicFormulas(GraphicsContext gc) {
        gc.setTextAlign(TextAlignment.LEFT);
        for (int i = 0; i < MATH_PHYSICS_FORMULAS.length; i++) {
            double speed = 0.085 + (i % 4) * 0.022;
            double cycle = (animTime * speed + i * 0.19) % 1.0;

            double baseX = (i % 2 == 0)
                    ? (32 + ((i * 67) % 345))
                    : (870 + ((i * 73) % 345));
            double bounceX = Math.sin(animTime * (1.4 + (i % 3) * 0.4) + i * 1.3) * 18.0;
            double bounceY = Math.cos(animTime * (1.8 + (i % 4) * 0.3) + i) * 9.0;

            double fx = baseX + bounceX;
            double fy = 668 - cycle * 610 + bounceY;

            double fade = Math.sin(cycle * Math.PI);
            double alpha = 0.18 + 0.34 * fade;

            gc.setFont(Font.font("Consolas", FontWeight.BOLD, FontPosture.ITALIC, 13 + (i % 3) * 2));
            if (i % 3 == 0) {
                gc.setFill(Color.rgb(253, 224, 71, alpha));
            } else if (i % 3 == 1) {
                gc.setFill(Color.rgb(248, 113, 113, alpha));
            } else {
                gc.setFill(Color.rgb(125, 211, 252, alpha));
            }
            gc.fillText(MATH_PHYSICS_FORMULAS[i], fx, fy);
        }
    }

    private void renderLeftHustStudentFront(GraphicsContext gc) {
        double bob = Math.sin(animTime * 2.1) * 3.5;
        double baseX = 28;
        double baseY = 148 + bob;

        gc.save();
        gc.translate(baseX + 145, baseY + 185);
        gc.rotate(animTime * 11);
        gc.setStroke(Color.rgb(239, 68, 68, 0.28));
        gc.setLineWidth(1.8);
        gc.strokeOval(-128, -128, 256, 256);
        gc.setStroke(Color.rgb(250, 204, 21, 0.20));
        gc.strokeRect(-90, -90, 180, 180);
        gc.restore();

        LinearGradient hustRedBody = new LinearGradient(
                baseX, baseY + 215, baseX + 270, baseY + 545, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.web("#B91C1C")),
                new Stop(0.55, Color.web("#991B1B")),
                new Stop(1.0, Color.web("#7F1D1D"))
        );
        gc.setFill(hustRedBody);
        gc.fillPolygon(
                new double[]{baseX + 26, baseX + 75, baseX + 215, baseX + 264, baseX + 286, baseX + 236, baseX + 54, baseX + 4},
                new double[]{baseY + 250, baseY + 224, baseY + 224, baseY + 250, baseY + 545, baseY + 545, baseY + 545, baseY + 545},
                8
        );

        gc.setFill(Color.rgb(69, 10, 10, 0.34));
        gc.fillPolygon(
                new double[]{baseX + 26, baseX + 64, baseX + 54, baseX + 4},
                new double[]{baseY + 250, baseY + 325, baseY + 545, baseY + 545},
                4
        );
        gc.fillPolygon(
                new double[]{baseX + 264, baseX + 226, baseX + 236, baseX + 286},
                new double[]{baseY + 250, baseY + 325, baseY + 545, baseY + 545},
                4
        );

        gc.setStroke(Color.web("#F8FAFC"));
        gc.setLineWidth(2.6);
        drawQuadCurve(gc, baseX + 102, baseY + 225, baseX + 76, baseY + 268, baseX + 58, baseY + 332);
        drawQuadCurve(gc, baseX + 188, baseY + 225, baseX + 214, baseY + 268, baseX + 232, baseY + 332);

        gc.setFill(Color.web("#F8FAFC"));
        gc.fillPolygon(
                new double[]{baseX + 114, baseX + 176, baseX + 145},
                new double[]{baseY + 224, baseY + 224, baseY + 266},
                3
        );

        gc.setStroke(Color.web("#450A0A"));
        gc.setLineWidth(3.0);
        gc.strokeLine(baseX + 145, baseY + 264, baseX + 145, baseY + 545);
        gc.setFill(Color.web("#CBD5E1"));
        gc.fillRect(baseX + 142, baseY + 266, 6, 11);

        gc.setStroke(Color.web("#0F172A"));
        gc.setLineWidth(2.6);
        gc.strokeLine(baseX + 123, baseY + 232, baseX + 120, baseY + 282);
        gc.strokeLine(baseX + 167, baseY + 232, baseX + 170, baseY + 282);
        gc.setFill(Color.web("#0F172A"));
        gc.fillOval(baseX + 117, baseY + 280, 6, 8);
        gc.fillOval(baseX + 167, baseY + 280, 6, 8);

        gc.setFill(Color.web("#F8FAFC"));
        gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, FontPosture.ITALIC, 16));
        gc.setTextAlign(TextAlignment.LEFT);
        gc.fillText("HUST", baseX + 164, baseY + 318);

        gc.setStroke(Color.web("#450A0A"));
        gc.setLineWidth(2.2);
        gc.strokeLine(baseX + 76, baseY + 425, baseX + 64, baseY + 492);
        gc.strokeLine(baseX + 214, baseY + 425, baseX + 226, baseY + 492);

        drawHustSleeveCrest(gc, baseX + 252, baseY + 356, 14);

        gc.setFill(Color.web("#881313"));
        gc.fillRoundRect(baseX + 56, baseY + 42, 178, 190, 74, 74);
        gc.setFill(Color.web("#450A0A"));
        gc.fillRoundRect(baseX + 74, baseY + 66, 142, 158, 58, 58);

        gc.setFill(Color.web("#FDE68A"));
        gc.fillPolygon(
                new double[]{baseX + 92, baseX + 198, baseX + 192, baseX + 145, baseX + 98},
                new double[]{baseY + 94, baseY + 94, baseY + 172, baseY + 198, baseY + 172},
                5
        );
        gc.setFill(Color.web("#0F172A"));
        gc.fillPolygon(
                new double[]{baseX + 82, baseX + 206, baseX + 198, baseX + 170, baseX + 145, baseX + 118, baseX + 90},
                new double[]{baseY + 104, baseY + 104, baseY + 134, baseY + 116, baseY + 138, baseY + 116, baseY + 134},
                7
        );

        gc.setStroke(Color.web("#E2E8F0"));
        gc.setLineWidth(2.6);
        gc.strokeRoundRect(baseX + 104, baseY + 132, 34, 20, 4, 4);
        gc.strokeRoundRect(baseX + 152, baseY + 132, 34, 20, 4, 4);
        gc.strokeLine(baseX + 138, baseY + 141, baseX + 152, baseY + 141);
        gc.setFill(Color.rgb(56, 189, 248, 0.32));
        gc.fillRect(baseX + 106, baseY + 134, 30, 16);
        gc.fillRect(baseX + 154, baseY + 134, 30, 16);

        gc.setStroke(Color.web("#F8FAFC"));
        gc.setLineWidth(1.8);
        gc.strokeLine(baseX + 94, baseY + 154, baseX + 102, baseY + 162);
        gc.strokeLine(baseX + 196, baseY + 154, baseX + 188, baseY + 162);

        gc.setFill(Color.web("#F8FAFC"));
        gc.fillPolygon(
                new double[]{baseX + 100, baseX + 190, baseX + 182, baseX + 145, baseX + 108},
                new double[]{baseY + 156, baseY + 156, baseY + 190, baseY + 205, baseY + 190},
                5
        );
        gc.setStroke(Color.web("#CBD5E1"));
        gc.setLineWidth(1.4);
        gc.strokePolygon(
                new double[]{baseX + 100, baseX + 190, baseX + 182, baseX + 145, baseX + 108},
                new double[]{baseY + 156, baseY + 156, baseY + 190, baseY + 205, baseY + 190},
                5
        );
        gc.strokeLine(baseX + 106, baseY + 169, baseX + 184, baseY + 169);
        gc.strokeLine(baseX + 111, baseY + 181, baseX + 179, baseY + 181);
    }

    private void renderRightHustStudentBackLook(GraphicsContext gc) {
        double bob = Math.cos(animTime * 2.1) * 3.5;
        double baseX = 965;
        double baseY = 152 + bob;

        gc.save();
        gc.translate(baseX + 150, baseY + 195);
        gc.rotate(-animTime * 11);
        gc.setStroke(Color.rgb(250, 204, 21, 0.26));
        gc.setLineWidth(1.8);
        gc.strokeOval(-128, -128, 256, 256);
        gc.setStroke(Color.rgb(239, 68, 68, 0.22));
        gc.strokeRect(-90, -90, 180, 180);
        gc.restore();

        LinearGradient backCoatGrad = new LinearGradient(
                baseX + 20, baseY + 215, baseX + 275, baseY + 545, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.web("#B91C1C")),
                new Stop(0.50, Color.web("#991B1B")),
                new Stop(1.0, Color.web("#6B1414"))
        );
        gc.setFill(backCoatGrad);
        gc.fillPolygon(
                new double[]{baseX + 34, baseX + 82, baseX + 218, baseX + 266, baseX + 282, baseX + 236, baseX + 58, baseX + 14},
                new double[]{baseY + 248, baseY + 220, baseY + 222, baseY + 250, baseY + 542, baseY + 542, baseY + 542, baseY + 542},
                8
        );

        gc.setFill(Color.web("#7F1D1D"));
        gc.fillPolygon(
                new double[]{baseX + 34, baseX + 66, baseX + 56, baseX + 14},
                new double[]{baseY + 248, baseY + 340, baseY + 465, baseY + 420},
                4
        );
        gc.setStroke(Color.web("#450A0A"));
        gc.setLineWidth(2.2);
        gc.strokeLine(baseX + 56, baseY + 435, baseX + 74, baseY + 492);

        gc.setStroke(Color.web("#F8FAFC"));
        gc.setLineWidth(2.6);
        drawQuadCurve(gc, baseX + 104, baseY + 224, baseX + 76, baseY + 268, baseX + 58, baseY + 334);
        drawQuadCurve(gc, baseX + 194, baseY + 224, baseX + 218, baseY + 268, baseX + 236, baseY + 334);

        drawHustSleeveCrest(gc, baseX + 36, baseY + 344, -14);

        gc.setFill(Color.rgb(248, 250, 252, 0.88));
        gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, FontPosture.ITALIC, 13));
        gc.setTextAlign(TextAlignment.CENTER);
        gc.fillText("HUST", baseX + 150, baseY + 318);

        gc.setFill(Color.web("#0F172A"));
        gc.fillPolygon(
                new double[]{baseX + 196, baseX + 224, baseX + 246, baseX + 218},
                new double[]{baseY + 222, baseY + 226, baseY + 415, baseY + 415},
                4
        );
        gc.setFill(Color.web("#1E293B"));
        gc.fillRoundRect(baseX + 178, baseY + 330, 108, 175, 22, 22);
        gc.setStroke(Color.web("#334155"));
        gc.setLineWidth(2.0);
        gc.strokeRoundRect(baseX + 178, baseY + 330, 108, 175, 22, 22);
        gc.setFill(Color.web("#0F172A"));
        gc.fillRoundRect(baseX + 192, baseY + 392, 82, 92, 14, 14);

        LinearGradient hoodShellGrad = new LinearGradient(
                baseX + 68, baseY + 52, baseX + 218, baseY + 232, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.web("#B91C1C")),
                new Stop(0.55, Color.web("#991B1B")),
                new Stop(1.0, Color.web("#7F1D1D"))
        );
        gc.setFill(hoodShellGrad);
        gc.fillPolygon(
                new double[]{
                        baseX + 76,
                        baseX + 114,
                        baseX + 176,
                        baseX + 214,
                        baseX + 218,
                        baseX + 206,
                        baseX + 92,
                        baseX + 74
                },
                new double[]{
                        baseY + 90,
                        baseY + 54,
                        baseY + 54,
                        baseY + 96,
                        baseY + 176,
                        baseY + 232,
                        baseY + 232,
                        baseY + 168
                },
                8
        );

        gc.setStroke(Color.web("#450A0A"));
        gc.setLineWidth(2.2);
        drawQuadCurve(gc, baseX + 160, baseY + 55, baseX + 194, baseY + 125, baseX + 186, baseY + 228);

        gc.setFill(Color.web("#450A0A"));
        gc.fillPolygon(
                new double[]{baseX + 76, baseX + 128, baseX + 132, baseX + 104, baseX + 78},
                new double[]{baseY + 90, baseY + 86, baseY + 198, baseY + 214, baseY + 172},
                5
        );
        gc.setStroke(Color.web("#DC2626"));
        gc.setLineWidth(3.0);
        drawQuadCurve(gc, baseX + 77, baseY + 90, baseX + 68, baseY + 134, baseX + 82, baseY + 184);

        gc.setFill(Color.web("#FDE68A"));
        gc.fillPolygon(
                new double[]{baseX + 84, baseX + 130, baseX + 128, baseX + 106, baseX + 86},
                new double[]{baseY + 106, baseY + 106, baseY + 184, baseY + 198, baseY + 172},
                5
        );

        gc.setFill(Color.web("#0F172A"));
        gc.fillPolygon(
                new double[]{baseX + 80, baseX + 128, baseX + 124, baseX + 104, baseX + 84},
                new double[]{baseY + 96, baseY + 94, baseY + 124, baseY + 114, baseY + 126},
                5
        );

        gc.setFill(Color.web("#F8FAFC"));
        gc.fillPolygon(
                new double[]{baseX + 84, baseX + 128, baseX + 125, baseX + 105, baseX + 86},
                new double[]{baseY + 150, baseY + 153, baseY + 186, baseY + 198, baseY + 172},
                5
        );
        gc.setStroke(Color.web("#CBD5E1"));
        gc.setLineWidth(1.3);
        gc.strokePolygon(
                new double[]{baseX + 84, baseX + 128, baseX + 125, baseX + 105, baseX + 86},
                new double[]{baseY + 150, baseY + 153, baseY + 186, baseY + 198, baseY + 172},
                5
        );
        gc.strokeLine(baseX + 88, baseY + 164, baseX + 124, baseY + 166);

        gc.setFill(Color.WHITE);
        gc.fillPolygon(
                new double[]{baseX + 92, baseX + 118, baseX + 115, baseX + 94},
                new double[]{baseY + 132, baseY + 134, baseY + 144, baseY + 142},
                4
        );
        gc.setFill(Color.web("#0F172A"));
        gc.fillOval(baseX + 97, baseY + 133, 10, 10);
        gc.setFill(Color.web("#38BDF8"));
        gc.fillOval(baseX + 99, baseY + 135, 4, 4);

        gc.setStroke(Color.web("#E2E8F0"));
        gc.setLineWidth(2.3);
        gc.strokeRoundRect(baseX + 89, baseY + 128, 32, 19, 4, 4);
        gc.strokeLine(baseX + 121, baseY + 136, baseX + 130, baseY + 140);

        gc.setStroke(Color.web("#450A0A"));
        gc.setLineWidth(2.4);
        drawQuadCurve(gc, baseX + 88, baseY + 224, baseX + 148, baseY + 240, baseX + 210, baseY + 224);
    }

    private void drawQuadCurve(GraphicsContext gc, double x0, double y0, double cpx, double cpy, double x1, double y1) {
        gc.beginPath();
        gc.moveTo(x0, y0);
        gc.quadraticCurveTo(cpx, cpy, x1, y1);
        gc.stroke();
    }

    private void drawHustSleeveCrest(GraphicsContext gc, double cx, double cy, double angleDeg) {
        double r = 21.0;
        gc.save();
        gc.translate(cx, cy);
        gc.rotate(angleDeg);

        gc.setStroke(Color.web("#F8FAFC"));
        gc.setLineWidth(2.0);
        gc.strokeOval(-r, -r, r * 2, r * 2);

        gc.setLineWidth(1.1);
        gc.strokeOval(-r * 0.74, -r * 0.74, r * 1.48, r * 1.48);

        gc.setFill(Color.web("#F8FAFC"));
        gc.fillRect(-r * 0.32, -r * 0.36, r * 0.22, r * 0.72);
        gc.fillRect(r * 0.10, -r * 0.36, r * 0.22, r * 0.72);
        gc.fillRect(-r * 0.32, -r * 0.06, r * 0.64, r * 0.16);

        gc.restore();
    }

    private void renderCenterContrastVignette(GraphicsContext gc) {
        LinearGradient centerMask = new LinearGradient(
                0, 0, 1, 0, true, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.TRANSPARENT),
                new Stop(0.24, Color.rgb(6, 8, 17, 0.76)),
                new Stop(0.50, Color.rgb(6, 8, 17, 0.86)),
                new Stop(0.76, Color.rgb(6, 8, 17, 0.76)),
                new Stop(1.0, Color.TRANSPARENT)
        );
        gc.setFill(centerMask);
        gc.fillRect(0, 0, 1280, 720);
    }

    private void renderOrnateFrame(GraphicsContext gc) {
        gc.setStroke(Color.rgb(245, 158, 11, 0.30));
        gc.setLineWidth(1.6);
        gc.strokeRect(20, 20, 1240, 680);
        gc.setStroke(Color.rgb(220, 38, 38, 0.24));
        gc.strokeRect(26, 26, 1228, 668);

        drawCornerOrnament(gc, 20, 20, 1, 1);
        drawCornerOrnament(gc, 1260, 20, -1, 1);
        drawCornerOrnament(gc, 20, 700, 1, -1);
        drawCornerOrnament(gc, 1260, 700, -1, -1);
    }

    private void drawCornerOrnament(GraphicsContext gc, double x, double y, int dx, int dy) {
        gc.setStroke(Color.web("#FBBF24"));
        gc.setLineWidth(2.5);
        gc.strokeLine(x, y, x + dx * 42, y);
        gc.strokeLine(x, y, x, y + dy * 42);
        gc.strokeLine(x + dx * 10, y + dy * 10, x + dx * 28, y + dy * 10);
        gc.strokeLine(x + dx * 10, y + dy * 10, x + dx * 10, y + dy * 28);

        gc.setFill(Color.web("#EF4444"));
        gc.fillPolygon(
                new double[]{x + dx * 10, x + dx * 16, x + dx * 10, x + dx * 4},
                new double[]{y + dy * 4, y + dy * 10, y + dy * 16, y + dy * 10},
                4
        );
    }

    private void renderHustlerTitleHeader(GraphicsContext gc) {
        gc.setFill(Color.rgb(127, 29, 29, 0.85));
        gc.fillRoundRect(455, 44, 370, 24, 12, 12);
        gc.setStroke(Color.web("#FBBF24"));
        gc.setLineWidth(1.2);
        gc.strokeRoundRect(455, 44, 370, 24, 12, 12);

        gc.setTextAlign(TextAlignment.CENTER);
        gc.setFill(Color.web("#FEF08A"));
        gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, FontPosture.ITALIC, 11.5));
        gc.fillText("◆  ĐẠI HỌC BÁCH KHOA HÀ NỘI  •  EST. 1956  ◆", MENU_CENTER_X, 60);

        DropShadow titleShadow = new DropShadow();
        titleShadow.setColor(Color.rgb(245, 158, 11, 0.55));
        titleShadow.setRadius(10);
        titleShadow.setSpread(0.08);
        titleShadow.setOffsetY(2);

        gc.save();
        gc.setEffect(titleShadow);
        gc.setFont(Font.font("Times New Roman", FontWeight.BOLD, FontPosture.ITALIC, 76));
        gc.setTextAlign(TextAlignment.CENTER);

        gc.setStroke(Color.web("#1C0A00"));
        gc.setLineWidth(4.5);
        gc.strokeText("HUSTler", MENU_CENTER_X, 138);

        gc.setStroke(Color.web("#FACC15"));
        gc.setLineWidth(1.2);
        gc.strokeText("HUSTler", MENU_CENTER_X, 138);

        LinearGradient titleGrad = new LinearGradient(
                490, 75, 790, 145, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.web("#FCA5A5")),
                new Stop(0.35, Color.web("#EF4444")),
                new Stop(0.58, Color.web("#FACC15")),
                new Stop(1.0, Color.web("#FEF08A"))
        );
        gc.setFill(titleGrad);
        gc.fillText("HUSTler", MENU_CENTER_X, 138);
        gc.restore();

        LinearGradient subBar = new LinearGradient(
                360, 0, 920, 0, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.TRANSPARENT),
                new Stop(0.2, Color.rgb(153, 27, 27, 0.72)),
                new Stop(0.8, Color.rgb(153, 27, 27, 0.72)),
                new Stop(1.0, Color.TRANSPARENT)
        );
        gc.setFill(subBar);
        gc.fillRect(360, 156, 560, 28);

        gc.setFill(Color.web("#FDE68A"));
        gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, FontPosture.ITALIC, 14.5));
        gc.setTextAlign(TextAlignment.CENTER);
        gc.fillText("MẬT MÃ BÁCH KHOA & KỲ THI TỬ THẦN", MENU_CENTER_X, 175);
    }

    private void renderMenuOptions(GraphicsContext gc) {
        DropShadow crispShadow = new DropShadow();
        crispShadow.setColor(Color.rgb(0, 0, 0, 0.85));
        crispShadow.setRadius(4);
        crispShadow.setSpread(0.0);
        crispShadow.setOffsetY(2);

        for (int i = 0; i < options.length; i++) {
            double by = MENU_START_Y + i * MENU_GAP;
            boolean selected = (i == selectedIndex);
            double centerY = selected ? (by + 35) : (by + 41);

            if (selected) {
                LinearGradient barGrad = new LinearGradient(
                        310, 0, 970, 0, false, CycleMethod.NO_CYCLE,
                        new Stop(0.0, Color.TRANSPARENT),
                        new Stop(0.15, Color.rgb(185, 28, 28, 0.85)),
                        new Stop(0.50, Color.rgb(217, 119, 6, 0.94)),
                        new Stop(0.85, Color.rgb(185, 28, 28, 0.85)),
                        new Stop(1.0, Color.TRANSPARENT)
                );
                gc.setFill(barGrad);
                gc.fillRect(310, by + 2, 660, 68);

                double glintX = 380 + ((animTime * 220) % 520);
                LinearGradient glintGrad = new LinearGradient(
                        glintX - 60, 0, glintX + 60, 0, false, CycleMethod.NO_CYCLE,
                        new Stop(0.0, Color.TRANSPARENT),
                        new Stop(0.5, Color.rgb(255, 255, 255, 0.22)),
                        new Stop(1.0, Color.TRANSPARENT)
                );
                gc.setFill(glintGrad);
                gc.fillRect(340, by + 2, 600, 68);

                LinearGradient lineGrad = new LinearGradient(
                        330, 0, 950, 0, false, CycleMethod.NO_CYCLE,
                        new Stop(0.0, Color.TRANSPARENT),
                        new Stop(0.22, Color.web("#FEF08A")),
                        new Stop(0.78, Color.web("#F59E0B")),
                        new Stop(1.0, Color.TRANSPARENT)
                );
                gc.setFill(lineGrad);
                gc.fillRect(330, by + 2, 620, 2.0);
                gc.fillRect(330, by + 68, 620, 2.0);

                gc.setFill(Color.web("#FEF08A"));
                gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, FontPosture.ITALIC, 16));
                gc.setTextAlign(TextAlignment.CENTER);
                gc.fillText("◆ ▶", 412, centerY - 1);
                gc.fillText("◀ ◆", 868, centerY - 1);
            } else {
                LinearGradient idleGrad = new LinearGradient(
                        370, 0, 910, 0, false, CycleMethod.NO_CYCLE,
                        new Stop(0.0, Color.TRANSPARENT),
                        new Stop(0.20, Color.rgb(15, 23, 42, 0.65)),
                        new Stop(0.80, Color.rgb(15, 23, 42, 0.65)),
                        new Stop(1.0, Color.TRANSPARENT)
                );
                gc.setFill(idleGrad);
                gc.fillRect(370, by + 8, 540, 52);

                gc.setStroke(Color.rgb(245, 158, 11, 0.18));
                gc.setLineWidth(1.0);
                gc.strokeLine(430, by + 60, 850, by + 60);
            }

            gc.save();
            gc.setEffect(crispShadow);
            gc.setTextAlign(TextAlignment.CENTER);
            gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, FontPosture.ITALIC, selected ? 28 : 24));

            gc.setStroke(Color.web("#1C0A00"));
            gc.setLineWidth(1.8);
            gc.strokeText(options[i], MENU_CENTER_X, centerY);

            LinearGradient labelGrad = selected
                    ? new LinearGradient(0, by, 0, by + 40, false, CycleMethod.NO_CYCLE,
                    new Stop(0, Color.web("#FFFFFF")),
                    new Stop(0.55, Color.web("#FEF08A")),
                    new Stop(1, Color.web("#F59E0B")))
                    : new LinearGradient(0, by, 0, by + 40, false, CycleMethod.NO_CYCLE,
                    new Stop(0, Color.web("#FDE68A")),
                    new Stop(0.60, Color.web("#F59E0B")),
                    new Stop(1, Color.web("#D97706")));
            gc.setFill(labelGrad);
            gc.fillText(options[i], MENU_CENTER_X, centerY);
            gc.restore();

            if (selected) {
                gc.setTextAlign(TextAlignment.CENTER);
                gc.setFill(Color.web("#FFFBEB"));
                gc.setFont(Font.font("Segoe UI", FontWeight.SEMI_BOLD, FontPosture.ITALIC, 13));
                gc.fillText(subLabels[i], MENU_CENTER_X, by + 58);
            }
        }
    }

    private void renderFooterHint(GraphicsContext gc) {
        gc.setTextAlign(TextAlignment.CENTER);
        gc.setFill(Color.web("#CBD5E1"));
        gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, FontPosture.ITALIC, 13));
        gc.fillText("◆  Dùng chuột hoặc phím ↑ / ↓ và ENTER để chọn  ◆", MENU_CENTER_X, 668);
    }

    private void renderSubModalOrnateShell(GraphicsContext gc, double px, double py, double pw, double ph,
                                           String badgeText, String titleText, double titleY) {
        gc.setFill(Color.rgb(4, 6, 14, 0.85));
        gc.fillRect(0, 0, 1280, 720);

        double pulse = 0.88 + 0.12 * Math.sin(animTime * 2.4);
        RadialGradient leftGlow = new RadialGradient(
                0, 0, 210, 360, 390, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.rgb(220, 38, 38, 0.30 * pulse)),
                new Stop(1.0, Color.TRANSPARENT)
        );
        gc.setFill(leftGlow);
        gc.fillRect(0, 0, 640, 720);

        RadialGradient rightGlow = new RadialGradient(
                0, 0, 1070, 360, 390, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.rgb(245, 158, 11, 0.30 * pulse)),
                new Stop(1.0, Color.TRANSPARENT)
        );
        gc.setFill(rightGlow);
        gc.fillRect(640, 0, 640, 720);

        gc.setTextAlign(TextAlignment.LEFT);
        for (int i = 0; i < 12; i++) {
            double speed = 0.09 + (i % 4) * 0.024;
            double cycle = (animTime * speed + i * 0.18) % 1.0;
            double baseX = (i % 2 == 0)
                    ? (22 + ((i * 37) % Math.max(80, (int) (px - 95))))
                    : (px + pw + 18 + ((i * 41) % Math.max(80, (int) (1260 - px - pw - 110))));
            double bounceX = Math.sin(animTime * (1.5 + (i % 3) * 0.35) + i) * 12.0;
            double fy = 685 - cycle * 645;
            double alpha = 0.20 + 0.32 * Math.sin(cycle * Math.PI);

            gc.setFont(Font.font("Consolas", FontWeight.BOLD, FontPosture.ITALIC, 12.5));
            gc.setFill(i % 2 == 0 ? Color.rgb(253, 224, 71, alpha) : Color.rgb(248, 113, 113, alpha));
            gc.fillText(MATH_PHYSICS_FORMULAS[i], baseX + bounceX, fy);
        }

        LinearGradient panelBg = new LinearGradient(
                0, py, 0, py + ph, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.rgb(10, 14, 26, 0.96)),
                new Stop(0.5, Color.rgb(6, 9, 18, 0.98)),
                new Stop(1.0, Color.rgb(10, 14, 26, 0.96))
        );
        gc.setFill(panelBg);
        gc.fillRect(px, py, pw, ph);

        gc.setStroke(Color.rgb(251, 191, 36, 0.045));
        gc.setLineWidth(1.0);
        for (double x = px + 24; x < px + pw; x += 34) {
            gc.strokeLine(x, py + 8, x, py + ph - 8);
        }
        for (double y = py + 24; y < py + ph; y += 34) {
            gc.strokeLine(px + 8, y, px + pw - 8, y);
        }

        double archW = 340;
        double archH = ph - 75;
        double archX = MENU_CENTER_X - archW / 2.0;
        double archY = py + 95;
        gc.setStroke(Color.rgb(253, 224, 71, 0.085));
        gc.setLineWidth(14);
        gc.strokeArc(archX, archY, archW, archH, 0, 180, ArcType.OPEN);

        gc.setStroke(Color.rgb(220, 38, 38, 0.14));
        gc.setLineWidth(2.4);
        gc.strokeArc(archX - 9, archY - 9, archW + 18, archH + 18, 0, 180, ArcType.OPEN);
        gc.strokeArc(archX + 9, archY + 9, archW - 18, archH - 18, 0, 180, ArcType.OPEN);

        double archCenterY = archY + archH / 2.0;
        for (int deg = 24; deg <= 156; deg += 22) {
            double rad = Math.toRadians(deg);
            double hx = MENU_CENTER_X + (archW / 2.0) * Math.cos(rad);
            double hy = archCenterY - (archH / 2.0) * Math.sin(rad);
            gc.setFill(Color.rgb(254, 240, 138, 0.12));
            gc.fillOval(hx - 5, hy - 5, 10, 10);
        }

        gc.setStroke(Color.rgb(245, 158, 11, 0.58));
        gc.setLineWidth(2.0);
        gc.strokeRect(px, py, pw, ph);

        gc.setStroke(Color.rgb(220, 38, 38, 0.45));
        gc.setLineWidth(1.2);
        gc.strokeRect(px + 6, py + 6, pw - 12, ph - 12);

        drawCornerOrnament(gc, px, py, 1, 1);
        drawCornerOrnament(gc, px + pw, py, -1, 1);
        drawCornerOrnament(gc, px, py + ph, 1, -1);
        drawCornerOrnament(gc, px + pw, py + ph, -1, -1);

        double badgeW = 350;
        gc.setFill(Color.rgb(127, 29, 29, 0.85));
        gc.fillRoundRect(MENU_CENTER_X - badgeW / 2.0, py + 18, badgeW, 22, 11, 11);
        gc.setStroke(Color.web("#FBBF24"));
        gc.setLineWidth(1.1);
        gc.strokeRoundRect(MENU_CENTER_X - badgeW / 2.0, py + 18, badgeW, 22, 11, 11);

        gc.setTextAlign(TextAlignment.CENTER);
        gc.setFill(Color.web("#FEF08A"));
        gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, FontPosture.ITALIC, 11.5));
        gc.fillText(badgeText, MENU_CENTER_X, py + 33);

        DropShadow titleShadow = new DropShadow();
        titleShadow.setColor(Color.rgb(0, 0, 0, 0.85));
        titleShadow.setRadius(5);
        titleShadow.setSpread(0.0);
        titleShadow.setOffsetY(2);

        gc.save();
        gc.setEffect(titleShadow);
        gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, FontPosture.ITALIC, 30));
        gc.setTextAlign(TextAlignment.CENTER);

        gc.setStroke(Color.web("#1C0A00"));
        gc.setLineWidth(2.0);
        gc.strokeText(titleText, MENU_CENTER_X, titleY);

        LinearGradient titleGrad = new LinearGradient(
                440, titleY - 30, 840, titleY + 6, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.web("#FCA5A5")),
                new Stop(0.38, Color.web("#EF4444")),
                new Stop(0.65, Color.web("#FACC15")),
                new Stop(1.0, Color.web("#FEF08A"))
        );
        gc.setFill(titleGrad);
        gc.fillText(titleText, MENU_CENTER_X, titleY);
        gc.restore();

        LinearGradient dividerGrad = new LinearGradient(
                px + 60, 0, px + pw - 60, 0, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.TRANSPARENT),
                new Stop(0.25, Color.rgb(245, 158, 11, 0.60)),
                new Stop(0.75, Color.rgb(245, 158, 11, 0.60)),
                new Stop(1.0, Color.TRANSPARENT)
        );
        gc.setFill(dividerGrad);
        gc.fillRect(px + 60, titleY + 16, pw - 120, 1.5);
    }

    private void renderInstructionsModal(GraphicsContext gc) {
        double px = 230;
        double py = 105;
        double pw = 820;
        double ph = 510;

        renderSubModalOrnateShell(
                gc, px, py, pw, ph,
                "◆  HUSTLER • CẨM NANG SINH VIÊN  ◆",
                "HƯỚNG DẪN ĐIỀU KHIỂN",
                186
        );

        String[][] controls = {
                {"A / D  hoặc  ◀ / ▶", "Chạy mượt mà trên mặt đất và điều hướng trên không"},
                {"SPACE", "Nhảy vượt chướng ngại vật (hỗ trợ Coyote Time)"},
                {"E", "Tương tác với NPC mở khóa chương truyện & Vào Cổng"},
                {"1 - 4  hoặc  ↑ / ↓ + ENTER", "Chọn phương án trả lời trong hộp thoại phân nhánh"},
                {"ESC", "Mở Menu tạm dừng & chỉnh âm lượng"}
        };

        double rowX = 265;
        double rowW = 750;
        double rowH = 44;

        for (int i = 0; i < controls.length; i++) {
            double rowY = 224 + i * 56;

            LinearGradient rowGrad = new LinearGradient(
                    rowX, 0, rowX + rowW, 0, false, CycleMethod.NO_CYCLE,
                    new Stop(0.0, Color.rgb(15, 23, 42, 0.88)),
                    new Stop(0.5, Color.rgb(30, 41, 59, 0.82)),
                    new Stop(1.0, Color.rgb(15, 23, 42, 0.88))
            );
            gc.setFill(rowGrad);
            gc.fillRoundRect(rowX, rowY, rowW, rowH, 10, 10);

            gc.setStroke(Color.rgb(245, 158, 11, 0.30));
            gc.setLineWidth(1.1);
            gc.strokeRoundRect(rowX, rowY, rowW, rowH, 10, 10);

            double badgeX = rowX + 12;
            double badgeW = 264;
            gc.setFill(Color.rgb(127, 29, 29, 0.72));
            gc.fillRoundRect(badgeX, rowY + 6, badgeW, rowH - 12, 7, 7);
            gc.setStroke(Color.rgb(251, 191, 36, 0.55));
            gc.setLineWidth(1.0);
            gc.strokeRoundRect(badgeX, rowY + 6, badgeW, rowH - 12, 7, 7);

            gc.setTextAlign(TextAlignment.CENTER);
            gc.setFill(Color.web("#FEF08A"));
            gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, FontPosture.ITALIC, 13));
            gc.fillText(controls[i][0], badgeX + badgeW / 2.0, rowY + 27);

            double sepX = badgeX + badgeW + 14;
            gc.setStroke(Color.rgb(245, 158, 11, 0.35));
            gc.setLineWidth(1.2);
            gc.strokeLine(sepX, rowY + 9, sepX, rowY + rowH - 9);

            gc.setTextAlign(TextAlignment.LEFT);
            gc.setFill(Color.web("#F1F5F9"));
            gc.setFont(Font.font("Segoe UI", FontWeight.NORMAL, FontPosture.ITALIC, 13.8));
            gc.fillText(controls[i][1], sepX + 16, rowY + 27);
        }

        gc.setTextAlign(TextAlignment.CENTER);
        gc.setFill(Color.web("#CBD5E1"));
        gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, FontPosture.ITALIC, 13));
        gc.fillText("◆  Nhấn ESC, ENTER hoặc Click chuột bất kỳ để đóng  ◆", MENU_CENTER_X, 578);
    }

    private void renderSettingsModal(GraphicsContext gc) {
        double px = 280;
        double py = 125;
        double pw = 720;
        double ph = 470;

        renderSubModalOrnateShell(
                gc, px, py, pw, ph,
                "◆  HUSTLER • THIẾT LẬP HỆ THỐNG  ◆",
                "CÀI ĐẶT ÂM THANH",
                206
        );

        int vol = gsm.getVolumePercent();

        gc.setFill(Color.rgb(15, 23, 42, 0.85));
        gc.fillRoundRect(435, 254, 410, 44, 10, 10);
        gc.setStroke(Color.rgb(245, 158, 11, 0.38));
        gc.setLineWidth(1.2);
        gc.strokeRoundRect(435, 254, 410, 44, 10, 10);

        gc.setTextAlign(TextAlignment.CENTER);
        gc.setFill(Color.web("#F8FAFC"));
        gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, FontPosture.ITALIC, 17.5));
        gc.fillText("Âm lượng tổng (BGM & SFX):  " + vol + "%", MENU_CENTER_X, 282);

        double trackX = 440;
        double trackW = 400;
        double trackY = 348;
        double trackH = 20;

        gc.setFont(Font.font("Consolas", FontWeight.BOLD, FontPosture.ITALIC, 11));
        for (int p = 0; p <= 100; p += 25) {
            double tx = trackX + trackW * (p / 100.0);
            gc.setStroke(Color.rgb(251, 191, 36, 0.45));
            gc.setLineWidth(1.2);
            gc.strokeLine(tx, trackY - 6, tx, trackY + trackH + 6);

            gc.setFill(Color.web("#94A3B8"));
            gc.fillText(p + "%", tx, trackY + trackH + 20);
        }

        gc.setFill(Color.web("#0F172A"));
        gc.fillRoundRect(trackX, trackY, trackW, trackH, 10, 10);
        gc.setStroke(Color.rgb(245, 158, 11, 0.45));
        gc.setLineWidth(1.4);
        gc.strokeRoundRect(trackX, trackY, trackW, trackH, 10, 10);

        double fillW = trackW * (vol / 100.0);
        if (fillW > 0) {
            LinearGradient sliderGrad = new LinearGradient(
                    trackX, 0, trackX + trackW, 0, false, CycleMethod.NO_CYCLE,
                    new Stop(0.0, Color.web("#991B1B")),
                    new Stop(0.6, Color.web("#DC2626")),
                    new Stop(1.0, Color.web("#F59E0B"))
            );
            gc.setFill(sliderGrad);
            gc.fillRoundRect(trackX, trackY, fillW, trackH, 10, 10);
        }

        double knobX = trackX + fillW;
        double knobY = trackY + trackH / 2.0;
        gc.setFill(Color.web("#FEF08A"));
        gc.fillOval(knobX - 14, knobY - 14, 28, 28);
        gc.setStroke(Color.web("#B91C1C"));
        gc.setLineWidth(2.6);
        gc.strokeOval(knobX - 14, knobY - 14, 28, 28);
        gc.setFill(Color.web("#F59E0B"));
        gc.fillOval(knobX - 6, knobY - 6, 12, 12);

        gc.setFill(Color.web("#CBD5E1"));
        gc.setFont(Font.font("Segoe UI", FontWeight.NORMAL, FontPosture.ITALIC, 13.5));
        gc.fillText("Bấm phím ◀ / ▶ hoặc Click trực tiếp lên thanh âm lượng", MENU_CENTER_X, 418);

        LinearGradient confirmGrad = new LinearGradient(
                530, 0, 750, 0, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.web("#991B1B")),
                new Stop(0.5, Color.web("#D97706")),
                new Stop(1.0, Color.web("#991B1B"))
        );
        gc.setFill(confirmGrad);
        gc.fillRoundRect(530, 445, 220, 48, 12, 12);
        gc.setStroke(Color.web("#FEF08A"));
        gc.setLineWidth(1.8);
        gc.strokeRoundRect(530, 445, 220, 48, 12, 12);

        gc.setFill(Color.WHITE);
        gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, FontPosture.ITALIC, 16));
        gc.fillText("◆  XÁC NHẬN  ◆", MENU_CENTER_X, 475);

        gc.setFill(Color.web("#CBD5E1"));
        gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, FontPosture.ITALIC, 13));
        gc.fillText("◆  Nhấn ESC, ENTER hoặc Click [XÁC NHẬN] để lưu & quay lại  ◆", MENU_CENTER_X, 554);
    }

    @Override
    public void exit() {}
}
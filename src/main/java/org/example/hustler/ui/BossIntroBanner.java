package org.example.hustler.ui;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;

/**
 * Hiển thị hai lớp UI cảm xúc dùng trong màn chơi:
 * <ul>
 *     <li><b>Boss Intro Banner</b>: Khung điện ảnh chữ đen trên-dưới (2.6s) giới thiệu tên chương &amp; ẩn dụ Boss.</li>
 *     <li><b>Relic Monologue Toast</b>: Dòng độc thoại nội tâm ngắn (5.0s) khi Minh Khôi nhặt Ký Ức năm học.</li>
 * </ul>
 */
public class BossIntroBanner {

    private static final double W = 1280.0;
    private static final double H = 720.0;
    private static final double BOSS_BANNER_DURATION = 2.8;
    private static final double MONOLOGUE_DURATION = 5.2;

    // Boss Intro state
    private boolean bossActive = false;
    private double bossElapsed = 0.0;
    private String chapterLabel = "";
    private String bossTitle = "";
    private String bossQuote = "";
    private Color accentColor = Color.web("#EF4444");

    // Relic Monologue state
    private boolean monologueActive = false;
    private double monologueElapsed = 0.0;
    private String monologueTitle = "";
    private String monologueBody = "";

    public void showBossIntro(String chapterLabel, String bossTitle, String bossQuote, Color accentColor) {
        this.chapterLabel = chapterLabel != null ? chapterLabel : "";
        this.bossTitle = bossTitle != null ? bossTitle : "";
        this.bossQuote = bossQuote != null ? bossQuote : "";
        this.accentColor = accentColor != null ? accentColor : Color.web("#EF4444");
        this.bossActive = true;
        this.bossElapsed = 0.0;
    }

    public void showRelicMonologue(String relicName, String monologue) {
        if (monologue == null || monologue.isBlank()) return;
        this.monologueTitle = relicName != null ? relicName : "Ký ức Bách Khoa";
        this.monologueBody = monologue;
        this.monologueActive = true;
        this.monologueElapsed = 0.0;
    }

    public void dismissBossIntro() {
        this.bossActive = false;
    }

    public boolean isBossIntroActive() {
        return bossActive;
    }

    public boolean isMonologueActive() {
        return monologueActive;
    }

    public String getBossTitle() {
        return bossTitle;
    }

    public String getMonologueBody() {
        return monologueBody;
    }

    public void update(double deltaTime) {
        if (deltaTime <= 0) return;

        if (bossActive) {
            bossElapsed += deltaTime;
            if (bossElapsed >= BOSS_BANNER_DURATION) {
                bossActive = false;
            }
        }
        if (monologueActive) {
            monologueElapsed += deltaTime;
            if (monologueElapsed >= MONOLOGUE_DURATION) {
                monologueActive = false;
            }
        }
    }

    public void render(GraphicsContext gc) {
        if (gc == null) return;
        if (bossActive) {
            renderBossLetterbox(gc);
        }
        if (monologueActive) {
            renderMonologueToast(gc);
        }
    }

    private void renderBossLetterbox(GraphicsContext gc) {
        double alpha;
        if (bossElapsed < 0.35) {
            alpha = bossElapsed / 0.35;
        } else if (bossElapsed > BOSS_BANNER_DURATION - 0.45) {
            alpha = Math.max(0.0, (BOSS_BANNER_DURATION - bossElapsed) / 0.45);
        } else {
            alpha = 1.0;
        }

        double barH = 56.0 * Math.min(1.0, bossElapsed / 0.25);

        gc.save();
        gc.setGlobalAlpha(alpha);

        // Thanh điện ảnh trên & dưới
        gc.setFill(Color.rgb(5, 7, 15, 0.92));
        gc.fillRect(0, 0, W, barH);
        gc.fillRect(0, H - barH, W, barH);

        // Dải băng trung tâm giới thiệu Boss
        double bandY = 266.0;
        double bandH = 142.0;
        gc.setFill(Color.rgb(9, 13, 26, 0.88));
        gc.fillRect(0, bandY, W, bandH);

        gc.setFill(accentColor);
        gc.fillRect(0, bandY, W, 3.0);
        gc.fillRect(0, bandY + bandH - 3.0, W, 3.0);

        gc.setTextAlign(TextAlignment.CENTER);
        gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14.5));
        gc.setFill(Color.web("#FDE047"));
        gc.fillText("◆  " + chapterLabel + "  ◆", W * 0.5, bandY + 34.0, W - 80.0);

        gc.setFont(Font.font("Segoe UI", FontWeight.EXTRA_BOLD, 34));
        gc.setFill(Color.WHITE);
        gc.fillText(bossTitle, W * 0.5, bandY + 80.0, W - 80.0);

        gc.setFont(Font.font("Segoe UI", FontWeight.NORMAL, 16.5));
        gc.setFill(Color.web("#E2E8F0"));
        gc.fillText("\"" + bossQuote + "\"", W * 0.5, bandY + 116.0, W - 80.0);

        gc.restore();
    }

    private void renderMonologueToast(GraphicsContext gc) {
        double alpha;
        if (monologueElapsed < 0.35) {
            alpha = monologueElapsed / 0.35;
        } else if (monologueElapsed > MONOLOGUE_DURATION - 0.55) {
            alpha = Math.max(0.0, (MONOLOGUE_DURATION - monologueElapsed) / 0.55);
        } else {
            alpha = 1.0;
        }

        double boxW = 840.0;
        double boxH = 82.0;
        double boxX = (W - boxW) * 0.5;
        double boxY = H - 104.0;

        gc.save();
        gc.setGlobalAlpha(alpha);

        gc.setFill(Color.rgb(10, 15, 30, 0.92));
        gc.fillRoundRect(boxX, boxY, boxW, boxH, 12, 12);
        gc.setStroke(Color.web("#FACC15"));
        gc.setLineWidth(1.6);
        gc.strokeRoundRect(boxX, boxY, boxW, boxH, 12, 12);

        gc.setTextAlign(TextAlignment.LEFT);
        gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, 13.5));
        gc.setFill(Color.web("#FACC15"));
        gc.fillText("★ KÝ ỨC ĐÃ NHẶT: " + monologueTitle.toUpperCase(), boxX + 22, boxY + 26, boxW - 44.0);

        gc.setFont(Font.font("Segoe UI", FontWeight.NORMAL, 15.5));
        gc.setFill(Color.web("#F1F5F9"));
        gc.fillText("\"" + monologueBody + "\"", boxX + 22, boxY + 56, boxW - 44.0);

        gc.restore();
    }
}

package org.example.hustler.ui;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.scene.text.TextAlignment;

import java.util.ArrayList;
import java.util.List;

public class StoryBanner {
    private String chapterTag = "";
    private String title = "";
    private String fullText = "";

    private boolean active = false;
    private boolean fadingOut = false;
    private boolean waitForUserAdvance = false;
    private double alpha = 0.0;
    private double revealedChars = 0.0;
    private double autoCloseTimer = 0.0;

    private static final double TYPE_SPEED = 48.0; // Ký tự mỗi giây

    public void setWaitForUserAdvance(boolean waitForUserAdvance) {
        this.waitForUserAdvance = waitForUserAdvance;
    }

    public boolean isWaitForUserAdvance() {
        return waitForUserAdvance;
    }

    public void showChapter(String chapterTag, String title, String content) {
        this.chapterTag = chapterTag;
        this.title = title;
        this.fullText = content;
        this.active = true;
        this.fadingOut = false;
        this.alpha = 0.0;
        this.revealedChars = 0.0;
        this.autoCloseTimer = 0.0;
    }

    public void dismissImmediately() {
        this.active = false;
        this.fadingOut = false;
        this.alpha = 0.0;
    }

    public boolean isActive() {
        return active;
    }

    public void handleAdvanceInput(KeyCode code) {
        if (!active) return;
        if (code == KeyCode.ENTER || code == KeyCode.SPACE) {
            if (revealedChars < fullText.length()) {
                revealedChars = fullText.length();
            } else if (waitForUserAdvance) {
                dismissImmediately();
            } else {
                fadingOut = true;
            }
        }
    }

    public void handleMouseClick() {
        if (!active) return;
        if (revealedChars < fullText.length()) {
            revealedChars = fullText.length();
        } else if (waitForUserAdvance) {
            dismissImmediately();
        } else {
            fadingOut = true;
        }
    }

    public void update(double deltaTime) {
        if (!active) return;

        if (!fadingOut) {
            alpha = Math.min(1.0, alpha + deltaTime * 2.2);
            if (revealedChars < fullText.length()) {
                revealedChars = Math.min(fullText.length(), revealedChars + TYPE_SPEED * deltaTime);
            } else if (!waitForUserAdvance) {
                autoCloseTimer += deltaTime;
                if (autoCloseTimer >= 9.0) {
                    fadingOut = true;
                }
            }
        } else {
            alpha = Math.max(0.0, alpha - deltaTime * 2.4);
            if (alpha <= 0.0) {
                active = false;
            }
        }
    }

    public void render(GraphicsContext gc) {
        if (!active || alpha <= 0.01) return;

        gc.save();
        gc.setGlobalAlpha(alpha);

        double boxX = 250;
        double boxY = 128;
        double boxW = 780;

        Font bodyFont = Font.font("Segoe UI", 15.5);
        List<String> allLines = wrapText(fullText, bodyFont, boxW - 48);
        double boxH = Math.max(152, 54 + allLines.size() * 23 + 30);

        // Đổ bóng mềm
        gc.setFill(Color.rgb(2, 6, 23, 0.45));
        gc.fillRoundRect(boxX + 5, boxY + 6, boxW, boxH, 16, 16);

        // Nền bảng dẫn truyện bán trong suốt sang trọng
        gc.setFill(Color.rgb(15, 23, 42, 0.92));
        gc.fillRoundRect(boxX, boxY, boxW, boxH, 16, 16);

        // Viền đỏ Bách Khoa & chỉ vàng
        gc.setStroke(Color.web("#B91C1C"));
        gc.setLineWidth(2.0);
        gc.strokeRoundRect(boxX, boxY, boxW, boxH, 16, 16);

        // Đo chiều rộng thực tế của nhãn chương để khung đỏ luôn ôm vừa chữ
        Font tagFont = Font.font("Segoe UI", FontWeight.BOLD, 12);
        Text tagMeasure = new Text(chapterTag);
        tagMeasure.setFont(tagFont);
        double tagW = Math.max(155, tagMeasure.getLayoutBounds().getWidth() + 26);
        double tagX = boxX + 22;

        // Nhãn chương góc trái trên
        gc.setFill(Color.web("#991B1B"));
        gc.fillRoundRect(tagX, boxY - 14, tagW, 26, 8, 8);
        gc.setStroke(Color.web("#FBBF24"));
        gc.setLineWidth(1.2);
        gc.strokeRoundRect(tagX, boxY - 14, tagW, 26, 8, 8);

        gc.setTextAlign(TextAlignment.CENTER);
        gc.setFill(Color.web("#FDE68A"));
        gc.setFont(tagFont);
        gc.fillText(chapterTag, tagX + tagW * 0.5, boxY + 4);

        // Tiêu đề chương tự động dịch sang phải theo độ rộng nhãn đỏ
        double titleX = tagX + tagW + 16;
        double maxTitleW = (boxX + boxW - 22) - titleX;
        Font titleFont = Font.font("Segoe UI", FontWeight.BOLD, 17);
        Text titleMeasure = new Text(title);
        titleMeasure.setFont(titleFont);
        if (titleMeasure.getLayoutBounds().getWidth() > maxTitleW) {
            titleFont = Font.font("Segoe UI", FontWeight.BOLD, 14.5);
        }

        gc.setTextAlign(TextAlignment.LEFT);
        gc.setFill(Color.web("#FBBF24"));
        gc.setFont(titleFont);
        gc.fillText(title, titleX, boxY + 26);

        // Nội dung chạy chữ từng ký tự mượt mà, tự động xuống dòng vừa khung
        String visibleText = fullText.substring(0, (int) revealedChars);
        gc.setFont(bodyFont);
        gc.setFill(Color.web("#F1F5F9"));

        List<String> lines = wrapText(visibleText, bodyFont, boxW - 48);
        double ty = boxY + 54;
        for (String line : lines) {
            gc.fillText(line, boxX + 24, ty);
            ty += 23;
        }

        // Gợi ý nhỏ góc phải dưới
        gc.setTextAlign(TextAlignment.RIGHT);
        gc.setFill(Color.web("#94A3B8"));
        gc.setFont(Font.font("Segoe UI", 12));
        String hint = (revealedChars < fullText.length()) ? "Nhấn SPACE / Click để hiện nhanh" : "Nhấn ENTER / Click để đóng";
        gc.fillText(hint, boxX + boxW - 20, boxY + boxH - 12);

        gc.restore();
    }

    private List<String> wrapText(String text, Font font, double maxWidth) {
        List<String> lines = new ArrayList<>();
        if (text.isEmpty()) return lines;
        String[] words = text.split("\\s+");
        StringBuilder current = new StringBuilder();
        for (String word : words) {
            String candidate = current.isEmpty() ? word : current + " " + word;
            Text helper = new Text(candidate);
            helper.setFont(font);
            if (helper.getLayoutBounds().getWidth() <= maxWidth) {
                current = new StringBuilder(candidate);
            } else {
                lines.add(current.toString());
                current = new StringBuilder(word);
            }
        }
        if (!current.isEmpty()) lines.add(current.toString());
        return lines;
    }
}
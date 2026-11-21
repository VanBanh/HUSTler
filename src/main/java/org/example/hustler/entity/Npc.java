package org.example.hustler.entity;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

/**
 * Thực thể NPC trong khuôn viên Bách Khoa (Cố vấn học tập, Giảng viên, Đàn anh K65...).
 * Đứng trên mặt đất với hình dáng cụ thể để giao Quest cho Sinh viên.
 */
public class Npc extends Entity {

    private final String id;
    private final String name;
    private final String title;
    private String questTitle;
    private String dialogueIdle;
    private String dialogueInProgress;
    private String dialogueCompleted;
    private boolean questAccepted = false;
    private boolean questCompleted = false;
    private double idleTimer = 0.0;

    public Npc(String id, String name, String title, double x, double y,
               String questTitle, String dialogueIdle, String dialogueInProgress, String dialogueCompleted) {
        super(x, y, 44, 68);
        this.id = id;
        this.name = name;
        this.title = title;
        this.questTitle = questTitle;
        this.dialogueIdle = dialogueIdle;
        this.dialogueInProgress = dialogueInProgress;
        this.dialogueCompleted = dialogueCompleted;
    }

    @Override
    public void update(double deltaTime) {
        idleTimer += deltaTime * 2.5;
    }

    public String interact(boolean roomCleared) {
        if (!questAccepted) {
            questAccepted = true;
            return dialogueIdle;
        }
        if (roomCleared) {
            questCompleted = true;
            return dialogueCompleted;
        }
        return dialogueInProgress;
    }

    public String getCurrentPrompt(boolean roomCleared) {
        if (!questAccepted) {
            return "[Nhấn E] Nhận Quest: " + questTitle;
        }
        if (roomCleared && !questCompleted) {
            return "[Nhấn E] Báo cáo hoàn thành: " + questTitle;
        }
        if (questCompleted) {
            return "✔ Đã hoàn thành: " + questTitle;
        }
        return "Đang thực hiện: " + questTitle;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getTitle() {
        return title;
    }

    public String getQuestTitle() {
        return questTitle;
    }

    public boolean isQuestAccepted() {
        return questAccepted;
    }

    public void setQuestAccepted(boolean questAccepted) {
        this.questAccepted = questAccepted;
    }

    public boolean isQuestCompleted() {
        return questCompleted;
    }

    public void setQuestCompleted(boolean questCompleted) {
        this.questCompleted = questCompleted;
    }

    @Override
    public void render(GraphicsContext gc) {
        if (!active || gc == null) {
            return;
        }

        double cx = getCenterX();
        double bob = Math.sin(idleTimer) * 2.0;

        // Hai chân đứng trên mặt đất
        gc.setStroke(Color.web("#263238"));
        gc.setLineWidth(6.0);
        gc.strokeLine(cx - 6, y + 46, cx - 7, y + height);
        gc.strokeLine(cx + 6, y + 46, cx + 7, y + height);

        // Thân áo giảng viên / cố vấn
        gc.setFill(Color.web("#00897B"));
        gc.fillRoundRect(cx - 13, y + 20 + bob, 26, 28, 6, 6);
        gc.setStroke(Color.web("#FFD740"));
        gc.setLineWidth(1.5);
        gc.strokeRoundRect(cx - 13, y + 20 + bob, 26, 28, 6, 6);

        // Đầu + Mũ học thuật
        gc.setFill(Color.web("#FFE0B2"));
        gc.fillOval(cx - 10, y + 2 + bob, 20, 20);
        gc.setFill(Color.web("#1A237E"));
        gc.fillRect(cx - 14, y + bob, 28, 5);

        // Cánh tay cầm sách
        gc.setStroke(Color.web("#FFE0B2"));
        gc.setLineWidth(4.5);
        gc.strokeLine(cx + 8, y + 26 + bob, cx + 18, y + 34 + bob);
        gc.setFill(Color.web("#FFD54F"));
        gc.fillRect(cx + 15, y + 28 + bob, 9, 12);

        // Dấu chấm than (!) hoặc chấm hỏi (?) nhiệm vụ
        gc.setFont(Font.font("SansSerif", FontWeight.EXTRA_BOLD, 20));
        if (!questAccepted) {
            gc.setFill(Color.web("#FFD740"));
            gc.fillText("!", cx - 4, y - 24 + bob);
        } else if (!questCompleted) {
            gc.setFill(Color.web("#40C4FF"));
            gc.fillText("?", cx - 6, y - 24 + bob);
        } else {
            gc.setFill(Color.web("#69F0AE"));
            gc.fillText("✔", cx - 7, y - 24 + bob);
        }

        // Tên NPC
        gc.setFill(Color.web("#FFF59D"));
        gc.setFont(Font.font("SansSerif", FontWeight.BOLD, 12));
        gc.fillText(name, x - 24, y - 8);
    }
}

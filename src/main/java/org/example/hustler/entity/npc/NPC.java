package org.example.hustler.entity.npc;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import org.example.hustler.combat.Hitbox;
import org.example.hustler.entity.Entity;
import org.example.hustler.entity.Interactable;
import org.example.hustler.entity.Player;

/**
 * Thực thể NPC trong khuôn viên Bách Khoa (Cố vấn học tập, Giảng viên, Đàn anh K65...).
 * Kế thừa {@link Entity} và implement {@link Interactable} theo chuẩn ARCHITECTURE.md v2.1.
 */
public class NPC extends Entity implements Interactable {

    private static final Color LEG_COLOR = Color.web("#263238");
    private static final Color COAT_COLOR = Color.web("#00897B");
    private static final Color COAT_TRIM_COLOR = Color.web("#FFD740");
    private static final Color SKIN_COLOR = Color.web("#FFE0B2");
    private static final Color CAP_COLOR = Color.web("#1A237E");
    private static final Color BOOK_COLOR = Color.web("#FFD54F");
    private static final Color ICON_IN_PROGRESS = Color.web("#40C4FF");
    private static final Color ICON_COMPLETED = Color.web("#69F0AE");
    private static final Color NAME_COLOR = Color.web("#FFF59D");

    private static final Font QUEST_ICON_FONT = Font.font("SansSerif", FontWeight.EXTRA_BOLD, 20);
    private static final Font NAME_FONT = Font.font("SansSerif", FontWeight.BOLD, 12);
    private static final Font PROMPT_FONT = Font.font("SansSerif", FontWeight.BOLD, 11);

    private final String id;
    private final String name;
    private final String title;
    private final String questTitle;
    private final String dialogueIdle;
    private final String dialogueInProgress;
    private final String dialogueCompleted;
    private boolean questAccepted = false;
    private boolean questCompleted = false;
    private double idleTimer = 0.0;

    public NPC(String id, String name, String title, double x, double y,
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

    @Override
    public Hitbox getInteractionBounds() {
        double range = 55.0;
        return new Hitbox(x - range, y - 20.0, width + range * 2.0, height + 40.0);
    }

    @Override
    public boolean isPlayerInRange(Player player) {
        if (player == null || !player.isAlive()) {
            return false;
        }
        return getInteractionBounds().intersects(player.getHitbox());
    }

    @Override
    public void onInteract(Player player) {
        interact(false);
    }

    @Override
    public String getPromptText() {
        return getCurrentPrompt(false);
    }

    @Override
    public void renderPrompt(GraphicsContext gc, Player player) {
        if (!isAlive() || gc == null || !isPlayerInRange(player)) {
            return;
        }
        double bob = Math.sin(idleTimer) * 2.0;
        String prompt = getPromptText();
        gc.setFont(PROMPT_FONT);
        gc.setFill(Color.rgb(18, 22, 34, 0.85));
        gc.fillRoundRect(x - 36, y - 50 + bob, Math.max(120, prompt.length() * 6.5), 22, 6, 6);
        gc.setFill(Color.web("#50E3C2"));
        gc.fillText(prompt, x - 30, y - 35 + bob);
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
        if (!isAlive() || gc == null) {
            return;
        }

        double cx = getCenterX();
        double bob = Math.sin(idleTimer) * 2.0;

        // Hai chân đứng trên mặt đất
        gc.setStroke(LEG_COLOR);
        gc.setLineWidth(6.0);
        gc.strokeLine(cx - 6, y + 46, cx - 7, y + height);
        gc.strokeLine(cx + 6, y + 46, cx + 7, y + height);

        // Thân áo giảng viên / cố vấn
        gc.setFill(COAT_COLOR);
        gc.fillRoundRect(cx - 13, y + 20 + bob, 26, 28, 6, 6);
        gc.setStroke(COAT_TRIM_COLOR);
        gc.setLineWidth(1.5);
        gc.strokeRoundRect(cx - 13, y + 20 + bob, 26, 28, 6, 6);

        // Đầu + Mũ học thuật
        gc.setFill(SKIN_COLOR);
        gc.fillOval(cx - 10, y + 2 + bob, 20, 20);
        gc.setFill(CAP_COLOR);
        gc.fillRect(cx - 14, y + bob, 28, 5);

        // Cánh tay cầm sách
        gc.setStroke(SKIN_COLOR);
        gc.setLineWidth(4.5);
        gc.strokeLine(cx + 8, y + 26 + bob, cx + 18, y + 34 + bob);
        gc.setFill(BOOK_COLOR);
        gc.fillRect(cx + 15, y + 28 + bob, 9, 12);

        // Dấu chấm than (!) hoặc chấm hỏi (?) nhiệm vụ
        gc.setFont(QUEST_ICON_FONT);
        if (!questAccepted) {
            gc.setFill(COAT_TRIM_COLOR);
            gc.fillText("!", cx - 4, y - 24 + bob);
        } else if (!questCompleted) {
            gc.setFill(ICON_IN_PROGRESS);
            gc.fillText("?", cx - 6, y - 24 + bob);
        } else {
            gc.setFill(ICON_COMPLETED);
            gc.fillText("✔", cx - 7, y - 24 + bob);
        }

        // Tên NPC
        gc.setFill(NAME_COLOR);
        gc.setFont(NAME_FONT);
        gc.fillText(name, x - 24, y - 8);
    }
}

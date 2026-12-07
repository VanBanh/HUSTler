package org.example.hustler.entity.npc;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import org.example.hustler.combat.Hitbox;
import org.example.hustler.entity.Entity;
import org.example.hustler.entity.Interactable;
import org.example.hustler.entity.Player;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Lớp NPC hợp nhất của HUSTler (hỗ trợ cả NPC hội thoại phân tầng của TV2 như {@link GiangVienHuongDan}
 * lẫn NPC giao nhiệm vụ/cố vấn từ JSON của TV3).
 */
public class NPC extends Entity implements Interactable {

    private static final Color LEG_COLOR = Color.web("#263238");
    private static final Color COAT_COLOR = Color.web("#37474F");
    private static final Color COAT_TRIM_COLOR = Color.web("#FFD740");
    private static final Color SKIN_COLOR = Color.web("#FFE0B2");
    private static final Color CAP_COLOR = Color.web("#1A237E");
    private static final Color BOOK_COLOR = Color.web("#1565C0");
    private static final Color ICON_IN_PROGRESS = Color.web("#00E5FF");
    private static final Color ICON_COMPLETED = Color.web("#50E3C2");
    private static final Color NAME_COLOR = Color.web("#F1C40F");
    private static final Font QUEST_ICON_FONT = Font.font("Segoe UI", FontWeight.EXTRA_BOLD, 16);
    private static final Font NAME_FONT = Font.font("Segoe UI", FontWeight.BOLD, 12);
    private static final Font TITLE_FONT = Font.font("Segoe UI", FontWeight.NORMAL, 10);
    private static final Font PROMPT_FONT = Font.font("Segoe UI", FontWeight.BOLD, 12);

    private final String id;
    private final String name;
    private final String title;

    // Chế độ hội thoại tuần tự (TV2)
    private final List<String> dialogues = new ArrayList<>();
    private int currentDialogueIndex = 0;
    private boolean talking = false;

    // Chế độ giao nhiệm vụ phòng (TV3)
    private final boolean questMode;
    private final String questTitle;
    private final String dialogueIdle;
    private final String dialogueInProgress;
    private final String dialogueCompleted;
    private boolean questAccepted = false;
    private boolean questCompleted = false;

    // Hiệu ứng dao động nhẹ
    private double bobbingTimer = 0.0;
    private double bobbingOffset = 0.0;

    /**
     * Constructor cho các lớp NPC con (TV2 — ví dụ {@link GiangVienHuongDan}).
     */
    protected NPC(String id, String name, String title, double x, double y, double width, double height) {
        super(x, y, width > 0 ? width : 44.0, height > 0 ? height : 68.0);
        this.id = id;
        this.name = name;
        this.title = title;
        this.questMode = false;
        this.questTitle = "";
        this.dialogueIdle = "";
        this.dialogueInProgress = "";
        this.dialogueCompleted = "";
    }

    /**
     * Constructor trực tiếp cho NPC nhiệm vụ nạp từ {@code RoomData} (TV3).
     */
    public NPC(String id, String name, String title, double x, double y,
               String questTitle, String dialogueIdle, String dialogueInProgress, String dialogueCompleted) {
        super(x, y, 44.0, 68.0);
        this.id = id;
        this.name = name;
        this.title = title;
        this.questMode = true;
        this.questTitle = questTitle != null ? questTitle : "";
        this.dialogueIdle = dialogueIdle != null ? dialogueIdle : "";
        this.dialogueInProgress = dialogueInProgress != null ? dialogueInProgress : "";
        this.dialogueCompleted = dialogueCompleted != null ? dialogueCompleted : "";
    }

    public void addDialogue(String line) {
        if (line != null && !line.trim().isEmpty()) {
            dialogues.add(line);
        }
    }

    @Override
    public Hitbox getInteractionBounds() {
        double interactRange = questMode ? 55.0 : 45.0;
        return new Hitbox(x - interactRange, y - 20.0, width + (interactRange * 2.0), height + 40.0);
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
        if (questMode && dialogues.isEmpty()) {
            interact(false);
            return;
        }
        if (dialogues.isEmpty()) {
            return;
        }
        if (!talking) {
            talking = true;
            currentDialogueIndex = 0;
        } else {
            currentDialogueIndex++;
            if (currentDialogueIndex >= dialogues.size()) {
                talking = false;
                currentDialogueIndex = 0;
            }
        }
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

    @Override
    public String getPromptText() {
        if (questMode && dialogues.isEmpty()) {
            return getCurrentPrompt(false);
        }
        return talking ? "[E] Tiếp tục" : "[E] Trò chuyện";
    }

    @Override
    public void update(double deltaTime) {
        bobbingTimer += deltaTime * 4.0;
        bobbingOffset = Math.sin(bobbingTimer) * 4.0;
    }

    @Override
    public void render(GraphicsContext gc) {
        if (!isAlive() || gc == null) {
            return;
        }
        renderSprite(gc);

        if (questMode) {
            double cx = getCenterX();
            double bob = Math.sin(bobbingTimer * 0.625) * 2.0;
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
            gc.setFill(NAME_COLOR);
            gc.setFont(NAME_FONT);
            gc.fillText(name, x - 24, y - 8);
        } else {
            gc.setFont(NAME_FONT);
            gc.setFill(NAME_COLOR);
            gc.fillText(name, x - 12, y - 24);

            gc.setFont(TITLE_FONT);
            gc.setFill(Color.web("#B2BEC3"));
            gc.fillText(title, x - 18, y - 10);
        }
    }

    @Override
    public void renderPrompt(GraphicsContext gc, Player player) {
        if (!isAlive() || gc == null || !isPlayerInRange(player)) {
            return;
        }
        String prompt = getPromptText();
        double bubbleWidth = Math.max(100.0, prompt.length() * 6.8 + 20.0);
        double bubbleHeight = 24.0;
        double bubbleX = x + (width / 2.0) - (bubbleWidth / 2.0);
        double bubbleY = y - 48.0 + bobbingOffset;

        gc.setFill(Color.color(0.06, 0.06, 0.12, 0.88));
        gc.fillRoundRect(bubbleX, bubbleY, bubbleWidth, bubbleHeight, 8, 8);
        gc.setStroke(Color.web("#50E3C2"));
        gc.setLineWidth(1.5);
        gc.strokeRoundRect(bubbleX, bubbleY, bubbleWidth, bubbleHeight, 8, 8);

        gc.setFont(PROMPT_FONT);
        gc.setFill(Color.web("#50E3C2"));
        gc.fillText(prompt, bubbleX + 10, bubbleY + 16, bubbleWidth - 20);
    }

    /**
     * Vẽ ngoại hình mặc định (Cố vấn/Giảng viên HUST). Các lớp con như {@link GiangVienHuongDan} có thể ghi đè.
     */
    protected void renderSprite(GraphicsContext gc) {
        double cx = getCenterX();
        double bob = Math.sin(bobbingTimer * 0.625) * 2.0;

        gc.setStroke(LEG_COLOR);
        gc.setLineWidth(6.0);
        gc.strokeLine(cx - 6, y + 46, cx - 7, y + height);
        gc.strokeLine(cx + 6, y + 46, cx + 7, y + height);

        gc.setFill(COAT_COLOR);
        gc.fillRoundRect(cx - 13, y + 20 + bob, 26, 28, 6, 6);
        gc.setStroke(COAT_TRIM_COLOR);
        gc.setLineWidth(1.5);
        gc.strokeRoundRect(cx - 13, y + 20 + bob, 26, 28, 6, 6);

        gc.setFill(SKIN_COLOR);
        gc.fillOval(cx - 10, y + 2 + bob, 20, 20);
        gc.setFill(CAP_COLOR);
        gc.fillRect(cx - 14, y + bob, 28, 5);

        gc.setStroke(SKIN_COLOR);
        gc.setLineWidth(4.5);
        gc.strokeLine(cx + 8, y + 26 + bob, cx + 18, y + 34 + bob);
        gc.setFill(BOOK_COLOR);
        gc.fillRect(cx + 15, y + 28 + bob, 9, 12);
    }

    public String getCurrentDialogue() {
        if (!talking || dialogues.isEmpty() || currentDialogueIndex >= dialogues.size()) {
            return "";
        }
        return dialogues.get(currentDialogueIndex);
    }

    public boolean isTalking() { return talking; }

    public void stopTalking() {
        this.talking = false;
        this.currentDialogueIndex = 0;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getTitle() { return title; }
    public List<String> getDialogues() { return Collections.unmodifiableList(dialogues); }

    public String getQuestTitle() { return questTitle; }
    public boolean isQuestAccepted() { return questAccepted; }
    public void setQuestAccepted(boolean questAccepted) { this.questAccepted = questAccepted; }
    public boolean isQuestCompleted() { return questCompleted; }
    public void setQuestCompleted(boolean questCompleted) { this.questCompleted = questCompleted; }
}

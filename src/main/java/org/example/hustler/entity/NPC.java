package org.example.hustler.entity;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import org.example.hustler.combat.Hitbox;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Lớp trừu tượng đại diện cho mọi NPC (Non-Player Character) trong game HUSTler.
 * <p>
 * Tính năng chính:
 * 1. Tự động phát hiện cự ly khi Player lại gần với vùng mở rộng tương tác.
 * 2. Hiệu ứng bong bóng thoại tương tác bồng bềnh nhấp nhô mượt mà.
 * 3. Quản lý hội thoại nhiều câu liên tiếp qua phím tương tác [E].
 * 4. Hỗ trợ giao diện hộp thoại hội thoại (Dialogue Box) sắc nét chuẩn game RPG.
 */
public abstract class NPC implements Interactable {

    private final String id;
    private final String name;
    private final String title;
    private double x;
    private double y;
    private final double width;
    private final double height;

    // Danh sách lời thoại
    private final List<String> dialogues;
    private int currentDialogueIndex;
    private boolean talking;

    // Hiệu ứng hoạt ảnh tooltip
    private double bobbingTimer;
    private double bobbingOffset;

    protected NPC(String id, String name, String title, double x, double y, double width, double height) {
        this.id = id;
        this.name = name;
        this.title = title;
        this.x = x;
        this.y = y;
        this.width = width > 0 ? width : 44.0;
        this.height = height > 0 ? height : 68.0;
        this.dialogues = new ArrayList<>();
        this.currentDialogueIndex = 0;
        this.talking = false;
        this.bobbingTimer = 0.0;
        this.bobbingOffset = 0.0;
    }

    public void addDialogue(String line) {
        if (line != null && !line.trim().isEmpty()) {
            dialogues.add(line);
        }
    }

    @Override
    public Hitbox getInteractionBounds() {
        // Vùng tương tác mở rộng thêm 45px về hai phía để người chơi tiếp cận dễ dàng
        double interactRange = 45.0;
        return new Hitbox(x - interactRange, y - 20, width + (interactRange * 2), height + 40);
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
        if (dialogues.isEmpty()) {
            return;
        }

        if (!talking) {
            // Bắt đầu hội thoại
            talking = true;
            currentDialogueIndex = 0;
        } else {
            // Chuyển sang câu thoại tiếp theo
            currentDialogueIndex++;
            if (currentDialogueIndex >= dialogues.size()) {
                // Đã đọc hết lời thoại, kết thúc cuộc trò chuyện
                talking = false;
                currentDialogueIndex = 0;
            }
        }
    }

    @Override
    public String getPromptText() {
        return talking ? "[E] Tiếp tục" : "[E] Trò chuyện";
    }

    @Override
    public void update(double deltaTime) {
        bobbingTimer += deltaTime * 4.0;
        bobbingOffset = Math.sin(bobbingTimer) * 4.0; // Dao động nhẹ 4px
    }

    @Override
    public void render(GraphicsContext gc, Player player) {
        // 1. Vẽ thân hình NPC (được override bởi các lớp con)
        renderSprite(gc);

        // 2. Tên và danh xưng NPC trên đầu
        gc.setFont(Font.font("SansSerif", FontWeight.BOLD, 12));
        gc.setFill(Color.web("#F1C40F"));
        gc.fillText(name, x - 12, y - 24);

        gc.setFont(Font.font("SansSerif", FontWeight.NORMAL, 10));
        gc.setFill(Color.web("#B2BEC3"));
        gc.fillText(title, x - 18, y - 10);

        // 3. Nếu Player đứng trong phạm vi tương tác, hiển thị tooltip tương tác bồng bềnh
        if (isPlayerInRange(player)) {
            renderInteractionPrompt(gc);
        }
    }

    /**
     * Phương thức trừu tượng để từng lớp NPC con tự vẽ ngoại hình đặc trưng.
     */
    protected abstract void renderSprite(GraphicsContext gc);

    private void renderInteractionPrompt(GraphicsContext gc) {
        double bubbleWidth = 100.0;
        double bubbleHeight = 24.0;
        double bubbleX = x + (width / 2.0) - (bubbleWidth / 2.0);
        double bubbleY = y - 48.0 + bobbingOffset;

        // Bong bóng nền tối bo góc
        gc.setFill(Color.color(0.06, 0.06, 0.12, 0.88));
        gc.fillRoundRect(bubbleX, bubbleY, bubbleWidth, bubbleHeight, 8, 8);

        // Viền sáng vàng ngọc
        gc.setStroke(Color.web("#50E3C2"));
        gc.setLineWidth(1.5);
        gc.strokeRoundRect(bubbleX, bubbleY, bubbleWidth, bubbleHeight, 8, 8);

        // Tam giác nhỏ chỉ xuống đầu NPC
        gc.setFill(Color.color(0.06, 0.06, 0.12, 0.88));
        gc.fillPolygon(
                new double[]{bubbleX + (bubbleWidth / 2.0) - 5, bubbleX + (bubbleWidth / 2.0) + 5, bubbleX + (bubbleWidth / 2.0)},
                new double[]{bubbleY + bubbleHeight, bubbleY + bubbleHeight, bubbleY + bubbleHeight + 5},
                3
        );

        // Chữ gợi ý
        gc.setFont(Font.font("SansSerif", FontWeight.BOLD, 12));
        gc.setFill(Color.web("#50E3C2"));
        gc.fillText(getPromptText(), bubbleX + 12, bubbleY + 16);
    }

    /**
     * Lấy câu thoại hiện tại đang hiển thị.
     */
    public String getCurrentDialogue() {
        if (!talking || dialogues.isEmpty() || currentDialogueIndex >= dialogues.size()) {
            return "";
        }
        return dialogues.get(currentDialogueIndex);
    }

    public boolean isTalking() {
        return talking;
    }

    public void stopTalking() {
        this.talking = false;
        this.currentDialogueIndex = 0;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getTitle() { return title; }
    public double getX() { return x; }
    public double getY() { return y; }
    public double getWidth() { return width; }
    public double getHeight() { return height; }
    public List<String> getDialogues() { return Collections.unmodifiableList(dialogues); }
}

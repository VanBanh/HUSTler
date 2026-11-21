package org.example.hustler.world;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import org.example.hustler.combat.Hitbox;
import org.example.hustler.entity.Player;

/**
 * Cổng ranh giới mép màn hình (Edge / Trigger Zone) kết nối các phòng trên Đồ thị.
 * <p>
 * Khi người chơi di chuyển chạm vào ranh giới phòng (Mép Trái, Phải, Trên, Dưới),
 * cổng sẽ kích hoạt cơ chế chuyển sang phòng kế tiếp (Screen-to-Screen Transition)
 * và dịch chuyển nhân vật sang mép đối diện của căn phòng mới.
 */
public class Portal {

    public static final double ROOM_WIDTH = 1280.0;
    public static final double ROOM_HEIGHT = 720.0;
    public static final double PORTAL_THICKNESS = 24.0;

    private final Direction direction;
    private final String targetRoomId;
    private final Hitbox bounds;
    private boolean locked;
    private String lockMessage;
    private double pulseTimer;

    public Portal(Direction direction, String targetRoomId) {
        this(direction, targetRoomId, false, "");
    }

    public Portal(Direction direction, String targetRoomId, boolean locked, String lockMessage) {
        this.direction = direction;
        this.targetRoomId = targetRoomId;
        this.locked = locked;
        this.lockMessage = lockMessage != null ? lockMessage : "Khu vực đang bị khóa!";
        this.pulseTimer = 0.0;
        this.bounds = createBoundsForDirection(direction);
    }

    private Hitbox createBoundsForDirection(Direction dir) {
        return switch (dir) {
            case LEFT -> new Hitbox(0.0, 0.0, PORTAL_THICKNESS, ROOM_HEIGHT);
            case RIGHT -> new Hitbox(ROOM_WIDTH - PORTAL_THICKNESS, 0.0, PORTAL_THICKNESS, ROOM_HEIGHT);
            case UP -> new Hitbox(0.0, 0.0, ROOM_WIDTH, PORTAL_THICKNESS);
            case DOWN -> new Hitbox(0.0, ROOM_HEIGHT - PORTAL_THICKNESS, ROOM_WIDTH, PORTAL_THICKNESS);
        };
    }

    /**
     * Kiểm tra nhân vật có đang chạm vào vùng kích hoạt của cổng hay không.
     */
    public boolean isPlayerTriggering(Player player) {
        if (player == null || !player.isAlive()) {
            return false;
        }
        return bounds.intersects(player.getHitbox());
    }

    /**
     * Cập nhật hiệu ứng xung phát sáng của cổng.
     */
    public void update(double deltaTime) {
        pulseTimer += deltaTime * 3.0;
    }

    /**
     * Vẽ cổng ranh giới phát sáng ở mép màn hình.
     */
    public void render(GraphicsContext gc) {
        double alpha = 0.35 + 0.25 * Math.sin(pulseTimer);
        Color glowColor = locked ? Color.color(0.9, 0.2, 0.2, alpha) : Color.color(0.2, 0.8, 1.0, alpha);

        gc.setFill(glowColor);
        gc.fillRect(bounds.x(), bounds.y(), bounds.width(), bounds.height());

        // Vẽ vạch chỉ hướng chuyển phòng
        gc.setStroke(locked ? Color.web("#FF4757") : Color.web("#50E3C2"));
        gc.setLineWidth(2.0);
        gc.strokeRect(bounds.x(), bounds.y(), bounds.width(), bounds.height());

        // Hiển thị nhãn chỉ dẫn chuyển phòng
        renderDirectionIndicator(gc);
    }

    private void renderDirectionIndicator(GraphicsContext gc) {
        gc.setFont(Font.font("SansSerif", FontWeight.BOLD, 11));
        gc.setFill(locked ? Color.web("#FF7675") : Color.web("#E0E0EC"));

        switch (direction) {
            case LEFT -> gc.fillText("◀ SANG PHÒNG KHÁC", bounds.x() + 6, bounds.y() + 400);
            case RIGHT -> gc.fillText("SANG PHÒNG KHÁC ▶", bounds.x() - 110, bounds.y() + 400);
            case UP -> gc.fillText("▲ LÊN PHÒNG TRÊN", 580, bounds.y() + 18);
            case DOWN -> gc.fillText("▼ XUỐNG PHÒNG DƯỚI", 570, bounds.y() - 8);
        }
    }

    // --- Getters & Setters ---

    public Direction getDirection() {
        return direction;
    }

    public String getTargetRoomId() {
        return targetRoomId;
    }

    public Hitbox getBounds() {
        return bounds;
    }

    public boolean isLocked() {
        return locked;
    }

    public void setLocked(boolean locked) {
        this.locked = locked;
    }

    public String getLockMessage() {
        return lockMessage;
    }

    public void setLockMessage(String lockMessage) {
        this.lockMessage = lockMessage;
    }
}

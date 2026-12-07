package org.example.hustler.world;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import org.example.hustler.entity.Entity;
import org.example.hustler.entity.Interactable;
import org.example.hustler.entity.Player;
import org.example.hustler.entity.npc.NPC;
import org.example.hustler.item.ItemDropManager;

import java.util.ArrayList;
import java.util.Collection;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Đại diện cho một căn phòng đơn vị (Room Node) trên Đồ thị Bản đồ.
 * <p>
 * Mỗi phòng có kích thước đúng bằng độ phân giải màn hình (1280 x 720).
 * Chứa danh sách các thực thể (Entity: Quái, Boss, NPC, Bù nhìn),
 * các cổng ranh giới (Portal), mặt sàn và các vật phẩm rơi (ItemDropManager).
 */
public class Room {

    public static final double ROOM_WIDTH = 1280.0;
    public static final double ROOM_HEIGHT = 720.0;

    private final String id;
    private final String name;
    private final String description;
    private final double floorY;

    private final List<Entity> entities;
    private final ItemDropManager dropManager;
    private final Map<Direction, Portal> portals;

    private Color backgroundColor;
    private Color floorColor;
    private Color floorBorderColor;

    public Room(String id, String name, String description, double floorY) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.floorY = floorY > 0 ? floorY : 560.0;

        this.entities = new ArrayList<>();
        this.dropManager = new ItemDropManager();
        this.portals = new EnumMap<>(Direction.class);

        // Màu sắc chủ đạo mặc định
        this.backgroundColor = Color.web("#101018");
        this.floorColor = Color.web("#222230");
        this.floorBorderColor = Color.web("#4E95FF");
    }

    public void addEntity(Entity entity) {
        if (entity != null && !entities.contains(entity)) {
            entities.add(entity);
        }
    }

    public void removeEntity(Entity entity) {
        entities.remove(entity);
    }

    public void addPortal(Portal portal) {
        if (portal != null) {
            portals.put(portal.getDirection(), portal);
        }
    }

    public Portal getPortal(Direction direction) {
        return portals.get(direction);
    }

    public Collection<Portal> getPortals() {
        return portals.values();
    }

    /**
     * Cập nhật toàn bộ các thực thể, cổng chuyển phòng và vật phẩm trong phòng.
     */
    public void update(double deltaTime, Player player) {
        // 1. Cập nhật các cổng chuyển phòng
        for (Portal portal : portals.values()) {
            portal.update(deltaTime);
        }

        // 2. Cập nhật các thực thể
        for (Entity entity : entities) {
            entity.update(deltaTime);
        }

        // 3. Tự động ngắt thoại NPC nếu người chơi rời xa
        for (Entity entity : entities) {
            if (entity instanceof NPC npc) {
                if (npc.isTalking() && !npc.isPlayerInRange(player)) {
                    npc.stopTalking();
                }
            }
        }
    }

    /**
     * Vẽ bối cảnh căn phòng, sàn đấu, các cổng ranh giới và thực thể ra Canvas.
     */
    public void render(GraphicsContext gc, Player player) {
        // 1. Nền phòng
        gc.setFill(backgroundColor);
        gc.fillRect(0, 0, ROOM_WIDTH, ROOM_HEIGHT);

        // Khung viền bản đồ
        gc.setStroke(Color.web("#2E2E42"));
        gc.setLineWidth(3);
        gc.strokeRect(10, 10, ROOM_WIDTH - 20, ROOM_HEIGHT - 20);

        // 2. Mặt sàn đấu
        gc.setFill(floorColor);
        gc.fillRect(0, floorY, ROOM_WIDTH, ROOM_HEIGHT - floorY);
        gc.setStroke(floorBorderColor);
        gc.setLineWidth(2.5);
        gc.strokeLine(0, floorY, ROOM_WIDTH, floorY);

        // Lưới gạch sàn đấu
        gc.setStroke(Color.web("#303046"));
        gc.setLineWidth(1.0);
        for (double gx = 0; gx < ROOM_WIDTH; gx += 64) {
            gc.strokeLine(gx, floorY, gx, ROOM_HEIGHT);
        }

        // 3. Tên phòng (Watermark bối cảnh ở đỉnh màn hình)
        gc.setFont(Font.font("SansSerif", FontWeight.BOLD, 18));
        gc.setFill(Color.color(1.0, 1.0, 1.0, 0.22));
        gc.fillText(name.toUpperCase(), 30, 48);

        // 4. Vẽ các cổng ranh giới
        for (Portal portal : portals.values()) {
            portal.render(gc);
        }

        // 5. Vẽ vật phẩm rơi trong phòng
        dropManager.render(gc, player);

        // 6. Vẽ các thực thể trong phòng (Đa hình) và gợi ý tương tác [E]
        for (Entity entity : entities) {
            entity.render(gc);
            if (entity instanceof Interactable interactable) {
                interactable.renderPrompt(gc, player);
            }
        }
    }

    // --- Getters & Setters ---

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public double getFloorY() {
        return floorY;
    }

    public List<Entity> getEntities() {
        return entities;
    }

    public ItemDropManager getDropManager() {
        return dropManager;
    }

    public void setBackgroundColor(Color backgroundColor) {
        this.backgroundColor = backgroundColor;
    }

    public void setFloorColor(Color floorColor) {
        this.floorColor = floorColor;
    }

    public void setFloorBorderColor(Color floorBorderColor) {
        this.floorBorderColor = floorBorderColor;
    }
}

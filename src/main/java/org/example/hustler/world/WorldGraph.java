package org.example.hustler.world;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import org.example.hustler.core.GameEngine;
import org.example.hustler.entity.Player;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Đồ thị Bản đồ thế giới (World Graph).
 * <p>
 * Đảm nhiệm:
 * 1. Quản lý toàn bộ các phòng (Nodes) và các liên kết cổng (Edges) trong game HUSTler.
 * 2. Cơ chế chuyển cảnh Screen-to-Screen Graph Transition:
 *    - Tự động phát hiện khi Player chạm cổng biên màn hình.
 *    - Dịch chuyển tức thời tọa độ Player sang mép đối diện của căn phòng mới.
 *    - Tạo hiệu ứng Fade chuyển cảnh mượt mà và hiển thị thông báo khu vực mới.
 */
public class WorldGraph {

    private final Map<String, Room> rooms;
    private Room currentRoom;

    // Hiệu ứng Fade chuyển phòng
    private double transitionTimer;
    private final double transitionDuration = 0.22;

    public WorldGraph() {
        this.rooms = new LinkedHashMap<>();
        this.currentRoom = null;
        this.transitionTimer = 0.0;
    }

    /**
     * Thêm một phòng vào đồ thị. Phòng đầu tiên được thêm sẽ tự động thành phòng xuất phát.
     */
    public void addRoom(Room room) {
        if (room == null) return;
        rooms.put(room.getId(), room);
        if (currentRoom == null) {
            currentRoom = room;
        }
    }

    /**
     * Kết nối hai phòng trên đồ thị qua các cổng ranh giới (Portals).
     *
     * @param fromRoomId    ID phòng xuất phát
     * @param direction     Hướng đi từ phòng xuất phát sang phòng đích
     * @param toRoomId      ID phòng đích
     * @param biDirectional Nếu true, tự động tạo cổng chiều ngược lại từ toRoom về fromRoom
     */
    public void connectRooms(String fromRoomId, Direction direction, String toRoomId, boolean biDirectional) {
        Room fromRoom = rooms.get(fromRoomId);
        Room toRoom = rooms.get(toRoomId);

        if (fromRoom != null && toRoom != null) {
            fromRoom.addPortal(new Portal(direction, toRoomId));

            if (biDirectional) {
                toRoom.addPortal(new Portal(direction.getOpposite(), fromRoomId));
            }
        }
    }

    /**
     * Kiểm tra va chạm ranh giới và kích hoạt chuyển phòng (Screen-to-Screen Transition).
     */
    public boolean checkAndTriggerTransition(Player player, GameEngine engine) {
        if (currentRoom == null || player == null || !player.isAlive()) {
            return false;
        }

        for (Portal portal : currentRoom.getPortals()) {
            if (portal.isPlayerTriggering(player)) {
                // Nếu cổng đang bị khóa
                if (portal.isLocked()) {
                    if (engine != null) {
                        engine.showNotification(portal.getLockMessage(), 1.5);
                    }
                    // Đẩy lùi nhẹ người chơi ra khỏi cổng để không bị kẹt trigger
                    bouncePlayerBack(player, portal.getDirection());
                    return false;
                }

                // Cổng mở -> Kích hoạt chuyển phòng
                Room nextRoom = rooms.get(portal.getTargetRoomId());
                if (nextRoom != null) {
                    warpPlayerToOppositeEdge(player, portal.getDirection(), nextRoom);
                    this.currentRoom = nextRoom;
                    this.transitionTimer = transitionDuration;

                    if (engine != null) {
                        engine.showNotification("KHU VỰC MỚI: " + nextRoom.getName(), 2.2);
                    }
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Dịch chuyển tọa độ người chơi sang mép đối diện của căn phòng mới.
     */
    private void warpPlayerToOppositeEdge(Player player, Direction exitDirection, Room nextRoom) {
        double margin = 28.0;

        switch (exitDirection) {
            case RIGHT -> {
                // Đi ra khỏi mép PHẢI -> Xuất hiện ở mép TRÁI phòng mới
                player.setX(margin);
                player.setY(nextRoom.getFloorY() - player.getHeight());
            }
            case LEFT -> {
                // Đi ra khỏi mép TRÁI -> Xuất hiện ở mép PHẢI phòng mới
                player.setX(Room.ROOM_WIDTH - player.getWidth() - margin);
                player.setY(nextRoom.getFloorY() - player.getHeight());
            }
            case UP -> {
                // Đi lên mép TRÊN -> Xuất hiện ở mép DƯỚI phòng mới
                player.setY(Room.ROOM_HEIGHT - player.getHeight() - margin);
            }
            case DOWN -> {
                // Đi xuống mép DƯỚI -> Xuất hiện ở mép TRÊN phòng mới
                player.setY(margin);
            }
        }
        player.setVx(0.0);
        player.setVy(0.0);
    }

    /**
     * Đẩy lùi nhẹ người chơi nếu cổng đang bị khóa.
     */
    private void bouncePlayerBack(Player player, Direction portalDirection) {
        double bounceImpulse = 40.0;
        switch (portalDirection) {
            case LEFT -> player.setX(player.getX() + bounceImpulse);
            case RIGHT -> player.setX(player.getX() - bounceImpulse);
            case UP -> player.setY(player.getY() + bounceImpulse);
            case DOWN -> player.setY(player.getY() - bounceImpulse);
        }
    }

    /**
     * Cập nhật logic phòng hiện tại và kiểm tra chuyển phòng.
     */
    public void update(double deltaTime, Player player, GameEngine engine) {
        if (currentRoom != null) {
            currentRoom.update(deltaTime, player);
            checkAndTriggerTransition(player, engine);
        }

        if (transitionTimer > 0) {
            transitionTimer -= deltaTime;
        }
    }

    /**
     * Vẽ phòng hiện tại và hiệu ứng chuyển cảnh Fade.
     */
    public void render(GraphicsContext gc, Player player) {
        if (currentRoom != null) {
            currentRoom.render(gc, player);
        }

        // Hiệu ứng Fade chuyển phòng
        if (transitionTimer > 0) {
            double alpha = Math.sin((transitionTimer / transitionDuration) * Math.PI) * 0.75;
            gc.setFill(Color.color(0.05, 0.05, 0.10, Math.max(0.0, Math.min(1.0, alpha))));
            gc.fillRect(0, 0, Room.ROOM_WIDTH, Room.ROOM_HEIGHT);
        }
    }

    // --- Getters & Setters ---

    public Room getCurrentRoom() {
        return currentRoom;
    }

    public void setCurrentRoom(String roomId) {
        Room r = rooms.get(roomId);
        if (r != null) {
            this.currentRoom = r;
        }
    }

    public Room getRoom(String id) {
        return rooms.get(id);
    }

    public Collection<Room> getAllRooms() {
        return rooms.values();
    }

    public int getRoomCount() {
        return rooms.size();
    }

    public boolean isTransitioning() {
        return transitionTimer > 0;
    }
}

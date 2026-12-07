package org.example.hustler.world;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import org.example.hustler.core.GameEngine;
import org.example.hustler.data.RoomLoader;
import org.example.hustler.entity.Player;

import java.io.IOException;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Đồ thị Bản đồ Thế giới (World Graph) hợp nhất của HUSTler:
 * hỗ trợ đồng thời cả hệ thống Portal theo {@link Direction} (TV2) lẫn cạnh có hướng {@link EdgeDirection} (TV3).
 */
public class WorldGraph {

    private final Map<String, Room> rooms = new LinkedHashMap<>();
    private Room currentRoom;

    private double transitionTimer = 0.0;
    private final double transitionDuration = 0.22;

    public WorldGraph() {
    }

    public void addRoom(Room room) {
        if (room != null && room.getId() != null) {
            rooms.put(room.getId(), room);
            if (currentRoom == null) {
                currentRoom = room;
            }
        }
    }

    public void connectRooms(String fromRoomId, Direction direction, String toRoomId, boolean biDirectional) {
        Room fromRoom = rooms.get(fromRoomId);
        Room toRoom = rooms.get(toRoomId);
        if (fromRoom != null && toRoom != null && direction != null) {
            fromRoom.addPortal(new Portal(direction, toRoomId));
            if (biDirectional) {
                toRoom.addPortal(new Portal(direction.getOpposite(), fromRoomId));
            }
        }
    }

    public boolean checkAndTriggerTransition(Player player, GameEngine engine) {
        if (currentRoom == null || player == null || !player.isAlive()) {
            return false;
        }
        for (Portal portal : currentRoom.getPortals()) {
            if (portal.isPlayerTriggering(player)) {
                if (portal.isLocked()) {
                    if (engine != null) {
                        engine.showNotification(portal.getLockMessage(), 1.5);
                    }
                    bouncePlayerBack(player, portal.getDirection());
                    return false;
                }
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

    private void warpPlayerToOppositeEdge(Player player, Direction exitDirection, Room nextRoom) {
        double margin = 28.0;
        switch (exitDirection) {
            case RIGHT -> {
                player.setX(margin);
                player.setY(nextRoom.getFloorY() - player.getHeight());
            }
            case LEFT -> {
                player.setX(Room.ROOM_WIDTH - player.getWidth() - margin);
                player.setY(nextRoom.getFloorY() - player.getHeight());
            }
            case UP -> player.setY(Room.ROOM_HEIGHT - player.getHeight() - margin);
            case DOWN -> player.setY(margin);
        }
        player.setVx(0.0);
        player.setVy(0.0);
    }

    private void bouncePlayerBack(Player player, Direction portalDirection) {
        double bounceImpulse = 40.0;
        switch (portalDirection) {
            case LEFT -> player.setX(player.getX() + bounceImpulse);
            case RIGHT -> player.setX(player.getX() - bounceImpulse);
            case UP -> player.setY(player.getY() + bounceImpulse);
            case DOWN -> player.setY(player.getY() - bounceImpulse);
        }
    }

    public void update(double deltaTime, Player player, GameEngine engine) {
        if (currentRoom != null) {
            currentRoom.update(deltaTime, player);
            checkAndTriggerTransition(player, engine);
        }
        if (transitionTimer > 0) {
            transitionTimer -= deltaTime;
        }
    }

    public void render(GraphicsContext gc, Player player) {
        if (currentRoom != null) {
            currentRoom.render(gc, player);
        }
        if (transitionTimer > 0) {
            double alpha = Math.sin((transitionTimer / transitionDuration) * Math.PI) * 0.75;
            gc.setFill(Color.color(0.05, 0.05, 0.10, Math.max(0.0, Math.min(1.0, alpha))));
            gc.fillRect(0, 0, Room.ROOM_WIDTH, Room.ROOM_HEIGHT);
        }
    }

    // --- API chuyển cảnh cạnh có hướng (TV3) ---

    public void setCurrentRoom(String roomId) {
        Room r = rooms.get(roomId);
        if (r != null) {
            this.currentRoom = r;
        }
    }

    public void setCurrentRoom(String roomId, Player player) {
        Room target = rooms.get(roomId);
        if (target == null) {
            throw new IllegalArgumentException("Không tìm thấy phòng có id: " + roomId);
        }
        this.currentRoom = target;
        if (player != null) {
            target.setPlayer(player);
            player.setStudentYear(Math.max(player.getStudentYear(), target.getAcademicYear()));
        }
    }

    public boolean checkAndTransition(Player player) {
        if (currentRoom == null || player == null || player.isDead()) {
            return false;
        }
        EdgeDirection triggeredEdge = currentRoom.checkTriggeredEdge(player);
        if (triggeredEdge == null) {
            return false;
        }
        return transition(triggeredEdge, player);
    }

    public boolean transition(EdgeDirection direction, Player player) {
        if (currentRoom == null || direction == null) {
            return false;
        }
        String targetRoomId = currentRoom.getNeighbor(direction);
        if (targetRoomId == null) {
            return false;
        }
        Room nextRoom = rooms.get(targetRoomId);
        if (nextRoom == null) {
            return false;
        }

        currentRoom.clearTransientCombatEntities();
        currentRoom = nextRoom;

        if (player != null) {
            currentRoom.setPlayer(player);
            player.setStudentYear(Math.max(player.getStudentYear(), currentRoom.getAcademicYear()));
            repositionPlayerAtOppositeEdge(player, direction, currentRoom);
        }
        return true;
    }

    private void repositionPlayerAtOppositeEdge(Player player, EdgeDirection enteredFromDirection, Room room) {
        double offset = 72.0;
        double groundStandingY = room.getGroundY() - player.getHeight();
        player.setVy(0.0);
        switch (enteredFromDirection) {
            case RIGHT -> {
                player.setX(offset);
                player.setY(groundStandingY);
                player.setOnGround(true);
            }
            case LEFT -> {
                player.setX(room.getWidth() - player.getWidth() - offset);
                player.setY(groundStandingY);
                player.setOnGround(true);
            }
            case UP -> {
                player.setX((room.getWidth() - player.getWidth()) / 2.0);
                player.setY(groundStandingY);
                player.setOnGround(true);
            }
            case DOWN -> {
                player.setX((room.getWidth() - player.getWidth()) / 2.0);
                player.setY(offset);
                player.setOnGround(false);
            }
        }
    }

    public static WorldGraph loadDefaultHustCampus(RoomLoader loader) throws IOException {
        WorldGraph graph = new WorldGraph();
        String[] roomFiles = {
                "/data/rooms/parabol_gate_year1.json",
                "/data/rooms/d3_algebra_year1.json",
                "/data/rooms/d5_calculus_year1.json",
                "/data/rooms/d9_dsa_year2.json",
                "/data/rooms/b1_os_year3.json",
                "/data/rooms/c1_thesis_year4.json"
        };
        for (String path : roomFiles) {
            Room room = loader.loadFromResource(path);
            graph.addRoom(room);
        }
        return graph;
    }

    public Room getCurrentRoom() { return currentRoom; }
    public Room getRoom(String id) { return rooms.get(id); }
    public Collection<Room> getAllRooms() { return rooms.values(); }
    public Map<String, Room> getNodes() { return Collections.unmodifiableMap(rooms); }
    public int getRoomCount() { return rooms.size(); }
    public boolean isTransitioning() { return transitionTimer > 0; }
}

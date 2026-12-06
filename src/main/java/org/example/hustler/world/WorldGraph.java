package org.example.hustler.world;

import org.example.hustler.data.RoomLoader;
import org.example.hustler.entity.Player;

import java.io.IOException;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Đồ thị Thế giới Game (World Graph) của Đại Học Bách Khoa Hà Nội (HUST).
 * <ul>
 *   <li>Mỗi đỉnh (Node) là một căn phòng cố định ({@link Room}) kích thước mặc định {@code 1280 x 720}.</li>
 *   <li>Mỗi cạnh có hướng (Directed Edge) là một cổng ranh giới ({@link EdgeDirection}) nối sang phòng kế tiếp.</li>
 *   <li>Khi tọa độ nhân vật chạm vào rìa (Trigger Zone), hệ thống thực hiện Screen-to-Screen Transition:
 *       chuyển sang phòng đích và dịch chuyển tức thời vị trí nhân vật sang mép đối diện của map mới.</li>
 * </ul>
 */
public class WorldGraph {

    private final Map<String, Room> nodes = new LinkedHashMap<>();
    private Room currentRoom;

    public void addRoom(Room room) {
        if (room != null && room.getId() != null) {
            nodes.put(room.getId(), room);
            if (currentRoom == null) {
                currentRoom = room;
            }
        }
    }

    public Room getRoom(String roomId) {
        return nodes.get(roomId);
    }

    public Room getCurrentRoom() {
        return currentRoom;
    }

    public void setCurrentRoom(String roomId, Player player) {
        Room target = nodes.get(roomId);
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
        Room nextRoom = nodes.get(targetRoomId);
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

    public Map<String, Room> getNodes() {
        return Collections.unmodifiableMap(nodes);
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
}

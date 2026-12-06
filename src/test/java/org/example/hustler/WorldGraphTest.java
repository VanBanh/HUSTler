package org.example.hustler;

import org.example.hustler.entity.Player;
import org.example.hustler.entity.enemy.TrainingDummy;
import org.example.hustler.world.Direction;
import org.example.hustler.world.Portal;
import org.example.hustler.world.Room;
import org.example.hustler.world.WorldGraph;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Bộ kiểm thử đơn vị cho kiến trúc Thế giới & Đồ thị chuyển phòng (WorldGraph & Room):
 * 1. Hướng chuyển cảnh và tính đối xứng (Direction Opposites).
 * 2. Cổng ranh giới (Portal) và vùng kích hoạt (Trigger Zone).
 * 3. Chuyển phòng dạng Đồ thị (Screen-to-Screen Graph Transition) và dịch chuyển tọa độ mép đối diện.
 * 4. Khóa cổng ranh giới (Locked Portal & Bounce Back).
 */
class WorldGraphTest {

    private WorldGraph worldGraph;
    private Room room1;
    private Room room2;
    private Player player;

    @BeforeEach
    void setUp() {
        worldGraph = new WorldGraph();

        room1 = new Room("san_c1", "Quảng Trường C1", "Cổng Parabol", 560.0);
        room2 = new Room("giang_duong_d3", "Giảng Đường D3", "Phòng Thực Hành", 560.0);

        worldGraph.addRoom(room1);
        worldGraph.addRoom(room2);

        // Kết nối hai chiều: Room 1 (RIGHT) <-> Room 2 (LEFT)
        worldGraph.connectRooms("san_c1", Direction.RIGHT, "giang_duong_d3", true);

        player = new Player(100.0, 560.0 - 64.0);
    }

    @Test
    @DisplayName("Kiểm tra tính đối xứng của Direction")
    void testDirectionOpposites() {
        assertEquals(Direction.RIGHT, Direction.LEFT.getOpposite());
        assertEquals(Direction.LEFT, Direction.RIGHT.getOpposite());
        assertEquals(Direction.DOWN, Direction.UP.getOpposite());
        assertEquals(Direction.UP, Direction.DOWN.getOpposite());
    }

    @Test
    @DisplayName("Kiểm tra cấu hình Room và quản lý thực thể")
    void testRoomCreationAndEntities() {
        assertEquals("san_c1", room1.getId());
        assertEquals(560.0, room1.getFloorY());

        TrainingDummy dummy = new TrainingDummy(200.0, 500.0);
        room1.addEntity(dummy);
        assertEquals(1, room1.getEntities().size());
        assertTrue(room1.getEntities().contains(dummy));

        assertNotNull(room1.getDropManager());
        assertNotNull(room1.getPortal(Direction.RIGHT));
    }

    @Test
    @DisplayName("Kiểm tra nhận diện vùng chạm cổng ranh giới (Portal Trigger)")
    void testPortalTriggerDetection() {
        Portal rightPortal = room1.getPortal(Direction.RIGHT);
        assertNotNull(rightPortal);

        // Người chơi ở giữa phòng (x = 100) -> Không chạm cổng
        player.setX(100.0);
        assertFalse(rightPortal.isPlayerTriggering(player));

        // Người chơi đi ra mép phải màn hình (x = 1270) -> Chạm cổng
        player.setX(1270.0);
        assertTrue(rightPortal.isPlayerTriggering(player), "Nhân vật chạm mép phải phải kích hoạt cổng");
    }

    @Test
    @DisplayName("Kiểm tra Cơ chế Chuyển phòng Đồ thị (Screen-to-Screen Graph Transition)")
    void testScreenToScreenTransitionAndOppositeEdgeWarp() {
        assertEquals(room1, worldGraph.getCurrentRoom(), "Mặc định phòng xuất phát là Room 1");

        // 1. Cho người chơi đi chạm cổng mép phải của Room 1
        player.setX(1270.0);
        boolean transitioned = worldGraph.checkAndTriggerTransition(player, null);

        assertTrue(transitioned, "Chuyển phòng phải thành công khi chạm cổng mép phải");
        assertEquals(room2, worldGraph.getCurrentRoom(), "Phòng hiện tại phải chuyển sang Room 2");

        // 2. Nhân vật phải được dịch chuyển tức thời sang mép TRÁI của phòng mới (x ~ 28)
        assertEquals(28.0, player.getX(), 0.001, "Tọa độ X của nhân vật phải xuất hiện ở mép đối diện của phòng mới");
        assertTrue(worldGraph.isTransitioning(), "Phải kích hoạt hiệu ứng mờ chuyển cảnh (Fade)");

        // 3. Đi ngược lại từ Room 2 chạm mép TRÁI -> Quay về Room 1 ở mép PHẢI
        player.setX(5.0); // Chạm mép trái của Room 2
        boolean transitionBack = worldGraph.checkAndTriggerTransition(player, null);

        assertTrue(transitionBack);
        assertEquals(room1, worldGraph.getCurrentRoom(), "Phải quay về Room 1");
        double expectedRightX = Room.ROOM_WIDTH - player.getWidth() - 28.0;
        assertEquals(expectedRightX, player.getX(), 0.001, "Phải xuất hiện ở mép phải của Room 1");
    }

    @Test
    @DisplayName("Kiểm tra Cổng bị khóa ngăn chuyển phòng và đẩy lùi nhân vật")
    void testLockedPortalPreventsTransitionAndBouncesPlayer() {
        Portal portal = room1.getPortal(Direction.RIGHT);
        assertNotNull(portal);
        portal.setLocked(true);
        portal.setLockMessage("Cổng đang bị khóa!");

        player.setX(1270.0);
        double oldX = player.getX();

        boolean transitioned = worldGraph.checkAndTriggerTransition(player, null);
        assertFalse(transitioned, "Không được phép chuyển phòng khi cổng bị khóa");
        assertEquals(room1, worldGraph.getCurrentRoom(), "Vẫn phải ở lại phòng cũ");

        // Người chơi phải bị nảy lùi lại để tránh kẹt
        assertTrue(player.getX() < oldX, "Người chơi phải bị đẩy nảy lùi ra xa mép cổng");
    }
}

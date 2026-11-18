package org.example.hustler;

import org.example.hustler.combat.CombatManager;
import org.example.hustler.combat.Hitbox;
import org.example.hustler.entity.Player;
import org.example.hustler.item.BanhMiD3;
import org.example.hustler.item.ButChi2B;
import org.example.hustler.item.Inventory;
import org.example.hustler.item.ItemDropManager;
import org.example.hustler.item.LonBoHuc;
import org.example.hustler.item.TheSinhVien;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Kiểm thử đơn vị cho toàn bộ các tính năng của Thành viên 2:
 * 1. Player Platformer Game Feel (Coyote Time, Jump Buffering, Double Jump).
 * 2. Đóng gói chỉ số (Encapsulation).
 * 3. Combat phản xạ (Hitbox, Damage calculation, Invincibility).
 * 4. Vật phẩm, Kho đồ & Cơ chế Rơi đồ (Item Hierarchy, Polymorphism, Inventory, Drop).
 */
class Member2FeaturesTest {

    private Player player;

    @BeforeEach
    void setUp() {
        player = new Player(100.0, 500.0);
    }

    @Test
    @DisplayName("Kiểm tra tính đóng gói và ràng buộc chỉ số của Player")
    void testPlayerEncapsulation() {
        assertEquals(100.0, player.getHp());
        assertEquals(100.0, player.getMaxHp());

        // Kiểm tra không tràn HP
        player.setHp(150.0);
        assertEquals(100.0, player.getHp(), "HP không được vượt quá maxHp");

        // Kiểm tra không âm
        player.setHp(-20.0);
        assertEquals(0.0, player.getHp(), "HP không được âm");
        assertFalse(player.isAlive(), "Player phải chết khi HP về 0");

        // Kiểm tra maxHp phải dương
        assertThrows(IllegalArgumentException.class, () -> player.setMaxHp(-10.0));
    }

    @Test
    @DisplayName("Kiểm tra Coyote Time và Jump Buffering")
    void testPlatformerGameFeel() {
        player.setOnGround(true, 560.0);
        assertTrue(player.isOnGround());
        assertEquals(Player.COYOTE_TIME_MAX, player.getCoyoteTimer());

        // Rời sàn -> coyoteTimer đếm lùi
        player.setOnGround(false, 560.0);
        player.update(0.04);
        assertTrue(player.getCoyoteTimer() > 0, "Coyote Time vẫn phải còn hiệu lực trong 0.1s đầu");

        // Nhảy trong Coyote Time
        player.triggerJump();
        assertTrue(player.getVy() < 0, "Vận tốc nhảy phải âm (hướng lên trên)");

        // Nhảy khi đang ở trên không -> kích hoạt Jump Buffer
        player.update(0.2); // Hết coyote time
        player.triggerJump();
        assertTrue(player.getJumpBufferTimer() > 0, "Jump Buffer phải được lưu trữ trong 0.1s");
    }

    @Test
    @DisplayName("Kiểm tra Double Jump chỉ mở khóa khi Level >= 2")
    void testDoubleJumpUnlock() {
        player.setOnGround(true, 560.0);
        assertEquals(1, player.getLvl());

        // Ở level 1, nhảy xong không được phép Double Jump
        player.triggerJump(); // Nhảy lần 1
        player.update(0.15);  // Qua coyote time
        double vyBeforeSecondJump = player.getVy();
        player.triggerJump(); // Thử bấm nhảy lần 2
        assertEquals(vyBeforeSecondJump, player.getVy(), "Ở Level 1 không được phép Double Jump");

        // Tăng EXP để lên Level 2
        player.addExp(120.0);
        assertTrue(player.getLvl() >= 2, "Level phải >= 2 sau khi cộng đủ EXP");

        // Tiếp đất rồi nhảy
        player.setOnGround(true, 560.0);
        player.triggerJump(); // Nhảy lần 1
        player.update(0.15);  // Trên không
        player.triggerJump(); // Nhảy lần 2 (Double Jump)
        assertTrue(player.getVy() < 0, "Double Jump phải đẩy nhân vật bay lên khi Level >= 2");
        assertFalse(player.canDoubleJump(), "Double Jump chỉ được dùng 1 lần trên không");
    }

    @Test
    @DisplayName("Kiểm tra Hitbox AABB và tính toán sát thương Combat")
    void testHitboxAndCombat() {
        Hitbox boxA = new Hitbox(0, 0, 50, 50);
        Hitbox boxB = new Hitbox(40, 40, 50, 50);
        Hitbox boxC = new Hitbox(100, 100, 20, 20);

        assertTrue(boxA.intersects(boxB), "Box A và B phải giao nhau");
        assertFalse(boxA.intersects(boxC), "Box A và C không được giao nhau");

        // Kiểm tra CombatManager
        double netDamage = CombatManager.calculateDamage(30.0, 10.0);
        assertEquals(20.0, netDamage);

        // Đảm bảo tối thiểu 1 sát thương
        double minDamage = CombatManager.calculateDamage(5.0, 50.0);
        assertEquals(1.0, minDamage);
    }

    @Test
    @DisplayName("Kiểm tra Vật phẩm tiêu hao Bánh mì D3 & Lon Bò Húc")
    void testConsumableItems() {
        player.setHp(40.0);
        BanhMiD3 banhMi = new BanhMiD3(0, 0);
        boolean consumed = banhMi.useItem(player);

        assertTrue(consumed, "Vật phẩm tiêu hao phải trả về true khi sử dụng");
        assertEquals(70.0, player.getHp(), "Bánh mì D3 phải hồi 30 HP");

        double initialSpd = player.getSpd();
        LonBoHuc boHuc = new LonBoHuc(0, 0);
        boHuc.useItem(player);
        assertEquals(initialSpd + 60.0, player.getSpd(), "Bò Húc phải tăng 60 SPD");
    }

    @Test
    @DisplayName("Kiểm tra Trang bị Thẻ sinh viên & Bút chì 2B")
    void testEquipmentItems() {
        double initialDef = player.getDef();
        TheSinhVien the = new TheSinhVien(0, 0);

        // Mặc trang bị
        the.useItem(player);
        assertTrue(the.isEquipped());
        assertEquals(initialDef + 8.0, player.getDef(), "Thẻ sinh viên phải tăng 8 DEF");

        // Tháo trang bị
        the.useItem(player);
        assertFalse(the.isEquipped());
        assertEquals(initialDef, player.getDef(), "Chỉ số phải trở về ban đầu khi tháo trang bị");
    }

    @Test
    @DisplayName("Kiểm tra Kho đồ và cơ chế Rơi / Nhặt vật phẩm")
    void testInventoryAndDropManager() {
        Inventory inv = player.getInventory();
        assertEquals(0, inv.size());

        ItemDropManager dropManager = new ItemDropManager();
        // Sinh vật phẩm ngay tại vị trí Player
        dropManager.spawnDrop(new BanhMiD3(player.getX(), player.getY()), player.getX(), player.getY());
        assertEquals(1, dropManager.getDroppedItems().size());

        // Cập nhật va chạm
        dropManager.update(0.016, player);
        assertEquals(0, dropManager.getDroppedItems().size(), "Vật phẩm rơi phải biến mất sau khi nhặt");
        assertEquals(1, inv.size(), "Vật phẩm phải được thêm vào Inventory của Player");
    }
}

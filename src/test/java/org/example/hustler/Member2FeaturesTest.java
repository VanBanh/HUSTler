package org.example.hustler;

import org.example.hustler.combat.AttackHitbox;
import org.example.hustler.combat.AttackType;
import org.example.hustler.combat.CombatManager;
import org.example.hustler.combat.Hitbox;
import org.example.hustler.entity.Player;
import org.example.hustler.entity.TrainingDummy;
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
 * Bộ kiểm thử đơn vị cập nhật cho toàn bộ các tính năng mới của Thành viên 2:
 * 1. Di chuyển dừng tức thời, Coyote Time, Double Jump.
 * 2. Kỹ năng Dash (Lướt).
 * 3. Hệ thống Combo và Sạc Năng lượng (Energy).
 * 4. Nhặt đồ thủ công bằng phím [S].
 * 5. Cơ chế tiêu thụ và trang bị trong Inventory.
 */
class Member2FeaturesTest {

    private Player player;
    private TrainingDummy dummy;

    @BeforeEach
    void setUp() {
        player = new Player(100.0, 500.0);
        dummy = new TrainingDummy(200.0, 500.0);
    }

    @Test
    @DisplayName("Kiểm tra di chuyển dừng tức thì (không bị trôi trượt)")
    void testInstantStop() {
        player.moveHorizontal(1.0);
        assertEquals(player.getSpd(), player.getVx(), "Vận tốc di chuyển phải bằng spd");

        // Dừng bấm phím: moveHorizontal(0)
        player.moveHorizontal(0.0);
        assertEquals(0.0, player.getVx(), "Vận tốc ngang phải về 0 ngay lập tức khi thả phím");
    }

    @Test
    @DisplayName("Kiểm tra kỹ năng Dash (Lướt)")
    void testDashMechanic() {
        assertFalse(player.isDashing());
        boolean dashed = player.triggerDash();
        assertTrue(dashed, "Dash phải kích hoạt thành công");
        assertTrue(player.isDashing(), "Trạng thái dashing phải là true");
        assertTrue(player.isInvincible(), "Nhân vật phải bất tử trong khi dash");
        assertEquals(Player.DASH_SPEED, player.getVx(), "Vận tốc lướt phải đạt chuẩn DASH_SPEED");

        // Thử kích hoạt lại khi đang hồi chiêu
        boolean secondDash = player.triggerDash();
        assertFalse(secondDash, "Không được dash liên tục khi đang hồi chiêu");
    }

    @Test
    @DisplayName("Kiểm tra Double Jump hoạt động mượt mà khi Level >= 2")
    void testDoubleJump() {
        player.setOnGround(true, 560.0);
        assertTrue(player.canDoubleJump());

        // Nhảy lần 1
        player.triggerJump();
        assertTrue(player.getVy() < 0, "Nhảy lần 1 phải có vận tốc hướng lên trên");

        player.update(0.1); // Đang trên không
        // Nhảy lần 2 (Double Jump)
        player.triggerJump();
        assertTrue(player.getVy() < 0, "Double Jump phải đẩy nhân vật nảy lên lần nữa");
        assertFalse(player.canDoubleJump(), "Double Jump chỉ dùng 1 lần cho đến khi chạm đất");

        // Tiếp đất
        player.setOnGround(true, 560.0);
        assertTrue(player.canDoubleJump(), "Double Jump phải được nạp lại ngay khi chạm đất");
    }

    @Test
    @DisplayName("Kiểm tra Hệ thống Combo và Sạc Năng Lượng khi đánh trúng mục tiêu")
    void testComboAndEnergyGeneration() {
        assertEquals(0.0, player.getEnergy(), "Năng lượng ban đầu bằng 0");

        // Thực hiện đòn đánh thường [J]
        AttackHitbox normalAttack = player.executeComboAttack(false, false, "J");
        assertNotNull(normalAttack);
        assertEquals(AttackType.NORMAL_J, normalAttack.getType());

        // Tác động đòn đánh lên Dummy
        double damageDealt = CombatManager.resolveAttack(normalAttack, dummy);
        assertTrue(damageDealt > 0, "Đòn đánh phải gây sát thương lên Dummy");

        // Sạc năng lượng cho player
        player.addEnergy(normalAttack.getEnergyGenerated());
        assertTrue(player.getEnergy() > 0, "Năng lượng phải được tích lũy khi đánh trúng");

        // Thử combo Chém hất tung [W+J]
        player.update(0.5); // Hồi chiêu xong
        AttackHitbox uppercut = player.executeComboAttack(true, false, "J");
        assertNotNull(uppercut);
        assertEquals(AttackType.UPPERCUT_W_J, uppercut.getType());
    }

    @Test
    @DisplayName("Kiểm tra Chiêu cuối [U] tiêu tốn 50 Năng lượng, [I] tiêu tốn 100 Năng lượng")
    void testUltimateEnergyRequirement() {
        // Chưa đủ năng lượng (0/50), không thể dùng [U]
        AttackHitbox failedUlti = player.executeComboAttack(false, false, "U");
        assertNull(failedUlti, "Không thể dùng Ultimate [U] khi năng lượng dưới 50");

        // Nạp đủ 50 năng lượng
        player.addEnergy(50.0);
        AttackHitbox successUlti = player.executeComboAttack(false, false, "U");
        assertNotNull(successUlti, "Ultimate [U] phải thi triển thành công khi đủ 50 năng lượng");
        assertEquals(0.0, player.getEnergy(), "50 năng lượng phải bị trừ sau khi dùng [U]");

        // Nạp đủ 100 năng lượng cho Super Ultimate [I]
        player.update(1.0);
        player.addEnergy(100.0);
        AttackHitbox superUlti = player.executeComboAttack(false, false, "I");
        assertNotNull(superUlti, "Super Ultimate [I] phải kích hoạt khi đủ 100 năng lượng");
        assertEquals(0.0, player.getEnergy(), "Toàn bộ năng lượng bị tiêu thụ khi dùng [I]");
    }

    @Test
    @DisplayName("Kiểm tra Nhặt đồ thủ công bằng phím [S] (không tự động nhặt)")
    void testManualPickupWithKeyS() {
        ItemDropManager dropManager = new ItemDropManager();
        dropManager.spawnDrop(new BanhMiD3(player.getX(), player.getY()), player.getX(), player.getY());
        assertEquals(1, dropManager.getDroppedItems().size());

        // Đứng đè lên vật phẩm nhưng KHÔNG nhấn phím S (pressingPickup = false)
        dropManager.update(0.016, player, false);
        assertEquals(1, dropManager.getDroppedItems().size(), "Vật phẩm KHÔNG được tự động nhặt nếu chưa nhấn [S]");
        assertEquals(0, player.getInventory().size(), "Túi đồ vẫn trống");

        // Nhấn phím [S] (pressingPickup = true)
        dropManager.update(0.016, player, true);
        assertEquals(0, dropManager.getDroppedItems().size(), "Vật phẩm trên sàn phải biến mất sau khi nhấn [S]");
        assertEquals(1, player.getInventory().size(), "Vật phẩm phải vào túi đồ");
    }

    @Test
    @DisplayName("Kiểm tra sử dụng vật phẩm và trang bị Thẻ sinh viên, Bút chì 2B")
    void testItemsAndEquipmentToggle() {
        Inventory inv = player.getInventory();
        BanhMiD3 banhMi = new BanhMiD3(0, 0);
        TheSinhVien the = new TheSinhVien(0, 0);

        inv.addItem(banhMi);
        inv.addItem(the);
        assertEquals(2, inv.size());

        // Dùng Bánh mì D3 ở ô 0 -> tiêu hao và biến mất
        player.setHp(50.0);
        inv.useItem(0, player);
        assertEquals(80.0, player.getHp());
        assertEquals(1, inv.size(), "Vật phẩm tiêu hao phải tự tụt/xóa khỏi túi đồ");

        // Dùng Thẻ sinh viên (bây giờ tụt lại vị trí ô 0) -> Trang bị
        double initialDef = player.getDef();
        inv.useItem(0, player);
        assertTrue(the.isEquipped());
        assertEquals(initialDef + 8.0, player.getDef(), "Thẻ sinh viên phải tăng chỉ số phòng thủ");
        assertEquals(1, inv.size(), "Trang bị vẫn được giữ trong túi để có thể tháo ra");

        // Dùng lần 2 -> Tháo trang bị
        inv.useItem(0, player);
        assertFalse(the.isEquipped());
        assertEquals(initialDef, player.getDef(), "Chỉ số phải trở về như cũ khi tháo");
    }
}

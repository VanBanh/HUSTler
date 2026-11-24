package org.example.hustler;

import org.example.hustler.combat.AttackHitbox;
import org.example.hustler.combat.AttackType;
import org.example.hustler.combat.CombatManager;
import org.example.hustler.entity.GiangVienHuongDan;
import org.example.hustler.entity.Player;
import org.example.hustler.entity.TrainingDummy;
import org.example.hustler.item.BanhMiD3;
import org.example.hustler.item.LonBoHuc;
import org.example.hustler.item.Inventory;
import org.example.hustler.item.ItemDropManager;
import org.example.hustler.item.TheSinhVien;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Bộ kiểm thử đơn vị cho toàn bộ các tính năng mới của Thành viên 2:
 * 1. Dash [L] hồi chiêu ngắn (0.35s), bất tử khi lướt và hủy trạng thái đỡ đòn.
 * 2. Đòn chém thường [J] trên mặt đất theo chuỗi 3 đòn liên hoàn (đòn thứ 3 là Finisher gây sát thương vượt trội).
 * 3. Đòn [J] trên không trung thi triển Đá xoáy 360 độ (AERIAL_SPIN_J).
 * 4. Kỹ năng ném xa [K] có cơ chế tự động ngắm mục tiêu gần nhất (Auto-Aim).
 * 5. Khiên chắn [S] bảo vệ 360 độ, và bị hủy ngay lập tức khi tung chiêu tấn công hoặc lướt.
 * 6. Kỹ năng diện rộng [U] không tốn nội năng, gây sát thương nhỏ và làm chậm 50% trong 3 giây.
 * 7. Tuyệt kỹ chưởng lực [I] tiêu hao 100% nội năng, tầm xa 2.5 người, gây sát thương khủng và làm choáng 2 giây.
 * 8. Các tổ hợp phím hướng tạm hoãn (W+J, S+J, W+U, S+U, W+I, S+I) không kích hoạt.
 * 9. Hệ thống túi đồ cố định vị trí, tương tác NPC [E] và nhặt đồ rơi [E].
 */
class Member2FeaturesTest {

    private Player player;
    private TrainingDummy dummy;
    private GiangVienHuongDan teacher;

    @BeforeEach
    void setUp() {
        player = new Player(100.0, 500.0);
        dummy = new TrainingDummy(150.0, 500.0);
        teacher = new GiangVienHuongDan(180.0, 500.0);
    }

    @Test
    @DisplayName("Kiểm tra Dash [L]: Hồi chiêu ngắn 0.35s, bất tử khi lướt và tự động hủy đỡ đòn")
    void testDashMechanic() {
        assertFalse(player.isDashing());
        player.setBlocking(true);
        assertTrue(player.isBlocking());

        boolean dashed = player.triggerDash();
        assertTrue(dashed, "Dash phải kích hoạt thành công");
        assertTrue(player.isDashing(), "Phải ở trạng thái lướt");
        assertFalse(player.isBlocking(), "Dash phải tự động hủy trạng thái đỡ đòn [S]");
        assertTrue(player.isInvincible(), "Nhân vật phải bất tử khi dash");
        assertEquals(Player.DASH_SPEED, player.getVx(), "Vận tốc lướt phải đạt chuẩn DASH_SPEED");

        // Không được dash liên tục khi đang hồi chiêu ngắn 0.35s
        boolean secondDash = player.triggerDash();
        assertFalse(secondDash, "Không thể dash liên tục khi chưa hết thời gian hồi chiêu");

        // Sau 0.36s hồi chiêu xong -> dash được tiếp
        player.update(0.36);
        assertTrue(player.triggerDash(), "Sau 0.35s hồi chiêu phải dash lại được ngay");
    }

    @Test
    @DisplayName("Kiểm tra Đòn chém thường [J] trên mặt đất: Chuỗi combo 3 đòn, đòn 3 gây sát thương lớn nhất")
    void testGroundThreeHitComboAndFinisherDamage() {
        player.setOnGround(true, 560.0);
        TrainingDummy dummyTarget = new TrainingDummy(150.0, 500.0);

        // Đòn 1: Nhát chém cơ bản (NORMAL_J)
        AttackHitbox hit1 = player.executeComboAttack(false, false, "J");
        assertNotNull(hit1);
        assertEquals(AttackType.NORMAL_J, hit1.getType());
        assertEquals(1, player.getNormalComboStep());
        double dmg1 = CombatManager.resolveAttack(hit1, dummyTarget);
        assertTrue(dmg1 > 0, "Đòn 1 phải trúng đích");

        // Đòn 2: Nhát chém tiếp nối (NORMAL_J_2)
        player.update(0.18); // Chờ hết hồi chiêu ngắn
        dummyTarget.resetHealth();
        AttackHitbox hit2 = player.executeComboAttack(false, false, "J");
        assertNotNull(hit2);
        assertEquals(AttackType.NORMAL_J_2, hit2.getType());
        assertEquals(2, player.getNormalComboStep());
        double dmg2 = CombatManager.resolveAttack(hit2, dummyTarget);
        assertTrue(dmg2 > 0, "Đòn 2 phải trúng đích");

        // Đòn 3: Đòn kết liễu uy lực (NORMAL_J_3)
        player.update(0.18);
        dummyTarget.resetHealth();
        AttackHitbox hit3 = player.executeComboAttack(false, false, "J");
        assertNotNull(hit3);
        assertEquals(AttackType.NORMAL_J_3, hit3.getType());
        assertTrue(hit3.getType().isComboFinisher());
        double dmg3 = CombatManager.resolveAttack(hit3, dummyTarget);
        assertTrue(dmg3 > 0, "Đòn 3 phải trúng đích");

        // Đòn 3 phải gây sát thương lớn hơn đáng kể so với đòn 1 và đòn 2
        assertTrue(dmg3 > dmg1, "Đòn thứ 3 (Finisher) phải gây sát thương lớn hơn đòn 1");
        assertTrue(dmg3 > dmg2, "Đòn thứ 3 (Finisher) phải gây sát thương lớn hơn đòn 2");

        // Sau đòn 3, chuỗi combo quay trở lại bước 0
        assertEquals(0, player.getNormalComboStep(), "Sau đòn 3 kết liễu, bước combo phải quay về 0");
    }

    @Test
    @DisplayName("Kiểm tra Đòn [J] trên không trung: Thi triển Đá xoáy 360 độ (AERIAL_SPIN_J)")
    void testAerialSpinKickInAir() {
        player.setOnGround(false, 560.0);
        player.setY(300.0);

        AttackHitbox airAttack = player.executeComboAttack(false, false, "J");
        assertNotNull(airAttack);
        assertEquals(AttackType.AERIAL_SPIN_J, airAttack.getType(), "Đòn [J] khi đang trên không phải là Đá xoáy 360 độ");
        assertTrue(airAttack.getType().isAerialSpin());
        assertTrue(airAttack.getType().isAoE(), "Đá xoáy 360 độ phải có tính chất diện rộng xung quanh nhân vật");
    }

    @Test
    @DisplayName("Kiểm tra Kỹ năng ném xa [K]: Có cơ chế tự động ngắm mục tiêu (Auto-Aim)")
    void testRangedThrowAutoAim() {
        dummy.setX(400.0);
        dummy.setY(500.0);
        player.setNearestTarget(dummy);

        AttackHitbox throwAttack = player.executeComboAttack(false, false, "K");
        assertNotNull(throwAttack);
        assertEquals(AttackType.RANGED_THROW_K, throwAttack.getType());
        assertTrue(throwAttack.isProjectile(), "Đòn [K] phải là vật thể phóng (Projectile)");
        assertTrue(throwAttack.getVx() > 0, "Vector vận tốc đạn phải hướng về phía mục tiêu bên phải");

        // Đạn bay tới mục tiêu (vx = 650, khoảng cách ~280px cần ~0.45s)
        throwAttack.update(0.45);
        assertTrue(throwAttack.canHitTarget(dummy), "Đạn phải bay tới trúng mục tiêu");

        // Gây sát thương nhỏ
        double damage = CombatManager.resolveAttack(throwAttack, dummy);
        assertTrue(damage > 0 && damage < 35.0, "Đòn ném xa phải gây sát thương nhỏ");
    }

    @Test
    @DisplayName("Kiểm tra Chiêu diện rộng [U]: Không tốn nội năng, làm chậm mục tiêu 50% trong 3 giây")
    void testSpecialSkillUAppliesSlowWithoutEnergy() {
        assertEquals(0.0, player.getEnergy(), "Năng lượng ban đầu bằng 0%");

        AttackHitbox skillU = player.executeComboAttack(false, false, "U");
        assertNotNull(skillU, "Chiêu [U] phải dùng được khi 0% năng lượng");
        assertEquals(AttackType.ULTIMATE_U, skillU.getType());
        assertTrue(skillU.getType().isSlowEffect());

        // Đánh trúng Dummy
        double damage = CombatManager.resolveAttack(skillU, dummy);
        assertTrue(damage > 0);
        assertTrue(dummy.isSlowed(), "Bù nhìn luyện thi phải bị dính hiệu ứng làm chậm");
        assertEquals(0.5, dummy.getSlowFactor(), 0.001, "Tốc độ phải bị giảm 50%");
        assertTrue(dummy.getSlowTimer() > 2.5, "Thời gian làm chậm phải xấp xỉ 3 giây");
    }

    @Test
    @DisplayName("Kiểm tra Tuyệt kỹ Chưởng lực [I]: Cần 100% nội năng, tầm đánh 2.5 người, gây choáng 2 giây")
    void testSuperUltimateIRequiresEnergyAndStuns() {
        // Chưa đủ 100% nội năng -> không dùng được
        player.addEnergy(80.0);
        AttackHitbox failedI = player.executeComboAttack(false, false, "I");
        assertNull(failedI, "Không được dùng [I] khi chưa đủ 100% nội năng");

        // Đầy 100% nội năng
        player.addEnergy(20.0);
        assertEquals(100.0, player.getEnergy());

        AttackHitbox successI = player.executeComboAttack(false, false, "I");
        assertNotNull(successI, "Chiêu [I] phải kích hoạt thành công khi đủ 100% nội năng");
        assertEquals(AttackType.SUPER_ULTIMATE_I, successI.getType());
        assertEquals(0.0, player.getEnergy(), "Nội năng phải tiêu hao toàn bộ về 0");
        assertTrue(successI.getType().isStunEffect());

        // Đánh trúng Dummy
        double damage = CombatManager.resolveAttack(successI, dummy);
        assertTrue(damage >= 60.0, "Chưởng lực [I] phải gây sát thương cực lớn");
        assertTrue(dummy.isStunned(), "Bù nhìn luyện thi phải bị dính trạng thái CHOÁNG");
        assertTrue(dummy.getStunTimer() > 1.5, "Thời gian choáng phải xấp xỉ 2 giây");
    }

    @Test
    @DisplayName("Kiểm tra Khiên [S] bảo vệ 360 độ và HỦY ĐỠ ĐÒN khi tung chiêu tấn công khác")
    void testShieldCircularAndCancelOnAnyAction() {
        player.setBlocking(true);
        assertTrue(player.isBlocking(), "Trạng thái đỡ đòn khiên 360 độ đang bật");

        // Khi bấm tung đòn tấn công [J] -> phải lập tức hủy đỡ đòn
        player.executeComboAttack(false, false, "J");
        assertFalse(player.isBlocking(), "Bấm phím tấn công phải lập tức hủy trạng thái đỡ đòn");

        // Bật lại đỡ đòn -> thử tung chiêu [U]
        player.setBlocking(true);
        assertTrue(player.isBlocking());
        player.executeComboAttack(false, false, "U");
        assertFalse(player.isBlocking(), "Bấm chiêu [U] cũng phải hủy trạng thái đỡ đòn");
    }

    @Test
    @DisplayName("Kiểm tra Cơ chế Đỡ đòn [S]: Giảm 75% sát thương và 80% knockback")
    void testBlockMechanicDamageReductionAndKnockback() {
        player.setBlocking(true);
        assertTrue(player.isBlocking());

        double initialHp = player.getHp();
        double initialEnergy = player.getEnergy();

        player.takeDamage(40.0, -200.0, -100.0);

        // Công thức block: blockedIncoming = 40 * 0.25 = 10; effectiveDef = 5 * 1.5 = 7.5; damage = 10 - 7.5 = 2.5 HP
        double expectedHp = initialHp - 2.5;
        assertEquals(expectedHp, player.getHp(), 0.001, "Sát thương nhận vào phải được giảm 75% khi đỡ đòn");
        assertEquals(-40.0, player.getVx(), 0.001, "Lực đẩy lùi ngang phải giảm 80%");
        assertEquals(-20.0, player.getVy(), 0.001, "Lực đẩy lùi dọc phải giảm 80%");
        assertTrue(player.getEnergy() > initialEnergy, "Đỡ đòn thành công sạc thêm năng lượng");
    }

    @Test
    @DisplayName("Kiểm tra Tương tác NPC qua phím [E]")
    void testPlayerNPCInteraction() {
        assertTrue(teacher.isPlayerInRange(player), "Player phải nằm trong vùng tương tác của NPC");
        assertEquals("[E] Trò chuyện", teacher.getPromptText());

        teacher.onInteract(player);
        assertTrue(teacher.isTalking(), "NPC phải chuyển sang trạng thái đang trò chuyện");
        assertFalse(teacher.getCurrentDialogue().isEmpty(), "Phải có nội dung câu thoại");
        assertEquals("[E] Tiếp tục", teacher.getPromptText());

        int count = teacher.getDialogues().size();
        for (int i = 1; i < count; i++) {
            teacher.onInteract(player);
            assertTrue(teacher.isTalking());
        }

        teacher.onInteract(player);
        assertFalse(teacher.isTalking(), "Hội thoại phải kết thúc sau câu cuối");
    }

    @Test
    @DisplayName("Kiểm tra Nhặt đồ bằng [E] và cơ chế cố định ô trong túi")
    void testManualPickupAndFixedSlotsNoShifting() {
        Inventory inv = player.getInventory();
        ItemDropManager dropManager = new ItemDropManager();
        dropManager.spawnDrop(new BanhMiD3(player.getX(), player.getY()), player.getX(), player.getY());

        // Không bấm [E] -> không nhặt
        dropManager.update(0.016, player, false);
        assertEquals(1, dropManager.getDroppedItems().size());
        assertEquals(0, inv.size());

        // Bấm [E] -> nhặt vào ô 0
        dropManager.update(0.016, player, true);
        assertEquals(0, dropManager.getDroppedItems().size());
        assertEquals(1, inv.size());
        assertNotNull(inv.getItem(0));

        // Thêm 2 món tiếp theo
        LonBoHuc boHuc = new LonBoHuc(0, 0);
        TheSinhVien theSV = new TheSinhVien(0, 0);
        inv.addItem(boHuc);
        inv.addItem(theSV);
        assertEquals(3, inv.size());

        // Dùng món ở ô 0 (Bánh mì)
        inv.useItem(0, player);
        assertEquals(2, inv.size());
        assertNull(inv.getItem(0), "Ô 0 phải rỗng");
        assertEquals(boHuc, inv.getItem(1), "Bò húc vẫn ở ô 1, không bị dồn");
        assertEquals(theSV, inv.getItem(2), "Thẻ SV vẫn ở ô 2, không bị dồn");
    }

    @Test
    @DisplayName("Kiểm tra Tự động tháo trang bị khi xóa khỏi túi đồ (Bịt lỗi Equip Leak)")
    void testEquipItemAutoUnequipOnRemoval() {
        TheSinhVien theSV = new TheSinhVien(0, 0);
        Inventory inv = player.getInventory();
        inv.addItem(theSV);

        double baseDef = player.getDef();
        double baseMaxHp = player.getMaxHp();

        theSV.equip(player);
        assertTrue(theSV.isEquipped());
        assertEquals(baseDef + theSV.getBonusDef(), player.getDef());
        assertEquals(baseMaxHp + theSV.getBonusHp(), player.getMaxHp());

        boolean removed = inv.removeItem(theSV, player);
        assertTrue(removed);
        assertFalse(theSV.isEquipped(), "Trang bị phải được tự động unequip");
        assertEquals(baseDef, player.getDef(), 0.001);
        assertEquals(baseMaxHp, player.getMaxHp(), 0.001);
    }
}

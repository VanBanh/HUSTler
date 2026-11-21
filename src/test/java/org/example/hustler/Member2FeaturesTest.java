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
 * Bộ kiểm thử đơn vị cho toàn bộ các nâng cấp mới của Thành viên 2:
 * 1. Hoạt ảnh & cơ chế Dash (Lướt).
 * 2. Chiêu [U] KHÔNG CẦN TIÊU TỐN NỘI NĂNG (chỉ chiêu [I] cần 100%).
 * 3. Tương tác chuẩn mực giữa Player và NPC qua giao diện Interactable.
 * 4. Nhặt đồ thủ công bằng phím [E] và quản lý túi đồ.
 * 5. Cơ chế Đỡ đòn [S] giảm 75% sát thương và tăng tốc độ di chuyển lên 350 px/s.
 */
class Member2FeaturesTest {

    private Player player;
    private TrainingDummy dummy;
    private GiangVienHuongDan teacher;

    @BeforeEach
    void setUp() {
        player = new Player(100.0, 500.0);
        dummy = new TrainingDummy(180.0, 500.0);
        teacher = new GiangVienHuongDan(180.0, 500.0);
    }

    @Test
    @DisplayName("Kiểm tra Dash (Lướt) và cơ chế bất tử khi lướt")
    void testDashMechanic() {
        assertFalse(player.isDashing());
        boolean dashed = player.triggerDash();
        assertTrue(dashed, "Dash phải kích hoạt thành công");
        assertTrue(player.isDashing());
        assertTrue(player.isInvincible(), "Nhân vật phải bất tử khi dash");
        assertEquals(Player.DASH_SPEED, player.getVx(), "Vận tốc lướt phải đạt chuẩn DASH_SPEED");

        // Không được dash liên tục khi đang hồi chiêu
        boolean secondDash = player.triggerDash();
        assertFalse(secondDash);
    }

    @Test
    @DisplayName("Kiểm tra Chiêu [U] KHÔNG CẦN TIÊU TỐN NỘI NĂNG")
    void testSpecialSkillUDoesNotRequireEnergy() {
        assertEquals(0.0, player.getEnergy(), "Năng lượng ban đầu bằng 0%");

        // Thi triển chiêu [U] khi 0% năng lượng -> VẪN THI TRIỂN THÀNH CÔNG!
        AttackHitbox skillU = player.executeComboAttack(false, false, "U");
        assertNotNull(skillU, "Chiêu [U] phải thi triển được mà không cần nội năng");
        assertEquals(AttackType.ULTIMATE_U, skillU.getType());

        // Đánh trúng Dummy phải tích lũy năng lượng cho [I]
        double damage = CombatManager.resolveAttack(skillU, dummy);
        assertTrue(damage > 0);
        player.addEnergy(skillU.getEnergyGenerated());
        assertTrue(player.getEnergy() > 0, "Đòn [U] trúng đích phải giúp sạc năng lượng cho chiêu cuối");
    }

    @Test
    @DisplayName("Kiểm tra Cơ chế Combo: Bấm U/I/J/K trước rồi bấm phím di chuyển W/S sau để tung combo")
    void testPressAttackKeyFirstThenDirectionForCombo() {
        // 1. Test [U] trước rồi [W] sau -> Thiên Trụ Khí
        AttackHitbox initialU = player.executeComboAttack(false, false, "U");
        assertNotNull(initialU);
        assertEquals(AttackType.ULTIMATE_U, initialU.getType());
        assertTrue(player.canBranchCombo(), "Phải mở cửa sổ đệm cho phép bấm tiếp phím di chuyển");

        // Bấm tiếp phím W trong cửa sổ đệm
        AttackHitbox comboUW = player.executeComboAttack(true, false, player.getLastBaseActionKey());
        assertNotNull(comboUW, "Phải biến chuyển thành công thành combo");
        assertEquals(AttackType.HEAVEN_PILLAR_W_U, comboUW.getType(), "Đòn đánh phải là Thiên Trụ Khí");
        assertFalse(player.canBranchCombo(), "Cửa sổ đệm đã được tiêu thụ");

        // 2. Chờ hồi chiêu xong để test [J] trước rồi [S] sau -> Chém quét chân
        player.update(1.5);
        AttackHitbox initialJ = player.executeComboAttack(false, false, "J");
        assertNotNull(initialJ);
        assertEquals(AttackType.NORMAL_J, initialJ.getType());
        assertTrue(player.canBranchCombo());

        // Bấm tiếp phím S trong cửa sổ đệm
        AttackHitbox comboJS = player.executeComboAttack(false, true, player.getLastBaseActionKey());
        assertNotNull(comboJS);
        assertEquals(AttackType.LOW_SWEEP_S_J, comboJS.getType(), "Đòn đánh phải là Chém quét chân");
    }

    @Test
    @DisplayName("Kiểm tra Siêu Chiêu Cuối [I] bắt buộc đủ 100% Năng lượng")
    void testSuperUltimateIRequiresFullEnergy() {
        // Năng lượng < 100 -> không thể dùng [I]
        player.addEnergy(80.0);
        AttackHitbox failedI = player.executeComboAttack(false, false, "I");
        assertNull(failedI, "Không được dùng [I] khi chưa đủ 100% năng lượng");

        // Đầy 100% năng lượng
        player.addEnergy(20.0);
        assertEquals(100.0, player.getEnergy());
        AttackHitbox successI = player.executeComboAttack(false, false, "I");
        assertNotNull(successI, "Siêu chiêu cuối [I] phải kích hoạt thành công khi đầy 100% năng lượng");
        assertEquals(0.0, player.getEnergy(), "Năng lượng phải tiêu thụ về 0 sau khi dùng [I]");
    }

    @Test
    @DisplayName("Kiểm tra Tương tác mượt mà giữa Player và NPC (Interactable)")
    void testPlayerNPCInteraction() {
        // Player đứng ở x = 100, Teacher ở x = 180 (khoảng cách 80px nằm trong tầm tương tác)
        assertTrue(teacher.isPlayerInRange(player), "Player phải nằm trong vùng tương tác của NPC");
        assertEquals("[E] Trò chuyện", teacher.getPromptText());

        // Bấm phím [E] để tương tác lần 1
        teacher.onInteract(player);
        assertTrue(teacher.isTalking(), "NPC phải chuyển sang trạng thái đang trò chuyện");
        assertFalse(teacher.getCurrentDialogue().isEmpty(), "Phải có nội dung câu thoại");
        assertEquals("[E] Tiếp tục", teacher.getPromptText());

        // Bấm [E] tiếp tục đọc hết hội thoại
        int count = teacher.getDialogues().size();
        for (int i = 1; i < count; i++) {
            teacher.onInteract(player);
            assertTrue(teacher.isTalking());
        }

        // Bấm [E] ở câu cuối cùng -> kết thúc hội thoại
        teacher.onInteract(player);
        assertFalse(teacher.isTalking(), "Hội thoại phải kết thúc sau câu cuối");
    }

    @Test
    @DisplayName("Kiểm tra Nhặt đồ thủ công bằng [E] và cơ chế cố định ô (KHÔNG dồn sang trái khi dùng)")
    void testManualPickupAndFixedSlotsNoShifting() {
        Inventory inv = player.getInventory();
        ItemDropManager dropManager = new ItemDropManager();
        dropManager.spawnDrop(new BanhMiD3(player.getX(), player.getY()), player.getX(), player.getY());

        // Không bấm [E] -> không nhặt
        dropManager.update(0.016, player, false);
        assertEquals(1, dropManager.getDroppedItems().size());
        assertEquals(0, inv.size());

        // Bấm [E] -> nhặt vào túi (vào ô 0)
        dropManager.update(0.016, player, true);
        assertEquals(0, dropManager.getDroppedItems().size());
        assertEquals(1, inv.size());
        assertNotNull(inv.getItem(0));

        // Thêm 2 món tiếp theo vào ô 1 và ô 2
        LonBoHuc boHuc = new LonBoHuc(0, 0);
        TheSinhVien theSV = new TheSinhVien(0, 0);
        inv.addItem(boHuc);
        inv.addItem(theSV);
        assertEquals(3, inv.size());
        assertEquals(boHuc, inv.getItem(1));
        assertEquals(theSV, inv.getItem(2));

        // DÙNG VẬT PHẨM TẠI Ô 0 (Bánh Mì D3)
        inv.useItem(0, player);
        assertEquals(2, inv.size(), "Số lượng vật phẩm giảm còn 2");

        // ĐẢM BẢO CÁC MÓN KHÁC KHÔNG BỊ DỒN SANG TRÁI:
        assertNull(inv.getItem(0), "Ô 0 phải trở thành rỗng (null)");
        assertEquals(boHuc, inv.getItem(1), "Bò Húc vẫn ở nguyên ô 1, tuyệt đối không bị dồn sang ô 0");
        assertEquals(theSV, inv.getItem(2), "Thẻ Sinh Viên vẫn ở nguyên ô 2, không bị dồn sang ô 1");

        // Nhặt vật phẩm mới: phải tự động lấp vào ô 0 đang trống
        BanhMiD3 newBread = new BanhMiD3(0, 0);
        inv.addItem(newBread);
        assertEquals(newBread, inv.getItem(0), "Vật phẩm mới nhặt phải lấp vào ô 0 đang trống");
        assertEquals(boHuc, inv.getItem(1));
        assertEquals(theSV, inv.getItem(2));
    }

    @Test
    @DisplayName("Kiểm tra Cơ chế Đỡ đòn [S]: Giảm 75% sát thương, 80% knockback và tăng năng lượng phản đòn")
    void testBlockMechanicDamageReductionAndKnockback() {
        assertFalse(player.isBlocking(), "Mặc định không trong trạng thái đỡ đòn");

        // Bật trạng thái đỡ đòn
        player.setBlocking(true);
        assertTrue(player.isBlocking());

        double initialHp = player.getHp();
        double initialEnergy = player.getEnergy();

        // Nhận đòn 40 sát thương với knockback (-200, -100) khi ĐANG ĐỠ ĐÒN
        player.takeDamage(40.0, -200.0, -100.0);

        // Công thức block: blockedIncoming = 40 * 0.25 = 10; effectiveDef = 5 * 1.5 = 7.5; damage = 10 - 7.5 = 2.5 HP
        double expectedHp = initialHp - 2.5;
        assertEquals(expectedHp, player.getHp(), 0.001, "Sát thương nhận vào phải được giảm thiểu mạnh mẽ khi đỡ đòn");

        // Knockback giảm 80% (chỉ còn 20%): -200 * 0.20 = -40; -100 * 0.20 = -20
        assertEquals(-40.0, player.getVx(), 0.001, "Lực đẩy lùi ngang phải giảm 80%");
        assertEquals(-20.0, player.getVy(), 0.001, "Lực đẩy lùi dọc phải giảm 80%");

        // Tích lũy năng lượng phản đòn
        assertTrue(player.getEnergy() > initialEnergy, "Đỡ đòn thành công phải sạc thêm năng lượng phản đòn");

        // Thả đỡ đòn
        player.setBlocking(false);
        assertFalse(player.isBlocking());
    }

    @Test
    @DisplayName("Kiểm tra Tốc độ di chuyển nhân vật tăng lên 350 px/s")
    void testPlayerSpeedIncrease() {
        assertEquals(350.0, player.getSpd(), "Tốc độ di chuyển Player phải đạt mức nhanh nhẹn 350.0 px/s");
    }

    @Test
    @DisplayName("Kiểm tra Đòn đánh AoE diện rộng trúng nhiều mục tiêu")
    void testAoEAttackHitsMultipleTargets() {
        TrainingDummy dummy1 = new TrainingDummy(180.0, 500.0);
        TrainingDummy dummy2 = new TrainingDummy(220.0, 500.0);

        AttackHitbox aoeAttack = player.executeComboAttack(false, false, "U");
        assertNotNull(aoeAttack);
        assertTrue(aoeAttack.getType().isAoE(), "Chiêu [U] phải là chiêu diện rộng AoE");

        double dmg1 = CombatManager.resolveAttack(aoeAttack, dummy1);
        double dmg2 = CombatManager.resolveAttack(aoeAttack, dummy2);

        assertTrue(dmg1 > 0, "Quái 1 phải nhận sát thương từ chiêu AoE");
        assertTrue(dmg2 > 0, "Quái 2 phải nhận sát thương từ chiêu AoE");
        assertEquals(2, aoeAttack.getHitTargets().size(), "Chiêu AoE phải ghi nhận cả 2 mục tiêu");

        // Đánh lại cùng mục tiêu trong cùng 1 lần vung chiêu -> không gây thêm sát thương
        double duplicateDmg = CombatManager.resolveAttack(aoeAttack, dummy1);
        assertEquals(0.0, duplicateDmg, "Cùng một quái không được nhận sát thương trùng lặp");
    }

    @Test
    @DisplayName("Kiểm tra Tự động tháo trang bị khi xóa khỏi túi đồ (Bịt lỗi Equip Leak)")
    void testEquipItemAutoUnequipOnRemoval() {
        TheSinhVien theSV = new TheSinhVien(0, 0);
        Inventory inv = player.getInventory();
        inv.addItem(theSV);

        double baseDef = player.getDef();
        double baseMaxHp = player.getMaxHp();

        // Mặc trang bị vào
        theSV.equip(player);
        assertTrue(theSV.isEquipped());
        assertEquals(baseDef + theSV.getBonusDef(), player.getDef(), "Chỉ số DEF phải tăng khi mặc");
        assertEquals(baseMaxHp + theSV.getBonusHp(), player.getMaxHp(), "Chỉ số Max HP phải tăng khi mặc");

        // Xóa khỏi túi đồ bằng removeItem(item, player)
        boolean removed = inv.removeItem(theSV, player);
        assertTrue(removed);
        assertFalse(theSV.isEquipped(), "Trang bị phải được tự động unequip");
        assertEquals(baseDef, player.getDef(), 0.001, "Chỉ số DEF phải trở về mức ban đầu");
        assertEquals(baseMaxHp, player.getMaxHp(), 0.001, "Chỉ số Max HP phải trở về mức ban đầu");
    }

    @Test
    @DisplayName("Kiểm tra Chặn lỗi spam combo [W+J]/[W+U] bay lên cao vô hạn (Infinite Fly Fix)")
    void testSpammingAirComboDoesNotInfiniteFly() {
        // Cho player ở trên không trung
        player.setOnGround(false, 560.0);
        player.setY(300.0);
        player.setVy(0.0);
        assertTrue(player.canAirUppercut(), "Lần đầu ở trên không được phép dùng 1 lần hất tung");

        // Tung chiêu Uppercut lần 1 trên không
        AttackHitbox firstUppercut = player.executeComboAttack(true, false, "J");
        assertNotNull(firstUppercut);
        assertTrue(player.getVy() < 0, "Lần đầu trên không được hất tung nhẹ");
        assertFalse(player.canAirUppercut(), "Đã dùng xong lượt hất tung trên không");

        // Chờ hết hồi chiêu và tiếp tục spam [W+J] trên không khi CHƯA CHẠM ĐẤT
        player.update(0.5);
        double currentVyBeforeSpam = player.getVy();
        AttackHitbox secondUppercut = player.executeComboAttack(true, false, "J");
        assertNotNull(secondUppercut);
        // Không được cấp thêm vận tốc âm (-350) nữa để tránh bay vô hạn
        assertTrue(player.getVy() >= 0.0, "Spam lần 2 trên không không được cấp thêm lực bay lên vô hạn");

        // Thử ép Player bay lên sát trần (y = -10, vy = -400) -> phải bị chặn ở ceiling y = 12 và vy = 0
        player.setY(10.0);
        player.setVy(-400.0);
        player.update(0.016);
        assertEquals(12.0, player.getY(), 0.001, "Nhân vật phải bị chặn ở trần phòng (y = 12), không bay mất khỏi màn hình");
        assertEquals(0.0, player.getVy(), 0.001, "Vận tốc bay lên phải bị triệt tiêu khi chạm trần phòng");

        // Tiếp đất -> hồi lại lượt hất tung
        player.setOnGround(true, 560.0);
        assertTrue(player.canAirUppercut(), "Tiếp đất phải hồi lại lượt hất tung trên không");
    }
}

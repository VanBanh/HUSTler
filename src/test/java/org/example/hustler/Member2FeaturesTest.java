package org.example.hustler;

import org.example.hustler.combat.AttackHitbox;
import org.example.hustler.combat.AttackType;
import org.example.hustler.combat.CombatManager;
import org.example.hustler.entity.Player;
import org.example.hustler.entity.enemy.TrainingDummy;
import org.example.hustler.entity.npc.GiangVienHuongDan;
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
 * Bộ kiểm thử đơn vị cho toàn bộ các tính năng hoàn chỉnh của Thành viên 2:
 * 1. Dash [L] hồi chiêu 0.65s (có thời gian hồi rõ ràng), bất tử khi lướt và hủy đỡ đòn.
 * 2. Đòn chém thường [J] 3 đòn liên hoàn (đòn thứ 3 là Finisher gây sát thương vượt trội).
 * 3. Đòn [J] trên không thi triển Đá xoáy 360 độ (AERIAL_SPIN_J).
 * 4. Kỹ năng bắn xa [K] có Auto-Aim khóa mục tiêu và bẻ lái Homing.
 * 5. Khiên chắn [S] bảo vệ 360 độ và hủy đỡ đòn ngay lập tức khi tung chiêu tấn công.
 * 6. Kỹ năng diện rộng [U] không tốn nội năng, làm chậm 50% trong 3 giây.
 * 7. Tuyệt kỹ chưởng lực [I] tốn 100% nội năng, tầm xa 2.5 người, gây sát thương khủng và làm choáng 2 giây.
 * 8. Các tổ hợp Combo hoàn chỉnh:
 *    - J+S: Chém quét chân (LOW_SWEEP_S_J)
 *    - J+W: Đá cao hất tung (UPPERCUT_W_J)
 *    - U+S: Sóng hình sin (SINE_WAVE_S_U)
 *    - U+W: Vũ điệu lơ lửng 3s và bắn tia 45 độ (AIR_BARRAGE_W_U & AIR_DART_45)
 *    - I+W: Thạch trụ tri thức từ đất trồi lên cách 2.5 người, tốn 50% nội năng (GROUND_ERUPTION_W_I)
 *    - I+S: Tích phân mặt tồn tại 3s hút nhẹ kẻ địch cách 2.5 người, tốn 50% nội năng (SURFACE_INTEGRAL_S_I)
 * 9. Hệ thống túi đồ cố định vị trí, tương tác NPC [E] và nhặt đồ rơi [E].
 */
class Member2FeaturesTest {

    private Player player;
    private TrainingDummy dummy;
    private GiangVienHuongDan teacher;

    @BeforeEach
    void setUp() {
        player = new Player(100.0, 500.0);
        player.setOnGround(true, 560.0);
        dummy = new TrainingDummy(150.0, 500.0);
        teacher = new GiangVienHuongDan(180.0, 500.0);
    }

    @Test
    @DisplayName("Kiểm tra Dash [L]: Hồi chiêu 0.65s, bất tử khi lướt và tự động hủy đỡ đòn")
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

        // Không được dash liên tục khi đang hồi chiêu 0.65s
        boolean secondDash = player.triggerDash();
        assertFalse(secondDash, "Không thể dash liên tục khi chưa hết thời gian hồi chiêu");

        // Sau 0.40s vẫn chưa hồi chiêu xong (0.40 < 0.65)
        player.update(0.40);
        assertFalse(player.triggerDash(), "Sau 0.40s chưa đủ 0.65s thì chưa được dash");

        // Thêm 0.30s (tổng cộng 0.70s > 0.65s) -> hồi chiêu xong, dash được tiếp
        player.update(0.30);
        assertTrue(player.triggerDash(), "Sau khi đủ thời gian hồi chiêu phải dash lại được ngay");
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
        player.update(0.18);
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
    @DisplayName("Kiểm tra Kỹ năng bắn xa [K]: Có cơ chế tự động ngắm mục tiêu (Auto-Aim), không có knockback và tầm đạn giảm 1 nửa")
    void testRangedThrowAutoAim() {
        dummy.setX(400.0);
        dummy.setY(500.0);
        player.setNearestTarget(dummy);

        AttackHitbox shootAttack = player.executeComboAttack(false, false, "K");
        assertNotNull(shootAttack);
        assertEquals(AttackType.RANGED_THROW_K, shootAttack.getType());
        assertTrue(shootAttack.isProjectile(), "Đòn [K] phải là đạn bắn vật thể (Projectile)");
        assertEquals(dummy, shootAttack.getHomingTarget(), "Đạn phải gắn mục tiêu homing");
        assertTrue(shootAttack.getVx() > 0, "Vector vận tốc đạn phải hướng về phía mục tiêu bên phải");
        assertEquals(0.0, shootAttack.getKnockbackX(), 0.001, "Đạn K không còn đẩy lùi ngang");
        assertEquals(0.0, shootAttack.getKnockbackY(), 0.001, "Đạn K không còn đẩy lùi dọc");
        assertEquals(0.55, shootAttack.getRemainingDuration(), 0.001, "Thời gian tồn tại của đạn K giảm còn 0.55s (1 nửa bản cũ)");

        // Đạn bay tới mục tiêu (vx = 750 px/s, khoảng cách ~280px cần ~0.40s)
        shootAttack.update(0.40);
        assertTrue(shootAttack.canHitTarget(dummy), "Đạn phải bay tới trúng mục tiêu");

        // Gây sát thương nhỏ
        double damage = CombatManager.resolveAttack(shootAttack, dummy);
        assertTrue(damage > 0 && damage < 35.0, "Đòn bắn xa phải gây sát thương nhỏ");
    }

    @Test
    @DisplayName("Kiểm tra Đã bỏ toàn bộ tổ hợp J/U/I + S/W: chỉ kích hoạt chiêu đơn lẻ tương ứng")
    void testNoCombosWithSOrW() {
        player.setOnGround(true, 560.0);
        player.setEnergy(100.0);

        AttackHitbox jWithS = player.executeComboAttack(false, true, "J");
        assertNotNull(jWithS);
        assertEquals(AttackType.NORMAL_J, jWithS.getType(), "J+S phải ra đánh thường J");

        player.update(0.30);
        AttackHitbox uWithW = player.executeComboAttack(true, false, "U");
        assertNotNull(uWithW);
        assertEquals(AttackType.ULTIMATE_U, uWithW.getType(), "U+W phải ra chiêu U đơn lẻ");

        player.update(0.70);
        AttackHitbox iWithS = player.executeComboAttack(false, true, "I");
        assertNotNull(iWithS);
        assertEquals(AttackType.SUPER_ULTIMATE_I, iWithS.getType(), "I+S phải ra chiêu I đơn lẻ");
    }

    @Test
    @DisplayName("Kiểm tra Đạn K biến mất ngay khi trúng địch (không bị kẹt giật lại)")
    void testProjectileKDisappearsOnHit() {
        player.setOnGround(true, 560.0);
        // Đặt dummy ngay sát hitbox đạn để chạm nhau
        dummy.setX(115.0);
        dummy.setY(490.0);
        player.setNearestTarget(dummy);

        AttackHitbox shootAttack = player.executeComboAttack(false, false, "K");
        assertNotNull(shootAttack);
        assertTrue(shootAttack.isActive());

        // Phân giải va chạm
        double dmg = CombatManager.resolveAttack(shootAttack, dummy);
        assertTrue(dmg > 0);
        assertFalse(shootAttack.isActive(), "Đạn [K] sau khi chạm mục tiêu phải lập tức biến mất (isActive = false)");
    }

    @Test
    @DisplayName("Kiểm tra Khi dùng U, I hoặc đánh thường J: nhân vật bị khóa hoàn toàn (không di chuyển, nhảy, thủ hay chèn động tác)")
    void testSkillULocksPlayerMovementUntilFinished() {
        player.setOnGround(true, 560.0);
        double startX = player.getX();

        AttackHitbox skillU = player.executeComboAttack(false, false, "U");
        assertNotNull(skillU);
        assertTrue(player.isCastingSkillU());
        assertTrue(player.isActionLocked());

        // Khi dùng U: không thể di chuyển, nhảy, thủ, dash hay chèn chiêu khác
        player.moveHorizontal(1.0);
        player.triggerJump();
        player.setBlocking(true);
        assertFalse(player.triggerDash(), "Không thể dash khi đang dùng U");
        assertNull(player.executeComboAttack(false, false, "K"), "Không thể chèn chiêu K khi đang dùng U");
        assertFalse(player.isBlocking(), "Không thể thủ S khi đang dùng U");
        assertTrue(player.isOnGround(), "Không thể nhảy khi đang dùng U");
        assertEquals(0.0, player.getVx(), 0.001, "Người chơi không thể di chuyển khi vòng tròn U đang tồn tại");
        player.update(0.10);
        assertEquals(startX, player.getX(), 0.001, "Tọa độ X phải đứng yên hoàn toàn");

        // Sau khi U biến mất (thời gian tồn tại 0.40s) và hết cooldown (0.65s)
        player.update(0.60);
        assertFalse(player.isCastingSkillU(), "Chiêu U đã hết hiệu lực");
        assertFalse(player.isActionLocked());
        player.moveHorizontal(1.0);
        assertTrue(player.getVx() > 0, "Sau khi U biến mất người chơi di chuyển lại bình thường");

        // Kiểm tra khóa hành động khi đang đánh thường [J]
        AttackHitbox normalJ = player.executeComboAttack(false, false, "J");
        assertNotNull(normalJ);
        assertTrue(player.isActionLocked(), "Đang đánh thường J phải khóa hành động");
        assertEquals(0.0, player.getVx(), 0.001, "Đang đánh thường J phải đứng yên");
        player.triggerJump();
        player.setBlocking(true);
        assertTrue(player.isOnGround(), "Không thể nhảy khi đang đánh thường J");
        assertFalse(player.isBlocking(), "Không thể thủ khi đang đánh thường J");
        assertNull(player.executeComboAttack(false, false, "K"), "Không thể chèn động tác khác khi đang đánh thường J");
        player.update(0.20);
        assertFalse(player.isActionLocked(), "Sau khi đòn J kết thúc phải mở khóa hành động");

        // Kiểm tra khóa hành động khi đang tung chiêu [I]
        player.setEnergy(100.0);
        AttackHitbox skillI = player.executeComboAttack(false, false, "I");
        assertNotNull(skillI);
        assertTrue(player.isActionLocked(), "Đang tung chiêu I phải khóa hành động");
        player.moveHorizontal(1.0);
        player.triggerJump();
        player.setBlocking(true);
        assertFalse(player.triggerDash(), "Không thể dash khi đang tung chiêu I");
        assertTrue(player.isOnGround(), "Không thể nhảy khi đang tung chiêu I");
        assertFalse(player.isBlocking(), "Không thể thủ khi đang tung chiêu I");
        assertEquals(0.0, player.getVx(), 0.001, "Đang tung chiêu I không thể di chuyển");
        player.update(0.70);
        assertFalse(player.isActionLocked(), "Sau khi chiêu I kết thúc phải mở khóa hành động");
    }

    @Test
    @DisplayName("Kiểm tra Trên không KHÔNG THỂ thủ S, chỉ có đánh thường J và bắn thường K")
    void testAirRestrictionsJAndKAllowedNoShield() {
        player.setOnGround(false, 560.0);
        player.setY(300.0);

        // 1. Không thể thủ S khi ở trên không
        player.setBlocking(true);
        assertFalse(player.isBlocking(), "Không được phép bật khiên thủ S khi đang trên không!");

        // 2. Các chiêu U, I không thể thi triển khi đang trên không
        assertNull(player.executeComboAttack(false, false, "U"), "Không thể dùng U trên không");
        assertNull(player.executeComboAttack(false, false, "I"), "Không thể dùng I trên không");

        // 3. Phím J trên không thi triển thành công Đá xoáy 360 độ
        AttackHitbox airJ = player.executeComboAttack(false, false, "J");
        assertNotNull(airJ, "Trên không được phép thi triển phím J");
        assertEquals(AttackType.AERIAL_SPIN_J, airJ.getType());

        // 4. Phím K trên không thi triển thành công Bắn đạn Auto-aim
        player.update(0.30);
        AttackHitbox airK = player.executeComboAttack(false, false, "K");
        assertNotNull(airK, "Trên không được phép thi triển phím K (bắn thường)");
        assertEquals(AttackType.RANGED_THROW_K, airK.getType());
    }

    @Test
    @DisplayName("Kiểm tra Chiêu diện rộng [U]: Không tốn nội năng, làm chậm mục tiêu 50% trong 3 giây")
    void testSpecialSkillUAppliesSlowWithoutEnergy() {
        player.setEnergy(0.0); // Đặt về 0% để kiểm chứng không tiêu hao năng lượng
        assertEquals(0.0, player.getEnergy(), "Năng lượng kiểm thử bằng 0%");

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
        player.setEnergy(80.0);
        AttackHitbox failedI = player.executeComboAttack(false, false, "I");
        assertNull(failedI, "Không được dùng [I] khi chưa đủ 100% nội năng");

        player.setEnergy(100.0);
        assertEquals(100.0, player.getEnergy());

        AttackHitbox successI = player.executeComboAttack(false, false, "I");
        assertNotNull(successI, "Chiêu [I] phải kích hoạt thành công khi đủ 100% nội năng");
        assertEquals(AttackType.SUPER_ULTIMATE_I, successI.getType());
        assertEquals(0.0, player.getEnergy(), "Nội năng phải tiêu hao toàn bộ về 0");
        assertTrue(successI.getType().isStunEffect());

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

        // Chờ đòn [J] kết thúc (0.18s), bật lại đỡ đòn -> thử tung chiêu [U]
        player.update(0.20);
        player.setBlocking(true);
        assertTrue(player.isBlocking());
        player.executeComboAttack(false, false, "U");
        assertFalse(player.isBlocking(), "Bấm chiêu [U] cũng phải hủy trạng thái đỡ đòn");
    }

    @Test
    @DisplayName("Kiểm tra Cơ chế Khiên Độ Bền [S]: Hấp thụ 100% Max HP, giữ chắc chân trên sàn, vỡ khiên không cooldown & hồi ngay")
    void testBlockMechanicDamageReductionAndKnockback() {
        player.setEnergy(0.0); // Reset energy về 0 để kiểm tra sạc năng lượng khi đỡ đòn
        player.setBlocking(true);
        assertTrue(player.isBlocking());
        assertEquals(100.0, player.getMaxShieldHp(), 0.001, "Khiên mặc định bằng 100% Max HP (100/100)");
        assertEquals(100.0, player.getShieldHp(), 0.001);

        double initialHp = player.getHp();
        double initialEnergy = player.getEnergy();

        // Đòn 1 (40 dmg < 100 khiên): hấp thụ trọn vẹn, 0 mất HP, vẫn bám sàn & giữ nguyên trạng thái đỡ đòn!
        double hpLost1 = player.takeDamage(40.0, -200.0, -100.0);
        assertEquals(0.0, hpLost1, 0.001, "Khiên còn độ bền phải hấp thụ 100% sát thương thay cho HP");
        assertEquals(initialHp, player.getHp(), 0.001);
        assertEquals(60.0, player.getShieldHp(), 0.001, "Độ bền khiên phải giảm đúng lượng sát thương hấp thụ");
        assertTrue(player.isOnGround(), "Đỡ đòn thành công tuyệt đối không được hất nhân vật rời mặt đất");
        assertTrue(player.isBlocking(), "Đỡ đòn thứ 1 không được tự tắt khiên");
        assertEquals(-40.0, player.getVx(), 0.001, "Lực đẩy lùi ngang phải giảm 80%");
        assertEquals(0.0, player.getVy(), 0.001, "Đỡ đòn không bị nhấc dọc lên không");
        assertTrue(player.getEnergy() > initialEnergy, "Đỡ đòn thành công sạc thêm năng lượng");

        // Qua i-frame ngắn (0.25s) và đỡ tiếp Đòn 2 (35 dmg < 60 khiên): vẫn tiếp tục đỡ được!
        player.update(0.25);
        double hpLost2 = player.takeDamage(35.0, -200.0, -100.0);
        assertEquals(0.0, hpLost2, 0.001);
        assertEquals(25.0, player.getShieldHp(), 0.001);
        assertTrue(player.isBlocking(), "Vẫn phải đỡ được đòn thứ 2 liên tiếp khi khiên chưa vỡ");

        // Đòn 3 (45 dmg >= 25 khiên còn lại): VỠ KHIÊN (không có cooldown khóa nút [S])!
        player.update(0.25);
        double hpLost3 = player.takeDamage(45.0, -200.0, -100.0);
        assertTrue(player.isShieldJustBroke(), "Sát thương vượt độ bền khiên phải kích hoạt sự kiện Vỡ Khiên");
        assertFalse(player.isShieldBroken(), "Không còn khóa cooldown vỡ khiên (shieldBreakCooldown = 0)");
        assertEquals(0.0, player.getShieldBreakTimer(), 0.001);
        assertFalse(player.isBlocking(), "Vỡ khiên phải tắt trạng thái đỡ đòn hiện tại");
        assertTrue(player.isStunned(), "Vỡ khiên gây khựng ngắn (Guard Break)");
        assertEquals(0.0, player.getShieldHp(), 0.001);
        assertTrue(hpLost3 > 0.0, "Sát thương tràn sau khi vỡ khiên phải gây một phần sát thương lên HP");

        // Ngay sau khựng vỡ khiên 0.55s: khiên ĐÃ tự hồi ngay (không delay, không cooldown 3s) và bật lại được ngay!
        player.setOnGround(true, 560.0);
        player.update(0.55);
        assertFalse(player.isStunned(), "Hết khựng ngắn 0.5s");
        assertTrue(player.getShieldHp() > 15.0, "Khiên phải tự hồi ngay lập tức sau khi vỡ mà không chờ cooldown");
        player.setBlocking(true);
        assertTrue(player.isBlocking(), "Phải bật lại được khiên ngay mà không bị khóa cooldown");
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

        dropManager.update(0.016, player, false);
        assertEquals(1, dropManager.getDroppedItems().size());
        assertEquals(0, inv.size());

        dropManager.update(0.016, player, true);
        assertEquals(0, dropManager.getDroppedItems().size());
        assertEquals(1, inv.size());
        assertNotNull(inv.getItem(0));

        LonBoHuc boHuc = new LonBoHuc(0, 0);
        TheSinhVien theSV = new TheSinhVien(0, 0);
        inv.addItem(boHuc);
        inv.addItem(theSV);
        assertEquals(3, inv.size());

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

    @Test
    @DisplayName("Kiểm tra hiệu ứng Khống chế (Slow / Stun) và khả năng CHẶN CHOÁNG / LÀM CHẬM khi bật Khiên [S]")
    void testPlayerSlowAndStunCrowdControl() {
        // 1. Khi bật Khiên [S]: chặn hoàn toàn Slow và Stun (trừ nhẹ độ bền khiên khi chặn Stun)
        player.setBlocking(true);
        double shieldBefore = player.getShieldHp();
        player.applySlow(1.0, 0.5);
        assertFalse(player.isSlowed(), "Đang bật khiên phải chặn được hiệu ứng Làm Chậm");

        player.applyStun(0.5);
        assertFalse(player.isStunned(), "Đang bật khiên còn độ bền phải ĐỠ ĐƯỢC CHOÁNG");
        assertTrue(player.isBlocking(), "Chặn choáng khi còn đủ độ bền không được làm tắt khiên");
        assertEquals(shieldBefore - Player.SHIELD_STUN_BLOCK_COST, player.getShieldHp(), 0.001);

        // 2. Khi hạ Khiên: trúng Slow & Stun bình thường
        player.setBlocking(false);
        player.applySlow(1.0, 0.5);
        assertTrue(player.isSlowed());
        player.moveHorizontal(1.0);
        assertEquals(player.getSpd() * 0.5, player.getVx(), 0.001, "Tốc độ di chuyển phải giảm 50% khi bị Slow");

        player.applyStun(0.5);
        assertTrue(player.isStunned());
        assertFalse(player.isBlocking(), "Khi bị choáng không thể bật khiên");
        assertEquals(0.0, player.getVx(), 0.001, "Choáng phải khóa vận tốc ngang về 0");
        assertFalse(player.triggerDash(), "Không thể Dash khi đang bị Choáng");
        assertNull(player.executeComboAttack(false, false, "J"), "Không thể tấn công khi đang bị Choáng");

        player.update(0.6);
        assertFalse(player.isStunned(), "Hết thời gian choáng phải được giải phóng");
        player.update(0.5);
        assertFalse(player.isSlowed(), "Hết thời gian làm chậm phải phục hồi tốc độ bình thường");
    }

    @Test
    @DisplayName("Kiểm tra mặc-tháo EquipmentItem liên tục KHÔNG hồi máu miễn phí")
    void testEquipmentToggleDoesNotHealPlayer() {
        TheSinhVien theSV = new TheSinhVien(0, 0);
        player.setHp(50.0);
        double baseMaxHp = player.getMaxHp();

        for (int i = 0; i < 5; i++) {
            theSV.equip(player);
            assertEquals(baseMaxHp + theSV.getBonusHp(), player.getMaxHp(), 0.001);
            assertEquals(50.0, player.getHp(), 0.001, "Mặc trang bị chỉ tăng trần MaxHP, không tự hồi HP");

            theSV.unequip(player);
            assertEquals(baseMaxHp, player.getMaxHp(), 0.001);
            assertEquals(50.0, player.getHp(), 0.001, "Tháo trang bị giữ nguyên HP khi HP <= MaxHP");
        }
    }

    @Test
    @DisplayName("Kiểm tra các hàm cầu nối TV3 trên Player (getCenterX/Y, isDead, takeDamage 1 tham số)")
    void testPlayerTv3BridgeHelpers() {
        assertEquals(player.getX() + player.getWidth() * 0.5, player.getCenterX(), 0.001);
        assertEquals(player.getY() + player.getHeight() * 0.5, player.getCenterY(), 0.001);
        assertFalse(player.isDead());

        double hpBefore = player.getHp();
        double dealt = player.takeDamage(25.0);
        assertTrue(dealt > 0.0);
        assertEquals(hpBefore - dealt, player.getHp(), 0.001);

        player.setHp(0.0);
        assertTrue(player.isDead(), "Khi HP = 0 thì isDead() phải trả về true");
    }

    @Test
    @DisplayName("Kiểm tra Lon Bò Húc tăng tốc hợp lệ và tôn trọng trần MAX_BOOSTED_SPEED")
    void testLonBoHucSpeedBoostRespectsCap() {
        double startSpd = player.getSpd();
        LonBoHuc firstCan = new LonBoHuc(0, 0);
        firstCan.applyEffect(player);
        assertEquals(Math.min(LonBoHuc.MAX_BOOSTED_SPEED, startSpd + 60.0), player.getSpd(), 0.001);

        for (int i = 0; i < 10; i++) {
            new LonBoHuc(0, 0).applyEffect(player);
        }
        assertEquals(LonBoHuc.MAX_BOOSTED_SPEED, player.getSpd(), 0.001,
                "Uống nhiều Lon Bò Húc không được vượt trần tốc độ MAX_BOOSTED_SPEED");

        // Nếu tốc độ hiện tại vốn đã vượt trần (do trang bị/lên cấp), uống Bò Húc không được làm giảm tốc
        player.setSpd(LonBoHuc.MAX_BOOSTED_SPEED + 40.0);
        new LonBoHuc(0, 0).applyEffect(player);
        assertEquals(LonBoHuc.MAX_BOOSTED_SPEED + 40.0, player.getSpd(), 0.001);
    }

    @Test
    @DisplayName("Kiểm tra Double Jump chỉ cho nhảy tối đa 2 lần, không nhảy liên tục khi đang rơi")
    void testDoubleJumpStrictlyLimitedEvenWhenFalling() {
        player.setOnGround(true, 560.0);

        // Nhảy lần 1 (mặt đất)
        player.triggerJump();
        assertFalse(player.isOnGround());
        assertTrue(player.getVy() < 0, "Nhảy lần 1 phải bật lên trên");
        assertTrue(player.canDoubleJump(), "Sau nhảy lần 1 phải còn 1 lần Double Jump");

        // Cho bay lên rồi bắt đầu rơi (vy >= 0) và gọi setOnGround(false) liên tục mỗi frame
        for (int i = 0; i < 30; i++) {
            player.update(0.02);
            player.setOnGround(false, 560.0);
        }
        assertTrue(player.getVy() >= 0, "Nhân vật phải đang rơi xuống");
        assertEquals(0.0, player.getCoyoteTimer(), 0.001, "Đang rơi giữa không trung tuyệt đối không được nạp lại Coyote Time");

        // Nhảy lần 2 (Double Jump)
        player.triggerJump();
        assertTrue(player.getVy() < 0, "Double Jump phải bật lên lần 2");
        assertFalse(player.canDoubleJump(), "Sau Double Jump phải hết lượt nhảy trên không");

        // Tiếp tục bay lên đỉnh rồi rơi xuống, gọi setOnGround(false) mỗi frame
        for (int i = 0; i < 35; i++) {
            player.update(0.02);
            player.setOnGround(false, 560.0);
        }
        double vyBeforeThirdJump = player.getVy();
        assertTrue(vyBeforeThirdJump > 0, "Nhân vật phải đang rơi tự do sau Double Jump");

        // Thử bấm nhảy lần 3 giữa không trung -> KHÔNG ĐƯỢC NHẢY!
        player.triggerJump();
        assertEquals(vyBeforeThirdJump, player.getVy(), 0.001, "Không được phép nhảy lần 3 khi chưa chạm đất");
        assertFalse(player.canDoubleJump());
    }
}

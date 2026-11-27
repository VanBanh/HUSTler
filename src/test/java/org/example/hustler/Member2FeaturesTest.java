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
    @DisplayName("Kiểm tra Cơ chế bấm U trước rồi bấm W/S liền kề để biến chuyển (Morph) thành Combo U+W và U+S")
    void testComboMorphingUThenWOrS() {
        player.setOnGround(true, 560.0);

        // 1. Bấm U trước -> tạo đòn U diện rộng
        AttackHitbox firstU = player.executeComboAttack(false, false, "U");
        assertNotNull(firstU);
        assertEquals(AttackType.ULTIMATE_U, firstU.getType());
        assertTrue(player.isCastingSkillU());

        // 2. Ngay sau đó (trong cửa sổ đệm comboBranchTimer), bấm W liền kề -> chuyển đổi ngay thành U+W!
        AttackHitbox morphUW = player.executeComboAttack(true, false, "U");
        assertNotNull(morphUW, "Bấm U trước rồi W sau phải kích hoạt thành công combo U+W!");
        assertEquals(AttackType.AIR_BARRAGE_W_U, morphUW.getType());
        assertFalse(firstU.isActive(), "Đòn U trước đó phải được hủy và thay thế bởi U+W");

        // 3. Chờ U+W kết thúc (1.5s) và hết hồi chiêu 0.65s (tổng cộng 2.2s), người chơi đáp đất và thử tiếp U trước rồi S sau
        player.update(2.20);
        assertTrue(player.isOnGround(), "Sau khi U+W kết thúc người chơi phải đáp đất");
        AttackHitbox secondU = player.executeComboAttack(false, false, "U");
        assertNotNull(secondU);
        assertEquals(AttackType.ULTIMATE_U, secondU.getType());

        // Bấm S liền kề sau đó -> biến chuyển thành U+S sóng hình sin!
        AttackHitbox morphUS = player.executeComboAttack(false, true, "U");
        assertNotNull(morphUS, "Bấm U trước rồi S sau phải kích hoạt thành công combo U+S!");
        assertEquals(AttackType.SINE_WAVE_S_U, morphUS.getType());
        assertFalse(secondU.isActive(), "Đòn U trước đó phải được hủy và thay thế bởi U+S");
        assertEquals(0.75, morphUS.getRemainingDuration(), 0.001, "Sóng sin U+S có tầm bay 0.75s dài hơn K (0.55s) một chút");
    }

    @Test
    @DisplayName("Kiểm tra Combo [U+S] Sóng hình sin và [U+W] Lơ lửng 1.5s bắn tia 45 độ, khóa vị trí và đáp đất ban đầu")
    void testCombosUSAndUW() {
        player.setOnGround(true, 560.0);
        double startX = player.getX();

        // 1. Combo [U+S]: Sóng hình sin tốc độ cao (760 px/s)
        AttackHitbox sineWave = player.executeComboAttack(false, true, "U");
        assertNotNull(sineWave);
        assertEquals(AttackType.SINE_WAVE_S_U, sineWave.getType());
        assertTrue(sineWave.isSineWave());
        assertTrue(sineWave.isProjectile());
        assertEquals(760.0, Math.abs(sineWave.getVx()), 0.001, "Tốc độ sóng hình sin phải đạt 760 px/s");

        // Cập nhật vị trí dao động sóng sin
        double initialY = sineWave.getBounds().y();
        sineWave.update(0.08);
        assertNotEquals(initialY, sineWave.getBounds().y(), "Tọa độ Y của sóng sin phải dao động");

        // 2. Combo [U+W]: Lơ lửng trên không trong 1.5s, không thể di chuyển hay đổi hướng
        player.update(0.70); // Chờ hết hồi chiêu 0.65s
        AttackHitbox barrage = player.executeComboAttack(true, false, "U");
        assertNotNull(barrage);
        assertEquals(AttackType.AIR_BARRAGE_W_U, barrage.getType());
        assertFalse(player.isOnGround(), "Khi kích hoạt U+W người chơi phải ở trên không");

        // Trong thời gian lơ lửng, thử di chuyển ngang bằng phím A/D -> phải bị khóa không di chuyển
        player.moveHorizontal(1.0);
        player.update(0.20);
        assertEquals(startX, player.getX(), 0.001, "Tọa độ X phải bị khóa cố định trong lúc thi triển U+W");

        boolean hasDart = player.getActiveAttacks().stream()
                .anyMatch(a -> a.getType() == AttackType.AIR_DART_45);
        assertTrue(hasDart, "Phải định kỳ sản sinh tia đạn 45 độ bắn xuống mặt đất");

        // Sau khi trôi qua hết 1.5s (0.2s + 1.35s = 1.55s > 1.5s) -> người chơi phải đáp đất chuẩn xác tại đúng vị trí ban đầu
        player.update(1.35);
        assertTrue(player.isOnGround(), "Sau 1.5s người chơi phải tự động đáp đất");
        assertEquals(startX, player.getX(), 0.001, "Người chơi phải đáp đất chuẩn xác tại đúng tọa độ X ban đầu");
        assertEquals(560.0 - player.getHeight(), player.getY(), 0.001, "Người chơi phải đáp đất tại mặt sàn");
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
    @DisplayName("Kiểm tra Vùng không gian U khiến người chơi không thể di chuyển cho đến khi biến mất")
    void testSkillULocksPlayerMovementUntilFinished() {
        player.setOnGround(true, 560.0);
        double startX = player.getX();

        AttackHitbox skillU = player.executeComboAttack(false, false, "U");
        assertNotNull(skillU);
        assertTrue(player.isCastingSkillU());

        // Người chơi cố gắng di chuyển bằng phím A/D -> vx phải bằng 0 và không di chuyển được
        player.moveHorizontal(1.0);
        assertEquals(0.0, player.getVx(), 0.001, "Người chơi không thể di chuyển khi vòng tròn U đang tồn tại");
        player.update(0.10);
        assertEquals(startX, player.getX(), 0.001, "Tọa độ X phải đứng yên hoàn toàn");

        // Sau khi U biến mất (thời gian tồn tại 0.40s)
        player.update(0.35);
        assertFalse(player.isCastingSkillU(), "Chiêu U đã hết hiệu lực");
        player.moveHorizontal(1.0);
        assertTrue(player.getVx() > 0, "Sau khi U biến mất người chơi di chuyển lại bình thường");
    }

    @Test
    @DisplayName("Kiểm tra Combo [I+W] Thạch trụ tri thức và [I+S] Tích phân mặt hút địch (tiêu hao 50% MP)")
    void testCombosIWAndIS() {
        player.setOnGround(true, 560.0);
        player.setEnergy(40.0);
        assertNull(player.executeComboAttack(true, false, "I"), "Không được dùng [I+W] khi năng lượng < 50%");
        assertNull(player.executeComboAttack(false, true, "I"), "Không được dùng [I+S] khi năng lượng < 50%");

        player.setEnergy(100.0);
        assertEquals(100.0, player.getEnergy());

        // 1. Dùng combo [I+W]: Địa trụ tri thức trồi lên từ sàn cách 2.5 người (~160px)
        AttackHitbox eruption = player.executeComboAttack(true, false, "I");
        assertNotNull(eruption);
        assertEquals(AttackType.GROUND_ERUPTION_W_I, eruption.getType());
        assertEquals(50.0, player.getEnergy(), "Dùng [I+W] chỉ tiêu hao 50% MP, còn lại 50%");
        assertTrue(eruption.getType().isGroundEruption());
        assertEquals(560.0 - eruption.getBounds().height(), eruption.getBounds().y(), 0.001, "Địa trụ phải trồi từ mặt sàn phòng lên");

        // 2. Dùng tiếp combo [I+S] với 50% MP còn lại: Tích phân mặt hút địch tồn tại 3s
        player.update(0.70); // Chờ hết hồi chiêu ngắn 0.65s
        AttackHitbox vortex = player.executeComboAttack(false, true, "I");
        assertNotNull(vortex);
        assertEquals(AttackType.SURFACE_INTEGRAL_S_I, vortex.getType());
        assertEquals(0.0, player.getEnergy(), "Dùng [I+S] tiêu hao nốt 50% MP về 0%");
        assertTrue(vortex.getType().isSurfaceIntegral());
        assertEquals(3.0, vortex.getRemainingDuration(), 0.001, "Tích phân mặt phải tồn tại trong 3 giây");

        // 3. Kiểm tra nhịp khựng lại 0.22s vận chiêu và sau đó người chơi hoạt động bình thường
        assertTrue(player.getCastPauseTimer() > 0, "Khi vừa xuất chiêu I+S, người chơi có 1 nhịp khựng lại vận chiêu");
        player.moveHorizontal(1.0);
        assertEquals(0.0, player.getVx(), 0.001, "Trong nhịp khựng vận chiêu, không di chuyển ngang");

        // Sau khi hết nhịp khựng vận chiêu (0.22s): người chơi di chuyển và hoạt động bình thường
        player.update(0.25);
        assertEquals(0.0, player.getCastPauseTimer(), 0.001, "Đã hết nhịp khựng vận chiêu");
        player.moveHorizontal(1.0);
        assertTrue(player.getVx() > 0, "Sau nhịp khựng vận chiêu, người chơi di chuyển hoàn toàn bình thường");
        assertTrue(vortex.isActive(), "Tích phân mặt vẫn tiếp tục tồn tại độc lập hút quái");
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

        // Bật lại đỡ đòn -> thử tung chiêu [U]
        player.setBlocking(true);
        assertTrue(player.isBlocking());
        player.executeComboAttack(false, false, "U");
        assertFalse(player.isBlocking(), "Bấm chiêu [U] cũng phải hủy trạng thái đỡ đòn");
    }

    @Test
    @DisplayName("Kiểm tra Cơ chế Đỡ đòn [S]: Giảm 75% sát thương và 80% knockback")
    void testBlockMechanicDamageReductionAndKnockback() {
        player.setEnergy(0.0); // Reset energy về 0 để kiểm tra sạc năng lượng khi đỡ đòn
        player.setBlocking(true);
        assertTrue(player.isBlocking());

        double initialHp = player.getHp();
        double initialEnergy = player.getEnergy();

        player.takeDamage(40.0, -200.0, -100.0);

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
}

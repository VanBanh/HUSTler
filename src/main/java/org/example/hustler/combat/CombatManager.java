package org.example.hustler.combat;

/**
 * Điều phối các tương tác chiến đấu, tính toán sát thương dựa trên chỉ số
 * phòng thủ (DEF) và kích hoạt phản xạ trúng đòn (invincibility frame / knockback).
 */
public final class CombatManager {

    private CombatManager() {
        // Lớp tiện ích không khởi tạo
    }

    /**
     * Tính toán lượng sát thương thực nhận sau khi giảm trừ qua phòng ngự.
     * Đảm bảo luôn gây tối thiểu 1 điểm sát thương nếu đòn đánh trúng đích.
     *
     * @param rawDamage Sát thương gốc của kỹ năng
     * @param targetDef Chỉ số phòng thủ của đối phương
     * @return Lượng sát thương thực tế
     */
    public static double calculateDamage(double rawDamage, double targetDef) {
        if (rawDamage <= 0) {
            return 0.0;
        }
        double effectiveDef = Math.max(0, targetDef);
        double netDamage = rawDamage - effectiveDef;
        return Math.max(1.0, netDamage);
    }

    /**
     * Xử lý tương tác khi một đòn đánh chạm vào một thực thể có khả năng chiến đấu.
     *
     * @param attack Đòn đánh đang hoạt động
     * @param target Mục tiêu bị tấn công
     * @return Lượng sát thương gây ra (> 0 nếu trúng đích, 0 nếu trượt hoặc mục tiêu đang bất tử)
     */
    public static double resolveAttack(AttackHitbox attack, Combatable target) {
        if (attack == null || !attack.isActive() || target == null || !target.isAlive()) {
            return 0.0;
        }

        if (target.isInvincible() || !attack.canHitTarget(target)) {
            return 0.0; // Đối phương đang trong khung thời gian bất tử (i-frames) hoặc đã trúng đòn
        }

        if (attack.getBounds().intersects(target.getHitbox())) {
            double rawDamage = attack.getDamage();
            boolean blockedByPlayerShield = (target instanceof org.example.hustler.entity.Player p && p.isBlocking());
            double actualDamage = target.takeDamage(rawDamage, attack.getKnockbackX(), attack.getKnockbackY());
            boolean stillBlocked = blockedByPlayerShield
                    && (target instanceof org.example.hustler.entity.Player p && p.isBlocking());

            // Áp dụng hiệu ứng khống chế (Slow / Stun) nếu mục tiêu không chặn trọn bằng khiên
            if (!stillBlocked) {
                if (attack.getType().isSlowEffect()) {
                    target.applySlow(3.0, 0.5); // Giảm 50% tốc độ trong 3 giây
                }
                if (attack.getType().isStunEffect()) {
                    target.applyStun(2.0);      // Làm choáng bất động trong 2 giây
                }
            }

            attack.registerHit(target);
            if (attack.isProjectile() && attack.getType() == AttackType.RANGED_THROW_K) {
                attack.deactivate(); // Đạn K chạm mục tiêu lập tức biến mất, không giật lại
            }
            return actualDamage;
        }

        return 0.0;
    }
}

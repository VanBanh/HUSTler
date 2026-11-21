package org.example.hustler.combat;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

import java.util.HashSet;
import java.util.Set;

/**
 * Quản lý vùng đòn đánh tức thời (Attack Hitbox), sát thương, lực đẩy lùi
 * và hiệu ứng thị giác sắc nét cho từng loại chiêu thức.
 */
public class AttackHitbox {

    private final AttackType type;
    private Hitbox bounds;
    private final double damage;
    private final double energyGenerated;
    private final double knockbackX;
    private final double knockbackY;
    private double remainingDuration;
    private boolean active;
    private final Set<Combatable> hitTargets;

    public AttackHitbox(AttackType type, Hitbox bounds, double damageBonus, boolean facingRight) {
        this.type = type;
        this.bounds = bounds;
        this.damage = type.getDamage() + damageBonus;
        this.energyGenerated = type.getEnergyGenerated();
        this.knockbackX = facingRight ? type.getKnockbackX() : -type.getKnockbackX();
        this.knockbackY = type.getKnockbackY();
        this.remainingDuration = type.getActiveDuration();
        this.active = true;
        this.hitTargets = new HashSet<>();
    }

    public void update(double deltaTime) {
        if (!active) {
            return;
        }
        remainingDuration -= deltaTime;
        if (remainingDuration <= 0) {
            active = false;
        }
    }

    public void render(GraphicsContext gc) {
        if (!active || bounds == null) {
            return;
        }

        // 1. Hiệu ứng đặc biệt cho Thiên Trụ Khí [W+U] / [U+W] (Cột sáng năng lượng thẳng đứng)
        if (type == AttackType.HEAVEN_PILLAR_W_U) {
            // Cột hào quang xanh ngọc Cyan
            gc.setFill(Color.color(0.0, 0.9, 1.0, 0.45));
            gc.fillRect(bounds.x(), bounds.y(), bounds.width(), bounds.height());

            // Lõi năng lượng trắng sáng giữa cột
            gc.setFill(Color.color(1.0, 1.0, 1.0, 0.75));
            gc.fillRect(bounds.x() + (bounds.width() / 2.0) - 7, bounds.y(), 14, bounds.height());

            // Viền điện quang
            gc.setStroke(Color.web("#00E5FF"));
            gc.setLineWidth(2.5);
            gc.strokeRect(bounds.x(), bounds.y(), bounds.width(), bounds.height());
            return;
        }

        // 2. Siêu Chiêu Cuối Tối Thượng [I]
        if (type.isSuperUltimateI()) {
            gc.setFill(Color.color(0.9, 0.2, 1.0, 0.48));
            gc.fillRect(bounds.x(), bounds.y(), bounds.width(), bounds.height());
            gc.setStroke(Color.web("#F1C40F"));
            gc.setLineWidth(3.2);
            gc.strokeRect(bounds.x(), bounds.y(), bounds.width(), bounds.height());
            return;
        }

        // 3. Kỹ năng đặc biệt [U] (Sóng Xung Kích / Hải Triều Địa Chấn)
        if (type.isSpecialSkillU()) {
            gc.setFill(Color.color(0.0, 0.85, 1.0, 0.40));
            gc.fillRect(bounds.x(), bounds.y(), bounds.width(), bounds.height());
            gc.setStroke(Color.web("#00E5FF"));
            gc.setLineWidth(2.5);
            gc.strokeRect(bounds.x(), bounds.y(), bounds.width(), bounds.height());
            return;
        }

        // 4. Đòn mạnh [K]
        if (type == AttackType.HEAVY_K || type == AttackType.AERIAL_SLAM_W_K || type == AttackType.GROUND_QUAKE_S_K) {
            gc.setFill(Color.color(1.0, 0.45, 0.0, 0.40));
            gc.fillRect(bounds.x(), bounds.y(), bounds.width(), bounds.height());
            gc.setStroke(Color.web("#FF6F00"));
            gc.setLineWidth(2.0);
            gc.strokeRect(bounds.x(), bounds.y(), bounds.width(), bounds.height());
            return;
        }

        // 5. Đòn thường [J]
        gc.setFill(Color.color(1.0, 0.15, 0.15, 0.35));
        gc.fillRect(bounds.x(), bounds.y(), bounds.width(), bounds.height());
        gc.setStroke(Color.web("#E53935"));
        gc.setLineWidth(1.8);
        gc.strokeRect(bounds.x(), bounds.y(), bounds.width(), bounds.height());
    }

    public AttackType getType() {
        return type;
    }

    public Hitbox getBounds() {
        return bounds;
    }

    public double getDamage() {
        return damage;
    }

    public double getEnergyGenerated() {
        return energyGenerated;
    }

    public double getKnockbackX() {
        return knockbackX;
    }

    public double getKnockbackY() {
        return knockbackY;
    }

    public boolean isActive() {
        return active;
    }

    public void deactivate() {
        this.active = false;
    }

    public boolean canHitTarget(Combatable target) {
        if (!active || target == null || hitTargets.contains(target)) {
            return false;
        }
        if (!type.isAoE() && !hitTargets.isEmpty()) {
            return false; // Chiêu đơn mục tiêu chỉ được đánh trúng 1 mục tiêu duy nhất
        }
        return true;
    }

    public void registerHit(Combatable target) {
        if (target != null) {
            hitTargets.add(target);
        }
    }

    public boolean hasHitTarget() {
        return !hitTargets.isEmpty();
    }

    public void markHit() {
        // Tương thích ngược: Đánh dấu đã trúng ít nhất một mục tiêu
    }

    public Set<Combatable> getHitTargets() {
        return hitTargets;
    }
}

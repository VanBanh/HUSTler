package org.example.hustler.combat;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

/**
 * Quản lý vùng đòn đánh tức thời (Attack Hitbox), sát thương, lực đẩy lùi
 * và lượng năng lượng sạc được theo loại chiêu thức (AttackType).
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
    private boolean hasHitTarget;

    public AttackHitbox(AttackType type, Hitbox bounds, double damageBonus, boolean facingRight) {
        this.type = type;
        this.bounds = bounds;
        this.damage = type.getDamage() + damageBonus;
        this.energyGenerated = type.getEnergyGenerated();
        this.knockbackX = facingRight ? type.getKnockbackX() : -type.getKnockbackX();
        this.knockbackY = type.getKnockbackY();
        this.remainingDuration = type.getActiveDuration();
        this.active = true;
        this.hasHitTarget = false;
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

        // Đổi màu sắc hiển thị theo từng phân cấp chiêu thức
        if (type.isSuperUltimateI()) {
            // Chiêu cuối tối thượng [I]: Tím sấm sét và vàng hoàng kim
            gc.setFill(Color.color(0.9, 0.2, 1.0, 0.45));
            gc.fillRect(bounds.x(), bounds.y(), bounds.width(), bounds.height());
            gc.setStroke(Color.web("#F1C40F"));
            gc.setLineWidth(3.2);
            gc.strokeRect(bounds.x(), bounds.y(), bounds.width(), bounds.height());
        } else if (type.isSpecialSkillU()) {
            // Kỹ năng đặc biệt [U] (không tốn năng lượng): Xanh ngọc Cyan rực rỡ
            gc.setFill(Color.color(0.0, 0.85, 1.0, 0.40));
            gc.fillRect(bounds.x(), bounds.y(), bounds.width(), bounds.height());
            gc.setStroke(Color.web("#00E5FF"));
            gc.setLineWidth(2.5);
            gc.strokeRect(bounds.x(), bounds.y(), bounds.width(), bounds.height());
        } else if (type == AttackType.HEAVY_K || type == AttackType.AERIAL_SLAM_W_K || type == AttackType.GROUND_QUAKE_S_K) {
            // Đòn mạnh [K]: Cam lửa
            gc.setFill(Color.color(1.0, 0.45, 0.0, 0.40));
            gc.fillRect(bounds.x(), bounds.y(), bounds.width(), bounds.height());
            gc.setStroke(Color.web("#FF6F00"));
            gc.setLineWidth(2.0);
            gc.strokeRect(bounds.x(), bounds.y(), bounds.width(), bounds.height());
        } else {
            // Đòn thường [J]: Đỏ chiến đấu
            gc.setFill(Color.color(1.0, 0.15, 0.15, 0.35));
            gc.fillRect(bounds.x(), bounds.y(), bounds.width(), bounds.height());
            gc.setStroke(Color.web("#E53935"));
            gc.setLineWidth(1.8);
            gc.strokeRect(bounds.x(), bounds.y(), bounds.width(), bounds.height());
        }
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

    public boolean hasHitTarget() {
        return hasHitTarget;
    }

    public void markHit() {
        this.hasHitTarget = true;
    }
}

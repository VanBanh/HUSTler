package org.example.hustler.combat;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.util.HashSet;
import java.util.Set;

/**
 * Quản lý vùng đòn đánh tức thời (Attack Hitbox), sát thương, lực đẩy lùi
 * và hiệu ứng thị giác sắc nét cho từng loại chiêu thức và tổ hợp combo.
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

    // Cơ chế đạn ném xa (Projectile Motion) & Auto-Aim
    private double currentVx;
    private double currentVy;
    private final boolean projectile;
    private Combatable homingTarget;

    public AttackHitbox(AttackType type, Hitbox bounds, double damageBonus, boolean facingRight) {
        this(type, bounds, damageBonus, facingRight, 0.0, 0.0, false);
    }

    public AttackHitbox(AttackType type, Hitbox bounds, double damageBonus, boolean facingRight,
                        double vx, double vy, boolean projectile) {
        this.type = type;
        this.bounds = bounds;
        this.damage = type.getDamage() + damageBonus;
        this.energyGenerated = type.getEnergyGenerated();
        this.knockbackX = facingRight ? type.getKnockbackX() : -type.getKnockbackX();
        this.knockbackY = type.getKnockbackY();
        this.remainingDuration = type.getActiveDuration();
        this.active = true;
        this.hitTargets = new HashSet<>();
        this.currentVx = vx;
        this.currentVy = vy;
        this.projectile = projectile;
    }

    public void setHomingTarget(Combatable target) {
        this.homingTarget = target;
    }

    public Combatable getHomingTarget() {
        return homingTarget;
    }

    public void update(double deltaTime) {
        if (!active) {
            return;
        }

        // 1. Quỹ đạo đạn Homing Auto-Aim (Chiêu [K])
        if (homingTarget != null && homingTarget.isAlive() && projectile) {
            double currentCenterX = bounds.x() + bounds.width() / 2.0;
            double currentCenterY = bounds.y() + bounds.height() / 2.0;
            double targetCenterX = homingTarget.getHitbox().x() + homingTarget.getHitbox().width() / 2.0;
            double targetCenterY = homingTarget.getHitbox().y() + homingTarget.getHitbox().height() / 2.0;
            double dx = targetCenterX - currentCenterX;
            double dy = targetCenterY - currentCenterY;
            double dist = Math.hypot(dx, dy);
            if (dist > 8.0) {
                double speed = Math.hypot(currentVx, currentVy);
                if (speed < 600.0) speed = 720.0;
                double steerFactor = Math.min(1.0, 16.0 * deltaTime);
                currentVx = currentVx * (1.0 - steerFactor) + (dx / dist * speed) * steerFactor;
                currentVy = currentVy * (1.0 - steerFactor) + (dy / dist * speed) * steerFactor;
            }
        }

        // 2. Chuyển động đạn vật thể (Projectile Motion)
        if (projectile) {
            this.bounds = new Hitbox(
                    bounds.x() + currentVx * deltaTime,
                    bounds.y() + currentVy * deltaTime,
                    bounds.width(),
                    bounds.height()
            );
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

        double cx = bounds.x() + bounds.width() / 2.0;
        double cy = bounds.y() + bounds.height() / 2.0;

        // 1. Đòn bắn xa [K] (Auto-Aim Projectile Bullet)
        if (type.isRanged() && type == AttackType.RANGED_THROW_K) {
            double angle = Math.toDegrees(Math.atan2(currentVy, currentVx));
            gc.save();
            gc.translate(cx, cy);
            gc.rotate(angle);

            // Vệt đuôi sao chổi rực rỡ
            gc.setFill(Color.color(0.0, 0.85, 1.0, 0.45));
            gc.fillPolygon(new double[]{-24, 0, -24}, new double[]{-6, 0, 6}, 3);

            // Đầu đạn năng lượng phát sáng
            gc.setFill(Color.web("#00E5FF"));
            gc.fillOval(-10, -10, 20, 20);
            gc.setFill(Color.web("#FFF59D"));
            gc.fillOval(-6, -6, 12, 12);
            gc.setStroke(Color.web("#F1C40F"));
            gc.setLineWidth(1.8);
            gc.strokeOval(-10, -10, 20, 20);
            gc.restore();

            // Nhãn hiển thị Auto-Aim
            gc.setFont(Font.font("SansSerif", FontWeight.BOLD, 10));
            gc.setFill(Color.web("#00E5FF"));
            gc.fillText("[AUTO-AIM 🎯]", cx - 28, cy - 14);
            return;
        }

        // 2. Đá xoáy 360 độ trên không [J]
        if (type.isAerialSpin()) {
            double r = bounds.width() / 2.0;
            gc.setStroke(Color.color(0.0, 0.85, 1.0, 0.75));
            gc.setLineWidth(4.0);
            gc.strokeOval(cx - r, cy - r, r * 2, r * 2);

            gc.setStroke(Color.color(1.0, 1.0, 1.0, 0.90));
            gc.setLineWidth(1.8);
            gc.strokeOval(cx - r + 6, cy - r + 6, (r - 6) * 2, (r - 6) * 2);
            return;
        }

        // 3. Chiêu thức diện rộng [U]: Hình tròn quanh nhân vật (bán kính 180px, làm chậm 50%)
        if (type == AttackType.ULTIMATE_U) {
            double r = bounds.width() / 2.0;

            gc.setFill(Color.color(0.0, 0.85, 1.0, 0.22));
            gc.fillOval(cx - r, cy - r, r * 2, r * 2);

            gc.setStroke(Color.web("#00E5FF"));
            gc.setLineWidth(3.0);
            gc.strokeOval(cx - r, cy - r, r * 2, r * 2);

            gc.setFont(Font.font("SansSerif", FontWeight.BOLD, 12));
            gc.setFill(Color.web("#00E5FF"));
            gc.fillText("[LÀM CHẬM ❄]", cx - 36, cy - r - 6);
            return;
        }

        // 10. Siêu Chiêu Cuối [I]: Chưởng lực dài khoảng 2.5 người (~160px)
        if (type == AttackType.SUPER_ULTIMATE_I) {
            gc.setFill(Color.color(1.0, 0.85, 0.0, 0.50));
            gc.fillRoundRect(bounds.x(), bounds.y(), bounds.width(), bounds.height(), 16, 16);

            gc.setFill(Color.color(1.0, 1.0, 1.0, 0.85));
            gc.fillRoundRect(bounds.x() + 4, bounds.y() + 8, bounds.width() - 8, bounds.height() - 16, 10, 10);

            gc.setStroke(Color.web("#F39C12"));
            gc.setLineWidth(3.5);
            gc.strokeRoundRect(bounds.x(), bounds.y(), bounds.width(), bounds.height(), 16, 16);

            gc.setFont(Font.font("SansSerif", FontWeight.BOLD, 13));
            gc.setFill(Color.web("#F1C40F"));
            gc.fillText("[CHOÁNG ⚡]", bounds.x() + (bounds.width() / 2.0) - 30, bounds.y() - 8);
            return;
        }

        // 11. Đòn kết liễu thứ 3 [J-3]
        if (type.isComboFinisher()) {
            gc.setFill(Color.color(1.0, 0.25, 0.1, 0.55));
            gc.fillRoundRect(bounds.x(), bounds.y(), bounds.width(), bounds.height(), 8, 8);
            gc.setStroke(Color.web("#FF3D00"));
            gc.setLineWidth(3.0);
            gc.strokeRoundRect(bounds.x(), bounds.y(), bounds.width(), bounds.height(), 8, 8);

            gc.setFont(Font.font("SansSerif", FontWeight.BOLD, 11));
            gc.setFill(Color.web("#FF5252"));
            gc.fillText("[CRITICAL!]", bounds.x() + 4, bounds.y() - 4);
            return;
        }

        // 12. Hiệu ứng các đòn đánh còn lại
        gc.setFill(Color.color(1.0, 0.18, 0.18, 0.35));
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

    public double getRemainingDuration() {
        return remainingDuration;
    }

    public boolean isActive() {
        return active;
    }

    public void deactivate() {
        this.active = false;
    }

    public boolean isProjectile() {
        return projectile;
    }

    public double getVx() {
        return currentVx;
    }

    public double getVy() {
        return currentVy;
    }

    public boolean canHitTarget(Combatable target) {
        if (!active || target == null || !target.isAlive()) {
            return false;
        }
        if (hitTargets.contains(target)) {
            return false;
        }
        return bounds.intersects(target.getHitbox());
    }

    public void recordHit(Combatable target) {
        if (target != null) {
            hitTargets.add(target);
        }
    }

    public void registerHit(Combatable target) {
        recordHit(target);
    }

    public Set<Combatable> getHitTargets() {
        return hitTargets;
    }
}

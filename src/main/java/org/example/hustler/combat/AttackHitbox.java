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

    // Cơ chế đạn ném xa (Projectile Motion)
    private final double vx;
    private final double vy;
    private final boolean projectile;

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
        this.vx = vx;
        this.vy = vy;
        this.projectile = projectile;
    }

    public void update(double deltaTime) {
        if (!active) {
            return;
        }
        if (projectile) {
            this.bounds = new Hitbox(
                    bounds.x() + vx * deltaTime,
                    bounds.y() + vy * deltaTime,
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

        // 1. Đòn ném xa [K] (Auto-Aim Projectile)
        if (type.isRanged()) {
            double cx = bounds.x() + bounds.width() / 2.0;
            double cy = bounds.y() + bounds.height() / 2.0;
            double angle = (System.currentTimeMillis() % 1000) * 0.72; // Xoay tít trong không trung

            gc.save();
            gc.translate(cx, cy);
            gc.rotate(angle);
            // Phi tiêu bạc viền vàng
            gc.setFill(Color.web("#E2E8F0"));
            gc.fillRect(-10, -3, 20, 6);
            gc.fillRect(-3, -10, 6, 20);
            gc.setFill(Color.web("#F1C40F"));
            gc.fillOval(-4, -4, 8, 8);
            gc.restore();

            // Vệt hào quang xé gió phía sau
            gc.setStroke(Color.color(0.0, 0.85, 1.0, 0.55));
            gc.setLineWidth(2.5);
            gc.strokeLine(cx - vx * 0.04, cy - vy * 0.04, cx, cy);
            return;
        }

        // 2. Đá xoáy 360 độ trên không [J]
        if (type.isAerialSpin()) {
            double cx = bounds.x() + bounds.width() / 2.0;
            double cy = bounds.y() + bounds.height() / 2.0;
            double r = bounds.width() / 2.0;

            // Vòng lốc xoáy năng lượng bao quanh
            gc.setStroke(Color.color(0.0, 0.85, 1.0, 0.75));
            gc.setLineWidth(4.0);
            gc.strokeOval(cx - r, cy - r, r * 2, r * 2);

            gc.setStroke(Color.color(1.0, 1.0, 1.0, 0.90));
            gc.setLineWidth(1.8);
            gc.strokeOval(cx - r + 5, cy - r + 5, (r - 5) * 2, (r - 5) * 2);
            return;
        }

        // 3. Chiêu thức diện rộng [U]: Hình tròn quanh nhân vật (bán kính 1/4 khung hình ~180px, làm chậm 50%)
        if (type == AttackType.ULTIMATE_U) {
            double cx = bounds.x() + bounds.width() / 2.0;
            double cy = bounds.y() + bounds.height() / 2.0;
            double r = bounds.width() / 2.0;

            // Vòm năng lượng băng giá bao phủ diện rộng
            gc.setFill(Color.color(0.0, 0.85, 1.0, 0.22));
            gc.fillOval(cx - r, cy - r, r * 2, r * 2);

            gc.setStroke(Color.web("#00E5FF"));
            gc.setLineWidth(3.0);
            gc.strokeOval(cx - r, cy - r, r * 2, r * 2);

            // Sóng tỏa vòng ngoài
            gc.setStroke(Color.color(0.5, 0.9, 1.0, 0.50));
            gc.setLineWidth(5.0);
            gc.strokeOval(cx - r + 12, cy - r + 12, (r - 12) * 2, (r - 12) * 2);

            gc.setFont(javafx.scene.text.Font.font("SansSerif", javafx.scene.text.FontWeight.BOLD, 12));
            gc.setFill(Color.web("#00E5FF"));
            gc.fillText("[LÀM CHẬM ❄]", cx - 36, cy - r - 6);
            return;
        }

        // 4. Siêu Chiêu Cuối [I]: Chưởng lực dài khoảng 2.5 người (~160px), sát thương lớn + làm choáng
        if (type == AttackType.SUPER_ULTIMATE_I) {
            // Lõi năng lượng plasma vàng kim chói lóa
            gc.setFill(Color.color(1.0, 0.85, 0.0, 0.50));
            gc.fillRoundRect(bounds.x(), bounds.y(), bounds.width(), bounds.height(), 16, 16);

            // Lõi siêu sáng trắng ở giữa chưởng lực
            gc.setFill(Color.color(1.0, 1.0, 1.0, 0.85));
            gc.fillRoundRect(bounds.x() + 4, bounds.y() + 8, bounds.width() - 8, bounds.height() - 16, 10, 10);

            // Viền điện quang rực rỡ
            gc.setStroke(Color.web("#F39C12"));
            gc.setLineWidth(3.5);
            gc.strokeRoundRect(bounds.x(), bounds.y(), bounds.width(), bounds.height(), 16, 16);

            gc.setFont(javafx.scene.text.Font.font("SansSerif", javafx.scene.text.FontWeight.BOLD, 13));
            gc.setFill(Color.web("#F1C40F"));
            gc.fillText("[CHOÁNG ⚡]", bounds.x() + (bounds.width() / 2.0) - 30, bounds.y() - 8);
            return;
        }

        // 5. Đòn kết liễu thứ 3 [J-3]: Sát thương lớn hơn hẳn
        if (type.isComboFinisher()) {
            gc.setFill(Color.color(1.0, 0.25, 0.1, 0.55));
            gc.fillRoundRect(bounds.x(), bounds.y(), bounds.width(), bounds.height(), 8, 8);
            gc.setStroke(Color.web("#FF3D00"));
            gc.setLineWidth(3.0);
            gc.strokeRoundRect(bounds.x(), bounds.y(), bounds.width(), bounds.height(), 8, 8);

            gc.setFont(javafx.scene.text.Font.font("SansSerif", javafx.scene.text.FontWeight.BOLD, 11));
            gc.setFill(Color.web("#FF5252"));
            gc.fillText("[CRITICAL!]", bounds.x() + 4, bounds.y() - 4);
            return;
        }

        // 6. Hiệu ứng các đòn đánh còn lại (J-1, J-2, hoặc chiêu cũ)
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

    public boolean isActive() {
        return active;
    }

    public boolean isProjectile() {
        return projectile;
    }

    public double getVx() {
        return vx;
    }

    public double getVy() {
        return vy;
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

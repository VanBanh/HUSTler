package org.example.hustler.entity;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import org.example.hustler.combat.CombatManager;
import org.example.hustler.combat.Combatable;
import org.example.hustler.combat.Hitbox;

/**
 * Hình nộm luyện tập / Quái vật đại cương để người chơi thử nghiệm kỹ năng,
 * combo chiến đấu, tích lũy thanh năng lượng và kích hoạt chiêu cuối.
 */
public class TrainingDummy implements Combatable {

    private double x;
    private double y;
    private double vx;
    private double vy;
    private final double width = 44.0;
    private final double height = 68.0;
    private double hp;
    private double maxHp;
    private double def;
    private double invincibilityTimer;
    private double respawnTimer;

    public TrainingDummy(double x, double y) {
        this.x = x;
        this.y = y;
        this.vx = 0.0;
        this.vy = 0.0;
        this.maxHp = 400.0;
        this.hp = this.maxHp;
        this.def = 6.0;
        this.invincibilityTimer = 0.0;
        this.respawnTimer = 0.0;
    }

    public void update(double deltaTime, double floorY) {
        if (invincibilityTimer > 0) {
            invincibilityTimer -= deltaTime;
        }

        // Nếu bị hạ gục, tự động hồi sinh sau 2.5s để người chơi tiếp tục combo
        if (!isAlive()) {
            respawnTimer += deltaTime;
            if (respawnTimer >= 2.5) {
                this.hp = this.maxHp;
                this.respawnTimer = 0.0;
                this.vx = 0.0;
                this.vy = 0.0;
            }
            return;
        }

        // Trọng lực
        if (y + height < floorY) {
            vy += 1500.0 * deltaTime;
        } else {
            y = floorY - height;
            vy = 0.0;
        }

        // Ma sát làm chậm knockback
        x += vx * deltaTime;
        y += vy * deltaTime;
        vx *= Math.pow(0.001, deltaTime);
        if (Math.abs(vx) < 5.0) {
            vx = 0.0;
        }

        // Giữ trong giới hạn sàn
        if (x < 60) x = 60;
        if (x > 1200) x = 1200;
    }

    public void render(GraphicsContext gc) {
        if (!isAlive()) {
            // Vẽ trạng thái gục ngã chờ hồi sinh
            gc.setFill(Color.web("#555566"));
            gc.fillRoundRect(x, y + height - 16, width + 10, 16, 6, 6);
            gc.setFill(Color.web("#FFCC00"));
            gc.fillText("Đang hồi sinh...", x - 8, y + height - 24);
            return;
        }

        // Hiệu ứng nhấp nháy khi bị đánh trúng
        if (isInvincible() && ((int) (invincibilityTimer * 25) % 2 == 0)) {
            gc.setFill(Color.WHITE);
        } else {
            gc.setFill(Color.web("#8E44AD")); // Màu tím quái vật
        }

        // Vẽ thân hình nộm / quái vật
        gc.fillRoundRect(x, y, width, height, 10, 10);
        gc.setStroke(Color.web("#5B2C6F"));
        gc.setLineWidth(2.0);
        gc.strokeRoundRect(x, y, width, height, 10, 10);

        // Mắt quái vật
        gc.setFill(Color.web("#E74C3C"));
        gc.fillOval(x + 10, y + 16, 6, 6);
        gc.fillOval(x + 26, y + 16, 6, 6);

        // Tên và thanh máu quái vật
        gc.setFill(Color.web("#E0E0EC"));
        gc.fillText("Quái Bách Khoa", x - 6, y - 18);

        double barWidth = width + 16.0;
        double barHeight = 6.0;
        double barX = x - 8.0;
        double barY = y - 10.0;

        gc.setFill(Color.web("#222233"));
        gc.fillRect(barX, barY, barWidth, barHeight);

        double ratio = Math.max(0.0, hp / maxHp);
        gc.setFill(Color.web("#9B59B6"));
        gc.fillRect(barX, barY, barWidth * ratio, barHeight);

        gc.setStroke(Color.BLACK);
        gc.setLineWidth(0.8);
        gc.strokeRect(barX, barY, barWidth, barHeight);
    }

    @Override
    public void takeDamage(double incomingDamage, double knockbackX, double knockbackY) {
        if (!isAlive() || isInvincible()) {
            return;
        }
        double netDamage = CombatManager.calculateDamage(incomingDamage, def);
        this.hp = Math.max(0.0, this.hp - netDamage);
        this.invincibilityTimer = 0.15; // i-frames ngắn để nhận combo mượt mà
        this.vx = knockbackX;
        this.vy = knockbackY;
    }

    @Override
    public boolean isInvincible() {
        return invincibilityTimer > 0;
    }

    @Override
    public Hitbox getHitbox() {
        return new Hitbox(x, y, width, height);
    }

    @Override
    public boolean isAlive() {
        return hp > 0;
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public double getHp() {
        return hp;
    }

    public double getMaxHp() {
        return maxHp;
    }
}

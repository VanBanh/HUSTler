package org.example.hustler.entity.enemy;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import org.example.hustler.combat.Damageable;
import org.example.hustler.combat.InfiniteLoopZone;
import org.example.hustler.combat.Projectile;
import org.example.hustler.core.GameSettings;
import org.example.hustler.entity.Entity;
import org.example.hustler.entity.Player;
import org.example.hustler.entity.enemy.ai.EnemyAIStrategy;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Lớp trừu tượng gốc cho toàn bộ Quái vật và Boss môn học trong game.
 * Áp dụng Strategy Pattern thông qua {@link EnemyAIStrategy} để tách biệt hành vi AI
 * khỏi trạng thái thực thể, đồng thời hỗ trợ điều chỉnh máu và sát thương động theo {@link GameSettings}.
 */
public abstract class Enemy extends Entity implements Damageable {

    protected String name;
    protected double baseMaxHealth;
    protected double baseDamage;
    protected double health;
    protected double maxHealth;
    protected double damage;
    protected double speed;
    protected EnemyAIStrategy strategy;
    protected Player target;

    // Trạng thái hoạt ảnh đi bộ / vỗ cánh và tung đòn đánh
    protected double animTimer = 0.0;
    protected double attackAnimTimer = 0.0;
    protected int facingDirection = -1;

    protected final List<Projectile> spawnedProjectiles = new ArrayList<>();
    protected final List<Enemy> spawnedMinions = new ArrayList<>();
    protected final List<InfiniteLoopZone> spawnedLoopZones = new ArrayList<>();

    public Enemy(String name, double x, double y, double width, double height,
                 double maxHealth, double damage, double speed, EnemyAIStrategy strategy) {
        super(x, y, width, height);
        this.name = name;
        this.baseMaxHealth = Math.max(1.0, maxHealth);
        this.baseDamage = Math.max(0.0, damage);
        this.maxHealth = this.baseMaxHealth * GameSettings.getEnemyHealthMultiplier();
        this.health = this.maxHealth;
        this.damage = this.baseDamage * GameSettings.getEnemyDamageMultiplier();
        this.speed = speed;
        this.strategy = strategy;
    }

    /**
     * Đồng bộ lại máu tối đa, máu hiện tại (giữ nguyên tỉ lệ % máu) và sát thương của quái/boss
     * ngay khi người chơi thay đổi cài đặt độ khó trong {@link GameSettings}.
     */
    public void applyDifficultySettings() {
        double hpRatio = getHealthPercentage();
        this.maxHealth = Math.max(1.0, this.baseMaxHealth * GameSettings.getEnemyHealthMultiplier());
        this.health = Math.max(0.0, this.maxHealth * hpRatio);
        this.damage = Math.max(0.0, this.baseDamage * GameSettings.getEnemyDamageMultiplier());
    }

    @Override
    public void update(double deltaTime) {
        update(deltaTime, this.target);
    }

    public void update(double deltaTime, Player player) {
        if (!active || isDead()) {
            return;
        }
        if (player != null) {
            this.target = player;
        }
        double prevX = this.x;
        double prevY = this.y;

        onBeforeStrategyUpdate(deltaTime, this.target);
        if (strategy != null) {
            strategy.execute(this, this.target, deltaTime);
        }
        onAfterStrategyUpdate(deltaTime, this.target);

        double movedDist = Math.hypot(this.x - prevX, this.y - prevY);
        if (movedDist > 0.2) {
            animTimer += deltaTime * 10.0;
        } else {
            animTimer += deltaTime * 3.0;
        }

        if (this.vx > 2.0) {
            facingDirection = 1;
        } else if (this.vx < -2.0) {
            facingDirection = -1;
        } else if (this.target != null) {
            facingDirection = (this.target.getCenterX() >= this.getCenterX()) ? 1 : -1;
        }

        if (attackAnimTimer > 0) {
            attackAnimTimer = Math.max(0.0, attackAnimTimer - deltaTime);
        }
    }

    public void triggerAttackAnimation() {
        this.attackAnimTimer = 0.28;
    }

    public boolean isAttackAnimating() {
        return attackAnimTimer > 0;
    }

    protected void onBeforeStrategyUpdate(double deltaTime, Player player) {
    }

    protected void onAfterStrategyUpdate(double deltaTime, Player player) {
    }

    @Override
    public void takeDamage(double amount) {
        if (amount <= 0 || isDead()) {
            return;
        }
        this.health = Math.max(0.0, this.health - amount);
        if (this.health <= 0) {
            this.active = false;
            onDeath();
        } else {
            onDamaged(amount);
        }
    }

    protected void onDamaged(double amount) {
    }

    protected void onDeath() {
    }

    @Override
    public boolean isDead() {
        return health <= 0;
    }

    public double getHealthPercentage() {
        if (maxHealth <= 0) {
            return 0.0;
        }
        return health / maxHealth;
    }

    public void spawnProjectile(Projectile projectile) {
        if (projectile != null) {
            spawnedProjectiles.add(projectile);
            triggerAttackAnimation();
        }
    }

    public void spawnMinion(Enemy minion) {
        if (minion != null) {
            spawnedMinions.add(minion);
            triggerAttackAnimation();
        }
    }

    public void spawnLoopZone(InfiniteLoopZone zone) {
        if (zone != null) {
            spawnedLoopZones.add(zone);
            triggerAttackAnimation();
        }
    }

    public List<Projectile> consumeSpawnedProjectiles() {
        if (spawnedProjectiles.isEmpty()) {
            return Collections.emptyList();
        }
        List<Projectile> result = new ArrayList<>(spawnedProjectiles);
        spawnedProjectiles.clear();
        return result;
    }

    public List<Projectile> getSpawnedProjectiles() {
        return Collections.unmodifiableList(spawnedProjectiles);
    }

    public List<Enemy> consumeSpawnedMinions() {
        if (spawnedMinions.isEmpty()) {
            return Collections.emptyList();
        }
        List<Enemy> result = new ArrayList<>(spawnedMinions);
        spawnedMinions.clear();
        return result;
    }

    public List<Enemy> getSpawnedMinions() {
        return Collections.unmodifiableList(spawnedMinions);
    }

    public List<InfiniteLoopZone> consumeSpawnedLoopZones() {
        if (spawnedLoopZones.isEmpty()) {
            return Collections.emptyList();
        }
        List<InfiniteLoopZone> result = new ArrayList<>(spawnedLoopZones);
        spawnedLoopZones.clear();
        return result;
    }

    public List<InfiniteLoopZone> getSpawnedLoopZones() {
        return Collections.unmodifiableList(spawnedLoopZones);
    }

    protected void renderHealthBar(GraphicsContext gc, Color barColor) {
        if (gc == null) {
            return;
        }
        double barWidth = width;
        double barHeight = 6;
        double barX = x;
        double barY = y - 14;

        gc.setFill(Color.rgb(30, 30, 40, 0.85));
        gc.fillRect(barX, barY, barWidth, barHeight);

        double fillWidth = Math.max(0, barWidth * getHealthPercentage());
        gc.setFill(barColor != null ? barColor : Color.web("#FF5252"));
        gc.fillRect(barX, barY, fillWidth, barHeight);

        gc.setStroke(Color.rgb(220, 220, 230, 0.7));
        gc.setLineWidth(1.0);
        gc.strokeRect(barX, barY, barWidth, barHeight);
    }

    protected void renderCenteredLabel(GraphicsContext gc, String label, Color textColor, int fontSize) {
        if (gc == null || label == null) {
            return;
        }
        gc.setFill(textColor);
        gc.setFont(Font.font("SansSerif", FontWeight.BOLD, fontSize));
        double approxTextWidth = label.length() * fontSize * 0.58;
        gc.fillText(label, getCenterX() - approxTextWidth / 2.0, getCenterY() + fontSize * 0.35);
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public double getBaseMaxHealth() {
        return baseMaxHealth;
    }

    public double getBaseDamage() {
        return baseDamage;
    }

    @Override
    public double getHealth() {
        return health;
    }

    public void setHealth(double health) {
        this.health = Math.max(0.0, Math.min(maxHealth, health));
        if (this.health <= 0) {
            this.active = false;
        }
    }

    @Override
    public double getMaxHealth() {
        return maxHealth;
    }

    public void setMaxHealth(double maxHealth) {
        this.baseMaxHealth = Math.max(1.0, maxHealth);
        this.maxHealth = this.baseMaxHealth;
        this.health = Math.min(this.health, this.maxHealth);
    }

    public double getDamage() {
        return damage;
    }

    public void setDamage(double damage) {
        this.baseDamage = Math.max(0.0, damage);
        this.damage = this.baseDamage;
    }

    public double getSpeed() {
        return speed;
    }

    public void setSpeed(double speed) {
        this.speed = speed;
    }

    public EnemyAIStrategy getStrategy() {
        return strategy;
    }

    public void setStrategy(EnemyAIStrategy strategy) {
        this.strategy = strategy;
    }

    public Player getTarget() {
        return target;
    }

    public void setTarget(Player target) {
        this.target = target;
    }
}

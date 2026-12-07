package org.example.hustler.entity.enemy;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import org.example.hustler.combat.CombatHazard;
import org.example.hustler.combat.Combatable;
import org.example.hustler.combat.InfiniteLoopZone;
import org.example.hustler.combat.Projectile;
import org.example.hustler.core.GameSettings;
import org.example.hustler.entity.Entity;
import org.example.hustler.entity.Player;
import org.example.hustler.entity.enemy.ai.EnemyAIStrategy;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Consumer;

/**
 * Lớp trừu tượng gốc cho toàn bộ Quái vật, Boss phụ và Boss môn học trong game.
 * <ul>
 *   <li>Áp dụng Strategy Pattern thông qua {@link EnemyAIStrategy} để tách biệt hành vi AI khỏi trạng thái thực thể.</li>
 *   <li>Hỗ trợ điều chỉnh máu và sát thương động theo {@link GameSettings}.</li>
 *   <li>Hỗ trợ cơ chế nhận hiệu ứng khống chế: <b>Bị Choáng (Stun)</b> và <b>Làm Chậm (Slow)</b>.</li>
 *   <li>Tuân thủ hợp đồng {@link Combatable} theo ARCHITECTURE.md v2.1 và hỗ trợ hook {@code onDeathListener} rơi vật phẩm.</li>
 * </ul>
 */
public abstract class Enemy extends Entity implements Combatable {

    public static final double DEFAULT_ROOM_WIDTH = 1280.0;

    private static final Color SLOW_AURA_FILL = Color.rgb(0, 229, 255, 0.20);
    private static final Color SLOW_AURA_STROKE = Color.web("#00E5FF");
    private static final Color SLOW_TEXT_COLOR = Color.web("#80F8FF");
    private static final Color STUN_RING_COLOR = Color.web("#FFD740");
    private static final Color STUN_TEXT_COLOR = Color.web("#FFEA00");
    private static final Color HP_BG_COLOR = Color.rgb(30, 30, 40, 0.85);
    private static final Color HP_DEFAULT_COLOR = Color.web("#FF5252");
    private static final Color HP_BORDER_COLOR = Color.rgb(220, 220, 230, 0.70);

    private static final Font SLOW_FONT = Font.font("SansSerif", FontWeight.BOLD, 11);
    private static final Font STUN_FONT = Font.font("SansSerif", FontWeight.EXTRA_BOLD, 12);

    protected String name;
    protected double baseMaxHealth;
    protected double baseDamage;
    protected double health;
    protected double maxHealth;
    protected double damage;
    protected double speed;
    protected double roomWidth = DEFAULT_ROOM_WIDTH;
    protected EnemyAIStrategy strategy;
    protected Player target;

    // Trạng thái hiệu ứng khống chế trên Quái / Boss: Bị Choáng (Stun) & Làm Chậm (Slow)
    protected boolean stunned = false;
    protected double stunTimer = 0.0;
    protected double stunResistanceTimer = 0.0;
    protected double speedMultiplier = 1.0;
    protected double slowTimer = 0.0;

    // Trạng thái hoạt ảnh đi bộ / vỗ cánh và tung đòn đánh
    protected double animTimer = 0.0;
    protected double attackAnimTimer = 0.0;
    protected int facingDirection = -1;

    protected final List<Projectile> spawnedProjectiles = new ArrayList<>();
    protected final List<Enemy> spawnedMinions = new ArrayList<>();
    protected final List<InfiniteLoopZone> spawnedLoopZones = new ArrayList<>();
    protected final List<CombatHazard> spawnedHazards = new ArrayList<>();
    private Consumer<Enemy> onDeathListener;
    private boolean deathNotified = false;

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

    /**
     * Điều chỉnh tỉ lệ máu gốc (ví dụ khi đấu Boss 2 đợt liên tiếp tại Giảng Đường D3)
     * và đồng bộ ngay với độ khó hiện tại trong {@link GameSettings}.
     */
    public void scaleBaseMaxHealth(double factor) {
        if (factor <= 0.0 || Math.abs(factor - 1.0) < 1e-6) {
            return;
        }
        this.baseMaxHealth = Math.max(1.0, Math.round(this.baseMaxHealth * factor));
        applyDifficultySettings();
    }

    /**
     * Gây choáng (Stun) lên Quái / Boss trong {@code durationSeconds} giây.
     */
    @Override
    public void applyStun(double durationSeconds) {
        if (durationSeconds <= 0 || isDead() || !active) {
            return;
        }
        this.stunned = true;
        this.stunTimer = Math.max(this.stunTimer, durationSeconds);
        this.vx = 0;
    }

    /**
     * Gây choáng từ đòn đánh của người chơi kèm thời gian kháng choáng liên hoàn ({@code resistanceCooldownSeconds}).
     */
    public boolean tryApplyHitStun(double durationSeconds, double resistanceCooldownSeconds) {
        if (durationSeconds <= 0 || isDead() || !active || stunResistanceTimer > 0) {
            return false;
        }
        applyStun(durationSeconds);
        this.stunResistanceTimer = Math.max(durationSeconds, resistanceCooldownSeconds);
        return true;
    }

    /**
     * Gây hiệu ứng làm chậm (Slow) tốc độ di chuyển của Quái / Boss theo chuẩn {@link Combatable}:
     * {@code durationSeconds} trước, {@code slowFactor} (0.1 -> 1.0) sau.
     */
    @Override
    public void applySlow(double durationSeconds, double slowFactor) {
        if (durationSeconds <= 0 || isDead() || !active) {
            return;
        }
        double clampedFactor = Math.clamp(slowFactor, 0.1, 1.0);
        this.speedMultiplier = Math.min(this.speedMultiplier, clampedFactor);
        this.slowTimer = Math.max(this.slowTimer, durationSeconds);
    }

    /**
     * Hồi phục máu cho thực thể (ví dụ từ Con trỏ liên kết ở Màn 3 hoặc Lính Hộ Vệ ở Màn 4), không vượt quá máu tối đa.
     */
    public void heal(double amount) {
        if (amount <= 0 || isDead() || !active) {
            return;
        }
        this.health = Math.min(this.maxHealth, this.health + amount);
    }

    /**
     * Xóa toàn bộ hiệu ứng choáng và làm chậm trên Quái / Boss.
     */
    public void clearCrowdControl() {
        this.stunned = false;
        this.stunTimer = 0.0;
        this.stunResistanceTimer = 0.0;
        this.speedMultiplier = 1.0;
        this.slowTimer = 0.0;
    }

    protected void updateCrowdControlTimers(double deltaTime) {
        if (deltaTime <= 0) {
            return;
        }
        if (stunResistanceTimer > 0) {
            stunResistanceTimer = Math.max(0.0, stunResistanceTimer - deltaTime);
        }
        if (stunTimer > 0) {
            stunTimer -= deltaTime;
            if (stunTimer <= 0) {
                stunTimer = 0.0;
                stunned = false;
            }
        }
        if (slowTimer > 0) {
            slowTimer -= deltaTime;
            if (slowTimer <= 0) {
                slowTimer = 0.0;
                speedMultiplier = 1.0;
            }
        }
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

        updateCrowdControlTimers(deltaTime);

        onBeforeStrategyUpdate(deltaTime, this.target);
        if (isStunned()) {
            this.vx = 0;
        } else if (strategy != null) {
            strategy.execute(this, this.target, deltaTime);
        }
        onAfterStrategyUpdate(deltaTime, this.target);

        double movedDist = Math.hypot(this.x - prevX, this.y - prevY);
        if (!isStunned() && movedDist > 0.2) {
            animTimer += deltaTime * 10.0 * getSpeedMultiplier();
        } else if (!isStunned()) {
            animTimer += deltaTime * 3.0;
        }

        if (!isStunned()) {
            if (this.vx > 2.0) {
                facingDirection = 1;
            } else if (this.vx < -2.0) {
                facingDirection = -1;
            } else if (this.target != null) {
                facingDirection = (this.target.getCenterX() >= this.getCenterX()) ? 1 : -1;
            }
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
    public double takeDamage(double incomingDamage, double knockbackX, double knockbackY) {
        if (incomingDamage <= 0 || isDead() || isInvincible()) {
            return 0.0;
        }
        double before = this.health;
        this.health = Math.max(0.0, this.health - incomingDamage);
        double actualDamage = before - this.health;
        if (Math.abs(knockbackX) > 1.0) {
            this.vx = knockbackX * 0.35;
        }
        if (this.health <= 0) {
            setAlive(false);
            notifyDeathOnce();
        } else {
            onDamaged(actualDamage);
        }
        return actualDamage;
    }

    public void takeDamage(double amount) {
        takeDamage(amount, 0.0, 0.0);
    }

    private void notifyDeathOnce() {
        if (deathNotified) {
            return;
        }
        deathNotified = true;
        onDeath();
        if (onDeathListener != null) {
            onDeathListener.accept(this);
        }
    }

    public void setOnDeathListener(Consumer<Enemy> onDeathListener) {
        this.onDeathListener = onDeathListener;
    }

    protected void onDamaged(double amount) {
    }

    protected void onDeath() {
    }

    @Override
    public boolean isInvincible() {
        return false;
    }

    @Override
    public boolean isAlive() {
        return !isDead() && super.isAlive();
    }

    @Override
    public double getHp() {
        return health;
    }

    @Override
    public double getMaxHp() {
        return maxHealth;
    }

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

    public void spawnHazard(CombatHazard hazard) {
        if (hazard != null) {
            spawnedHazards.add(hazard);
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

    public List<CombatHazard> consumeSpawnedHazards() {
        if (spawnedHazards.isEmpty()) {
            return Collections.emptyList();
        }
        List<CombatHazard> result = new ArrayList<>(spawnedHazards);
        spawnedHazards.clear();
        return result;
    }

    public List<CombatHazard> getSpawnedHazards() {
        return Collections.unmodifiableList(spawnedHazards);
    }

    protected void renderCrowdControlEffects(GraphicsContext gc) {
        if (gc == null) {
            return;
        }
        double cx = getCenterX();

        if (isSlowed()) {
            gc.setFill(SLOW_AURA_FILL);
            gc.fillOval(x - 10, y + height - 10, width + 20, 16);
            gc.setStroke(SLOW_AURA_STROKE);
            gc.setLineWidth(2.5);
            gc.strokeOval(x - 10, y + height - 10, width + 20, 16);

            if (!isStunned()) {
                gc.setFill(SLOW_TEXT_COLOR);
                gc.setFont(SLOW_FONT);
                gc.fillText("❄ CHẬM", cx - 24, y - 20);
            }
        }

        if (isStunned()) {
            gc.setStroke(STUN_RING_COLOR);
            gc.setLineWidth(2.8);
            gc.strokeOval(cx - 22, y - 16, 44, 12);
            gc.setFill(STUN_TEXT_COLOR);
            gc.setFont(STUN_FONT);
            gc.fillText("★ CHOÁNG!", cx - 32, y - 22);
        }
    }

    protected void renderHealthBar(GraphicsContext gc, Color barColor) {
        if (gc == null) {
            return;
        }
        double barWidth = width;
        double barHeight = 6;
        double barX = x;
        double barY = y - 14;

        gc.setFill(HP_BG_COLOR);
        gc.fillRect(barX, barY, barWidth, barHeight);

        double fillWidth = Math.max(0, barWidth * getHealthPercentage());
        gc.setFill(barColor != null ? barColor : HP_DEFAULT_COLOR);
        gc.fillRect(barX, barY, fillWidth, barHeight);

        gc.setStroke(HP_BORDER_COLOR);
        gc.setLineWidth(1.0);
        gc.strokeRect(barX, barY, barWidth, barHeight);

        renderCrowdControlEffects(gc);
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

    public double getHealth() {
        return health;
    }

    public void setHealth(double health) {
        this.health = Math.clamp(health, 0.0, Math.max(0.0, maxHealth));
        if (this.health <= 0) {
            setAlive(false);
        }
    }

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
        if (isStunned()) {
            return 0.0;
        }
        return speed * (isSlowed() ? speedMultiplier : 1.0);
    }

    public double getBaseSpeed() {
        return speed;
    }

    public double getEffectiveSpeed() {
        return getSpeed();
    }

    public void setSpeed(double speed) {
        this.speed = speed;
    }

    public double getRoomWidth() {
        return roomWidth;
    }

    public void setRoomWidth(double roomWidth) {
        if (roomWidth > 200.0) {
            this.roomWidth = roomWidth;
        }
    }

    @Override
    public boolean isStunned() {
        return stunned && stunTimer > 0;
    }

    public double getStunTimer() {
        return stunTimer;
    }

    @Override
    public boolean isSlowed() {
        return slowTimer > 0 && speedMultiplier < 1.0;
    }

    public double getSlowTimer() {
        return slowTimer;
    }

    public double getSpeedMultiplier() {
        return isSlowed() ? speedMultiplier : 1.0;
    }

    public int getFacingDirection() {
        return facingDirection;
    }

    public void renderHealthBarOverlay(GraphicsContext gc, Color barColor) {
        renderHealthBar(gc, barColor);
    }

    public void renderCrowdControlOverlay(GraphicsContext gc) {
        renderCrowdControlEffects(gc);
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

    /**
     * Nạp ảnh đầu tiên tồn tại trên classpath theo danh sách đường dẫn ưu tiên (an toàn trong môi trường test headless).
     */
    protected static Image loadImageFirstAvailable(Class<?> owner, String... resourcePaths) {
        if (owner == null || resourcePaths == null) {
            return null;
        }
        for (String path : resourcePaths) {
            if (path == null || path.isBlank()) {
                continue;
            }
            try (InputStream is = owner.getResourceAsStream(path)) {
                if (is != null) {
                    Image img = new Image(is);
                    if (!img.isError() && img.getWidth() > 0 && img.getHeight() > 0) {
                        return img;
                    }
                }
            } catch (Throwable ignored) {
                // Bỏ qua an toàn nếu tài nguyên chưa tồn tại hoặc JavaFX Toolkit chưa khởi động trong unit test
            }
        }
        return null;
    }

    /**
     * Vẽ sprite đơn hoặc tự động cắt từng frame trên sprite-sheet ngang của TV4 (không bị kéo dẹt toàn bộ dải ảnh)
     * kèm lật ngang theo hướng nhìn của quái/Boss.
     */
    protected void drawAnimatedSprite(GraphicsContext gc, Image spriteSheet, boolean flipHorizontal) {
        if (gc == null || spriteSheet == null || spriteSheet.isError()) {
            return;
        }
        double imgW = spriteSheet.getWidth();
        double imgH = spriteSheet.getHeight();
        if (imgW <= 0 || imgH <= 0) {
            return;
        }

        int frameCount = (imgW > imgH * 1.4) ? Math.max(1, (int) Math.round(imgW / imgH)) : 1;
        double frameW = imgW / frameCount;
        int frameIndex = (frameCount <= 1 || isStunned())
                ? 0
                : Math.floorMod((int) Math.floor(animTimer * 2.2), frameCount);
        double srcX = frameIndex * frameW;

        gc.save();
        try {
            gc.setImageSmoothing(false);
            if (flipHorizontal) {
                gc.translate(x + width, y);
                gc.scale(-1.0, 1.0);
                gc.drawImage(spriteSheet, srcX, 0.0, frameW, imgH, 0.0, 0.0, width, height);
            } else {
                gc.drawImage(spriteSheet, srcX, 0.0, frameW, imgH, x, y, width, height);
            }
        } finally {
            gc.restore();
        }
    }

    /**
     * Đo bề rộng thực tế của văn bản UI (an toàn trong môi trường unit test headless).
     */
    protected static double measureUiTextWidth(String text, Font font) {
        if (text == null || text.isEmpty()) {
            return 0.0;
        }
        Font activeFont = (font != null) ? font : Font.font("Segoe UI", FontWeight.BOLD, 13);
        try {
            Text probe = new Text(text);
            probe.setFont(activeFont);
            double w = probe.getLayoutBounds().getWidth();
            if (w > 0.0) {
                return w;
            }
        } catch (Throwable ignored) {
        }
        return text.length() * activeFont.getSize() * 0.56;
    }
}

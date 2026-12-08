package org.example.hustler.graphics;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.effect.ColorAdjust;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;
import org.example.hustler.combat.AttackHitbox;
import org.example.hustler.combat.AttackType;
import org.example.hustler.combat.CombatHazard;
import org.example.hustler.combat.InfiniteLoopZone;
import org.example.hustler.combat.IntegralRainHazard;
import org.example.hustler.combat.LaserSweepHazard;
import org.example.hustler.combat.Projectile;
import org.example.hustler.combat.RewindLoopZone;
import org.example.hustler.combat.ShockwaveHazard;
import org.example.hustler.entity.Player;
import org.example.hustler.entity.enemy.AlgebraBoss;
import org.example.hustler.entity.enemy.BomberGuardEnemy;
import org.example.hustler.entity.enemy.BugTargetEnemy;
import org.example.hustler.entity.enemy.CalculusBoss;
import org.example.hustler.entity.enemy.CalculusDiveGuardEnemy;
import org.example.hustler.entity.enemy.CourseBoss;
import org.example.hustler.entity.enemy.DerivativeSubBoss;
import org.example.hustler.entity.enemy.DoubtBoss;
import org.example.hustler.entity.enemy.DsaBoss;
import org.example.hustler.entity.enemy.Enemy;
import org.example.hustler.entity.enemy.FGradeEnemy;
import org.example.hustler.entity.enemy.FailedCourseEnemy;
import org.example.hustler.entity.enemy.GuardMinionEnemy;
import org.example.hustler.entity.enemy.HealerGuardEnemy;
import org.example.hustler.entity.enemy.MidtermSubBoss;
import org.example.hustler.entity.enemy.MiniFailedCourseEnemy;
import org.example.hustler.entity.enemy.PerfectionistBoss;
import org.example.hustler.entity.enemy.PlatformEnemy;
import org.example.hustler.entity.enemy.RecursiveSubBoss;
import org.example.hustler.entity.enemy.SlowAuraGuardEnemy;
import org.example.hustler.entity.enemy.ThesisBoss;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

/**
 * Bộ điều phối đồ họa Sprite &amp; VFX tích hợp (TV4 + TV2 + TV3 + TV5).
 * <p>
 * Kết nối trực tiếp:
 * <ul>
 *   <li>{@link PlayerSpriteSet} (13 trạng thái) &amp; {@link VfxSpriteSet} cho nhân vật chính {@link Player}.</li>
 *   <li>{@link EnemySpriteSet} (7 bộ quái/Boss đúng kích thước frame 160x160, 192x160, 128x128, 160x128, 64x64)
 *       cho toàn bộ kẻ địch &amp; Boss môn học.</li>
 *   <li>Hiệu ứng Bóng Tối Tím ({@link PlayerSpriteSet} + {@link ColorAdjust}) riêng cho Mirror Boss {@link DoubtBoss}.</li>
 *   <li>Hoạt họa {@code npc_teacher_idle.png} (4 frame 128x128) cho Thầy Hướng Dẫn.</li>
 * </ul>
 */
public class IntegratedSpriteRenderer {

    private static final double PLAYER_DRAW_HEIGHT = 92.0;
    private static final double DOUBT_DRAW_HEIGHT = 124.0;
    private static final double TEACHER_DRAW_HEIGHT = 92.0;

    private static final Font MINI_TAG_FONT = Font.font("Segoe UI", FontWeight.BOLD, 12);
    private static final Font SKILL_TAG_FONT = Font.font("Segoe UI", FontWeight.BOLD, 13);

    private static final class EnemyAnimTracker {
        final EnemySpriteSet.EnemyKind kind;
        final SpriteAnimation moveAnim;
        final SpriteAnimation attackAnim;
        boolean wasAttacking = false;

        EnemyAnimTracker(EnemySpriteSet.EnemyKind kind) {
            this.kind = kind;
            this.moveAnim = EnemySpriteSet.createMoveAnimation(kind);
            this.attackAnim = EnemySpriteSet.createAttackAnimation(kind);
        }
    }

    private static final class ActiveBurst {
        final SpriteAnimation anim;
        final double centerX;
        final double centerY;
        final double drawW;
        final double drawH;
        final boolean flipX;

        ActiveBurst(VfxSpriteSet.Effect effect, double centerX, double centerY, double drawW, double drawH, boolean flipX) {
            this.anim = VfxSpriteSet.createAnimation(effect);
            this.centerX = centerX;
            this.centerY = centerY;
            this.drawW = drawW;
            this.drawH = drawH;
            this.flipX = flipX;
        }
    }

    private final PlayerSpriteSet playerSprites = new PlayerSpriteSet();
    private final PlayerSpriteSet doubtSprites = new PlayerSpriteSet();
    private final SpriteAnimation teacherNpcAnim = new SpriteAnimation(
            "characters/npc_teacher_idle.png", 128, 128, 4, 4.0, true
    );
    private final SpriteAnimation tuanNpcAnim = new SpriteAnimation(
            "characters/npc_tuan_idle.png", 128, 128, 4, 4.0, true
    );
    private final SpriteAnimation namNpcAnim = new SpriteAnimation(
            "characters/npc_nam_idle.png", 128, 128, 4, 4.0, true
    );
    private final SpriteAnimation namLetterAnim = new SpriteAnimation(
            "characters/npc_nam_letter.png", 128, 128, 4, 3.5, true
    );
    private final SpriteAnimation linhNpcAnim = new SpriteAnimation(
            "characters/npc_linh_idle.png", 128, 128, 4, 4.0, true
    );
    private final SpriteAnimation peTeacherNpcAnim = new SpriteAnimation(
            "characters/npc_teacher_pe_idle.png", 128, 128, 4, 4.0, true
    );
    private final SpriteAnimation coBanComNpcAnim = new SpriteAnimation(
            "characters/npc_co_ban_com_idle.png", 128, 128, 4, 4.0, true
    );

    // Các hoạt họa VFX dùng chung cho vòng lặp liên tục
    private final SpriteAnimation shieldVfx = VfxSpriteSet.createAnimation(VfxSpriteSet.Effect.ENERGY_SHIELD);
    private final SpriteAnimation stunHaloVfx = VfxSpriteSet.createAnimation(VfxSpriteSet.Effect.STUN_HALO);
    private final SpriteAnimation bossEnrageVfx = VfxSpriteSet.createAnimation(VfxSpriteSet.Effect.BOSS_ENRAGE);
    private final SpriteAnimation enemyBulletVfx = VfxSpriteSet.createAnimation(VfxSpriteSet.Effect.ENEMY_BULLET);
    private final SpriteAnimation loopZoneVfx = VfxSpriteSet.createAnimation(VfxSpriteSet.Effect.LOOP_ZONE);
    private final SpriteAnimation laserSweepVfx = VfxSpriteSet.createAnimation(VfxSpriteSet.Effect.LASER_SWEEP);
    private final SpriteAnimation integralRainVfx = VfxSpriteSet.createAnimation(VfxSpriteSet.Effect.INTEGRAL_RAIN);
    private final SpriteAnimation rewindGlitchVfx = VfxSpriteSet.createAnimation(VfxSpriteSet.Effect.REWIND_GLITCH);
    private final SpriteAnimation shockwaveVfx = VfxSpriteSet.createAnimation(VfxSpriteSet.Effect.SHOCKWAVE);

    private final Map<Enemy, EnemyAnimTracker> enemyTrackers = new IdentityHashMap<>();
    private final Map<AttackHitbox, SpriteAnimation> attackVfxMap = new IdentityHashMap<>();
    private final List<ActiveBurst> activeBursts = new ArrayList<>();

    private final ColorAdjust doubtShadowEffect = new ColorAdjust(-0.42, -0.35, -0.58, 0.35);

    private AttackHitbox lastObservedPlayerAttack = null;
    private double throwAnimTimer = 0.0;
    private double animClock = 0.0;

    public void resetRoomCache() {
        enemyTrackers.clear();
        attackVfxMap.clear();
        activeBursts.clear();
        lastObservedPlayerAttack = null;
        throwAnimTimer = 0.0;
    }

    public void spawnBurst(VfxSpriteSet.Effect effect, double centerX, double centerY,
                           double drawW, double drawH, boolean flipX) {
        if (effect == null) {
            return;
        }
        activeBursts.add(new ActiveBurst(effect, centerX, centerY, drawW, drawH, flipX));
    }

    public void update(double deltaTime, Player player, List<Enemy> enemies) {
        if (deltaTime <= 0.0) {
            return;
        }
        animClock += deltaTime;
        if (throwAnimTimer > 0.0) {
            throwAnimTimer = Math.max(0.0, throwAnimTimer - deltaTime);
        }

        // Cập nhật VFX dùng chung và các NPC có sprite
        teacherNpcAnim.update(deltaTime);
        tuanNpcAnim.update(deltaTime);
        namNpcAnim.update(deltaTime);
        namLetterAnim.update(deltaTime);
        linhNpcAnim.update(deltaTime);
        peTeacherNpcAnim.update(deltaTime);
        coBanComNpcAnim.update(deltaTime);
        shieldVfx.update(deltaTime);
        stunHaloVfx.update(deltaTime);
        bossEnrageVfx.update(deltaTime);
        enemyBulletVfx.update(deltaTime);
        loopZoneVfx.update(deltaTime);
        laserSweepVfx.update(deltaTime);
        integralRainVfx.update(deltaTime);
        rewindGlitchVfx.update(deltaTime);
        shockwaveVfx.update(deltaTime);

        // Cập nhật Player sprite state machine
        if (player != null) {
            updatePlayerAnimation(deltaTime, player);
            updatePlayerAttackVfx(deltaTime, player);
        }

        // Cập nhật hoạt họa từng Quái/Boss đang tồn tại
        if (enemies != null) {
            for (Enemy enemy : enemies) {
                if (enemy == null || !enemy.isActive() || enemy.isDead()) {
                    continue;
                }
                if (enemy instanceof DoubtBoss doubtBoss) {
                    updateDoubtAnimation(deltaTime, doubtBoss);
                    continue;
                }
                EnemySpriteSet.EnemyKind kind = resolveEnemyKind(enemy);
                if (kind != null) {
                    EnemyAnimTracker tracker = enemyTrackers.computeIfAbsent(enemy, k -> new EnemyAnimTracker(kind));
                    boolean attacking = isEnemyAttacking(enemy);
                    if (attacking) {
                        if (!tracker.wasAttacking) {
                            tracker.attackAnim.reset();
                        }
                        if (!enemy.isStunned()) {
                            tracker.attackAnim.update(deltaTime);
                        }
                    } else if (!enemy.isStunned()) {
                        tracker.moveAnim.update(deltaTime * Math.max(0.45, enemy.getSpeedMultiplier()));
                    }
                    tracker.wasAttacking = attacking;
                }
            }
            enemyTrackers.keySet().removeIf(e -> !e.isActive() || e.isDead());
        }

        // Cập nhật các hiệu ứng nổ/vỡ khiên 1 lần
        Iterator<ActiveBurst> burstIter = activeBursts.iterator();
        while (burstIter.hasNext()) {
            ActiveBurst burst = burstIter.next();
            burst.anim.update(deltaTime);
            if (burst.anim.isFinished()) {
                burstIter.remove();
            }
        }
    }

    private void updatePlayerAnimation(double deltaTime, Player player) {
        AttackHitbox currentAttack = player.getCurrentAttack();
        boolean isNewAttack = (currentAttack != null && currentAttack != lastObservedPlayerAttack && currentAttack.isActive());
        if (isNewAttack) {
            lastObservedPlayerAttack = currentAttack;
            if (currentAttack.getType() == AttackType.RANGED_THROW_K) {
                throwAnimTimer = 0.24;
            }
        } else if (currentAttack == null) {
            lastObservedPlayerAttack = null;
        }

        PlayerSpriteSet.Action targetAction = determinePlayerAction(player, currentAttack);
        if (isNewAttack && (targetAction == PlayerSpriteSet.Action.PUNCH_1
                || targetAction == PlayerSpriteSet.Action.PUNCH_2
                || targetAction == PlayerSpriteSet.Action.KICK
                || targetAction == PlayerSpriteSet.Action.THROW
                || targetAction == PlayerSpriteSet.Action.AERIAL_SPIN
                || targetAction == PlayerSpriteSet.Action.CAST_BEAM)) {
            playerSprites.playAction(targetAction);
        } else {
            playerSprites.setAction(targetAction);
        }
        playerSprites.update(deltaTime);
    }

    private PlayerSpriteSet.Action determinePlayerAction(Player player, AttackHitbox currentAttack) {
        if (player.isDashing()) {
            return PlayerSpriteSet.Action.DASH;
        }
        if (player.isCastingSkillI() || player.isCastingSkillU()) {
            return PlayerSpriteSet.Action.CAST_BEAM;
        }
        if (currentAttack != null && currentAttack.isActive()) {
            switch (currentAttack.getType()) {
                case AERIAL_SPIN_J -> { return PlayerSpriteSet.Action.AERIAL_SPIN; }
                case NORMAL_J -> { return PlayerSpriteSet.Action.PUNCH_1; }
                case NORMAL_J_2 -> { return PlayerSpriteSet.Action.PUNCH_2; }
                case NORMAL_J_3 -> { return PlayerSpriteSet.Action.KICK; }
                case SUPER_ULTIMATE_I, ULTIMATE_U -> { return PlayerSpriteSet.Action.CAST_BEAM; }
                default -> { }
            }
        }
        if (throwAnimTimer > 0.0) {
            return PlayerSpriteSet.Action.THROW;
        }
        if (player.isBlocking()) {
            return PlayerSpriteSet.Action.BLOCK;
        }
        if (!player.isOnGround()) {
            return player.getVy() < 0 ? PlayerSpriteSet.Action.JUMP : PlayerSpriteSet.Action.FALL;
        }
        double speed = Math.abs(player.getVx());
        if (speed >= 220.0) {
            return PlayerSpriteSet.Action.RUN;
        }
        if (speed > 18.0) {
            return PlayerSpriteSet.Action.WALK;
        }
        return PlayerSpriteSet.Action.IDLE;
    }

    private void updatePlayerAttackVfx(double deltaTime, Player player) {
        List<AttackHitbox> activeAttacks = player.getActiveAttacks();
        for (AttackHitbox atk : activeAttacks) {
            if (!atk.isActive()) {
                continue;
            }
            VfxSpriteSet.Effect vfxEffect = switch (atk.getType()) {
                case RANGED_THROW_K -> VfxSpriteSet.Effect.PI_PROJECTILE;
                case ULTIMATE_U -> VfxSpriteSet.Effect.FORCE_FIELD;
                case SUPER_ULTIMATE_I -> VfxSpriteSet.Effect.ENERGY_BEAM;
                default -> null;
            };
            if (vfxEffect != null) {
                SpriteAnimation anim = attackVfxMap.computeIfAbsent(atk, k -> VfxSpriteSet.createAnimation(vfxEffect));
                anim.update(deltaTime);
            }
        }
        attackVfxMap.keySet().removeIf(atk -> !atk.isActive());
    }

    private void updateDoubtAnimation(double deltaTime, DoubtBoss boss) {
        if (boss.isStunned()) {
            return;
        }
        PlayerSpriteSet.Action action;
        if (boss.isMeleeSmashing()) {
            action = PlayerSpriteSet.Action.KICK;
        } else if (boss.isAttackAnimating()) {
            action = PlayerSpriteSet.Action.PUNCH_2;
        } else if (!boss.isOnGround()) {
            action = boss.getVy() < 0 ? PlayerSpriteSet.Action.JUMP : PlayerSpriteSet.Action.FALL;
        } else if (Math.abs(boss.getVx()) > 260.0) {
            action = PlayerSpriteSet.Action.DASH;
        } else if (Math.abs(boss.getVx()) > 25.0) {
            action = PlayerSpriteSet.Action.RUN;
        } else {
            action = PlayerSpriteSet.Action.IDLE;
        }
        doubtSprites.setAction(action);
        doubtSprites.update(deltaTime);
    }

    /**
     * Vẽ nhân vật chính Minh Khôi bằng bộ 13 sprite TV4 kèm Dash afterimage, Khiên 360° VFX và kỹ năng J/K/U/I.
     */
    public void renderPlayer(GraphicsContext gc, Player player) {
        if (gc == null || player == null) {
            return;
        }

        // 1. Vẽ bóng mờ Dash & vòng sóng Dash / Double Jump
        for (Player.DashGhost ghost : player.getDashGhosts()) {
            double alpha = ghost.getAlpha();
            if (alpha <= 0) {
                continue;
            }
            gc.save();
            gc.setGlobalAlpha(alpha * 0.42);
            double drawY = ghost.getY() + ghost.getHeight() - PLAYER_DRAW_HEIGHT + 5.0;
            playerSprites.renderOrFallback(
                    gc, ghost.getX(), drawY, ghost.getWidth(), PLAYER_DRAW_HEIGHT,
                    !ghost.isFacingRight(),
                    () -> {
                        gc.setFill(Color.color(0.0, 0.85, 1.0, alpha * 0.40));
                        gc.fillRoundRect(ghost.getX(), ghost.getY(), ghost.getWidth(), ghost.getHeight(), 8, 8);
                    }
            );
            gc.restore();
        }

        double dashBurstTimer = player.getDashBurstTimer();
        if (dashBurstTimer > 0) {
            double ringRadius = (0.22 - dashBurstTimer) * 165.0;
            double alpha = Math.max(0.0, dashBurstTimer / 0.22);
            gc.setStroke(Color.color(0.0, 0.9, 1.0, alpha));
            gc.setLineWidth(3.0 * alpha);
            gc.strokeOval(
                    player.getDashBurstX() - ringRadius,
                    player.getDashBurstY() - ringRadius,
                    ringRadius * 2.0,
                    ringRadius * 2.0
            );
        }

        if (player.getDoubleJumpEffectTimer() > 0) {
            gc.setStroke(Color.web("#50E3C2"));
            gc.setLineWidth(2.6);
            gc.strokeOval(player.getX() - 10, player.getY() + player.getHeight() - 10, player.getWidth() + 20, 12);
        }

        // 2. Bóng đổ dưới chân nhân vật
        gc.setFill(Color.rgb(9, 13, 22, 0.34));
        gc.fillOval(player.getX() - 4, player.getY() + player.getHeight() - 6, player.getWidth() + 8, 10);

        // 3. Hiệu ứng nhấp nháy i-frames khi vừa trúng đòn
        boolean blinkSkip = player.isInvincible() && player.getDashTimer() <= 0
                && ((int) (player.getInvincibilityTimer() * 20) % 2 == 0);
        if (!blinkSkip && player.isAlive()) {
            double drawY = player.getY() + player.getHeight() - PLAYER_DRAW_HEIGHT + 5.0;
            playerSprites.renderOrFallback(
                    gc,
                    player.getX(),
                    drawY,
                    player.getWidth(),
                    PLAYER_DRAW_HEIGHT,
                    !player.isFacingRight(),
                    () -> PlayerFallbackRenderer.render(gc, player)
            );
        }

        // 4. Hiệu ứng Khiên năng lượng 360° [S] bằng TV4 VFX kèm thanh độ bền khiên trực quan
        if (player.isBlocking()) {
            double cx = player.getCenterX();
            double cy = player.getCenterY() - 4.0;
            double size = 148.0;
            double shieldRatio = player.getShieldRatio();
            boolean lowShield = shieldRatio <= 0.35;
            Color ringColor = lowShield ? Color.web("#F97316") : Color.web("#38BDF8");

            gc.save();
            gc.setGlobalAlpha(lowShield ? (0.62 + 0.28 * Math.sin(animClock * 18.0)) : 0.88);
            shieldVfx.renderOrFallback(gc, cx - size * 0.5, cy - size * 0.5, size, size, false, () -> {
                gc.setFill(lowShield ? Color.color(0.98, 0.45, 0.09, 0.22) : Color.color(0.0, 0.85, 1.0, 0.22));
                gc.fillOval(cx - 64, cy - 64, 128, 128);
                gc.setStroke(ringColor);
                gc.setLineWidth(3.2);
                gc.strokeOval(cx - 64, cy - 64, 128, 128);
            });
            if (lowShield) {
                gc.setStroke(Color.color(0.98, 0.45, 0.09, 0.85));
                gc.setLineWidth(2.6);
                gc.setLineDashes(8.0, 5.0);
                gc.strokeOval(cx - 66, cy - 66, 132, 132);
                gc.setLineDashes(null);
            }
            if (player.getBlockSparkTimer() > 0) {
                gc.setStroke(Color.WHITE);
                gc.setLineWidth(2.6);
                gc.strokeOval(cx - 70, cy - 70, 140, 140);
            }
            gc.restore();

            // Thanh độ bền khiên mini ngay trên đầu nhân vật
            double miniW = 60.0;
            double miniH = 6.0;
            double miniX = cx - miniW * 0.5;
            double miniY = player.getY() - 32.0;
            gc.save();
            gc.setFill(Color.rgb(15, 23, 42, 0.88));
            gc.fillRoundRect(miniX - 1, miniY - 1, miniW + 2, miniH + 2, 4, 4);
            gc.setFill(ringColor);
            gc.fillRoundRect(miniX, miniY, miniW * shieldRatio, miniH, 3, 3);
            gc.setTextAlign(TextAlignment.CENTER);
            gc.setFont(MINI_TAG_FONT);
            gc.setFill(ringColor);
            gc.fillText(String.format("KHIÊN %.0f/%.0f", player.getShieldHp(), player.getMaxShieldHp()), cx, miniY - 5.0);
            gc.restore();
        } else if (player.isShieldBroken() && !player.isStunned()) {
            gc.save();
            gc.setTextAlign(TextAlignment.CENTER);
            gc.setFont(MINI_TAG_FONT);
            gc.setFill(Color.web("#F97316"));
            gc.fillText(String.format("💥 VỠ KHIÊN (%.1fs)", player.getShieldBreakTimer()), player.getCenterX(), player.getY() - 36);
            gc.restore();
        }

        // 5. Vòng sao choáng / làm chậm trên Player
        if (player.isStunned()) {
            double cx = player.getCenterX();
            stunHaloVfx.renderOrFallback(gc, cx - 44, player.getY() - 42, 88, 44, false, null);
        } else if (player.isSlowed()) {
            gc.save();
            gc.setTextAlign(TextAlignment.CENTER);
            gc.setFont(MINI_TAG_FONT);
            gc.setFill(Color.web("#38BDF8"));
            gc.fillText("❄ LÀM CHẬM", player.getCenterX(), player.getY() - 34);
            gc.restore();
        }

        // 6. Banner tên chiêu thức vừa tung (trên đầu nhân vật)
        String lastSkill = player.getLastExecutedSkill();
        if (player.getSkillBannerTimer() > 0 && lastSkill != null && !lastSkill.isEmpty()) {
            gc.save();
            gc.setTextAlign(TextAlignment.CENTER);
            gc.setFont(SKILL_TAG_FONT);
            gc.setFill(Color.web("#FEF08A"));
            gc.fillText(lastSkill, player.getCenterX(), player.getY() - 22);
            gc.restore();
        }

        // 7. Vẽ các đòn đánh & kỹ năng đang kích hoạt của Player bằng TV4 VFX
        for (AttackHitbox atk : player.getActiveAttacks()) {
            renderPlayerAttack(gc, atk);
        }
    }

    private void renderPlayerAttack(GraphicsContext gc, AttackHitbox atk) {
        if (atk == null || !atk.isActive() || atk.getBounds() == null) {
            return;
        }
        double bx = atk.getBounds().x();
        double by = atk.getBounds().y();
        double bw = atk.getBounds().width();
        double bh = atk.getBounds().height();
        double cx = bx + bw * 0.5;
        double cy = by + bh * 0.5;

        SpriteAnimation vfxAnim = attackVfxMap.get(atk);
        if (atk.getType() == AttackType.RANGED_THROW_K && vfxAnim != null) {
            double size = 46.0;
            vfxAnim.renderOrFallback(gc, cx - size * 0.5, cy - size * 0.5, size, size, atk.getVx() < 0, () -> atk.render(gc));
            return;
        }
        if (atk.getType() == AttackType.ULTIMATE_U && vfxAnim != null) {
            gc.save();
            gc.setGlobalAlpha(0.84);
            vfxAnim.renderOrFallback(gc, bx, by, bw, bh, false, () -> atk.render(gc));
            gc.restore();
            return;
        }
        if (atk.getType() == AttackType.SUPER_ULTIMATE_I && vfxAnim != null) {
            boolean flip = atk.getKnockbackX() < 0;
            double drawW = Math.max(bw, 220.0);
            double drawH = Math.max(bh, 110.0);
            double drawX = flip ? (bx + bw - drawW) : bx;
            double drawY = cy - drawH * 0.5;
            vfxAnim.renderOrFallback(gc, drawX, drawY, drawW, drawH, flip, () -> atk.render(gc));
            return;
        }
        // Đòn cận chiến J1/J2/J3 và Đá Xoáy trên không: vệt chém tinh gọn (nhân vật đã có sprite đấm/đá/xoáy!)
        if (atk.getType() == AttackType.AERIAL_SPIN_J) {
            gc.save();
            gc.setStroke(Color.rgb(56, 189, 248, 0.72));
            gc.setLineWidth(3.5);
            gc.strokeOval(bx + 6, by + 6, bw - 12, bh - 12);
            gc.restore();
        } else if (atk.getType().isComboFinisher()) {
            gc.save();
            gc.setStroke(Color.rgb(250, 204, 21, 0.85));
            gc.setLineWidth(4.0);
            gc.strokeOval(bx + 4, by + 4, bw - 8, bh - 8);
            gc.restore();
        }
    }

    /**
     * Vẽ Quái vật hoặc Boss bằng bộ {@link EnemySpriteSet} chuẩn kích thước frame TV4 (hoặc Mirror Shadow cho DoubtBoss).
     */
    public void renderEnemy(GraphicsContext gc, Enemy enemy) {
        if (gc == null || enemy == null || !enemy.isActive() || enemy.isDead()) {
            return;
        }

        if (enemy instanceof DoubtBoss doubtBoss) {
            renderDoubtBoss(gc, doubtBoss);
            return;
        }

        EnemySpriteSet.EnemyKind kind = resolveEnemyKind(enemy);
        if (kind == null) {
            // Quái phụ / Lính gác / PerfectionistBoss dùng render sắc nét sẵn có của TV3 + VFX TV4
            if (enemy instanceof CourseBoss boss && boss.getCurrentPhase() >= 3) {
                renderBossEnrageAura(gc, boss);
            }
            enemy.render(gc);
            if (enemy.isStunned()) {
                stunHaloVfx.renderOrFallback(gc, enemy.getCenterX() - 48, enemy.getY() - 36, 96, 48, false, null);
            }
            return;
        }

        boolean isBoss = enemy instanceof CourseBoss;
        if (isBoss) {
            CourseBoss boss = (CourseBoss) enemy;
            boss.renderPreSpriteOverlays(gc);
            if (boss.getCurrentPhase() >= 3) {
                renderBossEnrageAura(gc, boss);
            }
        } else if (enemy instanceof SlowAuraGuardEnemy slowGuard) {
            slowGuard.renderPreSpriteOverlay(gc);
        } else if (enemy instanceof BomberGuardEnemy bomberGuard) {
            bomberGuard.renderPreSpriteOverlay(gc);
        } else if (enemy instanceof HealerGuardEnemy healerGuard) {
            healerGuard.renderPreSpriteOverlay(gc);
        } else if (enemy instanceof CalculusDiveGuardEnemy diveGuard) {
            diveGuard.renderPreSpriteOverlay(gc);
        }

        EnemyAnimTracker tracker = enemyTrackers.computeIfAbsent(enemy, k -> new EnemyAnimTracker(kind));
        SpriteAnimation activeAnim = isEnemyAttacking(enemy) ? tracker.attackAnim : tracker.moveAnim;

        double targetH = resolveEnemyDrawHeight(enemy, kind);
        double aspect = (double) activeAnim.getFrameWidth() / activeAnim.getFrameHeight();
        double drawW = targetH * aspect;
        double drawX = enemy.getCenterX() - drawW * 0.5;
        double drawY = kind.isFlying()
                ? (enemy.getCenterY() - targetH * 0.5)
                : (enemy.getY() + enemy.getHeight() - targetH + 4.0);
        boolean flipX = enemy.getFacingDirection() < 0;

        // Bóng tiếp đất cho quái/boss đi bộ
        if (!kind.isFlying()) {
            gc.setFill(Color.rgb(9, 13, 22, 0.36));
            gc.fillOval(enemy.getX() - 6, enemy.getY() + enemy.getHeight() - 7, enemy.getWidth() + 12, 12);
        }

        // Hiệu ứng vệt gia tốc xanh lam sau lưng Boss Phụ Đạo Hàm khi tăng tốc cao
        if (enemy instanceof DerivativeSubBoss deriv && deriv.getAccelerationMultiplier() > 1.15 && !enemy.isStunned()) {
            gc.save();
            gc.setGlobalAlpha(0.28);
            double trailDir = -enemy.getFacingDirection();
            activeAnim.renderOrFallback(gc, drawX + trailDir * 22.0, drawY, drawW, targetH, flipX, null);
            gc.setGlobalAlpha(0.14);
            activeAnim.renderOrFallback(gc, drawX + trailDir * 42.0, drawY, drawW, targetH, flipX, null);
            gc.restore();
        }

        activeAnim.renderOrFallback(gc, drawX, drawY, drawW, targetH, flipX, () -> enemy.render(gc));

        if (enemy.isStunned()) {
            boolean isMini = enemy instanceof MiniFailedCourseEnemy;
            boolean isSubBoss = enemy instanceof MidtermSubBoss;
            boolean isGuard = (enemy instanceof GuardMinionEnemy
                    || enemy instanceof CalculusDiveGuardEnemy
                    || enemy instanceof BomberGuardEnemy
                    || enemy instanceof HealerGuardEnemy);
            double haloW = isBoss ? 112.0 : (isSubBoss ? 94.0 : (isMini ? 58.0 : (isGuard ? 64.0 : 80.0)));
            double haloH = isBoss ? 56.0 : (isSubBoss ? 47.0 : (isMini ? 29.0 : (isGuard ? 32.0 : 40.0)));
            stunHaloVfx.renderOrFallback(gc, enemy.getCenterX() - haloW * 0.5, drawY - 14, haloW, haloH, false, null);
        }

        if (isBoss) {
            ((CourseBoss) enemy).renderPostSpriteOverlays(gc);
        } else {
            Color barColor = (enemy instanceof DerivativeSubBoss) ? Color.web("#00E5FF")
                    : (enemy instanceof RecursiveSubBoss) ? Color.web("#EA80FC")
                    : (enemy instanceof MidtermSubBoss) ? Color.web("#FFAB00")
                    : (enemy instanceof SlowAuraGuardEnemy) ? Color.web("#00E5FF")
                    : (enemy instanceof BomberGuardEnemy) ? Color.web("#FF1744")
                    : (enemy instanceof HealerGuardEnemy) ? Color.web("#69F0AE")
                    : (enemy instanceof CalculusDiveGuardEnemy) ? Color.web("#80DEEA")
                    : (enemy instanceof GuardMinionEnemy guard) ? (guard.isEngagingTarget() ? Color.web("#FFD740") : Color.web("#82B1FF"))
                    : (enemy instanceof FGradeEnemy) ? Color.web("#EF4444")
                    : (enemy instanceof FailedCourseEnemy) ? Color.web("#F59E0B")
                    : Color.web("#38BDF8");
            enemy.renderHealthBarOverlay(gc, barColor);
            renderSubBossStatusTag(gc, enemy, drawY);
        }
    }

    private void renderDoubtBoss(GraphicsContext gc, DoubtBoss boss) {
        boss.renderPreSpriteOverlays(gc);
        if (boss.getCurrentPhase() >= 3) {
            renderBossEnrageAura(gc, boss);
        }

        double cx = boss.getCenterX();
        double cy = boss.getCenterY();
        double pulse = 1.0 + 0.08 * Math.sin(animClock * 4.5);

        RadialGradient shadowAura = new RadialGradient(
                0, 0, cx, cy, 92 * pulse, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.rgb(168, 85, 247, 0.52)),
                new Stop(0.55, Color.rgb(88, 28, 135, 0.28)),
                new Stop(1.0, Color.TRANSPARENT)
        );
        gc.setFill(shadowAura);
        gc.fillOval(cx - 92 * pulse, cy - 92 * pulse, 184 * pulse, 184 * pulse);

        double drawY = boss.getY() + boss.getHeight() - DOUBT_DRAW_HEIGHT + 6.0;
        boolean flipX = boss.getFacingDirection() < 0;

        gc.save();
        try {
            gc.setEffect(doubtShadowEffect);
            doubtSprites.renderOrFallback(
                    gc, boss.getX(), drawY, boss.getWidth(), DOUBT_DRAW_HEIGHT, flipX,
                    () -> boss.render(gc)
            );
        } finally {
            gc.restore();
        }

        // Đôi mắt đỏ rực đặc trưng của Bản Ngã Hoài Nghi (The Doubt)
        double eyeX = flipX ? (cx - 12.0) : (cx + 4.0);
        double eyeY = drawY + 42.0;
        gc.setFill(Color.rgb(239, 68, 68, 0.55));
        gc.fillOval(eyeX - 6, eyeY - 4, 24, 14);
        gc.setFill(Color.web("#FF1744"));
        gc.fillOval(eyeX, eyeY, 6, 5);
        gc.fillOval(eyeX + 8, eyeY, 6, 5);

        if (boss.isStunned()) {
            stunHaloVfx.renderOrFallback(gc, cx - 54, drawY - 16, 108, 54, false, null);
        }
        boss.renderPostSpriteOverlays(gc);
    }

    private void renderBossEnrageAura(GraphicsContext gc, CourseBoss boss) {
        double size = Math.max(boss.getWidth(), boss.getHeight()) * 1.65;
        gc.save();
        gc.setGlobalAlpha(0.75);
        bossEnrageVfx.renderOrFallback(
                gc,
                boss.getCenterX() - size * 0.5,
                boss.getCenterY() - size * 0.5,
                size, size, false, null
        );
        gc.restore();
    }

    /**
     * Vẽ đạn kẻ địch, vùng làm chậm/tua ngược và các Hazard kỹ năng Boss kết hợp VFX TV4.
     */
    public void renderCombatEffects(GraphicsContext gc,
                                    List<InfiniteLoopZone> loopZones,
                                    List<CombatHazard> hazards,
                                    List<Projectile> projectiles) {
        if (gc == null) {
            return;
        }
        if (loopZones != null) {
            for (InfiniteLoopZone zone : loopZones) {
                if (!zone.isActive()) continue;
                zone.render(gc);
                gc.save();
                gc.setGlobalAlpha(0.42);
                SpriteAnimation anim = (zone instanceof RewindLoopZone) ? rewindGlitchVfx : loopZoneVfx;
                anim.renderOrFallback(gc, zone.getX(), zone.getY(), zone.getWidth(), zone.getHeight(), false, null);
                gc.restore();
            }
        }
        if (hazards != null) {
            for (CombatHazard hazard : hazards) {
                if (!hazard.isActive()) continue;
                hazard.render(gc);
                if (!hazard.isTelegraphing()) {
                    gc.save();
                    gc.setGlobalAlpha(0.65);
                    if (hazard instanceof LaserSweepHazard) {
                        laserSweepVfx.renderOrFallback(gc, hazard.getX(), hazard.getY() - 14, hazard.getWidth(), Math.max(54, hazard.getHeight() + 28), false, null);
                    } else if (hazard instanceof IntegralRainHazard) {
                        integralRainVfx.renderOrFallback(gc, hazard.getX() - 12, hazard.getY() - 16, Math.max(52, hazard.getWidth() + 24), Math.max(96, hazard.getHeight() + 24), false, null);
                    } else if (hazard instanceof ShockwaveHazard) {
                        shockwaveVfx.renderOrFallback(gc, hazard.getX() - 24, hazard.getY() - 24, hazard.getWidth() + 48, hazard.getHeight() + 48, false, null);
                    }
                    gc.restore();
                }
            }
        }
        if (projectiles != null) {
            for (Projectile p : projectiles) {
                if (!p.isActive()) continue;
                double size = Math.max(28.0, Math.max(p.getWidth(), p.getHeight()) * 2.2);
                boolean drawn = enemyBulletVfx.renderOrFallback(
                        gc,
                        p.getCenterX() - size * 0.5,
                        p.getCenterY() - size * 0.5,
                        size, size, p.getVx() < 0,
                        () -> p.render(gc)
                );
                if (!drawn) {
                    p.render(gc);
                }
            }
        }
        for (ActiveBurst burst : activeBursts) {
            burst.anim.renderOrFallback(
                    gc,
                    burst.centerX - burst.drawW * 0.5,
                    burst.centerY - burst.drawH * 0.5,
                    burst.drawW, burst.drawH,
                    burst.flipX, null
            );
        }
    }

    /**
     * Vẽ NPC bằng sprite hoạt họa 4 frame (128×128) nếu đã có tài nguyên tương ứng.
     */
    public boolean renderNpcSprite(GraphicsContext gc, String npcId, double nx, double ny, boolean faceLeft) {
        if (gc == null || npcId == null) {
            return false;
        }
        if ("npc_nam_ktx".equals(npcId)) {
            return renderNpcAnim(gc, namLetterAnim, nx, ny, false);
        }
        if ("npc_tuan_linh_c1".equals(npcId)) {
            boolean drewTuan = renderNpcAnim(gc, tuanNpcAnim, nx - 24.0, ny, faceLeft);
            boolean drewLinh = renderNpcAnim(gc, linhNpcAnim, nx + 24.0, ny, faceLeft);
            return drewTuan || drewLinh;
        }
        SpriteAnimation anim = switch (npcId) {
            case "npc_co_van_b1", "npc_thay_huong_dan", "npc_thay_grad" -> teacherNpcAnim;
            case "npc_tuan_parabol", "npc_tuan_grad", "npc_sv_tinh_nguyen" -> tuanNpcAnim;
            case "npc_nam_d3", "npc_nam_lab", "npc_nam_grad" -> namNpcAnim;
            case "npc_linh_tqb", "npc_linh_grad", "npc_thu_thu" -> linhNpcAnim;
            case "npc_giang_vien_the_chat" -> peTeacherNpcAnim;
            case "npc_co_ban_com" -> coBanComNpcAnim;
            default -> null;
        };
        if (anim == null) {
            return false;
        }
        return renderNpcAnim(gc, anim, nx, ny, faceLeft);
    }

    /**
     * Vẽ NPC Thầy Hướng Dẫn bằng sprite hoạt họa 4 frame TV4 {@code npc_teacher_idle.png}.
     */
    public boolean renderTeacherNpc(GraphicsContext gc, double nx, double ny, boolean faceLeft) {
        return renderNpcAnim(gc, teacherNpcAnim, nx, ny, faceLeft);
    }

    private boolean renderNpcAnim(GraphicsContext gc, SpriteAnimation anim, double nx, double ny, boolean faceLeft) {
        if (gc == null || anim == null) {
            return false;
        }
        double drawX = nx + 25.0 - TEACHER_DRAW_HEIGHT * 0.5;
        double drawY = ny + 80.0 - TEACHER_DRAW_HEIGHT + 4.0;
        gc.setFill(Color.rgb(15, 23, 42, 0.30));
        gc.fillOval(nx + 5, ny + 76, 40, 8);
        return anim.renderOrFallback(gc, drawX, drawY, TEACHER_DRAW_HEIGHT, TEACHER_DRAW_HEIGHT, faceLeft, null);
    }

    private static void renderSubBossStatusTag(GraphicsContext gc, Enemy enemy, double drawY) {
        String tag = null;
        Color tagColor = null;
        if (enemy instanceof DerivativeSubBoss deriv) {
            if (deriv.isShowingResetFeedback()) {
                tag = "f'(x)=0 [RESET TỐC ĐỘ!]";
                tagColor = Color.web("#69F0AE");
            } else if (deriv.getAccelerationMultiplier() > 1.05) {
                tag = String.format("f'(x) GIA TỐC x%.2f", deriv.getAccelerationMultiplier());
                tagColor = Color.web("#00E5FF");
            }
        } else if (enemy instanceof RecursiveSubBoss rec) {
            tag = (rec.getGeneration() == 0) ? "T(n) [TÁCH x2]" : ("CLONE #" + rec.getGeneration());
            tagColor = Color.web("#EA80FC");
        }
        if (tag == null) {
            return;
        }
        gc.save();
        gc.setTextAlign(TextAlignment.CENTER);
        gc.setFont(Font.font("Consolas", FontWeight.EXTRA_BOLD, 11));
        double ty = Math.min(enemy.getY() - 22.0, drawY - 8.0);
        gc.setFill(Color.rgb(15, 23, 42, 0.78));
        double bw = tag.length() * 6.8 + 12.0;
        gc.fillRoundRect(enemy.getCenterX() - bw * 0.5, ty - 12.0, bw, 16.0, 5, 5);
        gc.setFill(tagColor);
        gc.fillText(tag, enemy.getCenterX(), ty);
        gc.restore();
    }

    public static EnemySpriteSet.EnemyKind resolveEnemyKind(Enemy enemy) {
        if (enemy instanceof AlgebraBoss) return EnemySpriteSet.EnemyKind.ALGEBRA_BOSS;
        if (enemy instanceof CalculusBoss) return EnemySpriteSet.EnemyKind.CALCULUS_BOSS;
        if (enemy instanceof DsaBoss) return EnemySpriteSet.EnemyKind.DSA_BOSS;
        if (enemy instanceof PerfectionistBoss) return EnemySpriteSet.EnemyKind.PERFECTIONIST_BOSS;
        if (enemy instanceof ThesisBoss) return EnemySpriteSet.EnemyKind.THESIS_BOSS;
        if (enemy instanceof DerivativeSubBoss) return EnemySpriteSet.EnemyKind.DERIVATIVE_SUB_BOSS;
        if (enemy instanceof RecursiveSubBoss) return EnemySpriteSet.EnemyKind.RECURSIVE_SUB_BOSS;
        if (enemy instanceof MidtermSubBoss) return EnemySpriteSet.EnemyKind.MIDTERM_SUB_BOSS;
        if (enemy instanceof SlowAuraGuardEnemy) return EnemySpriteSet.EnemyKind.SLOW_AURA_GUARD;
        if (enemy instanceof GuardMinionEnemy) return EnemySpriteSet.EnemyKind.GUARD_MINION;
        if (enemy instanceof CalculusDiveGuardEnemy) return EnemySpriteSet.EnemyKind.CALCULUS_DIVE_GUARD;
        if (enemy instanceof BomberGuardEnemy) return EnemySpriteSet.EnemyKind.BOMBER_GUARD;
        if (enemy instanceof HealerGuardEnemy) return EnemySpriteSet.EnemyKind.HEALER_GUARD;
        if (enemy instanceof FGradeEnemy) return EnemySpriteSet.EnemyKind.F_GRADE;
        if (enemy instanceof FailedCourseEnemy) return EnemySpriteSet.EnemyKind.FAILED_COURSE;
        if (enemy instanceof BugTargetEnemy) return EnemySpriteSet.EnemyKind.BUG_TARGET;
        return null;
    }

    private static boolean isEnemyAttacking(Enemy enemy) {
        if (enemy.isAttackAnimating() || (enemy instanceof PlatformEnemy pe && pe.isMeleeSmashing())) {
            return true;
        }
        if (enemy instanceof CalculusDiveGuardEnemy diveGuard) {
            CalculusDiveGuardEnemy.FlightState st = diveGuard.getFlightState();
            return st == CalculusDiveGuardEnemy.FlightState.DIVE_TELEGRAPH
                    || st == CalculusDiveGuardEnemy.FlightState.DIVING_STRIKE;
        }
        if (enemy instanceof BomberGuardEnemy bomberGuard) {
            return bomberGuard.isFusePrimed();
        }
        if (enemy instanceof HealerGuardEnemy healerGuard) {
            return healerGuard.isTelegraphingHeal() || healerGuard.isHealingVisualActive();
        }
        return false;
    }

    public static double resolveEnemyDrawHeight(Enemy enemy, EnemySpriteSet.EnemyKind kind) {
        return switch (kind) {
            case ALGEBRA_BOSS, CALCULUS_BOSS, DSA_BOSS, PERFECTIONIST_BOSS, THESIS_BOSS -> Math.max(134.0, enemy.getHeight() * 1.24);
            case MIDTERM_SUB_BOSS, DERIVATIVE_SUB_BOSS -> Math.max(110.0, enemy.getHeight() * 1.36);
            case RECURSIVE_SUB_BOSS -> Math.max(82.0, enemy.getHeight() * 1.36);
            case F_GRADE -> Math.max(76.0, enemy.getHeight() * 1.55);
            case FAILED_COURSE -> (enemy instanceof MiniFailedCourseEnemy)
                    ? Math.max(54.0, enemy.getHeight() * 1.48)
                    : Math.max(88.0, enemy.getHeight() * 1.48);
            case BUG_TARGET -> Math.max(54.0, enemy.getHeight() * 1.45);
            case GUARD_MINION -> Math.max(66.0, enemy.getHeight() * 1.56);
            case SLOW_AURA_GUARD -> Math.max(68.0, enemy.getHeight() * 1.60);
            case BOMBER_GUARD -> Math.max(64.0, enemy.getHeight() * 1.52);
            case HEALER_GUARD -> Math.max(68.0, enemy.getHeight() * 1.55);
            case CALCULUS_DIVE_GUARD -> Math.max(70.0, enemy.getHeight() * 1.65);
        };
    }

    public PlayerSpriteSet.Action getCurrentPlayerSpriteAction() {
        return playerSprites.getCurrentAction();
    }
}

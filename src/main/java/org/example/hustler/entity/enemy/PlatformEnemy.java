package org.example.hustler.entity.enemy;

import org.example.hustler.entity.Player;
import org.example.hustler.entity.enemy.ai.EnemyAIStrategy;
import org.example.hustler.world.Platform;

import java.util.List;

/**
 * Lớp trừu tượng trung gian cho tất cả các Quái vật, Lính Gác, Boss phụ và Boss chính di chuyển trên mặt đất
 * và tương tác với các bục địa hình ({@link Platform}) trong màn chơi Side-Scrolling.
 * <p>
 * Gom chung toàn bộ logic vật lý trọng lực, đáp bục địa hình, bật nhảy lên bục thấp lân cận,
 * tụt xuống khỏi bục và hoạt ảnh vung đòn cận chiến nhằm loại bỏ hoàn toàn trùng lặp code.
 */
public abstract class PlatformEnemy extends Enemy {

    public static final double DEFAULT_GROUND_Y = 620.0;

    private final double gravity;
    private final double jumpVelocity;
    private final double jumpCooldownDuration;
    private final double maxLowPlatformStepHeight;
    private final double maxLowPlatformHorizontalGap;
    private final double minFootElevationDiffForJump;
    private final double fallbackJumpHorizontalRange;
    private final double platformHorizontalInset;
    private final double platformLandingTolerance;
    private final double dropPassThroughDuration;
    private final double dropCooldownDuration;
    private final double dropInitialVy;
    private final boolean standaloneFallbackGravity;

    protected double lastGroundY = DEFAULT_GROUND_Y;
    protected boolean onGround = true;
    protected boolean onPlatform = false;
    protected double jumpCooldownTimer = 0.0;
    protected double platformDropTimer = 0.0;
    protected double dropCooldownTimer = 0.0;
    protected double meleeAnimTimer = 0.0;
    protected boolean managedByRoomPhysics = false;
    protected List<Platform> knownPlatforms = null;

    public double getLastGroundY() {
        return lastGroundY;
    }

    /**
     * Đồng bộ mặt sàn {@code groundY} của phòng hiện tại vào thực thể mặt đất
     * và cập nhật lại trạng thái {@code onGround} ban đầu khi vừa đưa vào phòng.
     */
    public void setGroundY(double groundY) {
        if (groundY > 0) {
            this.lastGroundY = groundY;
            if (!onPlatform) {
                this.onGround = (y + height) >= (this.lastGroundY - 2.0);
            }
        }
    }

    protected PlatformEnemy(String name, double x, double y, double width, double height,
                            double maxHealth, double damage, double speed, EnemyAIStrategy strategy,
                            double gravity, double jumpVelocity, double jumpCooldownDuration,
                            double maxLowPlatformStepHeight, double maxLowPlatformHorizontalGap,
                            double minFootElevationDiffForJump, double fallbackJumpHorizontalRange,
                            double platformHorizontalInset, double platformLandingTolerance,
                            double dropPassThroughDuration, double dropCooldownDuration, double dropInitialVy,
                            boolean standaloneFallbackGravity) {
        super(name, x, y, width, height, maxHealth, damage, speed, strategy);
        this.gravity = gravity;
        this.jumpVelocity = jumpVelocity;
        this.jumpCooldownDuration = jumpCooldownDuration;
        this.maxLowPlatformStepHeight = maxLowPlatformStepHeight;
        this.maxLowPlatformHorizontalGap = maxLowPlatformHorizontalGap;
        this.minFootElevationDiffForJump = minFootElevationDiffForJump;
        this.fallbackJumpHorizontalRange = fallbackJumpHorizontalRange;
        this.platformHorizontalInset = platformHorizontalInset;
        this.platformLandingTolerance = platformLandingTolerance;
        this.dropPassThroughDuration = dropPassThroughDuration;
        this.dropCooldownDuration = dropCooldownDuration;
        this.dropInitialVy = dropInitialVy;
        this.standaloneFallbackGravity = standaloneFallbackGravity;
    }

    public void setKnownPlatforms(List<Platform> platforms) {
        this.knownPlatforms = platforms;
    }

    public List<Platform> getKnownPlatforms() {
        return knownPlatforms;
    }

    /**
     * Hook cho phép lớp con (ví dụ {@link CourseBoss} khi đang thi triển dịch chuyển xả đạn) khóa tạm thời thao tác nhảy/tụt bục.
     */
    protected boolean canNavigatePlatforms() {
        return true;
    }

    /**
     * Kiểm tra xem ngay gần thực thể có bục thấp nào trong tầm 1 bước nhảy ({@code <= maxLowPlatformStepHeight})
     * để nhảy lên tiếp cận mục tiêu hay không (tuyệt đối không nhảy trực tiếp từ mặt đất lên bục cao nhất).
     */
    public boolean canJumpToNearbyLowPlatform(Player target) {
        if (target == null || target.isDead() || !onGround || jumpCooldownTimer > 0 || !canNavigatePlatforms()) {
            return false;
        }
        double footY = this.y + this.height;
        double targetFootY = target.getY() + target.getHeight();
        if (footY - targetFootY < minFootElevationDiffForJump) {
            return false;
        }

        if (knownPlatforms != null) {
            for (Platform p : knownPlatforms) {
                double stepUp = footY - p.getY();
                if (stepUp > 24.0 && stepUp <= maxLowPlatformStepHeight) {
                    double horizGap = horizontalGapToPlatform(p);
                    if (horizGap <= maxLowPlatformHorizontalGap && targetFootY <= p.getY() + 24.0) {
                        return true;
                    }
                }
            }
            return false;
        }

        double verticalDiff = footY - targetFootY;
        return verticalDiff <= maxLowPlatformStepHeight
                && Math.abs(target.getCenterX() - getCenterX()) <= fallbackJumpHorizontalRange;
    }

    protected double horizontalGapToPlatform(Platform p) {
        double cx = getCenterX();
        if (cx >= p.getX() && cx <= p.getX() + p.getWidth()) {
            return 0.0;
        }
        return Math.min(Math.abs(cx - p.getX()), Math.abs(cx - (p.getX() + p.getWidth())));
    }

    protected void updatePlatformTimers(double deltaTime) {
        if (deltaTime <= 0) {
            return;
        }
        if (meleeAnimTimer > 0) {
            meleeAnimTimer = Math.max(0.0, meleeAnimTimer - deltaTime);
        }
        if (jumpCooldownTimer > 0) {
            jumpCooldownTimer = Math.max(0.0, jumpCooldownTimer - deltaTime);
        }
        if (dropCooldownTimer > 0) {
            dropCooldownTimer = Math.max(0.0, dropCooldownTimer - deltaTime);
        }
    }

    @Override
    protected void onBeforeStrategyUpdate(double deltaTime, Player player) {
        updatePlatformTimers(deltaTime);
    }

    @Override
    protected void onAfterStrategyUpdate(double deltaTime, Player player) {
        if (!standaloneFallbackGravity || deltaTime <= 0 || managedByRoomPhysics) {
            return;
        }
        if (!onGround || y + height < lastGroundY) {
            vy += gravity * deltaTime;
            y += vy * deltaTime;
            if (y + height >= lastGroundY) {
                y = lastGroundY - height;
                vy = 0;
                onGround = true;
                onPlatform = false;
            } else {
                onGround = false;
            }
        } else {
            y = lastGroundY - height;
            vy = 0;
        }
    }

    /**
     * Thực hiện cú nhảy lên bục thấp lân cận (không thể nhảy khi đang bị choáng; giảm nhẹ lực nhảy khi bị làm chậm).
     */
    public boolean jump() {
        if (isDead() || !active || isStunned() || !canNavigatePlatforms()) {
            return false;
        }
        if (onGround && jumpCooldownTimer <= 0) {
            this.vy = jumpVelocity * (isSlowed() ? 0.85 : 1.0);
            this.onGround = false;
            this.onPlatform = false;
            this.platformDropTimer = 0.0;
            this.jumpCooldownTimer = jumpCooldownDuration;
            return true;
        }
        return false;
    }

    /**
     * Cho phép thực thể chủ động tụt xuống khỏi bục địa hình ({@link Platform}) khi người chơi đứng bên dưới.
     */
    public boolean dropDownFromPlatform() {
        if (isDead() || !active || isStunned() || !canNavigatePlatforms()) {
            return false;
        }
        if (onGround && (onPlatform || (y + height) < lastGroundY - 10.0) && dropCooldownTimer <= 0) {
            this.platformDropTimer = dropPassThroughDuration;
            this.dropCooldownTimer = dropCooldownDuration;
            this.onGround = false;
            this.onPlatform = false;
            this.vy = Math.max(this.vy, dropInitialVy);
            return true;
        }
        return false;
    }

    /**
     * Cập nhật trọng lực, nhảy và va chạm đáp bục địa hình ({@link Platform}) / mặt đất.
     */
    public void updateVerticalPhysics(double deltaTime, List<Platform> platforms, double groundY) {
        if (deltaTime <= 0 || isDead() || !active) {
            return;
        }
        this.managedByRoomPhysics = true;
        this.knownPlatforms = platforms != null ? platforms : List.of();
        if (groundY > 0) {
            this.lastGroundY = groundY;
        }
        if (platformDropTimer > 0) {
            platformDropTimer = Math.max(0.0, platformDropTimer - deltaTime);
        }

        double prevBottom = y + height;
        vy += gravity * deltaTime;
        y += vy * deltaTime;
        onGround = false;
        onPlatform = false;

        if (vy >= 0 && platformDropTimer <= 0 && platforms != null) {
            for (Platform p : platforms) {
                boolean horizontalOverlap = (x + width - platformHorizontalInset > p.getX())
                        && (x + platformHorizontalInset < p.getX() + p.getWidth());
                double platformTop = p.getY();
                if (horizontalOverlap && prevBottom <= platformTop + platformLandingTolerance && (y + height) >= platformTop) {
                    y = platformTop - height;
                    vy = 0;
                    onGround = true;
                    onPlatform = true;
                    break;
                }
            }
        }

        if (y + height >= lastGroundY) {
            y = lastGroundY - height;
            vy = 0;
            onGround = true;
            onPlatform = false;
        }
    }

    public void triggerMeleeSmashAnimation() {
        triggerMeleeSmashAnimation(0.28);
    }

    public void triggerMeleeSmashAnimation(double durationSeconds) {
        this.meleeAnimTimer = Math.max(0.1, durationSeconds);
        triggerAttackAnimation();
    }

    public boolean isMeleeSmashing() {
        return meleeAnimTimer > 0;
    }

    public boolean isOnGround() {
        return onGround;
    }

    public void setOnGround(boolean onGround) {
        this.onGround = onGround;
    }

    public boolean isOnPlatform() {
        return onPlatform;
    }

    public boolean isManagedByRoomPhysics() {
        return managedByRoomPhysics;
    }
}

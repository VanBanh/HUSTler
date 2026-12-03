package org.example.hustler.entity.enemy.ai;

import org.example.hustler.entity.Player;
import org.example.hustler.entity.enemy.Enemy;

/**
 * Chiến thuật cho Quái "Điểm F" ({@code FGradeEnemy}):
 * <ul>
 *   <li><b>PATROL_ZIGZAG</b>: Bay lượn theo quỹ đạo hình sin / zig-zag trên không.</li>
 *   <li><b>LOCK_AND_DIVE</b>: Khi phát hiện Player trong tầm ({@code detectionRange}), khóa vị trí mục tiêu
 *       và lao xuống bổ nhào (dive attack) với tốc độ cao.</li>
 *   <li><b>ASCEND_RECOVERY</b>: Sau khi hoàn tất cú bổ nhào (chạm độ sâu mục tiêu hoặc hết thời gian lao),
 *       bay vọt lên lại độ cao tuần tra ban đầu rồi tiếp tục bay zig-zag.</li>
 * </ul>
 */
public class ZigZagDiveStrategy implements EnemyAIStrategy {

    public enum State {
        PATROL_ZIGZAG,
        LOCK_AND_DIVE,
        ASCEND_RECOVERY
    }

    private static final double MAX_DIVE_DURATION = 1.4;
    private static final double EDGE_MARGIN = 60.0;

    private State state = State.PATROL_ZIGZAG;
    private double timeElapsed = 0.0;
    private double baseAltitudeY = Double.NaN;
    private double horizontalDirection = 1.0;

    private final double zigZagAmplitude;
    private final double zigZagFrequency;
    private final double detectionRange;
    private final double diveSpeedMultiplier;
    private final double diveCooldownDuration;
    private double cooldownTimer = 0.0;

    private double diveTargetX;
    private double diveTargetY;
    private double diveDirX = 0.0;
    private double diveDirY = 1.0;
    private double diveTimer = 0.0;

    public ZigZagDiveStrategy() {
        this(50.0, 4.5, 340.0, 2.8, 1.8);
    }

    public ZigZagDiveStrategy(double zigZagAmplitude, double zigZagFrequency,
                              double detectionRange, double diveSpeedMultiplier,
                              double diveCooldownDuration) {
        this.zigZagAmplitude = zigZagAmplitude;
        this.zigZagFrequency = zigZagFrequency;
        this.detectionRange = detectionRange;
        this.diveSpeedMultiplier = diveSpeedMultiplier;
        this.diveCooldownDuration = diveCooldownDuration;
    }

    @Override
    public void execute(Enemy enemy, Player target, double deltaTime) {
        if (enemy == null || !enemy.isActive() || enemy.isDead() || deltaTime <= 0) {
            return;
        }

        if (Double.isNaN(baseAltitudeY)) {
            baseAltitudeY = enemy.getY();
        }

        timeElapsed += deltaTime;
        if (cooldownTimer > 0) {
            cooldownTimer = Math.max(0.0, cooldownTimer - deltaTime);
        }

        switch (state) {
            case PATROL_ZIGZAG -> executeZigZagPatrol(enemy, target, deltaTime);
            case LOCK_AND_DIVE -> executeDiveAttack(enemy, target, deltaTime);
            case ASCEND_RECOVERY -> executeAscendRecovery(enemy, deltaTime);
        }
    }

    private void executeZigZagPatrol(Enemy enemy, Player target, double deltaTime) {
        double speed = enemy.getSpeed();
        double vx = horizontalDirection * speed;
        double vy = Math.cos(timeElapsed * zigZagFrequency) * zigZagAmplitude * zigZagFrequency * 0.35;

        double maxRight = Math.max(EDGE_MARGIN + enemy.getWidth(), enemy.getRoomWidth() - EDGE_MARGIN);
        double nextX = enemy.getX() + vx * deltaTime;
        if (nextX < EDGE_MARGIN) {
            nextX = EDGE_MARGIN;
            horizontalDirection = 1.0;
        } else if (nextX + enemy.getWidth() > maxRight) {
            nextX = maxRight - enemy.getWidth();
            horizontalDirection = -1.0;
        }

        double nextY = baseAltitudeY + Math.sin(timeElapsed * zigZagFrequency) * zigZagAmplitude;
        enemy.setVx(vx);
        enemy.setVy(vy);
        enemy.setX(nextX);
        enemy.setY(nextY);

        if (target != null && !target.isDead() && cooldownTimer <= 0) {
            if (enemy.distanceTo(target) <= detectionRange) {
                lockTargetAndStartDive(enemy, target);
            }
        }
    }

    private void lockTargetAndStartDive(Enemy enemy, Player target) {
        this.state = State.LOCK_AND_DIVE;
        this.diveTargetX = target.getCenterX();
        this.diveTargetY = Math.max(target.getCenterY(), baseAltitudeY + 60.0);
        this.diveTimer = 0.0;

        double dx = diveTargetX - enemy.getCenterX();
        double dy = diveTargetY - enemy.getCenterY();
        double len = Math.hypot(dx, dy);

        if (len > 1e-4) {
            this.diveDirX = dx / len;
            this.diveDirY = dy / len;
        } else {
            this.diveDirX = 0.0;
            this.diveDirY = 1.0;
        }

        double diveSpeed = enemy.getSpeed() * diveSpeedMultiplier;
        enemy.setVx(diveDirX * diveSpeed);
        enemy.setVy(diveDirY * diveSpeed);
    }

    private void executeDiveAttack(Enemy enemy, Player target, double deltaTime) {
        diveTimer += deltaTime;
        double diveSpeed = enemy.getSpeed() * diveSpeedMultiplier;
        enemy.setVx(diveDirX * diveSpeed);
        enemy.setVy(diveDirY * diveSpeed);
        enemy.setX(enemy.getX() + enemy.getVx() * deltaTime);
        enemy.setY(enemy.getY() + enemy.getVy() * deltaTime);

        if (target != null && !target.isDead() && enemy.intersects(target)) {
            enemy.triggerAttackAnimation();
            target.takeDamage(enemy.getDamage());
            transitionToAscend(enemy);
            return;
        }

        double distToLockedPoint = Math.hypot(diveTargetX - enemy.getCenterX(), diveTargetY - enemy.getCenterY());
        if (distToLockedPoint <= 20.0 || diveTimer >= MAX_DIVE_DURATION || enemy.getY() >= diveTargetY) {
            transitionToAscend(enemy);
        }
    }

    private void transitionToAscend(Enemy enemy) {
        this.state = State.ASCEND_RECOVERY;
        double ascendSpeed = enemy.getSpeed() * 2.0;
        enemy.setVx(horizontalDirection * enemy.getSpeed() * 0.5);
        enemy.setVy(-ascendSpeed);
    }

    private void executeAscendRecovery(Enemy enemy, double deltaTime) {
        double currentSpeed = enemy.getSpeed();
        enemy.setVx(horizontalDirection * currentSpeed * 0.5);
        enemy.setVy(-currentSpeed * 2.0);
        enemy.setX(enemy.getX() + enemy.getVx() * deltaTime);
        enemy.setY(enemy.getY() + enemy.getVy() * deltaTime);

        if (enemy.getY() <= baseAltitudeY) {
            enemy.setY(baseAltitudeY);
            this.state = State.PATROL_ZIGZAG;
            this.cooldownTimer = diveCooldownDuration;
        }
    }

    public State getState() {
        return state;
    }

    public double getDetectionRange() {
        return detectionRange;
    }

    public double getBaseAltitudeY() {
        return baseAltitudeY;
    }

    public void setBaseAltitudeY(double baseAltitudeY) {
        this.baseAltitudeY = baseAltitudeY;
    }
}

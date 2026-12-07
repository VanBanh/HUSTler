package org.example.hustler.entity.enemy;

import org.example.hustler.core.GameSettings;
import org.example.hustler.entity.enemy.boss.GuardSquadProfile;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.function.BooleanSupplier;

/**
 * Bộ quản lý triệu hồi đội Lính Gác dùng chung cho {@link CourseBoss} và các Boss phụ,
 * hỗ trợ phân hóa loại Lính Gác theo từng màn thông qua {@link GuardSquadProfile}.
 */
public final class GuardSquadSummoner {

    private final PlatformEnemy owner;
    private final int maxActiveGuards;
    private final double baseCooldownSeconds;
    private final double stepIntervalSeconds;
    private final double[] postOffsets;
    private GuardSquadProfile squadProfile;

    private boolean initialWaveTriggered = false;
    private double cooldownTimer = 0.0;
    private double stepTimer = 0.0;
    private int pendingToSummon = 0;
    private int currentWaveIndex = 0;
    private int totalSummonedCount = 0;
    private final List<Enemy> activeGuards = new ArrayList<>();

    public GuardSquadSummoner(PlatformEnemy owner, int maxActiveGuards,
                              double baseCooldownSeconds, double stepIntervalSeconds,
                              double[] postOffsets) {
        this(owner, maxActiveGuards, baseCooldownSeconds, stepIntervalSeconds,
                postOffsets, GuardSquadProfile.algebraWalkingMelee());
    }

    public GuardSquadSummoner(PlatformEnemy owner, int maxActiveGuards,
                              double baseCooldownSeconds, double stepIntervalSeconds,
                              double[] postOffsets, GuardSquadProfile squadProfile) {
        this.owner = owner;
        this.maxActiveGuards = Math.max(1, maxActiveGuards);
        this.baseCooldownSeconds = Math.max(1.0, baseCooldownSeconds);
        this.stepIntervalSeconds = Math.max(0.1, stepIntervalSeconds);
        this.postOffsets = postOffsets.clone();
        this.squadProfile = squadProfile != null ? squadProfile : GuardSquadProfile.algebraWalkingMelee();
    }

    public void setSquadProfile(GuardSquadProfile squadProfile) {
        if (squadProfile != null) {
            this.squadProfile = squadProfile;
        }
    }

    public GuardSquadProfile getSquadProfile() {
        return squadProfile;
    }

    public void pruneDeadGuards() {
        activeGuards.removeIf(g -> g == null || g.isDead() || !g.isActive());
    }

    public void adoptSurvivingGuards(Collection<? extends Enemy> guardsToAdopt) {
        if (guardsToAdopt == null) {
            return;
        }
        for (Enemy guard : guardsToAdopt) {
            if (guard != null && guard.isActive() && !guard.isDead() && !activeGuards.contains(guard)) {
                activeGuards.add(guard);
            }
        }
    }

    public int getActiveGuardCount() {
        pruneDeadGuards();
        return activeGuards.size();
    }

    public List<Enemy> getActiveGuards() {
        pruneDeadGuards();
        return Collections.unmodifiableList(activeGuards);
    }

    public double getEffectiveCooldown() {
        return baseCooldownSeconds * GameSettings.getBossCooldownMultiplier();
    }

    public int getTotalSummonedCount() {
        return totalSummonedCount;
    }

    public int getPendingToSummon() {
        return pendingToSummon;
    }

    public void haltPendingWave() {
        this.pendingToSummon = 0;
        this.stepTimer = 0.0;
    }

    public Enemy summonOne(int indexInWave) {
        if (getActiveGuardCount() >= maxActiveGuards) {
            return null;
        }
        double offset = postOffsets[Math.floorMod(indexInWave, postOffsets.length)];
        double minX = 70.0;
        double maxX = Math.max(minX, owner.getRoomWidth() - 110.0);
        double spawnX = Math.clamp(owner.getCenterX() + offset - GuardMinionEnemy.DEFAULT_WIDTH * 0.5, minX, maxX);

        Enemy guard = squadProfile.createGuard(owner, indexInWave, spawnX, owner.lastGroundY, offset);
        if (guard == null) {
            return null;
        }
        guard.setRoomWidth(owner.getRoomWidth());
        guard.setTarget(owner.getTarget());
        if (guard instanceof PlatformEnemy platformGuard && owner.getKnownPlatforms() != null) {
            platformGuard.setKnownPlatforms(owner.getKnownPlatforms());
        }
        activeGuards.add(guard);
        owner.spawnMinion(guard);
        totalSummonedCount++;
        return guard;
    }

    private void startWave() {
        int availableSlots = maxActiveGuards - getActiveGuardCount();
        if (availableSlots <= 0) {
            haltPendingWave();
            return;
        }
        this.currentWaveIndex = 0;
        this.stepTimer = 0.0;
        this.pendingToSummon = availableSlots - 1;
        summonOne(currentWaveIndex++);
    }

    public void update(double deltaTime, BooleanSupplier haltedCondition, Runnable onInitialWaveHook) {
        if (haltedCondition != null && haltedCondition.getAsBoolean()) {
            haltPendingWave();
            return;
        }
        if (deltaTime <= 0 || owner.isStunned()) {
            return;
        }

        pruneDeadGuards();
        double remainingDt = deltaTime;
        double effectiveCooldown = Math.max(1.0, getEffectiveCooldown());

        if (!initialWaveTriggered) {
            if (onInitialWaveHook != null) {
                onInitialWaveHook.run();
            }
            initialWaveTriggered = true;
            cooldownTimer = 0.0;
            startWave();
        } else if (pendingToSummon <= 0) {
            if (getActiveGuardCount() >= maxActiveGuards) {
                cooldownTimer = Math.min(effectiveCooldown, cooldownTimer + remainingDt);
                return;
            }
            double needed = Math.max(0.0, effectiveCooldown - cooldownTimer);
            if (remainingDt >= needed - 1e-9) {
                remainingDt = Math.max(0.0, remainingDt - needed);
                cooldownTimer = 0.0;
                startWave();
            } else {
                cooldownTimer += remainingDt;
                return;
            }
        }

        cooldownTimer = Math.min(effectiveCooldown, cooldownTimer + remainingDt);

        if (pendingToSummon > 0 && remainingDt > 0) {
            stepTimer += remainingDt;
            while (pendingToSummon > 0 && stepTimer >= stepIntervalSeconds - 1e-9) {
                if ((haltedCondition != null && haltedCondition.getAsBoolean())
                        || getActiveGuardCount() >= maxActiveGuards) {
                    haltPendingWave();
                    return;
                }
                stepTimer = Math.max(0.0, stepTimer - stepIntervalSeconds);
                pendingToSummon--;
                summonOne(currentWaveIndex++);
            }
        }
    }
}

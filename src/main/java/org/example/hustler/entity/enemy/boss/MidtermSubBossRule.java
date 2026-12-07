package org.example.hustler.entity.enemy.boss;

import org.example.hustler.entity.Player;
import org.example.hustler.entity.enemy.CourseBoss;
import org.example.hustler.entity.enemy.Enemy;
import org.example.hustler.entity.enemy.MidtermSubBoss;

import java.util.Collections;
import java.util.List;

/**
 * Quy tắc Bất tử Màn 1 (Đại Số Tuyến Tính):
 * Boss chính miễn sát thương cho tới khi người chơi hạ gục Boss phụ <i>Kỳ Thi Giữa Kỳ</i> ({@link MidtermSubBoss}).
 */
public class MidtermSubBossRule implements InvulnerabilityRule {

    private boolean protectionEnabled = false;
    private boolean subBossSummoned = false;
    private MidtermSubBoss subBoss = null;

    @Override
    public void enableProtection(CourseBoss boss) {
        this.protectionEnabled = true;
        if (!subBossSummoned && boss != null) {
            summonSubBoss(boss);
        }
    }

    @Override
    public void setForcedShieldState(boolean active) {
        this.protectionEnabled = active;
    }

    public MidtermSubBoss summonSubBoss(CourseBoss boss) {
        if (subBoss != null && !subBoss.isDead() && subBoss.isActive()) {
            return subBoss;
        }
        double spawnX = Math.max(120.0, boss.getX() - 160.0);
        double spawnY = boss.getY() + (boss.getHeight() - MidtermSubBoss.DEFAULT_HEIGHT);
        double subMaxHp = Math.max(180.0, boss.getBaseMaxHealth() * 0.45);
        double subDamage = Math.max(11.0, boss.getBaseDamage() * 0.65);
        double subSpeed = Math.max(145.0, boss.getBaseSpeed() * 1.05);

        subBoss = createSubBossInstance(boss, spawnX, spawnY, subMaxHp, subDamage, subSpeed);
        subBoss.setRoomWidth(boss.getRoomWidth());
        subBoss.setTarget(boss.getTarget());
        if (boss.getKnownPlatforms() != null) {
            subBoss.setKnownPlatforms(boss.getKnownPlatforms());
        }
        boss.spawnMinion(subBoss);

        subBossSummoned = true;
        protectionEnabled = true;
        return subBoss;
    }

    protected MidtermSubBoss createSubBossInstance(CourseBoss boss, double spawnX, double spawnY,
                                                   double subMaxHp, double subDamage, double subSpeed) {
        return new MidtermSubBoss(boss.getName(), boss.getCourseCode(), spawnX, spawnY, subMaxHp, subDamage, subSpeed);
    }

    @Override
    public void update(CourseBoss boss, Player player, double deltaTime) {
        if (protectionEnabled && !subBossSummoned && boss != null) {
            summonSubBoss(boss);
        }
        if (protectionEnabled && subBossSummoned && isSubBossDefeated()) {
            protectionEnabled = false;
        }
    }

    public boolean isSubBossDefeated() {
        return subBossSummoned && (subBoss == null || subBoss.isDead() || !subBoss.isActive());
    }

    @Override
    public boolean isInvulnerable(CourseBoss boss) {
        if (!protectionEnabled) {
            return false;
        }
        if (!subBossSummoned) {
            return true;
        }
        if (isSubBossDefeated()) {
            protectionEnabled = false;
            return false;
        }
        return true;
    }

    @Override
    public Enemy getActiveSwapPartner() {
        if (subBoss != null && subBoss.isActive() && !subBoss.isDead()) {
            return subBoss;
        }
        return null;
    }

    @Override
    public MidtermSubBoss getPrimaryMidtermSubBoss() {
        return subBoss;
    }

    @Override
    public List<Enemy> getSurvivingSubBossGuardsToAdopt() {
        return subBoss != null ? subBoss.getActiveGuards() : Collections.emptyList();
    }

    @Override
    public int getSummonedSubEntityCount() {
        return subBossSummoned ? 1 : 0;
    }

    @Override
    public String getShieldStatusText(CourseBoss boss) {
        double pct = (subBoss != null) ? (subBoss.getHealthPercentage() * 100.0) : 100.0;
        return String.format("KHIÊN BẤT TỬ — Hạ Boss phụ 'Kỳ Thi Giữa Kỳ' [%.0f%% HP] để phá khiên!", pct);
    }

    @Override
    public double getShieldBarRatio(CourseBoss boss) {
        if (!isInvulnerable(boss)) {
            return 0.0;
        }
        return subBoss != null ? Math.clamp(subBoss.getHealthPercentage(), 0.0, 1.0) : 1.0;
    }
}

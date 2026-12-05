package org.example.hustler.entity.enemy.boss;

import org.example.hustler.entity.Player;
import org.example.hustler.entity.enemy.CourseBoss;
import org.example.hustler.entity.enemy.Enemy;
import org.example.hustler.entity.enemy.MidtermSubBoss;
import org.example.hustler.entity.enemy.RecursiveSubBoss;

import java.util.Collections;
import java.util.List;

/**
 * Quy tắc Bất tử Màn 3 (CTDL &amp; GT):
 * Triệu hồi Boss phụ <b>Phân Thân Đệ Quy ({@link RecursiveSubBoss})</b>. Khi Boss phụ bị hạ, nó tách thành 2 bản sao nhỏ hơn
 * (ít máu hơn nhưng chạy nhanh hơn). Boss chính chỉ mất bất tử khi toàn bộ các bản sao bị tiêu diệt sạch.
 */
public class RecursiveCloneSubBossRule implements InvulnerabilityRule {

    private final int splitDepth;
    private boolean protectionEnabled = false;
    private boolean rootSummoned = false;
    private RecursiveSubBoss rootSubBoss = null;

    public RecursiveCloneSubBossRule() {
        this(RecursiveSubBoss.DEFAULT_SPLIT_DEPTH);
    }

    public RecursiveCloneSubBossRule(int splitDepth) {
        this.splitDepth = Math.max(1, splitDepth);
    }

    @Override
    public void enableProtection(CourseBoss boss) {
        this.protectionEnabled = true;
        if (!rootSummoned && boss != null) {
            summonRootSubBoss(boss);
        }
    }

    @Override
    public void setForcedShieldState(boolean active) {
        this.protectionEnabled = active;
    }

    public RecursiveSubBoss summonRootSubBoss(CourseBoss boss) {
        if (rootSubBoss != null && !rootSubBoss.isEntireTreeDefeated()) {
            return rootSubBoss;
        }
        double spawnX = Math.max(120.0, boss.getX() - 165.0);
        double spawnY = boss.getY() + (boss.getHeight() - MidtermSubBoss.DEFAULT_HEIGHT);
        double subMaxHp = Math.max(200.0, boss.getBaseMaxHealth() * 0.42);
        double subDamage = Math.max(11.0, boss.getBaseDamage() * 0.62);
        double subSpeed = Math.max(145.0, boss.getBaseSpeed() * 1.02);

        rootSubBoss = new RecursiveSubBoss(
                boss.getName(), boss.getCourseCode(),
                spawnX, spawnY, subMaxHp, subDamage, subSpeed,
                0, splitDepth
        );
        rootSubBoss.setRoomWidth(boss.getRoomWidth());
        rootSubBoss.setTarget(boss.getTarget());
        if (boss.getKnownPlatforms() != null) {
            rootSubBoss.setKnownPlatforms(boss.getKnownPlatforms());
        }
        boss.spawnMinion(rootSubBoss);

        rootSummoned = true;
        protectionEnabled = true;
        return rootSubBoss;
    }

    @Override
    public void update(CourseBoss boss, Player player, double deltaTime) {
        if (protectionEnabled && !rootSummoned && boss != null) {
            summonRootSubBoss(boss);
        }
        if (protectionEnabled && rootSummoned && isAllClonesDefeated()) {
            protectionEnabled = false;
        }
    }

    public boolean isAllClonesDefeated() {
        return rootSummoned && (rootSubBoss == null || rootSubBoss.isEntireTreeDefeated());
    }

    @Override
    public boolean isInvulnerable(CourseBoss boss) {
        if (!protectionEnabled) {
            return false;
        }
        if (!rootSummoned) {
            return true;
        }
        if (isAllClonesDefeated()) {
            protectionEnabled = false;
            return false;
        }
        return true;
    }

    @Override
    public Enemy getActiveSwapPartner() {
        return rootSubBoss != null ? rootSubBoss.findFirstAliveNode() : null;
    }

    @Override
    public MidtermSubBoss getPrimaryMidtermSubBoss() {
        RecursiveSubBoss alive = rootSubBoss != null ? rootSubBoss.findFirstAliveNode() : null;
        return alive != null ? alive : rootSubBoss;
    }

    @Override
    public List<Enemy> getSurvivingSubBossGuardsToAdopt() {
        return rootSubBoss != null ? rootSubBoss.getActiveGuards() : Collections.emptyList();
    }

    @Override
    public int getSummonedSubEntityCount() {
        return rootSummoned ? 1 : 0;
    }

    @Override
    public String getShieldStatusText(CourseBoss boss) {
        int aliveNodes = (rootSubBoss != null) ? rootSubBoss.countAliveNodes() : 1;
        return String.format("KHIÊN ĐỆ QUY — Diệt hết Boss phụ & toàn bộ Bản Sao Đệ Quy (Còn %d mục tiêu)!", aliveNodes);
    }

    @Override
    public double getShieldBarRatio(CourseBoss boss) {
        if (!isInvulnerable(boss) || rootSubBoss == null) {
            return 0.0;
        }
        if (!rootSubBoss.isDead()) {
            return 0.5 + 0.5 * rootSubBoss.getHealthPercentage();
        }
        int totalClones = 1 << splitDepth;
        int aliveClones = rootSubBoss.countAliveNodes();
        return Math.clamp((double) aliveClones / (totalClones * 2.0), 0.05, 0.5);
    }
}

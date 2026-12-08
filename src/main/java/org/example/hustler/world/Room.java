package org.example.hustler.world;

import javafx.geometry.Rectangle2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import org.example.hustler.combat.CombatHazard;
import org.example.hustler.combat.InfiniteLoopZone;
import org.example.hustler.combat.Projectile;
import org.example.hustler.core.Renderable;
import org.example.hustler.core.Updatable;
import org.example.hustler.data.EnemySpawnData;
import org.example.hustler.data.NpcData;
import org.example.hustler.data.PlatformData;
import org.example.hustler.data.RoomData;
import org.example.hustler.entity.Entity;
import org.example.hustler.entity.Interactable;
import org.example.hustler.entity.npc.NPC;
import org.example.hustler.entity.Player;
import org.example.hustler.entity.enemy.CourseBoss;
import org.example.hustler.entity.enemy.Enemy;
import org.example.hustler.entity.enemy.EnemyFactory;
import org.example.hustler.entity.enemy.FGradeEnemy;
import org.example.hustler.entity.enemy.PlatformEnemy;
import org.example.hustler.item.ItemDropManager;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.EnumMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Một căn phòng / bản đồ cố định (Node trong Đồ thị Thế giới HUST).
 */
public class Room implements Updatable, Renderable {

    public static final double ROOM_WIDTH = 1280.0;
    public static final double ROOM_HEIGHT = 720.0;
    public static final double DEFAULT_ROOM_WIDTH = 1280.0;
    public static final double DEFAULT_ROOM_HEIGHT = 720.0;
    public static final double DEFAULT_GROUND_Y = 620.0;
    public static final double DEFAULT_MELEE_STUN_DURATION = 0.42;
    public static final double DEFAULT_BOSS_STUN_RESISTANCE_COOLDOWN = 1.25;

    private static final Color GROUND_FILL = Color.web("#1F2430");
    private static final Color GROUND_STROKE = Color.web("#5C677D");
    private static final Color PORTAL_UNLOCKED_FILL = Color.rgb(80, 227, 194, 0.25);
    private static final Color PORTAL_LOCKED_FILL = Color.rgb(255, 82, 82, 0.22);
    private static final Color PORTAL_UNLOCKED_STROKE = Color.web("#50E3C2");
    private static final Color PORTAL_LOCKED_STROKE = Color.web("#FF5252");
    private static final Color PORTAL_UNLOCKED_TEXT = Color.web("#A7FFEB");
    private static final Color PORTAL_LOCKED_TEXT = Color.web("#FF8A80");
    private static final Font PORTAL_FONT = Font.font("SansSerif", FontWeight.BOLD, 13);

    private final String id;
    private final String name;
    private final String description;
    private final int academicYear;
    private final double width;
    private final double height;
    private final double groundY;

    private Player player;
    private final List<Enemy> enemies = new ArrayList<>();
    private final List<NPC> npcs = new ArrayList<>();
    private final List<Platform> platforms = new ArrayList<>();
    private final List<Projectile> projectiles = new ArrayList<>();
    private final List<InfiniteLoopZone> loopZones = new ArrayList<>();
    private final List<CombatHazard> hazards = new ArrayList<>();
    private final Map<EdgeDirection, String> neighbors = new EnumMap<>(EdgeDirection.class);

    // Thành phần hỗ trợ đồ thị phòng & vật phẩm rơi (TV2)
    private final List<Entity> entities = new ArrayList<>();
    private final ItemDropManager dropManager = new ItemDropManager();
    private final Map<Direction, Portal> portals = new EnumMap<>(Direction.class);
    private Color backgroundColor = Color.web("#101018");
    private Color floorColor = Color.web("#222230");
    private Color floorBorderColor = Color.web("#4E95FF");

    public Room(String id, String name) {
        this(id, name, 1, DEFAULT_ROOM_WIDTH, DEFAULT_ROOM_HEIGHT);
    }

    public Room(String id, String name, double width, double height) {
        this(id, name, 1, width, height);
    }

    public Room(String id, String name, String description, double floorY) {
        this.id = id;
        this.name = name;
        this.description = description != null ? description : "";
        this.academicYear = 1;
        this.width = ROOM_WIDTH;
        this.height = ROOM_HEIGHT;
        this.groundY = floorY > 0 ? floorY : 560.0;
    }

    public Room(String id, String name, int academicYear, double width, double height) {
        this.id = id;
        this.name = name;
        this.description = "";
        this.academicYear = Math.max(1, academicYear);
        this.width = width > 0 ? width : DEFAULT_ROOM_WIDTH;
        this.height = height > 0 ? height : DEFAULT_ROOM_HEIGHT;
        this.groundY = (this.height >= 900.0) ? (this.height - 160.0) : (this.height - 100.0);
    }

    /**
     * Khởi tạo một {@link Room} hoàn chỉnh từ cấu hình {@link RoomData}.
     */
    public static Room fromRoomData(RoomData data) {
        if (data == null) {
            throw new IllegalArgumentException("RoomData không được null.");
        }
        Room room = new Room(
                data.getId() != null ? data.getId() : "unknown_room",
                data.getName() != null ? data.getName() : "Giảng Đường HUST",
                data.getAcademicYear() > 0 ? data.getAcademicYear() : 1,
                data.getWidth() > 0 ? data.getWidth() : DEFAULT_ROOM_WIDTH,
                data.getHeight() > 0 ? data.getHeight() : DEFAULT_ROOM_HEIGHT
        );

        if (data.getPlatforms() != null && !data.getPlatforms().isEmpty()) {
            for (PlatformData pd : data.getPlatforms()) {
                if (pd != null && pd.getWidth() > 0 && pd.getHeight() > 0) {
                    room.addPlatform(new Platform(pd.getX(), pd.getY(), pd.getWidth(), pd.getHeight(), pd.getLabel()));
                }
            }
        } else {
            room.initDefaultPlatforms();
        }

        if (data.getEnemies() != null) {
            for (EnemySpawnData spawn : data.getEnemies()) {
                if (spawn != null && spawn.getType() != null && !spawn.getType().isBlank()) {
                    Enemy enemy = EnemyFactory.createEnemy(spawn.getType(), spawn.getX(), spawn.getY());
                    enemy.setRoomWidth(room.getWidth());
                    if (enemy instanceof PlatformEnemy platformEnemy) {
                        platformEnemy.setKnownPlatforms(room.getPlatforms());
                    }
                    if (enemy instanceof CourseBoss courseBoss) {
                        courseBoss.enableSpawnProtectionShield();
                    }
                    room.addEnemy(enemy);
                }
            }
        }

        if (data.getNpcs() != null) {
            for (NpcData npcData : data.getNpcs()) {
                if (npcData != null && npcData.getName() != null) {
                    room.addNpc(createNpcFromData(npcData, room.getGroundY()));
                }
            }
        }

        if (data.getNeighbors() != null) {
            for (Map.Entry<String, String> entry : data.getNeighbors().entrySet()) {
                if (entry.getKey() != null && entry.getValue() != null && !entry.getValue().isBlank()) {
                    try {
                        EdgeDirection dir = EdgeDirection.valueOf(entry.getKey().trim().toUpperCase(Locale.ROOT));
                        room.setNeighbor(dir, entry.getValue().trim());
                    } catch (IllegalArgumentException ignored) {
                    }
                }
            }
        }

        return room;
    }

    private static NPC createNpcFromData(NpcData npcData, double groundY) {
        NPC npc = new NPC(
                npcData.getId() != null ? npcData.getId() : "npc",
                npcData.getName(),
                npcData.getTitle() != null ? npcData.getTitle() : "Giảng viên",
                npcData.getX(),
                npcData.getY(),
                npcData.getQuestTitle() != null ? npcData.getQuestTitle() : "Qua môn",
                npcData.getDialogueIdle() != null ? npcData.getDialogueIdle() : "Hãy hoàn thành bài thi!",
                npcData.getDialogueInProgress() != null ? npcData.getDialogueInProgress() : "Cố lên em!",
                npcData.getDialogueCompleted() != null ? npcData.getDialogueCompleted() : "Chúc mừng em đã qua môn!"
        );
        npc.setY(groundY - npc.getHeight());
        return npc;
    }

    public void refreshDifficultyForAllEnemies() {
        for (Enemy enemy : enemies) {
            enemy.applyDifficultySettings();
        }
    }

    public void initDefaultPlatforms() {
        platforms.clear();
        platforms.add(new Platform(280, 740, 280, 22, "Bục Tầng 1 Trái"));
        platforms.add(new Platform(780, 610, 340, 22, "Bục Giữa Giảng Đường"));
        platforms.add(new Platform(1320, 740, 280, 22, "Bục Tầng 1 Phải"));
        platforms.add(new Platform(480, 460, 240, 20, "Tầng Cao Trái"));
        platforms.add(new Platform(1180, 460, 240, 20, "Tầng Cao Phải"));
    }

    public void addPlatform(Platform platform) {
        if (platform != null) {
            platforms.add(platform);
        }
    }

    public List<Platform> getPlatforms() {
        return Collections.unmodifiableList(platforms);
    }

    public void setNeighbor(EdgeDirection direction, String targetRoomId) {
        if (direction != null && targetRoomId != null && !targetRoomId.isBlank()) {
            neighbors.put(direction, targetRoomId);
        }
    }

    public String getNeighbor(EdgeDirection direction) {
        return neighbors.get(direction);
    }

    public Map<EdgeDirection, String> getNeighbors() {
        return Collections.unmodifiableMap(neighbors);
    }

    public Rectangle2D getPortalBounds(EdgeDirection direction) {
        double gateThickness = 48.0;
        return switch (direction) {
            case LEFT -> new Rectangle2D(0, 320, gateThickness, groundY - 320);
            case RIGHT -> new Rectangle2D(width - gateThickness, 320, gateThickness, groundY - 320);
            case UP -> new Rectangle2D((width - 280.0) / 2.0, 0, 280.0, gateThickness);
            case DOWN -> new Rectangle2D((width - 280.0) / 2.0, height - gateThickness, 280.0, gateThickness);
        };
    }

    public EdgeDirection checkTriggeredEdge(Player player) {
        if (player == null || player.isDead()) {
            return null;
        }
        Rectangle2D playerBounds = player.getBounds();
        for (Map.Entry<EdgeDirection, String> entry : neighbors.entrySet()) {
            EdgeDirection dir = entry.getKey();
            boolean canPass = isCleared() || dir == EdgeDirection.LEFT || dir == EdgeDirection.DOWN;
            if (canPass && playerBounds.intersects(getPortalBounds(dir))) {
                return dir;
            }
        }
        return null;
    }

    public void addEnemy(Enemy enemy) {
        if (enemy == null || enemies.contains(enemy)) {
            return;
        }
        if (player != null) {
            enemy.setTarget(player);
        }
        enemy.setRoomWidth(this.width);
        if (!(enemy instanceof FGradeEnemy) && enemy.getY() + enemy.getHeight() > groundY) {
            enemy.setY(groundY - enemy.getHeight());
        }
        if (enemy instanceof PlatformEnemy platformEnemy) {
            platformEnemy.setKnownPlatforms(this.platforms);
            platformEnemy.setGroundY(this.groundY);
        }
        enemies.add(enemy);
        List<Enemy> initialMinions = enemy.consumeSpawnedMinions();
        for (Enemy minion : initialMinions) {
            addEnemy(minion);
        }
        hazards.addAll(enemy.consumeSpawnedHazards());
    }

    public void addNpc(NPC npc) {
        if (npc != null) {
            npcs.add(npc);
        }
    }

    public void addProjectile(Projectile projectile) {
        if (projectile != null) {
            projectiles.add(projectile);
        }
    }

    public void addLoopZone(InfiniteLoopZone zone) {
        if (zone != null) {
            loopZones.add(zone);
        }
    }

    public void addHazard(CombatHazard hazard) {
        if (hazard != null) {
            hazards.add(hazard);
        }
    }

    private void collectEnemySpawns(Enemy enemy, List<Enemy> minionOut, List<Projectile> projectileOut) {
        minionOut.addAll(enemy.consumeSpawnedMinions());
        projectileOut.addAll(enemy.consumeSpawnedProjectiles());
        loopZones.addAll(enemy.consumeSpawnedLoopZones());
        hazards.addAll(enemy.consumeSpawnedHazards());
    }

    @Override
    public void update(double deltaTime) {
        if (player != null && player.isActive() && !player.isDead()) {
            player.update(deltaTime, platforms, groundY);
            player.clampToRoom(width, height, 6.0);
        }

        for (NPC npc : npcs) {
            npc.update(deltaTime);
        }

        Iterator<InfiniteLoopZone> zoneIterator = loopZones.iterator();
        while (zoneIterator.hasNext()) {
            InfiniteLoopZone zone = zoneIterator.next();
            zone.update(deltaTime);
            if (!zone.isActive()) {
                zoneIterator.remove();
                continue;
            }
            if (player != null) {
                zone.applyEffectIfInside(player, deltaTime);
                player.clampToRoom(width, height, 6.0);
            }
        }

        Iterator<CombatHazard> hazardIterator = hazards.iterator();
        while (hazardIterator.hasNext()) {
            CombatHazard hazard = hazardIterator.next();
            hazard.update(deltaTime, platforms, groundY, width, player);
            if (!hazard.isActive()) {
                hazardIterator.remove();
            } else if (player != null) {
                player.clampToRoom(width, height, 6.0);
            }
        }

        List<Enemy> newlySpawnedMinions = new ArrayList<>();
        Iterator<Enemy> enemyIterator = enemies.iterator();
        while (enemyIterator.hasNext()) {
            Enemy enemy = enemyIterator.next();
            if (!enemy.isActive() || enemy.isDead()) {
                collectEnemySpawns(enemy, newlySpawnedMinions, projectiles);
                enemyIterator.remove();
                continue;
            }
            enemy.update(deltaTime, player);
            if (enemy instanceof PlatformEnemy platformEnemy) {
                platformEnemy.updateVerticalPhysics(deltaTime, platforms, groundY);
            } else if (!(enemy instanceof FGradeEnemy) && enemy.getY() + enemy.getHeight() > groundY) {
                enemy.setY(groundY - enemy.getHeight());
            }
            collectEnemySpawns(enemy, newlySpawnedMinions, projectiles);
        }

        for (Enemy minion : newlySpawnedMinions) {
            addEnemy(minion);
        }
        newlySpawnedMinions.clear();

        List<Projectile> branchedProjectiles = new ArrayList<>();
        Iterator<Projectile> projIterator = projectiles.iterator();
        while (projIterator.hasNext()) {
            Projectile p = projIterator.next();
            p.update(deltaTime);
            branchedProjectiles.addAll(p.consumeChildProjectiles());

            if (!p.isActive()) {
                projIterator.remove();
                continue;
            }

            if (p.isFromEnemy()) {
                if (player != null && !player.isDead() && p.intersects(player)) {
                    boolean wasBlocking = player.isBlocking();
                    double shieldBefore = player.getShieldHp();
                    double taken = player.takeDamage(p.getDamage());
                    boolean absorbedCleanly = wasBlocking && player.isBlocking() && (shieldBefore - player.getShieldHp() > 0.0);
                    boolean hitBrokeShield = wasBlocking && player.isShieldJustBroke();
                    if (!absorbedCleanly && (taken > 0.0 || hitBrokeShield)) {
                        if (p.getStunDuration() > 0) {
                            player.applyStun(p.getStunDuration());
                        }
                        if (p.getSlowDuration() > 0) {
                            player.applySlow(p.getSlowDuration(), p.getSlowFactor());
                        }
                    }
                    p.setActive(false);
                    projIterator.remove();
                }
            } else {
                List<Enemy> hitSpawnedMinions = null;
                for (Enemy enemy : enemies) {
                    if (enemy.isActive() && !enemy.isDead() && p.intersects(enemy)) {
                        enemy.takeDamage(p.getDamage());
                        if (!enemy.isDead()) {
                            if (p.getSlowDuration() > 0) {
                                enemy.applySlow(p.getSlowDuration(), p.getSlowFactor());
                            }
                            if (p.getStunDuration() > 0) {
                                enemy.tryApplyHitStun(p.getStunDuration(), DEFAULT_BOSS_STUN_RESISTANCE_COOLDOWN);
                            }
                        }
                        hitSpawnedMinions = new ArrayList<>();
                        collectEnemySpawns(enemy, hitSpawnedMinions, branchedProjectiles);
                        p.setActive(false);
                        projIterator.remove();
                        break;
                    }
                }
                if (hitSpawnedMinions != null) {
                    for (Enemy minion : hitSpawnedMinions) {
                        addEnemy(minion);
                    }
                }
            }
        }

        projectiles.addAll(branchedProjectiles);
    }

    public void applyPlayerMeleeHitbox(Rectangle2D hitbox, double meleeDamage) {
        applyPlayerMeleeHitbox(hitbox, meleeDamage, DEFAULT_MELEE_STUN_DURATION);
    }

    public void applyPlayerMeleeHitbox(Rectangle2D hitbox, double meleeDamage, double stunDuration) {
        if (hitbox == null || meleeDamage <= 0) {
            return;
        }
        List<Enemy> newlySpawnedMinions = new ArrayList<>();
        for (Enemy enemy : enemies) {
            if (enemy.isActive() && !enemy.isDead() && enemy.getBounds().intersects(hitbox)) {
                enemy.takeDamage(meleeDamage);
                if (!enemy.isDead() && stunDuration > 0) {
                    enemy.tryApplyHitStun(stunDuration, DEFAULT_BOSS_STUN_RESISTANCE_COOLDOWN);
                }
                collectEnemySpawns(enemy, newlySpawnedMinions, projectiles);
            }
        }
        for (Enemy minion : newlySpawnedMinions) {
            addEnemy(minion);
        }
    }

    @Override
    public void render(GraphicsContext gc) {
        if (gc == null) {
            return;
        }

        gc.setFill(GROUND_FILL);
        gc.fillRect(16, groundY, width - 32, height - groundY - 16);
        gc.setStroke(GROUND_STROKE);
        gc.setLineWidth(3.0);
        gc.strokeLine(16, groundY, width - 16, groundY);

        for (Platform platform : platforms) {
            platform.render(gc);
        }

        renderEdgePortals(gc);

        for (InfiniteLoopZone zone : loopZones) {
            zone.render(gc);
        }
        for (CombatHazard hazard : hazards) {
            hazard.render(gc);
        }
        for (NPC npc : npcs) {
            npc.render(gc);
        }
        if (player != null) {
            player.render(gc);
        }
        for (Enemy enemy : enemies) {
            enemy.render(gc);
        }
        for (Projectile projectile : projectiles) {
            projectile.render(gc);
        }
    }

    private void renderEdgePortals(GraphicsContext gc) {
        for (Map.Entry<EdgeDirection, String> entry : neighbors.entrySet()) {
            EdgeDirection dir = entry.getKey();
            Rectangle2D rect = getPortalBounds(dir);
            boolean unlocked = isCleared() || dir == EdgeDirection.LEFT || dir == EdgeDirection.DOWN;

            gc.setFill(unlocked ? PORTAL_UNLOCKED_FILL : PORTAL_LOCKED_FILL);
            gc.fillRect(rect.getMinX(), rect.getMinY(), rect.getWidth(), rect.getHeight());

            gc.setStroke(unlocked ? PORTAL_UNLOCKED_STROKE : PORTAL_LOCKED_STROKE);
            gc.setLineWidth(3.0);
            gc.strokeRect(rect.getMinX(), rect.getMinY(), rect.getWidth(), rect.getHeight());

            gc.setFill(unlocked ? PORTAL_UNLOCKED_TEXT : PORTAL_LOCKED_TEXT);
            gc.setFont(PORTAL_FONT);
            String gateText = (unlocked ? "CỔNG MỞ -> " : "KHÓA -> ") + entry.getValue();
            double tx = switch (dir) {
                case LEFT -> 56;
                case RIGHT -> width - 230;
                case UP, DOWN -> rect.getMinX() + 20;
            };
            double ty = switch (dir) {
                case LEFT, RIGHT -> groundY - 40;
                case UP -> 52;
                case DOWN -> height - 44;
            };
            gc.fillText(gateText, tx, ty);
        }
    }

    public void clearTransientCombatEntities() {
        projectiles.clear();
        loopZones.clear();
        hazards.clear();
    }

    public boolean isCleared() {
        return enemies.stream().allMatch(Enemy::isDead);
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getAcademicYear() {
        return academicYear;
    }

    public double getWidth() {
        return width;
    }

    public double getHeight() {
        return height;
    }

    public double getGroundY() {
        return groundY;
    }

    public Player getPlayer() {
        return player;
    }

    public void setPlayer(Player player) {
        this.player = player;
        for (Enemy enemy : enemies) {
            enemy.setTarget(player);
        }
    }

    public List<Enemy> getEnemies() {
        return Collections.unmodifiableList(enemies);
    }

    public List<NPC> getNpcs() {
        return Collections.unmodifiableList(npcs);
    }

    public List<Projectile> getProjectiles() {
        return Collections.unmodifiableList(projectiles);
    }

    public List<InfiniteLoopZone> getLoopZones() {
        return Collections.unmodifiableList(loopZones);
    }

    public List<CombatHazard> getHazards() {
        return Collections.unmodifiableList(hazards);
    }

    // --- API mở rộng của TV2 (Entities, Portal Direction, ItemDropManager) ---

    public void addEntity(Entity entity) {
        if (entity != null && !entities.contains(entity)) {
            entities.add(entity);
        }
    }

    public void removeEntity(Entity entity) {
        entities.remove(entity);
    }

    public List<Entity> getEntities() {
        return entities;
    }

    public void addPortal(Portal portal) {
        if (portal != null) {
            portals.put(portal.getDirection(), portal);
        }
    }

    public Portal getPortal(Direction direction) {
        return portals.get(direction);
    }

    public Collection<Portal> getPortals() {
        return portals.values();
    }

    public void update(double deltaTime, Player targetPlayer) {
        for (Portal portal : portals.values()) {
            portal.update(deltaTime);
        }
        for (Entity entity : entities) {
            entity.update(deltaTime);
        }
        for (Entity entity : entities) {
            if (entity instanceof NPC npc && npc.isTalking() && !npc.isPlayerInRange(targetPlayer)) {
                npc.stopTalking();
            }
        }
    }

    public void render(GraphicsContext gc, Player targetPlayer) {
        if (gc == null) {
            return;
        }
        gc.setFill(backgroundColor);
        gc.fillRect(0, 0, ROOM_WIDTH, ROOM_HEIGHT);
        gc.setStroke(Color.web("#2E2E42"));
        gc.setLineWidth(3);
        gc.strokeRect(10, 10, ROOM_WIDTH - 20, ROOM_HEIGHT - 20);

        gc.setFill(floorColor);
        gc.fillRect(0, groundY, ROOM_WIDTH, ROOM_HEIGHT - groundY);
        gc.setStroke(floorBorderColor);
        gc.setLineWidth(2.5);
        gc.strokeLine(0, groundY, ROOM_WIDTH, groundY);

        gc.setStroke(Color.web("#303046"));
        gc.setLineWidth(1.0);
        for (double gx = 0; gx < ROOM_WIDTH; gx += 64) {
            gc.strokeLine(gx, groundY, gx, ROOM_HEIGHT);
        }

        gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, 18));
        gc.setFill(Color.color(1.0, 1.0, 1.0, 0.22));
        gc.fillText(name.toUpperCase(), 30, 48);

        for (Portal portal : portals.values()) {
            portal.render(gc);
        }
        dropManager.render(gc, targetPlayer);
        for (Entity entity : entities) {
            entity.render(gc);
            if (entity instanceof Interactable interactable) {
                interactable.renderPrompt(gc, targetPlayer);
            }
        }
    }

    public String getDescription() { return description; }
    public double getFloorY() { return groundY; }
    public ItemDropManager getDropManager() { return dropManager; }
    public void setBackgroundColor(Color backgroundColor) { this.backgroundColor = backgroundColor; }
    public void setFloorColor(Color floorColor) { this.floorColor = floorColor; }
    public void setFloorBorderColor(Color floorBorderColor) { this.floorBorderColor = floorBorderColor; }
}

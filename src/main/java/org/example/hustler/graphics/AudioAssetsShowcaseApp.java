package org.example.hustler.graphics;

import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;
import javafx.stage.Stage;
import org.example.hustler.audio.SoundManager;
import org.example.hustler.graphics.EnemySpriteSet.EnemyKind;
import org.example.hustler.graphics.PlayerSpriteSet.Action;
import org.example.hustler.graphics.VfxSpriteSet.Effect;

import java.util.HashSet;
import java.util.Set;

/**
 * Cửa sổ trình diễn độc lập cho Thành viên 4 (Audio System & Sprite/VFX Pipeline).
 * <p>
 * Hỗ trợ điều khiển trực tiếp:
 * <ul>
 *     <li>Giữ {@code A} / {@code D}: Chạy sang trái / phải trên sàn.</li>
 *     <li>Nhấn {@code SPACE}: Nhảy lên (tự chuyển {@code JUMP} -> {@code FALL} -> {@code IDLE}).</li>
 *     <li>{@code J}: Đánh thường 3 đòn trên đất (hoặc Đá xoáy 360&deg; nếu bấm khi đang trên không).</li>
 *     <li>{@code K}: Ném xa số &pi; phát sáng xoay tròn.</li>
 *     <li>{@code S}: Bật/tắt Khiên năng lượng 360&deg;.</li>
 *     <li>{@code U}: Force-field diện rộng làm chậm.</li>
 *     <li>{@code I}: Chưởng lực 2.5&times; nhân vật + Hiệu ứng làm choáng Dummy.</li>
 *     <li>{@code L}: Dash lướt nhanh theo hướng đang nhìn.</li>
 * </ul>
 */
public class AudioAssetsShowcaseApp extends Application {

    private static final double W = 1280;
    private static final double H = 720;
    private static final double GROUND_Y = 520;
    private static final double CHAR_W = 200;
    private static final double CHAR_H = 200;
    private static final double RUN_SPEED = 360.0;
    private static final double DASH_SPEED = 780.0;
    private static final double JUMP_VELOCITY = -680.0;
    private static final double GRAVITY = 1750.0;

    private final PlayerSpriteSet playerSprites = new PlayerSpriteSet();
    private final SoundManager sound = SoundManager.getInstance();
    private final AssetManager assets = AssetManager.getInstance();
    private final Set<KeyCode> pressedKeys = new HashSet<>();

    private final SpriteAnimation shieldAnim = VfxSpriteSet.createAnimation(Effect.ENERGY_SHIELD);
    private final SpriteAnimation forceFieldAnim = VfxSpriteSet.createAnimation(Effect.FORCE_FIELD);
    private final SpriteAnimation beamAnim = VfxSpriteSet.createAnimation(Effect.ENERGY_BEAM);
    private final SpriteAnimation stunAnim = VfxSpriteSet.createAnimation(Effect.STUN_HALO);
    private final SpriteAnimation piAnim = VfxSpriteSet.createAnimation(Effect.PI_PROJECTILE);
    private final SpriteAnimation enemyBulletAnim = VfxSpriteSet.createAnimation(Effect.ENEMY_BULLET);
    private final SpriteAnimation loopZoneAnim = VfxSpriteSet.createAnimation(Effect.LOOP_ZONE);
    private final SpriteAnimation bossSmashAnim = VfxSpriteSet.createAnimation(Effect.BOSS_SMASH);
    private final SpriteAnimation splitPoofAnim = VfxSpriteSet.createAnimation(Effect.SPLIT_POOF);
    private final SpriteAnimation bossEnrageAnim = VfxSpriteSet.createAnimation(Effect.BOSS_ENRAGE);
    private final SpriteAnimation laserSweepAnim = VfxSpriteSet.createAnimation(Effect.LASER_SWEEP);
    private final SpriteAnimation integralRainAnim = VfxSpriteSet.createAnimation(Effect.INTEGRAL_RAIN);
    private final SpriteAnimation rewindGlitchAnim = VfxSpriteSet.createAnimation(Effect.REWIND_GLITCH);
    private final SpriteAnimation shockwaveAnim = VfxSpriteSet.createAnimation(Effect.SHOCKWAVE);

    private double charX = 520;
    private double charY = GROUND_Y - CHAR_H;
    private double velocityY = 0;
    private boolean onGround = true;

    private boolean flipX = false;
    private boolean forceFallbackDemo = false;
    private int comboStep = 0;

    private boolean shieldActive = false;
    private boolean forceFieldActive = false;
    private boolean beamActive = false;
    private double stunTimer = 0.0;
    private String activeActionSfx = null;

    private boolean piActive = false;
    private double piX = 0;
    private double piY = 0;
    private double piVx = 0;

    // Preview Quái & Boss (TV3) bên phải: TAB đổi loại, T tung đòn tấn công, 6..0 thử 5 VFX
    private EnemyKind[] enemyKinds = EnemyKind.values();
    private int enemyKindIndex = 0;
    private SpriteAnimation enemyMoveAnim = EnemySpriteSet.createMoveAnimation(enemyKinds[0]);
    private SpriteAnimation enemyAttackAnim = EnemySpriteSet.createAttackAnimation(enemyKinds[0]);
    private boolean enemyAttacking = false;

    private boolean bossEnragePreview = false;
    private boolean loopZonePreview = false;
    private boolean bossSmashPreview = false;
    private boolean splitPoofPreview = false;
    private boolean enemyBulletPreview = false;
    private double enemyBulletX = 1040;
    private double laserPreviewTimer = 0.0;
    private double integralRainTimer = 0.0;
    private double integralRainY = 120.0;
    private boolean rewindPreview = false;
    private boolean shockwavePreview = false;

    private String lastEventText = "Giữ A/D để chạy, bấm SPACE để nhảy, bấm J/K/S/U/I/L để thử bộ chiêu + SFX!";

    @Override
    public void start(Stage stage) {
        stage.setTitle("HUSTler — Demo TV4: Audio System, Character Sprites & Skill VFX");

        Canvas canvas = new Canvas(W, H);
        GraphicsContext gc = canvas.getGraphicsContext2D();
        Scene scene = new Scene(new StackPane(canvas), W, H);

        sound.preloadSfx(
                "sfx_punch_normal", "sfx_punch_hard", "sfx_kick",
                "sfx_whoosh", "sfx_energy_shield", "sfx_force_field",
                "sfx_energyblast", "sfx_collectable", "sfx_pick_up",
                "sfx_explosion", "sfx_laserbeam", "sfx_rewind", "sfx_shieldbreak"
        );
        sound.playBgm("bgm_boss");

        scene.setOnKeyPressed(e -> {
            KeyCode code = e.getCode();
            boolean firstPress = pressedKeys.add(code);
            if (firstPress) {
                handleKeyJustPressed(code, stage);
            }
        });
        scene.setOnKeyReleased(e -> {
            KeyCode code = e.getCode();
            pressedKeys.remove(code);
            if (code == KeyCode.S && shieldActive) {
                disableShield();
                if (!isCombatActionLocked()) {
                    playerSprites.setAction(onGround ? Action.IDLE : Action.FALL);
                }
                lastEventText = "[Thả S] Hạ Khiên năng lượng (đã ngắt sfx_energy_shield)";
            }
        });

        stage.setScene(scene);
        stage.setResizable(false);
        stage.setOnCloseRequest(e -> sound.dispose());
        stage.show();

        new AnimationTimer() {
            private long last = System.nanoTime();

            @Override
            public void handle(long now) {
                double dt = Math.min((now - last) / 1_000_000_000.0, 0.05);
                last = now;
                update(dt);
                render(gc);
            }
        }.start();
    }

    private boolean isCombatActionLocked() {
        Action act = playerSprites.getCurrentAction();
        boolean isSkill = act == Action.PUNCH_1 || act == Action.PUNCH_2 || act == Action.KICK
                || act == Action.THROW || act == Action.AERIAL_SPIN || act == Action.CAST_BEAM
                || act == Action.DASH;
        return isSkill && !playerSprites.getCurrentAnimation().isFinished();
    }

    private void update(double dt) {
        sound.update(dt);
        playerSprites.update(dt);

        // Hết hoạt ảnh chiêu thức (one-shot) -> ngắt ngay âm thanh
        if (playerSprites.getCurrentAnimation().isFinished()) {
            stopCurrentActionSfx();
            if (!shieldActive && isOneShotCombatAction(playerSprites.getCurrentAction())) {
                playerSprites.setAction(onGround ? Action.IDLE : Action.FALL);
            }
        }

        // Di chuyển ngang: Dash lướt nhanh, hoặc nhấn giữ A / D để chạy trái / phải
        boolean movingLeft = pressedKeys.contains(KeyCode.A) || pressedKeys.contains(KeyCode.LEFT);
        boolean movingRight = pressedKeys.contains(KeyCode.D) || pressedKeys.contains(KeyCode.RIGHT);

        if (playerSprites.getCurrentAction() == Action.DASH && !playerSprites.getCurrentAnimation().isFinished()) {
            double dir = flipX ? -1.0 : 1.0;
            charX += dir * DASH_SPEED * dt;
        } else if (!shieldActive && !isGroundLockedSkill()) {
            double moveDir = 0;
            if (movingLeft) moveDir -= 1;
            if (movingRight) moveDir += 1;

            if (moveDir != 0) {
                flipX = (moveDir < 0);
                charX += moveDir * RUN_SPEED * dt;
                if (onGround && !isCombatActionLocked()) {
                    playerSprites.setAction(Action.RUN);
                }
            } else if (onGround && !isCombatActionLocked()) {
                if (playerSprites.getCurrentAction() == Action.RUN
                        || playerSprites.getCurrentAction() == Action.JUMP
                        || playerSprites.getCurrentAction() == Action.FALL) {
                    playerSprites.setAction(Action.IDLE);
                }
            }
        }

        // Giới hạn nhân vật trong vùng sàn
        charX = Math.max(80, Math.min(W - CHAR_W - 80, charX));

        // Vật lý nhảy & trọng lực (SPACE)
        if (!onGround) {
            velocityY += GRAVITY * dt;
            charY += velocityY * dt;

            if (charY >= GROUND_Y - CHAR_H) {
                charY = GROUND_Y - CHAR_H;
                velocityY = 0;
                onGround = true;
                if (!shieldActive && !isCombatActionLocked()) {
                    playerSprites.setAction((movingLeft ^ movingRight) ? Action.RUN : Action.IDLE);
                }
            } else if (!isCombatActionLocked()) {
                if (velocityY < 0) {
                    playerSprites.setAction(Action.JUMP);
                } else {
                    playerSprites.setAction(Action.FALL);
                }
            }
        }

        if (shieldActive) {
            shieldAnim.update(dt);
        }
        if (forceFieldActive) {
            forceFieldAnim.update(dt);
            if (forceFieldAnim.isFinished()) {
                forceFieldActive = false;
                sound.stopSfx("sfx_force_field");
            }
        }
        if (beamActive) {
            beamAnim.update(dt);
            if (beamAnim.isFinished()) {
                beamActive = false;
                sound.stopSfx("sfx_energyblast");
            }
        }
        if (stunTimer > 0) {
            stunTimer = Math.max(0.0, stunTimer - dt);
            stunAnim.update(dt);
        }
        if (piActive) {
            piAnim.update(dt);
            piX += piVx * dt;
            if (piX < 40 || piX > W - 40) {
                piActive = false;
            }
        }
        if (enemyAttacking) {
            enemyAttackAnim.update(dt);
            if (enemyAttackAnim.isFinished()) enemyAttacking = false;
        } else {
            enemyMoveAnim.update(dt);
        }
        if (bossEnragePreview) bossEnrageAnim.update(dt);
        if (loopZonePreview) loopZoneAnim.update(dt);
        if (bossSmashPreview) {
            bossSmashAnim.update(dt);
            if (bossSmashAnim.isFinished()) bossSmashPreview = false;
        }
        if (splitPoofPreview) {
            splitPoofAnim.update(dt);
            if (splitPoofAnim.isFinished()) splitPoofPreview = false;
        }
        if (enemyBulletPreview) {
            enemyBulletAnim.update(dt);
            enemyBulletX -= 460 * dt;
            if (enemyBulletX < 60) enemyBulletPreview = false;
        }
        if (laserPreviewTimer > 0) {
            laserPreviewTimer = Math.max(0.0, laserPreviewTimer - dt);
            laserSweepAnim.update(dt);
            if (laserPreviewTimer <= 0) sound.stopSfx("sfx_laserbeam");
        }
        if (integralRainTimer > 0) {
            integralRainTimer = Math.max(0.0, integralRainTimer - dt);
            integralRainAnim.update(dt);
            integralRainY += 420 * dt;
            if (integralRainY > GROUND_Y) integralRainY = 120.0;
        }
        if (rewindPreview) {
            rewindGlitchAnim.update(dt);
            if (rewindGlitchAnim.isFinished()) rewindPreview = false;
        }
        if (shockwavePreview) {
            shockwaveAnim.update(dt);
            if (shockwaveAnim.isFinished()) shockwavePreview = false;
        }
    }

    private boolean isOneShotCombatAction(Action act) {
        return act == Action.PUNCH_1 || act == Action.PUNCH_2 || act == Action.KICK
                || act == Action.THROW || act == Action.AERIAL_SPIN || act == Action.CAST_BEAM
                || act == Action.DASH;
    }

    private boolean isGroundLockedSkill() {
        Action act = playerSprites.getCurrentAction();
        return (act == Action.CAST_BEAM || act == Action.THROW)
                && !playerSprites.getCurrentAnimation().isFinished();
    }

    private void disableShield() {
        if (shieldActive) {
            shieldActive = false;
            sound.stopSfx("sfx_energy_shield");
        }
    }

    private void stopCurrentActionSfx() {
        if (activeActionSfx != null) {
            sound.stopSfx(activeActionSfx);
            activeActionSfx = null;
        }
    }

    private void handleKeyJustPressed(KeyCode code, Stage stage) {
        switch (code) {
            case SPACE -> {
                if (onGround) {
                    disableShield();
                    onGround = false;
                    velocityY = JUMP_VELOCITY;
                    playerSprites.playAction(Action.JUMP);
                    lastEventText = "[SPACE] Nhảy lên!";
                }
            }
            case DIGIT1 -> selectAction(Action.IDLE, null);
            case DIGIT2 -> selectAction(Action.WALK, null);
            case DIGIT3 -> selectAction(Action.RUN, null);
            case DIGIT4 -> selectAction(Action.JUMP, null);
            case DIGIT5 -> selectAction(Action.FALL, null);
            case TAB -> {
                enemyKindIndex = (enemyKindIndex + 1) % enemyKinds.length;
                EnemyKind kind = enemyKinds[enemyKindIndex];
                enemyMoveAnim = EnemySpriteSet.createMoveAnimation(kind);
                enemyAttackAnim = EnemySpriteSet.createAttackAnimation(kind);
                enemyAttacking = false;
                lastEventText = "[TAB] Đổi Quái/Boss TV3: " + kind.getDisplayName();
            }
            case T -> {
                EnemyKind kind = enemyKinds[enemyKindIndex];
                enemyAttacking = true;
                enemyAttackAnim.reset();
                double atkDuration = enemyAttackAnim.getTotalDuration();
                if (kind == EnemyKind.DSA_BOSS || kind == EnemyKind.CALCULUS_BOSS
                        || kind == EnemyKind.ALGEBRA_BOSS || kind == EnemyKind.THESIS_BOSS) {
                    bossSmashPreview = true;
                    bossSmashAnim.reset();
                    enemyBulletPreview = true;
                    enemyBulletX = 970;
                    enemyBulletAnim.reset();
                    sound.playSfxForDuration("sfx_force_field", atkDuration);
                    lastEventText = "[T] " + kind.getDisplayName() + " tấn công (Melee Smash + Đạn tím + SFX)!";
                } else if (kind == EnemyKind.FAILED_COURSE) {
                    splitPoofPreview = true;
                    splitPoofAnim.reset();
                    sound.playSfx("sfx_explosion");
                    lastEventText = "[T] Trượt Môn lao húc + Hiệu ứng phân thân tím + sfx_explosion!";
                } else {
                    sound.playSfxForDuration("sfx_whoosh", atkDuration);
                    lastEventText = "[T] " + kind.getDisplayName() + " tấn công!";
                }
            }
            case Z -> {
                laserPreviewTimer = 0.85;
                laserSweepAnim.reset();
                sound.playSfxForDuration("sfx_laserbeam", 0.85);
                lastEventText = "[Z] Laser Sweep (vfx_laser_sweep + sfx_laserbeam 0.85s)";
            }
            case X -> {
                shockwavePreview = true;
                shockwaveAnim.reset();
                sound.playSfx("sfx_explosion");
                lastEventText = "[X] Shockwave AoE (vfx_shockwave + sfx_explosion)";
            }
            case V -> {
                rewindPreview = true;
                rewindGlitchAnim.reset();
                sound.playSfx("sfx_rewind");
                lastEventText = "[V] Rewind Loop Màn 3 (vfx_rewind_glitch + sfx_rewind)";
            }
            case N -> {
                integralRainTimer = 1.4;
                integralRainY = 120.0;
                integralRainAnim.reset();
                sound.playSfx("sfx_shieldbreak");
                lastEventText = "[N] Mưa Tích Phân (vfx_integral_rain) + Phá Khiên (sfx_shieldbreak)";
            }
            case DIGIT6 -> {
                enemyBulletPreview = true;
                enemyBulletX = 1030;
                enemyBulletAnim.reset();
                lastEventText = "[6 - TV3 VFX] Đạn năng lượng Boss (vfx_enemy_bullet.png)";
            }
            case DIGIT7 -> {
                loopZonePreview = !loopZonePreview;
                loopZoneAnim.reset();
                lastEventText = loopZonePreview
                        ? "[7 - TV3 VFX] Bật bẫy khóa chân InfiniteLoopZone (vfx_loop_zone.png)"
                        : "[7 - TV3 VFX] Tắt bẫy InfiniteLoopZone";
            }
            case DIGIT8 -> {
                bossSmashPreview = true;
                bossSmashAnim.reset();
                lastEventText = "[8 - TV3 VFX] Đòn cận chiến Boss Melee Smash (vfx_boss_smash.png)";
            }
            case DIGIT9 -> {
                splitPoofPreview = true;
                splitPoofAnim.reset();
                lastEventText = "[9 - TV3 VFX] Nổ tách đôi Trượt Môn (vfx_split_poof.png)";
            }
            case DIGIT0 -> {
                bossEnragePreview = !bossEnragePreview;
                bossEnrageAnim.reset();
                lastEventText = bossEnragePreview
                        ? "[0 - TV3 VFX] Bật hào quang Boss Phase 3 Enrage (vfx_boss_enrage.png)"
                        : "[0 - TV3 VFX] Tắt hào quang Boss Phase 3";
            }
            case J -> {
                disableShield();
                if (!onGround) {
                    selectAction(Action.AERIAL_SPIN, "sfx_kick", true);
                    lastEventText = "[J trên không] Đá xoáy 360° (player_aerial_spin.png)";
                } else if (comboStep == 0) {
                    selectAction(Action.PUNCH_1, "sfx_punch_normal", false);
                    comboStep = 1;
                } else if (comboStep == 1) {
                    selectAction(Action.PUNCH_2, "sfx_punch_hard", false);
                    comboStep = 2;
                } else {
                    selectAction(Action.KICK, "sfx_kick", false);
                    comboStep = 0;
                }
            }
            case K -> {
                disableShield();
                selectAction(Action.THROW, "sfx_whoosh", true);
                piActive = true;
                piAnim.reset();
                piX = flipX ? (charX + 20) : (charX + CHAR_W - 20);
                piY = charY + CHAR_H * 0.42;
                piVx = flipX ? -620 : 620;
                lastEventText = "[K] Ném xa số π (player_throw + vfx_pi_projectile + sfx_whoosh)";
            }
            case S -> {
                if (onGround && !shieldActive) {
                    stopCurrentActionSfx();
                    shieldActive = true;
                    playerSprites.playAction(Action.BLOCK);
                    shieldAnim.reset();
                    sound.playSfx("sfx_energy_shield");
                    lastEventText = "[Giữ S] Đỡ đòn — Khiên năng lượng 360° (thả S để hạ khiên & ngắt SFX)";
                }
            }
            case U -> {
                disableShield();
                stopCurrentActionSfx();
                forceFieldActive = true;
                forceFieldAnim.reset();
                sound.playSfxForDuration("sfx_force_field", forceFieldAnim.getTotalDuration());
                lastEventText = "[U] Force-field diện rộng làm chậm (hết vòng tự ngắt SFX)";
            }
            case I -> {
                disableShield();
                stopCurrentActionSfx();
                playerSprites.playAction(Action.CAST_BEAM);
                beamActive = true;
                beamAnim.reset();
                stunTimer = 2.5;
                stunAnim.reset();
                sound.playSfxForDuration("sfx_energyblast", beamAnim.getTotalDuration());
                lastEventText = "[I] Chưởng lực 2.5× + Làm choáng 2.5s (sfx_energyblast)";
            }
            case L -> {
                disableShield();
                selectAction(Action.DASH, "sfx_whoosh");
                lastEventText = "[L] Dash lướt nhanh (player_dash + sfx_whoosh theo thời lượng Dash)";
            }
            case E -> {
                sound.playSfx("sfx_pick_up");
                lastEventText = "[E] Nhặt vật phẩm (sfx_pick_up.mp3)";
            }
            case C -> {
                sound.playSfx("sfx_collectable");
                lastEventText = "[C] Chạm vật phẩm collectable (sfx_collectable.mp3)";
            }
            case B -> {
                sound.toggleBgmMute();
                lastEventText = sound.isBgmMuted()
                        ? "[B] Đã TẮT nhạc nền BGM (SFX vẫn bật)"
                        : "[B] Đã BẬT lại nhạc nền BGM";
            }
            case M -> {
                sound.toggleMute();
                lastEventText = sound.isMuted() ? "[M] Đã TẮT toàn bộ âm thanh (Muted)" : "[M] Đã BẬT âm thanh (" + sound.getVolumePercent() + "%)";
            }
            case UP -> {
                sound.setVolumePercent(sound.getVolumePercent() + 10);
                lastEventText = "Âm lượng tổng: " + sound.getVolumePercent() + "%";
            }
            case DOWN -> {
                sound.setVolumePercent(sound.getVolumePercent() - 10);
                lastEventText = "Âm lượng tổng: " + sound.getVolumePercent() + "%";
            }
            case F -> {
                forceFallbackDemo = !forceFallbackDemo;
                lastEventText = forceFallbackDemo
                        ? "Chế độ kiểm thử Fallback Rendering (giả lập thiếu ảnh PNG)"
                        : "Chế độ Sprite Sheet PNG chính thức";
            }
            case ESCAPE -> {
                sound.dispose();
                stage.close();
            }
            default -> {
            }
        }
    }

    private void selectAction(Action action, String sfxKey) {
        selectAction(action, sfxKey, true);
    }

    private void selectAction(Action action, String sfxKey, boolean cutOffWhenFinished) {
        disableShield();
        stopCurrentActionSfx();
        playerSprites.playAction(action);
        if (sfxKey != null) {
            double duration = playerSprites.getCurrentAnimation().getTotalDuration();
            if (cutOffWhenFinished) {
                sound.playSfxForDuration(sfxKey, duration);
                activeActionSfx = sfxKey;
            } else {
                sound.stopSfx(sfxKey);
                sound.playSfx(sfxKey);
            }
            lastEventText = String.format("Hoạt họa: %s + SFX: %s (%.2fs)", action.name(), sfxKey, duration);
        } else {
            lastEventText = "Hoạt họa: " + action.name();
        }
    }

    private void render(GraphicsContext gc) {
        gc.setFill(Color.web("#0F172A"));
        gc.fillRect(0, 0, W, H);

        // Sàn đứng
        gc.setFill(Color.web("#1E293B"));
        gc.fillRect(60, GROUND_Y, W - 120, 18);
        gc.setStroke(Color.web("#B91C1C"));
        gc.setLineWidth(2);
        gc.strokeLine(60, GROUND_Y, W - 60, GROUND_Y);

        // Tiêu đề
        gc.setTextAlign(TextAlignment.LEFT);
        gc.setFill(Color.web("#FACC15"));
        gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, 28));
        gc.fillText("HUSTler — Demo TV4: Sprites, Skill VFX & Audio", 60, 56);

        gc.setFill(Color.web("#94A3B8"));
        gc.setFont(Font.font("Segoe UI", 15));
        gc.fillText(lastEventText, 60, 86);

        // Bảng điều khiển bán trong suốt phía sau nhân vật để chạy tự do cả màn hình
        gc.setFill(Color.rgb(30, 41, 59, 0.72));
        gc.fillRoundRect(55, 108, 435, 312, 12, 12);
        gc.setStroke(Color.rgb(51, 65, 85, 0.85));
        gc.strokeRoundRect(55, 108, 435, 312, 12, 12);

        gc.setTextAlign(TextAlignment.LEFT);
        gc.setFill(Color.web("#F8FAFC"));
        gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14.5));
        gc.fillText("ĐIỀU KHIỂN DI CHUYỂN & BỘ CHIÊU THỨC:", 74, 136);

        gc.setFont(Font.font("Consolas", 13));
        gc.setFill(Color.web("#CBD5E1"));
        String[] lines = {
                "[Giữ A / D] Chạy sang trái / phải",
                "[SPACE]     Nhảy (bấm J trên không -> Đá xoáy)",
                "[J]         Combo 3 đòn đất + SFX đấm/đá",
                "[K]         Ném xa số π + sfx_whoosh",
                "[Giữ S]     Đỡ đòn — Khiên năng lượng 360°",
                "[U]         Force-field diện rộng làm chậm",
                "[I]         Chưởng lực + Làm choáng Dummy",
                "[L]         Dash lướt nhanh + sfx_whoosh",
                "[E / C]     SFX Nhặt đồ (pick_up / collectable)",
                "[6..0]      TV3 VFX: Đạn/Bẫy/Smash/Split/Enrage",
                "[TAB / T]   Đổi Boss/Quái (" + enemyKinds[enemyKindIndex].getDisplayName() + ") / Đánh",
                "[B / M]     Mute BGM (" + (sound.isBgmMuted() ? "OFF" : "ON") + ") / Mute All | [↑/↓] Vol " + sound.getVolumePercent() + "%"
        };
        double ly = 164;
        for (String line : lines) {
            gc.fillText(line, 74, ly);
            ly += 22.5;
        }

        // Hiển thị Portrait & 2 cuốn sách góc trên phải
        assets.drawImageOrFallback(gc, "characters/player_portrait.png", 1080, 95, 125, 125, false, null);
        assets.drawImageOrFallback(gc, "items/book_algebra.png", 1080, 230, 60, 60, false, null);
        assets.drawImageOrFallback(gc, "items/book_calculus.png", 1145, 230, 60, 60, false, null);

        // Quái / Boss TV3 thật bên phải (quay mặt sang trái về phía Player) + VFX Stun/Enrage/Smash/Split
        EnemyKind curEnemy = enemyKinds[enemyKindIndex];
        boolean isBoss = curEnemy == EnemyKind.DSA_BOSS || curEnemy == EnemyKind.CALCULUS_BOSS
                || curEnemy == EnemyKind.ALGEBRA_BOSS || curEnemy == EnemyKind.THESIS_BOSS
                || curEnemy == EnemyKind.PERFECTIONIST_BOSS;
        boolean isSubBoss = curEnemy == EnemyKind.MIDTERM_SUB_BOSS
                || curEnemy == EnemyKind.DERIVATIVE_SUB_BOSS
                || curEnemy == EnemyKind.RECURSIVE_SUB_BOSS;
        double enemyH = isBoss ? 210
                : (isSubBoss ? 164
                : (curEnemy == EnemyKind.BUG_TARGET ? 84
                : (curEnemy == EnemyKind.F_GRADE || curEnemy == EnemyKind.FAILED_COURSE ? 140 : 118)));
        SpriteAnimation activeEnemyAnim = enemyAttacking ? enemyAttackAnim : enemyMoveAnim;
        double enemyW = enemyH * ((double) activeEnemyAnim.getFrameWidth() / activeEnemyAnim.getFrameHeight());
        double enemyCenterX = 1040;
        double enemyY = curEnemy.isFlying() ? (GROUND_Y - 290) : (GROUND_Y - enemyH);
        double enemyX = enemyCenterX - enemyW / 2.0;

        if (bossEnragePreview) {
            bossEnrageAnim.renderOrFallback(gc, enemyCenterX - 115, enemyY - 10, 230, 230, false, null);
        }
        activeEnemyAnim.renderOrFallback(gc, enemyX, enemyY, enemyW, enemyH, true, null);
        gc.setTextAlign(TextAlignment.CENTER);
        gc.setFill(Color.web("#E2E8F0"));
        gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, 13));
        gc.fillText(curEnemy.getDisplayName(), enemyCenterX, GROUND_Y + 34);

        if (stunTimer > 0) {
            stunAnim.renderOrFallback(gc, enemyCenterX - 64, enemyY - 56, 128, 64, false, null);
            gc.setFill(Color.web("#FDE047"));
            gc.fillText(String.format("STUN %.1fs", stunTimer), enemyCenterX, enemyY - 62);
        }
        if (loopZonePreview) {
            loopZoneAnim.renderOrFallback(gc, enemyCenterX - 270, GROUND_Y - 110, 180, 180, false, null);
            gc.setFill(Color.web("#F472B6"));
            gc.setFont(Font.font("Consolas", FontWeight.BOLD, 14));
            gc.fillText("while(true)", enemyCenterX - 180, GROUND_Y - 16);
        }
        if (bossSmashPreview) {
            bossSmashAnim.renderOrFallback(gc, enemyCenterX - 210, enemyY + 25, 175, 140, true, null);
        }
        if (splitPoofPreview) {
            splitPoofAnim.renderOrFallback(gc, enemyCenterX - 80, enemyY + 10, 160, 160, false, null);
        }
        if (enemyBulletPreview) {
            enemyBulletAnim.renderOrFallback(gc, enemyBulletX - 28, enemyY + enemyH * 0.45, 56, 56, false, null);
        }
        if (laserPreviewTimer > 0) {
            laserSweepAnim.renderOrFallback(gc, 80, GROUND_Y - 78, 920, 72, false, null);
        }
        if (shockwavePreview) {
            shockwaveAnim.renderOrFallback(gc, enemyCenterX - 150, GROUND_Y - 220, 300, 300, false, null);
        }
        if (rewindPreview) {
            rewindGlitchAnim.renderOrFallback(gc, charX + 20, charY + 20, 160, 160, false, null);
        }
        if (integralRainTimer > 0) {
            integralRainAnim.renderOrFallback(gc, 680, integralRainY, 54, 108, false, null);
            integralRainAnim.renderOrFallback(gc, 820, (integralRainY + 90) % (GROUND_Y - 80) + 80, 54, 108, false, null);
        }

        double centerX = charX + CHAR_W / 2.0;
        double centerY = charY + CHAR_H / 2.0;

        // 1. Force-field AoE (vẽ phía sau nhân vật)
        if (forceFieldActive) {
            double ffSize = 360;
            forceFieldAnim.renderOrFallback(gc, centerX - ffSize / 2.0, centerY - ffSize / 2.0, ffSize, ffSize, false, null);
        }

        // 2. Nhân vật chính
        Runnable fallback = () -> {
            AssetManager.drawDefaultPlaceholder(gc, charX + 40, charY + 20, 120, 180);
            gc.setTextAlign(TextAlignment.CENTER);
            gc.setFill(Color.WHITE);
            gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, 15));
            gc.fillText("FALLBACK", centerX, centerY);
        };

        if (forceFallbackDemo) {
            assets.drawImageOrFallback(gc, "characters/khong_ton_tai.png", charX, charY, CHAR_W, CHAR_H, flipX, fallback);
        } else {
            playerSprites.renderOrFallback(gc, charX, charY, CHAR_W, CHAR_H, flipX, fallback);
        }

        // 3. Khiên năng lượng 360° (vẽ đè bán trong suốt quanh nhân vật)
        if (shieldActive) {
            double shieldSize = 230;
            shieldAnim.renderOrFallback(gc, centerX - shieldSize / 2.0, centerY - shieldSize / 2.0 + 6, shieldSize, shieldSize, false, null);
        }

        // 4. Luồng chưởng lực chiêu I (bám theo vị trí nhân vật)
        if (beamActive) {
            double beamW = 360;
            double beamH = 180;
            double beamX = flipX ? (charX - beamW + 30) : (charX + CHAR_W - 30);
            double beamY = charY + 12;
            beamAnim.renderOrFallback(gc, beamX, beamY, beamW, beamH, flipX, null);
        }

        // 5. Đạn số π bay (chiêu K)
        if (piActive) {
            piAnim.renderOrFallback(gc, piX - 28, piY - 28, 56, 56, false, null);
        }

        // Thanh trạng thái dưới cùng
        gc.setTextAlign(TextAlignment.LEFT);
        gc.setFill(Color.web("#CBD5E1"));
        gc.setFont(Font.font("Segoe UI", 14));
        gc.fillText("Action: " + playerSprites.getCurrentAction().name()
                + " | Pos: (" + (int) charX + ", " + (int) charY + ")"
                + " | OnGround: " + onGround
                + " | Frame: " + (playerSprites.getCurrentAnimation().getCurrentFrameIndex() + 1)
                + "/" + playerSprites.getCurrentAnimation().getFrameCount()
                + " | Cached Images: " + assets.getCacheSize()
                + " | Cached SFX: " + sound.getCachedSfxCount(), 60, 678);
    }

    public static void main(String[] args) {
        launch(args);
    }
}

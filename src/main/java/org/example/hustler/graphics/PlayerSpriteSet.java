package org.example.hustler.graphics;

import javafx.scene.canvas.GraphicsContext;

import java.util.EnumMap;
import java.util.Map;

/**
 * Bộ quản lý toàn bộ 10 trạng thái hoạt họa (Animation States) của nhân vật chính sinh viên HUST.
 * <p>
 * Giúp TV2 ({@code Player}) và TV5 ({@code PlayingDemoState}) tích hợp ngoại trang sprite
 * chỉ qua 2 lời gọi: {@link #setAction(Action)} và {@link #renderOrFallback(GraphicsContext, double, double, double, double, boolean, Runnable)}.
 */
public class PlayerSpriteSet {

    public enum Action {
        IDLE("characters/player_idle.png", 128, 128, 4, 6.0, true),
        WALK("characters/player_walk.png", 128, 128, 8, 10.0, true),
        RUN("characters/player_run.png", 128, 128, 6, 12.0, true),
        JUMP("characters/player_jump.png", 128, 128, 7, 11.0, false),
        FALL("characters/player_fall.png", 128, 128, 5, 10.0, false),
        PUNCH_1("characters/player_punch1.png", 160, 128, 5, 14.0, false),
        PUNCH_2("characters/player_punch2.png", 160, 128, 5, 14.0, false),
        KICK("characters/player_kick.png", 160, 128, 6, 14.0, false),
        THROW("characters/player_throw.png", 160, 128, 4, 14.0, false),
        AERIAL_SPIN("characters/player_aerial_spin.png", 160, 128, 6, 20.0, false),
        CAST_BEAM("characters/player_cast_beam.png", 160, 128, 5, 12.0, false),
        BLOCK("characters/player_block.png", 160, 128, 4, 10.0, false),
        DASH("characters/player_dash.png", 160, 128, 5, 16.0, false);

        private final String resourcePath;
        private final int frameWidth;
        private final int frameHeight;
        private final int frameCount;
        private final double fps;
        private final boolean loop;

        Action(String resourcePath, int frameWidth, int frameHeight, int frameCount, double fps, boolean loop) {
            this.resourcePath = resourcePath;
            this.frameWidth = frameWidth;
            this.frameHeight = frameHeight;
            this.frameCount = frameCount;
            this.fps = fps;
            this.loop = loop;
        }

        public String getResourcePath() { return resourcePath; }
        public int getFrameWidth() { return frameWidth; }
        public int getFrameHeight() { return frameHeight; }
        public int getFrameCount() { return frameCount; }
        public double getFps() { return fps; }
        public boolean isLoop() { return loop; }
    }

    private final Map<Action, SpriteAnimation> animations = new EnumMap<>(Action.class);
    private Action currentAction = Action.IDLE;

    public PlayerSpriteSet() {
        for (Action action : Action.values()) {
            animations.put(action, new SpriteAnimation(
                    action.getResourcePath(),
                    action.getFrameWidth(),
                    action.getFrameHeight(),
                    action.getFrameCount(),
                    action.getFps(),
                    action.isLoop()
            ));
        }
    }

    /**
     * Chuyển sang trạng thái hoạt họa mới (tự động reset về frame 0 nếu khác trạng thái hiện tại).
     */
    public void setAction(Action action) {
        if (action == null) return;
        if (this.currentAction != action) {
            this.currentAction = action;
            animations.get(action).reset();
        }
    }

    /**
     * Ép phát lại hoạt họa từ frame 0 (hữu ích khi đánh combo liên tiếp).
     */
    public void playAction(Action action) {
        if (action == null) return;
        this.currentAction = action;
        animations.get(action).reset();
    }

    public Action getCurrentAction() {
        return currentAction;
    }

    public SpriteAnimation getCurrentAnimation() {
        return animations.get(currentAction);
    }

    public void update(double deltaTime) {
        animations.get(currentAction).update(deltaTime);
    }

    /**
     * Vẽ nhân vật theo khung hình hiện tại, tự căn tỉ lệ chiều rộng khi chuyển giữa frame 128x128 và 160x128.
     */
    public boolean renderOrFallback(GraphicsContext gc,
                                    double x, double y,
                                    double baseWidth, double baseHeight,
                                    boolean flipX,
                                    Runnable fallbackRenderer) {
        SpriteAnimation anim = animations.get(currentAction);
        double ratio = (double) anim.getFrameWidth() / anim.getFrameHeight();
        double drawWidth = baseHeight * ratio;
        double drawX = x - (drawWidth - baseWidth) / 2.0;
        return anim.renderOrFallback(gc, drawX, y, drawWidth, baseHeight, flipX, fallbackRenderer);
    }
}

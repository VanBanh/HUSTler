package org.example.hustler.graphics;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;

/**
 * Quản lý hoạt họa theo dải Sprite Sheet ngang (Horizontal Sprite Strip).
 * <p>
 * Hỗ trợ:
 * <ul>
 *     <li>Chạy lặp ({@code loop = true}) cho Idle/Walk/Run hoặc chạy 1 lần ({@code loop = false}) cho đòn đánh/Dash.</li>
 *     <li>Tự động lùi về Fallback Rendering nếu không nạp được ảnh sheet.</li>
 * </ul>
 */
public class SpriteAnimation {

    private final String resourcePath;
    private final int frameWidth;
    private final int frameHeight;
    private final int frameCount;
    private final double frameDuration;
    private final boolean loop;

    private Image spriteSheet;
    private boolean loadAttempted = false;

    private double elapsedTime = 0.0;
    private int currentFrame = 0;
    private boolean finished = false;

    public SpriteAnimation(String resourcePath, int frameWidth, int frameHeight,
                           int frameCount, double fps, boolean loop) {
        if (frameWidth <= 0 || frameHeight <= 0) {
            throw new IllegalArgumentException("frameWidth và frameHeight phải > 0");
        }
        if (frameCount <= 0) {
            throw new IllegalArgumentException("frameCount phải > 0");
        }
        if (fps <= 0) {
            throw new IllegalArgumentException("fps phải > 0");
        }
        this.resourcePath = resourcePath;
        this.frameWidth = frameWidth;
        this.frameHeight = frameHeight;
        this.frameCount = frameCount;
        this.frameDuration = 1.0 / fps;
        this.loop = loop;
    }

    /**
     * Tạo nhanh {@link SpriteAnimation} với ảnh đã nạp sẵn (dùng khi có {@link Image} trực tiếp).
     */
    public SpriteAnimation(Image spriteSheet, int frameWidth, int frameHeight, double fps, boolean loop) {
        this("", frameWidth, frameHeight,
                (spriteSheet != null && spriteSheet.getWidth() >= frameWidth)
                        ? Math.max(1, (int) (spriteSheet.getWidth() / frameWidth))
                        : 1,
                fps, loop);
        this.spriteSheet = spriteSheet;
        this.loadAttempted = true;
    }

    public void update(double deltaTime) {
        if (deltaTime <= 0 || finished || frameCount <= 1) {
            return;
        }
        elapsedTime += deltaTime;
        while (elapsedTime >= frameDuration) {
            elapsedTime -= frameDuration;
            if (currentFrame + 1 < frameCount) {
                currentFrame++;
            } else if (loop) {
                currentFrame = 0;
            } else {
                currentFrame = frameCount - 1;
                finished = true;
                elapsedTime = 0.0;
                break;
            }
        }
    }

    public void reset() {
        elapsedTime = 0.0;
        currentFrame = 0;
        finished = false;
    }

    /**
     * Vẽ frame hiện tại lên Canvas; nếu thiếu ảnh sheet sẽ tự động gọi {@code fallbackRenderer}.
     *
     * @return {@code true} nếu đã vẽ frame sprite, {@code false} nếu phải dùng fallback
     */
    public boolean renderOrFallback(GraphicsContext gc,
                                    double x, double y,
                                    double drawWidth, double drawHeight,
                                    boolean flipX,
                                    Runnable fallbackRenderer) {
        if (gc == null) {
            return false;
        }
        Image sheet = resolveSheet();
        if (sheet != null) {
            double sx = currentFrame * (double) frameWidth;
            AssetManager.drawRegionCrisp(
                    gc, sheet,
                    sx, 0, frameWidth, frameHeight,
                    x, y, drawWidth, drawHeight,
                    flipX
            );
            return true;
        }

        if (fallbackRenderer != null) {
            fallbackRenderer.run();
        } else {
            AssetManager.drawDefaultPlaceholder(gc, x, y, drawWidth, drawHeight);
        }
        return false;
    }

    private Image resolveSheet() {
        if (!loadAttempted) {
            loadAttempted = true;
            if (resourcePath != null && !resourcePath.isBlank()) {
                spriteSheet = AssetManager.getInstance().loadImageOrNull(resourcePath);
            }
        }
        return spriteSheet;
    }

    public boolean isLoaded() {
        return resolveSheet() != null;
    }

    public String getResourcePath() {
        return resourcePath;
    }

    public int getFrameWidth() {
        return frameWidth;
    }

    public int getFrameHeight() {
        return frameHeight;
    }

    public int getFrameCount() {
        return frameCount;
    }

    public double getTotalDuration() {
        return frameCount * frameDuration;
    }

    public int getCurrentFrameIndex() {
        return currentFrame;
    }

    public boolean isLoop() {
        return loop;
    }

    public boolean isFinished() {
        return finished;
    }
}

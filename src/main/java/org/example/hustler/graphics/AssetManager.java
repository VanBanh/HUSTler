package org.example.hustler.graphics;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;

import java.io.InputStream;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Pipeline nạp và quản lý tài nguyên đồ họa (PNG / Sprite Sheet) cho dự án HUSTler.
 * <p>
 * Áp dụng:
 * <ul>
 *     <li><b>Singleton Pattern</b> + <b>Caching</b>: Mỗi file ảnh chỉ được đọc từ classpath một lần duy nhất.</li>
 *     <li><b>Defensive Programming (Fallback Rendering)</b>: Nếu ảnh bị thiếu, sai đường dẫn hoặc hỏng,
 *     tự động lùi về vẽ hình procedural mặc định mà không bao giờ ném ngoại lệ làm sập game.</li>
 *     <li><b>Cross-Platform Classpath Loading</b>: Tương thích hoàn toàn giữa Windows và Linux.</li>
 * </ul>
 */
public final class AssetManager {

    private static final String DEFAULT_IMAGES_ROOT = "/images/";

    private final Map<String, Image> imageCache = new ConcurrentHashMap<>();
    private final Set<String> missingAssets = ConcurrentHashMap.newKeySet();

    private AssetManager() {
    }

    private static final class Holder {
        private static final AssetManager INSTANCE = new AssetManager();
    }

    public static AssetManager getInstance() {
        return Holder.INSTANCE;
    }

    /**
     * Chuẩn hóa đường dẫn tài nguyên về dạng classpath bắt đầu bằng {@code "/images/"}
     * (nếu chưa bắt đầu bằng {@code "/"}).
     */
    public static String normalizeResourcePath(String rawPath) {
        if (rawPath == null || rawPath.isBlank()) {
            return "";
        }
        String cleaned = rawPath.trim().replace('\\', '/');
        if (cleaned.startsWith("/")) {
            return cleaned;
        }
        if (cleaned.startsWith("images/")) {
            return "/" + cleaned;
        }
        return DEFAULT_IMAGES_ROOT + cleaned;
    }

    /**
     * Kiểm tra file tài nguyên ảnh có tồn tại trong classpath hay không (an toàn trong môi trường headless).
     */
    public boolean hasResource(String resourcePath) {
        String normalized = normalizeResourcePath(resourcePath);
        if (normalized.isEmpty()) {
            return false;
        }
        return AssetManager.class.getResource(normalized) != null;
    }

    /**
     * Nạp ảnh PNG từ {@code resources/images/} và lưu vào cache.
     *
     * @param resourcePath đường dẫn tương đối trong {@code images/} (vd: {@code "characters/player_idle.png"})
     *                     hoặc đầy đủ trong classpath (vd: {@code "/images/characters/player_idle.png"})
     * @return {@link Optional} chứa {@link Image} nếu nạp thành công, ngược lại trả về {@link Optional#empty()}
     */
    public Optional<Image> getImage(String resourcePath) {
        return Optional.ofNullable(loadImageOrNull(resourcePath));
    }

    /**
     * Phiên bản trả về {@code null} trực tiếp nếu không nạp được ảnh (tiện dùng trong vòng lặp render 60 FPS).
     */
    public Image loadImageOrNull(String resourcePath) {
        String normalized = normalizeResourcePath(resourcePath);
        if (normalized.isEmpty()) {
            return null;
        }

        Image cached = imageCache.get(normalized);
        if (cached != null) {
            return cached;
        }
        if (missingAssets.contains(normalized)) {
            return null;
        }

        try (InputStream is = AssetManager.class.getResourceAsStream(normalized)) {
            if (is == null) {
                logMissingOnce(normalized);
                return null;
            }
            Image img = new Image(is);
            if (img.isError() || img.getWidth() <= 0 || img.getHeight() <= 0) {
                logMissingOnce(normalized);
                return null;
            }
            imageCache.put(normalized, img);
            return img;
        } catch (Throwable t) {
            logMissingOnce(normalized);
            return null;
        }
    }

    /**
     * Vẽ ảnh lên {@link GraphicsContext}; nếu không tìm thấy ảnh sẽ tự động chạy {@code fallbackRenderer}
     * (Fallback Rendering an toàn).
     *
     * @return {@code true} nếu đã vẽ được ảnh PNG, {@code false} nếu đã dùng chế độ fallback
     */
    public boolean drawImageOrFallback(GraphicsContext gc,
                                       String resourcePath,
                                       double x,
                                       double y,
                                       double width,
                                       double height,
                                       boolean flipX,
                                       Runnable fallbackRenderer) {
        if (gc == null) {
            return false;
        }

        Image img = loadImageOrNull(resourcePath);
        if (img != null) {
            drawImageCrisp(gc, img, x, y, width, height, flipX);
            return true;
        }

        if (fallbackRenderer != null) {
            fallbackRenderer.run();
        } else {
            drawDefaultPlaceholder(gc, x, y, width, height);
        }
        return false;
    }

    /**
     * Vẽ toàn bộ ảnh sắc nét (tắt làm mờ pixel art) có hỗ trợ lật ngang theo hướng nhìn.
     */
    public static void drawImageCrisp(GraphicsContext gc, Image img,
                                      double x, double y, double width, double height, boolean flipX) {
        gc.save();
        gc.setImageSmoothing(false);
        if (flipX) {
            gc.translate(x + width, y);
            gc.scale(-1, 1);
            gc.drawImage(img, 0, 0, width, height);
        } else {
            gc.drawImage(img, x, y, width, height);
        }
        gc.restore();
    }

    /**
     * Vẽ một vùng cắt (frame trong Sprite Sheet) sắc nét có hỗ trợ lật ngang.
     */
    public static void drawRegionCrisp(GraphicsContext gc, Image sheet,
                                       double sx, double sy, double sw, double sh,
                                       double dx, double dy, double dw, double dh,
                                       boolean flipX) {
        gc.save();
        gc.setImageSmoothing(false);
        if (flipX) {
            gc.translate(dx + dw, dy);
            gc.scale(-1, 1);
            gc.drawImage(sheet, sx, sy, sw, sh, 0, 0, dw, dh);
        } else {
            gc.drawImage(sheet, sx, sy, sw, sh, dx, dy, dw, dh);
        }
        gc.restore();
    }

    /**
     * Hình vẽ dự phòng mặc định nếu cả ảnh PNG và fallback custom đều không được cung cấp.
     */
    public static void drawDefaultPlaceholder(GraphicsContext gc, double x, double y, double width, double height) {
        gc.save();
        gc.setFill(Color.web("#B91C1C"));
        gc.fillRoundRect(x, y, width, height, 8, 8);
        gc.setStroke(Color.web("#FACC15"));
        gc.setLineWidth(2.0);
        gc.strokeRoundRect(x, y, width, height, 8, 8);
        gc.restore();
    }

    public int getCacheSize() {
        return imageCache.size();
    }

    public void clearCache() {
        imageCache.clear();
        missingAssets.clear();
    }

    private void logMissingOnce(String normalizedPath) {
        if (missingAssets.add(normalizedPath)) {
            System.err.println("[AssetManager] Không tìm thấy ảnh: " + normalizedPath
                    + " -> Tự động dùng Fallback Rendering.");
        }
    }
}

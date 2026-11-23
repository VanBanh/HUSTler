package org.example.hustler.ui;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.image.PixelFormat;
import javafx.scene.image.PixelWriter;
import javafx.scene.image.WritableImage;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

public class HustWorldRenderer {
    private static final int PW = 320;
    private static final int PH = 180;
    private static final double SCALE = 4.0;

    private static final Map<String, Image> SCENE_CACHE = new HashMap<>();

    public static void renderParabolGateScene(GraphicsContext gc, double centerX, double groundY,
                                              double width, double height, double animTime, boolean nightMode) {
        drawMapBackground(gc, "cong_parabol", nightMode);
    }

    public static void renderTaQuangBuuScene(GraphicsContext gc, double animTime) {
        drawMapBackground(gc, "thu_vien_tqb", false);
    }

    public static void renderCantinD3Scene(GraphicsContext gc, double animTime) {
        drawMapBackground(gc, "cantin_d3", false);
    }

    public static void renderStadiumScene(GraphicsContext gc, double animTime) {
        drawMapBackground(gc, "stadium_hust", false);
    }

    private static void drawMapBackground(GraphicsContext gc, String mapKey, boolean nightMode) {
        double fullW = PW * SCALE;
        double fullH = PH * SCALE;

        gc.clearRect(0, 0, fullW, fullH);
        gc.setFill(nightMode ? Color.web("#0F172A") : Color.web("#60A5FA"));
        gc.fillRect(0, 0, fullW, fullH);

        Image img = getMapImage(mapKey);
        if (img != null) {
            gc.setImageSmoothing(false);
            gc.drawImage(img, 0, 0, fullW, fullH);
            if (nightMode) {
                gc.setFill(Color.rgb(15, 23, 42, 0.35));
                gc.fillRect(0, 0, fullW, fullH);
            }
            return;
        }

        // Nền dự phòng an toàn nếu chưa có file ảnh trong resources/images/maps/
        gc.setFill(Color.web("#93C5FD"));
        gc.fillRect(0, 260, fullW, 360);
        gc.setTextAlign(TextAlignment.RIGHT);
        gc.setFill(Color.rgb(15, 23, 42, 0.85));
        gc.fillRoundRect(730, 24, 526, 46, 10, 10);
        gc.setFill(Color.web("#FACC15"));
        gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, 13));
        gc.fillText("Chưa tìm thấy ảnh: src/main/resources/images/maps/" + mapKey + ".webp", 1240, 52);
    }

    private static Image getMapImage(String mapKey) {
        if (SCENE_CACHE.containsKey(mapKey)) {
            return SCENE_CACHE.get(mapKey);
        }

        String[] extensions = {".webp", ".png", ".jpg", ".jpeg"};
        for (String ext : extensions) {
            try (InputStream is = HustWorldRenderer.class.getResourceAsStream("/images/maps/" + mapKey + ext)) {
                if (is != null) {
                    byte[] bytes = is.readAllBytes();
                    Image img = decodeImageBytes(bytes);
                    if (img != null && !img.isError() && img.getWidth() > 0 && img.getHeight() > 0) {
                        SCENE_CACHE.put(mapKey, img);
                        return img;
                    }
                }
            } catch (Exception ignored) {
            }
        }
        return null;
    }

    private static Image decodeImageBytes(byte[] bytes) {
        // 1. Thử đọc bằng JavaFX mặc định (PNG, JPG, BMP, GIF)
        Image fxImg = new Image(new ByteArrayInputStream(bytes));
        if (!fxImg.isError() && fxImg.getWidth() > 0 && fxImg.getHeight() > 0) {
            return fxImg;
        }

        // 2. Giải mã WebP (và các định dạng ImageIO khác) thông qua webp-imageio
        try {
            BufferedImage bi = ImageIO.read(new ByteArrayInputStream(bytes));
            if (bi != null) {
                int w = bi.getWidth();
                int h = bi.getHeight();
                WritableImage writable = new WritableImage(w, h);
                PixelWriter pw = writable.getPixelWriter();
                int[] argbPixels = new int[w * h];
                bi.getRGB(0, 0, w, h, argbPixels, 0, w);
                pw.setPixels(0, 0, w, h, PixelFormat.getIntArgbInstance(), argbPixels, 0, w);
                return writable;
            }
        } catch (Exception ignored) {
        }
        return null;
    }

    public static void renderPixelPlatform(GraphicsContext gc, double px, double py, double pw, double ph, String roomId) {
        gc.setImageSmoothing(false);
        int x = (int) (px / SCALE) * 4;
        int y = (int) (py / SCALE) * 4;
        int w = (int) Math.ceil(pw / SCALE) * 4;
        int h = (int) Math.ceil(ph / SCALE) * 4;

        if (py >= 600) {
            if ("stadium_hust".equals(roomId)) {
                for (int kx = x; kx < x + w; kx += 32) {
                    gc.setFill(((kx / 32) % 2 == 0) ? Color.web("#E2E8F0") : Color.web("#DC2626"));
                    gc.fillRect(kx, y, Math.min(32, x + w - kx), 8);
                }
                gc.setFill(Color.web("#7C2D12"));
                gc.fillRect(x, y + 8, w, h - 8);
                gc.setFill(Color.web("#9A3412"));
                gc.fillRect(x, y + 8, w, 24);
                gc.fillRect(x, y + 40, w, 24);
                gc.setFill(Color.web("#F8FAFC"));
                gc.fillRect(x, y + 32, w, 4);
                gc.fillRect(x, y + 64, w, 4);
            } else if ("cantin_d3".equals(roomId)) {
                gc.setFill(Color.web("#F59E0B"));
                gc.fillRect(x, y, w, 8);
                gc.setFill(Color.web("#78350F"));
                gc.fillRect(x, y + 8, w, h - 8);
                gc.setFill(Color.web("#92400E"));
                for (int tx = x; tx < x + w; tx += 64) {
                    gc.fillRect(tx + 4, y + 12, 56, 24);
                    gc.fillRect(tx + 20, y + 44, 56, 24);
                }
            } else {
                gc.setFill(Color.web("#CBD5E1"));
                gc.fillRect(x, y, w, 8);
                gc.setFill(Color.web("#64748B"));
                gc.fillRect(x, y + 8, w, h - 8);
                for (int tx = x; tx < x + w; tx += 48) {
                    gc.setFill(Color.web("#475569"));
                    gc.fillRect(tx, y + 8, 4, h - 8);
                    gc.setFill(Color.web("#94A3B8"));
                    gc.fillRect(tx + 8, y + 16, 16, 4);
                    gc.fillRect(tx + 24, y + 44, 16, 4);
                }
                gc.setFill(Color.web("#475569"));
                gc.fillRect(x, y + 36, w, 4);
                gc.fillRect(x, y + 68, w, 4);
            }
        } else {
            gc.setFill(Color.rgb(15, 23, 42, 0.35));
            gc.fillRect(x + 4, y + 4, w, h);
            gc.setFill(Color.web("#0F172A"));
            gc.fillRect(x, y, w, h);
            gc.setFill(Color.web("#334155"));
            gc.fillRect(x + 4, y + 4, w - 8, h - 8);
            gc.setFill(Color.web("#DC2626"));
            gc.fillRect(x + 4, y + 4, w - 8, 8);
            gc.setFill(Color.web("#FCA5A5"));
            gc.fillRect(x + 4, y + 4, w - 8, 4);
            gc.setFill(Color.web("#94A3B8"));
            gc.fillRect(x + 8, y + 16, 4, 4);
            gc.fillRect(x + w - 12, y + 16, 4, 4);
        }
    }
}
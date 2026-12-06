package org.example.hustler.graphics;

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

    public static void renderCantinD3Scene(GraphicsContext gc, double animTime) {
        drawMapBackground(gc, "cantin_d3", false);
    }

    public static void renderParabolGateScene(GraphicsContext gc, double centerX, double groundY,
                                              double width, double height, double animTime, boolean nightMode) {
        drawMapBackground(gc, "cong_parabol", nightMode);
    }

    public static void renderTaQuangBuuScene(GraphicsContext gc, double animTime) {
        drawMapBackground(gc, "thu_vien_tqb", false);
    }

    public static void renderStadiumScene(GraphicsContext gc, double animTime) {
        drawMapBackground(gc, "stadium_hust", false);
    }

    public static void renderToaNhaB1Scene(GraphicsContext gc, double animTime) {
        drawMapBackground(gc, "toa_nha_b1", false);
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

        gc.setFill(Color.web("#93C5FD"));
        gc.fillRect(0, 260, fullW, 360);
        gc.setTextAlign(TextAlignment.RIGHT);
        gc.setFill(Color.rgb(15, 23, 42, 0.85));
        gc.fillRoundRect(730, 24, 526, 46, 10, 10);
        gc.setFill(Color.web("#FACC15"));
        gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, 13));
        gc.fillText("Chưa tìm thấy ảnh: src/main/resources/images/maps/" + mapKey + ".png", 1240, 52);
    }

    private static Image getMapImage(String mapKey) {
        if (SCENE_CACHE.containsKey(mapKey)) {
            return SCENE_CACHE.get(mapKey);
        }

        String[] extensions = {".png", ".webp", ".jpg", ".jpeg"};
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
        Image fxImg = new Image(new ByteArrayInputStream(bytes));
        if (!fxImg.isError() && fxImg.getWidth() > 0 && fxImg.getHeight() > 0) {
            return fxImg;
        }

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
}
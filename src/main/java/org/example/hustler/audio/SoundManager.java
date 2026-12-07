package org.example.hustler.audio;

import javafx.application.Platform;
import javafx.scene.media.AudioClip;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;

import java.net.URL;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Quản lý tập trung toàn bộ hệ thống âm thanh (BGM & SFX) của trò chơi HUSTler.
 * <p>
 * Áp dụng:
 * <ul>
 *     <li><b>Singleton Pattern</b>: Đảm bảo chỉ có một bộ điều phối âm thanh duy nhất trên toàn game.</li>
 *     <li><b>Defensive Programming</b>: Tự động xử lý an toàn khi thiếu file tài nguyên hoặc chạy trong
 *     môi trường headless (Unit Test / Linux thiếu codec), tuyệt đối không làm sập game.</li>
 * </ul>
 */
public final class SoundManager {

    private static final String BGM_DIR = "/audio/bgm/";
    private static final String SFX_DIR = "/audio/sfx/";
    private static final String[] BGM_EXTENSIONS = {".mp3", ".wav"};
    private static final String[] SFX_EXTENSIONS = {".wav", ".mp3"};

    private final Map<String, AudioClip> sfxCache = new ConcurrentHashMap<>();
    private final Map<String, Double> timedSfxRemaining = new ConcurrentHashMap<>();
    private final Set<String> missingResources = ConcurrentHashMap.newKeySet();

    private MediaPlayer currentBgmPlayer;
    private String currentBgmKey;

    private double masterVolume = 0.8;
    private double bgmVolume = 1.0;
    private double sfxVolume = 1.0;
    private boolean muted = false;
    private boolean bgmMuted = false;

    private SoundManager() {
    }

    private static final class Holder {
        private static final SoundManager INSTANCE = new SoundManager();
    }

    public static SoundManager getInstance() {
        return Holder.INSTANCE;
    }

    /**
     * Phát nhạc nền (BGM) lặp vô tận. Nếu bài hát đang phát trùng với {@code trackName},
     * hệ thống sẽ giữ nguyên mà không khởi động lại từ đầu.
     *
     * @param trackName tên file hoặc key trong {@code /audio/bgm/} (ví dụ: {@code "bgm_menu"})
     * @return {@code true} nếu phát thành công, {@code false} nếu thiếu file hoặc môi trường không hỗ trợ
     */
    public synchronized boolean playBgm(String trackName) {
        if (trackName == null || trackName.isBlank()) {
            return false;
        }
        String key = normalizeKey(trackName);
        if (key.equals(currentBgmKey) && currentBgmPlayer != null) {
            applyBgmVolume();
            if (currentBgmPlayer.getStatus() != MediaPlayer.Status.PLAYING) {
                try {
                    currentBgmPlayer.play();
                } catch (Throwable ignored) {
                    return false;
                }
            }
            return true;
        }

        stopBgm();

        URL url = resolveResourceUrl(BGM_DIR, key, BGM_EXTENSIONS);
        if (url == null) {
            logMissingOnce(BGM_DIR + key);
            return false;
        }
        if (!isJavaFxToolkitReady()) {
            return false;
        }

        try {
            Media media = new Media(url.toExternalForm());
            MediaPlayer player = new MediaPlayer(media);
            player.setCycleCount(MediaPlayer.INDEFINITE);
            player.setVolume(getEffectiveBgmVolume());
            player.setOnError(() -> System.err.println(
                    "[SoundManager] Lỗi phát BGM '" + key + "': " + player.getError()));
            player.play();

            currentBgmPlayer = player;
            currentBgmKey = key;
            return true;
        } catch (Throwable t) {
            System.err.println("[SoundManager] Không thể khởi tạo BGM '" + key + "': " + t.getMessage());
            return false;
        }
    }

    private static boolean isJavaFxToolkitReady() {
        try {
            Platform.runLater(() -> { });
            return true;
        } catch (IllegalStateException e) {
            return false;
        }
    }

    public synchronized void stopBgm() {
        if (currentBgmPlayer != null) {
            try {
                currentBgmPlayer.stop();
                currentBgmPlayer.dispose();
            } catch (Throwable ignored) {
            }
            currentBgmPlayer = null;
            currentBgmKey = null;
        }
    }

    public synchronized void pauseBgm() {
        if (currentBgmPlayer != null) {
            try {
                currentBgmPlayer.pause();
            } catch (Throwable ignored) {
            }
        }
    }

    public synchronized void resumeBgm() {
        if (currentBgmPlayer != null) {
            try {
                applyBgmVolume();
                currentBgmPlayer.play();
            } catch (Throwable ignored) {
            }
        }
    }

    public synchronized String getCurrentBgmKey() {
        return currentBgmKey;
    }

    /**
     * Phát hiệu ứng âm thanh (SFX) bằng {@link AudioClip} — nhẹ, độ trễ thấp,
     * hỗ trợ phát chồng nhiều hiệu ứng cùng lúc.
     *
     * @param sfxName tên file hoặc key trong {@code /audio/sfx/} (ví dụ: {@code "sfx_punch_normal"})
     * @return {@code true} nếu phát thành công, {@code false} nếu thiếu file hoặc lỗi phát
     */
    public boolean playSfx(String sfxName) {
        return playSfx(sfxName, 1.0);
    }

    public boolean playSfx(String sfxName, double volumeScale) {
        if (sfxName == null || sfxName.isBlank()) {
            return false;
        }
        String key = normalizeKey(sfxName);
        AudioClip clip = loadSfx(key);
        if (clip == null) {
            return false;
        }
        double effectiveVol = muted ? 0.0 : clamp01(masterVolume * sfxVolume * clamp01(volumeScale));
        if (effectiveVol <= 0.0) {
            return true;
        }
        try {
            clip.setCycleCount(1);
            clip.play(effectiveVol);
            return true;
        } catch (Throwable t) {
            System.err.println("[SoundManager] Không thể phát SFX '" + key + "': " + t.getMessage());
            return false;
        }
    }

    /**
     * Phát hiệu ứng âm thanh trong đúng khoảng thời gian {@code durationSeconds} của chiêu thức;
     * khi hết thời gian (được cập nhật qua {@link #update(double)}), âm thanh sẽ tự động ngắt ngay lập tức.
     *
     * @param sfxName         tên file hoặc key SFX
     * @param durationSeconds thời lượng chiêu thức (giây)
     * @return {@code true} nếu đã bắt đầu phát thành công
     */
    public boolean playSfxForDuration(String sfxName, double durationSeconds) {
        if (sfxName == null || sfxName.isBlank() || durationSeconds <= 0.0) {
            return false;
        }
        String key = normalizeKey(sfxName);
        stopSfx(key);
        boolean started = playSfx(key);
        if (started) {
            timedSfxRemaining.put(key, durationSeconds);
        }
        return started;
    }

    /**
     * Phát SFX lặp liên tục cho các chiêu duy trì trạng thái (ví dụ: giữ Khiên năng lượng {@code S}).
     * Gọi {@link #stopSfx(String)} ngay khi kết thúc trạng thái để ngắt âm thanh.
     */
    public boolean playSfxLoop(String sfxName) {
        if (sfxName == null || sfxName.isBlank()) {
            return false;
        }
        String key = normalizeKey(sfxName);
        AudioClip clip = loadSfx(key);
        if (clip == null) {
            return false;
        }
        timedSfxRemaining.remove(key);
        double effectiveVol = getEffectiveSfxVolume();
        try {
            clip.stop();
            clip.setCycleCount(AudioClip.INDEFINITE);
            if (effectiveVol > 0.0) {
                clip.play(effectiveVol);
            }
            return true;
        } catch (Throwable t) {
            System.err.println("[SoundManager] Không thể phát lặp SFX '" + key + "': " + t.getMessage());
            return false;
        }
    }

    /**
     * Ngắt ngay lập tức một hiệu ứng âm thanh đang phát (dùng khi chiêu thức kết thúc hoặc bị hủy).
     */
    public void stopSfx(String sfxName) {
        if (sfxName == null || sfxName.isBlank()) {
            return;
        }
        String key = normalizeKey(sfxName);
        timedSfxRemaining.remove(key);
        AudioClip clip = sfxCache.get(key);
        if (clip != null) {
            try {
                clip.stop();
            } catch (Throwable ignored) {
            }
        }
    }

    /**
     * Ngắt toàn bộ SFX đang phát (ví dụ khi tạm dừng game hoặc đổi phòng).
     */
    public void stopAllSfx() {
        timedSfxRemaining.clear();
        for (AudioClip clip : sfxCache.values()) {
            try {
                clip.stop();
            } catch (Throwable ignored) {
            }
        }
    }

    /**
     * Cập nhật bộ đếm thời gian cho các SFX phát theo thời lượng chiêu thức ({@link #playSfxForDuration}).
     * Nên gọi mỗi frame trong vòng lặp game ({@code AnimationTimer}).
     */
    public void update(double deltaTime) {
        if (deltaTime <= 0.0 || timedSfxRemaining.isEmpty()) {
            return;
        }
        for (Map.Entry<String, Double> entry : timedSfxRemaining.entrySet()) {
            double remaining = entry.getValue() - deltaTime;
            if (remaining <= 0.0) {
                stopSfx(entry.getKey());
            } else {
                entry.setValue(remaining);
            }
        }
    }

    public int getActiveTimedSfxCount() {
        return timedSfxRemaining.size();
    }

    /**
     * Nạp sẵn danh sách SFX vào bộ đệm để tránh khựng hình trong lần phát đầu tiên.
     */
    public void preloadSfx(String... sfxNames) {
        if (sfxNames == null) return;
        for (String name : sfxNames) {
            if (name != null && !name.isBlank()) {
                loadSfx(normalizeKey(name));
            }
        }
    }

    private AudioClip loadSfx(String key) {
        AudioClip cached = sfxCache.get(key);
        if (cached != null) {
            return cached;
        }
        if (missingResources.contains(SFX_DIR + key)) {
            return null;
        }

        URL url = resolveResourceUrl(SFX_DIR, key, SFX_EXTENSIONS);
        if (url == null) {
            logMissingOnce(SFX_DIR + key);
            return null;
        }

        try {
            AudioClip clip = new AudioClip(url.toExternalForm());
            sfxCache.put(key, clip);
            return clip;
        } catch (Throwable t) {
            System.err.println("[SoundManager] Không thể nạp SFX '" + key + "': " + t.getMessage());
            return null;
        }
    }

    public boolean hasBgmResource(String trackName) {
        if (trackName == null || trackName.isBlank()) return false;
        return resolveResourceUrl(BGM_DIR, normalizeKey(trackName), BGM_EXTENSIONS) != null;
    }

    public boolean hasSfxResource(String sfxName) {
        if (sfxName == null || sfxName.isBlank()) return false;
        return resolveResourceUrl(SFX_DIR, normalizeKey(sfxName), SFX_EXTENSIONS) != null;
    }

    // === Quản lý âm lượng (tương thích trực tiếp với thanh 0-100% của Menu/Pause) ===

    public double getMasterVolume() {
        return masterVolume;
    }

    public void setMasterVolume(double volume) {
        this.masterVolume = clamp01(volume);
        applyBgmVolume();
    }

    public int getVolumePercent() {
        return (int) Math.round(masterVolume * 100.0);
    }

    public void setVolumePercent(int percent) {
        int clamped = Math.max(0, Math.min(100, percent));
        setMasterVolume(clamped / 100.0);
    }

    public double getBgmVolume() {
        return bgmVolume;
    }

    public void setBgmVolume(double volume) {
        this.bgmVolume = clamp01(volume);
        applyBgmVolume();
    }

    public double getSfxVolume() {
        return sfxVolume;
    }

    public void setSfxVolume(double volume) {
        this.sfxVolume = clamp01(volume);
    }

    public boolean isMuted() {
        return muted;
    }

    public void setMuted(boolean muted) {
        this.muted = muted;
        applyBgmVolume();
    }

    public void toggleMute() {
        setMuted(!muted);
    }

    public boolean isBgmMuted() {
        return bgmMuted;
    }

    public void setBgmMuted(boolean bgmMuted) {
        this.bgmMuted = bgmMuted;
        applyBgmVolume();
    }

    public void toggleBgmMute() {
        setBgmMuted(!bgmMuted);
    }

    public double getEffectiveBgmVolume() {
        return (muted || bgmMuted) ? 0.0 : clamp01(masterVolume * bgmVolume);
    }

    public double getEffectiveSfxVolume() {
        return muted ? 0.0 : clamp01(masterVolume * sfxVolume);
    }

    public int getCachedSfxCount() {
        return sfxCache.size();
    }

    public synchronized void clearCache() {
        stopAllSfx();
        sfxCache.clear();
        missingResources.clear();
    }

    public synchronized void dispose() {
        stopBgm();
        clearCache();
    }

    private synchronized void applyBgmVolume() {
        if (currentBgmPlayer != null) {
            try {
                currentBgmPlayer.setVolume(getEffectiveBgmVolume());
            } catch (Throwable ignored) {
            }
        }
    }

    private URL resolveResourceUrl(String defaultDir, String key, String[] extensions) {
        // Nếu người dùng truyền sẵn đường dẫn tuyệt đối trong classpath (vd: "/audio/sfx/sfx_kick.mp3")
        if (key.startsWith("/")) {
            return SoundManager.class.getResource(key);
        }
        // Nếu key đã có đuôi mở rộng (vd: "bgm_menu.mp3")
        if (key.contains(".")) {
            return SoundManager.class.getResource(defaultDir + key);
        }
        for (String ext : extensions) {
            URL url = SoundManager.class.getResource(defaultDir + key + ext);
            if (url != null) {
                return url;
            }
        }
        return null;
    }

    private String normalizeKey(String raw) {
        return raw.trim().replace('\\', '/');
    }

    private void logMissingOnce(String resourceId) {
        if (missingResources.add(resourceId)) {
            System.err.println("[SoundManager] Không tìm thấy tài nguyên âm thanh: " + resourceId
                    + " (bỏ qua an toàn, không làm sập game)");
        }
    }

    private static double clamp01(double value) {
        if (Double.isNaN(value)) return 0.0;
        return Math.max(0.0, Math.min(1.0, value));
    }
}

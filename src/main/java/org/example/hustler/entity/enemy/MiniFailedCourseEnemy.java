package org.example.hustler.entity.enemy;

/**
 * Bản thể nhỏ sinh ra khi Quái "Trượt Môn" ({@link FailedCourseEnemy}) phân thân ở ngưỡng máu {@code <= 50%}.
 * Kế thừa trực tiếp {@link FailedCourseEnemy} với tỉ lệ scale nhỏ hơn (0.65),
 * máu & sát thương bằng một nửa bản gốc, và không thể phân thân thêm lần nữa ({@code canSplit = false}).
 */
public class MiniFailedCourseEnemy extends FailedCourseEnemy {

    public static final double MINI_SCALE = 0.65;

    public MiniFailedCourseEnemy(double x, double y) {
        this(x, y, DEFAULT_MAX_HEALTH * 0.5, DEFAULT_DAMAGE * 0.5, DEFAULT_SPEED * 1.15);
    }

    public MiniFailedCourseEnemy(double x, double y, double maxHealth, double damage, double speed) {
        super(x, y, maxHealth, damage, speed, MINI_SCALE, false);
    }
}

package org.example.hustler.combat;

/**
 * Interface trừu tượng hóa các thực thể có khả năng tham gia chiến đấu,
 * có thể nhận sát thương và có trạng thái bất tử tạm thời (i-frames).
 */
public interface Combatable {

    /**
     * Nhận lượng sát thương và bị đẩy lùi bởi lực knockback.
     *
     * @param incomingDamage Lượng sát thương thô trước khi trừ phòng thủ
     * @param knockbackX     Vận tốc đẩy lùi theo trục X
     * @param knockbackY     Vận tốc đẩy lùi theo trục Y
     * @return Lượng sát thương thực tế mà thực thể phải gánh chịu (sau khi trừ phòng thủ/khiên đỡ)
     */
    double takeDamage(double incomingDamage, double knockbackX, double knockbackY);

    /**
     * Kiểm tra thực thể hiện tại có đang trong trạng thái bất tử tạm thời (i-frames) không.
     */
    boolean isInvincible();

    /**
     * Lấy vùng va chạm cơ thể của thực thể.
     */
    Hitbox getHitbox();

    /**
     * Kiểm tra thực thể còn sống hay không.
     */
    boolean isAlive();

    /**
     * Lấy lượng máu hiện tại của thực thể.
     */
    double getHp();

    /**
     * Lấy lượng máu tối đa của thực thể.
     */
    double getMaxHp();

    /**
     * Áp dụng hiệu ứng làm chậm tốc độ di chuyển (Slow).
     *
     * @param duration   Thời gian duy trì làm chậm (giây)
     * @param slowFactor Hệ số làm chậm (ví dụ 0.5 là giảm 50% tốc độ)
     */
    default void applySlow(double duration, double slowFactor) {
    }

    /**
     * Áp dụng hiệu ứng làm choáng (Stun), ngưng trệ hành vi trong khoảng thời gian.
     *
     * @param duration Thời gian bị choáng (giây)
     */
    default void applyStun(double duration) {
    }

    /**
     * Kiểm tra thực thể có đang bị làm chậm không.
     */
    default boolean isSlowed() {
        return false;
    }

    /**
     * Kiểm tra thực thể có đang bị làm choáng không.
     */
    default boolean isStunned() {
        return false;
    }
}

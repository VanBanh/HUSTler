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
}

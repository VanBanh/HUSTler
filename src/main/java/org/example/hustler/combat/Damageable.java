package org.example.hustler.combat;

/**
 * Interface cho các thực thể có thể nhận sát thương trong hệ thống chiến đấu.
 */
public interface Damageable {
    /**
     * Nhận một lượng sát thương.
     *
     * @param amount Lượng sát thương nhận vào.
     */
    void takeDamage(double amount);

    /**
     * Kiểm tra thực thể đã bị tiêu diệt hay chưa.
     *
     * @return true nếu máu <= 0 hoặc đã chết.
     */
    boolean isDead();

    double getHealth();

    double getMaxHealth();
}

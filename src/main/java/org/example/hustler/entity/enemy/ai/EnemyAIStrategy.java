package org.example.hustler.entity.enemy.ai;

import org.example.hustler.entity.Player;
import org.example.hustler.entity.enemy.Enemy;

/**
 * Interface Strategy Pattern điều khiển hành vi di chuyển và tấn công của Quái vật / Boss.
 * Giúp tách rời thuật toán AI khỏi lớp thực thể {@link Enemy} và cho phép hoán đổi
 * chiến thuật linh hoạt tại runtime (ví dụ: Boss môn học chuyển Phase).
 */
public interface EnemyAIStrategy {

    /**
     * Thực thi bước cập nhật AI cho quái vật trong khung hình hiện tại.
     *
     * @param enemy     Thực thể quái vật hoặc Boss đang sở hữu chiến thuật này.
     * @param target    Mục tiêu người chơi (có thể null trong một số ngữ cảnh kiểm thử).
     * @param deltaTime Thời gian trôi qua giữa 2 khung hình (giây).
     */
    void execute(Enemy enemy, Player target, double deltaTime);

    /**
     * Tương thích với tên gọi {@code update} nếu module bên ngoài gọi theo quy ước update.
     */
    default void update(Enemy enemy, Player target, double deltaTime) {
        execute(enemy, target, deltaTime);
    }
}

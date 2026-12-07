package org.example.hustler.world;

/**
 * Hướng chuyển cảnh giữa các phòng trên Đồ thị Bản đồ (World Graph).
 */
public enum Direction {
    LEFT,
    RIGHT,
    UP,
    DOWN;

    /**
     * Lấy hướng đối diện tương ứng khi người chơi bước qua cổng sang phòng mới.
     * Ví dụ: Đi ra mép PHẢI của phòng hiện tại -> Xuất hiện ở mép TRÁI của phòng kế tiếp.
     */
    public Direction getOpposite() {
        return switch (this) {
            case LEFT -> RIGHT;
            case RIGHT -> LEFT;
            case UP -> DOWN;
            case DOWN -> UP;
        };
    }
}

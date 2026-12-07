package org.example.hustler.world;

/**
 * 4 hướng cổng ranh giới (Edge / Trigger Zone) ở mép phòng phục vụ Screen-to-Screen Transition.
 */
public enum EdgeDirection {
    LEFT,
    RIGHT,
    UP,
    DOWN;

    public EdgeDirection opposite() {
        return switch (this) {
            case LEFT -> RIGHT;
            case RIGHT -> LEFT;
            case UP -> DOWN;
            case DOWN -> UP;
        };
    }
}

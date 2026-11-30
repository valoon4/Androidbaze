package com.valoon4.yunotower;

/** Pure simulation: ten attackers, one capsule lost per arrival. */
final class LevelOne {
    static final int COUNT = 10;
    static final float SPAWN_INTERVAL = 1f;
    static final float TRAVEL_TIME = 16f;
    private float elapsed;
    private int lost;

    void advance(float seconds) {
        if (gameOver() || seconds <= 0f) return;
        elapsed = Math.min(TRAVEL_TIME + (COUNT - 1) * SPAWN_INTERVAL, elapsed + seconds);
        lost = 0;
        for (int i = 0; i < COUNT; i++) {
            if (elapsed >= i * SPAWN_INTERVAL + TRAVEL_TIME) lost++;
        }
    }

    int capsules() { return COUNT - lost; }
    boolean gameOver() { return lost == COUNT; }
    int spawned() { return Math.min(COUNT, 1 + (int)(elapsed / SPAWN_INTERVAL)); }
    float position(int index) {
        return (elapsed - index * SPAWN_INTERVAL) / TRAVEL_TIME;
    }
}

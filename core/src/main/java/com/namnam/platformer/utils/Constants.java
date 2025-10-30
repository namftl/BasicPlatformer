package com.namnam.platformer.utils;

public class Constants {
    // World
    public static final float WORLD_WIDTH = 24f;
    public static final float WORLD_HEIGHT = 16f;
    public static final float TILE_SIZE = 1f;

    // Player physics
    public static final float GRAVITY = -30f;              // Increased gravity for snappier feel
    public static final float MAX_VELOCITY_Y = -20f;       // Terminal velocity
    public static final float JUMP_VELOCITY = 15f;         // Full jump strength (half screen)
    public static final float JUMP_CUT_MULTIPLIER = 0.4f;  // 👈 NEW: How much to cut jump when released
    public static final float MOVE_SPEED = 5f;
    public static final float GROUND_DAMPING = 0.87f;
    public static final float AIR_DAMPING = 0.97f;
    public static final float ACCELERATION = 30f;

    // Player size
    public static final float PLAYER_WIDTH = 0.8f;
    public static final float PLAYER_HEIGHT = 1.8f;

    // Jump tweaks
    public static final float COYOTE_TIME = 0.15f;
    public static final float JUMP_BUFFER = 0.1f;
}

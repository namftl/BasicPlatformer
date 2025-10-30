package com.namnam.platformer.world;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.math.Rectangle;
import com.namnam.platformer.entities.Player;
import com.namnam.platformer.utils.Constants;

public class GameWorld {
    private Player player;
    private Level level;
    private int currentLevel;

    public GameWorld() {
        currentLevel = 1;
        level = new Level(currentLevel);
        player = new Player(3, 5);  // Start position
    }

    public void update(float delta) {
        // Apply gravity
        player.applyGravity(delta);

        // Update player
        player.update(delta);

        // Handle collisions
        handleCollisions();

        // 👈 NEW: Check for level transitions
        checkLevelTransitions();

        // Update player state
        player.updateState();
    }

    private void handleCollisions() {
        Rectangle playerBounds = player.getBounds();

        // Check ground collision
        boolean grounded = false;

        // Get tiles around player
        int startX = (int) (playerBounds.x - 1);
        int endX = (int) (playerBounds.x + playerBounds.width + 1);
        int startY = (int) (playerBounds.y - 1);
        int endY = (int) (playerBounds.y + playerBounds.height + 1);

        for (int x = startX; x <= endX; x++) {
            for (int y = startY; y <= endY; y++) {
                if (level.isSolid(x, y)) {
                    Rectangle tileBounds = new Rectangle(x, y, 1, 1);

                    if (playerBounds.overlaps(tileBounds)) {
                        // Collision! Resolve it
                        resolveCollision(playerBounds, tileBounds);

                        // Check if grounded
                        if (player.velocity.y <= 0 &&
                            playerBounds.y >= tileBounds.y + tileBounds.height - 0.1f) {
                            grounded = true;
                        }
                    }
                }
            }
        }

        player.setGrounded(grounded);
    }

    private void resolveCollision(Rectangle player, Rectangle tile) {
        float overlapX = Math.min(
            player.x + player.width - tile.x,
            tile.x + tile.width - player.x
        );

        float overlapY = Math.min(
            player.y + player.height - tile.y,
            tile.y + tile.height - player.y
        );

        // Resolve along smallest overlap
        if (overlapX < overlapY) {
            // Horizontal collision
            if (player.x < tile.x) {
                player.x -= overlapX;
                this.player.velocity.x = 0;
            } else {
                player.x += overlapX;
                this.player.velocity.x = 0;
            }
        } else {
            // Vertical collision
            if (player.y < tile.y) {
                player.y -= overlapY;
                this.player.velocity.y = 0;
            } else {
                player.y += overlapY;
                this.player.velocity.y = 0;
            }
        }

        this.player.position.set(player.x, player.y);
    }

    // 👈 NEW METHOD: Check if player reached the edge of the level
    private void checkLevelTransitions() {
        // Check if player went off the right edge
        if (player.position.x > level.getWidth()) {
            nextLevel();
            player.position.x = 1;  // Start from left side of new level
            player.velocity.x = 0;
            Gdx.app.log("GameWorld", "Transitioned to next level (right exit)");
        }

        // Check if player went off the left edge
        if (player.position.x + Constants.PLAYER_WIDTH < 0) {
            previousLevel();
            player.position.x = level.getWidth() - Constants.PLAYER_WIDTH - 1;  // Start from right side
            player.velocity.x = 0;
            Gdx.app.log("GameWorld", "Transitioned to previous level (left exit)");
        }
    }

    public void nextLevel() {
        currentLevel++;
        if (currentLevel > 4) {
            currentLevel = 1;  // Loop back to level 1
            Gdx.app.log("GameWorld", "Looping back to level 1");
        }
        level = new Level(currentLevel);
        Gdx.app.log("GameWorld", "Loaded level " + currentLevel);
    }

    // 👈 NEW METHOD: Go to previous level
    public void previousLevel() {
        currentLevel--;
        if (currentLevel < 1) {
            currentLevel = 4;  // Loop to level 4
            Gdx.app.log("GameWorld", "Looping back to level 4");
        }
        level = new Level(currentLevel);
        Gdx.app.log("GameWorld", "Loaded level " + currentLevel);
    }

    public Player getPlayer() { return player; }
    public Level getLevel() { return level; }
    public int getCurrentLevel() { return currentLevel; }  // 👈 NEW: Get current level number
}

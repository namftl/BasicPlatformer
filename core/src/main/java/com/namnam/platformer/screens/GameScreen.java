package com.namnam.platformer.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.namnam.platformer.entities.Player;
import com.namnam.platformer.utils.Constants;
import com.namnam.platformer.world.GameWorld;
import com.namnam.platformer.world.Level;

public class GameScreen implements Screen {
    private GameWorld world;
    private OrthographicCamera camera;
    private Viewport viewport;
    private SpriteBatch batch;
    private Texture whitePixel;

    public GameScreen() {
        // Create game world
        world = new GameWorld();

        // Setup camera
        camera = new OrthographicCamera();
        viewport = new FitViewport(Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT, camera);

        // For drawing
        batch = new SpriteBatch();

        // Create a white pixel texture for drawing rectangles
        Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmap.setColor(Color.WHITE);
        pixmap.fill();
        whitePixel = new Texture(pixmap);
        pixmap.dispose();

        Gdx.app.log("GameScreen", "Game created!");
    }

    @Override
    public void show() {
        Gdx.app.log("GameScreen", "Starting game");
    }

    @Override
    public void render(float delta) {
        // Update
        handleInput(delta);
        world.update(delta);
        updateCamera();

        // Draw
        clearScreen();
        drawWorld();
        drawUI();
    }

    private void handleInput(float delta) {
        Player player = world.getPlayer();

        boolean leftPressed = Gdx.input.isKeyPressed(Input.Keys.LEFT) ||
            Gdx.input.isKeyPressed(Input.Keys.A);
        boolean rightPressed = Gdx.input.isKeyPressed(Input.Keys.RIGHT) ||
            Gdx.input.isKeyPressed(Input.Keys.D);
        boolean jumpPressed = Gdx.input.isKeyPressed(Input.Keys.SPACE) ||
            Gdx.input.isKeyPressed(Input.Keys.W) ||
            Gdx.input.isKeyPressed(Input.Keys.UP);

        // Movement
        if (leftPressed) {
            player.moveLeft(delta);
        } else if (rightPressed) {
            player.moveRight(delta);
        } else {
            player.stopMoving(delta);
        }

        // Jump - call jump() while button is held
        if (jumpPressed) {
            player.jump();
        } else {
            // 👈 NEW: When jump button is released, cut the jump
            player.jumpReleased();
        }

        // Next level (for testing)
        if (Gdx.input.isKeyJustPressed(Input.Keys.N)) {
            world.nextLevel();
        }

        // Reset level
        if (Gdx.input.isKeyJustPressed(Input.Keys.R)) {
            world = new GameWorld();
        }
    }

    private void updateCamera() {
        Player player = world.getPlayer();
        Level level = world.getLevel();

        // Camera follows player horizontally
        float targetX = player.position.x;

        // Keep camera within level bounds (but allow player to reach edges)
        float minX = Constants.WORLD_WIDTH / 2;
        float maxX = Math.max(level.getWidth() - Constants.WORLD_WIDTH / 2, minX);  // 👈 Fixed

        // Only clamp if level is wider than viewport
        if (level.getWidth() > Constants.WORLD_WIDTH) {
            targetX = MathUtils.clamp(targetX, minX, maxX);
        } else {
            // If level is smaller than viewport, center camera on level
            targetX = level.getWidth() / 2f;
        }

        // Smooth camera movement
        camera.position.x += (targetX - camera.position.x) * 0.1f;

        // Keep camera centered vertically
        camera.position.y = Constants.WORLD_HEIGHT / 2;

        camera.update();
    }

    private void clearScreen() {
        Gdx.gl.glClearColor(0.1f, 0.1f, 0.15f, 1);  // Dark blue background
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
    }

    private void drawWorld() {
        viewport.apply();
        batch.setProjectionMatrix(camera.combined);

        batch.begin();

        // Draw level tiles
        drawLevel();

        // Draw player
        drawPlayer();

        batch.end();
    }

    private void drawLevel() {
        Level level = world.getLevel();

        // Only draw tiles visible on screen
        int startX = Math.max(0, (int)(camera.position.x - Constants.WORLD_WIDTH / 2 - 1));
        int endX = Math.min(level.getWidth(), (int)(camera.position.x + Constants.WORLD_WIDTH / 2 + 1));
        int startY = Math.max(0, (int)(camera.position.y - Constants.WORLD_HEIGHT / 2 - 1));
        int endY = Math.min(level.getHeight(), (int)(camera.position.y + Constants.WORLD_HEIGHT / 2 + 1));

        for (int x = startX; x < endX; x++) {
            for (int y = startY; y < endY; y++) {
                if (level.isSolid(x, y)) {
                    // Draw tile with gradient effect
                    float brightness = 0.3f + (y * 0.02f);  // Darker at bottom
                    batch.setColor(brightness, brightness, brightness, 1);
                    batch.draw(whitePixel, x, y, Constants.TILE_SIZE, Constants.TILE_SIZE);
                }
            }
        }
    }

    private void drawPlayer() {
        Player player = world.getPlayer();

        // Color based on state
        Color playerColor;
        switch (player.state) {
            case JUMPING:
                playerColor = Color.GREEN;  // Green when jumping
                break;
            case FALLING:
                playerColor = Color.YELLOW; // Yellow when falling
                break;
            case WALKING:
                playerColor = Color.CYAN;   // Cyan when walking
                break;
            default:
                playerColor = Color.BLUE;   // Blue when idle
        }

        batch.setColor(playerColor);
        batch.draw(whitePixel,
            player.position.x,
            player.position.y,
            Constants.PLAYER_WIDTH,
            Constants.PLAYER_HEIGHT
        );

        // Draw direction indicator (small rectangle)
        batch.setColor(Color.WHITE);
        float indicatorX = player.facingRight ?
            player.position.x + Constants.PLAYER_WIDTH :
            player.position.x - 0.15f;
        batch.draw(whitePixel, indicatorX, player.position.y + Constants.PLAYER_HEIGHT / 2 - 0.05f, 0.15f, 0.1f);
    }

    private void drawUI() {
        // Draw UI in a separate batch with screen coordinates
        batch.setProjectionMatrix(viewport.getCamera().combined);
        batch.begin();

        // Draw level number in top-left corner
        Player player = world.getPlayer();
        int currentLevel = world.getCurrentLevel();

        // Draw a simple level indicator (colored squares)
        float uiX = camera.position.x - Constants.WORLD_WIDTH / 2 + 1;
        float uiY = camera.position.y + Constants.WORLD_HEIGHT / 2 - 1.5f;

        // Draw 4 squares representing the 4 levels
        for (int i = 1; i <= 4; i++) {
            if (i == currentLevel) {
                batch.setColor(Color.CYAN);  // Current level is bright
            } else {
                batch.setColor(0.3f, 0.3f, 0.3f, 1f);  // Other levels are dim
            }
            batch.draw(whitePixel, uiX + (i - 1) * 0.6f, uiY, 0.5f, 0.5f);
        }

        // Draw velocity bars for debugging (optional - remove later)
        float barX = camera.position.x - Constants.WORLD_WIDTH / 2 + 0.5f;
        float barY = camera.position.y + Constants.WORLD_HEIGHT / 2 - 2.5f;

        // X velocity bar
        batch.setColor(Color.RED);
        batch.draw(whitePixel, barX, barY,
            Math.abs(player.velocity.x) / Constants.MOVE_SPEED * 2, 0.1f);

        // Y velocity bar
        batch.setColor(Color.GREEN);
        batch.draw(whitePixel, barX, barY - 0.2f,
            Math.abs(player.velocity.y) / 15 * 2, 0.1f);

        // Grounded indicator
        if (player.grounded) {
            batch.setColor(Color.GREEN);
            batch.draw(whitePixel, barX + 0.2f, barY - 0.6f, 0.3f, 0.3f);
        }

        batch.end();

        // Reset color
        batch.setColor(Color.WHITE);
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
    }

    @Override
    public void pause() {}

    @Override
    public void resume() {}

    @Override
    public void hide() {}

    @Override
    public void dispose() {
        batch.dispose();
        whitePixel.dispose();
    }
}

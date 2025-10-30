package com.namnam.platformer.entities;

import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.namnam.platformer.utils.Constants;

public class Player {
    // State enum
    public enum State {
        IDLE, WALKING, RUNNING, JUMPING, FALLING
    }

    // Position and physics
    public Vector2 position;
    public Vector2 velocity;
    private Rectangle bounds;

    // State
    public State state;
    public boolean facingRight;
    public boolean grounded;
    private float stateTime;

    // Jump mechanics
    private float coyoteTimer;
    private float jumpBufferTimer;
    private boolean jumpReleased;  // 👈 NEW: Track if jump button was released

    public Player(float x, float y) {
        position = new Vector2(x, y);
        velocity = new Vector2(0, 0);
        bounds = new Rectangle(x, y, Constants.PLAYER_WIDTH, Constants.PLAYER_HEIGHT);

        state = State.IDLE;
        facingRight = true;
        grounded = false;
        stateTime = 0;
        coyoteTimer = 0;
        jumpBufferTimer = 0;
        jumpReleased = true;  // 👈 NEW
    }

    public void update(float delta) {
        stateTime += delta;

        // Update timers
        if (grounded) {
            coyoteTimer = Constants.COYOTE_TIME;
            jumpReleased = true;  // 👈 NEW: Reset when grounded
        } else {
            coyoteTimer -= delta;
        }

        jumpBufferTimer -= delta;

        // Update position
        position.add(velocity.x * delta, velocity.y * delta);
        bounds.setPosition(position);
    }

    public void moveLeft(float delta) {
        velocity.x -= Constants.ACCELERATION * delta;
        velocity.x = Math.max(velocity.x, -Constants.MOVE_SPEED);
        facingRight = false;
    }

    public void moveRight(float delta) {
        velocity.x += Constants.ACCELERATION * delta;
        velocity.x = Math.min(velocity.x, Constants.MOVE_SPEED);
        facingRight = true;
    }

    public void stopMoving(float delta) {
        float damping = grounded ? Constants.GROUND_DAMPING : Constants.AIR_DAMPING;
        velocity.x *= damping;

        if (Math.abs(velocity.x) < 0.1f) {
            velocity.x = 0;
        }
    }

    public void jump() {
        // Can jump if: grounded, or within coyote time, or had jump buffered
        if ((coyoteTimer > 0 || jumpBufferTimer > 0) && jumpReleased) {  // 👈 Added jumpReleased check
            velocity.y = Constants.JUMP_VELOCITY;
            grounded = false;
            coyoteTimer = 0;
            jumpBufferTimer = 0;
            jumpReleased = false;  // 👈 NEW: Mark that jump button is held
        } else if (!grounded) {
            jumpBufferTimer = Constants.JUMP_BUFFER;
        }
    }

    // 👈 NEW METHOD: Call this when jump button is released
    public void jumpReleased() {
        jumpReleased = true;

        // If moving upward, cut the jump short
        if (velocity.y > 0) {
            velocity.y *= Constants.JUMP_CUT_MULTIPLIER;
        }
    }

    public void applyGravity(float delta) {
        velocity.y += Constants.GRAVITY * delta;
        velocity.y = Math.max(velocity.y, Constants.MAX_VELOCITY_Y);
    }

    public void setGrounded(boolean grounded) {
        this.grounded = grounded;
    }

    public Rectangle getBounds() {
        return bounds;
    }

    public void updateState() {
        State previousState = state;

        if (velocity.y > 0.1f) {
            state = State.JUMPING;
        } else if (velocity.y < -0.1f) {
            state = State.FALLING;
        } else if (Math.abs(velocity.x) > 0.1f) {
            state = State.WALKING;
        } else {
            state = State.IDLE;
        }

        if (previousState != state) {
            stateTime = 0;
        }
    }
}

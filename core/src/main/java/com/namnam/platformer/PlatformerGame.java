package com.namnam.platformer;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.namnam.platformer.screens.GameScreen;

public class PlatformerGame extends Game {
    @Override
    public void create() {
        Gdx.app.log("PlatformerGame", "Creating game...");
        setScreen(new GameScreen());
        Gdx.app.log("PlatformerGame", "Screen set!");
    }

    @Override
    public void render() {
        super.render();  // 👈 CRITICAL - This calls the screen's render!
    }
}

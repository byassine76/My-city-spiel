package com.yassine.mycity;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

public class MyCityGame extends Game {
    public SpriteBatch batch;

    @Override
    public void create() {
        batch = new SpriteBatch();
        setScreen(new GameScreen(this)); // We'll build this next
    }

    @Override
    public void dispose() {
        batch.dispose();
        super.dispose();
    }
}

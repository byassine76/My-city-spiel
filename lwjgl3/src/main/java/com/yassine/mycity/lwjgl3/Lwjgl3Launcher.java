package com.yassine.mycity.lwjgl3;

import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;
import com.yassine.mycity.MyCityGame;

public class Lwjgl3Launcher {
    public static void main(String[] args) {
        Lwjgl3ApplicationConfiguration cfg = new Lwjgl3ApplicationConfiguration();
        cfg.setTitle("My City");
        cfg.setWindowedMode(1060, 760);
        cfg.useVsync(true);
        new Lwjgl3Application(new MyCityGame(), cfg);
    }
}

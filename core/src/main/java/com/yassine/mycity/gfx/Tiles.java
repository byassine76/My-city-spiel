package com.yassine.mycity.gfx;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.math.MathUtils;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;

/** Loads textures from assets/board/*.png when present; otherwise generates them. */
public class Tiles {
    public final int size;       // tile size in pixels
    public final Texture grass;
    public final Texture forest;
    public final Texture mountain;
    public final Texture river;
    public final Texture piece;      // building fill
    public final Texture pieceEdge;  // building border/edge

    public Tiles(int size) {
        this.size = size;

        grass     = loadOrGenerate("boardd/grass.png",     makeGrass(size));
        forest    = loadOrGenerate("board/forest.jpg",    makeForest(size));
        mountain  = loadOrGenerate("board/mountain.jpg",  makeMountain(size));
        river     = loadOrGenerate("boardd/river.jpg",     makeRiver(size));

        piece     = makePiece(size, new Color(0.70f, 0.85f, 1f, 1f));
        pieceEdge = makePieceEdge(size);
    }

    // ---------- image loading with fallback ----------
    private Texture loadOrGenerate(String path, Texture fallback) {
        try {
            FileHandle fh = Gdx.files.internal(path);
            if (fh.exists()) {
                Texture t = new Texture(fh);
                t.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
                Gdx.app.log("Tiles", "Loaded texture: " + path);
                return t;
            }
        } catch (Throwable ignored) { }
        Gdx.app.log("Tiles", "Using procedural texture for: " + path);
        return fallback;
    }

    // ---------- procedural generators (used only if PNG missing) ----------
    private Texture makeGrass(int s) {
        Pixmap pm = new Pixmap(s, s, Pixmap.Format.RGBA8888);
        pm.setColor(0.17f, 0.35f, 0.22f, 1f); pm.fill();
        for (int i = 0; i < s * 6; i++) {
            pm.setColor(0.20f + MathUtils.random(-0.02f, 0.02f),
                0.40f + MathUtils.random(-0.03f, 0.03f),
                0.25f + MathUtils.random(-0.02f, 0.02f),
                0.20f);
            pm.drawPixel(MathUtils.random(s - 1), MathUtils.random(s - 1));
        }
        return pixmapToTexture(pm);
    }

    private Texture makeForest(int s) {
        Pixmap pm = new Pixmap(s, s, Pixmap.Format.RGBA8888);
        pm.setColor(0.10f, 0.24f, 0.14f, 1f); pm.fill();
        int stripes = Math.max(4, s / 3);
        for (int i = 0; i < stripes; i++) {
            pm.setColor(0.09f, 0.28f, 0.16f, 0.25f);
            int x = Math.round(i * (s / (float) stripes));
            pm.drawLine(x, 0, x, s - 1);
        }
        for (int i = 0; i < s * 6; i++) {
            pm.setColor(0.12f, 0.30f, 0.18f, 0.20f);
            pm.drawPixel(MathUtils.random(s - 1), MathUtils.random(s - 1));
        }
        return pixmapToTexture(pm);
    }

    private Texture makeMountain(int s) {
        Pixmap pm = new Pixmap(s, s, Pixmap.Format.RGBA8888);
        pm.setColor(0.36f, 0.36f, 0.40f, 1f); pm.fill();
        for (int y = 0; y < s; y++) {
            float t = (float) y / (s - 1);
            pm.setColor(0.30f + 0.08f * t, 0.30f + 0.08f * t, 0.34f + 0.08f * t, 0.15f);
            pm.drawLine(0, y, s - 1, y);
        }
        for (int i = 0; i < s * 8; i++) {
            pm.setColor(0.55f, 0.55f, 0.60f, 0.25f);
            pm.drawPixel(MathUtils.random(s - 1), MathUtils.random(s - 1));
        }
        return pixmapToTexture(pm);
    }

    private Texture makeRiver(int s) {
        Pixmap pm = new Pixmap(s, s, Pixmap.Format.RGBA8888);
        for (int y = 0; y < s; y++) {
            float t = (float) y / (s - 1);
            pm.setColor(0.15f + 0.05f * t, 0.40f + 0.07f * t, 0.70f + 0.08f * t, 1f);
            pm.drawLine(0, y, s - 1, y);
        }
        pm.setColor(1f, 1f, 1f, 0.15f);
        for (int i = 0; i < s / 2; i++)
            pm.drawPixel(MathUtils.random(s - 1), MathUtils.random(s - 1));
        return pixmapToTexture(pm);
    }

    private Texture makePiece(int s, Color c) {
        Pixmap pm = new Pixmap(s, s, Pixmap.Format.RGBA8888);
        pm.setColor(c); pm.fill();
        pm.setColor(1f, 1f, 1f, 0.10f); pm.fillRectangle(0, s - 3, s, 3);
        pm.setColor(0f, 0f, 0f, 0.10f); pm.fillRectangle(0, 0, s, 3);
        return pixmapToTexture(pm);
    }

    private Texture makePieceEdge(int s) {
        Pixmap pm = new Pixmap(s, s, Pixmap.Format.RGBA8888);
        pm.setColor(0f, 0f, 0f, 0f); pm.fill();
        pm.setColor(0f, 0f, 0f, 0.5f);
        pm.drawRectangle(0, 0, s, s);
        return pixmapToTexture(pm);
    }

    private Texture pixmapToTexture(Pixmap pm) {
        Texture t = new Texture(pm);
        t.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        pm.dispose();
        return t;
    }

    public void dispose() {
        grass.dispose();
        forest.dispose();
        mountain.dispose();
        river.dispose();
        piece.dispose();
        pieceEdge.dispose();
    }
}

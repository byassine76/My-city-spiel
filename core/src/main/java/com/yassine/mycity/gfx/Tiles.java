package com.yassine.mycity.gfx;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.math.MathUtils;

public class Tiles {

    public final int size;
    public final Texture grass;
    public final Texture forest;
    public final Texture mountain;
    public final Texture river;
    public final Texture tree;
    public final Texture rock;

    // Farbige Gebäude-Texturen
    public final Texture pieceYellow;
    public final Texture pieceRed;
    public final Texture pieceBlue;
    public final Texture pieceEdge;

    public Tiles(int size) {
        this.size = size;

        grass = loadOrGenerate("board/grass.png", makeGrass(size));
        forest = loadOrGenerate("board/forest.png", makeForest(size));
        mountain = loadOrGenerate("board/mountain.png", makeMountain(size));
        river = loadOrGenerate("board/river.png", makeRiver(size));
        tree = loadOrGenerate("board/tree.png", makeTree(size));
        rock = loadOrGenerate("board/rock.png", makeRock(size));

        // Erstelle farbige Gebäude-Texturen
        pieceYellow = makePiece(size, new Color(1f, 0.9f, 0.2f, 1f));   // Gelb
        pieceRed = makePiece(size, new Color(1f, 0.3f, 0.3f, 1f));     // Rot
        pieceBlue = makePiece(size, new Color(0.3f, 0.6f, 1f, 1f));    // Blau
        pieceEdge = makePieceEdge(size);
    }

    private Texture loadOrGenerate(String internalPath, Pixmap fallback) {
        FileHandle fh = Gdx.files.internal(internalPath);
        if (fh.exists()) {
            return new Texture(fh);
        }
        Texture t = new Texture(fallback);
        fallback.dispose();
        return t;
    }

    private Pixmap makeGrass(int s) {
        Pixmap p = new Pixmap(s, s, Pixmap.Format.RGBA8888);
        p.setColor(new Color(0.17f, 0.33f, 0.22f, 1f));
        p.fill();
        for (int i = 0; i < s * 6; i++) {
            float a = MathUtils.random(0.05f, 0.12f);
            p.setColor(0.1f, 0.45f, 0.2f, a);
            p.drawPixel(MathUtils.random(s - 1), MathUtils.random(s - 1));
        }
        return p;
    }

    private Pixmap makeForest(int s) {
        Pixmap p = new Pixmap(s, s, Pixmap.Format.RGBA8888);
        p.setColor(new Color(0.08f, 0.20f, 0.10f, 1f));
        p.fill();
        for (int i = 0; i < s * 10; i++) {
            float a = MathUtils.random(0.05f, 0.16f);
            p.setColor(0.02f, 0.10f, 0.05f, a);
            p.drawPixel(MathUtils.random(s - 1), MathUtils.random(s - 1));
        }
        return p;
    }

    private Pixmap makeMountain(int s) {
        Pixmap p = new Pixmap(s, s, Pixmap.Format.RGBA8888);
        p.setColor(new Color(0.45f, 0.45f, 0.48f, 1f));
        p.fill();
        for (int i = 0; i < s * 10; i++) {
            float a = MathUtils.random(0.06f, 0.18f);
            float g = MathUtils.random(0.3f, 0.6f);
            p.setColor(g, g, g, a);
            p.drawPixel(MathUtils.random(s - 1), MathUtils.random(s - 1));
        }
        return p;
    }

    private Pixmap makeRiver(int s) {
        Pixmap p = new Pixmap(s, s, Pixmap.Format.RGBA8888);
        p.setColor(new Color(0.16f, 0.46f, 0.80f, 1f));
        p.fill();
        for (int i = 0; i < s * 8; i++) {
            float a = MathUtils.random(0.05f, 0.15f);
            p.setColor(0.75f, 0.90f, 1f, a);
            p.drawPixel(MathUtils.random(s - 1), MathUtils.random(s - 1));
        }
        return p;
    }

    private Pixmap makeTree(int s) {
        Pixmap p = new Pixmap(s, s, Pixmap.Format.RGBA8888);
        // Transparent background
        p.setColor(new Color(0f, 0f, 0f, 0f));
        p.fill();

        int cx = s / 2;
        int cy = s / 2;
        int trunkW = s / 8;
        int trunkH = s / 3;
        int crownR = s / 3;

        // Draw trunk (brown)
        p.setColor(new Color(0.35f, 0.25f, 0.15f, 1f));
        p.fillRectangle(cx - trunkW / 2, cy - trunkH / 2, trunkW, trunkH);

        // Draw crown (dark green, roughly circular)
        p.setColor(new Color(0.1f, 0.4f, 0.15f, 1f));
        for (int dy = -crownR; dy <= crownR; dy++) {
            for (int dx = -crownR; dx <= crownR; dx++) {
                if (dx * dx + dy * dy <= crownR * crownR) {
                    int px = cx + dx;
                    int py = cy + trunkH / 2 + dy;
                    if (px >= 0 && px < s && py >= 0 && py < s) {
                        p.drawPixel(px, py);
                    }
                }
            }
        }

        // Add some lighter green spots for texture
        p.setColor(new Color(0.15f, 0.5f, 0.2f, 0.7f));
        for (int i = 0; i < 20; i++) {
            int px = cx + MathUtils.random(-crownR / 2, crownR / 2);
            int py = cy + trunkH / 2 + MathUtils.random(-crownR / 2, crownR / 2);
            if (px >= 0 && px < s && py >= 0 && py < s) {
                p.drawPixel(px, py);
            }
        }

        return p;
    }

    private Pixmap makeRock(int s) {
        Pixmap p = new Pixmap(s, s, Pixmap.Format.RGBA8888);
        // Transparent background
        p.setColor(new Color(0f, 0f, 0f, 0f));
        p.fill();

        int cx = s / 2;
        int cy = s / 2;
        int rockSize = s / 3;

        // Draw rock as irregular grey shape
        p.setColor(new Color(0.5f, 0.5f, 0.52f, 1f));

        // Fill the rock shape (simplified filled polygon)
        for (int y = cy - rockSize / 2; y <= cy + rockSize / 2; y++) {
            for (int x = cx - rockSize / 2; x <= cx + rockSize / 2; x++) {
                // Simple circular approximation
                int dx = x - cx;
                int dy = y - cy;
                if (dx * dx + dy * dy <= rockSize * rockSize) {
                    if (x >= 0 && x < s && y >= 0 && y < s) {
                        p.drawPixel(x, y);
                    }
                }
            }
        }

        // Add darker spots for texture
        p.setColor(new Color(0.4f, 0.4f, 0.42f, 0.8f));
        for (int i = 0; i < 15; i++) {
            int px = cx + MathUtils.random(-rockSize / 2, rockSize / 2);
            int py = cy + MathUtils.random(-rockSize / 2, rockSize / 2);
            if (px >= 0 && px < s && py >= 0 && py < s) {
                p.drawPixel(px, py);
            }
        }

        // Add lighter highlight
        p.setColor(new Color(0.65f, 0.65f, 0.67f, 0.6f));
        for (int i = 0; i < 8; i++) {
            int px = cx + MathUtils.random(-rockSize / 3, rockSize / 3);
            int py = cy - rockSize / 4 + MathUtils.random(-2, 2);
            if (px >= 0 && px < s && py >= 0 && py < s) {
                p.drawPixel(px, py);
            }
        }

        return p;
    }

    private Texture makePiece(int s, Color base) {
        Pixmap p = new Pixmap(s, s, Pixmap.Format.RGBA8888);
        p.setColor(base);
        p.fill();
        Texture t = new Texture(p);
        p.dispose();
        return t;
    }

    private Texture makePieceEdge(int s) {
        Pixmap p = new Pixmap(s, s, Pixmap.Format.RGBA8888);
        p.setColor(new Color(0f, 0f, 0f, 0.35f));
        p.drawRectangle(0, 0, s, s);
        Texture t = new Texture(p);
        p.dispose();
        return t;
    }

    public void dispose() {
        grass.dispose();
        forest.dispose();
        mountain.dispose();
        river.dispose();
        tree.dispose();
        rock.dispose();
        pieceYellow.dispose();
        pieceRed.dispose();
        pieceBlue.dispose();
        pieceEdge.dispose();
    }
}

package com.yassine.mycity.world;

import java.util.Random;

/** Helpers to paint terrains in recognizable layouts. */
public final class BoardPatterns {

    private BoardPatterns() {}

    /** Makes a board similar to the reference: wavy river, mountains left, forest right. */
    public static void paintClassic(Board b, long seed) {
        Random rnd = new Random(seed);

        final int W = b.cols, H = b.rows;

        // 1) Start with full grass
        for (int x = 0; x < W; x++)
            for (int y = 0; y < H; y++)
                b.setTerrain(x, y, Terrain.GRASS);

        // 2) Mountain band on the left (about 2–3 columns)
        int mountainCols = Math.max(2, W / 6);
        for (int x = 0; x < mountainCols; x++) {
            for (int y = 0; y < H; y++) {
                if (rnd.nextFloat() < 0.85f) {
                    b.setTerrain(x, y, Terrain.MOUNTAIN);
                }
            }
        }

        // 3) Forest block on the right (about 3–4 columns)
        int forestCols = Math.max(3, W / 4);
        for (int x = W - forestCols; x < W; x++) {
            for (int y = 0; y < H; y++) {
                if (rnd.nextFloat() < 0.90f) {
                    b.setTerrain(x, y, Terrain.FOREST);
                }
            }
        }

        // 4) Wavy vertical river (2 cells wide) meandering downwards
        //    Center it roughly near the middle
        int cx = W / 2 - 1;
        int width = 2; // river thickness in tiles
        float phase = rnd.nextFloat() * 3.1415f;
        float amp = Math.max(1f, W / 8f); // wave amplitude in tiles
        float freq = 0.55f;               // waves per board height

        for (int y = 0; y < H; y++) {
            // displacement using a soft sine wave
            int dx = Math.round((float) Math.sin(phase + y * freq / H * 2f * (float)Math.PI) * amp);
            int start = clamp(cx + dx, 0, W - 1);
            for (int w = 0; w < width; w++) {
                int rx = start + w;
                if (rx >= 0 && rx < W) {
                    b.setTerrain(rx, y, Terrain.RIVER);
                }
            }
        }

        // 5) Trees and rocks sprinkled on grass (not on river/forest/mountain)
        //    Keep sparse like the photo
        int target = (W * H) / 10;
        int placed = 0;
        while (placed < target) {
            int x = rnd.nextInt(W), y = rnd.nextInt(H);
            if (b.getTerrain(x,y) == Terrain.GRASS && !b.isOccupied(x,y)) {
                if (rnd.nextBoolean()) b.setTree(x,y, true);
                else b.setRock(x,y, true);
                placed++;
            }
        }
    }

    private static int clamp(int v, int lo, int hi) { return v < lo ? lo : (v > hi ? hi : v); }
}

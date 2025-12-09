package com.yassine.mycity.world;

import java.util.Random;

public final class BoardPatterns {

    private BoardPatterns() {}

    /** Auto-generated layout similar to the real board, tuned for ~11x11. */
    public static void paintClassic(Board b, long seed) {
        int W = b.cols;
        int H = b.rows;
        Random rnd = (seed == -1 ? new Random() : new Random(seed));

        // 0) Clear: all grass, no trees/rocks/occupancy
        for (int x = 0; x < W; x++) {
            for (int y = 0; y < H; y++) {
                b.setTerrain(x, y, Terrain.GRASS);
                b.setTree(x, y, false);
                b.setRock(x, y, false);
                b.setOccupied(x, y, false);
            }
        }

        // 1) Mountains on the left (rocky cliff)
        int mountainCols = Math.max(2, W / 5);     // for 11 => 2 cols
        for (int x = 0; x < mountainCols; x++) {
            for (int y = 1; y < H - 1; y++) {
                // leave a small random gap to avoid a perfect rectangle
                if (rnd.nextFloat() < 0.85f) {
                    b.setTerrain(x, y, Terrain.MOUNTAIN);
                }
            }
        }

        // 2) Forest on the right
        int forestCols = Math.max(2, W / 5);       // for 11 => 2 cols
        for (int x = W - forestCols; x < W; x++) {
            for (int y = 0; y < H; y++) {
                if (rnd.nextFloat() < 0.9f) {
                    b.setTerrain(x, y, Terrain.FOREST);
                }
            }
        }

        // 3) Thin, meandering river (1-tile wide blue path)
        //    It goes roughly from top center to bottom center with small shifts.
         int x = W / 2;                  // start near center
        x = clamp(x, 2, W - 3);         // stay away from edges a bit
        for (int y = 0; y < H; y++) {
            b.setTerrain(x, y, Terrain.RIVER);

            // occasional sideways shift
            if (rnd.nextFloat() < 0.4f) {
                int dir = rnd.nextBoolean() ? 1 : -1;
                int nx = x + dir;
                if (nx >= 2 && nx <= W - 3) {
                    x = nx;
                }
            }
        }

        // 4) Trees and rocks only on grass (not river/forest/mountain)
        //    Keep sparse like the real board.
        int target = (W * H) / 10;  // ~10% of tiles get a marker
        int placed = 0;

        while (placed < target) {
            int tx = rnd.nextInt(W);
            int ty = rnd.nextInt(H);

            if (b.getTerrain(tx, ty) == Terrain.GRASS
                && !b.hasTree(tx, ty)
                && !b.hasRock(tx, ty)) {

                if (rnd.nextBoolean()) {
                    b.setTree(tx, ty, true);
                } else {
                    b.setRock(tx, ty, true);
                }
                placed++;
            }
        }
    }

    private static int clamp(int v, int lo, int hi) {
        return v < lo ? lo : (v > hi ? hi : v);
    }
}

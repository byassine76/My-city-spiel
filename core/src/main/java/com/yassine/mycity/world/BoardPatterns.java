package com.yassine.mycity.world;

import java.util.Random;

public final class BoardPatterns {

    private BoardPatterns() {}

    public static void paintClassic(Board b, long seed) {
        int W = b.cols;
        int H = b.rows;
        Random rnd = (seed == -1 ? new Random() : new Random(seed));

        // Clear
        b.clearRiver();
        for (int x = 0; x < W; x++) {
            for (int y = 0; y < H; y++) {
                b.setTerrain(x, y, Terrain.GRASS);
                b.setTree(x, y, false);
                b.setRock(x, y, false);
                b.setOccupied(x, y, false);
            }
        }


        // Mountains left
        int mountainCols = Math.max(2, W / 5);
        for (int x = 0; x < mountainCols; x++) {
            for (int y = 1; y < H - 1; y++) {
                if (rnd.nextFloat() < 0.85f) b.setTerrain(x, y, Terrain.MOUNTAIN);
            }
        }

        // Forest right
        int forestCols = Math.max(2, W / 5);
        for (int x = W - forestCols; x < W; x++) {
            for (int y = 0; y < H; y++) {
                if (rnd.nextFloat() < 0.9f) b.setTerrain(x, y, Terrain.FOREST);
            }
        }

        // River polyline between tiles:
        // Use grid points in [0..W]x[0..H]. Start at top, end at bottom.
        int gx = clamp(W / 2, 2, W - 2);
        int gy = H;                 // top border
        b.addRiverPoint(gx, gy);

        while (gy > 0) {
            // mostly go down
            int stepsDown = 1 + (rnd.nextFloat() < 0.25f ? 1 : 0);
            for (int i = 0; i < stepsDown && gy > 0; i++) {
                gy -= 1;
                b.addRiverPoint(gx, gy);
            }

            // sometimes shift sideways by 1 (still between tiles)
            if (rnd.nextFloat() < 0.55f) {
                int dir = rnd.nextBoolean() ? 1 : -1;
                int nx = gx + dir;
                if (nx >= 2 && nx <= W - 2) {
                    gx = nx;
                    b.addRiverPoint(gx, gy);
                }
            }
        }

        // build touch zone cells for first placement
        b.rebuildRiverStartZoneFromPath();

        // Trees + rocks only on GRASS
        int target = (W * H) / 10;
        int placed = 0;
        while (placed < target) {
            int tx = rnd.nextInt(W);
            int ty = rnd.nextInt(H);

            if (b.getTerrain(tx, ty) == Terrain.GRASS && !b.hasTree(tx, ty) && !b.hasRock(tx, ty)) {
                if (rnd.nextBoolean()) b.setTree(tx, ty, true);
                else b.setRock(tx, ty, true);
                placed++;
            }
        }
    }

    private static int clamp(int v, int lo, int hi) {
        return v < lo ? lo : (v > hi ? hi : v);
    }
}

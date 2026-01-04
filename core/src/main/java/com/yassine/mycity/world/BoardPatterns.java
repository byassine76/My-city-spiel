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


        // Mountains left - Fixed positions
        int[][] mountainPositions = {
            {0, 4}, {0, 5}, {0, 6}, {0, 7}, {0, 8}, {1, 6}
        };
        for (int[] pos : mountainPositions) {
            b.setTerrain(pos[0], pos[1], Terrain.MOUNTAIN);
        }

        // Forest right - Fixed positions
        int[][] forestPositions = {
            {7,0}, {8,0}, {9,0}, {10,0},
            {8,1}, {9,1}, {10,1},
            {9,2}, {10,2},
            {9,3}, {10,3},
            {8,4}, {9,4}, {10,4},
            {9,5}, {10,5},
            {9,6}, {10,6},
            {10,8}, {10,9}
        };
        for (int[] pos : forestPositions) {
            b.setTerrain(pos[0], pos[1], Terrain.FOREST);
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

        // Trees - Fixed positions
        int[][] treePositions = {
            {2,3}, {2,10}, {6,2}, {6,7}, {8,9}
        };
        for (int[] pos : treePositions) {
            if (b.getTerrain(pos[0], pos[1]) == Terrain.GRASS) {
                b.setTree(pos[0], pos[1], true);
            }
        }

        // Rocks - Fixed positions
        int[][] rockPositions = {
            {0,1}, {0,9}, {1,5}, {6,0}, {8,2}, {8,5}, {10,7}, {10,10}
        };
        for (int[] pos : rockPositions) {
            if (b.getTerrain(pos[0], pos[1]) == Terrain.GRASS) {
                b.setRock(pos[0], pos[1], true);
            }
        }
    }

    private static int clamp(int v, int lo, int hi) {
        return v < lo ? lo : (v > hi ? hi : v);
    }
}

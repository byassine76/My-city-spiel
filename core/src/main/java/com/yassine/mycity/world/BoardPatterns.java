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

        // River polyline - Fixed path (axis-aligned segments only)
        // Path: Y=11(X=5) → Y=10(X=5) → Y=9(X=4) → Y=8(X=4) → Y=7(X=3) → 
        //       Y=6(X=5) → Y=5(X=5) → Y=4(X=5) → Y=3(X=4) → Y=2(X=3) → Y=1(X=2) → Y=0(X=2)
        int[][] riverPoints = {
            {5, 11}, // Start top
            {5, 10},
            {5, 9},  // Before X changes
            {4, 9},  // X: 5→4
            {4, 8},
            {4, 7},  // Before X changes
            {3, 7},  // X: 4→3
            {3, 6},  // Before X changes
            {4, 6},  // X: 3→4 (intermediate)
            {5, 6},  // X: 4→5
            {5, 5},
            {5, 4},
            {5, 3},  // Before X changes
            {4, 3},  // X: 5→4
            {4, 2},  // Before X changes
            {3, 2},  // X: 4→3
            {3, 1},  // Before X changes
            {2, 1},  // X: 3→2
            {2, 0}   // End bottom
        };
        for (int[] point : riverPoints) {
            b.addRiverPoint(point[0], point[1]);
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

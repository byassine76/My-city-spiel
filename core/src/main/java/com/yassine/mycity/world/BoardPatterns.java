

package com.yassine.mycity.world;

import java.util.ArrayList;
import java.util.List;

public final class BoardPatterns {

    private BoardPatterns() {}

    /**
     * Creates the EXACT My City board pattern matching the real board.
     * Grid: 11x11 (columns 0-10, rows 0-10)
     * Coordinates: x=0 is left, y=0 is bottom
     */
    public static void paintClassic(Board b, long seed) {
        int W = b.cols;  // 11
        int H = b.rows;  // 11

        // 0) Clear everything
        for (int x = 0; x < W; x++) {
            for (int y = 0; y < H; y++) {
                b.setTerrain(x, y, Terrain.GRASS);
                b.setTree(x, y, false);
                b.setRock(x, y, false);
                b.setOccupied(x, y, false);
            }
        }

        // 1) MOUNTAINS - Exact irregular shape from highlighted image
        //    Tracing the grey area from your image
        //    Row by row from bottom (y=0) to top (y=10)





        // Row 4
        b.setTerrain(0, 4, Terrain.MOUNTAIN);


        // Row 5
        b.setTerrain(0, 5, Terrain.MOUNTAIN);


        // Row 6
        b.setTerrain(0, 6, Terrain.MOUNTAIN);
        b.setTerrain(1, 6, Terrain.MOUNTAIN);



        // Row 7
        b.setTerrain(0, 7, Terrain.MOUNTAIN);


        // Row 8
        b.setTerrain(0, 8, Terrain.MOUNTAIN);







        // 2) FOREST - Exact irregular shape from highlighted image
        //    Tracing the dark green area from your image
        //    Row by row from bottom (y=0) to top (y=10)

        // Row 0
        b.setTerrain(10, 0, Terrain.FOREST);
        b.setTerrain(9, 0, Terrain.FOREST);
        b.setTerrain(8, 0, Terrain.FOREST);
        b.setTerrain(7, 0, Terrain.FOREST);
        // Row 1
        b.setTerrain(10, 1, Terrain.FOREST);
        b.setTerrain(9, 1, Terrain.FOREST);
        b.setTerrain( 8, 1, Terrain.FOREST);

        // Row 2
        b.setTerrain(10, 2, Terrain.FOREST);
        b.setTerrain(9, 2, Terrain.FOREST);

        // Row 3
        b.setTerrain(10, 3, Terrain.FOREST);
        b.setTerrain(9, 3, Terrain.FOREST);


        // Row 4
        b.setTerrain(10, 4, Terrain.FOREST);
        b.setTerrain(9, 4, Terrain.FOREST);
        b.setTerrain(8, 4, Terrain.FOREST);

        // Row 5
        b.setTerrain(10, 5, Terrain.FOREST);
        b.setTerrain(9, 5, Terrain.FOREST);
        b.setTerrain(8, 5, Terrain.FOREST);

        // Row 6
        b.setTerrain(10, 6, Terrain.FOREST);
        b.setTerrain(9,  6, Terrain.FOREST);


        // Row 7

        // Row 8
        b.setTerrain(10, 8, Terrain.FOREST);

        // Row 9
        b.setTerrain(10, 9, Terrain.FOREST);

        // Row 10



        // 3) RIVER - Exact zigzag path
        List<int[]> path = new ArrayList<>();

        path.add(new int[]{5, 11});  // Start at top
        path.add(new int[]{5, 10}); // Curve right
        path.add(new int[]{5, 9});
        path.add(new int[]{4, 9});
        path.add(new int[]{4, 8});   // Curve left
        path.add(new int[]{4, 7});
        path.add(new int[]{3, 7});
        path.add(new int[]{3, 6});   // Curve left
        path.add(new int[]{4, 6});
        path.add(new int[]{5, 6});   // Curve right
        path.add(new int[]{5, 5});
        path.add(new int[]{5, 4});
        path.add(new int[]{5, 3});   // Curve left
        path.add(new int[]{4, 3});
        path.add(new int[]{4, 2});   // Curve right
        path.add(new int[]{3, 2});
        path.add(new int[]{3, 1});
        path.add(new int[]{2, 1});
        path.add(new int[]{2, 0});



        b.setRiverPath(path);

        // 4) TREES - Exact positions
        int[][] treePositions = {
            {2, 10},   // Bottom left
            {8, 9},   // Left middle-low
            {6, 7},   // Left middle-high
            {2, 3},  // Top left
            {6, 2},   // Right bottom

        };

        for (int[] pos : treePositions) {
            if (pos[0] < W && pos[1] < H && b.getTerrain(pos[0], pos[1]) == Terrain.GRASS) {
                b.setTree(pos[0], pos[1], true);
            }
        }

        // 5) ROCKS - Exact positions
        int[][] rockPositions = {
            {10, 10},   // Left bottom
            {0, 9},   // Left low
            {10, 7},   // Left middle-high
            {1, 5},   // Right bottom
            {8, 5},   // Right middle
            {8, 2},
            {0, 1},
            {6, 0}// Right top
        };

        for (int[] pos : rockPositions) {
            if (pos[0] < W && pos[1] < H && b.getTerrain(pos[0], pos[1]) == Terrain.GRASS) {
                b.setRock(pos[0], pos[1], true);
            }
        }

        // 6) Mountain decorations
        int[][] mountainRocks = {
            {0, 2}, {1, 4},
            {0, 6}, {1, 8},
            {0, 10}
        };

        for (int[] pos : mountainRocks) {
            if (pos[0] < W && pos[1] < H && b.getTerrain(pos[0], pos[1]) == Terrain.MOUNTAIN) {
                b.setRock(pos[0], pos[1], true);
            }
        }

        // 7) Forest decorations
        int[][] forestTrees = {
            {10, 1}, {9, 3},
            {8, 5}, {9, 6},
            {9, 8}, {10, 10}
        };

        for (int[] pos : forestTrees) {
            if (pos[0] < W && pos[1] < H && b.getTerrain(pos[0], pos[1]) == Terrain.FOREST) {
                b.setTree(pos[0], pos[1], true);
            }
        }
    }
}

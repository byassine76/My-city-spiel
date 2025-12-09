package com.yassine.mycity.world;

import java.util.Random;

public class Board {
    public final int cols, rows;
    public int riverX = -1; // legacy; not used by the new wavy generator but kept for rules

    private final Terrain[][] terrain;
    private final boolean[][] occupied;
    private final boolean[][] tree;
    private final boolean[][] rock;

    public Board(int cols, int rows, int riverXLegacy) {
        this.cols = cols; this.rows = rows;
        this.riverX = riverXLegacy;

        terrain = new Terrain[cols][rows];
        occupied = new boolean[cols][rows];
        tree = new boolean[cols][rows];
        rock = new boolean[cols][rows];

        // default grass
        for (int x = 0; x < cols; x++)
            for (int y = 0; y < rows; y++)
                terrain[x][y] = Terrain.GRASS;
    }

    // --- getters / setters ---
    public Terrain getTerrain(int x, int y) { return terrain[x][y]; }
    public void setTerrain(int x, int y, Terrain t) { terrain[x][y] = t; }

    public boolean isInside(int x, int y) { return x >= 0 && y >= 0 && x < cols && y < rows; }
    public boolean isOccupied(int x, int y) { return occupied[x][y]; }
    public void setOccupied(int x, int y, boolean v) { occupied[x][y] = v; }

    public boolean isGrass(int x, int y) { return terrain[x][y] == Terrain.GRASS; }
    public boolean isRiver(int x, int y) { return terrain[x][y] == Terrain.RIVER; }

    public boolean hasTree(int x, int y) { return tree[x][y]; }
    public boolean hasRock(int x, int y) { return rock[x][y]; }


    public void setTree(int x, int y, boolean v) {
        tree[x][y] = v;
        if (v) rock[x][y] = false;   // cannot be both
    }
    public void setRock(int x, int y, boolean v) {
        rock[x][y] = v;
        if (v) tree[x][y] = false;   // cannot be both
    }

    /** Detailed scoring as before. */
    public static class ScoreTally {
        public int trees, rocks, emptyGrass;
        public int total() { return (trees * 1) + (rocks * -1) + (emptyGrass * -1); }
    }
    public ScoreTally tallyScore() {
        ScoreTally s = new ScoreTally();
        for (int x = 0; x < cols; x++)
            for (int y = 0; y < rows; y++)
                if (terrain[x][y] == Terrain.GRASS) {
                    if (!occupied[x][y]) s.emptyGrass++;
                    if (tree[x][y]) s.trees++;
                    if (rock[x][y]) s.rocks++;
                }
        return s;
    }

    public int calculateScore() { return tallyScore().total(); }
}

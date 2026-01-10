package com.yassine.mycity.world;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class Board {
    public final int cols, rows;
    public int riverX = -1;

    private final Terrain[][] terrain;
    private final boolean[][] occupied;
    private final boolean[][] tree;
    private final boolean[][] rock;

    // River as LINE path (for RiverRenderer and placement rules that depend on it)
    private List<int[]> riverPath;

    public Board(int cols, int rows, int riverXLegacy) {
        this.cols = cols;
        this.rows = rows;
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

    public void clearOccupied() {
        for (int x = 0; x < cols; x++)
            for (int y = 0; y < rows; y++)
                occupied[x][y] = false;
    }

    public boolean isGrass(int x, int y) { return terrain[x][y] == Terrain.GRASS; }
    public boolean isRiver(int x, int y) { return terrain[x][y] == Terrain.RIVER; } // legacy tile river (if still used)

    public boolean hasTree(int x, int y) { return tree[x][y]; }
    public boolean hasRock(int x, int y) { return rock[x][y]; }

    public void setTree(int x, int y, boolean v) {
        tree[x][y] = v;
        if (v) rock[x][y] = false;
    }

    public void setRock(int x, int y, boolean v) {
        rock[x][y] = v;
        if (v) tree[x][y] = false;
    }

    // -------- River LINE API (NEW, fixes your compile errors) --------
    public List<int[]> getRiverPath() {
        return riverPath;
    }

    public void setRiverPath(List<int[]> path) {
        this.riverPath = path;
    }

    // -------- Scoring --------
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

    // -------- Optional zone support (keep as is if used) --------
    public final Set<Long> riverStartZone = new HashSet<>();

    public static long key(int x, int y) {
        return (((long) x) << 32) | (y & 0xffffffffL);
    }

    public boolean isInRiverStartZone(int x, int y) {
        return riverStartZone.contains(key(x, y));
    }
}

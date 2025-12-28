package com.yassine.mycity.world;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class Board {


    public final int cols, rows;
    public int riverX = -1; // legacy (unused now)

    private final Terrain[][] terrain;
    private final boolean[][] occupied;
    private final boolean[][] tree;
    private final boolean[][] rock;
    private final boolean[][] riverMask;


    // River is NOT terrain anymore. It is a polyline on grid lines (between tiles).
    // Points are in GRID coordinates: x in [0..cols], y in [0..rows]
    private final List<int[]> riverPath = new ArrayList<>();

    // Cells allowed for first placement: any cell that touches the river line
    public final Set<Long> riverStartZone = new HashSet<>();

    public Board(int cols, int rows, int riverXLegacy) {
        this.cols = cols;
        this.rows = rows;
        this.riverX = riverXLegacy;

        terrain = new Terrain[cols][rows];
        occupied = new boolean[cols][rows];
        tree = new boolean[cols][rows];
        rock = new boolean[cols][rows];
        riverMask = new boolean[cols][rows];


        for (int x = 0; x < cols; x++)
            for (int y = 0; y < rows; y++)
                terrain[x][y] = Terrain.GRASS;
    }
    public boolean isRiverCell(int x, int y) {
        return isInside(x, y) && riverMask[x][y];
    }

    public void setRiverCell(int x, int y, boolean v) {
        if (!isInside(x, y)) return;
        riverMask[x][y] = v;
    }
    public void clearRiverMask() {
        for (int x = 0; x < cols; x++)
            for (int y = 0; y < rows; y++)
                riverMask[x][y] = false;
    }



    // --- terrain ---
    public Terrain getTerrain(int x, int y) { return terrain[x][y]; }
    public void setTerrain(int x, int y, Terrain t) { terrain[x][y] = t; }

    // --- board state ---
    public boolean isInside(int x, int y) { return x >= 0 && y >= 0 && x < cols && y < rows; }
    public boolean isOccupied(int x, int y) { return occupied[x][y]; }
    public void setOccupied(int x, int y, boolean v) { occupied[x][y] = v; }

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

    // --- river polyline (between tiles) ---
    public void clearRiver() {
        riverPath.clear();
        riverStartZone.clear();
    }

    public void addRiverPoint(int gx, int gy) {
        riverPath.add(new int[]{gx, gy});
    }

    public List<int[]> getRiverPath() {
        return riverPath;
    }

    public static long key(int x, int y) {
        return (((long) x) << 32) | (y & 0xffffffffL);
    }

    public boolean isInRiverStartZone(int x, int y) {
        return riverStartZone.contains(key(x, y));
    }

    public void rebuildRiverStartZoneFromPath() {
        riverStartZone.clear();
        if (riverPath.size() < 2) return;

        for (int i = 0; i < riverPath.size() - 1; i++) {
            int[] a = riverPath.get(i);
            int[] b = riverPath.get(i + 1);

            int x1 = a[0], y1 = a[1];
            int x2 = b[0], y2 = b[1];

            // Only axis-aligned segments expected
            if (x1 == x2) {
                // vertical segment at grid x = x1, between y=min..max
                int x = x1;
                int yMin = Math.min(y1, y2);
                int yMax = Math.max(y1, y2);
                for (int y = yMin; y < yMax; y++) {
                    // segment from (x, y) -> (x, y+1) lies between cell (x-1,y) and (x,y)
                    addStartCell(x - 1, y);
                    addStartCell(x, y);
                }
            } else if (y1 == y2) {
                // horizontal segment at grid y = y1, between x=min..max
                int y = y1;
                int xMin = Math.min(x1, x2);
                int xMax = Math.max(x1, x2);
                for (int x = xMin; x < xMax; x++) {
                    // segment from (x,y)->(x+1,y) lies between cell (x,y-1) and (x,y)
                    addStartCell(x, y - 1);
                    addStartCell(x, y);
                }
            }
        }
    }

    private void addStartCell(int cx, int cy) {
        if (isInside(cx, cy)) {
            riverStartZone.add(key(cx, cy));
        }
    }

    // --- scoring ---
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

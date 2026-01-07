package com.yassine.mycity.world;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class Board {
    public final int cols, rows;

    private final Terrain[][] terrain;
    private final boolean[][] occupied;
    private final boolean[][] tree;
    private final boolean[][] rock;

    // River as a polyline on grid vertices (0..cols, 0..rows)
    // Each point is an int[]{vx, vy} in GRID-VERTEX coordinates
    private final List<int[]> riverPath = new ArrayList<>();

    // Optional: cached "start zone" cells if you want a restricted first-placement zone
    public final Set<Long> riverStartZone = new HashSet<>();

    public Board(int cols, int rows, int riverXLegacy) {
        this.cols = cols;
        this.rows = rows;

        terrain = new Terrain[cols][rows];
        occupied = new boolean[cols][rows];
        tree = new boolean[cols][rows];
        rock = new boolean[cols][rows];

        // default grass
        for (int x = 0; x < cols; x++)
            for (int y = 0; y < rows; y++)
                terrain[x][y] = Terrain.GRASS;
    }

    // --- basic getters / setters ---
    public Terrain getTerrain(int x, int y) { return terrain[x][y]; }
    public void setTerrain(int x, int y, Terrain t) { terrain[x][y] = t; }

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

    // ---------------- River path API ----------------

    public void clearRiverPath() {
        riverPath.clear();
        riverStartZone.clear();
    }

    public void addRiverPoint(int vx, int vy) {
        riverPath.add(new int[]{vx, vy});
    }

    public List<int[]> getRiverPath() {
        return riverPath;
    }
    public void setRiverPath(List<int[]> path) {
        clearRiverPath();
        if (path == null) return;
        for (int[] p : path) {
            if (p == null || p.length < 2) continue;
            addRiverPoint(p[0], p[1]);
        }
    }


    // Cell (x,y) is a tile. River segments are between vertex points.
    // A cell "touches" the river if ANY of its 4 edges is used by a river segment.
    public boolean touchesRiverCell(int cellX, int cellY) {
        if (riverPath.size() < 2) return false;

        // Cell edges in vertex coordinates:
        // left:   (x,y)->(x,y+1)
        // right:  (x+1,y)->(x+1,y+1)
        // bottom: (x,y)->(x+1,y)
        // top:    (x,y+1)->(x+1,y+1)
        int x = cellX;
        int y = cellY;

        // Check if river contains any of these 4 edges
        return riverHasEdge(x, y, x, y + 1)
            || riverHasEdge(x + 1, y, x + 1, y + 1)
            || riverHasEdge(x, y, x + 1, y)
            || riverHasEdge(x, y + 1, x + 1, y + 1);
    }

    // If later you make diagonal river segments, this prevents placing "on top".
    // For your current axis-aligned grid-edge river, this will almost always be false.
    public boolean riverCrossesCellInterior(int cellX, int cellY) {
        if (riverPath.size() < 2) return false;

        double xmin = cellX;
        double xmax = cellX + 1;
        double ymin = cellY;
        double ymax = cellY + 1;

        // interior-only (exclude borders)
        double eps = 1e-9;
        xmin += eps; ymin += eps;
        xmax -= eps; ymax -= eps;

        for (int i = 0; i < riverPath.size() - 1; i++) {
            int[] a = riverPath.get(i);
            int[] b = riverPath.get(i + 1);

            double ax = a[0], ay = a[1];
            double bx = b[0], by = b[1];

            // Axis-aligned typical case
            if (ax == bx) {
                double x = ax;
                double y1 = Math.min(ay, by);
                double y2 = Math.max(ay, by);

                // vertical line intersects interior rectangle if x strictly inside and y-range overlaps
                if (x > xmin && x < xmax && y2 > ymin && y1 < ymax) return true;
            } else if (ay == by) {
                double y = ay;
                double x1 = Math.min(ax, bx);
                double x2 = Math.max(ax, bx);

                // horizontal line intersects interior rectangle if y strictly inside and x-range overlaps
                if (y > ymin && y < ymax && x2 > xmin && x1 < xmax) return true;
            } else {
                // Diagonal: simple midpoint test fallback
                double mx = (ax + bx) / 2.0;
                double my = (ay + by) / 2.0;
                if (mx > xmin && mx < xmax && my > ymin && my < ymax) return true;
            }
        }

        return false;
    }

    private boolean riverHasEdge(int x1, int y1, int x2, int y2) {
        for (int i = 0; i < riverPath.size() - 1; i++) {
            int[] a = riverPath.get(i);
            int[] b = riverPath.get(i + 1);

            // match edge in either direction
            if ((a[0] == x1 && a[1] == y1 && b[0] == x2 && b[1] == y2) ||
                (a[0] == x2 && a[1] == y2 && b[0] == x1 && b[1] == y1)) {
                return true;
            }
        }
        return false;
    }

    // Optional: build a "start zone" as all grass tiles that touch the river
    // Useful if you ever want to restrict first placement to a subset.
    public void rebuildRiverStartZoneFromPath() {
        riverStartZone.clear();
        for (int x = 0; x < cols; x++) {
            for (int y = 0; y < rows; y++) {
                if (getTerrain(x, y) == Terrain.GRASS && touchesRiverCell(x, y)) {
                    riverStartZone.add(key(x, y));
                }
            }
        }
    }

    public boolean isInRiverStartZone(int x, int y) {
        return riverStartZone.contains(key(x, y));
    }

    public static long key(int x, int y) {
        return (((long) x) << 32) | (y & 0xffffffffL);
    }

    // ---------------- Scoring ----------------

    public static class ScoreTally {
        public int trees, rocks, emptyGrass;
        public int total() { return (trees * 1) + (rocks * -1) + (emptyGrass * -1); }
    }

    public ScoreTally tallyScore() {
        ScoreTally s = new ScoreTally();
        for (int x = 0; x < cols; x++) {
            for (int y = 0; y < rows; y++) {
                if (terrain[x][y] == Terrain.GRASS) {
                    if (!occupied[x][y]) s.emptyGrass++;
                    if (tree[x][y]) s.trees++;
                    if (rock[x][y]) s.rocks++;
                }
            }
        }
        return s;
    }

    public int calculateScore() { return tallyScore().total(); }
}

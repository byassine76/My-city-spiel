package com.yassine.mycity.rules;

import com.yassine.mycity.world.Board;
import com.yassine.mycity.world.Terrain;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class PlacementValidator {

    public enum FailReason {
        OK,
        OUT_OF_BOUNDS,
        OVERLAP,
        NOT_ON_GRASS,
        ON_RIVER,                 // legacy (river as tiles)
        CROSSES_RIVER,            // used for river LINE crossing too
        MUST_TOUCH_RIVER_FIRST,
        MUST_TOUCH_EXISTING
    }

    public static class Result {
        public final boolean ok;
        public final FailReason reason;
        public Result(boolean ok, FailReason reason) { this.ok = ok; this.reason = reason; }
        public static Result ok() { return new Result(true, FailReason.OK); }
        public static Result fail(FailReason r) { return new Result(false, r); }
    }

    private static final int[][] N4 = {{1,0},{-1,0},{0,1},{0,-1}};

    private static long key(int x, int y) {
        return (((long) x) << 32) | (y & 0xffffffffL);
    }

    public static Result validate(Board board,
                                  Building piece,
                                  int ox, int oy,
                                  Building.Rotation rot,
                                  boolean mirrorX,
                                  boolean isFirstPlacementForPlayer) {

        List<Cell> cells = piece.transformed(ox, oy, rot, mirrorX);

        // footprint set for fast checks
        Set<Long> footprint = new HashSet<>();
        for (Cell c : cells) {
            // bounds, overlap, terrain
            if (!board.isInside(c.x(), c.y()))
                return Result.fail(FailReason.OUT_OF_BOUNDS);

            if (board.isOccupied(c.x(), c.y()))
                return Result.fail(FailReason.OVERLAP);

            Terrain t = board.getTerrain(c.x(), c.y());
            if (t != Terrain.GRASS)
                return Result.fail(FailReason.NOT_ON_GRASS);

            // legacy safety: if any code still paints Terrain.RIVER tiles somewhere
            if (t == Terrain.RIVER)
                return Result.fail(FailReason.ON_RIVER);

            footprint.add(key(c.x(), c.y()));
        }

        // ---- River LINE rules (works with board.getRiverPath()) ----
        // River path points are in GRID-LINE coordinates (not cell centers):
        // vertical segment at x=k separates cells (k-1,y) and (k,y)
        // horizontal segment at y=k separates cells (x,k-1) and (x,k)
        List<int[]> path = board.getRiverPath();
        boolean touchesRiverLine = false;

        if (path != null && path.size() >= 2) {
            for (int i = 0; i < path.size() - 1; i++) {
                int[] a = path.get(i);
                int[] b = path.get(i + 1);

                int ax = a[0], ay = a[1];
                int bx = b[0], by = b[1];

                // We expect only axis-aligned segments
                if (ax == bx) {
                    // vertical segment x = ax, y from min..max-1 (between rows)
                    int xLine = ax;
                    int y0 = Math.min(ay, by);
                    int y1 = Math.max(ay, by);

                    for (int y = y0; y < y1; y++) {
                        long leftCell  = key(xLine - 1, y);
                        long rightCell = key(xLine, y);

                        boolean hasLeft  = footprint.contains(leftCell);
                        boolean hasRight = footprint.contains(rightCell);

                        // crossing: piece occupies BOTH sides of the same river edge
                        if (hasLeft && hasRight) {
                            return Result.fail(FailReason.CROSSES_RIVER);
                        }

                        // touching: piece occupies either side adjacent to that river edge
                        if (!touchesRiverLine && (hasLeft || hasRight)) {
                            touchesRiverLine = true;
                        }
                    }

                } else if (ay == by) {
                    // horizontal segment y = ay, x from min..max-1
                    int yLine = ay;
                    int x0 = Math.min(ax, bx);
                    int x1 = Math.max(ax, bx);

                    for (int x = x0; x < x1; x++) {
                        long downCell = key(x, yLine - 1);
                        long upCell   = key(x, yLine);

                        boolean hasDown = footprint.contains(downCell);
                        boolean hasUp   = footprint.contains(upCell);

                        if (hasDown && hasUp) {
                            return Result.fail(FailReason.CROSSES_RIVER);
                        }

                        if (!touchesRiverLine && (hasDown || hasUp)) {
                            touchesRiverLine = true;
                        }
                    }
                }
            }
        }

        // ---- Adjacency rules ----
        if (isFirstPlacementForPlayer) {
            // first placement MUST touch the river line (not river tiles)
            if (!touchesRiverLine) return Result.fail(FailReason.MUST_TOUCH_RIVER_FIRST);
        } else {
            boolean touchesExisting = false;
            for (Cell c : cells) {
                for (int[] d : N4) {
                    int nx = c.x() + d[0];
                    int ny = c.y() + d[1];
                    if (board.isInside(nx, ny) && board.isOccupied(nx, ny)) {
                        touchesExisting = true;
                        break;
                    }
                }
                if (touchesExisting) break;
            }
            if (!touchesExisting) return Result.fail(FailReason.MUST_TOUCH_EXISTING);
        }

        return Result.ok();
    }

    public static void commit(Board board, Building piece, int ox, int oy,
                              Building.Rotation rot, boolean mirrorX) {
        List<Cell> pts = piece.transformed(ox, oy, rot, mirrorX);
        for (Cell c : pts) {
            board.setOccupied(c.x(), c.y(), true);
        }
    }
}

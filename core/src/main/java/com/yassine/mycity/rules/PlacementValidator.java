package com.yassine.mycity.rules;

import com.yassine.mycity.world.Board;
import com.yassine.mycity.world.Terrain;
import java.util.List;

public class PlacementValidator {

    public enum FailReason {
        OK,
        OUT_OF_BOUNDS,
        OVERLAP,
        NOT_ON_GRASS,
        ON_RIVER,
        CROSSES_RIVER,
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

    public static Result validate(Board board,
                                  Building piece,
                                  int ox, int oy,
                                  Building.Rotation rot,
                                  boolean mirrorX,
                                  boolean isFirst) {

        List<Cell> cells = piece.transformed(ox, oy, rot, mirrorX);

        // bounds, overlap, terrain
        for (Cell c : cells) {
            if (!board.isInside(c.x(), c.y()))
                return Result.fail(FailReason.OUT_OF_BOUNDS);
            if (board.isOccupied(c.x(), c.y()))
                return Result.fail(FailReason.OVERLAP);

            Terrain t = board.getTerrain(c.x(), c.y());
            if (t != Terrain.GRASS)
                return Result.fail(FailReason.NOT_ON_GRASS);
            if (t == Terrain.RIVER)
                return Result.fail(FailReason.ON_RIVER);
        }


        // cannot cross the river column
        // cannot straddle river: all cells must be either strictly on the left side
// of every river column they touch or strictly on the right side.
// Implementation: for each cell, find nearest river column in that row.
// If some cells are left and some right of their local river, fail.
        Boolean leftOfRiver = null;
        for (Cell c : cells) {
            // find any river tile in this row; if none, skip this cell
            boolean found = false;
            for (int rx = 0; rx < board.cols; rx++) {
                if (board.getTerrain(rx, c.y()) == Terrain.RIVER) {
                    if (c.x() == rx) return Result.fail(FailReason.ON_RIVER);
                    boolean isLeft = c.x() < rx;
                    if (leftOfRiver == null) leftOfRiver = Boolean.valueOf(isLeft);
                    else if (leftOfRiver.booleanValue() != isLeft) return Result.fail(FailReason.CROSSES_RIVER);
                    found = true;
                    break; // use the first river cell in that row
                }
            }
            // if no river in this row, nothing to constrain for this cell
        }


        // adjacency
        if (isFirst) {
            boolean touchesRiver = false;
            for (Cell c : cells) {
                for (int i = 0; i < N4.length; i++) {
                    int nx = c.x() + N4[i][0], ny = c.y() + N4[i][1];
                    if (board.isInside(nx, ny) && board.isRiver(nx, ny)) { touchesRiver = true; break; }
                }
                if (touchesRiver) break;
            }
            if (!touchesRiver) return Result.fail(FailReason.MUST_TOUCH_RIVER_FIRST);
        } else {
            boolean touchesExisting = false;
            for (Cell c : cells) {
                for (int i = 0; i < N4.length; i++) {
                    int nx = c.x() + N4[i][0], ny = c.y() + N4[i][1];
                    if (board.isInside(nx, ny) && board.isOccupied(nx, ny)) { touchesExisting = true; break; }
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

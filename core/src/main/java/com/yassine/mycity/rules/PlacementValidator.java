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
        }

        // First placement must touch river (start zone)
        if (isFirst) {
            boolean touchesRiver = false;
            for (Cell c : cells) {
                if (board.isInRiverStartZone(c.x(), c.y())) {
                    touchesRiver = true;
                    break;
                }
            }
            if (!touchesRiver) return Result.fail(FailReason.MUST_TOUCH_RIVER_FIRST);
        } else {
            // Must touch existing buildings (normal rule)
            boolean touchesExisting = false;
            for (Cell c : cells) {
                for (int i = 0; i < N4.length; i++) {
                    int nx = c.x() + N4[i][0], ny = c.y() + N4[i][1];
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

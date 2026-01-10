package com.yassine.mycity.rules;

import java.util.ArrayList;
import java.util.List;

public class Building {

    public enum Rotation { R0, R90, R180, R270 }

    private final String id;          // optional label
    private final int[][] shape;      // list of (dx, dy) cells relative to origin

    // Backward-compatible constructor
    public Building(int[][] shape) {
        this(null, shape);
    }

    public Building(String id, int[][] shape) {
        this.id = id;
        this.shape = shape;
    }

    public String getId() {
        return id;
    }

    public List<Cell> transformed(int ox, int oy, Rotation rot, boolean mirrorX) {
        List<Cell> out = new ArrayList<>();

        for (int[] p : shape) {
            int x = p[0];
            int y = p[1];

            // mirror on X axis (flip horizontally)
            if (mirrorX) x = -x;

            // rotate
            int rx = x, ry = y;
            switch (rot) {
                case R0:   rx = x;   ry = y;   break;
                case R90:  rx = -y;  ry = x;   break;
                case R180: rx = -x;  ry = -y;  break;
                case R270: rx = y;   ry = -x;  break;
            }

            out.add(new Cell(ox + rx, oy + ry));
        }

        return out;
    }
}

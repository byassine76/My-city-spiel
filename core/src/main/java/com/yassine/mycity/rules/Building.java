package com.yassine.mycity.rules;

import java.util.ArrayList;
import java.util.List;

public class Building {
    private final List<Cell> cells;

    public Building(List<Cell> cells) { this.cells = cells; }

    public List<Cell> cells() { return cells; }

    public enum Rotation { R0, R90, R180, R270 }

    public List<Cell> transformed(int ox, int oy, Rotation r, boolean mirrorX) {
        List<Cell> out = new ArrayList<Cell>(cells.size());
        for (Cell c : cells) {
            int tx = c.x(), ty = c.y();
            if (mirrorX) tx = -tx;
            switch (r) {
                case R0: break;
                case R90: { int nx = -ty; int ny = tx; tx = nx; ty = ny; } break;
                case R180: { tx = -tx; ty = -ty; } break;
                case R270: { int nx = ty; int ny = -tx; tx = nx; ty = ny; } break;
            }
            out.add(new Cell(ox + tx, oy + ty));
        }
        return out;
    }
}

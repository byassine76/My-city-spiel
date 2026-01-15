package com.yassine.mycity.rules;

import com.badlogic.gdx.graphics.Color;
import java.util.ArrayList;
import java.util.List;

public class Building {

    public enum Rotation { R0, R90, R180, R270 }

    // Farbkonstanten
    public enum ColorType { YELLOW, RED, BLUE }

    private final String id;          // optional label
    private final int[][] shape;      // list of (dx, dy) cells relative to origin

    public Building(String id, int[][] shape) {
        this.id = id;
        this.shape = shape;
    }

    // Getter für ID hinzugefügt
    public String getId() {
        return id;
    }

    // Farbbestimmung anhand der ID
    public ColorType getColorType() {
        if (id == null || id.isEmpty()) return ColorType.BLUE;
        switch (id.charAt(0)) {
            case 'Y': return ColorType.YELLOW;
            case 'R': return ColorType.RED;
            case 'B': return ColorType.BLUE;
            default: return ColorType.BLUE;
        }
    }

    // LibGDX Color für Rendering
    public Color getGdxColor() {
        switch (getColorType()) {
            case YELLOW: return Color.YELLOW;
            case RED: return Color.RED;
            case BLUE: return Color.BLUE;
            default: return Color.BLUE;
        }
    }

    public List<Cell> transformed(int ox, int oy, Rotation rot, boolean mirrorX) {
        List<Cell> out = new ArrayList<>();

        for (int[] p : shape) {
            int x = p[0];
            int y = p[1];

            // mirror on X axis (flip horizontally)
            if (mirrorX) x = -x;

            // rotate
            int rx, ry;
            switch (rot) {
                case R0:   rx = x;   ry = y;   break;
                case R90:  rx = -y;  ry = x;   break;
                case R180: rx = -x;  ry = -y;  break;
                case R270: rx = y;   ry = -x;   break;
                default:   rx = x;   ry = y;   break;
            }

            out.add(new Cell(ox + rx, oy + ry));
        }

        return out;
    }
}

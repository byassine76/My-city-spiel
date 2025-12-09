package com.yassine.mycity.gfx;

import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.yassine.mycity.world.Board;
import com.yassine.mycity.world.Terrain;

import java.util.ArrayList;
import java.util.List;

public class RiverRenderer {

    private final Board board;
    private final int cell;

    public RiverRenderer(Board board, int cell) {
        this.board = board;
        this.cell = cell;
    }

    public void draw(ShapeRenderer sr) {
        // 1) collect all river tile centers (one per row)
        List<float[]> points = new ArrayList<float[]>();
        for (int y = 0; y < board.rows; y++) {
            int rx = -1;
            for (int x = 0; x < board.cols; x++) {
                if (board.getTerrain(x, y) == Terrain.RIVER) {
                    rx = x;
                    break;
                }
            }
            if (rx != -1) {
                float cx = rx * cell + cell / 2f;
                float cy = y  * cell + cell / 2f;
                points.add(new float[]{cx, cy});
            }
        }

        if (points.size() < 2) return;

        // 2) generate a smooth Catmull–Rom spline through these points
        List<float[]> smooth = new ArrayList<float[]>();
        int subdiv = 8; // more = smoother curve

        for (int i = 0; i < points.size() - 1; i++) {
            float[] p0 = points.get(Math.max(0, i - 1));
            float[] p1 = points.get(i);
            float[] p2 = points.get(i + 1);
            float[] p3 = points.get(Math.min(points.size() - 1, i + 2));

            for (int j = 0; j < subdiv; j++) {
                float t = j / (float) subdiv;
                float[] p = catmullRom(p0, p1, p2, p3, t);
                smooth.add(p);
            }
        }
        // add final point
        smooth.add(points.get(points.size() - 1));

        // 3) draw thick tube along the smooth points
        sr.begin(ShapeRenderer.ShapeType.Filled);
        sr.setColor(0.30f, 0.70f, 1.0f, 1f); // nice river blue

        float thickness = cell * 0.18f;

        float[] prev = smooth.get(0);
        for (int i = 1; i < smooth.size(); i++) {
            float[] cur = smooth.get(i);
            drawThickLine(sr, prev[0], prev[1], cur[0], cur[1], thickness);
            prev = cur;
        }

        sr.end();
    }

    private float[] catmullRom(float[] p0, float[] p1, float[] p2, float[] p3, float t) {
        // Catmull–Rom spline (t in [0,1])
        float t2 = t * t;
        float t3 = t2 * t;

        float x =
            0.5f * ((2f * p1[0]) +
                (-p0[0] + p2[0]) * t +
                (2f * p0[0] - 5f * p1[0] + 4f * p2[0] - p3[0]) * t2 +
                (-p0[0] + 3f * p1[0] - 3f * p2[0] + p3[0]) * t3);

        float y =
            0.5f * ((2f * p1[1]) +
                (-p0[1] + p2[1]) * t +
                (2f * p0[1] - 5f * p1[1] + 4f * p2[1] - p3[1]) * t2 +
                (-p0[1] + 3f * p1[1] - 3f * p2[1] + p3[1]) * t3);

        return new float[]{x, y};
    }

    private void drawThickLine(ShapeRenderer sr,
                               float x1, float y1,
                               float x2, float y2,
                               float thickness) {
        float dx = x2 - x1;
        float dy = y2 - y1;
        float len = (float) Math.sqrt(dx * dx + dy * dy);
        if (len == 0) return;

        float nx = dx / len;
        float ny = dy / len;

        float px = -ny * thickness / 2f;
        float py =  nx * thickness / 2f;

        float xA = x1 + px, yA = y1 + py;
        float xB = x1 - px, yB = y1 - py;
        float xC = x2 - px, yC = y2 - py;
        float xD = x2 + px, yD = y2 + py;

        sr.triangle(xA, yA, xB, yB, xC, yC);
        sr.triangle(xA, yA, xD, yD, xC, yC);
    }
}

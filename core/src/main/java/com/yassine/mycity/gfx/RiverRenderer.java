package com.yassine.mycity.gfx;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.yassine.mycity.world.Board;

import java.util.List;

public class RiverRenderer {

    private final Board board;
    private final int cell;

    public RiverRenderer(Board board, int cell) {
        this.board = board;
        this.cell = cell;
    }

    public void draw(ShapeRenderer sr) {
        List<int[]> path = board.getRiverPath();
        if (path == null || path.size() < 2) return;

        float thick = cell * 0.18f;
        float highlight = cell * 0.08f;

        sr.begin(ShapeRenderer.ShapeType.Filled);

        // main river
        sr.setColor(new Color(0.20f, 0.55f, 0.95f, 1f));
        for (int i = 0; i < path.size() - 1; i++) {
            int[] a = path.get(i);
            int[] b = path.get(i + 1);

            sr.rectLine(
                a[0] * cell, a[1] * cell,
                b[0] * cell, b[1] * cell,
                thick
            );
        }

        // highlight
        sr.setColor(new Color(0.65f, 0.85f, 1.00f, 0.9f));
        for (int i = 0; i < path.size() - 1; i++) {
            int[] a = path.get(i);
            int[] b = path.get(i + 1);

            sr.rectLine(
                a[0] * cell, a[1] * cell,
                b[0] * cell, b[1] * cell,
                highlight
            );
        }

        sr.end();
    }
}

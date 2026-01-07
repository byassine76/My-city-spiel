package com.yassine.mycity.gfx;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.yassine.mycity.world.Board;

import java.util.List;

public class RiverRenderer {

    private final Board board;
    private final int cell;

    // board origin in pixels (because your board now has padding/sidebar)
    private float originX = 0f;
    private float originY = 0f;

    public RiverRenderer(Board board, int cell) {
        this.board = board;
        this.cell = cell;
    }

    public void setOrigin(float originX, float originY) {
        this.originX = originX;
        this.originY = originY;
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
                originX + a[0] * cell, originY + a[1] * cell,
                originX + b[0] * cell, originY + b[1] * cell,
                thick
            );
        }

        // highlight
        sr.setColor(new Color(0.65f, 0.85f, 1.00f, 0.9f));
        for (int i = 0; i < path.size() - 1; i++) {
            int[] a = path.get(i);
            int[] b = path.get(i + 1);

            sr.rectLine(
                originX + a[0] * cell, originY + a[1] * cell,
                originX + b[0] * cell, originY + b[1] * cell,
                highlight
            );
        }

        sr.end();
    }
}

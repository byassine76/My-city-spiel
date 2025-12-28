// core/src/main/java/com/yassine/mycity/gfx/BoardRenderer.java
package com.yassine.mycity.gfx;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.yassine.mycity.rules.Building;
import com.yassine.mycity.rules.Cell;
import com.yassine.mycity.world.Board;
import com.yassine.mycity.world.Terrain;

public class BoardRenderer {
    private final Board board;
    private final Tiles tiles;
    private final int cell;

    public BoardRenderer(Board board, Tiles tiles, int cell) {
        this.board = board;
        this.tiles = tiles;
        this.cell = cell;
    }

    /** Assumes batch.begin() is ALREADY active. */
    public void drawTerrain(SpriteBatch batch) {
        for (int x = 0; x < board.cols; x++) {
            for (int y = 0; y < board.rows; y++) {
                Terrain t = board.getTerrain(x, y);
                switch (t) {
                    case GRASS:    batch.draw(tiles.grass, x*cell, y*cell); break;
                    case FOREST:   batch.draw(tiles.forest, x*cell, y*cell); break;
                    case MOUNTAIN: batch.draw(tiles.mountain, x*cell, y*cell); break;
                    case RIVER:
                        // no longer used (river is drawn by RiverRenderer)
                        batch.draw(tiles.grass, x*cell, y*cell);
                        break;
                }
            }
        }
    }


    /** Assumes batch.begin() is ALREADY active. */
    public void drawPlaced(SpriteBatch batch) {
        for (int x = 0; x < board.cols; x++) {
            for (int y = 0; y < board.rows; y++) {
                if (board.isOccupied(x,y)) {
                    batch.draw(tiles.piece, x*cell, y*cell);
                    batch.draw(tiles.pieceEdge, x*cell, y*cell);
                }
            }
        }
    }

    /** Assumes NO other begin() is active. */
    // gfx/BoardRenderer.java
    public void drawGhostFilled(ShapeRenderer sr, Iterable<Cell> cells, boolean ok) {
        if (ok) sr.setColor(0f, 1f, 0f, 0.25f);
        else    sr.setColor(1f, 0f, 0f, 0.25f);

        for (Cell c : cells) {
            sr.rect(c.x() * cell, c.y() * cell, cell, cell);
        }
    }

    public void drawGhostOutline(ShapeRenderer sr, Iterable<Cell> cells) {
        sr.setColor(new Color(0f, 0f, 0f, 0.4f));
        for (Cell c : cells) {
            sr.rect(c.x() * cell, c.y() * cell, cell, cell);
        }
    }

}

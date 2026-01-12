package com.yassine.mycity.gfx;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.yassine.mycity.model.GameState;
import com.yassine.mycity.rules.Building;
import com.yassine.mycity.rules.Cell;
import com.yassine.mycity.world.Board;
import com.yassine.mycity.world.Terrain;

public class BoardRenderer {

    private final Board board;
    private final Tiles tiles;
    private final int cell;
    private float originX = 0f;
    private float originY = 0f;

    public void setOrigin(float x, float y) {
        this.originX = x;
        this.originY = y;
    }

    public BoardRenderer(Board board, Tiles tiles, int cell) {
        this.board = board;
        this.tiles = tiles;
        this.cell = cell;
    }

    public void drawTerrain(SpriteBatch batch) {
        for (int x = 0; x < board.cols; x++) {
            for (int y = 0; y < board.rows; y++) {
                Terrain t = board.getTerrain(x, y);

                switch (t) {
                    case GRASS:
                        batch.draw(tiles.grass, originX + x * cell, originY + y * cell);
                        break;
                    case FOREST:
                        batch.draw(tiles.forest, originX + x * cell, originY + y * cell);
                        break;
                    case MOUNTAIN:
                        batch.draw(tiles.mountain, originX + x * cell, originY + y * cell);
                        break;
                    case RIVER:
                        batch.draw(tiles.river, originX + x * cell, originY + y * cell);
                        break;
                }
            }
        }
    }

    public void drawDecorations(SpriteBatch batch) {
        for (int x = 0; x < board.cols; x++) {
            for (int y = 0; y < board.rows; y++) {
                float px = originX + x * cell;
                float py = originY + y * cell;

                // Draw trees
                if (board.hasTree(x, y)) {
                    batch.draw(tiles.tree, px, py);
                }

                // Draw rocks
                if (board.hasRock(x, y)) {
                    batch.draw(tiles.rock, px, py);
                }
            }
        }
    }

    public void drawPlaced(SpriteBatch batch, GameState state) {
        // Alle platzierten Gebäude zeichnen
        for (GameState.PlacedBuilding pb : state.placedBuildings) {
            // Zellen des Gebäudes holen
            java.util.List<Cell> cells = pb.building.transformed(
                    pb.x, pb.y, pb.rotation, pb.mirror
            );

            // Richtige Textur basierend auf der Farbe wählen
            Texture pieceTexture;
            switch (pb.building.getColorType()) {
                case YELLOW:
                    pieceTexture = tiles.pieceYellow;
                    break;
                case RED:
                    pieceTexture = tiles.pieceRed;
                    break;
                case BLUE:
                default:
                    pieceTexture = tiles.pieceBlue;
                    break;
            }

            // Jede Zelle des Gebäudes zeichnen
            for (Cell c : cells) {
                float px = originX + c.x() * cell;
                float py = originY + c.y() * cell;
                batch.draw(pieceTexture, px, py);
                batch.draw(tiles.pieceEdge, px, py);
            }
        }
    }

    // Caller must do sr.begin(Filled) before calling
    public void drawGhostFilled(ShapeRenderer sr, Iterable<Cell> cells,
                                Building building, boolean ok) {
        Color ghostColor = building.getGdxColor();
        ghostColor.a = ok ? 0.25f : 0.15f; // Transparenz basierend auf Validität
        sr.setColor(ghostColor);
        for (Cell c : cells) {
            sr.rect(originX + c.x() * cell, originY + c.y() * cell, cell, cell);
        }
    }

    // Caller must do sr.begin(Line) before calling
    public void drawGhostOutline(ShapeRenderer sr, Iterable<Cell> cells,
                                 Building building) {
        Color outlineColor = building.getGdxColor();
        outlineColor.a = 0.6f;
        sr.setColor(outlineColor);
        for (Cell c : cells) {
            sr.rect(originX + c.x() * cell, originY + c.y() * cell, cell, cell);
        }
    }
}

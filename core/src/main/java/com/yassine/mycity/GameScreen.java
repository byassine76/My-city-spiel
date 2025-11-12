package com.yassine.mycity;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Vector3;
import com.yassine.mycity.rules.Building;
import com.yassine.mycity.rules.Cell;
import com.yassine.mycity.rules.Pieces;
import com.yassine.mycity.rules.PlacementValidator;
import com.yassine.mycity.world.Board;
import com.yassine.mycity.world.BoardPatterns;
import com.yassine.mycity.world.Terrain;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.yassine.mycity.gfx.Tiles;
import com.yassine.mycity.gfx.BoardRenderer;


public class GameScreen implements Screen {
    // round/state
    private enum Phase { PLAYING, ROUND_SUMMARY }
    private Phase phase = Phase.PLAYING;
    private int round = 1;
    private Board.ScoreTally lastTally = null;
    private final MyCityGame game;
    private final OrthographicCamera cam;
    private final ShapeRenderer shapes;

    private final int cell = 48;
    private final Board board;

    private final SpriteBatch worldBatch;
    private final Tiles tiles;
    private final BoardRenderer boardRenderer;




    // piece/deck state
    private Building current = Pieces.DECK[0];
    private int deckIdx = 0;
    private Building.Rotation rot = Building.Rotation.R0;
    private boolean mirror = false;
    private boolean firstPlacement = true;

    // hover + validation
    private int hoverX = -1, hoverY = -1;
    private PlacementValidator.Result lastCheck =
        new PlacementValidator.Result(false, PlacementValidator.FailReason.OK);

    // HUD
    private final SpriteBatch hudBatch;
    private final BitmapFont font;
    private final GlyphLayout layout = new GlyphLayout();
    private boolean showHelp = true;
    private int score = 0;
    private int piecesPlaced = 0;

    public GameScreen(MyCityGame game) {
        this.game = game;
        board = new Board(12, 10, -1);            // a bit taller looks better
        BoardPatterns.paintClassic(board, 42L);   // paint like the photo


        cam = new OrthographicCamera();
        cam.setToOrtho(false, board.cols * cell, board.rows * cell);
        shapes = new ShapeRenderer();

        hudBatch = new SpriteBatch();

        worldBatch = new SpriteBatch();
        tiles = new Tiles(cell);
        boardRenderer = new BoardRenderer(board, tiles, cell);

        font = new BitmapFont(); // default font; no external assets needed
        font.setColor(Color.WHITE);

        Gdx.input.setInputProcessor(new InputAdapter() {
            final Vector3 tmp = new Vector3();

            @Override public boolean keyDown(int keycode) {

                if (phase == Phase.ROUND_SUMMARY) {
                    if (keycode == Input.Keys.ENTER) {
                        // Continue to next round
                        round += 1;
                        deckIdx = 0;
                        current = Pieces.DECK[0];
                        rot = Building.Rotation.R0;
                        mirror = false;
                        phase = Phase.PLAYING;
                        refreshCheck();
                    }
                    return true; // block other keys while summary is shown
                }

                if (keycode == Input.Keys.Q)        { rot = rotateCCW(rot); refreshCheck(); return true; }
                else if (keycode == Input.Keys.E)   { rot = rotateCW(rot);  refreshCheck(); return true; }
                else if (keycode == Input.Keys.R)   { mirror = !mirror;     refreshCheck(); return true; }
                else if (keycode == Input.Keys.SPACE) { nextPiece(); return true; }
                else if (keycode == Input.Keys.P) { // Pass: skip piece, -1 score
                    score -= 1;
                    nextPiece();
                    return true;
                } else if (keycode == Input.Keys.H) {
                    showHelp = !showHelp;
                    return true;
                }
                return false;
            }

            @Override public boolean mouseMoved(int sx, int sy) {
                return updateHover(sx, sy, tmp);
            }

            @Override public boolean touchDown(int sx, int sy, int pointer, int button) {
                if (phase != Phase.PLAYING) return false;

                if (!updateHover(sx, sy, tmp)) return false;
                if (lastCheck.ok) {
                    PlacementValidator.commit(board, current, hoverX, hoverY, rot, mirror);
                    firstPlacement = false;
                    piecesPlaced += 1;
                    nextPiece();
                    return true;
                }
                return false;
            }
        });
    }

    private void refreshCheck() {
        if (hoverX >= 0 && hoverY >= 0) {
            lastCheck = PlacementValidator.validate(board, current, hoverX, hoverY, rot, mirror, firstPlacement);
        }
    }

    private boolean updateHover(int sx, int sy, Vector3 tmp) {
        tmp.set(sx, sy, 0);
        cam.unproject(tmp);
        int cx = (int)(tmp.x / cell);
        int cy = (int)(tmp.y / cell);
        if (board.isInside(cx, cy)) {
            hoverX = cx; hoverY = cy;
            lastCheck = PlacementValidator.validate(board, current, hoverX, hoverY, rot, mirror, firstPlacement);
            return true;
        }
        hoverX = hoverY = -1;
        lastCheck = new PlacementValidator.Result(false, PlacementValidator.FailReason.OK);
        return false;
    }

    private void nextPiece() {
        if (phase != Phase.PLAYING) return;

        int oldIdx = deckIdx;
        deckIdx = deckIdx + 1;

        if (deckIdx >= Pieces.DECK.length) {
            endRound();           // show summary overlay
            return;               // don't load a new piece yet
        }

        current = Pieces.DECK[deckIdx];
        rot = Building.Rotation.R0;
        mirror = false;
        refreshCheck();
    }

    private void endRound() {
        lastTally = board.tallyScore();
        int roundScore = lastTally.total();
        score += roundScore;
        phase = Phase.ROUND_SUMMARY;

        // Deck will be reset when we press ENTER to continue
    }




    private static Building.Rotation rotateCW(Building.Rotation r) {
        switch (r) {
            case R0:   return Building.Rotation.R90;
            case R90:  return Building.Rotation.R180;
            case R180: return Building.Rotation.R270;
            default:   return Building.Rotation.R0;
        }
    }

    private static Building.Rotation rotateCCW(Building.Rotation r) {
        switch (r) {
            case R0:   return Building.Rotation.R270;
            case R270: return Building.Rotation.R180;
            case R180: return Building.Rotation.R90;
            default:   return Building.Rotation.R0;
        }
    }

    @Override public void render(float delta) {
        cam.update();
        // wood table background
        shapes.begin(ShapeRenderer.ShapeType.Filled);
        shapes.setColor(0.47f, 0.35f, 0.22f, 1f); // wood base
        shapes.rect(-cell*2, -cell*2, board.cols*cell + cell*4, board.rows*cell + cell*4);
        shapes.setColor(0.35f, 0.26f, 0.16f, 1f); // inner shadow frame
        shapes.rect(-cell*1, -cell*1, board.cols*cell + cell*2, board.rows*cell + cell*2);
        shapes.end();

        hudBatch.setProjectionMatrix(cam.combined);

        worldBatch.setProjectionMatrix(cam.combined);
        shapes.setProjectionMatrix(cam.combined);

// 1) Terrain (SpriteBatch)
        worldBatch.begin();
        boardRenderer.drawTerrain(worldBatch);
        worldBatch.end();

// 2) Optional tree/rock markers (ShapeRenderer)
        shapes.begin(ShapeRenderer.ShapeType.Filled);
        for (int x = 0; x < board.cols; x++) {
            for (int y = 0; y < board.rows; y++) {
                // --- draw double markers for trees and rocks ---
                if (board.hasTree(x, y)) {
                    shapes.setColor(0.05f, 0.95f, 0.25f, 1f); // bright green
                    float cx = x * cell + cell / 2f;
                    float cy = y * cell + cell / 2f;
                    float offset = cell / 5f;

                    // Two tree spots in each tile
                    shapes.circle(cx - offset, cy + offset, cell / 7f);
                    shapes.circle(cx + offset, cy - offset, cell / 7f);
                }

                if (board.hasRock(x, y)) {
                    shapes.setColor(0.90f, 0.90f, 0.95f, 1f); // light gray
                    float cx = x * cell + cell / 2f;
                    float cy = y * cell + cell / 2f;
                    float offset = cell / 5f;

                    // Two rock spots in each tile
                    shapes.circle(cx - offset, cy + offset, cell / 9f);
                    shapes.circle(cx + offset, cy - offset, cell / 9f);
                }

            }
        }
        shapes.end();

// 3) Placed tiles (SpriteBatch)
        worldBatch.begin();
        boardRenderer.drawPlaced(worldBatch);
        worldBatch.end();

// 4) Ghost overlay (ShapeRenderer) — only if hovering
        if (hoverX >= 0 && hoverY >= 0) {
            boardRenderer.drawGhost(shapes,
                current.transformed(hoverX, hoverY, rot, mirror),
                lastCheck.ok);
        }

// 5) Grid lines (ShapeRenderer)
        shapes.begin(ShapeRenderer.ShapeType.Line);
        shapes.setColor(com.badlogic.gdx.graphics.Color.DARK_GRAY);
        for (int x = 0; x <= board.cols; x++) shapes.line(x*cell, 0, x*cell, board.rows*cell);
        for (int y = 0; y <= board.rows; y++) shapes.line(0, y*cell, board.cols*cell, y*cell);
        shapes.end();

        // --- HUD overlay ---
        hudBatch.begin();
        float pad = 10f;
        String info =
            "Deck: " + (deckIdx + 1) + "/" + Pieces.DECK.length +
                "   Rot: " + rot +
                "   Mirror: " + (mirror ? "ON" : "OFF") +
                "   First: " + (firstPlacement ? "YES" : "NO") +
                "   Score: " + score +
                "   Placed: " + piecesPlaced +
                (lastCheck.ok ? "   Status: OK" : "   Status: " + lastCheck.reason);

        layout.setText(font, info);
        font.draw(hudBatch, info, pad, board.rows * cell + pad + layout.height);

        if (showHelp) {
            String help = "[Q]/[E]=Rotate   [R]=Mirror   [SPACE]=Next   [P]=Pass(-1)   [H]=Help   Click=Place";
            layout.setText(font, help);
            font.setColor(Color.LIGHT_GRAY);
            font.draw(hudBatch, help, pad, pad + layout.height);
            font.setColor(Color.WHITE);
        }
        if (phase == Phase.ROUND_SUMMARY && lastTally != null) {
            float w = board.cols * cell;
            float h = board.rows * cell;

            // dim background a bit
            shapes.begin(ShapeRenderer.ShapeType.Filled);
            shapes.setColor(0, 0, 0, 0.45f);
            shapes.rect(0, 0, w, h);
            shapes.end();

            // text lines
            String title = "Round " + round + " Summary";
            String l1 = "+ Trees: " + lastTally.trees + "  (+" + lastTally.trees + ")";
            String l2 = "- Rocks: " + lastTally.rocks + "  (-" + lastTally.rocks + ")";
            String l3 = "- Empty Grass: " + lastTally.emptyGrass + "  (-" + lastTally.emptyGrass + ")";
            String l4 = "Round Score: " + lastTally.total();
            String l5 = "Total Score: " + score;
            String hint = "Press ENTER to continue";

            // measure sizes
            layout.setText(font, title);
            float bw = Math.max(380f, layout.width + 40f);
            String[] lines = new String[]{l1, l2, l3, l4, l5, hint};
            for (int i = 0; i < lines.length; i++) {
                layout.setText(font, lines[i]);
                bw = Math.max(bw, layout.width + 40f);
            }
            float bh = 40f + (lines.length + 1) * 24f + 20f;

            float bx = (w - bw) / 2f;
            float by = (h - bh) / 2f;

            // panel
            shapes.begin(ShapeRenderer.ShapeType.Filled);
            shapes.setColor(0.1f, 0.1f, 0.12f, 0.95f);
            shapes.rect(bx, by, bw, bh);
            shapes.end();

            shapes.begin(ShapeRenderer.ShapeType.Line);
            shapes.setColor(Color.GRAY);
            shapes.rect(bx, by, bw, bh);
            shapes.end();

            // text
            float tx = bx + 20f;
            float ty = by + bh - 20f;
            font.setColor(Color.WHITE);
            font.draw(hudBatch, title, tx, ty);
            ty -= 28f;
            font.setColor(Color.LIME);
            font.draw(hudBatch, l1, tx, ty); ty -= 22f;
            font.setColor(Color.SALMON);
            font.draw(hudBatch, l2, tx, ty); ty -= 22f;
            font.setColor(Color.SALMON);
            font.draw(hudBatch, l3, tx, ty); ty -= 28f;
            font.setColor(Color.WHITE);
            font.draw(hudBatch, l4, tx, ty); ty -= 22f;
            font.draw(hudBatch, l5, tx, ty); ty -= 28f;
            font.setColor(Color.LIGHT_GRAY);
            font.draw(hudBatch, hint, tx, ty);
            font.setColor(Color.WHITE);
        }


        hudBatch.end();
    }

    private Color colorFor(Terrain t) {
        if (t == Terrain.GRASS)    return new Color(0.18f, 0.36f, 0.22f, 1f);
        if (t == Terrain.FOREST)   return new Color(0.10f, 0.26f, 0.14f, 1f);
        if (t == Terrain.MOUNTAIN) return new Color(0.35f, 0.35f, 0.38f, 1f);
        return new Color(0.18f, 0.45f, 0.75f, 1f); // RIVER
    }

    @Override public void resize(int width, int height) {}
    @Override public void show() {}
    @Override public void hide() {}
    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void dispose() {
        worldBatch.dispose();
        tiles.dispose();

        shapes.dispose();
        hudBatch.dispose();
        font.dispose();
    }
}

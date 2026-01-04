package com.yassine.mycity.view;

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
import com.yassine.mycity.MyCityGame;
import com.yassine.mycity.controller.GameController;
import com.yassine.mycity.gfx.BoardRenderer;
import com.yassine.mycity.gfx.Tiles;
import com.yassine.mycity.model.GameState;
import com.yassine.mycity.rules.Cell;
import com.yassine.mycity.rules.Pieces;
import com.yassine.mycity.world.Board;
import com.yassine.mycity.world.BoardPatterns;
import com.yassine.mycity.world.Terrain;
import com.yassine.mycity.gfx.RiverRenderer;

public class GameScreen implements Screen {

    private final MyCityGame game;
    private final OrthographicCamera cam;
    private final ShapeRenderer shapes;
    private final SpriteBatch worldBatch;
    private final SpriteBatch hudBatch;
    private final BitmapFont font;
    private final GlyphLayout layout = new GlyphLayout();
    private final Vector3 tmp = new Vector3();


    private final int cell = 48;


    // MVC
    private final GameState state;
    private final GameController controller;

    // view resources
    private final Board board;
    private final Tiles tiles;
    private final BoardRenderer boardRenderer;


    private final RiverRenderer riverRenderer;




    public GameScreen(MyCityGame game) {
        this.game = game;





        Board b = new Board(11, 11, -1);
        BoardPatterns.paintClassic(b, 42L);
        this.board = b;

        this.state = new GameState(board);
        this.controller = new GameController(state);

        cam = new OrthographicCamera();
        cam.setToOrtho(false, board.cols * cell, board.rows * cell);

        shapes = new ShapeRenderer();
        worldBatch = new SpriteBatch();
        hudBatch = new SpriteBatch();

        tiles = new Tiles(cell);
        boardRenderer = new BoardRenderer(board, tiles, cell);

        this.riverRenderer = new RiverRenderer(board, cell);

        font = new BitmapFont();
        font.setColor(Color.WHITE);

        Gdx.input.setInputProcessor(new InputAdapter() {
            final Vector3 tmp = new Vector3();

            @Override
            public boolean keyDown(int keycode) {
                if (state.phase == GameState.Phase.ROUND_SUMMARY) {
                    if (keycode == Input.Keys.ENTER) controller.continueAfterSummary();
                    return true;
                }

                switch (keycode) {
                    case Input.Keys.Q: controller.rotateCCW(); return true;
                    case Input.Keys.E: controller.rotateCW(); return true;
                    case Input.Keys.R: controller.toggleMirror(); return true;
                    case Input.Keys.SPACE: controller.nextPiece(); return true;
                    case Input.Keys.P: controller.pass(); return true;
                    case Input.Keys.H:
                        state.showHelp = !state.showHelp;
                        return true;
                    default: return false;
                }
            }

            @Override
            public boolean mouseMoved(int sx, int sy) {
                tmp.set(sx, sy, 0);
                cam.unproject(tmp);
                int gx = (int) (tmp.x / cell);
                int gy = (int) (tmp.y / cell);
                controller.updateHover(gx, gy);
                return true;
            }

            @Override
            public boolean touchDown(int sx, int sy, int pointer, int button) {
                if (state.phase != GameState.Phase.PLAYING) return false;
                tmp.set(sx, sy, 0);
                cam.unproject(tmp);
                int gx = (int) (tmp.x / cell);
                int gy = (int) (tmp.y / cell);
                controller.updateHover(gx, gy);
                return controller.tryPlaceAtHover();
            }
        });
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0.12f, 0.13f, 0.15f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        cam.update();

        // Keep hover updated even if mouseMoved event is not fired
        Vector3 tmp = new Vector3(Gdx.input.getX(), Gdx.input.getY(), 0);
        cam.unproject(tmp);
        int gx = (int)(tmp.x / cell);
        int gy = (int)(tmp.y / cell);
        controller.updateHover(gx, gy);

        tmp.set(Gdx.input.getX(), Gdx.input.getY(), 0);
        cam.unproject(tmp);
        controller.updateHover((int)(tmp.x / cell), (int)(tmp.y / cell));



        worldBatch.setProjectionMatrix(cam.combined);
        shapes.setProjectionMatrix(cam.combined);
        hudBatch.setProjectionMatrix(cam.combined);

        // wood background
        shapes.begin(ShapeRenderer.ShapeType.Filled);
        shapes.setColor(0.47f, 0.35f, 0.22f, 1f);
        shapes.rect(-cell * 2, -cell * 2, board.cols * cell + cell * 4, board.rows * cell + cell * 4);
        shapes.setColor(0.35f, 0.26f, 0.16f, 1f);
        shapes.rect(-cell, -cell, board.cols * cell + cell * 2, board.rows * cell + cell * 2);
        shapes.end();

        // terrain + placed
        worldBatch.begin();
        boardRenderer.drawTerrain(worldBatch);
        boardRenderer.drawPlaced(worldBatch);
        worldBatch.end();

        worldBatch.begin();
        boardRenderer.drawTerrain(worldBatch);
        boardRenderer.drawPlaced(worldBatch);
        worldBatch.end();

// draw river line between tiles
        riverRenderer.draw(shapes);

        // tree/rock markers
        shapes.begin(ShapeRenderer.ShapeType.Filled);
        for (int x = 0; x < board.cols; x++) {
            for (int y = 0; y < board.rows; y++) {
                if (board.hasTree(x, y)) {
                    shapes.setColor(0.05f, 0.95f, 0.25f, 1f);
                    float cx = x * cell + cell / 2f;
                    float cy = y * cell + cell / 2f;
                    float offset = cell / 5f;
                    shapes.circle(cx - offset, cy + offset, cell / 7f);
                    shapes.circle(cx + offset, cy - offset, cell / 7f);
                } else if (board.hasRock(x, y)) {
                    shapes.setColor(0.90f, 0.90f, 0.95f, 1f);
                    float cx = x * cell + cell / 2f;
                    float cy = y * cell + cell / 2f;
                    float offset = cell / 5f;
                    shapes.circle(cx - offset, cy + offset, cell / 9f);
                    shapes.circle(cx + offset, cy - offset, cell / 9f);
                }
            }
        }
        shapes.end();



// markers, ghost, grid continue after this...


        // ghost overlay (reads from MODEL)
        // --- 3) Ghost overlay ---
        if (state.hoverX >= 0 && state.hoverY >= 0 && state.current != null) {
            shapes.begin(ShapeRenderer.ShapeType.Filled);
            boardRenderer.drawGhostFilled(
                    shapes,
                    state.current.transformed(
                            state.hoverX,
                            state.hoverY,
                            state.rotation,
                            state.mirror
                    ),
                    state.lastCheck.ok
            );
            shapes.end();

            shapes.begin(ShapeRenderer.ShapeType.Line);
            boardRenderer.drawGhostOutline(
                    shapes,
                    state.current.transformed(
                            state.hoverX,
                            state.hoverY,
                            state.rotation,
                            state.mirror
                    )
            );
            shapes.end();
        }



        // grid
        shapes.begin(ShapeRenderer.ShapeType.Line);
        shapes.setColor(Color.DARK_GRAY);
        for (int x = 0; x <= board.cols; x++) shapes.line(x * cell, 0, x * cell, board.rows * cell);
        for (int y = 0; y <= board.rows; y++) shapes.line(0, y * cell, board.cols * cell, y * cell);
        shapes.end();

        // HUD
        hudBatch.begin();
        float pad = 10f;

        String info =
            "Deck: " + (state.deckIdx + 1) + "/" + Pieces.DECK.length +
                "   Rot: " + state.rotation +
                "   Mirror: " + (state.mirror ? "ON" : "OFF") +
                "   First: " + (state.firstPlacement ? "YES" : "NO") +
                "   Score: " + state.score +
                "   Placed: " + state.piecesPlaced +
                (state.lastCheck.ok ? "   Status: OK" : "   Status: " + state.lastCheck.reason);

        layout.setText(font, info);
        font.setColor(Color.WHITE);
        font.draw(hudBatch, info, pad, board.rows * cell + pad + layout.height);

        if (state.showHelp) {
            String help = "[Q]/[E]=Rotate   [R]=Mirror   [SPACE]=Next   [P]=Pass(-1)   [H]=Help   Click=Place";
            layout.setText(font, help);
            font.setColor(Color.LIGHT_GRAY);
            font.draw(hudBatch, help, pad, pad + layout.height);
            font.setColor(Color.WHITE);
        }

        // round summary overlay
        if (state.phase == GameState.Phase.ROUND_SUMMARY && state.lastTally != null) {
            float w = board.cols * cell;
            float h = board.rows * cell;

            shapes.begin(ShapeRenderer.ShapeType.Filled);
            shapes.setColor(0, 0, 0, 0.45f);
            shapes.rect(0, 0, w, h);
            shapes.end();

            String title = "Round " + state.round + " Summary";
            String l1 = "+ Trees: " + state.lastTally.trees + "  (+" + state.lastTally.trees + ")";
            String l2 = "- Rocks: " + state.lastTally.rocks + "  (-" + state.lastTally.rocks + ")";
            String l3 = "- Empty Grass: " + state.lastTally.emptyGrass + "  (-" + state.lastTally.emptyGrass + ")";
            String l4 = "Round Score: " + state.lastTally.total();
            String l5 = "Total Score: " + state.score;
            String hint = "Press ENTER to continue";

            layout.setText(font, title);
            float bw = Math.max(380f, layout.width + 40f);
            String[] lines = new String[]{l1, l2, l3, l4, l5, hint};
            for (String line : lines) {
                layout.setText(font, line);
                bw = Math.max(bw, layout.width + 40f);
            }
            float bh = 40f + (lines.length + 1) * 24f + 20f;

            float bx = (w - bw) / 2f;
            float by = (h - bh) / 2f;

            shapes.begin(ShapeRenderer.ShapeType.Filled);
            shapes.setColor(0.1f, 0.1f, 0.12f, 0.95f);
            shapes.rect(bx, by, bw, bh);
            shapes.end();

            shapes.begin(ShapeRenderer.ShapeType.Line);
            shapes.setColor(Color.GRAY);
            shapes.rect(bx, by, bw, bh);
            shapes.end();

            float tx = bx + 20f;
            float ty = by + bh - 20f;
            font.setColor(Color.WHITE);
            font.draw(hudBatch, title, tx, ty);
            ty -= 28f;

            font.setColor(Color.LIME);
            font.draw(hudBatch, l1, tx, ty); ty -= 22f;

            font.setColor(Color.SALMON);
            font.draw(hudBatch, l2, tx, ty); ty -= 22f;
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
        if (t == Terrain.GRASS) return new Color(0.18f, 0.36f, 0.22f, 1f);
        if (t == Terrain.FOREST) return new Color(0.10f, 0.26f, 0.14f, 1f);
        if (t == Terrain.MOUNTAIN) return new Color(0.35f, 0.35f, 0.38f, 1f);
        return new Color(0.18f, 0.45f, 0.75f, 1f);
    }

    @Override public void resize(int width, int height) {}
    @Override public void show() {}
    @Override public void hide() {}
    @Override public void pause() {}
    @Override public void resume() {}

    @Override
    public void dispose() {
        worldBatch.dispose();
        tiles.dispose();
        shapes.dispose();
        hudBatch.dispose();
        font.dispose();
    }
}

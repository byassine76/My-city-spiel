package com.yassine.mycity.view;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Vector3;
import com.yassine.mycity.controller.GameController;
import com.yassine.mycity.gfx.BoardRenderer;
import com.yassine.mycity.gfx.RiverRenderer;
import com.yassine.mycity.gfx.Tiles;
import com.yassine.mycity.model.GameState;
import com.yassine.mycity.rules.Building;
import com.yassine.mycity.rules.Cell;
import com.yassine.mycity.rules.Pieces;
import com.yassine.mycity.world.Board;
import com.yassine.mycity.world.BoardPatterns;

public class GameScreen implements Screen {

    // Render
    private final OrthographicCamera cam;
    private final ShapeRenderer shapes;
    private final SpriteBatch worldBatch;
    private final SpriteBatch hudBatch;
    private final BitmapFont font;
    private final GlyphLayout layout = new GlyphLayout();

    // Logo
    private Texture logoTexture;

    // Board
    private final int cell = 48;
    private final int boardCols = 11;
    private final int boardRows = 11;

    // Padding / frame
    private final int framePad = 60;
    private final int panelW = 260;

    // MVC
    private final Board board;
    private final GameState state;
    private final GameController controller;

    private final Tiles tiles;
    private final BoardRenderer boardRenderer;
    private final RiverRenderer riverRenderer;

    private boolean showHelp = true;

    // Board origin inside the world
    private final float boardOx;
    private final float boardOy;

    public GameScreen() {
        board = new Board(boardCols, boardRows, -1);
        BoardPatterns.paintClassic(board, 42L);

        state = new GameState(board);
        controller = new GameController(state);

        tiles = new Tiles(cell);
        boardRenderer = new BoardRenderer(board, tiles, cell);
        riverRenderer = new RiverRenderer(board, cell);

        shapes = new ShapeRenderer();
        worldBatch = new SpriteBatch();
        hudBatch = new SpriteBatch();
        font = new BitmapFont();
        font.setColor(Color.WHITE);

        // Load logo - place your logo.png in the assets folder
        try {
            logoTexture = new Texture(Gdx.files.internal("logoo.png"));
        } catch (Exception e) {
            System.out.println("Logo not found, continuing without logo");
            logoTexture = null;
        }

        // Board placed inside a beige padding, plus right panel
        boardOx = framePad;
        boardOy = framePad;

        boardRenderer.setOrigin(boardOx, boardOy);
        riverRenderer.setOrigin(boardOx, boardOy);

        float worldW = framePad + boardCols * cell + framePad + panelW;
        float worldH = framePad + boardRows * cell + framePad;

        cam = new OrthographicCamera();
        cam.setToOrtho(false, worldW, worldH);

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
                    case Input.Keys.P: controller.pass(); return true;
                    case Input.Keys.H: showHelp = !showHelp; return true;
                }
                return false;
            }

            @Override
            public boolean mouseMoved(int sx, int sy) {
                tmp.set(sx, sy, 0);
                cam.unproject(tmp);

                int gx = (int) ((tmp.x - boardOx) / cell);
                int gy = (int) ((tmp.y - boardOy) / cell);
                controller.updateHover(gx, gy);
                return true;
            }

            @Override
            public boolean touchDown(int sx, int sy, int pointer, int button) {
                tmp.set(sx, sy, 0);
                cam.unproject(tmp);

                int gx = (int) ((tmp.x - boardOx) / cell);
                int gy = (int) ((tmp.y - boardOy) / cell);
                controller.updateHover(gx, gy);
                return controller.tryPlaceAtHover();
            }
        });
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0.10f, 0.10f, 0.11f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        cam.update();
        worldBatch.setProjectionMatrix(cam.combined);
        shapes.setProjectionMatrix(cam.combined);
        hudBatch.setProjectionMatrix(cam.combined);

        float boardW = boardCols * cell;
        float boardH = boardRows * cell;

        // 1) Draw table + beige padding areas
        shapes.begin(ShapeRenderer.ShapeType.Filled);

        // Table background (dark wood)
        shapes.setColor(0.30f, 0.22f, 0.14f, 1f);
        shapes.rect(0, 0, cam.viewportWidth, cam.viewportHeight);

        // Beige padding frame
        shapes.setColor(0.86f, 0.80f, 0.67f, 1f);
        shapes.rect(boardOx - 20, boardOy - 20, boardW + 40, boardH + 40);

        // Inner shadow border around the board area
        shapes.setColor(0.74f, 0.67f, 0.55f, 1f);
        shapes.rect(boardOx - 10, boardOy - 10, boardW + 20, boardH + 20);

        // Right panel background (beige like board)
        float panelX = boardOx + boardW + 40;
        float panelY = boardOy - 20;
        float panelH = boardH + 40;
        shapes.setColor(0.86f, 0.80f, 0.67f, 1f);
        shapes.rect(panelX, panelY, panelW - 60, panelH);

        shapes.end();

        // 2) Terrain + placed buildings
        worldBatch.begin();
        boardRenderer.drawTerrain(worldBatch);
        boardRenderer.drawPlaced(worldBatch, state);
        worldBatch.end();

        // 2.5) DRAW RIVER LINE
        riverRenderer.draw(shapes);

        // 2.6) Draw trees and rocks on top of terrain
        worldBatch.begin();
        boardRenderer.drawDecorations(worldBatch);
        worldBatch.end();

        // 3) Ghost preview (in Gebäudefarbe)
        if (state.hoverX >= 0 && state.hoverY >= 0) {
            Iterable<Cell> ghostCells = state.current.transformed(
                state.hoverX, state.hoverY, state.rotation, state.mirror
            );

            shapes.begin(ShapeRenderer.ShapeType.Filled);
            boardRenderer.drawGhostFilled(shapes, ghostCells, state.current,
                state.lastCheck.ok);
            shapes.end();

            shapes.begin(ShapeRenderer.ShapeType.Line);
            boardRenderer.drawGhostOutline(shapes, ghostCells, state.current);
            shapes.end();
        }

        // 4) Grid lines (on top)
        shapes.begin(ShapeRenderer.ShapeType.Line);
        shapes.setColor(new Color(0f, 0f, 0f, 0.35f));
        for (int x = 0; x <= boardCols; x++) {
            float px = boardOx + x * cell;
            shapes.line(px, boardOy, px, boardOy + boardH);
        }
        for (int y = 0; y <= boardRows; y++) {
            float py = boardOy + y * cell;
            shapes.line(boardOx, py, boardOx + boardW, py);
        }
        shapes.end();

        // 5) HUD and right panel content
        hudBatch.begin();

        float topY = boardOy + boardH + 15;

        // Draw logo at the top if available
        float logoHeight = 0;
        if (logoTexture != null) {
            // Logo dimensions - adjusted for the round coin logo
            float logoSize = 100; // Square size for the round coin
            float logoX = panelX + (panelW - 60 - logoSize) / 2; // Center horizontally
            float logoY = topY - logoSize - 5; // Position at top with small padding

            hudBatch.draw(logoTexture, logoX, logoY, logoSize, logoSize);
            logoHeight = logoSize + 15; // Logo height + spacing
        }

        // Adjust text position to be below logo
        float textStartY = topY - logoHeight - 10;

        String title = "My City";
        font.setColor(Color.BLACK);
        font.draw(hudBatch, title, panelX + 12, textStartY);

        font.setColor(Color.BLACK);
        font.draw(hudBatch, "Episode: " + state.round, panelX + 12, textStartY - 30);
        font.draw(hudBatch, "Score: " + state.score, panelX + 12, textStartY - 55);
        font.draw(hudBatch,
            "Deck: " + (state.deckIdx + 1) + "/" + Pieces.DECK.length,
            panelX + 12, textStartY - 80);

        font.draw(hudBatch, "Next piece:", panelX + 12, textStartY - 115);

        // Gebäudefarbe anzeigen
        if (state.current != null) {
            String colorName = "";
            switch (state.current.getColorType()) {
                case YELLOW: colorName = "Yellow"; break;
                case RED: colorName = "Red"; break;
                case BLUE: colorName = "Blue"; break;
            }
            font.draw(hudBatch, "Color: " + colorName, panelX + 12, textStartY - 140);
        }

        // Next piece preview box
        float boxX = panelX + 12;
        float boxY = textStartY - 260;
        float boxW = 160;
        float boxH = 130;

        hudBatch.end();

        // Draw preview background using shapes
        shapes.begin(ShapeRenderer.ShapeType.Filled);
        shapes.setColor(0.95f, 0.92f, 0.82f, 1f);
        shapes.rect(boxX, boxY, boxW, boxH);
        shapes.end();

        shapes.begin(ShapeRenderer.ShapeType.Line);
        shapes.setColor(new Color(0f, 0f, 0f, 0.35f));
        shapes.rect(boxX, boxY, boxW, boxH);
        shapes.end();

        // Draw the preview piece
        Building next = state.nextPiecePreview();
        if (next != null) {
            drawMiniPiecePreview(next, boxX + 20, boxY + 20);
        }

        // Bottom help text
        hudBatch.begin();
        font.setColor(Color.WHITE);
        if (showHelp) {
            String help = "[Q]/[E]=Rotate  [R]=Mirror  [P]=Pass(-1)  [H]=Hide/Show Help  Click=Place  Enter=Clear Board & Next round";
            layout.setText(font, help);
            font.draw(hudBatch, help, boardOx, 22);
        }
        hudBatch.end();
    }

    private void drawMiniPiecePreview(Building piece, float px, float py) {
        final float mini = 18;
        java.util.List<Cell> cells = piece.transformed(0, 0, Building.Rotation.R0, false);

        int minX = Integer.MAX_VALUE, minY = Integer.MAX_VALUE;
        int maxX = Integer.MIN_VALUE, maxY = Integer.MIN_VALUE;
        for (Cell c : cells) {
            minX = Math.min(minX, c.x());
            minY = Math.min(minY, c.y());
            maxX = Math.max(maxX, c.x());
            maxY = Math.max(maxY, c.y());
        }

        Color pieceColor = piece.getGdxColor();

        shapes.begin(ShapeRenderer.ShapeType.Filled);
        shapes.setColor(pieceColor);
        for (Cell c : cells) {
            float x = px + (c.x() - minX) * mini;
            float y = py + (c.y() - minY) * mini;
            shapes.rect(x, y, mini, mini);
        }
        shapes.end();

        shapes.begin(ShapeRenderer.ShapeType.Line);
        shapes.setColor(new Color(0f, 0f, 0f, 0.35f));
        for (Cell c : cells) {
            float x = px + (c.x() - minX) * mini;
            float y = py + (c.y() - minY) * mini;
            shapes.rect(x, y, mini, mini);
        }
        shapes.end();
    }

    @Override public void resize(int width, int height) {}
    @Override public void show() {}
    @Override public void hide() {}
    @Override public void pause() {}
    @Override public void resume() {}

    @Override
    public void dispose() {
        worldBatch.dispose();
        hudBatch.dispose();
        shapes.dispose();
        tiles.dispose();
        font.dispose();
        if (logoTexture != null) {
            logoTexture.dispose();
        }
    }
}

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
import com.yassine.mycity.MyCityGame;
import com.yassine.mycity.controller.MultiPlayerGameController;
import com.yassine.mycity.gfx.BoardRenderer;
import com.yassine.mycity.gfx.RiverRenderer;
import com.yassine.mycity.gfx.Tiles;
import com.yassine.mycity.model.MultiPlayerGameState;
import com.yassine.mycity.model.Player;
import com.yassine.mycity.rules.Building;
import com.yassine.mycity.rules.Cell;
import com.yassine.mycity.rules.Pieces;

import java.util.List;

public class MultiPlayerGameScreen implements Screen {

    private final MyCityGame game;
    private final List<Player> initialPlayers;

    private final OrthographicCamera cam;
    private final ShapeRenderer shapes;
    private final SpriteBatch worldBatch;
    private final SpriteBatch hudBatch;
    private final BitmapFont font;
    private final GlyphLayout layout = new GlyphLayout();

    private Texture logoTexture;

    private final int cell = 48;
    private final int boardCols = 11;
    private final int boardRows = 11;

    private final int framePad = 60;
    private final int panelW = 260;

    private MultiPlayerGameState state;
    private MultiPlayerGameController controller;

    private Tiles tiles;
    private BoardRenderer boardRenderer;
    private RiverRenderer riverRenderer;

    private boolean showHelp = true;

    private final float boardOx;
    private final float boardOy;

    public MultiPlayerGameScreen(MyCityGame game, List<Player> players) {
        this.game = game;
        this.initialPlayers = players;

        state = new MultiPlayerGameState(players);
        controller = new MultiPlayerGameController(state);

        tiles = new Tiles(cell);
        boardRenderer = new BoardRenderer(state.getCurrentPlayer().board, tiles, cell);
        riverRenderer = new RiverRenderer(state.getCurrentPlayer().board, cell);

        shapes = new ShapeRenderer();
        worldBatch = new SpriteBatch();
        hudBatch = new SpriteBatch();
        font = new BitmapFont();
        font.setColor(Color.WHITE);

        try {
            logoTexture = new Texture(Gdx.files.internal("logoo.png"));
        } catch (Exception e) {
            System.out.println("Logo not found, continuing without logo");
            logoTexture = null;
        }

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
                if (state.phase == MultiPlayerGameState.Phase.ROUND_SUMMARY) {
                    if (keycode == Input.Keys.ENTER) controller.continueAfterSummary();
                    return true;
                }

                switch (keycode) {
                    case Input.Keys.Q: controller.rotateCCW(); return true;
                    case Input.Keys.E: controller.rotateCW(); return true;
                    case Input.Keys.R: controller.toggleMirror(); return true;
                    case Input.Keys.P: controller.pass(); return true;
                    case Input.Keys.H: showHelp = !showHelp; return true;
                    case Input.Keys.ESCAPE:
                        game.setScreen(new PlayerSetupScreen(game));
                        return true;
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

    private void updateBoardForCurrentPlayer() {
        Player currentPlayer = state.getCurrentPlayer();
        boardRenderer.setBoard(currentPlayer.board);
        riverRenderer.setBoard(currentPlayer.board);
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

        shapes.begin(ShapeRenderer.ShapeType.Filled);

        shapes.setColor(0.30f, 0.22f, 0.14f, 1f);
        shapes.rect(0, 0, cam.viewportWidth, cam.viewportHeight);

        shapes.setColor(0.86f, 0.80f, 0.67f, 1f);
        shapes.rect(boardOx - 20, boardOy - 20, boardW + 40, boardH + 40);

        shapes.setColor(0.74f, 0.67f, 0.55f, 1f);
        shapes.rect(boardOx - 10, boardOy - 10, boardW + 20, boardH + 20);

        float panelX = boardOx + boardW + 40;
        float panelY = boardOy - 20;
        float panelH = boardH + 40;
        shapes.setColor(0.86f, 0.80f, 0.67f, 1f);
        shapes.rect(panelX, panelY, panelW - 60, panelH);

        shapes.end();

        // WICHTIG: Board für aktuellen Spieler aktualisieren VOR dem Rendern
        updateBoardForCurrentPlayer();

        worldBatch.begin();
        boardRenderer.drawTerrain(worldBatch);

        Player currentPlayer = state.getCurrentPlayer();
        for (MultiPlayerGameState.PlacedBuilding pb : state.allPlacedBuildings) {
            if (pb.playerColor.equals(currentPlayer.color)) {
                List<Cell> cells = pb.building.transformed(
                    pb.x, pb.y, pb.rotation, pb.mirror
                );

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

                for (Cell c : cells) {
                    float px = boardOx + c.x() * cell;
                    float py = boardOy + c.y() * cell;
                    worldBatch.draw(pieceTexture, px, py);
                    worldBatch.draw(tiles.pieceEdge, px, py);
                }
            }
        }
        worldBatch.end();

        riverRenderer.draw(shapes);

        worldBatch.begin();
        boardRenderer.drawDecorations(worldBatch);
        worldBatch.end();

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

        hudBatch.begin();

        float topY = boardOy + boardH + 15;

        float logoHeight = 0;
        if (logoTexture != null) {
            float logoSize = 100;
            float logoX = panelX + (panelW - 60 - logoSize) / 2;
            float logoY = topY - logoSize - 5;

            hudBatch.draw(logoTexture, logoX, logoY, logoSize, logoSize);
            logoHeight = logoSize + 15;
        }

        float textStartY = topY - logoHeight - 10;

        String title = "My City - Multiplayer";
        font.setColor(Color.BLACK);
        font.draw(hudBatch, title, panelX + 12, textStartY);

        Player current = state.getCurrentPlayer();
        font.setColor(getPlayerColor(current.color));
        font.draw(hudBatch, "Current Player: " + current.name, panelX + 12, textStartY - 30);

        font.setColor(Color.BLACK);
        font.draw(hudBatch, "Episode: " + state.round, panelX + 12, textStartY - 60);
        font.draw(hudBatch, "Deck: " + (state.deckIdx + 1) + "/" + Pieces.DECK.length,
            panelX + 12, textStartY - 90);

        // PUNKTE ALLER SPIELER ANZEIGEN
        font.setColor(Color.BLACK);
        font.draw(hudBatch, "Scores:", panelX + 12, textStartY - 130);
        float scoreY = textStartY - 155;
        for (Player player : state.players) {
            Color playerColor = getPlayerColor(player.color);
            String playerScore = player.name + ": " + player.score + " pts";

            // Schatten für bessere Lesbarkeit
            font.setColor(Color.BLACK);
            font.draw(hudBatch, playerScore, panelX + 12 + 1, scoreY - 1);

            // Text in Spielerfarbe
            font.setColor(playerColor);
            font.draw(hudBatch, playerScore, panelX + 12, scoreY);
            scoreY -= 25;
        }

        if (state.current != null) {
            font.setColor(Color.BLACK);
            String colorName = "";
            switch (state.current.getColorType()) {
                case YELLOW: colorName = "Yellow"; break;
                case RED: colorName = "Red"; break;
                case BLUE: colorName = "Blue"; break;
            }
            font.draw(hudBatch, "Piece Color: " + colorName, panelX + 12, scoreY - 20);
        }

        // Vorschau-Box an unteren Rand des Panels verschieben
        float boxX = panelX + 12;
        float boxY = panelY + 20;  // Unterer Rand des Panels
        float boxW = 160;
        float boxH = 130;

        hudBatch.end();

        shapes.begin(ShapeRenderer.ShapeType.Filled);
        shapes.setColor(0.95f, 0.92f, 0.82f, 1f);
        shapes.rect(boxX, boxY, boxW, boxH);
        shapes.end();

        shapes.begin(ShapeRenderer.ShapeType.Line);
        shapes.setColor(new Color(0f, 0f, 0f, 0.35f));
        shapes.rect(boxX, boxY, boxW, boxH);
        shapes.end();

        Building next = state.nextPiecePreview();
        if (next != null) {
            drawMiniPiecePreview(next, boxX + 20, boxY + 20);
        }

        // Hilfe nur während des Spielens anzeigen
        if (state.phase == MultiPlayerGameState.Phase.PLAYING) {
            hudBatch.begin();
            font.setColor(Color.WHITE);
            if (showHelp) {
                String help = "[Q]/[E]=Rotate  [R]=Mirror  [P]=Pass(-1)  [H]=Hide/Show Help  [ESC]=Back to Setup  Click=Place  Enter=Next round";
                layout.setText(font, help);
                font.draw(hudBatch, help, boardOx, 22);
            }
            hudBatch.end();
        }

        // RUNDEN-ZUSAMMENFASSUNG ANZEIGEN
        if (state.phase == MultiPlayerGameState.Phase.ROUND_SUMMARY) {
            // Overlay
            shapes.begin(ShapeRenderer.ShapeType.Filled);
            shapes.setColor(0, 0, 0, 0.7f);
            shapes.rect(0, 0, cam.viewportWidth, cam.viewportHeight);
            shapes.end();

            hudBatch.begin();

            // Titel
            font.setColor(Color.WHITE);
            font.getData().setScale(2.0f);
            String summaryTitle = "Round " + (state.round - 1) + " Summary";
            layout.setText(font, summaryTitle);
            float titleX = cam.viewportWidth / 2 - layout.width / 2;
            float titleY = cam.viewportHeight - 150;
            font.draw(hudBatch, summaryTitle, titleX, titleY);
            font.getData().setScale(1.0f);

            // Spieler-Punkte
            float startY = titleY - 100;
            for (int i = 0; i < state.players.size(); i++) {
                Player player = state.players.get(i);
                font.setColor(getPlayerColor(player.color));
                String playerSummary = player.name + ": " + player.score + " points";
                layout.setText(font, playerSummary);
                float x = cam.viewportWidth / 2 - layout.width / 2;
                float y = startY - i * 40;
                font.draw(hudBatch, playerSummary, x, y);
            }

            // Anleitung
            font.setColor(Color.YELLOW);
            String continueText = "Press ENTER to start next round";
            layout.setText(font, continueText);
            float continueX = cam.viewportWidth / 2 - layout.width / 2;
            float continueY = startY - state.players.size() * 40 - 30;
            font.draw(hudBatch, continueText, continueX, continueY);

            hudBatch.end();
        }
    }

    private Color getPlayerColor(String colorName) {
        switch (colorName.toLowerCase()) {
            case "red": return Color.RED;
            case "blue": return Color.BLUE;
            case "green": return Color.GREEN;
            case "yellow": return Color.YELLOW;
            default: return Color.WHITE;
        }
    }

    private void drawMiniPiecePreview(Building piece, float px, float py) {
        final float mini = 18;
        List<Cell> cells = piece.transformed(0, 0, Building.Rotation.R0, false);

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

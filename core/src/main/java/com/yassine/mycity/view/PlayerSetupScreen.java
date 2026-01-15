package com.yassine.mycity.view;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.yassine.mycity.MyCityGame;
import com.yassine.mycity.model.Player;

import java.util.ArrayList;
import java.util.List;

public class PlayerSetupScreen implements Screen {

    private final MyCityGame game;
    private final OrthographicCamera cam;
    private final SpriteBatch batch;
    private final BitmapFont font;
    private final ShapeRenderer shapes;
    private final GlyphLayout layout = new GlyphLayout();

    private Texture logoTexture;
    private Texture backgroundTexture;

    private int playerCount = 2;
    private final String[] playerNames = new String[4];
    private final String[] playerColors = {"Red", "Blue", "Green", "Yellow"};
    private int currentNameIndex = 0;
    private StringBuilder currentInput = new StringBuilder();

    private final float buttonWidth = 300;
    private final float buttonHeight = 60;
    private final float buttonSpacing = 20;

    public PlayerSetupScreen(MyCityGame game) {
        this.game = game;

        cam = new OrthographicCamera();
        cam.setToOrtho(false, 1024, 768);

        batch = new SpriteBatch();
        font = new BitmapFont();
        font.setColor(Color.WHITE);
        font.getData().setScale(1.5f);

        shapes = new ShapeRenderer();

        // Initialize player names
        for (int i = 0; i < 4; i++) {
            playerNames[i] = "Player " + (i + 1);
        }

        // Load textures
        try {
            logoTexture = new Texture(Gdx.files.internal("logoo.png"));
        } catch (Exception e) {
            System.out.println("Logo not found");
            logoTexture = null;
        }

        try {
            backgroundTexture = new Texture(Gdx.files.internal("board/forest.jpg"));
        } catch (Exception e) {
            System.out.println("Background not found");
            backgroundTexture = null;
        }

        Gdx.input.setInputProcessor(new com.badlogic.gdx.InputAdapter() {
            @Override
            public boolean keyDown(int keycode) {
                if (currentNameIndex < playerCount) {
                    if (keycode == Input.Keys.ENTER) {
                        // Save current name and move to next
                        if (currentInput.length() > 0) {
                            playerNames[currentNameIndex] = currentInput.toString();
                        }
                        currentInput.setLength(0);
                        currentNameIndex++;

                        // If all names entered, start game
                        if (currentNameIndex >= playerCount) {
                            startGame();
                        }
                        return true;
                    } else if (keycode == Input.Keys.BACKSPACE) {
                        if (currentInput.length() > 0) {
                            currentInput.deleteCharAt(currentInput.length() - 1);
                        }
                        return true;
                    }
                }

                // Player count selection
                if (keycode >= Input.Keys.NUM_1 && keycode <= Input.Keys.NUM_4) {
                    playerCount = keycode - Input.Keys.NUM_1 + 1;
                    currentNameIndex = 0;
                    currentInput.setLength(0);
                    return true;
                }

                return false;
            }

            @Override
            public boolean keyTyped(char character) {
                if (currentNameIndex < playerCount) {
                    // More characters allowed
                    if (character >= 32 && character <= 126 && character != '`' && character != '~') {
                        // Limit max length
                        if (currentInput.length() < 15) {
                            currentInput.append(character);
                            return true;
                        }
                    }
                }
                return false;
            }
        });
    }

    private void startGame() {
        List<Player> players = new ArrayList<>();
        for (int i = 0; i < playerCount; i++) {
            players.add(new Player(playerNames[i], playerColors[i]));
        }
        game.setScreen(new MultiPlayerGameScreen(game, players));
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0.1f, 0.1f, 0.12f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        cam.update();
        batch.setProjectionMatrix(cam.combined);
        shapes.setProjectionMatrix(cam.combined);

        float centerX = cam.viewportWidth / 2;

        // Draw background
        if (backgroundTexture != null) {
            batch.begin();
            batch.draw(backgroundTexture, 0, 0, cam.viewportWidth, cam.viewportHeight);
            batch.end();
        }

        // Draw dark overlay
        shapes.begin(ShapeRenderer.ShapeType.Filled);
        shapes.setColor(0f, 0f, 0f, 0.7f);
        shapes.rect(0, 0, cam.viewportWidth, cam.viewportHeight);
        shapes.end();

        // Zeichne alle UI-Elemente in einem Batch-Block
        batch.begin();

        // Draw logo
        if (logoTexture != null) {
            float logoSize = 150;
            float logoX = centerX - logoSize / 2;
            float logoY = cam.viewportHeight - logoSize - 50;
            batch.draw(logoTexture, logoX, logoY, logoSize, logoSize);
        }

        // Draw title
        font.setColor(Color.WHITE);
        String title = "My City - Multiplayer Setup";
        layout.setText(font, title);
        font.draw(batch, title, centerX - layout.width / 2, cam.viewportHeight - 200);

        // Draw player count selection
        font.setColor(Color.LIGHT_GRAY);
        String playerCountText = "Select Number of Players (1-4):";
        layout.setText(font, playerCountText);
        font.draw(batch, playerCountText, centerX - layout.width / 2, 500);

        // Draw player count buttons (nur Text, die Formen werden separat gezeichnet)
        float buttonStartY = 420;
        for (int i = 1; i <= 4; i++) {
            float buttonX = centerX - buttonWidth / 2;
            float buttonY = buttonStartY - (i - 1) * (buttonHeight + buttonSpacing);

            // Button-Text
            font.setColor(Color.WHITE);
            String buttonText = i + " Player" + (i > 1 ? "s" : "");
            layout.setText(font, buttonText);
            font.draw(batch, buttonText, centerX - layout.width / 2, buttonY + buttonHeight / 2 + layout.height / 2);
        }

        // Draw player name input - KORRIGIERT: aktuellen Input anzeigen
        if (currentNameIndex < playerCount) {
            font.setColor(Color.LIGHT_GRAY);
            String namePrompt = "Enter name for Player " + (currentNameIndex + 1) + " (" + playerColors[currentNameIndex] + "):";
            layout.setText(font, namePrompt);
            font.draw(batch, namePrompt, centerX - layout.width / 2, 250);

            // Aktuelle Eingabe anzeigen (nicht gespeicherten Namen)
            String displayName = currentInput.length() > 0 ? currentInput.toString() : playerNames[currentNameIndex];
            font.setColor(Color.YELLOW);
            layout.setText(font, displayName);
            font.draw(batch, displayName, centerX - layout.width / 2, 200);

            // Blinkenden Cursor hinzufügen
            if (System.currentTimeMillis() % 1000 > 500) {
                font.draw(batch, "|", centerX + layout.width / 2 + 5, 200);
            }

            font.setColor(Color.LIGHT_GRAY);
            String instruction = "Press ENTER to confirm";
            layout.setText(font, instruction);
            font.draw(batch, instruction, centerX - layout.width / 2, 150);
        }

        // Draw all player names
        font.setColor(Color.LIGHT_GRAY);
        font.getData().setScale(1.2f);
        String playersList = "Players:";
        layout.setText(font, playersList);
        font.draw(batch, playersList, centerX - layout.width / 2, 350);

        float nameY = 320;
        for (int i = 0; i < playerCount; i++) {
            String playerInfo = (i + 1) + ". " + playerNames[i] + " (" + playerColors[i] + ")";
            font.setColor(getColorForPlayer(i));
            layout.setText(font, playerInfo);
            font.draw(batch, playerInfo, centerX - layout.width / 2, nameY);
            nameY -= 30;
        }
        font.getData().setScale(1.5f);

        batch.end();

        // Zeichne die Button-Formen separat (außerhalb des Batch-Blocks)
        shapes.begin(ShapeRenderer.ShapeType.Filled);
        buttonStartY = 420;
        for (int i = 1; i <= 4; i++) {
            float buttonX = centerX - buttonWidth / 2;
            float buttonY = buttonStartY - (i - 1) * (buttonHeight + buttonSpacing);

            if (playerCount == i) {
                shapes.setColor(0.2f, 0.6f, 0.8f, 1f); // Selected
            } else {
                shapes.setColor(0.3f, 0.3f, 0.4f, 1f); // Not selected
            }
            shapes.rect(buttonX, buttonY, buttonWidth, buttonHeight);
        }
        shapes.end();
    }

    private Color getColorForPlayer(int index) {
        switch (index) {
            case 0: return Color.RED;
            case 1: return Color.BLUE;
            case 2: return Color.GREEN;
            case 3: return Color.YELLOW;
            default: return Color.WHITE;
        }
    }

    @Override
    public void resize(int width, int height) {
        cam.viewportWidth = 1024;
        cam.viewportHeight = 768;
        cam.update();
    }

    @Override
    public void show() {}

    @Override
    public void hide() {}

    @Override
    public void pause() {}

    @Override
    public void resume() {}

    @Override
    public void dispose() {
        batch.dispose();
        font.dispose();
        shapes.dispose();
        if (logoTexture != null) logoTexture.dispose();
        if (backgroundTexture != null) backgroundTexture.dispose();
    }
}

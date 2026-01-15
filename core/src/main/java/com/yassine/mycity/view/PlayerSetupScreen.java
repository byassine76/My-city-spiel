package com.yassine.mycity.view;

import com.badlogic.gdx.*;
import com.badlogic.gdx.graphics.*;
import com.badlogic.gdx.graphics.g2d.*;
import com.badlogic.gdx.scenes.scene2d.*;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Scaling;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.yassine.mycity.MyCityGame;
import com.yassine.mycity.model.Player;

import java.security.PrivateKey;
import java.util.ArrayList;
import java.util.List;

public class PlayerSetupScreen implements Screen {

    private final MyCityGame game;
    private Stage stage;
    private Skin skin;
    Color BEIGE = new Color(219f / 255f, 204f / 255f, 170f / 255f, 1f);
    Color Brown = new Color(76f / 255f, 56f / 255f, 35f / 255f, 1f);

    private int playerCount = 2;
    private int activeIndex = 0;

    private final String[] playerNames = {
        "Player 1", "Player 2", "Player 3", "Player 4"
    };

    private final String[] playerColors = {
        "Red", "Blue", "Green", "Yellow"
    };

    private Label[] playerLabels;
    private TextField nameField;
    private TextButton startButton;


    public PlayerSetupScreen(MyCityGame game) {
        this.game = game;
    }


    // -------------------------------------------------------------------------

    @Override
    public void show() {
        stage = new Stage(new ScreenViewport());
        Gdx.input.setInputProcessor(stage);

        skin = createSkin();

        Table root = new Table();
        root.setFillParent(true);
        stage.addActor(root);

        Table card = new Table(skin);
        card.setBackground("panel");
        card.pad(30);

        root.add(card).width(1920).height(1080);

        // ---------------- LOGO ----------------
        try {
            Image logo = new Image(new Texture("logoo.png"));
            logo.setScaling(Scaling.fit);
            card.add(logo).size(100).padBottom(10);
            card.row();
        } catch (Exception ignored) {}

        // ---------------- TITLE ----------------
        Label title = new Label("Multiplayer Setup", skin, "title");
        card.add(title).padBottom(6);
        card.row();

        Label subtitle = new Label("Choose players and enter names", skin);
        subtitle.setColor(Color.LIGHT_GRAY);
        card.add(subtitle).padBottom(25);
        card.row();

        // ---------------- PLAYER COUNT BUTTONS ----------------
        ButtonGroup<TextButton> group = new ButtonGroup<>();
        group.setMaxCheckCount(1);
        group.setMinCheckCount(1);

        TextButton[] countButtons = new TextButton[4];

        for (int i = 1; i <= 4; i++) {
            TextButton btn = new TextButton(i + " Players", skin);

            countButtons[i - 1] = btn;
            btn.setColor(BEIGE);



            group.add(btn);
            card.add(btn).width(240).height(44).padBottom(8);
            card.row();
        }

        card.row().padTop(20);

        // ---------------- PLAYER LABELS ----------------
        playerLabels = new Label[4];
        for (int i = 0; i < 4; i++) {
            playerLabels[i] = new Label("", skin);
            playerLabels[i].setAlignment(Align.center);
            card.add(playerLabels[i]).padBottom(6);

            card.row();
        }


        // ---------------- NAME INPUT ----------------
        nameField = new TextField("", skin);
        nameField.setMessageText(" Enter player name...");
        card.add(nameField).width(300).height(40).padTop(15);
        card.row();
        nameField.setColor(BEIGE);

        nameField.setTextFieldListener((field, c) -> {
            if (c == '\n') confirmName();
        });

        // ---------------- START BUTTON (WICHTIG: VOR update!) ----------------
        startButton = new TextButton("START GAME", skin);
        startButton.setDisabled(true);
        startButton.setColor(BEIGE);

        card.add(startButton).width(300).height(50).padTop(25);


        startButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                if (!startButton.isDisabled()) startGame();
            }
        });

        // ---------------- BUTTON LISTENERS (JETZT SICHER) ----------------
        for (int i = 0; i < countButtons.length; i++) {
            final int count = i + 1;
            TextButton btn = countButtons[i];

            if (count == playerCount) btn.setChecked(true);

            btn.addListener(new ChangeListener() {
                @Override
                public void changed(ChangeEvent event, Actor actor) {
                    playerCount = count;
                    activeIndex = Math.min(activeIndex, playerCount - 1);
                    updatePlayerLabels();
                }
            });
        }

        // 🔥 ERST JETZT – alles existiert
        updatePlayerLabels();
    }

    // -------------------------------------------------------------------------

    private void confirmName() {
        if (activeIndex >= playerCount) return;

        if (!nameField.getText().trim().isEmpty()) {
            playerNames[activeIndex] = nameField.getText().trim();
        }

        nameField.setText("");
        activeIndex++;

        updatePlayerLabels();
    }

    private void updatePlayerLabels() {
        if (playerLabels == null) return;

        for (int i = 0; i < 4; i++) {
            Label l = playerLabels[i];

            if (i >= playerCount) {
                l.setText("");
                continue;
            }

            l.setText((i + 1) + ". " + playerNames[i] + " (" + playerColors[i] + ")");

            if (i < activeIndex) l.setColor(Color.GREEN);
            else if (i == activeIndex) l.setColor(Color.YELLOW);
            else l.setColor(Color.GRAY);
        }

        if (startButton != null) {
            startButton.setDisabled(activeIndex < playerCount);
        }
    }

    private void startGame() {
        List<Player> players = new ArrayList<>();
        for (int i = 0; i < playerCount; i++) {
            players.add(new Player(playerNames[i], playerColors[i]));
        }
        game.setScreen(new MultiPlayerGameScreen(game, players));
    }

    // -------------------------------------------------------------------------

    private Skin createSkin() {
        Skin skin = new Skin();

        BitmapFont font = new BitmapFont();
        skin.add("font", font);

        Pixmap pix = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pix.setColor(Color.WHITE);
        pix.fill();
        Texture whiteTex = new Texture(pix);
        pix.dispose();

        TextureRegionDrawable white =
            new TextureRegionDrawable(new TextureRegion(whiteTex));

        skin.add("default", new Label.LabelStyle(font, Color.WHITE));

        Label.LabelStyle title = new Label.LabelStyle(font, Color.WHITE);
        title.font.getData().setScale(1.6f);
        skin.add("title", title);

        TextButton.TextButtonStyle btn = new TextButton.TextButtonStyle();
        btn.up = white.tint(new Color(0.2f, 0.6f, 0.8f, 1));
        btn.down = white.tint(new Color(0.15f, 0.5f, 0.7f, 1));
        btn.checked = white.tint(new Color(0.25f, 0.7f, 0.9f, 1));
        btn.disabled = white.tint(Color.DARK_GRAY);
        btn.font = font;
        skin.add("default", btn);

        TextField.TextFieldStyle tf = new TextField.TextFieldStyle();
        tf.font = font;
        tf.fontColor = Color.WHITE;
        tf.background = white.tint(new Color(0.2f, 0.2f, 0.25f, 1));
        tf.cursor = white.tint(Color.WHITE);
        tf.selection = white.tint(new Color(0.3f, 0.6f, 0.8f, 0.6f));
        skin.add("default", tf);

        Drawable panel = white.tint(new Color(Brown));
        skin.add("panel", panel, Drawable.class);

        return skin;
    }

    // -------------------------------------------------------------------------

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        stage.act(delta);
        stage.draw();
    }

    @Override public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
    }

    @Override public void hide() {}
    @Override public void pause() {}
    @Override public void resume() {}

    @Override
    public void dispose() {
        stage.dispose();
        skin.dispose();
    }
}

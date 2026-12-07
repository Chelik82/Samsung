package com.doaid.flappygame;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.viewport.FitViewport;

/**
 * Главное меню. Статичный фон, кнопки «Начать игру» и «Выход».
 */
public class MenuScreen extends ScreenAdapter {

    // Виртуальный размер игрового поля (адаптивность через FitViewport).
    public static final float WORLD_WIDTH = 800f;
    public static final float WORLD_HEIGHT = 480f;

    private final FlappyGame game;
    private final Stage stage;
    private final SpriteBatch batch;
    private final BitmapFont font;

    private final Texture pixel;

    public MenuScreen(FlappyGame game) {
        this.game = game;
        this.font = game.font();
        this.batch = new SpriteBatch();
        this.stage = new Stage(new FitViewport(WORLD_WIDTH, WORLD_HEIGHT), batch);
        this.pixel = makePixelTexture();
        buildUi();
    }

    /** 1x1 белая текстура — заливаем цветом через tint в Style/рисовании. */
    private Texture makePixelTexture() {
        Pixmap pm = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pm.setColor(Color.WHITE);
        pm.fill();
        Texture tex = new Texture(pm);
        pm.dispose();
        return tex;
    }

    private void buildUi() {
        Label.LabelStyle titleStyle = new Label.LabelStyle(font, Color.WHITE);
        Label title = new Label("Flappy Bird", titleStyle);
        title.setAlignment(Align.center);

        // Кнопка: синяя подложка (1x1 текстура), белый текст. При наведении — темнее.
        TextureRegionDrawable up = new TextureRegionDrawable(new TextureRegion(pixel));
        up.tint(new Color(0.20f, 0.55f, 0.95f, 1f));
        TextureRegionDrawable over = new TextureRegionDrawable(new TextureRegion(pixel));
        over.tint(new Color(0.13f, 0.42f, 0.80f, 1f));

        TextButton.TextButtonStyle btnStyle = new TextButton.TextButtonStyle();
        btnStyle.font = font;
        btnStyle.fontColor = Color.WHITE;
        btnStyle.up = up;
        btnStyle.over = over;

        TextButton btnStart = new TextButton("Начать игру", btnStyle);
        btnStart.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.startGame();
            }
        });

        TextButton btnExit = new TextButton("Выход", btnStyle);
        btnExit.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                Gdx.app.exit();
            }
        });

        Table table = new Table();
        table.setFillParent(true);
        table.center();
        table.add(title).padBottom(40f);
        table.row();
        table.add(btnStart).width(260f).height(56f).padBottom(16f);
        table.row();
        table.add(btnExit).width(260f).height(56f);

        stage.addActor(table);
    }

    @Override
    public void show() {
        Gdx.input.setInputProcessor(stage);
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0.45f, 0.72f, 0.95f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        stage.act(delta);
        stage.draw();
    }

    @Override
    public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
    }

    @Override
    public void dispose() {
        stage.dispose();
        batch.dispose();
        pixel.dispose();
    }
}

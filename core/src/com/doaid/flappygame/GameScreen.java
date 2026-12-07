package com.doaid.flappygame;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;

/**
 * Игровой экран. Управление — тап по экрану (или пробел): птица делает рывок вверх,
 * иначе падает под силой тяжести. Летит между рядами колонн. Очки за пролёт пары.
 * Столкновение с колонной или вылет за экран = конец игры.
 */
public class GameScreen extends ScreenAdapter {

    private static final float WORLD_WIDTH = 800f;
    private static final float WORLD_HEIGHT = 480f;

    private static final float GRAVITY = -1200f;
    private static final float FLAP_SPEED = 380f;
    private static final float BIRD_W = 46f;
    private static final float BIRD_H = 34f;
    private static final float PIPE_W = 80f;
    private static final float PIPE_SPEED = 180f;
    private static final float PIPE_GAP = 168f;
    private static final float PIPE_MARGIN = 24f;
    private static final float PIPE_INTERVAL = 1.9f; // сек между парами колонн

    private final FlappyGame game;
    private final SpriteBatch batch;
    private final BitmapFont font;
    private final Viewport viewport;

    // Ассеты, нарисованные кодом (Pixmap).
    private Texture birdTex;
    private Texture birdTexWingUp;
    private Texture birdTexWingDown;
    private Texture pipeTex;
    private Texture bgTex;
    private TextureRegion bgRegion;
    private Texture groundTex;

    // Персонаж.
    private final Rectangle bird = new Rectangle();
    private float birdY;
    private float velocity;
    private float birdFrame; // для анимации взмаха

    // Колонны.
    private final Array<Pipe> pipes = new Array<Pipe>();
    private float pipeTimer;

    // Состояние.
    private int score;
    private boolean started;
    private boolean gameOver;
    private float time;
    private float bgOffset;

    public GameScreen(FlappyGame game) {
        this.game = game;
        this.font = game.font();
        this.batch = new SpriteBatch();
        this.viewport = new FitViewport(WORLD_WIDTH, WORLD_HEIGHT);
        makeTextures();

        bird.x = 120f;
        bird.y = 0f;
        bird.width = BIRD_W;
        bird.height = BIRD_H;
        birdY = WORLD_HEIGHT / 2f;
        velocity = 0f;
        birdFrame = 0f;
    }

    private void makeTextures() {
        // Птица: два кадра крыла (вверх/вниз) для анимации полёта.
        birdTex = makeBirdTexture(0.62f);
        birdTexWingUp = makeBirdTexture(0.74f);
        birdTexWingDown = makeBirdTexture(0.30f);

        // Колонна: зелёная с тёмной окантовкой.
        Pixmap pm = new Pixmap((int) PIPE_W, 400, Pixmap.Format.RGBA8888);
        pm.setColor(0.25f, 0.75f, 0.35f, 1f);
        pm.fillRectangle(0, 0, (int) PIPE_W, 400);
        pm.setColor(0.18f, 0.60f, 0.28f, 1f);
        pm.fillRectangle(0, 0, (int) PIPE_W, 22);      // верхняя окантовка
        pm.fillRectangle(0, 400 - 22, (int) PIPE_W, 22);
        pipeTex = new Texture(pm);
        pm.dispose();

        // Фон: небо + облака.
        pm = new Pixmap(1024, 512, Pixmap.Format.RGBA8888);
        pm.setColor(0.55f, 0.80f, 0.95f, 1f);
        pm.fill();
        java.util.Random rnd = new java.util.Random(42);
        pm.setColor(1f, 1f, 1f, 0.85f);
        for (int i = 0; i < 70; i++) {
            int x = rnd.nextInt(1024);
            int y = 60 + rnd.nextInt(300);
            int r = 14 + rnd.nextInt(26);
            pm.fillCircle(x, y, r);
        }
        bgTex = new Texture(pm);
        bgRegion = new TextureRegion(bgTex);
        pm.dispose();

        // Земля: коричневая текстура с бороздами.
        pm = new Pixmap(64, 48, Pixmap.Format.RGBA8888);
        pm.setColor(0.72f, 0.55f, 0.35f, 1f);
        pm.fill();
        pm.setColor(0.55f, 0.42f, 0.25f, 1f);
        for (int i = 0; i < 16; i++) {
            pm.fillRectangle(i * 4, 0, 2, 48);
        }
        groundTex = new Texture(pm);
        pm.dispose();
    }

    /** Отрисовка птицы: тело, глаз, клюв и крыло, угол которого задан параметром. */
    private Texture makeBirdTexture(float wingAngle) {
        Pixmap pm = new Pixmap(64, 48, Pixmap.Format.RGBA8888);
        pm.setColor(0.98f, 0.80f, 0.12f, 1f);   // тело
        pm.fillCircle(30, 24, 18);
        pm.setColor(0.90f, 0.62f, 0.08f, 1f);   // крыло
        // Крыло рисуем как вытянутое тело, повёрнутое около точки крепления (30,30).
        float cx = 30f, cy = 30f;
        float len = 18f;
        float dx = (float) Math.cos(wingAngle) * len;
        float dy = (float) Math.sin(wingAngle) * len;
        pm.fillTriangle(
                (int) cx, (int) cy,
                (int) (cx - dx / 3f), (int) (cy - dy),
                (int) (cx + dx), (int) (cy + dy));
        pm.setColor(0.95f, 0.45f, 0.10f, 1f);   // клюв
        pm.fillTriangle(48, 22, 58, 26, 48, 30);
        pm.setColor(Color.WHITE);               // глаз
        pm.fillCircle(36, 18, 5);
        pm.setColor(Color.BLACK);
        pm.fillCircle(37, 18, 2);
        Texture tex = new Texture(pm);
        pm.dispose();
        return tex;
    }

    @Override
    public void show() {
        Gdx.input.setInputProcessor(null); // обрабатываем тап вручную в render
    }

    private boolean justTapped() {
        return Gdx.input.justTouched() || Gdx.input.isKeyJustPressed(Input.Keys.SPACE);
    }

    @Override
    public void render(float delta) {
        delta = Math.min(delta, 1f / 30f);
        time += delta;

        Gdx.gl.glClearColor(0.5f, 0.78f, 0.95f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        boolean tap = justTapped();

        if (gameOver) {
            game.showRestart(score);
            return;
        }

        if (!started) {
            if (tap) {
                started = true;
                velocity = FLAP_SPEED;
            }
        } else {
            update(delta, tap);
        }

        drawBackdrop(batch);
        drawGround();
        drawPipes();
        drawBird();
        drawScore();
    }

    private void update(float delta, boolean tap) {
        if (tap) {
            velocity = FLAP_SPEED;
        }
        velocity += GRAVITY * delta;
        birdY += velocity * delta;

        if (birdY > WORLD_HEIGHT - 20f) {
            birdY = WORLD_HEIGHT - 20f;
            velocity = Math.min(velocity, 0f);
        }

        birdFrame += delta * 8f;
        movePipes(delta);
        spawnPipes(delta);

        if (birdY <= 20f) {
            gameOver = true;
            return;
        }
        if (checkPipeCollision()) {
            gameOver = true;
        }
    }

    private void spawnPipes(float delta) {
        pipeTimer += delta;
        if (pipeTimer >= PIPE_INTERVAL) {
            pipeTimer = 0f;
            float usable = WORLD_HEIGHT - 2f * PIPE_MARGIN - PIPE_GAP;
            if (usable < 0f) usable = 0f;
            float gapCenter = PIPE_MARGIN + PIPE_GAP / 2f
                    + (float) Math.random() * usable;
            pipes.add(new Pipe(WORLD_WIDTH + PIPE_W, gapCenter));
        }
    }

    private void movePipes(float delta) {
        for (int i = pipes.size - 1; i >= 0; i--) {
            Pipe p = pipes.get(i);
            p.x -= PIPE_SPEED * delta;
            if (p.x + PIPE_W < 0f) {
                pipes.removeIndex(i);
                continue;
            }
            if (!p.passed && p.x + PIPE_W < bird.x) {
                p.passed = true;
                score++;
            }
        }
    }

    private boolean checkPipeCollision() {
        float halfGap = PIPE_GAP / 2f;
        bird.y = birdY;
        for (Pipe p : pipes) {
            float bottomH = p.gapCenter - halfGap;
            Rectangle bottom = new Rectangle(p.x, 30f, PIPE_W, bottomH);
            Rectangle top = new Rectangle(p.x, p.gapCenter + halfGap, PIPE_W,
                    WORLD_HEIGHT - (p.gapCenter + halfGap));
            if (bird.overlaps(bottom) || bird.overlaps(top)) {
                return true;
            }
        }
        return false;
    }

    private void drawBackdrop(SpriteBatch batch) {
        float bgW = WORLD_WIDTH;
        bgOffset = (bgOffset + PIPE_SPEED * 0.25f * Gdx.graphics.getDeltaTime()) % bgW;
        batch.begin();
        batch.draw(bgRegion, -bgOffset, 0f, bgW + 4f, WORLD_HEIGHT);
        batch.draw(bgRegion, -bgOffset + bgW, 0f, bgW + 4f, WORLD_HEIGHT);
        batch.end();
    }

    private void drawGround() {
        batch.begin();
        batch.setColor(Color.WHITE);
        batch.draw(groundTex, 0f, 0f, WORLD_WIDTH, 30f);
        batch.end();
    }

    private void drawPipes() {
        batch.begin();
        for (Pipe p : pipes) {
            float bottomH = p.gapCenter - PIPE_GAP / 2f;
            float topY = p.gapCenter + PIPE_GAP / 2f;
            float topH = WORLD_HEIGHT - topY;
            batch.draw(pipeTex, p.x, 30f, PIPE_W, bottomH);
            batch.draw(pipeTex, p.x, topY, PIPE_W, topH);
        }
        batch.end();
    }

    private void drawBird() {
        batch.begin();
        float angle = Math.max(-25f, Math.min(25f, velocity / 20f));
        // Анимация полёта: чередуем кадры крыла (вверх/вниз).
        int frame = ((int) (birdFrame * 4f)) % 3; // 0,1,2
        Texture t = birdTex;
        if (frame == 1) t = birdTexWingUp;
        else if (frame == 2) t = birdTexWingDown;
        batch.draw(t, bird.x, birdY, BIRD_W / 2f, BIRD_H / 2f,
                BIRD_W, BIRD_H, 1f, 1f, angle, 0, 0,
                t.getWidth(), t.getHeight(), false, false);
        batch.end();
    }

    private void drawScore() {
        batch.begin();
        font.setColor(Color.WHITE);
        font.draw(batch, "Счёт: " + score, 20f, WORLD_HEIGHT - 20f);
        batch.end();
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
    }

    @Override
    public void dispose() {
        batch.dispose();
        birdTex.dispose();
        birdTexWingUp.dispose();
        birdTexWingDown.dispose();
        pipeTex.dispose();
        bgTex.dispose();
        groundTex.dispose();
    }

    /** Пара колонн: общая точка зазора и пройдена ли. */
    private static class Pipe {
        float x;
        float gapCenter;
        boolean passed;

        Pipe(float x, float gapCenter) {
            this.x = x;
            this.gapCenter = gapCenter;
        }
    }
}

package com.doaid.flappygame;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;

/**
 * Главный класс игры. Создаётся лоачером платформы и владеет общими ресурсами
 * (кириллический шрифт). Переключает экраны: главное меню -> игра -> рестарт.
 *
 * По ТЗ Спринта 2 «Знакомство с LibGDX» это аркада в духе Flappy Bird:
 * птица по тапу подлетает вверх, иначе падает; летит между рядами колонн;
 * столкновение или вылет за экран = конец игры; очки за пролёт пары колонн.
 */
public class FlappyGame extends Game {

    private BitmapFont font;

    public BitmapFont font() {
        return font;
    }

    @Override
    public void create() {
        this.font = createCyrillicFont();
        setScreen(new MenuScreen(this));
    }

    /** Экран главного меню. */
    public void showMenu() {
        setScreen(new MenuScreen(this));
    }

    /** Начать новую игровую сессию. */
    public void startGame() {
        setScreen(new GameScreen(this));
    }

    /** Экран рестарта после проигрыша. */
    public void showRestart(int score) {
        setScreen(new RestartScreen(this, score));
    }

    /** Кириллический HUD-шрифт через FreeType (arial.ttf из assets/fonts). */
    private BitmapFont createCyrillicFont() {
        FreeTypeFontGenerator gen = new FreeTypeFontGenerator(
                com.badlogic.gdx.Gdx.files.internal("fonts/arial.ttf"));
        FreeTypeFontGenerator.FreeTypeFontParameter p =
                new FreeTypeFontGenerator.FreeTypeFontParameter();
        p.size = 24;
        p.characters = FreeTypeFontGenerator.DEFAULT_CHARS;
        // Кириллица: базовые буквы + Ёё.
        p.characters += "АБВГДЕЖЗИЙКЛМНОПРСТУФХЦЧШЩЪЫЬЭЮЯ"
                + "абвгдежзийклмнопрстуфхцчшщъыьэюя" + "Ёё";
        BitmapFont f = gen.generateFont(p);
        gen.dispose();
        return f;
    }

    @Override
    public void dispose() {
        super.dispose();
        if (font != null) {
            font.dispose();
            font = null;
        }
    }
}

package com.doaid.flappygame.desktop;

import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;
import com.doaid.flappygame.FlappyGame;

/**
 * Запуск игры на ПК (Windows/Linux/macOS) через LWJGL3.
 * Это тот же код, что и на Android, — платформенный лоачер лишь создаёт окно.
 */
public class DesktopLauncher {

    public static void main(String[] args) {
        Lwjgl3ApplicationConfiguration config = new Lwjgl3ApplicationConfiguration();
        config.setTitle("Flappy Game — Спринт 2 (LibGDX)");
        config.setWindowedMode(900, 540);
        config.setResizable(true);
        config.useVsync(true);

        new Lwjgl3Application(new FlappyGame(), config);
    }
}

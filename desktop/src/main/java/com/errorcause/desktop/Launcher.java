package com.errorcause.desktop;

import javafx.application.Application;

/**
 * Classe inicializadora separada para evitar erros de JavaFX runtime components
 * ao executar diretamente via IDE ou JAR.
 */
public class Launcher {
    public static void main(String[] args) {
        Application.launch(ErrorCauseDesktopApp.class, args);
    }
}

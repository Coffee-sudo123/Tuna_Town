package game;

import com.almasb.fxgl.app.GameApplication;
import com.almasb.fxgl.app.GameSettings;

/**
 * Application entry point for Tuna Town.
 */
public class Main extends GameApplication {

    @Override
    protected void initSettings(GameSettings settings) {
        settings.setWidth(800);
        settings.setHeight(600);
        settings.setTitle("Tuna Town");
        settings.setVersion("0.1");
    }

    public static void main(String[] args) {
        launch(args);
    }
}

package com.univ.gestiondemandes;

import com.univ.gestiondemandes.service.Bootstrap;
import com.univ.gestiondemandes.util.DBConnection;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.text.Font;
import javafx.stage.Stage;

import java.net.URL;
import java.util.Objects;
import java.util.logging.Level;
import java.util.logging.Logger;

public class Main extends Application {

    private static final Logger LOGGER = Logger.getLogger(Main.class.getName());
    public static final String APP_TITLE = "Gestion des Demandes et Reclamations";
    public static final double MIN_WIDTH = 1366;
    public static final double MIN_HEIGHT = 768;
    public static final double LOGIN_WIDTH = 520;
    public static final double LOGIN_HEIGHT = 640;
    public static final double REGISTER_WIDTH = 560;
    public static final double REGISTER_HEIGHT = 760;

    @Override
    public void start(Stage stage) throws Exception {
        loadFonts();

        try {
            Bootstrap.hashPlainPasswordsIfNeeded();
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "Bootstrap : impossible de hasher les mots de passe en clair", e);
        }

        FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/login.fxml"));
        Scene scene = new Scene(loader.load());
        URL css = getClass().getResource("/css/styles.css");
        if (css != null) {
            scene.getStylesheets().add(css.toExternalForm());
        }

        stage.setTitle(APP_TITLE);
        stage.setScene(scene);
        stage.setMinWidth(520);
        stage.setMinHeight(640);
        stage.centerOnScreen();
        stage.show();
    }

    @Override
    public void stop() {
        DBConnection.shutdown();
    }

    private void loadFonts() {
        String[] fontFiles = {
            "/fonts/Inter-Regular.ttf",
            "/fonts/Inter-Medium.ttf",
            "/fonts/Inter-SemiBold.ttf"
        };
        for (String path : fontFiles) {
            URL url = getClass().getResource(path);
            if (url != null) {
                Font.loadFont(url.toExternalForm(), 14);
            }
        }
    }

    public static void main(String[] args) {

        Objects.requireNonNull(args, "args");
        Application.launch(Main.class, args);
    }
}

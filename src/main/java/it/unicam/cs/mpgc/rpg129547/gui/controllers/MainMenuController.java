package it.unicam.cs.mpgc.rpg129547.gui.controllers;

import it.unicam.cs.mpgc.rpg129547.config.PathsConfig;
import it.unicam.cs.mpgc.rpg129547.gui.SceneManager;
import it.unicam.cs.mpgc.rpg129547.interfaces.InitializableController;
import it.unicam.cs.mpgc.rpg129547.services.core.GameStateController;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

import java.io.IOException;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;

/**
 * Controller managing the Main Menu interface events (New Game, Continue, Credits, Exit).
 */
public class MainMenuController implements InitializableController {

    @FXML private BorderPane mainMenuPane;

    private final Map<String, Image> imageCache = new HashMap<>();
    private SceneManager sceneManager;
    private GameStateController gameStateController;

    /**
     * Default no-arg constructor required by JavaFX.
     */
    public MainMenuController() {
    }

    /**
     * Initializes the controller with the required core service managers.
     *
     * @param sceneManager        Manager used to switch scenes.
     * @param gameStateController Manager tracking the player and game state.
     */
    @Override
    public void init(SceneManager sceneManager, GameStateController gameStateController) {
        this.sceneManager = sceneManager;
        this.gameStateController = gameStateController;
    }

    @FXML
    public void initialize() {
        // Safe background loading using image cache
        Image bgImage = fetchCachedImage();
        if (bgImage != null && mainMenuPane != null) {
            mainMenuPane.setBackground(new Background(new BackgroundImage(
                    bgImage,
                    BackgroundRepeat.NO_REPEAT,
                    BackgroundRepeat.NO_REPEAT,
                    BackgroundPosition.CENTER,
                    new BackgroundSize(100, 100, true, true, true, true)
            )));
        } else {
            System.err.println("Failed to locate main menu background asset: " + PathsConfig.MAIN_MENU_BG);
        }
    }

    /**
     * Opens a custom character creation modal to collect player name and gender and start a new game.
     */
    @FXML
    private void handleNewGame() {
        try {
            URL dialogUrl = getClass().getResource(PathsConfig.NEW_GAME_DIALOG_FXML_PATH);
            if (dialogUrl == null) {
                System.err.println("Failed to load new game dialog FXML: " + PathsConfig.NEW_GAME_DIALOG_FXML_PATH);
                return;
            }

            FXMLLoader loader = new FXMLLoader(dialogUrl);
            VBox dialogContent = loader.load();

            // Generic initialization via InitializableController interface
            Object controller = loader.getController();
            if (controller instanceof InitializableController initializable) {
                initializable.init(this.sceneManager, this.gameStateController);
            }

            Stage dialogStage = new Stage();
            dialogStage.initModality(Modality.APPLICATION_MODAL);
            dialogStage.initStyle(StageStyle.UNDECORATED); // Removes window title bar

            if (mainMenuPane != null && mainMenuPane.getScene() != null) {
                dialogStage.initOwner(mainMenuPane.getScene().getWindow());
            }

            Scene scene = new Scene(dialogContent);
            scene.setFill(Color.TRANSPARENT); // Transparent background for rounded corners
            dialogStage.setScene(scene);

            dialogStage.showAndWait();

        } catch (IOException e) {
            System.err.println("Error while loading character creation dialog: " + e.getMessage());
        }
    }

    /**
     * Navigates to the save selection menu (ContinueMenu.fxml).
     */
    @FXML
    private void handleContinue() {
        if (sceneManager != null) {
            sceneManager.navigateTo(PathsConfig.CONTINUE_MENU_FXML_PATH);
        }
    }

    /**
     * Navigates to the credits screen (Credits.fxml).
     */
    @FXML
    private void handleCredits() {
        if (sceneManager != null) {
            sceneManager.navigateTo(PathsConfig.CREDITS_FXML_PATH);
        }
    }

    /**
     * Gracefully terminates the application.
     */
    @FXML
    private void handleExit() {
        Platform.exit();
        System.exit(0);
    }

    /**
     * Helper method to cache and retrieve image assets by resource path.
     *
     * @return Loaded Image instance, or null if not found.
     */
    private Image fetchCachedImage() {

        return imageCache.computeIfAbsent(PathsConfig.MAIN_MENU_BG, p -> {
            URL url = getClass().getResource(p);
            return (url != null) ? new Image(url.toExternalForm()) : null;
        });
    }
}
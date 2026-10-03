package it.unicam.cs.mpgc.rpg129547.gui;

import it.unicam.cs.mpgc.rpg129547.config.Gender;
import it.unicam.cs.mpgc.rpg129547.config.PathsConfig;
import it.unicam.cs.mpgc.rpg129547.interfaces.InitializableController;
import it.unicam.cs.mpgc.rpg129547.services.core.GameStateController;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;

/**
 * Centralized scene navigator managing FXML view switching and controller dependency injection.
 */
public class SceneManager {

    private final Stage primaryStage;
    private final BorderPane rootLayout;
    private final GameStateController gameStateController;

    /**
     * Initializes the SceneManager with the primary stage and root layout container.
     *
     * @param primaryStage The main application JavaFX stage window.
     * @param rootLayout   The root BorderPane layout container.
     */
    public SceneManager(Stage primaryStage, BorderPane rootLayout) {
        this.primaryStage = primaryStage;
        this.rootLayout = rootLayout;
        this.gameStateController = new GameStateController();
    }

    /**
     * Generic view navigation method loading FXML resources, dynamically initializing
     * controller dependencies, and embedding the view into the root layout center.
     *
     * @param fxmlPath The path to the target FXML resource.
     */
    public void navigateTo(String fxmlPath) {
        rootLayout.setBottom(null);

        URL resourceUrl = getClass().getResource(fxmlPath);
        if (resourceUrl == null) {
            System.err.println("[SceneManager ERROR] FXML resource file not found at path: " + fxmlPath);
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(resourceUrl);
            Parent view = loader.load();

            // Inject dependencies if the controller implements InitializableController
            Object controller = loader.getController();
            if (controller instanceof InitializableController initCtrl) {
                initCtrl.init(this, gameStateController);
            }

            rootLayout.setCenter(view);
            System.out.println("[SceneManager] Navigated successfully to: " + fxmlPath);

        } catch (IOException e) {
            System.err.printf("[SceneManager ERROR] Failed to load FXML layout from '%s'. Cause: %s%n", fxmlPath, e.getMessage());
            e.printStackTrace();
        } catch (IllegalStateException e) {
            System.err.printf("[SceneManager ERROR] Controller initialization failed for '%s'. Cause: %s%n", fxmlPath, e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Starts a new game session with player registration and switches to the main game view.
     *
     * @param playerName    The name chosen for the player character.
     * @param playerGender  The gender chosen for the player character.
     */
    public void startNewGame(String playerName, Gender playerGender) {
        gameStateController.startNewGame(playerName, playerGender);
        navigateTo(PathsConfig.GAME_VIEW_FXML_PATH);
    }

    /**
     * Loads an existing saved game session by player ID and switches to the main game view.
     *
     * @param playerId The unique ID of the saved player profile.
     */
    public void loadExistingGame(String playerId) {
        gameStateController.loadGame(playerId);

        // Swaps to the game view only if player loading succeeded and player is alive
        if (gameStateController.getCurrentPlayer() != null && !gameStateController.isGameOver()) {
            navigateTo(PathsConfig.GAME_VIEW_FXML_PATH);
        } else {
            System.err.println("[SceneManager WARNING] Could not load game session for player ID: " + playerId);
        }
    }

    /**
     * Displays the main menu screen.
     */
    public void showMainMenu() {
        navigateTo(PathsConfig.MAIN_MENU_FXML_PATH);
    }

    public Stage getPrimaryStage() {
        return primaryStage;
    }
}
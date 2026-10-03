package it.unicam.cs.mpgc.rpg129547.gui.controllers;

import it.unicam.cs.mpgc.rpg129547.config.PathsConfig;
import it.unicam.cs.mpgc.rpg129547.gui.SceneManager;
import it.unicam.cs.mpgc.rpg129547.interfaces.InitializableController;
import it.unicam.cs.mpgc.rpg129547.services.core.GameStateController;

import javafx.fxml.FXML;

/**
 * Controller managing the Pause Menu interface events (Resume, Save, Main Menu).
 */
public class PauseMenuController implements InitializableController {

    private SceneManager sceneManager;
    private GameStateController gameStateController;

    /**
     * Default no-arg constructor required by JavaFX.
     */
    public PauseMenuController() {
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

    /**
     * Returns to the ongoing game view.
     */
    @FXML
    private void handleResume() {
        if (sceneManager != null) {
            sceneManager.navigateTo(PathsConfig.GAME_VIEW_FXML_PATH);
        }
    }

    /**
     * Saves the current game state.
     */
    @FXML
    private void handleSave() {
        if (gameStateController != null) {
            gameStateController.saveGame();
        }
    }

    /**
     * Returns to the main menu.
     */
    @FXML
    private void handleMainMenu() {
        if (gameStateController != null) {
            gameStateController.switchToMainMenu();
        }
        if (sceneManager != null) {
            sceneManager.navigateTo(PathsConfig.MAIN_MENU_FXML_PATH);
        }
    }
}
package it.unicam.cs.mpgc.rpg129547.gui.controllers;

import it.unicam.cs.mpgc.rpg129547.config.Gender;
import it.unicam.cs.mpgc.rpg129547.gui.SceneManager;
import it.unicam.cs.mpgc.rpg129547.interfaces.InitializableController;
import it.unicam.cs.mpgc.rpg129547.services.core.GameStateController;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

/**
 * Controller managing the character creation modal dialog.
 */
public class NewGameDialogController implements InitializableController {

    @FXML private TextField nameInput;
    @FXML private RadioButton femaleRadio;
    @FXML private Button startButton;

    private SceneManager sceneManager;

    /**
     * Default no-arg constructor required by JavaFX.
     */
    public NewGameDialogController() {
    }

    @Override
    public void init(SceneManager sceneManager, GameStateController gameStateController) {
        this.sceneManager = sceneManager;
    }

    /**
     * Triggered when clicking the START button.
     */
    @FXML
    private void handleStart() {
        String playerName = (nameInput != null) ? nameInput.getText().trim() : "";
        if (playerName.isEmpty()) {
            playerName = "John Doe";
        }

        Gender selectedGender = (femaleRadio != null && femaleRadio.isSelected()) ? Gender.FEMALE : Gender.MALE;

        closeDialog();

        if (sceneManager != null) {
            sceneManager.startNewGame(playerName, selectedGender);
        }
    }

    /**
     * Triggered when clicking the CANCEL button.
     */
    @FXML
    private void handleCancel() {
        closeDialog();
    }

    private void closeDialog() {
        if (startButton != null && startButton.getScene() != null) {
            Stage stage = (Stage) startButton.getScene().getWindow();
            stage.close();
        }
    }
}
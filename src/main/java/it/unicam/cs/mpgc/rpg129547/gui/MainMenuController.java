package it.unicam.cs.mpgc.rpg129547.gui;


import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TextInputDialog;

import java.util.Optional;

public class MainMenuController
{
    @FXML
    private Button newGameButton;

    @FXML
    private Button continueButton;

    @FXML
    private Button creditsButton;

    @FXML
    private Button exitButton;

    private final SceneManager sceneManager;

    public MainMenuController(SceneManager sceneManager){
        this.sceneManager = sceneManager;
    }

    @FXML
    private void handleNewGame() {
        TextInputDialog insertNamePopUp = new TextInputDialog("John Doe");
        insertNamePopUp.setTitle("Creating Player Profile");
        insertNamePopUp.setHeaderText("New Game");
        insertNamePopUp.setContentText("Select your name: ");

        Optional<String> result = insertNamePopUp.showAndWait();

        if (result.isPresent()) {
            String playerName = result.get().trim();

            if (playerName.isEmpty()) {
                playerName = "John Doe";
            }

            sceneManager.startNewGame(playerName);
        }
    }

    @FXML
    private void handleContinue(){
        sceneManager.showContinueMenu();
    }

    @FXML
    private void handleCredits(){
        sceneManager.showCredits();
    }

    @FXML
    private void handleExit(){
        javafx.application.Platform.exit();
    }
}

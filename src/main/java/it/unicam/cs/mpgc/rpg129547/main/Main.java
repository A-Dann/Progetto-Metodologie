package it.unicam.cs.mpgc.rpg129547.main;

import it.unicam.cs.mpgc.rpg129547.gui.SceneManager;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;

public class Main extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        // Create the main container that will hold our layouts
        BorderPane rootLayout = new BorderPane();

        // Create the Scene with the main container
        Scene mainScene = new Scene(rootLayout, 1280, 720);
        stage.setScene(mainScene);
        stage.setTitle("The Hangover");
        stage.setResizable(false);

        // Pass the root layout to the SceneManager so it can swap views inside it
        SceneManager sceneManager = new SceneManager(stage, rootLayout);
        sceneManager.showMainMenu();

        stage.show();
    }

    static void main(String[] args) {
        launch(args);
    }
}
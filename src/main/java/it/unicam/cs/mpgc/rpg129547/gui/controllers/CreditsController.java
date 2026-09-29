package it.unicam.cs.mpgc.rpg129547.gui.controllers;

import it.unicam.cs.mpgc.rpg129547.gui.SceneManager;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.fxml.FXML;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Text;
import javafx.util.Duration;

/**
 * Controller managing animated scrolling credits with interactive mouse controls
 * and automatic transition back to the main menu.
 */
public class CreditsController {

    private static final double VIEWPORT_WIDTH = 1280.0;
    private static final double VIEWPORT_HEIGHT = 720.0;
    private static final double FORWARD_SPEED = 0.5;
    private static final double REWIND_SPEED = 2.0;

    private static final int DIRECTION_FORWARD = 1;
    private static final int DIRECTION_REWIND = -1;

    @FXML private AnchorPane rootCreditsPane;
    @FXML private VBox textContainer;
    @FXML private Text instructionText;
    @FXML private Text trulyText;

    private final SceneManager sceneManager;
    private final IntegerProperty scrollDirection = new SimpleIntegerProperty(DIRECTION_FORWARD);
    private Timeline timeline;

    /**
     * Dependency-injected constructor aligned with SceneManager ControllerFactory.
     *
     * @param sceneManager Central view navigation manager.
     */
    public CreditsController(SceneManager sceneManager) {
        this.sceneManager = sceneManager;
    }

    @FXML
    public void initialize() {
        setupViewportClipping();
        setupInitialPosition();
        setupAnimationTimeline();
        setupMouseInteractions();

        timeline.play();
    }

    /**
     * Clips root pane boundaries to hide overflowing credits text.
     */
    private void setupViewportClipping() {
        Rectangle clipArea = new Rectangle(VIEWPORT_WIDTH, VIEWPORT_HEIGHT);
        rootCreditsPane.setClip(clipArea);
    }

    /**
     * Places the credits text container directly below the visible screen layout.
     */
    private void setupInitialPosition() {
        textContainer.setTranslateY(VIEWPORT_HEIGHT);
    }

    /**
     * Configures the continuous timeline loop handling movement speed,
     * direction shifts, and main menu transitions.
     */
    private void setupAnimationTimeline() {
        timeline = new Timeline(new KeyFrame(Duration.millis(10), event -> updateCreditsPosition()));
        timeline.setCycleCount(Timeline.INDEFINITE);
    }

    /**
     * Calculates frame translation and checks for credits completion.
     */
    private void updateCreditsPosition() {
        int dir = scrollDirection.get();
        double speed = (dir == DIRECTION_FORWARD) ? FORWARD_SPEED : REWIND_SPEED;

        textContainer.setTranslateY(textContainer.getTranslateY() - (speed * dir));

        if (dir == DIRECTION_FORWARD && hasFinishedScrolling()) {
            timeline.stop();
            sceneManager.showMainMenu();
        } else if (dir == DIRECTION_REWIND && textContainer.getTranslateY() > VIEWPORT_HEIGHT) {
            textContainer.setTranslateY(VIEWPORT_HEIGHT);
        }
    }

    /**
     * Checks whether the final line of text has scrolled past the top boundary.
     *
     * @return True if all credits text has exited the screen, false otherwise.
     */
    private boolean hasFinishedScrolling() {
        double trulyBottomOffset = trulyText.getBoundsInParent().getMaxY();
        return (textContainer.getTranslateY() + trulyBottomOffset) < 0;
    }

    /**
     * Registers mouse event handlers to control rewind behavior and feedback UI text.
     */
    private void setupMouseInteractions() {
        rootCreditsPane.setOnMousePressed(event -> {
            scrollDirection.set(DIRECTION_REWIND);
            instructionText.setText("Seriously, can't you just wait?");
            instructionText.setFill(Color.RED);
        });

        rootCreditsPane.setOnMouseReleased(event -> {
            scrollDirection.set(DIRECTION_FORWARD);
            instructionText.setText("Click to scroll faster");
            instructionText.setFill(Color.GRAY);
        });
    }
}
package it.unicam.cs.mpgc.rpg129547.interfaces;

import it.unicam.cs.mpgc.rpg129547.gui.SceneManager;
import it.unicam.cs.mpgc.rpg129547.services.core.GameStateController;

public interface InitializableController {
    void init(SceneManager sceneManager, GameStateController gameStateController);
}
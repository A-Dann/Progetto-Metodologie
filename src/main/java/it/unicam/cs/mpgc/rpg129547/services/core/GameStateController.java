package it.unicam.cs.mpgc.rpg129547.services.core;

import it.unicam.cs.mpgc.rpg129547.casinoservices.core.CasinoGame;
import it.unicam.cs.mpgc.rpg129547.config.Direction;
import it.unicam.cs.mpgc.rpg129547.config.Gender;
import it.unicam.cs.mpgc.rpg129547.config.PlayerConfig;
import it.unicam.cs.mpgc.rpg129547.config.RoomsConfig;
import it.unicam.cs.mpgc.rpg129547.interfaces.WinCondition;
import it.unicam.cs.mpgc.rpg129547.models.MapRoom;
import it.unicam.cs.mpgc.rpg129547.models.Player;
import it.unicam.cs.mpgc.rpg129547.services.persistence.PlayerProfileManager;
import it.unicam.cs.mpgc.rpg129547.services.player.HealthManager;
import it.unicam.cs.mpgc.rpg129547.services.player.SurvivalManager;
import it.unicam.cs.mpgc.rpg129547.winconditions.DisguisedWinCondition;
import it.unicam.cs.mpgc.rpg129547.winconditions.UltraRichWinCondition;

import java.util.Random;


/**
 * The Core Controller of the game. It's an event-driven Game Loop.
 * manages core state transitions, player actions, and processes environmental events.
 */
public class GameStateController
{
    private enum GameStates
    {
        MAIN_MENU,
        PLAYING,
        VICTORY,
        DEATH
    }

    private GameStates currentGameState;
    private final Random random = new Random();

    private final WinCondition disguiseWin = new DisguisedWinCondition();
    private final WinCondition ultraRichWin = new UltraRichWinCondition();

    private Player currentPlayer;
    private MapRoom shadyGuyCurrentRoom;

    private MapRoom getCurrentRoom(){
        return MapManager.getRoomByName(currentPlayer.getCurrentRoomName());
    }

    public Player getCurrentPlayer() {
        return this.currentPlayer;
    }

    public boolean isGameOver() {
        return (this.currentGameState == GameStates.VICTORY || this.currentGameState == GameStates.DEATH);
    }

    public boolean isVictory() {
        return this.currentGameState == GameStates.VICTORY;
    }

    /**
     * Checks if the current player is dead and handles it in case it is.
     * @return true if the player is dead, false otherwise.
     */
    private boolean isPlayerDead() {
        if (currentPlayer.isDead()) {
            terminateGameSession(GameStates.DEATH);
            return true;
        }
        return false;
    }

    public GameStateController(){
        currentGameState = GameStates.MAIN_MENU;
    }

    /**
     * Starts a new game by creating the player profile and initializing the world.
     */
    public void startNewGame(String playerName, Gender playerGender) {
        if (currentGameState != GameStates.MAIN_MENU) return;

        Player newPlayer = PlayerProfileManager.createNewProfile(playerName, playerGender);
        if (newPlayer != null) {
            this.currentPlayer = newPlayer;
            initializeGameWorld();
            System.out.println("[Controller] New game started for: " + currentPlayer.getName());
        }
    }

    /**
     * Loads an existing game profile if it is valid and the player is alive.
     */
    public void loadGame(String playerId) {
        if (currentGameState != GameStates.MAIN_MENU) return;

        Player loadedPlayer = PlayerProfileManager.loadPlayerProfile(playerId);

        if (loadedPlayer != null) {
            this.currentPlayer = loadedPlayer;

            if (isPlayerDead()) return;

            initializeGameWorld();
            System.out.println("[Controller] Game loaded successfully for: " + currentPlayer.getName());
        }
    }

    /**
     * Configures the settings of the game
     */
    public void initializeGameWorld() {
        this.currentGameState = GameStates.PLAYING;

        // TODO: Move this property to a dedicated WorldSave system in the future.
        // It is currently stored here as it's the only persistent global state that doesn't strictly belong to the player model.
        if(currentPlayer.getShadyGuyRoomName() == null){
            shadyGuyCurrentRoom = MapManager.getShadyGuySpawnRoom();
            currentPlayer.setShadyGuyRoomName(shadyGuyCurrentRoom.getRoomName());
        }
        else{
            shadyGuyCurrentRoom = MapManager.getRoomByName(currentPlayer.getShadyGuyRoomName());
        }
    }

    /**
     * Saves the player's current state
     */
    public void saveGame() {
        if (currentGameState != GameStates.PLAYING || currentPlayer == null) {
            System.err.println("[Controller] Cannot save: No active playing session.");
            return;
        }

        try {
            PlayerProfileManager.savePlayerChanges(currentPlayer);
            System.out.println("[Controller] Game explicitly saved for: " + currentPlayer.getName());
        } catch (Exception e) {
            System.err.println("[Controller] Failed to save game: " + e.getMessage());
        }
    }

    /**
     * Terminates the active game session, routing the player profile data
     * to the appropriate record repository before deletion.
     */
    private void terminateGameSession(GameStates conclusion) {
        if(conclusion != GameStates.VICTORY && conclusion != GameStates.DEATH){
            return;
        }

        this.currentGameState = conclusion;

        if (conclusion == GameStates.VICTORY) {
            // TODO: ADD HALL OF FAME IMPLEMENTATION
            System.out.println("[Controller] Player registered in the Hall of Fame.");
        } else {
            // TODO: ADD CEMETERY IMPLEMENTATION
            System.out.println("[Controller] Player registered in the Cemetery.");
        }

        PlayerProfileManager.deletePlayerProfile(currentPlayer.getId());
    }

    /**
     * Clears the game session and switches to the main menu state.
     */
    public void switchToMainMenu() {
        this.currentGameState = GameStates.MAIN_MENU;
        this.currentPlayer = null;
        this.shadyGuyCurrentRoom = null;
    }

    /**
     * Checks if the player satisfies the DisguisedWinCondition when entering the exit node, rejecting and penalizing the player who does not satisfy it.
     */
    private void handleExitAttempt(MapRoom previousRoom) {
        if (disguiseWin.isSatisfied(currentPlayer)) {
            terminateGameSession(GameStates.VICTORY);
        } else {
            HealthManager.decreaseHealth(currentPlayer, PlayerConfig.BEATING_FROM_BOUNCERS);

            if (isPlayerDead()) return;

            if (previousRoom != null) {
                this.currentPlayer.setCurrentRoomName(previousRoom.getRoomName());
            }

            updateEnvironmentalEvents();
            PlayerProfileManager.savePlayerChanges(currentPlayer);
        }
    }

    /**
     * Moves the current player to an adjacent room in the selected direction.
     * Applies the survival costs (hunger/thirst), checks for death or victory exit conditions.
     *
     * @param direction The direction chosen by the player.
     */
    public void changeRoom(Direction direction) {
        if (currentGameState != GameStates.PLAYING || currentPlayer == null) {
            return;
        }

        MapRoom previousRoom = getCurrentRoom();
        if (previousRoom == null) {
            return;
        }

        MapRoom selectedRoom = previousRoom.getConnectedRoom(direction);
        if (selectedRoom == null) {
            return;
        }

        currentPlayer.setCurrentRoomName(selectedRoom.getRoomName());

        applyMovementSurvivalCost();
        if (isPlayerDead()) {
            return;
        }

        if (selectedRoom.getRoomName().equals(RoomsConfig.EXIT)) {
            handleExitAttempt(previousRoom);
            return;
        }

        updateEnvironmentalEvents();
        PlayerProfileManager.savePlayerChanges(currentPlayer);
    }

    /**
     * Applies the hunger and thirst drain for changing room.
     */
    public void applyMovementSurvivalCost(){
        SurvivalManager.decreaseEntityHunger(currentPlayer, PlayerConfig.MOVEMENT_HUNGER_COST);
        SurvivalManager.decreaseEntityThirst(currentPlayer,  PlayerConfig.MOVEMENT_THIRST_COST);
    }

    /**
     * Starts a casino game engine and applies hunger/thirst consumptions,
     * after the game is finished, checks if the player satisfied the UltraRichWinCondition.
     */
    public void playCasinoGame(CasinoGame game){
        if(currentGameState != GameStates.PLAYING)
            return;

        boolean gameExecuted = game.play(currentPlayer);
        if(!gameExecuted){
            System.out.println("[Controller] Game round rejected or aborted.");
            return;
        }

        applyCasinoGameSurvivalCost(game);
        if (isPlayerDead()) return;

        // Check UltraRich win condition after the game round
        if(ultraRichWin.isSatisfied(currentPlayer)) {
            terminateGameSession(GameStates.VICTORY);
            return;
        }

        updateEnvironmentalEvents();
        PlayerProfileManager.savePlayerChanges(currentPlayer);
    }

    /**
     * Applies the hunger and thirst drain specific for the game
     */
    private void applyCasinoGameSurvivalCost(CasinoGame game) {
        int hungerCost;
        int thirstCost;
        String gameNameClean = game.getGameName().toLowerCase();

        switch (gameNameClean) {
            case "slot_machine":
                hungerCost = PlayerConfig.SLOTS_HUNGER_COST;
                thirstCost = PlayerConfig.SLOTS_THIRST_COST;
                break;
            case "roulette":
                hungerCost = PlayerConfig.ROULETTE_HUNGER_COST;
                thirstCost = PlayerConfig.ROULETTE_THIRST_COST;
                break;
            case "blackjack":
                hungerCost = PlayerConfig.BLACKJACK_HUNGER_COST;
                thirstCost = PlayerConfig.BLACKJACK_THIRST_COST;
                break;
            default:
                hungerCost = 2;
                thirstCost = 2;
                break;
        }

        SurvivalManager.decreaseEntityHunger(currentPlayer, hungerCost);
        SurvivalManager.decreaseEntityThirst(currentPlayer, thirstCost);
    }

    /**
     * Updates world Events.
     */
    public void updateEnvironmentalEvents(){
        if (random.nextInt(100) < 30) {
            java.util.List<MapRoom> temporaryPool = new java.util.ArrayList<>(MapManager.getShadyGuyValidRooms());
            temporaryPool.remove(shadyGuyCurrentRoom);

            if (!temporaryPool.isEmpty()) {
                int randomIndex = random.nextInt(temporaryPool.size());
                this.shadyGuyCurrentRoom = temporaryPool.get(randomIndex);

                // TODO: Move this property to a dedicated WorldSave system in the future.
                // It is currently stored here as it's the only persistent global state that doesn't strictly belong to the player model.
                currentPlayer.setShadyGuyRoomName(shadyGuyCurrentRoom.getRoomName());
            }
        }
    }
}
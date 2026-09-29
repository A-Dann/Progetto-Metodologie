package it.unicam.cs.mpgc.rpg129547.models;

import it.unicam.cs.mpgc.rpg129547.config.RoomsConfig;
import it.unicam.cs.mpgc.rpg129547.interfaces.IPlayer;

import java.util.HashSet;
import java.util.Set;

import static it.unicam.cs.mpgc.rpg129547.config.PlayerConfig.*;

/**
 * Represents the playable character.
 * This class contains the character's attributes and parameters.
 */
public class Player extends Entity implements IPlayer
{
    private String name;

    private final Set<String> activeStates;
    private final Inventory inventory;
    private String currentRoomName;

    // TODO: Move this property to a dedicated WorldSave system in the future.
    // It is currently stored here as it's the only persistent global state that doesn't strictly belong to the player model.
    private String shadyGuyRoomName;

    private int hunger;
    private int thirst;
    private long chips;
    private int luck;

    /**
     * Constructs a new Player instance with initialized stats and inventory.
     * @param name The name of the player.
     */
    public Player(String name) {
        super("p_" + System.currentTimeMillis(), STARTING_HEALTH);

        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Player name cannot be empty.");
        }
        this.name = name.trim();

        this.activeStates = new HashSet<>();
        this.inventory = new Inventory();

        this.hunger = STARTING_HUNGER;
        this.thirst = STARTING_THIRST;
        this.chips = STARTING_CHIPS;
        this.luck = STARTING_LUCK;
    }

    /**
     * Overloaded constructor that creates a new Player instance with specific stats and inventory.
     * Used when loading an existing game.
     * @param id        The unique name profile of the player character.
     * @param name      The name of the player.
     * @param health    The player's health points.
     * @param hunger    The player's hunger points.
     * @param thirst    The player's thirst points.
     * @param chips     The player's chips.
     */
    public Player(String id, String name, int health, int hunger, int thirst, long chips, String currentRoom) {
        super(id, health);

        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Loaded player name cannot be empty.");
        }
        this.name = name.trim();

        this.activeStates = new HashSet<>();
        this.inventory = new Inventory();

        this.currentRoomName = (currentRoom == null || currentRoom.trim().isEmpty()) ? RoomsConfig.STARTING_ROOM : currentRoom;

        this.hunger = hunger;
        this.thirst = thirst;
        this.chips = chips;
        this.luck = STARTING_LUCK;
    }

    /* ---------------------------------------------------------------------------------
     * GETTER METHODS
     * ---------------------------------------------------------------------------------- */
    public String getName() {
        return name;
    }

    public int getHunger() {
        return this.hunger;
    }

    public int getThirst() {
        return this.thirst;
    }

    public long getChips() {
        return this.chips;
    }

    public int getLuck() {
        return this.luck;
    }

    public Inventory getInventory() {
        return this.inventory;
    }

    public String getCurrentRoomName() {
        return this.currentRoomName;
    }

    // TODO: Move this property to a dedicated WorldSave system in the future.
    // It is currently stored here as it's the only persistent global state that doesn't strictly belong to the player model.
    public String getShadyGuyRoomName() {
        return this.shadyGuyRoomName;
    }

    /* ---------------------------------------------------------------------------------
     * SETTER METHODS
     * These methods allow updating the player's attributes.
     * ---------------------------------------------------------------------------------- */
    public void setName(String name) {
        this.name = name;
    }

    public void setHunger(int hunger) {
        this.hunger = hunger;
    }

    public void setThirst(int thirst) {
        this.thirst = thirst;
    }

    public void setChips(long chips) {
        this.chips = chips;
    }

    public void setLuck(int luck) {
        this.luck = luck;
    }

    public void setCurrentRoomName(String currentRoomName) {
        this.currentRoomName = currentRoomName;
    }

    // TODO: Move this property to a dedicated WorldSave system in the future.
    // It is currently stored here as it's the only persistent global state that doesn't strictly belong to the player model.
    public void setShadyGuyRoomName(String roomName) {
        this.shadyGuyRoomName = roomName;
    }

    /* ---------------------------------------------------------------------------------
     * STATE METHODS
     * These methods are used to manage the player's states.
     * ---------------------------------------------------------------------------------- */
    /**
     * Adds an active state/effect to the player.
     * @param state The name of the state.
     */
    public void addState(String state) {
        if (state != null && !state.isBlank()) {
            this.activeStates.add(state.toUpperCase());
        }
    }

    /**
     * Removes an active state/effect from the player.
     * @param state The name of the state to remove.
     */
    public void removeState(String state) {
        if (state != null) {
            this.activeStates.remove(state.toUpperCase());
        }
    }

    /**
     * Checks if the player currently has a specific state.
     * @param state The name of the state to check.
     * @return true if the state is active, false otherwise.
     */
    public boolean hasState(String state) {
        if (state == null)
            return false;

        return this.activeStates.contains(state.toUpperCase());
    }

    /**
     * @return A copy of all active states.
     */
    public Set<String> getActiveStates() {
        return new HashSet<>(this.activeStates);
    }
}

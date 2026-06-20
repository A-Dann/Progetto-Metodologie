package it.unicam.cs.mpgc.rpg129547.models;

import it.unicam.cs.mpgc.rpg129547.interfaces.IPlayer;
import static it.unicam.cs.mpgc.rpg129547.config.GameConfig.*;

/**
 * Represents the playable character.
 * This class contains the character's attributes and parameters.
 */
public class Player extends Entity implements IPlayer
{
    private String name;

    private final Inventory inventory;

    private int hunger;
    private int thirst;
    private int chips;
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
    public Player(String id, String name, int health, int hunger, int thirst, int chips) {
        super(id, health);

        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Loaded player name cannot be empty.");
        }
        this.name = name.trim();

        this.inventory = new Inventory();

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

    public int getChips() {
        return this.chips;
    }

    public int getLuck() {
        return this.luck;
    }

    public Inventory getInventory() {
        return this.inventory;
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

    public void setChips(int chips) {
        this.chips = chips;
    }

    public void setLuck(int luck) {
        this.luck = luck;
    }
}

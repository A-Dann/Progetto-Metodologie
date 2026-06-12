package it.unicam.cs.mpgc.rpg129547.models;

import it.unicam.cs.mpgc.rpg129547.interfaces.IPlayer;
import static it.unicam.cs.mpgc.rpg129547.config.GameConfig.*;

/**
 * Represents the playable character.
 * This class contains the character's attributes and parameters.
 */
public class Player extends Entity implements IPlayer
{
    private final Inventory inventory;

    private int hunger;
    private int thirst;
    private int chips;
    private int luck;

    /**
     * Constructs a new Player instance with specialized survival stats and inventory.
     * @param id The unique name profile of the player character.
     * @param inventory The player's inventory (instantiates a fresh one if null is passed).
     */
    public Player(String id, Inventory inventory) {
        super(id, STARTING_HEALTH);
        this.hunger = STARTING_HUNGER;
        this.thirst = STARTING_THIRST;
        this.chips = STARTING_CHIPS;
        this.luck = STARTING_LUCK;

        this.inventory = (inventory == null) ? new Inventory() : inventory;
    }

    /* ---------------------------------------------------------------------------------
     * GETTER METHODS
     * ---------------------------------------------------------------------------------- */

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

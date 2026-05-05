package it.unicam.cs.mpgc.rpg129547.models;

import it.unicam.cs.mpgc.rpg129547.interfaces.IPlayer;

/**
 * Represents the playable character.
 * This class contains the character's attributes and parameters.
 */
public class Player implements IPlayer
{
    /**
     * Defines the minimum and maximum ranges for the state variables.
     */
    private static final int MAX_STAT = 100;
    private static final int MIN_STAT = 0;
    private static final int MAX_TOLLERANCE = 125;
    private static final int numberOfSlots = 3;

    private final Inventory inventory;

    private int health;
    private int hunger;
    private int thirst;
    private int chips;
    private int luck;

    public Player() {
        this.health = MAX_STAT;
        this.hunger = MAX_STAT;
        this.thirst = MAX_STAT;
        this.chips = 50;
        this.luck = MIN_STAT;
        this.inventory = new Inventory(numberOfSlots);
    }


    /* ---------------------------------------------------------------------------------
     * GETTER METHODS
     * These methods provide read access to the player's parameters.
     * ---------------------------------------------------------------------------------- */

    public int getMaxStatValue() {
        return MAX_STAT;
    }

    public int getMinStatValue() {
        return MIN_STAT;
    }

    public int getMaxTolleranceValue() {
        return MAX_TOLLERANCE;
    }

    public int getHealth() {
        return this.health;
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

    @Override
    public boolean hasLuckyObject() {
        return inventory.hasLuckyObject();
    }

    /* ---------------------------------------------------------------------------------
     * SETTER METHODS
     * These methods allow updating the player's attributes.
     * ---------------------------------------------------------------------------------- */

    public void setHealth(int health) {
        this.health = health;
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

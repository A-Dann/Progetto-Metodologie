package it.unicam.cs.mpgc.rpg129547.models;

import it.unicam.cs.mpgc.rpg129547.config.Gender;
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
    private Gender gender;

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
     * Private constructor accessible by the Builder.
     * Copies state from the Builder configuration into the Player instance.
     *
     * @param builder The Builder instance containing the player's configuration.
     */
    private Player(Builder builder) {
        // Initialize immutable ID and health in the base Entity class
        super(builder.id, builder.health);

        this.name = builder.name;
        this.gender = builder.gender;

        this.activeStates = new HashSet<>(builder.activeStates);
        this.inventory = builder.inventory;

        this.hunger = builder.hunger;
        this.thirst = builder.thirst;
        this.chips = builder.chips;
        this.luck = builder.luck;

        this.currentRoomName = builder.currentRoomName;
    }

    /**
     * Static Builder class for controlled and flexible creation of Player instances.
     * Implements the Builder Pattern (Fluent Interface) with default values.
     */
    public static class Builder
    {
        /* ---------------------------------------------------------------------------------
         * DEFAULT VALUES FOR NEW GAMES
         * ---------------------------------------------------------------------------------- */
        private String id = "p_" + System.currentTimeMillis();

        private String name = DEFAULT_NAME;
        private Gender gender = DEFAULT_GENDER;
        private int health = STARTING_HEALTH;
        private int hunger = STARTING_HUNGER;
        private int thirst = STARTING_THIRST;
        private long chips = STARTING_CHIPS;
        private int luck = STARTING_LUCK;
        private String currentRoomName = RoomsConfig.STARTING_ROOM;
        private Set<String> activeStates = new HashSet<>();
        private Inventory inventory = new Inventory();

        /**
         * Sets a specific ID for the player.
         *
         * @param id The persistent ID loaded from storage.
         * @return This Builder instance for method chaining.
         */
        public Builder id(String id) {
            if (id != null && !id.isBlank()) {
                this.id = id;
            }
            return this;
        }

        /**
         * Sets the character's name.
         *
         * @param name The player's name.
         * @return This Builder instance for method chaining.
         */
        public Builder name(String name) {
            if (name != null && !name.isBlank()) this.name = name.trim();
            return this;
        }

        /**
         * Sets the character's gender.
         *
         * @param gender The player's gender.
         * @return This Builder instance for method chaining.
         */
        public Builder gender(Gender gender) {
            if (gender != null) this.gender = gender;
            return this;
        }

        /**
         * Sets the active status effects applied to the player.
         *
         * @param states Set of active states.
         * @return This Builder instance for method chaining.
         */
        public Builder activeStates(Set<String> states) {
            if (states != null) this.activeStates = states;
            return this;
        }

        /**
         * Assigns a pre-populated inventory to the player.
         *
         * @param inventory The inventory instance.
         * @return This Builder instance for method chaining.
         */
        public Builder inventory(Inventory inventory) {
            if (inventory != null) this.inventory = inventory;
            return this;
        }

        public Builder health(int health) {
            this.health = Math.max(0, health);
            return this;
        }

        public Builder hunger(int hunger) {
            this.hunger = Math.max(0, hunger);
            return this;
        }

        public Builder thirst(int thirst) {
            this.thirst = Math.max(0, thirst);
            return this;
        }

        public Builder chips(long chips) {
            this.chips = Math.max(0L, chips);
            return this;
        }

        public Builder luck(int luck) { this.luck = luck; return this; }
        public Builder currentRoomName(String room) { this.currentRoomName = room; return this; }

        /**
         * Assembles and returns the final Player instance by passing
         * this Builder instance into the private Player constructor.
         *
         * @return A fully constructed Player instance.
         */
        public Player build() {
            return new Player(this);
        }
    }

    /* ---------------------------------------------------------------------------------
     * GETTER METHODS
     * ---------------------------------------------------------------------------------- */
    public String getName() {
        return name;
    }

    public Gender getGender() {
        return gender;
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

    public void setGender(Gender gender) {
        this.gender = gender;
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

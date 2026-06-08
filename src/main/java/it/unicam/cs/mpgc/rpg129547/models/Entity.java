package it.unicam.cs.mpgc.rpg129547.models;

import it.unicam.cs.mpgc.rpg129547.interfaces.Health;

/**
 * Represents any living being in the game world.
 */
public abstract class Entity implements Health
{

    private final String id;
    private int health;


    public Entity(String id,  int health) {
        this.id = id;
        this.health = health;
    }

    // Getter e Setter di base
    public String getId() {
        return id;
    }

    public int getHealth() {
        return health;
    }

    public void setHealth(int health) {
        this.health = health;
    }
}
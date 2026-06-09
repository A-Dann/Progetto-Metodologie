package it.unicam.cs.mpgc.rpg129547.coreItems;

import it.unicam.cs.mpgc.rpg129547.services.CoreManager;
import it.unicam.cs.mpgc.rpg129547.models.Player;

import java.util.Objects;

/**
 * Base class for all in-game objects.
 * Uses Generics to ensure each object it's managed by its respective Manager.
 * @param <GenericManager>> The specific type of Manager that operates the effects of the object.
 */
public abstract class GenericObject<GenericManager extends CoreManager>
{
    protected final String name;
    protected final String description;
    protected final int price;

    /**
     * Constructs a new GenericObject with a name and description.
     * * @param name The name of the object.
     * @param description A description of the object.
     */
    public GenericObject(String name, String description, int price) {
        this.name = Objects.requireNonNull(name, "Object's name must not be null");
        this.description = Objects.requireNonNull(description, "Object's description must not be null");
        if (price <= 0) {
            throw new IllegalArgumentException("Object's price must be greater than 0");
        }
        this.price = price;
    }

    /**
     * Executes the object's primary function.
     * @param target The specific target of the object's effect.
     * @param manager The specific manager assigned to handle this object's logic.
     */
    public abstract void use(Player target, GenericManager manager);

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public int getPrice() {
        return price;
    }
}
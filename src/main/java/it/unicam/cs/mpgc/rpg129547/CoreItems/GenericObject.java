package it.unicam.cs.mpgc.rpg129547.CoreItems;

import Services.CoreManager;
import it.unicam.cs.mpgc.rpg129547.Models.Gambler;

import java.util.Objects;

/**
 * Base class for all in-game objects.
 * Uses Generics to ensure each object it's managed by its respective Manager.
 * @param <GenericManager>> The specific type of Manager that operates the effects of the object.
 */
public abstract class GenericObject<GenericManager extends CoreManager> implements Obejct
{
    protected final String name;
    protected final String description;

    /**
     * Constructs a new GenericObject with a name and description.
     * * @param name The name of the object.
     * @param description A description of the object.
     */
    public GenericObject(String name, String description) {
        this.name = Objects.requireNonNull(name, "Object's name must not be null");
        this.description = Objects.requireNonNull(description, "Object's description must not be null");
    }

    /**
     * Executes the object's primary function.
     * @param target The specific target of the object's effect.
     * @param manager The specific manager assigned to handle this object's logic.
     */
    public abstract void use(Gambler target, GenericManager manager);

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }
}
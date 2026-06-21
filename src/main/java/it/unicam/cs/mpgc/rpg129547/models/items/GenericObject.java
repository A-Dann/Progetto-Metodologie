package it.unicam.cs.mpgc.rpg129547.models.items;
import java.util.Objects;

/**
 * Base class for all in-game objects.
 * Defines the common structural properties and execution contracts for items
 * */
public abstract class GenericObject{
    protected final String id;
    protected final String name;
    protected final String description;
    protected final int price;

    /**
     * Constructs a new GenericObject with a name and description.
     * * @param name The name of the object.
     * @param description A description of the object.
     */
    public GenericObject(String id, String name, String description, int price) {
        this.id = Objects.requireNonNull(id, "Object's id must not be null");
        this.name = Objects.requireNonNull(name, "Object's name must not be null");
        this.description = Objects.requireNonNull(description, "Object's description must not be null");
        if (price <= 0) {
            throw new IllegalArgumentException("Object's price must be greater than 0");
        }
        this.price = price;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public int getPrice() {
        return price;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;

        if(!(o instanceof GenericObject that))
            return false;

        return this.id.equals(that.id);
    }
}
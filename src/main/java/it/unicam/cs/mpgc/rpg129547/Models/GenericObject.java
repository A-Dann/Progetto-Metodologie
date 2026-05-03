package it.unicam.cs.mpgc.rpg129547.Models;

import Services.HealthManager;
import it.unicam.cs.mpgc.rpg129547.Interfaces.Obejct;
import it.unicam.cs.mpgc.rpg129547.Interfaces.Player;

import java.util.Objects;

/**
 * Classe base che raggruppa le caratteristiche comuni a tutti gli oggetti.
 */
public abstract class GenericObject implements Obejct
{
    protected final String name;
    protected final String description;

    public GenericObject(String name, String description) {
        this.name = Objects.requireNonNull(name, "Object's name must not be null");
        this.description = Objects.requireNonNull(description, "Object's description must not be null");
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public abstract void use(Player player, HealthManager healthManager);
}
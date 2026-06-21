package it.unicam.cs.mpgc.rpg129547.services.persistence;

/**
 * A lightweight immutable data carrier used to pass save
 * file information to the GUI for the "Continue Game" menu.
 *
 * @param id     The unique profile ID.
 * @param name   The character name.
 * @param chips  Amount of chips the player has.
 */
public record SavePreview(String id, String name, long chips) {}
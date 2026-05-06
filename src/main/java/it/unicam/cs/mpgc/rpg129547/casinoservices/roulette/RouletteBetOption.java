package it.unicam.cs.mpgc.rpg129547.casinoservices.roulette;

/**
 * Represents a specific betting option on the Roulette table.
 * Contains the available betting types and uses constructor overloading to
 * strictly separate simple bets from single-number bets.
 */
public record RouletteBetOption(RouletteBetOption.BetType type, Integer chosenNumber) {

    /**
     * Defines all the available betting options on a Roulette table.
     * The physical engine (Roulette.java) no longer needs to know about these.
     */
    public enum BetType {
        SINGLE_NUMBER("Single Number"),
        RED("Red Color"),
        BLACK("Black Color"),
        EVEN("Even Numbers"),
        ODD("Odd Numbers"),
        LOW("Low Numbers (1-18)"),
        HIGH("High Numbers (19-36)"),
        DOZEN_1ST("1st Dozen (1-12)"),
        DOZEN_2ND("2nd Dozen (13-24)"),
        DOZEN_3RD("3rd Dozen (25-36)"),
        COLUMN_1ST("1st Column"),
        COLUMN_2ND("2nd Column"),
        COLUMN_3RD("3rd Column");

        private final String description;

        BetType(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }

    /**
     * Constructor for simple group bets (Red, Even, Low, etc).
     */
    public RouletteBetOption(BetType type) {
        this(type, null);
        if (type == BetType.SINGLE_NUMBER) {
            throw new IllegalArgumentException("Single number bets must specify a chosen number!");
        }
    }

    /**
     * Constructor specifically for single-number bets.
     */
    public RouletteBetOption(int chosenNumber) {
        this(BetType.SINGLE_NUMBER, chosenNumber);
        if (chosenNumber < 0 || chosenNumber > 36) {
            throw new IllegalArgumentException("Invalid roulette number: " + chosenNumber);
        }
    }
}
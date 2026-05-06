package it.unicam.cs.mpgc.rpg129547.casinoservices.roulette;

import java.util.Set;

/**
 * Represents the 37 numbers of a Roulette wheel (0-36).
 * Automatically deduces its own color using the set of red numbers.
 */
public enum RouletteNumber {
    ZERO(0), ONE(1), TWO(2), THREE(3), FOUR(4), FIVE(5), SIX(6), SEVEN(7),
    EIGHT(8), NINE(9), TEN(10), ELEVEN(11), TWELVE(12), THIRTEEN(13),
    FOURTEEN(14), FIFTEEN(15), SIXTEEN(16), SEVENTEEN(17), EIGHTEEN(18),
    NINETEEN(19), TWENTY(20), TWENTY_ONE(21), TWENTY_TWO(22), TWENTY_THREE(23),
    TWENTY_FOUR(24), TWENTY_FIVE(25), TWENTY_SIX(26), TWENTY_SEVEN(27),
    TWENTY_EIGHT(28), TWENTY_NINE(29), THIRTY(30), THIRTY_ONE(31),
    THIRTY_TWO(32), THIRTY_THREE(33), THIRTY_FOUR(34), THIRTY_FIVE(35),
    THIRTY_SIX(36);

    public enum Color {
        GREEN, RED, BLACK
    }

    /**
     * Nested static helper class to safely load the set of red numbers
     * before any enum instance attempts to access it during construction.
     */
    private static class ColorHolder {
        // Static set of red numbers (uses this to deduce all other colors)
        private static final Set<Integer> RED_NUMBERS = Set.of(
                1, 3, 5, 7, 9, 12, 14, 16, 18, 19, 21, 23, 25, 27, 30, 32, 34, 36
        );
    }

    private final int value;
    private final Color color;

    /**
     * This constructor generates all numbers and
     * automatically assigns them their respective color
     */
    RouletteNumber(int value) {
        this.value = value;

        if (value == 0) {
            this.color = Color.GREEN;
        } else if (ColorHolder.RED_NUMBERS.contains(value)) {
            this.color = Color.RED;
        } else {
            this.color = Color.BLACK;
        }
    }

    public int getValue() {
        return this.value;
    }

    public Color getColor() {
        return this.color;
    }

    public boolean isRed() {
        return this.color == Color.RED;
    }

    public boolean isBlack() {
        return this.color == Color.BLACK;
    }

    public boolean isGreen() {
        return this.color == Color.GREEN;
    }

    /**
     * Retrieves the enum constant associated with the specified integer value.
     *
     * @param value the numerical value of the roulette number (0-36).
     * @return the corresponding {@link RouletteNumber} enum constant.
     * @throws IllegalArgumentException if the value is not between 0 and 36.
     */
    public static RouletteNumber fromValue(int value) {
        if (value < 0 || value > 36) {
            throw new IllegalArgumentException("Invalid roulette number: " + value);
        }

        return values()[value];
    }
}
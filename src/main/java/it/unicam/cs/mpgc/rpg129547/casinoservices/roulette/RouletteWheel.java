package it.unicam.cs.mpgc.rpg129547.casinoservices.roulette;

import java.util.Random;

/**
 * The roulette wheel: draws a number on the wheel.
 */
public class RouletteWheel {

    private final Random random = new Random();

    /**
     * Performs a fair spin over all the numbers of the wheel.
     */
    public RouletteNumber spin() {
        RouletteNumber[] numbers = RouletteNumber.values();
        return numbers[random.nextInt(numbers.length)];
    }
}
package it.unicam.cs.mpgc.rpg129547.casinoservices;

import it.unicam.cs.mpgc.rpg129547.models.Player;

import java.util.EnumMap;
import java.util.Map;
import java.util.Random;

public class SlotMachine extends CasinoGame
{
    public enum Symbols {
        CHERRY("🍒"),
        LEMON("🍋"),
        ORANGE("🍊"),
        GRAPE("🍇"),
        BELL("🔔"),
        BAR("➖"),
        SEVEN("7️");

        private final String symbol;

        Symbols(String symbol) {
            this.symbol = symbol;
        }

        public String getSymbol() {
            return symbol;
        }
    }

    // ====================================================================================
    // 1. GAME CONFIGURATION (INTEGER 1-100)
    // ====================================================================================

    private static final Map<Symbols, Integer> BASE_PROBABILITY = new EnumMap<>(Symbols.class);
    static {
        BASE_PROBABILITY.put(Symbols.CHERRY, 22);
        BASE_PROBABILITY.put(Symbols.LEMON,  21);
        BASE_PROBABILITY.put(Symbols.ORANGE, 17);
        BASE_PROBABILITY.put(Symbols.GRAPE,  15);
        BASE_PROBABILITY.put(Symbols.BELL,   11);
        BASE_PROBABILITY.put(Symbols.BAR,    9);
        BASE_PROBABILITY.put(Symbols.SEVEN,  5);
    }

    /**
     * They represent the percentage boost a symbol gets when it appears
     * on the precedent reel.
     * These numbers are calibrated for a 60/40 balance.
     */
    private static final int REEL_2_BOOST = 46; // +46% chance to match Reel 1
    private static final int REEL_3_BOOST = 46; // +46% chance to match Reel 1 & Reel 2

    private final Random random = new Random();

    private final SlotTier tier;
    private final Paytable<SpinResult> paytable;

    /**
     * Represents the outcome of a single slot machine spin.
     * This record acts as a read-only data container that captures a
     * snapshot of the game state after a spin is completed.
     * @param reelSnapshot  the final symbols displayed on the reels.
     * @param isWin         true if the spin resulted in a win, false otherwise.
     * @param winningSymbol the symbol that triggered the win, or null if lost.
     */
    public record SpinResult(Symbols[] reelSnapshot, boolean isWin, Symbols winningSymbol){}

    /**
     * Constructor initializing the Slot Machine with its dynamic tier configuration
     * and its dedicated external paytable.
     */
    public SlotMachine(SlotTier tier, Paytable<SpinResult> paytable) {
        super(
                tier.name() + " Slot Machine",
                tier.getMinBet(),
                tier.getMaxBet());
        this.tier = tier;
        this.paytable = paytable;
    }

    /**
     * Executes the physical reel spin, matches outcomes with the Paytable,
     * and returns the final multiplier and description to the parent class.
     */
    @Override
    protected PlayableGame.GameResult runGameLogic(Player player, int betAmount) {
        SpinResult spin = this.spin();

        // 1. Let the injected Paytable evaluate the spin result to get the multiplier
        int multiplier = paytable.getMultiplier(spin);

        // 2. Declare the description with a default "loss" message
        String description = "Reels: [" + spin.reelSnapshot()[0].getSymbol() + "]"
                + "[" + spin.reelSnapshot()[1].getSymbol() + "]"
                + "[" + spin.reelSnapshot()[2].getSymbol() + "] - Better luck next time!";

        // 3. If the spin is a win, update the description
        if (spin.isWin()) {
            Symbols winner = spin.winningSymbol();
            description = "Reels: [" + spin.reelSnapshot()[0].getSymbol() + "]"
                    + "[" + spin.reelSnapshot()[1].getSymbol() + "]"
                    + "[" + spin.reelSnapshot()[2].getSymbol() + "] - YOU WIN! " + winner.name() + " (" + multiplier + "x)";
        }

        return new PlayableGame.GameResult(multiplier, description);
    }


    // ====================================================================================
    // 2. HELPER FUNCTIONS (INTEGER SPIN ENGINE)
    // ====================================================================================

    /**
     * Selects a single symbol from a probability map using a weighted random distribution.
     * The Symbols weight are aligned on a scale form 1 to 100 (ordered from the most common to the least).
     * A random number is then generated and mapped to its corresponding symbol on the scale.
     *
     * @param probabilityMap a map containing the symbols and their respective integer weights (1-100)
     * @return the randomly selected {@link Symbols}.
     */
    private Symbols getSymbolFromSpin(Map<Symbols, Integer> probabilityMap) {
        // Generates an integer between 1 and 100
        int randomValue = random.nextInt(100) + 1;
        int weightSum = 0;

        for (Map.Entry<Symbols, Integer> entry : probabilityMap.entrySet()) {
            weightSum += entry.getValue();
            if (randomValue <= weightSum) {
                return entry.getKey();
            }
        }

        // Safety line in case for some reason the number selected is outOfScale
        // Kind of difficult since there is a check while generating the boostedMap that makes sure
        // that the totalWeight is 100.
        return Symbols.values()[0];
    }

    /**
     * Dynamically scales the probability distribution of the slot machine's symbols by applying
     * a temporary boost to a target symbol and proportionally shrinking the rest.
     * * @param boostedSymbol the {@link Symbols} receiving the probability boost.
     * @param boostValue    the integer value representing the percentage boost.
     * @return a complete probability map guaranteed to sum up to exactly 100.
     */
    private Map<Symbols, Integer> generateBoostedMap(Symbols boostedSymbol, int boostValue) {
        Map<Symbols, Integer> boostedMap = new EnumMap<>(Symbols.class);

        // Assigns the Boosted Weight to the Boosted Symbol
        int newBoostedWeight = applyBoost(boostedMap, boostedSymbol, boostValue);

        // Distributes the remaining space proportionally among the non-boosted symbols
        int totalWeight = distributeRemainingProbability(boostedMap, boostedSymbol, newBoostedWeight);

        // Phase 3: Force-adjust any discrepancy to ensure the sum is EXACTLY 100
        adjustRoundingDiscrepancies(boostedMap, boostedSymbol, totalWeight);

        return boostedMap;
    }

    // ====================================================================================
    // 2.1. BOOSTED MAP HELPER METHODS
    // ====================================================================================

    /**
     * Calculates and stores the newly boosted weight for the target symbol.
     * The boost is capped at 99% to prevent guaranteed wins.
     */
    private int applyBoost(Map<Symbols, Integer> map, Symbols boostedSymbol, int boostValue) {
        int newBoostedWeight = Math.min(BASE_PROBABILITY.get(boostedSymbol) + boostValue, 99);
        map.put(boostedSymbol, newBoostedWeight);
        return newBoostedWeight;
    }

    /**
     * Scales and distributes the remaining probability space proportionally among non-boosted symbols.
     * @return the total weight sum of all symbols.
     */
    private int distributeRemainingProbability(Map<Symbols, Integer> map, Symbols boostedSymbol, int newBoostedWeight) {
        // The combined original weight of all non-boosted symbols
        int weightSumOfNonBoostedSymbols = 100 - BASE_PROBABILITY.get(boostedSymbol);

        // The new total capacity available for all non-boosted symbols
        int remainingSpace = 100 - newBoostedWeight;

        int totalWeight = newBoostedWeight;

        for (Map.Entry<Symbols, Integer> symbolProbability : BASE_PROBABILITY.entrySet()) {
            Symbols symbol = symbolProbability.getKey();

            // Skip the boosted symbol as its weight has already been set
            if (symbol == boostedSymbol) {
                continue;
            }

            int originalWeight = symbolProbability.getValue();

            // Determines the symbol's original ratio, then scales it to fit the remaining space
            float ratio = (float) originalWeight / weightSumOfNonBoostedSymbols;
            int newWeight = Math.round(ratio * remainingSpace);

            // Store the newly calculated weight and update the running total sum
            map.put(symbol, newWeight);
            totalWeight += newWeight;
        }

        return totalWeight;
    }

    /**
     * Fixes minor discrepancies (+1% or -1%) caused by integer rounding.
     * The difference is absorbed by the first available non-boosted symbol.
     */
    private void adjustRoundingDiscrepancies(Map<Symbols, Integer> map, Symbols boostedSymbol, int totalWeight) {
        int difference = 100 - totalWeight;
        if (difference != 0) {
            for (Symbols symbol : Symbols.values()) {
                if (symbol != boostedSymbol && map.containsKey(symbol)) {
                    int currentValue = map.get(symbol);
                    map.put(symbol, Math.max(0, currentValue + difference));
                    break;
                }
            }
        }
    }

    // ====================================================================================
    // 3. CORE GAME LOOP (THE SPIN)
    // ====================================================================================

    public SpinResult spin() {
        // Spin Reel 1 (random selection from the base pool)
        Symbols reel1 = getSymbolFromSpin(BASE_PROBABILITY);

        // Spin Reel 2 (apply boost to the same symbol that appeared on Reel 1 spin)
        Map<Symbols, Integer> reel2Map = generateBoostedMap(reel1, REEL_2_BOOST);
        Symbols reel2 = getSymbolFromSpin(reel2Map);

        // Spin Reel 3
        Symbols reel3;
        if (reel1 == reel2) {
            // If Reel 1 and Reel 2 match, applies a boost to the same symbol in Reel 3.
            Map<Symbols, Integer> reel3Map = generateBoostedMap(reel1, REEL_3_BOOST);
            reel3 = getSymbolFromSpin(reel3Map);
        } else {
            // If they don't match, Reel 3 spins normally without any boost
            reel3 = getSymbolFromSpin(BASE_PROBABILITY);
        }

        // Check if the player won (all three reels must display the same symbol)
        boolean isWin = (reel1 == reel2 && reel2 == reel3);

        return new SpinResult(
                new Symbols[]{reel1, reel2, reel3},
                isWin,
                isWin ? reel1 : null
        );
    }
}
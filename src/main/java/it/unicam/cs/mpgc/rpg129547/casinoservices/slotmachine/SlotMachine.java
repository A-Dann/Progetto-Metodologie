package it.unicam.cs.mpgc.rpg129547.casinoservices.slotmachine;

import it.unicam.cs.mpgc.rpg129547.casinoservices.casinointefaces.Paytable;
import it.unicam.cs.mpgc.rpg129547.casinoservices.core.*;
import it.unicam.cs.mpgc.rpg129547.models.Player;
import it.unicam.cs.mpgc.rpg129547.services.LuckManager;

import java.util.EnumMap;
import java.util.Map;
import java.util.Random;

/**
 * 3-Reeled Slot Machine with weighted probabilities and progressive reels boost.
 * Implements CasinoGame with an injected Paytable and delegates luck to CasinoLuckEngine.
 */
public class SlotMachine extends SingleBetCasinoGame {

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
    // 1. GAME CONFIGURATION
    // ====================================================================================

    private static final int TOTAL_PROBABILITY_RANGE = 100;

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

    private static final int REEL_2_BOOST = 46; // Base boost to match Reel 1
    private static final int REEL_3_BOOST = 46; // Base boost to match Reel 1 & Reel 2

    private final Random random = new Random();
    private final SlotTier tier;
    private final Paytable<SpinResult> paytable;
    private final CasinoLuckEngine luckEngine; // Injected Engine

    /**
     * Represents the outcome of a single slot machine spin.
     */
    public record SpinResult(Symbols[] reelSnapshot, boolean isWin, Symbols winningSymbol){}

    /**
     * Constructor initializing the Slot Machine with its dynamic tier configuration,
     * its dedicated external paytable, and the centralized luck engine.
     */
    public SlotMachine(SlotTier tier, Paytable<SpinResult> paytable, CasinoLuckEngine luckEngine) {
        // Aligned with the new 4-parameter constructor of SingleBetCasinoGame
        super(
                tier.name() + " Slot Machine",
                tier.getMinBet(),
                tier.getMidBet(),   // Added to support the mid button
                tier.getMaxBet()    // Added to support the max button
        );
        this.tier = tier;
        this.paytable = paytable;
        this.luckEngine = luckEngine;
    }

    /**
     * Executes the reel spin, matches outcomes with the Paytable,
     * and returns the final payout and description to the parent class.
     */
    @Override
    protected GameResult runGameLogic(Player player, LuckManager.LuckOutcome luck) {
        SpinResult spinResult = this.spin(luck);

        // Let the Paytable evaluate the spin result to get the multiplier
        int multiplier = paytable.getMultiplier(spinResult);

        // Calculates the payout using the standardized roundBet parameter
        int payoutAmount = getCurrentSelectedBet() * multiplier;

        // Generates a win/loss description depending on the result.
        String description = generateDescription(spinResult, multiplier);

        // Returns the core record type defined in CasinoGame
        return new GameResult(payoutAmount, description);
    }

    private static String generateDescription(SpinResult spinResult, int multiplier) {
        String description;

        // If won, update description
        if (spinResult.isWin()) {
            Symbols winner = spinResult.winningSymbol();
            description = "Reels: [" + spinResult.reelSnapshot()[0].getSymbol() + "]"
                    + "[" + spinResult.reelSnapshot()[1].getSymbol() + "]"
                    + "[" + spinResult.reelSnapshot()[2].getSymbol() + "] - YOU WIN! " + winner.name() + " (" + multiplier + "x)";
        }
        else // In case of a loss
        {
            description = "Reels: [" + spinResult.reelSnapshot()[0].getSymbol() + "]"
                    + "[" + spinResult.reelSnapshot()[1].getSymbol() + "]"
                    + "[" + spinResult.reelSnapshot()[2].getSymbol() + "] - Better luck next time!";
        }

            return description;
    }

    @Override
    public int getHungerCost() {
        return 1;
    }

    @Override
    public int getThirstCost() {
        return 1;
    }

    // ====================================================================================
    // 2. CORE GAME LOOP (THE SPIN)
    // ====================================================================================

    /**
     * Runs the spin using dynamic configurations loaded directly from the CasinoLuckEngine.
     */
    public SpinResult spin(LuckManager.LuckOutcome luck) {
        // 1. Fetch parameters from the central manager
        SlotLuckConfig config = luckEngine.getSlotConfig(luck);

        // 2. Dynamically calculate the active values
        Map<Symbols, Integer> activeBaseProbability = generateLuckAlteredBaseProbability(config);
        int activeReel2Boost = REEL_2_BOOST + config.reel2BoostBonus();
        int activeReel3Boost = REEL_3_BOOST + config.reel3BoostBonus();

        // Spin Reel 1 (random selection from the base pool)
        Symbols reel1 = getSymbolFromSpin(activeBaseProbability);

        // Spin Reel 2 (apply boost to match Reel 1)
        Map<Symbols, Integer> reel2Map = generateBoostedMap(activeBaseProbability, reel1, activeReel2Boost);
        Symbols reel2 = getSymbolFromSpin(reel2Map);

        // Spin Reel 3
        Symbols reel3;
        if (reel1 == reel2) {
            // Apply boost to match both reels
            Map<Symbols, Integer> reel3Map = generateBoostedMap(activeBaseProbability, reel1, activeReel3Boost);
            reel3 = getSymbolFromSpin(reel3Map);
        } else {
            // Standard fair spin
            reel3 = getSymbolFromSpin(activeBaseProbability);
        }

        // Check for win
        boolean isWin = (reel1 == reel2 && reel2 == reel3);

        return new SpinResult(
                new Symbols[]{reel1, reel2, reel3},
                isWin,
                isWin ? reel1 : null
        );
    }

    // ====================================================================================
    // 3. HELPER FUNCTIONS (INTEGER SPIN ENGINE)
    // ====================================================================================

    /**
     * Selects a single symbol from a probability map using a weighted random distribution.
     */
    private Symbols getSymbolFromSpin(Map<Symbols, Integer> probabilityMap) {
        int randomValue = random.nextInt(TOTAL_PROBABILITY_RANGE) + 1;
        int weightSum = 0;

        for (Map.Entry<Symbols, Integer> entry : probabilityMap.entrySet()) {
            weightSum += entry.getValue();
            if (randomValue <= weightSum) {
                return entry.getKey();
            }
        }

        return Symbols.values()[0];
    }

    /**
     * Dynamically alters the base symbol probabilities relying on the config shifts.
     */
    private Map<Symbols, Integer> generateLuckAlteredBaseProbability(SlotLuckConfig config) {
        Map<Symbols, Integer> alteredMap = new EnumMap<>(BASE_PROBABILITY);

        alteredMap.put(Symbols.CHERRY, BASE_PROBABILITY.get(Symbols.CHERRY) + config.cherryShift());
        alteredMap.put(Symbols.LEMON,  BASE_PROBABILITY.get(Symbols.LEMON) + config.lemonShift());
        alteredMap.put(Symbols.BAR,    BASE_PROBABILITY.get(Symbols.BAR) + config.barShift());
        alteredMap.put(Symbols.SEVEN,  BASE_PROBABILITY.get(Symbols.SEVEN) + config.sevenShift());

        return alteredMap;
    }

    /**
     * Scales the probability distribution by boosting a target symbol and shrinking the rest.
     */
    private Map<Symbols, Integer> generateBoostedMap(Map<Symbols, Integer> sourceMap, Symbols boostedSymbol, int boostValue) {
        Map<Symbols, Integer> boostedMap = new EnumMap<>(Symbols.class);

        int newBoostedWeight = Math.min(sourceMap.get(boostedSymbol) + boostValue, TOTAL_PROBABILITY_RANGE - 1);
        boostedMap.put(boostedSymbol, newBoostedWeight);

        int totalWeight = distributeRemainingProbability(boostedMap, sourceMap, boostedSymbol, newBoostedWeight);
        adjustRoundingDiscrepancies(boostedMap, boostedSymbol, totalWeight);

        return boostedMap;
    }

    // ====================================================================================
    // 3.1. BOOSTED MAP HELPER METHODS
    // ====================================================================================

    private int distributeRemainingProbability(Map<Symbols, Integer> map, Map<Symbols, Integer> sourceMap, Symbols boostedSymbol, int newBoostedWeight) {
        int weightSumOfNonBoostedSymbols = TOTAL_PROBABILITY_RANGE - sourceMap.get(boostedSymbol);
        int remainingSpace = TOTAL_PROBABILITY_RANGE - newBoostedWeight;
        int totalWeight = newBoostedWeight;

        for (Map.Entry<Symbols, Integer> symbolProbability : sourceMap.entrySet()) {
            Symbols symbol = symbolProbability.getKey();

            if (symbol == boostedSymbol) {
                continue;
            }

            int originalWeight = symbolProbability.getValue();
            float ratio = (float) originalWeight / weightSumOfNonBoostedSymbols;
            int newWeight = Math.round(ratio * remainingSpace);

            map.put(symbol, newWeight);
            totalWeight += newWeight;
        }

        return totalWeight;
    }

    private void adjustRoundingDiscrepancies(Map<Symbols, Integer> map, Symbols boostedSymbol, int totalWeight) {
        int difference = TOTAL_PROBABILITY_RANGE - totalWeight;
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
}
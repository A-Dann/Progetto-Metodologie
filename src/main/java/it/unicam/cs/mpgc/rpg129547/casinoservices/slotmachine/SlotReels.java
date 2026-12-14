package it.unicam.cs.mpgc.rpg129547.casinoservices.slotmachine;

import it.unicam.cs.mpgc.rpg129547.casinoservices.slotmachine.SlotMachine.SpinResult;
import it.unicam.cs.mpgc.rpg129547.casinoservices.slotmachine.SlotMachine.Symbols;

import java.util.EnumMap;
import java.util.Map;
import java.util.Random;

/**
 * The three reels of the Slot Machine: each symbol has a weight, and reels 2 and 3
 * are boosted towards the symbols already drawn.
 */
public class SlotReels {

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

    private final Random random = new Random();

    /**
     * @return a copy of the symbol weights without any alteration.
     */
    public Map<Symbols, Integer> getBaseWeights() {
        return new EnumMap<>(BASE_PROBABILITY);
    }

    /**
     * @param weights    the symbol weights of the round.
     * @param reel2Boost the boost of reel 2 towards reel 1.
     * @param reel3Boost the boost of reel 3 when reels 1 and 2 match.
     * @return the result of the spin.
     */
    public SpinResult spin(Map<Symbols, Integer> weights, int reel2Boost, int reel3Boost) {
        // 1. Reel 1 draws from the weights of the round.
        Symbols reel1 = getSymbolFromSpin(weights);

        // 2. Reel 2 is boosted to match reel 1.
        Symbols reel2 = getSymbolFromSpin(generateBoostedMap(weights, reel1, reel2Boost));

        // 3. Reel 3 is boosted only if the first two match.
        Symbols reel3 = (reel1 == reel2)
                ? getSymbolFromSpin(generateBoostedMap(weights, reel1, reel3Boost))
                : getSymbolFromSpin(weights);

        boolean isWin = (reel1 == reel2 && reel2 == reel3);
        return new SpinResult(new Symbols[]{reel1, reel2, reel3}, isWin, isWin ? reel1 : null);
    }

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

    private int distributeRemainingProbability(Map<Symbols, Integer> map, Map<Symbols, Integer> sourceMap, Symbols boostedSymbol, int newBoostedWeight) {
        int weightSumOfNonBoostedSymbols = TOTAL_PROBABILITY_RANGE - sourceMap.get(boostedSymbol);
        int remainingSpace = TOTAL_PROBABILITY_RANGE - newBoostedWeight;
        int totalWeight = newBoostedWeight;

        // Safety check: if no space remains or symbols are missing, prevent division by zero
        if (weightSumOfNonBoostedSymbols <= 0 || remainingSpace <= 0)
            return totalWeight;

        for (Map.Entry<Symbols, Integer> symbolProbability : sourceMap.entrySet()) {
            Symbols symbol = symbolProbability.getKey();

            if (symbol == boostedSymbol) {
                continue;
            }

            int originalWeight = symbolProbability.getValue();
            double ratio = (double) originalWeight / weightSumOfNonBoostedSymbols;
            int newWeight = Math.max(1, (int) Math.round(ratio * remainingSpace));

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

                    int newValue = currentValue + difference;
                    if(newValue > 0)
                        map.put(symbol, newValue);
                    break;
                }
            }
        }
    }
}
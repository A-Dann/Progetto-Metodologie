package it.unicam.cs.mpgc.rpg129547.casinoservices.slotmachine;

import it.unicam.cs.mpgc.rpg129547.casinoservices.casinointefaces.Paytable;
import it.unicam.cs.mpgc.rpg129547.casinoservices.core.*;
import it.unicam.cs.mpgc.rpg129547.models.Player;
import it.unicam.cs.mpgc.rpg129547.services.player.LuckManager;

/**
 * 3-Reeled Slot Machine with weighted probabilities and progressive reels boost.
 * Coordinates bet and payout, delegating the spin to SlotLuck.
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

    private final Paytable<SpinResult> payTable;
    private final SlotLuck slotLuck;

    /**
     * Represents the outcome of a single slot machine spin.
     */
    public record SpinResult(Symbols[] reelSnapshot, boolean isWin, Symbols winningSymbol){}

    /**
     * Constructor initializing the Slot Machine with its dynamic tier configuration,
     * its dedicated external paytable, and the centralized luck engine.
     */
    public SlotMachine(Tier initialTier, Paytable<SpinResult> payTable, CasinoLuckEngine luckEngine) {
        super(initialTier.getTierName() + " Slot Machine", initialTier);

        this.payTable = payTable;
        this.slotLuck = new SlotLuck(luckEngine);
    }

    /**
     * Executes the reel spin, matches outcomes with the Paytable,
     * and returns the final payout and description to the parent class.
     */
    @Override
    protected GameResult runGameLogic(Player player, LuckManager.LuckOutcome luck) {
        SpinResult spinResult = this.spin(luck);

        // Let the Paytable evaluate the spin result to get the payout
        long bet = getCurrentSelectedBet();
        long payoutAmount = payTable.getPayout(spinResult, bet);

        // Generates a win/loss description depending on the result.
        String description = generateDescription(spinResult, payoutAmount / bet);

        // Returns the core record type defined in CasinoGame
        return new GameResult(payoutAmount, description);
    }

    private static String generateDescription(SpinResult spinResult, long multiplier) {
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

    // ====================================================================================
    // 2. CORE GAME LOOP (THE SPIN)
    // ====================================================================================

    /**
     * Spins the reels according to the player's luck.
     */
    public SpinResult spin(LuckManager.LuckOutcome luck) {
        return slotLuck.spin(luck);
    }
}
package it.unicam.cs.mpgc.rpg129547.casinoservices;

import it.unicam.cs.mpgc.rpg129547.models.Player;
import it.unicam.cs.mpgc.rpg129547.services.GamblingManager;

public abstract class CasinoGame implements PlayableGame {

    private final String gameName;
    private final int minBet;
    private final int maxBet;

    public CasinoGame(String gameName, int minBet, int maxBet) {
        this.gameName = gameName;
        this.minBet = minBet;
        this.maxBet = maxBet;
    }

    public String getGameName() {
        return gameName;
    }

    @Override
    public final boolean play(Player player, int betAmount) {
        int step1 = minBet;
        int step2 = minBet * 2;
        int step3 = maxBet;

        if (betAmount != step1 && betAmount != step2 && betAmount != step3) {
            System.out.println("[" + gameName + "] Invalid bet! Allowed bets: "
                    + step1 + " (1x), " + step2 + " (2x), or " + step3 + " (3x).");
            return false;
        }

        if (!GamblingManager.removeChips(player, betAmount)) {
            System.out.println("[" + gameName + "] Transaction failed: Insufficient chips.");
            return false;
        }

        PlayableGame.GameResult result = runGameLogic(player, betAmount);

        // MODIFICA QUI: Accreditiamo direttamente il payout calcolato dal gioco!
        int payout = result.payoutAmount(); // Cambiato da multiplier() a payoutAmount()
        if (payout > 0) {
            GamblingManager.addChips(player, payout);
        }

        System.out.println("[" + gameName + "] " + result.outcomeDescription());
        return true;
    }

    protected abstract PlayableGame.GameResult runGameLogic(Player player, int betAmount);
}
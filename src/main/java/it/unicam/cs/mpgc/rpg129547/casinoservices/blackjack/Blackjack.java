package it.unicam.cs.mpgc.rpg129547.casinoservices.blackjack;

import it.unicam.cs.mpgc.rpg129547.casinoservices.core.*;
import it.unicam.cs.mpgc.rpg129547.services.LuckManager;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Complete game logic for Blackjack. Handles the card shoe, dynamic hand score calculations
 * (including flexible Ace values), and the luck-based sleight-of-hand card swaps.
 */
public class Blackjack extends MultiBetCasinoGame
{

    // ====================================================================================
    // 1. GAME CONFIGURATION & STATE
    // ====================================================================================

    private final CasinoLuckEngine luckEngine;
    private final Random random;
    private final SlotTier tier;
    private final List<Integer> cardShoe;

    // Container for active bets placed on the table
    // Contenitore locale per le scommesse attive sui 3 Box
    private final List<Bet<BlackjackBettingSlot>> activeBets = new ArrayList<>();
    /**
     * Initializes a new Blackjack game engine.
     *
     * @param luckEngine the centralized casino luck engine.
     */
    public Blackjack(CasinoLuckEngine luckEngine, SlotTier tier, Random random) {
        super(tier + "Blackjack", tier.getMaxBet(), tier.getMaxBet());
        this.luckEngine = luckEngine;
        this.tier = tier;
        this.random = new Random();
        this.cardShoe = new ArrayList<>();
        generateNewShoe(4); // Starts the casino game with a standard 4-deck shoe
    }

    /**
     * Fills the shoe with multiple standard 52-card decks and shuffles them.
     * In Blackjack: 10, J, Q, K all equal 10. Aces default to 11.
     *
     * @param deckCount the number of decks to mix into the card shoe.
     */
    public void generateNewShoe(int deckCount) {
        this.cardShoe.clear();

        // Standard deck values per suit: 2-10, three 10s for face cards (J,Q,K), and 11 for Ace
        int[] standardDeckValues = {2, 3, 4, 5, 6, 7, 8, 9, 10, 10, 10, 10, 11};

        // Multiply by 4 suits and by the total number of decks requested
        for (int i = 0; i < deckCount; i++)
        {
            for (int suit = 0; suit < 4; suit++)
            {
                for (int value : standardDeckValues)
                {
                    this.cardShoe.add(value);
                }
            }
        }
        Collections.shuffle(this.cardShoe, this.random);
    }

    // ====================================================================================
    // 2. BETTING MANAGEMENT
    // ====================================================================================

    /**
     * Registers a validated a bet on the active bets.
     *
     * @param betOption the betting option (must be an instance of RouletteBetOption).
     * @param chips     the amount of chips allocated to this specific bet.
     * @return the exact amount of chips successfully registered and accepted on the board (0 if rejected).
     */
    @Override
    protected int registerBetOnBoard(Object betOption, int chips) {
        // 1. Type-safety check
        if (!(betOption instanceof BlackjackBettingSlot selectedSlot)) {
            return false;
        }

        // 2. Scan the active bets to find the one matching this bet's betOptions
        Bet<BlackjackBettingSlot> matchingBet = null;
        for (Bet<BlackjackBettingSlot> bet : this.activeBets) {
            if (bet.getGameType() == selectedSlot) {
                matchingBet = bet;
                break;
            }
        }

        // 3. If no bet exists yet for this slot, create it
        if (matchingBet == null) {
            this.activeBets.add(new Bet<>(selectedSlot, chips));
            return true;
        }

        // 4. If a bet already exists, adds the chips bet
        if (matchingBet.getChipsPlaced() >= this.getMaxBet()) {
            return false;
        }

        // 4. Update the existing bet (flatten to max or add chips)
        if (matchingBet.getChipsPlaced() + chips > this.getMaxBet()) {
            matchingBet.setChips(this.getMaxBet());
        } else {
            matchingBet.addChips(chips);
        }

        return true;
    }

    /**
     * Clears all currently placed bets from the table.
     */
    @Override
    public void clearRegisteredBets() {
        this.activeBets.clear();
    }


    /**
     * Calculates the total score of a hand, automatically converting Aces from 11 to 1
     * if the player would otherwise bust (> 21).
     *
     * @param hand the list of card values currently in the hand.
     * @return the optimal calculated total score.
     */
    public int calculateHandScore(List<Integer> hand) {
        int total = 0;
        int aceCount = 0;

        for (int card : hand)
        {
            total += card;
            if (card == 11)
            {
                aceCount++;
            }
        }

        // Adaptive Ace Logic: If we busted but have Aces valued at 11, reduce them to 1
        while (total > 21 && aceCount > 0)
        {
            total -= 10; // Converts an 11 into a 1
            aceCount--;
        }

        return total;
    }

    /**
     * Draws a card from the physical shoe. If luck conditions and deck availability
     * are met, it seamlessly swaps the natural draw with a tailored luck card.
     *
     * @param luckOutcome      the current tier of luck calculated by the LuckManager.
     * @param currentHandValue the score of the hand requesting the card.
     * @return the final card value dealt.
     */
    public int drawCardWithLuck(LuckManager.LuckOutcome luckOutcome, int currentHandValue) {
        // Safety reshuffle: If the shoe runs low, automatically open a new set of decks
        if (this.cardShoe.size() < 10)
        {
            generateNewShoe(4);
        }

        // 1. NATURAL DRAW: Standard deck extraction
        int naturalCardDrawn = this.cardShoe.remove(this.random.nextInt(this.cardShoe.size()));

        if (luckOutcome == LuckManager.LuckOutcome.NONE)
        {
            return naturalCardDrawn;
        }

        // 2. RETRIEVE PASSIVE CONFIGURATION FROM CENTRAL ENGINE
        BlackjackLuckConfig luckConfig = this.luckEngine.getBlackjackConfig(luckOutcome);

        // 3. TRIGGER CHECK (Filter 1)
        if (this.random.nextInt(100) < luckConfig.activationChance())
        {
            int gapToTwentyOne = 21 - currentHandValue;
            if (gapToTwentyOne <= 0) return naturalCardDrawn;

            // Math Segmentations (Thirds)
            int firstSectorUpperLimit = gapToTwentyOne / 3;
            int secondSectorUpperLimit = (gapToTwentyOne * 2) / 3;

            int lowerLimit = 0;
            int upperLimit = 0;
            boolean isTierActive = false;

            // Map the outcome locally using the values passed by the central engine
            switch (luckOutcome)
            {
                case LOW ->
                {
                    if (gapToTwentyOne > luckConfig.lowDeactivationGap())
                    {
                        lowerLimit = 1;
                        upperLimit = firstSectorUpperLimit;
                        isTierActive = true;
                    }
                }
                case MEDIUM ->
                {
                    if (gapToTwentyOne > luckConfig.mediumDeactivationGap())
                    {
                        lowerLimit = firstSectorUpperLimit + 1;
                        upperLimit = secondSectorUpperLimit;
                        isTierActive = true;
                    }
                }
                case HIGH ->
                {
                    lowerLimit = secondSectorUpperLimit + 1;
                    upperLimit = gapToTwentyOne;
                    if (lowerLimit > gapToTwentyOne)
                    {
                        lowerLimit = 1;
                    }
                    isTierActive = true;
                }
            }

            // 4. CARD GENERATION AND EXCHANGE (Filter 2)
            if (isTierActive && upperLimit >= lowerLimit && lowerLimit > 0)
            {
                int proposedLuckCard = this.random.nextInt((upperLimit - lowerLimit) + 1) + lowerLimit;

                // Verify if the luck card is strictly better and available in the physical deck
                if (isScoreBetter(naturalCardDrawn, proposedLuckCard, currentHandValue))
                {
                    if (this.cardShoe.remove(Integer.valueOf(proposedLuckCard)))
                    {
                        // Successful swap! Return natural card to the deck pool
                        this.cardShoe.add(naturalCardDrawn);
                        return proposedLuckCard;
                    }
                }
            }
        }

        return naturalCardDrawn;
    }

    /**
     * Evaluates if a proposed luck card yields a strictly superior strategic result
     * compared to the natural card drawn.
     */
    private boolean isScoreBetter(int naturalCard, int luckCard, int currentScore) {
        int outcomeWithNatural = currentScore + naturalCard;
        int outcomeWithLuck = currentScore + luckCard;

        if (outcomeWithNatural > 21 && outcomeWithLuck <= 21) return true;

        if (outcomeWithNatural <= 21 && outcomeWithLuck <= 21)
        {
            return outcomeWithLuck > outcomeWithNatural;
        }

        if (outcomeWithNatural > 21 && outcomeWithLuck > 21)
        {
            return outcomeWithLuck < outcomeWithNatural;
        }

        return false;
    }

    /**
     * Inspects the remaining cards left inside the shoe.
     *
     * @return an unmodifiable list of the shoe.
     */
    public List<Integer> getCardShoe() {
        return Collections.unmodifiableList(this.cardShoe);
    }
}
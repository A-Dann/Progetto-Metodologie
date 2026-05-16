package it.unicam.cs.mpgc.rpg129547.casinoservices.blackjack;

import it.unicam.cs.mpgc.rpg129547.casinoservices.casinomodels.Card;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents a single blackjack hand at the table.
 * Manages dynamic score calculation, tracking of soft aces, and splitting logic.
 */
public class BlackjackHand
{
    private final List<Card> handCards;
    private int handScore = 0;
    private int softAces = 0; // Tracks how many Aces in the hand are currently valued at 11 points

    /**
     * Constructs a blackjack hand with an existing list of cards.
     * * @param handCards the initial list backing this hand
     */
    public BlackjackHand() {
        this.handCards = new ArrayList<>();
    }

    public List<Card> getHandCards() {
        return handCards;
    }

    public int getHandScore() {
        return handScore;
    }

    /**
     * Adds a card to the hand and updates the point total.
     * Automatically downgrades Soft Aces (from 11 to 1) if the total score exceeds 21.
     * @param card the card drawn from the shoe
     */
    public void addCard(Card card){
        handCards.add(card);

        // If the card is an Ace, treat it as a Soft Ace (11 points) by default
        if(card.getRank().equals(Card.Ranks.ACE)){
            softAces++;
        }

        handScore += card.getValue();

        // Safety Net Loop: If the hand busts but contains active Soft Aces (11 pts),
        // downgrade them to Hard Aces (1 pt) one by one until the score is <= 21 or we run out of Soft Aces.
        while(handScore > 21 && softAces > 0){
            handScore = handScore - 10;
            softAces--;
        }
    }

    /**
     * Removes and returns the last card of the hand to initiate a split.
     * Resets and recalculates the internal score based on the single remaining card.
     * @return the Card to be moved to the new split hand
     * @throws IllegalStateException if the hand is not eligible for a split
     */
    public Card removeCardForSplit() {
        if (!isSplittable()) {
            throw new IllegalStateException("You cannot split after asking for a card.");
        }

        // 1. Removes the second card from the hand
        Card removedCard = handCards.removeLast();

        // 2. Resets the score and Ace count (If it's an Ace split) of the hand
        this.handScore = 0;
        this.softAces = 0;

        // 3. Recalculates the score using only the remaining card
        Card remainingCard = handCards.getFirst();

        if (remainingCard.getRank().equals(Card.Ranks.ACE)) {
            this.softAces++;
        }
        this.handScore = remainingCard.getValue();

        return removedCard;
    }

    /**
     * Determines whether the hand can be legally split.
     * A hand can only be split if it consists of exactly two cards of matching rank.
     * @return true if the hand can be split, false otherwise
     */
    public boolean isSplittable() {
        return handCards.size() == 2 && handCards.get(0).getRank().equals(handCards.get(1).getRank());
    }
}
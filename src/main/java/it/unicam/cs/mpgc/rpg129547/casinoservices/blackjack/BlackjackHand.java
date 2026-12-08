package it.unicam.cs.mpgc.rpg129547.casinoservices.blackjack;

import it.unicam.cs.mpgc.rpg129547.models.casino.Card;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Represents a single blackjack hand at the table.
 * Manages dynamic score calculation, tracking of soft aces, and splitting logic.
 */
public class BlackjackHand {

    private final List<Card> handCards;
    private final boolean isSplit;
    private boolean isStood = false;
    private int handScore = 0;
    private int softAces = 0; // Tracks how many Aces in the hand are currently valued at 11 points

    /**
     * Constructs an empty blackjack hand.
     *
     * @param isSplit whether this hand was created from a split
     */
    public BlackjackHand(boolean isSplit) {
        this.handCards = new ArrayList<>();
        this.isSplit = isSplit;
    }

    public List<Card> getHandCards() {
        return Collections.unmodifiableList(handCards);
    }

    public int getHandScore() {
        return handScore;
    }

    public boolean isStood() {
        return isStood;
    }

    public boolean isSplit() {
        return isSplit;
    }

    public void setStood(boolean stood) {
        this.isStood = stood;
    }

    /**
     * Adds a card to the hand and updates the point total.
     * Automatically downgrades Soft Aces (from 11 to 1) if the total score exceeds 21.
     *
     * @param card the card drawn from the shoe
     */
    public void addCard(Card card) {
        Objects.requireNonNull(card, "card cannot be null");
        if (isStood) {
            throw new IllegalStateException("Cannot add card after standing");
        }

        handCards.add(card);

        // If the card is an Ace, treat it as a Soft Ace (11 points) by default
        if (card.getRank().equals(Card.Ranks.ACE)) {
            softAces++;
        }

        handScore += card.getValue();

        // Safety Net Loop: If the hand busts but contains active Soft Aces (11 pts),
        // downgrade them to Hard Aces (1 pt) one by one until the score is <= 21, or we run out of Soft Aces.
        while (handScore > 21 && softAces > 0) {
            handScore = handScore - 10;
            softAces--;
        }
    }

    /**
     * Removes and returns the last card of the hand to initiate a split.
     * Resets and recalculates the internal score based on the single remaining card.
     *
     * @return the Card to be moved to the new split hand
     * @throws IllegalStateException if the hand is not eligible for a split
     */
    public Card removeCardForSplit() {
        if (!isSplittable()) {
            throw new IllegalStateException("You cannot split after asking for a card.");
        }

        Card removedCard = handCards.removeLast();

        // Resets the score and Ace count of the hand
        this.handScore = 0;
        this.softAces = 0;

        // Recalculates the score using only the remaining card
        Card remainingCard = handCards.getFirst();

        if (remainingCard.getRank().equals(Card.Ranks.ACE)) {
            this.softAces++;
        }
        this.handScore = remainingCard.getValue();

        return removedCard;
    }

    /**
     * Determines whether the hand can be legally split.
     * A hand can only be split if it consists of two cards of matching rank.
     *
     * @return true if the hand can be split, false otherwise
     */
    public boolean isSplittable() {
        return handCards.size() == 2 && handCards.get(0).getRank().equals(handCards.get(1).getRank());
    }

    /**
     * Checks if the hand is a natural Blackjack.
     *
     * @return true if the hand is a natural Blackjack, false otherwise
     */
    public boolean isBlackjack() {
        return handScore == 21 && handCards.size() == 2 && ! isSplit;
    }

    /**
     * Checks if the hand has exceeded 21 points.
     *
     * @return true if the hand is bust, false otherwise
     */
    public boolean isBust() {
        return handScore > 21;
    }
}
package it.unicam.cs.mpgc.rpg129547.casinoservices.casinomodels;

public class Card {

    public enum Suits {
        CUORI, QUADRI, FIORI, PICCHE
    }

    public enum Ranks {
        TWO(2), THREE(3), FOUR(4), FIVE(5), SIX(6), SEVEN(7),
        EIGHT(8), NINE(9), TEN(10), JACK(10), QUEEN(10), KING(10), ACE(11);

        private final int value;

        Ranks(int value) {
            this.value = value;
        }

        public int getValue() {
            return value;
        }
    }

    private final Suits suit;
    private final Ranks rank;

    public Card(Suits suit, Ranks rank) {
        this.suit = suit;
        this.rank = rank;
    }

    public int getValue() {
        return rank.getValue();
    }

    public Suits getSuit() {
        return suit;
    }

    public Ranks getRank() {
        return rank;
    }
}
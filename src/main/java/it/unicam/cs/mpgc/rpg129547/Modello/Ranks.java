package it.unicam.cs.mpgc.rpg129547.Modello;

public enum Ranks
{
    TWO(2), THREE(3), FOUR(4), FIVE(5), SIX(6), SEVEN(7), EIGHT(8), NINE(9), TEN(10), JACK(10), QUEEN(10), KING(10), ACE(11);

    private final int valore;

    Ranks(int valore)
    {
        this.valore = valore;
    }

    public int getValore() {
        return valore;
    }
}



public class Card {
    private int value;
    private char suit; // Suits: H, C, D, S

    public Card(int value, char suit) {
        this.value = value;
        this.suit = suit;
    }

    public int getValue() {
        return value;
    }
    public char getSuit() {
        return suit;
    }
    
    @Override
    public String toString() {
        String cardValue = switch (value) {
            case 1 -> "A";
            case 11 -> "J";
            case 12 -> "Q";
            case 13 -> "K";
            default -> String.valueOf(value);
        };

        return cardValue + suit;
    }
    
}

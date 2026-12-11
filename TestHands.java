import java.util.ArrayList;

/** Test helper: builds a hand from a string like "1H 10H 11H 12H 13H". */
final class TestHands {

    private TestHands() {}

    static ArrayList<Card> hand(String spec) {
        ArrayList<Card> hand = new ArrayList<>();
        for (String token : spec.trim().split("\\s+")) {
            int value = Integer.parseInt(token.substring(0, token.length() - 1));
            char suit = token.charAt(token.length() - 1);
            hand.add(new Card(value, suit));
        }
        return hand;
    }
}
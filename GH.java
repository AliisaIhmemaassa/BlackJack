import java.util.ArrayList;
import java.util.Comparator;

/* -- GameHadlers -- */
public class GH {
    private static final int cardWidth = 2;
    private static final int cardPadding = 2;
    private static final int cardsPerRow  = 6;
    private static final int edgePadding = 3;
    private static final int totalWidth = cardWidth * cardsPerRow + cardPadding * (cardsPerRow - 1) + edgePadding * 2;

    /* -- Helpers ------------------------------------------------------------------ */

    public static void sortHand (ArrayList<Card> hand) {
        hand.sort(Comparator.comparing(Card::getValue)
                        .thenComparing(Card::getSuit));
    }

    public static void swapCards (ArrayList<Card> hand, ArrayList<Card> swappedCards, Deck d) {
        int n = swappedCards.size();
        ArrayList<Card> newCards = d.deal(n);
        hand.removeAll(swappedCards);
        hand.addAll(newCards);
        sortHand(hand);
    }

    public static int countValue(ArrayList<Card> hand) {
        int score = 0;    
        for (Card c : hand) {
            int val = c.getValue();
            if (val == 1 && score + 11 <= 21) {
                score += 11;
            }
            else if (val > 10) {
                score += 10;
            }
            else {score += val;}
        }
        return score;
    }

    private static String center(String text, int width) {
        int padding = width - text.length();

        if (padding <= 0) { return text; }
        int left = padding / 2;
        int right = padding - left;

        return " ".repeat(left) + text + " ".repeat(right);
    }

    private static String appendToEnd(StringBuilder sb, String s) {
        sb.append(" ".repeat(totalWidth - edgePadding - sb.length() - s.length()));
        sb.append(s);
        sb.append(" ".repeat(edgePadding));
        return sb.toString();
    }

    /* -- Print Board ---------------------------------------------------------------- */

    public static void printBoard(String D1, String D2, String P1, String P2, String Dt, String Pt) {
        StringBuilder sb = new StringBuilder();

        String border = "+" + "-".repeat(totalWidth) + "+";

        // Top border
        sb.append(border).append("\n");

        // Dealer
        sb.append("|");
        sb.append(Dt).append(" ".repeat(totalWidth - Dt.length()));
        sb.append("|\n");

        sb.append(border).append("\n");

        // Dealer row 1
        sb.append("|");
        sb.append(D1).append(" ".repeat(totalWidth - D1.length()));
        sb.append("|\n");

        // Dealer row 2
        sb.append("|");
        sb.append(D2).append(" ".repeat(totalWidth - D2.length()));
        sb.append("|\n");


        // Spacing
        sb.append("|");
        sb.append(" ".repeat(totalWidth));
        sb.append("|\n");


        // Player row 2
        sb.append("|");
        sb.append(P2).append(" ".repeat(totalWidth - P2.length()));
        sb.append("|\n");

        // Player row 1
        sb.append("|");
        sb.append(P1).append(" ".repeat(totalWidth - P1.length()));
        sb.append("|\n");

        sb.append(border).append("\n");

        // Player
        sb.append("|");
        sb.append(Pt).append(" ".repeat(totalWidth - Pt.length()));
        sb.append("|\n");

        // Bottom border
        sb.append(border).append("\n");

        System.out.println(sb);
    }

    /* -- Print Menu ---------------------------------------------------------------- */

    public static void printMenu(int balance, int gCount, int bet, int startMoney) {
        String Dt = center("BLACKJACK", totalWidth);
        String Pt = " ".repeat(edgePadding) + "BET: " + bet + "   MOONEY: " + balance;
        String D1 = ""; String D2 = "";
        String P1 = ""; String P2 = center("PLAY      QUIT", totalWidth);
        printBoard(D1, D2, P1, P2, Dt, Pt);
    }

    /* -- Print Table ---------------------------------------------------------------- */

    public static void printTable(ArrayList<Card> playerHand, ArrayList<Card> dealerHand) {
        int Dscore = countValue(dealerHand);
        int Pscore = countValue(playerHand);


        StringBuilder Dsb = new StringBuilder();
        Dsb.append(" ".repeat(edgePadding) + "Dealer");
        String Dt = appendToEnd(Dsb, String.valueOf(Dscore));

        StringBuilder Psb = new StringBuilder();
        Psb.append(" ".repeat(edgePadding) + "Player");
        String Pt = appendToEnd(Psb, String.valueOf(Pscore));

        String D1 = ""; String D2 = "";
        String P1 = ""; String P2 = "";

        StringBuilder tsb = new StringBuilder();

        int Du = dealerHand.size();
        if (Du > 6) {
            tsb.append(" ".repeat(edgePadding));
            for (int i = 6; i < Du; i++) {
            tsb.append(dealerHand.get(i).toString());
            tsb.append("  ");
            }
            D2 = tsb.toString();
            tsb.delete(0, tsb.length());
            Du = 6;
        }
        tsb.append(" ".repeat(edgePadding));
        for (int i = 0; i < Du; i++) {
        tsb.append(dealerHand.get(i).toString());
        tsb.append("  ");
        }
        D1 = tsb.toString();
        tsb.delete(0, tsb.length());

        int Pu = playerHand.size();
        if (Pu > 6) {
            tsb.append(" ".repeat(edgePadding));
            for (int i = 6; i < Pu; i++) {
            tsb.append(playerHand.get(i).toString());
            tsb.append("  ");
            }
            P2 = tsb.toString();
            tsb.delete(0, tsb.length());
            Pu = 6;
        }
        tsb.append(" ".repeat(edgePadding));
        for (int i = 0; i < Pu; i++) {
        tsb.append(playerHand.get(i).toString());
        tsb.append("  ");
        }
        P1 = tsb.toString();
        tsb.delete(0, tsb.length());

        printBoard(D1, D2, P1, P2, Dt, Pt);
    }
}

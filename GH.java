import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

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
        boolean ace = false;
        score = hand.stream()
            .mapToInt(c -> c.getValue() > 10 ? 10 : c.getValue())
            .sum();
        if (hand.stream().anyMatch(c -> c.getValue() == 1)) { ace = true; }
        if (score <= 11 && ace) {
            score += 10;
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

    public static void printBoard(String D1, String D2, String P1, String P2, String Dt, String Pt, String S) {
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
        sb.append(center(S, totalWidth));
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
        String Pt = " ".repeat(edgePadding) + "BET: " + bet + "   MONEY: " + balance;
        String D1 = ""; String D2 = "";
        String P1 = ""; String P2 = center("PLAY      QUIT", totalWidth);
        printBoard(D1, D2, P1, P2, Dt, Pt, "");
    }

    /* -- Print Table ---------------------------------------------------------------- */

    public static String[] generateHand(ArrayList<Card> Hand) {
        String D1 = ""; String D2 = "";
        int Du = Hand.size();

        StringBuilder sb = new StringBuilder();
        if (Du > 6) {
            sb.append(" ".repeat(edgePadding));
            for (int i = 6; i < Du; i++) {
            sb.append(Hand.get(i).toString());
            sb.append("  ");
            }
            D2 = sb.toString();
            sb.delete(0, sb.length());
            Du = 6;
        }

        sb.append(" ".repeat(edgePadding));
        for (int i = 0; i < Du; i++) {
        sb.append(Hand.get(i).toString());
        sb.append(" ".repeat(cardPadding));
        }
        D1 = sb.toString();
        sb.delete(0, sb.length());

        return new String[] {D1,D2};
    }

    public static void printTable(ArrayList<Card> playerHand, ArrayList<Card> dealerHand, int phase) {
        int Dscore = countValue(dealerHand);
        int Pscore = countValue(playerHand);
        String Dt = ""; String Pt = "";

        StringBuilder Dsb = new StringBuilder();
        if (phase != 1) {
            Dsb.append(" ".repeat(edgePadding) + "Dealer");
            Dt = appendToEnd(Dsb, String.valueOf(Dscore));
        } else {
            Dsb.append(" ".repeat(edgePadding) + "Dealer");
            Dt = appendToEnd(Dsb, String.valueOf(countValue(new ArrayList<Card> (List.of(dealerHand.getLast())))));
        }

        StringBuilder Psb = new StringBuilder();
        Psb.append(" ".repeat(edgePadding) + "Player");
        Pt = appendToEnd(Psb, String.valueOf(Pscore));

        String D1 = ""; String D2 = "";
        String P1 = ""; String P2 = "";
        String S = "";

        String[] D;
        switch (phase) {
            case 1:
                D1 = " ".repeat(edgePadding) + "XX" + " ".repeat(cardPadding) + dealerHand.getLast().toString();
                break;
            case 2:
                D = generateHand(dealerHand);
                D1 = D[0]; D2 = D[1];
                break;
            case 3, 4, 5, 6:
                D = generateHand(dealerHand);
                D1 = D[0]; D2 = D[1];
                switch (phase) {
                    case 3 -> S = "TIE";
                    case 4 -> S = "LOSS";
                    case 5 -> S = "WIN";
                    case 6 -> S = "BLACKJACK";
                }
                break;

            default:
                break;
        }
        

        String[] P = generateHand(playerHand);
        P1 = P[0]; P2 = P[1];

        printBoard(D1, D2, P1, P2, Dt, Pt, S);
    }

    public static int determineWin(ArrayList<Card> playerHand, ArrayList<Card> dealerHand) {
        int Dscore = countValue(dealerHand);
        int Pscore = countValue(playerHand);
        int S = 0;
        if (playerHand.size() == 2 && Pscore == 21) {S = 6;}
        else if (Dscore == Pscore && Dscore <= 21) {S = 3;}
        else if (Dscore - Pscore > 0 && Dscore <= 21 && Pscore <= 21 || Pscore > 21) {S = 4;}
        else {S = 5;}
        return S;
    }
}

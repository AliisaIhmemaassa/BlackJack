import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for GH. Assumes TestHands.hand("13H 5D 1S") builds an ArrayList<Card>
 * (value + suit letter), as used in GameHandlersTest, and that value 1 = Ace.
 */
class GHTest {

    // Board geometry, derived from GH's constants: 2*6 + 2*5 + 3*2 = 28 inner chars
    private static final int INNER_WIDTH = 28;
    private static final int LINE_WIDTH = INNER_WIDTH + 2; // plus the two '|' / '+' edges

    // Row indexes in the 11-line board printed by printBoard
    private static final int ROW_DEALER_TITLE = 1;
    private static final int ROW_DEALER_1 = 3;
    private static final int ROW_DEALER_2 = 4;
    private static final int ROW_STATUS = 5;
    private static final int ROW_PLAYER_TITLE = 9;

    // ---- helpers ----

    private static String capture(Runnable action) {
        PrintStream original = System.out;
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        System.setOut(new PrintStream(buffer, true));
        try {
            action.run();
        } finally {
            System.setOut(original);
        }
        return buffer.toString();
    }

    private static String[] lines(String output) {
        return output.stripTrailing().split("\\R");
    }

    private static String[] table(String player, String dealer, int phase) {
        ArrayList<Card> p = TestHands.hand(player);
        ArrayList<Card> d = TestHands.hand(dealer);
        return lines(capture(() -> GH.printTable(p, d, phase)));
    }

    /** Text between the outer '|' characters of a board row. */
    private static String inner(String line) {
        return line.substring(1, line.length() - 1);
    }

    // ---- countValue ----

    @Test
    void countValueEmptyHandIsZero() {
        assertEquals(0, GH.countValue(new ArrayList<>()));
    }

    @ParameterizedTest(name = "[{0}] = {1}")
    @CsvSource(delimiter = '|', value = {
            "5H 3D       | 8",
            "10H 7S      | 17",
            "13H         | 10",   // King
            "11H 12D     | 20",   // Jack + Queen
            "13H 12D 5C  | 25",   // bust
            "1S          | 11",   // lone Ace counts as 11
            "1S 5H       | 16",   // soft hand
            "1S 13H      | 21",   // Ace + face = 21
            "1S 10H      | 21",
            "1S 9H 5C    | 15",   // Ace forced down to 1
            "1S 1H       | 12",   // two Aces: only one is upgraded
            "1S 1H 9D    | 21",
            "1S 1H 1D 1C | 14",
            "1S 5H 5D    | 21",
    })
    void countValueScoresHands(String hand, int expected) {
        assertEquals(expected, GH.countValue(TestHands.hand(hand)));
    }

    @Test
    void countValueAceUpgradesOnlyWhenScoreIsTenOrLess() {
        // 1 + 9 = 10 -> upgraded to 20
        assertEquals(20, GH.countValue(TestHands.hand("1S 9H")));
        // 1 + 10 + 1 = 12 -> not upgraded
        assertEquals(12, GH.countValue(TestHands.hand("1S 10H 1D")));
    }

    @Test
    void countValueDoesNotModifyHand() {
        ArrayList<Card> hand = TestHands.hand("13H 5D 1S");
        GH.countValue(hand);
        assertEquals(3, hand.size());
        assertEquals(13, hand.get(0).getValue());
    }

    // ---- sortHand ----

    @Test
    void sortHandOrdersByValueThenSuit() {
        ArrayList<Card> hand = TestHands.hand("13H 5D 1S 5C 9H");
        GH.sortHand(hand);

        int[] expected = {1, 5, 5, 9, 13};
        for (int i = 0; i < expected.length; i++) {
            assertEquals(expected[i], hand.get(i).getValue());
        }
        assertEquals('C', hand.get(1).getSuit());
        assertEquals('D', hand.get(2).getSuit());
    }

    @Test
    void sortHandLeavesSortedHandUnchanged() {
        ArrayList<Card> hand = TestHands.hand("1S 5C 9H");
        GH.sortHand(hand);
        assertEquals(1, hand.get(0).getValue());
        assertEquals(5, hand.get(1).getValue());
        assertEquals(9, hand.get(2).getValue());
    }

    @Test
    void sortHandHandlesEmptyAndSingleCardHands() {
        ArrayList<Card> empty = new ArrayList<>();
        GH.sortHand(empty);
        assertTrue(empty.isEmpty());

        ArrayList<Card> single = TestHands.hand("7D");
        GH.sortHand(single);
        assertEquals(1, single.size());
        assertEquals(7, single.get(0).getValue());
    }

    // ---- swapCards ----

    @Test
    void swapCardsReplacesSwappedCardsAndKeepsHandSize() {
        Deck deck = new Deck();
        ArrayList<Card> hand = deck.deal(5);
        ArrayList<Card> swapped = new ArrayList<>(hand.subList(0, 2));

        GH.swapCards(hand, swapped, deck);

        assertEquals(5, hand.size());
        for (Card c : swapped) {
            assertFalse(hand.contains(c), "swapped card should have been removed");
        }
    }

    @Test
    void swapCardsLeavesHandSortedByValue() {
        Deck deck = new Deck();
        deck.shuffle();
        ArrayList<Card> hand = deck.deal(5);
        ArrayList<Card> swapped = new ArrayList<>(hand.subList(1, 4));

        GH.swapCards(hand, swapped, deck);

        for (int i = 1; i < hand.size(); i++) {
            assertTrue(hand.get(i - 1).getValue() <= hand.get(i).getValue());
        }
    }

    @Test
    void swapCardsWithNothingToSwapKeepsHandSize() {
        Deck deck = new Deck();
        ArrayList<Card> hand = deck.deal(5);

        GH.swapCards(hand, new ArrayList<>(), deck);

        assertEquals(5, hand.size());
    }

    // ---- generateHand ----

    @Test
    void generateHandSmallHandUsesOnlyFirstRow() {
        ArrayList<Card> hand = TestHands.hand("5H 9D 13C");
        String[] rows = GH.generateHand(hand);

        assertEquals(2, rows.length);
        assertFalse(rows[0].isBlank());
        assertEquals("", rows[1]);
        assertTrue(rows[0].startsWith("   "), "row should start with the edge padding");
        for (Card c : hand) {
            assertTrue(rows[0].contains(c.toString()));
        }
    }

    @Test
    void generateHandSixCardsStillFitsOnOneRow() {
        String[] rows = GH.generateHand(TestHands.hand("1S 2H 3D 4C 5H 6D"));
        assertFalse(rows[0].isBlank());
        assertEquals("", rows[1]);
    }

    @Test
    void generateHandMoreThanSixCardsOverflowsToSecondRow() {
        ArrayList<Card> hand = TestHands.hand("1S 2H 3D 4C 5H 6D 7S 8H");
        String[] rows = GH.generateHand(hand);

        assertFalse(rows[1].isBlank());
        assertTrue(rows[1].contains(hand.get(6).toString()));
        assertTrue(rows[1].contains(hand.get(7).toString()));
        assertFalse(rows[0].contains(hand.get(7).toString()));
    }

    @Test
    void generateHandEmptyHandGivesBlankRows() {
        String[] rows = GH.generateHand(new ArrayList<>());
        assertTrue(rows[0].isBlank());
        assertEquals("", rows[1]);
    }

    // ---- printMenu ----

    @Test
    void printMenuShowsTitleBetBalanceAndOptions() {
        String out = capture(() -> GH.printMenu(150, 0, 50, 150));

        assertTrue(out.contains("BLACKJACK"));
        assertTrue(out.contains("BET: 50"));
        assertTrue(out.contains("MOONEY: 150"));
        assertTrue(out.contains("PLAY      QUIT"));
    }

    @Test
    void printMenuBoardIsRectangular() {
        String[] rows = lines(capture(() -> GH.printMenu(150, 0, 50, 150)));

        assertEquals(11, rows.length);
        for (String row : rows) {
            assertEquals(LINE_WIDTH, row.length(), "misaligned row: [" + row + "]");
        }
    }

    // ---- printBoard ----

    @Test
    void printBoardHasBordersAtExpectedRows() {
        String[] rows = lines(capture(() -> GH.printBoard("a", "b", "c", "d", "Dt", "Pt", "S")));
        String border = "+" + "-".repeat(INNER_WIDTH) + "+";

        assertEquals(11, rows.length);
        for (int i : new int[]{0, 2, 8, 10}) {
            assertEquals(border, rows[i]);
        }
    }

    @Test
    void printBoardPlacesTextInCorrectRows() {
        String[] rows = lines(capture(() -> GH.printBoard("D1x", "D2x", "P1x", "P2x", "DTx", "PTx", "SSS")));

        assertTrue(rows[ROW_DEALER_TITLE].contains("DTx"));
        assertTrue(rows[ROW_DEALER_1].contains("D1x"));
        assertTrue(rows[ROW_DEALER_2].contains("D2x"));
        assertTrue(rows[ROW_STATUS].contains("SSS"));
        assertTrue(rows[6].contains("P2x"));   // player row 2 is printed above row 1
        assertTrue(rows[7].contains("P1x"));
        assertTrue(rows[ROW_PLAYER_TITLE].contains("PTx"));
    }

    @Test
    void printBoardCentersStatusText() {
        String[] rows = lines(capture(() -> GH.printBoard("", "", "", "", "", "", "WIN")));
        String status = inner(rows[ROW_STATUS]);
        int left = status.indexOf("WIN");
        int right = status.length() - (left + 3);

        assertTrue(Math.abs(left - right) <= 1, "status should be centered");
    }

    // ---- printTable: layout ----

    @ParameterizedTest(name = "phase {0}")
    @CsvSource({"1", "2", "3"})
    void printTableBoardIsRectangularInEveryPhase(int phase) {
        String[] rows = table("10H 7D", "9S 8C", phase);

        assertEquals(11, rows.length);
        for (String row : rows) {
            assertEquals(LINE_WIDTH, row.length(), "misaligned row: [" + row + "]");
        }
    }

    @Test
    void printTableLabelsDealerAndPlayer() {
        String[] rows = table("10H 7D", "9S 8C", 2);

        assertTrue(rows[ROW_DEALER_TITLE].contains("Dealer"));
        assertTrue(rows[ROW_PLAYER_TITLE].contains("Player"));
    }

    @Test
    void printTableShowsPlayerScore() {
        String[] rows = table("10H 7D", "9S 8C", 2);
        assertTrue(rows[ROW_PLAYER_TITLE].matches("\\|   Player\\s+17   \\|"));
    }

    // ---- printTable: phase 1 (dealer's first card hidden) ----

    @Test
    void printTablePhase1HidesDealerCard() {
        String[] rows = table("10H 7D", "9S 8C", 1);
        assertTrue(rows[ROW_DEALER_1].contains("XX"));
    }

    @Test
    void printTablePhase1ShowsOnlyLastDealerCard() {
        ArrayList<Card> dealer = TestHands.hand("9S 8C");
        ArrayList<Card> player = TestHands.hand("10H 7D");
        String[] rows = lines(capture(() -> GH.printTable(player, dealer, 1)));

        assertTrue(rows[ROW_DEALER_1].contains(dealer.getLast().toString()));
    }

    @Test
    void printTablePhase1DealerScoreCountsOnlyVisibleCard() {
        // Visible card is the 8 -> shows 8, not 17
        String[] rows = table("10H 7D", "9S 8C", 1);
        assertTrue(rows[ROW_DEALER_TITLE].matches("\\|   Dealer\\s+8   \\|"));
    }

    @Test
    void printTablePhase1VisibleAceCountsAsEleven() {
        String[] rows = table("10H 7D", "9S 1C", 1);
        assertTrue(rows[ROW_DEALER_TITLE].matches("\\|   Dealer\\s+11   \\|"));
    }

    @Test
    void printTablePhase1ShowsNoResult() {
        String[] rows = table("10H 7D", "9S 8C", 1);
        assertTrue(inner(rows[ROW_STATUS]).isBlank());
    }

    // ---- printTable: phase 2 (dealer revealed) ----

    @Test
    void printTablePhase2RevealsFullDealerHandAndScore() {
        ArrayList<Card> dealer = TestHands.hand("9S 8C");
        ArrayList<Card> player = TestHands.hand("10H 7D");
        String[] rows = lines(capture(() -> GH.printTable(player, dealer, 2)));

        assertFalse(rows[ROW_DEALER_1].contains("XX"));
        for (Card c : dealer) {
            assertTrue(rows[ROW_DEALER_1].contains(c.toString()));
        }
        assertTrue(rows[ROW_DEALER_TITLE].matches("\\|   Dealer\\s+17   \\|"));
    }

    @Test
    void printTablePhase2ShowsNoResult() {
        String[] rows = table("10H 7D", "9S 8C", 2);
        assertTrue(inner(rows[ROW_STATUS]).isBlank());
    }

    @Test
    void printTableWrapsLongDealerHandOntoSecondRow() {
        String[] rows = table("10H 7D", "1S 2H 3D 4C 5H 6D 7S", 2);
        assertFalse(inner(rows[ROW_DEALER_2]).isBlank());
    }

    @Test
    void printTableWrapsLongPlayerHandOntoSecondRow() {
        String[] rows = table("1S 2H 3D 4C 5H 6D 7S", "10H 7D", 2);
        // player row 2 is printed above player row 1
        assertFalse(inner(rows[6]).isBlank());
    }

    // ---- printTable: phase 3 results ----

    @ParameterizedTest(name = "player [{0}] vs dealer [{1}] -> {2}")
    @CsvSource(delimiter = '|', value = {
            // ties
            "10H 8D      | 13S 8C      | TIE",
            "13H 1D      | 10S 1C      | TIE",   // 21 vs 21
            // player wins
            "10H 10D     | 10S 8C      | WIN",
            "13H 1D      | 10S 9C      | WIN",
            "10H 5D      | 13S 12C 5H  | WIN",   // dealer busts
            // player loses
            "10H 7D      | 10S 9C      | LOSS",
            "10H 8D      | 13H 1S      | LOSS",   // dealer 21
            "13H 12D 5C  | 10S 8C      | LOSS",   // player busts
            "13H 12D 5C  | 13S 12C 5H  | LOSS",   // both bust: player still loses
            "13H 12D 5C  | 10S 1C      | LOSS",
    })
    void printTablePhase3ShowsCorrectResult(String player, String dealer, String expected) {
        String[] rows = table(player, dealer, 3);
        assertEquals(expected, inner(rows[ROW_STATUS]).trim());
    }

    @Test
    void printTablePhase3RevealsDealerHand() {
        String[] rows = table("10H 8D", "13S 8C", 3);
        assertFalse(rows[ROW_DEALER_1].contains("XX"));
        assertTrue(rows[ROW_DEALER_TITLE].matches("\\|   Dealer\\s+18   \\|"));
    }

    @Test
    void printTableDoesNotModifyHands() {
        ArrayList<Card> player = TestHands.hand("10H 8D");
        ArrayList<Card> dealer = TestHands.hand("13S 8C");
        capture(() -> GH.printTable(player, dealer, 1));
        capture(() -> GH.printTable(player, dealer, 3));

        assertEquals(2, player.size());
        assertEquals(2, dealer.size());
    }
}
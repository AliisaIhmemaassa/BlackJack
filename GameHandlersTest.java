import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.ArrayList;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.assertEquals;

class GameHandlersTest {

    /* -- printTable ----------------------------------- */
    @ParameterizedTest(name = "{0} pays {1}x")
    @CsvSource(delimiter = '|', value = {
            "Stright Flush  | 30",
            "Four of a Kind | 15",
            "Full House     | 10",
            "Flush          | 5",
            "Stright        | 4",
            "Three of a Kind| 3",
            "Two Pairs      | 3",
            "false          | 0",
    })
    void printResultPaysCorrectMultiplier(String match, int multiplier) {
    ArrayList<Card> playerHand = TestHands.hand("13H 5D 1S 5C 9H");
    ArrayList<Card> dealerHand = TestHands.hand("13H 5D 1S 5C 9H");
    assertEquals(bet * multiplier, GH.printTable(playerHand, dealerHand));
    }


    // ---- printResult: payout multipliers ----

    @ParameterizedTest(name = "{0} pays {1}x")
    @CsvSource(delimiter = '|', value = {
            "Stright Flush  | 30",
            "Four of a Kind | 15",
            "Full House     | 10",
            "Flush          | 5",
            "Stright        | 4",
            "Three of a Kind| 3",
            "Two Pairs      | 3",
            "false          | 0",
    })
    void printResultPaysCorrectMultiplier(String match, int multiplier) {
        int bet = 2;
        ArrayList<Card> hand = TestHands.hand("13H 5D 1S 5C 9H");
        assertEquals(bet * multiplier, GH.printResult(match, bet, hand));
    }

    // ---- changeBet ----
    // changeBet loops until it gets a valid bet, "allin" or a cancel command, so every
    // invalid input below is followed by "e" or a valid number. Otherwise the Scanner
    // runs out of input and throws NoSuchElementException.

    private static int changeBet(String input, int currentBet, int balance) {
        return GH.changeBet(currentBet, balance, new Scanner(input));
    }

    @Test
    void changeBetAcceptsValidNumber() {
        assertEquals(10, changeBet("10\n", 1, 100));
    }

    @Test
    void changeBetAcceptsWholeBalance() {
        assertEquals(100, changeBet("100\n", 1, 100));
    }

    @Test
    void changeBetTrimsWhitespace() {
        assertEquals(12, changeBet("  12  \n", 1, 100));
    }

    @ParameterizedTest
    @ValueSource(strings = {"9", "1"})
    void changeBetRejectsBelowMinimumThenCancels(String bad) {
        assertEquals(20, changeBet(bad + "\ne\n", 20, 100));
    }

    @Test
    void changeBetAllowsBalanceBelowMinimumAsAllIn() {
        // Typing exactly your balance counts as all-in, even when it's under the minimum
        assertEquals(5, changeBet("5\n", 10, 5));
    }

    @Test
    void changeBetIgnoresSpacesInsideNumber() {
        // Spaces are stripped before parsing, so "1 5" means 15
        assertEquals(15, changeBet("1 5\n", 10, 100));
    }

    @ParameterizedTest
    @ValueSource(strings = {"e", "no", "cancel", "c", "E", "  Cancel  "})
    void changeBetCancelKeepsCurrentBet(String cancel) {
        assertEquals(5, changeBet(cancel + "\n", 5, 100));
    }

    @ParameterizedTest
    @ValueSource(strings = {"allin", "ALLIN", "  AllIn  ", "ALL IN"})
    void changeBetAllInUsesWholeBalance(String allIn) {
        assertEquals(100, changeBet(allIn + "\n", 5, 100));
    }

    @ParameterizedTest
    @ValueSource(strings = {"101", "0", "-3", "abc", ""})
    void changeBetRejectsInvalidInputThenCancels(String invalid) {
        assertEquals(5, changeBet(invalid + "\ne\n", 5, 100));
    }

    @Test
    void changeBetRetriesUntilValid() {
        assertEquals(20, changeBet("101\n0\n-3\nabc\n20\n", 5, 100));
    }

    @Test
    void changeBetConsumesExtraLineAfterSuccess() {
        // After a successful change, the method swallows one line (the "press Enter" pause)
        Scanner scanner = new Scanner("10\n\nnext\n");
        assertEquals(10, GH.changeBet(1, 100, scanner));
        assertEquals("next", scanner.nextLine());
    }

    // ---- sortHand ----

    @Test
    void sortHandOrdersByValueThenSuit() {
        ArrayList<Card> hand = TestHands.hand("13H 5D 1S 5C 9H");
        GH.sortHand(hand);

        int[] expectedValues = {1, 5, 5, 9, 13};
        for (int i = 0; i < expectedValues.length; i++) {
            assertEquals(expectedValues[i], hand.get(i).getValue());
        }
        // The two 5s are tie-broken by suit: Clubs before Diamonds
        assertEquals("Clubs", hand.get(1).getSuit());
        assertEquals("Diamonds", hand.get(2).getSuit());
    }
}
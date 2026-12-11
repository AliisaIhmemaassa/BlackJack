import java.util.ArrayList;
import java.util.Scanner;


public class Game {
    public static void main(String[] args) {
        int startMoney = 150;
        int balance = startMoney;
        int gCount = 0;
        int bet = 50;

        Deck deck = new Deck();
        deck.shuffle();

        GH.printMenu(balance, gCount, bet, startMoney);

        Scanner scanner = new Scanner(System.in);
        String play = scanner.nextLine().trim();
        if (play.isEmpty()) {play = "play";}

        if (play.equals("play")) {
            ArrayList<Card> playerHand = deck.deal(8);
            ArrayList<Card> dealerHand = deck.deal(2);
            GH.printTable(playerHand, dealerHand);
        }



    }
}

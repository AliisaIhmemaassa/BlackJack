import java.util.ArrayList;
import java.util.Scanner;


public class Game {
    public static void main(String[] args) {
        int startMoney = 150;
        int balance = startMoney;
        int gCount = 0;
        int bet = 50;

        while (true) {
            GH.printMenu(balance, gCount, bet, startMoney);

            Scanner scanner = new Scanner(System.in);
            String play = scanner.nextLine().trim();
            if (play.isEmpty()) {play = "play";}

            if (play.equals("play")) {
                Deck deck = new Deck();
                deck.shuffle();

                ArrayList<Card> playerHand = deck.deal(2);
                ArrayList<Card> dealerHand = deck.deal(2);
                GH.printTable(playerHand, dealerHand, 1);

                while (GH.countValue(playerHand) < 21) {
                    System.out.println("HIT / STAND");
                    String choice = scanner.nextLine().trim().toLowerCase();
                    if (choice.isEmpty()) {choice = "hit";}

                    if (choice.equals("hit")) {
                        playerHand.add(deck.deal(1).get(0));
                        GH.printTable(playerHand, dealerHand, 1);
                    } else {break;}
                }
                GH.printTable(playerHand, dealerHand, 2);
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }

                int Dscore = GH.countValue(dealerHand); int Pscore = GH.countValue(playerHand);
                boolean cont = true;
                if (Dscore == Pscore && Dscore > 16) {cont = false;}
                while (Dscore < 18 && Pscore <= 21 && cont && !(Dscore > Pscore)) {
                    dealerHand.add(deck.deal(1).get(0));
                    GH.printTable(playerHand, dealerHand, 2);
                    Dscore = GH.countValue(dealerHand);
                    if (Dscore == Pscore && Dscore > 16) {cont = false;}
                    try {
                        Thread.sleep(1000);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                }
                GH.printTable(playerHand, dealerHand, 3);
                if (scanner.hasNextLine()) scanner.nextLine();
            }
            else {break;}
        }
    }
}

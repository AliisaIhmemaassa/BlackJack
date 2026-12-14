import java.util.ArrayList;
import java.util.Scanner;

public class Game {

    public static void pause(int timeMs) {
        try {
            Thread.sleep(timeMs);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public static void clearInput() {
        try {
            while (System.in.available() > 0) {
                System.in.read();
            }
        } catch (java.io.IOException e) {
            throw new java.io.UncheckedIOException(e);
        }
    }

    public static void dealerHits(ArrayList<Card> playerHand, ArrayList<Card> dealerHand, Deck deck) {
        int Dscore = GH.countValue(dealerHand); int Pscore = GH.countValue(playerHand);
        boolean cont = true;
        if (Dscore == Pscore && Dscore > 16) {cont = false;}
        while (Dscore < 18 && Pscore <= 21 && cont && !(Dscore > Pscore)) {
            pause(1500);
            dealerHand.add(deck.deal(1).get(0));
            GH.printTable(playerHand, dealerHand, 2);
            Dscore = GH.countValue(dealerHand);
            if (Dscore == Pscore && Dscore > 16) {cont = false;}
        }
        pause(1500);
    }
    public static void main(String[] args) {
        int startMoney = 120;
        int balance = startMoney;
        int gCount = 0;
        int bet = 10;

        while (true) {
            GH.printMenu(balance, gCount, bet, startMoney);

            Scanner scanner = new Scanner(System.in);
            String play = scanner.nextLine().trim();
            if (play.isEmpty()) {play = "play";}

            if (play.equals("play")) {
                if (balance - bet < 0) {System.out.println("Not enough money"); break;}
                balance -= bet;
                gCount += 1;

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
                pause(1000);
                GH.printTable(playerHand, dealerHand, 2);
                pause(1000);

                dealerHits(playerHand, dealerHand, deck);

                int W = GH.determineWin(playerHand, dealerHand);
                switch (W) {
                    case 3 -> balance += bet;
                    case 5 -> balance += (bet * 2);
                }

                GH.printTable(playerHand, dealerHand, W);

                pause(1500);
                clearInput();
            }
            else {break;}
        }
    }
}

import game.Game;

import java.util.Scanner;

/** Entry point: creates Game with stdin Scanner and runs game.run(). */
public class Main {

    public static void main(String[] args) {
        try (Scanner scanner = new Scanner(System.in)) {
            Game game = new Game(scanner);
            game.run();
        }
    }
}

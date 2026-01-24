package game;

import combat.CombatEngine;
import item.ItemService;
import item.ItemType;
import monster.Monster;
import player.Trainer;

import java.io.IOException;
import java.util.Scanner;

/** Main game loop: menu, start/load, shop, combat, explore, save. */
public class Game {

    private Trainer trainer;
    private final ItemService itemService;
    private final RandomEncounterGenerator encounterGenerator;
    private final Scanner scanner;
    private boolean running;

    public Game(Scanner scanner) {
        this.scanner = scanner;
        this.itemService = new ItemService();
        this.encounterGenerator = new RandomEncounterGenerator(0.35);
        this.running = true;
    }

    /** Main loop: shows menu, dispatches to start/load, team, shop, combat, explore, save, or exit. */
    public void run() {
        System.out.println("Welcome to Java Arena!");

        while (running) {
            if (trainer == null) {
                System.out.println("\n--- Main Menu ---");
                System.out.println("1. Start New Game or Load Game");
                System.out.println("2. Exit");
            } else {
                System.out.println("\n--- Main Menu ---");
                System.out.println("1. Start New Game or Load Game");
                System.out.println("2. See your team");
                System.out.println("3. See player character");
                System.out.println("4. Visit shop");
                System.out.println("5. Fight (combat)");
                System.out.println("6. Explore (random encounter)");
                System.out.println("7. Save game");
                System.out.println("8. Exit");
            }

            int choice = readInt("Choice: ");

            if (trainer == null) {
                switch (choice) {
                    case 1:
                        startOrLoadGame();
                        break;
                    case 2:
                        exit();
                        break;
                    default:
                        System.out.println("Invalid choice. Use 1 or 2.");
                }
            } else {
                switch (choice) {
                    case 1:
                        startOrLoadGame();
                        break;
                    case 2:
                        showTeam();
                        break;
                    case 3:
                        showPlayer();
                        break;
                    case 4:
                        visitShop();
                        break;
                    case 5:
                        startCombat();
                        break;
                    case 6:
                        explore();
                        break;
                    case 7:
                        saveGame();
                        break;
                    case 8:
                        exit();
                        break;
                    default:
                        System.out.println("Invalid choice. Please try again.");
                }
            }
        }
    }

    /** Creates new Trainer (name, 10k gold) or loads from SaveManager. */
    private void startOrLoadGame() {
        System.out.println("1. New Game");
        System.out.println("2. Load Game");
        int c = readInt("Choice: ");
        if (c == 1) {
            System.out.print("Enter your name: ");
            String name = scanner.nextLine().trim();
            if (name.isEmpty()) name = "Trainer";
            trainer = new Trainer(name, 10000);
            System.out.println("New game started. Welcome, " + trainer.getName() + "!");
        } else if (c == 2) {
            try {
                trainer = SaveManager.loadPlayer();
                if (trainer != null) {
                    System.out.println("Game loaded. Welcome back, " + trainer.getName() + "!");
                } else {
                    System.out.println("No save found or empty file.");
                }
            } catch (IOException e) {
                System.out.println("Load failed: " + e.getMessage());
            }
        } else {
            System.out.println("Invalid choice.");
        }
    }

    /** Prints team Minimons or "empty". */
    private void showTeam() {
        if (trainer.getTeam().isEmpty()) {
            System.out.println("Your team is empty.");
        } else {
            System.out.println("--- Your Team ---");
            for (int i = 0; i < trainer.getTeam().size(); i++) {
                System.out.println((i + 1) + ". " + trainer.getTeam().get(i));
            }
        }
    }

    private void showPlayer() {
        System.out.println("--- " + trainer.getName() + " ---");
        System.out.println("Money: " + trainer.getMoney() + " gold");
        System.out.println("Health: " + trainer.getHealth());
        System.out.println("Team size: " + trainer.getTeam().size());
        System.out.println("Inventory: " + trainer.getInventory().getCurrentItems() + " items");
    }

    /** Lists shop items; buys by name if enough gold, deducts money and adds to inventory. */
    private void visitShop() {
        itemService.displayItems();
        System.out.println("Enter item name to buy (or 0 to leave): ");
        String input = scanner.nextLine().trim();
        if ("0".equals(input)) return;

        ItemType item = itemService.getItemByName(input);
        if (item == null) {
            System.out.println("Item not found.");
            return;
        }
        if (trainer.getMoney() < item.getPrice()) {
            System.out.println("Not enough gold. You have " + trainer.getMoney() + ", need " + item.getPrice() + ".");
            return;
        }
        trainer.getInventory().addItem(item);
        trainer.setMoney(trainer.getMoney() - item.getPrice());
        System.out.println("Bought " + item.getName() + " for " + item.getPrice() + " gold.");
    }

    /** Starts combat with a random monster (from Fight menu). */
    private void startCombat() {
        new CombatEngine(scanner, trainer.getInventory());
    }

    /** Rolls random encounter; if one occurs, starts combat with that monster, else "no encounters". */
    private void explore() {
        System.out.println("You venture out into the wild...");
        Monster encountered = encounterGenerator.rollEncounter(true);
        if (encountered != null) {
            System.out.println("A wild " + encountered.getName() + " appeared!");
            new CombatEngine(scanner, trainer.getInventory(), encountered);
        } else {
            System.out.println("You explored safely. No encounters.");
        }
    }

    /** Writes trainer (name, money, health, team) to save file. */
    private void saveGame() {
        try {
            SaveManager.savePlayer(trainer);
        } catch (IOException e) {
            System.out.println("Save failed: " + e.getMessage());
        }
    }

    /** Asks to save if trainer exists, then sets running=false. */
    private void exit() {
        if (trainer != null) {
            System.out.print("Save before exiting? (y/n): ");
            String a = scanner.nextLine().trim();
            if (a.equalsIgnoreCase("y")) {
                try {
                    SaveManager.savePlayer(trainer);
                } catch (IOException e) {
                    System.out.println("Save failed: " + e.getMessage());
                }
            }
        }
        System.out.println("Goodbye!");
        running = false;
    }

    /** Prompts until user enters a valid integer. */
    private int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a number.");
            }
        }
    }
}

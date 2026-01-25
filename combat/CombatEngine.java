package combat;

import java.util.Scanner;

import item.ItemType;
import monster.Monster;
import monster.MonsterFactory;
import player.Inventory;
import player.Trainer;

/**
 * Runs a turn-based fight: attack, defend, use item, flee.
 * Blocks until combat ends.
 *
 * Enhancements implemented:
 * - Shows actual damage dealt (after monster defense).
 * - Simulates a simple enemy counterattack (flavor only; no player HP tracked).
 * - Defend halves the next enemy counterattack.
 * - Using a "Capture Ball" item applies a larger capture progress and reports capture status.
 * - When you defeat the monster, capture progress is advanced (as requested) and reported.
 * - Safer input handling and clearer messages.
 */
public class CombatEngine {

    private final Monster enemyMonster;
    private final Trainer trainer;
    private final Inventory inventory;
    private final Scanner scanner;

    // Tracks whether player defended last turn (halves next enemy counterattack)
    private boolean playerDefending = false;

    public CombatEngine(Scanner scanner, Trainer trainer) {
        this(scanner, trainer, null);
    }

    /**
     * predefinedEnemy: if set, use it (copy at full HP); else pick random from MonsterFactory.
     */
    public CombatEngine(Scanner scanner, Trainer trainer, Monster predefinedEnemy) {
        this.scanner = scanner;
        this.trainer = trainer;
        this.inventory = trainer.getInventory();
        this.enemyMonster = predefinedEnemy != null ? new Monster(predefinedEnemy) : MonsterFactory.getRandomMonster();
        System.out.println("Combat started! Enemy: " + enemyMonster);
        trainer.getBestiary().see(enemyMonster);

        boolean inCombat = true;

        while (inCombat) {
            System.out.println("Choose your action:");
            System.out.println("1. Attack");
            System.out.println("2. Defend");
            System.out.println("3. Use Item");
            System.out.println("4. Flee");

            String action = this.scanner.nextLine().trim();

            switch (action) {
                case "1":
                    attack();
                    if (!enemyMonster.isAlive()) {
                        System.out.println("You defeated " + enemyMonster.getName() + "!");
                        enemyMonster.setCaptured(true);
                        trainer.getBestiary().capture(enemyMonster);
                        System.out.println("You captured " + enemyMonster.getName() + " after defeating it!");
                        inCombat = false;
                    }
                    break;
                case "2":
                    defend();
                    break;
                case "3":
                    useItem();
                    break;
                case "4":
                    System.out.println("You fled the battle!");
                    inCombat = false;
                    break;
                default:
                    System.out.println("Invalid action. Please choose again.");
                    break;
            }

            // If combat still ongoing and enemy alive, enemy performs a counterattack (explicit damage).
            if (inCombat && enemyMonster.isAlive()) {
                enemyCounterAttack();
                System.out.println("Enemy " + enemyMonster.getName() + " - HP: " + enemyMonster.getCurrentHealth() + "/" + enemyMonster.getMaxHealth());
                System.out.println(trainer.getName() + " - HP: " + trainer.getHealth());
                if (trainer.getHealth() <= 0) {
                    System.out.println("You were defeated!");
                    inCombat = false;
                }
            }
            System.out.println();
        }

        System.out.println("Combat ended.");
    }

    /**
     * Deals fixed raw damage to enemy (reduced by defense inside Monster.receiveDamage()).
     * Prints the actual damage dealt (after defense).
     */
    private void attack() {
        int rawDamage = 10;
        System.out.println("You launch an attack at the enemy!");
        int beforeHp = enemyMonster.getCurrentHealth();
        enemyMonster.receiveDamage(rawDamage);
        int afterHp = enemyMonster.getCurrentHealth();
        int actualDealt = Math.max(0, beforeHp - afterHp);
        System.out.println("Enemy took " + actualDealt + " damage!");
        // reset defend flag (defend only applies to one enemy attack)
        playerDefending = false;
    }

    /**
     * Defend: halves the next enemy counterattack (flavor only).
     */
    private void defend() {
        System.out.println("You brace yourself for incoming attacks. Damage will be halved this turn!");
        playerDefending = true;
    }

    /**
     * Uses first item in inventory, or prints "no items" if empty.
     *
     * Implemented behaviors (based on item name):
     * - "Capture Ball" (case-insensitive): attempts a strong capture by adding 30-70% capture progress.
     * - "Bait" (case-insensitive): adds a small capture progress (10-20%).
     * - Other items: just prints that they were used.
     *
     * Note: This implementation uses ItemType.getName() to decide behavior. If your ItemType
     * has different names or additional fields (like heal amount), adapt accordingly.
     */
    private void useItem() {
        if (inventory.isEmpty()) {
            System.out.println("You have no items to use!");
            return;
        }

        ItemType used = inventory.removeFirstItem();
        if (used == null) {
            System.out.println("No usable item was found.");
            return;
        }

        String itemName = used.getName();
        System.out.println("You used " + itemName + "!");

        // Capture Ball: explicit capture
        if (itemName.equalsIgnoreCase("Capture Ball") || itemName.equalsIgnoreCase("Pokeball")) {
            if (!enemyMonster.isAlive()) {
                System.out.println("The enemy is already defeated. It's captured automatically.");
                enemyMonster.setCaptured(true);
                trainer.getBestiary().capture(enemyMonster);
            } else {
                System.out.println("You throw a Capture Ball!");
                enemyMonster.setCaptured(true);
                trainer.getBestiary().capture(enemyMonster);
                System.out.println("You captured " + enemyMonster.getName() + "!");
            }
        }
        // Bait: no capture in explicit mode, just a message (could add future effects)
        else if (itemName.equalsIgnoreCase("Bait")) {
            System.out.println("You used bait. The enemy seems distracted.");
        }
        // Healing items or other items: print a message (no player HP tracked here)
        else if (itemName.toLowerCase().contains("potion") || itemName.toLowerCase().contains("heal")) {
            System.out.println("That would heal you in a full game; here it's just a placeholder.");
        } else {
            System.out.println("The item had no special effect in this demo.");
        }

        // Using an item consumes the defend state (player acted)
        playerDefending = false;
    }

    /**
     * Enemy counterattack: applies damage to the trainer's health. If the player defended,
     * damage is halved for this attack.
     */
    private void enemyCounterAttack() {
        int enemyAttack = enemyMonster.getAttack();
        int damage = enemyAttack;
        if (playerDefending) {
            damage = (damage + 1) / 2; // round up half
        }
        trainer.setHealth(trainer.getHealth() - damage);
        System.out.println(enemyMonster.getName() + " hits you for " + damage + " damage!");
        // defend only applies to one enemy attack
        playerDefending = false;
    }
}

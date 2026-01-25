package combat;

import java.util.concurrent.ThreadLocalRandom;
import java.util.Scanner;

import item.ItemType;
import monster.Monster;
import monster.MonsterFactory;
import player.Inventory;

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
    private final Inventory inventory;
    private final Scanner scanner;

    // Tracks whether player defended last turn (halves next enemy counterattack)
    private boolean playerDefending = false;

    public CombatEngine(Scanner scanner, Inventory inventory) {
        this(scanner, inventory, null);
    }

    /**
     * predefinedEnemy: if set, use it (copy at full HP); else pick random from MonsterFactory.
     */
    public CombatEngine(Scanner scanner, Inventory inventory, Monster predefinedEnemy) {
        this.scanner = scanner;
        this.inventory = inventory;
        this.enemyMonster = predefinedEnemy != null ? new Monster(predefinedEnemy) : MonsterFactory.getRandomMonster();
        System.out.println("Combat started! Enemy: " + enemyMonster);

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
                        // When defeated, add capture progress (call the monster method that adds 5-15%)
                        int gained = enemyMonster.addCaptureProgressOnDefeat();
                        System.out.println("Defeat bonus: capture progress +" + gained + "% (now " + enemyMonster.getCapturePercent() + "%)");
                        if (enemyMonster.isCaptured()) {
                            System.out.println("The enemy has been captured!");
                        } else {
                            System.out.println("The enemy resisted capture for now.");
                        }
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

            // If combat still ongoing and enemy alive, enemy performs a counterattack (flavor).
            if (inCombat && enemyMonster.isAlive()) {
                enemyCounterAttack();
                System.out.println("Enemy " + enemyMonster.getName() + " - HP: " + enemyMonster.getCurrentHealth() + "/" + enemyMonster.getMaxHealth());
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

        // Capture Ball: big capture progress
        if (itemName.equalsIgnoreCase("Capture Ball") || itemName.equalsIgnoreCase("Pokeball")) {
            int gained = 30 + ThreadLocalRandom.current().nextInt(41); // 30..70
            // We don't have a direct method to add arbitrary capture percent, so call the defeat-bonus method multiple times
            // until we reach at least the desired gained amount. This is a pragmatic approach given the existing API.
            int applied = 0;
            while (applied < gained && !enemyMonster.isCaptured()) {
                applied += enemyMonster.addCaptureProgressOnDefeat();
            }
            System.out.println("Capture attempt: +" + applied + "% (now " + enemyMonster.getCapturePercent() + "%)");
            if (enemyMonster.isCaptured()) {
                System.out.println("You captured " + enemyMonster.getName() + "!");
            } else {
                System.out.println(enemyMonster.getName() + " resisted capture.");
            }
        }
        // Bait: small capture progress
        else if (itemName.equalsIgnoreCase("Bait")) {
            int gained = 10 + ThreadLocalRandom.current().nextInt(11); // 10..20
            int applied = 0;
            while (applied < gained && !enemyMonster.isCaptured()) {
                applied += enemyMonster.addCaptureProgressOnDefeat();
            }
            System.out.println("You used bait: +" + applied + "% (now " + enemyMonster.getCapturePercent() + "%)");
            if (enemyMonster.isCaptured()) {
                System.out.println("You captured " + enemyMonster.getName() + "!");
            }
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
     * Simulates an enemy counterattack. There is no player HP in this engine,
     * so this prints the damage the enemy would deal. If the player defended,
     * damage is halved for this attack.
     */
    private void enemyCounterAttack() {
        int enemyAttack = enemyMonster.getAttack();
        int damage = enemyAttack; // no player defense tracked here
        if (playerDefending) {
            damage = (damage + 1) / 2; // round up half
        }
        System.out.println(enemyMonster.getName() + " counterattacks and would deal " + damage + " damage!");
        // defend only applies to one enemy attack
        playerDefending = false;
    }
}

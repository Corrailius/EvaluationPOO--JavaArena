package combat;

import java.util.Scanner;
import item.ItemType;
import monster.Monster;
import monster.MonsterFactory;
import player.Inventory;

/** Runs a turn-based fight: attack, defend, use item, flee. Blocks until combat ends. */
public class CombatEngine {

    private final Monster enemyMonster;
    private final Inventory inventory;
    private final Scanner scanner;

    /** Starts combat with a random monster. */
    public CombatEngine(Scanner scanner, Inventory inventory) {
        this(scanner, inventory, null);
    }

    /** predefinedEnemy: if set, use it (copy at full HP); else pick random from MonsterFactory. */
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

            if (inCombat && enemyMonster.isAlive()) {
                System.out.println("Enemy " + enemyMonster.getName() + " - HP: " + enemyMonster.getCurrentHealth() + "/" + enemyMonster.getMaxHealth());
            }
            System.out.println();
        }

        System.out.println("Combat ended.");
    }

    /** Deals fixed damage to enemy (reduced by defense). */
    private void attack() {
        int damage = 10;
        System.out.println("You launch an attack at the enemy!");
        enemyMonster.receiveDamage(damage);
        System.out.println("Enemy took " + damage + " damage!");
    }

    /** Defend: placeholder (no damage halving implemented). */
    private void defend() {
        System.out.println("You brace yourself for incoming attacks. Damage will be halved this turn!");
    }

    /** Uses first item in inventory, or prints "no items" if empty. */
    private void useItem() {
        if (inventory.isEmpty()) {
            System.out.println("You have no items to use!");
        } else {
            ItemType used = inventory.removeFirstItem();
            if (used != null) {
                System.out.println("You used " + used.getName() + "!");
            }
        }
    }
}

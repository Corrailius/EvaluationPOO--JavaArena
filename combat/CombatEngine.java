package combat;

import java.util.Scanner;

import item.ItemType;
import monster.Monster;
import monster.MonsterFactory;
import player.Inventory;
import player.Trainer;
import monster.Element;

public class CombatEngine {

    private static final int PLAYER_MAX_HEALTH = 100;

    private final Monster enemyMonster;
    private final Trainer trainer;
    private final Inventory inventory;
    private final Scanner scanner;

    // Tracks whether player defended last turn (halves next enemy counterattack)
    private boolean playerDefending = false;

    // Player temporary modifiers for this combat
    private int playerAttackBonus = 0;
    // Player defense is percentage 0..50 applied before defend-halving
    private int playerDefensePercent = 0;

    // Combat loop flag
    private boolean inCombat = false;

    public CombatEngine(Scanner scanner, Trainer trainer) {
        this(scanner, trainer, null);
    }

    /**
     * predefinedEnemy: if set, use it (copy with same stats); else pick random from MonsterFactory.
     */
    public CombatEngine(Scanner scanner, Trainer trainer, Monster predefinedEnemy) {
        this.scanner = scanner;
        this.trainer = trainer;
        this.inventory = trainer.getInventory();
        this.enemyMonster = predefinedEnemy != null ? new Monster(predefinedEnemy) : MonsterFactory.getRandomMonster();
        System.out.println("Combat started! Enemy: " + enemyMonster);
        // Bestiary: mark seen
        trainer.getBestiary().see(enemyMonster);

        inCombat = true;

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
                        // Explicit capture on defeat (no percentages)
                        enemyMonster.setCaptured(true);
                        trainer.addMoney(enemyMonster.getBountyMoney());
                        System.out.println("You earned " + enemyMonster.getBountyMoney() + " money");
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
     * Prints the actual damage dealt (after defense). Attack bonuses are applied.
     */
    private void attack() {
        int rawDamage = 10 + playerAttackBonus;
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
     * Defend: halves the next enemy counterattack.
     */
    private void defend() {
        System.out.println("You brace yourself for incoming attacks. Damage will be halved this turn!");
        playerDefending = true;
    }

    /**
     * Uses first item in inventory, or prints "no items" if empty. Integrates shop item effects.
     *
     * Known items from ItemFactory:
     * - Health Potion: +50 HP (clamped to max)
     * - Mana Potion: no effect (no mana system)
     * - Iron Sword: +5 attack bonus (persists for this combat)
     * - Steel Shield: +7 defense percent (capped at 50) for this combat
     * - Fire/Water/Grass Scroll: Deals 40 base damage with elemental modifier; reduced by enemy defense percent; can defeat-and-capture
     * - Leather Armor: +5 defense percent (capped at 50) for this combat
     * - Elixir: Fully restores HP to max
     * - Bow: +6 attack bonus (persists for this combat)
     * Additionally supported if present: "Capture Ball" to capture instantly.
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

        if (itemName.equalsIgnoreCase("Health Potion")) {
            int before = trainer.getHealth();
            int after = Math.min(PLAYER_MAX_HEALTH, before + 50);
            trainer.setHealth(after);
            System.out.println("Healed for " + (after - before) + " HP (now " + after + "/" + PLAYER_MAX_HEALTH + ")");
        }
        else if (itemName.equalsIgnoreCase("Elixir")) {
            int before = trainer.getHealth();
            trainer.setHealth(PLAYER_MAX_HEALTH);
            System.out.println("Elixir restores you to full HP (" + PLAYER_MAX_HEALTH + ") from " + before + ".");
        }
        else if (itemName.equalsIgnoreCase("Fire Scroll") || itemName.equalsIgnoreCase("Water Scroll") || itemName.equalsIgnoreCase("Grass Scroll")) {
            Element scrollElem = itemName.toLowerCase().contains("fire") ? Element.FIRE
                                  : itemName.toLowerCase().contains("water") ? Element.WATER
                                  : Element.GRASS;
            int base = 40;
            int modified = applyElementalModifier(base, scrollElem, enemyMonster.getElement());
            int beforeHp = enemyMonster.getCurrentHealth();
            enemyMonster.receiveDamage(modified);
            int dealt = Math.max(0, beforeHp - enemyMonster.getCurrentHealth());
            System.out.println("Your " + scrollElem + " Scroll hits the enemy for " + dealt + " damage!");
            if (!enemyMonster.isAlive()) {
                System.out.println("You defeated " + enemyMonster.getName() + "!");
                enemyMonster.setCaptured(true);
                trainer.getBestiary().capture(enemyMonster);
                System.out.println("You captured " + enemyMonster.getName() + " after defeating it!");
                inCombat = false;
            }
        }
        else if (itemName.equalsIgnoreCase("Iron Sword")) {
            playerAttackBonus += 5;
            System.out.println("Your attacks are empowered (+5). Total attack bonus: +" + playerAttackBonus);
        }
        else if (itemName.equalsIgnoreCase("Bow")) {
            playerAttackBonus += 6;
            System.out.println("You ready your bow (+6 attack). Total attack bonus: +" + playerAttackBonus);
        }
        else if (itemName.equalsIgnoreCase("Steel Shield")) {
            playerDefensePercent = Math.min(50, playerDefensePercent + 7);
            System.out.println("Your defenses harden (+7%%). Total defense: " + playerDefensePercent + "%%");
        }
        else if (itemName.equalsIgnoreCase("Leather Armor")) {
            playerDefensePercent = Math.min(50, playerDefensePercent + 5);
            System.out.println("You don leather armor (+5%%). Total defense: " + playerDefensePercent + "%%");
        }
        // Optional capture items support if ever added to the shop
        else if (itemName.equalsIgnoreCase("Capture Ball") || itemName.equalsIgnoreCase("Pokeball")) {
            if (!enemyMonster.isAlive()) {
                System.out.println("The enemy is already defeated. It's captured automatically.");
                enemyMonster.setCaptured(true);
                trainer.getBestiary().capture(enemyMonster);
                inCombat = false;
            } else {
                System.out.println("You throw a Capture Ball!");
                enemyMonster.setCaptured(true);
                trainer.getBestiary().capture(enemyMonster);
                System.out.println("You captured " + enemyMonster.getName() + "!");
                inCombat = false;
            }
        }
        else if (itemName.equalsIgnoreCase("Bait")) {
            System.out.println("You used bait. The enemy seems distracted.");
        }
        else {
            System.out.println("The item had no special effect.");
        }

        // Using an item consumes the defend state (player acted)
        playerDefending = false;
    }

    /**
     * Enemy counterattack: applies damage to the trainer's health. If the player defended,
     * damage is halved for this attack. Player defense bonus reduces damage.
     */
    private void enemyCounterAttack() {
        int enemyAttack = enemyMonster.getAttack();
        // apply percentage defense first, then defend-halving
        int mitigated = (int) Math.ceil(enemyAttack * (100 - Math.max(0, Math.min(50, playerDefensePercent))) / 100.0);
        int damage = Math.max(0, mitigated);
        if (playerDefending) {
            damage = (damage + 1) / 2; // round up half
        }
        trainer.setHealth(trainer.getHealth() - damage);
        System.out.println(enemyMonster.getName() + " hits you for " + damage + " damage!");
        // defend only applies to one enemy attack
        playerDefending = false;
    }

    private int applyElementalModifier(int base, Element attackElem, Element defenderElem) {
        if (attackElem == null || defenderElem == null) return base;
        if (attackElem.isStrongAgainst(defenderElem)) {
            return (int) Math.round(base * 1.5);
        }
        if (defenderElem.isStrongAgainst(attackElem)) {
            return (int) Math.round(base * 0.75);
        }
        return base;
    }
}

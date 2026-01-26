package player;

import game.Bestiary;

/** Player: name, money, health, bestiary, inventory. */
public class Trainer {
    private String name;
    private int money = 500;
    private int health = 100;
    private final Bestiary bestiary;
    private final Inventory inventory;

    /** New game: full health, empty inventory and empty bestiary. */
    public Trainer(String name, int money) {
        this.name = name;
        this.money = money;
        this.health = 100;
        this.bestiary = new Bestiary();
        this.inventory = new Inventory();
    }

    /** Load: inventory new; bestiary provided by SaveManager. */
    public Trainer(String name, int money, int health, Bestiary bestiary) {
        this.name = name;
        this.money = money;
        this.health = health;
        this.bestiary = bestiary != null ? bestiary : new Bestiary();
        this.inventory = new Inventory();
    }

    public void addMoney(int amount) {
    this.money += amount;
    }


    public String getName() { return name; }
    public int getMoney() { return money; }
    public void setMoney(int money) { this.money = Math.max(0, money); }

    public int getHealth() { return health; }
    public void setHealth(int health) { this.health = Math.max(0, health); }

    public Bestiary getBestiary() { return bestiary; }

    public Inventory getInventory() { return inventory; }
}

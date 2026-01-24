package player;

import java.util.ArrayList;

/** Player: name, money, health, team (Minimons), inventory. */
public class Trainer {
    private String name;
    private int money = 10000;
    private int health = 100;
    private ArrayList<Minimon> team;
    private Inventory inventory;

    /** New game: full health, empty team and inventory. */
    public Trainer(String name, int money) {
        this.name = name;
        this.money = money;
        this.health = 100;
        this.team = new ArrayList<>();
        this.inventory = new Inventory();
    }

    /** Load: team from save; null team → empty. Inventory always new (not in save). */
    public Trainer(String name, int money, int health, ArrayList<Minimon> team) {
        this.name = name;
        this.money = money;
        this.health = health;
        this.team = team != null ? team : new ArrayList<>();
        this.inventory = new Inventory();
    }

    public String getName() {
        return name;
    }

    public int getMoney() {
        return money;
    }

    public void setMoney(int money) {
        this.money = Math.max(0, money);
    }

    public int getHealth() {
        return health;
    }

    public ArrayList<Minimon> getTeam() {
        return team;
    }

    public Inventory getInventory() {
        return inventory;
    }
}

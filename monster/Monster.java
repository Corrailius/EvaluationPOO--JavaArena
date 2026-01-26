package monster;

import java.util.Objects;

public class Monster {
    private final String name;
    private final int maxHealth;
    private int currentHealth;
    private final int attack;
    private final int defense; // interpreted as percent 0-50
    private final Element element;
    private final int bounty; // money awarded on defeat

    // Capture system (explicit boolean)
    private boolean captured;

    public Monster(String name, int maxHealth, int attack, int defense, Element element) {
        this(name, maxHealth, attack, defense, element, 0);
    }

    public Monster(String name, int maxHealth, int attack, int defense, Element element, int bounty) {
        Objects.requireNonNull(name, "name must not be null");
        if (maxHealth <= 0) throw new IllegalArgumentException("maxHealth must be > 0");
        if (attack < 0) throw new IllegalArgumentException("attack must be >= 0");
        if (defense < 0) throw new IllegalArgumentException("defense must be >= 0");

        this.name = name;
        this.maxHealth = maxHealth;
        this.currentHealth = maxHealth;
        this.attack = attack;
        if (defense < 0 || defense > 50) throw new IllegalArgumentException("defense percent must be 0..50");
        this.defense = defense;
        this.element = element;
        this.bounty = Math.max(0, bounty);
        this.captured = false;
    }

    // Copy constructor: preserve currentHealth
    public Monster(Monster other) {
        Objects.requireNonNull(other, "other must not be null");
        this.name = other.name;
        this.maxHealth = other.maxHealth;
        this.currentHealth = other.currentHealth;
        this.attack = other.attack;
        this.defense = other.defense;
        this.element = other.element;
        this.bounty = other.bounty;
        this.captured = other.captured;
    }

    public String getName() { return name; }
    public int getMaxHealth() { return maxHealth; }
    public int getCurrentHealth() { return currentHealth; }
    public int getAttack() { return attack; }
    public int getDefense() { return defense; }
    public Element getElement() { return element; }

    public boolean isCaptured() { return captured; }
    public void setCaptured(boolean captured) { this.captured = captured; }

    public int getBountyMoney() {
        return bounty;
    }


    @Override
    public String toString() {
        String elem = element != null ? " [" + element + "]" : "";
        return name + elem +
               " (HP: " + currentHealth + "/" + maxHealth +
               ", ATK: " + attack +
               ", DEF: " + defense +
               ", BOUNTY: " + bounty +
               (captured ? ", CAPTURED" : "") + ")";
    }

    /** Apply incoming raw damage with percentage mitigation; defense is 0..50 percent. */
    public void receiveDamage(int rawDamage) {
        if (rawDamage <= 0) return;
        int clampedDefense = Math.max(0, Math.min(50, defense));
        int effective = (int) Math.ceil(rawDamage * (100 - clampedDefense) / 100.0);
        this.currentHealth = Math.max(0, this.currentHealth - effective);
    }

    public boolean isAlive() {
        return this.currentHealth > 0;
    }

    /** Heal up to maxHealth. Negative or zero does nothing. */
    public void heal(int amount) {
        if (amount <= 0) return;
        this.currentHealth = Math.min(this.maxHealth, this.currentHealth + amount);
    }
}
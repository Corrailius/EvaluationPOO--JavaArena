package monster;

import java.util.Objects;
import java.util.concurrent.ThreadLocalRandom;

public class Monster {
    private final String name;
    private final int maxHealth;
    private int currentHealth;
    private final int attack;
    private final int defense;
    private final Element element;

    // Capture system
    private int capturePercent; // 0..100

    public Monster(String name, int maxHealth, int attack, int defense) {
        this(name, maxHealth, attack, defense, null);
    }

    public Monster(String name, int maxHealth, int attack, int defense, Element element) {
        Objects.requireNonNull(name, "name must not be null");
        if (maxHealth <= 0) throw new IllegalArgumentException("maxHealth must be > 0");
        if (attack < 0) throw new IllegalArgumentException("attack must be >= 0");
        if (defense < 0) throw new IllegalArgumentException("defense must be >= 0");

        this.name = name;
        this.maxHealth = maxHealth;
        this.currentHealth = maxHealth;
        this.attack = attack;
        this.defense = defense;
        this.element = element;
        this.capturePercent = 0;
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
        this.capturePercent = other.capturePercent;
    }

    public String getName() { return name; }
    public int getMaxHealth() { return maxHealth; }
    public int getCurrentHealth() { return currentHealth; }
    public int getAttack() { return attack; }
    public int getDefense() { return defense; }
    public Element getElement() { return element; }

    public int getCapturePercent() { return capturePercent; }

    /**
     * Call this AFTER defeating the monster.
     * Adds a random 5% to 15% capture progress. Returns the amount gained.
     */
    public int addCaptureProgressOnDefeat() {
        int gained = 5 + ThreadLocalRandom.current().nextInt(11); // 5..15 inclusive
        addCaptureProgress(gained);
        return gained;
    }

    /** Adds capture progress and clamps to [0,100]. */
    public void addCaptureProgress(int percent) {
        if (percent <= 0) return;
        this.capturePercent = Math.min(100, this.capturePercent + percent);
    }

    /** Reset capture progress to zero. */
    public void resetCapture() {
        this.capturePercent = 0;
    }

    public boolean isCaptured() {
        return this.capturePercent >= 100;
    }

    @Override
    public String toString() {
        String elem = element != null ? " [" + element + "]" : "";
        return name + elem +
               " (HP: " + currentHealth + "/" + maxHealth +
               ", ATK: " + attack +
               ", DEF: " + defense +
               ", CAP: " + capturePercent + "%)";
    }

    /** Apply incoming raw damage; defense reduces damage. */
    public void receiveDamage(int rawDamage) {
        if (rawDamage <= 0) return;
        int effective = Math.max(0, rawDamage - defense);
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
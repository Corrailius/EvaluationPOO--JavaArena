package monster;

/** Enemy: name, HP, attack, defense, optional element. receiveDamage reduces currentHealth. */
public class Monster {
    private String name;
    private int maxHealth;
    private int currentHealth;
    private int attack;
    private int defense;
    private Element element;

    public Monster(String name, int maxHealth, int attack, int defense) {
        this(name, maxHealth, attack, defense, null);
    }

    public Monster(String name, int maxHealth, int attack, int defense, Element element) {
        this.name = name;
        this.maxHealth = maxHealth;
        this.currentHealth = maxHealth;
        this.attack = attack;
        this.defense = defense;
        this.element = element;
    }

    /** Copy: same stats, currentHealth reset to maxHealth. */
    public Monster(Monster other) {
        this.name = other.name;
        this.maxHealth = other.maxHealth;
        this.currentHealth = other.maxHealth;
        this.attack = other.attack;
        this.defense = other.defense;
        this.element = other.element;
    }

    public String getName() {
        return name;
    }

    public int getMaxHealth() {
        return maxHealth;
    }

    public int getCurrentHealth() {
        return currentHealth;
    }

    public int getAttack() {
        return attack;
    }

    public int getDefense() {
        return defense;
    }

    public Element getElement() {
        return element;
    }

    @Override
    public String toString() {
        String type = element != null ? " [" + element + "]" : "";
        return name + type + " (HP: " + currentHealth + "/" + maxHealth +
               ", ATK: " + attack +
               ", DEF: " + defense + ")";
    }

    public void receiveDamage(int damage) {
        int actualDamage = damage - this.defense;
        if (actualDamage < 0) {
            actualDamage = 0;
        }
        this.currentHealth -= actualDamage;
        if (this.currentHealth < 0) {
            this.currentHealth = 0;
        }
    }

    /** True if currentHealth > 0. */
    public boolean isAlive() {
        return currentHealth > 0;
    }
}
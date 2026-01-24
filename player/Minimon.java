package player;

/** Team member: name, level, health. Serialized as name:level:health in saves. */
public class Minimon {
    private String name;
    private int level;
    private int health;

    public Minimon(String name, int level, int health) {
        this.name = name;
        this.level = level;
        this.health = health;
    }

    public String getName() {
        return name;
    }

    public int getLevel() {
        return level;
    }

    public int getHealth() {
        return health;
    }

    @Override
    public String toString() {
        return name + " (Lv." + level + ", HP: " + health + ")";
    }
}

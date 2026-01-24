package game;

import monster.Monster;
import monster.MonsterFactory;

import java.util.Random;

/** Rolls for random encounters: configurable chance to spawn a monster; otherwise null. */
public class RandomEncounterGenerator {

    private final double encounterChance;
    private final Random random;

    /** Default 35% chance to encounter a monster when exploring. */
    public RandomEncounterGenerator() {
        this(0.35);
    }

    /**
     * @param encounterChance chance of an encounter (0.0 to 1.0), e.g. 0.35 for 35%
     */
    public RandomEncounterGenerator(double encounterChance) {
        this.encounterChance = Math.max(0.0, Math.min(1.0, encounterChance));
        this.random = new Random();
    }

    /** Returns a random Monster with encounterChance probability, else null. */
    public Monster rollEncounter() {
        if (random.nextDouble() < encounterChance) {
            return MonsterFactory.getRandomMonster();
        }
        return null;
    }

    /** Like rollEncounter(); useTypedPool=true adds 50% chance to pick from fire/water/plant pools. */
    public Monster rollEncounter(boolean useTypedPool) {
        if (random.nextDouble() >= encounterChance) {
            return null;
        }
        if (useTypedPool && random.nextBoolean()) {
            switch (random.nextInt(3)) {
                case 0: return MonsterFactory.getRandomFireMonster();
                case 1: return MonsterFactory.getRandomWaterMonster();
                case 2: return MonsterFactory.getRandomPlantMonster();
                default: return MonsterFactory.getRandomMonster();
            }
        }
        return MonsterFactory.getRandomMonster();
    }

    public double getEncounterChance() {
        return encounterChance;
    }
}

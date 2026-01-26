package monster;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.ThreadLocalRandom;

/** Central registry of neutral + fire/water/plant monsters; getRandom* return fresh copies (full HP). */
public class MonsterFactory {

    private static final List<Monster> MONSTERS = new ArrayList<>();
    private static final List<Monster> FIRE_MONSTERS = new ArrayList<>();
    private static final List<Monster> WATER_MONSTERS = new ArrayList<>();
    private static final List<Monster> PLANT_MONSTERS = new ArrayList<>();
    private static final Random RANDOM = new Random();

    static {
        // Neutral monsters
// Neutral monsters
        MONSTERS.add(new Monster("Slime", 20, 4, 1, null, randomBounty()));
        MONSTERS.add(new Monster("Goblin", 35, 7, 3, null, randomBounty()));
        MONSTERS.add(new Monster("Wolf", 30, 6, 2, null, randomBounty()));
        MONSTERS.add(new Monster("Skeleton", 40, 8, 4, null, randomBounty()));
        MONSTERS.add(new Monster("Orc", 60, 12, 6, null, randomBounty()));
        MONSTERS.add(new Monster("Dark Mage", 45, 14, 2, null, randomBounty()));
        MONSTERS.add(new Monster("Troll", 100, 18, 10, null, randomBounty()));
        MONSTERS.add(new Monster("Dragon Whelp", 120, 22, 12, null, randomBounty()));
        // Fire variants
        Monster emberFox = new Monster("Ember Fox", 28, 9, 2, Element.FIRE, randomBounty());
        Monster flameSalamander = new Monster("Flame Salamander", 32, 11, 3, Element.FIRE, randomBounty());
        Monster cinderPup = new Monster("Cinder Pup", 22, 7, 1, Element.FIRE, randomBounty());
        Monster pyroBat = new Monster("Pyro Bat", 25, 10, 2, Element.FIRE, randomBounty());
        Monster blazeHound = new Monster("Blaze Hound", 45, 14, 5, Element.FIRE, randomBounty());
        FIRE_MONSTERS.add(emberFox);
        FIRE_MONSTERS.add(flameSalamander);
        FIRE_MONSTERS.add(cinderPup);
        FIRE_MONSTERS.add(pyroBat);
        FIRE_MONSTERS.add(blazeHound);
        MONSTERS.addAll(FIRE_MONSTERS);
        // Water variants
        Monster tidalCrab = new Monster("Tidal Crab", 35, 6, 8, Element.WATER, randomBounty());
        Monster aquaSerpent = new Monster("Aqua Serpent", 38, 10, 4, Element.WATER, randomBounty());
        Monster dropletSprite = new Monster("Droplet Sprite", 20, 5, 3, Element.WATER, randomBounty());
        Monster waveRider = new Monster("Wave Rider", 42, 9, 5, Element.WATER, randomBounty());
        Monster frostFin = new Monster("Frost Fin", 30, 8, 6, Element.WATER, randomBounty());
        WATER_MONSTERS.add(tidalCrab);
        WATER_MONSTERS.add(aquaSerpent);
        WATER_MONSTERS.add(dropletSprite);
        WATER_MONSTERS.add(waveRider);
        WATER_MONSTERS.add(frostFin);
        MONSTERS.addAll(WATER_MONSTERS);
        // Plant (Grass) variants
        Monster vineWeaver = new Monster("Vine Weaver", 33, 7, 5, Element.GRASS, randomBounty());
        Monster thornBear = new Monster("Thorn Bear", 48, 12, 6, Element.GRASS, randomBounty());
        Monster bloomHare = new Monster("Bloom Hare", 24, 6, 2, Element.GRASS, randomBounty());
        Monster mossGolem = new Monster("Moss Golem", 55, 8, 12, Element.GRASS, randomBounty());
        Monster seedling = new Monster("Seedling", 18, 4, 3, Element.GRASS, randomBounty());
        PLANT_MONSTERS.add(vineWeaver);
        PLANT_MONSTERS.add(thornBear);
        PLANT_MONSTERS.add(bloomHare);
        PLANT_MONSTERS.add(mossGolem);
        PLANT_MONSTERS.add(seedling);
        MONSTERS.addAll(PLANT_MONSTERS);
    }

    private static int randomBounty() {
    return ThreadLocalRandom.current().nextInt(10, 51); // 10–50 inclusive
    }
    /** Random from all (neutral + elemental). */
    public static Monster getRandomMonster() {
        return new Monster(MONSTERS.get(RANDOM.nextInt(MONSTERS.size())));
    }

    /** Random from fire pool only. */
    public static Monster getRandomFireMonster() {
        return new Monster(FIRE_MONSTERS.get(RANDOM.nextInt(FIRE_MONSTERS.size())));
    }

    /** Random from water pool only. */
    public static Monster getRandomWaterMonster() {
        return new Monster(WATER_MONSTERS.get(RANDOM.nextInt(WATER_MONSTERS.size())));
    }

    /** Random from plant (grass) pool only. */
    public static Monster getRandomPlantMonster() {
        return new Monster(PLANT_MONSTERS.get(RANDOM.nextInt(PLANT_MONSTERS.size())));
    }

    public static List<Monster> getAllMonsters() {
        return new ArrayList<>(MONSTERS);
    }

    public static List<Monster> getFireMonsters() {
        return new ArrayList<>(FIRE_MONSTERS);
    }

    public static List<Monster> getWaterMonsters() {
        return new ArrayList<>(WATER_MONSTERS);
    }

    public static List<Monster> getPlantMonsters() {
        return new ArrayList<>(PLANT_MONSTERS);
    }
}

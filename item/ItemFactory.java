package item;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** Static list of shop items; getRandomItem, getAllItems. */
public class ItemFactory {

    private static final List<ItemType> ITEMS = new ArrayList<>();
    private static final Random RANDOM = new Random();

    static {
        ITEMS.add(new ItemType("Health Potion", "Restores 50 HP", 10));
        ITEMS.add(new ItemType("Mana Potion", "Restores 30 MP", 12));
        ITEMS.add(new ItemType("Iron Sword", "Basic sword with +5 attack", 50));
        ITEMS.add(new ItemType("Steel Shield", "Increases defense by 7", 45));
        ITEMS.add(new ItemType("Fire Scroll", "Deals 40 fire damage", 30));
        ITEMS.add(new ItemType("Water Scroll", "Deals 40 water damage", 30));
        ITEMS.add(new ItemType("Grass Scroll", "Deals 40 grass damage", 30));
        ITEMS.add(new ItemType("Leather Armor", "Provides +5 defense", 25));
        ITEMS.add(new ItemType("Elixir", "Fully restores HP and MP", 100));
        ITEMS.add(new ItemType("Bow", "Ranged weapon with +6 attack", 60));
    }

    // Returns a random item from the shop
    public static ItemType getRandomItem() {
        return ITEMS.get(RANDOM.nextInt(ITEMS.size()));
    }

    // Returns a copy of all items
    public static List<ItemType> getAllItems() {
        return new ArrayList<>(ITEMS);
    }
}

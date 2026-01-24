package item;

import java.util.List;

/** Shop: displayItems, getItemByName, buyItem (returns item; Game handles payment). */
public class ItemService {

    private List<ItemType> items;

    public ItemService() {
        this.items = ItemFactory.getAllItems();
    }

    // Display all items in the shop
    public void displayItems() {
        System.out.println("Welcome to the Shop! Items available:");
        for (ItemType item : items) {
            System.out.println(item);
        }
    }

    /** Lookup by name (ignore case); null if not found. */
    public ItemType getItemByName(String itemName) {
        for (ItemType item : items) {
            if (item.getName().equalsIgnoreCase(itemName)) {
                return item;
            }
        }
        return null;
    }

    public ItemType buyItem(String itemName) {
        ItemType item = getItemByName(itemName);
        if (item != null) {
            System.out.println("You bought: " + item.getName() + " for " + item.getPrice() + " gold!");
            return item;
        }
        System.out.println("Item not found in the shop.");
        return null;
    }

    public ItemType getRandomItem() {
        return ItemFactory.getRandomItem();
    }
}

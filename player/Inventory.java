package player;

import item.ItemType;

import java.util.ArrayList;
import java.util.List;

/** Item list (max 100). addItem, removeItem(name), removeFirstItem, getItems, displayInventory. */
public class Inventory {
    private int maxItems = 100;
    private List<ItemType> items;

    public Inventory() {
        this.items = new ArrayList<>();
    }

    // Add an item to inventory
    public boolean addItem(ItemType item) {
        if (items.size() < maxItems) {
            items.add(item);
            System.out.println(item.getName() + " added to your inventory.");
            return true;
        } else {
            System.out.println("Inventory full! Cannot add " + item.getName());
            return false;
        }
    }

    // Remove an item by name
    public boolean removeItem(String itemName) {
        for (ItemType item : items) {
            if (item.getName().equalsIgnoreCase(itemName)) {
                items.remove(item);
                System.out.println(item.getName() + " removed from your inventory.");
                return true;
            }
        }
        System.out.println(itemName + " not found in inventory.");
        return false;
    }

    // Get all items in inventory
    public List<ItemType> getItems() {
        return new ArrayList<>(items);
    }

    public boolean isEmpty() {
        return items.isEmpty();
    }

    /** Removes and returns the first item, or null if empty. */
    public ItemType removeFirstItem() {
        return items.isEmpty() ? null : items.remove(0);
    }

    // Current count of items
    public int getCurrentItems() {
        return items.size();
    }

    // Max capacity
    public int getMaxItems() {
        return maxItems;
    }

    // Display inventory contents
    public void displayInventory() {
        System.out.println("Inventory (" + getCurrentItems() + "/" + getMaxItems() + "):");
        if (items.isEmpty()) {
            System.out.println(" - Empty -");
        } else {
            for (ItemType item : items) {
                System.out.println(" - " + item);
            }
        }
    }
}

package drippyspelunk.model.dungeon.entity;

import drippyspelunk.model.dungeon.entity.asset.Bomb;
import drippyspelunk.model.dungeon.entity.asset.Consumable;

import java.util.ArrayList;
import java.util.List;

/**
 * Inventory system for storing consumable items like health potions and bombs.
 * Has a capacity of 9 items and is displayed as a 3x3 grid in the UI.
 * Players can click items in the grid to use them.
 *
 * @author David Norman
 * @author Devin Arroyo
 * @author Mark Malyshev
 * @version 1.3
 */
public class Inventory<T extends Consumable> {  // T must be Consumable or subclass
    private final List<T> myItems;
    private final int myCapacity;

    public Inventory() {
        this.myItems = new ArrayList<>();
        this.myCapacity = 9;
    }

    public boolean isFull(){
        if(myItems.size() >= myCapacity){
            return true;
        } else {
            return false;
        }
    }

    public boolean add(T theObj){
        if(!this.isFull()) {
            myItems.add(theObj);
            return true;
        } else {
            // Notify function caller that the object could not be picked up
            return false;
        }
    }

    public boolean remove(T theObj){
        if(myItems.isEmpty()) {
            return false;
        } else {
            myItems.remove(theObj);
            return true;
        }
    }

    /**
     * Gets all items in the inventory
     * @return List of items in inventory
     */
    public List<T> getItems() {
        return new ArrayList<>(myItems); // Return a copy to prevent external modification
    }

    /**
     * Gets the current number of items in inventory
     * @return Number of items
     */
    public int getSize() {
        return myItems.size();
    }

    /**
     * Gets the maximum capacity of the inventory
     * @return Maximum capacity
     */
    public int getCapacity() {
        return myCapacity;
    }

    /**
     * Checks if the inventory is empty
     * @return true if empty, false otherwise
     */
    public boolean isEmpty() {
        return myItems.isEmpty();
    }

    /**
     * Gets an item at a specific index
     * @param index The index of the item
     * @return The item at the specified index, or null if index is invalid
     */
    public T getItem(int index) {
        if (index >= 0 && index < myItems.size()) {
            return myItems.get(index);
        }
        return null;
    }

    public Bomb getBomb() {
        for (T item : myItems) {
            if (item instanceof Bomb) {
                return (Bomb) item;
            }
        }
        return null;
    }

    /**
     * Clears all items from the inventory
     */
    public void clear() {
        myItems.clear();
    }
}
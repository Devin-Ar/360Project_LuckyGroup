package drippyspelunk.model.dungeon.entity;
import drippyspelunk.model.dungeon.entity.asset.Consumable;

import java.util.ArrayList;
import java.util.List;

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

}

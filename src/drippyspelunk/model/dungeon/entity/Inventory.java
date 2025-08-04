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

    public boolean add(T obj){
        if(!this.isFull()) {
            myItems.add(obj);
            return true;
        } else {
            // Notify function caller that the object could not be picked up
            return false;
        }
    }

    public boolean remove(T obj){
        if(myItems.isEmpty()) {
            return false;
        } else {
            myItems.remove(obj);
            return true;
        }

    }





}

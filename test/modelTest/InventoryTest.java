package modelTest;

import drippyspelunk.model.dungeon.entity.Inventory;
import drippyspelunk.model.dungeon.entity.asset.Bomb;
import drippyspelunk.model.dungeon.entity.asset.Consumable;
import drippyspelunk.model.dungeon.entity.asset.HealthPotion;
import drippyspelunk.model.dungeon.entity.dungeoncharacter.Player;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Inventory Unit Tests")
class InventoryTest {

    private Inventory<Consumable> myInventory;
    private static final int INVENTORY_CAPACITY = 9;

    static class TestConsumable extends Consumable {
        private final String myName;
        public TestConsumable(String theName) {
            super(0, 0, 0, 0);
            myName = theName;
        }

        @Override
        public String getName() {
            return myName;
        }

        @Override
        public void applyEffect(final Player thePlayer) {
        }
    }

    @BeforeEach
    void setUp() {
        myInventory = new Inventory<>();
    }

    @Test
    @DisplayName("Default constructor initializes correctly")
    void testConstructor() {
        assertNotNull(myInventory, "Inventory should not be null.");
        assertEquals(INVENTORY_CAPACITY, myInventory.getCapacity(), "Inventory capacity should be 9.");
        assertEquals(0, myInventory.getSize(), "Inventory size should be 0 initially.");
        assertTrue(myInventory.isEmpty(), "Inventory should be empty initially.");
        assertFalse(myInventory.isFull(), "Inventory should not be full initially.");
    }

    @Test
    @DisplayName("Add a single item")
    void testAddSingleItem() {
        Consumable myItem = new TestConsumable("Item1");
        assertTrue(myInventory.add(myItem), "Should be able to add an item to an empty inventory.");
        assertEquals(1, myInventory.getSize(), "Size should be 1 after adding an item.");
        assertFalse(myInventory.isEmpty(), "Inventory should not be empty.");
    }

    @Test
    @DisplayName("Add multiple items up to capacity")
    void testAddMultipleItems() {
        for (int i = 0; i < INVENTORY_CAPACITY; i++) {
            assertTrue(myInventory.add(new TestConsumable("Item" + i)), "Should be able to add items up to capacity.");
        }
        assertEquals(INVENTORY_CAPACITY, myInventory.getSize(), "Size should be at capacity.");
        assertTrue(myInventory.isFull(), "Inventory should be full.");
    }

    @Test
    @DisplayName("Attempt to add item to a full inventory")
    void testAddOnFullInventory() {
        for (int i = 0; i < INVENTORY_CAPACITY; i++) {
            myInventory.add(new TestConsumable("Item" + i));
        }

        Consumable myExtraItem = new TestConsumable("Extra Item");
        assertFalse(myInventory.add(myExtraItem), "Should not be able to add an item to a full inventory.");
        assertEquals(INVENTORY_CAPACITY, myInventory.getSize(), "Size should remain at capacity.");
    }

    @Test
    @DisplayName("Remove an existing item")
    void testRemoveExistingItem() {
        Consumable myItem = new TestConsumable("ItemToRemove");
        myInventory.add(myItem);

        assertTrue(myInventory.remove(myItem), "Should successfully remove an existing item.");
        assertEquals(0, myInventory.getSize(), "Size should be 0 after removing the only item.");
        assertTrue(myInventory.isEmpty(), "Inventory should be empty after removal.");
    }

    @Test
    @DisplayName("Remove a non-existing item")
    void testRemoveNonExistingItem() {
        Consumable myItem = new TestConsumable("ExistingItem");
        myInventory.add(myItem);

        Consumable myNonExistingItem = new TestConsumable("NonExistingItem");
        assertFalse(myInventory.remove(myNonExistingItem), "Should not be able to remove a non-existing item.");
        assertEquals(1, myInventory.getSize(), "Size should remain unchanged.");
    }

    @Test
    @DisplayName("Remove from an empty inventory")
    void testRemoveFromEmptyInventory() {
        Consumable myItem = new TestConsumable("Item");
        assertFalse(myInventory.remove(myItem), "Should not be able to remove an item from an empty inventory.");
        assertEquals(0, myInventory.getSize(), "Size should remain 0.");
    }

    @Test
    @DisplayName("Get item at specific index")
    void testGetItem() {
        Consumable myItem1 = new TestConsumable("Item1");
        Consumable myItem2 = new TestConsumable("Item2");
        myInventory.add(myItem1);
        myInventory.add(myItem2);

        assertEquals(myItem1, myInventory.getItem(0), "Should retrieve the correct item at index 0.");
        assertEquals(myItem2, myInventory.getItem(1), "Should retrieve the correct item at index 1.");
        assertNull(myInventory.getItem(2), "Should return null for an out-of-bounds index.");
        assertNull(myInventory.getItem(-1), "Should return null for a negative index.");
    }

    @Test
    @DisplayName("Get all items returns a copy")
    void testGetItemsReturnsCopy() {
        Consumable myItem = new TestConsumable("Item1");
        myInventory.add(myItem);

        List<Consumable> myItemsCopy = myInventory.getItems();
        assertEquals(1, myItemsCopy.size(), "The copied list should have one item.");

        myItemsCopy.clear();
        assertEquals(1, myInventory.getSize(), "Clearing the copied list should not affect the original inventory.");
    }

    @Test
    @DisplayName("Clear all items")
    void testClear() {
        myInventory.add(new TestConsumable("Item1"));
        myInventory.add(new TestConsumable("Item2"));

        assertFalse(myInventory.isEmpty());
        myInventory.clear();
        assertTrue(myInventory.isEmpty(), "Inventory should be empty after clear.");
        assertEquals(0, myInventory.getSize(), "Size should be 0 after clear.");
    }

    @Test
    @DisplayName("getBomb finds a Bomb in inventory")
    void testGetBombFindsBomb() {
        HealthPotion myHealthPotion = new HealthPotion(0, 0, 0, 0, 10);
        Bomb myBomb = new Bomb(0, 0, 0, 0);

        myInventory.add(myHealthPotion);
        myInventory.add(myBomb);

        assertEquals(myBomb, myInventory.getBomb(), "getBomb() should return the Bomb instance.");
    }

    @Test
    @DisplayName("getBomb returns null when no Bomb is present")
    void testGetBombReturnsNull() {
        HealthPotion myHealthPotion = new HealthPotion(0, 0, 0, 0, 10);
        myInventory.add(myHealthPotion);

        assertNull(myInventory.getBomb(), "getBomb() should return null if no Bomb is in the inventory.");
    }
}
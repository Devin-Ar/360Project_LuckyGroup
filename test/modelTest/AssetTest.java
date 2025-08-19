package modelTest;

import drippyspelunk.model.dungeon.entity.asset.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.awt.*;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Asset Unit Tests")
public class AssetTest {

    private static final int X = 10;
    private static final int Y = 20;
    private static final int WIDTH = 30;
    private static final int HEIGHT = 40;
    private static final int BIOME = 1;
    private static final int TARGET_ROOM_ID = 5;

    @Test
    @DisplayName("BreakableWall Test")
    void testBreakableWall() {
        BreakableWall wall = new BreakableWall(X, Y, WIDTH, HEIGHT);
        assertFalse(wall.isBroken(), "BreakableWall should not be broken initially.");
        wall.breakWall();
        assertTrue(wall.isBroken(), "BreakableWall should be broken after breakWall() is called.");
        assertDoesNotThrow(wall::update, "update() method should not throw exceptions.");
    }

    @Test
    @DisplayName("Chest Test")
    void testChest() {
        Chest chest = new Chest(X, Y, WIDTH, HEIGHT);
        assertFalse(chest.isOpen(), "Chest should not be open initially.");
        chest.open();
        assertTrue(chest.isOpen(), "Chest should be open after open() is called.");
        chest.open(); // Calling again should not change state
        assertTrue(chest.isOpen(), "Calling open() on an already open chest should not change its state.");
        assertDoesNotThrow(chest::update, "update() method should not throw exceptions.");
    }

    @Test
    @DisplayName("Door Test")
    void testDoor() {
        Door door = new Door(X, Y, WIDTH, HEIGHT, TARGET_ROOM_ID, Door.NORTH);
        assertEquals(TARGET_ROOM_ID, door.getTargetRoomId(), "Target room ID should match the constructor argument.");
        assertEquals(Door.NORTH, door.getDirection(), "Direction should match the constructor argument.");
        assertEquals(new Rectangle(X, Y, WIDTH, HEIGHT), door.getBounds(), "Bounds should be correct.");
        assertDoesNotThrow(door::update, "update() method should not throw exceptions.");
    }

    @Test
    @DisplayName("Floor Test")
    void testFloor() {
        Floor floor = new Floor(X, Y, WIDTH, HEIGHT, 1, BIOME);
        assertEquals(1, floor.getFloorType(), "Floor type should match the constructor argument.");
        assertEquals("floor_sprite_biome1_a", floor.getSpriteIdentifier(), "Sprite identifier should be correct for type 1.");
        assertDoesNotThrow(floor::update, "update() method should not throw exceptions.");
    }

    @Test
    @DisplayName("Floor Test - Null Sprite")
    void testFloorNullSprite() {
        Floor floor = new Floor(X, Y, WIDTH, HEIGHT, 11, BIOME);
        assertNull(floor.getSpriteIdentifier(), "Sprite identifier should be null for invalid floor types.");
    }

    @Test
    @DisplayName("Pillar Test")
    void testPillar() {
        Pillar pillar = new Pillar(X, Y, WIDTH, HEIGHT);
        assertEquals(new Rectangle(X, Y, WIDTH, HEIGHT), pillar.getBounds(), "Bounds should be correct.");
        assertDoesNotThrow(pillar::update, "update() method should not throw exceptions.");
    }

    @Test
    @DisplayName("Trap Test")
    void testTrap() {
        Trap trap = new Trap(X, Y, WIDTH, HEIGHT);
        assertEquals(new Rectangle(X, Y, WIDTH, HEIGHT), trap.getBounds(), "Bounds should be correct.");
        assertDoesNotThrow(trap::update, "update() method should not throw exceptions.");
    }

    @Test
    @DisplayName("Wall Test")
    void testWall() {
        Wall wall = new Wall(X, Y, WIDTH, HEIGHT, 11, BIOME);
        assertEquals(11, wall.getWallType(), "Wall type should match the constructor argument.");
        assertEquals("wall_sprite_biome1_A", wall.getSpriteIdentifier(), "Sprite identifier should be correct for wall type 11.");
        assertDoesNotThrow(wall::update, "update() method should not throw exceptions.");
    }

    @Test
    @DisplayName("Wall Test - Null Sprite")
    void testWallNullSprite() {
        Wall wall = new Wall(X, Y, WIDTH, HEIGHT, 10, BIOME);
        assertNull(wall.getSpriteIdentifier(), "Sprite identifier should be null for invalid wall types.");
    }

    @Test
    @DisplayName("ActiveBomb Test - Fuse and Explosion")
    void testActiveBombFuseAndExplosion() {
        ActiveBomb bomb = new ActiveBomb(X, Y);
        assertFalse(bomb.getMyExploded(), "Bomb should not be exploded initially.");
        assertFalse(bomb.isFinished(), "Bomb should not be finished initially.");

        for (int i = 0; i < 185; i++) {
            bomb.update();
        }
        assertTrue(bomb.getMyExploded(), "Bomb should explode after its fuse runs out.");
        assertFalse(bomb.isFinished(), "Bomb should not be finished immediately after exploding.");

        for (int i = 0; i < 32; i++) {
            bomb.tickExplosion();
        }
        assertTrue(bomb.isFinished(), "Bomb should be finished after its explosion duration.");
    }

    @Test
    @DisplayName("ActiveBomb Test - Explosion Bounds")
    void testActiveBombExplosionBounds() {
        ActiveBomb bomb = new ActiveBomb(X, Y);

        // Before explosion
        assertEquals(new Rectangle(), bomb.getExplosionBounds(), "Explosion bounds should be empty before the bomb explodes.");

        // After explosion
        for (int i = 0; i < 185; i++) {
            bomb.update();
        }
        Rectangle expectedBounds = new Rectangle(X - 48, Y - 48, 96, 96);
        assertEquals(expectedBounds, bomb.getExplosionBounds(), "Explosion bounds should be centered on the bomb's position with the correct radius.");
    }
}
package modelTest;

import drippyspelunk.model.dungeon.entity.GameObject;
import drippyspelunk.model.dungeon.entity.asset.*;
import drippyspelunk.model.dungeon.entity.dungeoncharacter.Character;
import drippyspelunk.model.dungeon.entity.dungeoncharacter.Player;
import drippyspelunk.model.dungeon.factory.GameObjectFactory;
import drippyspelunk.model.dungeon.factory.PotionFactory;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Factory Unit Tests")
class FactoryTest {

    private static final int X = 10;
    private static final int Y = 20;
    private static final int WIDTH = 32;
    private static final int HEIGHT = 32;

    @Nested
    @DisplayName("GameObjectFactory Tests")
    class GameObjectFactoryTests {

        @Test
        @DisplayName("createGameObject() for Player without parameters")
        void testCreatePlayerNoParams() {
            GameObject myObj = GameObjectFactory.createGameObject(
                    GameObjectFactory.TYPE_PLAYER, X, Y, WIDTH, HEIGHT);
            assertNotNull(myObj);
            assertInstanceOf(Player.class, myObj);
            assertEquals(X, myObj.getX());
            assertEquals(Y, myObj.getY());
        }

        @Test
        @DisplayName("createGameObject() for Player with Character data")
        void testCreatePlayerWithCharacterData() {
            Character myTestChar = new Character("TestPlayer", Character.CharacterType.PLAYER, "TestClass", 100, 5, 0.7, 10, 20, 3, 5, 1);
            GameObject myObj = GameObjectFactory.createGameObject(
                    GameObjectFactory.TYPE_PLAYER, X, Y, WIDTH, HEIGHT, myTestChar);
            assertNotNull(myObj);
            assertInstanceOf(Player.class, myObj);
            Player myPlayer = (Player) myObj;
            assertEquals("TestClass", myPlayer.getCharacterClass());
        }

        @Test
        @DisplayName("createGameObject() for Wall with correct parameters")
        void testCreateWall() {
            GameObject myObj = GameObjectFactory.createGameObject(
                    GameObjectFactory.TYPE_WALL, X, Y, WIDTH, HEIGHT, 1, 2);
            assertNotNull(myObj);
            assertInstanceOf(Wall.class, myObj);
        }

        @Test
        @DisplayName("createGameObject() for Wall with invalid parameters should throw exception")
        void testCreateWallWithInvalidParams() {
            assertThrows(IllegalArgumentException.class, () -> GameObjectFactory.createGameObject(
                    GameObjectFactory.TYPE_WALL, X, Y, WIDTH, HEIGHT, "invalid", 1));
            assertThrows(IllegalArgumentException.class, () -> GameObjectFactory.createGameObject(
                    GameObjectFactory.TYPE_WALL, X, Y, WIDTH, HEIGHT, 1));
        }

        @Test
        @DisplayName("createGameObject() for Floor with correct parameters")
        void testCreateFloor() {
            GameObject myObj = GameObjectFactory.createGameObject(
                    GameObjectFactory.TYPE_FLOOR, X, Y, WIDTH, HEIGHT, 1, 2);
            assertNotNull(myObj);
            assertInstanceOf(Floor.class, myObj);
        }

        @Test
        @DisplayName("createGameObject() for Door with correct parameters")
        void testCreateDoor() {
            GameObject myObj = GameObjectFactory.createGameObject(
                    GameObjectFactory.TYPE_DOOR, X, Y, WIDTH, HEIGHT, 5, Door.NORTH);
            assertNotNull(myObj);
            assertInstanceOf(Door.class, myObj);
            Door myDoor = (Door) myObj;
            assertEquals(5, myDoor.getTargetRoomId());
            assertEquals(Door.NORTH, myDoor.getDirection());
        }

        @Test
        @DisplayName("createGameObject() for Door with invalid parameters should throw exception")
        void testCreateDoorWithInvalidParams() {
            assertThrows(IllegalArgumentException.class, () -> GameObjectFactory.createGameObject(
                    GameObjectFactory.TYPE_DOOR, X, Y, WIDTH, HEIGHT, 5, "invalid"));
            assertThrows(IllegalArgumentException.class, () -> GameObjectFactory.createGameObject(
                    GameObjectFactory.TYPE_DOOR, X, Y, WIDTH, HEIGHT, 5));
        }

        @Test
        @DisplayName("createGameObject() for simple asset types")
        void testCreateSimpleAssets() {
            assertInstanceOf(Pillar.class, GameObjectFactory.createGameObject(GameObjectFactory.TYPE_PILLAR, X, Y, WIDTH, HEIGHT));
            assertInstanceOf(Bomb.class, GameObjectFactory.createGameObject(GameObjectFactory.TYPE_BOMB, X, Y, WIDTH, HEIGHT));
            assertInstanceOf(Trap.class, GameObjectFactory.createGameObject(GameObjectFactory.TYPE_TRAP, X, Y, WIDTH, HEIGHT));
            assertInstanceOf(Chest.class, GameObjectFactory.createGameObject(GameObjectFactory.TYPE_CHEST, X, Y, WIDTH, HEIGHT));
            assertInstanceOf(BreakableWall.class, GameObjectFactory.createGameObject(GameObjectFactory.TYPE_BREAKABLE_WALL, X, Y, WIDTH, HEIGHT));
            assertInstanceOf(Exit.class, GameObjectFactory.createGameObject(GameObjectFactory.TYPE_EXIT, X, Y, WIDTH, HEIGHT));
        }

        @Test
        @DisplayName("createGameObject() for unknown type should throw exception")
        void testCreateUnknownType() {
            assertThrows(IllegalArgumentException.class, () -> GameObjectFactory.createGameObject(
                    "unknown_type", X, Y, WIDTH, HEIGHT));
        }
    }

    @Nested
    @DisplayName("PotionFactory Tests")
    class PotionFactoryTests {
        @Test
        @DisplayName("createPotion() for Healing Potion with correct parameters")
        void testCreateHealingPotion() {
            Potion myPotion = PotionFactory.createPotion(
                    PotionFactory.TYPE_HEALING, X, Y, WIDTH, HEIGHT, 50);
            assertNotNull(myPotion);
            assertInstanceOf(HealthPotion.class, myPotion);
        }

        @Test
        @DisplayName("createPotion() for Healing Potion with invalid parameters should throw exception")
        void testCreateHealingPotionInvalidParams() {
            assertThrows(IllegalArgumentException.class, () -> PotionFactory.createPotion(
                    PotionFactory.TYPE_HEALING, X, Y, WIDTH, HEIGHT, "invalid"));
        }

        @Test
        @DisplayName("createPotion() for Poison Potion with correct parameters")
        void testCreatePoisonPotion() {
            Potion myPotion = PotionFactory.createPotion(
                    PotionFactory.TYPE_POISON, X, Y, WIDTH, HEIGHT, 300);
            assertNotNull(myPotion);
            assertInstanceOf(PoisonPotion.class, myPotion);
        }

        @Test
        @DisplayName("createPotion() for Poison Potion with invalid parameters should throw exception")
        void testCreatePoisonPotionInvalidParams() {
            assertThrows(IllegalArgumentException.class, () -> PotionFactory.createPotion(
                    PotionFactory.TYPE_POISON, X, Y, WIDTH, HEIGHT, "invalid"));
        }

        @Test
        @DisplayName("createPotion() for Speed Potion with correct parameters")
        void testCreateSpeedPotion() {
            Potion myPotion = PotionFactory.createPotion(
                    PotionFactory.TYPE_SPEED, X, Y, WIDTH, HEIGHT, 600, 1.5);
            assertNotNull(myPotion);
            assertInstanceOf(SpeedPotion.class, myPotion);
        }

        @Test
        @DisplayName("createPotion() for Speed Potion with invalid parameters should throw exception")
        void testCreateSpeedPotionInvalidParams() {
            assertThrows(IllegalArgumentException.class, () -> PotionFactory.createPotion(
                    PotionFactory.TYPE_SPEED, X, Y, WIDTH, HEIGHT, "invalid", 1.5));
            assertThrows(IllegalArgumentException.class, () -> PotionFactory.createPotion(
                    PotionFactory.TYPE_SPEED, X, Y, WIDTH, HEIGHT, 600));
        }

        @Test
        @DisplayName("createPotion() for Vision Potion with correct parameters")
        void testCreateVisionPotion() {
            Potion myPotion = PotionFactory.createPotion(
                    PotionFactory.TYPE_VISION, X, Y, WIDTH, HEIGHT, 600, 1.5);
            assertNotNull(myPotion);
            assertInstanceOf(VisionPotion.class, myPotion);
        }

        @Test
        @DisplayName("createPotion() for Mystery Potion")
        void testCreateMysteryPotion() {
            Potion myPotion = PotionFactory.createPotion(
                    PotionFactory.TYPE_MYSTERY, X, Y, WIDTH, HEIGHT);
            assertNotNull(myPotion);
            assertInstanceOf(MysteryPotion.class, myPotion);
        }

        @Test
        @DisplayName("createPotion() for unknown type should throw exception")
        void testCreateUnknownType() {
            assertThrows(IllegalArgumentException.class, () -> PotionFactory.createPotion(
                    "unknown_potion", X, Y, WIDTH, HEIGHT));
        }

        @Test
        @DisplayName("createRandomPotion() returns a valid potion type")
        void testCreateRandomPotion() {
            Potion myPotion = PotionFactory.createRandomPotion(X, Y, WIDTH, HEIGHT);
            assertNotNull(myPotion, "Randomly created potion should not be null.");
            assertTrue(myPotion instanceof HealthPotion ||
                            myPotion instanceof PoisonPotion ||
                            myPotion instanceof SpeedPotion ||
                            myPotion instanceof VisionPotion ||
                            myPotion instanceof MysteryPotion,
                    "Random potion should be a known type.");
        }
    }
}
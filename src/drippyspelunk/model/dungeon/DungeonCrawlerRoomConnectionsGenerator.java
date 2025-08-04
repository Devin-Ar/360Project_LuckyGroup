package drippyspelunk.model.dungeon;

import drippyspelunk.model.dungeon.factory.GameObjectFactory;
import drippyspelunk.model.dungeon.factory.PotionFactory;

import java.util.HashMap;
import java.util.Map;

/**
 * Temporary generator class for testing.
 *
 * @author Devin Arroyo
 * @author Mark Malyshev
 * @version 1.3
 */
public class DungeonCrawlerRoomConnectionsGenerator {

    public Map<Integer, Room> createDungeonFromGrid(int[][] theGrid) {
        Map<Integer, Room> rooms = new HashMap<>();

        // Interior
        // size of grid should be at least 6x6
        for (int i = 0; i < theGrid.length; i = i + 2) {
            for (int j = 0; j < theGrid[i].length; j = j + 2) {

                if (theGrid[i][j] >= 2) {

                    int roomID = i * theGrid.length + j;
                    String roomName = String.valueOf(roomID);
                    Room temp_room = new Room(roomID, roomName);

                    if (theGrid[i][j] == 8) {
                        temp_room.addObject(GameObjectFactory.createGameObject(
                                GameObjectFactory.TYPE_ENEMY,
                                Room.TILE_SIZE * 5,
                                Room.TILE_SIZE * 5,
                                32,
                                32,
                                "Impostor"));
                    } else if (theGrid[i][j] == 7) {
                        temp_room.addObject(GameObjectFactory.createGameObject(
                                GameObjectFactory.TYPE_BOMB,
                                Room.TILE_SIZE * 6,
                                Room.TILE_SIZE * 5,
                                32,
                                32));
                    } else if (theGrid[i][j] == 11) {  //NOT INTEGRATED YET, WILL DO THIS LATER
                        temp_room.addObject(GameObjectFactory.createGameObject(
                                GameObjectFactory.TYPE_BREAKABLE_WALL,
                                Room.TILE_SIZE * 5,
                                Room.TILE_SIZE * 6,
                                32,
                                32));
                    } else if (theGrid[i][j] == 12) { //NOT INTEGRATED YET, WILL DO THIS LATER
                        temp_room.addObject(GameObjectFactory.createGameObject(
                                GameObjectFactory.TYPE_CHEST,
                                Room.TILE_SIZE * 6,
                                Room.TILE_SIZE * 6,
                                32,
                                32));
                    } else if (theGrid[i][j] == 5) {
                        temp_room.addObject(GameObjectFactory.createGameObject(
                                GameObjectFactory.TYPE_TRAP,
                                Room.TILE_SIZE * 7,
                                Room.TILE_SIZE * 5,
                                32*4,
                                32*4));
                    } else if (theGrid[i][j] == 6) {
                        temp_room.addObject(PotionFactory.createPotion(
                                PotionFactory.TYPE_HEALING,
                                Room.TILE_SIZE * 7,
                                Room.TILE_SIZE * 6,
                                32,
                                32,
                                0));
                    } else if (theGrid[i][j] == 4) {
                        temp_room.addObject(GameObjectFactory.createGameObject(
                                GameObjectFactory.TYPE_PILLAR,
                                Room.TILE_SIZE * 8,
                                Room.TILE_SIZE * 8,
                                32,
                                32));
                    }


                    // add all 4 doors
                    //check these directions
                    if (i + 2 <= theGrid.length) {
                        if (theGrid[i + 1][j] == 1) { //North
                            temp_room.addDoor(1, (i + 2) * theGrid.length + j);
                        }
                    }
                    if (j + 2 <= theGrid[i].length) {
                        if (theGrid[i][j + 1] == 1) { //East
                            temp_room.addDoor(2, (i) * theGrid.length + j + 2);
                        }
                    }
                    if (i - 2 >= 0) {
                        if (theGrid[i - 1][j] == 1) { //South
                            temp_room.addDoor(0, (i - 2) * theGrid.length + j);
                        }
                    }
                    if (j - 2 >= 0) {
                        if (theGrid[i][j - 1] == 1) { //West
                            temp_room.addDoor(3, (i) * theGrid.length + j - 2);
                        }
                    }
                    rooms.put(roomID, temp_room);
                }
            }
        }
        return rooms;
    }

}
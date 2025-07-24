package drippyspelunk.model.dungeon;

import drippyspelunk.model.dungeon.factory.GameObjectFactory;
import drippyspelunk.model.dungeon.entity.asset.Door;
import drippyspelunk.model.dungeon.factory.PotionFactory;

import java.util.HashMap;
import java.util.Map;

/**
 * Temporary generator class for testing.
 *
 * @author Devin Arroyo
 * @author Mark Malyshev
 * @version 1.2
 */
public class DungeonCrawlerRoomConnectionsGenerator {

    public Map<Integer, Room> createDungeonFromGrid(int[][] Grid){
        Map<Integer, Room> rooms = new HashMap<>();

        // Interior
        // size of grid should be at least 6x6
        for(int i = 0; i< Grid.length;i=i+2){
            for(int j = 0; j< Grid[i].length;j=j+2){

                if(Grid[i][j] >= 2){

                    int roomID = i*Grid.length + j;
                    String roomName = String.valueOf(roomID);
                    Room temp_room = new Room(roomID, roomName);

                    if(Grid[i][j] == 8){
                        temp_room.addObject(GameObjectFactory.createGameObject(
                                GameObjectFactory.TYPE_ENEMY,
                                Room.TILE_SIZE * 5,
                                Room.TILE_SIZE * 5,
                                32,
                                32,
                                "Impostor"));
                        temp_room.addObject(GameObjectFactory.createGameObject(
                                GameObjectFactory.TYPE_BOMB,
                                Room.TILE_SIZE * 6,
                                Room.TILE_SIZE * 5,
                                32,
                                32));
                        temp_room.addObject(GameObjectFactory.createGameObject(
                                GameObjectFactory.TYPE_BREAKABLE_WALL,
                                Room.TILE_SIZE * 5,
                                Room.TILE_SIZE * 6,
                                32,
                                32));
                        temp_room.addObject(GameObjectFactory.createGameObject(
                                GameObjectFactory.TYPE_CHEST,
                                Room.TILE_SIZE * 6,
                                Room.TILE_SIZE * 6,
                                32,
                                32));
                        temp_room.addObject(GameObjectFactory.createGameObject(
                                GameObjectFactory.TYPE_TRAP,
                                Room.TILE_SIZE * 7,
                                Room.TILE_SIZE * 5,
                                32,
                                32));
                        temp_room.addObject(PotionFactory.createPotion(
                                PotionFactory.TYPE_HEALING,
                                Room.TILE_SIZE * 7,
                                Room.TILE_SIZE * 6,
                                32,
                                32,
                                0));
                    }

                    // add all 4 doors
                    //check these directions
                    if(i+2 <= Grid.length) {
                        if (Grid[i + 1][j] == 1) { //North
                            temp_room.addDoor(1, (i + 2) * Grid.length + j);
                        }
                    }
                    if(j+2 <= Grid[i].length) {
                        if (Grid[i][j + 1] == 1) { //East
                            temp_room.addDoor(2, (i) * Grid.length + j + 2);
                        }
                    }
                    if(i-2 >= 0) {
                        if (Grid[i - 1][j] == 1) { //South
                            temp_room.addDoor(0, (i - 2) * Grid.length + j);
                        }
                    }
                    if(j-2 >= 0) {
                        if (Grid[i][j - 1] == 1) { //West
                            temp_room.addDoor(3, (i) * Grid.length + j - 2);
                        }
                    }
                    rooms.put(roomID,temp_room);
                }
            }
        }
        return rooms;
    }

    // The original dungeon generator. Not used anymore but good as reference.
    /*
    public Map<Integer, Room> createDungeon() {
        Map<Integer, Room> rooms = new HashMap<>();

        Room room1 = new Room(1, "Room 1");
        Room room2 = new Room(2, "Room 2");
        Room room3 = new Room(3, "Room 3");
        Room room4 = new Room(4, "Room 4");
        Room room5 = new Room(5, "Room 5");

        // Add doors to connect rooms

        // Room 1 connections
        room1.addDoor(Door.NORTH, 2); // Room 1 -> Room 2
        room1.addDoor(Door.SOUTH, 4); // Room 1 -> Room 4
        room1.addDoor(Door.WEST, 5);  // Room 1 -> Room 5

        // Room 2 connections
        room2.addDoor(Door.SOUTH, 1); // Room 2 -> Room 1
        room2.addDoor(Door.EAST, 3);  // Room 2 -> Room 3

        // Room 3 connections
        room3.addDoor(Door.WEST, 2);  // Room 3 -> Room 2

        // Room 4 connections
        room4.addDoor(Door.NORTH, 1); // Room 4 -> Room 1

        // Room 5 connections
        room5.addDoor(Door.EAST, 1);  // Room 5 -> Room 1

        rooms.put(room1.getId(), room1);
        rooms.put(room2.getId(), room2);
        rooms.put(room3.getId(), room3);
        rooms.put(room4.getId(), room4);
        rooms.put(room5.getId(), room5);

        return rooms;
    }

     */
}
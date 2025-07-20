package drippyspelunk.model.dungeon;

import drippyspelunk.model.dungeon.entity.asset.Door;

import java.util.HashMap;
import java.util.Map;

/**
 * Temporary generator class for testing.
 *
 * @author Devin Arroyo
 * @version 1.0
 */
public class DungeonCrawlerGenerator {

    public Map<Integer, Room> createDungeon() {
        Map<Integer, Room> rooms = new HashMap<>();

        Room room1 = new Room(1, "Room1 ");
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
}
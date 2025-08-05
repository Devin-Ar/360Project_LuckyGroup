package drippyspelunk.model.dungeon;

import drippyspelunk.model.dungeon.factory.GameObjectFactory;
import drippyspelunk.model.dungeon.factory.PotionFactory;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;

/**
 * Temporary generator class for testing.
 *
 * @author Devin Arroyo
 * @author Mark Malyshev
 * @version 1.3
 */
public class DungeonCrawlerRoomConnectionsGenerator {

    private final Random random = new Random();


    public Map<Integer, Room> createDungeonFromGrid(int[][] Grid, int traps, int potions, int bombs, int monsters) {
        Map<Integer, Room> rooms = new HashMap<>();

        // size of grid should be at least 6x6
        for (int i = 0; i < Grid.length; i = i + 2) {
            for (int j = 0; j < Grid[i].length; j = j + 2) {

                if (Grid[i][j] >= 2) {

                    int roomID = i * Grid.length + j;
                    String roomName = String.valueOf(roomID);
                    Room temp_room = new Room(roomID, roomName);

                    if (Grid[i][j] == 11) {  //NOT INTEGRATED YET, WILL DO THIS LATER
                        temp_room.addObject(GameObjectFactory.createGameObject(
                                GameObjectFactory.TYPE_BREAKABLE_WALL,
                                Room.TILE_SIZE * 5,
                                Room.TILE_SIZE * 6,
                                32,
                                32));
                    } else if (Grid[i][j] == 12) { //NOT INTEGRATED YET, WILL DO THIS LATER
                        temp_room.addObject(GameObjectFactory.createGameObject(
                                GameObjectFactory.TYPE_CHEST,
                                Room.TILE_SIZE * 6,
                                Room.TILE_SIZE * 6,
                                32,
                                32));
                    } else if (Grid[i][j] == 4) {
                        temp_room.addObject(GameObjectFactory.createGameObject(
                                GameObjectFactory.TYPE_PILLAR,
                                Room.TILE_SIZE * 8,
                                Room.TILE_SIZE * 8,
                                32,
                                32));
                    }


                    // add all 4 doors
                    //check these directions
                    if (i + 2 <= Grid.length) {
                        if (Grid[i + 1][j] == 1) { //North
                            temp_room.addDoor(1, (i + 2) * Grid.length + j);
                        }
                    }
                    if (j + 2 <= Grid[i].length) {
                        if (Grid[i][j + 1] == 1) { //East
                            temp_room.addDoor(2, (i) * Grid.length + j + 2);
                        }
                    }
                    if (i - 2 >= 0) {
                        if (Grid[i - 1][j] == 1) { //South
                            temp_room.addDoor(0, (i - 2) * Grid.length + j);
                        }
                    }
                    if (j - 2 >= 0) {
                        if (Grid[i][j - 1] == 1) { //West
                            temp_room.addDoor(3, (i) * Grid.length + j - 2);
                        }
                    }
                    rooms.put(roomID, temp_room);
                }
            }
        }

        int[] types = {traps, potions, bombs, monsters};
        int randI;
        int randJ;
        for (int t = 0; t < types.length; t++) {
            for (int r = 0; r < types[t]; r++) {
                do {
                    randI = random.nextInt(Grid.length / 2) * 2;
                    randJ = random.nextInt(Grid.length / 2) * 2;
                } while (Grid[randI][randJ] != 2 && Grid[randI][randJ] != 3 && Grid[randI][randJ] != 4);
//                Grid[randI][randJ] = t + 5;
                int roomID = randI * Grid.length + randJ;
                String roomName = String.valueOf(roomID);
                Room temp_room = rooms.get(roomID);
                System.out.println("Pop type is " + t);
                if (t == 3) {
                    temp_room.addObject(GameObjectFactory.createGameObject(
                            GameObjectFactory.TYPE_ENEMY,
                            Room.TILE_SIZE * (random.nextInt(2,12)),
                            Room.TILE_SIZE * random.nextInt(2,10),
                            32,
                            32,
                            "Impostor"));
                } else if (t == 2) {
                    temp_room.addObject(GameObjectFactory.createGameObject(
                            GameObjectFactory.TYPE_BOMB,
                            Room.TILE_SIZE * random.nextInt(2,12),
                            Room.TILE_SIZE * random.nextInt(2,10),
                            32,
                            32));

                } else if (t == 0) {
                    temp_room.addObject(GameObjectFactory.createGameObject(
                            GameObjectFactory.TYPE_TRAP,
                            Room.TILE_SIZE * random.nextInt(3,5),
                            Room.TILE_SIZE * random.nextInt(3,5),
                            32 * 4,
                            32 * 4));
                } else if (t == 1) {
                    temp_room.addObject(PotionFactory.createPotion(
                            PotionFactory.TYPE_HEALING,
                            Room.TILE_SIZE * random.nextInt(2,12),
                            Room.TILE_SIZE * random.nextInt(3,10),
                            32,
                            32,
                            0));
                }
                rooms.put(roomID, temp_room);
            }
        }

        return rooms;
    }

}
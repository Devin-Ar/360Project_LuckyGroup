package drippyspelunk.controller.config;

import drippyspelunk.model.dungeon.RoomTemplate;
import org.ini4j.Ini;
import org.ini4j.Profile.Section;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * A singleton ConfigManager for loading room templates from an INI file.
 *
 * @author Devin Arroyo
 * @version 1.2
 */
public final class RoomConfigManager {

    private static final File ROOMS_CONFIG_FILE = new File(
            System.getProperty("user.dir") + "/res/layout/rooms.ini");

    private static RoomConfigManager myInstance;
    private final Map<String, RoomTemplate> myRoomTemplates;
    private static final int ROOM_GRID_HEIGHT = 13;
    private static final int ROOM_GRID_WIDTH = 15;

    private RoomConfigManager() {
        this.myRoomTemplates = new HashMap<>();
        try {
            Ini ini = new Ini(ROOMS_CONFIG_FILE);
            parseRoomTemplates(ini);
        } catch (IOException e) {
            System.err.println("Failed to load room templates from file: " + ROOMS_CONFIG_FILE.getPath());
            e.printStackTrace();
        }
    }

    public static synchronized void initialize() {
        if (myInstance == null) {
            myInstance = new RoomConfigManager();
        }
    }

    public static RoomConfigManager getInstance() {
        if (myInstance == null) {
            throw new IllegalStateException("RoomConfigManager has not been initialized.");
        }
        return myInstance;
    }

    private void parseRoomTemplates(final Ini theIni) {
        for (String sectionName : theIni.keySet()) {
            Section section = theIni.get(sectionName);
            int[][] layout = parseLayoutGrid(section);
            int[][] tileset = parseTilesetGrid(section);
            int[][] spawnsGrid = parseSpawnsGrid(section);

            int enemyChance = parseSpawnChance(section, "enemyChance", 50);
            int potionChance = parseSpawnChance(section, "potionChance", 75);
            int chestChance = parseSpawnChance(section, "chestChance", 25);
            int bombChance = parseSpawnChance(section, "bombChance", 25);
            int trapChance = parseSpawnChance(section, "trapChance", 25);
            int pillarChance = parseSpawnChance(section, "pillarChance", 100);
            int breakableWallChance = parseSpawnChance(section, "breakableWallChance", 50);

            myRoomTemplates.put(sectionName, new RoomTemplate(layout, tileset, spawnsGrid, enemyChance, potionChance, chestChance, bombChance, trapChance, pillarChance, breakableWallChance));
        }
    }

    private int parseSpawnChance(final Section theSection, final String theKey, final int theDefault) {
        if (theSection != null) {
            try {
                return Integer.parseInt(theSection.get(theKey));
            } catch (NumberFormatException ignored) {
            }
        }
        return theDefault;
    }

    private int[][] parseLayoutGrid(final Section theSection) {
        int[][] grid = new int[ROOM_GRID_HEIGHT][ROOM_GRID_WIDTH];
        for (int i = 0; i < ROOM_GRID_HEIGHT; i++) {
            String key = "layout" + "-" + i;
            String line = theSection.get(key);
            if (line != null && line.length() == ROOM_GRID_WIDTH) {
                for (int j = 0; j < line.length(); j++) {
                    char charValue = line.charAt(j);
                    int value = switch (charValue) {
                        case 'A' -> 11; // Wall Type 1
                        case 'B' -> 12; // Wall Type 2
                        case 'C' -> 13; // Wall Type 3
                        case 'D' -> 14; // Wall Type 4
                        case 'E' -> 15; // Wall Type 5
                        case 'F' -> 16; // Wall Type 6
                        case 'G' -> 17; // Wall Type 7
                        case 'H' -> 18; // Wall Type 8
                        case 'I' -> 19; // Wall Type 9
                        case 'J' -> 20; // Wall Type 10
                        default -> 0; // Empty space
                    };
                    grid[i][j] = value;
                }
            }
        }
        return grid;
    }

    private int[][] parseTilesetGrid(final Section theSection) {
        int[][] grid = new int[ROOM_GRID_HEIGHT][ROOM_GRID_WIDTH];
        for (int i = 0; i < ROOM_GRID_HEIGHT; i++) {
            String key = "tileset" + "-" + i;
            String line = theSection.get(key);
            if (line != null && line.length() == ROOM_GRID_WIDTH) {
                for (int j = 0; j < line.length(); j++) {
                    char charValue = line.charAt(j);
                    int value = switch (charValue) {
                        case 'a' -> 1; // Floor type 1
                        case 'b' -> 2; // Floor type 2
                        case 'c' -> 3; // Floor type 3
                        case 'd' -> 4; // Floor type 4
                        case 'e' -> 5; // Floor type 5
                        case 'f' -> 6; // Floor type 6
                        case 'g' -> 7; // Floor type 7
                        case 'h' -> 8; // Floor type 8
                        case 'i' -> 9; // Floor type 9
                        case 'j' -> 10; // Floor type 10
                        default -> 0; // Default to empty
                    };
                    grid[i][j] = value;
                }
            }
        }
        return grid;
    }

    private int[][] parseSpawnsGrid(final Section theSection) {
        int[][] grid = new int[ROOM_GRID_HEIGHT][ROOM_GRID_WIDTH];
        for (int i = 0; i < ROOM_GRID_HEIGHT; i++) {
            String key = "spawns" + "-" + i;
            String line = theSection.get(key);
            if (line != null && line.length() == ROOM_GRID_WIDTH) {
                for (int j = 0; j < line.length(); j++) {
                    char charValue = line.charAt(j);
                    int value = switch (charValue) {
                        case 'P' -> 1; // Guaranteed Potion
                        case 'K' -> 2; // Guaranteed Enemy
                        case 'L' -> 3; // Guaranteed Chest
                        case 'p' -> 4; // Random Potion
                        case 'k' -> 5; // Random Enemy
                        case 'l' -> 6; // Random Chest
                        case 'B' -> 7; // Guaranteed Bomb
                        case 'b' -> 8; // Random Bomb
                        case 'T' -> 9; // Guaranteed Trap (random type)
                        case 't' -> 10; // Random Trap (random type)
                        case 'W' -> 11; // Guaranteed Breakable Wall
                        case 'w' -> 12; // Random Breakable Wall
                        case 'I' -> 13; // Guaranteed Pillar
                        case 'i' -> 14; // Random Pillar
                        default -> 0; // Empty space
                    };
                    grid[i][j] = value;
                }
            }
        }
        return grid;
    }

    public RoomTemplate getRoomTemplate(final String theRoomName) {
        return myRoomTemplates.get(theRoomName);
    }
}
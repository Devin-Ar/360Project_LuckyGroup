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
 * @version 1.4
 */
public final class RoomConfigManager {

    private static final File ROOMS_CONFIG_FILE = new File(
            System.getProperty("user.dir") + "/res/layout/rooms.ini");

    private static RoomConfigManager myInstance;
    private final Map<String, RoomTemplate> myRoomTemplates;
    private static final int ROOM_GRID_HEIGHT = 13;
    private static final int ROOM_GRID_WIDTH = 15;
    private static int myDifficulty;


    private RoomConfigManager(int theDifficulty) {
        myDifficulty = theDifficulty;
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
            myInstance = new RoomConfigManager(myDifficulty);
        }
    }

    public static RoomConfigManager getInstance(int theDifficulty) {
        myDifficulty = theDifficulty;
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

            int enemyChance = parseSpawnChance(section, "enemyChance", 50 - (20 * (3 - myDifficulty)));
            int potionChance = parseSpawnChance(section, "potionChance", 75 + (8 * (3 - myDifficulty)) );
            int chestChance = parseSpawnChance(section, "chestChance", 25 + (8 * (3 - myDifficulty)));
            int bombChance = parseSpawnChance(section, "bombChance", 25 + (8 * (3 - myDifficulty)));
            int trapChance = parseSpawnChance(section, "trapChance", 25 - (5 * (3 - myDifficulty)));
            int breakableWallChance = parseSpawnChance(section, "breakableWallChance", 50);

            myRoomTemplates.put(sectionName, new RoomTemplate(layout, tileset, spawnsGrid, enemyChance, potionChance, chestChance, bombChance, trapChance, breakableWallChance));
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
            String key = "layout" + "-" + (char)('A' + i);
            String line = theSection.get(key);
            if (line != null && line.length() == ROOM_GRID_WIDTH) {
                for (int j = 0; j < line.length(); j++) {
                    char charValue = line.charAt(j);
                    grid[i][j] = getWallValueFromChar(charValue);
                }
            }
        }
        return grid;
    }

    private int getWallValueFromChar(final char theChar) {
        int result = 0;
        if (theChar >= 'A' && theChar <= 'U') {
            result =  theChar - 'A' + 11;
        }
        return result;
    }

    private int[][] parseTilesetGrid(final Section theSection) {
        int[][] grid = new int[ROOM_GRID_HEIGHT][ROOM_GRID_WIDTH];
        for (int i = 0; i < ROOM_GRID_HEIGHT; i++) {
            String key = "tileset" + "-" + (char)('A' + i);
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
            String key = "spawns" + "-" + (char)('A' + i);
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
                        case 'X' -> 14; // Guaranteed Exit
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
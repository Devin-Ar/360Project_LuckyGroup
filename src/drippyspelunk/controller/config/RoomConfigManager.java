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
 * @version 1.1
 */
public final class RoomConfigManager {

    private static final File ROOMS_CONFIG_FILE = new File(
            System.getProperty("user.dir") + "/res/layout/rooms.ini");

    private static RoomConfigManager myInstance;
    private final Map<String, RoomTemplate> myRoomTemplates;
    private static final int ROOM_GRID_HEIGHT = 13;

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
            int[][] layout = parseGrid(section, "layout");
            int[][] tileset = parseGrid(section, "tileset");
            myRoomTemplates.put(sectionName, new RoomTemplate(layout, tileset));
        }
    }

    private int[][] parseGrid(final Section theSection, final String theKeyPrefix) {
        int[][] grid = new int[ROOM_GRID_HEIGHT][];
        for (int i = 0; i < ROOM_GRID_HEIGHT; i++) {
            String key = theKeyPrefix + "-" + i;
            String line = theSection.get(key);
            if (line != null) {
                grid[i] = new int[line.length()];
                for (int j = 0; j < line.length(); j++) {
                    grid[i][j] = Character.getNumericValue(line.charAt(j));
                }
            }
        }
        return grid;
    }

    public RoomTemplate getRoomTemplate(final String theRoomName) {
        return myRoomTemplates.get(theRoomName);
    }
}
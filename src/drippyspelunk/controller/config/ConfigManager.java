package drippyspelunk.controller.config;

import org.ini4j.Ini;

import java.io.File;
import java.io.IOException;

/**
 * A singleton ConfigManager that handles INI file operations.
 *
 * @author Devin Arroyo
 * @version 1.0
 */
public final class ConfigManager {

    private static final File MY_CONFIG_FILE = new File(
            System.getProperty("user.dir") + "/res/userdata/config/settings.ini");

    private static ConfigManager myInstance;
    private final Ini myIni;

    private ConfigManager(final Ini theIni) {
        myIni = theIni;
    }

    public static synchronized void initialize() {
        if (myInstance != null) {
            System.out.println("ConfigManager is already initialized.");
            return;
        }

        System.out.println("Attempting to initialize ConfigManager.");

        File parentDir = MY_CONFIG_FILE.getParentFile();
        if (parentDir != null && parentDir.exists()) {
            System.out.println("Parent directory exists. Listing files:");
            File[] files = parentDir.listFiles();
            if (files != null) {
                for (File file : files) {
                    System.out.println("- " + file.getName());
                }
            }
        }

        try {
            if (!MY_CONFIG_FILE.exists()) {
                System.out.println("Config file not found. Creating a new one with default values.");
                if (!createDefaultConfig()) {
                    System.err.println("FATAL: Failed to create default config file. Initialization aborted.");
                    return;
                }
                System.out.println("New config file created.");
            } else {
                System.out.println("Config file found. Loading existing configuration.");
            }
            Ini loadedIni = new Ini(MY_CONFIG_FILE);
            myInstance = new ConfigManager(loadedIni);
            System.out.println("ConfigManager Initialized successfully.");
        } catch (IOException exception) {
            System.err.println("Initialization aborted. Error details: " + exception.getMessage());
        }
    }

    private static boolean createDefaultConfig() {
        boolean mySuccess = false;
        final Ini defaultIni = new Ini();
        defaultIni.put("Scene", "gui_scale", "1");
        defaultIni.put("Scene", "undecorated", "false");
        defaultIni.put("Audio", "music", "0.8f");
        defaultIni.put("Audio", "sfx", "0.8f");
        defaultIni.put("Audio", "ui", "0.8f");
        defaultIni.put("Scene", "difficulty", "1");


        try {
            final File parentDirectory = MY_CONFIG_FILE.getParentFile();
            if (parentDirectory != null && !parentDirectory.exists()) {
                if (parentDirectory.mkdirs()) {
                    defaultIni.store(MY_CONFIG_FILE);
                    mySuccess = true;
                }
            } else {
                defaultIni.store(MY_CONFIG_FILE);
                mySuccess = true;
            }
        } catch (final IOException ignored) {

        }
        return mySuccess;
    }

    public static ConfigManager getInstance() {
        if (myInstance == null) {
            throw new IllegalStateException("ConfigManager has not been initialized.");
        }
        return myInstance;
    }

    public int getInt(final String theSection, final String theKey, final int theDefaultValue) {
        int myValue;
        try {
            myValue = myIni.get(theSection, theKey, int.class);
        } catch (final IllegalArgumentException exception) {
            myValue = theDefaultValue;
        }
        return myValue;
    }

    public boolean getBoolean(final String theSection, final String theKey, final boolean theDefaultValue) {
        boolean myValue;
        try {
            myValue = myIni.get(theSection, theKey, boolean.class);
        } catch (final IllegalArgumentException exception) {
            myValue = theDefaultValue;
        }
        return myValue;
    }

    public float getFloat(final String theSection, final String theKey, final float theDefaultValue) {
        float myValue;
        try {
            myValue = myIni.get(theSection, theKey, float.class);
        } catch (final IllegalArgumentException exception) {
            myValue = theDefaultValue;
        }
        return myValue;
    }

    public void setValue(final String theSection, final String theKey, final String theValue) throws IOException {
        myIni.put(theSection, theKey, theValue);
        saveChanges();
    }

    private void saveChanges() throws IOException {
        myIni.store();
    }
}
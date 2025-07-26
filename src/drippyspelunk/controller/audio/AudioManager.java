package drippyspelunk.controller.audio;

import drippyspelunk.controller.states.GameState;

/**
 * Centralized audio management system for the dungeon crawler game.
 * Handles background music, sound effects, and UI sounds.
 *
 * @author David Norman
 * @version 1.1
 */
public class AudioManager {
    private static AudioPlayer theCurrentMusic;
    private static GameState theCurrentState;

    // Audio file paths - adjust these to match your project structure
    private static final String AUDIO_PATH = "assets/audio/";
    private static final String MUSIC_PATH = AUDIO_PATH + "music/";
    private static final String SFX_PATH = AUDIO_PATH + "sfx/";
    private static final String UI_PATH = AUDIO_PATH + "ui/";

    // Music files
    private static final String TITLE_MUSIC = MUSIC_PATH + "title_theme.wav";
    private static final String DUNGEON_MUSIC = MUSIC_PATH + "dungeon_ambient.wav";
    private static final String VICTORY_MUSIC = MUSIC_PATH + "victory.wav";
    private static final String GAME_OVER_MUSIC = MUSIC_PATH + "game_over.wav";

    // Sound effect files
    private static final String FOOTSTEP_SFX = SFX_PATH + "footstep.wav";
    private static final String BOMB_EXPLOSION_SFX = SFX_PATH + "bomb_explosion.wav";
    private static final String POTION_CONSUME_SFX = SFX_PATH + "potion_drink.wav";
    private static final String DOOR_OPEN_SFX = SFX_PATH + "door_open.wav";
    private static final String TREASURE_SFX = SFX_PATH + "treasure_pickup.wav";
    private static final String PILLAR_FOUND_SFX = SFX_PATH + "pillar_found.wav";

    // UI sound file
    private static final String MENU_SELECT_SFX = UI_PATH + "menu_select.wav";

    /**
     * Initialize the audio system and preload music
     */
    public static void initialize() {
        System.out.println("Initializing Audio Manager...");

        // Preload all music tracks
        AudioPlayer.preloadMusic("title", TITLE_MUSIC);
        AudioPlayer.preloadMusic("dungeon", DUNGEON_MUSIC);
        AudioPlayer.preloadMusic("victory", VICTORY_MUSIC);
        AudioPlayer.preloadMusic("gameOver", GAME_OVER_MUSIC);

        System.out.println("Audio Manager initialized successfully!");
    }

    /**
     * Play background music for the specified game state
     */
    public static void playMusicForState(GameState theState) {
        // Stop current music if playing
        if (theCurrentMusic != null) {
            theCurrentMusic.stop();
        }

        theCurrentState = theState;

        switch (theState) {
            case TITLE_SCREEN:
                theCurrentMusic = AudioPlayer.getMusicPlayer("title");
                break;
            case GAMEPLAY:
                theCurrentMusic = AudioPlayer.getMusicPlayer("dungeon");
                break;
            case VICTORY:
                theCurrentMusic = AudioPlayer.getMusicPlayer("victory");
                break;
            case GAME_OVER:
                theCurrentMusic = AudioPlayer.getMusicPlayer("gameOver");
                break;
            case PAUSE_MENU:
                // Keep current music but lower volume or pause
                if (theCurrentMusic != null) {
                    theCurrentMusic.setVolume(0.3f);
                }
                return; // Don't start new music
            default:
                System.out.println("No music defined for state: " + theState);
                return;
        }

        if (theCurrentMusic != null) {
            theCurrentMusic.playLoop();
        }
    }

    /**
     * Resume music after pause menu
     */
    public static void resumeMusic() {
        if (theCurrentMusic != null) {
            theCurrentMusic.setVolume(0.6f); // Restore normal volume
        }
    }

    /**
     * Stop all music
     */
    public static void stopMusic() {
        if (theCurrentMusic != null) {
            theCurrentMusic.stop();
            theCurrentMusic = null;
        }
    }

    // Sound Effect Methods
    public static void playFootstep() {
        AudioPlayer.playSoundEffect(FOOTSTEP_SFX, 0.9f);
    }
    public static void playBombExplosion() {
        AudioPlayer.playSoundEffect(BOMB_EXPLOSION_SFX, 0.9f);
    }
    public static void playPotionConsume() {
        AudioPlayer.playSoundEffect(POTION_CONSUME_SFX, 0.7f);
    }
    public static void playDoorOpen() {
        AudioPlayer.playSoundEffect(DOOR_OPEN_SFX, 0.8f);
    }
    public static void playTreasurePickup() {
        AudioPlayer.playSoundEffect(TREASURE_SFX, 0.8f);
    }
    public static void playPillarFound() {
        AudioPlayer.playSoundEffect(PILLAR_FOUND_SFX, 0.9f);
    }

    // UI Sound Method
    public static void playMenuSelect() {
        AudioPlayer.playSoundEffect(MENU_SELECT_SFX, 0.7f);
    }


    /**
     * Set master music volume (0.0 to 1.0)
     */
    public static void setMusicVolume(float volume) {
        if (theCurrentMusic != null) {
            theCurrentMusic.setVolume(volume);
        }
    }

    /**
     * Get current game state
     */
    public static GameState getCurrentState() {
        return theCurrentState;
    }

    /**
     * Cleanup all audio resources
     */
    public static void cleanup() {
        stopMusic();
        AudioPlayer.cleanupSoundEffects();
        AudioPlayer.cleanupMusicPlayers();
        System.out.println("Audio Manager cleaned up successfully!");
    }
}
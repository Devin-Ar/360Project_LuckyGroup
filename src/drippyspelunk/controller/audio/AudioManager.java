package drippyspelunk.controller.audio;

import drippyspelunk.controller.states.GameState;

import java.util.HashMap;
import java.util.Map;

/**
 * Manages all audio for the application.
 *
 * @author David Norman
 * @author Devin Arroyo
 * @version 2.0
 */
public class AudioManager {

    private static final String SFX_PATH = "audio/sfx/";
    private static final String MUSIC_PATH = "audio/music/";
    private static final Map<String, AudioPlayer> myActiveLoopingSFX = new HashMap<>();
    private static final String SFX_FOOTSTEP_ID = "footstep";
    private static final String SFX_FOOTSTEP_PATH = SFX_PATH + "footstep.wav";
    private static final float DEFAULT_LOOPING_SFX_VOLUME = 1.0f;

    // Private issues, maybe new params?
    static final float DEFAULT_MUSIC_VOLUME = 0.8f;
    static final float DEFAULT_SFX_VOLUME = 1.0f;

    private static AudioPlayer myCurrentMusic;
    private static GameState myCurrentState;
    private static GameState myPreviousMusicState = null;

    /**
     * Initializes the AudioManager, preloading all necessary audio files.
     */
    public static void initialize() {

        AudioPlayer.preloadMusic("title", MUSIC_PATH + "title_theme.wav");
        AudioPlayer.preloadMusic("dungeon", MUSIC_PATH + "dungeon_ambient.wav");
        AudioPlayer.preloadMusic("victory", MUSIC_PATH + "victory.wav");
        AudioPlayer.preloadMusic("gameOver", MUSIC_PATH + "gameover.wav");

        System.out.println("AudioManager initialized.");
    }

    /**
     * Play background music for the specified game state
     */
    public static void playMusicForState(GameState theState) {
        if (theState == GameState.PAUSE_MENU) {
            if (myCurrentState != GameState.PAUSE_MENU) {
                myPreviousMusicState = myCurrentState;
            }
            if (myCurrentMusic != null) {
                myCurrentMusic.setVolume(0.3f);
            }
            stopAllLoopingSFX();
            myCurrentState = theState;
        }

        if (myCurrentState == GameState.PAUSE_MENU && theState == myPreviousMusicState) {
            resumeMusic();
            myCurrentState = theState;
        }

        if (myCurrentState == theState && myCurrentMusic != null && myCurrentMusic.isPlaying() && theState != GameState.PAUSE_MENU) {
            return;
        }

        if (myCurrentMusic != null) {
            myCurrentMusic.stop();
        }

        myCurrentState = theState;

        switch (theState) {
            case TITLE_SCREEN:
                myCurrentMusic = AudioPlayer.getMusicPlayer("title");
                break;
            case GAMEPLAY:
                myCurrentMusic = AudioPlayer.getMusicPlayer("dungeon");
                break;
            case VICTORY:
                myCurrentMusic = AudioPlayer.getMusicPlayer("victory");
                break;
            case GAME_OVER:
                myCurrentMusic = AudioPlayer.getMusicPlayer("gameOver");
                break;
            default:
                System.out.println("No music defined for state: " + theState);
                myCurrentMusic = null;
                return;
        }

        if (myCurrentMusic != null) {
            myCurrentMusic.playLoop();
            myCurrentMusic.setVolume(DEFAULT_MUSIC_VOLUME);
        }
    }

    /**
     * Resumes music after pause menu or when unpausing.
     */
    public static void resumeMusic() {
        if (myCurrentMusic != null) {
            myCurrentMusic.setVolume(DEFAULT_MUSIC_VOLUME);
            if (!myCurrentMusic.isPlaying()) {
                myCurrentMusic.playLoop();
            }
        }
    }

    /**
     * Stops the current background music.
     */
    public static void stopMusic() {
        if (myCurrentMusic != null) {
            myCurrentMusic.stop();
            myCurrentMusic = null;
        }
        myCurrentState = null;
    }

    /**
     * Plays a non-looping sound effect
     *
     * @param theFilepath The full path to the sfx file.
     * @param theVolume The desired volume of the sfx.
     */
    public static void playSoundEffect(String theFilepath, float theVolume) {
        AudioPlayer sfxPlayer = new AudioPlayer(theFilepath);
        sfxPlayer.setVolume(theVolume);
        sfxPlayer.play();
    }

    /**
     * Plays a looping sound effect
     *
     * @param theSfxId An identifier for a looping sound effect.
     * @param theSfxPath The full path to the sfx file.
     * @param theVolume The desired volume of the sfx.
     */
    public static void startLoopingSFX(String theSfxId, String theSfxPath, float theVolume) {
        if (myActiveLoopingSFX.containsKey(theSfxId)) {
            AudioPlayer player = myActiveLoopingSFX.get(theSfxId);
            if (!player.isPlaying()) {
                player.playLoop();
                player.setVolume(theVolume);
            }
            return;
        }
        AudioPlayer player = new AudioPlayer(theSfxPath);
        player.setVolume(theVolume);
        player.playLoop();
        myActiveLoopingSFX.put(theSfxId, player);
    }


    /**
     * Stops a specific looping sound effect.
     *
     * @param theSfxId The identifier for the looping sound effect to stop.
     */
    public static void stopLoopingSFX(String theSfxId) {
        AudioPlayer player = myActiveLoopingSFX.get(theSfxId);
        if (player != null) {
            player.stop();
            player.dispose();
            myActiveLoopingSFX.remove(theSfxId);
        }
    }


    /**
     * Starts the footstep looping sound effect with default volume.
     */
    public static void startFootsteps() {
        startLoopingSFX(SFX_FOOTSTEP_ID, SFX_FOOTSTEP_PATH, DEFAULT_LOOPING_SFX_VOLUME);
    }

    /**
     * Stops the footstep looping sound effect.
     */
    public static void stopFootsteps() {
        stopLoopingSFX(SFX_FOOTSTEP_ID);
    }

    /**
     * Stops all currently active looping sound effects.
     * Useful for pausing the game or changing scenes.
     */
    public static void stopAllLoopingSFX() {
        for (String sfxId : new java.util.ArrayList<>(myActiveLoopingSFX.keySet())) {
            stopLoopingSFX(sfxId);
        }
    }
}
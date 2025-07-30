package drippyspelunk.controller.audio;

import javax.sound.sampled.*;
// import java.io.File; // REMOVE THIS IMPORT IF YOU HAVE IT, to prevent accidental File usage
import java.io.IOException;
import java.io.InputStream; // MAKE SURE THIS IS IMPORTED
import java.util.HashMap;
import java.util.Map;

/**
 * AudioPlayer class with volume control and looping capabilities.
 *
 * @author David Norman
 * @version 1.0
 */
public class AudioPlayer {
    private Clip myClip;
    private FloatControl myVolumeControl;
    private static final Map<String, Clip> mySoundEffects = new HashMap<>();
    private static final Map<String, AudioPlayer> myMusicPlayers = new HashMap<>();
    private boolean isLooping = false;

    // Default volume levels (0.0 to 1.0)
    private static final float DEFAULT_MUSIC_VOLUME = 0.7f;
    private static final float DEFAULT_SFX_VOLUME = 0.8f;

    public AudioPlayer(String theFilepath) {
        // This is the primary constructor used for both music and SFX (via preloadMusic)
        try {
            // 1. Get the InputStream from the ClassLoader
            // Using getClass().getClassLoader() is generally safe for resources bundled with your application.
            InputStream audioStreamInput = getClass().getClassLoader().getResourceAsStream(theFilepath);

            if (audioStreamInput == null) {
                // If the resource is not found on the classpath, throw an IOException.
                // This will be caught by the calling code (e.g., AudioManager.initialize)
                // and should give a more informative error than FileNotFoundException from a non-existent File.
                throw new IOException("Resource not found on classpath: " + theFilepath);
            }

            // 2. Pass the InputStream to AudioSystem.getAudioInputStream()
            AudioInputStream audioStream = AudioSystem.getAudioInputStream(audioStreamInput);
            myClip = AudioSystem.getClip();
            myClip.open(audioStream);

            // Get volume control if available
            if (myClip.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
                myVolumeControl = (FloatControl) myClip.getControl(FloatControl.Type.MASTER_GAIN);
            }

        } catch (UnsupportedAudioFileException | IOException | LineUnavailableException e) {
            System.err.println("Error loading audio file: " + theFilepath);
            // It's good practice to rethrow as a RuntimeException for critical failures like this
            // so that the program doesn't continue assuming audio is loaded.
            throw new RuntimeException("Failed to initialize AudioPlayer for: " + theFilepath, e);
        }
    }

    /**
     * Play the audio clip once
     */
    public void play() {
        if (myClip != null) {
            myClip.setFramePosition(0);
            myClip.start();
        }
    }

    /**
     * Play the audio clip in a continuous loop
     */
    public void playLoop() {
        if (myClip != null) {
            myClip.setFramePosition(0);
            myClip.loop(Clip.LOOP_CONTINUOUSLY);
            isLooping = true;
        }
    }

    /**
     * Stop the audio clip
     */
    public void stop() {
        if (myClip != null && myClip.isRunning()) {
            myClip.stop();
            isLooping = false;
        }
    }

    /**
     * Set volume (0.0 to 1.0)
     */
    public void setVolume(float volume) {
        if (myVolumeControl != null) {
            float min = myVolumeControl.getMinimum();
            float max = myVolumeControl.getMaximum();
            float gain = min + (max - min) * volume;
            myVolumeControl.setValue(gain);
        }
    }

    /**
     * Check if the clip is currently playing
     */
    public boolean isPlaying() {
        return myClip != null && myClip.isRunning();
    }

    /**
     * Static method to preload and cache music players
     */
    public static void preloadMusic(String theIdentifier, String theFilepath) {
        try {
            // This will call the constructor above, which now uses ClassLoader
            AudioPlayer player = new AudioPlayer(theFilepath);
            player.setVolume(DEFAULT_MUSIC_VOLUME);
            myMusicPlayers.put(theIdentifier, player);
        } catch (RuntimeException e) {
            // Catch the RuntimeException thrown by the constructor
            System.err.println("Failed to preload music '" + theIdentifier + "': " + e.getMessage());
            // Optionally, you might want to handle this more gracefully, e.g.,
            // by setting a flag that music is unavailable, or using a "silent" AudioPlayer.
        }
    }

    /**
     * Get a preloaded music player
     */
    public static AudioPlayer getMusicPlayer(String theIdentifier) {
        return myMusicPlayers.get(theIdentifier);
    }

    /**
     * Static helper method to play quick sound effects
     */
    public static void playSoundEffect(String theFilepath) {
        playSoundEffect(theFilepath, DEFAULT_SFX_VOLUME);
    }

    /**
     * Static helper method to play sound effects with custom volume
     */
    public static void playSoundEffect(String theFilepath, float theVolume) {
        try {
            // Check if we already have this sound effect loaded
            Clip effectClip = mySoundEffects.get(theFilepath);

            if (effectClip == null || !effectClip.isOpen()) {
                // 3. For sound effects, also use ClassLoader and InputStream
                InputStream streamInput = AudioPlayer.class.getClassLoader().getResourceAsStream(theFilepath);
                if (streamInput == null) {
                    throw new IOException("Sound effect resource not found on classpath: " + theFilepath);
                }
                AudioInputStream stream = AudioSystem.getAudioInputStream(streamInput);
                effectClip = AudioSystem.getClip();
                effectClip.open(stream);
                mySoundEffects.put(theFilepath, effectClip);
            }

            // Set volume if control is available
            if (effectClip.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
                FloatControl gainControl = (FloatControl) effectClip.getControl(FloatControl.Type.MASTER_GAIN);
                float min = gainControl.getMinimum();
                float max = gainControl.getMaximum();
                float gain = min + (max - min) * theVolume;
                gainControl.setValue(gain);
            }

            // Always reset frame position for short effects
            effectClip.setFramePosition(0);
            effectClip.start();

        } catch (Exception e) {
            System.err.println("Error playing sound effect: " + theFilepath);
            e.printStackTrace(); // Keep stack trace for SFX, as it might not be a critical error for the app
        }
    }

    /**
     * Cleanup method to dispose of resources
     */
    public void dispose() {
        if (myClip != null) {
            myClip.close();
        }
    }

    /**
     * Static method to clean up all sound effects
     */
    public static void cleanupSoundEffects() {
        for (Clip clip : mySoundEffects.values()) {
            if (clip != null) {
                clip.close();
            }
        }
        mySoundEffects.clear();
    }

    /**
     * Static method to clean up all music players
     */
    public static void cleanupMusicPlayers() {
        for (AudioPlayer player : myMusicPlayers.values()) {
            if (player != null) {
                player.dispose();
            }
        }
        myMusicPlayers.clear();
    }
}
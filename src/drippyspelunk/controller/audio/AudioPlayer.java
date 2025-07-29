package drippyspelunk.controller.audio;

import javax.sound.sampled.*;
import java.io.File;
import java.io.IOException;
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
        try {
            AudioInputStream audioStream = AudioSystem.getAudioInputStream(new File(theFilepath));
            myClip = AudioSystem.getClip();
            myClip.open(audioStream);

            // Get volume control if available
            if (myClip.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
                myVolumeControl = (FloatControl) myClip.getControl(FloatControl.Type.MASTER_GAIN);
            }

        } catch (UnsupportedAudioFileException | IOException | LineUnavailableException e) {
            System.err.println("Error loading audio file: " + theFilepath);
            e.printStackTrace();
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
        AudioPlayer player = new AudioPlayer(theFilepath);
        player.setVolume(DEFAULT_MUSIC_VOLUME);
        myMusicPlayers.put(theIdentifier, player);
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
                AudioInputStream stream = AudioSystem.getAudioInputStream(new File(theFilepath));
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

            effectClip.setFramePosition(0);
            effectClip.start();

        } catch (Exception e) {
            System.err.println("Error playing sound effect: " + theFilepath);
            e.printStackTrace();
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
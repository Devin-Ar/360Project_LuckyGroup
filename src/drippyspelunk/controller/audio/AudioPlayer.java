package drippyspelunk.controller.audio;

import javax.sound.sampled.*;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

/**
 * AudioPlayer class with volume control and looping capabilities.
 *
 * @author David Norman
 * @author Devin Arroyo
 * @version 1.3
 */
public class AudioPlayer {

    private static final Map<String, AudioPlayer> myMusicPlayers = new HashMap<>();
    private final Clip myClip;
    private final FloatControl myVolumeControl;

    public AudioPlayer(final String theFilepath) {
        try {
            final InputStream audioStreamInput = getClass().getClassLoader().getResourceAsStream(theFilepath);

            if (audioStreamInput == null) {
                throw new IOException("Resource not found on classpath: " + theFilepath);
            }

            final AudioInputStream audioStream = AudioSystem.getAudioInputStream(audioStreamInput);
            myClip = AudioSystem.getClip();
            myClip.open(audioStream);

            if (myClip.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
                myVolumeControl = (FloatControl) myClip.getControl(FloatControl.Type.MASTER_GAIN);
            } else {
                myVolumeControl = null;
            }

        } catch (final UnsupportedAudioFileException | IOException | LineUnavailableException exception) {
            System.err.println("Error loading audio file: " + theFilepath);
            throw new RuntimeException("Failed to initialize AudioPlayer for: " + theFilepath, exception);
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
     * Play the audio clip in a continuous loop.
     */
    public void playLoop() {
        if (myClip != null) {
            myClip.setFramePosition(0);
            myClip.loop(Clip.LOOP_CONTINUOUSLY);
        }
    }

    /**
     * Stop the audio clip.
     */
    public void stop() {
        if (myClip != null && myClip.isRunning()) {
            myClip.stop();
        }
    }

    /**
     * Set volume (0.0 to 1.0)
     */
    public void setVolume(final float theVolume) {
        if (myVolumeControl != null) {
            final float min = myVolumeControl.getMinimum();
            final float max = myVolumeControl.getMaximum();
            final float gain = min + (max - min) * theVolume;
            myVolumeControl.setValue(gain);
        }
    }

    /**
     * Check if the clip is currently playing
     */
    public boolean isPlaying() {
        boolean playing = false;
        if (myClip != null) {
            playing = myClip.isRunning();
        }
        return playing;
    }

    /**
     * Static method to preload and cache music players
     */
    public static void preloadMusic(final String theIdentifier, final String theFilepath) {
        try {
            final AudioPlayer player = new AudioPlayer(theFilepath);
            player.setVolume(AudioManager.getDefaultVolume());
            myMusicPlayers.put(theIdentifier, player);
        } catch (final RuntimeException exception) {
            exception.printStackTrace();
        }
    }

    /**
     * Get a preloaded music player
     */
    public static AudioPlayer getMusicPlayer(final String theIdentifier) {
        return myMusicPlayers.get(theIdentifier);
    }

    /**
     * Static helper method to play quick sound effects
     */
    public static void playSoundEffect(final String theFilepath, final float theVolume) {
        try {
            final InputStream streamInput = AudioPlayer.class.getClassLoader().getResourceAsStream(theFilepath);
            if (streamInput == null) {
                throw new IOException("Sound effect resource not found on classpath: " + theFilepath);
            }
            final AudioInputStream stream = AudioSystem.getAudioInputStream(streamInput);
            final Clip effectClip = AudioSystem.getClip();
            effectClip.open(stream);

            if (effectClip.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
                final FloatControl gainControl = (FloatControl) effectClip.getControl(FloatControl.Type.MASTER_GAIN);
                final float min = gainControl.getMinimum();
                final float max = gainControl.getMaximum();
                final float gain = min + (max - min) * theVolume;
                gainControl.setValue(gain);
            }

            effectClip.addLineListener(event -> {
                if (event.getType() == LineEvent.Type.STOP) {
                    event.getLine().close();
                }
            });

            effectClip.setFramePosition(0);
            effectClip.start();

        } catch (final Exception exception) {
            exception.printStackTrace();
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
     * Static method to clean up all music players
     */
    public static void cleanupMusicPlayers() {
        for (final AudioPlayer player : myMusicPlayers.values()) {
            if (player != null) {
                player.dispose();
            }
        }
        myMusicPlayers.clear();
    }
}
package drippyspelunk.controller.audio;

/**
 * Interface for components that listen for audio events.
 *
 * @author Devin Arroyo
 * @version 1.0
 */
public interface AudioEventListener {

    void onAudioEvent(AudioEvent theEvent);

}
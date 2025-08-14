package drippyspelunk.model.menu;

/**
 * A data transferring object to hold and pass settings information.
 *
 * @author Devin Arroyo
 * @version 1.0
 */
public class SettingsData {

    private final int myGuiScale;
    private final int myDifficulty;
    private final boolean myUndecorated;
    private final float myMusicVolume;
    private final float mySfxVolume;
    private final float myUiVolume;

    public SettingsData(final int theGuiScale,
                        final boolean theUndecorated,
                        final float theMusicVolume,
                        final float theSfxVolume,
                        final float theUiVolume,
                        final int theDifficulty) {
        myGuiScale = theGuiScale;
        myUndecorated = theUndecorated;
        myMusicVolume = theMusicVolume;
        mySfxVolume = theSfxVolume;
        myUiVolume = theUiVolume;
        myDifficulty = theDifficulty;
    }

    public int getGuiScale() {
        return myGuiScale;
    }

    public boolean isUndecorated() {
        return myUndecorated;
    }

    public float getMusicVolume() {
        return myMusicVolume;
    }

    public float getSfxVolume() {
        return mySfxVolume;
    }

    public float getUiVolume() {
        return myUiVolume;
    }

    public int getDifficulty() {return myDifficulty;}

}
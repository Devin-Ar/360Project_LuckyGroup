package drippyspelunk.model.dungeon;

/**
 * A data class to hold the layout and tileset data for a room template.
 *
 * @author Devin Arroyo
 * @version 1.0
 */
public final class RoomTemplate {
    private final int[][] myLayout;
    private final int[][] myTileset;

    public RoomTemplate(final int[][] theLayout, final int[][] theTileset) {
        myLayout = theLayout;
        myTileset = theTileset;
    }

    public int[][] getLayout() {
        return myLayout;
    }

    public int[][] getTileset() {
        return myTileset;
    }
}
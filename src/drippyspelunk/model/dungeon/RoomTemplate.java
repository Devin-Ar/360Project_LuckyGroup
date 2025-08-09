package drippyspelunk.model.dungeon;

/**
 * A data class for a room layout and tileset, parsed from an ini file.
 *
 * @author Devin Arroyo
 * @version 1.1
 */
public class RoomTemplate {

    private final int[][] myLayout;
    private final int[][] myTileset;
    private final int[][] mySpawns;
    private final int myEnemyChance;
    private final int myPotionChance;
    private final int myChestChance;
    private final int myBombChance;
    private final int myTrapChance;
    private final int myPillarChance;
    private final int myBreakableWallChance;

    public RoomTemplate(final int[][] theLayout, final int[][] theTileset, final int[][] theSpawns,
                        final int theEnemyChance, final int thePotionChance, final int theChestChance,
                        final int theBombChance, final int theTrapChance, final int thePillarChance,
                        final int theBreakableWallChance) {
        myLayout = theLayout;
        myTileset = theTileset;
        mySpawns = theSpawns;
        myEnemyChance = theEnemyChance;
        myPotionChance = thePotionChance;
        myChestChance = theChestChance;
        myBombChance = theBombChance;
        myTrapChance = theTrapChance;
        myPillarChance = thePillarChance;
        myBreakableWallChance = theBreakableWallChance;
    }

    public int[][] getLayout() {
        return myLayout;
    }

    public int[][] getTileset() {
        return myTileset;
    }

    public int[][] getSpawns() {
        return mySpawns;
    }

    public int getEnemyChance() {
        return myEnemyChance;
    }

    public int getPotionChance() {
        return myPotionChance;
    }

    public int getChestChance() {
        return myChestChance;
    }

    public int getBombChance() {
        return myBombChance;
    }

    public int getTrapChance() {
        return myTrapChance;
    }

    public int getPillarChance() {
        return myPillarChance;
    }

    public int getBreakableWallChance() {
        return myBreakableWallChance;
    }
}
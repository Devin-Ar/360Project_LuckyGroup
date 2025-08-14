package drippyspelunk.model.dungeon.entity.asset;

import drippyspelunk.model.dungeon.entity.GameObject;
import java.awt.Rectangle;

/**
 * Represents an active bomb in the dungeon, managing its fuse, explosion, and animation state.
 * 
 * @author Devin Arroyo
 * @version 1.1
 */
public class ActiveBomb extends GameObject {
    private static final int FUSE_DURATION = 185;
    private static final int EXPLOSION_DURATION = 32;
    private static final int EXPLOSION_RADIUS = 96;

    private int myFuseTimer;
    private int myExplosionTimer;
    private boolean myExploded;

    public ActiveBomb(int theX, int theY) {
        super(theX, theY, 32, 32);
        myFuseTimer = FUSE_DURATION;
        myExplosionTimer = EXPLOSION_DURATION;
        myExploded = false;
    }

    public void update() {
        if (!myExploded) {
            myFuseTimer--;
            if (myFuseTimer <= 0) {
                myExploded = true;
            }
        }
    }

    public boolean getMyExploded() {
        return myExploded;
    }

    public boolean isFinished() {
        return myExploded && myExplosionTimer <= 0;
    }

    public void tickExplosion() {
        if (myExploded) {
            myExplosionTimer--;
        }
    }

    public Rectangle getExplosionBounds() {
        if (myExploded) {
            int explosionX = getX() - (EXPLOSION_RADIUS / 2);
            int explosionY = getY() - (EXPLOSION_RADIUS / 2);
            return new Rectangle(explosionX, explosionY, EXPLOSION_RADIUS, EXPLOSION_RADIUS);
        }
        return new Rectangle();
    }
}
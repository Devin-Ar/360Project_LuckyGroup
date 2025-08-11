package drippyspelunk.model.dungeon.entity.asset;

import drippyspelunk.model.dungeon.entity.GameObject;
import java.awt.Rectangle;


/**
 * Represents an active bomb in the dungeon, managing its fuse, explosion, and animation state.
 * 
 * @author Devin Arroyo
 * @version 1.0
 */
public class ActiveBomb extends GameObject {
    private static final int FUSE_DURATION = 180;
    private static final int EXPLOSION_DURATION = 60;
    private static final int EXPLOSION_RADIUS = 96;

    private int myFuseTimer;
    private int myExplosionTimer;
    private boolean myExploded;
    private int myAnimationTick;
    private int myAnimationFrame;

    public ActiveBomb(int theX, int theY) {
        super(theX, theY, 32, 32);
        myFuseTimer = FUSE_DURATION;
        myExplosionTimer = EXPLOSION_DURATION;
        myExploded = false;
        myAnimationTick = 0;
        myAnimationFrame = 0;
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

    public void tickAnimation() {
        myAnimationTick++;
        if (myAnimationTick >= 6) {
            myAnimationTick = 0;
            myAnimationFrame++;
        }
    }

    public int getAnimationFrame() {
        return myAnimationFrame;
    }

    public int getExplosionFrames() {
        return 4;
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
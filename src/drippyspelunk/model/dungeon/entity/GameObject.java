package drippyspelunk.model.dungeon.entity;

import java.awt.Rectangle;

/**
 * Base object for all Dungeon Crawler instances.
 *
 * @author Devin Arroyo
 * @version 1.0
 */
public abstract class GameObject {
    protected int myX;
    protected int myY;
    protected int myWidth;
    protected int myHeight;

    public GameObject(int theX, int theY, int theWidth, int theHeight) {
        myX = theX;
        myY = theY;
        myWidth = theWidth;
        myHeight = theHeight;
    }

    public int getX() { return myX; }
    public int getY() { return myY; }
    public void setX(int theX) { myX = theX; }
    public void setY(int theY) { myY = theY; }
    public int getWidth() { return myWidth; }
    public int getHeight() { return myHeight; }
    // Maybe we want things to become bigger or smaller
    public void setWidth(int theWidth) { myWidth = theWidth; }
    public void setHeight(int theHeight) { myHeight = theHeight; }

    public Rectangle getBounds() {
        return new Rectangle(myX, myY, myWidth, myHeight);
    }

    public abstract void update();
}   
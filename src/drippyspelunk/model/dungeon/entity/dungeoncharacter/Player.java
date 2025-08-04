package drippyspelunk.model.dungeon.entity.dungeoncharacter;

import drippyspelunk.model.dungeon.entity.GameObject;

/**
 * Dungeon Player Object.
 *
 * @author Devin Arroyo
 * @author David Norman
 * @version 1.3
 */
public class Player extends GameObject {

    /**
     * Represents Cosine at 45 degrees.
     */
    private static final double DIAGONAL_SPEED_FACTOR = 0.707;

    private boolean myMovingLeft;
    private boolean myMovingRight;
    private boolean myMovingUp;
    private boolean myMovingDown;
    private int speed = 3;
    private final int PLAYER_WIDTH = 32;
    private final int PLAYER_HEIGHT = 32;

    // Combat-related fields
    private int myHealth = 100;
    private final int myMaxHealth = 100;



    public Player(int theX, int theY) {
        super(theX, theY, 32, 32);

        myMovingLeft = false;
        myMovingRight = false;
        myMovingUp = false;
        myMovingDown = false;
    }

    @Override
    public int getWidth() {
        return PLAYER_WIDTH;
    }

    @Override
    public int getHeight() {
        return PLAYER_HEIGHT;
    }

    @Override
    public void update() {
        if ((myMovingLeft || myMovingRight) && (myMovingUp || myMovingDown)) {
            int diagonalComponentSpeed = (int) (speed * 0.707);

            if (myMovingLeft) {
                myX -= diagonalComponentSpeed;
            } else {
                myX += diagonalComponentSpeed;
            }

            if (myMovingUp) {
                myY -= diagonalComponentSpeed;
            } else {
                myY += diagonalComponentSpeed;
            }
        } else {
            if (myMovingLeft) {
                myX -= speed;
            }
            if (myMovingRight) {
                myX += speed;
            }
            if (myMovingUp) {
                myY -= speed;
            }
            if (myMovingDown) {
                myY += speed;
            }
        }
    }

    public void setMovingLeft(boolean theMovingLeft) {
        myMovingLeft = theMovingLeft;
    }

    public void setMovingRight(boolean theMovingRight) {
        myMovingRight = theMovingRight;
    }

    public void setMovingUp(boolean theMovingUp) {
        myMovingUp = theMovingUp;
    }

    public void setMovingDown(boolean theMovingDown) {
        myMovingDown = theMovingDown;
    }

    // Combat-related methods
    public int getHealth() {
        return myHealth;
    }

    public int getMaxHealth() {
        return myMaxHealth;
    }

    public void setHealth(int theHealth) {
        myHealth = Math.max(0, Math.min(theHealth, myMaxHealth));
    }

    public void takeDamage(int theDamage) {
        setHealth(myHealth - theDamage);
    }

    public void heal(int theHealAmount) {
        setHealth(myHealth + theHealAmount);
    }

    public boolean isAlive() {
        return myHealth > 0;
    }
}
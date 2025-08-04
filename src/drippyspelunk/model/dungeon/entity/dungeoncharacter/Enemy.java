package drippyspelunk.model.dungeon.entity.dungeoncharacter;

import drippyspelunk.model.dungeon.entity.GameObject;

/**
 * Dungeon Enemies object.
 *
 * @author Devin Arroyo
 * @author David Norman
 * @version 1.1
 */
public class Enemy extends GameObject {

    private final String myName;
    private final int mySpeed; //This could be pulled from the monster's speed in the database

    // Combat-related fields
    private int myHealth = 100;
    private int myMaxHealth = 100;

    public Enemy(int theX, int theY, int theWidth, int theHeight, String theName) {
        super(theX, theY, theWidth, theHeight);

        myName = theName;
        mySpeed = 2; // Later this will be variable for the difficulty of the monster
    }

    public String getName() {
        return myName;
    }


    public void update2(int thePlayerX, int thePlayerY) {
        double radianAngle = Math.atan2(thePlayerY - this.myY, thePlayerX - this.myX);
        int newX = (int) Math.floor(Math.cos(radianAngle) * this.mySpeed + this.myX);
        int newY = (int) Math.floor(Math.sin(radianAngle) * this.mySpeed + this.myY);
        this.setX(newX);
        this.setY(newY);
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

    public void setMaxHealth(int theMaxHealth) {
        myMaxHealth = theMaxHealth;
        if (myHealth > myMaxHealth) myHealth = myMaxHealth;
    }

    @Override
    public void update() {

    }
}
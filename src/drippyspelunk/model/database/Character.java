package drippyspelunk.model.database;

/**
 * Base character data model representing database character stats
 *
 * @author David Norman
 * @version 1.1
 */
public class Character {
    private int myID;
    private String myName;
    private CharacterType myCharacterType;
    private String myCharacterClass;
    private int myBaseHP;
    private int myBaseAttackSpeed;
    private double myBaseChanceToHit;
    private int myBaseMinDamage;
    private int myBaseMaxDamage;
    private int myMoveSpeed;
    private int myVisionStat;
    private int myLevel;

    // Constructors
    public Character() {}

    public Character(String name, CharacterType characterType, String characterClass,
                     int baseHP, int baseAttackSpeed, double baseChanceToHit,
                     int baseMinDamage, int baseMaxDamage, int moveSpeed,
                     int visionStat, int level) {
        myName = name;
        myCharacterType = characterType;
        myCharacterClass = characterClass;
        myBaseHP = baseHP;
        myBaseAttackSpeed = baseAttackSpeed;
        myBaseChanceToHit = baseChanceToHit;
        myBaseMinDamage = baseMinDamage;
        myBaseMaxDamage = baseMaxDamage;
        myMoveSpeed = moveSpeed;
        myVisionStat = visionStat;
        myLevel = level;
    }

    // Getters and Setters
    public int getId() { return myID; }
    public void setId(int theID) { myID = theID; }

    public String getMyName() { return myName; }
    public void setMyName(String theName) { myName = theName; }

    public CharacterType getCharacterType() { return myCharacterType; }
    public void setCharacterType(CharacterType theCharacterType) {
        myCharacterType = theCharacterType; }

    public String getCharacterClass() { return myCharacterClass; }
    public void setCharacterClass(String theCharacterClass) { myCharacterClass = theCharacterClass; }

    public int getBaseHP() { return myBaseHP; }
    public void setBaseHP(int theBaseHP) {
        myBaseHP = theBaseHP;
    }

    public int getBaseAttackSpeed() { return myBaseAttackSpeed; }
    public void setBaseAttackSpeed(int theBaseAttackSpeed) { myBaseAttackSpeed = theBaseAttackSpeed; }

    public double getBaseChanceToHit() { return myBaseChanceToHit; }
    public void setBaseChanceToHit(double theBaseChanceToHit) { myBaseChanceToHit = theBaseChanceToHit; }

    public int getBaseMinDamage() { return myBaseMinDamage; }
    public void setBaseMinDamage(int theBaseMinDamage) { myBaseMinDamage = theBaseMinDamage; }

    public int getBaseMaxDamage() { return myBaseMaxDamage; }
    public void setBaseMaxDamage(int theBaseMaxDamage) { myBaseMaxDamage = theBaseMaxDamage; }

    public int getMoveSpeed() { return myMoveSpeed; }
    public void setMoveSpeed(int theMoveSpeed) { myMoveSpeed = theMoveSpeed; }

    public int getVisionStat() { return myVisionStat; }
    public void setVisionStat(int theVisionStat) { myVisionStat = theVisionStat; }

    public int getLevel() { return myLevel; }
    public void setLevel(int theLevel) { myLevel = theLevel; }

    public enum CharacterType {
        PLAYER, ENEMY
    }

    @Override
    public String toString() {
        return String.format("Character{id=%d, name='%s', type=%s, class='%s', level=%d}",
                myID, myName, myCharacterType, myCharacterClass, myLevel);
    }
}
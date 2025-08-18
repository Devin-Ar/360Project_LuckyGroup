package drippyspelunk.model.dungeon.entity.dungeoncharacter;

/**
 * Base character data model representing database character stats
 *
 * @author David Norman
 * @version 1.3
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
    private int myPreferredBiome;

    // Constructors
    public Character() {}

    public Character(String theName, CharacterType theCharacterType, String theCharacterClass,
                     int theBaseHP, int theBaseAttackSpeed, double theBaseChanceToHit,
                     int theBaseMinDamage, int theBaseMaxDamage, int theMoveSpeed,
                     int theVisionStat, int theLevel) {
        myName = theName;
        myCharacterType = theCharacterType;
        myCharacterClass = theCharacterClass;
        myBaseHP = theBaseHP;
        myBaseAttackSpeed = theBaseAttackSpeed;
        myBaseChanceToHit = theBaseChanceToHit;
        myBaseMinDamage = theBaseMinDamage;
        myBaseMaxDamage = theBaseMaxDamage;
        myMoveSpeed = theMoveSpeed;
        myVisionStat = theVisionStat;
        myLevel = theLevel;
        myPreferredBiome = 0; // Default to no biome preference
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
    public void setBaseHP(int theBaseHP) { myBaseHP = theBaseHP; }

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

    public int getPreferredBiome() { return myPreferredBiome; }
    public void setPreferredBiome(int thePreferredBiome) { myPreferredBiome = thePreferredBiome; }

    public enum CharacterType {
        PLAYER, ENEMY
    }

    @Override
    public String toString() {
        return String.format("Character{id=%d, name='%s', type=%s, class='%s', level=%d, biome=%d}",
                myID, myName, myCharacterType, myCharacterClass, myLevel, myPreferredBiome);
    }
}
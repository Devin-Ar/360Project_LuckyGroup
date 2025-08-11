package drippyspelunk.model.database;

/**
 * Base character data model representing database character stats
 *
 * @author David Norman
 * @version 1.0
 */
public class Character {
    private int id;
    private String name;
    private CharacterType characterType;
    private String characterClass;
    private int baseHP;
    private int baseAttackSpeed;
    private double baseChanceToHit;
    private int baseMinDamage;
    private int baseMaxDamage;
    private int moveSpeed;
    private int visionStat;
    private int level;

    // Constructors
    public Character() {}

    public Character(String name, CharacterType characterType, String characterClass,
                     int baseHP, int baseAttackSpeed, double baseChanceToHit,
                     int baseMinDamage, int baseMaxDamage, int moveSpeed,
                     int visionStat, int level) {
        this.name = name;
        this.characterType = characterType;
        this.characterClass = characterClass;
        this.baseHP = baseHP;
        this.baseAttackSpeed = baseAttackSpeed;
        this.baseChanceToHit = baseChanceToHit;
        this.baseMinDamage = baseMinDamage;
        this.baseMaxDamage = baseMaxDamage;
        this.moveSpeed = moveSpeed;
        this.visionStat = visionStat;
        this.level = level;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public CharacterType getCharacterType() { return characterType; }
    public void setCharacterType(CharacterType characterType) { this.characterType = characterType; }

    public String getCharacterClass() { return characterClass; }
    public void setCharacterClass(String characterClass) { this.characterClass = characterClass; }

    public int getBaseHP() { return baseHP; }
    public void setBaseHP(int baseHP) { this.baseHP = baseHP; }

    public int getBaseAttackSpeed() { return baseAttackSpeed; }
    public void setBaseAttackSpeed(int baseAttackSpeed) { this.baseAttackSpeed = baseAttackSpeed; }

    public double getBaseChanceToHit() { return baseChanceToHit; }
    public void setBaseChanceToHit(double baseChanceToHit) { this.baseChanceToHit = baseChanceToHit; }

    public int getBaseMinDamage() { return baseMinDamage; }
    public void setBaseMinDamage(int baseMinDamage) { this.baseMinDamage = baseMinDamage; }

    public int getBaseMaxDamage() { return baseMaxDamage; }
    public void setBaseMaxDamage(int baseMaxDamage) { this.baseMaxDamage = baseMaxDamage; }

    public int getMoveSpeed() { return moveSpeed; }
    public void setMoveSpeed(int moveSpeed) { this.moveSpeed = moveSpeed; }

    public int getVisionStat() { return visionStat; }
    public void setVisionStat(int visionStat) { this.visionStat = visionStat; }

    public int getLevel() { return level; }
    public void setLevel(int level) { this.level = level; }

    public enum CharacterType {
        PLAYER, ENEMY
    }

    @Override
    public String toString() {
        return String.format("Character{id=%d, name='%s', type=%s, class='%s', level=%d}",
                id, name, characterType, characterClass, level);
    }
}
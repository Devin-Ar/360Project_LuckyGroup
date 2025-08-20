package drippyspelunk.model.dungeon;

import drippyspelunk.model.dungeon.entity.GameObject;
import drippyspelunk.model.dungeon.entity.Inventory;
import drippyspelunk.model.dungeon.entity.asset.Bomb;
import drippyspelunk.model.dungeon.entity.asset.Consumable;
import drippyspelunk.model.dungeon.entity.asset.Door;
import drippyspelunk.model.dungeon.entity.asset.Chest;
import drippyspelunk.model.dungeon.entity.asset.Pillar;
import drippyspelunk.model.dungeon.entity.asset.Trap;
import drippyspelunk.model.dungeon.entity.asset.Wall;
import drippyspelunk.model.dungeon.entity.asset.Exit;
import drippyspelunk.model.dungeon.entity.dungeoncharacter.Enemy;
import drippyspelunk.model.dungeon.entity.dungeoncharacter.Player;
import drippyspelunk.model.dungeon.factory.GameObjectFactory;
import drippyspelunk.model.dungeon.factory.PotionFactory;
import drippyspelunk.model.dungeon.entity.dungeoncharacter.Character;
import drippyspelunk.model.dungeon.entity.asset.ActiveBomb;
import drippyspelunk.model.dungeon.entity.asset.BreakableWall;

import java.awt.Point;
import java.awt.Rectangle;
import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;

/**
 * Logic for the Dungeon Crawler with integrated combat system and database character selection.
 *
 * @author Devin Arroyo
 * @author Mark Malyshev
 * @author David Norman
 * @version 1.24
 */
public class DungeonCrawlerLogic {

    public static final String PLAYER_POSITION_PROPERTY = "playerPosition";
    public static final String CURRENT_ROOM_PROPERTY = "myCurrentRoom";
    public static final String GAME_TICK_PROPERTY = "gameTick";
    public static final String PLAYER_MOVED_PROPERTY = "playerMoved";
    public static final String PLAYER_STOPPED_PROPERTY = "playerStopped";
    public static final String COMBAT_STATE_CHANGED_PROPERTY = "combatStateChanged";
    public static final String PLAYER_DOOR_PROPERTY = "playerDoor";
    public static final String COMBAT_ENEMY_PROPERTY = "combatEnemy";
    public static final String GAME_OVER_PROPERTY = "gameOver";
    public static final String WIN_GAME_PROPERTY = "winGame";
    public static final String PLAYER_LEVEL_UP_PROPERTY = "playerLevelUp";
    public static final String INVENTORY_CHANGED_PROPERTY = "inventoryChanged";
    public static final String PILLARS_COLLECTED_PROPERTY = "pillarsCollected";
    public static final String COMBAT_MESSAGE_PROPERTY = "combatMessage";
    public static final String PLAYER_HEALTH_CHANGED_PROPERTY = "playerHealthChanged";
    public static final String ENEMY_HEALTH_CHANGED_PROPERTY = "enemyHealthChanged";

    public static final int LOGICAL_GAME_WIDTH = 480;
    public static final int LOGICAL_GAME_HEIGHT = 360;

    private static final int SMALL_GRID_SIZE = 8;
    private static final int BIG_GRID_SIZE = 16;
    private static final double ROOM_PERCENT_INNER = 0.8;
    private static final double ROOM_PERCENT = 0.8;
    private static final int PILLAR_AMOUNT = 4;
    private static final int START_ROOM_ID = 9;
    private static final int END_ROOM_ID = 10;
    private static final int INIT_START_ROOM_ID = -2;

    private static final double DIAGONAL_SPEED_FACTOR = 0.707;
    private static final int TRAP_DAMAGE = 20;
    private static final int CHEST_MIN_ITEMS = 1;
    private static final int CHEST_MAX_ITEMS = 3;
    private static final int CONSUMABLE_TYPE_BOMB = 4;
    private static final int CONSUMABLE_TYPE_COUNT = 5;
    private static final int DOOR_OFFSET = 2;

    private static final String ITEM_TYPE_POISON_POTION = "PoisonPotion";
    private static final String ITEM_TYPE_MYSTERY_POTION = "MysteryPotion";

    private final Character mySelectedPlayerCharacter;
    private final String myPlayerName;

    private final PropertyChangeSupport myPCS;

    private final int myDifficulty;

    private Player myPlayer;
    private Inventory<Consumable> myInventory;

    private int[][] myDungeonGrid;
    private Map<Integer, Room> myRooms;
    private Room myCurrentRoom;

    private CombatLogic myCombatLogic;
    private boolean myPlayerIsCurrentlyMoving = false;

    private final Map<Enemy, Integer> myEnemyAnimationFrames;

    private final Random myRandom = new Random();

    private int myPillarsToCollect = PILLAR_AMOUNT;

    private long gameTicks = 0;

    private boolean myGameOverTriggered = false;
    private final Queue<GameEndingType> myGameEndingQueue;



    public enum GameEndingType {
        WIN,
        FAKE_WIN,
        BOMB,
        TRAP,
        POISON,
        MYSTERY_POTION,
        ENEMY
    }

    public enum AttackType {
        LIGHT("Light Attack", 15, 30, 90, 100),
        HEAVY("Heavy Attack", 40, 65, 40, 60),
        HAIL_MARY("Hail Mary", 80, 100, 20, 30),
        // Values will be set dynamically from player stats
        CLASS_ATTACK("Class Attack", 0, 0, 0, 0);

        private final String myName;
        private final int myMinDamage;
        private final int myMaxDamage;
        private final int myMinHitChance;
        private final int myMaxHitChance;

        AttackType(final String theName, final int theMinDmg, final int theMaxDmg, final int theMinHit, final int theMaxHit) {
            myName = theName;
            myMinDamage = theMinDmg;
            myMaxDamage = theMaxDmg;
            myMinHitChance = theMinHit;
            myMaxHitChance = theMaxHit;
        }

        public String getMyName() {
            return myName;
        }

        public int getMyMinDamage() {
            return myMinDamage;
        }

        public int getMyMaxDamage() {
            return myMaxDamage;
        }

        public int getMyMinHitChance() {
            return myMinHitChance;
        }

        public int getMaxHitChance() {
            return myMaxHitChance;
        }
    }


    /**
     * Constructor with character selection support
     */
    public DungeonCrawlerLogic(final Character theSelectedPlayerCharacter, final String thePlayerName, final int theDifficulty) {
        myPCS = new PropertyChangeSupport(this);
        myRooms = new HashMap<>();
        mySelectedPlayerCharacter = theSelectedPlayerCharacter;
        myPlayerName = thePlayerName;
        myEnemyAnimationFrames = new HashMap<>();
        myGameEndingQueue = new ConcurrentLinkedQueue<>();
        myDifficulty = theDifficulty;
    }

    public void init() {
        int smallGridSize = SMALL_GRID_SIZE * myDifficulty;
        int bigGridSize = BIG_GRID_SIZE * myDifficulty;

        final int startingPosX = myDifficulty * 2;
        final int startingPosY = myDifficulty * 2;
        final int endingPosX = smallGridSize - startingPosX;
        final int endingPosY = smallGridSize - startingPosY;
        final DungeonCrawlerRoomConnectionsGenerator generator = new DungeonCrawlerRoomConnectionsGenerator(myDifficulty);
        final DungeonCrawlerLabyrinthGenerator DT = new DungeonCrawlerLabyrinthGenerator();

        do {
            final int[][] tempGrid = new int[smallGridSize][smallGridSize];
            tempGrid[endingPosX][endingPosY] = INIT_START_ROOM_ID;
            myDungeonGrid = DT.generateGridPillars(tempGrid, startingPosX, startingPosY, PILLAR_AMOUNT, bigGridSize, myDifficulty);
        } while (!(DT.innerSumGrid(myDungeonGrid) <= smallGridSize * smallGridSize * ROOM_PERCENT_INNER / myDifficulty &&
                DT.sumGrid(myDungeonGrid) <= bigGridSize * bigGridSize * ROOM_PERCENT / myDifficulty * 1.5));

        myDungeonGrid[endingPosX + (bigGridSize - smallGridSize) / 2][endingPosY + (bigGridSize - smallGridSize) / 2] = END_ROOM_ID;
        myDungeonGrid[startingPosX + (bigGridSize - smallGridSize) / 2][startingPosY + (bigGridSize - smallGridSize) / 2] = START_ROOM_ID;
        DT.asciiGrid(myDungeonGrid);

        myRooms = generator.createDungeonFromGrid(myDungeonGrid);
        setCurrentRoom(myRooms.get((startingPosX + (bigGridSize - smallGridSize) / 2) * myDungeonGrid[1].length + startingPosY + (bigGridSize - smallGridSize) / 2));

        myEnemyAnimationFrames.clear();
        for (final Enemy enemy : myCurrentRoom.getEnemies()) {
            myEnemyAnimationFrames.put(enemy, 0);
        }

        // Create player with selected character
        createPlayerWithSelectedCharacter();
        myInventory = new Inventory<>();

        myCombatLogic = new CombatLogic(myPCS, myPlayer, myInventory, this);
        // Print player info for debugging
        if (myPlayer != null) {
            System.out.println("Player created: " + myPlayer.toString());
        }
    }

    /**
     * Creates the player using the selected character from database
     */
    private void createPlayerWithSelectedCharacter() {
        final Point spawnPoint = myCurrentRoom.getSpawnPoint();

        if (mySelectedPlayerCharacter != null) {
            myPlayer = Player.createFromCharacterData(spawnPoint.x, spawnPoint.y, mySelectedPlayerCharacter);
            System.out.println("Created " + mySelectedPlayerCharacter.getMyName() + " (" +
                    mySelectedPlayerCharacter.getCharacterClass() + ") with " +
                    myPlayer.getMaxHealth() + " HP and " + myPlayer.getMoveSpeed() + " speed");
        } else {
            myPlayer = (Player) GameObjectFactory.createGameObject(
                    GameObjectFactory.TYPE_PLAYER,
                    spawnPoint.x,
                    spawnPoint.y,
                    0,
                    0);
            System.out.println("Created default player");
        }
    }

    public void update(final long theElapsedTime) {
        gameTicks++;
        if (!myGameOverTriggered && !myGameEndingQueue.isEmpty()) {
            GameEndingType myGameEndingType = myGameEndingQueue.poll();

            if (myGameEndingType != null) {
                myGameOverTriggered = true;
                myPCS.firePropertyChange(GAME_OVER_PROPERTY, null, myGameEndingType);
                return;
            }
        }

        if (myGameOverTriggered) {
            return;
        }

        if (!myPlayer.isAlive()) {
            myGameEndingQueue.offer(GameEndingType.ENEMY);
            return;
        }

        if (myPlayer.isSpeedBoostActive()) {
            myPlayer.tickSpeedBoost();
        }
        if (myPlayer.isSlowed()) {
            myPlayer.tickSlow();
        }
        if (myPlayer.isPoisoned()) {
            myPlayer.tickPoisoned();
        }
        if (myPlayer.isVisionBoostActive()) {
            myPlayer.tickVisionBoost();
        }
        if (myPlayer.isBlinded()) {
            myPlayer.tickBlind();
        }

        final List<GameObject> objectsToRemove = new ArrayList<>();
        final List<ActiveBomb> bombsToRemove = new ArrayList<>();
        for (final ActiveBomb bomb : new ArrayList<>(myCurrentRoom.getActiveBombs())) {
            bomb.update();
            if (bomb.getMyExploded()) {
                handleExplosion(bomb, objectsToRemove);
                bomb.tickExplosion();
                if (bomb.isFinished()) {
                    bombsToRemove.add(bomb);
                    objectsToRemove.add(bomb);
                }
            }
        }

        final List<GameObject> combinedObjectsToRemove = new ArrayList<>();
        combinedObjectsToRemove.addAll(bombsToRemove);
        combinedObjectsToRemove.addAll(objectsToRemove);

        myCurrentRoom.removeObjects(combinedObjectsToRemove);

        final int oldPlayerX = myPlayer.getX();
        final int oldPlayerY = myPlayer.getY();

        // Only update player movement if not in combat
        if (!myCombatLogic.isInCombat()) {
            int dx = 0;
            int dy = 0;
            final int speed = myPlayer.getMoveSpeed();

            final boolean isDiagonal = (myPlayer.isMovingLeft() || myPlayer.isMovingRight()) &&
                    (myPlayer.isMovingUp() || myPlayer.isMovingDown());

            final int effectiveSpeed = isDiagonal ? (int) (speed * DIAGONAL_SPEED_FACTOR) : speed;

            if (myPlayer.isMovingLeft()) {
                dx -= effectiveSpeed;
            }
            if (myPlayer.isMovingRight()) {
                dx += effectiveSpeed;
            }
            if (myPlayer.isMovingUp()) {
                dy -= effectiveSpeed;
            }
            if (myPlayer.isMovingDown()) {
                dy += effectiveSpeed;
            }

            moveAndCollide(myPlayer, dx, dy);
        }

        // Only update enemies if NOT in combat at all
        if (myCurrentRoom.getEnemies() != null && !myCombatLogic.isInCombat()) {
            for (final Enemy enemy : myCurrentRoom.getEnemies()) {
                if (enemy.isAlive()) {
                    final double radianAngle = Math.atan2(myPlayer.getY() - enemy.getY(), myPlayer.getX() - enemy.getX());
                    final int dx = (int) Math.round(Math.cos(radianAngle) * enemy.getSpeed());
                    final int dy = (int) Math.round(Math.sin(radianAngle) * enemy.getSpeed());
                    if (enemy.getCharacterClass().equals("dragon")) {
                        if(gameTicks % 400 > 200) {
                            moveAndCollide(enemy, dx*2, dy*2);
                        }
                    } else {
                        moveAndCollide(enemy, dx, dy);
                    }
                    if (dx > 0) enemy.setCurrentState(Enemy.EnemyState.WALKING_EAST);
                    else if (dx < 0) enemy.setCurrentState(Enemy.EnemyState.WALKING_WEST);
                    else if (dy > 0) enemy.setCurrentState(Enemy.EnemyState.WALKING_SOUTH);
                    else if (dy < 0) enemy.setCurrentState(Enemy.EnemyState.WALKING_NORTH);
                    else enemy.setCurrentState(Enemy.EnemyState.STANDING_SOUTH);
                }
            }
        }


        if (!myCombatLogic.isInCombat()) {
            handlePlayerCollision();
            checkDoorTransition();
        }

        final boolean playerActuallyMoved = (myPlayer.getX() != oldPlayerX || myPlayer.getY() != oldPlayerY);

        if (playerActuallyMoved && !myPlayerIsCurrentlyMoving && !myCombatLogic.isInCombat()) {
            myPlayerIsCurrentlyMoving = true;
            myPCS.firePropertyChange(PLAYER_MOVED_PROPERTY, null, null);
        } else if (!playerActuallyMoved && myPlayerIsCurrentlyMoving) {
            myPlayerIsCurrentlyMoving = false;
            myPCS.firePropertyChange(PLAYER_STOPPED_PROPERTY, null, null);
        }

        final List<Enemy> enemies = getCurrentRoom().getEnemies();
        for (final Enemy enemy : enemies) {
            if (enemy.isAlive() && myPlayer.getBounds().intersects(enemy.getBounds())) {
                myCombatLogic.startCombat(enemy);
                break;
            }
        }

        myPCS.firePropertyChange(PLAYER_POSITION_PROPERTY, null, myPlayer.getBounds());
        myPCS.firePropertyChange(GAME_TICK_PROPERTY, null, null);
    }

    private void handlePlayerCollision() {
        final Rectangle playerBounds = myPlayer.getBounds();

        for (final GameObject obj : myCurrentRoom.getObjectsInRoom()) {
            if (obj instanceof Enemy) {
                final Enemy enemy = (Enemy) obj;
                if (enemy.isAlive() && !myCombatLogic.isInCombat() && playerBounds.intersects(obj.getBounds())) {
                    myCombatLogic.startCombat(enemy);
                    return;
                }
            } else if (obj instanceof Trap) {
                if (playerBounds.intersects(obj.getBounds())) {
                    myPlayer.takeDamage(TRAP_DAMAGE);
                    System.out.println("Touched a Trap!! Lost " + TRAP_DAMAGE + " damage");
                    myCurrentRoom.removeObject(obj);
                    if (!myPlayer.isAlive()) {
                        myGameEndingQueue.offer(GameEndingType.TRAP);
                    }
                    return;
                }
            } else if (obj instanceof Consumable) {
                if (playerBounds.intersects(obj.getBounds())) {
                    if (myInventory.add((Consumable) obj)) {
                        System.out.println("Found a Consumable...Picked up");
                        myCurrentRoom.removeObject(obj);
                        myPCS.firePropertyChange(INVENTORY_CHANGED_PROPERTY, null, myInventory);
                    } else {
                        System.out.println("Found a Consumable... No room in inventory!");
                    }
                    return;
                }
            } else if (obj instanceof Chest chest) {
                if (playerBounds.intersects(obj.getBounds()) && !chest.isOpen()) {
                    chest.open();
                    final int numItems = myRandom.nextInt(CHEST_MAX_ITEMS) + CHEST_MIN_ITEMS;
                    System.out.println("Opened a chest! Found " + numItems + " items.");
                    for (int i = 0; i < numItems; i++) {
                        final Consumable randomItem = getRandomConsumable();
                        if (myInventory.add(randomItem)) {
                            System.out.println("Added " + randomItem.getClass().getSimpleName() + " to inventory.");
                        } else {
                            System.out.println("Inventory is full. Dropped a " + randomItem.getClass().getSimpleName() + ".");
                        }
                    }
                    myPCS.firePropertyChange(INVENTORY_CHANGED_PROPERTY, null, myInventory);
                    return;
                }
            } else if (obj instanceof Pillar) {
                if (playerBounds.intersects(obj.getBounds())) {
                    myCurrentRoom.removeObject(obj);
                    myPillarsToCollect--;
                    myPCS.firePropertyChange(PILLARS_COLLECTED_PROPERTY, null, myPillarsToCollect);
                    System.out.println("You collected a pillar! " + myPillarsToCollect + " remaining.");
                    return;
                }
            } else if (obj instanceof Exit) {
                if (playerBounds.intersects(obj.getBounds())) {
                    if (myPillarsToCollect == 0) {
                        System.out.println("You have collected all the pillars! You win!");
                        myGameEndingQueue.offer(GameEndingType.WIN);
                        return;
                    } else {
                        System.out.println("You need to collect all the pillars to exit! " + myPillarsToCollect + " remaining.");
                        //myGameEndingQueue.offer(GameEndingType.FAKE_WIN);
                    }
                }
            }
        }
    }

    private Consumable getRandomConsumable() {
        final int itemType = myRandom.nextInt(CONSUMABLE_TYPE_COUNT);
        return (itemType == CONSUMABLE_TYPE_BOMB) ? new Bomb(0, 0, 0, 0) : PotionFactory.createRandomPotion(0, 0, 0, 0);
    }

    private void handleExplosion(final ActiveBomb theBomb, final List<GameObject> theObjectsToRemove) {
        final Rectangle explosionBounds = theBomb.getExplosionBounds();

        if (explosionBounds.intersects(myPlayer.getBounds())) {
            myPlayer.takeDamage(myPlayer.getHealth());
            System.out.println("You were caught in the bomb blast!");
            myGameEndingQueue.offer(GameEndingType.BOMB);
        }

        for (final GameObject obj : myCurrentRoom.getObjectsInRoom()) {
            if (explosionBounds.intersects(obj.getBounds())) {
                if (obj instanceof BreakableWall || obj instanceof Trap) {
                    theObjectsToRemove.add(obj);
                }
            }
        }
    }

    private void moveAndCollide(final GameObject theObject, final int theDx, final int theDy) {
        for (int i = 0; i < Math.abs(theDx); i++) {
            final int newX = theObject.getX() + (theDx > 0 ? 1 : -1);
            final Rectangle proposedBounds = new Rectangle(newX, theObject.getY(), theObject.getWidth(), theObject.getHeight());

            if (checkWallCollisionAtPosition(theObject, proposedBounds)) {
                theObject.setX(newX);
            } else {
                break;
            }
        }

        for (int i = 0; i < Math.abs(theDy); i++) {
            final int newY = theObject.getY() + (theDy > 0 ? 1 : -1);
            final Rectangle proposedBounds = new Rectangle(theObject.getX(), newY, theObject.getWidth(), theObject.getHeight());

            if (checkWallCollisionAtPosition(theObject, proposedBounds)) {
                theObject.setY(newY);
            } else {
                break;
            }
        }
    }

    private boolean checkWallCollisionAtPosition(final GameObject theObject, final Rectangle theProposedBounds) {
        for (final GameObject obj : myCurrentRoom.getGameObjects()) {
            if (obj instanceof Wall || obj instanceof BreakableWall) {
                if (theProposedBounds.intersects(obj.getBounds())) {
                    return false;
                }
            }
        }
        return true;
    }

    private void checkDoorTransition() {
        final Rectangle playerBounds = myPlayer.getBounds();

        for (final Door door : myCurrentRoom.getDoors()) {
            if (playerBounds.intersects(door.getBounds())) {

                final int targetRoomId = door.getTargetRoomId();
                final Room targetRoom = myRooms.get(targetRoomId);

                if (targetRoom != null) {
                    final Point newPlayerPos = calculateNewPlayerPosition(door, targetRoom);
                    myPlayer.setX(newPlayerPos.x);
                    myPlayer.setY(newPlayerPos.y);

                    setCurrentRoom(targetRoom);
                    myPCS.firePropertyChange(PLAYER_DOOR_PROPERTY, null, null);
                    myEnemyAnimationFrames.clear();
                    for (final Enemy enemy : myCurrentRoom.getEnemies()) {
                        myEnemyAnimationFrames.put(enemy, 0);
                    }
                }
            }
        }
    }

    public long getGameTicks() {  // I would redo this to directly take a state from the dragon
        return gameTicks;
    }

    private Point calculateNewPlayerPosition(final Door theEnteredDoor, final Room theTargetRoom) {
        final int newX;
        final int newY;

        switch (theEnteredDoor.getDirection()) {
            case Door.NORTH -> {
                newY = (Room.GRID_HEIGHT - DOOR_OFFSET) * Room.TILE_SIZE;
                newX = myPlayer.getX();
            }
            case Door.SOUTH -> {
                newY = Room.TILE_SIZE;
                newX = myPlayer.getX();
            }
            case Door.EAST -> {
                newX = Room.TILE_SIZE;
                newY = myPlayer.getY();
            }
            case Door.WEST -> {
                newX = (Room.GRID_WIDTH - DOOR_OFFSET) * Room.TILE_SIZE;
                newY = myPlayer.getY();
            }
            default -> {
                newX = myPlayer.getX();
                newY = myPlayer.getY();
            }
        }
        return new Point(newX, newY);
    }

    public List<Door> getCurrentDoors() {
        if (myCurrentRoom != null) {
            return myCurrentRoom.getDoors();
        }
        return Collections.emptyList();
    }

    public void setCurrentRoom(final Room theNewRoom) {
        final Room oldRoom = myCurrentRoom;
        myCurrentRoom = theNewRoom;
        myPCS.firePropertyChange(CURRENT_ROOM_PROPERTY, oldRoom, theNewRoom);
    }

    public Room getCurrentRoom() {
        return myCurrentRoom;
    }

    public int getScreenWidth() {
        return LOGICAL_GAME_WIDTH;
    }

    public int getScreenHeight() {
        return LOGICAL_GAME_HEIGHT;
    }

    public void playerMoveLeft(final boolean thePressed) {
        if (myPlayer != null && !myCombatLogic.isInCombat()) {
            myPlayer.setMovingLeft(thePressed);
        }
    }

    public void playerMoveRight(final boolean thePressed) {
        if (myPlayer != null && !myCombatLogic.isInCombat()) {
            myPlayer.setMovingRight(thePressed);
        }
    }

    public void playerMoveUp(final boolean thePressed) {
        if (myPlayer != null && !myCombatLogic.isInCombat()) {
            myPlayer.setMovingUp(thePressed);
        }
    }

    public void playerMoveDown(final boolean thePressed) {
        if (myPlayer != null && !myCombatLogic.isInCombat()) {
            myPlayer.setMovingDown(thePressed);
        }
    }

    public void performAttack(final AttackType theAttackType) {
        myCombatLogic.performAttack(theAttackType);
    }

    public void performBlock() {
        myCombatLogic.performBlock();
    }

    public void runFromCombat() {
        myCombatLogic.runFromCombat();
    }

    public void useInventoryItem(final int theSlotIndex) {
        if (myInventory == null || theSlotIndex < 0 || theSlotIndex >= myInventory.getSize()) {
            System.out.println("Invalid inventory slot.");
            return;
        }

        final Consumable item = myInventory.getItems().get(theSlotIndex);

        if (myCombatLogic.isInCombat()) {
            myCombatLogic.useSpecificInventoryItem(item);
            myPCS.firePropertyChange(INVENTORY_CHANGED_PROPERTY,null,myInventory);
        } else {
            if (item instanceof Bomb) { // Check if the item is a bomb
                placeBomb(); // Call the dedicated method to place the bomb
            }else {
                useItemOutsideCombat(item);
            }
        }
    }


    public void useItemOutsideCombat(final Consumable theItem) {
        final String itemType = theItem.getClass().getSimpleName();

        theItem.applyEffect(myPlayer);
        myInventory.remove(theItem);

        System.out.println("Used " + itemType + ".");

        // Check for immediate death from instant damage potions and add to queue
        if (!myPlayer.isAlive()) {
            final GameEndingType gameEndingType = switch (itemType) {
                case ITEM_TYPE_POISON_POTION -> GameEndingType.POISON;
                case ITEM_TYPE_MYSTERY_POTION -> GameEndingType.MYSTERY_POTION;
                default -> {
                    System.out.println("Player died from an unknown item.");
                    yield GameEndingType.ENEMY;
                }
            };
            myGameEndingQueue.offer(gameEndingType);
        }
    }

    public void placeBomb() {
        final Bomb bomb = myInventory.getBomb();
        if (bomb != null) {
            myInventory.remove(bomb);
            final ActiveBomb activeBomb = new ActiveBomb(myPlayer.getX(), myPlayer.getY());
            myCurrentRoom.addObject(activeBomb);
            myPCS.firePropertyChange(INVENTORY_CHANGED_PROPERTY, null, myInventory);
            System.out.println("Bomb placed at (" + activeBomb.getX() + ", " + activeBomb.getY() + ")");
        } else {
            System.out.println("No bombs in inventory to place.");
        }
    }

    public boolean isInCombat() {
        return myCombatLogic.isInCombat();
    }

    public Enemy getCurrentCombatEnemy() {
        return myCombatLogic.getCurrentCombatEnemy();
    }

    public Player getPlayer() {
        return myPlayer;
    }

    public Inventory<Consumable> getInventory() {
        return myInventory;
    }

    public int[][] getDungeonGrid() {
        return myDungeonGrid;
    }

    /**
     * Gets the player's chosen username instead of character name
     */
    public String getPlayerName() {
        return myPlayerName;
    }

    /**
     * Gets the selected character name (for character class info)
     */
    public String getSelectedCharacterName() {
        if (mySelectedPlayerCharacter != null) {
            return mySelectedPlayerCharacter.getMyName();
        }
        return null;
    }

    public int getEnemyAnimationFrame(final Enemy theEnemy) {
        return myEnemyAnimationFrames.getOrDefault(theEnemy, 0);
    }

    public void setEnemyAnimationFrame(final Enemy theEnemy, final int theFrame) {
        myEnemyAnimationFrames.put(theEnemy, theFrame);
    }

    public List<GameObject> getAllObjects() {
        if (myCurrentRoom == null) {
            return Collections.emptyList();
        }

        final List<GameObject> allObjectsToDraw = new ArrayList<>();
        allObjectsToDraw.addAll(myCurrentRoom.getFloorObjects());
        allObjectsToDraw.addAll(myCurrentRoom.getObjectsInRoom());
        allObjectsToDraw.addAll(myCurrentRoom.getEnemies());
        allObjectsToDraw.add(myPlayer);
        allObjectsToDraw.addAll(myCurrentRoom.getActiveBombs());

        return Collections.unmodifiableList(allObjectsToDraw);
    }

    public void addPropertyChangeListener(final PropertyChangeListener theListener) {
        myPCS.addPropertyChangeListener(theListener);
    }

    public void removePropertyChangeListener(final PropertyChangeListener theListener) {
        myPCS.removePropertyChangeListener(theListener);
    }

    public void addPropertyChangeListener(final String thePropertyName, final PropertyChangeListener theListener) {
        myPCS.addPropertyChangeListener(thePropertyName, theListener);
    }

    public void removePropertyChangeListener(final String thePropertyName, final PropertyChangeListener theListener) {
        myPCS.removePropertyChangeListener(thePropertyName, theListener);
    }
}
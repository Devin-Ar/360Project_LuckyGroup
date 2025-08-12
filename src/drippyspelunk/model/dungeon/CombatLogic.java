package drippyspelunk.model.dungeon;

import drippyspelunk.model.dungeon.entity.asset.Consumable;
import drippyspelunk.model.dungeon.entity.dungeoncharacter.Enemy;
import drippyspelunk.model.dungeon.entity.dungeoncharacter.Player;
import drippyspelunk.model.dungeon.combat.CombatManager;
import drippyspelunk.view.combat.CombatAttackDialog;
import drippyspelunk.view.combat.CombatAttackDialog.AttackType;
import drippyspelunk.model.dungeon.entity.Inventory;

import javax.swing.*;
import java.awt.Point;
import java.beans.PropertyChangeSupport;
import java.util.List;

/**
 * Handles all combat-related logic for the Dungeon Crawler game.
 *
 * @author David Norman
 * @author Devin Arroyo
 * @version 1.3
 */
public class CombatLogic {

    // Combat positioning constants - positioned under health bars
    private static final int COMBAT_PLAYER_X = 130;  // centered under player health bar
    private static final int COMBAT_PLAYER_Y = 200;   // moved down to be under health bar
    private static final int COMBAT_ENEMY_X = 310;   // moved further right to be under enemy health bar
    private static final int COMBAT_ENEMY_Y = 160;    // moved down to be visible under health bar

    // Combat system constants
    private static final double PLAYER_INITIATIVE_ADVANTAGE = 0.6; // 60% chance for player on ties
    private static final int ATTACK_DIALOG_SCALE = 1;
    private static final int ENEMY_TURN_BASE_DELAY_MS = 1500;
    private static final int ENEMY_TURN_MIN_DELAY_MS = 500;
    private static final int ENEMY_SPEED_DELAY_MODIFIER_MS = 100;

    // Off-screen positioning and health constants for defeated enemies
    private static final int DEFEATED_ENEMY_HEALTH = 0;
    private static final int OFFSCREEN_POSITION = -1000;

    // Magic Strings
    private static final String COMBAT_MESSAGE_PROPERTY = "combatMessage";
    private static final String INVENTORY_CHANGED_PROPERTY = "inventoryChanged";
    private static final String ITEM_TYPE_HEALTH_POTION = "HealthPotion";
    private static final String ITEM_TYPE_POTION = "Potion";
    private static final String ITEM_TYPE_BOMB = "Bomb";
    private static final String DIALOG_ITEM_SELECTION_TITLE = "Combat Inventory";
    private static final String DIALOG_ITEM_SELECTION_MESSAGE = "Choose an item to use:";

    // Combat dialog messages
    private static final String MESSAGE_COMBAT_STARTED_PART1 = "Combat started with ";
    private static final String MESSAGE_LEVEL_PART1 = " (Level ";
    private static final String MESSAGE_LEVEL_PART2 = " ";
    private static final String MESSAGE_LEVEL_PART3 = ")";
    private static final String MESSAGE_PLAYER_FASTER_PART1 = "You attack first! (Your speed: ";
    private static final String MESSAGE_PLAYER_FASTER_PART2 = " vs ";
    private static final String MESSAGE_PLAYER_FASTER_PART3 = "'s speed: ";
    private static final String MESSAGE_PLAYER_FASTER_PART4 = ")";
    private static final String MESSAGE_ENEMY_FASTER_PART1 = " attacks first! (Their speed: ";
    private static final String MESSAGE_ENEMY_FASTER_PART2 = " vs your speed: ";
    private static final String MESSAGE_EQUAL_SPEED_PART1 = "Equal speed! ";
    private static final String MESSAGE_EQUAL_SPEED_PART2 = " wins initiative.";
    private static final String MESSAGE_PLAYER_FASTER_LOG = "Player is faster! (Speed: ";
    private static final String MESSAGE_ENEMY_FASTER_LOG = "Enemy is faster! (Speed: ";
    private static final String MESSAGE_COMBAT_ENDED = "Combat ended";
    private static final String MESSAGE_PLAYER_TURN_WAIT = "It's not your turn! Wait for ";
    private static final String MESSAGE_PLAYER_TURN_WAIT_END = " to finish their attack.";
    private static final String MESSAGE_PLAYER_TURN_WAIT_SHORT = "Wait for your turn!";
    private static final String MESSAGE_VICTORY_PART1 = "Victory! Gained ";
    private static final String MESSAGE_VICTORY_PART2 = " XP.";
    private static final String MESSAGE_VICTORY_LEVEL_UP_PART1 = " LEVEL UP! Now level ";
    private static final String MESSAGE_VICTORY_LEVEL_UP_PART2 = "!";
    private static final String MESSAGE_DEFENSE_FAILED_PREFIX = "Block failed! ";
    private static final String MESSAGE_DEFEAT_PART1 = "Defeat! You have been slain by ";
    private static final String MESSAGE_YOUR_TURN_ACTION = "Your turn! Choose your action.";
    private static final String MESSAGE_INVENTORY_EMPTY = "Inventory is empty!";
    private static final String MESSAGE_INVALID_ITEM_IN_COMBAT = "Selected Item may not be used in combat!";
    private static final String MESSAGE_BLOCK_STANCE_PART1 = "Preparing to block... (Current block chance: ";
    private static final String MESSAGE_BLOCK_STANCE_PART2 = "%)";
    private static final String MESSAGE_BLOCK_STANCE_SHORT_PART1 = "Blocking stance! (Block chance: ";
    private static final String MESSAGE_FLEE_SUCCESS = "Successfully fled from combat!";
    private static final String MESSAGE_FLEE_SUCCESS_UI = "You successfully flee from combat!";
    private static final String MESSAGE_ENEMY_DISABLED_LOG = "Enemy ";
    private static final String MESSAGE_ENEMY_DISABLED_LOG_END = " has been disabled";
    private static final String MESSAGE_FLEE_FAIL_PART1 = "Failed to escape! ";
    private static final String MESSAGE_FLEE_FAIL_PART2 = " blocks your path!";


    // Combat state fields
    private boolean myInCombat = false;
    private Enemy myCurrentCombatEnemy = null;
    private Point myPlayerPreCombatPosition = null;
    private Point myEnemyPreCombatPosition = null;
    private Room myPreCombatRoom = null; // Store the room before combat

    // Combat system fields
    private final CombatManager myCombatManager;
    private boolean myIsPlayerTurn = true;
    private boolean myIsBlocking = false;

    // References to main game components
    private final PropertyChangeSupport myPCS;
    private final Player myPlayer;
    private final Inventory<Consumable> myInventory;
    private final DungeonCrawlerLogic myMainLogic;

    /**
     * Constructor for CombatLogic
     */
    public CombatLogic(final PropertyChangeSupport thePcs, final Player thePlayer,
                       final Inventory<Consumable> theInventory,
                       final DungeonCrawlerLogic theMainLogic) {
        myPCS = thePcs;
        myPlayer = thePlayer;
        myInventory = theInventory;
        myMainLogic = theMainLogic;
        myCombatManager = new CombatManager();
    }
    // Getters for combat state

    public boolean isInCombat() {
        return myInCombat;
    }

    public Enemy getCurrentCombatEnemy() {
        return myCurrentCombatEnemy;
    }

    public boolean isPlayerTurn() {
        return myIsPlayerTurn;
    }


    /**
     * Starts combat with the given enemy
     */
    public void startCombat(final Enemy theEnemy) {
        myInCombat = true;
        myCurrentCombatEnemy = theEnemy;
        myIsBlocking = false;
        myCombatManager.resetCombat(); // Reset block counter

        // Determine who goes first based on attack speed
        myIsPlayerTurn = determineFirstTurn(myPlayer, theEnemy);

        myPlayer.setMovingDown(false);
        myPlayer.setMovingUp(false);
        myPlayer.setMovingLeft(false);
        myPlayer.setMovingRight(false);

        // Store original positions and current room
        myPlayerPreCombatPosition = new Point(myPlayer.getX(), myPlayer.getY());
        myEnemyPreCombatPosition = new Point(theEnemy.getX(), theEnemy.getY());
        myPreCombatRoom = myMainLogic.getCurrentRoom(); // Store the current room

        // Move to combat positions
        myPlayer.setX(COMBAT_PLAYER_X);
        myPlayer.setY(COMBAT_PLAYER_Y);
        theEnemy.setX(COMBAT_ENEMY_X);
        theEnemy.setY(COMBAT_ENEMY_Y);

        // Enhanced combat start message with turn order info
        String combatStartMsg = MESSAGE_COMBAT_STARTED_PART1 + theEnemy.getName();
        if (theEnemy.getLevel() > 1) {
            combatStartMsg += MESSAGE_LEVEL_PART1 + theEnemy.getLevel() + MESSAGE_LEVEL_PART2 + theEnemy.getCharacterClass() + MESSAGE_LEVEL_PART3;
        }

        // Add turn order information
        String turnOrderMsg;
        if (myIsPlayerTurn) {
            turnOrderMsg = MESSAGE_PLAYER_FASTER_PART1 + myPlayer.getAttackSpeed() +
                    MESSAGE_PLAYER_FASTER_PART2 + theEnemy.getName() + MESSAGE_PLAYER_FASTER_PART3 + theEnemy.getAttackSpeed() + MESSAGE_PLAYER_FASTER_PART4;
        } else {
            turnOrderMsg = theEnemy.getName() + MESSAGE_ENEMY_FASTER_PART1 + theEnemy.getAttackSpeed() +
                    MESSAGE_ENEMY_FASTER_PART2 + myPlayer.getAttackSpeed() + MESSAGE_PLAYER_FASTER_PART4;
        }

        combatStartMsg += "! " + turnOrderMsg;
        System.out.println(combatStartMsg);

        // Fire property change to notify UI
        myPCS.firePropertyChange(DungeonCrawlerLogic.COMBAT_STATE_CHANGED_PROPERTY, false, true);
        myPCS.firePropertyChange(DungeonCrawlerLogic.COMBAT_ENEMY_PROPERTY, null, theEnemy);
        myPCS.firePropertyChange(COMBAT_MESSAGE_PROPERTY, null, combatStartMsg);

        // If enemy goes first, start enemy turn after a brief delay
        if (!myIsPlayerTurn) {
            performEnemyTurn();
        }
    }

    /**
     * Ends the current combat
     */
    public void endCombat() {
        if (!myInCombat) return;

        // If enemy was defeated, award experience
        if (myCurrentCombatEnemy != null && !myCurrentCombatEnemy.isAlive()) {
            awardExperienceForVictory(myCurrentCombatEnemy);
        }

        myInCombat = false;

        // Restore original positions
        if (myPlayerPreCombatPosition != null) {
            myPlayer.setX(myPlayerPreCombatPosition.x);
            myPlayer.setY(myPlayerPreCombatPosition.y);
        }

        if (myEnemyPreCombatPosition != null && myCurrentCombatEnemy != null && myCurrentCombatEnemy.isAlive()) {
            myCurrentCombatEnemy.setX(myEnemyPreCombatPosition.x);
            myCurrentCombatEnemy.setY(myEnemyPreCombatPosition.y);
        }

        // Restore the original room if it was stored
        if (myPreCombatRoom != null) {
            myMainLogic.setCurrentRoom(myPreCombatRoom);
        }

        System.out.println(MESSAGE_COMBAT_ENDED);

        // Clear combat references
        myCurrentCombatEnemy = null;
        myPlayerPreCombatPosition = null;
        myEnemyPreCombatPosition = null;
        myPreCombatRoom = null;

        // Fire property change to notify UI
        myPCS.firePropertyChange(DungeonCrawlerLogic.COMBAT_STATE_CHANGED_PROPERTY, true, false);
        myPCS.firePropertyChange(DungeonCrawlerLogic.COMBAT_ENEMY_PROPERTY, null, null);
    }

    /**
     * Determines who attacks first based on attack speed
     */
    private boolean determineFirstTurn(final Player thePlayer, final Enemy theEnemy) {
        final int playerSpeed = thePlayer.getAttackSpeed();
        final int enemySpeed = theEnemy.getAttackSpeed();

        if (playerSpeed > enemySpeed) {
            System.out.println(MESSAGE_PLAYER_FASTER_LOG + playerSpeed + " vs " + enemySpeed + ")");
            return true;
        } else if (enemySpeed > playerSpeed) {
            System.out.println(MESSAGE_ENEMY_FASTER_LOG + enemySpeed + " vs " + playerSpeed + ")");
            return false;
        } else {
            // Equal speed - random determination with slight player advantage
            final boolean playerFirst = Math.random() < PLAYER_INITIATIVE_ADVANTAGE;
            System.out.println(MESSAGE_EQUAL_SPEED_PART1 + (playerFirst ? "Player" : "Enemy") + MESSAGE_EQUAL_SPEED_PART2);
            return playerFirst;
        }
    }

    /**
     * Awards experience to the player for defeating an enemy
     */
    private void awardExperienceForVictory(final Enemy theDefeatedEnemy) {
        if (myCombatManager == null) return;

        final int xpGained = myCombatManager.calculateExperienceGain(theDefeatedEnemy);
        final int oldLevel = myPlayer.getLevel();

        myPlayer.addExperience(xpGained);

        String victoryMsg = MESSAGE_VICTORY_PART1 + xpGained + MESSAGE_VICTORY_PART2;

        // Check for level up
        if (myPlayer.getLevel() > oldLevel) {
            victoryMsg += MESSAGE_VICTORY_LEVEL_UP_PART1 + myPlayer.getLevel() + MESSAGE_VICTORY_LEVEL_UP_PART2;
            myPCS.firePropertyChange(DungeonCrawlerLogic.PLAYER_LEVEL_UP_PROPERTY, oldLevel, myPlayer.getLevel());
        }

        myPCS.firePropertyChange(COMBAT_MESSAGE_PROPERTY, null, victoryMsg);
        System.out.println(victoryMsg);
    }

    /**
     * Performs a player attack action
     */
    public void performAttack() {
        if (!myInCombat || myCurrentCombatEnemy == null || !myIsPlayerTurn) {
            if (!myIsPlayerTurn) {
                System.out.println(MESSAGE_PLAYER_TURN_WAIT + myCurrentCombatEnemy.getName() + MESSAGE_PLAYER_TURN_WAIT_END);
                myPCS.firePropertyChange(COMBAT_MESSAGE_PROPERTY, null, MESSAGE_PLAYER_TURN_WAIT_SHORT);
            }
            return;
        }

        // Show attack selection dialog
        SwingUtilities.invokeLater(() -> {
            final JFrame topFrame = findTopFrame();
            if (topFrame == null) return;

            final CombatAttackDialog dialog = new CombatAttackDialog(topFrame, ATTACK_DIALOG_SCALE);
            final AttackType selectedAttack = dialog.showAndGetAttack();

            if (selectedAttack != null) {
                // Perform the attack
                final CombatManager.CombatResult result = myCombatManager.performPlayerAttack(selectedAttack, myCurrentCombatEnemy);
                System.out.println(result.myMessage);

                // Fire property change to update UI
                myPCS.firePropertyChange(COMBAT_MESSAGE_PROPERTY, null, result.myMessage);
                // Enemy's turn
                myIsPlayerTurn = false;
                performEnemyTurn();

            }
        });
    }

    /**
     * Performs an enemy turn
     */
    private void performEnemyTurn() {
        if (!myInCombat || myCurrentCombatEnemy == null || myIsPlayerTurn) return;

            // Determine delay based on enemy attack speed (faster enemies act quicker)
            final int enemySpeed = myCurrentCombatEnemy.getAttackSpeed();
            final int adjustedDelay = Math.max(ENEMY_TURN_MIN_DELAY_MS, ENEMY_TURN_BASE_DELAY_MS - (enemySpeed * ENEMY_SPEED_DELAY_MODIFIER_MS));

            // Delay enemy attack for better game feel
            new Thread(() -> {
                try {
                    Thread.sleep(adjustedDelay);

                    SwingUtilities.invokeLater(() -> {
                        CombatManager.CombatResult result;
                        if (myCurrentCombatEnemy == null || !myCurrentCombatEnemy.isAlive()) { //Checks if Enemy is alive still
                            endCombat(); // This will award XP and handle victory
                        } else {
                            if (myIsBlocking) {
                                final boolean blocked = myCombatManager.attemptBlock();
                                if (blocked) {
                                    result = myCombatManager.performBlockedEnemyAttack(myCurrentCombatEnemy, myPlayer);
                                } else {
                                    result = myCombatManager.performEnemyAttack(myCurrentCombatEnemy, myPlayer);
                                    result = new CombatManager.CombatResult(result.myHit, result.myDamage,
                                            MESSAGE_DEFENSE_FAILED_PREFIX + result.myMessage);
                                }
                                myIsBlocking = false;
                            } else {
                                result = myCombatManager.performEnemyAttack(myCurrentCombatEnemy, myPlayer);
                            }

                            System.out.println(result.myMessage);
                            myPCS.firePropertyChange(COMBAT_MESSAGE_PROPERTY, null, result.myMessage);

                            // Check if player is defeated
                            if (!myPlayer.isAlive()) {
                                System.out.println(MESSAGE_DEFEAT_PART1 + myCurrentCombatEnemy.getName());
                                myPCS.firePropertyChange(COMBAT_MESSAGE_PROPERTY, null, MESSAGE_DEFEAT_PART1 + myCurrentCombatEnemy.getName());
                                // Handle game over
                                endCombat();
                                myPCS.firePropertyChange(DungeonCrawlerLogic.GAME_OVER_PROPERTY, null, DungeonCrawlerLogic.GameEndingType.ENEMY);
                            } else {
                                // Player's turn now
                                myIsPlayerTurn = true;
                                myPCS.firePropertyChange(COMBAT_MESSAGE_PROPERTY, null, MESSAGE_YOUR_TURN_ACTION);
                            }
                        }
                    });
                } catch (final InterruptedException theE) {
                    Thread.currentThread().interrupt();
                }
            }).start();

    }

    /**
     * Opens the combat inventory dialog
     */
    public void openInventory() {
        if (!myInCombat || !myIsPlayerTurn) {
            if (myInCombat && !myIsPlayerTurn) {
                System.out.println(MESSAGE_PLAYER_TURN_WAIT + myCurrentCombatEnemy.getName() + MESSAGE_PLAYER_TURN_WAIT_END);
                myPCS.firePropertyChange(COMBAT_MESSAGE_PROPERTY, null, MESSAGE_PLAYER_TURN_WAIT_SHORT);
            }
            return;
        }

        // Check if inventory is empty
        if (myInventory.isEmpty()) {
            System.out.println(MESSAGE_INVENTORY_EMPTY);
            myPCS.firePropertyChange(COMBAT_MESSAGE_PROPERTY, null, MESSAGE_INVENTORY_EMPTY);
            return;
        }

        SwingUtilities.invokeLater(() -> {
            final JFrame topFrame = findTopFrame();
            if (topFrame == null) return;

            // Create a simple selection dialog since we don't have the CombatInventoryDialog implementation
            final List<Consumable> items = myInventory.getItems();
            final String[] itemNames = new String[items.size()];
            for (int i = 0; i < items.size(); i++) {
                itemNames[i] = items.get(i).getClass().getSimpleName() + " (" + (i + 1) + ")";
            }

            final String selection = (String) JOptionPane.showInputDialog(
                    topFrame,
                    DIALOG_ITEM_SELECTION_MESSAGE,
                    DIALOG_ITEM_SELECTION_TITLE,
                    JOptionPane.QUESTION_MESSAGE,
                    null,
                    itemNames,
                    itemNames[0]
            );

            if (selection != null) {
                // Find the selected item index
                int selectedIndex = -1;
                for (int i = 0; i < itemNames.length; i++) {
                    if (itemNames[i].equals(selection)) {
                        selectedIndex = i;
                        break;
                    }
                }

                if (selectedIndex >= 0 && selectedIndex < items.size()) {
                    final Consumable selectedItem = items.get(selectedIndex);

                    // Use the item
                    final String itemType = selectedItem.getClass().getSimpleName();

                    if (itemType.equals(ITEM_TYPE_HEALTH_POTION) || itemType.equals(ITEM_TYPE_POTION)) {
                        final CombatManager.CombatResult result = myCombatManager.useHealthPotion(myPlayer);
                        System.out.println(result.myMessage);
                        myPCS.firePropertyChange(COMBAT_MESSAGE_PROPERTY, null, result.myMessage);

                        // Remove item from inventory
                        myInventory.remove(selectedItem);
                        myMainLogic.getCurrentRoom().removeObject(selectedItem);
                        // Fire inventory changed event
                        myPCS.firePropertyChange(INVENTORY_CHANGED_PROPERTY, null, myInventory);

                        // Enemy's turn
                        myIsPlayerTurn = false;
                        performEnemyTurn();
                    } else {
                        System.out.println(MESSAGE_INVALID_ITEM_IN_COMBAT);
                        myPCS.firePropertyChange(COMBAT_MESSAGE_PROPERTY, null, MESSAGE_INVALID_ITEM_IN_COMBAT);
                    }
                }
            }
        });
    }

    /**
     * Performs a block action
     */
    public void performBlock() {
        if ((!myInCombat || !myIsPlayerTurn) && (myCurrentCombatEnemy != null)) {
            if (!myIsPlayerTurn) {
                System.out.println(MESSAGE_PLAYER_TURN_WAIT + myCurrentCombatEnemy.getName() + MESSAGE_PLAYER_TURN_WAIT_END);
                myPCS.firePropertyChange(COMBAT_MESSAGE_PROPERTY, null, MESSAGE_PLAYER_TURN_WAIT_SHORT);
            }
            return;
        }

        myIsBlocking = true;
        System.out.println(MESSAGE_BLOCK_STANCE_PART1 + myCombatManager.getCurrentBlockChance() + MESSAGE_BLOCK_STANCE_PART2);
        myPCS.firePropertyChange(COMBAT_MESSAGE_PROPERTY, null,
                MESSAGE_BLOCK_STANCE_SHORT_PART1 + myCombatManager.getCurrentBlockChance() + MESSAGE_BLOCK_STANCE_PART2);

        // Enemy's turn
        myIsPlayerTurn = false;
        performEnemyTurn();
    }

    /**
     * Attempts to run from combat
     */
    public void runFromCombat() {
        if (!myInCombat || myCurrentCombatEnemy == null) return;

        // Use the combat manager to determine if escape is successful
        final boolean canEscape = myCombatManager.canRunFromCombat(myCurrentCombatEnemy);

        if (canEscape) {
            System.out.println(MESSAGE_FLEE_SUCCESS);
            myPCS.firePropertyChange(COMBAT_MESSAGE_PROPERTY, null, MESSAGE_FLEE_SUCCESS_UI);

            // Mark the enemy as "fled from" so it won't chase or initiate combat
            if (myCurrentCombatEnemy != null) {
                // Set the enemy's health to 0 to effectively "remove" it
                myCurrentCombatEnemy.setHealth(DEFEATED_ENEMY_HEALTH);

                // Move the enemy far off-screen so it won't interfere
                myCurrentCombatEnemy.setX(OFFSCREEN_POSITION);
                myCurrentCombatEnemy.setY(OFFSCREEN_POSITION);

                System.out.println(MESSAGE_ENEMY_DISABLED_LOG + myCurrentCombatEnemy.getName() + MESSAGE_ENEMY_DISABLED_LOG_END);
            }

            endCombat();
        } else {
            System.out.println(MESSAGE_FLEE_FAIL_PART1 + myCurrentCombatEnemy.getName() + MESSAGE_FLEE_FAIL_PART2);
            myPCS.firePropertyChange(COMBAT_MESSAGE_PROPERTY, null,
                    MESSAGE_FLEE_FAIL_PART1 + myCurrentCombatEnemy.getName() + MESSAGE_FLEE_FAIL_PART2);

            // Failed escape counts as a turn, enemy attacks
            myIsPlayerTurn = false;
            performEnemyTurn();
        }
    }

    /**
     * Uses a specific inventory item (called from inventory grid)
     */
    public void useSpecificInventoryItem(final Consumable theSelectedItem) {
        if (!myInCombat || !myIsPlayerTurn) {
            if (myInCombat && !myIsPlayerTurn) {
                System.out.println(MESSAGE_PLAYER_TURN_WAIT + myCurrentCombatEnemy.getName() + MESSAGE_PLAYER_TURN_WAIT_END);
                myPCS.firePropertyChange(COMBAT_MESSAGE_PROPERTY, null, MESSAGE_PLAYER_TURN_WAIT_SHORT);
            }
            return;
        }

        if (theSelectedItem == null) {
            return;
        }

        // Use the item
        final String itemType = theSelectedItem.getClass().getSimpleName();

        if (!(itemType.equals(ITEM_TYPE_HEALTH_POTION) || itemType.equals(ITEM_TYPE_BOMB))) {
            System.out.println(MESSAGE_INVALID_ITEM_IN_COMBAT);
            myPCS.firePropertyChange(COMBAT_MESSAGE_PROPERTY, null, MESSAGE_INVALID_ITEM_IN_COMBAT);
        } else {
            if (itemType.equals(ITEM_TYPE_HEALTH_POTION)) {
                final CombatManager.CombatResult result = myCombatManager.useHealthPotion(myPlayer);
                System.out.println(result.myMessage);
                myPCS.firePropertyChange(COMBAT_MESSAGE_PROPERTY, null, result.myMessage);
            } else {

                final CombatManager.CombatResult result = myCombatManager.useBomb(myCurrentCombatEnemy);
                System.out.println(result.myMessage);
                myPCS.firePropertyChange(COMBAT_MESSAGE_PROPERTY, null, result.myMessage);
            }
            // Remove item from inventory
            myInventory.remove(theSelectedItem);
            myMainLogic.getCurrentRoom().removeObject(theSelectedItem);
            // Fire inventory changed event
            myPCS.firePropertyChange(INVENTORY_CHANGED_PROPERTY, null, myInventory);

            // Enemy's turn
            myIsPlayerTurn = false;
            performEnemyTurn();


        }
    }

    /**
     * Finds the top-level JFrame for dialog display
     */
    private JFrame findTopFrame() {
        // Find the top-level JFrame
        for (final java.awt.Window window : java.awt.Window.getWindows()) {
            if (window instanceof JFrame && window.isVisible()) {
                return (JFrame) window;
            }
        }
        return null;
    }
}
package drippyspelunk.model.dungeon;

import drippyspelunk.model.dungeon.entity.asset.Consumable;
import drippyspelunk.model.dungeon.entity.dungeoncharacter.Enemy;
import drippyspelunk.model.dungeon.entity.dungeoncharacter.Player;
import drippyspelunk.model.dungeon.combat.CombatManager;
import drippyspelunk.view.combat.CombatAttackDialog;
import drippyspelunk.view.combat.CombatAttackDialog.AttackType;
import drippyspelunk.view.combat.CombatInventoryDialog;
import drippyspelunk.model.dungeon.entity.Inventory;

import javax.swing.*;
import java.awt.Point;
import java.beans.PropertyChangeSupport;
import java.util.List;

/**
 * Handles all combat-related logic for the Dungeon Crawler game.
 *
 * @author David Norman
 * @version 1.0
 */
public class CombatLogic {

    // Combat positioning constants - positioned under health bars
    private static final int COMBAT_PLAYER_X = 130;  // centered under player health bar
    private static final int COMBAT_PLAYER_Y = 200;   // moved down to be under health bar
    private static final int COMBAT_ENEMY_X = 310;   // moved further right to be under enemy health bar
    private static final int COMBAT_ENEMY_Y = 160;    // moved down to be visible under health bar

    // Combat state fields
    private boolean myInCombat = false;
    private Enemy myCurrentCombatEnemy = null;
    private Point myPlayerPreCombatPosition = null;
    private Point myEnemyPreCombatPosition = null;
    private Room myPreCombatRoom = null; // Store the room before combat

    // Combat system fields
    private CombatManager myCombatManager;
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
    public CombatLogic(PropertyChangeSupport pcs, Player player, Inventory<Consumable> inventory,
                       DungeonCrawlerLogic mainLogic) {
        myPCS = pcs;
        myPlayer = player;
        myInventory = inventory;
        myMainLogic = mainLogic;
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
    public void startCombat(Enemy theEnemy) {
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
        String combatStartMsg = "Combat started with " + theEnemy.getName();
        if (theEnemy.getLevel() > 1) {
            combatStartMsg += " (Level " + theEnemy.getLevel() + " " + theEnemy.getCharacterClass() + ")";
        }

        // Add turn order information
        String turnOrderMsg;
        if (myIsPlayerTurn) {
            turnOrderMsg = "You attack first! (Your speed: " + myPlayer.getAttackSpeed() +
                    " vs " + theEnemy.getName() + "'s speed: " + theEnemy.getAttackSpeed() + ")";
        } else {
            turnOrderMsg = theEnemy.getName() + " attacks first! (Their speed: " + theEnemy.getAttackSpeed() +
                    " vs your speed: " + myPlayer.getAttackSpeed() + ")";
        }

        combatStartMsg += "! " + turnOrderMsg;
        System.out.println(combatStartMsg);

        // Fire property change to notify UI
        myPCS.firePropertyChange(DungeonCrawlerLogic.COMBAT_STATE_CHANGED_PROPERTY, false, true);
        myPCS.firePropertyChange(DungeonCrawlerLogic.COMBAT_ENEMY_PROPERTY, null, theEnemy);
        myPCS.firePropertyChange("combatMessage", null, combatStartMsg);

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

        System.out.println("Combat ended");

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
    private boolean determineFirstTurn(Player thePlayer, Enemy theEnemy) {
        int playerSpeed = thePlayer.getAttackSpeed();
        int enemySpeed = theEnemy.getAttackSpeed();

        if (playerSpeed > enemySpeed) {
            System.out.println("Player is faster! (Speed: " + playerSpeed + " vs " + enemySpeed + ")");
            return true;
        } else if (enemySpeed > playerSpeed) {
            System.out.println("Enemy is faster! (Speed: " + enemySpeed + " vs " + playerSpeed + ")");
            return false;
        } else {
            // Equal speed - random determination with slight player advantage
            boolean playerFirst = Math.random() < 0.6; // 60% chance for player on ties
            System.out.println("Equal speed! " + (playerFirst ? "Player" : "Enemy") + " wins initiative.");
            return playerFirst;
        }
    }

    /**
     * Awards experience to the player for defeating an enemy
     */
    private void awardExperienceForVictory(Enemy defeatedEnemy) {
        if (myCombatManager == null) return;

        int xpGained = myCombatManager.calculateExperienceGain(defeatedEnemy);
        int oldLevel = myPlayer.getLevel();

        myPlayer.addExperience(xpGained);

        String victoryMsg = "Victory! Gained " + xpGained + " XP.";

        // Check for level up
        if (myPlayer.getLevel() > oldLevel) {
            victoryMsg += " LEVEL UP! Now level " + myPlayer.getLevel() + "!";
            myPCS.firePropertyChange(DungeonCrawlerLogic.PLAYER_LEVEL_UP_PROPERTY, oldLevel, myPlayer.getLevel());
        }

        myPCS.firePropertyChange("combatMessage", null, victoryMsg);
        System.out.println(victoryMsg);
    }

    /**
     * Performs a player attack action
     */
    public void performAttack() {
        if (!myInCombat || myCurrentCombatEnemy == null || !myIsPlayerTurn) {
            if (!myIsPlayerTurn) {
                System.out.println("It's not your turn! Wait for " + myCurrentCombatEnemy.getName() + " to finish their attack.");
                myPCS.firePropertyChange("combatMessage", null, "Wait for your turn!");
            }
            return;
        }

        // Show attack selection dialog
        SwingUtilities.invokeLater(() -> {
            JFrame topFrame = findTopFrame();
            if (topFrame == null) return;

            CombatAttackDialog dialog = new CombatAttackDialog(topFrame, 1); // Using scale 1
            AttackType selectedAttack = dialog.showAndGetAttack();

            if (selectedAttack != null) {
                // Perform the attack
                CombatManager.CombatResult result = myCombatManager.performPlayerAttack(selectedAttack, myCurrentCombatEnemy);
                System.out.println(result.message);

                // Fire property change to update UI
                myPCS.firePropertyChange("combatMessage", null, result.message);

                // Check if enemy is defeated
                if (!myCurrentCombatEnemy.isAlive()) {
                    endCombat(); // This will award XP and handle victory
                } else {
                    // Enemy's turn
                    myIsPlayerTurn = false;
                    performEnemyTurn();
                }
            }
        });
    }

    /**
     * Performs an enemy turn
     */
    private void performEnemyTurn() {
        if (!myInCombat || myCurrentCombatEnemy == null || myIsPlayerTurn) return;

        // Determine delay based on enemy attack speed (faster enemies act quicker)
        int baseDelay = 1500; // Base 1.5 seconds
        int enemySpeed = myCurrentCombatEnemy.getAttackSpeed();
        int adjustedDelay = Math.max(500, baseDelay - (enemySpeed * 100)); // Faster enemies = shorter delay

        // Delay enemy attack for better game feel
        new Thread(() -> {
            try {
                Thread.sleep(adjustedDelay);

                SwingUtilities.invokeLater(() -> {
                    CombatManager.CombatResult result;

                    if (myIsBlocking) {
                        boolean blocked = myCombatManager.attemptBlock();
                        if (blocked) {
                            result = myCombatManager.performBlockedEnemyAttack(myCurrentCombatEnemy, myPlayer);
                        } else {
                            result = myCombatManager.performEnemyAttack(myCurrentCombatEnemy, myPlayer);
                            result = new CombatManager.CombatResult(result.hit, result.damage,
                                    "Block failed! " + result.message);
                        }
                        myIsBlocking = false;
                    } else {
                        result = myCombatManager.performEnemyAttack(myCurrentCombatEnemy, myPlayer);
                    }

                    System.out.println(result.message);
                    myPCS.firePropertyChange("combatMessage", null, result.message);

                    // Check if player is defeated
                    if (!myPlayer.isAlive()) {
                        System.out.println("Defeat! You have been slain by " + myCurrentCombatEnemy.getName());
                        myPCS.firePropertyChange("combatMessage", null, "Defeat! You have been slain by " + myCurrentCombatEnemy.getName());
                        // Handle game over
                        endCombat();
                        myPCS.firePropertyChange(DungeonCrawlerLogic.GAME_OVER_PROPERTY, null, null);
                    } else {
                        // Player's turn now
                        myIsPlayerTurn = true;
                        myPCS.firePropertyChange("combatMessage", null, "Your turn! Choose your action.");
                    }
                });
            } catch (InterruptedException e) {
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
                System.out.println("It's not your turn! Wait for " + myCurrentCombatEnemy.getName() + " to finish their attack.");
                myPCS.firePropertyChange("combatMessage", null, "Wait for your turn!");
            }
            return;
        }

        // Check if inventory is empty
        if (myInventory.isEmpty()) {
            System.out.println("Inventory is empty!");
            myPCS.firePropertyChange("combatMessage", null, "Inventory is empty!");
            return;
        }

        SwingUtilities.invokeLater(() -> {
            JFrame topFrame = findTopFrame();
            if (topFrame == null) return;

            // Create a simple selection dialog since we don't have the CombatInventoryDialog implementation
            List<Consumable> items = myInventory.getItems();
            String[] itemNames = new String[items.size()];
            for (int i = 0; i < items.size(); i++) {
                itemNames[i] = items.get(i).getClass().getSimpleName() + " (" + (i + 1) + ")";
            }

            String selection = (String) JOptionPane.showInputDialog(
                    topFrame,
                    "Choose an item to use:",
                    "Combat Inventory",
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
                    Consumable selectedItem = items.get(selectedIndex);

                    // Use the item
                    String itemType = selectedItem.getClass().getSimpleName();

                    if (itemType.equals("HealthPotion") || itemType.equals("Potion")) {
                        CombatManager.CombatResult result = myCombatManager.useHealthPotion(myPlayer);
                        System.out.println(result.message);
                        myPCS.firePropertyChange("combatMessage", null, result.message);

                        // Remove item from inventory
                        myInventory.remove(selectedItem);
                        myMainLogic.getCurrentRoom().removeObject(selectedItem);
                        // Fire inventory changed event
                        myPCS.firePropertyChange("inventoryChanged", null, myInventory);

                        // Enemy's turn
                        myIsPlayerTurn = false;
                        performEnemyTurn();
                    } else if (itemType.equals("Bomb")) {
                        // Bomb deals fixed damage to enemy
                        int bombDamage = 50;
                        myCurrentCombatEnemy.takeDamage(bombDamage);
                        String message = "Bomb explodes for " + bombDamage + " damage!";

                        if (!myCurrentCombatEnemy.isAlive()) {
                            message += " " + myCurrentCombatEnemy.getName() + " is defeated!";
                        }

                        System.out.println(message);
                        myPCS.firePropertyChange("combatMessage", null, message);

                        // Remove item from inventory
                        myInventory.remove(selectedItem);
                        myMainLogic.getCurrentRoom().removeObject(selectedItem);

                        if (!myCurrentCombatEnemy.isAlive()) {
                            endCombat(); // This will award XP
                        } else {
                            // Enemy's turn
                            myIsPlayerTurn = false;
                            performEnemyTurn();
                        }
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
                System.out.println("It's not your turn! Wait for " + myCurrentCombatEnemy.getName() + " to finish their attack.");
                myPCS.firePropertyChange("combatMessage", null, "Wait for your turn!");
            }
            return;
        }

        myIsBlocking = true;
        System.out.println("Preparing to block... (Current block chance: " + myCombatManager.getCurrentBlockChance() + "%)");
        myPCS.firePropertyChange("combatMessage", null,
                "Blocking stance! (Block chance: " + myCombatManager.getCurrentBlockChance() + "%)");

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
        boolean canEscape = myCombatManager.canRunFromCombat(myCurrentCombatEnemy);

        if (canEscape) {
            System.out.println("Successfully fled from combat!");
            myPCS.firePropertyChange("combatMessage", null, "You successfully flee from combat!");

            // Mark the enemy as "fled from" so it won't chase or initiate combat
            if (myCurrentCombatEnemy != null) {
                // Set the enemy's health to 0 to effectively "remove" it
                myCurrentCombatEnemy.setHealth(0);

                // Move the enemy far off-screen so it won't interfere
                myCurrentCombatEnemy.setX(-1000);
                myCurrentCombatEnemy.setY(-1000);

                System.out.println("Enemy " + myCurrentCombatEnemy.getName() + " has been disabled");
            }

            endCombat();
        } else {
            System.out.println("Failed to escape! " + myCurrentCombatEnemy.getName() + " blocks your path!");
            myPCS.firePropertyChange("combatMessage", null,
                    "Failed to escape! " + myCurrentCombatEnemy.getName() + " blocks your path!");

            // Failed escape counts as a turn, enemy attacks
            myIsPlayerTurn = false;
            performEnemyTurn();
        }
    }

    /**
     * Uses a specific inventory item (called from inventory grid)
     */
    public void useSpecificInventoryItem(Consumable theSelectedItem) {
        if (!myInCombat || !myIsPlayerTurn) {
            if (myInCombat && !myIsPlayerTurn) {
                System.out.println("It's not your turn! Wait for " + myCurrentCombatEnemy.getName() + " to finish their attack.");
                myPCS.firePropertyChange("combatMessage", null, "Wait for your turn!");
            }
            return;
        }

        if (theSelectedItem == null) {
            return;
        }

        // Use the item
        String itemType = theSelectedItem.getClass().getSimpleName();

        if (itemType.equals("HealthPotion") || itemType.equals("Potion")) {
            CombatManager.CombatResult result = myCombatManager.useHealthPotion(myPlayer);
            System.out.println(result.message);
            myPCS.firePropertyChange("combatMessage", null, result.message);

            // Remove item from inventory
            myInventory.remove(theSelectedItem);
            myMainLogic.getCurrentRoom().removeObject(theSelectedItem);
            // Fire inventory changed event
            myPCS.firePropertyChange("inventoryChanged", null, myInventory);

            // Enemy's turn
            myIsPlayerTurn = false;
            performEnemyTurn();
        } else if (itemType.equals("Bomb")) {
            // Bomb deals fixed damage to enemy
            int bombDamage = 50;
            myCurrentCombatEnemy.takeDamage(bombDamage);
            String message = "Bomb explodes for " + bombDamage + " damage!";

            if (!myCurrentCombatEnemy.isAlive()) {
                message += " " + myCurrentCombatEnemy.getName() + " is defeated!";
            }

            System.out.println(message);
            myPCS.firePropertyChange("combatMessage", null, message);

            // Remove item from inventory
            myInventory.remove(theSelectedItem);
            myMainLogic.getCurrentRoom().removeObject(theSelectedItem);

            if (!myCurrentCombatEnemy.isAlive()) {
                endCombat(); // This will award XP
            } else {
                // Enemy's turn
                myIsPlayerTurn = false;
                performEnemyTurn();
            }
        }
    }

    /**
     * Finds the top-level JFrame for dialog display
     */
    private JFrame findTopFrame() {
        // Find the top-level JFrame
        for (java.awt.Window window : java.awt.Window.getWindows()) {
            if (window instanceof JFrame && window.isVisible()) {
                return (JFrame) window;
            }
        }
        return null;
    }
}
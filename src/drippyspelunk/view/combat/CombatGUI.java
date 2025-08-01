//package drippyspelunk.view.combat;
//
//import drippyspelunk.controller.core.StateManager;
//
//import javax.swing.*;
//import java.awt.*;
//
///**
// * An unfinished GUI that displays a placeholder for player and enemy sprites, buttons for "Attack", "Inventory", and
// * "Run". There is also a temporary back to dungeon button for debugging purposes.
// *
// * @author David Norman
// * @version 1.0
// */
//public class CombatGUI extends JPanel {
//
//    public CombatGUI(int guiScale) {
//        setPreferredSize(new Dimension(480 * guiScale, 360 * guiScale));
//        setBackground(Color.WHITE);
//        setLayout(null);
//
//        // Back Button
//        JButton backButton = new JButton("Back to Dungeon");
//        backButton.setBounds(50, 50, 200, 40);
//        backButton.addActionListener(e -> {
//            System.out.println("Returning to Dungeon Crawler...");
//            StateManager.getInstance().goToDungeonCrawler();
//        });
//        add(backButton);
//
//        // Player sprite placeholder
//        JLabel playerSprite = new JLabel("Player");
//        playerSprite.setOpaque(true);
//        playerSprite.setBackground(Color.LIGHT_GRAY);
//        playerSprite.setHorizontalAlignment(SwingConstants.CENTER);
//        playerSprite.setBorder(BorderFactory.createLineBorder(Color.BLACK));
//        playerSprite.setBounds(50, 250, 100, 100); // bottom-left corner
//        add(playerSprite);
//
//        // Enemy sprite placeholder
//        JLabel enemySprite = new JLabel("Enemy");
//        enemySprite.setOpaque(true);
//        enemySprite.setBackground(Color.PINK);
//        enemySprite.setHorizontalAlignment(SwingConstants.CENTER);
//        enemySprite.setBorder(BorderFactory.createLineBorder(Color.BLACK));
//        enemySprite.setBounds(330, 30, 100, 100); // top-right corner
//        add(enemySprite);
//
//        // Attack Button
//        JButton attackButton = new JButton("Attack");
//        attackButton.setBounds(50, 360 * guiScale - 60, 100, 40);
//        add(attackButton);
//
//        // Inventory Button
//        JButton inventoryButton = new JButton("Inventory");
//        inventoryButton.setBounds(160, 360 * guiScale - 60, 120, 40);
//        add(inventoryButton);
//
//        // Run Button
//        JButton runButton = new JButton("Run");
//        runButton.setBounds(290, 360 * guiScale - 60, 100, 40);
//        add(runButton);
//    }
//}
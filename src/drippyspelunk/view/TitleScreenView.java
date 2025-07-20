// File: TitleScreenView.java
package drippyspelunk.view;

import drippyspelunk.model.menu.TitleScreenLogic;

import javax.swing.*;
import java.awt.*;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;

/**
 * A really bad title screen.
 *
 * @author Devin Arroyo
 * @version 1.0
 */
public class TitleScreenView extends JPanel implements PropertyChangeListener {

    private final TitleScreenLogic myModel;
    private final JLabel myTitleLabel;
    private final JButton myStartButton;
    private final JButton myLoadButton;
    private final JButton myExitButton;

    // Constructor accepts logical dimensions and guiScale
    public TitleScreenView(TitleScreenLogic theModel, int theLogicalWidth, int theLogicalHeight) {
        myModel = theModel;
        myModel.addPropertyChangeListener(this);

        setLayout(new BorderLayout());
        setPreferredSize(new Dimension(theLogicalWidth, theLogicalHeight));

        // Title Label (North)
        myTitleLabel = new JLabel(myModel.getGameTitle(), SwingConstants.CENTER);
        myTitleLabel.setForeground(Color.YELLOW);
        add(myTitleLabel, BorderLayout.NORTH);

        // Button Panel (Center)
        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new BoxLayout(buttonPanel, BoxLayout.Y_AXIS));
        buttonPanel.setOpaque(false);

        // Create buttons
        myStartButton = new JButton("Start Game");
        myLoadButton = new JButton("Load");
        myExitButton = new JButton("Exit Game");

        styleButton(myStartButton);
        styleButton(myLoadButton);
        styleButton(myExitButton);

        buttonPanel.add(Box.createVerticalGlue());
        buttonPanel.add(myStartButton);
        buttonPanel.add(myLoadButton);
        buttonPanel.add(myExitButton);
        buttonPanel.add(Box.createVerticalGlue());

        add(buttonPanel, BorderLayout.CENTER);

    }

    private void styleButton(JButton button) {
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        button.setForeground(Color.BLACK);
        button.setBackground(Color.WHITE);
        button.setFocusPainted(false);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;

        g2d.setColor(Color.DARK_GRAY);
        g2d.fillRect(0, 0, getWidth(), getHeight());
    }

    public void render(long currentTime) {
        repaint();
    }

    public JButton getStartGameButton() {
        return myStartButton;
    }

    public JButton getLoadButton() {
        return myLoadButton;
    }

    public JButton getExitGameButton() {
        return myExitButton;
    }

    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        if (evt.getPropertyName().equals(TitleScreenLogic.GAME_TITLE_PROPERTY)) {
            myTitleLabel.setText((String) evt.getNewValue());
        }
        repaint();
    }
}
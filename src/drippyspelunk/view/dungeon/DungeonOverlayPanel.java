package drippyspelunk.view.dungeon;

import javax.swing.*;
import java.awt.*;

/**
 * A semi-transparent overlay panel with a gradient background and game title,
 * designed to be displayed on top of other layers in a JLayeredPane for the Dungeon Crawler.
 *
 * @author Devin Arroyo
 * @author David Norman
 * @version 1.2
 */
public class DungeonOverlayPanel extends JPanel { // Class name changed

    private final int myLogicalWidth;
    private final int myLogicalHeight;

    public DungeonOverlayPanel(int theLogicalWidth, int theLogicalHeight) {
        myLogicalWidth = theLogicalWidth;
        myLogicalHeight = theLogicalHeight;

        setOpaque(false);
        setLayout(new BorderLayout());

        JPanel textPanel = new JPanel();
        textPanel.setPreferredSize(new Dimension((theLogicalWidth / 4), theLogicalHeight));
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
        textPanel.setOpaque(false);

        JTextField titleBox = new JTextField("DRIPPY SPELUNK IS PAUSED");
        JTextField textBox1 = new JTextField("RESUME GAME: P");
        JTextField textBox2 = new JTextField("SAVE GAME: S");
        JTextField textBox3 = new JTextField("LOAD GAME: L");
        JTextField textBox4 = new JTextField("RETURN TO MAIN MENU: ESC");

        styleTextField(titleBox);
        styleTextField(textBox1);
        styleTextField(textBox2);
        styleTextField(textBox3);
        styleTextField(textBox4);

        textPanel.add(titleBox);
        textPanel.add(textBox1);
        textPanel.add(textBox2);
        textPanel.add(textBox3);
        textPanel.add(textBox4);

        add(textPanel, BorderLayout.WEST);

        JPanel controlPanel = new JPanel();
        controlPanel.setPreferredSize(new Dimension(((theLogicalWidth * 3) * 4), theLogicalHeight));
        controlPanel.setOpaque(true);

        controlPanel.setBackground(new Color(100, 0, 0, 25));
        add(controlPanel, BorderLayout.CENTER);
    }

    private void styleTextField(JTextField theTextField) {
        theTextField.setAlignmentX(Component.CENTER_ALIGNMENT);
        theTextField.setForeground(Color.WHITE);
        theTextField.setFont(new Font("Arial", Font.BOLD, 12));
        theTextField.setEditable(false);
        theTextField.setFocusable(false);

        theTextField.setOpaque(false);
        theTextField.setBorder(null);
        theTextField.setHorizontalAlignment(JTextField.CENTER);

    }

    @Override
    protected void paintComponent(Graphics theGraphics) {
        super.paintComponent(theGraphics);

        Graphics2D g2d = (Graphics2D) theGraphics.create();

        // Gradient Background
        Color startColor = new Color(0, 0, 0, 255);
        Color endColor = new Color(50, 50, 50, 150);
        GradientPaint gradientPaint = new GradientPaint(0, 0, startColor, ((float) myLogicalWidth / 4), 0, endColor);
        g2d.setPaint(gradientPaint);
        g2d.fillRect(0, 0, (myLogicalWidth / 4), myLogicalHeight);


        g2d.dispose();
    }
}
package drippyspelunk.view.dungeon;

import drippyspelunk.controller.sprite.SpriteManager;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;
import java.awt.geom.Rectangle2D;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * A semi-transparent overlay panel with a gradient background and game title,
 * designed to be displayed on top of other layers in a JLayeredPane for the Dungeon Crawler.
 *
 * @author Devin Arroyo
 * @author David Norman
 * @version 1.4
 */
public class DungeonOverlayPanel extends JPanel {

    public enum OverlayButtonAction {
        RESUME_GAME("Resume"),
        QUICK_SAVE("Quick Save"),
        SAVE_GAME("Save Game"),
        TITLE("Title"),
        QUIT("Quit");

        private final String myButtonText;

        OverlayButtonAction(final String theButtonText) {
            myButtonText = theButtonText;
        }

        public String getButtonText() {
            return myButtonText;
        }
    }

    private final int myLogicalWidth;
    private final int myLogicalHeight;
    private final int myGuiScale;
    private int myOverlayAnimationFrame;

    private static final int BASE_FONT_SIZE = 14;
    private static final int BASE_BUTTON_WIDTH = 100;
    private static final int BASE_BUTTON_HEIGHT = 40;
    private static final int BUTTON_SPACING = 10;
    private static final int VERTICAL_PADDING = 20;
    private static final int IMAGE_BASE_SIZE = 360;

    private static final String FONT_NAME = "SansSerif";

    private static final Color DEFAULT_BUTTON_COLOR = new Color(50, 50, 50, 150);
    private static final Color HOVER_BUTTON_COLOR = new Color(70, 70, 70, 200);
    private static final Color PRESSED_BUTTON_COLOR = new Color(30, 30, 30, 220);

    private final JButton myResumeGameButton;
    private final JButton myQuickSaveButton;
    private final JButton mySaveGameButton;
    private final JButton myTitleButton;
    private final JButton myQuitButton;

    public DungeonOverlayPanel(final int theLogicalWidth, final int theLogicalHeight, final int theGuiScale) {
        myLogicalWidth = theLogicalWidth;
        myLogicalHeight = theLogicalHeight;
        myGuiScale = theGuiScale;

        setOpaque(false);
        setLayout(new BorderLayout());

        final JPanel textPanel = new JPanel();
        textPanel.setPreferredSize(new Dimension((theLogicalWidth / 4) * theGuiScale, theLogicalHeight * theGuiScale));
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
        textPanel.setOpaque(false);

        myResumeGameButton = createStyledButton(OverlayButtonAction.RESUME_GAME);
        myQuickSaveButton = createStyledButton(OverlayButtonAction.QUICK_SAVE);
        mySaveGameButton = createStyledButton(OverlayButtonAction.SAVE_GAME);
        myTitleButton = createStyledButton(OverlayButtonAction.TITLE);
        myQuitButton = createStyledButton(OverlayButtonAction.QUIT);

        final int buttonSpacing = BUTTON_SPACING * myGuiScale;
        final int verticalPadding = VERTICAL_PADDING * myGuiScale;

        textPanel.add(Box.createVerticalStrut(verticalPadding));
        textPanel.add(myResumeGameButton);
        textPanel.add(Box.createVerticalStrut(buttonSpacing));
        textPanel.add(myQuickSaveButton);
        textPanel.add(Box.createVerticalStrut(buttonSpacing));
        textPanel.add(mySaveGameButton);
        textPanel.add(Box.createVerticalStrut(buttonSpacing));
        textPanel.add(myTitleButton);
        textPanel.add(Box.createVerticalStrut(buttonSpacing));
        textPanel.add(myQuitButton);
        textPanel.add(Box.createVerticalStrut(verticalPadding));

        add(textPanel, BorderLayout.WEST);

        final JPanel animationPlaceholder = new JPanel() {
            @Override
            protected void paintComponent(final Graphics theGraphics) {
                super.paintComponent(theGraphics);
            }
        };
        animationPlaceholder.setPreferredSize(new Dimension((theLogicalWidth * 3) / 4, theLogicalHeight));
        animationPlaceholder.setOpaque(false);
        add(animationPlaceholder, BorderLayout.CENTER);

        myOverlayAnimationFrame = 0;
    }

    private JButton createStyledButton(final OverlayButtonAction theAction) {
        final JButton button = new JButton(theAction.getButtonText());

        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        button.setForeground(Color.WHITE);
        button.setBackground(DEFAULT_BUTTON_COLOR);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createLineBorder(Color.BLACK, 2));
        button.setOpaque(true);

        button.setFont(new Font(FONT_NAME, Font.BOLD, BASE_FONT_SIZE * myGuiScale));
        final Dimension buttonSize = new Dimension(BASE_BUTTON_WIDTH * myGuiScale, BASE_BUTTON_HEIGHT * myGuiScale);
        button.setPreferredSize(buttonSize);
        button.setMaximumSize(buttonSize);

        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(final MouseEvent theEvent) {
                button.setBackground(HOVER_BUTTON_COLOR);
            }

            @Override
            public void mouseExited(final MouseEvent theEvent) {
                button.setBackground(DEFAULT_BUTTON_COLOR);
            }

            @Override
            public void mousePressed(final MouseEvent theEvent) {
                button.setBackground(PRESSED_BUTTON_COLOR);
            }

            @Override
            public void mouseReleased(final MouseEvent theEvent) {
                if (button.contains(theEvent.getPoint())) {
                    button.setBackground(HOVER_BUTTON_COLOR);
                } else {
                    button.setBackground(DEFAULT_BUTTON_COLOR);
                }
            }
        });

        button.setActionCommand(theAction.name());

        return button;
    }

    public void setActionListener(final ActionListener theController) {
        myResumeGameButton.addActionListener(theController);
        myQuickSaveButton.addActionListener(theController);
        mySaveGameButton.addActionListener(theController);
        myTitleButton.addActionListener(theController);
        myQuitButton.addActionListener(theController);
    }

    public void setOverlayAnimationFrame(final int theFrame) {
        myOverlayAnimationFrame = theFrame;
    }

    @Override
    protected void paintComponent(final Graphics theGraphics) {
        super.paintComponent(theGraphics);
        final Graphics2D g2d = (Graphics2D) theGraphics.create();

        renderLeftPanelBackground(g2d);
        renderAnimatedImage(g2d);

        g2d.dispose();
    }

    private void renderLeftPanelBackground(final Graphics2D theGraphics) {
        final int leftPanelWidth = myLogicalWidth / 4;
        final ImageIcon backgroundSprite = SpriteManager.getSprite("overlay_background_left");
        if (backgroundSprite != null) {
            final Image backgroundImage = backgroundSprite.getImage();
            theGraphics.drawImage(backgroundImage, 0, 0, leftPanelWidth * myGuiScale, myLogicalHeight * myGuiScale, this);
        }
        final Color startColor = new Color(0, 0, 0, 255);
        final Color endColor = new Color(50, 50, 50, 150);
        final GradientPaint gradientPaint = new GradientPaint(0, 0, startColor, (float) leftPanelWidth * myGuiScale, 0, endColor);
        theGraphics.setPaint(gradientPaint);
        theGraphics.fillRect(0, 0, leftPanelWidth * myGuiScale, myLogicalHeight * myGuiScale);
    }

    private void renderAnimatedImage(final Graphics2D theGraphics) {
        final String spriteIdentifier = "overlay_background_right_normal_" + myOverlayAnimationFrame;
        final ImageIcon spriteIcon = SpriteManager.getSprite(spriteIdentifier);
        if (spriteIcon != null) {
            final int imageWidth = IMAGE_BASE_SIZE * myGuiScale;
            final int imageHeight = IMAGE_BASE_SIZE * myGuiScale;
            final int x = getWidth() - imageWidth;
            final int y = (getHeight() - imageHeight) / 2;
            theGraphics.drawImage(spriteIcon.getImage(), x, y, imageWidth, imageHeight, this);
        } else {
            theGraphics.setColor(Color.RED);
            theGraphics.fill(new Rectangle2D.Double(myLogicalWidth / 4.0 * myGuiScale, 0, myLogicalWidth * 3.0 / 4.0 * myGuiScale, myLogicalHeight * myGuiScale));
        }
    }
}
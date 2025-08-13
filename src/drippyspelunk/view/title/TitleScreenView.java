package drippyspelunk.view.title;

import drippyspelunk.model.menu.TitleScreenLogic;
import drippyspelunk.view.GUIConstants;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;

/**
 * The main view for the title screen.
 *
 * @author Devin Arroyo
 * @version 1.5
 */
public class TitleScreenView extends JPanel {

    private final TitleButtonPanel myButtonPanel;
    private final TitleExpandedMenu myExpandedMenu;
    private final NewGamePanel myNewGamePanel;

    private static final double BUTTON_PANEL_WIDTH_RATIO = 2.0 / 7.0;
    private static final double EXPANDED_MENU_WIDTH_RATIO = 5.0 / 7.0;

    public TitleScreenView(final TitleScreenLogic theLogic,
                           final int theLogicalWidth,
                           final int theLogicalHeight,
                           final int theGuiScale) {

        setLayout(new BorderLayout());
        setBackground(GUIConstants.BACKGROUND_COLOR);

        final int scaledWidth = theLogicalWidth * theGuiScale;
        final int scaledHeight = theLogicalHeight * theGuiScale;

        setPreferredSize(new Dimension(scaledWidth, scaledHeight));
        setMaximumSize(new Dimension(scaledWidth, scaledHeight));

        final JPanel mainContentPanel = new JPanel(new BorderLayout());
        mainContentPanel.setOpaque(false);

        final int buttonPanelWidth = (int) (scaledWidth * BUTTON_PANEL_WIDTH_RATIO);
        final int expandedMenuWidth = (int) (scaledWidth * EXPANDED_MENU_WIDTH_RATIO);

        myButtonPanel = new TitleButtonPanel(buttonPanelWidth, scaledHeight, theGuiScale);
        myExpandedMenu = new TitleExpandedMenu(expandedMenuWidth,
                scaledHeight,
                theGuiScale,
                theLogic.getCurrentSettings(),
                theLogic);

        myNewGamePanel = (NewGamePanel) myExpandedMenu.getComponent(1);

        mainContentPanel.add(myButtonPanel, BorderLayout.WEST);
        mainContentPanel.add(myExpandedMenu, BorderLayout.CENTER);

        add(mainContentPanel, BorderLayout.CENTER);
    }

    @Override
    protected void paintComponent(final Graphics theGraphics) {
        super.paintComponent(theGraphics);
    }

    public void render(final long theCurrentTime) {
        repaint();
    }

    public void showPanel(final TitleExpandedMenu.PanelType thePanelType) {
        myExpandedMenu.getExpandedMenuPanel(thePanelType);
    }

    public TitleExpandedMenu getExpandedMenu() {
        return myExpandedMenu;
    }

    public NewGamePanel getNewGamePanel() {
        return myNewGamePanel;
    }

    public void setActionListener(final ActionListener theController) {
        myButtonPanel.setActionListener(theController);
        myExpandedMenu.setActionListener(theController);
    }

    public void removeActionListener(final ActionListener theController) {
        myButtonPanel.removeActionListener(theController);
        myExpandedMenu.removeActionListener(theController);
    }
}
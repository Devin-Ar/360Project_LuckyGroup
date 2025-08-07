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
 * @version 1.3
 */
public class TitleScreenView extends JPanel {

    private final TitleButtonPanel myButtonPanel;
    private final TitleExpandedMenu myExpandedMenu;

    private static final double BUTTON_PANEL_WIDTH_RATIO = 2.0 / 7.0;
    private static final double EXPANDED_MENU_WIDTH_RATIO = 5.0 / 7.0;

    public TitleScreenView(final TitleScreenLogic theLogic,
                           final int theLogicalWidth,
                           final int theLogicalHeight,
                           final int theGuiScale) {

        setLayout(new BorderLayout());
        setBackground(GUIConstants.BACKGROUND_COLOR);
        setPreferredSize(new Dimension(theLogicalWidth, theLogicalHeight));
        setMaximumSize(new Dimension(theLogicalWidth, theLogicalHeight));

        final JPanel mainContentPanel = new JPanel(new BorderLayout());
        mainContentPanel.setOpaque(false);

        final int buttonPanelWidth = (int) (theLogicalWidth * BUTTON_PANEL_WIDTH_RATIO);
        final int expandedMenuWidth = (int) (theLogicalWidth * EXPANDED_MENU_WIDTH_RATIO);

        myButtonPanel = new TitleButtonPanel(buttonPanelWidth, theLogicalHeight, theGuiScale);
        myExpandedMenu = new TitleExpandedMenu(expandedMenuWidth,
                theLogicalHeight,
                theGuiScale,
                theLogic.getCurrentSettings());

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


    public void setActionListener(final ActionListener theController) {
        myButtonPanel.setActionListener(theController);
        myExpandedMenu.setActionListener(theController);
    }

    public void removeActionListener(final ActionListener theController) {
        myButtonPanel.removeActionListener(theController);
        myExpandedMenu.removeActionListener(theController);
    }
}
package drippyspelunk.view.title;

import drippyspelunk.model.menu.TitleScreenLogic;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;

/**
 * A decent title screen.
 *
 * @author Devin Arroyo
 * @author David Norman
 * @version 1.2
 */
public class TitleScreenView extends JPanel implements PropertyChangeListener {

    private final TitleExpandedMenu myExpandedMenu;

    private static final double BUTTON_PANEL_WIDTH_RATIO = 2.0 / 7.0;
    private static final double EXPANDED_MENU_WIDTH_RATIO = 5.0 / 7.0;

    public TitleScreenView(final TitleScreenLogic theModel,
                           final ActionListener theController,
                           final int theLogicalWidth,
                           final int theLogicalHeight) {
        theModel.addPropertyChangeListener(this);
        setLayout(new BorderLayout());
        setPreferredSize(new Dimension(theLogicalWidth, theLogicalHeight));
        setBackground(Color.DARK_GRAY);

        final JPanel mainContentPanel = new JPanel(new BorderLayout());
        mainContentPanel.setOpaque(false);

        final int buttonPanelWidth = (int) (theLogicalWidth * BUTTON_PANEL_WIDTH_RATIO);
        final int expandedMenuWidth = (int) (theLogicalWidth * EXPANDED_MENU_WIDTH_RATIO);

        TitleButtonPanel buttonPanel = new TitleButtonPanel(
                theController,
                buttonPanelWidth,
                theLogicalHeight);

        myExpandedMenu = new TitleExpandedMenu(
                theController,
                expandedMenuWidth,
                theLogicalHeight);

        mainContentPanel.add(buttonPanel, BorderLayout.CENTER);
        mainContentPanel.add(myExpandedMenu, BorderLayout.EAST);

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
        myExpandedMenu.showPanel(thePanelType);
    }

    public TitleExpandedMenu getExpandedMenu() {
        return myExpandedMenu;
    }

    @Override
    public void propertyChange(final PropertyChangeEvent theEvent) {
        if (theEvent.getPropertyName().equals(TitleScreenLogic.GAME_TICK_PROPERTY)) {
            repaint();
        }
    }
}
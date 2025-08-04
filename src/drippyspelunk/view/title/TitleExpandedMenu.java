package drippyspelunk.view.title;

import drippyspelunk.controller.config.ConfigManager;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;
import java.util.Hashtable;

/**
 * Manages the creation and switching of menu panels using CardLayout.
 * This class encapsulates the dynamic right-hand side of the title screen.
 *
 * @author Devin Arroyo
 * @version 1.0
 */
public class TitleExpandedMenu extends JPanel {

    public enum PanelType {
        EMPTY,
        NEW_GAME,
        LOAD_GAME,
        SETTINGS,
        CREDITS,
        CLOSE_APPLICATION
    }

    private static final String FONT_NAME = "SansSerif";
    private static final int BASE_FONT_SIZE = 14;
    private static final int TITLE_FONT_SIZE = 16;
    private static final int SETTINGS_FONT_SIZE = 12;
    private static final int BASE_BUTTON_WIDTH = 160;
    private static final int BASE_BUTTON_HEIGHT = 30;
    private static final int SLIDER_WIDTH = 200;
    private static final int SLIDER_HEIGHT = 50;
    private static final int SPINNER_WIDTH = 50;
    private static final int SPINNER_HEIGHT = 25;
    private static final int INSET_SIZE = 5;

    private static final String SCENE_SECTION = "Scene";
    private static final String GUI_SCALE_KEY = "gui_scale";
    private static final String UNDECORATED_KEY = "undecorated";
    private static final String AUDIO_SECTION = "Audio";
    private static final String MUSIC_KEY = "music";
    private static final String SFX_KEY = "sfx";
    private static final String UI_KEY = "ui";

    private final CardLayout myCardLayout;
    private final JPanel myContentPanel;
    private final int myGuiScale;

    private final JButton myStartGameButton;
    private final JButton mySettingsApplyButton;
    private final JButton myCloseApplicationYesButton;
    private final JButton myCloseApplicationNoButton;

    private JSpinner myGuiScaleSpinner;
    private JCheckBox myUndecoratedCheckbox;
    private JSlider myMusicSlider;
    private JSpinner myMusicSpinner;
    private JSlider mySfxSlider;
    private JSpinner mySfxSpinner;
    private JSlider myUiSlider;
    private JSpinner myUiSpinner;


    public TitleExpandedMenu(final ActionListener theController,
                             final int theLogicalWidth,
                             final int theLogicalHeight) {
        final ConfigManager config = ConfigManager.getInstance();
        myGuiScale = config.getInt(SCENE_SECTION, GUI_SCALE_KEY, 1);

        setPreferredSize(new Dimension(theLogicalWidth, theLogicalHeight));
        setOpaque(false);

        myCardLayout = new CardLayout();
        myContentPanel = new JPanel(myCardLayout);
        myContentPanel.setOpaque(false);

        myStartGameButton = createStyledButton("Start Game", theController);
        mySettingsApplyButton = createStyledButton("Apply Settings", theController);
        myCloseApplicationYesButton = createStyledButton("Yes, Close", theController);
        myCloseApplicationNoButton = createStyledButton("No, Go Back", theController);

        myContentPanel.add(createEmptyPanel(), PanelType.EMPTY.name());
        myContentPanel.add(createNewGamePanel(), PanelType.NEW_GAME.name());
        myContentPanel.add(createLoadGamePanel(), PanelType.LOAD_GAME.name());
        myContentPanel.add(createSettingsPanel(), PanelType.SETTINGS.name());
        myContentPanel.add(createCreditsPanel(), PanelType.CREDITS.name());
        myContentPanel.add(createCloseApplicationPanel(), PanelType.CLOSE_APPLICATION.name());

        setLayout(new BorderLayout());
        add(myContentPanel, BorderLayout.CENTER);
    }

    public void showPanel(final PanelType thePanelType) {
        myCardLayout.show(myContentPanel, thePanelType.name());
    }

    private JPanel createNewGamePanel() {
        final JPanel panel = new JPanel();
        panel.setBackground(Color.BLUE.darker());
        panel.setLayout(new GridBagLayout());
        final GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(INSET_SIZE * myGuiScale, 0, INSET_SIZE * myGuiScale, 0);
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.gridx = 0;

        final JLabel label = new JLabel("Start Game Options");
        label.setForeground(Color.WHITE);
        label.setFont(new Font(FONT_NAME, Font.BOLD, TITLE_FONT_SIZE * myGuiScale));
        gbc.gridy = 0;
        panel.add(label, gbc);

        gbc.gridy++;
        panel.add(myStartGameButton, gbc);

        return panel;
    }

    private JPanel createLoadGamePanel() {
        final JPanel panel = new JPanel();
        panel.setBackground(Color.GREEN.darker());
        panel.setLayout(new GridBagLayout());
        final GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(INSET_SIZE * myGuiScale, 0, INSET_SIZE * myGuiScale, 0);
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.gridx = 0;

        final JLabel label = new JLabel("Load Game Options");
        label.setForeground(Color.BLACK);
        label.setFont(new Font(FONT_NAME, Font.BOLD, TITLE_FONT_SIZE * myGuiScale));
        gbc.gridy = 0;
        panel.add(label, gbc);

        return panel;
    }

    private JPanel createSettingsPanel() {
        final JPanel panel = new JPanel();
        panel.setBackground(Color.ORANGE.darker());
        panel.setLayout(new GridBagLayout());
        final GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(INSET_SIZE * myGuiScale, 0, INSET_SIZE * myGuiScale, 0);
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.gridx = 0;

        final JLabel title = new JLabel("Settings");
        title.setForeground(Color.WHITE);
        title.setFont(new Font(FONT_NAME, Font.BOLD, TITLE_FONT_SIZE * myGuiScale));
        gbc.gridy = 0;
        panel.add(title, gbc);

        final ConfigManager config = ConfigManager.getInstance();

        gbc.gridy++;
        final JPanel guiScalePanel = new JPanel(new FlowLayout());
        final JLabel guiScaleLabel = new JLabel("GUI Scale:");
        guiScaleLabel.setForeground(Color.WHITE);
        guiScaleLabel.setFont(new Font(FONT_NAME, Font.PLAIN, SETTINGS_FONT_SIZE * myGuiScale));
        final SpinnerModel guiScaleModel = new SpinnerNumberModel(config.getInt(SCENE_SECTION, GUI_SCALE_KEY, 1), 1, 6, 1);
        myGuiScaleSpinner = new JSpinner(guiScaleModel);
        myGuiScaleSpinner.setFont(new Font(FONT_NAME, Font.PLAIN, SETTINGS_FONT_SIZE * myGuiScale));
        guiScalePanel.add(guiScaleLabel);
        guiScalePanel.add(myGuiScaleSpinner);
        guiScalePanel.setOpaque(false);
        panel.add(guiScalePanel, gbc);

        gbc.gridy++;
        myUndecoratedCheckbox = new JCheckBox("Undecorated Window");
        myUndecoratedCheckbox.setForeground(Color.WHITE);
        myUndecoratedCheckbox.setBackground(new Color(0, 0, 0, 0));
        myUndecoratedCheckbox.setSelected(config.getBoolean(SCENE_SECTION, UNDECORATED_KEY, false));
        myUndecoratedCheckbox.setFont(new Font(FONT_NAME, Font.PLAIN, SETTINGS_FONT_SIZE * myGuiScale));
        panel.add(myUndecoratedCheckbox, gbc);

        gbc.gridy++;
        final JPanel musicPanel = new JPanel(new FlowLayout());
        musicPanel.setOpaque(false);
        final JLabel musicLabel = new JLabel("Music:");
        musicLabel.setForeground(Color.WHITE);
        musicLabel.setFont(new Font(FONT_NAME, Font.PLAIN, SETTINGS_FONT_SIZE * myGuiScale));
        myMusicSlider = createVolumeSlider(config.getFloat(AUDIO_SECTION, MUSIC_KEY, 0.8f));
        myMusicSpinner = createVolumeSpinner(myMusicSlider.getValue());
        musicPanel.add(musicLabel);
        musicPanel.add(myMusicSlider);
        musicPanel.add(myMusicSpinner);

        myMusicSlider.addChangeListener(e -> myMusicSpinner.setValue(myMusicSlider.getValue()));
        myMusicSpinner.addChangeListener(e -> myMusicSlider.setValue((int) myMusicSpinner.getValue()));
        panel.add(musicPanel, gbc);

        gbc.gridy++;
        final JPanel sfxPanel = new JPanel(new FlowLayout());
        sfxPanel.setOpaque(false);
        final JLabel sfxLabel = new JLabel("SFX:");
        sfxLabel.setForeground(Color.WHITE);
        sfxLabel.setFont(new Font(FONT_NAME, Font.PLAIN, SETTINGS_FONT_SIZE * myGuiScale));
        mySfxSlider = createVolumeSlider(config.getFloat(AUDIO_SECTION, SFX_KEY, 0.8f));
        mySfxSpinner = createVolumeSpinner(mySfxSlider.getValue());
        sfxPanel.add(sfxLabel);
        sfxPanel.add(mySfxSlider);
        sfxPanel.add(mySfxSpinner);

        mySfxSlider.addChangeListener(e -> mySfxSpinner.setValue(mySfxSlider.getValue()));
        mySfxSpinner.addChangeListener(e -> mySfxSlider.setValue((int) mySfxSpinner.getValue()));
        panel.add(sfxPanel, gbc);

        gbc.gridy++;
        final JPanel uiPanel = new JPanel(new FlowLayout());
        uiPanel.setOpaque(false);
        final JLabel uiLabel = new JLabel("UI:");
        uiLabel.setForeground(Color.WHITE);
        uiLabel.setFont(new Font(FONT_NAME, Font.PLAIN, SETTINGS_FONT_SIZE * myGuiScale));
        myUiSlider = createVolumeSlider(config.getFloat(AUDIO_SECTION, UI_KEY, 0.8f));
        myUiSpinner = createVolumeSpinner(myUiSlider.getValue());
        uiPanel.add(uiLabel);
        uiPanel.add(myUiSlider);
        uiPanel.add(myUiSpinner);

        myUiSlider.addChangeListener(e -> myUiSpinner.setValue(myUiSlider.getValue()));
        myUiSpinner.addChangeListener(e -> myUiSlider.setValue((int) myUiSpinner.getValue()));
        panel.add(uiPanel, gbc);

        gbc.gridy++;
        panel.add(mySettingsApplyButton, gbc);

        return panel;
    }

    private JSlider createVolumeSlider(final float theInitialValue) {
        final JSlider slider = new JSlider(0, 100, (int) (theInitialValue * 100));
        slider.setMajorTickSpacing(25);
        slider.setPaintTicks(true);
        slider.setPaintLabels(true);
        slider.setOpaque(false);
        slider.setForeground(Color.WHITE);

        slider.setPreferredSize(new Dimension(SLIDER_WIDTH * myGuiScale, SLIDER_HEIGHT * myGuiScale));

        final Hashtable<Integer, JLabel> labelTable = new Hashtable<>();
        final Font labelFont = new Font(FONT_NAME, Font.PLAIN, SETTINGS_FONT_SIZE * myGuiScale);
        labelTable.put(0, new JLabel("0%"));
        labelTable.put(50, new JLabel("50%"));
        labelTable.put(100, new JLabel("100%"));

        for (final JLabel label : labelTable.values()) {
            label.setFont(labelFont);
        }

        slider.setLabelTable(labelTable);

        return slider;
    }

    private JSpinner createVolumeSpinner(final int theInitialValue) {
        final SpinnerModel model = new SpinnerNumberModel(theInitialValue, 0, 100, 1);
        final JSpinner spinner = new JSpinner(model);

        spinner.setFont(new Font(FONT_NAME, Font.PLAIN, SETTINGS_FONT_SIZE * myGuiScale));
        spinner.setPreferredSize(new Dimension(SPINNER_WIDTH * myGuiScale, SPINNER_HEIGHT * myGuiScale));

        final JFormattedTextField tf = ((JSpinner.DefaultEditor) spinner.getEditor()).getTextField();
        tf.setEditable(true);
        return spinner;
    }

    public int getGuiScaleValue() {
        return (Integer) myGuiScaleSpinner.getValue();
    }

    public boolean getUndecoratedValue() {
        return myUndecoratedCheckbox.isSelected();
    }

    public float getMusicSliderValue() {
        return myMusicSlider.getValue() / 100.0f;
    }

    public float getSfxSliderValue() {
        return mySfxSlider.getValue() / 100.0f;
    }

    public float getUiSliderValue() {
        return myUiSlider.getValue() / 100.0f;
    }

    private JPanel createCreditsPanel() {
        final JPanel panel = new JPanel();
        panel.setBackground(Color.MAGENTA.darker());
        panel.setLayout(new GridBagLayout());
        final GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(INSET_SIZE * myGuiScale, 0, INSET_SIZE * myGuiScale, 0);
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.gridx = 0;

        final JLabel label = new JLabel("Credits");
        label.setForeground(Color.WHITE);
        label.setFont(new Font(FONT_NAME, Font.BOLD, TITLE_FONT_SIZE * myGuiScale));
        gbc.gridy = 0;
        panel.add(label, gbc);

        return panel;
    }

    private JPanel createCloseApplicationPanel() {
        final JPanel panel = new JPanel();
        panel.setBackground(Color.RED.darker());
        panel.setLayout(new GridBagLayout());
        final GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(INSET_SIZE * myGuiScale, 0, INSET_SIZE * myGuiScale, 0);
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.gridx = 0;

        final JLabel label = new JLabel("Are you sure you want to exit?");
        label.setForeground(Color.WHITE);
        label.setFont(new Font(FONT_NAME, Font.BOLD, TITLE_FONT_SIZE * myGuiScale));
        gbc.gridy = 0;
        panel.add(label, gbc);

        gbc.gridy++;
        panel.add(myCloseApplicationYesButton, gbc);

        gbc.gridy++;
        panel.add(myCloseApplicationNoButton, gbc);

        return panel;
    }

    private JPanel createEmptyPanel() {
        final JPanel panel = new JPanel();
        panel.setBackground(Color.MAGENTA);
        return panel;
    }

    private JButton createStyledButton(final String theText, final ActionListener theController) {
        final JButton button = new JButton(theText);
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        button.setForeground(Color.BLACK);
        button.setBackground(Color.WHITE);
        button.setFocusPainted(false);
        button.addActionListener(theController);

        button.setFont(new Font(FONT_NAME, Font.BOLD, BASE_FONT_SIZE * myGuiScale));
        button.setPreferredSize(new Dimension(BASE_BUTTON_WIDTH * myGuiScale, BASE_BUTTON_HEIGHT * myGuiScale));

        return button;
    }
}
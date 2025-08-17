package drippyspelunk.view.title;

import drippyspelunk.model.menu.SettingsData;

import javax.swing.*;
import java.awt.*;
import java.util.Hashtable;

/**
 * A panel for the Settings menu options with scroll support.
 *
 * @author Devin Arroyo
 * @author David Norman
 * @version 1.2
 */
public class SettingsPanel extends JPanel {

    private static final String FONT_NAME = "SansSerif";
    private static final int TITLE_FONT_SIZE = 16;
    private static final int SETTINGS_FONT_SIZE = 12;
    private static final int SLIDER_WIDTH = 200;
    private static final int SLIDER_HEIGHT = 50;
    private static final int SPINNER_WIDTH = 50;
    private static final int SPINNER_HEIGHT = 25;
    private static final int INSET_SIZE = 5;

    private static final int GUI_SCALE_MIN = 1;
    private static final int GUI_SCALE_MAX = 6;
    private static final int GUI_SCALE_STEP = 1;
    private static final int VOLUME_SLIDER_MIN = 0;
    private static final float VOLUME_SLIDER_MAX = 100;
    private static final int VOLUME_SLIDER_STEP = 1;
    private static final int VOLUME_TICK_SPACING = 25;
    private static final int PERCENT_50 = 50;
    private static final int PERCENT_100 = 100;
    private static final int DIFFICULTY_MIN = 1;
    private static final int DIFFICULTY_MAX = 3;
    private static final int DIFFICULTY_STEP = 1;

    // Scroll pane constants
    private static final int SCROLL_UNIT_INCREMENT = 16;
    private static final int CONTENT_PADDING = 20;

    private final JSpinner myGuiScaleSpinner;
    private final JCheckBox myUndecoratedCheckbox;
    private final JSlider myMusicSlider;
    private final JSpinner myMusicSpinner;
    private final JSlider mySfxSlider;
    private final JSpinner mySfxSpinner;
    private final JSlider myUiSlider;
    private final JSpinner myUiSpinner;
    private final JSlider myDifficultySlider;

    public SettingsPanel(final SettingsData theInitialSettings, final JButton theApplyButton) {
        final int guiScale = theInitialSettings.getGuiScale();
        setBackground(Color.ORANGE.darker());
        setLayout(new BorderLayout());

        // Create the main content panel with GridBagLayout
        final JPanel contentPanel = new JPanel(new GridBagLayout());
        contentPanel.setBackground(Color.ORANGE.darker());

        final GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(INSET_SIZE * guiScale, CONTENT_PADDING * guiScale, INSET_SIZE * guiScale, CONTENT_PADDING * guiScale);
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.gridx = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        final JLabel title = new JLabel("Settings");
        title.setForeground(Color.WHITE);
        title.setFont(new Font(FONT_NAME, Font.BOLD, TITLE_FONT_SIZE * guiScale));
        title.setHorizontalAlignment(SwingConstants.CENTER);
        gbc.gridy = 0;
        contentPanel.add(title, gbc);

        gbc.gridy++;
        final JPanel guiScalePanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        final JLabel guiScaleLabel = new JLabel("GUI Scale:");
        guiScaleLabel.setForeground(Color.WHITE);
        guiScaleLabel.setFont(new Font(FONT_NAME, Font.PLAIN, SETTINGS_FONT_SIZE * guiScale));
        final SpinnerModel guiScaleModel = new SpinnerNumberModel(theInitialSettings.getGuiScale(), GUI_SCALE_MIN, GUI_SCALE_MAX, GUI_SCALE_STEP);
        myGuiScaleSpinner = new JSpinner(guiScaleModel);
        myGuiScaleSpinner.setFont(new Font(FONT_NAME, Font.PLAIN, SETTINGS_FONT_SIZE * guiScale));
        guiScalePanel.add(guiScaleLabel);
        guiScalePanel.add(myGuiScaleSpinner);
        guiScalePanel.setOpaque(false);
        contentPanel.add(guiScalePanel, gbc);

        gbc.gridy++;
        myUndecoratedCheckbox = new JCheckBox("Undecorated Window");
        myUndecoratedCheckbox.setForeground(Color.WHITE);
        myUndecoratedCheckbox.setBackground(new Color(0, 0, 0, 0));
        myUndecoratedCheckbox.setSelected(theInitialSettings.isUndecorated());
        myUndecoratedCheckbox.setFont(new Font(FONT_NAME, Font.PLAIN, SETTINGS_FONT_SIZE * guiScale));
        myUndecoratedCheckbox.setHorizontalAlignment(SwingConstants.CENTER);
        contentPanel.add(myUndecoratedCheckbox, gbc);

        gbc.gridy++;
        final JPanel musicPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        musicPanel.setOpaque(false);
        final JLabel musicLabel = new JLabel("Music:");
        musicLabel.setForeground(Color.WHITE);
        musicLabel.setFont(new Font(FONT_NAME, Font.PLAIN, SETTINGS_FONT_SIZE * guiScale));
        myMusicSlider = createVolumeSlider(theInitialSettings.getMusicVolume(), guiScale);
        myMusicSpinner = createVolumeSpinner(myMusicSlider.getValue(), guiScale);
        musicPanel.add(musicLabel);
        musicPanel.add(myMusicSlider);
        musicPanel.add(myMusicSpinner);
        myMusicSlider.addChangeListener(e -> myMusicSpinner.setValue(myMusicSlider.getValue()));
        myMusicSpinner.addChangeListener(e -> myMusicSlider.setValue((int) myMusicSpinner.getValue()));
        contentPanel.add(musicPanel, gbc);

        gbc.gridy++;
        final JPanel sfxPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        sfxPanel.setOpaque(false);
        final JLabel sfxLabel = new JLabel("SFX:");
        sfxLabel.setForeground(Color.WHITE);
        sfxLabel.setFont(new Font(FONT_NAME, Font.PLAIN, SETTINGS_FONT_SIZE * guiScale));
        mySfxSlider = createVolumeSlider(theInitialSettings.getSfxVolume(), guiScale);
        mySfxSpinner = createVolumeSpinner(mySfxSlider.getValue(), guiScale);
        sfxPanel.add(sfxLabel);
        sfxPanel.add(mySfxSlider);
        sfxPanel.add(mySfxSpinner);
        mySfxSlider.addChangeListener(e -> mySfxSpinner.setValue(mySfxSlider.getValue()));
        mySfxSpinner.addChangeListener(e -> mySfxSlider.setValue((int) mySfxSpinner.getValue()));
        contentPanel.add(sfxPanel, gbc);

        gbc.gridy++;
        final JPanel uiPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        uiPanel.setOpaque(false);
        final JLabel uiLabel = new JLabel("UI:");
        uiLabel.setForeground(Color.WHITE);
        uiLabel.setFont(new Font(FONT_NAME, Font.PLAIN, SETTINGS_FONT_SIZE * guiScale));
        myUiSlider = createVolumeSlider(theInitialSettings.getUiVolume(), guiScale);
        myUiSpinner = createVolumeSpinner(myUiSlider.getValue(), guiScale);
        uiPanel.add(uiLabel);
        uiPanel.add(myUiSlider);
        uiPanel.add(myUiSpinner);
        myUiSlider.addChangeListener(event -> myUiSpinner.setValue(myUiSlider.getValue()));
        myUiSpinner.addChangeListener(event -> myUiSlider.setValue((int) myUiSpinner.getValue()));
        contentPanel.add(uiPanel, gbc);

        gbc.gridy++;
        final JPanel difficultyPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        difficultyPanel.setOpaque(false);
        final JLabel difficultyLabel = new JLabel("Difficulty:");
        difficultyLabel.setForeground(Color.WHITE);
        difficultyLabel.setFont(new Font(FONT_NAME, Font.PLAIN, SETTINGS_FONT_SIZE * guiScale));
        myDifficultySlider = createDifficultySlider(theInitialSettings.getDifficulty(), guiScale);
        difficultyPanel.add(difficultyLabel);
        difficultyPanel.add(myDifficultySlider);
        contentPanel.add(difficultyPanel, gbc);

        gbc.gridy++;
        gbc.insets = new Insets(CONTENT_PADDING * guiScale, CONTENT_PADDING * guiScale, CONTENT_PADDING * guiScale, CONTENT_PADDING * guiScale);
        contentPanel.add(theApplyButton, gbc);

        // Add some extra space at the bottom to ensure all content is accessible
        gbc.gridy++;
        gbc.weighty = 1.0;
        contentPanel.add(Box.createVerticalGlue(), gbc);

        // Create scroll pane and add content panel to it
        final JScrollPane scrollPane = new JScrollPane(contentPanel);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.setBorder(null);
        scrollPane.getViewport().setBackground(Color.ORANGE.darker());
        scrollPane.getVerticalScrollBar().setUnitIncrement(SCROLL_UNIT_INCREMENT * guiScale);
        scrollPane.getVerticalScrollBar().setBlockIncrement(SCROLL_UNIT_INCREMENT * 4 * guiScale);

        // Style the scroll bar
        scrollPane.getVerticalScrollBar().setBackground(Color.ORANGE.darker().darker());
        scrollPane.getVerticalScrollBar().setForeground(Color.WHITE);

        add(scrollPane, BorderLayout.CENTER);
    }

    private JSlider createVolumeSlider(final float theInitialValue, final int theGuiScale) {
        final JSlider slider = new JSlider(VOLUME_SLIDER_MIN, (int) VOLUME_SLIDER_MAX, (int) (theInitialValue * VOLUME_SLIDER_MAX));
        slider.setMajorTickSpacing(VOLUME_TICK_SPACING);
        slider.setPaintTicks(true);
        slider.setPaintLabels(true);
        slider.setOpaque(false);
        slider.setForeground(Color.WHITE);
        slider.setPreferredSize(new Dimension(SLIDER_WIDTH * theGuiScale, SLIDER_HEIGHT * theGuiScale));

        final Hashtable<Integer, JLabel> labelTable = new Hashtable<>();
        final Font labelFont = new Font(FONT_NAME, Font.PLAIN, SETTINGS_FONT_SIZE * theGuiScale);
        labelTable.put(VOLUME_SLIDER_MIN, new JLabel("0%"));
        labelTable.put(PERCENT_50, new JLabel("50%"));
        labelTable.put(PERCENT_100, new JLabel("100%"));

        for (final JLabel label : labelTable.values()) {
            label.setFont(labelFont);
            label.setForeground(Color.WHITE);
        }

        slider.setLabelTable(labelTable);
        return slider;
    }

    private JSpinner createVolumeSpinner(final int theInitialValue, final int theGuiScale) {
        final SpinnerModel model = new SpinnerNumberModel(theInitialValue, VOLUME_SLIDER_MIN, VOLUME_SLIDER_MAX, VOLUME_SLIDER_STEP);
        final JSpinner spinner = new JSpinner(model);
        spinner.setFont(new Font(FONT_NAME, Font.PLAIN, SETTINGS_FONT_SIZE * theGuiScale));
        spinner.setPreferredSize(new Dimension(SPINNER_WIDTH * theGuiScale, SPINNER_HEIGHT * theGuiScale));

        final JFormattedTextField textField = ((JSpinner.DefaultEditor) spinner.getEditor()).getTextField();
        textField.setEditable(true);
        return spinner;
    }

    private JSlider createDifficultySlider(final int theInitialValue, final int theGuiScale) {
        int initialValue = Math.max(DIFFICULTY_MIN, Math.min(DIFFICULTY_MAX, theInitialValue));

        final JSlider slider = new JSlider(DIFFICULTY_MIN, DIFFICULTY_MAX, initialValue);
        slider.setMajorTickSpacing(1);
        slider.setPaintTicks(true);
        slider.setPaintLabels(true);
        slider.setSnapToTicks(true);
        slider.setOpaque(false);
        slider.setForeground(Color.WHITE);
        slider.setPreferredSize(new Dimension(SLIDER_WIDTH * theGuiScale, SLIDER_HEIGHT * theGuiScale));

        final Hashtable<Integer, JLabel> labelTable = new Hashtable<>();
        final Font labelFont = new Font(FONT_NAME, Font.PLAIN, SETTINGS_FONT_SIZE * theGuiScale);
        labelTable.put(DIFFICULTY_MIN, new JLabel("Easy"));
        labelTable.put(2, new JLabel("Medium"));
        labelTable.put(DIFFICULTY_MAX, new JLabel("Hard"));

        for (final JLabel label : labelTable.values()) {
            label.setFont(labelFont);
            label.setForeground(Color.WHITE);
        }

        slider.setLabelTable(labelTable);
        return slider;
    }

    public int getGuiScaleValue() {
        return (Integer) myGuiScaleSpinner.getValue();
    }

    public boolean getUndecoratedValue() {
        return myUndecoratedCheckbox.isSelected();
    }

    public float getMusicSliderValue() {
        return myMusicSlider.getValue() / VOLUME_SLIDER_MAX;
    }

    public float getSfxSliderValue() {
        return mySfxSlider.getValue() / VOLUME_SLIDER_MAX;
    }

    public float getUiSliderValue() {
        return myUiSlider.getValue() / VOLUME_SLIDER_MAX;
    }

    public int getDifficultySliderValue() {
        return myDifficultySlider.getValue();
    }
}
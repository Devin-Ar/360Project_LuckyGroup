package modelTest;

import drippyspelunk.controller.config.ConfigManager;
import drippyspelunk.model.menu.TitleScreenLogic;
import drippyspelunk.model.menu.SettingsData;
import drippyspelunk.model.dungeon.entity.dungeoncharacter.Character;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import static org.junit.jupiter.api.Assertions.*;

import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

/**
 * JUnit5 tests for TitleScreenLogic class
 * 
 * @author Test Generated
 * @version 1.0
 */
public class TitleScreenLogicTest {

    private TitleScreenLogic titleScreenLogic;

    @BeforeEach
    void setUp() {
        // Initialize ConfigManager before creating TitleScreenLogic
        ConfigManager.initialize();
        titleScreenLogic = new TitleScreenLogic();
    }

    @Nested
    @DisplayName("Initialization Tests")
    class InitializationTests {

        @Test
        @DisplayName("Should initialize with default settings")
        void testInitializationWithDefaultSettings() {
            assertNotNull(titleScreenLogic.getCurrentSettings(), "Settings should be initialized");
            
            SettingsData settings = titleScreenLogic.getCurrentSettings();
            assertTrue(settings.getGuiScale() >= 1, "GUI scale should be at least 1");
            assertTrue(settings.getMusicVolume() >= 0.0f && settings.getMusicVolume() <= 1.0f, 
                      "Music volume should be between 0 and 1");
            assertTrue(settings.getSfxVolume() >= 0.0f && settings.getSfxVolume() <= 1.0f, 
                      "SFX volume should be between 0 and 1");
            assertTrue(settings.getUiVolume() >= 0.0f && settings.getUiVolume() <= 1.0f, 
                      "UI volume should be between 0 and 1");
            assertTrue(settings.getDifficulty() >= 1, "Difficulty should be at least 1");
        }

        @Test
        @DisplayName("Should have property constants")
        void testPropertyConstants() {
            assertEquals("gameTick", TitleScreenLogic.GAME_TICK_PROPERTY);
            assertEquals("settingsApplied", TitleScreenLogic.SETTINGS_APPLIED_PROPERTY);
        }
    }

    @Nested
    @DisplayName("Settings Management Tests")
    class SettingsManagementTests {

        @Test
        @DisplayName("Should apply and save new settings")
        void testApplyAndSaveSettings() {
            SettingsData originalSettings = titleScreenLogic.getCurrentSettings();
            
            SettingsData newSettings = new SettingsData(
                2, // gui scale
                true, // undecorated
                0.5f, // music volume
                0.6f, // sfx volume
                0.7f, // ui volume
                3 // difficulty
            );

            assertDoesNotThrow(() -> {
                titleScreenLogic.applyAndSaveSettings(newSettings);
            }, "Applying settings should not throw exception");

            SettingsData appliedSettings = titleScreenLogic.getCurrentSettings();
            assertEquals(2, appliedSettings.getGuiScale(), "GUI scale should be updated");
            assertTrue(appliedSettings.isUndecorated(), "Undecorated should be updated");
            assertEquals(0.5f, appliedSettings.getMusicVolume(), 0.001f, "Music volume should be updated");
            assertEquals(0.6f, appliedSettings.getSfxVolume(), 0.001f, "SFX volume should be updated");
            assertEquals(0.7f, appliedSettings.getUiVolume(), 0.001f, "UI volume should be updated");
            assertEquals(3, appliedSettings.getDifficulty(), "Difficulty should be updated");
        }

        @Test
        @DisplayName("Should load current settings")
        void testLoadCurrentSettings() {
            assertDoesNotThrow(() -> {
                titleScreenLogic.loadCurrentSettings();
            }, "Loading settings should not throw exception");

            assertNotNull(titleScreenLogic.getCurrentSettings(), "Settings should be loaded");
        }

        @Test
        @DisplayName("Should handle null settings gracefully")
        void testNullSettingsHandling() {
            assertDoesNotThrow(() -> {
                titleScreenLogic.applyAndSaveSettings(null);
            }, "Null settings should not throw exception");
        }
    }

    @Nested
    @DisplayName("Character Selection Tests")
    class CharacterSelectionTests {

        @Test
        @DisplayName("Should get available characters")
        void testGetAvailableCharacters() {
            assertDoesNotThrow(() -> {
                List<Character> characters = titleScreenLogic.getAvailableCharacters();
                assertNotNull(characters, "Characters list should not be null");
            }, "Getting available characters should not throw exception");
        }

        @Test
        @DisplayName("Should set and get selected character")
        void testSetAndGetSelectedCharacter() {
            assertNull(titleScreenLogic.getSelectedCharacter(), "Initially no character should be selected");

            Character testCharacter = new Character("TestHero", Character.CharacterType.PLAYER, "Warrior",
                    100, 5, 0.8, 10, 20, 3, 6, 1);

            titleScreenLogic.setSelectedCharacter(testCharacter);
            assertEquals(testCharacter, titleScreenLogic.getSelectedCharacter(), 
                        "Selected character should be set");
        }

        @Test
        @DisplayName("Should handle null character selection")
        void testNullCharacterSelection() {
            titleScreenLogic.setSelectedCharacter(null);
            assertNull(titleScreenLogic.getSelectedCharacter(), "Should handle null character");
        }
    }

    @Nested
    @DisplayName("Property Change Tests")
    class PropertyChangeTests {

        @Test
        @DisplayName("Should support property change listeners")
        void testPropertyChangeListeners() {
            AtomicBoolean listenerCalled = new AtomicBoolean(false);
            AtomicReference<String> propertyName = new AtomicReference<>();
            AtomicReference<Object> oldValue = new AtomicReference<>();
            AtomicReference<Object> newValue = new AtomicReference<>();

            PropertyChangeListener listener = new PropertyChangeListener() {
                @Override
                public void propertyChange(PropertyChangeEvent evt) {
                    listenerCalled.set(true);
                    propertyName.set(evt.getPropertyName());
                    oldValue.set(evt.getOldValue());
                    newValue.set(evt.getNewValue());
                }
            };

            assertDoesNotThrow(() -> {
                titleScreenLogic.addPropertyChangeListener(listener);
                
                // Trigger a property change by applying settings
                SettingsData newSettings = new SettingsData(2, false, 0.5f, 0.5f, 0.5f, 2);
                titleScreenLogic.applyAndSaveSettings(newSettings);

                titleScreenLogic.removePropertyChangeListener(listener);
            }, "Property change listeners should work without exception");
        }

        @Test
        @DisplayName("Should handle multiple listeners")
        void testMultipleListeners() {
            PropertyChangeListener listener1 = evt -> {};
            PropertyChangeListener listener2 = evt -> {};

            assertDoesNotThrow(() -> {
                titleScreenLogic.addPropertyChangeListener(listener1);
                titleScreenLogic.addPropertyChangeListener(listener2);
                titleScreenLogic.removePropertyChangeListener(listener1);
                titleScreenLogic.removePropertyChangeListener(listener2);
            }, "Multiple listeners should be handled correctly");
        }

        @Test
        @DisplayName("Should handle null listeners gracefully")
        void testNullListeners() {
            assertDoesNotThrow(() -> {
                titleScreenLogic.addPropertyChangeListener(null);
                titleScreenLogic.removePropertyChangeListener(null);
            }, "Null listeners should be handled gracefully");
        }
    }

    @Nested
    @DisplayName("Settings Data Validation Tests")
    class SettingsDataValidationTests {

        @Test
        @DisplayName("Should handle extreme settings values")
        void testExtremeSettingsValues() {
            SettingsData extremeSettings = new SettingsData(
                Integer.MAX_VALUE, // extreme gui scale
                true,
                Float.MAX_VALUE, // extreme music volume
                Float.MIN_VALUE, // extreme sfx volume
                -1.0f, // negative ui volume
                Integer.MIN_VALUE // extreme difficulty
            );

            assertDoesNotThrow(() -> {
                titleScreenLogic.applyAndSaveSettings(extremeSettings);
            }, "Extreme settings values should not cause exceptions");
        }

        @Test
        @DisplayName("Should handle zero and negative values")
        void testZeroAndNegativeValues() {
            SettingsData zeroSettings = new SettingsData(0, false, 0.0f, 0.0f, 0.0f, 0);

            assertDoesNotThrow(() -> {
                titleScreenLogic.applyAndSaveSettings(zeroSettings);
            }, "Zero values should not cause exceptions");
        }
    }

    @Nested
    @DisplayName("Integration Tests")
    class IntegrationTests {

        @Test
        @DisplayName("Should complete full workflow")
        void testFullWorkflow() {
            assertDoesNotThrow(() -> {
                // Load settings
                titleScreenLogic.loadCurrentSettings();
                SettingsData originalSettings = titleScreenLogic.getCurrentSettings();
                assertNotNull(originalSettings, "Should load settings");

                // Get available characters
                List<Character> characters = titleScreenLogic.getAvailableCharacters();
                assertNotNull(characters, "Should get characters");

                // Select a character if available
                if (!characters.isEmpty()) {
                    titleScreenLogic.setSelectedCharacter(characters.get(0));
                    assertNotNull(titleScreenLogic.getSelectedCharacter(), "Should select character");
                }

                // Create and apply new settings
                SettingsData newSettings = new SettingsData(
                    originalSettings.getGuiScale() + 1,
                    !originalSettings.isUndecorated(),
                    Math.max(0.1f, originalSettings.getMusicVolume() - 0.1f),
                    Math.max(0.1f, originalSettings.getSfxVolume() - 0.1f),
                    Math.max(0.1f, originalSettings.getUiVolume() - 0.1f),
                    Math.max(1, originalSettings.getDifficulty() + 1)
                );

                titleScreenLogic.applyAndSaveSettings(newSettings);
                SettingsData updatedSettings = titleScreenLogic.getCurrentSettings();
                assertNotNull(updatedSettings, "Should have updated settings");

                // Reload settings to verify persistence
                titleScreenLogic.loadCurrentSettings();

            }, "Full workflow should complete without exceptions");
        }
    }

    @Nested
    @DisplayName("Edge Cases Tests")
    class EdgeCasesTests {

        @Test
        @DisplayName("Should handle rapid settings changes")
        void testRapidSettingsChanges() {
            assertDoesNotThrow(() -> {
                for (int i = 0; i < 10; i++) {
                    SettingsData settings = new SettingsData(i + 1, i % 2 == 0, 
                                                            0.1f * i, 0.1f * i, 0.1f * i, i + 1);
                    titleScreenLogic.applyAndSaveSettings(settings);
                }
            }, "Rapid settings changes should not cause exceptions");
        }

        @Test
        @DisplayName("Should handle character selection changes")
        void testCharacterSelectionChanges() {
            assertDoesNotThrow(() -> {
                Character char1 = new Character("Hero1", Character.CharacterType.PLAYER, "Warrior", 
                                               100, 5, 0.8, 10, 20, 3, 6, 1);
                Character char2 = new Character("Hero2", Character.CharacterType.PLAYER, "Mage", 
                                               80, 6, 0.9, 15, 25, 2, 8, 1);

                titleScreenLogic.setSelectedCharacter(char1);
                assertEquals(char1, titleScreenLogic.getSelectedCharacter());

                titleScreenLogic.setSelectedCharacter(char2);
                assertEquals(char2, titleScreenLogic.getSelectedCharacter());

                titleScreenLogic.setSelectedCharacter(null);
                assertNull(titleScreenLogic.getSelectedCharacter());

            }, "Character selection changes should work correctly");
        }
    }
}
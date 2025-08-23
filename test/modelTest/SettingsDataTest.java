package modelTest;

import drippyspelunk.model.menu.SettingsData;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import static org.junit.jupiter.api.Assertions.*;

/**
 * JUnit5 tests for SettingsData class
 * 
 * @author Test Generated
 * @version 1.0
 */
public class SettingsDataTest {

    @Nested
    @DisplayName("Constructor Tests")
    class ConstructorTests {

        @Test
        @DisplayName("Should create settings with valid parameters")
        void testConstructorWithValidParameters() {
            SettingsData settings = new SettingsData(2, true, 0.8f, 0.7f, 0.6f, 3);

            assertEquals(2, settings.getGuiScale(), "GUI scale should be set correctly");
            assertTrue(settings.isUndecorated(), "Undecorated should be set correctly");
            assertEquals(0.8f, settings.getMusicVolume(), 0.001f, "Music volume should be set correctly");
            assertEquals(0.7f, settings.getSfxVolume(), 0.001f, "SFX volume should be set correctly");
            assertEquals(0.6f, settings.getUiVolume(), 0.001f, "UI volume should be set correctly");
            assertEquals(3, settings.getDifficulty(), "Difficulty should be set correctly");
        }

        @Test
        @DisplayName("Should create settings with minimum values")
        void testConstructorWithMinimumValues() {
            SettingsData settings = new SettingsData(1, false, 0.0f, 0.0f, 0.0f, 1);

            assertEquals(1, settings.getGuiScale(), "Minimum GUI scale should be set");
            assertFalse(settings.isUndecorated(), "Undecorated should be false");
            assertEquals(0.0f, settings.getMusicVolume(), 0.001f, "Minimum music volume should be set");
            assertEquals(0.0f, settings.getSfxVolume(), 0.001f, "Minimum SFX volume should be set");
            assertEquals(0.0f, settings.getUiVolume(), 0.001f, "Minimum UI volume should be set");
            assertEquals(1, settings.getDifficulty(), "Minimum difficulty should be set");
        }

        @Test
        @DisplayName("Should create settings with maximum values")
        void testConstructorWithMaximumValues() {
            SettingsData settings = new SettingsData(Integer.MAX_VALUE, true, 1.0f, 1.0f, 1.0f, Integer.MAX_VALUE);

            assertEquals(Integer.MAX_VALUE, settings.getGuiScale(), "Maximum GUI scale should be set");
            assertTrue(settings.isUndecorated(), "Undecorated should be true");
            assertEquals(1.0f, settings.getMusicVolume(), 0.001f, "Maximum music volume should be set");
            assertEquals(1.0f, settings.getSfxVolume(), 0.001f, "Maximum SFX volume should be set");
            assertEquals(1.0f, settings.getUiVolume(), 0.001f, "Maximum UI volume should be set");
            assertEquals(Integer.MAX_VALUE, settings.getDifficulty(), "Maximum difficulty should be set");
        }
    }

    @Nested
    @DisplayName("Getter Tests")
    class GetterTests {

        @Test
        @DisplayName("Should return correct GUI scale")
        void testGetGuiScale() {
            SettingsData settings = new SettingsData(5, false, 0.5f, 0.5f, 0.5f, 2);
            assertEquals(5, settings.getGuiScale(), "Should return correct GUI scale");
        }

        @Test
        @DisplayName("Should return correct undecorated status")
        void testIsUndecorated() {
            SettingsData decoratedSettings = new SettingsData(1, false, 0.5f, 0.5f, 0.5f, 1);
            SettingsData undecoratedSettings = new SettingsData(1, true, 0.5f, 0.5f, 0.5f, 1);

            assertFalse(decoratedSettings.isUndecorated(), "Should return false for decorated");
            assertTrue(undecoratedSettings.isUndecorated(), "Should return true for undecorated");
        }

        @Test
        @DisplayName("Should return correct music volume")
        void testGetMusicVolume() {
            SettingsData settings = new SettingsData(1, false, 0.75f, 0.5f, 0.5f, 1);
            assertEquals(0.75f, settings.getMusicVolume(), 0.001f, "Should return correct music volume");
        }

        @Test
        @DisplayName("Should return correct SFX volume")
        void testGetSfxVolume() {
            SettingsData settings = new SettingsData(1, false, 0.5f, 0.85f, 0.5f, 1);
            assertEquals(0.85f, settings.getSfxVolume(), 0.001f, "Should return correct SFX volume");
        }

        @Test
        @DisplayName("Should return correct UI volume")
        void testGetUiVolume() {
            SettingsData settings = new SettingsData(1, false, 0.5f, 0.5f, 0.95f, 1);
            assertEquals(0.95f, settings.getUiVolume(), 0.001f, "Should return correct UI volume");
        }

        @Test
        @DisplayName("Should return correct difficulty")
        void testGetDifficulty() {
            SettingsData settings = new SettingsData(1, false, 0.5f, 0.5f, 0.5f, 4);
            assertEquals(4, settings.getDifficulty(), "Should return correct difficulty");
        }
    }

    @Nested
    @DisplayName("Edge Case Tests")
    class EdgeCaseTests {

        @Test
        @DisplayName("Should handle negative values")
        void testNegativeValues() {
            SettingsData settings = new SettingsData(-1, false, -0.5f, -0.3f, -0.7f, -2);

            assertEquals(-1, settings.getGuiScale(), "Should store negative GUI scale");
            assertEquals(-0.5f, settings.getMusicVolume(), 0.001f, "Should store negative music volume");
            assertEquals(-0.3f, settings.getSfxVolume(), 0.001f, "Should store negative SFX volume");
            assertEquals(-0.7f, settings.getUiVolume(), 0.001f, "Should store negative UI volume");
            assertEquals(-2, settings.getDifficulty(), "Should store negative difficulty");
        }

        @Test
        @DisplayName("Should handle zero values")
        void testZeroValues() {
            SettingsData settings = new SettingsData(0, false, 0.0f, 0.0f, 0.0f, 0);

            assertEquals(0, settings.getGuiScale(), "Should store zero GUI scale");
            assertEquals(0.0f, settings.getMusicVolume(), 0.001f, "Should store zero music volume");
            assertEquals(0.0f, settings.getSfxVolume(), 0.001f, "Should store zero SFX volume");
            assertEquals(0.0f, settings.getUiVolume(), 0.001f, "Should store zero UI volume");
            assertEquals(0, settings.getDifficulty(), "Should store zero difficulty");
        }

        @Test
        @DisplayName("Should handle extreme float values")
        void testExtremeFloatValues() {
            SettingsData settings = new SettingsData(1, false, Float.MAX_VALUE, Float.MIN_VALUE, Float.POSITIVE_INFINITY, 1);

            assertEquals(Float.MAX_VALUE, settings.getMusicVolume(), "Should store Float.MAX_VALUE");
            assertEquals(Float.MIN_VALUE, settings.getSfxVolume(), "Should store Float.MIN_VALUE");
            assertEquals(Float.POSITIVE_INFINITY, settings.getUiVolume(), "Should store Float.POSITIVE_INFINITY");
        }

        @Test
        @DisplayName("Should handle NaN values")
        void testNaNValues() {
            SettingsData settings = new SettingsData(1, false, Float.NaN, Float.NaN, Float.NaN, 1);

            assertTrue(Float.isNaN(settings.getMusicVolume()), "Should store NaN music volume");
            assertTrue(Float.isNaN(settings.getSfxVolume()), "Should store NaN SFX volume");
            assertTrue(Float.isNaN(settings.getUiVolume()), "Should store NaN UI volume");
        }
    }

    @Nested
    @DisplayName("Immutability Tests")
    class ImmutabilityTests {

        @Test
        @DisplayName("Should be immutable - values should not change after creation")
        void testImmutability() {
            int originalGuiScale = 3;
            boolean originalUndecorated = true;
            float originalMusicVolume = 0.8f;
            float originalSfxVolume = 0.7f;
            float originalUiVolume = 0.6f;
            int originalDifficulty = 2;

            SettingsData settings = new SettingsData(
                originalGuiScale,
                originalUndecorated,
                originalMusicVolume,
                originalSfxVolume,
                originalUiVolume,
                originalDifficulty
            );

            // Verify values remain unchanged
            assertEquals(originalGuiScale, settings.getGuiScale(), "GUI scale should remain unchanged");
            assertEquals(originalUndecorated, settings.isUndecorated(), "Undecorated should remain unchanged");
            assertEquals(originalMusicVolume, settings.getMusicVolume(), 0.001f, "Music volume should remain unchanged");
            assertEquals(originalSfxVolume, settings.getSfxVolume(), 0.001f, "SFX volume should remain unchanged");
            assertEquals(originalUiVolume, settings.getUiVolume(), 0.001f, "UI volume should remain unchanged");
            assertEquals(originalDifficulty, settings.getDifficulty(), "Difficulty should remain unchanged");

            // Multiple calls should return the same values
            for (int i = 0; i < 10; i++) {
                assertEquals(originalGuiScale, settings.getGuiScale());
                assertEquals(originalUndecorated, settings.isUndecorated());
                assertEquals(originalMusicVolume, settings.getMusicVolume(), 0.001f);
                assertEquals(originalSfxVolume, settings.getSfxVolume(), 0.001f);
                assertEquals(originalUiVolume, settings.getUiVolume(), 0.001f);
                assertEquals(originalDifficulty, settings.getDifficulty());
            }
        }
    }

    @Nested
    @DisplayName("Data Integrity Tests")
    class DataIntegrityTests {

        @Test
        @DisplayName("Should maintain data consistency")
        void testDataConsistency() {
            SettingsData settings1 = new SettingsData(2, true, 0.8f, 0.7f, 0.6f, 3);
            SettingsData settings2 = new SettingsData(2, true, 0.8f, 0.7f, 0.6f, 3);

            // Same values should produce objects with same getter results
            assertEquals(settings1.getGuiScale(), settings2.getGuiScale());
            assertEquals(settings1.isUndecorated(), settings2.isUndecorated());
            assertEquals(settings1.getMusicVolume(), settings2.getMusicVolume(), 0.001f);
            assertEquals(settings1.getSfxVolume(), settings2.getSfxVolume(), 0.001f);
            assertEquals(settings1.getUiVolume(), settings2.getUiVolume(), 0.001f);
            assertEquals(settings1.getDifficulty(), settings2.getDifficulty());
        }

        @Test
        @DisplayName("Should handle typical game settings ranges")
        void testTypicalGameSettingsRanges() {
            // Test typical game settings values
            SettingsData lowSettings = new SettingsData(1, false, 0.1f, 0.1f, 0.1f, 1);
            SettingsData mediumSettings = new SettingsData(2, false, 0.5f, 0.5f, 0.5f, 2);
            SettingsData highSettings = new SettingsData(4, true, 1.0f, 1.0f, 1.0f, 5);

            // Verify all settings are stored correctly
            assertEquals(1, lowSettings.getGuiScale());
            assertEquals(2, mediumSettings.getGuiScale());
            assertEquals(4, highSettings.getGuiScale());

            assertFalse(lowSettings.isUndecorated());
            assertFalse(mediumSettings.isUndecorated());
            assertTrue(highSettings.isUndecorated());

            assertEquals(0.1f, lowSettings.getMusicVolume(), 0.001f);
            assertEquals(0.5f, mediumSettings.getMusicVolume(), 0.001f);
            assertEquals(1.0f, highSettings.getMusicVolume(), 0.001f);
        }
    }
}
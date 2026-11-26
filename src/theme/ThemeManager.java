package theme;

import java.awt.*;
import java.io.*;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

/**
 * Manages the Pastel Lavender Light and Dark themes across the entire application.
 * Persists user's default theme selection in data/settings.properties.
 */
public class ThemeManager {

    public enum ThemeMode {
        LIGHT("Light Mode"),
        DARK("Dark Mode");

        private final String label;

        ThemeMode(String label) {
            this.label = label;
        }

        public String getLabel() {
            return label;
        }

        @Override
        public String toString() {
            return label;
        }
    }

    public interface ThemeChangeListener {
        void onThemeChanged();
    }

    private static final Path SETTINGS_PATH = Paths.get("data", "settings.properties");
    private static final ThemeManager INSTANCE = new ThemeManager();

    private ThemeMode currentMode = ThemeMode.LIGHT;
    private ThemeMode defaultMode = ThemeMode.LIGHT;
    private final List<ThemeChangeListener> listeners = new ArrayList<>();

    private ThemeManager() {
        loadPreferences();
        this.currentMode = this.defaultMode;
    }

    public static ThemeManager getInstance() {
        return INSTANCE;
    }

    public void addThemeChangeListener(ThemeChangeListener listener) {
        if (listener != null && !listeners.contains(listener)) {
            listeners.add(listener);
        }
    }

    public void removeThemeChangeListener(ThemeChangeListener listener) {
        listeners.remove(listener);
    }

    public ThemeMode getCurrentMode() {
        return currentMode;
    }

    public ThemeMode getDefaultMode() {
        return defaultMode;
    }

    public boolean isDarkMode() {
        return currentMode == ThemeMode.DARK;
    }

    public void setThemeMode(ThemeMode mode) {
        if (mode != null && this.currentMode != mode) {
            this.currentMode = mode;
            notifyListeners();
        }
    }

    public void toggleTheme() {
        setThemeMode(isDarkMode() ? ThemeMode.LIGHT : ThemeMode.DARK);
    }

    public void setDefaultMode(ThemeMode mode) {
        if (mode != null) {
            this.defaultMode = mode;
            savePreferences();
        }
    }

    private void notifyListeners() {
        for (ThemeChangeListener listener : new ArrayList<>(listeners)) {
            listener.onThemeChanged();
        }
    }

    private void loadPreferences() {
        if (!Files.exists(SETTINGS_PATH)) {
            return;
        }
        Properties props = new Properties();
        try (InputStream in = Files.newInputStream(SETTINGS_PATH)) {
            props.load(in);
            String saved = props.getProperty("defaultTheme", "LIGHT");
            defaultMode = "DARK".equalsIgnoreCase(saved) ? ThemeMode.DARK : ThemeMode.LIGHT;
        } catch (IOException ignored) {
        }
    }

    private void savePreferences() {
        try {
            Files.createDirectories(SETTINGS_PATH.getParent());
            Properties props = new Properties();
            props.setProperty("defaultTheme", defaultMode.name());
            try (OutputStream out = Files.newOutputStream(SETTINGS_PATH)) {
                props.store(out, "TaskBloom User Preferences");
            }
        } catch (IOException ignored) {
        }
    }

    // --- Color Palette ---

    public Color getMainBackground() {
        return isDarkMode() ? new Color(0x181523) : new Color(0xF5F1FF);
    }

    public Color getSidebarBackground() {
        return isDarkMode() ? new Color(0x211D30) : new Color(0xE9DFFF);
    }

    public Color getCardBackground() {
        return isDarkMode() ? new Color(0x252036) : new Color(0xFFFFFF);
    }

    public Color getSurfaceMuted() {
        return isDarkMode() ? new Color(0x2F2945) : new Color(0xF2ECFF);
    }

    public Color getPrimaryPurple() {
        return isDarkMode() ? new Color(0xA689E8) : new Color(0x9273D6);
    }

    public Color getPrimaryPurpleHover() {
        return isDarkMode() ? new Color(0xB89FF2) : new Color(0x7E5EC7);
    }

    public Color getLightLavender() {
        return isDarkMode() ? new Color(0x342D4D) : new Color(0xE9DFFF);
    }

    public Color getSoftPink() {
        return isDarkMode() ? new Color(0x452A3B) : new Color(0xF9DDEA);
    }

    public Color getMintGreen() {
        return isDarkMode() ? new Color(0x223E34) : new Color(0xDDF5E8);
    }

    public Color getLightBlue() {
        return isDarkMode() ? new Color(0x25364E) : new Color(0xDDEBFF);
    }

    public Color getMainText() {
        return isDarkMode() ? new Color(0xF1EDFF) : new Color(0x343047);
    }

    public Color getSecondaryText() {
        return isDarkMode() ? new Color(0xA89FC2) : new Color(0x89839C);
    }

    public Color getBorderColor() {
        return isDarkMode() ? new Color(0x3A3354) : new Color(0xE5DCF8);
    }

    public Color getDangerText() {
        return isDarkMode() ? new Color(0xF87171) : new Color(0xC23B5A);
    }

    public Color getSuccessText() {
        return isDarkMode() ? new Color(0x6EE7B7) : new Color(0x257A54);
    }

    public Color getWarningText() {
        return isDarkMode() ? new Color(0xFBBF24) : new Color(0xB4690E);
    }

    public Color getInputBackground() {
        return isDarkMode() ? new Color(0x2C2640) : new Color(0xFAF8FF);
    }

    // --- Typography ---

    public Font getHeadingFont(float size) {
        return new Font("Segoe UI", Font.BOLD, Math.round(size));
    }

    public Font getBodyFont(float size) {
        return new Font("Segoe UI", Font.PLAIN, Math.round(size));
    }

    public Font getSemiBoldFont(float size) {
        return new Font("Segoe UI", Font.BOLD, Math.round(size));
    }
}

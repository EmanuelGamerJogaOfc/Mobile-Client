package com.mobileclient.desktop;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.prefs.Preferences;

/** Stores editable desktop key bindings without depending on Android APIs. */
public final class KeyBindings {
    private static final String NODE = "com/mobileclient/desktop/controls";
    private static final Map<String, Integer> DEFAULTS = Map.of(
            "Forward", 87,
            "Back", 83,
            "Left", 65,
            "Right", 68,
            "Jump", 32,
            "Inventory", 69
    );

    private final Preferences preferences = Preferences.userRoot().node(NODE);

    public Map<String, Integer> load() {
        Map<String, Integer> result = new LinkedHashMap<>();
        DEFAULTS.forEach((action, keyCode) ->
                result.put(action, preferences.getInt(action, keyCode)));
        return result;
    }

    public void save(String action, int keyCode) {
        if (!DEFAULTS.containsKey(action)) {
            throw new IllegalArgumentException("Unknown action: " + action);
        }
        if (keyCode <= 0) {
            throw new IllegalArgumentException("A valid key is required");
        }
        preferences.putInt(action, keyCode);
    }

    public void reset() {
        DEFAULTS.keySet().forEach(preferences::remove);
    }

    public static Map<String, Integer> defaults() {
        return new LinkedHashMap<>(DEFAULTS);
    }
}

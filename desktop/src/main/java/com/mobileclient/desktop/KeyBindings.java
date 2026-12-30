package com.mobileclient.desktop;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.prefs.Preferences;

/** Stores editable desktop key bindings without depending on Android APIs. */
public final class KeyBindings {
    private static final String NODE = "com/mobileclient/desktop/controls";
    private static final Map<String, Integer> DEFAULTS;

    static {
        Map<String, Integer> defaults = new LinkedHashMap<>();
        defaults.put("Forward", 87);
        defaults.put("Back", 83);
        defaults.put("Left", 65);
        defaults.put("Right", 68);
        defaults.put("Jump", 32);
        defaults.put("Inventory", 69);
        DEFAULTS = Collections.unmodifiableMap(defaults);
    }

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
        for (Map.Entry<String, Integer> entry : load().entrySet()) {
            if (!entry.getKey().equals(action) && entry.getValue() == keyCode) {
                throw new IllegalArgumentException("Essa tecla já está sendo usada por: "
                        + entry.getKey());
            }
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

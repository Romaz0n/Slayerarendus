package org.osbot.maestro.script.slayer.utils.templates;

import org.osbot.maestro.script.data.Config;

import java.util.Map;

public enum WornItemTemplate {

    EARMUFFS("Earmuffs"),
    DESERT_BOOTS("Desert boots"),
    DESERT_SHIRT("Desert shirt"),
    DESERT_ROBES("Desert robes"),
    MIRROR_SHIELD("Mirror shield"),
    BUG_LANTERN("Lit bug lantern");

    private final String name;

    WornItemTemplate(String name) {
        this.name = name;
    }

    private static WornItemTemplate getItem(String name) {
        if (name == null) {
            return null;
        }
        for (WornItemTemplate item : values()) {
            if (item.getName().equalsIgnoreCase(name)) {
                return item;
            }
        }
        return null;
    }

    public static WornItemTemplate wrap(Map<String, Object> data) {
        if (data == null) {
            return null;
        }
        Object itemObj = data.get(Config.REQUIRED_WORN_ITEM);
        if (itemObj instanceof String) {
            return getItem((String) itemObj);
        }
        return null;
    }

    public String getName() {
        return name;
    }
}
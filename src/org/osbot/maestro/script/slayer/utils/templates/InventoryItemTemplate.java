package org.osbot.maestro.script.slayer.utils.templates;

import org.osbot.maestro.script.data.Config;

import java.util.Map;

public enum InventoryItemTemplate {

    ICE_COOLERS("Ice cooler"), LANTERN("Lantern"), WATERSKINS("Waterskin");

    private final String name;

    InventoryItemTemplate(String name) {
        this.name = name;
    }

    private static InventoryItemTemplate getItem(String name) {
        if (name == null) {
            return null;
        }
        for (InventoryItemTemplate item : values()) {
            if (item.getName().equalsIgnoreCase(name)) {
                return item;
            }
        }
        return null;
    }

    public static InventoryItemTemplate wrap(Map<String, Object> data) {
        if (data == null) {
            return null;
        }
        Object itemObj = data.get(Config.REQUIRED_INVENTORY_ITEM);
        if (itemObj instanceof String) {
            return getItem((String) itemObj);
        }
        return null;
    }

    public String getName() {
        return name;
    }
}
package org.osbot.maestro.script.slayer.utils;

import org.osbot.maestro.script.slayer.utils.slayeritem.SlayerInventoryItem;
import org.osbot.maestro.script.slayer.utils.slayeritem.SlayerItem;
import org.osbot.maestro.script.slayer.utils.slayeritem.SlayerItemException;
import org.osbot.maestro.script.slayer.utils.slayeritem.SlayerWornItem;
import org.osbot.maestro.script.slayer.utils.templates.InventoryItemTemplate;
import org.osbot.maestro.script.slayer.utils.templates.WornItemTemplate;

import java.util.ArrayList;
import java.util.List;

public class SlayerItemMapper {

    private final List<SlayerItem> slayerItems;

    public SlayerItemMapper() {
        this.slayerItems = new ArrayList<>();
    }

    public SlayerItem get(InventoryItemTemplate template) throws SlayerItemException {
        if (template == null) {
            return null;
        }
        for (SlayerItem item : slayerItems) {
            if (item instanceof SlayerInventoryItem) {
                if (item.getName().equalsIgnoreCase(template.getName())) {
                    return item;
                }
            }
        }
        throw new SlayerItemException("Invalid slayer inventory item: " + (template.getName() != null ? template.getName() : "null"));
    }

    public SlayerWornItem get(WornItemTemplate template) throws SlayerItemException {
        if (template == null) {
            return null;
        }
        for (SlayerItem item : slayerItems) {
            if (item instanceof SlayerWornItem) {
                if (item.getName().equalsIgnoreCase(template.getName())) {
                    return (SlayerWornItem) item;
                }
            }
        }
        throw new SlayerItemException("Invalid slayer worn item: " + (template.getName() != null ? template.getName() : "null"));
    }

    public void map(SlayerItem item) {
        if (item != null) {
            slayerItems.add(item);
        }
    }
}
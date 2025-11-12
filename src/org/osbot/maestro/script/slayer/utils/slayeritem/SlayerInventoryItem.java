package org.osbot.maestro.script.slayer.utils.slayeritem;

import org.osbot.rs07.script.MethodProvider;

public class SlayerInventoryItem extends SlayerItem {

    public SlayerInventoryItem(String name, int amount, boolean stackable, boolean required) {
        super(name, amount, stackable, required);
    }

    public SlayerInventoryItem(String name, int amount, boolean stackable) {
        super(name, amount, stackable, true);
    }

    public SlayerInventoryItem(String name, int amount) {
        super(name, amount, false, true);
    }

    public SlayerInventoryItem(String name) {
        super(name, 1, false, true);
    }

    @Override
    public boolean hasItem(MethodProvider provider) {
        return hasInInventory(provider);
    }
}
package org.osbot.maestro.script.data;

import org.osbot.maestro.script.slayer.utils.slayeritem.SlayerInventoryItem;
import org.osbot.maestro.script.slayer.utils.slayeritem.SlayerWornItem;
import org.osbot.rs07.api.ui.EquipmentSlot;

public class SlayerTaskItems {

    // Worn items
    public static final SlayerWornItem DESERT_BOOTS = new SlayerWornItem("Desert boots", EquipmentSlot.FEET, 1, false, false);
    public static final SlayerWornItem DESERT_SHIRT = new SlayerWornItem("Desert shirt", EquipmentSlot.CHEST, 1, false, false);
    public static final SlayerWornItem DESERT_ROBE = new SlayerWornItem("Desert robe", EquipmentSlot.LEGS, 1, false, false);
    public static final SlayerWornItem EARMUFFS = new SlayerWornItem("Earmuffs", EquipmentSlot.HAT, 1, false, false);
    public static final SlayerWornItem BUG_LANTERN = new SlayerWornItem("Lit bug lantern", EquipmentSlot.SHIELD, 1, false, false);
    public static final SlayerWornItem MIRROR_SHIELD = new SlayerWornItem("Mirror shield", EquipmentSlot.SHIELD, 1, false, false);

    // Inventory items - kasuta õigeid konstruktoreid
    public static final SlayerInventoryItem BAG_OF_SALT = new SlayerInventoryItem("Bag of salt", 250, true);
    public static final SlayerInventoryItem WATERSKIN = new SlayerInventoryItem("Waterskin", 3, false);
    public static final SlayerInventoryItem ICE_COOLER = new SlayerInventoryItem("Ice cooler", 250, true);
    public static final SlayerInventoryItem LANTERN = new SlayerInventoryItem("Lantern", 1, false);

}
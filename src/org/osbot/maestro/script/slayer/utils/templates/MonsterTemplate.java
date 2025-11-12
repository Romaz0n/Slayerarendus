package org.osbot.maestro.script.slayer.utils.templates;

import org.osbot.maestro.script.data.Config;
import org.osbot.maestro.script.slayer.utils.position.SlayerArea;
import org.osbot.maestro.script.slayer.utils.position.SlayerPosition;
import org.osbot.maestro.script.slayer.utils.slayeritem.SlayerItem;
import org.osbot.maestro.script.slayer.utils.slayeritem.SlayerItemException;
import org.osbot.maestro.script.slayer.utils.slayeritem.SlayerWornItem;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class MonsterTemplate {

    private String name;
    private SlayerArea area;
    private int combatLevel;
    private int wildernessLevel;
    private int npcCount;
    private int id;
    private boolean poisonous;
    private boolean cantMelee;
    private boolean multicombat;
    private SlayerPosition safeSpot;
    private SlayerPosition cannonPosition;
    private final List<SlayerItem> requiredInventoryItems;
    private final List<SlayerWornItem> requiredWornItems;

    public MonsterTemplate() {
        this.requiredWornItems = new ArrayList<>();
        this.requiredInventoryItems = new ArrayList<>();
    }

    public static MonsterTemplate wrap(Map<String, Object> data) {
        if (data == null) {
            return null;
        }

        MonsterTemplate monsterTemplate = new MonsterTemplate();
        monsterTemplate.setName((String) data.get(Config.NAME));

        // Area
        Object areaObj = data.get(Config.AREA);
        if (areaObj instanceof Map) {
            monsterTemplate.setArea(SlayerArea.wrap((Map<String, Object>) areaObj));
        }

        // Numbers with type safety
        monsterTemplate.setCombatLevel(getIntValue(data.get(Config.COMBAT_LEVEL)));
        monsterTemplate.setWildernessLevel(getIntValue(data.get(Config.WILDERNESS_LEVEL)));
        monsterTemplate.setNpcCount(getIntValue(data.get(Config.NPC_COUNT)));
        monsterTemplate.setId(getIntValue(data.get(Config.ID)));

        // Booleans
        monsterTemplate.setPoisonous(getBooleanValue(data.get(Config.POISONOUS)));
        monsterTemplate.setCantMelee(getBooleanValue(data.get(Config.CANT_MELEE)));
        monsterTemplate.setMulticombat(getBooleanValue(data.get(Config.MULTICOMBAT)));

        // Positions
        Object safeSpotObj = data.get(Config.SAFESPOT);
        if (safeSpotObj instanceof Map) {
            monsterTemplate.setSafeSpot(SlayerPosition.wrap((Map<String, Object>) safeSpotObj));
        }

        Object cannonSpotObj = data.get(Config.CANNONSPOT);
        if (cannonSpotObj instanceof Map) {
            monsterTemplate.setCannonPosition(SlayerPosition.wrap((Map<String, Object>) cannonSpotObj));
        }

        // Required inventory items
        Object invyItemsObj = data.get(Config.REQUIRED_INVENTORY_ITEMS);
        if (invyItemsObj instanceof List) {
            List<Map<String, Object>> invyItemsList = (List<Map<String, Object>>) invyItemsObj;
            for (Map<String, Object> itemData : invyItemsList) {
                try {
                    InventoryItemTemplate itemTemplate = InventoryItemTemplate.wrap(itemData);
                    if (Config.itemMapper != null) {
                        SlayerItem item = Config.itemMapper.get(itemTemplate);
                        if (item != null) {
                            monsterTemplate.addRequiredSlayerInventoryItem(item);
                        }
                    }
                } catch (SlayerItemException e) {
                    e.printStackTrace();
                }
            }
        }

        // Required worn items
        Object wornItemsObj = data.get(Config.REQUIRED_WORN_ITEMS);
        if (wornItemsObj instanceof List) {
            List<Map<String, Object>> wornItemsList = (List<Map<String, Object>>) wornItemsObj;
            for (Map<String, Object> itemData : wornItemsList) {
                try {
                    WornItemTemplate itemTemplate = WornItemTemplate.wrap(itemData);
                    if (Config.itemMapper != null) {
                        SlayerWornItem item = (SlayerWornItem) Config.itemMapper.get(itemTemplate);
                        if (item != null) {
                            monsterTemplate.addRequiredSlayerWornItem(item);
                        }
                    }
                } catch (SlayerItemException e) {
                    e.printStackTrace();
                }
            }
        }

        return monsterTemplate;
    }

    // Helper method for safe integer conversion
    private static int getIntValue(Object obj) {
        if (obj instanceof Long) {
            return ((Long) obj).intValue();
        } else if (obj instanceof Integer) {
            return (Integer) obj;
        }
        return 0;
    }

    // Helper method for safe boolean conversion
    private static boolean getBooleanValue(Object obj) {
        if (obj instanceof Boolean) {
            return (Boolean) obj;
        }
        return false;
    }

    public SlayerArea getArea() {
        return area;
    }

    private void setArea(final SlayerArea area) {
        this.area = area;
    }

    public SlayerPosition getSafeSpot() {
        return safeSpot;
    }

    private void setSafeSpot(final SlayerPosition safeSpot) {
        this.safeSpot = safeSpot;
    }

    public SlayerPosition getCannonPosition() {
        return cannonPosition;
    }

    private void setCannonPosition(final SlayerPosition cannonPosition) {
        this.cannonPosition = cannonPosition;
    }

    public List<SlayerItem> getRequiredInventoryItems() {
        return requiredInventoryItems;
    }

    public List<SlayerWornItem> getRequiredWornItems() {
        return requiredWornItems;
    }

    private void addRequiredSlayerWornItem(final SlayerWornItem wornItem) {
        this.requiredWornItems.add(wornItem);
    }

    private void addRequiredSlayerInventoryItem(final SlayerItem inventoryItem) {
        this.requiredInventoryItems.add(inventoryItem);
    }

    public String getName() {
        return name;
    }

    private void setName(final String name) {
        this.name = name;
    }

    public int getId() {
        return id;
    }

    private void setId(final int id) {
        this.id = id;
    }

    public boolean isPoisonous() {
        return poisonous;
    }

    private void setPoisonous(final boolean poisonous) {
        this.poisonous = poisonous;
    }

    public boolean isCantMelee() {
        return cantMelee;
    }

    private void setCantMelee(final boolean cantMelee) {
        this.cantMelee = cantMelee;
    }

    public boolean isMulticombat() {
        return multicombat;
    }

    private void setMulticombat(final boolean multicombat) {
        this.multicombat = multicombat;
    }

    public int getCombatLevel() {
        return combatLevel;
    }

    private void setCombatLevel(final int combatLevel) {
        this.combatLevel = combatLevel;
    }

    public int getNpcCount() {
        return npcCount;
    }

    private void setNpcCount(final int npcCount) {
        this.npcCount = npcCount;
    }

    public int getWildernessLevel() {
        return wildernessLevel;
    }

    private void setWildernessLevel(final int wildernessLevel) {
        this.wildernessLevel = wildernessLevel;
    }

    @Override
    public String toString() {
        return "[" + combatLevel + "]" + name;
    }
}
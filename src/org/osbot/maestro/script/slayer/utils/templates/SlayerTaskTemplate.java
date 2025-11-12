package org.osbot.maestro.script.slayer.utils.templates;

import org.osbot.maestro.script.data.Config;
import org.osbot.maestro.script.slayer.task.monster.Monster;
import org.osbot.maestro.script.slayer.task.monster.MonsterMechanic;
import org.osbot.maestro.script.slayer.task.monster.MonsterMechanicException;
import org.osbot.maestro.script.slayer.utils.slayeritem.SlayerItem;
import org.osbot.maestro.script.slayer.utils.slayeritem.SlayerItemException;
import org.osbot.maestro.script.slayer.utils.slayeritem.SlayerWornItem;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class SlayerTaskTemplate {

    private String name;
    private final List<Monster> monsters;
    private MonsterMechanic monsterMechanic;
    private final List<SlayerItem> slayerInventoryItems;
    private final List<SlayerWornItem> slayerWornItems;

    public SlayerTaskTemplate() {
        monsters = new ArrayList<>();
        slayerInventoryItems = new ArrayList<>();
        slayerWornItems = new ArrayList<>();
    }

    @SuppressWarnings("unchecked")
    public static SlayerTaskTemplate wrap(Map<String, Object> data) {
        SlayerTaskTemplate task = new SlayerTaskTemplate();
        task.setName((String) data.get(Config.NAME));

        // Monster mechanic
        Object mechanicObj = data.get(Config.MONSTER_MECHANIC);
        if (mechanicObj instanceof Map) {
            try {
                MonsterMechanicTemplate mechanicTemplate = MonsterMechanicTemplate.wrap((Map<String, Object>) mechanicObj);
                if (Config.mechanicMapper != null) {
                    task.setMonsterMechanic(Config.mechanicMapper.get(mechanicTemplate));
                }
            } catch (MonsterMechanicException e) {
                e.printStackTrace();
            }
        }

        // Monsters
        Object monstersObj = data.get(Config.MONSTERS);
        if (monstersObj instanceof List) {
            List<Map<String, Object>> monstersList = (List<Map<String, Object>>) monstersObj;
            for (Map<String, Object> monsterData : monstersList) {
                MonsterTemplate monsterTemplate = MonsterTemplate.wrap(monsterData);
                if (monsterTemplate != null) {
                    task.addMonster(Monster.wrap(monsterTemplate));
                }
            }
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
                            task.addRequiredSlayerInventoryItem(item);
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
                            task.addRequiredSlayerWornItem(item);
                        }
                    }
                } catch (SlayerItemException e) {
                    e.printStackTrace();
                }
            }
        }

        return task;
    }

    public String getName() {
        return name;
    }

    private void setName(final String name) {
        this.name = name;
    }

    private void setMonsterMechanic(MonsterMechanic monsterMechanic) {
        this.monsterMechanic = monsterMechanic;
    }

    public List<SlayerItem> getSlayerInventoryItems() {
        return slayerInventoryItems;
    }

    public List<SlayerWornItem> getSlayerWornItems() {
        return slayerWornItems;
    }

    private void addRequiredSlayerInventoryItem(final SlayerItem inventoryItem) {
        this.slayerInventoryItems.add(inventoryItem);
    }

    private void addRequiredSlayerWornItem(final SlayerWornItem wornItem) {
        this.slayerWornItems.add(wornItem);
    }

    private void addMonster(Monster monster) {
        monsters.add(monster);
    }

    public List<Monster> getMonsters() {
        return monsters;
    }

    public MonsterMechanic getMonsterMechanic() {
        return monsterMechanic;
    }

    @Override
    public String toString() {
        return name;
    }
}
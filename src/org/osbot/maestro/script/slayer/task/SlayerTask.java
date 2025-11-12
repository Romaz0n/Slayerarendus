package org.osbot.maestro.script.slayer.task;

import org.osbot.maestro.script.data.RuntimeVariables;
import org.osbot.maestro.script.slayer.task.monster.Monster;
import org.osbot.maestro.script.slayer.task.monster.MonsterMechanic;
import org.osbot.maestro.script.slayer.utils.slayeritem.SlayerItem;
import org.osbot.maestro.script.slayer.utils.slayeritem.SlayerWornItem;
import org.osbot.maestro.script.slayer.utils.templates.SlayerTaskTemplate;
import org.osbot.rs07.script.MethodProvider;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public abstract class SlayerTask {

    private final String name;
    private final List<Monster> monsters;
    private final MonsterMechanic monsterMechanic;
    private final List<SlayerItem> slayerInventoryItems;
    private final List<SlayerWornItem> slayerWornItems;
    private Monster currentMonster;
    private int killsLeft = 0;

    public SlayerTask(String name, List<Monster> monsters, MonsterMechanic monsterMechanic, List<SlayerItem> slayerInventoryItems,
                      List<SlayerWornItem> slayerWornItems) {
        this.name = name;
        this.monsters = monsters;
        this.monsterMechanic = monsterMechanic;
        this.slayerInventoryItems = slayerInventoryItems;
        this.slayerWornItems = slayerWornItems;
    }

    public String getName() {
        return name;
    }

    public List<Monster> getMonsters() {
        return monsters;
    }

    public MonsterMechanic getMonsterMechanic() {
        return monsterMechanic;
    }

    public boolean hasMechanic() {
        return monsterMechanic != null;
    }

    public int getKillsLeft() {
        return killsLeft;
    }

    public void setKillsLeft(int killsLeft) {
        this.killsLeft = killsLeft;
    }

    public void registerKill() {
        if (killsLeft == 0) {
            return;
        }
        this.killsLeft--;
    }

    public Monster getCurrentMonster() {
        return currentMonster;
    }

    private void setNewMonster(Comparator<Monster> comparator, int amount) {
        this.killsLeft = amount;
        this.currentMonster = monsters.stream().sorted(comparator).findFirst().orElse(null);
    }

    public boolean isFinished() {
        return killsLeft <= 0;
    }

    public void forceFinish() {
        killsLeft = 0;
    }

    public List<SlayerItem> getAllSlayerItems() {
        List<SlayerItem> slayerItems = new ArrayList<>();
        slayerItems.addAll(getAllInventoryItems());
        slayerItems.addAll(getAllWornItems());
        return slayerItems;
    }

    public List<SlayerItem> getAllInventoryItems() {
        List<SlayerItem> slayerInventoryItems = new ArrayList<>();
        slayerInventoryItems.addAll(getBaseInventoryItems());
        if (currentMonster != null) {
            slayerInventoryItems.addAll(currentMonster.getMonsterUniqueInventoryItems());
        }
        return slayerInventoryItems;
    }

    public List<SlayerWornItem> getAllWornItems() {
        List<SlayerWornItem> slayerWornItems = new ArrayList<>();
        slayerWornItems.addAll(getBaseWornItems());
        if (currentMonster != null) {
            slayerWornItems.addAll(currentMonster.getMonsterUniqueWornItems());
        }
        return slayerWornItems;
    }

    public List<SlayerItem> getBaseInventoryItems() {
        return slayerInventoryItems;
    }

    public List<SlayerWornItem> getBaseWornItems() {
        return slayerWornItems;
    }

    public boolean haveAllRequiredItems(MethodProvider provider) {
        return haveRequiredWornItems(provider) && haveRequiredInventoryItems(provider);
    }

    public boolean haveRequiredInventoryItems(MethodProvider provider) {
        for (SlayerItem item : getAllInventoryItems()) {
            if (!item.hasInInventory(provider)) {
                return false;
            }
        }
        return true;
    }

    public boolean haveRequiredWornItems(MethodProvider provider) {
        for (SlayerWornItem item : getAllWornItems()) {
            if (!item.isWearing(provider) && !item.hasInInventory(provider)) {
                return false;
            }
        }
        return true;
    }

    public static void setCurrentTask(String message) {
        String monsterName;
        int amount = 0;
        if (message.contains("slayer task")) {
            amount = Integer.parseInt(message.split("kill ")[1].split(" ")[0]);
            monsterName = message.split(String.valueOf(amount) + " ")[1].replace(".", "");
        } else {
            monsterName = message.split("assigned to kill ")[1].split(";")[0];
            amount = Integer.parseInt(message.split("only ")[1].split(" more")[0]);
        }
        if (RuntimeVariables.currentTask != null && !RuntimeVariables.currentTask.isFinished()) {
            RuntimeVariables.currentTask.setKillsLeft(amount);
            return;
        }
        if (RuntimeVariables.slayerContainer != null) {
            for (SlayerTask task : RuntimeVariables.slayerContainer.getTasks()) {
                if (task.getName().equalsIgnoreCase(monsterName)) {
                    RuntimeVariables.currentTask = task;
                    task.setNewMonster(new Comparator<Monster>() {
                        @Override
                        public int compare(Monster o1, Monster o2) {
                            return o1.getCombatLevel() - o2.getCombatLevel();
                        }
                    }, amount);
                    return;
                }
            }
        }
        RuntimeVariables.currentTask = null;
    }

    // FIX: Asenda new SlayerTask() konkreetse implementatsiooniga
    public static SlayerTask wrap(SlayerTaskTemplate template) {
        return new ConcreteSlayerTask(
                template.getName(),
                template.getMonsters(),
                template.getMonsterMechanic(),
                template.getSlayerInventoryItems(),
                template.getSlayerWornItems()
        );
    }

    @Override
    public String toString() {
        return getName();
    }

    public abstract int getRequiredSlayerLevel();

    public abstract int getCombatLevel();

    public abstract boolean canExecute();

    public abstract int execute();

    // FIX: Lisa konkreetne implementatsioon wrap() meetodi jaoks
    private static class ConcreteSlayerTask extends SlayerTask {
        public ConcreteSlayerTask(String name, List<Monster> monsters, MonsterMechanic monsterMechanic,
                                  List<SlayerItem> slayerInventoryItems, List<SlayerWornItem> slayerWornItems) {
            super(name, monsters, monsterMechanic, slayerInventoryItems, slayerWornItems);
        }

        @Override
        public int getRequiredSlayerLevel() {
            // Default implementation - võib vaja muuta vastavalt tegelikule loogikale
            return 1;
        }

        @Override
        public int getCombatLevel() {
            // Default implementation - võib vaja muuta vastavalt tegelikule loogikale
            return 1;
        }

        @Override
        public boolean canExecute() {
            return true;
        }

        @Override
        public int execute() {
            return 0;
        }
    }
}
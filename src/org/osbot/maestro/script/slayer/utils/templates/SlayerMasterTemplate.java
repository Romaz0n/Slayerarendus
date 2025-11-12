package org.osbot.maestro.script.slayer.utils.templates;

import org.osbot.maestro.script.data.Config;
import org.osbot.maestro.script.slayer.utils.position.SlayerArea;

import java.util.Map;

public class SlayerMasterTemplate {

    private String name;
    private int slayerLevel, combatLevel;
    private SlayerArea area;

    @SuppressWarnings("unchecked")
    public static SlayerMasterTemplate wrap(Map<String, Object> data) {
        SlayerMasterTemplate master = new SlayerMasterTemplate();

        master.setName((String) data.get(Config.NAME));

        // Handle different number types (Long vs Integer)
        Object combatLevelObj = data.get(Config.COMBAT_LEVEL);
        if (combatLevelObj instanceof Long) {
            master.setCombatLevel(((Long) combatLevelObj).intValue());
        } else if (combatLevelObj instanceof Integer) {
            master.setCombatLevel((Integer) combatLevelObj);
        } else if (combatLevelObj != null) {
            master.setCombatLevel(Integer.parseInt(combatLevelObj.toString()));
        }

        Object slayerLevelObj = data.get(Config.SLAYER_LEVEL);
        if (slayerLevelObj instanceof Long) {
            master.setSlayerLevel(((Long) slayerLevelObj).intValue());
        } else if (slayerLevelObj instanceof Integer) {
            master.setSlayerLevel((Integer) slayerLevelObj);
        } else if (slayerLevelObj != null) {
            master.setSlayerLevel(Integer.parseInt(slayerLevelObj.toString()));
        }

        Object areaObj = data.get(Config.AREA);
        if (areaObj instanceof Map) {
            master.setArea(SlayerArea.wrap((Map<String, Object>) areaObj));
        }

        return master;
    }

    public String getName() {
        return name;
    }

    public void setName(final String name) {
        this.name = name;
    }

    public int getSlayerLevel() {
        return slayerLevel;
    }

    public void setSlayerLevel(final int slayerLevel) {
        this.slayerLevel = slayerLevel;
    }

    public int getCombatLevel() {
        return combatLevel;
    }

    public void setCombatLevel(final int combatLevel) {
        this.combatLevel = combatLevel;
    }

    public SlayerArea getArea() {
        return area;
    }

    public void setArea(final SlayerArea area) {
        this.area = area;
    }

    @Override
    public String toString() {
        return name;
    }
}
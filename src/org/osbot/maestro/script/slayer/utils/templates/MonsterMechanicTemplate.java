package org.osbot.maestro.script.slayer.utils.templates;

import org.osbot.maestro.script.data.Config;

import java.util.Map;

public enum MonsterMechanicTemplate {

    SALT_MONSTER, ICE_MONSTER;

    private static MonsterMechanicTemplate getMechanic(String name) {
        if (name == null) {
            return null;
        }
        for (MonsterMechanicTemplate item : values()) {
            if (item.name().equalsIgnoreCase(name)) {
                return item;
            }
        }
        return null;
    }

    public static MonsterMechanicTemplate wrap(Map<String, Object> data) {
        if (data == null) {
            return null;
        }
        Object mechanicObj = data.get(Config.MONSTER_MECHANIC);
        if (mechanicObj instanceof String) {
            return getMechanic((String) mechanicObj);
        }
        return null;
    }
}
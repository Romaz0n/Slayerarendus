package org.osbot.maestro.script.slayer;

import org.osbot.maestro.script.slayer.utils.position.SlayerArea;
import org.osbot.maestro.script.slayer.utils.templates.SlayerMasterTemplate;
import org.osbot.rs07.api.ui.Skill;
import org.osbot.rs07.script.MethodProvider;

public abstract class SlayerMaster {

    private final String name;
    private final SlayerArea area;
    private final int requiredCombat, requiredSlayer;

    public SlayerMaster(String name, SlayerArea area, int requiredCombat, int requiredSlayer) {
        this.area = area;
        this.name = name;
        this.requiredCombat = requiredCombat;
        this.requiredSlayer = requiredSlayer;
    }

    public int getRequiredCombat() {
        return requiredCombat;
    }

    public int getRequiredSlayerLevel() {
        return requiredSlayer;
    }

    public String getName() {
        return name;
    }

    public SlayerArea getArea() {
        return area;
    }

    public boolean hasRequirements(MethodProvider provider) {
        return provider.myPlayer().getCombatLevel() >= requiredCombat && provider.getSkills().getStatic(Skill.SLAYER) >= requiredSlayer;
    }

    public static SlayerMaster wrap(SlayerMasterTemplate template) {
        // FIX: Määra location template nime põhjal
        String location = getLocationFromName(template.getName());
        return new ConcreteSlayerMaster(template.getName(), template.getArea(), template.getCombatLevel(), template.getSlayerLevel(), location);
    }

    private static String getLocationFromName(String name) {
        if (name == null) return "Unknown";

        switch (name.toLowerCase()) {
            case "turael": return "Taverley";
            case "mazchna": return "Canifis";
            case "vannaka": return "Edgeville";
            case "chaeldar": return "Zanaris";
            case "nieve": return "Tree Gnome Stronghold";
            case "duradel": return "Shilo Village";
            default: return "Unknown";
        }
    }

    public abstract String getLocation();

    @Override
    public String toString() {
        return name + " - " + getLocation();
    }

    // FIX: Lisa konkreetne subclass instantiate'imiseks
    public static class ConcreteSlayerMaster extends SlayerMaster {
        private final String location;

        public ConcreteSlayerMaster(String name, SlayerArea area, int requiredCombat, int requiredSlayer, String location) {
            super(name, area, requiredCombat, requiredSlayer);
            this.location = location;
        }

        @Override
        public String getLocation() {
            return location;
        }
    }
}
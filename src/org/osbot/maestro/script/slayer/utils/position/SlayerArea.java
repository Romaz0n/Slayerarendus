package org.osbot.maestro.script.slayer.utils.position;

import org.osbot.maestro.script.data.Config;
import org.osbot.rs07.api.map.Area;
import org.osbot.rs07.api.map.Position;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

public class SlayerArea {

    private final List<SlayerPosition> area;

    public SlayerArea(Area area) {
        this.area = new ArrayList<>();
        for (Position position : area.getPositions()) {
            this.area.add(SlayerPosition.wrap(position));
        }
    }

    public SlayerArea(SlayerPosition sw, SlayerPosition ne) {
        this(new Area(sw.unwrap(), ne.unwrap()));
    }

    public SlayerArea(SlayerPosition... positions) {
        this.area = new ArrayList<>(Arrays.asList(positions));
    }

    public SlayerArea(Position sw, Position ne) {
        this(new Area(sw, ne));
    }

    public SlayerArea(Position... positions) {
        this(new Area(positions));
    }

    public static SlayerArea wrap(Area area) {
        return new SlayerArea(area);
    }

    @SuppressWarnings("unchecked")
    public static SlayerArea wrap(Map<String, Object> data) {
        if (data == null) {
            return null;
        }

        Object swObj = data.get(Config.SW_POSITION);
        Object neObj = data.get(Config.NE_POSITION);

        if (swObj instanceof Map && neObj instanceof Map) {
            SlayerPosition sw = SlayerPosition.wrap((Map<String, Object>) swObj);
            SlayerPosition ne = SlayerPosition.wrap((Map<String, Object>) neObj);
            if (sw != null && ne != null) {
                return new SlayerArea(sw, ne);
            }
        }
        return null;
    }

    public Area unwrap() {
        if (area.isEmpty()) {
            return new Area(0, 0, 0, 0);
        }
        return new Area(area.get(0).unwrap(), area.get(area.size() - 1).unwrap());
    }

    public List<SlayerPosition> getSlayerPositions() {
        return area;
    }

    public boolean contains(SlayerPosition position) {
        return area.contains(position);
    }

    public boolean contains(Position position) {
        return unwrap().contains(position);
    }

    @Override
    public boolean equals(final Object obj) {
        if (obj instanceof SlayerArea) {
            SlayerArea area = (SlayerArea) obj;
            return unwrap().equals(area.unwrap());
        } else if (obj instanceof Area) {
            return unwrap().equals((Area) obj);
        }
        return false;
    }

    @Override
    public String toString() {
        return unwrap().toString();
    }
}
package org.osbot.maestro.script.slayer.utils.position;

import org.osbot.maestro.script.data.Config;
import org.osbot.rs07.api.map.Position;

import java.util.Map;

public class SlayerPosition {

    private final int x;
    private final int y;
    private final int z;

    public SlayerPosition(int x, int y, int z) {
        this.x = x;
        this.y = y;
        this.z = z;
    }

    public static SlayerPosition wrap(Position position) {
        return new SlayerPosition(position.getX(), position.getY(), position.getZ());
    }

    public static SlayerPosition wrap(Map<String, Object> data) {
        if (data == null) {
            return null;
        }

        // Handle different number types (Long vs Integer)
        Object xObj = data.get(Config.POSITION_X);
        Object yObj = data.get(Config.POSITION_Y);
        Object zObj = data.get(Config.POSITION_Z);

        int x = 0, y = 0, z = 0;

        if (xObj instanceof Long) {
            x = ((Long) xObj).intValue();
        } else if (xObj instanceof Integer) {
            x = (Integer) xObj;
        }

        if (yObj instanceof Long) {
            y = ((Long) yObj).intValue();
        } else if (yObj instanceof Integer) {
            y = (Integer) yObj;
        }

        if (zObj instanceof Long) {
            z = ((Long) zObj).intValue();
        } else if (zObj instanceof Integer) {
            z = (Integer) zObj;
        }

        return new SlayerPosition(x, y, z);
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public int getZ() {
        return z;
    }

    public Position unwrap() {
        return new Position(x, y, z);
    }

    @Override
    public boolean equals(final Object obj) {
        Position position = null;
        if (obj instanceof SlayerPosition) {
            position = ((SlayerPosition) obj).unwrap();
        }
        if (position != null) {
            return position.equals(unwrap());
        }
        return false;
    }

    @Override
    public String toString() {
        return unwrap().toString();
    }
}
package com.x4yi.lethalweaponry.client.render;
import net.minecraft.util.math.AxisAlignedBB;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
public class DebugBoxManager {
    public static class DebugBox {
        public AxisAlignedBB aabb;
        public int color;
        public int ticksRemaining;
        public DebugBox(AxisAlignedBB aabb, int color, int ticksRemaining) {
            this.aabb = aabb;
            this.color = color;
            this.ticksRemaining = ticksRemaining;
        }
    }
    private static final List<DebugBox> boxes = new ArrayList<>();
    public static void addBox(AxisAlignedBB aabb, int color, int durationTicks) {
        synchronized (boxes) {
            boxes.add(new DebugBox(aabb, color, durationTicks));
        }
    }
    public static void tick() {
        synchronized (boxes) {
            Iterator<DebugBox> it = boxes.iterator();
            while (it.hasNext()) {
                DebugBox box = it.next();
                box.ticksRemaining--;
                if (box.ticksRemaining <= 0) {
                    it.remove();
                }
            }
        }
    }
    public static List<DebugBox> getBoxes() {
        synchronized (boxes) {
            return new ArrayList<>(boxes);
        }
    }
}
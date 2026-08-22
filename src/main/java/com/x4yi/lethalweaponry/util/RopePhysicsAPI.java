package com.x4yi.lethalweaponry.util;
import net.minecraft.util.math.Vec3d;
import java.util.ArrayList;
import java.util.List;
public class RopePhysicsAPI {
    public static List<Vec3d> calculateRopeCurve(Vec3d start, Vec3d end, int segments, float slack) {
        List<Vec3d> points = new ArrayList<>(segments + 1);
        Vec3d mid = start.add(end).scale(0.5);
        double distance = start.distanceTo(end);
        double maxDistance = 20.0;
        double tension = Math.min(1.0, distance / maxDistance);
        double sagAmount = slack * (1.0 - tension);
        sagAmount += (distance * 0.1);
        Vec3d control = mid.subtract(0, sagAmount, 0);
        for (int i = 0; i <= segments; i++) {
            float t = (float)i / segments;
            points.add(calculateBezierPoint(t, start, control, end));
        }
        return points;
    }
    private static Vec3d calculateBezierPoint(float t, Vec3d p0, Vec3d p1, Vec3d p2) {
        float u = 1 - t;
        float tt = t * t;
        float uu = u * u;
        double x = uu * p0.x + 2 * u * t * p1.x + tt * p2.x;
        double y = uu * p0.y + 2 * u * t * p1.y + tt * p2.y;
        double z = uu * p0.z + 2 * u * t * p1.z + tt * p2.z;
        return new Vec3d(x, y, z);
    }
}
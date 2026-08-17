package com.x4yi.lethalweaponry.util;

import net.minecraft.util.math.Vec3d;
import java.util.ArrayList;
import java.util.List;

public class RopePhysicsAPI {
    
    /**
     * Calculates points along a simulated rope curve between two positions.
     * Uses a quadratic Bezier curve to simulate gravity sag (Catenary approximation).
     * 
     * @param start The starting point of the rope (e.g., player hand)
     * @param end The ending point of the rope (e.g., projectile)
     * @param segments The number of segments to generate for rendering. Higher = smoother.
     * @param slack The amount of slack in the rope. Higher slack = deeper sag.
     * @return A list of points forming the curve.
     */
    public static List<Vec3d> calculateRopeCurve(Vec3d start, Vec3d end, int segments, float slack) {
        List<Vec3d> points = new ArrayList<>(segments + 1);
        
        // Control point is the midpoint, pulled down by slack
        Vec3d mid = start.add(end).scale(0.5);
        
        // Distance affects the apparent sag to prevent extreme curves when close
        double distance = start.distanceTo(end);
        double maxDistance = 20.0;
        double tension = Math.min(1.0, distance / maxDistance);
        
        // Actual sag is slack reduced by tension (when pulled tight, sag goes to 0)
        double sagAmount = slack * (1.0 - tension);
        // Guarantee a little bit of weight always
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

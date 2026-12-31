package com.gabrielripula.titanmecha;

import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Geometry routines for server-side weapon targeting.
 *
 * Distances are measured in world blocks. A negative ray distance means
 * that the segment does not intersect the supplied box.
 */
final class AttackGeometry {
    private static final double EPSILON = 1.0E-9;

    private AttackGeometry() {}

    /**
     * Returns the distance from origin to the first intersection of a
     * normalized ray segment with an axis-aligned box, or -1 when it misses.
     * The slab algorithm handles rays parallel to any of the three axes.
     */
    static double rayBoxDistance(Vec3 origin, Vec3 direction,
                                 double maxDistance, AABB box) {
        if (maxDistance < 0.0 || direction.lengthSqr() < EPSILON) return -1.0;

        Vec3 dir = direction.normalize();
        double near = 0.0;
        double far = maxDistance;

        double[] o = {origin.x, origin.y, origin.z};
        double[] d = {dir.x, dir.y, dir.z};
        double[] min = {box.minX, box.minY, box.minZ};
        double[] max = {box.maxX, box.maxY, box.maxZ};

        for (int axis = 0; axis < 3; axis++) {
            if (Math.abs(d[axis]) < EPSILON) {
                if (o[axis] < min[axis] || o[axis] > max[axis]) return -1.0;
                continue;
            }

            double t1 = (min[axis] - o[axis]) / d[axis];
            double t2 = (max[axis] - o[axis]) / d[axis];
            if (t1 > t2) {
                double swap = t1;
                t1 = t2;
                t2 = swap;
            }

            near = Math.max(near, t1);
            far = Math.min(far, t2);
            if (near > far) return -1.0;
        }

        return far < 0.0 ? -1.0 : near;
    }

    /**
     * Squared distance from a point to the nearest point on an AABB.
     * Used for sphere-vs-entity collision so tall and wide mobs are not
     * incorrectly rejected merely because their center is outside a blast.
     */
    static double pointBoxDistanceSqr(Vec3 point, AABB box) {
        double dx = axisDistance(point.x, box.minX, box.maxX);
        double dy = axisDistance(point.y, box.minY, box.maxY);
        double dz = axisDistance(point.z, box.minZ, box.maxZ);
        return dx * dx + dy * dy + dz * dz;
    }

    private static double axisDistance(double value, double min, double max) {
        if (value < min) return min - value;
        if (value > max) return value - max;
        return 0.0;
    }
}

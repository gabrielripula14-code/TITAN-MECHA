package com.gabrielripula.titanmecha;

import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Deterministic geometry checks; intentionally does not require a game launch. */
public final class AttackGeometryDiagnostics {
    private static int assertions;

    private AttackGeometryDiagnostics() {}

    public static void main(String[] args) {
        rayHitsFrontFace();
        rayMissesParallelBox();
        rayRespectsMaximumRange();
        rayStartingInsideBoxHitsImmediately();
        expandedRayCatchesWideTargetEdge();
        blastIntersectsBoxBySurfaceDistance();
        blastMissesBoxOutsideRadius();
        diagonalRayUsesWorldDistance();

        System.out.println("TITAN MECHA attack geometry passed: "
            + assertions + " assertions.");
    }

    private static void rayHitsFrontFace() {
        AABB box = new AABB(-0.5, -0.5, 4.0, 0.5, 1.5, 5.0);
        near(4.0, AttackGeometry.rayBoxDistance(
            new Vec3(0, 0, 0), new Vec3(0, 0, 1), 28.0, box), 1.0E-8,
            "ray should hit the near face");
    }

    private static void rayMissesParallelBox() {
        AABB box = new AABB(1.0, -1.0, 3.0, 2.0, 1.0, 4.0);
        equal(-1.0, AttackGeometry.rayBoxDistance(
            Vec3.ZERO, new Vec3(0, 0, 1), 28.0, box),
            "parallel ray outside slab should miss");
    }

    private static void rayRespectsMaximumRange() {
        AABB box = new AABB(-1.0, -1.0, 10.0, 1.0, 1.0, 11.0);
        equal(-1.0, AttackGeometry.rayBoxDistance(
            Vec3.ZERO, new Vec3(0, 0, 1), 9.0, box),
            "target past range should not be hit");
    }

    private static void rayStartingInsideBoxHitsImmediately() {
        AABB box = new AABB(-1.0, -1.0, -1.0, 1.0, 1.0, 1.0);
        near(0.0, AttackGeometry.rayBoxDistance(
            Vec3.ZERO, new Vec3(0, 0, 1), 10.0, box), 1.0E-8,
            "ray starting inside a box should hit at zero");
    }

    private static void expandedRayCatchesWideTargetEdge() {
        AABB target = new AABB(0.8, -0.5, 5.0, 1.8, 1.5, 6.0);
        near(4.1, AttackGeometry.rayBoxDistance(
            Vec3.ZERO, new Vec3(0, 0, 1), 28.0, target.inflate(0.9)), 1.0E-8,
            "weapon thickness should catch the target's near edge");
    }

    private static void blastIntersectsBoxBySurfaceDistance() {
        AABB tallTarget = new AABB(4.0, 0.0, -0.5, 5.0, 4.0, 0.5);
        near(9.0, AttackGeometry.pointBoxDistanceSqr(
            new Vec3(1.0, 2.0, 0.0), tallTarget), 1.0E-8,
            "blast distance should use nearest point on the AABB");
    }

    private static void blastMissesBoxOutsideRadius() {
        AABB target = new AABB(3.0, 0.0, -0.5, 4.0, 1.0, 0.5);
        double distanceSquared = AttackGeometry.pointBoxDistanceSqr(Vec3.ZERO, target);
        check(distanceSquared > 2.0 * 2.0,
            "target outside blast radius must be excluded");
    }

    private static void diagonalRayUsesWorldDistance() {
        AABB box = new AABB(4.0, -0.5, 4.0, 5.0, 0.5, 5.0);
        double expected = Math.sqrt(32.0);
        near(expected, AttackGeometry.rayBoxDistance(
            Vec3.ZERO, new Vec3(1, 0, 1), 20.0, box), 1.0E-7,
            "diagonal intersection must use normalized world distance");
    }

    private static void near(double expected, double actual, double epsilon, String message) {
        assertions++;
        if (!Double.isFinite(actual) || Math.abs(expected - actual) > epsilon) {
            throw new IllegalStateException(message + ": expected " + expected + ", got " + actual);
        }
    }

    private static void equal(double expected, double actual, String message) {
        near(expected, actual, 1.0E-8, message);
    }

    private static void check(boolean condition, String message) {
        assertions++;
        if (!condition) throw new IllegalStateException(message);
    }
}

package com.gabrielripula.titanmecha;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Voxel model made exclusively from individual, full-size Minecraft blocks.
 * Every cell becomes one BlockDisplay with a 1x1x1 transformation.
 */
final class VoxelModel {
    static final String DARK = "minecraft:polished_deepslate";
    static final String ARMOR = "minecraft:deepslate_bricks";
    static final String LIGHT = "minecraft:smooth_quartz";
    static final String ACCENT = "minecraft:red_terracotta";
    static final String GLASS = "minecraft:red_stained_glass";
    static final String CORE = "minecraft:redstone_block";
    static final String GLOW = "minecraft:sea_lantern";
    static final String METAL = "minecraft:iron_block";
    static final String TRIM = "minecraft:polished_blackstone_bricks";
    static final String STONE = "minecraft:chiseled_stone_bricks";

    record Voxel(int x, int y, int z, String block) {}
    private record Cell(int x, int y, int z) {}

    private final Map<Cell, Voxel> cells = new LinkedHashMap<>();

    static List<Voxel> create() {
        VoxelModel m = new VoxelModel();
        m.buildFeetAndLegs();
        m.buildPelvisAndTorso();
        m.buildShouldersAndArms();
        m.buildHeadAndBackpack();
        List<Voxel> result = List.copyOf(m.cells.values());
        if (result.size() > 3200) {
            throw new IllegalStateException("Voxel model exceeds safe block-display budget: " + result.size());
        }
        return result;
    }

    private void buildFeetAndLegs() {
        for (int side : new int[]{-1, 1}) {
            int cx = side * 6;

            // Broad, recognizable feet: full-size sole blocks with armored toes.
            plateY(cx - 6, cx + 6, 0, -5, 11, DARK);
            plateY(cx - 5, cx + 5, 1, -4, 10, TRIM);
            plateZ(cx - 5, cx + 5, 1, 4, 12, ARMOR);
            plateZ(cx - 5, cx + 5, 2, 3, 13, LIGHT);
            line(cx - 5, 1, 14, cx + 5, 1, 14, ACCENT);
            boxFrame(cx - 6, cx + 6, 0, 6, -5, 11, DARK);
            plateX(cx - 7, 1, 5, -3, 8, ARMOR);
            plateX(cx + 7, 1, 5, -3, 8, ARMOR);

            // Ankles, shins and knee joints.
            boxFrame(cx - 4, cx + 4, 6, 11, -4, 4, TRIM);
            boxFrame(cx - 4, cx + 4, 10, 26, -4, 4, DARK);
            plateZ(cx - 3, cx + 3, 12, 24, 5, ARMOR);
            plateZ(cx - 2, cx + 2, 14, 22, 6, LIGHT);
            line(cx, 13, 7, cx, 23, 7, ACCENT);
            plateX(cx - 5, 12, 24, -2, 3, TRIM);
            plateX(cx + 5, 12, 24, -2, 3, TRIM);

            boxFrame(cx - 5, cx + 5, 26, 33, -5, 5, TRIM);
            plateZ(cx - 4, cx + 4, 27, 31, 6, LIGHT);
            line(cx - 3, 29, 7, cx + 3, 29, 7, ACCENT);

            boxFrame(cx - 5, cx + 5, 33, 49, -5, 5, DARK);
            plateZ(cx - 4, cx + 4, 36, 46, 6, ARMOR);
            plateZ(cx - 2, cx + 2, 38, 44, 7, LIGHT);
            plateX(cx - 6, 36, 46, -3, 3, TRIM);
            plateX(cx + 6, 36, 46, -3, 3, TRIM);
            line(cx, 37, 8, cx, 45, 8, ACCENT);
        }
    }

    private void buildPelvisAndTorso() {
        // Pelvis and waist connect the two legs.
        boxFrame(-11, 11, 47, 56, -6, 6, DARK);
        plateZ(-9, 9, 49, 54, 7, ARMOR);
        line(-8, 51, 8, 8, 51, 8, LIGHT);
        plateX(-12, 49, 54, -3, 4, TRIM);
        plateX(12, 49, 54, -3, 4, TRIM);

        // Torso is a framed chest, not a single oversized slab.
        boxFrame(-11, 11, 55, 78, -6, 6, DARK);
        boxFrame(-9, 9, 57, 76, 6, 8, TRIM);
        plateZ(-10, -3, 63, 74, 7, ARMOR);
        plateZ(3, 10, 63, 74, 7, ARMOR);
        plateZ(-8, -4, 65, 72, 8, LIGHT);
        plateZ(4, 8, 65, 72, 8, LIGHT);
        plateZ(-6, 6, 57, 61, 7, ARMOR);
        plateZ(-8, 8, 75, 77, 7, METAL);

        // A visible red reactor in the chest, surrounded by armor.
        plateZ(-2, 2, 63, 70, 9, GLASS);
        plateZ(-1, 1, 64, 69, 10, CORE);
        block(0, 66, 11, GLOW);
        line(-3, 62, 9, -3, 71, 9, ACCENT);
        line(3, 62, 9, 3, 71, 9, ACCENT);

        // Side armor and a narrow rear power frame keep the torso three-dimensional.
        plateX(-12, 58, 75, -4, 4, ARMOR);
        plateX(12, 58, 75, -4, 4, ARMOR);
        plateZ(-7, 7, 58, 74, -7, TRIM);
        plateZ(-4, 4, 60, 72, -8, METAL);
        line(0, 60, -9, 0, 73, -9, ACCENT);
        boxFrame(-8, 8, 58, 76, -10, -7, DARK);
    }

    private void buildShouldersAndArms() {
        for (int side : new int[]{-1, 1}) {
            int sx = side * 15;
            // Large shoulder shells with red identification stripes.
            boxFrame(sx - 6, sx + 6, 72, 84, -7, 7, DARK);
            plateZ(sx - 5, sx + 5, 75, 82, 8, ARMOR);
            plateZ(sx - 4, sx + 4, 78, 80, 9, LIGHT);
            line(sx - 4, 74, 9, sx + 4, 74, 9, ACCENT);
            plateY(sx - 5, sx + 5, 84, -5, 5, TRIM);

            int ax = side * 17;
            // Upper arm.
            boxFrame(ax - 4, ax + 4, 58, 72, -4, 4, DARK);
            plateZ(ax - 3, ax + 3, 60, 70, 5, ARMOR);
            plateZ(ax - 2, ax + 2, 62, 68, 6, LIGHT);
            line(ax, 60, 7, ax, 70, 7, ACCENT);

            // Elbow hinge and forearm.
            boxFrame(ax - 4, ax + 4, 53, 59, -5, 5, TRIM);
            block(ax, 56, 6, CORE);
            boxFrame(ax - 5, ax + 5, 41, 53, -5, 5, DARK);
            plateZ(ax - 4, ax + 4, 43, 51, 6, ARMOR);
            plateZ(ax - 2, ax + 2, 44, 50, 7, LIGHT);
            line(ax, 43, 8, ax, 51, 8, ACCENT);

            // Wrist and individually defined fist/fingers.
            boxFrame(ax - 4, ax + 4, 38, 42, -4, 4, TRIM);
            boxFrame(ax - 4, ax + 4, 32, 38, -4, 4, DARK);
            plateZ(ax - 3, ax + 3, 33, 37, 5, ARMOR);
            for (int finger = -2; finger <= 2; finger += 2) {
                line(ax + finger, 29, 5, ax + finger, 32, 5, METAL);
            }
            line(ax - 3, 31, 6, ax + 3, 31, 6, LIGHT);
        }

        // Right-arm energy cannon: a long square barrel built from normal cubes.
        boxFrame(14, 22, 43, 51, 4, 13, TRIM);
        plateZ(15, 21, 44, 50, 14, ARMOR);
        plateZ(16, 20, 45, 49, 15, METAL);
        boxFrame(15, 21, 44, 50, 14, 20, DARK);
        plateZ(16, 20, 45, 49, 21, TRIM);
        plateZ(17, 19, 46, 48, 22, CORE);
        block(18, 47, 23, GLOW);
        line(15, 42, 12, 21, 42, 12, ACCENT);
    }

    private void buildHeadAndBackpack() {
        // Twin missile pods above the shoulders.
        for (int side : new int[]{-1, 1}) {
            int x = side * 15;
            boxFrame(x - 5, x + 5, 84, 92, -5, 5, DARK);
            plateY(x - 4, x + 4, 92, -4, 4, ARMOR);
            plateZ(x - 4, x + 4, 85, 90, 6, TRIM);
            for (int tube = -3; tube <= 3; tube += 3) {
                line(x + tube, 87, 7, x + tube, 90, 7, METAL);
                block(x + tube, 91, 4, ACCENT);
            }
        }

        // Backpack reactor and exhausts.
        boxFrame(-7, 7, 57, 77, -12, -8, DARK);
        plateZ(-6, 6, 60, 74, -13, ARMOR);
        for (int x = -4; x <= 4; x += 4) {
            line(x, 59, -14, x, 64, -14, METAL);
            line(x, 69, -14, x, 74, -14, ACCENT);
        }

        // Neck, helmet, face, visor and crest.
        boxFrame(-3, 3, 78, 84, -3, 3, TRIM);
        boxFrame(-5, 5, 84, 98, -5, 5, DARK);
        plateZ(-4, 4, 86, 94, 6, TRIM);
        plateZ(-3, 3, 87, 90, 7, ARMOR);
        plateZ(-2, 2, 91, 93, 7, GLASS);
        block(-3, 92, 7, GLOW);
        block(3, 92, 7, GLOW);
        plateX(-6, 87, 95, -3, 3, ARMOR);
        plateX(6, 87, 95, -3, 3, ARMOR);
        plateY(-4, 4, 98, -4, 4, LIGHT);
        line(0, 98, 5, 0, 99, 5, ACCENT);
        line(-3, 85, 6, 3, 85, 6, METAL);
    }

    private void block(int x, int y, int z, String block) {
        cells.put(new Cell(x, y, z), new Voxel(x, y, z, block));
    }

    private void line(int x1, int y1, int z1, int x2, int y2, int z2, String block) {
        int dx = Integer.compare(x2, x1);
        int dy = Integer.compare(y2, y1);
        int dz = Integer.compare(z2, z1);
        int steps = Math.max(Math.max(Math.abs(x2 - x1), Math.abs(y2 - y1)), Math.abs(z2 - z1));
        for (int i = 0; i <= steps; i++) block(x1 + dx * i, y1 + dy * i, z1 + dz * i, block);
    }

    private void plateZ(int x1, int x2, int y1, int y2, int z, String block) {
        for (int x = Math.min(x1, x2); x <= Math.max(x1, x2); x++)
            for (int y = Math.min(y1, y2); y <= Math.max(y1, y2); y++) block(x, y, z, block);
    }

    private void plateX(int x, int y1, int y2, int z1, int z2, String block) {
        for (int y = Math.min(y1, y2); y <= Math.max(y1, y2); y++)
            for (int z = Math.min(z1, z2); z <= Math.max(z1, z2); z++) block(x, y, z, block);
    }

    private void plateY(int x1, int x2, int y, int z1, int z2, String block) {
        for (int x = Math.min(x1, x2); x <= Math.max(x1, x2); x++)
            for (int z = Math.min(z1, z2); z <= Math.max(z1, z2); z++) block(x, y, z, block);
    }

    /** Adds only the twelve edges, so the frame stays hollow and entity count stays bounded. */
    private void boxFrame(int x1, int x2, int y1, int y2, int z1, int z2, String block) {
        line(x1, y1, z1, x2, y1, z1, block);
        line(x1, y1, z2, x2, y1, z2, block);
        line(x1, y2, z1, x2, y2, z1, block);
        line(x1, y2, z2, x2, y2, z2, block);
        line(x1, y1, z1, x1, y2, z1, block);
        line(x2, y1, z1, x2, y2, z1, block);
        line(x1, y1, z2, x1, y2, z2, block);
        line(x2, y1, z2, x2, y2, z2, block);
        line(x1, y1, z1, x1, y1, z2, block);
        line(x2, y1, z1, x2, y1, z2, block);
        line(x1, y2, z1, x1, y2, z2, block);
        line(x2, y2, z1, x2, y2, z2, block);
    }
}

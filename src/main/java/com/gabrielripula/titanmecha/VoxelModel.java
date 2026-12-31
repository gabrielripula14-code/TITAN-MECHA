package com.gabrielripula.titanmecha;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** A true block-scale voxel design: one full-size vanilla block per cell. */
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
        m.buildLegs();
        m.buildTorso();
        m.buildArms();
        m.buildHeadAndEquipment();
        List<Voxel> result = List.copyOf(m.cells.values());
        if (result.size() > 3200) {
            throw new IllegalStateException("Voxel model exceeds 3200 individual block displays: " + result.size());
        }
        return result;
    }

    private void buildLegs() {
        for (int side : new int[]{-1, 1}) {
            int cx = side * 6;
            // Feet: a low sole, toe armor and side rails.
            plateY(cx - 5, cx + 5, 0, -4, 3, DARK);
            plateZ(cx - 5, cx + 5, 1, 3, 4, ARMOR);
            line(cx - 5, 1, 5, cx + 5, 1, 5, ACCENT);
            line(cx - 6, 1, -4, cx - 6, 5, 7, TRIM);
            line(cx + 6, 1, -4, cx + 6, 5, 7, TRIM);
            line(cx - 4, 4, 5, cx + 4, 4, 5, LIGHT);

            // Shins: front armor with visible side rails.
            plateZ(cx - 3, cx + 3, 10, 21, 5, ARMOR);
            plateZ(cx - 2, cx + 2, 12, 18, 6, LIGHT);
            line(cx - 4, 8, 4, cx - 4, 23, 4, DARK);
            line(cx + 4, 8, 4, cx + 4, 23, 4, DARK);
            line(cx, 11, 7, cx, 21, 7, ACCENT);

            // Knee guards and upper thighs.
            plateZ(cx - 4, cx + 4, 26, 30, 5, TRIM);
            plateZ(cx - 3, cx + 3, 27, 30, 6, LIGHT);
            plateZ(cx - 4, cx + 4, 34, 44, 5, DARK);
            plateZ(cx - 3, cx + 3, 36, 42, 6, ARMOR);
            line(cx - 5, 34, 3, cx - 5, 45, 3, TRIM);
            line(cx + 5, 34, 3, cx + 5, 45, 3, TRIM);
            line(cx, 36, 7, cx, 43, 7, ACCENT);
        }

        // Pelvis and waist bridge the two legs.
        plateZ(-8, 8, 48, 51, 6, DARK);
        line(-7, 51, 7, 7, 51, 7, LIGHT);
        line(-9, 48, 5, -9, 52, 5, TRIM);
        line(9, 48, 5, 9, 52, 5, TRIM);
        line(-7, 52, 7, 7, 52, 7, ACCENT);
    }

    private void buildTorso() {
        // Chest armor is split into separate panels around an open cockpit/central reactor.
        plateZ(-9, -3, 64, 72, 6, DARK);
        plateZ(3, 9, 64, 72, 6, DARK);
        plateZ(-8, -4, 66, 70, 7, ARMOR);
        plateZ(4, 8, 66, 70, 7, ARMOR);
        plateZ(-5, 5, 56, 59, 6, TRIM);
        plateZ(-7, 7, 76, 77, 6, METAL);

        // Reactor: red glass, redstone and light, all as individual cubes.
        plateZ(-2, 2, 64, 69, 8, GLASS);
        plateZ(-1, 1, 65, 68, 9, CORE);
        block(0, 66, 10, GLOW);
        line(-3, 64, 8, -3, 70, 8, ACCENT);
        line(3, 64, 8, 3, 70, 8, ACCENT);

        // Frame and side panels give the torso depth without giant slabs.
        line(-10, 55, -5, -10, 77, -5, DARK);
        line(10, 55, -5, 10, 77, -5, DARK);
        line(-11, 56, 0, -11, 76, 0, TRIM);
        line(11, 56, 0, 11, 76, 0, TRIM);
        line(-9, 57, -7, 9, 57, -7, TRIM);
        line(-9, 76, -7, 9, 76, -7, TRIM);
        plateX(-11, 60, 72, -2, 1, ARMOR);
        plateX(11, 60, 72, -2, 1, ARMOR);
        line(0, 57, -8, 0, 75, -8, ACCENT);
    }

    private void buildArms() {
        for (int side : new int[]{-1, 1}) {
            int shoulder = side * 14;
            int arm = side * 16;

            // Shoulder caps.
            plateZ(shoulder - 4, shoulder + 4, 74, 79, 6, DARK);
            plateZ(shoulder - 3, shoulder + 3, 76, 78, 7, ARMOR);
            line(shoulder - 4, 73, 8, shoulder + 4, 73, 8, ACCENT);
            line(shoulder - 5, 82, -4, shoulder + 5, 82, -4, TRIM);

            // Upper arms, elbow hinges and forearm armor.
            plateZ(arm - 3, arm + 3, 60, 68, 5, DARK);
            plateZ(arm - 1, arm + 1, 62, 66, 6, LIGHT);
            line(arm - 4, 59, 3, arm - 4, 71, 3, TRIM);
            line(arm + 4, 59, 3, arm + 4, 71, 3, TRIM);

            plateZ(arm - 4, arm + 4, 54, 56, 5, TRIM);
            block(arm, 55, 6, CORE);

            plateZ(arm - 4, arm + 4, 42, 50, 5, ARMOR);
            plateZ(arm - 2, arm + 2, 44, 48, 6, LIGHT);
            line(arm - 5, 42, 2, arm - 5, 51, 2, DARK);
            line(arm + 5, 42, 2, arm + 5, 51, 2, DARK);
            line(arm, 42, 7, arm, 51, 7, ACCENT);

            // Wrist and closed mechanical fist.
            plateZ(arm - 3, arm + 3, 37, 39, 4, TRIM);
            plateZ(arm - 3, arm + 3, 31, 34, 5, DARK);
            line(arm - 2, 29, 5, arm - 2, 32, 5, METAL);
            line(arm, 29, 5, arm, 32, 5, METAL);
            line(arm + 2, 29, 5, arm + 2, 32, 5, METAL);
            line(arm - 3, 31, 6, arm + 3, 31, 6, LIGHT);
        }

        // Energy cannon on the right forearm: squared receiver and distinct barrel.
        plateZ(14, 20, 44, 49, 7, TRIM);
        plateZ(15, 19, 45, 48, 8, METAL);
        line(14, 44, 9, 14, 49, 9, DARK);
        line(20, 44, 9, 20, 49, 9, DARK);
        plateZ(15, 19, 45, 48, 13, ARMOR);
        line(16, 46, 14, 18, 46, 14, CORE);
        block(17, 46, 15, GLOW);
        line(14, 42, 8, 20, 42, 8, ACCENT);
    }

    private void buildHeadAndEquipment() {
        // Twin shoulder missile launchers, each with three visible tubes.
        for (int side : new int[]{-1, 1}) {
            int x = side * 14;
            plateZ(x - 3, x + 3, 84, 88, 4, STONE);
            plateY(x - 3, x + 3, 89, -3, 3, DARK);
            for (int tube = -3; tube <= 3; tube += 3) {
                line(x + tube, 85, 5, x + tube, 88, 5, METAL);
                block(x + tube, 89, 5, ACCENT);
            }
        }

        // Rear power pack.
        line(-6, 58, -8, -6, 70, -8, DARK);
        line(6, 58, -8, 6, 70, -8, DARK);
        plateZ(-3, 3, 62, 69, -9, ARMOR);
        line(0, 61, -10, 0, 72, -10, ACCENT);

        // Neck and helmet: a clear face, visor and crown.
        line(-3, 78, -2, -3, 83, -2, TRIM);
        line(3, 78, -2, 3, 83, -2, TRIM);
        plateZ(-4, 4, 84, 95, 5, DARK);
        line(-5, 85, 2, -5, 96, 2, TRIM);
        line(5, 85, 2, 5, 96, 2, TRIM);
        plateZ(-3, 3, 88, 92, 6, ARMOR);
        plateZ(-2, 2, 91, 92, 7, GLASS);
        block(-3, 92, 7, GLOW);
        block(3, 92, 7, GLOW);
        plateZ(-3, 3, 85, 87, 6, METAL);
        line(-3, 97, 3, 3, 97, 3, LIGHT);
        line(0, 97, 4, 0, 99, 4, ACCENT);
    }

    private void block(int x, int y, int z, String block) {
        cells.put(new Cell(x, y, z), new Voxel(x, y, z, block));
    }

    private void line(int x1, int y1, int z1, int x2, int y2, int z2, String block) {
        int dx = Integer.compare(x2, x1), dy = Integer.compare(y2, y1), dz = Integer.compare(z2, z1);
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
}

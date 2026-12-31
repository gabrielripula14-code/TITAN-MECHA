package com.gabrielripula.titanmecha;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Detailed humanoid voxel mech built from full-size vanilla block displays.
 * Layered panels, narrow structural rails and exposed joints provide depth
 * without creating thousands of redundant display entities.
 */
final class VoxelModel {
    static final String DARK = "minecraft:polished_blackstone_bricks";
    static final String ARMOR = "minecraft:deepslate_bricks";
    static final String LIGHT = "minecraft:smooth_quartz";
    static final String ACCENT = "minecraft:red_terracotta";
    static final String GLASS = "minecraft:red_stained_glass";
    static final String CORE = "minecraft:redstone_block";
    static final String GLOW = "minecraft:sea_lantern";
    static final String METAL = "minecraft:iron_block";
    static final String TRIM = "minecraft:polished_deepslate";
    static final String JOINT = "minecraft:polished_basalt";
    static final String DETAIL = "minecraft:cut_copper";

    record Voxel(int x, int y, int z, String block) {}
    private record Cell(int x, int y, int z) {}
    private final Map<Cell, Voxel> cells = new LinkedHashMap<>();

    static List<Voxel> create() {
        VoxelModel model = new VoxelModel();
        model.buildLegs();
        model.buildPelvis();
        model.buildTorso();
        model.buildArms();
        model.buildHeadAndEquipment();

        List<Voxel> result = List.copyOf(model.cells.values());
        if (result.size() > 1800) {
            throw new IllegalStateException("Voxel model exceeds its 1800-display budget: " + result.size());
        }
        return result;
    }

    private void buildLegs() {
        for (int side : new int[] {-1, 1}) {
            int cx = side * 7;

            // Feet: recognizable boots with toe plates, heel rails and side guards.
            line(cx - 5, 1, -5, cx + 5, 1, -5, DARK);
            line(cx - 5, 1, -5, cx - 5, 1, 7, DARK);
            line(cx + 5, 1, -5, cx + 5, 1, 7, DARK);
            line(cx - 5, 1, 7, cx + 5, 1, 7, DARK);
            plateZ(cx - 3, cx + 3, 2, 4, 8, ARMOR);
            line(cx - 3, 2, 9, cx + 3, 2, 9, ACCENT);
            line(cx - 4, 2, -5, cx - 4, 5, 6, METAL);
            line(cx + 4, 2, -5, cx + 4, 5, 6, METAL);
            line(cx - 3, 5, 5, cx + 3, 5, 5, LIGHT);

            // Ankle collar and tapered shin armor.
            plateZ(cx - 2, cx + 2, 8, 11, 4, JOINT);
            plateZ(cx - 2, cx + 2, 12, 22, 4, ARMOR);
            plateZ(cx - 1, cx + 1, 14, 20, 6, LIGHT);
            plateZ(cx - 1, cx + 1, 13, 21, -3, DARK);
            line(cx - 3, 11, 3, cx - 3, 23, 3, TRIM);
            line(cx + 3, 11, 3, cx + 3, 23, 3, TRIM);
            line(cx, 13, 7, cx, 22, 7, ACCENT);
            line(cx - 2, 9, -4, cx - 2, 22, -4, METAL);
            line(cx + 2, 9, -4, cx + 2, 22, -4, METAL);

            // Knee joint and front guard.
            plateZ(cx - 3, cx + 3, 25, 28, 4, DARK);
            plateZ(cx - 2, cx + 2, 26, 27, 6, LIGHT);
            block(cx, 27, 7, GLOW);
            line(cx - 4, 25, 3, cx - 4, 29, 3, METAL);
            line(cx + 4, 25, 3, cx + 4, 29, 3, METAL);

            // Thigh shell, inset plate and piston rails.
            plateZ(cx - 2, cx + 2, 32, 43, 3, ARMOR);
            plateZ(cx - 1, cx + 1, 35, 41, 5, LIGHT);
            plateZ(cx - 1, cx + 1, 33, 42, -3, DARK);
            line(cx - 3, 32, 2, cx - 3, 44, 2, TRIM);
            line(cx + 3, 32, 2, cx + 3, 44, 2, TRIM);
            line(cx, 34, 7, cx, 42, 7, ACCENT);
            line(cx - 2, 32, -4, cx - 2, 43, -4, METAL);
            line(cx + 2, 32, -4, cx + 2, 43, -4, METAL);
        }
    }

    private void buildPelvis() {
        // Compact hip frame and waist armor connect both legs.
        plateZ(-6, 6, 46, 51, 3, DARK);
        plateZ(-4, 4, 48, 50, 5, ARMOR);
        plateZ(-2, 2, 47, 49, 7, LIGHT);
        line(-7, 48, 4, -7, 52, 4, TRIM);
        line(7, 48, 4, 7, 52, 4, TRIM);
        line(-5, 52, 5, 5, 52, 5, METAL);
        line(-4, 47, 8, 4, 47, 8, ACCENT);
        line(-5, 49, -4, -5, 52, -4, DARK);
        line(5, 49, -4, 5, 52, -4, DARK);
    }

    private void buildTorso() {
        // Narrow central frame with distinct front, rear and side surfaces.
        plateZ(-5, 5, 54, 76, -5, DARK);
        plateZ(-8, -6, 57, 74, 1, TRIM);
        plateZ(6, 8, 57, 74, 1, TRIM);
        plateZ(-7, 7, 74, 77, 3, METAL);
        plateZ(-6, 6, 54, 57, 3, ARMOR);
        plateZ(-5, 5, 57, 73, -7, JOINT);

        // Separate chest plates and shoulder-facing bevel lines.
        plateZ(-9, -4, 64, 71, 4, ARMOR);
        plateZ(4, 9, 64, 71, 4, ARMOR);
        plateZ(-8, -5, 66, 69, 6, LIGHT);
        plateZ(5, 8, 66, 69, 6, LIGHT);
        line(-9, 63, 5, -4, 63, 5, ACCENT);
        line(4, 63, 5, 9, 63, 5, ACCENT);
        line(-8, 72, 4, -4, 72, 4, DETAIL);
        line(4, 72, 4, 8, 72, 4, DETAIL);

        // Recessed reactor window, luminous core and protective brackets.
        plateZ(-2, 2, 63, 71, 5, DARK);
        plateZ(-1, 1, 65, 69, 7, GLASS);
        plateZ(-1, 1, 66, 68, 8, CORE);
        block(0, 67, 9, GLOW);
        line(-2, 63, 7, -2, 71, 7, DETAIL);
        line(2, 63, 7, 2, 71, 7, DETAIL);
        line(-1, 62, 7, 1, 62, 7, METAL);
        line(-1, 72, 7, 1, 72, 7, METAL);

        // Abdominal armor, side vents and back power conduits.
        for (int y = 58; y <= 62; y += 2) {
            line(-3, y, 5, 3, y, 5, TRIM);
        }
        for (int side : new int[] {-1, 1}) {
            int x = side * 9;
            line(x, 58, -3, x, 74, -3, DARK);
            line(x, 60, 3, x, 70, 3, ACCENT);
            line(side * 6, 58, -8, side * 6, 73, -8, DETAIL);
        }
        line(-4, 56, -8, 4, 56, -8, METAL);
        line(-4, 75, -8, 4, 75, -8, METAL);
    }

    private void buildArms() {
        for (int side : new int[] {-1, 1}) {
            int shoulder = side * 14;
            int arm = side * 16;

            // Broad shoulder plates, raised top ridge and red warning stripe.
            plateZ(shoulder - 3, shoulder + 3, 75, 81, 2, DARK);
            plateZ(shoulder - 2, shoulder + 2, 77, 80, 5, ARMOR);
            line(shoulder - 3, 75, 6, shoulder + 3, 75, 6, ACCENT);
            line(shoulder - 4, 82, -3, shoulder + 4, 82, -3, METAL);

            // Upper arm: front armor, rear plate and visible hydraulic rails.
            plateZ(arm - 2, arm + 2, 63, 73, 3, JOINT);
            plateZ(arm - 1, arm + 1, 65, 71, 5, LIGHT);
            plateZ(arm - 1, arm + 1, 64, 72, -3, DARK);
            line(arm - 3, 62, 2, arm - 3, 73, 2, TRIM);
            line(arm + 3, 62, 2, arm + 3, 73, 2, TRIM);
            line(arm, 64, 7, arm, 72, 7, ACCENT);
            line(arm - 2, 63, -4, arm - 2, 72, -4, METAL);
            line(arm + 2, 63, -4, arm + 2, 72, -4, METAL);

            // Elbow joint and armored forearm.
            plateZ(arm - 3, arm + 3, 57, 61, 3, DARK);
            line(arm - 2, 59, 6, arm + 2, 59, 6, DETAIL);
            block(arm, 59, 7, GLOW);
            plateZ(arm - 2, arm + 2, 44, 55, 3, ARMOR);
            plateZ(arm - 1, arm + 1, 46, 53, 5, LIGHT);
            plateZ(arm - 1, arm + 1, 45, 54, -3, DARK);
            line(arm - 3, 44, 2, arm - 3, 55, 2, TRIM);
            line(arm + 3, 44, 2, arm + 3, 55, 2, TRIM);
            line(arm, 45, 7, arm, 54, 7, ACCENT);

            // Wrist, palm and finger ridges.
            plateZ(arm - 2, arm + 2, 41, 43, 3, DARK);
            plateZ(arm - 2, arm + 2, 35, 40, 3, JOINT);
            plateZ(arm - 1, arm + 1, 36, 39, 5, ARMOR);
            line(arm - 2, 33, 5, arm - 2, 36, 5, METAL);
            line(arm, 33, 5, arm, 36, 5, METAL);
            line(arm + 2, 33, 5, arm + 2, 36, 5, METAL);
            line(arm - 2, 35, 6, arm + 2, 35, 6, LIGHT);
        }

        // Right forearm energy cannon with a stepped barrel and luminous muzzle.
        plateZ(14, 19, 46, 52, 6, DARK);
        plateZ(15, 18, 47, 51, 8, METAL);
        plateZ(16, 17, 48, 50, 10, ARMOR);
        line(16, 49, 11, 17, 49, 13, CORE);
        block(16, 49, 14, GLOW);
        line(14, 45, 6, 19, 45, 6, ACCENT);
        line(15, 53, 5, 18, 53, 5, DETAIL);
    }

    private void buildHeadAndEquipment() {
        // Neck assembly sits visibly between the chest and helmet.
        plateZ(-2, 2, 78, 83, -1, JOINT);
        line(-2, 79, 3, -2, 84, 3, METAL);
        line(2, 79, 3, 2, 84, 3, METAL);

        // Compact helmet with cheek guards, jaw plate, eyes and a red visor.
        plateZ(-3, 3, 85, 96, -3, DARK);
        line(-4, 86, 0, -4, 95, 0, TRIM);
        line(4, 86, 0, 4, 95, 0, TRIM);
        plateZ(-3, 3, 87, 91, 3, ARMOR);
        plateZ(-2, 2, 88, 89, 5, LIGHT);
        plateZ(-2, 2, 92, 94, 4, DARK);
        plateZ(-2, 2, 91, 93, 6, GLASS);
        line(-1, 92, 7, 1, 92, 7, CORE);
        block(-3, 92, 6, GLOW);
        block(3, 92, 6, GLOW);
        plateZ(-2, 2, 85, 86, 4, METAL);
        line(-3, 96, 2, 3, 96, 2, DETAIL);
        line(-2, 98, 1, 2, 98, 1, LIGHT);
        line(0, 98, 2, 0, 99, 2, ACCENT);

        // Shoulder-mounted missile pods, each with three distinct launch tubes.
        for (int side : new int[] {-1, 1}) {
            int x = side * 15;
            plateZ(x - 2, x + 2, 83, 87, -2, DARK);
            plateZ(x - 1, x + 1, 84, 86, 1, ARMOR);
            line(x - 2, 88, -2, x + 2, 88, -2, TRIM);
            for (int tube = -2; tube <= 2; tube += 2) {
                line(x + tube, 85, 2, x + tube, 88, 2, METAL);
                block(x + tube, 89, 3, ACCENT);
            }
        }

        // Backpack, paired exhausts and rear stabilizer fins.
        plateZ(-3, 3, 61, 72, -10, DARK);
        plateZ(-2, 2, 63, 70, -12, ARMOR);
        line(-3, 62, -13, -3, 72, -13, DETAIL);
        line(3, 62, -13, 3, 72, -13, DETAIL);
        line(0, 63, -14, 0, 70, -14, ACCENT);
        for (int side : new int[] {-1, 1}) {
            int x = side * 6;
            line(x, 62, -11, x, 72, -11, TRIM);
            line(x, 64, -12, x, 70, -12, METAL);
        }
    }

    private void block(int x, int y, int z, String block) {
        cells.put(new Cell(x, y, z), new Voxel(x, y, z, block));
    }

    /** Interpolates all three axes without overshooting diagonal endpoints. */
    private void line(int x1, int y1, int z1, int x2, int y2, int z2, String block) {
        int steps = Math.max(Math.max(Math.abs(x2 - x1), Math.abs(y2 - y1)), Math.abs(z2 - z1));
        if (steps == 0) {
            block(x1, y1, z1, block);
            return;
        }
        for (int i = 0; i <= steps; i++) {
            double t = i / (double) steps;
            int x = (int) Math.round(x1 + (x2 - x1) * t);
            int y = (int) Math.round(y1 + (y2 - y1) * t);
            int z = (int) Math.round(z1 + (z2 - z1) * t);
            block(x, y, z, block);
        }
    }

    private void plateZ(int x1, int x2, int y1, int y2, int z, String block) {
        for (int x = Math.min(x1, x2); x <= Math.max(x1, x2); x++) {
            for (int y = Math.min(y1, y2); y <= Math.max(y1, y2); y++) {
                block(x, y, z, block);
            }
        }
    }
}
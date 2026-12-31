package com.gabrielripula.titanmecha;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Detailed, full-scale voxel mech.
 *
 * Every occupied cell is rendered as one vanilla 1x1x1 block_display.
 * Geometry is built as layered armor, exposed joints and recessed panels;
 * it deliberately avoids oversized stretched display entities.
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
    static final String STONE = "minecraft:chiseled_deepslate";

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
            throw new IllegalStateException(
                "Detailed voxel model exceeds its 1800-display performance budget: " + result.size());
        }
        return result;
    }

    private void buildLegs() {
        for (int side : new int[] {-1, 1}) {
            int cx = side * 7;

            // Broad feet with a toe, heel, raised instep and visible side armor.
            plateY(cx - 5, cx + 5, 1, -5, 8, DARK);
            plateZ(cx - 5, cx + 5, 2, 5, 9, ARMOR);
            plateZ(cx - 4, cx + 4, 3, 4, 10, LIGHT);
            plateZ(cx - 4, cx + 4, 1, 2, -6, TRIM);
            line(cx - 6, 1, -5, cx - 6, 5, 8, METAL);
            line(cx + 6, 1, -5, cx + 6, 5, 8, METAL);
            line(cx - 4, 1, 10, cx + 4, 1, 10, ACCENT);
            line(cx - 4, 5, 8, cx + 4, 5, 8, DETAIL);

            // Ankles and shin armor: layered front plates create a tapered silhouette.
            plateZ(cx - 3, cx + 3, 7, 11, 4, JOINT);
            line(cx - 3, 8, 5, cx - 3, 14, 5, METAL);
            line(cx + 3, 8, 5, cx + 3, 14, 5, METAL);
            plateZ(cx - 4, cx + 4, 12, 24, 4, ARMOR);
            plateZ(cx - 2, cx + 2, 14, 21, 6, LIGHT);
            plateZ(cx - 1, cx + 1, 13, 23, 7, TRIM);
            line(cx - 5, 12, 2, cx - 5, 24, 2, DARK);
            line(cx + 5, 12, 2, cx + 5, 24, 2, DARK);
            line(cx, 13, 8, cx, 22, 8, ACCENT);
            plateZ(cx - 3, cx + 3, 12, 22, -3, DARK);

            // Knee housings and circular-looking mechanical pivots.
            plateZ(cx - 5, cx + 5, 25, 30, 4, DARK);
            plateZ(cx - 4, cx + 4, 26, 29, 6, LIGHT);
            line(cx - 2, 27, 8, cx + 2, 27, 8, DETAIL);
            block(cx, 28, 8, GLOW);
            line(cx - 5, 25, 3, cx - 5, 30, 3, METAL);
            line(cx + 5, 25, 3, cx + 5, 30, 3, METAL);

            // Thighs are wider than the shins, with outer rails and inner pistons.
            plateZ(cx - 4, cx + 4, 32, 45, 3, DARK);
            plateZ(cx - 3, cx + 3, 34, 43, 5, ARMOR);
            plateZ(cx - 2, cx + 2, 36, 41, 6, LIGHT);
            line(cx - 5, 33, 2, cx - 5, 45, 2, TRIM);
            line(cx + 5, 33, 2, cx + 5, 45, 2, TRIM);
            line(cx, 34, 7, cx, 43, 7, ACCENT);
            line(cx - 2, 32, -2, cx - 2, 44, -2, METAL);
            line(cx + 2, 32, -2, cx + 2, 44, -2, METAL);
            plateZ(cx - 3, cx + 3, 34, 43, -4, JOINT);
        }
    }

    private void buildPelvis() {
        // Hip block, waist ring and front abdominal armor.
        plateZ(-9, 9, 46, 52, 3, DARK);
        plateZ(-8, 8, 48, 51, 6, ARMOR);
        plateZ(-5, 5, 47, 50, 7, LIGHT);
        plateZ(-3, 3, 47, 49, 8, ACCENT);
        plateZ(-10, -7, 47, 52, 0, TRIM);
        plateZ(7, 10, 47, 52, 0, TRIM);
        line(-8, 52, 5, 8, 52, 5, METAL);
        line(-7, 46, 8, 7, 46, 8, DETAIL);
        line(-10, 49, -3, -10, 52, -3, DARK);
        line(10, 49, -3, 10, 52, -3, DARK);
    }

    private void buildTorso() {
        // Tapered torso frame. Front and rear armor are separate layers, not one slab.
        plateZ(-8, 8, 53, 77, -5, DARK);
        plateZ(-9, -5, 57, 75, 4, TRIM);
        plateZ(5, 9, 57, 75, 4, TRIM);
        plateZ(-8, 8, 73, 77, 4, METAL);
        plateZ(-7, 7, 54, 58, 5, ARMOR);
        plateZ(-7, 7, 74, 77, 6, ARMOR);

        // Chest pectorals with stepped white armor and red edge markings.
        plateZ(-10, -3, 64, 72, 5, ARMOR);
        plateZ(3, 10, 64, 72, 5, ARMOR);
        plateZ(-9, -4, 66, 70, 7, LIGHT);
        plateZ(4, 9, 66, 70, 7, LIGHT);
        line(-10, 63, 6, -4, 63, 6, ACCENT);
        line(4, 63, 6, 10, 63, 6, ACCENT);
        line(-9, 72, 7, -4, 72, 7, METAL);
        line(4, 72, 7, 9, 72, 7, METAL);

        // Reactor cavity with a bright lens and a visible protective frame.
        plateZ(-3, 3, 62, 72, 6, DARK);
        plateZ(-2, 2, 64, 70, 8, GLASS);
        plateZ(-1, 1, 65, 69, 9, CORE);
        block(0, 67, 10, GLOW);
        line(-3, 62, 8, -3, 72, 8, DETAIL);
        line(3, 62, 8, 3, 72, 8, DETAIL);
        line(-2, 61, 8, 2, 61, 8, METAL);
        line(-2, 73, 8, 2, 73, 8, METAL);

        // Abdominal segments and side vents.
        for (int y = 59; y <= 62; y += 2) {
            line(-4, y, 7, 4, y, 7, TRIM);
        }
        for (int side : new int[] {-1, 1}) {
            int x = side * 10;
            plateX(x, 59, 73, -2, 3, DARK);
            line(x, 61, 4, x, 70, 4, ACCENT);
            line(x, 57, -4, x, 75, -4, METAL);
        }

        // Back armor and twin auxiliary power rails.
        plateZ(-7, 7, 58, 74, -7, JOINT);
        plateZ(-5, 5, 61, 71, -8, ARMOR);
        line(-6, 59, -9, -6, 73, -9, DETAIL);
        line(6, 59, -9, 6, 73, -9, DETAIL);
        line(0, 58, -9, 0, 73, -9, ACCENT);
    }

    private void buildArms() {
        for (int side : new int[] {-1, 1}) {
            int shoulder = side * 14;
            int arm = side * 17;

            // Shoulder pauldrons: broad, stepped armor with a red identification stripe.
            plateZ(shoulder - 5, shoulder + 5, 75, 82, 2, DARK);
            plateZ(shoulder - 4, shoulder + 4, 77, 81, 5, ARMOR);
            plateZ(shoulder - 3, shoulder + 3, 78, 80, 7, LIGHT);
            line(shoulder - 4, 76, 8, shoulder + 4, 76, 8, ACCENT);
            line(shoulder - 5, 82, -3, shoulder + 5, 82, -3, METAL);

            // Upper arm: articulated inner structure and outer armor.
            plateZ(arm - 3, arm + 3, 62, 73, 3, JOINT);
            plateZ(arm - 3, arm + 3, 64, 71, 5, ARMOR);
            plateZ(arm - 2, arm + 2, 66, 69, 6, LIGHT);
            line(arm - 4, 62, 2, arm - 4, 73, 2, DARK);
            line(arm + 4, 62, 2, arm + 4, 73, 2, DARK);
            line(arm, 64, 7, arm, 71, 7, ACCENT);
            line(arm - 2, 63, -3, arm - 2, 72, -3, METAL);
            line(arm + 2, 63, -3, arm + 2, 72, -3, METAL);

            // Elbow joint and forearm armor.
            plateZ(arm - 4, arm + 4, 57, 61, 3, DARK);
            plateZ(arm - 3, arm + 3, 58, 60, 5, DETAIL);
            block(arm, 59, 6, GLOW);
            plateZ(arm - 4, arm + 4, 43, 55, 3, ARMOR);
            plateZ(arm - 3, arm + 3, 45, 53, 5, LIGHT);
            line(arm - 5, 43, 1, arm - 5, 55, 1, TRIM);
            line(arm + 5, 43, 1, arm + 5, 55, 1, TRIM);
            line(arm, 44, 7, arm, 54, 7, ACCENT);
            plateZ(arm - 3, arm + 3, 44, 54, -3, DARK);

            // Wrist collar, palm and three metal finger ridges.
            plateZ(arm - 3, arm + 3, 40, 42, 3, DARK);
            plateZ(arm - 3, arm + 3, 34, 39, 3, JOINT);
            plateZ(arm - 2, arm + 2, 35, 38, 5, ARMOR);
            line(arm - 2, 32, 5, arm - 2, 35, 5, METAL);
            line(arm, 32, 5, arm, 35, 5, METAL);
            line(arm + 2, 32, 5, arm + 2, 35, 5, METAL);
            line(arm - 3, 34, 6, arm + 3, 34, 6, LIGHT);
        }

        // Heavy right-arm energy cannon: receiver, barrel rings and luminous muzzle.
        plateZ(14, 21, 45, 52, 6, DARK);
        plateZ(15, 20, 46, 51, 8, METAL);
        plateZ(16, 19, 47, 50, 10, ARMOR);
        plateZ(16, 19, 47, 50, 13, TRIM);
        line(16, 48, 14, 19, 48, 14, CORE);
        block(17, 48, 15, GLOW);
        line(14, 44, 7, 21, 44, 7, ACCENT);
        line(15, 53, 5, 20, 53, 5, DETAIL);
    }

    private void buildHeadAndEquipment() {
        // Neck is narrow and recessed between the shoulder assemblies.
        plateZ(-3, 3, 78, 84, -1, JOINT);
        line(-3, 79, 3, -3, 84, 3, METAL);
        line(3, 79, 3, 3, 84, 3, METAL);

        // Helmet: compact armored skull, layered jaw, luminous visor and crest.
        plateZ(-4, 4, 85, 96, -3, DARK);
        plateZ(-5, -4, 86, 95, 0, TRIM);
        plateZ(4, 5, 86, 95, 0, TRIM);
        plateZ(-4, 4, 86, 91, 3, ARMOR);
        plateZ(-3, 3, 88, 90, 5, LIGHT);
        plateZ(-3, 3, 92, 94, 4, DARK);
        plateZ(-2, 2, 91, 93, 6, GLASS);
        line(-2, 92, 7, 2, 92, 7, CORE);
        block(-3, 92, 6, GLOW);
        block(3, 92, 6, GLOW);
        plateZ(-3, 3, 85, 87, 4, METAL);
        line(-4, 95, 2, 4, 95, 2, DETAIL);
        line(-2, 97, 1, 2, 97, 1, LIGHT);
        line(0, 97, 2, 0, 99, 2, ACCENT);
        line(-5, 89, 1, -5, 93, 1, METAL);
        line(5, 89, 1, 5, 93, 1, METAL);

        // Twin missile pods, set behind the head and above the shoulders.
        for (int side : new int[] {-1, 1}) {
            int x = side * 15;
            plateZ(x - 3, x + 3, 83, 88, -2, DARK);
            plateZ(x - 2, x + 2, 84, 87, 1, ARMOR);
            plateY(x - 2, x + 2, 89, -2, 2, TRIM);
            for (int tube = -2; tube <= 2; tube += 2) {
                line(x + tube, 85, 2, x + tube, 88, 2, METAL);
                block(x + tube, 89, 3, ACCENT);
            }
            line(x - 3, 84, 3, x + 3, 84, 3, DETAIL);
        }

        // Rear power pack with two exhaust stacks and angular stabilizer fins.
        plateZ(-5, 5, 60, 73, -10, DARK);
        plateZ(-4, 4, 62, 71, -12, ARMOR);
        plateZ(-2, 2, 64, 70, -13, JOINT);
        line(-4, 61, -13, -4, 72, -13, DETAIL);
        line(4, 61, -13, 4, 72, -13, DETAIL);
        line(0, 63, -14, 0, 71, -14, ACCENT);
        for (int side : new int[] {-1, 1}) {
            int x = side * 7;
            plateX(x, 62, 72, -11, -7, TRIM);
            line(x, 64, -12, x, 70, -12, METAL);
        }
    }

    private void block(int x, int y, int z, String block) {
        cells.put(new Cell(x, y, z), new Voxel(x, y, z, block));
    }

    private void line(int x1, int y1, int z1, int x2, int y2, int z2, String block) {
        int dx = Integer.compare(x2, x1);
        int dy = Integer.compare(y2, y1);
        int dz = Integer.compare(z2, z1);
        int steps = Math.max(Math.max(Math.abs(x2 - x1), Math.abs(y2 - y1)), Math.abs(z2 - z1));
        for (int i = 0; i <= steps; i++) {
            block(x1 + dx * i, y1 + dy * i, z1 + dz * i, block);
        }
    }

    private void plateZ(int x1, int x2, int y1, int y2, int z, String block) {
        for (int x = Math.min(x1, x2); x <= Math.max(x1, x2); x++) {
            for (int y = Math.min(y1, y2); y <= Math.max(y1, y2); y++) {
                block(x, y, z, block);
            }
        }
    }

    private void plateX(int x, int y1, int y2, int z1, int z2, String block) {
        for (int y = Math.min(y1, y2); y <= Math.max(y1, y2); y++) {
            for (int z = Math.min(z1, z2); z <= Math.max(z1, z2); z++) {
                block(x, y, z, block);
            }
        }
    }

    private void plateY(int x1, int x2, int y, int z1, int z2, String block) {
        for (int x = Math.min(x1, x2); x <= Math.max(x1, x2); x++) {
            for (int z = Math.min(z1, z2); z <= Math.max(z1, z2); z++) {
                block(x, y, z, block);
            }
        }
    }
}
package com.gabrielripula.titanmecha;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Humanoid 100-block mech assembled from full-size vanilla block displays.
 * Armor is represented by separated plates, edge rails and exposed joints
 * to retain depth and a readable silhouette without a huge entity count.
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
        model.connectAllParts();
        List<Voxel> result = List.copyOf(model.cells.values());
        if (result.size() > 6500) {
            throw new IllegalStateException("Armored voxel model exceeds its 6500-display budget: " + result.size());
        }
        return result;
    }

    private void buildLegs() {
        for (int side : new int[] {-1, 1}) {
            int cx = side * 7;

            // Feet: perimeter, toe armor, instep and side struts.
            line(cx - 5, 1, -5, cx + 5, 1, -5, DARK);
            line(cx - 5, 1, -5, cx - 5, 1, 7, DARK);
            line(cx + 5, 1, -5, cx + 5, 1, 7, DARK);
            line(cx - 5, 1, 7, cx + 5, 1, 7, DARK);
            // Bottom sole layer: completes the 100-block vertical envelope.
            line(cx - 5, 0, -5, cx + 5, 0, -5, DARK);
            line(cx - 5, 0, -5, cx - 5, 0, 7, DARK);
            line(cx + 5, 0, -5, cx + 5, 0, 7, DARK);
            line(cx - 5, 0, 7, cx + 5, 0, 7, DARK);
            // Filled boot core: keeps the foot from reading as a hollow frame.
            fillBox(cx - 1, cx + 1, 1, 3, -2, 4, DARK);
            plateZ(cx - 3, cx + 3, 2, 3, 8, ARMOR);
            line(cx - 3, 2, 9, cx + 3, 2, 9, ACCENT);
            line(cx - 4, 2, -5, cx - 4, 5, 6, METAL);
            line(cx + 4, 2, -5, cx + 4, 5, 6, METAL);
            line(cx - 3, 5, 5, cx + 3, 5, 5, LIGHT);

            // Continuous armored leg shell: front, rear and side faces.
            shellBox(cx - 2, cx + 2, 10, 43, -3, 3, ARMOR);
            // Ankle, shin front plate and rear support.
            plateZ(cx - 1, cx + 1, 8, 10, 4, JOINT);
            // Dense shin core with a front armor face.
            fillBox(cx - 1, cx + 1, 12, 23, 1, 2, JOINT);
            plateZ(cx, cx, 12, 20, 4, ARMOR);
            plateZ(cx, cx, 14, 19, 6, LIGHT);
            plateZ(cx, cx, 13, 20, -3, DARK);
            line(cx - 2, 10, 3, cx - 2, 22, 3, TRIM);
            line(cx + 2, 10, 3, cx + 2, 22, 3, TRIM);
            line(cx, 12, 7, cx, 22, 7, ACCENT);
            line(cx - 1, 9, -4, cx - 1, 21, -4, METAL);
            line(cx + 1, 9, -4, cx + 1, 21, -4, METAL);

            // Knee guard, pivot and side pins.
            fillBox(cx - 2, cx + 2, 25, 27, 1, 2, DARK);
            plateZ(cx - 1, cx + 1, 25, 26, 4, DARK);
            line(cx - 2, 27, 4, cx + 2, 27, 4, LIGHT);
            block(cx, 27, 6, GLOW);
            line(cx - 3, 25, 3, cx - 3, 29, 3, METAL);
            line(cx + 3, 25, 3, cx + 3, 29, 3, METAL);

            // Thigh armor with a narrow inset and hydraulic rods.
            // Thigh core gives the upper leg a solid rectangular profile.
            fillBox(cx - 1, cx + 1, 32, 42, 1, 2, ARMOR);
            plateZ(cx, cx, 32, 42, 3, ARMOR);
            plateZ(cx, cx, 35, 40, 5, LIGHT);
            plateZ(cx, cx, 33, 42, -3, DARK);
            line(cx - 2, 32, 2, cx - 2, 43, 2, TRIM);
            line(cx + 2, 32, 2, cx + 2, 43, 2, TRIM);
            line(cx, 34, 6, cx, 42, 6, ACCENT);
            line(cx - 1, 32, -4, cx - 1, 42, -4, METAL);
            line(cx + 1, 32, -4, cx + 1, 42, -4, METAL);
        }
    }

    private void buildPelvis() {
        // Waist ring and hip guards, kept open between the two leg assemblies.
        line(-7, 47, 3, 7, 47, 3, DARK);
        line(-7, 51, 3, 7, 51, 3, DARK);
        line(-7, 47, 3, -7, 51, 3, TRIM);
        line(7, 47, 3, 7, 51, 3, TRIM);
        plateZ(-3, 3, 48, 50, 5, ARMOR);
        line(-3, 47, 7, 3, 47, 7, ACCENT);
        line(-5, 48, -4, -5, 52, -4, METAL);
        line(5, 48, -4, 5, 52, -4, METAL);
        line(-4, 52, 4, 4, 52, 4, LIGHT);
        // Central hip mass physically overlaps both thigh assemblies.
        fillBox(-6, 6, 48, 50, 1, 2, DARK);
    }

    private void buildTorso() {
        // Open structural frame: side rails, rear ribs and top/bottom crossbars.
        line(-7, 56, -5, -7, 75, -5, DARK);
        line(7, 56, -5, 7, 75, -5, DARK);
        line(-7, 56, -5, 7, 56, -5, DARK);
        line(-7, 75, -5, 7, 75, -5, DARK);
        line(0, 56, -6, 0, 75, -6, JOINT);
        line(-8, 58, 1, -8, 73, 1, TRIM);
        line(8, 58, 1, 8, 73, 1, TRIM);

        // Continuous torso shell closes the empty chest and abdomen.
        // The central cockpit remains hollow inside the shell.
        shellBox(-7, 7, 56, 75, -5, 5, DARK);

        // Pectoral plates are separated from the central reactor window.
        plateZ(-8, -6, 65, 70, 6, ARMOR);
        plateZ(6, 8, 65, 70, 4, ARMOR);
        plateZ(-7, -6, 67, 69, 6, LIGHT);
        plateZ(6, 7, 67, 69, 6, LIGHT);
        line(-9, 64, 5, -5, 64, 5, ACCENT);
        line(5, 64, 5, 9, 64, 5, ACCENT);
        line(-8, 72, 3, -5, 72, 3, DETAIL);
        line(5, 72, 3, 8, 72, 3, DETAIL);

        // Recessed reactor lens, visible from the front.
        plateZ(0, 0, 64, 69, 5, DARK);
        plateZ(-1, 1, 66, 68, 7, GLASS);
        block(0, 67, 8, CORE);
        block(0, 67, 9, GLOW);
        line(-2, 63, 6, -2, 71, 6, DETAIL);
        line(2, 63, 6, 2, 71, 6, DETAIL);
        line(-1, 62, 6, 1, 62, 6, METAL);
        line(-1, 72, 6, 1, 72, 6, METAL);

        // Segmented abdomen, side vents and shoulder mounting brackets.
        for (int y = 58; y <= 62; y += 2) {
            line(-3, y, 4, 3, y, 4, TRIM);
        }
        for (int side : new int[] {-1, 1}) {
            int x = side * 9;
            line(x, 60, -3, x, 72, -3, DARK);
            line(x, 62, 3, x, 69, 3, ACCENT);
            line(side * 6, 61, -8, side * 6, 71, -8, DETAIL);
            line(side * 10, 73, 0, side * 10, 78, 0, METAL);
        }
        line(-4, 56, -8, 4, 56, -8, METAL);
        line(-4, 75, -8, 4, 75, -8, METAL);

        // Two armored side columns add chest depth while leaving the cockpit open.
        fillBox(-7, -6, 56, 73, -2, 0, ARMOR);
        fillBox(6, 7, 56, 73, -2, 0, ARMOR);
        // Upper and lower cross-sections close the chest frame around the pilot.
        fillBox(-3, 3, 56, 58, -2, 1, DARK);
        fillBox(-3, 3, 74, 76, -2, 1, DARK);
    }

    private void buildArms() {
        for (int side : new int[] {-1, 1}) {
            int shoulder = side * 14;
            int arm = side * 16;

            // Shoulder caps with an upper ridge and red ID stripe.
            shellBox(arm - 2, arm + 2, 45, 72, -3, 3, ARMOR);
            plateZ(shoulder - 1, shoulder + 1, 76, 80, 2, DARK);
            fillBox(shoulder - 2, shoulder + 2, 77, 79, 0, 1, DARK);
            plateZ(shoulder, shoulder, 78, 79, 5, ARMOR);
            line(shoulder - 3, 75, 6, shoulder + 3, 75, 6, ACCENT);
            line(shoulder - 3, 81, -3, shoulder + 3, 81, -3, METAL);

            // Upper arms: front and rear panels plus paired actuators.
            // Upper-arm core fills the gap between front and rear armor.
            fillBox(arm - 1, arm + 1, 64, 71, 1, 2, JOINT);
            plateZ(arm, arm, 64, 72, 3, JOINT);
            plateZ(arm, arm, 66, 70, 5, LIGHT);
            plateZ(arm, arm, 64, 72, -3, DARK);
            line(arm - 2, 63, 2, arm - 2, 73, 2, TRIM);
            line(arm + 2, 63, 2, arm + 2, 73, 2, TRIM);
            line(arm, 64, 6, arm, 72, 6, ACCENT);
            line(arm - 1, 63, -4, arm - 1, 72, -4, METAL);
            line(arm + 1, 63, -4, arm + 1, 72, -4, METAL);

            // Elbow hinge and forearm shell.
            plateZ(arm - 2, arm + 2, 58, 60, 3, DARK);
            line(arm - 2, 59, 5, arm + 2, 59, 5, DETAIL);
            block(arm, 59, 6, GLOW);
            // Forearm core creates a continuous armored gauntlet.
            fillBox(arm - 1, arm + 1, 45, 53, 1, 2, ARMOR);
            plateZ(arm, arm, 45, 55, 3, ARMOR);
            plateZ(arm, arm, 47, 53, 5, LIGHT);
            plateZ(arm, arm, 45, 55, -3, DARK);
            line(arm - 2, 44, 2, arm - 2, 55, 2, TRIM);
            line(arm + 2, 44, 2, arm + 2, 55, 2, TRIM);
            line(arm, 45, 6, arm, 54, 6, ACCENT);

            // Wrist collar, palm and three finger rails.
            plateZ(arm - 1, arm + 1, 41, 43, 3, DARK);
            fillBox(arm - 1, arm + 1, 36, 39, 1, 2, JOINT);
            plateZ(arm, arm, 36, 40, 3, JOINT);
            line(arm - 1, 33, 5, arm - 1, 36, 5, METAL);
            line(arm, 33, 5, arm, 36, 5, METAL);
            line(arm + 1, 33, 5, arm + 1, 36, 5, METAL);
            line(arm - 2, 35, 6, arm + 2, 35, 6, LIGHT);
        }

        // Right-arm cannon: compact receiver, ringed barrel and luminous muzzle.
        plateZ(14, 17, 47, 51, 6, DARK);
        plateZ(15, 16, 48, 50, 8, METAL);
        line(15, 49, 9, 16, 49, 12, CORE);
        block(16, 49, 13, GLOW);
        line(14, 46, 6, 17, 46, 6, ACCENT);
        line(14, 52, 5, 17, 52, 5, DETAIL);
    }

    private void buildHeadAndEquipment() {
        // Narrow neck.
        line(-2, 78, -1, -2, 84, -1, JOINT);
        line(2, 78, -1, 2, 84, -1, JOINT);
        line(-2, 83, 3, 2, 83, 3, METAL);

        // Helmet frame, cheek guards, jaw, red visor and crown crest.
        line(-3, 85, -3, -3, 96, -3, DARK);
        line(3, 85, -3, 3, 96, -3, DARK);
        line(-3, 85, -3, 3, 85, -3, DARK);
        line(-3, 96, -3, 3, 96, -3, DARK);
        plateZ(-2, 2, 87, 90, 3, ARMOR);
        plateZ(-2, 2, 88, 89, 5, LIGHT);
        plateZ(-1, 1, 91, 92, 4, GLASS);
        line(-1, 92, 6, 1, 92, 6, CORE);
        block(-3, 92, 5, GLOW);
        block(3, 92, 5, GLOW);
        line(-4, 88, 0, -4, 94, 0, TRIM);
        line(4, 88, 0, 4, 94, 0, TRIM);
        line(-2, 97, 1, 2, 97, 1, LIGHT);
        line(0, 98, 1, 0, 99, 1, ACCENT);
        // Compact helmet core: the head reads as armor, not four floating rails.
        fillBox(-2, 2, 87, 94, 0, 1, DARK);

        // Shoulder missile pods and three visible launch tubes per side.
        for (int side : new int[] {-1, 1}) {
            int x = side * 15;
            plateZ(x, x, 84, 87, -2, DARK);
            line(x - 2, 83, -2, x - 2, 88, -2, TRIM);
            line(x + 2, 83, -2, x + 2, 88, -2, TRIM);
            line(x - 1, 88, -2, x + 1, 88, -2, METAL);
            for (int tube = -2; tube <= 2; tube += 2) {
                line(x + tube, 85, 2, x + tube, 88, 2, METAL);
                block(x + tube, 89, 3, ACCENT);
            }
        }

        // Rear reactor pack, exhaust rails and stabilizer fins.
        line(-3, 61, -10, -3, 72, -10, DARK);
        line(3, 61, -10, 3, 72, -10, DARK);
        line(-3, 61, -10, 3, 61, -10, DARK);
        line(-3, 72, -10, 3, 72, -10, DARK);
        line(-2, 63, -12, -2, 70, -12, ARMOR);
        line(2, 63, -12, 2, 70, -12, ARMOR);
        line(0, 64, -13, 0, 70, -13, ACCENT);
        for (int side : new int[] {-1, 1}) {
            int x = side * 6;
            line(x, 62, -10, x, 72, -10, TRIM);
            line(x, 64, -11, x, 70, -11, METAL);
        }
    }

    private void block(int x, int y, int z, String block) {
        cells.put(new Cell(x, y, z), new Voxel(x, y, z, block));
    }

    /**
     * Draws a face-connected Manhattan line. Diagonal interpolation can leave
     * cubes touching only at corners, which looks disconnected in-game.
     */
    private void line(int x1, int y1, int z1, int x2, int y2, int z2, String block) {
        int x = x1;
        int y = y1;
        int z = z1;
        block(x, y, z, block);
        while (x != x2) {
            x += Integer.compare(x2, x);
            block(x, y, z, block);
        }
        while (y != y2) {
            y += Integer.compare(y2, y);
            block(x, y, z, block);
        }
        while (z != z2) {
            z += Integer.compare(z2, z);
            block(x, y, z, block);
        }
    }

    /**
     * Finds every 6-neighbour-connected group and adds compact mechanical
     * struts between groups. This prevents detached plates, lights and limbs.
     */
    private void connectAllParts() {
        Set<Cell> remaining = new HashSet<>(cells.keySet());
        List<Set<Cell>> groups = new ArrayList<>();

        while (!remaining.isEmpty()) {
            Cell seed = remaining.iterator().next();
            Set<Cell> group = new HashSet<>();
            ArrayDeque<Cell> queue = new ArrayDeque<>();
            queue.add(seed);
            remaining.remove(seed);

            while (!queue.isEmpty()) {
                Cell current = queue.removeFirst();
                group.add(current);
                Cell[] neighbours = {
                    new Cell(current.x() + 1, current.y(), current.z()),
                    new Cell(current.x() - 1, current.y(), current.z()),
                    new Cell(current.x(), current.y() + 1, current.z()),
                    new Cell(current.x(), current.y() - 1, current.z()),
                    new Cell(current.x(), current.y(), current.z() + 1),
                    new Cell(current.x(), current.y(), current.z() - 1)
                };
                for (Cell next : neighbours) {
                    if (remaining.remove(next)) queue.addLast(next);
                }
            }
            groups.add(group);
        }

        if (groups.size() <= 1) return;
        groups.sort((a, b) -> Integer.compare(b.size(), a.size()));

        Set<Cell> assembly = new HashSet<>(groups.get(0));
        for (int i = 1; i < groups.size(); i++) {
            Set<Cell> detached = groups.get(i);
            Cell bestMain = null;
            Cell bestDetached = null;
            int bestDistance = Integer.MAX_VALUE;

            for (Cell a : assembly) {
                for (Cell b : detached) {
                    int distance = Math.abs(a.x() - b.x())
                        + Math.abs(a.y() - b.y())
                        + Math.abs(a.z() - b.z());
                    if (distance < bestDistance) {
                        bestDistance = distance;
                        bestMain = a;
                        bestDetached = b;
                    }
                }
            }

            if (bestMain != null && bestDetached != null) {
                addMechanicalStrut(bestMain, bestDetached, assembly);
            }
            assembly.addAll(detached);
        }
    }

    private void addMechanicalStrut(Cell start, Cell end, Set<Cell> assembly) {
        int x = start.x();
        int y = start.y();
        int z = start.z();

        // Vertical first, then lateral axes: struts tend to follow the mech frame.
        while (y != end.y()) {
            y += Integer.compare(end.y(), y);
            addStrutCell(x, y, z, assembly);
        }
        while (x != end.x()) {
            x += Integer.compare(end.x(), x);
            addStrutCell(x, y, z, assembly);
        }
        while (z != end.z()) {
            z += Integer.compare(end.z(), z);
            addStrutCell(x, y, z, assembly);
        }
    }

    private void addStrutCell(int x, int y, int z, Set<Cell> assembly) {
        Cell cell = new Cell(x, y, z);
        cells.putIfAbsent(cell, new Voxel(x, y, z, JOINT));
        assembly.add(cell);
    }

    private void fillBox(int x1, int x2, int y1, int y2, int z1, int z2, String block) {
        for (int x = Math.min(x1, x2); x <= Math.max(x1, x2); x++) {
            for (int y = Math.min(y1, y2); y <= Math.max(y1, y2); y++) {
                for (int z = Math.min(z1, z2); z <= Math.max(z1, z2); z++) {
                    block(x, y, z, block);
                }
            }
        }
    }

    /** Adds only the outer faces of a cuboid, creating armor volume without a solid core. */
    private void shellBox(int x1, int x2, int y1, int y2, int z1, int z2, String block) {
        int minX = Math.min(x1, x2), maxX = Math.max(x1, x2);
        int minY = Math.min(y1, y2), maxY = Math.max(y1, y2);
        int minZ = Math.min(z1, z2), maxZ = Math.max(z1, z2);
        for (int x = minX; x <= maxX; x++) {
            for (int y = minY; y <= maxY; y++) {
                for (int z = minZ; z <= maxZ; z++) {
                    if (x == minX || x == maxX || y == minY || y == maxY
                            || z == minZ || z == maxZ) {
                        block(x, y, z, block);
                    }
                }
            }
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
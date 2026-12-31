package com.gabrielripula.titanmecha;

import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/** Lightweight CI check: no voxel may be visually detached from the mech. */
public final class VoxelModelDiagnostics {
    private record Pos(int x, int y, int z) {}

    private VoxelModelDiagnostics() {}

    public static void main(String[] args) {
        var voxels = VoxelModel.create();
        Map<Pos, VoxelModel.Voxel> positions = new HashMap<>();
        for (VoxelModel.Voxel voxel : voxels) {
            positions.put(new Pos(voxel.x(), voxel.y(), voxel.z()), voxel);
        }

        if (positions.isEmpty()) {
            throw new IllegalStateException("Voxel model is empty.");
        }

        Set<Pos> visited = new HashSet<>();
        ArrayDeque<Pos> queue = new ArrayDeque<>();
        Pos first = positions.keySet().iterator().next();
        visited.add(first);
        queue.add(first);

        while (!queue.isEmpty()) {
            Pos p = queue.removeFirst();
            Pos[] adjacent = {
                new Pos(p.x() + 1, p.y(), p.z()),
                new Pos(p.x() - 1, p.y(), p.z()),
                new Pos(p.x(), p.y() + 1, p.z()),
                new Pos(p.x(), p.y() - 1, p.z()),
                new Pos(p.x(), p.y(), p.z() + 1),
                new Pos(p.x(), p.y(), p.z() - 1)
            };
            for (Pos next : adjacent) {
                if (positions.containsKey(next) && visited.add(next)) {
                    queue.addLast(next);
                }
            }
        }

        if (visited.size() != positions.size()) {
            throw new IllegalStateException(
                "Detached voxel components remain: connected " + visited.size()
                    + " of " + positions.size());
        }

        int minY = voxels.stream().mapToInt(VoxelModel.Voxel::y).min().orElseThrow();
        int maxY = voxels.stream().mapToInt(VoxelModel.Voxel::y).max().orElseThrow();
        if (maxY - minY + 1 != 100) {
            throw new IllegalStateException(
                "Unexpected mech height: " + (maxY - minY + 1) + " blocks.");
        }

        System.out.println("TITAN MECHA voxel diagnostics passed: "
            + positions.size() + " blocks, one face-connected structure, "
            + (maxY - minY + 1) + " blocks high.");
    }
}

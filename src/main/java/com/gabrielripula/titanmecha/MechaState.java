package com.gabrielripula.titanmecha;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

import java.util.List;

final class MechaState {
    final ServerLevel level;
    final List<VoxelModel.Voxel> voxels;
    final List<Entity> pieces;
    double x;
    double y;
    double z;
    int quarterTurn;
    long stormChargeStartedAt = -1L;

    MechaState(ServerLevel level, double x, double y, double z, int quarterTurn,
               List<VoxelModel.Voxel> voxels, List<Entity> pieces) {
        this.level = level;
        this.x = x;
        this.y = y;
        this.z = z;
        this.quarterTurn = Math.floorMod(quarterTurn, 4);
        this.voxels = List.copyOf(voxels);
        this.pieces = List.copyOf(pieces);
    }

    void move(double dx, double dy, double dz, int newQuarterTurn) {
        x += dx;
        y += dy;
        z += dz;
        quarterTurn = Math.floorMod(newQuarterTurn, 4);
    }

    void updateParts() {
        for (int i = 0; i < pieces.size() && i < voxels.size(); i++) {
            Entity entity = pieces.get(i);
            if (entity.isRemoved()) continue;
            VoxelModel.Voxel voxel = voxels.get(i);
            int[] rotated = rotate(voxel.x(), voxel.z(), quarterTurn);
            entity.setPos(x + rotated[0], y + voxel.y(), z + rotated[1]);
        }
    }

    void placePilot(ServerPlayer player) {
        // The pilot sits inside the hollow central chest, behind the reactor window.
        player.setPos(x + 0.5, y + 63.0, z + 0.5);
    }

    static int[] rotate(int localX, int localZ, int quarterTurn) {
        return switch (Math.floorMod(quarterTurn, 4)) {
            case 1 -> new int[]{-localZ, localX};
            case 2 -> new int[]{-localX, -localZ};
            case 3 -> new int[]{localZ, -localX};
            default -> new int[]{localX, localZ};
        };
    }

    static int quantizeYaw(float yaw) {
        return Math.floorMod(Math.round(yaw / 90.0f), 4);
    }

    Vec3 center() {
        return new Vec3(x + 0.5, y + 63.0, z + 0.5);
    }
}

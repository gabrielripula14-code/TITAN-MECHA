package com.gabrielripula.titanmecha;

import com.mojang.brigadier.arguments.DoubleArgumentType;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.PermissionSet;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public final class MechaCommands {
    private static final Map<UUID, MechaState> ACTIVE = new ConcurrentHashMap<>();
    private static final Map<UUID, SpawnJob> SPAWNING = new ConcurrentHashMap<>();
    private static final DustParticleOptions RED = new DustParticleOptions(0xE60025, 2.4F);
    private static final DustParticleOptions HOT_RED = new DustParticleOptions(0xFF2438, 3.2F);
    private static final int SPAWN_PER_TICK = 48;

    private MechaCommands() {}

    public static void register() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registry, environment) ->
            dispatcher.register(Commands.literal("titanmecha")
                .then(Commands.literal("summon").executes(c -> summon(c.getSource().getPlayerOrException())))
                .then(Commands.literal("exit").executes(c -> exit(c.getSource().getPlayerOrException())))
                .then(Commands.literal("fire").executes(c -> fire(c.getSource().getPlayerOrException())))
                .then(Commands.literal("missile").executes(c -> missile(c.getSource().getPlayerOrException())))
                .then(Commands.literal("storm_start").executes(c -> startStorm(c.getSource().getPlayerOrException())))
                .then(Commands.literal("storm_release").executes(c -> releaseStorm(c.getSource().getPlayerOrException())))
                .then(Commands.literal("status").executes(c -> status(c.getSource().getPlayerOrException())))
                .then(Commands.literal("drive")
                    .then(Commands.argument("forward", DoubleArgumentType.doubleArg(-1, 1))
                        .then(Commands.argument("strafe", DoubleArgumentType.doubleArg(-1, 1))
                            .then(Commands.argument("vertical", DoubleArgumentType.doubleArg(-1, 1))
                                .executes(c -> drive(c.getSource().getPlayerOrException(),
                                    DoubleArgumentType.getDouble(c, "forward"),
                                    DoubleArgumentType.getDouble(c, "strafe"),
                                    DoubleArgumentType.getDouble(c, "vertical")))))))));
        ServerTickEvents.END_SERVER_TICK.register(MechaCommands::tickSpawns);
    }

    private static int summon(ServerPlayer player) {
        UUID id = player.getUUID();
        if (ACTIVE.containsKey(id) || SPAWNING.containsKey(id)) {
            player.sendSystemMessage(Component.literal("Você já está pilotando ou montando um TITAN MECHA."));
            return 0;
        }
        ServerLevel level = (ServerLevel) player.level();
        int bx = (int)Math.floor(player.getX());
        int by = (int)Math.floor(player.getY());
        int bz = (int)Math.floor(player.getZ());
        if (by < level.getMinY() || by + 100 >= level.getMaxY()) {
            player.sendSystemMessage(Component.literal("Não há altura livre suficiente para o mecha neste local."));
            return 0;
        }
        List<VoxelModel.Voxel> voxels;
        try { voxels = VoxelModel.create(); }
        catch (RuntimeException ex) {
            TitanMecha.LOGGER.error("TITAN MECHA: model generation failed", ex);
            player.sendSystemMessage(Component.literal("Falha ao preparar o modelo. Consulte latest.log."));
            return 0;
        }
        SpawnJob job = new SpawnJob(level, bx, by, bz, MechaState.quantizeYaw(player.getYRot()), voxels, player);
        SPAWNING.put(id, job);
        player.sendSystemMessage(Component.literal("TITAN MECHA: montando " + voxels.size()
            + " blocos individuais, cada um com tamanho 1×1×1."));
        TitanMecha.LOGGER.info("Starting full-size voxel build for {}: {} blocks.",
            player.getGameProfile().name(), voxels.size());
        return 1;
    }

    private static void tickSpawns(MinecraftServer server) {
        for (var entry : SPAWNING.entrySet()) {
            UUID playerId = entry.getKey();
            SpawnJob job = entry.getValue();
            ServerPlayer player = server.getPlayerList().getPlayer(playerId);
            if (player == null || player.level() != job.level) {
                cleanupNewDisplays(job);
                SPAWNING.remove(playerId);
                continue;
            }
            int stop = Math.min(job.cursor + SPAWN_PER_TICK, job.voxels.size());
            while (job.cursor < stop) {
                int index = job.cursor++;
                VoxelModel.Voxel v = job.voxels.get(index);
                BlockPos p = job.worldPos(index);
                String nbt = "{block_state:{Name:\"" + v.block() + "\"},"
                    + "transformation:{translation:[0.0f,0.0f,0.0f],"
                    + "left_rotation:[0.0f,0.0f,0.0f,1.0f],scale:[1.0f,1.0f,1.0f],"
                    + "right_rotation:[0.0f,0.0f,0.0f,1.0f]},"
                    + "Tags:[\"" + job.tag + "\",\"" + job.tag + "_v_" + index + "\"]}";
                String command = "summon minecraft:block_display " + p.getX() + " " + p.getY() + " " + p.getZ() + " " + nbt;
                try { server.getCommands().performPrefixedCommand(job.source, command); }
                catch (RuntimeException ex) {
                    TitanMecha.LOGGER.error("Failed creating voxel {} at {}", index, p, ex);
                }
            }
            if (job.cursor >= job.voxels.size()) {
                finishSpawn(job, player);
                SPAWNING.remove(playerId);
            }
        }
    }

    private static void finishSpawn(SpawnJob job, ServerPlayer player) {
        Map<BlockPos, Entity> byPosition = new HashMap<>();
        for (Entity e : job.level.getEntities((Entity)null, job.area(),
                entity -> entity instanceof Display.BlockDisplay
                    && !job.preexisting.contains(entity.getUUID()))) {
            byPosition.putIfAbsent(BlockPos.containing(e.position()), e);
        }
        List<Entity> pieces = new ArrayList<>(job.voxels.size());
        List<Integer> missing = new ArrayList<>();
        for (int i = 0; i < job.voxels.size(); i++) {
            Entity e = byPosition.get(job.worldPos(i));
            if (e == null) missing.add(i); else pieces.add(e);
        }
        if (!missing.isEmpty()) {
            cleanupNewDisplays(job);
            TitanMecha.LOGGER.error("Voxel spawn incomplete: {}/{}; missing indexes {}",
                pieces.size(), job.voxels.size(), missing.subList(0, Math.min(30, missing.size())));
            player.sendSystemMessage(Component.literal("Falha ao montar o mecha: " + pieces.size()
                + "/" + job.voxels.size() + " blocos. Consulte latest.log."));
            return;
        }
        MechaState state = new MechaState(job.level, job.bx, job.by, job.bz,
            job.quarterTurn, job.voxels, pieces);
        ACTIVE.put(player.getUUID(), state);
        state.updateParts();
        player.setNoGravity(true);
        player.noPhysics = true;
        player.setInvisible(true);
        player.setInvulnerable(true);
        state.placePilot(player);
        player.sendSystemMessage(Component.literal("TITAN MECHA 0.2.0-alpha.5 ativado. WASD: mover | Espaço/Shift: altitude | F: canhão | G: míssil | H: Tempestade Rubra | R: sair."));
        TitanMecha.LOGGER.info("Voxel build complete for {}: {} normal-size blocks.",
            player.getGameProfile().name(), pieces.size());
    }

    private static void cleanupNewDisplays(SpawnJob job) {
        for (Entity e : job.level.getEntities((Entity)null, job.area(),
                entity -> entity instanceof Display.BlockDisplay
                    && !job.preexisting.contains(entity.getUUID()))) e.discard();
    }

    private static int drive(ServerPlayer player, double forward, double strafe, double vertical) {
        MechaState s = ACTIVE.get(player.getUUID());
        if (s == null) return notPiloting(player);
        double yaw = Math.toRadians(player.getYRot());
        double dx = (-Math.sin(yaw) * forward + Math.cos(yaw) * strafe) * 0.45;
        double dz = ( Math.cos(yaw) * forward + Math.sin(yaw) * strafe) * 0.45;
        s.move(dx, vertical * 0.45, dz, MechaState.quantizeYaw(player.getYRot()));
        s.updateParts();
        s.placePilot(player);
        return 1;
    }

    private static int fire(ServerPlayer player) {
        MechaState s = ACTIVE.get(player.getUUID());
        if (s == null) return notPiloting(player);
        Vec3 start = player.getEyePosition();
        Vec3 impact = resolveAimImpact(s.level, player, 28.0, 1.0);
        drawBeam(s.level, start, impact, RED, Math.max(1, (int)Math.ceil(start.distanceTo(impact))));
        int damaged = applyImpact(s.level, player, impact, 4.5, 38, 1.8);
        s.level.sendParticles(ParticleTypes.EXPLOSION, impact.x, impact.y, impact.z, 8, 1, 1, 1, 0.08);
        player.sendSystemMessage(Component.literal("CANHÃO: " + damaged + " alvo(s) atingido(s)."));
        return 1;
    }

    private static int missile(ServerPlayer player) {
        MechaState s = ACTIVE.get(player.getUUID());
        if (s == null) return notPiloting(player);
        Vec3 start = player.getEyePosition();
        Vec3 impact = resolveAimImpact(s.level, player, 44.0, 1.25);
        drawBeam(s.level, start, impact, HOT_RED, Math.max(1, (int)Math.ceil(start.distanceTo(impact))));
        int damaged = applyImpact(s.level, player, impact, 7.0, 64, 3.5);
        destroyTerrain(s.level, player, impact, 3);
        s.level.sendParticles(ParticleTypes.EXPLOSION, impact.x, impact.y, impact.z, 28, 2, 2, 2, 0.16);
        player.sendSystemMessage(Component.literal("MÍSSIL: " + damaged + " alvo(s) atingido(s)."));
        return 1;
    }

    private static int startStorm(ServerPlayer player) {
        MechaState s = ACTIVE.get(player.getUUID());
        if (s == null) return notPiloting(player);
        if (s.stormChargeStartedAt >= 0) return 0;
        s.stormChargeStartedAt = s.level.getGameTime();
        player.sendSystemMessage(Component.literal("TEMPESTADE RUBRA: carregando. Segure H por até 6 segundos."));
        return 1;
    }

    private static int releaseStorm(ServerPlayer player) {
        MechaState s = ACTIVE.get(player.getUUID());
        if (s == null) return notPiloting(player);
        if (s.stormChargeStartedAt < 0) return 0;
        long elapsed = Math.max(0L, s.level.getGameTime() - s.stormChargeStartedAt);
        s.stormChargeStartedAt = -1;
        double charge = Math.min(1.0, elapsed / 120.0);
        float damage = (float)(85 + 515 * charge);
        double radius = 15 + 5 * charge;
        double knockback = 5.5 + 5 * charge;
        Vec3 center = resolveAimImpact(s.level, player, 22.0, 1.5);
        drawRedStorm(s.level, center, charge);
        int damaged = applyImpact(s.level, player, center, radius, damage, knockback);
        destroyTerrain(s.level, player, center, 7 + (int)Math.round(3 * charge));
        s.level.sendParticles(ParticleTypes.EXPLOSION, center.x, center.y + 1, center.z,
            45 + (int)(95 * charge), 4.5 + charge * 3, 1.5 + charge,
            4.5 + charge * 3, 0.2 + charge * 0.25);
        player.sendSystemMessage(Component.literal(String.format(Locale.ROOT,
            "TEMPESTADE RUBRA: carga %.0f%% | dano %.0f | alvos atingidos: %d.", charge * 100, damage, damaged)));
        return 1;
    }

    private static void drawBeam(ServerLevel level, Vec3 start, Vec3 end, DustParticleOptions dust, int steps) {
        Vec3 delta = end.subtract(start);
        for (int i = 0; i <= steps; i++) {
            Vec3 p = start.add(delta.scale(i / (double)steps));
            level.sendParticles(dust, p.x, p.y, p.z, 4, 0.09, 0.09, 0.09, 0.01);
            if (i % 4 == 0) level.sendParticles(ParticleTypes.ELECTRIC_SPARK,
                p.x, p.y, p.z, 2, 0.12, 0.12, 0.12, 0.02);
        }
    }

    private static void drawRedStorm(ServerLevel level, Vec3 center, double charge) {
        int arcs = 8 + (int)Math.round(charge * 16);
        int height = 32 + (int)Math.round(charge * 28);
        for (int arc = 0; arc < arcs; arc++) {
            double angle = Math.PI * 2 * arc / arcs;
            double bx = Math.cos(angle) * 9;
            double bz = Math.sin(angle) * 9;
            for (int step = 0; step <= 18; step++) {
                double t = step / 18.0;
                double jitter = Math.sin(step * 2.4 + arc) * (1 + t * 2);
                double x = center.x + bx * t + jitter;
                double y = center.y + height * (1 - t);
                double z = center.z + bz * t - jitter * 0.4;
                level.sendParticles(HOT_RED, x, y, z, 5, 0.18, 0.18, 0.18, 0.015);
                if (step % 3 == 0) level.sendParticles(ParticleTypes.ELECTRIC_SPARK,
                    x, y, z, 3, 0.2, 0.2, 0.2, 0.03);
            }
        }
        for (int degree = 0; degree < 360; degree += 6) {
            double angle = Math.toRadians(degree);
            double x = center.x + Math.cos(angle) * 15;
            double z = center.z + Math.sin(angle) * 15;
            level.sendParticles(HOT_RED, x, center.y + 0.2, z, 3, 0.1, 0.15, 0.1, 0.02);
        }
    }

    /**
     * Stops the attack at the first block or living target along the player's
     * actual view ray. The old implementation always exploded at a fixed
     * distance (28/44 blocks), so ordinary nearby targets were outside the
     * damage radius even though the beam appeared to pass through them.
     */
    private static Vec3 resolveAimImpact(ServerLevel level, ServerPlayer owner,
                                         double range, double beamRadius) {
        Vec3 start = owner.getEyePosition();
        Vec3 direction = owner.getLookAngle().normalize();
        Vec3 end = start.add(direction.scale(range));

        BlockHitResult blockHit = level.clip(new ClipContext(
            start, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, owner));
        if (blockHit.getType() == HitResult.Type.BLOCK) {
            end = blockHit.getLocation();
        }

        AABB search = new AABB(
            Math.min(start.x, end.x), Math.min(start.y, end.y), Math.min(start.z, end.z),
            Math.max(start.x, end.x), Math.max(start.y, end.y), Math.max(start.z, end.z)
        ).inflate(beamRadius + 1.0);

        Vec3 segment = end.subtract(start);
        double segmentLengthSq = segment.lengthSqr();
        double nearestT = Double.POSITIVE_INFINITY;
        Vec3 nearestPoint = null;

        for (Entity entity : level.getEntities(owner, search,
                candidate -> candidate instanceof LivingEntity living && living.isAlive())) {
            LivingEntity target = (LivingEntity)entity;
            Vec3 targetCenter = target.position().add(0, target.getBbHeight() * 0.5, 0);
            double t = segmentLengthSq < 1.0E-8 ? 0.0
                : targetCenter.subtract(start).dot(segment) / segmentLengthSq;
            if (t < 0.0 || t > 1.0 || t >= nearestT) continue;

            Vec3 closest = start.add(segment.scale(t));
            double collisionRadius = beamRadius + Math.max(0.35, target.getBbWidth() * 0.5);
            if (targetCenter.distanceToSqr(closest) <= collisionRadius * collisionRadius) {
                nearestT = t;
                nearestPoint = closest;
            }
        }
        return nearestPoint != null ? nearestPoint : end;
    }

    private static int applyImpact(ServerLevel level, ServerPlayer owner, Vec3 center,
                                   double radius, float damage, double knockback) {
        AABB area = AABB.ofSize(center, radius * 2, radius * 2, radius * 2);
        DamageSource source = level.damageSources().playerAttack(owner);
        int damaged = 0;
        for (Entity entity : level.getEntities(owner, area,
                candidate -> candidate instanceof LivingEntity living && living.isAlive())) {
            LivingEntity target = (LivingEntity)entity;
            Vec3 away = target.position().add(0, target.getBbHeight() * 0.5, 0).subtract(center);
            double distance = away.length();
            if (distance > radius) continue;

            // Count only confirmed server-side damage applications.
            if (target.hurtServer(level, source, damage)) {
                damaged++;
                Vec3 push = distance < 0.001 ? new Vec3(0, 1, 0) : away.normalize();
                target.setDeltaMovement(target.getDeltaMovement().add(push.scale(knockback)));
            }
        }
        return damaged;
    }

    private static void destroyTerrain(ServerLevel level, ServerPlayer player, Vec3 center, int radius) {
        int bx = (int)Math.floor(center.x), by = (int)Math.floor(center.y), bz = (int)Math.floor(center.z);
        int minY = Math.max(level.getMinY() + 1, by - 2);
        int maxY = Math.min(level.getMaxY() - 1, by + 4);
        int radiusSq = radius * radius;
        for (int x = bx - radius; x <= bx + radius; x++) {
            for (int z = bz - radius; z <= bz + radius; z++) {
                int dx = x - bx, dz = z - bz;
                if (dx * dx + dz * dz > radiusSq) continue;
                for (int y = minY; y <= maxY; y++) {
                    BlockPos pos = new BlockPos(x, y, z);
                    BlockState block = level.getBlockState(pos);
                    if (block.isAir() || block.hasBlockEntity() || block.is(Blocks.BEDROCK)
                        || block.is(Blocks.END_PORTAL) || block.is(Blocks.END_GATEWAY)
                        || block.is(Blocks.BARRIER)) continue;
                    level.destroyBlock(pos, false, player, 512);
                }
            }
        }
    }

    private static int exit(ServerPlayer player) {
        SpawnJob job = SPAWNING.remove(player.getUUID());
        if (job != null) {
            cleanupNewDisplays(job);
            player.sendSystemMessage(Component.literal("Montagem cancelada; blocos gerados removidos."));
            return 1;
        }
        MechaState s = ACTIVE.remove(player.getUUID());
        if (s == null) {
            player.sendSystemMessage(Component.literal("Você não está pilotando um TITAN MECHA."));
            return 0;
        }
        for (Entity e : s.pieces) if (!e.isRemoved()) e.discard();
        player.setNoGravity(false);
        player.noPhysics = false;
        player.setInvisible(false);
        player.setInvulnerable(false);
        player.setPos(s.x + 0.5, s.y + 1, s.z - 3);
        player.sendSystemMessage(Component.literal("Pilotagem encerrada. TITAN MECHA recolhido."));
        return 1;
    }

    private static int status(ServerPlayer player) {
        SpawnJob job = SPAWNING.get(player.getUUID());
        if (job != null) {
            player.sendSystemMessage(Component.literal("TITAN MECHA: montagem " + job.cursor + "/" + job.voxels.size() + " blocos."));
            return 1;
        }
        MechaState s = ACTIVE.get(player.getUUID());
        player.sendSystemMessage(Component.literal(s == null
            ? "TITAN MECHA: não pilotado. Use /titanmecha summon."
            : "TITAN MECHA ativo: " + s.pieces.size() + " blocos 1×1×1 | altura: 100 blocos."));
        return 1;
    }

    private static int notPiloting(ServerPlayer player) {
        player.sendSystemMessage(Component.literal("Você precisa estar pilotando. Use /titanmecha summon."));
        return 0;
    }

    private static final class SpawnJob {
        final ServerLevel level;
        final int bx, by, bz, quarterTurn;
        final List<VoxelModel.Voxel> voxels;
        final String tag;
        final Set<UUID> preexisting = new HashSet<>();
        final CommandSourceStack source;
        int cursor;

        SpawnJob(ServerLevel level, int bx, int by, int bz, int quarterTurn,
                 List<VoxelModel.Voxel> voxels, ServerPlayer player) {
            this.level = level;
            this.bx = bx; this.by = by; this.bz = bz;
            this.quarterTurn = quarterTurn;
            this.voxels = voxels;
            this.tag = "titanmecha_" + player.getUUID().toString().replace("-", "");
            this.source = level.getServer().createCommandSourceStack()
                .withLevel(level).withPosition(new Vec3(bx, by, bz))
                .withMaximumPermission(PermissionSet.ALL_PERMISSIONS);
            for (Entity e : level.getEntities((Entity)null, area(), entity -> entity instanceof Display.BlockDisplay))
                preexisting.add(e.getUUID());
        }

        BlockPos worldPos(int index) {
            VoxelModel.Voxel v = voxels.get(index);
            int[] r = MechaState.rotate(v.x(), v.z(), quarterTurn);
            return new BlockPos(bx + r[0], by + v.y(), bz + r[1]);
        }

        AABB area() {
            return new AABB(bx - 32, by - 2, bz - 32, bx + 33, by + 103, bz + 33);
        }
    }
}

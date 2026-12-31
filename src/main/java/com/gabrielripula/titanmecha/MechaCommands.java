package com.gabrielripula.titanmecha;

import com.mojang.brigadier.arguments.DoubleArgumentType;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.PermissionSet;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class MechaCommands {
 private static final Map<UUID, MechaState> ACTIVE = new ConcurrentHashMap<>();
 private static final DustParticleOptions RED_DUST = new DustParticleOptions(0xE60025, 2.4F);
 private static final DustParticleOptions HOT_RED = new DustParticleOptions(0xFF2438, 3.2F);
 private MechaCommands() {}

 public static void register() {
  CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
   dispatcher.register(Commands.literal("titanmecha")
    .then(Commands.literal("summon").executes(ctx -> summon(ctx.getSource().getPlayerOrException())))
    .then(Commands.literal("exit").executes(ctx -> exit(ctx.getSource().getPlayerOrException())))
    .then(Commands.literal("fire").executes(ctx -> fire(ctx.getSource().getPlayerOrException())))
    .then(Commands.literal("missile").executes(ctx -> missile(ctx.getSource().getPlayerOrException())))
    .then(Commands.literal("storm_start").executes(ctx -> startStormCharge(ctx.getSource().getPlayerOrException())))
    .then(Commands.literal("storm_release").executes(ctx -> releaseStorm(ctx.getSource().getPlayerOrException())))
    .then(Commands.literal("status").executes(ctx -> status(ctx.getSource().getPlayerOrException())))
    .then(Commands.literal("drive")
     .then(Commands.argument("forward", DoubleArgumentType.doubleArg(-1.0, 1.0))
      .then(Commands.argument("strafe", DoubleArgumentType.doubleArg(-1.0, 1.0))
       .then(Commands.argument("vertical", DoubleArgumentType.doubleArg(-1.0, 1.0))
        .executes(ctx -> drive(ctx.getSource().getPlayerOrException(),
         DoubleArgumentType.getDouble(ctx, "forward"),
         DoubleArgumentType.getDouble(ctx, "strafe"),
         DoubleArgumentType.getDouble(ctx, "vertical"))))))))
  );
 }

 private static int summon(ServerPlayer player) {
  exitSilently(player);
  ServerLevel level = (ServerLevel) player.level();
  Vec3 origin = new Vec3(player.getX(), Math.floor(player.getY()), player.getZ());
  float yaw = player.getYRot();
  String tag = tagFor(player);
  CommandSourceStack commandSource = level.getServer().createCommandSourceStack()
   .withLevel(level).withPosition(origin)
   .withMaximumPermission(PermissionSet.ALL_PERMISSIONS);

  int commandSuccesses = 0;
  for (int i = 0; i < MechaState.PARTS.size(); i++) {
   MechaCommands.Part part = MechaState.PARTS.get(i);
   String partTag = tag + "_part_" + i;
   String summonCommand = "summon minecraft:block_display ~ ~ ~ " + displayNbt(part, tag, partTag);
   try {
    int result = level.getServer().getCommands().performPrefixedCommand(commandSource, summonCommand);
    if (result > 0) commandSuccesses++;
    else TitanMecha.LOGGER.error("TITAN MECHA: summon command returned {} for module {}: {}", result, i, summonCommand);
   } catch (Exception exception) {
    TitanMecha.LOGGER.error("TITAN MECHA: failed to create module " + i + " (" + part.block() + ")", exception);
   }
  }
  TitanMecha.LOGGER.info("TITAN MECHA: {} of {} summon commands reported success.",
   commandSuccesses, MechaState.PARTS.size());

  AABB search = new AABB(origin.x - 80, origin.y - 10, origin.z - 80,
   origin.x + 80, origin.y + 140, origin.z + 80);
  List<Entity> spawnedPieces = level.getEntities((Entity) null, search, e -> e.entityTags().contains(tag));
  List<Entity> pieces = new java.util.ArrayList<>(MechaState.PARTS.size());
  for (int i = 0; i < MechaState.PARTS.size(); i++) {
   String expectedPartTag = tag + "_part_" + i;
   Entity match = spawnedPieces.stream()
    .filter(entity -> entity.entityTags().contains(expectedPartTag))
    .findFirst().orElse(null);
   if (match != null) pieces.add(match);
  }

  if (pieces.size() != MechaState.PARTS.size()) {
   for (Entity piece : pieces) piece.discard();
   player.sendSystemMessage(Component.literal("Falha ao montar o mecha: " + pieces.size()
    + "/" + MechaState.PARTS.size() + " módulos. Consulte latest.log."));
   TitanMecha.LOGGER.error("Mecha spawn incomplete for {}: {}/{}",
    player.getGameProfile().name(), pieces.size(), MechaState.PARTS.size());
   return 0;
  }

  MechaState state = new MechaState(level, origin, yaw, tag, pieces);
  ACTIVE.put(player.getUUID(), state);
  state.updateParts();
  player.setNoGravity(true);
  player.noPhysics = true;
  player.setInvisible(true);
  player.setInvulnerable(true);
  state.placePilot(player);
  player.sendSystemMessage(Component.literal("TITAN MECHA ativado. WASD: movimento | Espaço/Shift: altitude | F: canhão | G: míssil | H: Tempestade Rubra | R: sair."));
  TitanMecha.LOGGER.info("TITAN MECHA spawned for {} with {} modules.",
   player.getGameProfile().name(), pieces.size());
  return 1;
 }

 private static String displayNbt(MechaCommands.Part p, String tag, String partTag) {
  return "{block_state:{Name:\"" + p.block() + "\"},transformation:{translation:["
   + f(-p.width()/2.0) + "," + f(-p.height()/2.0) + "," + f(-p.depth()/2.0)
   + "],left_rotation:[0.0f,0.0f,0.0f,1.0f],scale:["
   + f(p.width()) + "," + f(p.height()) + "," + f(p.depth())
   + "],right_rotation:[0.0f,0.0f,0.0f,1.0f]},Tags:[\"" + tag + "\",\"" + partTag + "\"]}";
 }
 private static String f(double v) { return String.format(Locale.ROOT, "%.3ff", v); }

 private static int drive(ServerPlayer player, double forward, double strafe, double vertical) {
  MechaState state = ACTIVE.get(player.getUUID());
  if (state == null) return 0;
  float yaw = player.getYRot();
  double radians = Math.toRadians(yaw);
  double dx = (-Math.sin(radians)*forward + Math.cos(radians)*strafe)*0.85;
  double dz = ( Math.cos(radians)*forward + Math.sin(radians)*strafe)*0.85;
  state.move(dx, vertical*0.8, dz, yaw);
  state.updateParts();
  state.placePilot(player);
  return 1;
 }

 private static int fire(ServerPlayer player) {
  MechaState state = ACTIVE.get(player.getUUID());
  if (state == null) return notPiloting(player);
  ServerLevel level = state.level;
  Vec3 start = player.getEyePosition();
  Vec3 impact = start.add(player.getLookAngle().scale(26.0));
  drawBeam(level, start, impact, RED_DUST, 28);
  applyImpact(level, player, impact, 4.5, 34.0F, 1.7);
  level.sendParticles(ParticleTypes.EXPLOSION, impact.x, impact.y, impact.z, 8, 1, 1, 1, 0.08);
  return 1;
 }

 private static int missile(ServerPlayer player) {
  MechaState state = ACTIVE.get(player.getUUID());
  if (state == null) return notPiloting(player);
  ServerLevel level = state.level;
  Vec3 start = player.getEyePosition();
  Vec3 impact = start.add(player.getLookAngle().scale(42.0));
  drawBeam(level, start, impact, HOT_RED, 42);
  applyImpact(level, player, impact, 7.0, 58.0F, 3.4);
  destroyTerrain(level, player, impact, 2);
  level.sendParticles(ParticleTypes.EXPLOSION, impact.x, impact.y, impact.z, 24, 2, 2, 2, 0.16);
  return 1;
 }

 private static int startStormCharge(ServerPlayer player) {
  MechaState state = ACTIVE.get(player.getUUID());
  if (state == null) return notPiloting(player);
  if (state.stormChargeStartedAt >= 0) return 0;
  state.stormChargeStartedAt = state.level.getGameTime();
  player.sendSystemMessage(Component.literal("TEMPESTADE RUBRA: carregando..."));
  return 1;
 }

 private static int releaseStorm(ServerPlayer player) {
  MechaState state = ACTIVE.get(player.getUUID());
  if (state == null) return notPiloting(player);
  if (state.stormChargeStartedAt < 0) return 0;
  long elapsed = Math.max(0L, state.level.getGameTime() - state.stormChargeStartedAt);
  state.stormChargeStartedAt = -1L;
  double charge = Math.min(1.0, elapsed / 120.0);
  float damage = (float)(85.0 + 515.0 * charge);
  double radius = 15.0 + 5.0 * charge;
  double knockback = 5.5 + 5.0 * charge;
  ServerLevel level = state.level;
  Vec3 forward = player.getLookAngle();
  Vec3 center = new Vec3(state.x, state.y + 1.0, state.z)
   .add(forward.x*20.0, 0.0, forward.z*20.0);
  drawRedStorm(level, center, charge);
  applyImpact(level, player, center, radius, damage, knockback);
  destroyTerrain(level, player, center, 7 + (int)Math.round(3.0 * charge));
  level.sendParticles(ParticleTypes.EXPLOSION, center.x, center.y+1, center.z,
   45 + (int)(95 * charge), 4.5 + charge*3.0, 1.5 + charge,
   4.5 + charge*3.0, 0.2 + charge*0.25);
  player.sendSystemMessage(Component.literal(String.format(Locale.ROOT,
   "TEMPESTADE RUBRA: carga %.0f%% | dano %.0f.", charge*100.0, damage)));
  return 1;
 }

 private static void drawBeam(ServerLevel level, Vec3 start, Vec3 end,
  DustParticleOptions dust, int steps) {
  Vec3 delta = end.subtract(start);
  for (int i=0; i<=steps; i++) {
   Vec3 p = start.add(delta.scale(i/(double)steps));
   level.sendParticles(dust, p.x, p.y, p.z, 4, 0.09, 0.09, 0.09, 0.01);
   if (i%4==0) level.sendParticles(ParticleTypes.ELECTRIC_SPARK,
    p.x, p.y, p.z, 2, 0.12, 0.12, 0.12, 0.02);
  }
 }

 private static void drawRedStorm(ServerLevel level, Vec3 center, double charge) {
  int arcs = 8 + (int)Math.round(charge * 16.0);
  int height = 32 + (int)Math.round(charge * 28.0);
  for (int arc=0; arc<arcs; arc++) {
   double angle = Math.PI*2.0*arc/arcs;
   double baseX = Math.cos(angle)*9.0;
   double baseZ = Math.sin(angle)*9.0;
   for (int step=0; step<=18; step++) {
    double t = step/18.0;
    double jitter = Math.sin(step*2.4+arc)*(1.0+t*2.0);
    double x = center.x+baseX*t+jitter;
    double y = center.y+height*(1.0-t);
    double z = center.z+baseZ*t-jitter*0.4;
    level.sendParticles(HOT_RED, x, y, z, 5, 0.18, 0.18, 0.18, 0.015);
    if (step%3==0) level.sendParticles(ParticleTypes.ELECTRIC_SPARK,
     x, y, z, 3, 0.2, 0.2, 0.2, 0.03);
   }
  }
  for (int degree=0; degree<360; degree+=6) {
   double angle = Math.toRadians(degree);
   double x = center.x+Math.cos(angle)*15.0;
   double z = center.z+Math.sin(angle)*15.0;
   level.sendParticles(HOT_RED, x, center.y+0.2, z, 3, 0.1, 0.15, 0.1, 0.02);
  }
 }

 private static void applyImpact(ServerLevel level, ServerPlayer owner, Vec3 center,
  double radius, float damage, double knockback) {
  AABB area = AABB.ofSize(center, radius*2, radius*2, radius*2);
  DamageSource source = level.damageSources().playerAttack(owner);
  for (Entity entity : level.getEntities(owner, area, e -> e instanceof LivingEntity)) {
   LivingEntity target = (LivingEntity) entity;
   Vec3 away = target.position().subtract(center);
   double distance = away.length();
   if (distance > radius) continue;
   target.hurtServer(level, source, damage);
   Vec3 push = distance < 0.001 ? new Vec3(0,1,0) : away.normalize();
   target.setDeltaMovement(target.getDeltaMovement().add(push.scale(knockback)));
  }
 }

 private static void destroyTerrain(ServerLevel level, ServerPlayer player,
  Vec3 center, int radius) {
  int bx=(int)Math.floor(center.x), by=(int)Math.floor(center.y), bz=(int)Math.floor(center.z);
  int minY=Math.max(level.getMinY()+1, by-2);
  int maxY=Math.min(level.getMaxY()-1, by+4);
  int radiusSq=radius*radius;
  for (int x=bx-radius; x<=bx+radius; x++) {
   for (int z=bz-radius; z<=bz+radius; z++) {
    int dx=x-bx, dz=z-bz;
    if (dx*dx+dz*dz>radiusSq) continue;
    for (int y=minY; y<=maxY; y++) {
     BlockPos pos=new BlockPos(x,y,z);
     BlockState block=level.getBlockState(pos);
     if (block.isAir() || block.hasBlockEntity() || block.is(Blocks.BEDROCK)
      || block.is(Blocks.END_PORTAL) || block.is(Blocks.END_GATEWAY)
      || block.is(Blocks.BARRIER)) continue;
     level.destroyBlock(pos, false, player, 512);
    }
   }
  }
 }

 private static int exit(ServerPlayer player) {
  if (!exitSilently(player)) {
   player.sendSystemMessage(Component.literal("Você não está pilotando um TITAN MECHA."));
   return 0;
  }
  player.sendSystemMessage(Component.literal("Pilotagem encerrada. TITAN MECHA recolhido."));
  return 1;
 }
 private static boolean exitSilently(ServerPlayer player) {
  MechaState state=ACTIVE.remove(player.getUUID());
  if (state==null) return false;
  for (Entity piece:state.pieces) if (!piece.isRemoved()) piece.discard();
  player.setNoGravity(false);
  player.noPhysics=false;
  player.setInvisible(false);
  player.setInvulnerable(false);
  player.setPos(state.x, state.y+1.0, state.z-3.0);
  return true;
 }
 private static int status(ServerPlayer player) {
  MechaState state=ACTIVE.get(player.getUUID());
  player.sendSystemMessage(Component.literal(state==null
   ? "TITAN MECHA: não pilotado. Use /titanmecha summon."
   : "TITAN MECHA ativo: "+state.pieces.size()+" módulos | altura aproximada: 100 blocos."));
  return 1;
 }
 private static int notPiloting(ServerPlayer player) {
  player.sendSystemMessage(Component.literal("Você precisa estar pilotando. Use /titanmecha summon."));
  return 0;
 }
 private static String tagFor(ServerPlayer player) {
  return "titanmecha_"+player.getUUID().toString().replace("-", "");
 }
 static record Part(String block, double x, double y, double z, double width, double height, double depth) {}
}

package com.gabrielripula.titanmecha;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

final class MechaState {
 static final List<MechaCommands.Part> PARTS = buildParts();

 final ServerLevel level;
 final List<Entity> pieces;
 final String tag;
 double x, y, z;
 float yaw;
 long stormChargeStartedAt = -1L;

 MechaState(ServerLevel level, Vec3 origin, float yaw, String tag, List<Entity> pieces) {
  this.level = level;
  this.x = origin.x;
  this.y = origin.y;
  this.z = origin.z;
  this.yaw = yaw;
  this.tag = tag;
  this.pieces = List.copyOf(pieces);
 }

 void move(double dx, double dy, double dz, float newYaw) {
  x += dx;
  y += dy;
  z += dz;
  yaw = newYaw;
 }

 void updateParts() {
  double r = Math.toRadians(yaw);
  double c = Math.cos(r);
  double s = Math.sin(r);
  for (int i = 0; i < pieces.size() && i < PARTS.size(); i++) {
   Entity entity = pieces.get(i);
   if (entity.isRemoved()) continue;
   MechaCommands.Part part = PARTS.get(i);
   double rotatedX = part.x() * c - part.z() * s;
   double rotatedZ = part.x() * s + part.z() * c;
   entity.setPos(x + rotatedX, y + part.y(), z + rotatedZ);
   entity.setYRot(yaw);
  }
 }

 void placePilot(ServerPlayer player) {
  // Cockpit position: inside the upper torso, not inside the helmet.
  double r = Math.toRadians(yaw);
  player.setPos(x - 0.8 * Math.sin(r), y + 65.0, z + 0.8 * Math.cos(r));
  player.setYRot(yaw);
 }

 private static List<MechaCommands.Part> buildParts() {
  List<MechaCommands.Part> parts = new ArrayList<>();

  // FEET, ANKLES, SHINS, KNEES AND THIGHS.
  for (int side : new int[]{-1, 1}) {
   double x = side * 7.5;
   add(parts, "minecraft:polished_deepslate", x, 2.0, 2.0, 14.0, 3.5, 19.0);
   add(parts, "minecraft:smooth_quartz", x, 3.5, 8.0, 12.0, 2.5, 7.0);
   add(parts, "minecraft:deepslate_bricks", x, 2.3, -6.0, 12.5, 2.8, 6.0);
   add(parts, "minecraft:red_terracotta", x, 4.1, 10.7, 8.0, 0.8, 1.0);
   add(parts, "minecraft:polished_deepslate", x, 6.2, 0.0, 9.0, 4.0, 10.0);
   add(parts, "minecraft:smooth_quartz", x, 7.0, 0.0, 7.0, 2.0, 8.0);

   add(parts, "minecraft:deepslate_bricks", x, 15.0, -0.2, 9.0, 13.0, 10.0);
   add(parts, "minecraft:smooth_quartz", x, 15.0, 5.4, 7.0, 10.0, 1.8);
   add(parts, "minecraft:polished_deepslate", x - side * 4.9, 15.0, 0.0, 2.0, 10.0, 8.0);
   add(parts, "minecraft:polished_deepslate", x + side * 4.9, 15.0, 0.0, 2.0, 10.0, 8.0);
   add(parts, "minecraft:red_terracotta", x, 12.0, 6.5, 5.0, 1.1, 1.0);
   add(parts, "minecraft:red_terracotta", x, 18.0, 6.5, 5.0, 1.1, 1.0);

   add(parts, "minecraft:polished_deepslate", x, 24.5, 0.0, 11.0, 8.0, 11.0);
   add(parts, "minecraft:smooth_quartz", x, 25.0, 6.2, 8.0, 5.0, 1.8);
   add(parts, "minecraft:redstone_block", x, 24.5, 7.3, 2.0, 2.0, 0.8);

   add(parts, "minecraft:deepslate_bricks", x, 35.0, 0.0, 10.0, 15.0, 11.0);
   add(parts, "minecraft:smooth_quartz", x, 35.5, 6.0, 8.0, 11.0, 2.0);
   add(parts, "minecraft:polished_deepslate", x - side * 5.5, 35.0, 0.0, 2.0, 12.0, 9.0);
   add(parts, "minecraft:red_terracotta", x, 33.0, 7.2, 5.0, 1.0, 0.7);
   add(parts, "minecraft:polished_deepslate", x, 43.0, 0.0, 12.0, 5.0, 13.0);
  }

  // PELVIS AND WAIST.
  add(parts, "minecraft:deepslate_bricks", 0, 45.0, 0, 20.0, 8.0, 13.0);
  add(parts, "minecraft:smooth_quartz", 0, 48.0, 6.8, 14.0, 2.0, 1.8);
  add(parts, "minecraft:polished_deepslate", 0, 41.0, 7.0, 17.0, 5.0, 2.0);
  for (int side : new int[]{-1, 1}) {
   add(parts, "minecraft:smooth_quartz", side * 8.0, 40.0, 7.5, 5.0, 9.0, 2.0);
   add(parts, "minecraft:red_terracotta", side * 8.0, 39.5, 8.7, 3.0, 1.0, 0.6);
  }

  // OPEN-CENTER TORSO FRAME: leave room for the cockpit.
  add(parts, "minecraft:polished_deepslate", 0, 64.0, -7.0, 20.0, 24.0, 2.5);
  add(parts, "minecraft:deepslate_bricks", 0, 75.0, 7.0, 21.0, 5.0, 2.5);
  add(parts, "minecraft:deepslate_bricks", 0, 54.0, 7.0, 18.0, 5.0, 2.5);
  add(parts, "minecraft:smooth_quartz", -8.5, 65.0, 7.0, 4.0, 17.0, 2.5);
  add(parts, "minecraft:smooth_quartz", 8.5, 65.0, 7.0, 4.0, 17.0, 2.5);
  add(parts, "minecraft:polished_deepslate", -10.5, 65.0, 0.0, 3.0, 20.0, 13.0);
  add(parts, "minecraft:polished_deepslate", 10.5, 65.0, 0.0, 3.0, 20.0, 13.0);

  // Split chest plates keep the cockpit opening visible.
  add(parts, "minecraft:smooth_quartz", -5.8, 70.0, 8.0, 8.5, 8.0, 2.0);
  add(parts, "minecraft:smooth_quartz", 5.8, 70.0, 8.0, 8.5, 8.0, 2.0);
  add(parts, "minecraft:deepslate_bricks", -6.0, 60.0, 8.0, 8.0, 8.0, 2.0);
  add(parts, "minecraft:deepslate_bricks", 6.0, 60.0, 8.0, 8.0, 8.0, 2.0);
  add(parts, "minecraft:polished_deepslate", 0, 76.0, 6.8, 14.0, 3.0, 3.0);
  add(parts, "minecraft:polished_deepslate", 0, 52.0, 6.8, 14.0, 3.0, 3.0);

  // Red reactor core.
  add(parts, "minecraft:polished_deepslate", 0, 65.0, 9.0, 7.5, 9.0, 2.0);
  add(parts, "minecraft:red_stained_glass", 0, 65.0, 10.2, 5.0, 6.0, 0.8);
  add(parts, "minecraft:redstone_block", 0, 65.0, 10.8, 2.8, 3.8, 0.7);
  add(parts, "minecraft:sea_lantern", 0, 65.0, 11.3, 1.0, 1.0, 0.5);
  add(parts, "minecraft:red_terracotta", -4.5, 65.0, 9.3, 1.0, 6.0, 0.8);
  add(parts, "minecraft:red_terracotta", 4.5, 65.0, 9.3, 1.0, 6.0, 0.8);

  // Rear armor and power spine.
  add(parts, "minecraft:chiseled_stone_bricks", 0, 67.0, -9.0, 10.0, 14.0, 2.5);
  add(parts, "minecraft:polished_deepslate", 0, 56.0, -9.0, 14.0, 5.0, 2.5);
  add(parts, "minecraft:polished_deepslate", 0, 78.0, -8.0, 14.0, 4.0, 3.0);
  add(parts, "minecraft:redstone_block", 0, 67.0, -10.5, 3.0, 9.0, 1.0);

  // SHOULDERS, ARMS, ELBOWS, FOREARMS AND FISTS.
  for (int side : new int[]{-1, 1}) {
   double sx = side * 16.0;
   add(parts, "minecraft:polished_deepslate", sx, 78.0, 0.0, 13.0, 10.0, 15.0);
   add(parts, "minecraft:smooth_quartz", sx, 81.0, 5.0, 11.0, 4.0, 5.0);
   add(parts, "minecraft:deepslate_bricks", sx, 75.0, 7.2, 10.0, 4.0, 2.0);
   add(parts, "minecraft:red_terracotta", sx, 78.0, 8.4, 7.0, 1.2, 0.7);

   double armX = side * 22.0;
   add(parts, "minecraft:deepslate_bricks", armX, 64.0, 0.0, 9.0, 17.0, 10.0);
   add(parts, "minecraft:smooth_quartz", armX, 64.0, 5.4, 7.0, 13.0, 2.0);
   add(parts, "minecraft:polished_deepslate", armX + side * 4.9, 64.0, 0.0, 2.0, 13.0, 9.0);
   add(parts, "minecraft:red_terracotta", armX, 66.0, 6.7, 5.0, 1.0, 0.7);

   add(parts, "minecraft:polished_deepslate", armX, 52.0, 0.0, 10.0, 7.0, 11.0);
   add(parts, "minecraft:smooth_quartz", armX, 52.0, 6.2, 7.0, 4.0, 1.8);

   add(parts, "minecraft:deepslate_bricks", armX, 43.0, 0.0, 9.0, 12.0, 10.0);
   add(parts, "minecraft:smooth_quartz", armX, 43.0, 5.8, 7.0, 9.0, 2.0);
   add(parts, "minecraft:red_terracotta", armX, 43.0, 7.0, 5.0, 1.0, 0.7);

   add(parts, "minecraft:polished_deepslate", armX, 34.5, 0.8, 9.0, 7.0, 10.0);
   add(parts, "minecraft:smooth_quartz", armX, 34.5, 6.0, 7.0, 5.0, 2.0);
   add(parts, "minecraft:chiseled_stone_bricks", armX, 30.0, 1.0, 7.0, 3.0, 7.0);
  }

  // Right-arm energy cannon.
  add(parts, "minecraft:polished_deepslate", 22.0, 44.0, 10.0, 8.0, 7.0, 12.0);
  add(parts, "minecraft:smooth_quartz", 22.0, 44.0, 18.0, 6.0, 5.0, 9.0);
  add(parts, "minecraft:deepslate_bricks", 22.0, 44.0, 23.0, 7.0, 6.0, 2.0);
  add(parts, "minecraft:redstone_block", 22.0, 44.0, 24.5, 3.0, 3.0, 1.0);
  add(parts, "minecraft:sea_lantern", 22.0, 44.0, 25.2, 1.2, 1.2, 0.6);

  // Missile launchers on both shoulders.
  for (int side : new int[]{-1, 1}) {
   double x = side * 16.0;
   add(parts, "minecraft:chiseled_stone_bricks", x, 86.0, -1.0, 10.0, 7.0, 12.0);
   add(parts, "minecraft:polished_deepslate", x, 90.0, -1.0, 9.0, 2.0, 10.0);
   for (int tube = -1; tube <= 1; tube++) {
    add(parts, "minecraft:deepslate_bricks", x + tube * 2.7, 91.2, 5.0, 1.8, 1.2, 2.0);
    add(parts, "minecraft:redstone_block", x + tube * 2.7, 91.9, 5.9, 0.8, 0.5, 0.5);
   }
   add(parts, "minecraft:red_terracotta", x, 85.0, 5.4, 7.0, 1.0, 1.0);
  }

  // Neck and helmet.
  add(parts, "minecraft:polished_deepslate", 0, 85.0, 0.0, 9.0, 5.0, 9.0);
  add(parts, "minecraft:chiseled_stone_bricks", 0, 94.0, 0.0, 10.0, 10.0, 10.0);
  add(parts, "minecraft:polished_deepslate", 0, 89.5, 4.5, 8.0, 2.0, 2.0);
  add(parts, "minecraft:smooth_quartz", 0, 98.5, 0.0, 8.0, 2.0, 8.0);
  add(parts, "minecraft:polished_deepslate", -5.5, 94.0, 0.0, 2.0, 7.0, 7.0);
  add(parts, "minecraft:polished_deepslate", 5.5, 94.0, 0.0, 2.0, 7.0, 7.0);
  add(parts, "minecraft:red_stained_glass", 0, 95.0, 5.3, 7.0, 2.0, 0.8);
  add(parts, "minecraft:redstone_block", 0, 95.0, 5.9, 4.0, 0.8, 0.5);
  add(parts, "minecraft:sea_lantern", -3.3, 92.0, 4.8, 1.0, 1.0, 0.8);
  add(parts, "minecraft:sea_lantern", 3.3, 92.0, 4.8, 1.0, 1.0, 0.8);
  add(parts, "minecraft:red_terracotta", 0, 90.5, 4.0, 5.0, 1.0, 1.0);

  return List.copyOf(parts);
 }

 private static void add(
  List<MechaCommands.Part> parts, String block,
  double x, double y, double z,
  double width, double height, double depth
 ) {
  parts.add(new MechaCommands.Part(block, x, y, z, width, height, depth));
 }
}

package com.gabrielripula.titanmecha;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import java.util.List;

final class MechaState {
 static final List<MechaCommands.Part> PARTS = List.of(
  new MechaCommands.Part("minecraft:iron_block",-6,2,1,10,4,14),
  new MechaCommands.Part("minecraft:iron_block",6,2,1,10,4,14),
  new MechaCommands.Part("minecraft:polished_deepslate",-6,16,0,7,24,9),
  new MechaCommands.Part("minecraft:polished_deepslate",6,16,0,7,24,9),
  new MechaCommands.Part("minecraft:red_concrete",-6,29,4.5,8,6,1),
  new MechaCommands.Part("minecraft:red_concrete",6,29,4.5,8,6,1),
  new MechaCommands.Part("minecraft:iron_block",-6,44,0,8,24,10),
  new MechaCommands.Part("minecraft:iron_block",6,44,0,8,24,10),
  new MechaCommands.Part("minecraft:polished_blackstone",0,57,0,18,10,12),
  new MechaCommands.Part("minecraft:netherite_block",0,75,0,22,27,13),
  new MechaCommands.Part("minecraft:redstone_block",0,75,6.8,8,17,1),
  new MechaCommands.Part("minecraft:sea_lantern",0,75,7.5,3,5,0.7),
  new MechaCommands.Part("minecraft:polished_blackstone",-15,84,0,11,10,12),
  new MechaCommands.Part("minecraft:polished_blackstone",15,84,0,11,10,12),
  new MechaCommands.Part("minecraft:iron_block",-16,68,0,7,22,8),
  new MechaCommands.Part("minecraft:iron_block",16,68,0,7,22,8),
  new MechaCommands.Part("minecraft:polished_deepslate",-16,51,0,8,16,10),
  new MechaCommands.Part("minecraft:polished_deepslate",16,51,0,8,16,10),
  new MechaCommands.Part("minecraft:redstone_block",-16,42,6.5,5,7,13),
  new MechaCommands.Part("minecraft:redstone_block",16,42,6.5,5,7,13),
  new MechaCommands.Part("minecraft:netherite_block",0,91,0,6,5,7),
  new MechaCommands.Part("minecraft:iron_block",0,96,0,10,8,9),
  new MechaCommands.Part("minecraft:red_stained_glass",0,96,4.7,7,3,0.6),
  new MechaCommands.Part("minecraft:redstone_block",-3.5,102,-1,1,5,1),
  new MechaCommands.Part("minecraft:redstone_block",3.5,102,-1,1,5,1)
 );
 final ServerLevel level;
 final List<Entity> pieces;
 final String tag;
 double x,y,z;
 float yaw;
 long lastFire=-1000,lastMissile=-1000,lastStorm=-1000;
 MechaState(ServerLevel level, Vec3 origin, float yaw, String tag, List<Entity> pieces) {
  this.level=level; this.x=origin.x; this.y=origin.y; this.z=origin.z;
  this.yaw=yaw; this.tag=tag; this.pieces=List.copyOf(pieces);
 }
 void move(double dx,double dy,double dz,float newYaw) {
  x+=dx; y+=dy; z+=dz; yaw=newYaw;
 }
 void updateParts() {
  double r=Math.toRadians(yaw), c=Math.cos(r), s=Math.sin(r);
  for (int i=0;i<pieces.size() && i<PARTS.size();i++) {
   Entity e=pieces.get(i); if(e.isRemoved()) continue;
   MechaCommands.Part p=PARTS.get(i);
   double rx=p.x()*c-p.z()*s, rz=p.x()*s+p.z()*c;
   e.setPos(x+rx,y+p.y(),z+rz); e.setYRot(yaw);
  }
 }
 void placePilot(ServerPlayer player) {
  double r=Math.toRadians(yaw);
  player.setPos(x-4.0*Math.sin(r),y+94.0,z+4.0*Math.cos(r));
  player.setYRot(yaw);
 }
}

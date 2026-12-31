package com.gabrielripula.titanmecha;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;

public final class TitanMechaClient implements ClientModInitializer {
 private static KeyMapping fireKey, missileKey, stormKey, exitKey;
 private static int drivePulse;
 private static boolean stormWasDown;
 @Override public void onInitializeClient() {
  KeyMapping.Category category=KeyMapping.Category.register(
   Identifier.fromNamespaceAndPath(TitanMecha.MOD_ID,"mecha_controls"));
  fireKey=KeyMappingHelper.registerKeyMapping(new KeyMapping(
   "key.titanmecha.fire",InputConstants.Type.KEYSYM,InputConstants.KEY_F,category));
  missileKey=KeyMappingHelper.registerKeyMapping(new KeyMapping(
   "key.titanmecha.missile",InputConstants.Type.KEYSYM,InputConstants.KEY_G,category));
  stormKey=KeyMappingHelper.registerKeyMapping(new KeyMapping(
   "key.titanmecha.storm",InputConstants.Type.KEYSYM,InputConstants.KEY_H,category));
  exitKey=KeyMappingHelper.registerKeyMapping(new KeyMapping(
   "key.titanmecha.exit",InputConstants.Type.KEYSYM,InputConstants.KEY_R,category));

  ClientTickEvents.END_CLIENT_TICK.register(client -> {
   if(client.player==null || client.player.connection==null) return;
   if(client.player.isInvisible()) {
    if(++drivePulse>=2) {
     drivePulse=0;
     int f=(client.options.keyUp.isDown()?1:0)-(client.options.keyDown.isDown()?1:0);
     int s=(client.options.keyRight.isDown()?1:0)-(client.options.keyLeft.isDown()?1:0);
     int v=(client.options.keyJump.isDown()?1:0)-(client.options.keyShift.isDown()?1:0);
     client.player.connection.sendCommand("titanmecha drive "+f+" "+s+" "+v);
    }
   } else { drivePulse=0; stormWasDown=false; }
   while(fireKey.consumeClick()) client.player.connection.sendCommand("titanmecha fire");
   while(missileKey.consumeClick()) client.player.connection.sendCommand("titanmecha missile");
   boolean stormDown = stormKey.isDown();
   if(stormDown && !stormWasDown)
    client.player.connection.sendCommand("titanmecha storm_start");
   if(!stormDown && stormWasDown)
    client.player.connection.sendCommand("titanmecha storm_release");
   stormWasDown = stormDown;
   while(exitKey.consumeClick()) client.player.connection.sendCommand("titanmecha exit");
  });
 }
}

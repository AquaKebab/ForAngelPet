package com.boryaaddon.mixin.client;

import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(value = Minecraft.class, remap = false)
public interface BoryaMinecraftPickInvoker {
   @Invoker(value = "pickBlock", remap = false)
   void boryaaddon$invokePickBlock();
}

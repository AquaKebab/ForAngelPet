package com.boryaaddon.mixin.client;

import net.minecraft.class_310;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(value = class_310.class, remap = false)
public interface BoryaMinecraftPickInvoker {
   @Invoker(value = "method_1511", remap = false)
   void boryaaddon$invokePickBlock();
}

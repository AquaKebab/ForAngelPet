package com.boryaaddon.mixin.client;

import com.boryaaddon.BoryaAddonMod;
import com.boryaaddon.network.BoryaPetNetwork;
import java.lang.StackWalker.StackFrame;
import net.donila.friend.skills.BoryaProgress;
import net.donila.friend.skills.FightProgress;
import net.donila.friend.skills.MineProgress;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Desc;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = {BoryaProgress.class, FightProgress.class, MineProgress.class}, remap = false)
public abstract class BoryaLanSkillBuyMixin {
   @Inject(target = @Desc(value = "взять", args = String.class, ret = boolean.class), at = @At("HEAD"), remap = false)
   private static void boryaaddon$forwardLanBuy(String var0, CallbackInfoReturnable<Boolean> var1) {
      if (var0 != null && !var0.isBlank()) {
         try {
            Minecraft var2 = Minecraft.getInstance();
            if (var2 == null || var2.getSingleplayerServer() != null || var2.getConnection() == null) {
               return;
            }

            if (!ClientPlayNetworking.canSend(BoryaPetNetwork.WorldSkillBuyPayload.TYPE)) {
               BoryaAddonMod.LOGGER.warn("[BoryaMP] Cannot send WorldSkillBuyPayload to server (node={})", var0);
               return;
            }

            String var3 = StackWalker.getInstance()
               .walk(
                  var0x -> var0x.limit(12L)
                     .map(StackFrame::getClassName)
                     .filter(var0xx -> var0xx.endsWith("BoryaProgress") || var0xx.endsWith("FightProgress") || var0xx.endsWith("MineProgress"))
                     .findFirst()
                     .map(var0xx -> var0xx.endsWith("FightProgress") ? "fight" : (var0xx.endsWith("MineProgress") ? "mine" : "borya"))
                     .orElse("borya")
               );
            ClientPlayNetworking.send(new BoryaPetNetwork.WorldSkillBuyPayload(var3, var0));
         } catch (Throwable var4) {
            BoryaAddonMod.LOGGER.warn("[BoryaMP] Failed to forward skill buy (node={}): {}", var0, var4.toString());
         }
      }
   }
}

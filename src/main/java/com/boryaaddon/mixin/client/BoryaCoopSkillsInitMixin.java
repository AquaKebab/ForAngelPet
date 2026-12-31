package com.boryaaddon.mixin.client;

import com.boryaaddon.client.BoryaCoopBranchClient;
import com.boryaaddon.network.BoryaUpdate28Network;
import java.util.Map;
import net.donila.friend.client.skills.SkillsScreen;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.class_310;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = SkillsScreen.class, remap = false)
public abstract class BoryaCoopSkillsInitMixin {
   @Shadow(remap = false)
   private Map<String, ?> наведение;
   @Unique
   private boolean boryaaddon$coopSynced;

   @Inject(method = "method_25426()V", at = @At("HEAD"), remap = false)
   private void boryaaddon$syncCoopBranchBeforeInit(CallbackInfo var1) {
      class_310 var2 = class_310.method_1551();

      try {
         if (var2 != null
            && var2.method_1576() == null
            && var2.method_1562() != null
            && ClientPlayNetworking.canSend(BoryaUpdate28Network.RequestSkillsSyncPayload.TYPE)) {
            ClientPlayNetworking.send(new BoryaUpdate28Network.RequestSkillsSyncPayload());
         }
      } catch (Throwable var4) {
      }

      if (!this.boryaaddon$coopSynced && (this.наведение == null || this.наведение.isEmpty())) {
         this.boryaaddon$coopSynced = true;
         BoryaCoopBranchClient.syncBeforeSkillsOpen(var2);
      }
   }
}

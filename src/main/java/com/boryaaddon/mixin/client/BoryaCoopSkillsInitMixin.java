package com.boryaaddon.mixin.client;

import com.boryaaddon.client.BoryaCoopBranchClient;
import com.boryaaddon.network.BoryaUpdate28Network;
import java.util.Map;
import net.donila.friend.client.skills.SkillsScreen;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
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

   @Inject(method = "init()V", at = @At("HEAD"), remap = false)
   private void boryaaddon$syncCoopBranchBeforeInit(CallbackInfo var1) {
      Minecraft var2 = Minecraft.getInstance();

      try {
         if (var2 != null
            && var2.getSingleplayerServer() == null
            && var2.getConnection() != null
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

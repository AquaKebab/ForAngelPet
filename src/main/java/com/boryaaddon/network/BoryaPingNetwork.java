package com.boryaaddon.network;

import com.boryaaddon.BoryaAddonMod;
import com.boryaaddon.ai.BoryaPingHelper;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.class_2338;
import net.minecraft.class_2540;
import net.minecraft.class_3222;
import net.minecraft.class_8710;
import net.minecraft.class_9139;
import net.minecraft.class_8710.class_9154;

public final class BoryaPingNetwork {
   private static volatile boolean registered;

   private BoryaPingNetwork() {
   }

   public static void registerCommon() {
      if (!registered) {
         registered = true;
         PayloadTypeRegistry.playC2S().register(BoryaPingNetwork.PingActionPayload.TYPE, BoryaPingNetwork.PingActionPayload.CODEC);
         ServerPlayNetworking.registerGlobalReceiver(BoryaPingNetwork.PingActionPayload.TYPE, (var0, var1) -> {
            class_3222 var2 = var1.player();
            if (var2 != null) {
               var1.server().execute(() -> BoryaPingHelper.handlePingAction(var2, var0.targetKind(), var0.entityId(), var0.blockPos(), var0.actionId()));
            }
         });
      }
   }

   public record PingActionPayload(int targetKind, int entityId, class_2338 blockPos, String actionId) implements class_8710 {
      public static final class_9154<BoryaPingNetwork.PingActionPayload> TYPE = new class_9154(BoryaAddonMod.id("ping_action"));
      public static final class_9139<class_2540, BoryaPingNetwork.PingActionPayload> CODEC = class_9139.method_56438(
         BoryaPingNetwork.PingActionPayload::write, BoryaPingNetwork.PingActionPayload::read
      );

      private void write(class_2540 var1) {
         var1.method_10804(this.targetKind);
         var1.method_10804(this.entityId);
         var1.method_10807(this.blockPos != null ? this.blockPos : class_2338.field_10980);
         var1.method_10814(this.actionId != null ? this.actionId : "");
      }

      private static BoryaPingNetwork.PingActionPayload read(class_2540 var0) {
         int var1 = var0.method_10816();
         int var2 = var0.method_10816();
         class_2338 var3 = var0.method_10811();
         String var4 = var0.method_10800(64);
         return new BoryaPingNetwork.PingActionPayload(var1, var2, var3, var4);
      }

      public class_9154<? extends class_8710> method_56479() {
         return TYPE;
      }
   }
}

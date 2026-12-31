package com.boryaaddon.network;

import com.boryaaddon.BoryaAddonMod;
import com.boryaaddon.ai.BoryaPingHelper;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;

public final class BoryaPingNetwork {
   private static volatile boolean registered;

   private BoryaPingNetwork() {
   }

   public static void registerCommon() {
      if (!registered) {
         registered = true;
         PayloadTypeRegistry.playC2S().register(BoryaPingNetwork.PingActionPayload.TYPE, BoryaPingNetwork.PingActionPayload.CODEC);
         ServerPlayNetworking.registerGlobalReceiver(BoryaPingNetwork.PingActionPayload.TYPE, (var0, var1) -> {
            ServerPlayer var2 = var1.player();
            if (var2 != null) {
               var1.server().execute(() -> BoryaPingHelper.handlePingAction(var2, var0.targetKind(), var0.entityId(), var0.blockPos(), var0.actionId()));
            }
         });
      }
   }

   public record PingActionPayload(int targetKind, int entityId, BlockPos blockPos, String actionId) implements CustomPacketPayload {
      public static final Type<BoryaPingNetwork.PingActionPayload> TYPE = new Type(BoryaAddonMod.id("ping_action"));
      public static final StreamCodec<FriendlyByteBuf, BoryaPingNetwork.PingActionPayload> CODEC = StreamCodec.ofMember(
         BoryaPingNetwork.PingActionPayload::write, BoryaPingNetwork.PingActionPayload::read
      );

      private void write(FriendlyByteBuf var1) {
         var1.writeVarInt(this.targetKind);
         var1.writeVarInt(this.entityId);
         var1.writeBlockPos(this.blockPos != null ? this.blockPos : BlockPos.ZERO);
         var1.writeUtf(this.actionId != null ? this.actionId : "");
      }

      private static BoryaPingNetwork.PingActionPayload read(FriendlyByteBuf var0) {
         int var1 = var0.readVarInt();
         int var2 = var0.readVarInt();
         BlockPos var3 = var0.readBlockPos();
         String var4 = var0.readUtf(64);
         return new BoryaPingNetwork.PingActionPayload(var1, var2, var3, var4);
      }

      public Type<? extends CustomPacketPayload> type() {
         return TYPE;
      }
   }
}

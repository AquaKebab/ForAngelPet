package com.boryaaddon.network;

import com.boryaaddon.BoryaAddonMod;
import com.boryaaddon.ai.FriendshipPerks;
import com.boryaaddon.skills.AddonBranch;
import com.boryaaddon.skills.AddonSkill;
import com.boryaaddon.skills.AddonSkillsData;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.server.MinecraftServer;

public final class AddonNetworking {
   private AddonNetworking() {
   }

   public static void registerCommon() {
      PayloadTypeRegistry.playS2C().register(AddonNetworking.SyncSkillsPayload.TYPE, AddonNetworking.SyncSkillsPayload.CODEC);
      PayloadTypeRegistry.playS2C().register(AddonNetworking.BoryaBobberPayload.TYPE, AddonNetworking.BoryaBobberPayload.CODEC);
      PayloadTypeRegistry.playC2S().register(AddonNetworking.UnlockSkillPayload.TYPE, AddonNetworking.UnlockSkillPayload.CODEC);
      PayloadTypeRegistry.playC2S().register(AddonNetworking.MarkTierSeenPayload.TYPE, AddonNetworking.MarkTierSeenPayload.CODEC);
      PayloadTypeRegistry.playC2S().register(AddonNetworking.PingBoryaPayload.TYPE, AddonNetworking.PingBoryaPayload.CODEC);
      ServerPlayNetworking.registerGlobalReceiver(AddonNetworking.PingBoryaPayload.TYPE, (payload, ctx) -> {
         ServerPlayer player = ctx.player();
         MinecraftServer server = player.getServer();
         if (server != null) {
            server.execute(() -> FriendshipPerks.pingAndHighlightBorya(player, 100.0));
         }
      });
      ServerPlayNetworking.registerGlobalReceiver(AddonNetworking.UnlockSkillPayload.TYPE, (payload, ctx) -> {
         ServerPlayer player = ctx.player();
         MinecraftServer server = player.getServer();
         if (server != null) {
            server.execute(() -> {
               AddonSkill skill = AddonSkill.byId(payload.skillId());
               if (skill != null) {
                  AddonSkillsData data = AddonSkillsData.get(server);
                  if (data != null) {
                     data.unlock(server, player, skill);
                  }
               }
            });
         }
      });
      ServerPlayNetworking.registerGlobalReceiver(AddonNetworking.MarkTierSeenPayload.TYPE, (payload, ctx) -> {
         ServerPlayer player = ctx.player();
         MinecraftServer server = player.getServer();
         if (server != null) {
            server.execute(() -> {
               AddonBranch branch = AddonBranch.byId(payload.branchId());
               if (branch != null) {
                  AddonSkillsData data = AddonSkillsData.get(server);
                  if (data != null) {
                     data.markTierSeen(server, branch, payload.tier());
                  }
               }
            });
         }
      });
      BoryaPingNetwork.registerCommon();
   }

   public static AddonNetworking.SyncSkillsPayload buildPayload(AddonSkillsData data) {
      Map<AddonBranch, AddonNetworking.BranchSnapshot> map = new EnumMap<>(AddonBranch.class);

      for (AddonBranch b : AddonBranch.values()) {
         AddonSkillsData.BranchState st = data.state(b);
         map.put(b, new AddonNetworking.BranchSnapshot(st.discovered, st.level, st.xp, st.shownTier, Set.copyOf(st.unlocked)));
      }

      return new AddonNetworking.SyncSkillsPayload(map);
   }

   public static void syncTo(ServerPlayer player, AddonSkillsData data) {
      if (player != null && data != null) {
         ServerPlayNetworking.send(player, buildPayload(data));
      }
   }

   public static void syncToAll(MinecraftServer server, AddonSkillsData data) {
      if (server != null && data != null) {
         AddonNetworking.SyncSkillsPayload payload = buildPayload(data);

         for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            ServerPlayNetworking.send(player, payload);
         }
      }
   }

   public static void broadcastBobber(ServerLevel level, int boryaEntityId, boolean active, double x, double y, double z, boolean dipped) {
      if (level != null) {
         AddonNetworking.BoryaBobberPayload payload = new AddonNetworking.BoryaBobberPayload(boryaEntityId, active, x, y, z, dipped);

         for (ServerPlayer p : level.players()) {
            if (p.distanceToSqr(x, y, z) <= 9216.0 || !active) {
               ServerPlayNetworking.send(p, payload);
            }
         }
      }
   }

   public record BoryaBobberPayload(int entityId, boolean active, double x, double y, double z, boolean dipped) implements CustomPacketPayload {
      public static final Type<AddonNetworking.BoryaBobberPayload> TYPE = new Type(BoryaAddonMod.id("borya_bobber"));
      public static final StreamCodec<FriendlyByteBuf, AddonNetworking.BoryaBobberPayload> CODEC = StreamCodec.of(
         (buf, p) -> {
            buf.writeVarInt(p.entityId);
            buf.writeBoolean(p.active);
            buf.writeDouble(p.x);
            buf.writeDouble(p.y);
            buf.writeDouble(p.z);
            buf.writeBoolean(p.dipped);
         },
         buf -> new AddonNetworking.BoryaBobberPayload(
            buf.readVarInt(), buf.readBoolean(), buf.readDouble(), buf.readDouble(), buf.readDouble(), buf.readBoolean()
         )
      );

      public Type<? extends CustomPacketPayload> type() {
         return TYPE;
      }
   }

   public record BranchSnapshot(boolean discovered, int level, int xp, int shownTier, Set<String> unlocked) {
   }

   public record MarkTierSeenPayload(String branchId, int tier) implements CustomPacketPayload {
      public static final Type<AddonNetworking.MarkTierSeenPayload> TYPE = new Type(BoryaAddonMod.id("mark_tier_seen"));
      public static final StreamCodec<FriendlyByteBuf, AddonNetworking.MarkTierSeenPayload> CODEC = StreamCodec.of((buf, p) -> {
         buf.writeUtf(p.branchId);
         buf.writeVarInt(p.tier);
      }, buf -> new AddonNetworking.MarkTierSeenPayload(buf.readUtf(), buf.readVarInt()));

      public Type<? extends CustomPacketPayload> type() {
         return TYPE;
      }
   }

   public record PingBoryaPayload() implements CustomPacketPayload {
      public static final Type<AddonNetworking.PingBoryaPayload> TYPE = new Type(BoryaAddonMod.id("ping_borya"));
      public static final StreamCodec<FriendlyByteBuf, AddonNetworking.PingBoryaPayload> CODEC = StreamCodec.of(
         (buf, p) -> {}, buf -> new AddonNetworking.PingBoryaPayload()
      );

      public Type<? extends CustomPacketPayload> type() {
         return TYPE;
      }
   }

   public record SyncSkillsPayload(Map<AddonBranch, AddonNetworking.BranchSnapshot> branches) implements CustomPacketPayload {
      public static final Type<AddonNetworking.SyncSkillsPayload> TYPE = new Type(BoryaAddonMod.id("sync_skills"));
      public static final StreamCodec<FriendlyByteBuf, AddonNetworking.SyncSkillsPayload> CODEC = StreamCodec.of(
         AddonNetworking.SyncSkillsPayload::write, AddonNetworking.SyncSkillsPayload::read
      );

      private static void write(FriendlyByteBuf buf, AddonNetworking.SyncSkillsPayload p) {
         buf.writeVarInt(AddonBranch.values().length);

         for (AddonBranch b : AddonBranch.values()) {
            AddonNetworking.BranchSnapshot s = p.branches.getOrDefault(b, new AddonNetworking.BranchSnapshot(false, 0, 0, 1, Set.of()));
            buf.writeUtf(b.id);
            buf.writeBoolean(s.discovered);
            buf.writeVarInt(s.level);
            buf.writeVarInt(s.xp);
            buf.writeVarInt(s.shownTier);
            buf.writeVarInt(s.unlocked.size());

            for (String id : s.unlocked) {
               buf.writeUtf(id);
            }
         }
      }

      private static AddonNetworking.SyncSkillsPayload read(FriendlyByteBuf buf) {
         int count = buf.readVarInt();
         Map<AddonBranch, AddonNetworking.BranchSnapshot> map = new EnumMap<>(AddonBranch.class);

         for (int i = 0; i < count; i++) {
            AddonBranch b = AddonBranch.byId(buf.readUtf());
            boolean discovered = buf.readBoolean();
            int level = buf.readVarInt();
            int xp = buf.readVarInt();
            int shownTier = buf.readVarInt();
            int uCount = buf.readVarInt();
            Set<String> unlocked = new HashSet<>();

            for (int j = 0; j < uCount; j++) {
               unlocked.add(buf.readUtf());
            }

            if (b != null) {
               map.put(b, new AddonNetworking.BranchSnapshot(discovered, level, xp, shownTier, unlocked));
            }
         }

         return new AddonNetworking.SyncSkillsPayload(map);
      }

      public Type<? extends CustomPacketPayload> type() {
         return TYPE;
      }
   }

   public record UnlockSkillPayload(String skillId) implements CustomPacketPayload {
      public static final Type<AddonNetworking.UnlockSkillPayload> TYPE = new Type(BoryaAddonMod.id("unlock_skill"));
      public static final StreamCodec<FriendlyByteBuf, AddonNetworking.UnlockSkillPayload> CODEC = StreamCodec.of(
         (buf, p) -> buf.writeUtf(p.skillId), buf -> new AddonNetworking.UnlockSkillPayload(buf.readUtf())
      );

      public Type<? extends CustomPacketPayload> type() {
         return TYPE;
      }
   }
}

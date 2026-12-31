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
import net.minecraft.class_2540;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import net.minecraft.class_8710;
import net.minecraft.class_9139;
import net.minecraft.class_8710.class_9154;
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
         class_3222 player = ctx.player();
         MinecraftServer server = player.method_5682();
         if (server != null) {
            server.execute(() -> FriendshipPerks.pingAndHighlightBorya(player, 100.0));
         }
      });
      ServerPlayNetworking.registerGlobalReceiver(AddonNetworking.UnlockSkillPayload.TYPE, (payload, ctx) -> {
         class_3222 player = ctx.player();
         MinecraftServer server = player.method_5682();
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
         class_3222 player = ctx.player();
         MinecraftServer server = player.method_5682();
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

   public static void syncTo(class_3222 player, AddonSkillsData data) {
      if (player != null && data != null) {
         ServerPlayNetworking.send(player, buildPayload(data));
      }
   }

   public static void syncToAll(MinecraftServer server, AddonSkillsData data) {
      if (server != null && data != null) {
         AddonNetworking.SyncSkillsPayload payload = buildPayload(data);

         for (class_3222 player : server.method_3760().method_14571()) {
            ServerPlayNetworking.send(player, payload);
         }
      }
   }

   public static void broadcastBobber(class_3218 level, int boryaEntityId, boolean active, double x, double y, double z, boolean dipped) {
      if (level != null) {
         AddonNetworking.BoryaBobberPayload payload = new AddonNetworking.BoryaBobberPayload(boryaEntityId, active, x, y, z, dipped);

         for (class_3222 p : level.method_18456()) {
            if (p.method_5649(x, y, z) <= 9216.0 || !active) {
               ServerPlayNetworking.send(p, payload);
            }
         }
      }
   }

   public record BoryaBobberPayload(int entityId, boolean active, double x, double y, double z, boolean dipped) implements class_8710 {
      public static final class_9154<AddonNetworking.BoryaBobberPayload> TYPE = new class_9154(BoryaAddonMod.id("borya_bobber"));
      public static final class_9139<class_2540, AddonNetworking.BoryaBobberPayload> CODEC = class_9139.method_56437(
         (buf, p) -> {
            buf.method_10804(p.entityId);
            buf.method_52964(p.active);
            buf.method_52940(p.x);
            buf.method_52940(p.y);
            buf.method_52940(p.z);
            buf.method_52964(p.dipped);
         },
         buf -> new AddonNetworking.BoryaBobberPayload(
            buf.method_10816(), buf.readBoolean(), buf.readDouble(), buf.readDouble(), buf.readDouble(), buf.readBoolean()
         )
      );

      public class_9154<? extends class_8710> method_56479() {
         return TYPE;
      }
   }

   public record BranchSnapshot(boolean discovered, int level, int xp, int shownTier, Set<String> unlocked) {
   }

   public record MarkTierSeenPayload(String branchId, int tier) implements class_8710 {
      public static final class_9154<AddonNetworking.MarkTierSeenPayload> TYPE = new class_9154(BoryaAddonMod.id("mark_tier_seen"));
      public static final class_9139<class_2540, AddonNetworking.MarkTierSeenPayload> CODEC = class_9139.method_56437((buf, p) -> {
         buf.method_10814(p.branchId);
         buf.method_10804(p.tier);
      }, buf -> new AddonNetworking.MarkTierSeenPayload(buf.method_19772(), buf.method_10816()));

      public class_9154<? extends class_8710> method_56479() {
         return TYPE;
      }
   }

   public record PingBoryaPayload() implements class_8710 {
      public static final class_9154<AddonNetworking.PingBoryaPayload> TYPE = new class_9154(BoryaAddonMod.id("ping_borya"));
      public static final class_9139<class_2540, AddonNetworking.PingBoryaPayload> CODEC = class_9139.method_56437(
         (buf, p) -> {}, buf -> new AddonNetworking.PingBoryaPayload()
      );

      public class_9154<? extends class_8710> method_56479() {
         return TYPE;
      }
   }

   public record SyncSkillsPayload(Map<AddonBranch, AddonNetworking.BranchSnapshot> branches) implements class_8710 {
      public static final class_9154<AddonNetworking.SyncSkillsPayload> TYPE = new class_9154(BoryaAddonMod.id("sync_skills"));
      public static final class_9139<class_2540, AddonNetworking.SyncSkillsPayload> CODEC = class_9139.method_56437(
         AddonNetworking.SyncSkillsPayload::write, AddonNetworking.SyncSkillsPayload::read
      );

      private static void write(class_2540 buf, AddonNetworking.SyncSkillsPayload p) {
         buf.method_10804(AddonBranch.values().length);

         for (AddonBranch b : AddonBranch.values()) {
            AddonNetworking.BranchSnapshot s = p.branches.getOrDefault(b, new AddonNetworking.BranchSnapshot(false, 0, 0, 1, Set.of()));
            buf.method_10814(b.id);
            buf.method_52964(s.discovered);
            buf.method_10804(s.level);
            buf.method_10804(s.xp);
            buf.method_10804(s.shownTier);
            buf.method_10804(s.unlocked.size());

            for (String id : s.unlocked) {
               buf.method_10814(id);
            }
         }
      }

      private static AddonNetworking.SyncSkillsPayload read(class_2540 buf) {
         int count = buf.method_10816();
         Map<AddonBranch, AddonNetworking.BranchSnapshot> map = new EnumMap<>(AddonBranch.class);

         for (int i = 0; i < count; i++) {
            AddonBranch b = AddonBranch.byId(buf.method_19772());
            boolean discovered = buf.readBoolean();
            int level = buf.method_10816();
            int xp = buf.method_10816();
            int shownTier = buf.method_10816();
            int uCount = buf.method_10816();
            Set<String> unlocked = new HashSet<>();

            for (int j = 0; j < uCount; j++) {
               unlocked.add(buf.method_19772());
            }

            if (b != null) {
               map.put(b, new AddonNetworking.BranchSnapshot(discovered, level, xp, shownTier, unlocked));
            }
         }

         return new AddonNetworking.SyncSkillsPayload(map);
      }

      public class_9154<? extends class_8710> method_56479() {
         return TYPE;
      }
   }

   public record UnlockSkillPayload(String skillId) implements class_8710 {
      public static final class_9154<AddonNetworking.UnlockSkillPayload> TYPE = new class_9154(BoryaAddonMod.id("unlock_skill"));
      public static final class_9139<class_2540, AddonNetworking.UnlockSkillPayload> CODEC = class_9139.method_56437(
         (buf, p) -> buf.method_10814(p.skillId), buf -> new AddonNetworking.UnlockSkillPayload(buf.method_19772())
      );

      public class_9154<? extends class_8710> method_56479() {
         return TYPE;
      }
   }
}

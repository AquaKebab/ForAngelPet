package com.boryaaichat;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.donila.friend.entity.BoryaEntity;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.world.level.Level;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;

public final class BoryaAiProactive {
   private static final long PROACTIVE_COOLDOWN_MS = 120000L;
   private static final long QUIET_REMARK_INTERVAL_MS = 210000L;
   private static final long RECENT_CHAT_GRACE_MS = 20000L;
   private static final Map<UUID, BoryaAiProactive.WatchState> WATCH = new ConcurrentHashMap<>();
   private static int tickCounter = 0;

   private BoryaAiProactive() {
   }

   public static void register() {
      ServerTickEvents.END_SERVER_TICK.register(BoryaAiProactive::onServerTick);
   }

   public static void clearRuntimeState() {
      WATCH.clear();
      tickCounter = 0;
   }

   private static void onServerTick(MinecraftServer var0) {
      if (var0 != null) {
         if (++tickCounter % 100 == 0) {
            BoryaAiConfig var1 = BoryaAiConfig.get();
            if (var1.enabled && (var1.proactiveReplies || var1.persistMemory)) {
               long var2 = System.currentTimeMillis();

               for (ServerPlayer var5 : var0.getPlayerList().getPlayers()) {
                  if (var5 != null && var5.isAlive() && !var5.isSpectator() && !var5.hasDisconnected()) {
                     tickPlayer(var0, var5, var1, var2);
                  }
               }
            }
         }
      }
   }

   private static void tickPlayer(MinecraftServer var0, ServerPlayer var1, BoryaAiConfig var2, long var3) {
      ServerLevel var5 = var1.level();
      if (var5 != null) {
         BoryaEntity var6 = BoryaActionBridge.findBoryaForPlayer(var5, var1, Math.min(22.0, var2.hearRadius));
         if (var6 != null) {
            UUID var7 = var1.getUUID();
            String var8 = BoryaAiMemory.key(var7, var6.getUUID());
            BoryaAiProactive.WatchState var9 = WATCH.computeIfAbsent(var7, var5x -> {
               BoryaAiProactive.WatchState var6x = new BoryaAiProactive.WatchState();
               var6x.lastDim = var5.dimension();
               var6x.wasThundering = var5.isThundering();
               var6x.wasRaining = var5.isRaining();
               var6x.wasNight = var5.dimension().equals(Level.OVERWORLD) && var5.getDayTime() % 24000L >= 12500L;
               var6x.wasLowHp = var1.getHealth() <= 6.0F;
               var6x.wasDeepCave = isDeepCave(var5, var6);
               var6x.lastProactiveMs = var3 - 70000L;
               return var6x;
            });
            Object var10 = null;
            String var11 = null;
            ResourceKey var12 = var5.dimension();
            if (var9.lastDim != null && !var12.equals(var9.lastDim)) {
               var9.lastDim = var12;
               if (var12.equals(Level.NETHER)) {
                  BoryaAiMemory.recordEvent(var8, "Зашли вместе в Незер (Ад)");
                  var9.pendingDimKind = "nether";
                  var9.pendingDimPrompt = "Вы с игроком только что прошли через портал в Незер! Отреагируй коротко и живо.";
                  var9.pendingDimSpeakAtMs = var3 + 3500L;
               } else if (var12.equals(Level.END)) {
                  BoryaAiMemory.recordEvent(var8, "Попали вместе в Энд (Край)");
                  var9.pendingDimKind = "end";
                  var9.pendingDimPrompt = "Вы с игроком только что попали в Энд! Отреагируй коротко и живо.";
                  var9.pendingDimSpeakAtMs = var3 + 3500L;
               } else if (var12.equals(Level.OVERWORLD)) {
                  BoryaAiMemory.recordEvent(var8, "Вернулись из портала в Обычный мир");
                  var9.pendingDimKind = null;
                  var9.pendingDimPrompt = null;
               }
            }

            if (var9.pendingDimPrompt != null && var3 >= var9.pendingDimSpeakAtMs) {
               boolean var13 = var6.isInPowderSnow || var6.isFreezing();
               if (!"nether".equals(var9.pendingDimKind) || var12.equals(Level.NETHER) && !var13) {
                  var10 = var9.pendingDimKind;
                  var11 = var9.pendingDimPrompt;
                  var9.pendingDimKind = null;
                  var9.pendingDimPrompt = null;
               } else {
                  var9.pendingDimKind = null;
                  var9.pendingDimPrompt = null;
               }
            }

            boolean var29 = var1.getHealth() > 0.0F && var1.getHealth() <= 5.5F;
            if (var29 && !var9.wasLowHp) {
               BoryaAiMemory.recordEvent(var8, "У игрока осталось мало здоровья (" + Math.round(var1.getHealth()) + " HP)");
               if (var11 == null) {
                  var10 = "low_hp";
                  var11 = "У игрока упало здоровье до " + Math.round(var1.getHealth()) + " HP! Коротко предупреди друга.";
               }
            }

            var9.wasLowHp = var29;
            boolean var14 = var5.dimension().equals(Level.OVERWORLD) && var5.isThundering() && var5.canSeeSky(var6.blockPosition().above());
            if (var14 && !var9.wasThundering) {
               BoryaAiMemory.recordEvent(var8, "Началась гроза над головой");
               if (var11 == null) {
                  var10 = "thunder";
                  var11 = "Грянула гроза и ливень! Скажи коротко как живой тиммейт в чате.";
               }
            }

            var9.wasThundering = var14;
            boolean var15 = var5.dimension().equals(Level.OVERWORLD)
               && var5.isRaining()
               && !var14
               && var5.canSeeSky(var6.blockPosition().above());
            if (var15 && !var9.wasRaining) {
               BoryaAiMemory.recordEvent(var8, "Пошёл дождь");
               if (var11 == null) {
                  var10 = "rain";
                  var11 = "На улице пошёл дождь, а ты не любишь мокнуть. Брось одну короткую живую фразу другу.";
               }
            }

            var9.wasRaining = var15;
            boolean var16 = var5.dimension().equals(Level.OVERWORLD) && var5.getDayTime() % 24000L >= 12500L;
            if (var16 && !var9.wasNight) {
               BoryaAiMemory.recordEvent(var8, "Стемнело, наступила ночь");
               if (var11 == null) {
                  var10 = "night";
                  var11 = "Уже темнеет и скоро пойдут мобы. Коротко скажи другу как обычный игрок в Майнкрафте.";
               }
            }

            var9.wasNight = var16;
            boolean var17 = isDeepCave(var5, var6);
            if (var17 && !var9.wasDeepCave) {
               BoryaAiMemory.recordEvent(var8, "Спустились в глубокую пещеру (Y=" + var6.blockPosition().getY() + ")");
               if (var11 == null) {
                  var10 = "cave";
                  var11 = "Вы с другом спустились в глубокую пещеру (Y=" + var6.blockPosition().getY() + "). Брось одну короткую живую фразу тиммейта.";
               }
            }

            var9.wasDeepCave = var17;
            long var18 = BoryaAiChatManager.lastChatTimeMs(var7);
            if (var11 == null && var6.distanceToSqr(var1) <= 100.0 && var3 - Math.max(var9.lastProactiveMs, var18) >= 210000L) {
               var10 = "quiet";
               var11 = "Вы давно молча ходите рядом. Брось одну короткую естественную фразу как живой игрок-друг (про биом, планы, еду или чем заняться).";
            }

            if (var11 != null && var2.proactiveReplies) {
               if (var3 - var9.lastProactiveMs >= 120000L) {
                  if (var3 - var18 >= 20000L && !BoryaAiChatManager.isInFlight(var7)) {
                     if (!BoryaActionBridge.isBusyWithSceneOrExclusive(var6)) {
                        var9.lastProactiveMs = var3;
                        String var20 = BoryaAiClient.buildWorldContext(var6, var5, var1, var8, null);
                        UUID var21 = var6.getUUID();
                        BoryaAiChatManager.sendProactiveAsync(var0, var5, var1, var21, var20, var11);
                     }
                  }
               }
            }
         }
      }
   }

   private static boolean isDeepCave(ServerLevel var0, BoryaEntity var1) {
      return var0.dimension().equals(Level.OVERWORLD)
         && var1.blockPosition().getY() < 32
         && !var0.canSeeSky(var1.blockPosition().above());
   }

   private static final class WatchState {
      ResourceKey<Level> lastDim;
      boolean wasThundering;
      boolean wasRaining;
      boolean wasNight;
      boolean wasLowHp;
      boolean wasDeepCave;
      long lastProactiveMs;
      long pendingDimSpeakAtMs;
      String pendingDimKind;
      String pendingDimPrompt;
   }
}

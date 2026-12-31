package com.boryaaddon;

import com.boryaaddon.ai.AddonBoryaState;
import com.boryaaddon.ai.AddonObserver;
import com.boryaaddon.ai.AddonSpeech;
import com.boryaaddon.ai.BoryaChatTriggers;
import com.boryaaddon.ai.BuddyLifeHelper;
import com.boryaaddon.ai.CoreBugFixHooks;
import com.boryaaddon.ai.DragonFightHelper;
import com.boryaaddon.ai.ElytraFlightHelper;
import com.boryaaddon.ai.FriendshipPerks;
import com.boryaaddon.ai.GardenWorkLogic;
import com.boryaaddon.ai.HumanCombatAndCreeper;
import com.boryaaddon.ai.PiglinBarterHelper;
import com.boryaaddon.ai.PortalAndDimensionHelper;
import com.boryaaddon.ai.RainWaterHelper;
import com.boryaaddon.ai.SpeechFormatHelper;
import com.boryaaddon.command.AddonCommands;
import com.boryaaddon.network.AddonNetworking;
import com.boryaaddon.skills.AddonBranch;
import com.boryaaddon.skills.AddonSkill;
import com.boryaaddon.skills.AddonSkillsData;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.stream.Stream;
import net.donila.friend.entity.BoryaEntity;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents.AfterDamage;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents.AfterDeath;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents.AllowDeath;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents.ServerStopped;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents.After;
import net.fabricmc.fabric.api.message.v1.ServerMessageEvents;
import net.fabricmc.fabric.api.message.v1.ServerMessageEvents.ChatMessage;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents.Join;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.class_1268;
import net.minecraft.class_1269;
import net.minecraft.class_1297;
import net.minecraft.class_1429;
import net.minecraft.class_1430;
import net.minecraft.class_1472;
import net.minecraft.class_1588;
import net.minecraft.class_1657;
import net.minecraft.class_1794;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_2246;
import net.minecraft.class_2302;
import net.minecraft.class_2338;
import net.minecraft.class_2398;
import net.minecraft.class_243;
import net.minecraft.class_2680;
import net.minecraft.class_2960;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import net.minecraft.class_3417;
import net.minecraft.class_3419;
import net.minecraft.class_3830;
import net.minecraft.class_6053;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class BoryaAddonMod implements ModInitializer {
   public static final String MOD_ID = "boryaaddon";
   public static final Logger LOGGER = LoggerFactory.getLogger("boryaaddon");
   public static volatile BiConsumer<AddonBranch, Integer> clientTierSeenSender = null;

   public static class_2960 id(String var0) {
      return class_2960.method_60655("boryaaddon", var0);
   }

   public void onInitialize() {
      AddonNetworking.registerCommon();
      CommandRegistrationCallback.EVENT.register((CommandRegistrationCallback)(var0, var1, var2) -> AddonCommands.register(var0));
      ServerLifecycleEvents.SERVER_STARTED.register(AddonSkillsData::loadForServer);
      ServerLifecycleEvents.SERVER_STOPPED.register((ServerStopped)var0 -> {
         AddonSkillsData.clearOnServerStop();
         AddonBoryaState.clearAll();
         AddonSpeech.clearAll();
         BoryaChatTriggers.clearAll();
         ElytraFlightHelper.clearAll();
         PortalAndDimensionHelper.clearAll();
         DragonFightHelper.clearAll();
         PiglinBarterHelper.clearAll();
         HumanCombatAndCreeper.clearAll();
         RainWaterHelper.clearAll();
         SpeechFormatHelper.clearAll();
      });
      ServerMessageEvents.CHAT_MESSAGE.register((ChatMessage)(var0, var1, var2) -> {
         String var3 = var0.method_44862();
         if (var3 == null || var3.isBlank()) {
            var3 = var0.method_46291().getString();
         }

         BoryaChatTriggers.onPlayerChat(var1, var3);
      });
      ServerPlayConnectionEvents.JOIN.register((Join)(var0, var1, var2) -> {
         AddonSkillsData var3 = AddonSkillsData.get(var2);
         if (var3 != null) {
            AddonNetworking.syncTo(var0.field_14140, var3);
         }
      });
      this.registerGameplayHooks();
      preloadModClasses(false);
      LOGGER.info("Боря: 6 Веток (Дополнение) загружен! Ветки: Животноводство, Садовничество, Рыбалка, Дружба, Ад и Энд.");
   }

   public static void preloadModClasses(boolean var0) {
      FabricLoader.getInstance().getModContainer("boryaaddon").ifPresent(var1 -> {
         ClassLoader var2 = BoryaAddonMod.class.getClassLoader();
         int var3 = 0;

         for (Path var5 : var1.getRootPaths()) {
            Path var6 = var5.resolve("com").resolve("boryaaddon");
            if (Files.isDirectory(var6)) {
               try (Stream var7 = Files.walk(var6)) {
                  for (Path var9 : var7.toList()) {
                     if (Files.isRegularFile(var9)) {
                        String var10 = var5.relativize(var9).toString().replace('\\', '/');
                        if (var10.endsWith(".class")) {
                           String var11 = var10.substring(0, var10.length() - 6).replace('/', '.');
                           if (!var11.startsWith("com.boryaaddon.mixin.") && (var0 || !var11.startsWith("com.boryaaddon.client."))) {
                              try {
                                 Class.forName(var11, false, var2);
                                 var3++;
                              } catch (Throwable var14) {
                              }
                           }
                        }
                     }
                  }
               } catch (Throwable var16) {
               }
            }
         }

         LOGGER.info("boryaaddon: предзагружено {} классов (client={})", var3, var0);
      });
   }

   private void registerGameplayHooks() {
      UseEntityCallback.EVENT
         .register(
            (UseEntityCallback)(var0, var1, var2, var3, var4) -> {
               if (var1 instanceof class_3218 var5 && var0 instanceof class_3222 var6) {
                  if (var3 instanceof BoryaEntity var7 && var2 == class_1268.field_5808 && !var7.вОбмороке() && !var7.method_6113() && !var7.неДоРазговоров()) {
                     class_1799 var8 = var6.method_6047();
                     if (!var6.method_5715()
                        && (
                           var8.method_31574(class_1802.field_8429)
                              || var8.method_31574(class_1802.field_8373)
                              || var8.method_31574(class_1802.field_8209)
                              || var8.method_31574(class_1802.field_8509)
                              || var8.method_31574(class_1802.field_8846)
                        )) {
                        AddonObserver.onPlayerFedFish(var7, var5, var6);
                     }

                     if (!var6.method_5715() && var8.method_7960()) {
                        long var14 = var5.method_8510();
                        AddonBoryaState.Data var11 = AddonBoryaState.of(var7);
                        if (var14 >= var11.nextPetReactTick) {
                           var11.nextPetReactTick = var14 + 80L;
                           var11.pendingPetPlayerId = var6.method_5667();
                           var11.pendingPetIsCrouch = false;
                           var11.pendingPetExpiresTick = var14 + 40L;
                           AddonObserver.onFriendshipMoment(var7, var5, 1, false);
                        }

                        return class_1269.field_5811;
                     }
                  }

                  BoryaEntity var12 = findNearBorya(var5, var0, 24.0);
                  if (var3 instanceof class_1429 var13 && var12 != null) {
                     class_1799 var9 = var0.method_5998(var2);
                     String var10 = null;
                     if (var13 instanceof class_1472 && var9.method_31574(class_1802.field_8868)) {
                        var10 = "shear";
                     } else if ((var13 instanceof class_1430 || var13 instanceof class_6053) && var9.method_31574(class_1802.field_8550)) {
                        var10 = "milk";
                     } else if (var13.method_6481(var9)) {
                        var10 = "feed";
                     }

                     if (var10 != null) {
                        AddonObserver.onPlayerHerdAction(var12, var5, var13, var10);
                     }
                  }

                  return class_1269.field_5811;
               } else {
                  return class_1269.field_5811;
               }
            }
         );
      UseBlockCallback.EVENT
         .register(
            (UseBlockCallback)(var0, var1, var2, var3) -> {
               if (var1 instanceof class_3218 var4) {
                  BoryaEntity var5 = findNearBorya(var4, var0, 24.0);
                  if (var5 == null) {
                     return class_1269.field_5811;
                  }

                  class_1799 var6 = var0.method_5998(var2);
                  class_2338 var7 = var3.method_17777();
                  class_2680 var8 = var4.method_8320(var7);
                  String var9 = null;
                  if (!var6.method_31574(class_1802.field_8324) || !(var8.method_26204() instanceof class_2302) && !(var8.method_26204() instanceof class_3830)
                     )
                   {
                     if (GardenWorkLogic.isPlantableSeed(var6)
                        && var8.method_27852(class_2246.field_10362)
                        && var4.method_8320(var7.method_10084()).method_26215()) {
                        var9 = "plant";
                     } else if (var6.method_7909() instanceof class_1794
                        && (var8.method_27852(class_2246.field_10566) || var8.method_27852(class_2246.field_10219))
                        && var4.method_8320(var7.method_10084()).method_26215()) {
                        var9 = "till";
                     } else if (var8.method_26204() instanceof class_3830 && (Integer)var8.method_11654(class_3830.field_17000) >= 2) {
                        var9 = "harvest";
                     }
                  } else {
                     var9 = "bonemeal";
                  }

                  if (var9 != null) {
                     AddonObserver.onPlayerGardenAction(var5, var4, var7, var9);
                  }

                  return class_1269.field_5811;
               } else {
                  return class_1269.field_5811;
               }
            }
         );
      PlayerBlockBreakEvents.AFTER.register((After)(var0, var1, var2, var3, var4) -> {
         if (var0 instanceof class_3218 var5) {
            BoryaEntity var6 = findNearBorya(var5, var1, 24.0);
            if (GardenWorkLogic.isMatureCrop(var3) && var6 != null) {
               AddonObserver.onPlayerGardenAction(var6, var5, var2, "harvest");
            }
         }
      });
      ServerLivingEntityEvents.ALLOW_DEATH
         .register((AllowDeath)(var0, var1, var2) -> !(var0 instanceof class_3222 var3 && FriendshipPerks.trySoulboundSave(var3, var1)));
      ServerLivingEntityEvents.AFTER_DEATH.register((AfterDeath)(var0, var1) -> {
         BuddyLifeHelper.onAfterMobDeath(var0, var1);
         if (var0.method_37908() instanceof class_3218 var3) {
            if (var0 instanceof class_3222 var4 && AddonSkillsData.has(AddonSkill.FRIEND_SOULBOUND)) {
               BoryaEntity var10 = findNearBorya(var3, var4, 36.0);
               if (var10 != null && !var10.method_6113()) {
                  AddonBoryaState.Data var12 = AddonBoryaState.of(var10);
                  var12.rescueDeathPos = var4.method_24515().method_10062();
                  var12.rescueDeathDim = var3.method_27983();
                  var12.rescueOwnerUuid = var4.method_5667();
                  var12.rescueUntilTick = var3.method_8510() + 6000L;
                  AddonSpeech.speakExact(var10, "НЕЕЕТ! держись, я твои вещи соберу и посторожу!", "урон", 5, (String)null, var4.method_19538());
               }

               return;
            }

            if (var0 instanceof class_1588) {
               if (var1.method_5529() instanceof class_3222 var5) {
                  BoryaEntity var6 = findNearBorya(var3, var5, 16.0);
                  if (var6 != null) {
                     AddonObserver.onFriendshipMoment(var6, var3, 2, true);
                     if (AddonSkillsData.has(AddonSkill.FRIEND_SOULBOUND)) {
                        var5.method_7255(3);
                     }
                  }
               } else if (var1.method_5529() instanceof BoryaEntity var9) {
                  List var11 = var3.method_18467(class_3222.class, var9.method_5829().method_1014(16.0));
                  if (!var11.isEmpty()) {
                     AddonObserver.onFriendshipMoment(var9, var3, 2, true);
                  }
               }
            }
         }
      });
      ServerLivingEntityEvents.AFTER_DAMAGE
         .register((AfterDamage)(var0, var1, var2, var3, var4) -> HumanCombatAndCreeper.onAfterMobDamage(var0, var1, var2, var3, var4));
   }

   private static void triggerComboCrit(class_3218 var0, class_1588 var1, class_243 var2, float var3, AddonBoryaState.Data var4, long var5) {
      var4.nextComboTick = var5 + 30L;
      float var7 = Math.max(2.5F, var3 * 0.35F);
      if (var1.method_5805() && var1.method_6032() > var7) {
         var1.method_6033(var1.method_6032() - var7);
      }

      class_243 var8 = var1.method_19538().method_1020(var2);
      double var9 = Math.hypot(var8.field_1352, var8.field_1350);
      if (var9 > 0.01) {
         var1.method_18800(var8.field_1352 / var9 * 0.75, 0.28, var8.field_1350 / var9 * 0.75);
         var1.field_6037 = true;
      }

      var0.method_14199(class_2398.field_11227, var1.method_23317(), var1.method_23318() + 0.9, var1.method_23321(), 1, 0.0, 0.0, 0.0, 0.0);
      var0.method_14199(class_2398.field_11205, var1.method_23317(), var1.method_23318() + 0.9, var1.method_23321(), 12, 0.35, 0.35, 0.35, 0.15);
      var0.method_8396((class_1657)null, var1.method_24515(), class_3417.field_15016, class_3419.field_15248, 0.9F, 1.15F);
   }

   private static BoryaEntity findNearBorya(class_3218 var0, class_1297 var1, double var2) {
      return CoreBugFixHooks.findOwnedNearBorya(var0, var1, var2);
   }

   private static boolean isBoryaNearby(class_3218 var0, class_1297 var1, double var2) {
      return findNearBorya(var0, var1, var2) != null;
   }
}

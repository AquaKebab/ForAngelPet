package com.boryaaichat;

import java.util.Comparator;
import java.util.List;
import net.donila.friend.entity.BoryaEntity;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.class_1309;
import net.minecraft.class_1560;
import net.minecraft.class_1569;
import net.minecraft.class_1590;
import net.minecraft.class_1628;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_238;
import net.minecraft.class_239;
import net.minecraft.class_243;
import net.minecraft.class_2561;
import net.minecraft.class_2680;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import net.minecraft.class_3965;
import net.minecraft.class_4836;
import net.minecraft.class_7260;
import net.minecraft.class_239.class_240;

public final class BoryaActionBridge {
   private static final boolean HAS_ADDON = FabricLoader.getInstance().isModLoaded("boryaaddon");

   private BoryaActionBridge() {
   }

   public static boolean hasAddon() {
      return HAS_ADDON;
   }

   public static void syncAiMuteFlag(boolean var0) {
      if (HAS_ADDON) {
         try {
            BoryaAddonBridge.setAiMuteScriptedSpeech(false);
         } catch (Throwable var2) {
         }
      }
   }

   public static BoryaActionBridge.AimSnapshot capturePlayerAim(class_3218 var0, class_3222 var1) {
      if (var0 != null && var1 != null) {
         class_2350 var2 = var1.method_5735();
         float var3 = var1.method_36455();

         try {
            class_239 var4 = var1.method_5745(7.5, 0.0F, false);
            if (var4 instanceof class_3965 var5 && var4.method_17783() == class_240.field_1332) {
               class_2338 var6 = var5.method_17777();
               class_2680 var7 = var0.method_8320(var6);
               if (!var7.method_26215()) {
                  String var8 = var7.method_26204().method_9518().getString();
                  int var9 = (int)Math.max(1L, Math.round(Math.sqrt(var6.method_19770(var1.method_33571()))));
                  return new BoryaActionBridge.AimSnapshot(var6.method_10062(), var5.method_17780(), var8, var9, var2, var3);
               }
            }
         } catch (Throwable var10) {
         }

         return new BoryaActionBridge.AimSnapshot(null, null, "", 0, var2, var3);
      } else {
         return null;
      }
   }

   public static BoryaEntity findBoryaForPlayer(class_3218 var0, class_3222 var1, double var2) {
      return findBoryaForPlayer(var0, var1, var2, false);
   }

   public static BoryaEntity findBoryaForPlayer(class_3218 var0, class_3222 var1, double var2, boolean var4) {
      if (var0 != null && var1 != null) {
         BoryaEntity var5 = null;
         if (HAS_ADDON) {
            try {
               var5 = BoryaAddonBridge.findOwnedBorya(var0, var1, var2);
            } catch (Throwable var8) {
            }
         }

         if (var5 == null) {
            class_238 var6 = var1.method_5829().method_1014(var2);
            List var7 = var0.method_8390(BoryaEntity.class, var6, var0x -> var0x != null && var0x.method_5805() && !var0x.погиб() && !var0x.вОбмороке());
            var5 = var7.stream().min(Comparator.comparingDouble(var1x -> var1x.method_5858(var1))).orElse(null);
         }

         return var5 == null || var5.method_5805() && !var5.погиб() && !var5.вОбмороке() && (var4 || !var5.method_6113()) ? var5 : null;
      } else {
         return null;
      }
   }

   public static boolean isSuppressedByAddon(BoryaEntity var0, long var1) {
      if (HAS_ADDON && var0 != null) {
         try {
            return BoryaAddonBridge.isSuppressed(var0, var1);
         } catch (Throwable var4) {
            return false;
         }
      } else {
         return false;
      }
   }

   public static boolean isPendingHuntConfirm(class_3218 var0, class_3222 var1, String var2) {
      if (HAS_ADDON && var0 != null && var1 != null && var2 != null) {
         try {
            return BoryaAddonBridge.isPendingHuntConfirm(var0, var1, var2);
         } catch (Throwable var4) {
            return false;
         }
      } else {
         return false;
      }
   }

   public static void suppressAddonTriggers(BoryaEntity var0, long var1, long var3) {
      if (HAS_ADDON && var0 != null) {
         try {
            BoryaAddonBridge.suppressTriggers(var0, var1, var3);
         } catch (Throwable var6) {
         }
      }
   }

   public static void setAddonSuppression(BoryaEntity var0, long var1, long var3) {
      if (HAS_ADDON && var0 != null) {
         try {
            BoryaAddonBridge.setSuppression(var0, var1, var3);
         } catch (Throwable var6) {
         }
      }
   }

   public static void clearAddonSuppression(BoryaEntity var0) {
      if (HAS_ADDON && var0 != null) {
         try {
            BoryaAddonBridge.clearSuppression(var0);
         } catch (Throwable var2) {
         }
      }
   }

   public static void fallbackToOfflineChat(class_3222 var0, String var1) {
      if (HAS_ADDON && var0 != null && var1 != null) {
         try {
            BoryaAddonBridge.fallbackToAddonChat(var0, var1);
         } catch (Throwable var3) {
         }
      }
   }

   public static void playThinkingCue(BoryaEntity var0) {
      if (HAS_ADDON && var0 != null) {
         try {
            BoryaAddonBridge.playThinkingCue(var0);
         } catch (Throwable var2) {
         }
      }
   }

   public static void playMoodEmote(BoryaEntity var0, class_3218 var1, String var2, String var3, String var4) {
      if (HAS_ADDON && var0 != null && var1 != null) {
         try {
            BoryaAddonBridge.playMoodEmote(var0, var1, var2, var3, var4);
         } catch (Throwable var6) {
         }
      }
   }

   public static boolean isBusyWithSceneOrExclusive(BoryaEntity var0) {
      if (HAS_ADDON && var0 != null) {
         try {
            return BoryaAddonBridge.isBusyWithSceneOrExclusive(var0);
         } catch (Throwable var2) {
            return false;
         }
      } else {
         return false;
      }
   }

   public static String describeUnlockedSkills() {
      if (!HAS_ADDON) {
         return "";
      }

      try {
         return BoryaAddonBridge.describeUnlockedSkills();
      } catch (Throwable var1) {
         return "";
      }
   }

   public static String describeHomeInfo(BoryaEntity var0) {
      if (HAS_ADDON && var0 != null) {
         try {
            return BoryaAddonBridge.describeHomeInfo(var0);
         } catch (Throwable var2) {
            return "";
         }
      } else {
         return "";
      }
   }

   public static String describeDigDirection(BoryaEntity var0) {
      if (HAS_ADDON && var0 != null) {
         try {
            return BoryaAddonBridge.describeDigDirection(var0);
         } catch (Throwable var2) {
            return "";
         }
      } else {
         return "";
      }
   }

   public static String describeNearbyHazardsAndStations(class_3218 var0, BoryaEntity var1) {
      if (HAS_ADDON && var0 != null && var1 != null) {
         try {
            return BoryaAddonBridge.describeNearbyHazardsAndStations(var0, var1);
         } catch (Throwable var3) {
            return "";
         }
      } else {
         return "";
      }
   }

   public static String describeCurrentActivity(BoryaEntity var0) {
      if (var0 == null) {
         return "отдыхает";
      }

      if (HAS_ADDON) {
         try {
            String var1 = BoryaAddonBridge.describeAddonOrder(var0);
            if (var1 != null && !var1.isEmpty()) {
               return var1;
            }
         } catch (Throwable var3) {
         }
      }

      try {
         if (var0.tasks() != null && var0.tasks().current() != null) {
            String var4 = var0.tasks().current().name();
            if (var4 != null && !var4.isBlank()) {
               return var4;
            }
         }
      } catch (Throwable var2) {
      }

      return "свободен";
   }

   public static int eyeTrickForMood(String var0) {
      if (var0 == null) {
         return 0;
      }

      return switch (var0) {
         case "радость" -> 9;
         case "вопрос" -> 8;
         case "ворчит" -> 14;
         case "злой" -> 11;
         case "испуг" -> 16;
         default -> 0;
      };
   }

   public static void speak(BoryaEntity var0, class_3222 var1, String var2, String var3) {
      if (var0 != null && var2 != null && !var2.isBlank()) {
         String var4 = var3 != null && !var3.isBlank() ? var3 : "спокойно";
         class_243 var5 = var1 != null ? var1.method_33571() : null;
         if (var5 != null) {
            try {
               var0.method_5988().method_6230(var5.field_1352, var5.field_1351, var5.field_1350, 45.0F, 45.0F);
            } catch (Throwable var10) {
            }
         }

         boolean var6 = false;
         if (HAS_ADDON) {
            try {
               BoryaAddonBridge.speak(var0, var2, var4, eyeTrickForMood(var4), var5);
               var6 = true;
            } catch (Throwable var9) {
            }
         }

         if (!var6) {
            try {
               if (var0.bubble() != null) {
                  var0.bubble().сказать(var2, var4);
                  var6 = true;
               }
            } catch (Throwable var8) {
            }
         }

         if (var1 != null && (!var6 || BoryaAiConfig.get().showChatEcho)) {
            String var7 = var0.method_16914() && var0.method_5797() != null ? var0.method_5797().getString() : "Боря";
            var1.method_43496(class_2561.method_43470("§6✦ §e" + var7 + " §8» §f" + var2));
         }
      }
   }

   public static void executeAction(BoryaEntity var0, class_3218 var1, class_3222 var2, String var3, String var4, BoryaActionBridge.AimSnapshot var5) {
      if (var0 != null && var1 != null && var2 != null && var3 != null && !var3.isBlank() && !"none".equals(var3)) {
         if ("attack".equals(var3)) {
            class_238 var9 = var2.method_5829().method_1014(18.0);
            class_1309 var10 = var1.method_8390(class_1309.class, var9, var2x -> {
               if (var2x == null || !var2x.method_5805() || !(var2x instanceof class_1569) || var2x == var0) {
                  return false;
               } else if (var2x instanceof class_7260) {
                  return false;
               } else if (var2x instanceof class_1590 var6x) {
                  return var6x.method_5968() == var2 || var6x.method_5968() == var0;
               } else if (var2x instanceof class_4836 var5x) {
                  return var5x.method_5968() == var2 || var5x.method_5968() == var0;
               } else if (var2x instanceof class_1560 var4x) {
                  return var4x.method_7028() || var4x.method_5968() == var2 || var4x.method_5968() == var0;
               } else {
                  return var2x instanceof class_1628 var3x && var3x.method_5718() >= 0.5F ? var3x.method_5968() == var2 || var3x.method_5968() == var0 : true;
               }
            }).stream().min(Comparator.comparingDouble(var1x -> var1x.method_5858(var2))).orElse(null);
            if (var10 != null) {
               var0.method_5980(var10);
            }
         } else {
            if (HAS_ADDON) {
               try {
                  if (BoryaAddonBridge.executeAction(var0, var1, var2, var3, var4, var5)) {
                     return;
                  }
               } catch (Throwable var8) {
               }
            }

            switch (var3) {
               case "follow":
                  var0.flip("ходить за мной", true);
                  break;
               case "come":
                  var0.sendTo(var2.method_24515());
                  break;
               case "stay":
               case "home":
                  var0.flip("ходить за мной", false);
                  var0.stop();
                  break;
               case "stop":
                  var0.stop();
                  break;
               case "jump":
                  if (var0.method_24828()) {
                     var0.method_5993().method_6233();
                  }
                  break;
               case "dismount":
                  if (var0.method_5765()) {
                     var0.method_5848();
                  }
            }
         }
      }
   }

   public static boolean tryAttackTarget(BoryaEntity var0, class_3218 var1, class_3222 var2) {
      class_238 var6 = var2.method_5829().method_1014(18.0);
      class_1309 var7 = var1.method_8390(class_1309.class, var6, var2x -> {
         if (var2x == null || !var2x.method_5805() || !(var2x instanceof class_1569) || var2x == var0) {
            return false;
         } else if (var2x instanceof class_7260) {
            return false;
         } else if (var2x instanceof class_1590 var6x) {
            return var6x.method_5968() == var2 || var6x.method_5968() == var0;
         } else if (var2x instanceof class_4836 var5x) {
            return var5x.method_5968() == var2 || var5x.method_5968() == var0;
         } else if (var2x instanceof class_1560 var4x) {
            return var4x.method_7028() || var4x.method_5968() == var2 || var4x.method_5968() == var0;
         } else {
            return var2x instanceof class_1628 var3x && var3x.method_5718() >= 0.5F ? var3x.method_5968() == var2 || var3x.method_5968() == var0 : true;
         }
      }).stream().min(Comparator.comparingDouble(var1x -> var1x.method_5858(var2))).orElse(null);
      if (var7 != null) {
         var0.method_5980(var7);
         return true;
      } else {
         return false;
      }
   }

   public record AimSnapshot(class_2338 hitPos, class_2350 hitFace, String blockName, int distanceMeters, class_2350 lookDir, float lookPitch) {
   }
}

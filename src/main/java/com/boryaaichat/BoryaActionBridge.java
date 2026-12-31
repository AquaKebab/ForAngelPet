package com.boryaaichat;

import java.util.Comparator;
import java.util.List;
import net.donila.friend.entity.BoryaEntity;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.zombie.ZombifiedPiglin;
import net.minecraft.world.entity.monster.spider.Spider;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.entity.monster.piglin.Piglin;
import net.minecraft.world.entity.monster.warden.Warden;
import net.minecraft.world.phys.HitResult.Type;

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

   public static BoryaActionBridge.AimSnapshot capturePlayerAim(ServerLevel var0, ServerPlayer var1) {
      if (var0 != null && var1 != null) {
         Direction var2 = var1.getDirection();
         float var3 = var1.getXRot();

         try {
            HitResult var4 = var1.pick(7.5, 0.0F, false);
            if (var4 instanceof BlockHitResult var5 && var4.getType() == Type.BLOCK) {
               BlockPos var6 = var5.getBlockPos();
               BlockState var7 = var0.getBlockState(var6);
               if (!var7.isAir()) {
                  String var8 = var7.getBlock().getName().getString();
                  int var9 = (int)Math.max(1L, Math.round(Math.sqrt(var6.distToCenterSqr(var1.getEyePosition()))));
                  return new BoryaActionBridge.AimSnapshot(var6.immutable(), var5.getDirection(), var8, var9, var2, var3);
               }
            }
         } catch (Throwable var10) {
         }

         return new BoryaActionBridge.AimSnapshot(null, null, "", 0, var2, var3);
      } else {
         return null;
      }
   }

   public static BoryaEntity findBoryaForPlayer(ServerLevel var0, ServerPlayer var1, double var2) {
      return findBoryaForPlayer(var0, var1, var2, false);
   }

   public static BoryaEntity findBoryaForPlayer(ServerLevel var0, ServerPlayer var1, double var2, boolean var4) {
      if (var0 != null && var1 != null) {
         BoryaEntity var5 = null;
         if (HAS_ADDON) {
            try {
               var5 = BoryaAddonBridge.findOwnedBorya(var0, var1, var2);
            } catch (Throwable var8) {
            }
         }

         if (var5 == null) {
            AABB var6 = var1.getBoundingBox().inflate(var2);
            List var7 = var0.getEntitiesOfClass(BoryaEntity.class, var6, var0x -> var0x != null && var0x.isAlive() && !var0x.погиб() && !var0x.вОбмороке());
            var5 = var7.stream().min(Comparator.comparingDouble(var1x -> var1x.distanceToSqr(var1))).orElse(null);
         }

         return var5 == null || var5.isAlive() && !var5.погиб() && !var5.вОбмороке() && (var4 || !var5.isSleeping()) ? var5 : null;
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

   public static boolean isPendingHuntConfirm(ServerLevel var0, ServerPlayer var1, String var2) {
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

   public static void fallbackToOfflineChat(ServerPlayer var0, String var1) {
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

   public static void playMoodEmote(BoryaEntity var0, ServerLevel var1, String var2, String var3, String var4) {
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

   public static String describeNearbyHazardsAndStations(ServerLevel var0, BoryaEntity var1) {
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

   public static void speak(BoryaEntity var0, ServerPlayer var1, String var2, String var3) {
      if (var0 != null && var2 != null && !var2.isBlank()) {
         String var4 = var3 != null && !var3.isBlank() ? var3 : "спокойно";
         Vec3 var5 = var1 != null ? var1.getEyePosition() : null;
         if (var5 != null) {
            try {
               var0.getLookControl().setLookAt(var5.x, var5.y, var5.z, 45.0F, 45.0F);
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
            String var7 = var0.hasCustomName() && var0.getCustomName() != null ? var0.getCustomName().getString() : "Боря";
            var1.sendSystemMessage(Component.literal("§6✦ §e" + var7 + " §8» §f" + var2));
         }
      }
   }

   public static void executeAction(BoryaEntity var0, ServerLevel var1, ServerPlayer var2, String var3, String var4, BoryaActionBridge.AimSnapshot var5) {
      if (var0 != null && var1 != null && var2 != null && var3 != null && !var3.isBlank() && !"none".equals(var3)) {
         if ("attack".equals(var3)) {
            AABB var9 = var2.getBoundingBox().inflate(18.0);
            LivingEntity var10 = var1.getEntitiesOfClass(LivingEntity.class, var9, var2x -> {
               if (var2x == null || !var2x.isAlive() || !(var2x instanceof Enemy) || var2x == var0) {
                  return false;
               } else if (var2x instanceof Warden) {
                  return false;
               } else if (var2x instanceof ZombifiedPiglin var6x) {
                  return var6x.getTarget() == var2 || var6x.getTarget() == var0;
               } else if (var2x instanceof Piglin var5x) {
                  return var5x.getTarget() == var2 || var5x.getTarget() == var0;
               } else if (var2x instanceof EnderMan var4x) {
                  return var4x.isCreepy() || var4x.getTarget() == var2 || var4x.getTarget() == var0;
               } else {
                  return var2x instanceof Spider var3x && var3x.getLightLevelDependentMagicValue() >= 0.5F ? var3x.getTarget() == var2 || var3x.getTarget() == var0 : true;
               }
            }).stream().min(Comparator.comparingDouble(var1x -> var1x.distanceToSqr(var2))).orElse(null);
            if (var10 != null) {
               var0.setTarget(var10);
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
                  var0.sendTo(var2.blockPosition());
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
                  if (var0.onGround()) {
                     var0.getJumpControl().jump();
                  }
                  break;
               case "dismount":
                  if (var0.isPassenger()) {
                     var0.stopRiding();
                  }
            }
         }
      }
   }

   public static boolean tryAttackTarget(BoryaEntity var0, ServerLevel var1, ServerPlayer var2) {
      AABB var6 = var2.getBoundingBox().inflate(18.0);
      LivingEntity var7 = var1.getEntitiesOfClass(LivingEntity.class, var6, var2x -> {
         if (var2x == null || !var2x.isAlive() || !(var2x instanceof Enemy) || var2x == var0) {
            return false;
         } else if (var2x instanceof Warden) {
            return false;
         } else if (var2x instanceof ZombifiedPiglin var6x) {
            return var6x.getTarget() == var2 || var6x.getTarget() == var0;
         } else if (var2x instanceof Piglin var5x) {
            return var5x.getTarget() == var2 || var5x.getTarget() == var0;
         } else if (var2x instanceof EnderMan var4x) {
            return var4x.isCreepy() || var4x.getTarget() == var2 || var4x.getTarget() == var0;
         } else {
            return var2x instanceof Spider var3x && var3x.getLightLevelDependentMagicValue() >= 0.5F ? var3x.getTarget() == var2 || var3x.getTarget() == var0 : true;
         }
      }).stream().min(Comparator.comparingDouble(var1x -> var1x.distanceToSqr(var2))).orElse(null);
      if (var7 != null) {
         var0.setTarget(var7);
         return true;
      } else {
         return false;
      }
   }

   public record AimSnapshot(BlockPos hitPos, Direction hitFace, String blockName, int distanceMeters, Direction lookDir, float lookPitch) {
   }
}

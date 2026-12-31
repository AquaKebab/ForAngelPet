package com.boryaaddon.ai;

import com.boryaaddon.network.BoryaPetNetwork;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.world.Container;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;

public final class BoryaAfkAnimHelper {
   private static final Random RNG = new Random();
   private static final Map<UUID, BoryaAfkAnimHelper.AfkState> STATES = new ConcurrentHashMap<>();
   private static final int DUR_SWORD_TRAIN = 96;
   private static final int DUR_CAT_STRETCH = 72;
   private static final int DUR_PAW_GROOM = 76;
   private static final int DUR_LOOK_AROUND = 72;

   private BoryaAfkAnimHelper() {
   }

   public static void clearAll() {
      STATES.clear();
   }

   public static boolean isPlayingAfkAnim(BoryaEntity var0) {
      if (var0 == null) {
         return false;
      }

      BoryaAfkAnimHelper.AfkState var1 = STATES.get(var0.getUUID());
      return var1 != null && var1.activeEmoteId != 0;
   }

   public static void cancel(BoryaEntity var0) {
      if (var0 != null) {
         BoryaAfkAnimHelper.AfkState var1 = STATES.get(var0.getUUID());
         if (var1 != null && var1.activeEmoteId != 0) {
            restoreSwappedSword(var0, var1);
            var1.activeEmoteId = 0;
            var1.stillTicks = 0;
            if (var0.level() instanceof ServerLevel var2) {
               BoryaPetNetwork.broadcastEmote(var2, var0.getId(), 0, 0);
            }
         }
      }
   }

   public static boolean tryHandleChat(BoryaEntity var0, ServerLevel var1, ServerPlayer var2, String var3) {
      if (var0 != null && var1 != null && var2 != null && var3 != null) {
         boolean var4 = var3.contains("тренировк")
            || var3.contains("потренируй")
            || var3.contains("помаши мечом")
            || var3.contains("покажи прием")
            || var3.contains("покажи приём")
            || var3.contains("покрути меч");
         if (!var4) {
            return false;
         }

         if (!var0.погиб() && !var0.вОбмороке() && !var0.isSleeping() && !var0.isPassenger() && var0.getTarget() == null) {
            if (var0.onGround()
               && !var0.isInWater()
               && !var0.isInLava()
               && !var0.isOnFire()
               && !var0.isFreezing()
               && var0.hurtTime <= 0
               && !var0.isUsingItem()
               && !var0.isFallFlying()
               && !AddonBoryaState.of(var0).holdingVisualProp
               && !AddonBoryaState.hasAnyOrder(var0)
               && (var0.tasks() == null || var0.tasks().current() == null)
               && !BoryaPetHelper.isAnyPetSessionActive(var0)
               && !BoryaFriendAnimHelper.isActive(var0)
               && !CoreBugFixHooks.isPhase8ExclusiveActive(var0)) {
               BoryaAfkAnimHelper.AfkState var5 = STATES.computeIfAbsent(var0.getUUID(), var0x -> new BoryaAfkAnimHelper.AfkState());
               if (var5.activeEmoteId != 0) {
                  cancel(var0);
               }

               if (!hasSwordAvailable(var0)) {
                  AddonSpeech.speakExact(
                     var0, "А меча-то у меня нет! Дай меч в лапы или в мешок, и я сразу покажу крутую тренировку!", "вопрос", 8, null, var2.getEyePosition()
                  );
                  return true;
               } else {
                  var0.stop();
                  var0.getNavigation().stop();
                  startAfkAnimation(var0, var1, var5, 17, var1.getGameTime(), true);
                  return true;
               }
            } else {
               AddonSpeech.speakExact(var0, "Давай сначала встану на ровную землю и освобожу лапы!", "вопрос", 8, null, var2.getEyePosition());
               return true;
            }
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   public static void tick(BoryaEntity var0, ServerLevel var1) {
      if (var0 != null && var1 != null) {
         BoryaAfkAnimHelper.AfkState var2 = STATES.computeIfAbsent(var0.getUUID(), var0x -> new BoryaAfkAnimHelper.AfkState());
         long var3 = var1.getGameTime();
         boolean var5 = isEligibleForAfk(var0);
         if (var2.activeEmoteId != 0) {
            if (var5 && !hasMovedSinceLast(var0, var2, 0.09) && !var0.swinging) {
               int var7 = (int)(var3 - var2.animStartTick);
               if (var7 >= var2.animDurationTicks) {
                  restoreSwappedSword(var0, var2);
                  var2.activeEmoteId = 0;
                  var2.stillTicks = 0;
                  var2.nextAllowedTick = var3 + 440L + RNG.nextInt(360);
                  updatePos(var0, var2);
               } else {
                  tickActiveVfx(var0, var1, var2.activeEmoteId, var7);
               }
            } else {
               cancel(var0);
               var2.nextAllowedTick = var3 + 200L;
               updatePos(var0, var2);
            }
         } else if (!var5) {
            var2.stillTicks = 0;
            updatePos(var0, var2);
         } else if (!var2.posInit) {
            updatePos(var0, var2);
            var2.nextAllowedTick = var3 + 300L + RNG.nextInt(200);
         } else if (hasMovedSinceLast(var0, var2, 0.08)) {
            var2.stillTicks = 0;
            updatePos(var0, var2);
         } else {
            var2.stillTicks++;
            if (var2.stillTicks >= 360 && var3 >= var2.nextAllowedTick) {
               if (var3 >= var2.nextScanCheckTick) {
                  var2.nextScanCheckTick = var3 + 10L;
                  if (!hasPlayerWatchingNearby(var1, var0, 24.0)) {
                     var2.stillTicks = 260;
                  } else {
                     int var6 = pickAfkEmote(var0, var2);
                     startAfkAnimation(var0, var1, var2, var6, var3, false);
                  }
               }
            }
         }
      }
   }

   private static boolean isEligibleForAfk(BoryaEntity var0) {
      if (!var0.isAlive() || var0.isRemoved() || var0.погиб() || var0.вОбмороке()) {
         return false;
      } else if (var0.isSleeping() || var0.isPassenger() || !var0.onGround()) {
         return false;
      } else if (var0.isInWater() || var0.isInLava() || var0.isOnFire() || var0.isFreezing()) {
         return false;
      } else if (var0.getTarget() != null || var0.hurtTime > 0 || var0.isUsingItem()) {
         return false;
      } else if (var0.getNavigation().isInProgress()) {
         return false;
      } else {
         return CoreBugFixHooks.isPhase8ExclusiveActive(var0)
               || BoryaPetHelper.isAnyPetSessionActive(var0)
               || BoryaFriendAnimHelper.isActive(var0)
               || BoryaSocialChatHelper.isInConversation(var0)
               || BoryaCoopSocialHelper.isCoopActivityActive(var0)
               || BoryaPortalAndSleepHelper.isSleepActive(var0)
               || BoryaSocialPlayHelper.isActive(var0)
               || AddonBoryaState.of(var0).holdingVisualProp
               || AddonBoryaState.hasAnyOrder(var0)
               || BoryaOrderController.isExclusiveAddonMovementActive(var0)
            ? false
            : var0.tasks() == null || var0.tasks().current() == null;
      }
   }

   private static boolean hasPlayerWatchingNearby(ServerLevel var0, BoryaEntity var1, double var2) {
      double var4 = var2 * var2;

      for (Player var7 : var0.players()) {
         if (var7 != null && var7.isAlive() && !var7.isSpectator() && var7.distanceToSqr(var1) <= var4) {
            return true;
         }
      }

      return false;
   }

   private static boolean hasMovedSinceLast(BoryaEntity var0, BoryaAfkAnimHelper.AfkState var1, double var2) {
      double var4 = var0.getX() - var1.lastX;
      double var6 = var0.getY() - var1.lastY;
      double var8 = var0.getZ() - var1.lastZ;
      return var4 * var4 + var6 * var6 + var8 * var8 > var2 * var2;
   }

   private static void updatePos(BoryaEntity var0, BoryaAfkAnimHelper.AfkState var1) {
      var1.lastX = var0.getX();
      var1.lastY = var0.getY();
      var1.lastZ = var0.getZ();
      var1.posInit = true;
   }

   private static boolean hasSwordAvailable(BoryaEntity var0) {
      return var0.getMainHandItem().getItem() instanceof SwordItem ? true : findBestSwordSlotInBag(var0) >= 0;
   }

   private static int findBestSwordSlotInBag(BoryaEntity var0) {
      try {
         Container var1 = var0.bag();
         if (var1 == null) {
            return -1;
         }

         int var2 = -1;
         float var3 = -1.0F;

         for (int var4 = 0; var4 < var1.getContainerSize(); var4++) {
            ItemStack var5 = var1.getItem(var4);
            if (!var5.isEmpty() && var5.getItem() instanceof SwordItem var6) {
               float var9 = var6.getTier().getAttackDamageBonus();
               if (var9 > var3) {
                  var3 = var9;
                  var2 = var4;
               }
            }
         }

         return var2;
      } catch (Throwable var8) {
         return -1;
      }
   }

   private static int pickAfkEmote(BoryaEntity var0, BoryaAfkAnimHelper.AfkState var1) {
      boolean var2 = hasSwordAvailable(var0);
      if (var2 && var1.lastEmoteId != 17 && RNG.nextInt(100) < 58) {
         return 17;
      }

      int[] var3 = var2 ? new int[]{17, 18, 19, 20} : new int[]{18, 19, 20};

      for (int var4 = 0; var4 < 5; var4++) {
         int var5 = var3[RNG.nextInt(var3.length)];
         if (var5 != var1.lastEmoteId) {
            return var5;
         }
      }

      return var3[0];
   }

   private static void startAfkAnimation(BoryaEntity var0, ServerLevel var1, BoryaAfkAnimHelper.AfkState var2, int var3, long var4, boolean var6) {
      var2.swappedBagSlot = -1;
      byte var7;
      switch (var3) {
         case 17:
            var7 = 96;
            if (!(var0.getMainHandItem().getItem() instanceof SwordItem)) {
               int var8 = findBestSwordSlotInBag(var0);
               if (var8 < 0) {
                  var3 = 18;
                  var7 = 72;
               } else {
                  Container var9 = var0.bag();
                  int var10 = AddonBoryaState.mainBagLimit(var9);
                  ItemStack var11 = var9.getItem(var8).copy();
                  ItemStack var12 = var0.getMainHandItem().copy();
                  if (var8 >= var10 && !var12.isEmpty() && !var9.canPlaceItem(var8, var12)) {
                     int var13 = -1;

                     for (int var14 = 0; var14 < var10; var14++) {
                        if (var9.getItem(var14).isEmpty() && var9.canPlaceItem(var14, var12)) {
                           var13 = var14;
                           break;
                        }
                     }

                     if (var13 >= 0) {
                        var9.setItem(var8, ItemStack.EMPTY);
                        var9.setItem(var13, var12);
                        var0.setItemSlot(EquipmentSlot.MAINHAND, var11);
                        var9.setChanged();
                        var2.swappedBagSlot = var13;
                     } else {
                        var3 = 18;
                        var7 = 72;
                     }
                  } else {
                     var9.setItem(var8, var12);
                     var0.setItemSlot(EquipmentSlot.MAINHAND, var11);
                     var9.setChanged();
                     var2.swappedBagSlot = var8;
                  }
               }
            }
            break;
         case 18:
         default:
            var3 = 18;
            var7 = 72;
            break;
         case 19:
            var7 = 76;
            break;
         case 20:
            var7 = 72;
      }

      var2.activeEmoteId = var3;
      var2.lastEmoteId = var3;
      var2.animStartTick = var4;
      var2.animDurationTicks = var7;
      var2.stillTicks = 0;
      updatePos(var0, var2);
      var0.yBodyRot = var0.getYHeadRot();
      var0.yBodyRotO = var0.yBodyRot;
      BoryaPetNetwork.broadcastEmote(var1, var0.getId(), var3, var7);
      if (var3 == 17) {
         BoryaReactionAnimHelper.playEyeTrickSilent(var0, 17, 4.4F);
         if (var6) {
            AddonSpeech.speakExact(var0, "Смотри, оттачиваю мастерство меча! Вжик-вжик!", "радость", 17, null, null);
         }
      } else if (var3 == 18) {
         BoryaReactionAnimHelper.playEyeTrickSilent(var0, 7, 3.2F);
      } else if (var3 == 19) {
         BoryaReactionAnimHelper.playEyeTrickSilent(var0, 4, 3.4F);
      } else {
         BoryaReactionAnimHelper.playEyeTrickSilent(var0, 3, 3.2F);
      }
   }

   private static void restoreSwappedSword(BoryaEntity var0, BoryaAfkAnimHelper.AfkState var1) {
      if (var1.swappedBagSlot >= 0) {
         int var2 = var1.swappedBagSlot;
         var1.swappedBagSlot = -1;

         try {
            Container var3 = var0.bag();
            if (var3 == null || var2 >= var3.getContainerSize()) {
               return;
            }

            ItemStack var4 = var0.getMainHandItem();
            if (!(var4.getItem() instanceof SwordItem)) {
               return;
            }

            ItemStack var5 = var3.getItem(var2).copy();
            var3.setItem(var2, var4.copy());
            var3.setChanged();
            var0.setItemSlot(EquipmentSlot.MAINHAND, var5);
         } catch (Throwable var6) {
         }
      }
   }

   private static void tickActiveVfx(BoryaEntity var0, ServerLevel var1, int var2, int var3) {
      if (var2 == 17) {
         if (var3 == 23 || var3 == 44) {
            float var15 = var0.yBodyRot * (float) (Math.PI / 180.0);
            double var16 = -Mth.sin(var15);
            double var17 = Mth.cos(var15);
            double var18 = var0.getX() + var16 * 1.15;
            double var19 = var0.getY() + 1.05;
            double var20 = var0.getZ() + var17 * 1.15;
            var1.sendParticles(ParticleTypes.SWEEP_ATTACK, var18, var19, var20, 1, 0.0, 0.0, 0.0, 0.0);
            var1.playSound(null, var0.blockPosition(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.NEUTRAL, 0.42F, var3 == 23 ? 1.14F : 1.28F);
         } else if (var3 == 67) {
            float var4 = var0.yBodyRot * (float) (Math.PI / 180.0);
            double var5 = -Mth.sin(var4);
            double var7 = Mth.cos(var4);
            double var9 = var0.getX() + var5 * 1.25;
            double var11 = var0.getY() + 0.95;
            double var13 = var0.getZ() + var7 * 1.25;
            var1.sendParticles(ParticleTypes.CRIT, var9, var11, var13, 6, 0.22, 0.18, 0.22, 0.06);
            var1.playSound(null, var0.blockPosition(), SoundEvents.PLAYER_ATTACK_CRIT, SoundSource.NEUTRAL, 0.45F, 1.12F);
         }
      } else if (var2 == 18 && var3 == 30) {
         var1.playSound(null, var0.blockPosition(), SoundEvents.CAT_PURR, SoundSource.NEUTRAL, 0.42F, 1.05F);
      } else if (var2 == 19 && var3 == 24) {
         var1.playSound(null, var0.blockPosition(), SoundEvents.CAT_PURR, SoundSource.NEUTRAL, 0.32F, 1.16F);
      }
   }

   private static final class AfkState {
      double lastX;
      double lastY;
      double lastZ;
      boolean posInit;
      int stillTicks;
      long nextAllowedTick;
      long nextScanCheckTick;
      int lastEmoteId = 0;
      int activeEmoteId = 0;
      long animStartTick;
      int animDurationTicks;
      int swappedBagSlot = -1;
   }
}

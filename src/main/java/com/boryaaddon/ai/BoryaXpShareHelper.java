package com.boryaaddon.ai;

import com.boryaaddon.skills.AddonSkill;
import com.boryaaddon.skills.AddonSkillsData;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.core.registries.BuiltInRegistries;

public final class BoryaXpShareHelper {
   private static final String TAG_PREFIX = "borya_xp:";
   private static final int MAX_STORED_XP = 50000;
   private static final Random RNG = new Random();
   private static final Map<UUID, Integer> STORED_XP = new ConcurrentHashMap<>();
   private static final Map<UUID, Float> FRACTIONAL_XP = new ConcurrentHashMap<>();
   private static final Map<UUID, BoryaXpShareHelper.XpDeliveryOrder> DELIVERIES = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> IGNORED_ORBS = new ConcurrentHashMap<>();

   private BoryaXpShareHelper() {
   }

   public static void clearAll() {
      STORED_XP.clear();
      FRACTIONAL_XP.clear();
      DELIVERIES.clear();
      IGNORED_ORBS.clear();
   }

   public static boolean hasXpShareSkill() {
      try {
         return AddonSkillsData.has(AddonSkill.FRIEND_XP_SHARE);
      } catch (Throwable var1) {
         return false;
      }
   }

   public static boolean isDeliveringXp(BoryaEntity var0) {
      return var0 != null && DELIVERIES.containsKey(var0.getUUID());
   }

   public static void cancelXpDelivery(BoryaEntity var0) {
      if (var0 != null) {
         DELIVERIES.remove(var0.getUUID());
      }
   }

   public static Vec3 getXpDeliveryTarget(BoryaEntity var0, ServerLevel var1) {
      if (var0 != null && var1 != null) {
         BoryaXpShareHelper.XpDeliveryOrder var2 = DELIVERIES.get(var0.getUUID());
         if (var2 != null && var2.playerUuid != null) {
            Entity var3 = var1.getEntity(var2.playerUuid);
            return var3 != null && var3.isAlive() ? var3.position() : null;
         } else {
            return null;
         }
      } else {
         return null;
      }
   }

   public static int getStoredXp(BoryaEntity var0) {
      if (var0 == null) {
         return 0;
      }

      UUID var1 = var0.getUUID();
      Integer var2 = STORED_XP.get(var1);
      if (var2 != null) {
         return var2;
      }

      int var3 = readTagXp(var0);
      STORED_XP.put(var1, var3);
      return var3;
   }

   private static void setStoredXp(BoryaEntity var0, int var1) {
      if (var0 != null) {
         int var2 = Math.max(0, Math.min(50000, var1));
         STORED_XP.put(var0.getUUID(), var2);
         writeTagXp(var0, var2);
      }
   }

   private static void addRawXp(BoryaEntity var0, int var1) {
      if (var0 != null && var1 > 0 && hasXpShareSkill()) {
         int var2 = getStoredXp(var0);
         if (var2 < 50000) {
            setStoredXp(var0, var2 + var1);
         }
      }
   }

   private static void addFractionalXp(BoryaEntity var0, float var1) {
      if (var0 != null && !(var1 <= 0.0F) && hasXpShareSkill()) {
         UUID var2 = var0.getUUID();
         float var3 = FRACTIONAL_XP.getOrDefault(var2, 0.0F) + var1;
         int var4 = (int)Math.floor(var3);
         FRACTIONAL_XP.put(var2, var3 - var4);
         if (var4 > 0) {
            addRawXp(var0, var4);
         }
      }
   }

   private static int readTagXp(BoryaEntity var0) {
      try {
         for (String var2 : var0.getTags()) {
            if (var2 != null && var2.startsWith("borya_xp:")) {
               return Math.max(0, Math.min(50000, Integer.parseInt(var2.substring("borya_xp:".length()))));
            }
         }
      } catch (Throwable var3) {
      }

      return 0;
   }

   private static void writeTagXp(BoryaEntity var0, int var1) {
      try {
         ArrayList var2 = new ArrayList();

         for (String var4 : var0.getTags()) {
            if (var4 != null && var4.startsWith("borya_xp:")) {
               var2.add(var4);
            }
         }

         for (String var7 : var2) {
            var0.removeTag(var7);
         }

         if (var1 > 0) {
            var0.addTag("borya_xp:" + var1);
         }
      } catch (Throwable var5) {
      }
   }

   public static int totalXpForLevel(int var0) {
      if (var0 <= 0) {
         return 0;
      } else if (var0 <= 16) {
         return var0 * var0 + 6 * var0;
      } else {
         return var0 <= 31 ? (int)Math.round(2.5 * var0 * var0 - 40.5 * var0 + 360.0) : (int)Math.round(4.5 * var0 * var0 - 162.5 * var0 + 2220.0);
      }
   }

   public static int xpToLevelFromZero(int var0) {
      if (var0 <= 0) {
         return 0;
      }

      int var1 = 0;

      while (totalXpForLevel(var1 + 1) <= var0 && var1 < 200) {
         var1++;
      }

      return var1;
   }

   public static void onBoryaKilledMob(BoryaEntity var0, ServerLevel var1, LivingEntity var2) {
      if (var0 != null && var1 != null && var2 != null && hasXpShareSkill()) {
         Identifier var3 = BuiltInRegistries.ENTITY_TYPE.getKey(var2.getType());
         String var4 = var3 != null ? var3.getPath() : "";
         int var5;
         if (var4.equals("blaze") || var4.equals("guardian") || var4.equals("elder_guardian") || var4.equals("evoker") || var4.equals("piglin_brute")) {
            var5 = 10;
         } else if (var4.equals("ravager") || var4.equals("warden")) {
            var5 = 20;
         } else if (var4.equals("ender_dragon") || var4.equals("wither")) {
            var5 = 50;
         } else if (var2 instanceof Monster) {
            var5 = 5;
         } else if (var2 instanceof Animal) {
            var5 = 1 + RNG.nextInt(3);
         } else {
            var5 = 2;
         }

         addRawXp(var0, var5);
         var1.sendParticles(ParticleTypes.HAPPY_VILLAGER, var0.getX(), var0.getY() + 1.25, var0.getZ(), 2, 0.2, 0.2, 0.2, 0.02);
      }
   }

   public static void onBoryaMinedBlock(BoryaEntity var0, ServerLevel var1, BlockPos var2, BlockState var3) {
      if (var0 != null && var1 != null && var3 != null && hasXpShareSkill()) {
         Identifier var4 = BuiltInRegistries.BLOCK.getKey(var3.getBlock());
         String var5 = var4 != null ? var4.getPath() : "";
         int var6 = 0;
         if (var5.equals("coal_ore") || var5.equals("deepslate_coal_ore")) {
            var6 = RNG.nextInt(3);
         } else if (var5.equals("diamond_ore") || var5.equals("deepslate_diamond_ore") || var5.equals("emerald_ore") || var5.equals("deepslate_emerald_ore")) {
            var6 = 3 + RNG.nextInt(5);
         } else if (var5.equals("lapis_ore") || var5.equals("deepslate_lapis_ore") || var5.equals("nether_quartz_ore")) {
            var6 = 2 + RNG.nextInt(4);
         } else if (var5.equals("redstone_ore") || var5.equals("deepslate_redstone_ore")) {
            var6 = 1 + RNG.nextInt(5);
         } else if (var5.equals("nether_gold_ore")) {
            var6 = RNG.nextInt(2);
         } else if (var5.equals("spawner")) {
            var6 = 15 + RNG.nextInt(29);
         } else if (var5.equals("sculk") || var5.equals("sculk_catalyst") || var5.equals("sculk_sensor") || var5.equals("sculk_shrieker")) {
            var6 = var5.equals("sculk") ? 1 : 5;
         }

         if (var6 > 0) {
            addRawXp(var0, var6);
         }
      }
   }

   public static void onBoryaCollectedSmeltOutput(BoryaEntity var0, ItemStack var1, int var2) {
      if (var0 != null && var1 != null && !var1.isEmpty() && var2 > 0 && hasXpShareSkill()) {
         Identifier var3 = BuiltInRegistries.ITEM.getKey(var1.getItem());
         String var4 = var3 != null ? var3.getPath() : "";
         float var5;
         if (var4.equals("netherite_scrap")) {
            var5 = 2.0F;
         } else if (var4.equals("gold_ingot")) {
            var5 = 1.0F;
         } else if (var4.equals("iron_ingot") || var4.equals("copper_ingot")) {
            var5 = 0.7F;
         } else if (BoryaSmeltHelper.isCookedFood(var1)) {
            var5 = 0.35F;
         } else {
            var5 = 0.2F;
         }

         addFractionalXp(var0, var5 * var2);
      }
   }

   public static void reportStoredXp(BoryaEntity var0, ServerPlayer var1) {
      if (!BoryaCombatHelper.isIncapacitated(var0)) {
         Vec3 var2 = var1 != null ? var1.getEyePosition() : null;
         if (!hasXpShareSkill()) {
            AddonSpeech.speakExact(
               var0, "Я пока не умею собирать опыт! Открой навык «Хранитель опыта» на 5 уровне ветки «Дружба» (K)!", "вопрос", 8, null, var2
            );
         } else {
            int var3 = getStoredXp(var0);
            if (var3 <= 0) {
               AddonSpeech.speakExact(
                  var0, "Опыта у меня пока 0 — как поохотимся, покопаем руду или поплавим в печке, сразу накоплю для тебя!", "спокойно", 3, null, var2
               );
            } else {
               int var4 = xpToLevelFromZero(var3);
               String var5 = var4 > 0
                  ? "Я накопил " + var3 + " ед. опыта (это ~" + var4 + " ур. с нуля)! Напиши «дай опыт» или нажми в R — подбегу и скину!"
                  : "Я пока накопил " + var3 + " ед. опыта! Напиши «дай опыт» или нажми в R — сразу скину!";
               AddonSpeech.speakExact(var0, var5, "радость", 4, null, var2);
            }
         }
      }
   }

   public static void requestDropXp(BoryaEntity var0, ServerLevel var1, ServerPlayer var2) {
      if (!BoryaCombatHelper.isUnavailable(var0) && var1 != null && var2 != null) {
         PortalAndDimensionHelper.facePointSmoothly(var0, var2.getEyePosition());
         if (!hasXpShareSkill()) {
            AddonSpeech.speakExact(
               var0, "Я пока не умею собирать и сбрасывать опыт! Прокачай «Хранитель опыта» (5 ур. ветки «Дружба», K)!", "вопрос", 8, null, var2.getEyePosition()
            );
         } else {
            int var3 = getStoredXp(var0);
            if (var3 <= 0) {
               AddonSpeech.speakExact(
                  var0,
                  "У меня пока нет накопленного опыта — поохотимся, покопаем руду или поплавим в печке, и я сразу соберу!",
                  "вопрос",
                  8,
                  null,
                  var2.getEyePosition()
               );
            } else if (var0.distanceToSqr(var2) <= 10.889999999999999) {
               releaseXpOrbsNow(var0, var1, var2);
            } else {
               BoryaPingHelper.cancelPingOrder(var0);
               BoryaSmeltHelper.cancelSmelt(var0);
               BoryaSmeltHelper.cancelFoodDelivery(var0);
               CoopHuntHelper.cancelHunt(var0);
               AddonBoryaState.stopOrder(var0);
               GhastAndCommandFixes.clearComeHereSpot(var0);
               BoryaSmartBrain.setExplicitStayMode(var0, false);
               var0.stop();
               PortalAndDimensionHelper.interruptCompetingTasks(var0);
               BoryaXpShareHelper.XpDeliveryOrder var4 = new BoryaXpShareHelper.XpDeliveryOrder();
               var4.playerUuid = var2.getUUID();
               var4.untilTick = var1.getGameTime() + 260L;
               DELIVERIES.put(var0.getUUID(), var4);
               var0.getNavigation().moveTo(var2, 1.06);
               AddonSpeech.speakExact(var0, "Уже бегу! Несу тебе весь накопленный опыт!", "радость", 9, null, var2.getEyePosition());
            }
         }
      }
   }

   public static void tick(BoryaEntity var0, ServerLevel var1, long var2) {
      if (BoryaCombatHelper.isUnavailable(var0) || var1 == null) {
         cancelXpDelivery(var0);
      } else if (hasXpShareSkill()) {
         if (var2 % 100L == 0L && !IGNORED_ORBS.isEmpty()) {
            IGNORED_ORBS.entrySet().removeIf(var2x -> var2 > var2x.getValue());
         }

         BoryaXpShareHelper.XpDeliveryOrder var4 = DELIVERIES.get(var0.getUUID());
         if (var4 != null) {
            tickXpDelivery(var0, var1, var2, var4);
         } else {
            if (var2 % 8L == 0L && getStoredXp(var0) < 50000) {
               absorbNearbyUnclaimedOrbs(var0, var1, var2);
            }
         }
      }
   }

   private static void tickXpDelivery(BoryaEntity var0, ServerLevel var1, long var2, BoryaXpShareHelper.XpDeliveryOrder var4) {
      if (var2 <= var4.untilTick && var4.playerUuid != null) {
         if (var1.getEntity(var4.playerUuid) instanceof ServerPlayer var6 && var6.isAlive() && !(var0.distanceToSqr(var6) > 1296.0)) {
            if (var0.isPassenger()) {
               var0.stopRiding();
            }

            PortalAndDimensionHelper.facePointSmoothly(var0, var6.getEyePosition());
            if (var0.distanceToSqr(var6) <= 10.889999999999999) {
               var0.stop();
               var0.getNavigation().stop();
               DELIVERIES.remove(var0.getUUID());
               releaseXpOrbsNow(var0, var1, var6);
            } else {
               if (var0.getNavigation().isDone() || var2 % 14L == 0L) {
                  var0.getNavigation().moveTo(var6, 1.06);
               }
            }
         } else {
            DELIVERIES.remove(var0.getUUID());
         }
      } else {
         DELIVERIES.remove(var0.getUUID());
      }
   }

   private static void releaseXpOrbsNow(BoryaEntity var0, ServerLevel var1, ServerPlayer var2) {
      int var3 = getStoredXp(var0);
      if (var3 > 0) {
         int var4 = xpToLevelFromZero(var3);
         setStoredXp(var0, 0);
         int var5 = var3 < 30 ? 1 : (var3 < 120 ? 2 : 3);
         int var6 = var3 / var5;
         int var7 = var3 % var5;
         PortalAndDimensionHelper.facePointSmoothly(var0, var2.getEyePosition());
         BoryaSmartBrain.forceVisibleSwing(var0, var1, true);
         Vec3 var8 = var0.getEyePosition().add(0.0, -0.15, 0.0);
         Vec3 var9 = var2.position().add(0.0, 0.9, 0.0);
         Vec3 var10 = var9.subtract(var8);
         double var11 = Math.max(0.25, var10.length());
         long var13 = var1.getGameTime() + 240L;

         for (int var15 = 0; var15 < var5; var15++) {
            int var16 = var6 + (var15 < var7 ? 1 : 0);
            if (var16 > 0) {
               double var17 = (var15 - (var5 - 1) * 0.5) * 0.14;
               double var19 = (RNG.nextDouble() - 0.5) * 0.1;
               ExperienceOrb var21 = new ExperienceOrb(var1, var8.x + var17, var8.y, var8.z + var19, var16);
               double var22 = Math.min(0.28, 0.12 + var11 * 0.05);
               var21.setDeltaMovement(
                  new Vec3(var10.x / var11 * var22 + var17 * 0.25, 0.22 + var15 * 0.03, var10.z / var11 * var22 + var19 * 0.25)
               );
               IGNORED_ORBS.put(var21.getUUID(), var13);
               var1.addFreshEntity(var21);
            }
         }

         var1.playSound(null, var0.blockPosition(), SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 0.9F, 1.15F);
         var1.sendParticles(ParticleTypes.HAPPY_VILLAGER, var8.x, var8.y + 0.2, var8.z, 10, 0.35, 0.25, 0.35, 0.04);
         String var24 = var4 > 0
            ? "Лови весь мой накопленный опыт — " + var3 + " ед. (~" + var4 + " ур. с нуля)!"
            : "Лови накопленный опыт (" + var3 + " ед.)!";
         AddonSpeech.speakExact(var0, var24, "радость", 9, null, var2.getEyePosition());
      }
   }

   private static void absorbNearbyUnclaimedOrbs(BoryaEntity var0, ServerLevel var1, long var2) {
      List var4 = var1.getEntitiesOfClass(
         ExperienceOrb.class, var0.getBoundingBox().inflate(3.5), var0x -> var0x != null && var0x.isAlive() && var0x.getValue() > 0
      );
      if (!var4.isEmpty()) {
         int var5 = 0;

         for (ExperienceOrb var7 : var4) {
            Long var8 = IGNORED_ORBS.get(var7.getUUID());
            if (var8 == null || var2 > var8) {
               boolean var9 = false;

               for (ServerPlayer var11 : var1.players()) {
                  if (var11 != null && var11.isAlive() && !var11.isSpectator() && var11.distanceToSqr(var7) <= 7.839999999999999) {
                     var9 = true;
                     break;
                  }
               }

               if (!var9) {
                  int var12 = var7.getValue();
                  if (var12 > 0) {
                     var5 += var12;
                     var7.discard();
                  }
               }
            }
         }

         if (var5 > 0) {
            addRawXp(var0, var5);
            var1.playSound(null, var0.blockPosition(), SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 0.35F, 1.35F);
            var1.sendParticles(ParticleTypes.HAPPY_VILLAGER, var0.getX(), var0.getY() + 1.1, var0.getZ(), 3, 0.2, 0.2, 0.2, 0.02);
         }
      }
   }

   private static final class XpDeliveryOrder {
      UUID playerUuid;
      long untilTick;
   }
}

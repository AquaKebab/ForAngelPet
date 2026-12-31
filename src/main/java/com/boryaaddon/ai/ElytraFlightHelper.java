package com.boryaaddon.ai;

import com.boryaaddon.skills.AddonBranch;
import com.boryaaddon.skills.AddonSkill;
import com.boryaaddon.skills.AddonSkillsData;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.projectile.FireworkRocketEntity;
import net.minecraft.world.item.ElytraItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.phys.Vec3;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.component.Fireworks;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.server.MinecraftServer;

public final class ElytraFlightHelper {
   private static final Map<UUID, ElytraFlightHelper.FlightState> STATES = new ConcurrentHashMap<>();
   private static final Set<UUID> SEEN_FIREWORK_LAUNCH = ConcurrentHashMap.newKeySet();
   private static final Set<UUID> SEEN_FIREWORK_BLAST = ConcurrentHashMap.newKeySet();
   private static final Random RNG = new Random();
   private static final String[] FLIGHT_PHRASES = new String[]{
      "Я ЛЕТУЧИЙ КОТ!! Смотри, без лап лечу!!",
      "Уииии! Ветер в усах, хвост как руль, полный вперёд!",
      "Высоковато, главное вниз не смотреть, главное вниз не смотреть!",
      "Никогда не думал, что коты умеют летать быстрее фантомов!",
      "Фейерверк пошёл, турбо-кот выходит на сверхзвук!",
      "Посмотри на нас, два аса в небе! Только в гору не врежемся, ладно?",
      "Мяу-авиация на связи! Держусь рядом с твоим крылом!",
      "Хвост развевается как флаг! Мне нравится этот ветер!",
      "Эй, не гони так быстро, у меня усы назад заворачиваются!",
      "Полёт нормальный! Земля внизу кажется размером с миску молока!"
   };

   private ElytraFlightHelper() {
   }

   public static void clearAll() {
      STATES.clear();
      SEEN_FIREWORK_LAUNCH.clear();
      SEEN_FIREWORK_BLAST.clear();
   }

   public static void saveChestplateToNbt(BoryaEntity var0, CompoundTag var1) {
      if (var0 != null && var1 != null) {
         ElytraFlightHelper.FlightState var2 = STATES.get(var0.getUUID());
         if (var2 != null) {
            if (var2.holdingRocketOffhand) {
               restoreRocketOffhand(var0, var2);
            }

            if (var2.savedChestplate != null && !var2.savedChestplate.isEmpty()) {
               RegistryAccess var3 = var0.level().registryAccess();
               var1.put("BoryaAddonSavedChestplate", var2.savedChestplate.save(var3));
            }
         }
      }
   }

   public static void loadChestplateFromNbt(BoryaEntity var0, CompoundTag var1) {
      if (var0 != null && var1 != null && var1.contains("BoryaAddonSavedChestplate")) {
         RegistryAccess var2 = var0.level().registryAccess();
         ItemStack.parse(var2, var1.getCompoundOrEmpty("BoryaAddonSavedChestplate")).ifPresent(var1x -> {
            if (!var1x.isEmpty()) {
               ElytraFlightHelper.FlightState var2x = STATES.computeIfAbsent(var0.getUUID(), var0xx -> new ElytraFlightHelper.FlightState());
               var2x.savedChestplate = var1x;
            }
         });
      }
   }

   private static Item fireworkItem() {
      Item var0 = (Item)BuiltInRegistries.ITEM.get(Identifier.withDefaultNamespace("firework_rocket"));
      return var0 != null ? var0 : Items.FIREWORK_ROCKET;
   }

   public static boolean isElytraEnabled(BoryaEntity var0) {
      if (var0 == null) {
         return true;
      }

      ElytraFlightHelper.FlightState var1 = STATES.get(var0.getUUID());
      return var1 == null || var1.elytraEnabled;
   }

   public static boolean isFlying(BoryaEntity var0) {
      if (var0 == null) {
         return false;
      }

      ElytraFlightHelper.FlightState var1 = STATES.get(var0.getUUID());
      return var1 != null && var1.flying;
   }

   public static boolean isProtectedFromFlightDamage(BoryaEntity var0, long var1) {
      if (var0 == null) {
         return false;
      }

      ElytraFlightHelper.FlightState var3 = STATES.get(var0.getUUID());
      return var3 != null && (var3.flying || var1 <= var3.safeLandingUntilTick);
   }

   public static void forceLandIfFlying(BoryaEntity var0) {
      if (var0 != null) {
         ElytraFlightHelper.FlightState var1 = STATES.get(var0.getUUID());
         if (var1 != null && var1.flying && var0.level() instanceof ServerLevel var2) {
            var1.customTarget = null;
            var1.customTargetUntilTick = 0L;
            landCleanly(var0, var2, var1, var2.getGameTime());
         }
      }
   }

   public static boolean canLaunchWithElytra(BoryaEntity var0, ServerLevel var1) {
      if (var0 != null && var1 != null && var0.isAlive() && !var0.погиб() && !var0.вОбмороке() && !var0.isSleeping()) {
         ElytraFlightHelper.FlightState var2 = STATES.get(var0.getUUID());
         if (var2 == null || var2.elytraEnabled && var1.getGameTime() >= var2.takeoffBlockedUntilTick) {
            if (!hasOpenAirspaceForElytra(var1, var0.blockPosition())) {
               return false;
            }

            boolean var3 = AddonSkillsData.has(AddonSkill.END_ELYTRA_FLIGHT) || isUsableElytra(var0.getItemBySlot(EquipmentSlot.CHEST));
            return var3 && hasElytra(var0) && hasOrCanCraftFirework(var0, var1);
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   private static boolean hasCeilingClearance(ServerLevel var0, BlockPos var1, int var2) {
      if (var0 != null && var1 != null) {
         for (int var3 = 1; var3 <= var2; var3++) {
            BlockPos var4 = var1.above(var3);
            if (!var0.isLoaded(var4) || !var0.getBlockState(var4).getCollisionShape(var0, var4).isEmpty()) {
               return false;
            }
         }

         return true;
      } else {
         return false;
      }
   }

   private static boolean hasOpenAirspaceForElytra(ServerLevel var0, BlockPos var1) {
      if (var0 != null && var1 != null) {
         if (!hasCeilingClearance(var0, var1, 5)) {
            return false;
         }

         int var2 = 0;
         int[][] var3 = new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}};

         for (int[] var7 : var3) {
            boolean var8 = false;

            for (int var9 = 1; var9 <= 3; var9++) {
               BlockPos var10 = var1.offset(var7[0] * var9, 1, var7[1] * var9);
               BlockPos var11 = var1.offset(var7[0] * var9, 2, var7[1] * var9);
               if (!var0.getBlockState(var10).getCollisionShape(var0, var10).isEmpty() || !var0.getBlockState(var11).getCollisionShape(var0, var11).isEmpty()) {
                  var8 = true;
                  break;
               }
            }

            if (var8) {
               var2++;
            }
         }

         if (var2 >= 3 && !hasCeilingClearance(var0, var1, 10)) {
            return false;
         }

         int var12 = 0;

         for (int[] var16 : var3) {
            if (hasCeilingClearance(var0, var1.offset(var16[0], 0, var16[1]), 4)) {
               var12++;
            }
         }

         return var12 >= 2;
      } else {
         return false;
      }
   }

   public static boolean isTargetFlightActive(BoryaEntity var0) {
      if (var0 == null) {
         return false;
      }

      ElytraFlightHelper.FlightState var1 = STATES.get(var0.getUUID());
      return var1 != null && var1.flying && var1.customTarget != null;
   }

   public static boolean startTargetFlight(BoryaEntity var0, ServerLevel var1, Vec3 var2, long var3) {
      if (var0 != null && var1 != null && var2 != null && canLaunchWithElytra(var0, var1)) {
         ElytraFlightHelper.FlightState var5 = STATES.computeIfAbsent(var0.getUUID(), var0x -> new ElytraFlightHelper.FlightState());
         var5.customTarget = var2;
         var5.customTargetUntilTick = var3 + 260L;
         if (!var5.flying && !startFlight(var0, var1, null, var5, var3, true, var2)) {
            var5.customTarget = null;
            var5.customTargetUntilTick = 0L;
            return false;
         } else {
            var5.landing = false;
            return true;
         }
      } else {
         return false;
      }
   }

   public static void updateTargetFlight(BoryaEntity var0, Vec3 var1, long var2) {
      if (var0 != null && var1 != null) {
         ElytraFlightHelper.FlightState var4 = STATES.get(var0.getUUID());
         if (var4 != null && var4.flying && var4.customTarget != null) {
            var4.customTarget = var1;
            if (var4.customTargetUntilTick < var2 + 60L) {
               var4.customTargetUntilTick = var2 + 60L;
            }
         }
      }
   }

   public static void stopTargetFlight(BoryaEntity var0, ServerLevel var1, long var2) {
      if (var0 != null && var1 != null) {
         ElytraFlightHelper.FlightState var4 = STATES.get(var0.getUUID());
         if (var4 != null) {
            var4.customTarget = null;
            var4.customTargetUntilTick = 0L;
            if (var4.flying) {
               landCleanly(var0, var1, var4, var2);
            }
         }
      }
   }

   public static void dropSavedChestplateOnDeath(BoryaEntity var0, ServerLevel var1) {
      if (var0 != null && var1 != null) {
         ElytraFlightHelper.FlightState var2 = STATES.remove(var0.getUUID());
         if (var2 != null) {
            restoreRocketOffhand(var0, var2);
            var2.flying = false;
            var2.landing = false;
            var2.customTarget = null;
            setFallFlyingState(var0, false);
            var0.setNoGravity(false);
            if (var2.savedChestplate != null && !var2.savedChestplate.isEmpty()) {
               var1.addFreshEntity(new ItemEntity(var1, var0.getX(), var0.getY() + 0.3, var0.getZ(), var2.savedChestplate.copy()));
               var2.savedChestplate = ItemStack.EMPTY;
            }
         } else {
            setFallFlyingState(var0, false);
            var0.setNoGravity(false);
         }
      }
   }

   public static boolean toggleElytraEnabled(BoryaEntity var0, ServerLevel var1, ServerPlayer var2) {
      if (var0 == null || var1 == null) {
         return false;
      } else if (!AddonSkillsData.has(AddonSkill.END_ELYTRA_FLIGHT)) {
         AddonSpeech.speakExact(
            var0, "Открой навык «Крылатый кот» в ветке Энд, тогда смогу летать на элитрах!", "вопрос", 6, null, var2 != null ? var2.getEyePosition() : null
         );
         return true;
      } else {
         ElytraFlightHelper.FlightState var3 = STATES.computeIfAbsent(var0.getUUID(), var0x -> new ElytraFlightHelper.FlightState());
         return setElytraEnabled(var0, var1, var2, var3, !var3.elytraEnabled, false);
      }
   }

   private static boolean setElytraEnabled(BoryaEntity var0, ServerLevel var1, ServerPlayer var2, ElytraFlightHelper.FlightState var3, boolean var4, boolean var5) {
      var3.elytraEnabled = var4;
      Vec3 var6 = var2 != null ? var2.getEyePosition() : null;
      if (!var4) {
         if (var3.flying) {
            landCleanly(var0, var1, var3, var1.getGameTime());
         } else {
            restoreChestplate(var0, var1, var3, var2);
         }

         AddonSpeech.speakExact(var0, "Хорошо, элитры выключил, хожу пешком на своих четырёх!", "спокойно", 3, null, var6);
         return true;
      } else {
         if (!hasElytra(var0)) {
            AddonSpeech.speakExact(var0, "Элитры включил! Положи мне их в мешок и сразу полетим!", "радость", 9, null, var6);
            return true;
         }

         if (var5) {
            equipElytraFromBag(var0, var3);
         }

         tryCraftFireworks(var0, var1, true);
         int var7 = countItem(var0, fireworkItem());
         if (var7 > 0) {
            AddonSpeech.speakExact(var0, "Элитры готовы! Фейерверков в запасе: " + var7 + " шт. Взлетай, я за тобой!", "радость", 9, null, var6);
         } else {
            AddonSpeech.speakExact(var0, "Элитры включил, но фейерверков нет! Подкинь ракет, чтобы я мог взлететь за тобой!", "вопрос", 6, null, var6);
         }

         return true;
      }
   }

   public static boolean tryHandleChat(BoryaEntity var0, ServerLevel var1, ServerPlayer var2, String var3) {
      if (var0 != null && var1 != null && var2 != null && var3 != null) {
         boolean var4 = var3.contains("фейерверк") || var3.contains("фейверк") || var3.contains("ракет");
         boolean var5 = var3.contains("элитр")
            || var3.contains("полетели")
            || var3.contains("лети за мной")
            || var3.contains("летим")
            || var3.contains("приземл");
         if (!var4 || !var3.contains("дай") && !var3.contains("поделись") && !var3.contains("скинь") && !var3.contains("крафт") && !var3.contains("сделай")) {
            if (!var5) {
               return false;
            }

            if (!AddonSkillsData.has(AddonSkill.END_ELYTRA_FLIGHT)) {
               AddonSpeech.speakExact(var0, "Открой навык «Крылатый кот» в ветке Энд, тогда смогу летать на элитрах!", "вопрос", 6, null, var2.getEyePosition());
               return true;
            }

            ElytraFlightHelper.FlightState var6 = STATES.computeIfAbsent(var0.getUUID(), var0x -> new ElytraFlightHelper.FlightState());
            boolean var7 = var3.contains("выкл")
               || var3.contains("сними")
               || var3.contains("хватит летать")
               || var3.contains("не летай")
               || var3.contains("приземл")
               || var3.contains("садись");
            boolean var8 = var3.contains("вкл")
               || var3.contains("надень")
               || var3.contains("оден")
               || var3.contains("полетели")
               || var3.contains("летим")
               || var3.contains("лети за мной");
            boolean var9 = var3.contains("надень") || var3.contains("оден");
            if (var7) {
               if (!var6.flying && !var6.elytraEnabled && !var0.getItemBySlot(EquipmentSlot.CHEST).is(Items.ELYTRA)) {
                  AddonSpeech.speakExact(var0, "Элитры уже выключены, хожу пешком!", "спокойно", 3, null, var2.getEyePosition());
                  return true;
               } else {
                  return setElytraEnabled(var0, var1, var2, var6, false, false);
               }
            } else {
               return var8 ? setElytraEnabled(var0, var1, var2, var6, true, var9) : toggleElytraEnabled(var0, var1, var2);
            }
         } else {
            return shareOrCraftFireworks(var0, var1, var2);
         }
      } else {
         return false;
      }
   }

   public static boolean shareOrCraftFireworks(BoryaEntity var0, ServerLevel var1, ServerPlayer var2) {
      if (var0 == null || var1 == null) {
         return false;
      }

      if (!AddonSkillsData.has(AddonSkill.END_ELYTRA_FLIGHT)) {
         AddonSpeech.speakExact(
            var0, "Для полётов и фейерверков нужен навык «Крылатый кот» в ветке Энд!", "вопрос", 6, null, var2 != null ? var2.getEyePosition() : null
         );
         return true;
      }

      int var3 = tryCraftFireworks(var0, var1, true);
      int var4 = countItem(var0, fireworkItem());
      if (var4 <= 0) {
         AddonSpeech.speakExact(
            var0,
            "У меня нет фейерверков, да и пороха с бумагой не нашлось. Подкинешь материалы?",
            "вопрос",
            6,
            null,
            var2 != null ? var2.getEyePosition() : null
         );
         return true;
      }

      if (var2 != null) {
         int var5 = Math.min(Math.max(1, var4 / 2), 8);
         if (takeItem(var0, fireworkItem(), var5)) {
            ItemStack var6 = new ItemStack(fireworkItem(), var5);
            if (!var2.getInventory().add(var6)) {
               ItemEntity var7 = new ItemEntity(var1, var2.getX(), var2.getY() + 0.5, var2.getZ(), var6);
               var1.addFreshEntity(var7);
            }

            var0.swing(InteractionHand.MAIN_HAND);
            String var8 = var3 > 0 ? " (ещё и свежих скрафтил!)" : "";
            AddonSpeech.speakExact(var0, "Держи " + var5 + " фейерверков" + var8 + "! Полетим вместе!", "радость", 9, null, var2.getEyePosition());
            return true;
         }
      }

      return true;
   }

   public static void tick(BoryaEntity var0, ServerLevel var1, long var2) {
      if (var0 != null && var1 != null && var0.isAlive() && !var0.погиб() && !var0.вОбмороке()) {
         ElytraFlightHelper.FlightState var4 = STATES.computeIfAbsent(var0.getUUID(), var0x -> new ElytraFlightHelper.FlightState());
         tickFirstFireworkReaction(var0, var1, var4, var2);
         if (AddonSkillsData.has(AddonSkill.END_ELYTRA_FLIGHT) && var4.elytraEnabled && !var4.flying) {
            ServerPlayer var5 = findNearestPlayer(var1, var0, 96.0);
            if (var2 >= var4.nextCraftCheckTick) {
               var4.nextCraftCheckTick = var2 + 240L;
               if (hasElytra(var0) && countItem(var0, fireworkItem()) < 6) {
                  int var6 = tryCraftFireworks(var0, var1, true);
                  if (var6 > 0 && !var0.неДоРазговоров()) {
                     AddonSpeech.speakExact(var0, "Скрафтил себе " + var6 + " фейерверков из бумаги и пороха, к полёту готов!", "радость", 9, null, null);
                  }
               }
            }

            if (var5 != null && var2 >= var4.nextShareTick && var0.distanceToSqr(var5) <= 36.0) {
               ItemStack var9 = var5.getItemBySlot(EquipmentSlot.CHEST);
               if (var9.is(Items.ELYTRA)) {
                  int var7 = countPlayerItem(var5, fireworkItem());
                  int var8 = countItem(var0, fireworkItem());
                  if (var7 <= 2 && var8 >= 8) {
                     var4.nextShareTick = var2 + 1200L;
                     shareOrCraftFireworks(var0, var1, var5);
                  }
               }
            }
         }
      }
   }

   public static void tickEveryTick(BoryaEntity var0, ServerLevel var1, long var2) {
      if (var0 != null && var1 != null) {
         ElytraFlightHelper.FlightState var4 = STATES.get(var0.getUUID());
         if (var4 != null && var4.holdingRocketOffhand && var2 >= var4.rocketPropUntilTick) {
            restoreRocketOffhand(var0, var4);
         }

         if ((var4 == null || !var4.flying) && (var0.isNoGravity() || var0.isFallFlying())) {
            var0.setNoGravity(false);
            setFallFlyingState(var0, false);
         }

         if (var0.isAlive() && !var0.погиб() && !var0.вОбмороке() && !var0.isSleeping() && !var0.isPassenger()) {
            boolean var5 = AddonSkillsData.has(AddonSkill.END_ELYTRA_FLIGHT);
            boolean var6 = isUsableElytra(var0.getItemBySlot(EquipmentSlot.CHEST));
            if (!var5 && !var6) {
               if (var4 != null && var4.flying) {
                  var4.customTarget = null;
                  landCleanly(var0, var1, var4, var2);
               }
            } else {
               if (var4 == null) {
                  var4 = STATES.computeIfAbsent(var0.getUUID(), var0x -> new ElytraFlightHelper.FlightState());
               }

               if (!var4.elytraEnabled) {
                  if (var4.flying) {
                     var4.customTarget = null;
                     landCleanly(var0, var1, var4, var2);
                  }
               } else if (PortalAndDimensionHelper.isEnteringPortal(var0)) {
                  if (var4.flying) {
                     var4.customTarget = null;
                     landCleanly(var0, var1, var4, var2);
                  }
               } else {
                  boolean var7 = hasElytra(var0);
                  if (!var7) {
                     if (var4.flying) {
                        var4.customTarget = null;
                        landCleanly(var0, var1, var4, var2);
                     }
                  } else if (var4.flying && var4.customTarget != null) {
                     tickTargetFlight(var0, var1, var4, var2);
                  } else if (!var5) {
                     boolean var16 = !var4.flying && !var0.onGround() && !var0.isInWater() && var0.fallDistance > 4.5F;
                     if (var16) {
                        startFlight(var0, var1, null, var4, var2, false, null);
                        tickSoloGlideToGround(var0, var1, var4, var2);
                     } else if (var4.flying) {
                        tickSoloGlideToGround(var0, var1, var4, var2);
                     }
                  } else {
                     ServerPlayer var8 = findNearestPlayer(var1, var0, 140.0);
                     Vec3 var9 = var8 != null ? getPlayerRealVelocity(var8, var4, var2) : Vec3.ZERO;
                     double var10 = Math.hypot(var9.x, var9.z);
                     boolean var12 = var8 != null && var8.isFallFlying();
                     boolean var13 = var8 != null
                        && var8.getAbilities().flying
                        && !var8.onGround()
                        && getClearanceAboveGround(var1, var8.getX(), var8.getY(), var8.getZ()) > 4.0
                        && (var10 > 0.16 || var0.distanceToSqr(var8) > 196.0);
                     boolean var14 = !var4.flying && !var0.onGround() && !var0.isInWater() && var0.fallDistance > 4.5F;
                     boolean var15 = var12 || var13;
                     if (var15) {
                        if (!var4.flying) {
                           if (BoryaFollowHelper.isStayMode(var0) || var0.isPassenger() || CoreBugFixHooks.isPhase8ExclusiveActive(var0)) {
                              return;
                           }

                           if (var2 < var4.takeoffBlockedUntilTick || !hasOpenAirspaceForElytra(var1, var0.blockPosition())) {
                              return;
                           }

                           if (!hasOrCanCraftFirework(var0, var1)) {
                              if (var2 >= var4.nextNoFwWarnTick
                                 && !var0.неДоРазговоров()
                                 && !var0.bubble().говорит()
                                 && var8 != null
                                 && var0.distanceToSqr(var8) <= 1600.0) {
                                 var4.nextNoFwWarnTick = var2 + 420L;
                                 AddonSpeech.speakExact(
                                    var0, "У меня нет фейерверков, не могу взлететь на элитрах! Поделись ракетами!", "вопрос", 6, null, var8.getEyePosition()
                                 );
                              }

                              return;
                           }

                           if (!startFlight(var0, var1, var8, var4, var2, true, null)) {
                              return;
                           }
                        }

                        if (var4.unpoweredGlide) {
                           if (!hasOrCanCraftFirework(var0, var1) || !useFireworkRocket(var0, var1, var4, var2)) {
                              if (!var4.landing) {
                                 var4.landing = true;
                                 var4.landingStartTick = var2;
                              }

                              tickLandingApproach(var0, var1, var8, var4, var2);
                              return;
                           }

                           var4.landing = false;
                           var4.unpoweredGlide = false;
                        }

                        var4.landing = false;
                        var4.playerGroundTicks = 0;
                        var4.landingStartTick = 0L;
                        if (var8 != null) {
                           tickCruiseFlight(var0, var1, var8, var4, var2);
                        } else {
                           tickSoloGlideToGround(var0, var1, var4, var2);
                        }
                     } else if (var14) {
                        startFlight(var0, var1, var8, var4, var2, false, null);
                        tickSoloGlideToGround(var0, var1, var4, var2);
                     } else {
                        if (var4.flying) {
                           var4.playerGroundTicks++;
                           if (var8 != null && var4.playerGroundTicks <= 4 && !var4.landing && !var4.unpoweredGlide) {
                              tickCruiseFlight(var0, var1, var8, var4, var2);
                              return;
                           }

                           if (!var4.landing) {
                              var4.landing = true;
                              var4.landingStartTick = var2;
                              var4.landingSpot = null;
                           }

                           tickLandingApproach(var0, var1, var8, var4, var2);
                        }
                     }
                  }
               }
            }
         } else {
            if (var4 != null && var4.flying) {
               var4.customTarget = null;
               landCleanly(var0, var1, var4, var2);
            }
         }
      }
   }

   private static boolean startFlight(
      BoryaEntity var0, ServerLevel var1, ServerPlayer var2, ElytraFlightHelper.FlightState var3, long var4, boolean var6, Vec3 var7
   ) {
      if (!var6 || hasOrCanCraftFirework(var0, var1) && var4 >= var3.takeoffBlockedUntilTick && hasOpenAirspaceForElytra(var1, var0.blockPosition())) {
         var3.boxedCollisionTicks = 0;
         PortalAndDimensionHelper.interruptCompetingTasks(var0);
         var0.stop();
         var0.getNavigation().stop();
         equipElytraFromBag(var0, var3);
         var3.flying = true;
         var3.landing = false;
         var3.unpoweredGlide = !var6;
         var3.takeoffGraceUntilTick = var4 + 20L;
         var3.wingSide = RNG.nextBoolean() ? 1 : -1;
         var0.setNoGravity(true);
         var0.fallDistance = 0.0F;
         var0.setOnGround(false);
         double var8 = getClearanceAboveGround(var1, var0.getX(), var0.getY(), var0.getZ());
         if (var8 < 0.55) {
            var0.setPos(var0.getX(), var0.getY() + 0.45, var0.getZ());
         }

         setFallFlyingState(var0, true);
         if (var6) {
            if (!useFireworkRocket(var0, var1, var3, var4)) {
               landCleanly(var0, var1, var3, var4);
               return false;
            }
         } else {
            var3.boostUntilTick = 0L;
            var3.nextBoostTick = var4 + 20L;
         }

         Vec3 var11 = var7 != null ? var7 : (var2 != null ? var2.position().add(0.0, 2.0, 0.0) : null);
         Vec3 var10;
         if (var11 != null && var6) {
            Vec3 var18 = var11.subtract(var0.position());
            double var13 = Math.hypot(var18.x, var18.z);
            double var15 = var18.y > 4.0 ? 0.62 : 0.5;
            var10 = var13 > 0.2 ? new Vec3(var18.x / var13 * 0.58, var15, var18.z / var13 * 0.58) : new Vec3(0.0, var15, 0.0);
         } else if (var6) {
            Vec3 var12 = var0.getLookAngle();
            var10 = new Vec3(var12.x * 0.48, 0.45, var12.z * 0.48);
         } else {
            Vec3 var17 = var0.getLookAngle();
            var10 = new Vec3(var17.x * 0.35, -0.1, var17.z * 0.35);
         }

         var0.setDeltaMovement(var10);
         var0.hurtMarked = true;
         var1.sendParticles(ParticleTypes.CLOUD, var0.getX(), var0.getY() + 0.1, var0.getZ(), 6, 0.25, 0.1, 0.25, 0.03);
         if (var6 && var7 == null && var4 >= var3.nextFlightLineTick && !var0.неДоРазговоров() && !var0.bubble().говорит()) {
            var3.nextFlightLineTick = var4 + 340L + RNG.nextInt(180);
            AddonSpeech.speakExact(var0, FLIGHT_PHRASES[RNG.nextInt(FLIGHT_PHRASES.length)], "радость", 9, null, var2 != null ? var2.getEyePosition() : null);
         }

         return true;
      } else {
         return false;
      }
   }

   private static void tickTargetFlight(BoryaEntity var0, ServerLevel var1, ElytraFlightHelper.FlightState var2, long var3) {
      ensureFlyingFlags(var0, var2, var3);
      Vec3 var5 = var2.customTarget;
      if (var5 != null && var3 <= var2.customTargetUntilTick) {
         Vec3 var6 = var5.subtract(var0.position());
         double var7 = var6.length();
         double var9 = Math.hypot(var6.x, var6.z);
         if (!(var7 <= 2.6) && (!(var9 <= 2.3) || !(Math.abs(var6.y) <= 2.8))) {
            Vec3 var11 = var9 > 4.5 && var0.getY() < var5.y + 1.5
               ? new Vec3(var5.x, var5.y + 3.0, var5.z)
               : var5;
            Vec3 var12 = var11.subtract(var0.position());
            double var13 = Math.max(0.1, var12.length());
            double var15 = var11.y - var0.getY();
            boolean var17 = var13 > 8.0 || var15 > 1.5 || var3 >= var2.nextCruiseBoostTick;
            if (var17 && var3 >= var2.nextBoostTick && !useFireworkRocket(var0, var1, var2, var3)) {
               var2.customTarget = null;
               var2.unpoweredGlide = true;
               var2.landing = true;
               var2.landingStartTick = var3;
               var2.landingSpot = null;
               if (var3 >= var2.nextNoFwWarnTick && !var0.неДоРазговоров() && !var0.bubble().говорит()) {
                  var2.nextNoFwWarnTick = var3 + 260L;
                  AddonSpeech.speakExact(var0, "Фейерверки кончились, планирую на посадку!", "спокойно", 3, null, null);
               }

               tickSoloGlideToGround(var0, var1, var2, var3);
            } else {
               boolean var18 = var3 < var2.boostUntilTick;
               double var19 = var18 ? 1.25 : 0.85;
               double var21 = Mth.clamp(var13 * 0.16, 0.22, var19);
               Vec3 var23 = var12.scale(var21 / var13);
               if (!var18 && var23.y > 0.04) {
                  var23 = new Vec3(var23.x, -0.02, var23.z);
               }

               Vec3 var24 = var0.getDeltaMovement();
               double var25 = var18 ? 0.34 : 0.26;
               double var27 = var24.x + (var23.x - var24.x) * var25;
               double var29 = var24.y + (var23.y - var24.y) * var25;
               double var31 = var24.z + (var23.z - var24.z) * var25;
               boolean var33 = !hasCeilingClearance(var1, var0.blockPosition(), 4);
               if ((!var0.verticalCollision || !(var0.getDeltaMovement().y >= -0.05)) && (!var0.horizontalCollision || !var33)) {
                  if (var0.horizontalCollision) {
                     var2.boxedCollisionTicks++;
                  } else {
                     var2.boxedCollisionTicks = Math.max(0, var2.boxedCollisionTicks - 1);
                  }
               } else {
                  var2.boxedCollisionTicks += 2;
               }

               if (var2.boxedCollisionTicks >= 8) {
                  var2.boxedCollisionTicks = 0;
                  var2.takeoffBlockedUntilTick = var3 + 80L;
                  var2.customTarget = null;
                  landCleanly(var0, var1, var2, var3);
               } else {
                  if (var0.horizontalCollision && hasCeilingClearance(var1, var0.blockPosition(), 2)) {
                     var29 = Math.max(var29, 0.48);
                  }

                  applyFlightMotionAndPose(var0, var1, var27, var29, var31, var18, var3);
               }
            }
         } else {
            var2.customTarget = null;
            landCleanly(var0, var1, var2, var3);
         }
      } else {
         var2.customTarget = null;
         landCleanly(var0, var1, var2, var3);
      }
   }

   private static void tickCruiseFlight(BoryaEntity var0, ServerLevel var1, ServerPlayer var2, ElytraFlightHelper.FlightState var3, long var4) {
      ensureFlyingFlags(var0, var3, var4);
      Vec3 var6 = var2.position();
      Vec3 var7 = var3.lastPlayerRealVel != null ? var3.lastPlayerRealVel : Vec3.ZERO;
      double var8 = Math.hypot(var7.x, var7.z);
      Vec3 var10;
      if (var8 > 0.18) {
         var10 = new Vec3(var7.x / var8, 0.0, var7.z / var8);
         var3.lastFlightFwd = var10;
      } else if (var3.lastFlightFwd != null) {
         var10 = var3.lastFlightFwd;
      } else {
         Vec3 var11 = var2.getLookAngle();
         double var12 = Math.hypot(var11.x, var11.z);
         var10 = var12 > 0.05 ? new Vec3(var11.x / var12, 0.0, var11.z / var12) : new Vec3(0.0, 0.0, 1.0);
         var3.lastFlightFwd = var10;
      }

      Vec3 var41 = new Vec3(-var10.z, 0.0, var10.x);
      double var42 = Math.sin(var4 * 0.075) * 0.32;
      double var14 = 2.6 * var3.wingSide;
      double var16 = -2.2;
      Vec3 var18 = var6.add(var41.scale(var14))
         .add(var10.scale(var16))
         .add(var7.scale(1.8))
         .add(0.0, 0.7 + var42, 0.0);
      double var19 = getSafeFlightFloorY(var1, var18.x, var18.z, var18.y);
      if (var18.y < var19 + 2.8) {
         var18 = new Vec3(var18.x, var19 + 2.8, var18.z);
      }

      Vec3 var21 = var18.subtract(var0.position());
      double var22 = var21.length();
      if (!(var22 > 95.0) || CoreBugFixHooks.isAutoTeleportDisabled(var0, var2)) {
         double var43 = var18.y - var0.getY();
         boolean var26 = var22 > 11.0
            || var8 > 0.85 && var22 > 5.5
            || var43 > 2.2 && var22 > 3.5
            || var0.getY() < var19 + 4.2
            || var4 >= var3.nextCruiseBoostTick;
         if (var26 && var4 >= var3.nextBoostTick && !useFireworkRocket(var0, var1, var3, var4)) {
            var3.unpoweredGlide = true;
            var3.landing = true;
            var3.landingStartTick = var4;
            if (var4 >= var3.nextNoFwWarnTick && !var0.неДоРазговоров() && !var0.bubble().говорит()) {
               var3.nextNoFwWarnTick = var4 + 300L;
               AddonSpeech.speakExact(var0, "Фейерверки кончились, планирую на посадку!", "спокойно", 3, null, var2.getEyePosition());
            }

            tickLandingApproach(var0, var1, var2, var3, var4);
         } else {
            boolean var45 = var4 < var3.boostUntilTick;
            double var28 = var7.length();
            Vec3 var30;
            if (var22 > 0.4) {
               double var47 = var45 ? 2.1 : 1.6;
               double var33 = Math.min(var47, var22 * 0.16);
               Vec3 var35 = var21.scale(1.0 / var22);
               double var36 = Mth.clamp(var22 / 9.0, 0.12, 1.0);
               Vec3 var38 = var7.scale(1.0 - var36 * 0.45).add(var35.scale(var33));
               double var39 = var38.length();
               if (var39 > var47) {
                  var38 = var38.scale(var47 / var39);
               }

               var30 = var38;
            } else {
               var30 = var28 > 0.12 ? var7 : Vec3.ZERO;
            }

            if (!var45 && var30.y > 0.02) {
               var30 = new Vec3(var30.x, -0.025, var30.z);
            }

            var30 = applyObstacleAvoidance(var0, var1, var30, var3, var4, false);
            Vec3 var48 = var0.getDeltaMovement();
            double var32 = var45 ? 0.28 : 0.19;
            double var34 = var48.x + (var30.x - var48.x) * var32;
            double var49 = var48.y + (var30.y - var48.y) * var32;
            double var50 = var48.z + (var30.z - var48.z) * var32;
            boolean var40 = !hasCeilingClearance(var1, var0.blockPosition(), 4);
            if ((!var0.verticalCollision || !(var0.getDeltaMovement().y >= -0.05)) && (!var0.horizontalCollision || !var40)) {
               if (var0.horizontalCollision) {
                  var3.boxedCollisionTicks++;
               } else {
                  var3.boxedCollisionTicks = Math.max(0, var3.boxedCollisionTicks - 1);
               }
            } else {
               var3.boxedCollisionTicks += 2;
            }

            if (var3.boxedCollisionTicks >= 8) {
               var3.boxedCollisionTicks = 0;
               var3.takeoffBlockedUntilTick = var4 + 80L;
               var3.customTarget = null;
               landCleanly(var0, var1, var3, var4);
            } else {
               if (var4 < var3.takeoffGraceUntilTick && var45 && var49 < 0.18 && !var40) {
                  var49 = Math.max(var49, 0.22);
               }

               if (var0.horizontalCollision && hasCeilingClearance(var1, var0.blockPosition(), 2)) {
                  var49 = Math.max(var49, 0.38);
               }

               applyFlightMotionAndPose(var0, var1, var34, var49, var50, var45, var4);
               if (var4 >= var3.nextFlightLineTick && !var0.неДоРазговоров() && !var0.bubble().говорит()) {
                  var3.nextFlightLineTick = var4 + 260L + RNG.nextInt(180);
                  AddonSpeech.speakExact(var0, FLIGHT_PHRASES[RNG.nextInt(FLIGHT_PHRASES.length)], "радость", 9, null, var2.getEyePosition());
               }
            }
         }
      } else if (useFireworkRocket(var0, var1, var3, var4)) {
         Vec3 var24 = var6.add(var41.scale(var14)).add(var10.scale(-6.5));
         double var25 = getSafeFlightFloorY(var1, var24.x, var24.z, var6.y);
         double var27 = Math.max(var6.y + 1.8, var25 + 7.5);
         double var29 = PortalAndDimensionHelper.isNether(var1) ? 118.0 : var1.getMaxY() - 8.0;
         var27 = Math.min(var27, var29);
         BlockPos var31 = BlockPos.containing(var24.x, var27, var24.z);
         if (isSolidOrHazardous(var1, var31) || isSolidOrHazardous(var1, var31.above())) {
            var24 = var6;
            var27 = Math.min(var6.y + 0.5, var29);
         }

         var0.teleportTo(var24.x, var27, var24.z);
         var0.setDeltaMovement(var7.x, Math.max(var7.y, 0.02), var7.z);
         var0.hurtMarked = true;
      } else {
         var3.unpoweredGlide = true;
         var3.landing = true;
         var3.landingStartTick = var4;
         if (var4 >= var3.nextNoFwWarnTick && !var0.неДоРазговоров() && !var0.bubble().говорит()) {
            var3.nextNoFwWarnTick = var4 + 300L;
            AddonSpeech.speakExact(var0, "Фейерверки кончились, планирую на посадку!", "спокойно", 3, null, null);
         }

         tickLandingApproach(var0, var1, var2, var3, var4);
      }
   }

   private static boolean hasOrCanCraftFirework(BoryaEntity var0, ServerLevel var1) {
      return countItem(var0, fireworkItem()) > 0 ? true : tryCraftFireworks(var0, var1, false) > 0 && countItem(var0, fireworkItem()) > 0;
   }

   private static boolean useFireworkRocket(BoryaEntity var0, ServerLevel var1, ElytraFlightHelper.FlightState var2, long var3) {
      ItemStack var5 = takeOneFireworkStack(var0);
      if (var5.isEmpty()) {
         tryCraftFireworks(var0, var1, false);
         var5 = takeOneFireworkStack(var0);
         if (var5.isEmpty()) {
            return false;
         }
      }

      Fireworks var6 = (Fireworks)var5.get(DataComponents.FIREWORKS);
      int var7 = var6 != null ? Mth.clamp(var6.comp_2391(), 1, 3) : 1;
      if (!var2.holdingRocketOffhand) {
         var2.savedOffhandBeforeRocket = var0.getOffhandItem().copy();
         var2.holdingRocketOffhand = true;
      }

      var0.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(fireworkItem(), 1));
      var0.swing(InteractionHand.OFF_HAND);
      var2.rocketPropUntilTick = var3 + 16L;
      ItemStack var8 = new ItemStack(fireworkItem(), 1);
      var8.set(DataComponents.FIREWORKS, new Fireworks(var7, List.of()));
      FireworkRocketEntity var9 = new FireworkRocketEntity(var1, var8, var0);
      var1.addFreshEntity(var9);
      var1.sendParticles(ParticleTypes.FIREWORK, var0.getX(), var0.getY() + 0.3, var0.getZ(), 10, 0.16, 0.16, 0.16, 0.08);
      var2.unpoweredGlide = false;
      var2.boostUntilTick = var3 + 18L + var7 * 10L;
      var2.nextBoostTick = var3 + 30L + var7 * 12L;
      var2.nextCruiseBoostTick = var3 + 50L + var7 * 14L;
      MinecraftServer var10 = var1.getServer();
      if (var10 != null) {
         AddonSkillsData.get(var10).addXp(var10, AddonBranch.END, 4);
      }

      return true;
   }

   private static ItemStack takeOneFireworkStack(BoryaEntity var0) {
      Item var1 = fireworkItem();
      Container var2 = var0.bag();
      if (var2 != null) {
         for (int var3 = 0; var3 < var2.getContainerSize(); var3++) {
            ItemStack var4 = var2.getItem(var3);
            if (!var4.isEmpty() && var4.is(var1)) {
               ItemStack var5 = var4.split(1);
               if (var4.isEmpty()) {
                  var2.setItem(var3, ItemStack.EMPTY);
               }

               var2.setChanged();
               return var5;
            }
         }
      }

      ItemStack var6 = var0.getMainHandItem();
      if (!var6.isEmpty() && var6.is(var1)) {
         return var6.split(1);
      }

      ElytraFlightHelper.FlightState var7 = STATES.get(var0.getUUID());
      if (var7 != null && var7.holdingRocketOffhand) {
         if (var7.savedOffhandBeforeRocket != null && !var7.savedOffhandBeforeRocket.isEmpty() && var7.savedOffhandBeforeRocket.is(var1)) {
            return var7.savedOffhandBeforeRocket.split(1);
         }
      } else {
         ItemStack var8 = var0.getOffhandItem();
         if (!var8.isEmpty() && var8.is(var1)) {
            return var8.split(1);
         }
      }

      return ItemStack.EMPTY;
   }

   private static void restoreRocketOffhand(BoryaEntity var0, ElytraFlightHelper.FlightState var1) {
      if (var1 != null && var1.holdingRocketOffhand) {
         ItemStack var2 = var1.savedOffhandBeforeRocket != null ? var1.savedOffhandBeforeRocket : ItemStack.EMPTY;
         if (var0.getOffhandItem().is(fireworkItem()) || var0.getOffhandItem().isEmpty()) {
            var0.setItemInHand(InteractionHand.OFF_HAND, var2);
         } else if (!var2.isEmpty()) {
            ItemStack var3 = var0.stow(var2.copy());
            if (!var3.isEmpty()) {
               var0.spawnAtLocation(var3);
            }
         }

         var1.savedOffhandBeforeRocket = ItemStack.EMPTY;
         var1.holdingRocketOffhand = false;
         var1.rocketPropUntilTick = 0L;
      }
   }

   private static void tickLandingApproach(BoryaEntity var0, ServerLevel var1, ServerPlayer var2, ElytraFlightHelper.FlightState var3, long var4) {
      ensureFlyingFlags(var0, var3, var4);
      double var6 = getClearanceAboveGround(var1, var0.getX(), var0.getY(), var0.getZ());
      long var8 = var4 - var3.landingStartTick;
      boolean var10 = var8 > 55L && var6 <= 5.0 && var0.getY() > var1.getMinY() + 4;
      if (!var0.onGround() && !var0.isInWater() && !(var6 <= 1.75) && !var10) {
         if (var3.landingSpot == null) {
            if (var2 != null && var0.distanceToSqr(var2) <= 900.0) {
               Vec3 var29 = var2.position();
               Vec3 var12 = var0.position().subtract(var29);
               double var13 = Math.hypot(var12.x, var12.z);
               double var15 = var13 > 0.2 ? var12.x / var13 * 2.2 : 2.2;
               double var17 = var13 > 0.2 ? var12.z / var13 * 2.2 : 0.0;
               double var19 = var29.x + var15;
               double var21 = var29.z + var17;
               double var23 = getSafeFlightFloorY(var1, var19, var21, var29.y);
               var3.landingSpot = new Vec3(var19, var23 + 0.25, var21);
            } else {
               double var11 = getSafeFlightFloorY(var1, var0.getX(), var0.getZ(), var0.getY());
               var3.landingSpot = new Vec3(var0.getX(), var11 + 0.25, var0.getZ());
            }
         }

         Vec3 var30 = var3.landingSpot.subtract(var0.position());
         double var31 = Math.hypot(var30.x, var30.z);
         double var14 = Math.min(0.85, var31 * 0.16);
         double var16 = var31 > 0.25 ? var30.x / var31 * var14 : 0.0;
         double var18 = var31 > 0.25 ? var30.z / var31 * var14 : 0.0;
         double var20 = var6 > 7.0 ? -0.4 : (var6 > 3.0 ? -0.28 : -0.2);
         Vec3 var22 = var0.getDeltaMovement();
         double var32 = var22.x + (var16 - var22.x) * 0.3;
         double var25 = var22.y + (var20 - var22.y) * 0.3;
         double var27 = var22.z + (var18 - var22.z) * 0.3;
         applyFlightMotionAndPose(var0, var1, var32, var25, var27, false, var4);
      } else {
         landCleanly(var0, var1, var3, var4);
      }
   }

   private static void tickSoloGlideToGround(BoryaEntity var0, ServerLevel var1, ElytraFlightHelper.FlightState var2, long var3) {
      ensureFlyingFlags(var0, var2, var3);
      double var5 = getClearanceAboveGround(var1, var0.getX(), var0.getY(), var0.getZ());
      if (!var0.onGround() && !var0.isInWater() && !(var5 <= 1.15)) {
         Vec3 var7 = var0.getDeltaMovement();
         double var8 = Math.hypot(var7.x, var7.z);
         double var10 = var8 > 0.15 ? var7.x * 0.96 : var0.getLookAngle().x * 0.35;
         double var12 = var8 > 0.15 ? var7.z * 0.96 : var0.getLookAngle().z * 0.35;
         double var14 = -0.18;
         applyFlightMotionAndPose(var0, var1, var10, var14, var12, false, var3);
      } else {
         landCleanly(var0, var1, var2, var3);
      }
   }

   private static void ensureFlyingFlags(BoryaEntity var0, ElytraFlightHelper.FlightState var1, long var2) {
      var0.fallDistance = 0.0F;
      var0.setNoGravity(true);
      var0.getNavigation().stop();
      if (!var0.getItemBySlot(EquipmentSlot.CHEST).is(Items.ELYTRA)) {
         equipElytraFromBag(var0, var1);
      }

      if (var2 < var1.takeoffGraceUntilTick) {
         var0.setOnGround(false);
      }

      setFallFlyingState(var0, true);
   }

   private static Vec3 applyObstacleAvoidance(
      BoryaEntity var0, ServerLevel var1, Vec3 var2, ElytraFlightHelper.FlightState var3, long var4, boolean var6
   ) {
      double var7 = Math.hypot(var2.x, var2.z);
      double var9 = var2.x;
      double var11 = var2.y;
      double var13 = var2.z;
      if (var7 > 0.08) {
         double var15 = var9 / var7;
         double var17 = var13 / var7;
         boolean var19 = false;

         for (double var23 : new double[]{1.8, 3.8, 6.5}) {
            double var25 = var0.getX() + var15 * var23;
            double var27 = var0.getY() + var11 * (var23 / Math.max(0.3, var7));
            double var29 = var0.getZ() + var17 * var23;
            BlockPos var31 = BlockPos.containing(var25, var27, var29);
            if (isSolidOrHazardous(var1, var31) || isSolidOrHazardous(var1, var31.above())) {
               var19 = true;
               break;
            }
         }

         if (var19) {
            var11 = Math.max(var11 + 0.28, 0.42);
            BlockPos var34 = BlockPos.containing(var0.getX() + var15 * 1.6, var0.getY() + 0.5, var0.getZ() + var17 * 1.6);
            if (isSolidOrHazardous(var1, var34)) {
               double var35 = -var17 * var3.wingSide * 0.35;
               double var36 = var15 * var3.wingSide * 0.35;
               var9 = var9 * 0.55 + var35;
               var13 = var13 * 0.55 + var36;
            }
         }
      }

      if (!var6) {
         double var32 = getClearanceAboveGround(var1, var0.getX(), var0.getY(), var0.getZ());
         if (var32 < 2.4) {
            var11 = Math.max(var11, 0.26 + (2.4 - var32) * 0.14);
         }
      }

      double var33 = PortalAndDimensionHelper.isNether(var1) ? 118.0 : var1.getMaxY() - 4.0;
      if (var0.getY() > var33 && var11 > 0.0) {
         var11 = -0.1;
      }

      return new Vec3(var9, var11, var13);
   }

   private static void applyFlightMotionAndPose(BoryaEntity var0, ServerLevel var1, double var2, double var4, double var6, boolean var8, long var9) {
      var0.setDeltaMovement(var2, var4, var6);
      var0.hurtMarked = true;
      double var11 = Math.hypot(var2, var6);
      if (var11 > 0.04) {
         float var13 = (float)(Math.toDegrees(Math.atan2(var6, var2)) - 90.0);
         float var14 = Mth.clamp((float)(-Math.toDegrees(Math.atan2(var4, Math.max(0.08, var11)))), -48.0F, 48.0F);
         float var15 = approachAngle(var0.getYRot(), var13, 18.0F);
         float var16 = approachAngle(var0.yBodyRot, var15, 11.0F);
         float var17 = approachAngle(var0.getXRot(), var14, 12.0F);
         var0.setYRot(var15);
         var0.yHeadRot = var15;
         var0.yBodyRot = var16;
         var0.setXRot(var17);
         Vec3 var18 = var0.getEyePosition().add(var2 * 8.0, var4 * 8.0, var6 * 8.0);
         var0.eyes().смотреть(var18, false);
         if (var0.eyes() instanceof EyesPitchAccessor var20) {
            var20.boryaaddon$forceHeadPitch(var17);
         }
      }

      if (var8) {
         double var21 = var0.getX() - var2 * 0.65;
         double var23 = var0.getY() + 0.35 - var4 * 0.65;
         double var25 = var0.getZ() - var6 * 0.65;
         var1.sendParticles(ParticleTypes.FIREWORK, var21, var23, var25, 3, 0.12, 0.12, 0.12, 0.03);
         if (var9 % 2L == 0L) {
            var1.sendParticles(ParticleTypes.SMOKE, var21, var23, var25, 1, 0.08, 0.08, 0.08, 0.01);
         }
      } else if (var9 % 6L == 0L && var11 > 0.6) {
         double var22 = var0.getX() - var2 * 0.7;
         double var24 = var0.getY() + 0.3;
         double var26 = var0.getZ() - var6 * 0.7;
         var1.sendParticles(ParticleTypes.CLOUD, var22, var24, var26, 1, 0.18, 0.08, 0.18, 0.005);
      }
   }

   private static float approachAngle(float var0, float var1, float var2) {
      float var3 = Mth.wrapDegrees(var1 - var0);
      if (var3 > var2) {
         var3 = var2;
      } else if (var3 < -var2) {
         var3 = -var2;
      }

      return var0 + var3;
   }

   private static void landCleanly(BoryaEntity var0, ServerLevel var1, ElytraFlightHelper.FlightState var2, long var3) {
      restoreRocketOffhand(var0, var2);
      var2.flying = false;
      var2.landing = false;
      var2.unpoweredGlide = false;
      var2.customTarget = null;
      var2.customTargetUntilTick = 0L;
      var2.landingSpot = null;
      var2.lastFlightFwd = null;
      var2.playerGroundTicks = 0;
      var2.safeLandingUntilTick = var3 + 60L;
      setFallFlyingState(var0, false);
      var0.setNoGravity(false);
      var0.fallDistance = 0.0F;
      Vec3 var5 = var0.getDeltaMovement();
      var0.setDeltaMovement(var5.x * 0.3, Math.min(var5.y, 0.0), var5.z * 0.3);
      var0.hurtMarked = true;
      double var6 = getClearanceAboveGround(var1, var0.getX(), var0.getY(), var0.getZ());
      if (var6 > 2.2) {
         var0.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 60, 0, true, false));
      }

      ServerPlayer var8 = findNearestPlayer(var1, var0, 24.0);
      restoreChestplate(var0, var1, var2, var8);
   }

   private static void setFallFlyingState(BoryaEntity var0, boolean var1) {
      if (var0 instanceof BoryaFlightAccessor var2) {
         var2.boryaaddon$setFallFlying(var1);
      }
   }

   private static boolean isSolidOrHazardous(ServerLevel var0, BlockPos var1) {
      if (var1.getY() >= var0.getMinY() && var1.getY() < var0.getMaxY()) {
         BlockState var2 = var0.getBlockState(var1);
         return !var2.getFluidState().isEmpty() ? true : !var2.getCollisionShape(var0, var1).isEmpty();
      } else {
         return false;
      }
   }

   private static double getClearanceAboveGround(ServerLevel var0, double var1, double var3, double var5) {
      int var7 = Mth.floor(var1);
      int var8 = Mth.floor(var5);
      int var9 = Mth.floor(var3);
      int var10 = Math.max(var0.getMinY(), var9 - 16);
      MutableBlockPos var11 = new MutableBlockPos();

      for (int var12 = var9; var12 >= var10; var12--) {
         var11.set(var7, var12, var8);
         BlockState var13 = var0.getBlockState(var11);
         if (!var13.getFluidState().isEmpty() || !var13.getCollisionShape(var0, var11).isEmpty()) {
            return Math.max(0.0, var3 - (var12 + 1));
         }
      }

      return 16.0;
   }

   private static double getSafeFlightFloorY(ServerLevel var0, double var1, double var3, double var5) {
      int var7 = Mth.floor(var1);
      int var8 = Mth.floor(var3);
      if (!var0.hasChunk(var7 >> 4, var8 >> 4)) {
         return var5 - 4.0;
      }

      if (!PortalAndDimensionHelper.isNether(var0)) {
         int var9 = var0.getHeight(Types.MOTION_BLOCKING, var7, var8);
         if (var9 > var0.getMinY() + 1) {
            return var9;
         }
      }

      int var14 = Mth.clamp(Mth.floor(var5), var0.getMinY() + 2, var0.getMaxY() - 2);
      int var10 = Math.max(var0.getMinY(), var14 - 24);
      MutableBlockPos var11 = new MutableBlockPos();

      for (int var12 = var14; var12 >= var10; var12--) {
         var11.set(var7, var12, var8);
         BlockState var13 = var0.getBlockState(var11);
         if (!var13.getFluidState().isEmpty() || !var13.getCollisionShape(var0, var11).isEmpty()) {
            return var12 + 1;
         }
      }

      return Math.max(var0.getMinY() + 8.0, var5 - 12.0);
   }

   private static void tickFirstFireworkReaction(BoryaEntity var0, ServerLevel var1, ElytraFlightHelper.FlightState var2, long var3) {
      if (var2.blastReactAtTick > 0L && var3 >= var2.blastReactAtTick) {
         var2.blastReactAtTick = 0L;
         if (SEEN_FIREWORK_BLAST.add(var0.getUUID())) {
            var0.eyes().лицоРеплики(9, 4.0F);
            AddonSpeech.speakExact(
               var0,
               "БАБАХ!! Вау, какое красивое!! Я чуть с лап не свалился от испуга, а это разноцветные искорки в небе!!",
               "радость",
               9,
               "CELEBRATE_HOP",
               var2.blastPos
            );
         }
      }

      if (!SEEN_FIREWORK_LAUNCH.contains(var0.getUUID())) {
         List var5 = var1.getEntitiesOfClass(FireworkRocketEntity.class, var0.getBoundingBox().inflate(24.0), var1x -> var1x.isAlive() && var1x.getOwner() != var0);
         if (!var5.isEmpty()) {
            FireworkRocketEntity var6 = (FireworkRocketEntity)var5.get(0);
            SEEN_FIREWORK_LAUNCH.add(var0.getUUID());
            var2.blastPos = var6.position().add(0.0, 6.0, 0.0);
            var2.blastReactAtTick = var3 + 26L;
            var0.eyes().вздрогнуть(var6.position(), 40);
            AddonSpeech.speakExact(
               var0, "ОЙ!! ЧТО ЭТО ПОЛЕТЕЛО В НЕБО СО СВИСТОМ?! Оно шипит как крипер с крыльями!!", "испуг", 5, "SHOCK_BACK", var6.position()
            );
         }
      }
   }

   private static boolean isUsableElytra(ItemStack var0) {
      return var0 != null && !var0.isEmpty() && var0.is(Items.ELYTRA) && ElytraItem.isFlyEnabled(var0);
   }

   private static boolean hasElytra(BoryaEntity var0) {
      if (isUsableElytra(var0.getItemBySlot(EquipmentSlot.CHEST))) {
         return true;
      }

      Container var1 = var0.bag();
      if (var1 != null) {
         for (int var2 = 0; var2 < var1.getContainerSize(); var2++) {
            if (isUsableElytra(var1.getItem(var2))) {
               return true;
            }
         }
      }

      return false;
   }

   private static void equipElytraFromBag(BoryaEntity var0, ElytraFlightHelper.FlightState var1) {
      ItemStack var2 = var0.getItemBySlot(EquipmentSlot.CHEST);
      if (!isUsableElytra(var2)) {
         Container var3 = var0.bag();
         if (var3 != null) {
            for (int var4 = 0; var4 < var3.getContainerSize(); var4++) {
               ItemStack var5 = var3.getItem(var4);
               if (isUsableElytra(var5)) {
                  if (var1.savedChestplate != null && !var1.savedChestplate.isEmpty()) {
                     if (!var2.isEmpty()) {
                        int var6 = AddonBoryaState.mainBagLimit(var3);
                        var0.setItemSlot(EquipmentSlot.CHEST, var5.copy());
                        if (var4 < var6 && var3.canPlaceItem(var4, var2)) {
                           var3.setItem(var4, var2.copy());
                        } else {
                           var3.setItem(var4, ItemStack.EMPTY);
                           AddonBoryaState.stowOrDrop(var0, var2.copy());
                        }

                        var3.setChanged();
                        return;
                     }
                  } else {
                     var1.savedChestplate = var2.isEmpty() ? ItemStack.EMPTY : var2.copy();
                  }

                  var0.setItemSlot(EquipmentSlot.CHEST, var5.copy());
                  var3.setItem(var4, ItemStack.EMPTY);
                  var3.setChanged();
                  return;
               }
            }
         }
      }
   }

   private static void restoreChestplate(BoryaEntity var0, ServerLevel var1, ElytraFlightHelper.FlightState var2, ServerPlayer var3) {
      if (var2.savedChestplate != null && !var2.savedChestplate.isEmpty()) {
         ItemStack var4 = var0.getItemBySlot(EquipmentSlot.CHEST);
         if (var4.is(Items.ELYTRA)) {
            Container var8 = var0.bag();
            if (var8 != null) {
               int var6 = AddonBoryaState.mainBagLimit(var8);

               for (int var7 = 0; var7 < var6; var7++) {
                  if (var8.getItem(var7).isEmpty() && var8.canPlaceItem(var7, var4)) {
                     var8.setItem(var7, var4.copy());
                     var8.setChanged();
                     var0.setItemSlot(EquipmentSlot.CHEST, var2.savedChestplate.copy());
                     var2.savedChestplate = ItemStack.EMPTY;
                     return;
                  }
               }
            }

            var0.setItemSlot(EquipmentSlot.CHEST, var2.savedChestplate.copy());
            var2.savedChestplate = ItemStack.EMPTY;
            if (var3 != null && var3.getInventory().add(var4.copy())) {
               AddonSpeech.speakExact(var0, "Мешок полон, передал элитры тебе в рюкзак и надел свой нагрудник!", "спокойно", 3, null, var3.getEyePosition());
            } else {
               var1.addFreshEntity(new ItemEntity(var1, var0.getX(), var0.getY() + 0.4, var0.getZ(), var4.copy()));
               AddonSpeech.speakExact(var0, "Мешок полон, аккуратно скинул элитры рядом и надел нагрудник!", "спокойно", 3, null, null);
            }
         } else {
            ItemStack var5 = var2.savedChestplate.copy();
            var2.savedChestplate = ItemStack.EMPTY;
            if (!addToBag(var0, var5) && (var3 == null || !var3.getInventory().add(var5))) {
               var1.addFreshEntity(new ItemEntity(var1, var0.getX(), var0.getY() + 0.4, var0.getZ(), var5));
            }
         }
      }
   }

   private static int tryCraftFireworks(BoryaEntity var0, ServerLevel var1, boolean var2) {
      int var3 = countItem(var0, Items.PAPER);
      int var4 = countItem(var0, Items.GUNPOWDER);
      if (var2 && (var3 < 2 || var4 < 2)) {
         pullIngredientsFromNearbyChests(var1, var0, 12);
         var3 = countItem(var0, Items.PAPER);
         var4 = countItem(var0, Items.GUNPOWDER);
      }

      int var5 = Math.min(6, Math.min(var3, var4));
      if (var5 <= 0) {
         return 0;
      }

      if (takeItem(var0, Items.PAPER, var5) && takeItem(var0, Items.GUNPOWDER, var5)) {
         int var6 = var5 * 3;
         ItemStack var7 = new ItemStack(fireworkItem(), var6);
         if (!addToBag(var0, var7)) {
            var1.addFreshEntity(new ItemEntity(var1, var0.getX(), var0.getY() + 0.3, var0.getZ(), var7));
         }

         return var6;
      } else {
         return 0;
      }
   }

   private static void pullIngredientsFromNearbyChests(ServerLevel var0, BoryaEntity var1, int var2) {
      BlockPos var3 = var1.blockPosition();
      int var4 = Math.max(0, 6 - countItem(var1, Items.PAPER));
      int var5 = Math.max(0, 6 - countItem(var1, Items.GUNPOWDER));
      if (var4 > 0 || var5 > 0) {
         for (int var6 = -var2; var6 <= var2 && (var4 > 0 || var5 > 0); var6++) {
            for (int var7 = -3; var7 <= 3 && (var4 > 0 || var5 > 0); var7++) {
               for (int var8 = -var2; var8 <= var2 && (var4 > 0 || var5 > 0); var8++) {
                  BlockPos var9 = var3.offset(var6, var7, var8);
                  if (var0.isLoaded(var9) && !CoreBugFixHooks.isChestProtectedLevel(var0, var9)) {
                     Container var10 = ChestSortLogic.resolveContainer(var0, var9);
                     if (var10 != null) {
                        if (var4 > 0) {
                           pullOneType(var10, var1, Items.PAPER, var4);
                           var4 = Math.max(0, 6 - countItem(var1, Items.PAPER));
                        }

                        if (var5 > 0) {
                           pullOneType(var10, var1, Items.GUNPOWDER, var5);
                           var5 = Math.max(0, 6 - countItem(var1, Items.GUNPOWDER));
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private static void pullOneType(Container var0, BoryaEntity var1, Item var2, int var3) {
      int var4 = 0;

      for (int var5 = 0; var5 < var0.getContainerSize() && var4 < var3; var5++) {
         ItemStack var6 = var0.getItem(var5);
         if (var6.is(var2)) {
            int var7 = Math.min(var3 - var4, var6.getCount());
            ItemStack var8 = var6.split(var7);
            if (!addToBag(var1, var8)) {
               var6.grow(var7);
               break;
            }

            var4 += var7;
         }
      }

      if (var4 > 0) {
         var0.setChanged();
      }
   }

   private static int countItem(BoryaEntity var0, Item var1) {
      int var2 = 0;
      if (var0.getMainHandItem().is(var1)) {
         var2 += var0.getMainHandItem().getCount();
      }

      ElytraFlightHelper.FlightState var3 = STATES.get(var0.getUUID());
      boolean var4 = var3 != null && var3.holdingRocketOffhand && var1 == fireworkItem();
      if (!var4 && var0.getOffhandItem().is(var1)) {
         var2 += var0.getOffhandItem().getCount();
      }

      Container var5 = var0.bag();
      if (var5 != null) {
         for (int var6 = 0; var6 < var5.getContainerSize(); var6++) {
            ItemStack var7 = var5.getItem(var6);
            if (var7.is(var1)) {
               var2 += var7.getCount();
            }
         }
      }

      return var2;
   }

   private static int countPlayerItem(ServerPlayer var0, Item var1) {
      int var2 = 0;
      Inventory var3 = var0.getInventory();

      for (int var4 = 0; var4 < var3.getContainerSize(); var4++) {
         ItemStack var5 = var3.getItem(var4);
         if (var5.is(var1)) {
            var2 += var5.getCount();
         }
      }

      return var2;
   }

   private static boolean takeItem(BoryaEntity var0, Item var1, int var2) {
      if (countItem(var0, var1) < var2) {
         return false;
      }

      int var3 = var2;
      Container var4 = var0.bag();
      if (var4 != null) {
         for (int var5 = 0; var5 < var4.getContainerSize() && var3 > 0; var5++) {
            ItemStack var6 = var4.getItem(var5);
            if (var6.is(var1)) {
               int var7 = Math.min(var3, var6.getCount());
               var6.shrink(var7);
               if (var6.isEmpty()) {
                  var4.setItem(var5, ItemStack.EMPTY);
               }

               var3 -= var7;
            }
         }

         var4.setChanged();
      }

      if (var3 > 0 && var0.getMainHandItem().is(var1)) {
         int var8 = Math.min(var3, var0.getMainHandItem().getCount());
         var0.getMainHandItem().shrink(var8);
         var3 -= var8;
      }

      ElytraFlightHelper.FlightState var9 = STATES.get(var0.getUUID());
      boolean var10 = var9 != null && var9.holdingRocketOffhand && var1 == fireworkItem();
      if (var3 > 0 && !var10 && var0.getOffhandItem().is(var1)) {
         int var11 = Math.min(var3, var0.getOffhandItem().getCount());
         var0.getOffhandItem().shrink(var11);
         var3 -= var11;
      }

      return var3 == 0;
   }

   private static boolean addToBag(BoryaEntity var0, ItemStack var1) {
      Container var2 = var0.bag();
      if (var2 != null && !var1.isEmpty()) {
         int var3 = AddonBoryaState.mainBagLimit(var2);

         for (int var4 = 0; var4 < var3; var4++) {
            ItemStack var5 = var2.getItem(var4);
            if (!var5.isEmpty() && ItemStack.isSameItemSameComponents(var5, var1) && var5.getCount() + var1.getCount() <= var5.getMaxStackSize()) {
               var5.grow(var1.getCount());
               var2.setChanged();
               return true;
            }
         }

         for (int var6 = 0; var6 < var3; var6++) {
            if (var2.getItem(var6).isEmpty() && var2.canPlaceItem(var6, var1)) {
               var2.setItem(var6, var1);
               var2.setChanged();
               return true;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   private static Vec3 getPlayerRealVelocity(ServerPlayer var0, ElytraFlightHelper.FlightState var1, long var2) {
      Vec3 var4 = var0.position();
      Vec3 var5 = var0.getKnownMovement();
      Vec3 var6 = var5;
      if (var6.lengthSqr() < 1.0E-4 && var1.lastPlayerPos != null && var1.lastPlayerPosTick > 0L) {
         long var7 = var2 - var1.lastPlayerPosTick;
         if (var7 >= 1L && var7 <= 4L) {
            var6 = var4.subtract(var1.lastPlayerPos).scale(1.0 / var7);
         }
      }

      if (var6.lengthSqr() < 1.0E-4) {
         var6 = var0.getDeltaMovement();
      }

      var1.lastPlayerPos = var4;
      var1.lastPlayerPosTick = var2;
      var1.lastPlayerRealVel = var6;
      return var6;
   }

   private static ServerPlayer findNearestPlayer(ServerLevel var0, BoryaEntity var1, double var2) {
      UUID var4 = BoryaMultiplayerHelper.getOwnerUuid(var1);
      double var5 = var2 * var2;
      if (var4 != null) {
         for (ServerPlayer var15 : var0.players()) {
            if (var15 != null && var4.equals(var15.getUUID()) && !var15.isSpectator() && var15.isAlive() && var1.distanceToSqr(var15) <= var5) {
               return var15;
            }
         }

         return null;
      } else {
         ServerPlayer var7 = null;
         double var8 = var5;

         for (ServerPlayer var11 : var0.players()) {
            if (!var11.isSpectator() && var11.isAlive()) {
               double var12 = var1.distanceToSqr(var11);
               if (var12 <= var8) {
                  var8 = var12;
                  var7 = var11;
               }
            }
         }

         return var7;
      }
   }

   private static final class FlightState {
      boolean elytraEnabled = true;
      boolean flying = false;
      boolean landing = false;
      boolean unpoweredGlide = false;
      int wingSide = 1;
      int playerGroundTicks = 0;
      long takeoffGraceUntilTick = 0L;
      long landingStartTick = 0L;
      long safeLandingUntilTick = 0L;
      long nextBoostTick = 0L;
      long boostUntilTick = 0L;
      long nextCruiseBoostTick = 0L;
      long nextNoFwWarnTick = 0L;
      long nextFlightLineTick = 0L;
      long nextCraftCheckTick = 0L;
      long nextShareTick = 0L;
      long blastReactAtTick = 0L;
      Vec3 blastPos = null;
      ItemStack savedChestplate = ItemStack.EMPTY;
      ItemStack savedOffhandBeforeRocket = ItemStack.EMPTY;
      boolean holdingRocketOffhand = false;
      long rocketPropUntilTick = 0L;
      Vec3 customTarget = null;
      long customTargetUntilTick = 0L;
      Vec3 landingSpot = null;
      Vec3 lastPlayerPos = null;
      long lastPlayerPosTick = 0L;
      Vec3 lastPlayerRealVel = Vec3.ZERO;
      Vec3 lastFlightFwd = null;
      int boxedCollisionTicks = 0;
      long takeoffBlockedUntilTick = 0L;
   }
}

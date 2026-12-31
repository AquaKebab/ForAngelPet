package com.boryaaddon.ai;

import com.boryaaddon.skills.AddonBranch;
import com.boryaaddon.skills.AddonSkill;
import com.boryaaddon.skills.AddonSkillsData;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.world.Container;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Blaze;
import net.minecraft.world.entity.monster.Ghast;
import net.minecraft.world.entity.monster.MagmaCube;
import net.minecraft.world.entity.monster.zombie.ZombifiedPiglin;
import net.minecraft.world.entity.monster.skeleton.WitherSkeleton;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.monster.hoglin.Hoglin;
import net.minecraft.world.entity.monster.piglin.Piglin;
import net.minecraft.world.entity.monster.Strider;
import net.minecraft.world.entity.monster.Zoglin;
import net.minecraft.world.entity.monster.piglin.PiglinBrute;
import net.minecraft.server.MinecraftServer;

public final class BoryaNetherUpgradeHelper {
   private static final Map<UUID, BoryaNetherUpgradeHelper.State> STATES = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> RECENT_KILL_REWARDS = new ConcurrentHashMap<>();

   private BoryaNetherUpgradeHelper() {
   }

   public static void clearAll() {
      STATES.clear();
      RECENT_KILL_REWARDS.clear();
   }

   public static void tickNetherUpgrade(BoryaEntity var0, ServerLevel var1, ServerPlayer var2, long var3) {
      if (var0 != null && var1 != null && Level.NETHER.equals(var1.dimension())) {
         if (!var0.погиб() && !var0.вОбмороке() && !var0.isSleeping()) {
            BoryaNetherUpgradeHelper.State var5 = STATES.computeIfAbsent(var0.getUUID(), var0x -> new BoryaNetherUpgradeHelper.State());
            MinecraftServer var6 = var1.getServer();
            if (var6 != null && var3 >= var5.nextAutoDiscoverTick) {
               var5.nextAutoDiscoverTick = var3 + 80L;
               AddonSkillsData var7 = AddonSkillsData.get(var6);
               if (!AddonSkillsData.isDiscovered(AddonBranch.NETHER)) {
                  var7.discoverBranch(var6, AddonBranch.NETHER);
                  var7.addXp(var6, AddonBranch.NETHER, 15);
               }
            }

            if (var6 != null && PiglinBarterHelper.isBarteringActive(var0) && var3 >= var5.nextBarterXpTick) {
               var5.nextBarterXpTick = var3 + 160L;
               AddonSkillsData var8 = AddonSkillsData.get(var6);
               var8.discoverBranch(var6, AddonBranch.NETHER);
               var8.addXp(var6, AddonBranch.NETHER, 10);
            }

            if ((AddonSkillsData.has(AddonSkill.NETHER_GHAST_SENSE) || AddonSkillsData.has(AddonSkill.NETHER_LORD))
               && !var0.isPassenger()
               && var3 >= var5.nextHoglinDodgeTick) {
               var5.nextHoglinDodgeTick = var3 + 8L;
               tryHoglinMatadorDodge(var0, var1, var2, var5, var3);
            }

            if ((AddonSkillsData.has(AddonSkill.NETHER_HEAT_FUR) || AddonSkillsData.has(AddonSkill.NETHER_LORD)) && var3 >= var5.nextStriderTick) {
               var5.nextStriderTick = var3 + 15L;
               tryStriderCompanion(var0, var1, var6, var2, var5, var3);
            }

            if (AddonSkillsData.has(AddonSkill.NETHER_PIGLIN_BARTER) && var3 >= var5.nextGoldEquipTick) {
               var5.nextGoldEquipTick = var3 + 40L;
               tryGoldArmorVsPiglins(var0, var1, var2, var5, var3);
            }

            if (var3 >= var5.nextWitherCureTick) {
               var5.nextWitherCureTick = var3 + 35L;
               tickWitherAndHazardAlerts(var0, var1, var2, var5, var3);
            }
         }
      }
   }

   public static void onEntityDeath(LivingEntity var0, DamageSource var1) {
      if (var0 != null && var0.level() instanceof ServerLevel var2 && Level.NETHER.equals(var2.dimension())) {
         int var11 = netherMobXp(var0);
         if (var11 > 0) {
            MinecraftServer var4 = var2.getServer();
            if (var4 != null) {
               long var5 = var2.getGameTime();
               Long var7 = RECENT_KILL_REWARDS.put(var0.getUUID(), var5);
               if (var7 == null || var5 - var7 >= 40L) {
                  if (RECENT_KILL_REWARDS.size() > 128) {
                     RECENT_KILL_REWARDS.entrySet().removeIf(var2x -> var5 - var2x.getValue() > 400L);
                  }

                  boolean var8 = var1 != null && var1.getEntity() instanceof BoryaEntity;
                  boolean var9 = var8
                     || !var2.getEntitiesOfClass(
                           BoryaEntity.class,
                           var0.getBoundingBox().inflate(24.0),
                           var0x -> var0x != null && var0x.isAlive() && !var0x.погиб() && !var0x.вОбмороке()
                        )
                        .isEmpty();
                  if (var9) {
                     AddonSkillsData var10 = AddonSkillsData.get(var4);
                     var10.discoverBranch(var4, AddonBranch.NETHER);
                     var10.addXp(var4, AddonBranch.NETHER, var8 ? var11 + 8 : var11);
                  }
               }
            }
         }
      }
   }

   public static void onGhastFireballDeflected(BoryaEntity var0, ServerLevel var1) {
      if (var0 != null && var1 != null && var1.getServer() != null) {
         AddonSkillsData var2 = AddonSkillsData.get(var1.getServer());
         var2.discoverBranch(var1.getServer(), AddonBranch.NETHER);
         var2.addXp(var1.getServer(), AddonBranch.NETHER, 20);
      }
   }

   public static void onNetherSniffFound(BoryaEntity var0, ServerLevel var1) {
      if (var0 != null && var1 != null && var1.getServer() != null) {
         AddonSkillsData var2 = AddonSkillsData.get(var1.getServer());
         var2.discoverBranch(var1.getServer(), AddonBranch.NETHER);
         var2.addXp(var1.getServer(), AddonBranch.NETHER, 12);
      }
   }

   private static int netherMobXp(LivingEntity var0) {
      if (var0 instanceof Ghast
         || var0 instanceof Blaze
         || var0 instanceof WitherSkeleton
         || var0 instanceof PiglinBrute
         || var0 instanceof Hoglin
         || var0 instanceof Zoglin) {
         return 25;
      } else {
         return !(var0 instanceof MagmaCube) && !(var0 instanceof Piglin) && !(var0 instanceof ZombifiedPiglin) ? 0 : 14;
      }
   }

   private static void tryHoglinMatadorDodge(BoryaEntity var0, ServerLevel var1, ServerPlayer var2, BoryaNetherUpgradeHelper.State var3, long var4) {
      List var6 = var1.getEntitiesOfClass(
         Hoglin.class,
         var0.getBoundingBox().inflate(5.5),
         var2x -> var2x.isAlive()
            && !var2x.isBaby()
            && (var2x.getTarget() == var0 || var2 != null && var2x.getTarget() == var2 || var2x.getDeltaMovement().horizontalDistanceSqr() > 0.015)
      );
      if (!var6.isEmpty()) {
         Hoglin var7 = (Hoglin)var6.get(0);
         Vec3 var8 = var0.position().subtract(var7.position());
         double var9 = Math.hypot(var8.x, var8.z);
         if (!(var9 < 0.1)) {
            double var11 = -var8.z / var9;
            double var13 = var8.x / var9;
            Vec3 var15 = null;

            for (int var19 : new int[]{1, -1}) {
               double var20 = var0.getX() + var11 * var19 * 2.1;
               double var22 = var0.getZ() + var13 * var19 * 2.1;
               BlockPos var24 = BlockPos.containing(var20, var0.getY(), var22);
               if (isSafeGroundStep(var1, var24)) {
                  var15 = new Vec3(var11 * var19, 0.0, var13 * var19);
                  break;
               }
            }

            if (var15 != null) {
               var0.setDeltaMovement(var15.x * 0.42, 0.24, var15.z * 0.42);
               var0.hurtMarked = true;
               PortalAndDimensionHelper.facePointSmoothly(var0, var7.getEyePosition());
               var3.nextHoglinDodgeTick = var4 + 55L;
               var1.sendParticles(ParticleTypes.CLOUD, var0.getX(), var0.getY() + 0.3, var0.getZ(), 5, 0.2, 0.1, 0.2, 0.02);
               if (var4 >= var3.nextHoglinLineTick && !var0.неДоРазговоров()) {
                  var3.nextHoglinLineTick = var4 + 260L;
                  AddonSpeech.speakExact(var0, "Оле-е!! Отскочил от хоглина как настоящий матадор!", "удивление", 7, null, var7.getEyePosition());
               }
            }
         }
      }
   }

   private static void tryStriderCompanion(
      BoryaEntity var0, ServerLevel var1, MinecraftServer var2, ServerPlayer var3, BoryaNetherUpgradeHelper.State var4, long var5
   ) {
      if (var0.getVehicle() instanceof Strider var10) {
         if (!var10.isAlive()) {
            var0.stopRiding();
         } else {
            if (var2 != null && var5 >= var4.nextStriderXpTick) {
               var4.nextStriderXpTick = var5 + 240L;
               AddonSkillsData.get(var2).addXp(var2, AddonBranch.NETHER, 12);
            }

            if (var3 != null && !(var3.getVehicle() instanceof Strider) && var3.onGround()) {
               BlockPos var12 = var0.blockPosition();
               BlockPos var9 = findSafeDrySpotNear(var1, var12, 4);
               if (var9 != null) {
                  var0.stopRiding();
                  var0.snapTo(var9.getX() + 0.5, var9.getY() + 0.05, var9.getZ() + 0.5, var0.getYRot(), var0.getXRot());
                  var0.getNavigation().moveTo(var3, 1.15);
                  return;
               }
            }

            if (var3 != null && var3.getVehicle() instanceof Strider) {
               double var13 = var10.distanceToSqr(var3);
               if (var13 > 16.0 && var13 < 900.0) {
                  var10.getNavigation().moveTo(var3.getX(), var3.getY(), var3.getZ(), 1.15);
               }
            }
         }
      } else if (!var0.isPassenger() && var3 != null && var3.getVehicle() instanceof Strider && !(var3.distanceToSqr(var0) > 324.0)) {
         List var7 = var1.getEntitiesOfClass(
            Strider.class, var0.getBoundingBox().inflate(10.0), var0x -> var0x.isAlive() && !var0x.isBaby() && !var0x.isVehicle()
         );
         if (!var7.isEmpty()) {
            Strider var11 = (Strider)var7.get(0);
            if (var0.distanceToSqr(var11) > 6.25) {
               var0.getNavigation().moveTo(var11, 1.2);
            } else {
               if (var0.startRiding(var11, true)) {
                  var0.getNavigation().stop();
                  var1.playSound(null, var0.blockPosition(), SoundEvents.STRIDER_HAPPY, SoundSource.NEUTRAL, 0.7F, 1.1F);
                  if (var5 >= var4.nextStriderLineTick && !var0.неДоРазговоров()) {
                     var4.nextStriderLineTick = var5 + 1200L;
                     AddonSpeech.speakExact(var0, "Ого, катаемся на лавомерках! Держусь за уши, поехали!", "радость", 9, null, var3.getEyePosition());
                  }
               }
            }
         }
      }
   }

   private static void tryGoldArmorVsPiglins(BoryaEntity var0, ServerLevel var1, ServerPlayer var2, BoryaNetherUpgradeHelper.State var3, long var4) {
      List var6 = var1.getEntitiesOfClass(Piglin.class, var0.getBoundingBox().inflate(14.0), var0x -> var0x.isAlive() && !var0x.isBaby());
      if (!var6.isEmpty()) {
         if (!hasAnyGoldArmor(var0)) {
            boolean var7 = tryEquipGoldFromBag(var0);
            if (var7 && !var0.неДоРазговоров()) {
               var1.playSound(null, var0.blockPosition(), (SoundEvent)SoundEvents.ARMOR_EQUIP_GOLD.comp_349(), SoundSource.NEUTRAL, 0.85F, 1.05F);
               AddonSpeech.speakExact(
                  var0, "Надел золотую вещь из мешка, чтобы пиглины не злились!", "спокойно", 9, null, ((Piglin)var6.get(0)).getEyePosition()
               );
            }
         }

         if (var2 != null && !hasAnyGoldArmor(var2) && var4 >= var3.nextPiglinGoldWarnTick && !var0.неДоРазговоров()) {
            var3.nextPiglinGoldWarnTick = var4 + 1400L;
            AddonSpeech.speakExact(
               var0, "Осторожно! Рядом пиглины, а на тебе нет золота — могут напасть!", "испуг", 11, null, ((Piglin)var6.get(0)).getEyePosition()
            );
         }
      }
   }

   private static void tickWitherAndHazardAlerts(BoryaEntity var0, ServerLevel var1, ServerPlayer var2, BoryaNetherUpgradeHelper.State var3, long var4) {
      MobEffectInstance var6 = var0.getEffect(MobEffects.WITHER);
      if (var6 != null) {
         if (AddonSkillsData.has(AddonSkill.NETHER_LORD)) {
            var0.removeEffect(MobEffects.WITHER);
            var1.sendParticles(ParticleTypes.HEART, var0.getX(), var0.getY() + 1.0, var0.getZ(), 3, 0.25, 0.25, 0.25, 0.02);
         } else if (AddonSkillsData.has(AddonSkill.NETHER_HEAT_FUR) && var6.getDuration() > 40) {
            var0.addEffect(new MobEffectInstance(MobEffects.WITHER, 40, var6.getAmplifier(), var6.isAmbient(), var6.isVisible()));
         }
      }

      if (var2 != null && AddonSkillsData.has(AddonSkill.NETHER_GHAST_SENSE) && var4 >= var3.nextWarnLineTick && !var0.неДоРазговоров()) {
         List var7 = var1.getEntitiesOfClass(
            Mob.class,
            var0.getBoundingBox().inflate(14.0),
            var1x -> var1x.isAlive()
               && (var1x instanceof WitherSkeleton || var1x instanceof Blaze || var1x instanceof PiglinBrute)
               && var0.hasLineOfSight(var1x)
         );
         if (!var7.isEmpty()) {
            Mob var8 = (Mob)var7.get(0);
            var3.nextWarnLineTick = var4 + 380L;
            String var9 = var8 instanceof PiglinBrute
               ? "БЕРЕГИСЬ! Там брутальный пиглин — на золото ему всё равно!"
               : (
                  var8 instanceof WitherSkeleton
                     ? "Аккуратнее, скелет-иссушитель рядом! Не подпускай близко!"
                     : "Слышу ифрита неподалёку — сейчас может стрелять огнём!"
               );
            AddonSpeech.speakExact(var0, var9, "испуг", 11, null, var8.getEyePosition());
         }
      }
   }

   private static boolean hasAnyGoldArmor(LivingEntity var0) {
      for (EquipmentSlot var4 : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
         Item var5 = var0.getItemBySlot(var4).getItem();
         if (var5 == Items.GOLDEN_HELMET || var5 == Items.GOLDEN_CHESTPLATE || var5 == Items.GOLDEN_LEGGINGS || var5 == Items.GOLDEN_BOOTS) {
            return true;
         }
      }

      return false;
   }

   private static boolean tryEquipGoldFromBag(BoryaEntity var0) {
      Container var1 = var0.bag();
      if (var1 == null) {
         return false;
      }

      Item[] var2 = new Item[]{Items.GOLDEN_BOOTS, Items.GOLDEN_HELMET, Items.GOLDEN_LEGGINGS, Items.GOLDEN_CHESTPLATE};
      EquipmentSlot[] var3 = new EquipmentSlot[]{EquipmentSlot.FEET, EquipmentSlot.HEAD, EquipmentSlot.LEGS, EquipmentSlot.CHEST};

      for (int var4 = 0; var4 < var2.length; var4++) {
         Item var5 = var2[var4];
         EquipmentSlot var6 = var3[var4];
         ItemStack var7 = var0.getItemBySlot(var6);
         if (var7.isEmpty()) {
            for (int var8 = 0; var8 < var1.getContainerSize(); var8++) {
               ItemStack var9 = var1.getItem(var8);
               if (!var9.isEmpty() && var9.getItem() == var5) {
                  ItemStack var10 = var9.split(1);
                  if (var9.isEmpty()) {
                     var1.setItem(var8, ItemStack.EMPTY);
                  }

                  var0.setItemSlot(var6, var10);
                  return true;
               }
            }
         }
      }

      return false;
   }

   private static boolean isSafeGroundStep(ServerLevel var0, BlockPos var1) {
      BlockState var2 = var0.getBlockState(var1.below());
      if (var2.isAir() || !var2.getFluidState().isEmpty() || var2.getCollisionShape(var0, var1.below()).isEmpty()) {
         return false;
      } else if (!var2.is(Blocks.LAVA)
         && !var2.is(Blocks.MAGMA_BLOCK)
         && !var2.is(Blocks.FIRE)
         && !var2.is(Blocks.SOUL_FIRE)) {
         BlockState var3 = var0.getBlockState(var1);
         BlockState var4 = var0.getBlockState(var1.above());
         return var3.getCollisionShape(var0, var1).isEmpty()
            && var3.getFluidState().isEmpty()
            && !var3.is(Blocks.LAVA)
            && !var3.is(Blocks.FIRE)
            && !var3.is(Blocks.SOUL_FIRE)
            && var4.getCollisionShape(var0, var1.above()).isEmpty()
            && var4.getFluidState().isEmpty();
      } else {
         return false;
      }
   }

   private static BlockPos findSafeDrySpotNear(ServerLevel var0, BlockPos var1, int var2) {
      BlockPos var3 = null;
      double var4 = Double.MAX_VALUE;

      for (int var6 = -var2; var6 <= var2; var6++) {
         for (int var7 = -var2; var7 <= var2; var7++) {
            for (int var8 = -2; var8 <= 2; var8++) {
               BlockPos var9 = var1.offset(var6, var8, var7);
               if (isSafeGroundStep(var0, var9)) {
                  double var10 = var9.distSqr(var1);
                  if (var10 < var4) {
                     var4 = var10;
                     var3 = var9;
                  }
               }
            }
         }
      }

      return var3;
   }

   private static final class State {
      long nextAutoDiscoverTick;
      long nextGoldEquipTick;
      long nextHoglinDodgeTick;
      long nextHoglinLineTick;
      long nextStriderTick;
      long nextStriderLineTick;
      long nextStriderXpTick;
      long nextBarterXpTick;
      long nextWitherCureTick;
      long nextWarnLineTick;
      long nextPiglinGoldWarnTick;
   }
}

package com.boryaaddon.ai;

import com.boryaaddon.skills.AddonBranch;
import com.boryaaddon.skills.AddonSkill;
import com.boryaaddon.skills.AddonSkillsData;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.skills.OpenSkills;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.throwableitemprojectile.AbstractThrownPotion;
import net.minecraft.world.food.FoodData;
import net.minecraft.world.item.FishingRodItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BambooSaplingBlock;
import net.minecraft.world.level.block.BambooStalkBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.AABB;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.server.level.ServerChunkCache;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.SweetBerryBushBlock;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.entity.CampfireBlockEntity;
import net.minecraft.world.entity.monster.Strider;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.core.component.DataComponents;

public final class FriendshipPerks {
   private static final Map<UUID, double[]> PLAYER_ACTIVITY_TRACK = new ConcurrentHashMap<>();

   private FriendshipPerks() {
   }

   private static boolean isPlayerActivelyPlaying(ServerPlayer var0, long var1) {
      if (var0 == null) {
         return false;
      }

      UUID var3 = var0.getUUID();
      double[] var4 = PLAYER_ACTIVITY_TRACK.get(var3);
      double var5 = var0.getX();
      double var7 = var0.getY();
      double var9 = var0.getZ();
      if (var4 == null) {
         PLAYER_ACTIVITY_TRACK.put(var3, new double[]{var5, var7, var9, var1});
         return false;
      }

      double var11 = (var5 - var4[0]) * (var5 - var4[0]) + (var7 - var4[1]) * (var7 - var4[1]) + (var9 - var4[2]) * (var9 - var4[2]);
      if (!(var11 >= 2.25) && !var0.swinging && !var0.isUsingItem()) {
         return var1 - (long)var4[3] <= 900L;
      }

      var4[0] = var5;
      var4[1] = var7;
      var4[2] = var9;
      var4[3] = var1;
      return true;
   }

   public static void tickSecond(BoryaEntity var0) {
      if (var0.level() instanceof ServerLevel var2 && var0.isAlive() && !var0.погиб() && !var0.вОбмороке()) {
         long var3 = var2.getGameTime();
         AddonBoryaState.Data var5 = AddonBoryaState.of(var0);
         AddonObserver.tickSecond(var0, var2);
         if (OpenSkills.шахта()) {
            tickMineWatchdog(var0, var2, var5, var3);
         }

         BoryaNativePerks.tickSecond(var0, var2, var5, var3);
         if (AddonSkillsData.has(AddonSkill.GARDEN_GREEN_THUMB) && var3 >= var5.nextGreenThumbTick) {
            var5.nextGreenThumbTick = var3 + 80L;
            tickGreenThumb(var0, var2);
         }

         if ((AddonSkillsData.has(AddonSkill.HERD_CARE) || AddonSkillsData.has(AddonSkill.HERD_MILK)) && var3 >= var5.nextHerdCareTick) {
            var5.nextHerdCareTick = var3 + 100L;
            tickHerdAuras(var0, var2);
         }

         if (AddonSkillsData.has(AddonSkill.FISH_COOP) && var3 >= var5.nextFishPerkTick) {
            var5.nextFishPerkTick = var3 + 40L;
            tickFishingPerks(var0, var2);
         }

         ServerPlayer var6 = findNearestPlayer(var2, var0, 16.0);
         if (var6 != null) {
            List var7 = null;
            AddonSkillsData var8 = AddonSkillsData.get(var2.getServer());
            if (var8 != null && isPlayerActivelyPlaying(var6, var3)) {
               if (!var8.state(AddonBranch.FRIEND).discovered) {
                  var5.togetherSeconds++;
                  if (var5.togetherSeconds >= 60) {
                     var5.togetherSeconds = 0;
                     AddonObserver.onFriendshipMoment(var0, var2, 1, true);
                  }
               } else if (var3 >= var5.nextFriendXpTick) {
                  var5.nextFriendXpTick = var3 + 2400L;
                  var8.addXp(var2.getServer(), AddonBranch.FRIEND, 4);
               }
            }

            double var9 = var0.distanceToSqr(var6);
            if (AddonSkillsData.has(AddonSkill.FRIEND_WARMTH) && var9 <= 144.0 && var3 >= var5.nextWarmthTick) {
               var5.nextWarmthTick = var3 + 80L;
               FoodData var11 = var6.getFoodData();
               if (var6.getHealth() < var6.getMaxHealth() && var11.getFoodLevel() >= 10) {
                  var6.heal(1.0F);
                  var6.causeFoodExhaustion(4.0F);
                  if (var11.getSaturationLevel() < 2.0F && var11.getFoodLevel() >= 12) {
                     var11.setFoodLevel(var11.getFoodLevel() - 1);
                     var11.setSaturation(Math.min(var11.getFoodLevel(), var11.getSaturationLevel() + 2.0F));
                  }
               } else if (isNearLitCampfire(var2, var6.blockPosition()) && var11.getFoodLevel() >= 12 && var11.getSaturationLevel() < 4.0F) {
                  var11.setFoodLevel(var11.getFoodLevel() - 1);
                  var11.setSaturation(Math.min(var11.getFoodLevel(), var11.getSaturationLevel() + 2.5F));
               }

               if (var0.getHealth() < var0.getMaxHealth() && !var0.isInPowderSnow && !var0.isFreezing()) {
                  double var12 = var0.meters().value("сытость");
                  if (var12 > 3.0) {
                     var0.heal(1.0F);
                     var0.meters().set("сытость", Math.max(2.5, var12 - 0.18));
                  }
               }

               double var18 = var0.meters().value("отношения");
               if (var18 < 9.5) {
                  var0.meters().set("отношения", Math.min(10.0, var18 + 0.08));
               }

               double var14 = var0.meters().value("энергия");
               if (var14 < 9.5) {
                  var0.meters().set("энергия", Math.min(10.0, var14 + 0.06));
               }
            }

            if (AddonSkillsData.has(AddonSkill.FRIEND_TEAMWORK) && var9 <= 196.0) {
               if (var7 == null) {
                  var7 = var2.getEntitiesOfClass(Monster.class, var0.getBoundingBox().inflate(12.0));
               }

               if (!var7.isEmpty()) {
                  var6.addEffect(new MobEffectInstance(MobEffects.SPEED, 60, 0, true, false));
                  var0.addEffect(new MobEffectInstance(MobEffects.SPEED, 60, 0, true, false));
               }
            }

            if (AddonSkillsData.has(AddonSkill.FRIEND_LUCK)) {
               tickForFriendTier4(var0, var2, var6, var5, var3, var9);
            }

            if (AddonSkillsData.has(AddonSkill.FRIEND_SOULBOUND) && var9 <= 256.0) {
               if (var7 == null) {
                  var7 = var2.getEntitiesOfClass(Monster.class, var0.getBoundingBox().inflate(12.0));
               }

               tickLuckyPartnerTier5(var0, var2, var6, var5, var3, var9, var7);
            }

            if (AddonSkillsData.has(AddonSkill.FRIEND_SHIELD)
               && var9 <= 256.0
               && var6.getHealth() <= var6.getMaxHealth() * 0.4F
               && var3 >= var5.nextShieldTick
               && !ElytraFlightHelper.isFlying(var0)) {
               List var16 = var2.getEntitiesOfClass(
                  Monster.class,
                  var6.getBoundingBox().inflate(12.0),
                  var1 -> var1.isAlive() && var0.hasLineOfSight(var1) && !(var1 instanceof Creeper var2x && HumanCombatAndCreeper.isCreeperSwelling(var2x))
               );
               if (!var16.isEmpty()) {
                  var5.nextShieldTick = var3 + 900L;
                  var6.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 240, 0, false, true));
                  if (!AddonSkillsData.has(AddonSkill.FRIEND_LUCK) && CoreBugFixHooks.canBoryaFight()) {
                     var0.addEffect(new MobEffectInstance(MobEffects.SPEED, 160, 1, false, true));
                     var0.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, 160, 0, false, true));

                     for (Monster var13 : var16) {
                        if (var13 instanceof Mob) {
                           var13.setTarget(var0);
                        }
                     }

                     var0.sendTo(((Monster)var16.get(0)).blockPosition());
                     var0.eyes().лицоРеплики(11, 4.0F);
                     var2.sendParticles(ParticleTypes.ENCHANT, var6.getX(), var6.getY() + 1.0, var6.getZ(), 14, 0.5, 0.6, 0.5, 0.2);
                     var2.playSound((Player)null, var0.blockPosition(), SoundEvents.SHIELD_BLOCK, SoundSource.PLAYERS, 0.9F, 1.15F);
                     AddonSpeech.speakExact(var0, "отойди, я их на себя возьму!", "злой", 11, (String)null, var6.getEyePosition());
                  } else {
                     var2.sendParticles(ParticleTypes.ENCHANT, var6.getX(), var6.getY() + 1.0, var6.getZ(), 10, 0.5, 0.6, 0.5, 0.2);
                  }
               }
            }

            if (AddonSkillsData.has(AddonSkill.FRIEND_SHARE_FOOD)
               && var9 <= 256.0
               && var6.getFoodData().getFoodLevel() <= 11
               && var3 >= var5.nextFoodShareTick
               && !var0.неДоРазговоров()
               && hasSpareFoodInBag(var0.bag())) {
               var5.nextFoodShareTick = var3 + 600L;
               var5.pendingSnackPlayerId = var6.getUUID();
               var5.pendingSnackExpiresTick = var3 + 100L;
            }

            if (AddonSkillsData.has(AddonSkill.FRIEND_WARMTH)
               && var9 <= 16.0
               && var6.isCrouching()
               && var3 >= var5.nextCrouchHangoutTick
               && !var0.неДоРазговоров()
               && !AddonBoryaState.hasAnyOrder(var0)) {
               if (var7 == null) {
                  var7 = var2.getEntitiesOfClass(Monster.class, var0.getBoundingBox().inflate(12.0));
               }

               boolean var17 = true;

               for (Monster var21 : var7) {
                  if (var21 != null && var21.isAlive() && var21.distanceToSqr(var0) <= 100.0) {
                     var17 = false;
                     break;
                  }
               }

               if (var17) {
                  var5.nextCrouchHangoutTick = var3 + 1200L;
                  var5.pendingPetPlayerId = var6.getUUID();
                  var5.pendingPetIsCrouch = true;
                  var5.pendingPetExpiresTick = var3 + 60L;
               }
            }

            if (AddonSkillsData.has(AddonSkill.FRIEND_GIFT) && var9 <= 256.0 && !var0.неДоРазговоров() && var3 >= var5.nextGiftTick) {
               if (var5.nextGiftTick == 0L) {
                  var5.nextGiftTick = var3 + 2400L;
               } else {
                  var5.nextGiftTick = var3 + 4800L;
                  var5.wantToFindGift = true;
               }
            }

            if (AddonSkillsData.has(AddonSkill.FRIEND_ORE_SENSE) && var0.getY() < 52.0 && !var0.неДоРазговоров() && var3 >= var5.nextOrePingTick) {
               var5.nextOrePingTick = var3 + 1100L;
               scanAndAnnounceOre(var0, var2, false);
            }
         }
      }
   }

   public static boolean scanAndAnnounceOre(BoryaEntity var0, ServerLevel var1, boolean var2) {
      if (var0 != null && var1 != null && var0.isAlive() && !var0.погиб() && !var0.вОбмороке() && !var0.isSleeping()) {
         BlockPos var3 = var0.blockPosition();
         BlockPos var4 = null;
         int var5 = 0;
         double var6 = Double.MAX_VALUE;
         String var8 = null;
         int var9 = var3.getX() - 16;
         int var10 = var3.getX() + 16;
         int var11 = Math.max(var1.getMinY(), var3.getY() - 8);
         int var12 = Math.min(var1.getMaxY() - 1, var3.getY() + 8);
         int var13 = var3.getZ() - 16;
         int var14 = var3.getZ() + 16;
         int var15 = var1.getMinSectionY();
         int var16 = var11 >> 4;
         int var17 = var12 >> 4;
         ServerChunkCache var18 = var1.getChunkSource();

         for (int var19 = var9 >> 4; var19 <= var10 >> 4; var19++) {
            int var20 = Math.max(var9, var19 << 4);
            int var21 = Math.min(var10, (var19 << 4) + 15);

            for (int var22 = var13 >> 4; var22 <= var14 >> 4; var22++) {
               LevelChunk var23 = var18.getChunkNow(var19, var22);
               if (var23 != null) {
                  LevelChunkSection[] var24 = var23.getSections();
                  int var25 = Math.max(var13, var22 << 4);
                  int var26 = Math.min(var14, (var22 << 4) + 15);

                  for (int var27 = var16; var27 <= var17; var27++) {
                     int var28 = var27 - var15;
                     if (var28 >= 0 && var28 < var24.length) {
                        LevelChunkSection var29 = var24[var28];
                        if (var29 != null && !var29.hasOnlyAir() && var29.maybeHas(var0x -> orePriority(var0x.getBlock()) > 0)) {
                           int var30 = Math.max(var11, var27 << 4);
                           int var31 = Math.min(var12, (var27 << 4) + 15);

                           for (int var32 = var30; var32 <= var31; var32++) {
                              int var33 = var32 & 15;

                              for (int var34 = var20; var34 <= var21; var34++) {
                                 int var35 = var34 & 15;

                                 for (int var36 = var25; var36 <= var26; var36++) {
                                    Block var37 = var29.getBlockState(var35, var33, var36 & 15).getBlock();
                                    int var38 = orePriority(var37);
                                    if (var38 > 0) {
                                       double var39 = var34 - var3.getX();
                                       double var41 = var32 - var3.getY();
                                       double var43 = var36 - var3.getZ();
                                       double var45 = var39 * var39 + var41 * var41 + var43 * var43;
                                       if (var38 > var5 || var38 == var5 && var45 < var6) {
                                          var5 = var38;
                                          var6 = var45;
                                          var4 = new BlockPos(var34, var32, var36);
                                          var8 = oreRuName(var37);
                                       }
                                    }
                                 }
                              }
                           }
                        }
                     }
                  }
               }
            }
         }

         if (var4 == null) {
            if (var2) {
               AddonSpeech.speakExact(var0, "пусто, рядом вообще ничего ценного не чую", "ворчит", 3, (String)null, (Vec3)null);
            }

            return false;
         } else {
            if (!var0.неДоРазговоров()
               && !var0.вОбмороке()
               && !var0.isSleeping()
               && !var0.isPassenger()
               && !ElytraFlightHelper.isFlying(var0)
               && !CoreBugFixHooks.isPhase8ExclusiveActive(var0)
               && !PortalAndDimensionHelper.hasActivePlayerCommand(var0, var1.getGameTime())) {
               AddonBoryaState.Data var48 = AddonBoryaState.of(var0);
               var48.pendingOrePointPos = var4;
               var48.pendingOrePointName = var8;
               var48.pendingOreExplicit = var2;
               var48.pendingOreExpiresTick = var1.getGameTime() + 80L;
               return true;
            }

            int var47 = (int)Math.round(Math.sqrt(var6));
            String var49 = describeDirection(var3, var4);
            String var50 = describeVertical(var3.getY(), var4.getY());
            AddonSpeech.speakExact(
               var0, "о, чую " + var8 + "! " + var49 + ", блоков " + var47 + var50, "радость", 6, (String)null, Vec3.atCenterOf(var4)
            );
            Vec3 var51 = var0.getEyePosition();
            Vec3 var52 = Vec3.atCenterOf(var4);
            Vec3 var53 = var52.subtract(var51).normalize();

            for (int var54 = 1; var54 <= 8; var54++) {
               Vec3 var56 = var51.add(var53.scale(var54 * 0.75));
               var1.sendParticles(ParticleTypes.END_ROD, var56.x, var56.y, var56.z, 1, 0.05, 0.05, 0.05, 0.01);
            }

            var1.playSound((Player)null, var0.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.NEUTRAL, 0.8F, 1.35F);
            AddonSkillsData var55 = AddonSkillsData.get(var1.getServer());
            if (var55 != null && var2) {
               var55.addXp(var1.getServer(), AddonBranch.FRIEND, 10);
            }

            return true;
         }
      } else {
         return false;
      }
   }

   private static void tickMineWatchdog(BoryaEntity var0, ServerLevel var1, AddonBoryaState.Data var2, long var3) {
      if (var1.dimension() == Level.OVERWORLD && !ElytraFlightHelper.isFlying(var0)) {
         BlockPos var5 = var0.blockPosition();
         boolean var6 = var1.canSeeSky(var5.above()) && var0.getY() >= 56.0;
         ServerPlayer var7 = findNearestPlayer(var1, var0, 64.0);
         if (var0.шахта() != null && var0.шахта().заперта() && var0.шахта() instanceof MineLockAccessor var9) {
            boolean var10 = var7 == null || var1.canSeeSky(var7.blockPosition().above()) && var7.getY() >= 56.0;
            if (var6 && var10) {
               var9.boryaaddon$clearStuckMineLock();
            }
         }

         var2.mineStuckSeconds = 0;
      } else {
         var2.mineStuckSeconds = 0;
      }
   }

   private static BlockPos findSafeCaveSpotNear(ServerLevel var0, BlockPos var1) {
      for (int var2 = 2; var2 <= 4; var2++) {
         for (int var3 = -var2; var3 <= var2; var3++) {
            for (int var4 = -var2; var4 <= var2; var4++) {
               if (Math.abs(var3) == var2 || Math.abs(var4) == var2) {
                  for (int var5 = -2; var5 <= 2; var5++) {
                     BlockPos var6 = var1.offset(var3, var5, var4);
                     if (var0.getFluidState(var6).isEmpty()
                        && var0.getFluidState(var6.below()).isEmpty()
                        && !var0.getBlockState(var6).blocksMotion()
                        && !var0.getBlockState(var6.above()).blocksMotion()) {
                        BlockState var7 = var0.getBlockState(var6.below());
                        if (var7.isFaceSturdy(var0, var6.below(), Direction.UP)
                           && !var7.is(Blocks.MAGMA_BLOCK)
                           && !var7.is(Blocks.CACTUS)) {
                           return var6.immutable();
                        }
                     }
                  }
               }
            }
         }
      }

      return null;
   }

   public static void onCreeperExploded(Creeper var0) {
      HumanCombatAndCreeper.onCreeperExploded(var0);
   }

   public static boolean pingAndHighlightBorya(ServerPlayer var0, double var1) {
      if (var0 != null && SpeechFormatHelper.isPingReady(var0)) {
         ServerLevel var3 = var0.level();
         BoryaEntity var4 = BoryaMultiplayerHelper.findOwnedBoryaAcrossServer(var3.getServer(), var0.getUUID());
         if (var4 != null && var4.level() != var3) {
            SpeechFormatHelper.recordPing(var0);
            String var14 = var4.level().dimension() == Level.NETHER
               ? "в Аду"
               : (var4.level().dimension() == Level.END ? "в Энде" : "в Обычном мире");
            var0.sendSystemMessage(
               Component.literal(
                  "§6[Боря] §eТвой Боря сейчас "
                     + var14
                     + " (§7X="
                     + var4.blockPosition().getX()
                     + " Y="
                     + var4.blockPosition().getY()
                     + " Z="
                     + var4.blockPosition().getZ()
                     + "§e)!"
               )
            );
            return true;
         }

         double var5 = var4 != null ? var4.distanceToSqr(var0) : Double.MAX_VALUE;
         if (var4 == null) {
            double var7 = Math.max(var1, 256.0);
            List var9 = var3.getEntitiesOfClass(BoryaEntity.class, var0.getBoundingBox().inflate(var7), LivingEntity::isAlive);
            var5 = var7 * var7;

            for (BoryaEntity var11 : var9) {
               if (!BoryaMultiplayerHelper.isOwnedByOther(var11, var0)) {
                  double var12 = var11.distanceToSqr(var0);
                  if (var12 <= var5) {
                     var5 = var12;
                     var4 = var11;
                  }
               }
            }
         }

         if (var4 == null) {
            var0.sendSystemMessage(Component.literal("§6[Боря] §cТвой Боря сейчас в выгруженных чанках (слишком далеко)!"));
            return false;
         }

         if (!var4.погиб() && !var4.вОбмороке()) {
            SpeechFormatHelper.recordPing(var0);
            var4.addEffect(new MobEffectInstance(MobEffects.GLOWING, 400, 0, false, false));

            for (int var16 = 0; var16 < 6; var16++) {
               var3.sendParticles(
                  ParticleTypes.END_ROD, var4.getX(), var4.getY() + 0.5 + var16 * 0.55, var4.getZ(), 2, 0.2, 0.1, 0.2, 0.02
               );
            }

            var3.sendParticles(ParticleTypes.WAX_ON, var4.getX(), var4.getY() + 1.1, var4.getZ(), 14, 0.45, 0.6, 0.45, 0.05);
            var3.playSound((Player)null, var0.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.85F, 1.35F);
            var3.playSound((Player)null, var0.blockPosition(), SoundEvents.CAT_AMBIENT, SoundSource.PLAYERS, 0.7F, 1.05F);
            var3.playSound((Player)null, var4.blockPosition(), SoundEvents.CAT_AMBIENT, SoundSource.NEUTRAL, 1.0F, 1.05F);
            int var17 = (int)Math.round(Math.sqrt(var5));
            String var18 = describeDirection8(var0.blockPosition(), var4.blockPosition());
            String var20 = describeVertical(var0.blockPosition().getY(), var4.blockPosition().getY());
            var0.sendSystemMessage(
               Component.literal(
                  "§6[Боря] §eПодсвечен на 20 сек! §7(" + var17 + " бл., " + var18 + var20 + ", Y=" + var4.blockPosition().getY() + ")"
               )
            );
            if (!var4.погиб() && !var4.вОбмороке() && !var4.isSleeping()) {
               var4.eyes().смотреть(var0.getEyePosition(), true);
               AddonSpeech.speak(var4, AddonSpeech.Group.PING_RESPONSE, var0.getEyePosition(), true, 80L);
               BoryaCaveEscapeHelper.scheduleFairCallRescue(var4, var3, var0);
            }

            return true;
         } else {
            int var15 = (int)Math.round(Math.sqrt(var5));
            String var8 = describeDirection8(var0.blockPosition(), var4.blockPosition());
            String var19 = describeVertical(var0.blockPosition().getY(), var4.blockPosition().getY());
            var0.sendSystemMessage(
               Component.literal(
                  "§6[Боря] §cБоря сейчас без сознания и не откликается (§7"
                     + var15
                     + " бл., "
                     + var8
                     + var19
                     + ", X="
                     + var4.blockPosition().getX()
                     + " Y="
                     + var4.blockPosition().getY()
                     + " Z="
                     + var4.blockPosition().getZ()
                     + "§c)"
               )
            );
            return false;
         }
      } else {
         return false;
      }
   }

   public static void tickFast(BoryaEntity var0) {
      HumanCombatAndCreeper.tickFast(var0);
   }

   private static void tickAntiCreeperUrgent(BoryaEntity var0, ServerLevel var1, AddonBoryaState.Data var2, long var3) {
      HumanCombatAndCreeper.tickAntiCreeperUrgent(var0, var1, var2, var3);
   }

   private static void tickForFriendTier4(BoryaEntity var0, ServerLevel var1, ServerPlayer var2, AddonBoryaState.Data var3, long var4, double var6) {
      HumanCombatAndCreeper.tickForFriendTier4(var0, var1, var2, var3, var4, var6);
   }

   private static void tickLuckyPartnerTier5(
      BoryaEntity var0, ServerLevel var1, ServerPlayer var2, AddonBoryaState.Data var3, long var4, double var6, List<Monster> var8
   ) {
      if (var6 <= 196.0) {
         var2.addEffect(new MobEffectInstance(MobEffects.LUCK, 80, 0, true, false));
      }

      double var9 = var0.meters().value("отношения");
      if (var9 < 9.9) {
         var0.meters().set("отношения", Math.min(10.0, var9 + 0.15));
      }

      double var11 = var0.meters().value("энергия");
      if (var11 < 9.8) {
         var0.meters().set("энергия", Math.min(10.0, var11 + 0.12));
      }

      if (var8 != null && !var8.isEmpty()) {
         var2.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, 60, 0, true, false));
         var0.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, 60, 0, true, false));
      }

      if (var6 <= 144.0 && var2.getHealth() <= var2.getMaxHealth() * 0.5F && var4 >= var3.nextMedicPotionTick) {
         ItemStack var13 = takeHealingSplashFromBag(var0.bag());
         if (!var13.isEmpty()) {
            var3.nextMedicPotionTick = var4 + 240L;
            AbstractThrownPotion var14 = new AbstractThrownPotion(var1, var0);
            var14.setItem(var13);
            Vec3 var15 = var2.getEyePosition().subtract(var0.getEyePosition());
            double var16 = Math.hypot(var15.x, var15.z);
            var14.shoot(var15.x, var15.y + var16 * 0.22, var15.z, 0.75F, 4.0F);
            var1.addFreshEntity(var14);
            var0.swing(InteractionHand.MAIN_HAND);
            var1.playSound((Player)null, var0.blockPosition(), SoundEvents.SPLASH_POTION_THROW, SoundSource.NEUTRAL, 0.7F, 1.0F);
            AddonSpeech.speakExact(var0, "лови зелье, подлечись скорее!", "радость", 9, (String)null, var2.getEyePosition());
         }
      }
   }

   private static ItemStack takeHealingSplashFromBag(Container var0) {
      for (int var1 = 0; var1 < var0.getContainerSize(); var1++) {
         ItemStack var2 = var0.getItem(var1);
         if (!var2.isEmpty() && (var2.is(Items.SPLASH_POTION) || var2.is(Items.LINGERING_POTION))) {
            PotionContents var3 = (PotionContents)var2.get(DataComponents.POTION_CONTENTS);
            if (var3 != null) {
               boolean var4 = false;

               for (MobEffectInstance var6 : var3.getAllEffects()) {
                  if (var6.getEffect().equals(MobEffects.INSTANT_HEALTH) || var6.getEffect().equals(MobEffects.REGENERATION)) {
                     var4 = true;
                     break;
                  }
               }

               if (var4) {
                  ItemStack var7 = var2.split(1);
                  if (var2.isEmpty()) {
                     var0.setItem(var1, ItemStack.EMPTY);
                  }

                  var0.setChanged();
                  return var7;
               }
            }
         }
      }

      return ItemStack.EMPTY;
   }

   public static boolean trySoulboundSave(ServerPlayer var0) {
      return trySoulboundSave(var0, null);
   }

   public static boolean trySoulboundSave(ServerPlayer var0, DamageSource var1) {
      if (var0 == null || !AddonSkillsData.has(AddonSkill.FRIEND_SOULBOUND)) {
         return false;
      }

      if (var1 != null && var1.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
         return false;
      }

      if (var0.level() instanceof ServerLevel var3) {
         if (var0.getY() < var3.getMinY() - 32.0) {
            return false;
         }

         List var4 = var3.getEntitiesOfClass(
            BoryaEntity.class,
            var0.getBoundingBox().inflate(24.0),
            var1x -> var1x.isAlive()
               && !var1x.погиб()
               && !var1x.вОбмороке()
               && !var1x.isSleeping()
               && BoryaMultiplayerHelper.isOwnedByOrUnowned(var1x, var0)
         );
         if (var4.isEmpty()) {
            return false;
         }

         long var5 = var3.getGameTime();
         var4.sort((var1x, var2) -> {
            boolean var3x = var0.getUUID().equals(BoryaMultiplayerHelper.getOwnerUuid(var1x));
            boolean var4x = var0.getUUID().equals(BoryaMultiplayerHelper.getOwnerUuid(var2));
            if (var3x != var4x) {
               return var3x ? -1 : 1;
            } else {
               return Double.compare(var1x.distanceToSqr(var0), var2.distanceToSqr(var0));
            }
         });

         for (BoryaEntity var8 : var4) {
            AddonBoryaState.Data var9 = AddonBoryaState.of(var8);
            if (var5 >= var9.nextSoulboundTick) {
               var9.nextSoulboundTick = var5 + 12000L;
               var0.setHealth(4.0F);
               var0.removeAllEffects();
               var0.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 160, 1));
               var0.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, 100, 1));
               var0.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 160, 0));
               var3.sendParticles(ParticleTypes.TOTEM_OF_UNDYING, var0.getX(), var0.getY() + 1.0, var0.getZ(), 32, 0.6, 0.8, 0.6, 0.25);
               var3.playSound((Player)null, var0.blockPosition(), SoundEvents.TOTEM_USE, SoundSource.PLAYERS, 0.85F, 1.15F);
               AddonSpeech.speakExact(var8, "эй! не вздумай тут помирать! вытащил тебя", "урон", 5, (String)null, var0.getEyePosition());
               return true;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   private static void tickGreenThumb(BoryaEntity var0, ServerLevel var1) {
      BlockPos var2 = var0.blockPosition();
      int var3 = 0;

      for (int var4 = 0; var4 < 28 && var3 < 2; var4++) {
         int var8 = var1.getRandom().nextInt(21) - 10;
         int var9 = var1.getRandom().nextInt(5) - 2;
         int var10 = var1.getRandom().nextInt(21) - 10;
         BlockPos var5 = var2.offset(var8, var9, var10);
         BlockState var6 = var1.getBlockState(var5);
         Block var7 = var6.getBlock();
         if ((
               var7 instanceof CropBlock var11 && !var11.isMaxAge(var6)
                  || var7 instanceof SweetBerryBushBlock && (Integer)var6.getValue(SweetBerryBushBlock.AGE) < 3
                  || var7 instanceof SaplingBlock
                  || var7 instanceof BambooStalkBlock
                  || var7 instanceof BambooSaplingBlock
            )
            && var7 instanceof BonemealableBlock var12
            && var12.isValidBonemealTarget(var1, var5, var6)) {
            var12.performBonemeal(var1, var1.getRandom(), var5, var6);
            var1.sendParticles(ParticleTypes.HAPPY_VILLAGER, var5.getX() + 0.5, var5.getY() + 0.5, var5.getZ() + 0.5, 3, 0.25, 0.2, 0.25, 0.02);
            var3++;
         }
      }
   }

   private static void tickHerdAuras(BoryaEntity var0, ServerLevel var1) {
      AABB var2 = var0.getBoundingBox().inflate(14.0, 5.0, 14.0);
      boolean var3 = AddonSkillsData.has(AddonSkill.HERD_CARE);
      boolean var4 = AddonSkillsData.has(AddonSkill.HERD_MILK);

      for (Animal var6 : var1.getEntitiesOfClass(
         Animal.class, var2, var0x -> var0x.isAlive() && !(var0x instanceof Enemy) && !(var0x instanceof Strider)
      )) {
         if (var3) {
            if (var6.getHealth() < var6.getMaxHealth()) {
               var6.heal(1.5F);
               var1.sendParticles(ParticleTypes.HEART, var6.getX(), var6.getY() + 0.8, var6.getZ(), 2, 0.25, 0.2, 0.25, 0.02);
            }

            if (var6 instanceof AgeableMob && var6.isBaby()) {
               var6.ageUp(10);
               var1.sendParticles(ParticleTypes.HAPPY_VILLAGER, var6.getX(), var6.getY() + 0.65, var6.getZ(), 2, 0.22, 0.2, 0.22, 0.02);
            }
         }

         if (var4 && var6.getAge() > 0) {
            var6.setAge(Math.max(0, var6.getAge() - 100));
         }
      }
   }

   private static void tickFishingPerks(BoryaEntity var0, ServerLevel var1) {
      ServerPlayer var2 = findNearestPlayer(var1, var0, 14.0);
      if (var2 != null && AddonSkillsData.has(AddonSkill.FISH_COOP)) {
         boolean var3 = var2.fishing != null
            || var2.getMainHandItem().getItem() instanceof FishingRodItem
            || var2.getOffhandItem().getItem() instanceof FishingRodItem;
         if (var3) {
            var2.addEffect(new MobEffectInstance(MobEffects.LUCK, 80, 0, true, false));
         }
      }
   }

   private static boolean isNearLitCampfire(ServerLevel var0, BlockPos var1) {
      return CoreBugFixHooks.hasBlockEntityNearby(var0, var1, 6, 2, 2, var0x -> {
         if (!(var0x instanceof CampfireBlockEntity)) {
            return false;
         }

         BlockState var1x = var0x.getBlockState();
         return var1x.hasProperty(CampfireBlock.LIT) && (Boolean)var1x.getValue(CampfireBlock.LIT);
      });
   }

   private static ServerPlayer findNearestPlayer(ServerLevel var0, BoryaEntity var1, double var2) {
      ServerPlayer var4 = null;
      double var5 = var2 * var2;

      for (ServerPlayer var8 : var0.players()) {
         if (!var8.isSpectator() && var8.isAlive() && BoryaMultiplayerHelper.isOwnedByOrUnowned(var1, var8)) {
            double var9 = var8.distanceToSqr(var1);
            if (var9 < var5) {
               var5 = var9;
               var4 = var8;
            }
         }
      }

      return var4;
   }

   static boolean isSafeGiftFood(ItemStack var0) {
      return var0 != null && !var0.isEmpty() && var0.has(DataComponents.FOOD)
         ? !var0.is(Items.ROTTEN_FLESH)
            && !var0.is(Items.SPIDER_EYE)
            && !var0.is(Items.POISONOUS_POTATO)
            && !var0.is(Items.PUFFERFISH)
            && !var0.is(Items.CHORUS_FRUIT)
            && !var0.is(Items.SUSPICIOUS_STEW)
            && !var0.is(Items.CHICKEN)
            && !var0.is(Items.GOLDEN_APPLE)
            && !var0.is(Items.ENCHANTED_GOLDEN_APPLE)
            && !var0.is(Items.OMINOUS_BOTTLE)
         : false;
   }

   static boolean hasSpareFoodInBag(Container var0) {
      int var1 = 0;

      for (int var2 = 0; var2 < var0.getContainerSize(); var2++) {
         ItemStack var3 = var0.getItem(var2);
         if (isSafeGiftFood(var3)) {
            var1 += var3.getCount();
            if (var1 >= 3) {
               return true;
            }
         }
      }

      return false;
   }

   static ItemStack takeSpareFoodFromBag(Container var0) {
      int var1 = 0;

      for (int var2 = 0; var2 < var0.getContainerSize(); var2++) {
         ItemStack var3 = var0.getItem(var2);
         if (isSafeGiftFood(var3)) {
            var1 += var3.getCount();
         }
      }

      if (var1 < 3) {
         return ItemStack.EMPTY;
      }

      for (int var5 = 0; var5 < var0.getContainerSize(); var5++) {
         ItemStack var6 = var0.getItem(var5);
         if (isSafeGiftFood(var6)) {
            ItemStack var4 = var6.split(1);
            if (var6.isEmpty()) {
               var0.setItem(var5, ItemStack.EMPTY);
            }

            var0.setChanged();
            return var4;
         }
      }

      return ItemStack.EMPTY;
   }

   private static void tossItemToward(ServerLevel var0, BoryaEntity var1, Player var2, ItemStack var3) {
      ItemEntity var4 = new ItemEntity(var0, var1.getX(), var1.getEyeY() - 0.2, var1.getZ(), var3);
      Vec3 var5 = var2.position().add(0.0, 0.6, 0.0).subtract(var1.getEyePosition()).normalize().scale(0.32);
      var4.setDeltaMovement(var5.x, Math.max(0.15, var5.y), var5.z);
      var4.setPickUpDelay(10);
      var0.addFreshEntity(var4);
   }

   private static int orePriority(Block var0) {
      if (var0 == Blocks.ANCIENT_DEBRIS) {
         return 6;
      } else if (var0 == Blocks.DIAMOND_ORE || var0 == Blocks.DEEPSLATE_DIAMOND_ORE) {
         return 5;
      } else if (var0 == Blocks.EMERALD_ORE || var0 == Blocks.DEEPSLATE_EMERALD_ORE) {
         return 4;
      } else if (var0 == Blocks.GOLD_ORE || var0 == Blocks.DEEPSLATE_GOLD_ORE || var0 == Blocks.NETHER_GOLD_ORE) {
         return 3;
      } else if (var0 != Blocks.LAPIS_ORE && var0 != Blocks.DEEPSLATE_LAPIS_ORE && var0 != Blocks.REDSTONE_ORE && var0 != Blocks.DEEPSLATE_REDSTONE_ORE) {
         return var0 != Blocks.IRON_ORE && var0 != Blocks.DEEPSLATE_IRON_ORE ? 0 : 1;
      } else {
         return 2;
      }
   }

   private static String oreRuName(Block var0) {
      if (var0 == Blocks.ANCIENT_DEBRIS) {
         return "древние обломки";
      } else if (var0 == Blocks.DIAMOND_ORE || var0 == Blocks.DEEPSLATE_DIAMOND_ORE) {
         return "алмазы";
      } else if (var0 == Blocks.EMERALD_ORE || var0 == Blocks.DEEPSLATE_EMERALD_ORE) {
         return "изумруды";
      } else if (var0 == Blocks.GOLD_ORE || var0 == Blocks.DEEPSLATE_GOLD_ORE || var0 == Blocks.NETHER_GOLD_ORE) {
         return "золото";
      } else if (var0 != Blocks.LAPIS_ORE && var0 != Blocks.DEEPSLATE_LAPIS_ORE) {
         return var0 != Blocks.REDSTONE_ORE && var0 != Blocks.DEEPSLATE_REDSTONE_ORE ? "железо" : "редстоун";
      } else {
         return "лазурит";
      }
   }

   static String describeDirection(BlockPos var0, BlockPos var1) {
      int var2 = var1.getX() - var0.getX();
      int var3 = var1.getZ() - var0.getZ();
      if (Math.abs(var2) <= 2 && Math.abs(var3) <= 2) {
         return "прямо тут";
      } else if (Math.abs(var2) > Math.abs(var3)) {
         return var2 > 0 ? "на восток" : "на запад";
      } else {
         return var3 > 0 ? "на юг" : "на север";
      }
   }

   static String describeDirection8(BlockPos var0, BlockPos var1) {
      int var2 = var1.getX() - var0.getX();
      int var3 = var1.getZ() - var0.getZ();
      if (var2 * var2 + var3 * var3 <= 9) {
         return "совсем рядом";
      } else {
         double var4 = Math.toDegrees(Math.atan2(var3, var2));
         if (var4 >= -22.5 && var4 < 22.5) {
            return "на восток";
         } else if (var4 >= 22.5 && var4 < 67.5) {
            return "на юго-восток";
         } else if (var4 >= 67.5 && var4 < 112.5) {
            return "на юг";
         } else if (var4 >= 112.5 && var4 < 157.5) {
            return "на юго-запад";
         } else if (var4 >= 157.5 || var4 < -157.5) {
            return "на запад";
         } else if (var4 >= -157.5 && var4 < -112.5) {
            return "на северо-запад";
         } else {
            return var4 >= -112.5 && var4 < -67.5 ? "на север" : "на северо-восток";
         }
      }
   }

   static String describeVertical(int var0, int var1) {
      int var2 = var1 - var0;
      if (var2 >= 3) {
         return ", выше";
      } else {
         return var2 <= -3 ? ", ниже" : "";
      }
   }
}

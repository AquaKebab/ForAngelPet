package com.boryaaddon.ai;

import com.boryaaddon.skills.AddonBranch;
import com.boryaaddon.skills.AddonSkill;
import com.boryaaddon.skills.AddonSkillsData;
import java.util.Iterator;
import java.util.List;
import java.util.UUID;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.skills.OpenSkills;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.chicken.Chicken;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.SweetBerryBushBlock;
import net.minecraft.core.component.DataComponents;

public final class AddonObserver {
   private static final long OBS_COOLDOWN_TICKS = 220L;

   private AddonObserver() {
   }

   public static void tickSecond(BoryaEntity var0, ServerLevel var1) {
      if (!var0.вОбмороке() && !var0.isSleeping()) {
         long var2 = var1.getGameTime();
         AddonBoryaState.Data var4 = AddonBoryaState.of(var0);
         if (var4.crouchUntilTick > 0L && var2 >= var4.crouchUntilTick) {
            var4.crouchUntilTick = 0L;
            var0.присесть(false);
         }

         AddonSkillsData var5 = AddonSkillsData.get(var1.getServer());
         if (var5 != null) {
            AddonSkillsData.BranchState var6 = var5.state(AddonBranch.GARDEN);
            if (!var6.discovered && var6.observations >= 14 && OpenSkills.инструменты() >= 1) {
               completeDiscovery(var0, var1, var5, AddonBranch.GARDEN, "инструменты есть, с грядками разобрался. могу помогать в огороде! (Садовничество в K)");
            }
         }

         int var7 = var0.tickCount / 20;
         if (var7 % 3 == 0) {
            watchNearbyAnimals(var0, var1, var4, var5);
         } else if (var7 % 3 == 1) {
            watchNearbyCropsAndTrees(var0, var1, var4, var5);
         } else {
            watchCompanionMoments(var0, var1, var4);
         }
      }
   }

   public static void onPlayerHerdAction(BoryaEntity var0, ServerLevel var1, Animal var2, String var3) {
      AddonSkillsData var4 = AddonSkillsData.get(var1.getServer());
      if (var4 != null && !var0.вОбмороке() && !var0.isSleeping()) {
         long var5 = var1.getGameTime();
         AddonBoryaState.Data var7 = AddonBoryaState.of(var0);
         AddonSkillsData.BranchState var8 = var4.state(AddonBranch.HERD);
         Vec3 var9 = var2.getEyePosition();
         if (var8.discovered) {
            if (var5 >= var7.nextHerdObsTick) {
               var7.nextHerdObsTick = var5 + 100L;
               var4.addXp(var1.getServer(), AddonBranch.HERD, "milk".equals(var3) ? 3 : 2);
            }

            if ("feed".equals(var3)
               && AddonSkillsData.has(AddonSkill.HERD_FEED)
               && var5 >= var7.nextCoopFeedTick
               && var7.coopFeedPartnerId == null
               && !AddonBoryaState.hasAnyOrder(var0)
               && !var0.неДоРазговоров()) {
               List var10 = var1.getEntitiesOfClass(
                  var2.getClass(),
                  var2.getBoundingBox().inflate(10.0),
                  var1x -> var1x != var2 && var1x.isAlive() && var1x.getAge() == 0 && var1x.canFallInLove() && !var1x.isInLove()
               );
               if (!var10.isEmpty() && !AddonBoryaState.findInBagOrChest(var0, var2::isFood, 0).isEmpty()) {
                  var7.coopFeedPartnerId = ((Animal)var10.get(0)).getUUID();
                  var7.coopFeedExpiresTick = var5 + 80L;
                  var7.nextCoopFeedTick = var5 + 500L;
                  return;
               }
            }

            if (var1.getRandom().nextFloat() < 0.16F) {
               AddonSpeech.speak(var0, AddonSpeech.Group.HERD_WORK_CHATTER, var9, false, 520L);
            }
         } else if (var5 >= var7.nextHerdObsTick) {
            var7.nextHerdObsTick = var5 + 220L;
            boolean var12 = "shear".equals(var3) || "milk".equals(var3);
            int var11 = var4.recordObservation(AddonBranch.HERD, 1, var12);
            if (var11 >= 14) {
               if (!var8.sawSpecialEvent) {
                  AddonSpeech.speakExact(
                     var0, "почти перестал их бояться. покажи ещё разок как стричь, доить или как мелкие появляются", "вопрос", 8, "INSPECT_CROUCH", var9
                  );
               } else {
                  completeDiscovery(var0, var1, var4, AddonBranch.HERD, "ладно, больше не боюсь. могу помогать со скотом! (Животноводство в K)");
               }
            } else if ("shear".equals(var3)) {
               AddonSpeech.speak(var0, AddonSpeech.Group.HERD_SHEAR, var9, true, 160L);
            } else if ("milk".equals(var3)) {
               AddonSpeech.speak(var0, AddonSpeech.Group.HERD_MILK, var9, true, 160L);
            } else if (var11 <= 5) {
               AddonSpeech.speak(var0, AddonSpeech.Group.HERD_SCARED, var9, true, 160L);
            } else {
               AddonSpeech.speak(var0, AddonSpeech.Group.HERD_CURIOUS, var9, true, 160L);
            }
         }
      }
   }

   public static void onPlayerGardenAction(BoryaEntity var0, ServerLevel var1, BlockPos var2, String var3) {
      AddonSkillsData var4 = AddonSkillsData.get(var1.getServer());
      if (var4 != null && !var0.вОбмороке() && !var0.isSleeping()) {
         long var5 = var1.getGameTime();
         AddonBoryaState.Data var7 = AddonBoryaState.of(var0);
         AddonSkillsData.BranchState var8 = var4.state(AddonBranch.GARDEN);
         Vec3 var9 = Vec3.atCenterOf(var2);
         if (var8.discovered) {
            if (var5 >= var7.nextGardenObsTick) {
               var7.nextGardenObsTick = var5 + 60L;
               var4.addXp(var1.getServer(), AddonBranch.GARDEN, "bonemeal".equals(var3) ? 2 : 1);
            }

            if ("bonemeal".equals(var3) && var1.getRandom().nextFloat() < 0.25F) {
               AddonSpeech.speak(var0, AddonSpeech.Group.GARDEN_BONEMEAL_SHOCK, var9, false, 520L);
            }
         } else if (var5 >= var7.nextGardenObsTick) {
            var7.nextGardenObsTick = var5 + 220L;
            boolean var10 = "bonemeal".equals(var3);
            int var11 = var4.recordObservation(AddonBranch.GARDEN, 1, var10 || "harvest".equals(var3));
            if (var11 >= 14) {
               if (OpenSkills.инструменты() < 1) {
                  AddonSpeech.speakExact(
                     var0, "с грядками я вроде понял, но сначала научи деревянным инструментам в Боре (K)", "вопрос", 8, "INSPECT_CROUCH", var9
                  );
               } else {
                  completeDiscovery(var0, var1, var4, AddonBranch.GARDEN, "разобрался с огородом, можно браться за грядки! (Садовничество в K)");
               }
            } else if (var10) {
               AddonSpeech.speak(var0, AddonSpeech.Group.GARDEN_BONEMEAL_SHOCK, var9, true, 160L);
            } else if (var11 <= 5) {
               AddonSpeech.speak(var0, AddonSpeech.Group.GARDEN_CONFUSED, var9, true, 160L);
            } else if (var11 <= 9) {
               AddonSpeech.speak(var0, AddonSpeech.Group.GARDEN_GROW_SHOCK, var9, true, 160L);
            } else {
               AddonSpeech.speak(var0, AddonSpeech.Group.GARDEN_CURIOUS, var9, true, 160L);
            }
         }
      }
   }

   public static void onFriendshipMoment(BoryaEntity var0, ServerLevel var1, int var2, boolean var3) {
      AddonSkillsData var4 = AddonSkillsData.get(var1.getServer());
      if (var4 != null && !var0.вОбмороке() && !var0.isSleeping()) {
         long var5 = var1.getGameTime();
         AddonBoryaState.Data var7 = AddonBoryaState.of(var0);
         AddonSkillsData.BranchState var8 = var4.state(AddonBranch.FRIEND);
         ServerPlayer var9 = null;
         double var10 = 256.0;

         for (ServerPlayer var13 : var1.players()) {
            if (var13 != null && var13.isAlive() && !var13.isSpectator()) {
               double var14 = var13.distanceToSqr(var0);
               if (var14 < var10) {
                  var10 = var14;
                  var9 = var13;
               }
            }
         }

         if (var8.discovered) {
            if (var5 >= var7.nextFriendObsTick) {
               var7.nextFriendObsTick = var5 + 80L;
               int var16 = Math.max(3, var2 * 5);
               int var18 = var8.level;
               int var19 = var8.xp;
               var4.addXp(var1.getServer(), AddonBranch.FRIEND, var16);
               int var15 = var8.level > var18 ? Math.max(1, var16) : Math.max(0, var8.xp - var19);
               if (var9 != null && var15 > 0) {
                  var9.displayClientMessage(Component.literal("§d❤ §fДружба §a+" + var15 + " XP"), true);
               }
            }

            if (var2 >= 2 && var1.getRandom().nextFloat() < 0.25F) {
               AddonReactTask.queue(var0, "CELEBRATE_HOP", var0.position(), 9);
            }
         } else if (var5 >= var7.nextFriendObsTick) {
            var7.nextFriendObsTick = var5 + 40L;
            int var17 = var4.recordObservation(AddonBranch.FRIEND, Math.max(1, var2), var2 >= 2);
            if (var17 >= 8) {
               completeDiscovery(var0, var1, var4, AddonBranch.FRIEND, "слушай, ты реально мой лучший друг. спасибо что берёшь с собой (Дружба в K)");
               var1.sendParticles(ParticleTypes.HEART, var0.getX(), var0.getY() + 1.4, var0.getZ(), 14, 0.5, 0.5, 0.5, 0.05);
            } else {
               if (var9 != null) {
                  var9.displayClientMessage(Component.literal("§d❤ §fБоря привязывается к тебе... §e(" + Math.min(8, var17) + "/8 до ветки Дружба)"), true);
               }

               if (var3 && var17 % 3 == 0) {
                  AddonSpeech.speak(var0, AddonSpeech.Group.FRIEND_WARM, var0.position(), false, 360L);
               }
            }
         }
      }
   }

   private static void watchNearbyAnimals(BoryaEntity var0, ServerLevel var1, AddonBoryaState.Data var2, AddonSkillsData var3) {
      AABB var4 = var0.getBoundingBox().inflate(14.0, 5.0, 14.0);
      List var5 = var1.getEntitiesOfClass(Animal.class, var4, LivingEntity::isAlive);
      boolean var6 = var2.trackedAnimals.isEmpty();
      long var7 = var1.getGameTime();
      if (var7 >= var2.nextAmbientReactTick) {
         List var9 = var1.getEntitiesOfClass(
            ItemEntity.class,
            var4,
            var1x -> var1x.isAlive()
               && var1x.getItem().is(Items.EGG)
               && var1x.getAge() < 60
               && !var2.seenEggDrops.contains(var1x.getUUID())
         );
         if (!var9.isEmpty() && !var1.getEntitiesOfClass(Chicken.class, var4).isEmpty()) {
            ItemEntity var18 = (ItemEntity)var9.get(0);
            var2.seenEggDrops.add(var18.getUUID());
            var2.nextAmbientReactTick = var7 + 420L;
            AddonSpeech.speak(var0, AddonSpeech.Group.HERD_EGG_LAID, var18.position(), true, 160L);
            if (var3 != null && !var3.state(AddonBranch.HERD).discovered) {
               var3.recordObservation(AddonBranch.HERD, 1, false);
            }

            return;
         }
      }

      for (Animal var10 : var5) {
         UUID var11 = var10.getUUID();
         boolean var12 = var10.isBaby();
         Boolean var13 = var2.trackedAnimals.put(var11, var12);
         if (!var6 && var13 == null && var12) {
            var1.sendParticles(ParticleTypes.HEART, var10.getX(), var10.getY() + 0.85, var10.getZ(), 3, 0.25, 0.2, 0.25, 0.03);
            if (var3 != null && !var3.state(AddonBranch.HERD).discovered) {
               int var19 = var3.recordObservation(AddonBranch.HERD, 2, true);
               if (var19 >= 14) {
                  completeDiscovery(var0, var1, var3, AddonBranch.HERD, "ой какой миленький! всё, я больше не боюсь (Животноводство в K)");
               } else {
                  AddonSpeech.speak(var0, AddonSpeech.Group.HERD_BABY_BORN, var10.getEyePosition(), true, 180L);
               }
            } else {
               AddonSpeech.speak(var0, AddonSpeech.Group.HERD_BABY_BORN, var10.getEyePosition(), false, 360L);
               if (var3 != null) {
                  var3.addXp(var1.getServer(), AddonBranch.HERD, 3);
               }
            }

            return;
         }

         if (!var6 && Boolean.TRUE.equals(var13) && !var12) {
            if (var3 != null && !var3.state(AddonBranch.HERD).discovered) {
               int var14 = var3.recordObservation(AddonBranch.HERD, 2, true);
               if (var14 >= 14) {
                  completeDiscovery(var0, var1, var3, AddonBranch.HERD, "ОФИГЕТЬ ОНО ВЫРОСЛО! ладно, я должен в этом разобраться (Животноводство в K)");
               } else {
                  AddonSpeech.speak(var0, AddonSpeech.Group.HERD_BABY_GREW_UP, var10.getEyePosition(), true, 180L);
               }
            } else {
               AddonSpeech.speak(var0, AddonSpeech.Group.HERD_BABY_GREW_UP, var10.getEyePosition(), true, 260L);
               if (var3 != null) {
                  var3.addXp(var1.getServer(), AddonBranch.HERD, 5);
               }
            }

            return;
         }

         if (var10.isInLove() && var7 >= var2.reactedInLove.getOrDefault(var11, 0L) && var7 >= var2.nextAmbientReactTick) {
            var2.reactedInLove.put(var11, var7 + 1800L);
            var2.nextAmbientReactTick = var7 + 360L;
            AddonSpeech.speak(var0, AddonSpeech.Group.HERD_IN_LOVE, var10.getEyePosition(), true, 180L);
            return;
         }
      }

      if (var2.trackedAnimals.size() > 64) {
         var2.trackedAnimals.clear();

         for (Animal var17 : var5) {
            var2.trackedAnimals.put(var17.getUUID(), var17.isBaby());
         }
      }

      if (var2.seenEggDrops.size() > 48) {
         var2.seenEggDrops.clear();
      }
   }

   private static void watchNearbyCropsAndTrees(BoryaEntity var0, ServerLevel var1, AddonBoryaState.Data var2, AddonSkillsData var3) {
      BlockPos var4 = var0.blockPosition();
      long var5 = var1.getGameTime();
      boolean var7 = var2.watchedCrops.isEmpty();
      Iterator var8 = var2.watchedSaplings.iterator();

      while (var8.hasNext()) {
         BlockPos var9 = (BlockPos)var8.next();
         if (var9.distSqr(var4) > 484.0) {
            var8.remove();
         } else {
            BlockState var10 = var1.getBlockState(var9);
            if (!(var10.getBlock() instanceof SaplingBlock)) {
               var8.remove();
               if (var10.is(BlockTags.LOGS)) {
                  AddonSpeech.speak(var0, AddonSpeech.Group.GARDEN_TREE_SHOCK, Vec3.atCenterOf(var9).add(0.0, 1.5, 0.0), true, 180L);
                  if (var3 != null && !var3.state(AddonBranch.GARDEN).discovered) {
                     int var11 = var3.recordObservation(AddonBranch.GARDEN, 2, true);
                     if (var11 >= 14 && OpenSkills.инструменты() >= 1) {
                        completeDiscovery(var0, var1, var3, AddonBranch.GARDEN, "ИЗ ПАЛКИ ВЫРОСЛО ДЕРЕВО! всё, я в теме (Садовничество в K)");
                     }
                  } else if (var3 != null) {
                     var3.addXp(var1.getServer(), AddonBranch.GARDEN, 4);
                  }

                  return;
               }
            }
         }
      }

      Iterator var17 = var2.watchedFarmland.iterator();

      while (var17.hasNext()) {
         BlockPos var18 = (BlockPos)var17.next();
         if (var18.distSqr(var4) > 324.0) {
            var17.remove();
         } else {
            BlockState var21 = var1.getBlockState(var18);
            if (!var21.is(Blocks.FARMLAND)) {
               var17.remove();
               if (var21.is(Blocks.DIRT) && var5 >= var2.nextAmbientReactTick) {
                  var2.nextAmbientReactTick = var5 + 360L;
                  AddonSpeech.speak(var0, AddonSpeech.Group.GARDEN_TRAMPLE, Vec3.atCenterOf(var18), true, 180L);
                  return;
               }
            }
         }
      }

      for (int var19 = 0; var19 < 18; var19++) {
         BlockPos var22 = var4.offset(
            var1.getRandom().nextInt(17) - 8, var1.getRandom().nextInt(5) - 2, var1.getRandom().nextInt(17) - 8
         );
         BlockState var12 = var1.getBlockState(var22);
         BlockPos var13 = var22.immutable();
         if (var12.getBlock() instanceof SaplingBlock && var2.watchedSaplings.size() < 24) {
            var2.watchedSaplings.add(var13);
         } else if (var12.is(Blocks.FARMLAND) && var2.watchedFarmland.size() < 32) {
            var2.watchedFarmland.add(var13);
         } else {
            int var14 = cropAge(var12);
            if (var14 >= 0) {
               Integer var15 = var2.watchedCrops.put(var13, var14);
               if (!var7 && var15 != null && var14 > var15 && isFullyGrown(var12) && var5 >= var2.nextAmbientReactTick) {
                  var2.nextAmbientReactTick = var5 + 420L;
                  if (var3 != null && !var3.state(AddonBranch.GARDEN).discovered) {
                     int var16 = var3.recordObservation(AddonBranch.GARDEN, 1, true);
                     if (var16 >= 14 && OpenSkills.инструменты() >= 1) {
                        completeDiscovery(
                           var0, var1, var3, AddonBranch.GARDEN, "ОФИГЕТЬ оно прямо передо мной выросло! всё, могу сам сажать (Садовничество в K)"
                        );
                     } else {
                        AddonSpeech.speak(var0, AddonSpeech.Group.GARDEN_GROW_SHOCK, Vec3.atCenterOf(var13), true, 200L);
                     }
                  } else {
                     AddonSpeech.speak(var0, AddonSpeech.Group.GARDEN_GROW_SHOCK, Vec3.atCenterOf(var13), false, 480L);
                  }

                  return;
               }
            }
         }
      }

      if (var2.watchedCrops.size() > 80) {
         Iterator var20 = var2.watchedCrops.entrySet().iterator();

         while (var20.hasNext() && var2.watchedCrops.size() > 40) {
            var20.next();
            var20.remove();
         }
      }
   }

   private static void watchCompanionMoments(BoryaEntity var0, ServerLevel var1, AddonBoryaState.Data var2) {
      long var3 = var1.getGameTime();
      ServerPlayer var5 = null;
      double var6 = 196.0;

      for (ServerPlayer var9 : var1.players()) {
         if (!var9.isSpectator()) {
            double var10 = var9.distanceToSqr(var0);
            if (var10 < var6) {
               var6 = var10;
               var5 = var9;
            }
         }
      }

      if (var5 != null) {
         if (var5.getHealth() <= 7.0F && var3 >= var2.nextLowHpWarnTick) {
            var2.nextLowHpWarnTick = var3 + 1100L;
            AddonSpeech.speak(var0, AddonSpeech.Group.FRIEND_WORRY, var5.getEyePosition(), true, 180L);
         } else {
            boolean var16 = var1.dimension() == Level.OVERWORLD && BoryaBugfixes281Helper.canSeeOutsideSky(var1, var0.blockPosition());
            long var17 = var1.getDayTime() % 24000L;
            long var11 = var1.getDayTime() / 24000L;
            if (var16 && var17 >= 50L && var17 <= 500L && var11 > 0L && var2.lastDawnDay != var11 && var3 >= var2.nextAmbientReactTick) {
               var2.lastDawnDay = var11;
               var2.nextAmbientReactTick = var3 + 500L;
               AddonSpeech.speak(var0, AddonSpeech.Group.FRIEND_DAWN, var5.getEyePosition(), false, 240L);
            } else if (var16 && var1.isThundering() && var3 >= var2.nextAmbientReactTick && var1.getRandom().nextFloat() < 0.06F) {
               var2.nextAmbientReactTick = var3 + 1500L;
               AddonSpeech.speak(var0, AddonSpeech.Group.FRIEND_THUNDER, var5.getEyePosition(), false, 400L);
            } else if (var16 && var17 >= 12500L && var17 <= 13600L && var2.lastNightDay != var11 && var3 >= var2.nextAmbientReactTick) {
               var2.lastNightDay = var11;
               var2.nextAmbientReactTick = var3 + 500L;
               AddonSpeech.speak(var0, AddonSpeech.Group.NIGHT_FALL, var5.getEyePosition(), false, 240L);
            } else if (var16 && var1.isRainingAt(var0.blockPosition()) && !var1.isThundering() && var3 >= var2.nextRainReactTick) {
               var2.nextRainReactTick = var3 + 2200L;
               AddonSpeech.speak(var0, AddonSpeech.Group.RAIN_COMPLAINT, var5.getEyePosition(), false, 260L);
            } else if (var5.isUsingItem() && var5.getUseItem().has(DataComponents.FOOD) && var3 >= var2.nextEatReactTick) {
               var2.nextEatReactTick = var3 + 900L;
               AddonSpeech.speak(var0, AddonSpeech.Group.PLAYER_EATING_NEARBY, var5.getEyePosition(), false, 200L);
            } else if (var5.fishing != null && var3 >= var2.nextFishWatchReactTick) {
               var2.nextFishWatchReactTick = var3 + 260L;
               Vec3 var13 = var5.fishing.position();
               var0.eyes().разглядывать(var13, 70);
               AddonSkillsData var14 = AddonSkillsData.get(var1.getServer());
               if (var14 != null && !var14.state(AddonBranch.FISH).discovered) {
                  int var15 = var14.recordObservation(AddonBranch.FISH, 1, false);
                  if (var15 >= 14) {
                     completeDiscovery(
                        var0, var1, var14, AddonBranch.FISH, "всё, я понял как эта палка с верёвкой работает! дай удочку и наловлю нам ужин (Рыбалка в K)"
                     );
                  } else {
                     AddonSpeech.speak(var0, AddonSpeech.Group.FISH_WATCH_CAST, var13, false, 240L);
                  }
               } else if (var1.getRandom().nextFloat() < 0.14F) {
                  AddonSpeech.speak(var0, AddonSpeech.Group.FISH_WATCH_CAST, var13, false, 520L);
               }
            } else if (var2.nextCasualChatTick == 0L) {
               var2.nextCasualChatTick = var3 + 1200L + var1.getRandom().nextInt(1200);
            } else if (var3 >= var2.nextCasualChatTick && !AddonBoryaState.hasAnyOrder(var0) && var0.getTarget() == null && !var0.неДоРазговоров()) {
               var2.nextCasualChatTick = var3 + 2600L + var1.getRandom().nextInt(1800);
               AddonSpeech.speak(var0, AddonSpeech.Group.CASUAL_CHATTER, var5.getEyePosition(), false, 300L);
            }
         }
      }
   }

   public static void onPlayerFishingCatch(BoryaEntity var0, ServerLevel var1, ServerPlayer var2, Vec3 var3) {
      AddonSkillsData var4 = AddonSkillsData.get(var1.getServer());
      if (var4 != null && !var0.вОбмороке() && !var0.isSleeping()) {
         long var5 = var1.getGameTime();
         AddonBoryaState.Data var7 = AddonBoryaState.of(var0);
         AddonSkillsData.BranchState var8 = var4.state(AddonBranch.FISH);
         Vec3 var9 = var3 != null ? var3 : var2.getEyePosition();
         if (var8.discovered) {
            if (var5 >= var7.nextFishObsTick) {
               var7.nextFishObsTick = var5 + 60L;
               int var10 = AddonSkillsData.has(AddonSkill.FISH_MASTER) ? 7 : 5;
               var4.addXp(var1.getServer(), AddonBranch.FISH, var10);
            }

            if (var1.getRandom().nextFloat() < 0.3F) {
               AddonSpeech.speak(var0, AddonSpeech.Group.FISH_PLAYER_CATCH, var9, false, 360L);
            }
         } else if (var5 >= var7.nextFishObsTick) {
            var7.nextFishObsTick = var5 + 140L;
            int var11 = var4.recordObservation(AddonBranch.FISH, 3, true);
            if (var11 >= 14) {
               completeDiscovery(var0, var1, var4, AddonBranch.FISH, "РЫБА!! всё, я тоже хочу так уметь! дай удочку (Рыбалка в K)");
            } else {
               AddonSpeech.speak(var0, AddonSpeech.Group.FISH_PLAYER_CATCH, var9, true, 160L);
            }
         }
      }
   }

   public static void onPlayerFedFish(BoryaEntity var0, ServerLevel var1, ServerPlayer var2) {
      AddonSkillsData var3 = AddonSkillsData.get(var1.getServer());
      if (var3 != null && !var0.вОбмороке() && !var0.isSleeping()) {
         long var4 = var1.getGameTime();
         AddonBoryaState.Data var6 = AddonBoryaState.of(var0);
         if (var4 >= var6.nextFishObsTick) {
            var6.nextFishObsTick = var4 + 120L;
            AddonSkillsData.BranchState var7 = var3.state(AddonBranch.FISH);
            if (var7.discovered) {
               var3.addXp(var1.getServer(), AddonBranch.FISH, 3);
            } else {
               int var8 = var3.recordObservation(AddonBranch.FISH, 1, false);
               if (var8 >= 14) {
                  completeDiscovery(var0, var1, var3, AddonBranch.FISH, "ммм, какая вкусная рыба! пора мне самому научиться её ловить (Рыбалка в K)");
               }
            }
         }
      }
   }

   private static void completeDiscovery(BoryaEntity var0, ServerLevel var1, AddonSkillsData var2, AddonBranch var3, String var4) {
      if (var2.discoverBranch(var1.getServer(), var3)) {
         var1.sendParticles(ParticleTypes.HAPPY_VILLAGER, var0.getX(), var0.getY() + 1.2, var0.getZ(), 18, 0.5, 0.6, 0.5, 0.1);
         AddonSpeech.speakExact(var0, var4, "радость", 9, "CELEBRATE_HOP", var0.position());
      }
   }

   private static int cropAge(BlockState var0) {
      if (var0.getBlock() instanceof CropBlock var2) {
         return var2.getAge(var0);
      } else {
         return var0.getBlock() instanceof SweetBerryBushBlock ? (Integer)var0.getValue(SweetBerryBushBlock.AGE) : -1;
      }
   }

   private static boolean isFullyGrown(BlockState var0) {
      if (var0.getBlock() instanceof CropBlock var2) {
         return var2.isMaxAge(var0);
      } else {
         return var0.getBlock() instanceof SweetBerryBushBlock ? (Integer)var0.getValue(SweetBerryBushBlock.AGE) >= 3 : false;
      }
   }
}

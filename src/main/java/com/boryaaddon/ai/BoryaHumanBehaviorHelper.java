package com.boryaaddon.ai;

import com.boryaaddon.network.BoryaPetNetwork;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.meter.Tiredness;
import net.donila.friend.move.Move;
import net.donila.friend.move.Route;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BasePressurePlateBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CactusBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.HitResult;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.block.StainedGlassPaneBlock;
import net.minecraft.world.level.block.StainedGlassBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.WebBlock;
import net.minecraft.world.level.block.WitherRoseBlock;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.block.entity.JukeboxBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.SweetBerryBushBlock;
import net.minecraft.world.level.block.entity.CampfireBlockEntity;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.entity.Pose;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.pathfinder.Node;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.Direction.Plane;
import net.minecraft.world.phys.HitResult.Type;

public final class BoryaHumanBehaviorHelper {
   private static final Random RNG = new Random();
   private static final Map<UUID, BoryaHumanBehaviorHelper.HumanState> STATES = new ConcurrentHashMap<>();
   private static final double[] AHEAD_DISTS = new double[]{0.0, 1.0, 2.0, 2.8};
   private static final double[] LATS = new double[]{0.0, 0.26, -0.26};
   private static Field buddyStatesField;
   private static Field buddyNextCrouchField;
   private static Field buddyCrouchUntilField;
   private static boolean buddyReflectInit;
   private static Field emoStatesField;
   private static Field emoSadUntilField;
   private static Field emoRecentHitsField;
   private static Field emoForgivenField;
   private static boolean emoReflectInit;
   private static final String[] CROUCH_GREET_LINES = new String[]{
      "Привет! Я тоже так умею!", "О, здороваемся по-нашему!", "Присед засчитан!", "Хех, привет-привет!", "Понял, вижу тебя!"
   };
   private static final String[] WAVE_BACK_LINES = new String[]{"Привет!", "Ага, я тут!", "Хех, помахал в ответ!", "Чё как?", "Я рядом!"};
   private static final String[] RAIN_WINDOW_SAD_LINES = new String[]{
      "Эх, опять этот дождь. Даже не погулять...",
      "Льёт как из ведра. Придётся дома сидеть.",
      "Когда уже дождь кончится? Хочу на улицу...",
      "Мокро там, лапы промокнут. Посижу пока тут."
   };
   private static final String[] CROUCH_SULK_LINES = new String[]{
      "Хмф. Приседаниями не подкупишь. Сначала извинись.", "Не буду я с тобой приседать, я обиделся.", "Угу, вижу тебя. Но я все еще дуюсь."
   };
   private static final String[] CROUCH_MELT_LINES = new String[]{
      "Ладно, ладно, смешно приседаешь. Мир!",
      "Ох, ну тебя! Невозможно на тебя долго дуться. Мир!",
      "Хех, ладно, сдаюсь! Приседания сработали, больше не злюсь!"
   };
   private static final String[] PLAYER_SAD_COMFORT_LINES = new String[]{
      "Эй, не грусти. Я тут рядом, хочешь просто посижу с тобой?",
      "Мрр, иди обниму или погладь за ушком. Все наладится!",
      "Бывают тяжелые дни, понимаю. Но ты не один, мы прорвемся!",
      "Не вешай нос! Давай передохнем или сходим за вкусной рыбкой!"
   };
   private static final String[] INSULT_SULK_LINES = new String[]{
      "Эй! Обидно вообще-то! Я между прочим стараюсь!",
      "Хмф! Вот так вот, да? Ну и ладно, я обиделся!",
      "Не говори так! У кота тоже чувства есть!",
      "Ладно. Пойду тогда подуюсь в сторонке, раз я плохой."
   };
   private static final String[] INSULT_ANGRY_LINES = new String[]{
      "Фыр! Хватит уже дразниться, я правда злюсь!",
      "Ну все, усы набок! Не разговариваю с тобой, пока не извинишься!",
      "Шшш! Не смей так обзываться, сам ты вредный!"
   };
   private static final String[] APOLOGY_FORGIVE_LINES = new String[]{
      "Мурр! Ладно, прощаю! Мир и больше не ссоримся!",
      "Вот сразу бы так! Все, я уже не обижаюсь!",
      "Хех, спасибо! Конечно мир, ты же мой лучший друг!",
      "Ладно, ушки снова торчком! Забыли и погнали дальше!"
   };
   private static final String[] AFFECTION_CUTE_LINES = new String[]{
      "Мррр! Спасибо, у меня аж хвостик виляет!",
      "Ой, как приятно! Я тут весь растаял, мур!",
      "Хе-хе, мурр! С тобой мне всегда тепло и уютно!",
      "Мяу! Когда ты так говоришь, я самый счастливый кот на свете!"
   };

   private BoryaHumanBehaviorHelper() {
   }

   public static void clearAll() {
      STATES.clear();
   }

   public static void onEntityRemoved(BoryaEntity var0) {
      if (var0 != null) {
         BoryaHumanBehaviorHelper.HumanState var1 = STATES.remove(var0.getUUID());
         if (var1 != null) {
            cancelBagRummage(var0, var1);
            cancelRainWindowGaze(var1);
         }
      }
   }

   public static BoryaHumanBehaviorHelper.Mood getMood(BoryaEntity var0) {
      if (var0 == null) {
         return BoryaHumanBehaviorHelper.Mood.CALM;
      }

      BoryaHumanBehaviorHelper.HumanState var1 = STATES.get(var0.getUUID());
      if (var1 == null) {
         return BoryaHumanBehaviorHelper.Mood.CALM;
      }

      if (var0.level() instanceof ServerLevel var2 && var1.mood != BoryaHumanBehaviorHelper.Mood.CALM && var2.getGameTime() > var1.moodUntilTick) {
         var1.mood = BoryaHumanBehaviorHelper.Mood.CALM;
      }

      return var1.mood;
   }

   public static boolean canSprintJumpInMood(BoryaEntity var0) {
      if (var0 == null) {
         return false;
      }

      BoryaHumanBehaviorHelper.Mood var1 = getMood(var0);
      if (var1 != BoryaHumanBehaviorHelper.Mood.SAD && var1 != BoryaHumanBehaviorHelper.Mood.SULKING) {
         if (var0.getMaxHealth() > 0.0F && var0.getHealth() < var0.getMaxHealth() * 0.35F) {
            return false;
         }

         try {
            if (Tiredness.шагом(var0)) {
               return false;
            }
         } catch (Throwable var4) {
         }

         try {
            if (var0.meters() != null && var0.meters().value("энергия") < 2.5) {
               return false;
            }
         } catch (Throwable var3) {
         }

         return true;
      } else {
         return false;
      }
   }

   private static boolean isSpecialNavBlock(BlockState var0) {
      if (var0 == null) {
         return false;
      }

      Block var1 = var0.getBlock();
      return !(var1 instanceof DoorBlock) && !(var1 instanceof FenceGateBlock) && !(var1 instanceof TrapDoorBlock) && !(var1 instanceof BasePressurePlateBlock)
         ? var0.is(BlockTags.CLIMBABLE) || var0.is(BlockTags.PRESSURE_PLATES)
         : true;
   }

   private static boolean isHazardFootOrHeadBlock(BlockState var0) {
      if (var0 == null) {
         return false;
      }

      Block var1 = var0.getBlock();
      return var0.is(Blocks.FIRE)
         || var0.is(Blocks.SOUL_FIRE)
         || var0.is(Blocks.CAMPFIRE)
         || var0.is(Blocks.SOUL_CAMPFIRE)
         || var0.is(Blocks.POWDER_SNOW)
         || var0.is(Blocks.COBWEB)
         || var0.is(Blocks.WITHER_ROSE)
         || var1 instanceof CactusBlock
         || var1 instanceof SweetBerryBushBlock
         || var1 instanceof WitherRoseBlock
         || var1 instanceof WebBlock;
   }

   private static boolean isHazardFloorBlock(BlockState var0) {
      if (var0 == null) {
         return false;
      }

      Block var1 = var0.getBlock();
      return var0.is(Blocks.MAGMA_BLOCK)
         || var0.is(Blocks.FIRE)
         || var0.is(Blocks.SOUL_FIRE)
         || var0.is(Blocks.CAMPFIRE)
         || var0.is(Blocks.SOUL_CAMPFIRE)
         || var1 instanceof CactusBlock;
   }

   private static boolean isFlatWalkMove(ServerLevel var0, Move var1, int var2) {
      if (var1 != null && var1.from() != null && var1.to() != null) {
         if (var1.kind() != Move.Kind.WALK && var1.kind() != Move.Kind.DIAGONAL) {
            return false;
         }

         if (var1.from().getY() != var2 || var1.to().getY() != var2) {
            return false;
         }

         if (var1.breaks() != null && !var1.breaks().isEmpty()) {
            return false;
         }

         if (!var0.isLoaded(var1.to())) {
            return false;
         }

         BlockState var3 = var0.getBlockState(var1.to());
         BlockState var4 = var0.getBlockState(var1.to().above());
         return !isSpecialNavBlock(var3) && !isSpecialNavBlock(var4) && !isHazardFootOrHeadBlock(var3) && !isHazardFootOrHeadBlock(var4);
      } else {
         return false;
      }
   }

   private static boolean isTileColumnSafeForRun(ServerLevel var0, MutableBlockPos var1, int var2, int var3, int var4) {
      var1.set(var2, var3, var4);
      if (!var0.isLoaded(var1)) {
         return false;
      }

      BlockState var5 = var0.getBlockState(var1);
      if (var5.isAir()
         || var5.getFluidState().isEmpty() && var5.getCollisionShape(var0, var1).isEmpty() && !isSpecialNavBlock(var5) && !isHazardFootOrHeadBlock(var5)) {
         var1.setY(var3 + 1);
         BlockState var6 = var0.getBlockState(var1);
         if (var6.isAir()
            || var6.getFluidState().isEmpty() && var6.getCollisionShape(var0, var1).isEmpty() && !isSpecialNavBlock(var6) && !isHazardFootOrHeadBlock(var6)) {
            var1.setY(var3 - 1);
            BlockState var7 = var0.getBlockState(var1);
            return var7.isAir() || !var7.getFluidState().isEmpty() || isHazardFloorBlock(var7)
               ? false
               : var7.isSolidRender(var0, var1) || !var7.getCollisionShape(var0, var1).isEmpty();
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   private static boolean isStraightChordSafe(ServerLevel var0, BoryaEntity var1, Vec3 var2, int var3) {
      double var4 = var1.getX();
      double var6 = var1.getZ();
      double var8 = var2.x - var4;
      double var10 = var2.z - var6;
      double var12 = Math.hypot(var8, var10);
      if (var12 < 0.25) {
         return true;
      }

      double var14 = var8 / var12;
      double var16 = var10 / var12;
      double var18 = -var16;
      double var20 = var14;
      int var22 = Math.max(2, (int)Math.ceil(var12 / 0.65));
      MutableBlockPos var23 = new MutableBlockPos();
      int var24 = Integer.MIN_VALUE;
      int var25 = Integer.MIN_VALUE;

      for (int var26 = 1; var26 <= var22; var26++) {
         double var27 = var12 * ((double)var26 / var22);
         double var29 = var4 + var14 * var27;
         double var31 = var6 + var16 * var27;
         int var33 = Mth.floor(var29);
         int var34 = Mth.floor(var31);
         if (var33 != var24 || var34 != var25) {
            var24 = var33;
            var25 = var34;
            if (!isTileColumnSafeForRun(var0, var23, var33, var3, var34)) {
               return false;
            }
         }

         int var35 = Mth.floor(var29 + var18 * 0.3);
         int var36 = Mth.floor(var31 + var20 * 0.3);
         if ((var35 != var33 || var36 != var34) && !isTileColumnSafeForRun(var0, var23, var35, var3, var36)) {
            return false;
         }

         int var37 = Mth.floor(var29 - var18 * 0.3);
         int var38 = Mth.floor(var31 - var20 * 0.3);
         if ((var37 != var33 || var38 != var34) && (var37 != var35 || var38 != var36) && !isTileColumnSafeForRun(var0, var23, var37, var3, var38)) {
            return false;
         }
      }

      return true;
   }

   private static boolean hasClearSprintJumpRunway(ServerLevel var0, BoryaEntity var1, Vec3 var2, int var3) {
      double var4 = var2.x - var1.getX();
      double var6 = var2.z - var1.getZ();
      double var8 = Math.hypot(var4, var6);
      if (var8 < 2.6) {
         return false;
      }

      double var10 = var4 / var8;
      double var12 = var6 / var8;
      double var14 = -var12;
      double var16 = var10;
      MutableBlockPos var18 = new MutableBlockPos();

      for (double var22 : AHEAD_DISTS) {
         double var24 = var1.getX() + var10 * var22;
         double var26 = var1.getZ() + var12 * var22;

         for (double var31 : LATS) {
            int var33 = Mth.floor(var24 + var14 * var31);
            int var34 = Mth.floor(var26 + var16 * var31);
            if (!var0.isLoaded(var18.set(var33, var3, var34))) {
               return false;
            }

            for (int var35 = 0; var35 <= 3; var35++) {
               var18.set(var33, var3 + var35, var34);
               BlockState var36 = var0.getBlockState(var18);
               if (!var36.isAir()
                  && (
                     !var36.getFluidState().isEmpty()
                        || !var36.getCollisionShape(var0, var18).isEmpty()
                        || isSpecialNavBlock(var36)
                        || isHazardFootOrHeadBlock(var36)
                  )) {
                  return false;
               }
            }

            if (var22 > 0.1) {
               var18.set(var33, var3 - 1, var34);
               BlockState var37 = var0.getBlockState(var18);
               if (var37.isAir()
                  || !var37.getFluidState().isEmpty()
                  || isHazardFloorBlock(var37)
                  || !var37.isSolidRender(var0, var18) && var37.getCollisionShape(var0, var18).isEmpty()) {
                  return false;
               }
            }
         }
      }

      return true;
   }

   public static int advancePassedFlatSteps(BoryaEntity var0, Route var1, int var2) {
      if (var0 != null && var1 != null && var0.level() instanceof ServerLevel var3) {
         while (var2 >= 0 && var2 < var1.size() - 1) {
            Move var23 = var1.move(var2);
            Move var5 = var1.move(var2 + 1);
            if (var23 == null || var5 == null) {
               break;
            }

            int var6 = var23.to().getY();
            if (!isFlatWalkMove(var3, var23, var6) || !isFlatWalkMove(var3, var5, var6) || Math.abs(var0.getY() - var6) > 1.6) {
               break;
            }

            Vec3 var7 = Vec3.atBottomCenterOf(var23.to());
            Vec3 var8 = Vec3.atBottomCenterOf(var5.to());
            Vec3 var9 = Vec3.atBottomCenterOf(var23.from());
            double var10 = Math.hypot(var0.getX() - var7.x, var0.getZ() - var7.z);
            double var12 = Math.hypot(var0.getX() - var8.x, var0.getZ() - var8.z);
            boolean var14 = var10 <= 0.78;
            if (!var14 && var10 <= 1.25) {
               double var15 = var7.x - var9.x;
               double var17 = var7.z - var9.z;
               double var19 = Math.hypot(var15, var17);
               if (var19 > 0.1) {
                  double var21 = ((var0.getX() - var7.x) * var15 + (var0.getZ() - var7.z) * var17) / var19;
                  if (var21 >= -0.05) {
                     var14 = true;
                  }
               }
            }

            if (!var14 && var10 <= 1.65 && var12 < var10 - 0.18) {
               var14 = true;
            }

            if (!var14) {
               break;
            }

            var2++;
         }

         return var2;
      } else {
         return var2;
      }
   }

   public static boolean isFlatReachedWithJumpTolerance(BoryaEntity var0, Route var1, int var2, BlockPos var3) {
      if (!(var0 != null && var1 != null && var3 != null && var0.level() instanceof ServerLevel var4)) {
         return false;
      }

      if (var2 >= 0 && var2 < var1.size()) {
         Move var13 = var1.move(var2);
         if (var13 != null && isFlatWalkMove(var4, var13, var3.getY())) {
            Vec3 var6 = Vec3.atBottomCenterOf(var3);
            double var7 = var0.getX() - var6.x;
            double var9 = var0.getZ() - var6.z;
            double var11 = Math.abs(var0.getY() - var6.y);
            return var7 * var7 + var9 * var9 < 0.36 && var11 <= 1.55;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   public static void applySmoothDriveAndSprintJump(BoryaEntity var0, Route var1, int var2, boolean var3, Move var4) {
      if (var0 != null && var0.level() instanceof ServerLevel var5 && var1 != null && var4 != null) {
         if (var2 >= 0 && var2 < var1.size()) {
            if (!var0.isInWater()
               && !var0.isInLava()
               && !var0.onClimbable()
               && !var0.isCrouching()
               && !var0.isSleeping()
               && !var0.isPassenger()
               && !var0.isFallFlying()) {
               int var16 = var4.to().getY();
               if (isFlatWalkMove(var5, var4, var16) && !(Math.abs(var0.getY() - var16) > 1.55)) {
                  BoryaHumanBehaviorHelper.HumanState var7 = STATES.computeIfAbsent(var0.getUUID(), var0x -> new BoryaHumanBehaviorHelper.HumanState());
                  long var8 = var5.getGameTime();
                  int var10;
                  if (var7.cachedChordRoute == var1
                     && var7.cachedChordStep == var2
                     && var7.cachedFurthestK >= var2
                     && var7.cachedFurthestK < var1.size()
                     && var8 - var7.cachedChordTick < 3L) {
                     var10 = var7.cachedFurthestK;
                  } else {
                     var10 = var2;
                     int var11 = Math.min(var1.size() - 1, var2 + 6);

                     for (int var12 = var2 + 1; var12 <= var11; var10 = var12++) {
                        Move var13 = var1.move(var12);
                        if (!isFlatWalkMove(var5, var13, var16)) {
                           break;
                        }

                        Vec3 var14 = Vec3.atBottomCenterOf(var1.target(var12));
                        if (!isStraightChordSafe(var5, var0, var14, var16)) {
                           break;
                        }
                     }

                     var7.cachedChordRoute = var1;
                     var7.cachedChordStep = var2;
                     var7.cachedFurthestK = var10;
                     var7.cachedChordTick = var8;
                  }

                  Vec3 var17 = Vec3.atBottomCenterOf(var1.target(var10));
                  if (var10 > var2) {
                     double var18 = Math.hypot(var17.x - var0.getX(), var17.z - var0.getZ());
                     double var21 = 1.0;
                     if (var10 >= var1.size() - 1 && var18 < 0.9) {
                        var21 = Mth.clamp(0.55 + 0.45 * (var18 - 0.45) / 0.45, 0.55, 1.0);
                     }

                     var0.getMoveControl().setWantedPosition(var17.x, var17.y, var17.z, var21);
                  }

                  int var19 = var10 - var2;
                  boolean var20 = var3 || var0.isSprinting();
                  if (!var20 && var19 >= 3 && var1.size() - var2 >= 5 && canSprintJumpInMood(var0) && !var0.isUsingItem()) {
                     var20 = true;
                  }

                  if (var20 && canSprintJumpInMood(var0) && !var0.isUsingItem()) {
                     var0.setSprinting(true);
                     if (var19 >= 2) {
                        tryPlayerSprintJump(var0, var5, var7, var17, var16);
                     }
                  } else if (var0.isSprinting()) {
                     var0.setSprinting(false);
                  }
               }
            } else {
               if (var0.isSprinting()) {
                  var0.setSprinting(false);
               }
            }
         }
      }
   }

   private static void tryPlayerSprintJump(BoryaEntity var0, ServerLevel var1, BoryaHumanBehaviorHelper.HumanState var2, Vec3 var3, int var4) {
      if (var0.onGround()
         && canSprintJumpInMood(var0)
         && !var0.isUsingItem()
         && !var0.isCrouching()
         && !var0.isInWater()
         && !var0.isInLava()
         && !var0.onClimbable()
         && !var0.isPassenger()
         && !var0.isSleeping()
         && !var0.isFallFlying()) {
         long var5 = var1.getGameTime();
         if (var2.onGroundTicks >= 2 && var5 - var2.lastSprintJumpTick >= 9L) {
            double var7 = var3.x - var0.getX();
            double var9 = var3.z - var0.getZ();
            double var11 = Math.hypot(var7, var9);
            if (!(var11 < 2.8)) {
               Vec3 var13 = var0.getDeltaMovement();
               double var14 = Math.hypot(var13.x, var13.z);
               if (!(var14 < 0.11)) {
                  double var16 = var13.x / var14 * (var7 / var11) + var13.z / var14 * (var9 / var11);
                  if (!(var16 < 0.85)) {
                     if (hasClearSprintJumpRunway(var1, var0, var3, var4)) {
                        var0.setSprinting(true);
                        var0.getJumpControl().jump();
                        var2.lastSprintJumpTick = var5;
                        var2.onGroundTicks = 0;
                     }
                  }
               }
            }
         }
      }
   }

   private static void tickVanillaNavigationSprint(BoryaEntity var0, ServerLevel var1, BoryaHumanBehaviorHelper.HumanState var2) {
      if (!var0.ногиВедутТело() && var0.цельХода() == null) {
         if (!var0.getNavigation().isInProgress()) {
            if (var0.isSprinting()) {
               var0.setSprinting(false);
            }
         } else {
            Path var3 = var0.getNavigation().getPath();
            if (var3 != null) {
               BlockPos var4 = var3.getTarget();
               if (var4 != null) {
                  double var5 = Math.hypot(var4.getX() + 0.5 - var0.getX(), var4.getZ() + 0.5 - var0.getZ());
                  if (var5 < 2.3) {
                     if (var0.isSprinting()) {
                        var0.setSprinting(false);
                     }
                  } else {
                     if (var5 >= 5.0
                        && canSprintJumpInMood(var0)
                        && !var0.isInWater()
                        && !var0.isInLava()
                        && !var0.onClimbable()
                        && !var0.isCrouching()
                        && !var0.isUsingItem()
                        && !var0.isSleeping()) {
                        var0.setSprinting(true);
                        long var7 = var1.getGameTime();
                        int var9 = var0.blockPosition().getY();
                        if (var0.onGround()
                           && var2.onGroundTicks >= 2
                           && var7 - var2.lastSprintJumpTick >= 9L
                           && Math.abs(var0.getY() - var9) <= 0.35) {
                           int var10 = var3.getNextNodeIndex();
                           Vec3 var11 = null;
                           int var12 = Math.min(var3.getNodeCount() - 1, var10 + 4);

                           for (int var13 = var12; var13 >= var10; var13--) {
                              Node var14 = var3.getNode(var13);
                              if (var14 != null && var14.y == var9) {
                                 Vec3 var15 = new Vec3(var14.x + 0.5, var14.y, var14.z + 0.5);
                                 if (isStraightChordSafe(var1, var0, var15, var9)) {
                                    var11 = var15;
                                    break;
                                 }
                              }
                           }

                           if (var11 != null) {
                              tryPlayerSprintJump(var0, var1, var2, var11, var9);
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   public static void onPositiveBond(BoryaEntity var0, ServerLevel var1, ServerPlayer var2) {
      if (var0 != null && var1 != null && var0.isAlive() && !var0.погиб()) {
         long var3 = var1.getGameTime();
         BoryaHumanBehaviorHelper.HumanState var5 = STATES.computeIfAbsent(var0.getUUID(), var0x -> new BoryaHumanBehaviorHelper.HumanState());
         var5.hitCounter = 0;
         setMood(var0, var1, var5, BoryaHumanBehaviorHelper.Mood.CUTE_AFFECTION, var3 + 1400L);
         clearLegacyGrudge(var0);
         var1.playSound(null, var0.blockPosition(), SoundEvents.CAT_PURR, SoundSource.PLAYERS, 0.38F, 1.05F);
         var1.sendParticles(ParticleTypes.HEART, var0.getX(), var0.getY() + 1.85, var0.getZ(), 3, 0.25, 0.15, 0.25, 0.02);
         BoryaReactionAnimHelper.playEyeTrickSilent(var0, 9, 3.0F);
      }
   }

   public static void onVictory(BoryaEntity var0, ServerLevel var1) {
      if (var0 != null && var1 != null && var0.isAlive() && !var0.погиб()) {
         BoryaHumanBehaviorHelper.HumanState var2 = STATES.computeIfAbsent(var0.getUUID(), var0x -> new BoryaHumanBehaviorHelper.HumanState());
         long var3 = var1.getGameTime();
         setMood(var0, var1, var2, BoryaHumanBehaviorHelper.Mood.PLAYFUL, var3 + 600L);
         if (canPlayEmoteSafely(var0) && var0.onGround()) {
            var2.joyHopsRemaining = Math.max(var2.joyHopsRemaining, 1);
            var2.nextJoyHopTick = var3;
         }
      }
   }

   public static void onHurt(BoryaEntity var0, ServerLevel var1, DamageSource var2, float var3) {
      if (var0 != null && var1 != null && var2 != null && !(var3 <= 0.0F) && !var0.погиб() && !var0.вОбмороке()) {
         long var4 = var1.getGameTime();
         BoryaHumanBehaviorHelper.HumanState var6 = STATES.computeIfAbsent(var0.getUUID(), var0x -> new BoryaHumanBehaviorHelper.HumanState());
         if (var6.crouchHeld) {
            setBoryaCrouchVisual(var0, var6, false);
         }

         cancelBagRummage(var0, var6);
         cancelRainWindowGaze(var6);
         var6.crouchReplyRemaining = 0;
         var6.crouchHoldMirrorUntilTick = 0L;
         if (var2.getEntity() instanceof ServerPlayer) {
            if (var4 - var6.lastPlayerHitTick > 500L) {
               var6.hitCounter = 0;
            }

            var6.hitCounter++;
            var6.lastPlayerHitTick = var4;
            if (var6.hitCounter <= 1) {
               setMood(var0, var1, var6, BoryaHumanBehaviorHelper.Mood.SAD, var4 + 400L);
            } else if (var6.hitCounter <= 3) {
               setMood(var0, var1, var6, BoryaHumanBehaviorHelper.Mood.SULKING, var4 + 900L);
            } else {
               setMood(var0, var1, var6, BoryaHumanBehaviorHelper.Mood.ANGRY, var4 + 1200L);
               var1.playSound(null, var0.blockPosition(), SoundEvents.CAT_HISS, SoundSource.NEUTRAL, 0.42F, 1.12F);
               var1.sendParticles(ParticleTypes.SMOKE, var0.getX(), var0.getY() + 1.35, var0.getZ(), 4, 0.25, 0.2, 0.25, 0.02);
            }
         } else if (var2.getEntity() instanceof LivingEntity) {
            setMood(var0, var1, var6, BoryaHumanBehaviorHelper.Mood.ANGRY, var4 + 500L);
         } else if (var3 >= 3.5F) {
            setMood(var0, var1, var6, BoryaHumanBehaviorHelper.Mood.SAD, var4 + 650L);
         }
      }
   }

   private static void setBoryaCrouchVisual(BoryaEntity var0, BoryaHumanBehaviorHelper.HumanState var1, boolean var2) {
      if (var2) {
         if (!var0.isAlive() || var0.погиб() || var0.вОбмороке() || var0.isSleeping() || var0.isPassenger() || var0.isFallFlying() || var0.isSwimming()) {
            return;
         }

         var1.crouchHeld = true;

         try {
            var0.присесть(true);
         } catch (Throwable var5) {
         }

         var0.setShiftKeyDown(true);
         if (!var0.hasPose(Pose.CROUCHING)) {
            var0.setPose(Pose.CROUCHING);
         }
      } else {
         var1.crouchHeld = false;

         try {
            var0.присесть(false);
         } catch (Throwable var4) {
         }

         var0.setShiftKeyDown(false);
         if (var0.hasPose(Pose.CROUCHING)) {
            var0.setPose(Pose.STANDING);
         }
      }
   }

   public static void tick(BoryaEntity var0, ServerLevel var1) {
      if (var0 != null && var1 != null) {
         long var2 = var1.getGameTime();
         BoryaHumanBehaviorHelper.HumanState var4 = STATES.computeIfAbsent(var0.getUUID(), var0x -> new BoryaHumanBehaviorHelper.HumanState());
         if (var0.isAlive() && !var0.погиб() && !var0.вОбмороке()) {
            if (var0.onGround() && !var0.isInWater() && !var0.isInLava()) {
               var4.onGroundTicks++;
            } else {
               var4.onGroundTicks = 0;
            }

            tickVanillaNavigationSprint(var0, var1, var4);
            if (var4.mood != BoryaHumanBehaviorHelper.Mood.CALM && var2 > var4.moodUntilTick) {
               var4.mood = BoryaHumanBehaviorHelper.Mood.CALM;
               if (!BoryaAfkAnimHelper.isPlayingAfkAnim(var0)) {
                  BoryaPetNetwork.broadcastEmote(var1, var0.getId(), 0, 0);
               }
            }

            if (var2 % 60L == 0L) {
               suppressLegacyCrouchGreet(var0, var2);
            }

            boolean var5 = var0.isSleeping()
               || var0.isPassenger()
               || var0.getTarget() != null
               || var0.isFallFlying()
               || var0.isSwimming()
               || CoreBugFixHooks.isPhase8ExclusiveActive(var0)
               || BoryaPetHelper.isAnyPetSessionActive(var0)
               || BoryaFriendAnimHelper.isActive(var0);
            if (var5) {
               if (var4.crouchHeld) {
                  setBoryaCrouchVisual(var0, var4, false);
               }

               cancelBagRummage(var0, var4);
               cancelRainWindowGaze(var4);
               var4.crouchReplyRemaining = 0;
               var4.crouchHoldMirrorUntilTick = 0L;
               var4.joyHopsRemaining = 0;
            } else {
               if (var4.crouchReplyRemaining > 0 && var2 >= var4.nextCrouchToggleTick) {
                  var4.nextCrouchToggleTick = var2 + 5L;
                  if (!var4.crouchHeld) {
                     setBoryaCrouchVisual(var0, var4, true);
                  } else {
                     setBoryaCrouchVisual(var0, var4, false);
                     var4.crouchReplyRemaining--;
                  }
               } else if (var4.crouchReplyRemaining <= 0) {
                  if (var2 < var4.crouchHoldMirrorUntilTick) {
                     if (!var4.crouchHeld || !var0.hasPose(Pose.CROUCHING)) {
                        setBoryaCrouchVisual(var0, var4, true);
                     }
                  } else if (var4.crouchHeld) {
                     setBoryaCrouchVisual(var0, var4, false);
                  }
               }

               if (var4.joyHopsRemaining > 0 && var0.onGround() && var2 >= var4.nextJoyHopTick) {
                  var0.getJumpControl().jump();
                  var0.swing(InteractionHand.MAIN_HAND);
                  var4.joyHopsRemaining--;
                  var4.nextJoyHopTick = var2 + 9L;
               }
            }

            if (var2 % 10L == 0L) {
               updateNaturalMood(var0, var1, var4, var2);
               tickPersistentMoodVisuals(var0, var1, var4, var2);
            }

            if (!var5) {
               ServerPlayer var6 = CoreBugFixHooks.findOwnedNearestPlayer(var1, var0, 12.0);
               if (var6 != null && var6.isAlive() && !var6.isSpectator() && var6.distanceToSqr(var0) <= 144.0) {
                  tickPlayerHabits(var0, var1, var4, var6, var2);
               } else {
                  var4.playerWasSneaking = false;
                  var4.playerSneakHoldTicks = 0;
                  var4.playerWasOnGround = true;
                  var4.playerWasSwinging = false;
               }

               tickWorldMiniHabits(var0, var1, var4, var2);
            }
         } else {
            if (var4.crouchHeld || var0.hasPose(Pose.CROUCHING)) {
               setBoryaCrouchVisual(var0, var4, false);
            }

            cancelBagRummage(var0, var4);
            cancelRainWindowGaze(var4);
            var4.crouchReplyRemaining = 0;
            var4.crouchHoldMirrorUntilTick = 0L;
            var4.joyHopsRemaining = 0;
         }
      }
   }

   private static void updateNaturalMood(BoryaEntity var0, ServerLevel var1, BoryaHumanBehaviorHelper.HumanState var2, long var3) {
      boolean var5 = var1.dimension().equals(Level.OVERWORLD)
         && var1.isRainingAt(var0.blockPosition().above())
         && var1.canSeeSky(var0.blockPosition().above());
      if (var5) {
         var2.rainExposureTicks += 10;
      } else {
         var2.rainExposureTicks = Math.max(0, var2.rainExposureTicks - 20);
      }

      if (var2.mood == BoryaHumanBehaviorHelper.Mood.CALM) {
         if (var2.rainExposureTicks >= 160) {
            setMood(var0, var1, var2, BoryaHumanBehaviorHelper.Mood.SAD, var3 + 400L);
            return;
         }

         try {
            double var6 = var0.meters() != null ? var0.meters().value("сытость") : 10.0;
            if (var6 <= 2.6 || var0.getMaxHealth() > 0.0F && var0.getHealth() <= var0.getMaxHealth() * 0.35F) {
               setMood(var0, var1, var2, BoryaHumanBehaviorHelper.Mood.SAD, var3 + 300L);
               return;
            }
         } catch (Throwable var8) {
         }

         if (!var5 && var1.isRaining() && !var1.canSeeSky(var0.blockPosition().above()) && hasNearCampfire(var1, var0.blockPosition(), 6)) {
            setMood(var0, var1, var2, BoryaHumanBehaviorHelper.Mood.CUTE_AFFECTION, var3 + 600L);
            if (var3 >= var2.nextCozyPurrTick) {
               var2.nextCozyPurrTick = var3 + 800L;
               var1.playSound(null, var0.blockPosition(), SoundEvents.CAT_PURR, SoundSource.NEUTRAL, 0.28F, 1.04F);
            }
         }
      } else if (var2.mood == BoryaHumanBehaviorHelper.Mood.CUTE_AFFECTION
         && !var5
         && var3 >= var2.nextCozyPurrTick
         && hasNearCampfire(var1, var0.blockPosition(), 5)
         && RNG.nextFloat() < 0.22F) {
         var2.nextCozyPurrTick = var3 + 800L;
         var1.playSound(null, var0.blockPosition(), SoundEvents.CAT_PURR, SoundSource.NEUTRAL, 0.26F, 1.02F);
      }
   }

   private static void tickPersistentMoodVisuals(BoryaEntity var0, ServerLevel var1, BoryaHumanBehaviorHelper.HumanState var2, long var3) {
      if (var2.mood != BoryaHumanBehaviorHelper.Mood.CALM && canPlayEmoteSafely(var0)) {
         if (var3 >= var2.nextMoodVisualTick) {
            switch (var2.mood) {
               case CUTE_AFFECTION:
                  var2.nextMoodVisualTick = var3 + 60L;
                  BoryaReactionAnimHelper.playEyeTrickSilent(var0, 9, 3.8F);
                  BoryaPetNetwork.broadcastEmote(var1, var0.getId(), 23, 110);
                  break;
               case PLAYFUL:
                  var2.nextMoodVisualTick = var3 + 60L;
                  BoryaReactionAnimHelper.playEyeTrickSilent(var0, 9, 3.8F);
                  BoryaPetNetwork.broadcastEmote(var1, var0.getId(), 23, 110);
                  break;
               case SAD:
                  var2.nextMoodVisualTick = var3 + 60L;
                  BoryaReactionAnimHelper.playEyeTrickSilent(var0, 12, 3.8F);
                  BoryaPetNetwork.broadcastEmote(var1, var0.getId(), 24, 110);
                  break;
               case SULKING:
                  var2.nextMoodVisualTick = var3 + 60L;
                  BoryaReactionAnimHelper.playEyeTrickSilent(var0, 14, 3.8F);
                  BoryaPetNetwork.broadcastEmote(var1, var0.getId(), 25, 110);
                  if (var3 >= var2.nextPoutLookTick && !var0.ногиВедутТело() && !var0.getNavigation().isInProgress()) {
                     Player var5 = var1.getNearestPlayer(var0, 2.3);
                     if (var5 != null) {
                        var2.nextPoutLookTick = var3 + 60L;
                        float var6 = var0.yBodyRot + 55.0F;
                        double var7 = Math.toRadians(var6);
                        Vec3 var9 = new Vec3(
                           var0.getX() - Math.sin(var7) * 3.0, var0.getEyeY(), var0.getZ() + Math.cos(var7) * 3.0
                        );
                        var0.getLookControl().setLookAt(var9.x, var9.y, var9.z, 28.0F, 20.0F);
                     }
                  }
                  break;
               case ANGRY:
                  var2.nextMoodVisualTick = var3 + 60L;
                  BoryaReactionAnimHelper.playEyeTrickSilent(var0, 11, 3.8F);
                  BoryaPetNetwork.broadcastEmote(var1, var0.getId(), 25, 110);
            }
         }
      }
   }

   private static void tickPlayerHabits(BoryaEntity var0, ServerLevel var1, BoryaHumanBehaviorHelper.HumanState var2, ServerPlayer var3, long var4) {
      boolean var6 = var3.isShiftKeyDown();
      boolean var7 = var3.onGround();
      boolean var8 = var3.swinging;
      boolean var9 = var6 && !var2.playerWasSneaking;
      boolean var10 = !var7 && var2.playerWasOnGround && !var3.isInWater() && !var3.isFallFlying();
      boolean var11 = var8 && !var2.playerWasSwinging && var3.getMainHandItem().isEmpty();
      boolean var12 = var4 % 20L == 0L && var4 >= var2.nextItemNoticeTick;
      boolean var13 = var4 % 25L == 0L && var4 >= var2.nextGazeMirrorTick;
      if (var6) {
         var2.playerSneakHoldTicks++;
      } else {
         var2.playerSneakHoldTicks = 0;
      }

      if (!var9 && !var10 && !var11 && !var12 && !var13) {
         var2.playerWasSneaking = var6;
         var2.playerWasOnGround = var7;
         var2.playerWasSwinging = var8;
      } else {
         Vec3 var14 = var0.getEyePosition().subtract(var3.getEyePosition());
         double var15 = var14.length();
         double var17 = var15 > 0.05 ? var3.getLookAngle().dot(var14.scale(1.0 / var15)) : 1.0;
         double var19 = var3.distanceToSqr(var0);
         if (var13
            && var19 <= 42.0
            && var17 < 0.4
            && !var0.ногиВедутТело()
            && !var0.getNavigation().isInProgress()
            && var2.mood != BoryaHumanBehaviorHelper.Mood.SULKING
            && var2.mood != BoryaHumanBehaviorHelper.Mood.ANGRY) {
            var2.nextGazeMirrorTick = var4 + 110L + RNG.nextInt(80);

            try {
               HitResult var21 = var3.pick(6.5, 0.0F, false);
               if (var21 instanceof BlockHitResult var22 && var21.getType() == Type.BLOCK) {
                  BlockPos var23 = var22.getBlockPos();
                  if (!var1.getBlockState(var23).isAir() && var23.distSqr(var0.blockPosition()) <= 49.0) {
                     var0.eyes().глянуть(Vec3.atCenterOf(var23));
                  }
               }
            } catch (Throwable var26) {
            }
         }

         if (!(var17 < 0.42) && var0.hasLineOfSight(var3)) {
            if (var9 && var17 >= 0.5 && var19 <= 100.0) {
               if (var4 - var2.crouchWindowStartTick > 55L) {
                  var2.playerCrouchBurst = 0;
                  var2.crouchWindowStartTick = var4;
               }

               var2.playerCrouchBurst++;
               if (var2.mood != BoryaHumanBehaviorHelper.Mood.SULKING && var2.mood != BoryaHumanBehaviorHelper.Mood.ANGRY) {
                  if (var2.playerCrouchBurst >= 2) {
                     if (var4 >= var2.nextCrouchReactTick) {
                        var2.playerCrouchBurst = 0;
                        var2.nextCrouchReactTick = var4 + 240L + RNG.nextInt(120);
                        setMood(var0, var1, var2, BoryaHumanBehaviorHelper.Mood.PLAYFUL, var4 + 400L);
                        var2.crouchReplyRemaining = 2;
                        var2.nextCrouchToggleTick = var4 + 3L;
                        PortalAndDimensionHelper.facePointSmoothly(var0, var3.getEyePosition());
                        BoryaReactionAnimHelper.playEyeTrickSilent(var0, 9, 2.2F);
                        var1.playSound(null, var0.blockPosition(), SoundEvents.CAT_PURREOW, SoundSource.PLAYERS, 0.28F, 1.15F);
                        if (var4 >= var2.nextCrouchSpeechTick && RNG.nextFloat() < 0.35F && !isBubbleBusy(var0) && !var0.неДоРазговоров()) {
                           var2.nextCrouchSpeechTick = var4 + 420L;
                           AddonSpeech.speakExact(var0, CROUCH_GREET_LINES[RNG.nextInt(CROUCH_GREET_LINES.length)], "радость", 9, null, var3.getEyePosition());
                        }
                     } else if (var2.playerCrouchBurst >= 5 && var4 >= var2.nextCrouchSpeechTick && !isBubbleBusy(var0) && !var0.неДоРазговоров()) {
                        var2.playerCrouchBurst = 0;
                        var2.nextCrouchSpeechTick = var4 + 480L;
                        PortalAndDimensionHelper.facePointSmoothly(var0, var3.getEyePosition());
                        BoryaReactionAnimHelper.playEyeTrickSilent(var0, 8, 2.5F);
                        String var27 = RNG.nextBoolean() ? "Ты чего, зарядку делаешь? Я уже наприседался!" : "Ладно-ладно, вижу тебя, хорош шифтить!";
                        AddonSpeech.speakExact(var0, var27, "спокойно", 8, null, var3.getEyePosition());
                     }
                  }
               } else if (var2.playerCrouchBurst >= 4) {
                  var2.playerCrouchBurst = 0;
                  var2.hitCounter = 0;
                  clearLegacyGrudge(var0);
                  setMood(var0, var1, var2, BoryaHumanBehaviorHelper.Mood.CUTE_AFFECTION, var4 + 900L);
                  var2.crouchReplyRemaining = 3;
                  var2.nextCrouchToggleTick = var4;
                  var2.nextCrouchReactTick = var4 + 45L;
                  PortalAndDimensionHelper.facePointSmoothly(var0, var3.getEyePosition());
                  var1.playSound(null, var0.blockPosition(), SoundEvents.CAT_PURR, SoundSource.PLAYERS, 0.4F, 1.1F);
                  var1.sendParticles(ParticleTypes.HEART, var0.getX(), var0.getY() + 1.85, var0.getZ(), 4, 0.3, 0.2, 0.3, 0.02);
                  AddonSpeech.speakExact(var0, CROUCH_MELT_LINES[RNG.nextInt(CROUCH_MELT_LINES.length)], "радость", 9, null, var3.getEyePosition());
               } else if (var4 >= var2.nextCrouchReactTick && var2.playerCrouchBurst == 2) {
                  var2.nextCrouchReactTick = var4 + 180L;
                  PortalAndDimensionHelper.facePointSmoothly(var0, var3.getEyePosition());
                  BoryaReactionAnimHelper.playEyeTrickSilent(var0, 14, 2.5F);
                  AddonSpeech.speakExact(var0, CROUCH_SULK_LINES[RNG.nextInt(CROUCH_SULK_LINES.length)], "ворчит", 14, null, var3.getEyePosition());
               }
            }

            var2.playerWasSneaking = var6;
            if (var11
               && var17 >= 0.92
               && var19 <= 49.0
               && var4 >= var2.nextWaveReactTick
               && var4 - var2.lastPlayerHitTick > 60L
               && var2.mood != BoryaHumanBehaviorHelper.Mood.SULKING
               && var2.mood != BoryaHumanBehaviorHelper.Mood.ANGRY) {
               boolean var28 = false;

               try {
                  HitResult var30 = var3.pick(4.8, 0.0F, false);
                  if (var30 != null && var30.getType() == Type.BLOCK) {
                     double var32 = var30.getLocation().distanceToSqr(var3.getEyePosition());
                     if (var32 <= var19 + 0.75) {
                        var28 = true;
                     }
                  }
               } catch (Throwable var25) {
               }

               if (!var28) {
                  var2.nextWaveReactTick = var4 + 80L;
                  PortalAndDimensionHelper.facePointSmoothly(var0, var3.getEyePosition());
                  var0.swing(InteractionHand.MAIN_HAND);
                  BoryaPetNetwork.broadcastEmote(var1, var0.getId(), 6, 34);
                  BoryaReactionAnimHelper.playEyeTrickSilent(var0, 9, 2.2F);
                  if (var4 >= var2.nextWaveSpeechTick && RNG.nextFloat() < 0.32F && !isBubbleBusy(var0) && !var0.неДоРазговоров()) {
                     var2.nextWaveSpeechTick = var4 + 380L;
                     AddonSpeech.speakExact(var0, WAVE_BACK_LINES[RNG.nextInt(WAVE_BACK_LINES.length)], "радость", 9, null, var3.getEyePosition());
                  }
               }
            }

            var2.playerWasSwinging = var8;
            if (var10 && var19 <= 49.0 && var17 >= 0.45) {
               if (var4 - var2.jumpWindowStartTick > 45L) {
                  var2.playerJumpBurst = 0;
                  var2.jumpWindowStartTick = var4;
               }

               var2.playerJumpBurst++;
               if (var2.playerJumpBurst >= 2
                  && var4 >= var2.nextJumpReactTick
                  && (
                     var2.mood == BoryaHumanBehaviorHelper.Mood.CALM
                        || var2.mood == BoryaHumanBehaviorHelper.Mood.PLAYFUL
                        || var2.mood == BoryaHumanBehaviorHelper.Mood.CUTE_AFFECTION
                  )
                  && var0.onGround()
                  && !var0.ногиВедутТело()
                  && !var0.getNavigation().isInProgress()) {
                  var2.playerJumpBurst = 0;
                  var2.nextJumpReactTick = var4 + 110L;
                  var2.joyHopsRemaining = 2;
                  var2.nextJoyHopTick = var4;
                  PortalAndDimensionHelper.facePointSmoothly(var0, var3.getEyePosition());
                  BoryaPetNetwork.broadcastEmote(var1, var0.getId(), 26, 34);
                  BoryaReactionAnimHelper.playEyeTrickSilent(var0, 9, 2.4F);
                  var1.playSound(null, var0.blockPosition(), SoundEvents.CAT_AMBIENT, SoundSource.NEUTRAL, 0.36F, 1.28F);
               }
            }

            var2.playerWasOnGround = var7;
            if (var4 % 20L == 0L
               && var4 >= var2.nextItemNoticeTick
               && var19 <= 49.0
               && var17 >= 0.5
               && !var0.ногиВедутТело()
               && !var0.неДоРазговоров()
               && var2.mood != BoryaHumanBehaviorHelper.Mood.SULKING
               && var2.mood != BoryaHumanBehaviorHelper.Mood.ANGRY) {
               ItemStack var29 = var3.getMainHandItem();
               if (!var29.isEmpty()) {
                  String var31 = getSpecialItemRemark(var29);
                  if (var31 != null) {
                     String var33 = BuiltInRegistries.ITEM.getKey(var29.getItem()).toString();
                     if (!var33.equals(var2.lastNoticedItemKey)) {
                        var2.lastNoticedItemKey = var33;
                        var2.nextItemNoticeTick = var4 + 1500L;
                        PortalAndDimensionHelper.facePointSmoothly(var0, var3.getEyePosition());
                        int var24 = !var29.is(Items.DIAMOND)
                              && !var29.is(Items.EMERALD)
                              && !var29.is(Items.TRIDENT)
                              && !var29.is(Items.ELYTRA)
                           ? 9
                           : 6;
                        BoryaReactionAnimHelper.playEyeTrickSilent(var0, var24, 2.4F);
                        BoryaPetNetwork.broadcastEmote(var1, var0.getId(), 7, 45);
                        if (!isBubbleBusy(var0)) {
                           AddonSpeech.speakExact(var0, var31, "радость", var24, null, var3.getEyePosition());
                        }
                     }
                  }
               }
            }
         } else {
            var2.playerWasSneaking = var6;
            var2.playerWasOnGround = var7;
            var2.playerWasSwinging = var8;
         }
      }
   }

   private static void tickWorldMiniHabits(BoryaEntity var0, ServerLevel var1, BoryaHumanBehaviorHelper.HumanState var2, long var3) {
      tickRainyWindowGaze(var0, var1, var2, var3);
      tickBagRummage(var0, var1, var2, var3);
      if (!var0.ногиВедутТело()
         && !var0.getNavigation().isInProgress()
         && var2.mood != BoryaHumanBehaviorHelper.Mood.SULKING
         && var2.mood != BoryaHumanBehaviorHelper.Mood.ANGRY
         && !BoryaAfkAnimHelper.isPlayingAfkAnim(var0)) {
         if (var3 >= var2.nextJukeboxScanTick) {
            var2.nextJukeboxScanTick = var3 + 60L;
            var2.nearJukebox = CoreBugFixHooks.hasBlockEntityNearby(
               var1,
               var0.blockPosition(),
               8,
               3,
               3,
               var0x -> var0x instanceof JukeboxBlockEntity var1x && var1x.getSongPlayer() != null && var1x.getSongPlayer().isPlaying()
            );
         }

         if (var2.nearJukebox && var2.crouchReplyRemaining <= 0 && var3 >= var2.nextJukeboxGrooveTick) {
            var2.nextJukeboxGrooveTick = var3 + 18L;
            var2.crouchHoldMirrorUntilTick = var3 + 7L;
         }

         if (var3 % 20L == 11L && var3 >= var2.nextDropPeekTick && var2.crouchReplyRemaining <= 0) {
            List var5 = var1.getEntitiesOfClass(
               ItemEntity.class,
               var0.getBoundingBox().inflate(5.0, 2.0, 5.0),
               var0x -> var0x != null && var0x.isAlive() && var0x.getAge() < 45 && !var0x.getItem().isEmpty()
            );
            if (!var5.isEmpty()) {
               ItemEntity var6 = (ItemEntity)var5.get(0);
               var2.nextDropPeekTick = var3 + 140L;
               var0.eyes().глянуть(var6.position().add(0.0, 0.25, 0.0));
               BoryaPetNetwork.broadcastEmote(var1, var0.getId(), 7, 32);
               if (var6.distanceToSqr(var0) <= 9.0) {
                  var2.crouchHoldMirrorUntilTick = Math.max(var2.crouchHoldMirrorUntilTick, var3 + 12L);
               }
            }
         }
      }
   }

   private static void restoreBagRummageSwap(BoryaEntity var0, BoryaHumanBehaviorHelper.HumanState var1) {
      if (var1.bagRummageSwappedSlot < 0) {
         var1.bagRummageExpectedHand = ItemStack.EMPTY;
      } else {
         int var2 = var1.bagRummageSwappedSlot;
         ItemStack var3 = var1.bagRummageExpectedHand;
         var1.bagRummageSwappedSlot = -1;
         var1.bagRummageExpectedHand = ItemStack.EMPTY;
         if (var0 != null) {
            try {
               Container var4 = var0.bag();
               if (var4 == null || var2 >= var4.getContainerSize()) {
                  return;
               }

               ItemStack var5 = var0.getMainHandItem();
               if (var3.isEmpty() || var5.isEmpty() || !ItemStack.isSameItemSameComponents(var5, var3) || var5.getCount() != var3.getCount()) {
                  return;
               }

               if (!var4.canPlaceItem(var2, var5)) {
                  return;
               }

               ItemStack var6 = var4.getItem(var2).copy();
               var4.setItem(var2, var5.copy());
               var4.setChanged();
               var0.setItemSlot(EquipmentSlot.MAINHAND, var6);
            } catch (Throwable var7) {
            }
         }
      }
   }

   private static void cancelBagRummage(BoryaEntity var0, BoryaHumanBehaviorHelper.HumanState var1) {
      if (var1 != null) {
         restoreBagRummageSwap(var0, var1);
         var1.bagRummageActive = false;
         var1.bagRummageStepsLeft = 0;
         var1.bagRummageLastPickedSlot = -1;
      }
   }

   private static boolean canRummageBagSafely(BoryaEntity var0, BoryaHumanBehaviorHelper.HumanState var1) {
      if (var0 == null
         || !var0.onGround()
         || var0.isInWater()
         || var0.isInLava()
         || var0.isOnFire()
         || var0.isUsingItem()
         || var0.swinging
         || var0.hurtTime > 0) {
         return false;
      } else if (var0.ногиВедутТело() || var0.getNavigation().isInProgress() || var0.цельХода() != null) {
         return false;
      } else {
         return var1.mood != BoryaHumanBehaviorHelper.Mood.SULKING
               && var1.mood != BoryaHumanBehaviorHelper.Mood.ANGRY
               && !var1.crouchHeld
               && var1.rainWindowPos == null
            ? !BoryaAfkAnimHelper.isPlayingAfkAnim(var0)
               && !AddonBoryaState.of(var0).holdingVisualProp
               && !AddonBoryaState.hasAnyOrder(var0)
               && (var0.tasks() == null || var0.tasks().current() == null)
            : false;
      }
   }

   private static void tickBagRummage(BoryaEntity var0, ServerLevel var1, BoryaHumanBehaviorHelper.HumanState var2, long var3) {
      if (var2.bagRummageActive) {
         if (!canRummageBagSafely(var0, var2)) {
            cancelBagRummage(var0, var2);
            var2.nextBagRummageAllowedTick = var3 + 800L;
         } else if (var3 >= var2.bagRummageNextStepTick) {
            restoreBagRummageSwap(var0, var2);
            if (var2.bagRummageStepsLeft <= 0) {
               cancelBagRummage(var0, var2);
               var2.nextBagRummageAllowedTick = var3 + 2200L + RNG.nextInt(1400);
            } else {
               Container var14 = var0.bag();
               if (var14 == null) {
                  cancelBagRummage(var0, var2);
               } else {
                  int var15 = Math.min(27, AddonBoryaState.mainBagLimit(var14));
                  ArrayList var16 = new ArrayList();

                  for (int var17 = 0; var17 < var15; var17++) {
                     if (var17 != var2.bagRummageLastPickedSlot && !var14.getItem(var17).isEmpty()) {
                        var16.add(var17);
                     }
                  }

                  if (var16.isEmpty()) {
                     cancelBagRummage(var0, var2);
                     var2.nextBagRummageAllowedTick = var3 + 1800L;
                  } else {
                     int var18 = (Integer)var16.get(RNG.nextInt(var16.size()));
                     ItemStack var19 = var0.getMainHandItem().copy();
                     ItemStack var10 = var14.getItem(var18).copy();
                     if (!var19.isEmpty() && !var14.canPlaceItem(var18, var19)) {
                        cancelBagRummage(var0, var2);
                        var2.nextBagRummageAllowedTick = var3 + 1800L;
                     } else {
                        var14.setItem(var18, var19);
                        var0.setItemSlot(EquipmentSlot.MAINHAND, var10);
                        var14.setChanged();
                        var2.bagRummageSwappedSlot = var18;
                        var2.bagRummageLastPickedSlot = var18;
                        var2.bagRummageExpectedHand = var10.copy();
                        var2.bagRummageStepsLeft--;
                        var2.bagRummageNextStepTick = var3 + 12L;
                        var1.playSound(null, var0.blockPosition(), SoundEvents.BUNDLE_REMOVE_ONE, SoundSource.NEUTRAL, 0.24F, 1.08F + RNG.nextFloat() * 0.16F);
                        double var11 = Math.toRadians(var0.yBodyRot);
                        Vec3 var13 = var0.position().add(-Math.sin(var11) * 0.75, 0.95, Math.cos(var11) * 0.75);
                        var0.eyes().глянуть(var13);
                        if (var2.bagRummageStepsLeft == 0) {
                           BoryaPetNetwork.broadcastEmote(var1, var0.getId(), 7, 24);
                        }
                     }
                  }
               }
            }
         }
      } else if (var3 % 40L == 17L && var3 >= var2.nextBagRummageAllowedTick) {
         if (var2.nextBagRummageAllowedTick == 0L) {
            var2.nextBagRummageAllowedTick = var3 + 1200L + RNG.nextInt(1000);
         } else if (canRummageBagSafely(var0, var2)) {
            ServerPlayer var5 = CoreBugFixHooks.findOwnedNearestPlayer(var1, var0, 16.0);
            if (var5 != null) {
               Container var6 = var0.bag();
               if (var6 != null) {
                  int var7 = Math.min(27, AddonBoryaState.mainBagLimit(var6));
                  int var8 = 0;

                  for (int var9 = 0; var9 < var7; var9++) {
                     if (!var6.getItem(var9).isEmpty()) {
                        var8++;
                     }
                  }

                  if (var8 < 5) {
                     var2.nextBagRummageAllowedTick = var3 + 400L;
                  } else {
                     var2.bagRummageActive = true;
                     var2.bagRummageStepsLeft = 2 + (var8 >= 10 && RNG.nextBoolean() ? 1 : 0);
                     var2.bagRummageLastPickedSlot = -1;
                     var2.bagRummageNextStepTick = var3;
                  }
               }
            }
         }
      }
   }

   private static void cancelRainWindowGaze(BoryaHumanBehaviorHelper.HumanState var0) {
      if (var0 != null) {
         var0.rainWindowPos = null;
         var0.rainStandPos = null;
         var0.rainOutsidePoint = null;
         var0.rainWindowArrived = false;
         var0.rainWindowWalkUntilTick = 0L;
         var0.rainWindowGazeUntilTick = 0L;
      }
   }

   private static boolean isWindowBlock(BlockState var0) {
      if (var0 != null && !var0.isAir()) {
         Block var1 = var0.getBlock();
         return var0.is(Blocks.GLASS)
            || var0.is(Blocks.GLASS_PANE)
            || var0.is(Blocks.TINTED_GLASS)
            || var1 instanceof StainedGlassBlock
            || var1 instanceof StainedGlassPaneBlock;
      } else {
         return false;
      }
   }

   private static boolean canDoRainWindowGaze(BoryaEntity var0, ServerLevel var1, BoryaHumanBehaviorHelper.HumanState var2) {
      if (!Level.OVERWORLD.equals(var1.dimension()) || !var1.isRaining()) {
         return false;
      }

      if (var0.isInWater() || var0.isInLava() || var0.isOnFire() || !var0.onGround()) {
         return false;
      }

      if (var1.canSeeSky(var0.blockPosition().above())) {
         return false;
      }

      if (var2.mood != BoryaHumanBehaviorHelper.Mood.SULKING && var2.mood != BoryaHumanBehaviorHelper.Mood.ANGRY && !var2.bagRummageActive) {
         if (!BoryaAfkAnimHelper.isPlayingAfkAnim(var0)
            && !AddonBoryaState.hasAnyOrder(var0)
            && !BoryaOrderController.isExclusiveAddonMovementActive(var0)
            && (var0.tasks() == null || var0.tasks().current() == null)) {
            if (BoryaFollowHelper.isFollowingPlayer(var0)) {
               ServerPlayer var3 = CoreBugFixHooks.findOwnedNearestPlayer(var1, var0, 14.0);
               if (var3 == null || var3.distanceToSqr(var0) > 81.0) {
                  return false;
               }
            }

            return true;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   private static void tickRainyWindowGaze(BoryaEntity var0, ServerLevel var1, BoryaHumanBehaviorHelper.HumanState var2, long var3) {
      if (var2.rainWindowPos != null) {
         if (!canDoRainWindowGaze(var0, var1, var2) || !var1.isLoaded(var2.rainWindowPos) || !isWindowBlock(var1.getBlockState(var2.rainWindowPos))) {
            cancelRainWindowGaze(var2);
         } else if (!var2.rainWindowArrived) {
            double var24 = var2.rainStandPos != null ? var0.position().distanceToSqr(Vec3.atBottomCenterOf(var2.rainStandPos)) : 99.0;
            if (var24 <= 2.25) {
               var2.rainWindowArrived = true;
               var2.rainWindowGazeUntilTick = var3 + 130L + RNG.nextInt(50);
               var0.getNavigation().stop();
               setMood(var0, var1, var2, BoryaHumanBehaviorHelper.Mood.SAD, var2.rainWindowGazeUntilTick + 30L);
               BoryaReactionAnimHelper.playEyeTrickSilent(var0, 12, 4.5F);
               var1.playSound(null, var0.blockPosition(), SoundEvents.CAT_AMBIENT, SoundSource.NEUTRAL, 0.25F, 0.85F);
               if (var3 >= var2.nextRainWindowSpeechTick && !isBubbleBusy(var0) && !var0.неДоРазговоров()) {
                  ServerPlayer var25 = CoreBugFixHooks.findOwnedNearestPlayer(var1, var0, 14.0);
                  if (var25 != null) {
                     var2.nextRainWindowSpeechTick = var3 + 6000L;
                     AddonSpeech.speakExact(var0, RAIN_WINDOW_SAD_LINES[RNG.nextInt(RAIN_WINDOW_SAD_LINES.length)], "грусть", 12, null, var2.rainOutsidePoint);
                  }
               }
            } else if (var3 > var2.rainWindowWalkUntilTick) {
               cancelRainWindowGaze(var2);
               var2.nextRainWindowAllowedTick = var3 + 600L;
            } else if (var3 % 15L == 0L && var2.rainStandPos != null && !BoryaFollowHelper.isStayMode(var0)) {
               var0.getNavigation()
                  .moveTo(var2.rainStandPos.getX() + 0.5, var2.rainStandPos.getY(), var2.rainStandPos.getZ() + 0.5, 0.92);
            }
         } else if (var3 >= var2.rainWindowGazeUntilTick) {
            cancelRainWindowGaze(var2);
            var2.nextRainWindowAllowedTick = var3 + 1600L + RNG.nextInt(1000);
         } else {
            if (var2.rainOutsidePoint != null && var3 % 4L == 0L) {
               PortalAndDimensionHelper.facePointSmoothly(var0, var2.rainOutsidePoint);
               var0.eyes().глянуть(var2.rainOutsidePoint);
            }
         }
      } else if (var3 % 40L == 29L && var3 >= var2.nextRainWindowAllowedTick) {
         if (canDoRainWindowGaze(var0, var1, var2) && !var0.ногиВедутТело() && !var0.getNavigation().isInProgress()) {
            ServerPlayer var5 = CoreBugFixHooks.findOwnedNearestPlayer(var1, var0, 16.0);
            if (var5 != null) {
               BlockPos var6 = var0.blockPosition();
               BlockPos var7 = null;
               BlockPos var8 = null;
               Vec3 var9 = null;
               double var10 = Double.MAX_VALUE;
               MutableBlockPos var12 = new MutableBlockPos();
               int var13 = BoryaFollowHelper.isStayMode(var0) ? 1 : 7;

               for (int var14 = -var13; var14 <= var13; var14++) {
                  for (int var15 = -var13; var15 <= var13; var15++) {
                     for (int var16 = 0; var16 <= 2; var16++) {
                        var12.set(var6.getX() + var14, var6.getY() + var16, var6.getZ() + var15);
                        if (var1.isLoaded(var12) && isWindowBlock(var1.getBlockState(var12))) {
                           for (Direction var18 : Plane.HORIZONTAL) {
                              BlockPos var19 = var12.relative(var18);
                              if (var1.isLoaded(var19) && var1.canSeeSky(var19.above())) {
                                 BlockPos var20 = var12.relative(var18.getOpposite());
                                 BlockPos var21 = null;

                                 for (int var22 = 0; var22 >= -2; var22--) {
                                    BlockPos var23 = var20.above(var22);
                                    if (var1.isLoaded(var23)
                                       && !var1.canSeeSky(var23.above())
                                       && var1.getFluidState(var23).isEmpty()
                                       && var1.getBlockState(var23).getCollisionShape(var1, var23).isEmpty()
                                       && var1.getBlockState(var23.above()).getCollisionShape(var1, var23.above()).isEmpty()
                                       && var1.getBlockState(var23.below()).isFaceSturdy(var1, var23.below(), Direction.UP)) {
                                       var21 = var23.immutable();
                                       break;
                                    }
                                 }

                                 if (var21 != null) {
                                    double var26 = var21.distSqr(var6);
                                    if (var26 < var10) {
                                       var10 = var26;
                                       var7 = var12.immutable();
                                       var8 = var21;
                                       var9 = Vec3.atCenterOf(var19).add(var18.getStepX() * 2.5, -0.15, var18.getStepZ() * 2.5);
                                    }
                                 }
                              }
                           }
                        }
                     }
                  }
               }

               if (var7 != null && var8 != null) {
                  var2.rainWindowPos = var7;
                  var2.rainStandPos = var8;
                  var2.rainOutsidePoint = var9;
                  var2.rainWindowArrived = false;
                  var2.rainWindowWalkUntilTick = var3 + 90L;
                  if (!BoryaFollowHelper.isStayMode(var0) && var8.distSqr(var6) > 2.25) {
                     var0.getNavigation().moveTo(var8.getX() + 0.5, var8.getY(), var8.getZ() + 0.5, 0.92);
                  }
               } else {
                  var2.nextRainWindowAllowedTick = var3 + 600L;
               }
            }
         }
      }
   }

   private static String getSpecialItemRemark(ItemStack var0) {
      if (var0.isEmpty()) {
         return null;
      }

      if (var0.is(Items.COOKED_SALMON)
         || var0.is(Items.COOKED_COD)
         || var0.is(Items.SALMON)
         || var0.is(Items.COD)
         || var0.is(Items.TROPICAL_FISH)) {
         return "О, рыбка! А мне кусочек дашь?";
      }

      if (var0.is(Items.DIAMOND)
         || var0.is(Items.EMERALD)
         || var0.is(Items.DIAMOND_BLOCK)
         || var0.is(Items.EMERALD_BLOCK)) {
         return "Ого, блестяшка! Красивый камушек!";
      }

      if (var0.is(Items.CAKE)
         || var0.is(Items.GOLDEN_APPLE)
         || var0.is(Items.ENCHANTED_GOLDEN_APPLE)
         || var0.is(Items.COOKIE)
         || var0.is(Items.PUMPKIN_PIE)
         || var0.is(Items.SWEET_BERRIES)) {
         return "Вкусняшка! Давай пополам?";
      }

      if (var0.is(Items.COOKED_BEEF)
         || var0.is(Items.COOKED_PORKCHOP)
         || var0.is(Items.COOKED_MUTTON)
         || var0.is(Items.COOKED_CHICKEN)
         || var0.is(Items.BREAD)) {
         return "Ммм, как вкусно пахнет! У меня аж животик заурчал!";
      }

      if (var0.is(ItemTags.FLOWERS)) {
         return "Красивый цветочек. Это мне?";
      }

      if (var0.is(Items.TOTEM_OF_UNDYING)) {
         return "Тотем! С таким оберегом намного спокойнее.";
      }

      if (var0.is(Items.TRIDENT)
         || var0.is(Items.ELYTRA)
         || var0.is(Items.NETHERITE_SWORD)
         || var0.is(Items.NETHERITE_PICKAXE)
         || var0.is(Items.NETHERITE_CHESTPLATE)
         || var0.is(Items.NETHERITE_INGOT)
         || var0.is(Items.MACE)
         || var0.is(Items.WIND_CHARGE)) {
         return "Вот это вещь! Серьезно готовимся!";
      }

      if (var0.is(Items.BOW) || var0.is(Items.CROSSBOW)) {
         return "Стрелять будем? Я прикрою, если кто подбежит!";
      }

      if (var0.is(Items.SHIELD)) {
         return "Надёжный щит! За ним как за каменной стеной!";
      }

      if (var0.is(Items.SPYGLASS)) {
         return "Подзорная труба! И кого это ты там высматриваешь?";
      }

      if (var0.is(Items.FISHING_ROD)) {
         return "Удочка! Может, сходим на бережок порыбачить?";
      }

      if (var0.is(Items.TORCH)
         || var0.is(Items.LANTERN)
         || var0.is(Items.SOUL_LANTERN)
         || var0.is(Items.CAMPFIRE)) {
         return "Тёплый огонёк! Сразу уютнее стало!";
      }

      if (var0.is(Items.AXOLOTL_BUCKET)) {
         return "Ооо, аксолотль в ведёрке! Не урони малыша!";
      }

      if (var0.is(Items.WATER_BUCKET) || var0.is(Items.MILK_BUCKET)) {
         return var0.is(Items.MILK_BUCKET) ? "Мяу! Молочко! А мне нальёшь чуть-чуть?" : "Ведро воды всегда выручит на высоте и в лаве!";
      }

      if (var0.is(Items.LAVA_BUCKET)) {
         return "Ой, аккуратнее с лавой! Держи подальше от моей шерсти!";
      }

      if (var0.is(Items.ENDER_PEARL) || var0.is(Items.ENDER_EYE) || var0.is(Items.BLAZE_ROD)) {
         return "Ого, пахнет Эндом и Незером! Нас ждёт большое приключение!";
      }

      if (!var0.is(Items.POTION) && !var0.is(Items.SPLASH_POTION) && !var0.is(Items.LINGERING_POTION)) {
         if (var0.has(DataComponents.JUKEBOX_PLAYABLE) || BuiltInRegistries.ITEM.getKey(var0.getItem()).getPath().startsWith("music_disc")) {
            return "Пластинка! Давай включим в проигрывателе, я потанцую!";
         } else if (var0.is(Items.COMPASS)
            || var0.is(Items.FILLED_MAP)
            || var0.is(Items.MAP)
            || var0.is(Items.CLOCK)) {
            return "Штурман на месте! С тобой точно не заблудимся!";
         } else if (var0.is(ItemTags.BEDS)) {
            return "О, кроватка! Если устанем в пути — сразу устроим привал!";
         } else if (var0.is(Items.LEAD) || var0.is(Items.NAME_TAG)) {
            return "Ого, поводок или бирка! Кого-то приручать собираемся?";
         } else if (var0.is(Items.TNT)) {
            return "Эээ, динамит?! Только не взрывай наш дом, пожалуйста!";
         } else if (var0.is(Items.NETHER_STAR) || var0.is(Items.BEACON) || var0.is(Items.DRAGON_EGG)) {
            return "ВАУ!! Вот это легендарная реликвия! Мы реально крутые!";
         } else if (var0.is(Items.DIAMOND_PICKAXE) || var0.is(Items.DIAMOND_SWORD) || var0.is(Items.DIAMOND_AXE)) {
            return "Алмазный инструмент блестит! Выглядит мощно!";
         } else {
            return !var0.is(Items.BOOK) && !var0.is(Items.WRITABLE_BOOK) && !var0.is(Items.ENCHANTED_BOOK)
               ? null
               : "Книжечка! Узнаём что-то новое или чары накладываем?";
         }
      } else {
         return "Бутылочка с зельем! Главное не перепутать, где лечебное!";
      }
   }

   private static boolean containsCommandIntent(String var0) {
      return var0.contains("добуд")
         || var0.contains("копа")
         || var0.contains("иди ")
         || var0.contains("пошли")
         || var0.contains("спать")
         || var0.contains("ложись")
         || var0.contains("домой")
         || var0.contains("сундук")
         || var0.contains("пожар")
         || var0.contains("переплав")
         || var0.contains("рыбалк")
         || var0.contains("огород")
         || var0.contains("шахт")
         || var0.contains("стой")
         || var0.contains("хватит")
         || var0.contains("отдай")
         || var0.contains("скинь")
         || var0.contains("возьми")
         || var0.contains("портал")
         || var0.contains("атаку")
         || var0.contains("бей ")
         || var0.contains("тп ")
         || var0.contains("телепорт")
         || var0.contains("ко мне")
         || var0.contains("за мной");
   }

   public static boolean isMoodChat(String var0) {
      return var0 != null && !var0.isEmpty() && !containsCommandIntent(var0)
         ? isMoodInquiry(var0) || isApologyChat(var0) || isPlayerSadChat(var0) || isInsultChat(var0) || isCuteAffectionChat(var0)
         : false;
   }

   private static boolean isMoodInquiry(String var0) {
      return var0.contains("как настроение")
         || var0.equals("как дела")
         || var0.equals("как дела боря")
         || var0.equals("боря как дела")
         || var0.equals("как ты")
         || var0.equals("боря как ты")
         || var0.contains("ты злишься")
         || var0.contains("ты обиделся")
         || var0.contains("ты грустишь")
         || var0.contains("что с тобой")
         || var0.contains("почему грустный")
         || var0.contains("почему злой");
   }

   private static boolean isApologyChat(String var0) {
      return var0.contains("прости")
         || var0.contains("извини")
         || var0.contains("сорян")
         || var0.contains("сорри")
         || var0.contains("не обижайся")
         || var0.contains("не злись")
         || var0.contains("не грусти")
         || var0.contains("давай мириться")
         || var0.equals("мир")
         || var0.equals("мир боря")
         || var0.equals("боря мир");
   }

   private static boolean isPlayerSadChat(String var0) {
      return var0.contains("мне грустно")
         || var0.contains("я грущу")
         || var0.contains("плохой день")
         || var0.contains("мне одиноко")
         || var0.contains("я устал")
         || var0.contains("я устала");
   }

   private static boolean isInsultChat(String var0) {
      return var0.contains("ты тупой")
         || var0.contains("ты дурак")
         || var0.contains("плохой кот")
         || var0.contains("бесишь")
         || var0.contains("отвали")
         || var0.contains("ненавижу тебя")
         || var0.contains("глупый кот")
         || var0.contains("тупой боря");
   }

   private static boolean isCuteAffectionChat(String var0) {
      return var0.contains("ты милый")
         || var0.contains("какой милый")
         || var0.contains("хороший кот")
         || var0.contains("люблю тебя")
         || var0.contains("ты лучший")
         || var0.contains("помурчи")
         || var0.contains("кис кис");
   }

   public static void tryHandleMoodChat(ServerLevel var0, ServerPlayer var1, String var2) {
      if (var0 != null && var1 != null && var2 != null) {
         BoryaEntity var3 = BoryaCookingHelper.findNearestBorya(var0, var1, 24.0);
         if (var3 != null && !var3.погиб() && !var3.вОбмороке()) {
            long var4 = var0.getGameTime();
            BoryaHumanBehaviorHelper.HumanState var6 = STATES.computeIfAbsent(var3.getUUID(), var0x -> new BoryaHumanBehaviorHelper.HumanState());
            Vec3 var7 = var1.getEyePosition();
            BoryaHumanBehaviorHelper.Mood var8 = getMood(var3);
            if (isMoodInquiry(var2)) {
               int var9 = Math.round(var3.getHealth());
               int var10 = Math.round(var3.getMaxHealth());
               switch (var8) {
                  case CUTE_AFFECTION:
                     var0.playSound(null, var3.blockPosition(), SoundEvents.CAT_PURR, SoundSource.PLAYERS, 0.36F, 1.06F);
                     AddonSpeech.speakExact(var3, "Мурр! Всё отлично, рядом с тобой хорошо!", "радость", 9, null, var7);
                     break;
                  case PLAYFUL:
                     AddonSpeech.speakExact(
                        var3, "Настроение огонь! Полон сил (" + var9 + "/" + var10 + " хп), хоть прямо сейчас прыгать и бегать!", "радость", 9, null, var7
                     );
                     break;
                  case SAD:
                     BoryaReactionAnimHelper.playEyeTrickSilent(var3, 12, 3.0F);
                     AddonSpeech.speakExact(var3, "Грустновато что-то сегодня, но когда ты спрашиваешь, уже теплее.", "грусть", 12, null, var7);
                     break;
                  case SULKING:
                     BoryaReactionAnimHelper.playEyeTrickSilent(var3, 13, 3.0F);
                     AddonSpeech.speakExact(var3, "Обиделся немного. Погладь за ушком или помирись со мной!", "ворчит", 13, null, var7);
                     break;
                  case ANGRY:
                     BoryaReactionAnimHelper.playEyeTrickSilent(var3, 11, 3.0F);
                     AddonSpeech.speakExact(var3, "Злюсь я еще! Уши до сих пор прижаты, лучше извинись.", "ворчит", 11, null, var7);
                     break;
                  default:
                     if (var3.getMaxHealth() > 0.0F && var3.getHealth() < var3.getMaxHealth() * 0.55F) {
                        AddonSpeech.speakExact(var3, "Чуть поцарапали (" + var9 + "/" + var10 + " хп), но с тобой держусь отлично!", "спокойно", 3, null, var7);
                     } else {
                        AddonSpeech.speakExact(var3, "Все отлично, полон сил и спокоен! Спасибо, что спросил!", "радость", 9, null, var7);
                     }
               }
            } else if (isApologyChat(var2)) {
               var6.hitCounter = 0;
               clearLegacyGrudge(var3);
               setMood(var3, var0, var6, BoryaHumanBehaviorHelper.Mood.CUTE_AFFECTION, var4 + 1100L);
               var0.playSound(null, var3.blockPosition(), SoundEvents.CAT_PURR, SoundSource.PLAYERS, 0.42F, 1.08F);
               var0.sendParticles(ParticleTypes.HEART, var3.getX(), var3.getY() + 1.85, var3.getZ(), 5, 0.32, 0.22, 0.32, 0.02);
               if (var3.onGround() && canPlayEmoteSafely(var3)) {
                  var6.joyHopsRemaining = 1;
                  var6.nextJoyHopTick = var4;
               }

               AddonSpeech.speakExact(var3, APOLOGY_FORGIVE_LINES[RNG.nextInt(APOLOGY_FORGIVE_LINES.length)], "радость", 9, null, var7);
            } else if (isPlayerSadChat(var2)) {
               setMood(var3, var0, var6, BoryaHumanBehaviorHelper.Mood.CUTE_AFFECTION, var4 + 1200L);
               var0.playSound(null, var3.blockPosition(), SoundEvents.CAT_PURR, SoundSource.PLAYERS, 0.4F, 1.02F);
               var0.sendParticles(ParticleTypes.HEART, var3.getX(), var3.getY() + 1.85, var3.getZ(), 4, 0.3, 0.2, 0.3, 0.02);
               AddonSpeech.speakExact(var3, PLAYER_SAD_COMFORT_LINES[RNG.nextInt(PLAYER_SAD_COMFORT_LINES.length)], "спокойно", 0, null, var7);
            } else if (!isInsultChat(var2)) {
               if (isCuteAffectionChat(var2)) {
                  var6.hitCounter = 0;
                  clearLegacyGrudge(var3);
                  setMood(var3, var0, var6, BoryaHumanBehaviorHelper.Mood.CUTE_AFFECTION, var4 + 1300L);
                  var0.playSound(null, var3.blockPosition(), SoundEvents.CAT_PURR, SoundSource.PLAYERS, 0.44F, 1.08F);
                  var0.sendParticles(ParticleTypes.HEART, var3.getX(), var3.getY() + 1.85, var3.getZ(), 5, 0.32, 0.22, 0.32, 0.02);
                  AddonSpeech.speakExact(var3, AFFECTION_CUTE_LINES[RNG.nextInt(AFFECTION_CUTE_LINES.length)], "радость", 7, null, var7);
               }
            } else {
               if (var8 != BoryaHumanBehaviorHelper.Mood.SULKING && var8 != BoryaHumanBehaviorHelper.Mood.ANGRY) {
                  setMood(var3, var0, var6, BoryaHumanBehaviorHelper.Mood.SULKING, var4 + 750L);
                  var0.playSound(null, var3.blockPosition(), SoundEvents.CAT_AMBIENT, SoundSource.NEUTRAL, 0.45F, 0.78F);
                  var0.sendParticles(ParticleTypes.SMOKE, var3.getX(), var3.getY() + 1.45, var3.getZ(), 3, 0.22, 0.18, 0.22, 0.02);
                  AddonSpeech.speakExact(var3, INSULT_SULK_LINES[RNG.nextInt(INSULT_SULK_LINES.length)], "ворчит", 13, null, var7);
               } else {
                  setMood(var3, var0, var6, BoryaHumanBehaviorHelper.Mood.ANGRY, var4 + 900L);
                  var0.playSound(null, var3.blockPosition(), SoundEvents.CAT_HISS, SoundSource.NEUTRAL, 0.45F, 1.15F);
                  var0.sendParticles(ParticleTypes.SMOKE, var3.getX(), var3.getY() + 1.45, var3.getZ(), 4, 0.25, 0.2, 0.25, 0.02);
                  AddonSpeech.speakExact(var3, INSULT_ANGRY_LINES[RNG.nextInt(INSULT_ANGRY_LINES.length)], "ворчит", 11, null, var7);
               }
            }
         }
      }
   }

   private static void setMood(BoryaEntity var0, ServerLevel var1, BoryaHumanBehaviorHelper.HumanState var2, BoryaHumanBehaviorHelper.Mood var3, long var4) {
      var2.mood = var3;
      var2.moodUntilTick = var4;
      var2.nextMoodVisualTick = 0L;
      if ((var3 == BoryaHumanBehaviorHelper.Mood.SULKING || var3 == BoryaHumanBehaviorHelper.Mood.ANGRY)
         && var0.isSprinting()
         && var3 == BoryaHumanBehaviorHelper.Mood.SULKING) {
         var0.setSprinting(false);
      }

      tickPersistentMoodVisuals(var0, var1, var2, var1.getGameTime());
   }

   private static boolean canPlayEmoteSafely(BoryaEntity var0) {
      if (!var0.isAlive() || var0.погиб() || var0.вОбмороке() || var0.isSleeping() || var0.isPassenger()) {
         return false;
      } else {
         return var0.isInLava() || var0.isOnFire() || var0.isFreezing()
            ? false
            : !BoryaPetHelper.isAnyPetSessionActive(var0) && !BoryaFriendAnimHelper.isActive(var0) && !BoryaAfkAnimHelper.isPlayingAfkAnim(var0);
      }
   }

   private static boolean isBubbleBusy(BoryaEntity var0) {
      try {
         return var0.bubble() != null && var0.bubble().говорит();
      } catch (Throwable var2) {
         return false;
      }
   }

   private static boolean hasNearCampfire(ServerLevel var0, BlockPos var1, int var2) {
      return CoreBugFixHooks.hasBlockEntityNearby(var0, var1, var2, 2, 2, var0x -> {
         if (!(var0x instanceof CampfireBlockEntity) && !(var0x instanceof AbstractFurnaceBlockEntity)) {
            return false;
         }

         BlockState var1x = var0x.getBlockState();
         return !var1x.hasProperty(BlockStateProperties.LIT) || Boolean.TRUE.equals(var1x.getValue(BlockStateProperties.LIT));
      });
   }

   private static void suppressLegacyCrouchGreet(BoryaEntity var0, long var1) {
      try {
         if (!buddyReflectInit) {
            buddyReflectInit = true;
            buddyStatesField = BuddyLifeHelper.class.getDeclaredField("STATES");
            buddyStatesField.setAccessible(true);
         }

         if (buddyStatesField == null) {
            return;
         }

         if (buddyStatesField.get(null) instanceof Map var4) {
            Object var5 = var4.get(var0.getUUID());
            if (var5 != null) {
               if (buddyNextCrouchField == null) {
                  Field var6 = var5.getClass().getDeclaredField("nextCrouchGreetTick");
                  var6.setAccessible(true);
                  Field var7 = var5.getClass().getDeclaredField("boryaCrouchUntilTick");
                  var7.setAccessible(true);
                  buddyNextCrouchField = var6;
                  buddyCrouchUntilField = var7;
               }

               buddyNextCrouchField.setLong(var5, var1 + 200L);
               if (buddyCrouchUntilField.getLong(var5) > 0L) {
                  buddyCrouchUntilField.setLong(var5, 0L);
               }
            }
         }
      } catch (Throwable var8) {
      }
   }

   private static void clearLegacyGrudge(BoryaEntity var0) {
      try {
         var0.обиделсяДо(0L);
      } catch (Throwable var8) {
      }

      try {
         if (!emoReflectInit) {
            emoReflectInit = true;
            emoStatesField = PlayerEmotionAndReactionsHelper.class.getDeclaredField("STATES");
            emoStatesField.setAccessible(true);
         }

         if (emoStatesField == null) {
            return;
         }

         if (emoStatesField.get(null) instanceof Map var2) {
            Object var3 = var2.get(var0.getUUID());
            if (var3 != null) {
               if (emoSadUntilField == null) {
                  Field var4 = var3.getClass().getDeclaredField("sadUntilTick");
                  var4.setAccessible(true);
                  Field var5 = var3.getClass().getDeclaredField("recentPlayerHits");
                  var5.setAccessible(true);
                  Field var6 = var3.getClass().getDeclaredField("announcedForgiven");
                  var6.setAccessible(true);
                  emoSadUntilField = var4;
                  emoRecentHitsField = var5;
                  emoForgivenField = var6;
               }

               emoSadUntilField.setLong(var3, 0L);
               emoRecentHitsField.setInt(var3, 0);
               emoForgivenField.setBoolean(var3, true);
            }
         }
      } catch (Throwable var7) {
      }
   }

   private static final class HumanState {
      BoryaHumanBehaviorHelper.Mood mood = BoryaHumanBehaviorHelper.Mood.CALM;
      long moodUntilTick = 0L;
      int hitCounter = 0;
      long lastPlayerHitTick = -9999L;
      int onGroundTicks = 0;
      long lastSprintJumpTick = -9999L;
      Route cachedChordRoute = null;
      int cachedChordStep = -1;
      int cachedFurthestK = -1;
      long cachedChordTick = -9999L;
      int crouchReplyRemaining = 0;
      long nextCrouchToggleTick = 0L;
      boolean crouchHeld = false;
      long crouchHoldMirrorUntilTick = 0L;
      long nextCrouchSpeechTick = 0L;
      int joyHopsRemaining = 0;
      long nextJoyHopTick = 0L;
      boolean playerWasSneaking = false;
      int playerSneakHoldTicks = 0;
      int playerCrouchBurst = 0;
      long crouchWindowStartTick = -9999L;
      long nextCrouchReactTick = 0L;
      boolean playerWasOnGround = true;
      int playerJumpBurst = 0;
      long jumpWindowStartTick = -9999L;
      long nextJumpReactTick = 0L;
      boolean playerWasSwinging = false;
      long nextWaveReactTick = 0L;
      long nextWaveSpeechTick = 0L;
      long nextDropPeekTick = 0L;
      long nextGazeMirrorTick = 0L;
      long nextJukeboxGrooveTick = 0L;
      long nextJukeboxScanTick = 0L;
      boolean nearJukebox = false;
      boolean bagRummageActive = false;
      int bagRummageStepsLeft = 0;
      int bagRummageSwappedSlot = -1;
      int bagRummageLastPickedSlot = -1;
      ItemStack bagRummageExpectedHand = ItemStack.EMPTY;
      long bagRummageNextStepTick = 0L;
      long nextBagRummageAllowedTick = 0L;
      BlockPos rainWindowPos = null;
      BlockPos rainStandPos = null;
      Vec3 rainOutsidePoint = null;
      long rainWindowWalkUntilTick = 0L;
      long rainWindowGazeUntilTick = 0L;
      boolean rainWindowArrived = false;
      long nextRainWindowAllowedTick = 0L;
      long nextRainWindowSpeechTick = 0L;
      int rainExposureTicks = 0;
      long nextCozyPurrTick = 0L;
      long nextMoodVisualTick = 0L;
      long nextPoutLookTick = 0L;
      String lastNoticedItemKey = "";
      long nextItemNoticeTick = 0L;
   }

   public enum Mood {
      CALM,
      CUTE_AFFECTION,
      PLAYFUL,
      SAD,
      SULKING,
      ANGRY;
   }
}

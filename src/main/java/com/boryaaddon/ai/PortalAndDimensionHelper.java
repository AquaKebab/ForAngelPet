package com.boryaaddon.ai;

import com.boryaaddon.skills.AddonBranch;
import com.boryaaddon.skills.AddonSkill;
import com.boryaaddon.skills.AddonSkillsData;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.Shulker;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.hurtingprojectile.LargeFireball;
import net.minecraft.world.entity.projectile.ShulkerBullet;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EndPortalBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.level.block.NetherPortalBlock;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.TicketType;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.Direction.Plane;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.entity.ai.village.poi.PoiManager.Occupancy;
import net.minecraft.util.BlockUtil.FoundRectangle;
import net.minecraft.server.MinecraftServer;

public final class PortalAndDimensionHelper {
   private static final Map<UUID, PortalAndDimensionHelper.DimState> STATES = new ConcurrentHashMap<>();
   private static final Set<UUID> FIRST_NETHER_SEEN = ConcurrentHashMap.newKeySet();
   private static final Set<UUID> FIRST_END_SEEN = ConcurrentHashMap.newKeySet();
   private static final Random RNG = new Random();
   private static final ThreadLocal<Boolean> CUSTOM_TELEPORT_ACTIVE = ThreadLocal.withInitial(() -> Boolean.FALSE);
   private static final String[] SNIFF_VAGUE_LINES = new String[]{
      "хм... чую вон там в породе какой-то интересный блок, но не разберу что это!",
      "стой, нос щекочет! Вон в той стороне спрятан необычный блок — оно там!",
      "усы прямо задёргались... чую что-то ценное вон там за стеной, глянешь?",
      "мм, странный запах из камня... кажется, вон там что-то хорошее лежит!",
      "тихо... чую какой-то редкий блок неподалёку, но не пойму какая именно руда! Вон туда!",
      "опа, чутьё сработало! Вон туда посмотри — там точно что-то прячется!",
      "хм, камень вон там пахнет по-особенному... наверняка ценный блок внутри!",
      "нюхом чую — вон в той стороне скрыто что-то любопытное!"
   };
   private static final String[] GUIDE_WAIT_LINES = new String[]{
      "Эй, не отставай! Портал в ту сторону, иди за мной!",
      "Жду тебя тут — подходи, поведём дальше к порталу!",
      "Ты где там? Держись рядом, я дорогу к порталу помню!",
      "Давай за мной, я подожду — нам туда, к порталу!"
   };
   private static final String[] GHAST_DEFLECT_LINES = new String[]{
      "ОТБИЛ ОБРАТНО В ГАСТА!! Лови свой шарик!",
      "Назад, огненный мячик!! Получай подачу!",
      "Ух, успел отбить шар гаста! Хороший удар получился!",
      "Не попадёшь по нам!! Отправил его обратно!"
   };
   private static final String[] GHAST_SCARED_LINES = new String[]{
      "ААА, ШАР ГАСТА!! Страшно, отбегаю в сторону!!", "Ой-ой, слишком быстро летит — прыгаем вбок!!"
   };
   private static final String[] GHAST_MISS_LINES = new String[]{"Ой, промахнулся по шару!! Ай!", "Блин, не успел отбить... больно!!"};

   private PortalAndDimensionHelper() {
   }

   public static void clearAll() {
      STATES.clear();
      FIRST_NETHER_SEEN.clear();
      FIRST_END_SEEN.clear();
   }

   public static boolean isCustomTeleportInProgress() {
      return Boolean.TRUE.equals(CUSTOM_TELEPORT_ACTIVE.get());
   }

   public static boolean isNether(Level var0) {
      return var0 != null && var0.dimension() == Level.NETHER;
   }

   public static boolean isEnd(Level var0) {
      return var0 != null && var0.dimension() == Level.END;
   }

   public static boolean isOverworld(Level var0) {
      return var0 != null && var0.dimension() == Level.OVERWORLD;
   }

   public static boolean isAllowedDimension(Level var0) {
      return isOverworld(var0) || isNether(var0) || isEnd(var0);
   }

   public static boolean isGuidingToPortal(BoryaEntity var0) {
      if (var0 == null) {
         return false;
      }

      PortalAndDimensionHelper.DimState var1 = STATES.get(var0.getUUID());
      return var1 != null && var1.guidePortalPos != null;
   }

   public static boolean isEnteringPortal(BoryaEntity var0) {
      if (var0 == null) {
         return false;
      }

      PortalAndDimensionHelper.DimState var1 = STATES.get(var0.getUUID());
      return var1 != null && var1.pendingPortalPos != null;
   }

   public static boolean hasActivePlayerCommand(BoryaEntity var0) {
      return var0 != null && var0.level() != null && hasActivePlayerCommand(var0, var0.level().getGameTime());
   }

   public static boolean hasActivePlayerCommand(BoryaEntity var0, long var1) {
      if (var0 == null) {
         return false;
      } else if (!PiglinBarterHelper.isBarteringActive(var0) && !DragonFightHelper.isManualFocusActive(var0)) {
         PortalAndDimensionHelper.DimState var3 = STATES.get(var0.getUUID());
         return var3 == null ? false : var3.pendingPortalPos != null || var3.guidePortalPos != null || var1 < var3.playerCommandPriorityUntilTick;
      } else {
         return true;
      }
   }

   public static void markPlayerCommandPriority(BoryaEntity var0, long var1, long var3) {
      if (var0 != null) {
         PortalAndDimensionHelper.DimState var5 = STATES.computeIfAbsent(var0.getUUID(), var0x -> new PortalAndDimensionHelper.DimState());
         var5.playerCommandPriorityUntilTick = Math.max(var5.playerCommandPriorityUntilTick, var1 + var3);
      }
   }

   public static void suppressPortalForSameDimFollow(BoryaEntity var0, long var1, long var3) {
      if (var0 != null) {
         PortalAndDimensionHelper.DimState var5 = STATES.computeIfAbsent(var0.getUUID(), var0x -> new PortalAndDimensionHelper.DimState());
         var5.pendingPortalPos = null;
         var5.guidePortalPos = null;
         var5.insidePortalTicks = 0;
         var5.portalAvoidUntilTick = Math.max(var5.portalAvoidUntilTick, var1 + var3);
      }
   }

   public static void cancelActiveOrders(BoryaEntity var0) {
      if (var0 != null) {
         ElytraFlightHelper.forceLandIfFlying(var0);
         PortalAndDimensionHelper.DimState var1 = STATES.get(var0.getUUID());
         if (var1 != null) {
            var1.guidePortalPos = null;
            var1.pendingPortalPos = null;
            var1.insidePortalTicks = 0;
            var1.playerCommandPriorityUntilTick = 0L;
         }
      }
   }

   public static boolean togglePortalGuide(BoryaEntity var0, ServerLevel var1, ServerPlayer var2) {
      if (isGuidingToPortal(var0)) {
         PortalAndDimensionHelper.DimState var3 = STATES.get(var0.getUUID());
         if (var3 != null) {
            var3.guidePortalPos = null;
         }

         var0.getNavigation().stop();
         AddonSpeech.speakExact(var0, "Хорошо, больше не веду к порталу!", "спокойно", 3, (String)null, var2 != null ? var2.getEyePosition() : null);
         return true;
      } else {
         return startPortalGuide(var0, var1, var2);
      }
   }

   public static boolean toggleEnterPortal(BoryaEntity var0, ServerLevel var1, ServerPlayer var2) {
      if (isEnteringPortal(var0)) {
         PortalAndDimensionHelper.DimState var3 = STATES.get(var0.getUUID());
         if (var3 != null) {
            var3.pendingPortalPos = null;
            var3.insidePortalTicks = 0;
         }

         var0.getNavigation().stop();
         AddonSpeech.speakExact(var0, "Ладно, остаюсь здесь — в портал не иду!", "спокойно", 3, (String)null, var2 != null ? var2.getEyePosition() : null);
         return true;
      } else {
         return requestEnterPortal(var0, var1, var2, false, false);
      }
   }

   public static boolean startPortalGuide(BoryaEntity var0, ServerLevel var1, ServerPlayer var2) {
      if (var0 == null || var1 == null || var2 == null) {
         return false;
      }

      if (!AddonSkillsData.has(AddonSkill.NETHER_PORTAL_COURAGE) && !AddonSkillsData.has(AddonSkill.END_PORTAL_STEP)) {
         AddonSpeech.speakExact(
            var0, "Открой навык «Смелость портала» в ветке Ад — тогда я смогу сам вести тебя к порталу!", "вопрос", 6, (String)null, var2.getEyePosition()
         );
         return true;
      }

      interruptCompetingTasks(var0);
      CoreBugFixHooks.cancelAllPhase8Tasks(var0);
      AddonBoryaState.stopOrder(var0);
      BoryaFollowHelper.onClearedStayMode(var0);
      BoryaFollowHelper.onSentHome(var0);
      var0.flip("ходить за мной", false);
      PortalAndDimensionHelper.DimState var3 = STATES.computeIfAbsent(var0.getUUID(), var0x -> new PortalAndDimensionHelper.DimState());
      var3.pendingPortalPos = null;
      PiglinBarterHelper.stopBarter(var0, (ServerPlayer)null, false);
      BlockPos var4 = findNearestPortalFast(var1, var0.blockPosition(), var2.blockPosition(), 128, false);
      if (var4 == null) {
         var4 = findNearestPortalFast(var1, var0.blockPosition(), var2.blockPosition(), 64, true);
      }

      if (var4 == null) {
         if (isNether(var1) && var3.lastNetherPortalPos != null) {
            var4 = var3.lastNetherPortalPos;
         } else if (isEnd(var1) && var3.lastEndPortalPos != null) {
            var4 = var3.lastEndPortalPos;
         } else if (var3.lastNetherPortalPos != null) {
            var4 = var3.lastNetherPortalPos;
         }
      }

      if (var4 == null) {
         AddonSpeech.speakExact(
            var0,
            "Я в радиусе 128 блоков портала не чую... Подойдём ближе к порталу или построим его — тогда сразу запомню!",
            "вопрос",
            6,
            (String)null,
            var2.getEyePosition()
         );
         return true;
      } else {
         BlockPos var5 = findSafeStandableSpot(var1, var4, 3, true);
         BlockPos var6 = var5 != null ? var5.immutable() : var4.immutable();
         long var7 = var1.getGameTime();
         var3.guidePortalPos = var6;
         var3.guidePlayerId = var2.getUUID();
         var3.guideUntilTick = var7 + 3600L;
         var3.nextGuideWaitLineTick = var7 + 80L;
         var3.nextGuideStepTick = var7;
         var3.lastGuideX = var0.getX();
         var3.lastGuideZ = var0.getZ();
         var3.guideStallCount = 0;
         var3.playerCommandPriorityUntilTick = var7 + 3600L;
         int var9 = (int)Math.round(Math.sqrt(var0.blockPosition().distSqr(var6)));
         AddonSpeech.speakExact(
            var0,
            "Нашёл портал! Примерно " + var9 + " блоков отсюда — иди за мной, я приведу тебя прямо к нему!",
            "радость",
            9,
            (String)null,
            Vec3.atCenterOf(var6)
         );
         stepTowardPortalGuide(var0, var1, var2, var3, var7);
         return true;
      }
   }

   public static boolean requestEnterPortal(BoryaEntity var0, ServerLevel var1, ServerPlayer var2, boolean var3, boolean var4) {
      if (var0 != null && var1 != null) {
         ElytraFlightHelper.forceLandIfFlying(var0);
         interruptCompetingTasks(var0);
         BlockPos var5 = var2 != null ? var2.blockPosition() : var0.blockPosition();
         BlockPos var6 = findNearestPortalFast(var1, var0.blockPosition(), var5, 64, false);
         BlockPos var7 = findNearestPortalFast(var1, var0.blockPosition(), var5, 48, true);
         BlockPos var8 = null;
         boolean var9 = false;
         if (var3 && var7 != null) {
            var8 = var7;
            var9 = true;
         } else if (var4 && var6 != null) {
            var8 = var6;
            var9 = false;
         } else if (var6 != null && var7 != null) {
            if (var0.blockPosition().distSqr(var7) < var0.blockPosition().distSqr(var6)) {
               var8 = var7;
               var9 = true;
            } else {
               var8 = var6;
               var9 = false;
            }
         } else if (var7 != null) {
            var8 = var7;
            var9 = true;
         } else if (var6 != null) {
            var8 = var6;
            var9 = false;
         }

         if (var8 == null) {
            AddonSpeech.speakExact(
               var0,
               "Я рядом портала не вижу... Подведи меня поближе, тогда сразу зайду!",
               "вопрос",
               6,
               (String)null,
               var2 != null ? var2.getEyePosition() : null
            );
            return true;
         }

         var8 = findPortalFeetPos(var1, var8, var9);
         long var10 = var1.getGameTime();
         PortalAndDimensionHelper.DimState var12 = STATES.computeIfAbsent(var0.getUUID(), var0x -> new PortalAndDimensionHelper.DimState());
         var12.guidePortalPos = null;
         var12.pendingPortalPos = var8;
         var12.pendingEndPortal = var9;
         var12.pendingPortalStartTick = var10;
         var12.pendingPortalUntilTick = var10 + 500L;
         var12.insidePortalTicks = 0;
         var12.portalCooldownUntilTick = 0L;
         var12.requesterPlayerId = var2 != null ? var2.getUUID() : null;
         var12.playerCommandPriorityUntilTick = var10 + 500L;
         String var13;
         if (var9) {
            var13 = isEnd(var1) ? "Обратно домой через энд-портал? Ура, уже иду внутрь!" : "В Энд?! Ух, страшновато, но с тобой шагну прямо в портал!";
         } else {
            var13 = isNether(var1)
               ? "Уходим из Ада через портал? Отличная идея, уже захожу внутрь!"
               : "В Ад через портал? ладно, жарковато там... но иду прямо туда!";
         }

         AddonSpeech.speakExact(var0, var13, "радость", 6, (String)null, Vec3.atCenterOf(var8));
         var0.getNavigation().moveTo(var8.getX() + 0.5, var8.getY(), var8.getZ() + 0.5, 1.25);
         return true;
      } else {
         return false;
      }
   }

   public static boolean tryHandlePortalChat(BoryaEntity var0, ServerLevel var1, ServerPlayer var2, String var3, String[] var4) {
      if (var0 != null && var1 != null && var2 != null && var3 != null) {
         long var5 = var1.getGameTime();
         if (PlayerEmotionAndReactionsHelper.tryHandleApology(var0, var2, var3)) {
            return true;
         }

         boolean var7 = var3.contains("иди сюда") || var3.contains("встань сюда") || var3.contains("стой сюда") || var3.contains("подойди сюда");
         boolean var8 = var7
            || var3.contains("ко мне")
            || var3.contains("иди ко мне")
            || var3.contains("подойди")
            || var3.contains("иди за мной")
            || var3.contains("пошли за мной")
            || var3.contains("следуй за мной");
         boolean var9 = var3.contains("хватит вести")
            || var3.contains("перестань вести")
            || var3.contains("отмени портал")
            || var3.contains("не иди в портал")
            || var3.contains("хватит торговать")
            || var3.contains("перестань торговать");
         if (var8) {
            boolean var16 = isGuidingToPortal(var0) || isEnteringPortal(var0) || PiglinBarterHelper.isBarteringActive(var0);
            cancelActiveOrders(var0);
            suppressPortalForSameDimFollow(var0, var5, 240L);
            PiglinBarterHelper.stopBarter(var0, (ServerPlayer)null, false);
            DragonFightHelper.stopManualFocus(var0);
            interruptCompetingTasks(var0);
            markPlayerCommandPriority(var0, var5, 240L);
            if (var7) {
               BoryaFollowHelper.startComeHereHold(var0, var1, var2, null, true);
               return true;
            } else {
               var0.flip("ходить за мной", true);
               var0.sendTo(var2.blockPosition(), var2);
               var0.getNavigation().moveTo(var2, 1.25);
               if (var16) {
                  AddonSpeech.speakExact(var0, "Бросаю дела — уже бегу к тебе!", "радость", 9, (String)null, var2.getEyePosition());
                  return true;
               } else {
                  return false;
               }
            }
         } else {
            if (var9) {
               cancelActiveOrders(var0);
               PiglinBarterHelper.stopBarter(var0, (ServerPlayer)null, false);
               DragonFightHelper.stopManualFocus(var0);
               var0.getNavigation().stop();
               AddonSpeech.speakExact(var0, "Понял, остановился! Что делаем дальше?", "спокойно", 3, (String)null, var2.getEyePosition());
               return true;
            }

            boolean var10 = var3.contains("дракон") || var3.contains("кристалл") || var3.contains("кристал");
            if (!var10 || !var3.contains("бей") && !var3.contains("атак") && !var3.contains("ломай") && !var3.contains("сбей") && !var3.contains("убей")) {
               if (var3.contains("принюх") || var3.contains("понюхай") || var3.contains("нюхай пород")) {
                  return triggerNetherSniffNow(var0, var1, var2);
               }

               if (PiglinBarterHelper.tryHandleChat(var0, var1, var2, var3)) {
                  return true;
               }

               if (ElytraFlightHelper.tryHandleChat(var0, var1, var2, var3)) {
                  return true;
               }

               boolean var11 = var3.contains("портал");
               boolean var12 = var11
                  && (
                     var3.contains("отвед")
                        || var3.contains("вед")
                        || var3.contains("покаж")
                        || var3.contains("где")
                        || var3.contains("дорог")
                        || var3.contains("найди")
                        || var3.contains("провед")
                  );
               if (var12) {
                  return startPortalGuide(var0, var1, var2);
               }

               boolean var13 = var3.contains("в ад") || var3.contains("незер") || var3.contains("в незер");
               boolean var14 = var3.contains("в энд") || var3.contains("в край") || var3.contains("эндер портал") || var3.contains("энд портал");
               boolean var15 = var3.contains("зайди")
                  || var3.contains("зайти")
                  || var3.contains("иди")
                  || var3.contains("пошли")
                  || var3.contains("идём")
                  || var3.contains("идем")
                  || var3.contains("прыгай")
                  || var3.contains("прыгн")
                  || var3.contains("запрыг")
                  || var3.contains("ныря")
                  || var3.contains("заходи")
                  || var3.contains("залезь")
                  || var3.contains("шагай")
                  || var3.contains("вернись")
                  || var3.contains("обратно")
                  || var3.contains("через портал");
               return !var11 && (!var15 || !var13 && !var14) ? false : requestEnterPortal(var0, var1, var2, var14, var13);
            } else {
               return DragonFightHelper.requestDragonHelp(var0, var1, var2);
            }
         }
      } else {
         return false;
      }
   }

   public static boolean onPlayerChangedDimension(BoryaEntity var0) {
      if (!(var0 != null && var0.level() instanceof ServerLevel var2)) {
         return false;
      }

      if (!var0.вОбмороке() && !var0.isSleeping()) {
         BlockPos var3 = findNearestPortalFast(var2, var0.blockPosition(), var0.blockPosition(), 40, false);
         BlockPos var4 = findNearestPortalFast(var2, var0.blockPosition(), var0.blockPosition(), 40, true);
         BlockPos var5 = null;
         boolean var6 = false;
         if (var3 != null && var4 != null) {
            if (var0.blockPosition().distSqr(var4) < var0.blockPosition().distSqr(var3)) {
               var5 = var4;
               var6 = true;
            } else {
               var5 = var3;
            }
         } else if (var4 != null) {
            var5 = var4;
            var6 = true;
         } else if (var3 != null) {
            var5 = var3;
         }

         if (var5 == null) {
            return false;
         }

         var5 = findPortalFeetPos(var2, var5, var6);
         interruptCompetingTasks(var0);

         try {
            var2.getChunkSource().addRegionTicket(TicketType.PORTAL, new ChunkPos(var5), 3, var5);
         } catch (Throwable var10) {
         }

         long var7 = var2.getGameTime();
         PortalAndDimensionHelper.DimState var9 = STATES.computeIfAbsent(var0.getUUID(), var0x -> new PortalAndDimensionHelper.DimState());
         var9.pendingPortalPos = var5;
         var9.pendingEndPortal = var6;
         var9.pendingPortalStartTick = var7;
         var9.pendingPortalUntilTick = var7 + 450L;
         var9.insidePortalTicks = 0;
         var9.portalCooldownUntilTick = 0L;
         var9.playerCommandPriorityUntilTick = var7 + 450L;
         AddonSpeech.speakExact(var0, "Эй, подожди меня! Иду прямо в портал за тобой!", "вопрос", 6, (String)null, Vec3.atCenterOf(var5));
         var0.getNavigation().moveTo(var5.getX() + 0.5, var5.getY(), var5.getZ() + 0.5, 1.25);
         return true;
      } else {
         return false;
      }
   }

   public static void tickEveryTick(BoryaEntity var0, ServerLevel var1) {
      FieldOrders.tickOffhandTotem(var0, var1);
      if (var0 != null && var1 != null) {
         long var2 = var1.getGameTime();
         BoryaFollowHelper.tickComeHereHold(var0, var1, var2);
         ElytraFlightHelper.tickEveryTick(var0, var1, var2);
         if (isEnd(var1)) {
            DragonFightHelper.tickEveryTick(var0, var1, var2);
         }

         if (ElytraFlightHelper.isFlying(var0)) {
            return;
         }
      }

      if (var0 != null && var1 != null && var0.isAlive() && !var0.вОбмороке()) {
         long var24 = var1.getGameTime();
         PortalAndDimensionHelper.DimState var4 = STATES.get(var0.getUUID());
         if (var4 != null && var4.pointingUntilTick > 0L) {
            if (var24 >= var4.pointingUntilTick) {
               var4.pointingUntilTick = 0L;
               var4.pointingTarget = null;
               var0.показывать(false);
            } else if (var4.pointingTarget != null) {
               var0.показывать(true);
               facePointSmoothly(var0, var4.pointingTarget);
            }
         }

         if (var4 != null && var4.pendingPortalPos != null) {
            if (var24 > var4.pendingPortalUntilTick) {
               var4.pendingPortalPos = null;
               var4.insidePortalTicks = 0;
            } else {
               BlockPos var5 = var4.pendingPortalPos;
               Vec3 var6 = new Vec3(var5.getX() + 0.5, var5.getY() + 0.1, var5.getZ() + 0.5);
               double var7 = var6.x - var0.getX();
               double var9 = var6.z - var0.getZ();
               double var11 = var7 * var7 + var9 * var9;
               boolean var13 = isStandingInEndPortal(var1, var0.blockPosition());
               boolean var14 = var13 || isStandingInPortal(var1, var0.blockPosition());
               boolean var15 = var4.pendingEndPortal && var11 <= 1.35 && Math.abs(var5.getY() - var0.getY()) <= 1.6;
               long var16 = var4.pendingPortalStartTick > 0L ? var24 - var4.pendingPortalStartTick : 0L;
               if (!var14 && !var15) {
                  if (var1.players().isEmpty() && var16 >= 45L && var11 <= 256.0 && var24 >= var4.portalCooldownUntilTick) {
                     boolean var27 = var4.pendingEndPortal;
                     var4.pendingPortalPos = null;
                     var4.insidePortalTicks = 0;
                     teleportBoryaThroughPortal(var0, var1, var27, var4, var24);
                     return;
                  }

                  if (var11 <= 20.25 && var5.getY() <= var0.getY() + (var4.pendingEndPortal ? 3.2 : 1.5)) {
                     double var26 = Math.max(0.05, Math.sqrt(var11));
                     double var28 = Math.min(0.28, Math.max(0.18, var26 * 0.18));
                     double var22 = var0.getDeltaMovement().y;
                     if ((var5.getY() > var0.getY() + 0.15 || var0.horizontalCollision || var4.pendingEndPortal && var11 <= 6.25) && var0.onGround()
                        )
                      {
                        var22 = 0.45;
                     }

                     var0.setDeltaMovement(var7 / var26 * var28, var22, var9 / var26 * var28);
                     var0.hurtMarked = true;
                     facePointSmoothly(var0, var6);
                  } else if (var24 % 8L == 0L) {
                     var0.getNavigation().moveTo(var6.x, var5.getY(), var6.z, 1.25);
                     facePointSmoothly(var0, var6);
                  }
               } else {
                  var4.insidePortalTicks++;
                  if (var11 > 0.08) {
                     double var18 = Math.min(0.18, Math.sqrt(var11) * 0.25);
                     double var20 = Math.max(0.05, Math.sqrt(var11));
                     var0.setDeltaMovement(var7 / var20 * var18, var0.getDeltaMovement().y, var9 / var20 * var18);
                  }

                  int var25 = !var4.pendingEndPortal && !var13 ? 6 : 1;
                  if (var4.insidePortalTicks >= var25 && var24 >= var4.portalCooldownUntilTick) {
                     boolean var19 = var4.pendingEndPortal || var13;
                     var4.pendingPortalPos = null;
                     var4.insidePortalTicks = 0;
                     teleportBoryaThroughPortal(var0, var1, var19, var4, var24);
                     return;
                  }
               }
            }
         }
      }
   }

   public static void tickFast(BoryaEntity var0, ServerLevel var1, long var2) {
      if (var0 != null && var1 != null && var0.isAlive() && !var0.вОбмороке()) {
         PortalAndDimensionHelper.DimState var4 = STATES.computeIfAbsent(var0.getUUID(), var0x -> new PortalAndDimensionHelper.DimState());
         if (var4.pendingPortalPos == null && var2 >= var4.portalCooldownUntilTick && var2 % 8L == 0L && var1.players().isEmpty()) {
            MinecraftServer var5 = var1.getServer();
            ServerPlayer var6 = findPlayerInOtherDimension(var5, var1, false);
            ServerPlayer var7 = findPlayerInOtherDimension(var5, var1, true);
            if (var6 != null) {
               BlockPos var8 = findNearestPortalFast(var1, var0.blockPosition(), var0.blockPosition(), 40, false);
               if (var8 != null) {
                  var4.pendingPortalPos = findPortalFeetPos(var1, var8, false);
                  var4.pendingEndPortal = false;
                  var4.pendingPortalStartTick = var2;
                  var4.pendingPortalUntilTick = var2 + 450L;
                  var4.insidePortalTicks = 0;
                  var4.requesterPlayerId = var6.getUUID();
                  interruptCompetingTasks(var0);
               }
            } else if (var7 != null) {
               BlockPos var15 = findNearestPortalFast(var1, var0.blockPosition(), var0.blockPosition(), 40, true);
               if (var15 != null) {
                  var4.pendingPortalPos = findPortalFeetPos(var1, var15, true);
                  var4.pendingEndPortal = true;
                  var4.pendingPortalStartTick = var2;
                  var4.pendingPortalUntilTick = var2 + 450L;
                  var4.insidePortalTicks = 0;
                  var4.requesterPlayerId = var7.getUUID();
                  interruptCompetingTasks(var0);
               }
            }
         }

         if (var4.pendingPortalPos == null && var2 >= var4.portalCooldownUntilTick && isStandingInPortal(var1, var0.blockPosition())) {
            boolean var12 = isStandingInEndPortal(var1, var0.blockPosition());
            ServerPlayer var13 = findOwnerInSameDimension(var1, var0);
            boolean var14 = findPlayerInOtherDimension(var1.getServer(), var1, var12) != null;
            boolean var16 = isSurroundedByLava(var1, var0.blockPosition());
            boolean var9 = var13 != null && (var0.switched("ходить за мной") || BoryaFollowHelper.isFollowingPlayer(var0));
            boolean var10 = var13 != null && !var14 && !var16;
            if (var2 >= var4.portalAvoidUntilTick && !var9 && !var10) {
               var4.insidePortalTicks += 4;
               int var17 = var14 ? 8 : (var16 ? 12 : 40);
               if (var4.insidePortalTicks >= var17) {
                  var4.insidePortalTicks = 0;
                  teleportBoryaThroughPortal(var0, var1, var12, var4, var2);
                  return;
               }
            } else {
               var4.insidePortalTicks = 0;
               if (var13 != null) {
                  stepOutOfPortalToward(var0, var1, var13.position());
               } else {
                  BlockPos var11 = findSafeStandableSpot(var1, var0.blockPosition(), 2, true);
                  if (var11 != null && !isStandingInPortal(var1, var11)) {
                     stepOutOfPortalToward(var0, var1, Vec3.atCenterOf(var11));
                  }
               }
            }
         } else if (var4.pendingPortalPos == null) {
            var4.insidePortalTicks = 0;
         }

         if (var4.guidePortalPos != null) {
            tickPortalGuide(var0, var1, var4, var2);
         }

         if (isNether(var1)) {
            tickNetherAI(var0, var1, var4, var2);
         } else if (isEnd(var1)) {
            tickEndAI(var0, var1, var4, var2);
            DragonFightHelper.tick(var0, var1, var2);
         }

         PiglinBarterHelper.tick(var0, var1, var2);
         ElytraFlightHelper.tick(var0, var1, var2);
         if (!var0.isSleeping() && !ElytraFlightHelper.isFlying(var0)) {
            PlayerEmotionAndReactionsHelper.tick(var0, var1, var2);
         }
      }
   }

   private static void tickPortalGuide(BoryaEntity var0, ServerLevel var1, PortalAndDimensionHelper.DimState var2, long var3) {
      if (var3 > var2.guideUntilTick) {
         var2.guidePortalPos = null;
      } else {
         ServerPlayer var5 = findPlayerByIdOrNearest(var1, var0, var2.guidePlayerId, 64.0);
         if (var5 == null) {
            var2.guidePortalPos = null;
         } else {
            double var6 = var0.blockPosition().distSqr(var2.guidePortalPos);
            double var8 = var5.blockPosition().distSqr(var2.guidePortalPos);
            if (var6 <= 25.0 && var8 <= 49.0) {
               BlockPos var12 = var2.guidePortalPos;
               var2.guidePortalPos = null;
               var0.getNavigation().stop();
               facePointSmoothly(var0, Vec3.atCenterOf(var12));
               AddonSpeech.speakExact(var0, "Вот и пришли! Портал прямо здесь — можешь заходить!", "радость", 9, "CELEBRATE_HOP", Vec3.atCenterOf(var12));
            } else if (var6 <= 16.0) {
               var0.getNavigation().stop();
               facePointSmoothly(var0, var5.getEyePosition());
               if (var3 >= var2.nextGuideWaitLineTick) {
                  var2.nextGuideWaitLineTick = var3 + 140L;
                  AddonSpeech.speakExact(var0, "Я уже у портала! Подходи сюда!", "радость", 9, (String)null, var5.getEyePosition());
               }
            } else {
               double var10 = var0.distanceToSqr(var5);
               if (var10 > 196.0) {
                  var0.getNavigation().stop();
                  facePointSmoothly(var0, var5.getEyePosition());
                  if (var3 >= var2.nextGuideWaitLineTick) {
                     var2.nextGuideWaitLineTick = var3 + 140L;
                     AddonSpeech.speakExact(var0, GUIDE_WAIT_LINES[RNG.nextInt(GUIDE_WAIT_LINES.length)], "вопрос", 6, (String)null, var5.getEyePosition());
                  }
               } else if (var3 >= var2.nextGuideStepTick || var0.getNavigation().isDone()) {
                  var2.nextGuideStepTick = var3 + 10L;
                  stepTowardPortalGuide(var0, var1, var5, var2, var3);
               }
            }
         }
      }
   }

   private static void stepTowardPortalGuide(BoryaEntity var0, ServerLevel var1, ServerPlayer var2, PortalAndDimensionHelper.DimState var3, long var4) {
      Vec3 var6 = var0.position();
      Vec3 var7 = Vec3.atCenterOf(var3.guidePortalPos);
      Vec3 var8 = var7.subtract(var6);
      double var9 = var8.length();
      double var11 = Math.hypot(var6.x - var3.lastGuideX, var6.z - var3.lastGuideZ);
      if (var11 < 0.45) {
         var3.guideStallCount++;
      } else {
         var3.guideStallCount = 0;
         var3.lastGuideX = var6.x;
         var3.lastGuideZ = var6.z;
      }

      BlockPos var13;
      if (var9 <= 16.0) {
         var13 = var3.guidePortalPos;
      } else {
         double var14 = Math.min(12.0, var9);
         Vec3 var16 = var6.add(var8.scale(var14 / var9));
         int var17 = Mth.floor(var16.x);
         int var18 = Mth.floor(var16.z);
         int var19 = Mth.floor(var16.y);
         if (isOverworld(var1) && var1.canSeeSky(var0.blockPosition().above())) {
            int var20 = var1.getHeight(Types.MOTION_BLOCKING_NO_LEAVES, var17, var18);
            if (var20 > var1.getMinY() + 4) {
               var19 = var20;
            }
         }

         BlockPos var26 = new BlockPos(var17, var19, var18);
         BlockPos var21 = findSafeStandableSpot(var1, var26, 6, false);
         if (var21 == null && !isOverworld(var1)) {
            var21 = findSafeStandableSpot(var1, new BlockPos(var17, var0.blockPosition().getY(), var18), 8, false);
         }

         var13 = var21 != null ? var21 : var3.guidePortalPos;
      }

      boolean var23 = var0.getNavigation().moveTo(var13.getX() + 0.5, var13.getY(), var13.getZ() + 0.5, 1.22);
      facePointSmoothly(var0, Vec3.atCenterOf(var13));
      if (!var23 || var3.guideStallCount >= 2) {
         try {
            var0.sendTo(var13);
         } catch (Throwable var22) {
         }

         if (var3.guideStallCount >= 3 && var0.onGround()) {
            double var15 = var13.getX() + 0.5 - var6.x;
            double var24 = var13.getZ() + 0.5 - var6.z;
            double var25 = Math.max(0.1, Math.hypot(var15, var24));
            var0.setDeltaMovement(var15 / var25 * 0.24, var0.horizontalCollision ? 0.44 : var0.getDeltaMovement().y, var24 / var25 * 0.24);
            var0.hurtMarked = true;
         }
      }
   }

   public static TeleportTransition ensurePlayerNearTransition(BoryaEntity var0, TeleportTransition var1) {
      if (!isCustomTeleportInProgress() && var0 != null && var1 != null) {
         ServerLevel var2 = var1.comp_2820();
         if (var2 != null && var0.level() instanceof ServerLevel var4) {
            PortalAndDimensionHelper.DimState var5 = STATES.computeIfAbsent(var0.getUUID(), var0x -> new PortalAndDimensionHelper.DimState());
            boolean var6 = isEnd(var4) || isEnd(var2);
            if (var1.comp_2821() != null) {
               BlockPos var7 = BlockPos.containing(var1.comp_2821());
               if (!var6) {
                  BlockPos var8 = findExactNetherPortalInteriorFeet(var2, var7, 24);
                  if (var8 != null) {
                     return new TeleportTransition(
                        var2,
                        new Vec3(var8.getX() + 0.5, var8.getY() + 0.05, var8.getZ() + 0.5),
                        Vec3.ZERO,
                        var0.getYHeadRot(),
                        var0.getXRot(),
                        TeleportTransition.PLAY_PORTAL_SOUND.then(TeleportTransition.PLACE_PORTAL_TICKET)
                     );
                  }
               }

               if (BoryaSmartMineHelper.isStrictlySafeArrival(var2, var7)) {
                  return var1;
               }
            }

            Vec3 var9 = findSafePortalDestination(var0, var4, var2, var6, var5);
            return new TeleportTransition(
               var2, var9, Vec3.ZERO, var0.getYHeadRot(), var0.getXRot(), TeleportTransition.PLAY_PORTAL_SOUND.then(TeleportTransition.PLACE_PORTAL_TICKET)
            );
         } else {
            return var1;
         }
      } else {
         return var1;
      }
   }

   public static BlockPos findExactNetherPortalInteriorFeet(ServerLevel var0, BlockPos var1, int var2) {
      if (var0 != null && var1 != null) {
         BlockPos var3 = null;
         if (var0.getBlockState(var1).getBlock() == Blocks.NETHER_PORTAL) {
            var3 = var1;
         } else if (var0.getBlockState(var1.below()).getBlock() == Blocks.NETHER_PORTAL) {
            var3 = var1.below();
         } else if (var0.getBlockState(var1.above()).getBlock() == Blocks.NETHER_PORTAL) {
            var3 = var1.above();
         }

         if (var3 == null) {
            try {
               Optional var4 = var0.getPortalForcer().findClosestPortalPosition(var1, isNether(var0), var0.getWorldBorder());
               if (var4.isPresent()
                  && ((BlockPos)var4.get()).distSqr(var1) <= (double)var2 * var2
                  && var0.getBlockState((BlockPos)var4.get()).getBlock() == Blocks.NETHER_PORTAL) {
                  var3 = (BlockPos)var4.get();
               }
            } catch (Throwable var10) {
            }
         }

         if (var3 == null) {
            var3 = findNearestPortalFast(var0, var1, var1, var2, false);
         }

         if (var3 == null) {
            return null;
         }

         BlockPos var11 = findPortalFeetPos(var0, var3, false);
         BlockState var5 = var0.getBlockState(var11);
         BlockState var6 = var0.getBlockState(var11.above());
         BlockState var7 = var0.getBlockState(var11.below());
         boolean var8 = !isDangerousHotBlock(var0, var11.above())
            && var6.getCollisionShape(var0, var11.above()).isEmpty()
            && var6.getFluidState().isEmpty();
         boolean var9 = !var7.isAir()
            && var7.getFluidState().isEmpty()
            && !isDangerousHotBlock(var0, var11.below())
            && !var7.getCollisionShape(var0, var11.below()).isEmpty();
         return var5.getBlock() == Blocks.NETHER_PORTAL && var8 && var9 ? var11 : null;
      } else {
         return null;
      }
   }

   private static void teleportBoryaThroughPortal(BoryaEntity var0, ServerLevel var1, boolean var2, PortalAndDimensionHelper.DimState var3, long var4) {
      MinecraftServer var6 = var1.getServer();
      if (var6 != null) {
         ResourceKey var7;
         if (var2) {
            var7 = isEnd(var1) ? Level.OVERWORLD : Level.END;
         } else {
            var7 = isNether(var1) ? Level.OVERWORLD : Level.NETHER;
         }

         ServerLevel var8 = var6.method_3847(var7);
         if (var8 != null) {
            if (isNether(var1)) {
               var3.lastNetherPortalPos = var0.blockPosition();
            } else if (isEnd(var1)) {
               var3.lastEndPortalPos = var0.blockPosition();
            }

            TeleportTransition var9 = resolveVanillaOrSafeTransition(var0, var1, var8, var2, var3);
            var3.portalCooldownUntilTick = var4 + 180L;
            CUSTOM_TELEPORT_ACTIVE.set(Boolean.TRUE);

            Entity var10;
            try {
               var10 = var0.teleport(var9);
            } finally {
               CUSTOM_TELEPORT_ACTIVE.set(Boolean.FALSE);
            }

            if (var10 instanceof BoryaEntity var11) {
               PortalAndDimensionHelper.DimState var12 = STATES.computeIfAbsent(var11.getUUID(), var0x -> new PortalAndDimensionHelper.DimState());
               var12.portalCooldownUntilTick = var8.getGameTime() + 300L;
               var12.portalAvoidUntilTick = var8.getGameTime() + 600L;
               var11.setPortalCooldown();
               var11.fallDistance = 0.0F;
               var11.setDeltaMovement(Vec3.ZERO);
               var12.pendingPortalPos = null;
               var12.insidePortalTicks = 0;
               var11.getNavigation().stop();
               BoryaSmartMineHelper.ensureSafePostPortalArrival(var11, var8);
               if (isNether(var8)) {
                  var12.lastNetherPortalPos = var11.blockPosition();
                  AddonSkillsData var17 = AddonSkillsData.get(var6);
                  boolean var19 = FIRST_NETHER_SEEN.add(var11.getUUID()) && !AddonSkillsData.isDiscovered(AddonBranch.NETHER);
                  var17.discoverBranch(var6, AddonBranch.NETHER);
                  var17.addXp(var6, AddonBranch.NETHER, 18);
                  if (var19) {
                     AddonSpeech.speakExact(
                        var11,
                        "ОГО!! ГДЕ ЭТО МЫ?! Всё красное, лава повсюду и воздух как из печки... ЭТО НАСТОЯЩИЙ АД?! У меня аж усы встопорщились!",
                        "испуг",
                        5,
                        "SHOCK_BACK",
                        (Vec3)null
                     );
                  } else {
                     AddonSpeech.speakExact(var11, "Ух, снова в Аду! Держись рядом, я смотрю за лавой!", "испуг", 6, (String)null, (Vec3)null);
                  }
               } else if (!isEnd(var8)) {
                  if (!var2) {
                     var12.lastNetherPortalPos = var11.blockPosition();
                  }

                  AddonSpeech.speakExact(var11, "фух, вернулись в обычный мир! Родная травка и небо!", "радость", 9, (String)null, (Vec3)null);
               } else {
                  var12.lastEndPortalPos = var11.blockPosition();
                  AddonSkillsData var13 = AddonSkillsData.get(var6);
                  boolean var14 = FIRST_END_SEEN.add(var11.getUUID()) && !AddonSkillsData.isDiscovered(AddonBranch.END);
                  var13.discoverBranch(var6, AddonBranch.END);
                  var13.addXp(var6, AddonBranch.END, 18);
                  if (var14) {
                     AddonSpeech.speakExact(
                        var11,
                        "ВАУ!! ЧТО ЭТО ЗА МЕСТО?! Чёрное небо, звёздная пустота и парящие острова... Мы правда попали в Энд?!",
                        "испуг",
                        5,
                        "SHOCK_BACK",
                        (Vec3)null
                     );
                  } else {
                     AddonSpeech.speakExact(var11, "Ого, снова Энд! Осторожнее у обрыва, я рядом!", "испуг", 6, (String)null, (Vec3)null);
                  }
               }

               var8.sendParticles(ParticleTypes.PORTAL, var11.getX(), var11.getY() + 1.0, var11.getZ(), 24, 0.45, 0.6, 0.45, 0.08);
               var8.playSound((Player)null, var11.blockPosition(), SoundEvents.PORTAL_TRAVEL, SoundSource.PLAYERS, 0.55F, 1.05F);
               if (!var2) {
                  ServerPlayer var18 = findPlayerByIdOrNearest(var8, var11, var4 != 0L ? var12.requesterPlayerId : null, 24.0);
                  if (var18 != null && var11.distanceToSqr(var18) > 4.0) {
                     stepOutOfPortalToward(var11, var8, var18.position());
                     var11.getNavigation().moveTo(var18.getX(), var18.getY(), var18.getZ(), 1.12);
                  } else {
                     BlockPos var20 = findSafeStandableSpot(var8, var11.blockPosition(), 2, true);
                     if (var20 != null && !isStandingInPortal(var8, var20)) {
                        stepOutOfPortalToward(var11, var8, Vec3.atCenterOf(var20));
                        var11.getNavigation().moveTo(var20.getX() + 0.5, var20.getY(), var20.getZ() + 0.5, 1.08);
                     }
                  }
               }
            }
         }
      }
   }

   private static TeleportTransition resolveVanillaOrSafeTransition(
      BoryaEntity var0, ServerLevel var1, ServerLevel var2, boolean var3, PortalAndDimensionHelper.DimState var4
   ) {
      BlockPos var5 = var0.blockPosition();
      if (!var3 && (isNether(var2) || isOverworld(var2))) {
         BlockPos var17 = null;
         if (var1.getBlockState(var5).getBlock() == Blocks.NETHER_PORTAL) {
            var17 = var5;
         } else if (var1.getBlockState(var5.above()).getBlock() == Blocks.NETHER_PORTAL) {
            var17 = var5.above();
         } else if (var1.getBlockState(var5.below()).getBlock() == Blocks.NETHER_PORTAL) {
            var17 = var5.below();
         } else {
            var17 = findNearestPortalFast(var1, var5, var5, 8, false);
         }

         if (var17 != null) {
            try {
               double var20 = DimensionType.getTeleportationScale(var1.dimensionType(), var2.dimensionType());
               BlockPos var9 = var2.getWorldBorder().clampToBounds(var0.getX() * var20, var0.getY(), var0.getZ() * var20);
               boolean var10 = isNether(var2);
               Optional var11 = var2.getPortalForcer().findClosestPortalPosition(var9, var10, var2.getWorldBorder());
               if (var11.isEmpty()) {
                  ServerPlayer var12 = findPlayerByIdOrNearest(var2, var0, var4.requesterPlayerId, 512.0);
                  if (var12 != null) {
                     BlockPos var13 = findExactNetherPortalInteriorFeet(var2, var12.blockPosition(), 36);
                     if (var13 != null && var13.distSqr(var9) <= 4096.0) {
                        Vec3 var14 = new Vec3(var13.getX() + 0.5, var13.getY() + 0.05, var13.getZ() + 0.5);
                        return new TeleportTransition(
                           var2, var14, Vec3.ZERO, var0.getYHeadRot(), var0.getXRot(), TeleportTransition.PLAY_PORTAL_SOUND.then(TeleportTransition.PLACE_PORTAL_TICKET)
                        );
                     }
                  }
               }

               TeleportTransition var21 = ((NetherPortalBlock)Blocks.NETHER_PORTAL).getPortalDestination(var1, var0, var17);
               if (var21 != null && !var21.comp_2825() && var21.comp_2820() == var2 && var21.comp_2821() != null) {
                  return new TeleportTransition(
                     var2,
                     var21.comp_2821(),
                     Vec3.ZERO,
                     var0.getYHeadRot(),
                     var0.getXRot(),
                     TeleportTransition.PLAY_PORTAL_SOUND.then(TeleportTransition.PLACE_PORTAL_TICKET)
                  );
               }
            } catch (Throwable var16) {
            }
         }
      } else if (var3 && isEnd(var2)) {
         try {
            BlockPos var6 = var1.getBlockState(var5).getBlock() == Blocks.END_PORTAL ? var5 : var5.below();
            TeleportTransition var7 = ((EndPortalBlock)Blocks.END_PORTAL).getPortalDestination(var1, var0, var6);
            if (var7 != null && var7.comp_2820() == var2 && var7.comp_2821() != null) {
               return new TeleportTransition(
                  var2, var7.comp_2821(), Vec3.ZERO, var0.getYHeadRot(), var0.getXRot(), TeleportTransition.PLAY_PORTAL_SOUND.then(TeleportTransition.PLACE_PORTAL_TICKET)
               );
            }
         } catch (Throwable var15) {
         }
      }

      Vec3 var19 = findSafePortalDestination(var0, var1, var2, var3, var4);
      return new TeleportTransition(var2, var19, Vec3.ZERO, var0.getYHeadRot(), var0.getXRot(), TeleportTransition.PLAY_PORTAL_SOUND.then(TeleportTransition.PLACE_PORTAL_TICKET));
   }

   private static Vec3 findSafePortalDestination(BoryaEntity var0, ServerLevel var1, ServerLevel var2, boolean var3, PortalAndDimensionHelper.DimState var4) {
      ServerPlayer var5 = null;
      if (var4.requesterPlayerId != null) {
         for (ServerPlayer var7 : var2.players()) {
            if (var7.getUUID().equals(var4.requesterPlayerId) && !var7.isSpectator()) {
               var5 = var7;
               break;
            }
         }
      }

      if (var5 == null) {
         for (ServerPlayer var27 : var2.players()) {
            if (!var27.isSpectator()) {
               var5 = var27;
               break;
            }
         }
      }

      if (var3 || !isNether(var2) && !isOverworld(var2)) {
         if (var5 != null) {
            BlockPos var26 = findSafeStandableSpot(var2, var5.blockPosition(), 5, true);
            return var26 != null
               ? new Vec3(var26.getX() + 0.5, var26.getY(), var26.getZ() + 0.5)
               : new Vec3(var5.getX(), var5.getY(), var5.getZ());
         } else if (isEnd(var2)) {
            BlockPos var25 = new BlockPos(100, 49, 0);
            BlockPos var30 = findSafeStandableSpot(var2, var25, 6, true);
            return var30 != null
               ? new Vec3(var30.getX() + 0.5, var30.getY(), var30.getZ() + 0.5)
               : new Vec3(100.5, 50.0, 0.5);
         } else if (var3 && isOverworld(var2)) {
            ServerPlayer var24 = findAnyPlayer(var1.getServer(), var4.requesterPlayerId);
            BlockPos var29 = var24 != null && var24.getRespawnPosition() != null ? var24.getRespawnPosition() : var2.getSharedSpawnPos();
            BlockPos var31 = findSafeStandableSpot(var2, var29, 8, true);
            return var31 != null
               ? new Vec3(var31.getX() + 0.5, var31.getY(), var31.getZ() + 0.5)
               : new Vec3(var29.getX() + 0.5, var29.getY() + 1.0, var29.getZ() + 0.5);
         } else {
            ServerPlayer var23 = findNearestPlayer(var1, var0, 48.0);
            double var28 = var23 != null ? var23.getX() : var0.getX();
            double var32 = var23 != null ? var23.getZ() : var0.getZ();
            double var33 = isNether(var2) ? 0.125 : 8.0;
            int var34 = Mth.floor(var28 * var33);
            int var36 = Mth.clamp(var0.blockPosition().getY(), isNether(var2) ? 32 : 40, isNether(var2) ? 115 : 180);
            int var37 = Mth.floor(var32 * var33);
            BlockPos var38 = new BlockPos(var34, var36, var37);
            BlockPos var17 = findNearestPortalFast(var2, var38, var38, 128, false);
            if (var17 != null) {
               BlockPos var39 = findSafeStandableSpot(var2, var17, 5, true);
               return var39 != null
                  ? new Vec3(var39.getX() + 0.5, var39.getY(), var39.getZ() + 0.5)
                  : new Vec3(var17.getX() + 0.5, var17.getY(), var17.getZ() + 0.5);
            } else {
               BlockPos var18 = findSafeStandableSpot(var2, var38, 16, true);
               return var18 != null
                  ? new Vec3(var18.getX() + 0.5, var18.getY(), var18.getZ() + 0.5)
                  : new Vec3(var34 + 0.5, var36, var37 + 0.5);
            }
         }
      } else {
         if (var5 != null) {
            BlockPos var21 = findExactNetherPortalInteriorFeet(var2, var5.blockPosition(), 36);
            if (var21 != null) {
               return new Vec3(var21.getX() + 0.5, var21.getY() + 0.05, var21.getZ() + 0.5);
            }
         }

         double var22 = isNether(var2) ? 0.125 : 8.0;
         BlockPos var8 = var0.blockPosition();
         int var9 = Mth.floor(var8.getX() * var22);
         int var10 = Mth.clamp(var8.getY(), isNether(var2) ? 32 : 40, isNether(var2) ? 118 : 180);
         int var11 = Mth.floor(var8.getZ() * var22);
         BlockPos var12 = new BlockPos(var9, var10, var11);
         BlockPos var13 = findExactNetherPortalInteriorFeet(var2, var12, 128);
         if (var13 != null) {
            return new Vec3(var13.getX() + 0.5, var13.getY() + 0.05, var13.getZ() + 0.5);
         }

         if (var5 != null) {
            BlockPos var35 = BoryaSmartMineHelper.findStrictlySafeArrival(var2, var5.blockPosition(), 6);
            if (var35 == null) {
               var35 = findSafeStandableSpot(var2, var5.blockPosition(), 6, false);
            }

            return var35 != null
               ? new Vec3(var35.getX() + 0.5, var35.getY(), var35.getZ() + 0.5)
               : new Vec3(var5.getX(), var5.getY(), var5.getZ());
         } else {
            BlockPos var14 = BoryaSmartMineHelper.findStrictlySafeArrival(var2, var12, 16);
            if (var14 == null) {
               var14 = findSafeStandableSpot(var2, var12, 16, false);
            }

            if (var14 != null) {
               return new Vec3(var14.getX() + 0.5, var14.getY(), var14.getZ() + 0.5);
            }

            try {
               Optional var15 = var2.getPortalForcer().createPortal(var12, Axis.X);
               if (var15.isPresent()) {
                  BlockPos var16 = ((FoundRectangle)var15.get()).minCorner;
                  return new Vec3(var16.getX() + 0.5, var16.getY() + 0.05, var16.getZ() + 0.5);
               }
            } catch (Throwable var19) {
            }

            return new Vec3(var9 + 0.5, var10, var11 + 0.5);
         }
      }
   }

   private static void tickNetherAI(BoryaEntity var0, ServerLevel var1, PortalAndDimensionHelper.DimState var2, long var3) {
      MinecraftServer var5 = var1.getServer();
      ServerPlayer var6 = findNearestPlayer(var1, var0, 24.0);
      if (var5 != null && var6 != null && var3 >= var2.nextDimXpTick) {
         var2.nextDimXpTick = var3 + 400L;
         AddonSkillsData var7 = AddonSkillsData.get(var5);
         var7.discoverBranch(var5, AddonBranch.NETHER);
         var7.addXp(var5, AddonBranch.NETHER, 6);
      }

      BlockPos var21 = var0.blockPosition();
      if (!ElytraFlightHelper.isFlying(var0) && !var0.isPassenger()) {
         if (!isDangerousHotBlock(var1, var21) && !isDangerousHotBlock(var1, var21.below())) {
            Vec3 var22 = var0.getDeltaMovement();
            double var26 = Math.hypot(var22.x, var22.z);
            if (var26 > 0.05) {
               double var11 = var0.getX() + var22.x / var26 * 0.52;
               double var13 = var0.getZ() + var22.z / var26 * 0.52;
               BlockPos var15 = BlockPos.containing(var11, var0.getY() + 0.1, var13);
               if (!var15.equals(var21)) {
                  BlockState var16 = var1.getBlockState(var15);
                  BlockState var17 = var1.getBlockState(var15.below());
                  boolean var18 = !var16.getCollisionShape(var1, var15).isEmpty() && !isDangerousHotBlock(var1, var15);
                  boolean var19 = !var17.getCollisionShape(var1, var15.below()).isEmpty() && !isDangerousHotBlock(var1, var15.below());
                  boolean var20 = isDangerousHotBlock(var1, var15) || !var18 && !var19 && isDangerousHotBlock(var1, var15.below());
                  if (var20) {
                     var0.setDeltaMovement(-var22.x * 0.35, var22.y, -var22.z * 0.35);
                  }
               }
            }
         } else if (!var0.isInLava()) {
            BlockPos var8 = findSafeStandableSpot(var1, var21, 5, true);
            if (var8 != null) {
               Vec3 var9 = Vec3.atCenterOf(var8).subtract(var0.position());
               double var10 = Math.hypot(var9.x, var9.z);
               if (var10 > 0.05) {
                  double var10001 = var9.x / var10 * 0.24;
                  double var10003 = var9.z / var10;
                  var0.setDeltaMovement(var10001, var0.getDeltaMovement().y, var10003 * 0.24);
               }

               var0.sendTo(var8);
            }
         }
      }

      if (var0.isOnFire() && AddonSkillsData.has(AddonSkill.NETHER_HEAT_FUR)) {
         int var23 = var0.getRemainingFireTicks();
         if (var23 > 10) {
            var0.setRemainingFireTicks(var23 - 8);
         }
      }

      if (AddonSkillsData.has(AddonSkill.NETHER_LORD)) {
         if (var0.isOnFire() && !var0.isInLava()) {
            var0.setRemainingFireTicks(0);
         }

         if (var6 != null && var0.distanceToSqr(var6) <= 196.0) {
            var6.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 80, 0, true, false));
         }
      }

      if (AddonSkillsData.has(AddonSkill.NETHER_GOLD_FRIEND) && var3 >= var2.nextFireAuraSaveTick) {
         boolean var24 = var0.isInLava();
         boolean var27 = var6 != null && var0.distanceToSqr(var6) <= 256.0 && var6.isInLava();
         if (var24 || var27) {
            var2.nextFireAuraSaveTick = var3 + 2400L;
            var0.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 600, 0, false, true));
            if (var6 != null && var0.distanceToSqr(var6) <= 256.0) {
               var6.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 600, 0, false, true));
            }

            AddonSpeech.speakExact(
               var0, "ЛАВА!! Держи Огнестойкость на 30 секунд — выбирайся быстрее!", "испуг", 11, (String)null, var6 != null ? var6.getEyePosition() : null
            );
         }
      }

      tickGhastFireballDefense(var0, var1, var6, var2, var3);
      BoryaNetherUpgradeHelper.tickNetherUpgrade(var0, var1, var6, var3);
      if (AddonSkillsData.has(AddonSkill.NETHER_QUARTZ_NOSE) && var6 != null && var3 >= var2.nextOreSenseTick && !var0.неДоРазговоров()) {
         var2.nextOreSenseTick = var3 + 560L;
         BlockPos var25 = scanValuablesRadius20(var1, var21, true);
         if (var25 != null) {
            performSniffAndPoint(var0, var1, var2, var25, var3);
         }
      }
   }

   private static void tickGhastFireballDefense(BoryaEntity var0, ServerLevel var1, ServerPlayer var2, PortalAndDimensionHelper.DimState var3, long var4) {
      if (var3.handledFireballs.size() > 64) {
         var3.handledFireballs.clear();
      }

      List var6 = var1.getEntitiesOfClass(LargeFireball.class, var0.getBoundingBox().inflate(12.0), var1x -> var1x.isAlive() && var0.hasLineOfSight(var1x));
      if (!var6.isEmpty()) {
         for (Object var8 : var6) {
            Vec3 var9 = ((LargeFireball)var8).getDeltaMovement();
            Vec3 var10 = var0.position().subtract(((LargeFireball)var8).position());
            boolean var11 = var10.dot(var9) > 0.0;
            boolean var12 = var2 != null && var2.position().subtract(((LargeFireball)var8).position()).dot(var9) > 0.0;
            if (var11 || var12) {
               double var13 = var0.distanceToSqr((Entity)var8);
               if (var13 > 49.0) {
                  if (var4 >= var3.nextHazardWarnTick) {
                     var3.nextHazardWarnTick = var4 + 140L;
                     var0.eyes().вздрогнуть(((LargeFireball)var8).position(), 25);
                     AddonSpeech.speakExact(var0, "Осторожно, шар гаста летит!!", "испуг", 11, (String)null, ((LargeFireball)var8).position());
                  }
               } else if (var3.handledFireballs.add(((LargeFireball)var8).getUUID())) {
                  float var15 = RNG.nextFloat();
                  float var16 = AddonSkillsData.has(AddonSkill.NETHER_LORD) ? 1.0F : (AddonSkillsData.has(AddonSkill.NETHER_GHAST_SENSE) ? 0.95F : 0.78F);
                  if (var15 < var16) {
                     facePointSmoothly(var0, ((LargeFireball)var8).position());
                     var0.swing(InteractionHand.MAIN_HAND);
                     Entity var23 = ((LargeFireball)var8).getOwner();
                     Vec3 var18;
                     if (var23 != null && var23.isAlive()) {
                        var18 = var23.getEyePosition().subtract(((LargeFireball)var8).position()).normalize();
                     } else {
                        var18 = var9.lengthSqr() > 1.0E-4 ? var9.normalize().scale(-1.0) : var0.getLookAngle();
                     }

                     ((LargeFireball)var8).setDeltaMovement(var18.x * 1.45, var18.y * 1.45, var18.z * 1.45);
                     ((LargeFireball)var8).setOwner(var0);
                     ((LargeFireball)var8).hurtMarked = true;
                     var1.sendParticles(
                        ParticleTypes.CRIT,
                        ((LargeFireball)var8).getX(),
                        ((LargeFireball)var8).getY(),
                        ((LargeFireball)var8).getZ(),
                        8,
                        0.25,
                        0.25,
                        0.25,
                        0.1
                     );
                     var1.playSound((Player)null, var0.blockPosition(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 0.95F, 1.2F);
                     BoryaNetherUpgradeHelper.onGhastFireballDeflected(var0, var1);
                     if (var4 >= var3.nextHazardWarnTick) {
                        var3.nextHazardWarnTick = var4 + 100L;
                        AddonSpeech.speakExact(
                           var0, GHAST_DEFLECT_LINES[RNG.nextInt(GHAST_DEFLECT_LINES.length)], "радость", 9, (String)null, ((LargeFireball)var8).position()
                        );
                     }

                     return;
                  }

                  if (var15 < 0.9F) {
                     double var17 = -var9.z;
                     double var19 = var9.x;
                     double var21 = Math.max(0.1, Math.hypot(var17, var19));
                     var0.setDeltaMovement(var17 / var21 * 0.36, 0.22, var19 / var21 * 0.36);
                     var0.eyes().вздрогнуть(((LargeFireball)var8).position(), 35);
                     if (var4 >= var3.nextHazardWarnTick) {
                        var3.nextHazardWarnTick = var4 + 120L;
                        AddonSpeech.speakExact(
                           var0, GHAST_SCARED_LINES[RNG.nextInt(GHAST_SCARED_LINES.length)], "испуг", 5, (String)null, ((LargeFireball)var8).position()
                        );
                     }

                     return;
                  }

                  facePointSmoothly(var0, ((LargeFireball)var8).position());
                  var0.swing(InteractionHand.MAIN_HAND);
                  if (var4 >= var3.nextHazardWarnTick) {
                     var3.nextHazardWarnTick = var4 + 120L;
                     AddonSpeech.speakExact(
                        var0, GHAST_MISS_LINES[RNG.nextInt(GHAST_MISS_LINES.length)], "испуг", 5, (String)null, ((LargeFireball)var8).position()
                     );
                  }
               }
            }
         }
      }
   }

   private static void performSniffAndPoint(BoryaEntity var0, ServerLevel var1, PortalAndDimensionHelper.DimState var2, BlockPos var3, long var4) {
      double var6 = (RNG.nextDouble() - 0.5) * 2.2;
      double var8 = (RNG.nextDouble() - 0.5) * 1.4;
      double var10 = (RNG.nextDouble() - 0.5) * 2.2;
      Vec3 var12 = Vec3.atCenterOf(var3).add(var6, var8, var10);
      var2.pointingTarget = var12;
      var2.pointingUntilTick = var4 + 44L;
      var0.показывать(true);
      facePointSmoothly(var0, var12);
      Vec3 var13 = var12.subtract(var0.getEyePosition()).normalize();

      for (int var14 = 1; var14 <= 3; var14++) {
         Vec3 var15 = var0.getEyePosition().add(var13.scale(var14 * 0.9));
         var1.sendParticles(ParticleTypes.END_ROD, var15.x, var15.y, var15.z, 1, 0.05, 0.05, 0.05, 0.0);
      }

      var1.playSound((Player)null, var0.blockPosition(), SoundEvents.FOX_SNIFF, SoundSource.PLAYERS, 0.38F, 1.15F + RNG.nextFloat() * 0.12F);
      String var16 = SNIFF_VAGUE_LINES[RNG.nextInt(SNIFF_VAGUE_LINES.length)];
      AddonSpeech.speakExact(var0, var16, "вопрос", 6, (String)null, var12);
      if (isNether(var1)) {
         BoryaNetherUpgradeHelper.onNetherSniffFound(var0, var1);
      }
   }

   public static boolean triggerNetherSniffNow(BoryaEntity var0, ServerLevel var1, ServerPlayer var2) {
      if (var0 == null || var1 == null) {
         return false;
      } else if (!AddonSkillsData.has(AddonSkill.NETHER_QUARTZ_NOSE)) {
         AddonSpeech.speakExact(
            var0,
            "Открой «Нюх на обломки» в ветке Ад — тогда я смогу принюхиваться к породе!",
            "вопрос",
            6,
            (String)null,
            var2 != null ? var2.getEyePosition() : null
         );
         return true;
      } else {
         long var3 = var1.getGameTime();
         PortalAndDimensionHelper.DimState var5 = STATES.computeIfAbsent(var0.getUUID(), var0x -> new PortalAndDimensionHelper.DimState());
         BlockPos var6 = scanValuablesRadius20(var1, var0.blockPosition(), isNether(var1));
         if (var6 == null) {
            var1.playSound((Player)null, var0.blockPosition(), SoundEvents.FOX_SNIFF, SoundSource.PLAYERS, 0.38F, 1.18F);
            AddonSpeech.speakExact(
               var0,
               "хм... принюхался на 20 блоков вокруг, но рядом одна обычная порода. Пройдём чуть дальше!",
               "вопрос",
               6,
               (String)null,
               var2 != null ? var2.getEyePosition() : null
            );
            return true;
         } else {
            performSniffAndPoint(var0, var1, var5, var6, var3);
            return true;
         }
      }
   }

   private static void tickEndAI(BoryaEntity var0, ServerLevel var1, PortalAndDimensionHelper.DimState var2, long var3) {
      MinecraftServer var5 = var1.getServer();
      ServerPlayer var6 = findNearestPlayer(var1, var0, 24.0);
      boolean var7 = DragonFightHelper.isDragonAlive(var1);
      if (var5 != null && var6 != null && var3 >= var2.nextDimXpTick) {
         var2.nextDimXpTick = var3 + 400L;
         AddonSkillsData var8 = AddonSkillsData.get(var5);
         var8.discoverBranch(var5, AddonBranch.END);
         var8.addXp(var5, AddonBranch.END, 6);
      }

      BlockPos var19 = var0.blockPosition();
      boolean var9 = ElytraFlightHelper.isFlying(var0);
      Vec3 var10 = var0.getDeltaMovement();
      if (!var9 && var0.onGround() && Math.hypot(var10.x, var10.z) > 0.04) {
         int var11 = Mth.floor(var0.getX() + Math.signum(var10.x));
         int var12 = Mth.floor(var0.getZ() + Math.signum(var10.z));
         if (isVoidDrop(var1, new BlockPos(var11, var19.getY(), var12))) {
            var0.setDeltaMovement(-var10.x * 0.5, var10.y, -var10.z * 0.5);
         }
      }

      if (!var9) {
         List var20 = var1.getEntitiesOfClass(
            EnderMan.class, var0.getBoundingBox().inflate(10.0), var0x -> var0x.isAlive() && !var0x.isCreepy() && var0x.getTarget() == null
         );
         if (!var20.isEmpty()) {
            var0.eyes().смотреть(new Vec3(var0.getX(), var0.getY() - 1.5, var0.getZ()), false);
         }
      }

      List var21 = var1.getEntitiesOfClass(AreaEffectCloud.class, var0.getBoundingBox().inflate(2.8), var0x -> var0x.isAlive());
      if (!var9 && !var21.isEmpty()) {
         AreaEffectCloud var22 = (AreaEffectCloud)var21.get(0);
         double var13 = var0.getX() - var22.getX();
         double var15 = var0.getZ() - var22.getZ();
         double var17 = Math.max(0.1, Math.hypot(var13, var15));
         var0.setDeltaMovement(var13 / var17 * 0.28, var0.getDeltaMovement().y, var15 / var17 * 0.28);
         if (var3 >= var2.nextHazardWarnTick) {
            var2.nextHazardWarnTick = var3 + 160L;
            AddonSpeech.speakExact(var0, "фу, дыхание дракона! Отходим из этого облака!", "испуг", 11, (String)null, var22.position());
         }
      }

      boolean var23 = !var0.isFallFlying() && (var0.getY() < 8.0 || var0.fallDistance > 6.0F && isVoidDrop(var1, var19));
      if (var23 && (AddonSkillsData.has(AddonSkill.END_VOID_BALANCE) || var0.getY() < -4.0) && var3 >= var2.nextVoidRescueTick) {
         var2.nextVoidRescueTick = var3 + 100L;
         BlockPos var24 = var6 != null && !isVoidDrop(var1, var6.blockPosition()) ? var6.blockPosition() : new BlockPos(100, 50, 0);
         BlockPos var14 = findSafeStandableSpot(var1, var24, 8, true);
         if (var14 != null) {
            var0.fallDistance = 0.0F;
            var0.teleportTo(var14.getX() + 0.5, var14.getY(), var14.getZ() + 0.5);
            var0.setDeltaMovement(0.0, 0.0, 0.0);
            var1.playSound((Player)null, var14, SoundEvents.CHORUS_FRUIT_TELEPORT, SoundSource.PLAYERS, 0.9F, 1.1F);
            AddonSpeech.speakExact(var0, "ух, чуть в Бездну не свалился!! Хорошо, что лапы удержали!", "испуг", 5, (String)null, (Vec3)null);
         }
      }

      if (AddonSkillsData.has(AddonSkill.END_SHULKER_DODGE)) {
         if (var0.hasEffect(MobEffects.LEVITATION)) {
            var0.removeEffect(MobEffects.LEVITATION);
         }

         List var25 = var1.getEntitiesOfClass(ShulkerBullet.class, var0.getBoundingBox().inflate(10.0), var0x -> var0x.isAlive());
         if (!var25.isEmpty() && var3 >= var2.nextHazardWarnTick) {
            var2.nextHazardWarnTick = var3 + 160L;
            AddonSpeech.speakExact(var0, "Снаряд шалкера летит! Сбивай его!", "испуг", 11, (String)null, ((ShulkerBullet)var25.get(0)).position());
         }
      }

      if (AddonSkillsData.has(AddonSkill.END_SLOW_FALL) && var3 >= var2.nextSlowFallTick) {
         boolean var26 = !var0.isFallFlying() && var0.fallDistance > 3.5F && !var0.isNoGravity();
         boolean var29 = var6 != null && var0.distanceToSqr(var6) <= 256.0 && var6.fallDistance > 4.0F && !var6.isFallFlying();
         if (var26 || var29) {
            var2.nextSlowFallTick = var3 + 600L;
            var0.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 160, 0, true, false));
            if (var6 != null && var0.distanceToSqr(var6) <= 256.0) {
               var6.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 160, 0, true, false));
            }
         }
      }

      if (!var7 && AddonSkillsData.has(AddonSkill.END_TREASURE_SENSE) && var6 != null && var3 >= var2.nextEndSenseTick && !var0.неДоРазговоров()) {
         var2.nextEndSenseTick = var3 + 600L;
         List var27 = var1.getEntitiesOfClass(Shulker.class, var0.getBoundingBox().inflate(18.0), var0x -> var0x.isAlive());
         if (!var27.isEmpty()) {
            AddonSpeech.speakExact(
               var0, "Чует мой хвост — рядом шалкеры, значит где-то здесь сокровища!", "радость", 9, (String)null, ((Shulker)var27.get(0)).position()
            );
         }
      }

      if (AddonSkillsData.has(AddonSkill.END_CHAMPION) && var6 != null) {
         if (var0.distanceToSqr(var6) <= 324.0) {
            var6.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 260, 0, true, false));
         }

         if (var6.getY() < 0.0 && var3 >= var2.nextPlayerVoidRescueTick) {
            BlockPos var28 = findSafeStandableSpot(var1, var19, 8, true);
            if (var28 == null) {
               var28 = findSafeStandableSpot(var1, new BlockPos(100, 50, 0), 8, true);
            }

            if (var28 != null) {
               var2.nextPlayerVoidRescueTick = var3 + 1800L;
               var6.fallDistance = 0.0F;
               var6.teleportTo(var28.getX() + 0.5, var28.getY(), var28.getZ() + 0.5);
               var6.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 120, 0, false, true));
               var1.playSound((Player)null, var28, SoundEvents.CHORUS_FRUIT_TELEPORT, SoundSource.PLAYERS, 1.0F, 1.0F);
               AddonSpeech.speakExact(var0, "ПОЙМАЛ ТЕБЯ!! Держись за край, не падай в Бездну!", "испуг", 11, (String)null, var6.getEyePosition());
            }
         }
      }
   }

   public static float bonusDamageForDimensionSkills(BoryaEntity var0, Monster var1, float var2) {
      if (!(var0 != null && var1 != null && var1.level() instanceof ServerLevel var4)) {
         return 0.0F;
      } else if (isNether(var4) && AddonSkillsData.has(AddonSkill.NETHER_LORD)) {
         return var2 * 0.2F;
      } else {
         return isEnd(var4) && AddonSkillsData.has(AddonSkill.END_TREASURE_SENSE) ? var2 * 0.3F : 0.0F;
      }
   }

   public static void interruptCompetingTasks(BoryaEntity var0) {
      if (var0 != null) {
         AddonBoryaState.stopOrder(var0);

         try {
            if (var0.tasks() != null) {
               var0.tasks().прервать(var0, "команда");
            }
         } catch (Throwable var2) {
         }

         var0.getNavigation().stop();
      }
   }

   public static void facePointSmoothly(BoryaEntity var0, Vec3 var1) {
      if (var0 != null && var1 != null) {
         double var2 = var1.x - var0.getX();
         double var4 = var1.y - var0.getEyeY();
         double var6 = var1.z - var0.getZ();
         double var8 = Math.max(1.0E-4, Math.hypot(var2, var6));
         float var10 = (float)(Math.toDegrees(Math.atan2(var6, var2)) - 90.0);
         float var11 = (float)(-Math.toDegrees(Math.atan2(var4, var8)));
         var0.setYRot(var10);
         var0.yBodyRot = var10;
         var0.yHeadRot = var10;
         var0.setXRot(Mth.clamp(var11, -65.0F, 65.0F));
         var0.getLookControl().setLookAt(var1.x, var1.y, var1.z, 60.0F, 45.0F);
         var0.eyes().смотреть(var1, false);
      }
   }

   private static BlockPos scanValuablesRadius20(ServerLevel var0, BlockPos var1, boolean var2) {
      BlockPos var3 = null;
      byte var4 = 0;
      double var5 = Double.MAX_VALUE;
      byte var7 = 20;

      for (int var8 = -var7; var8 <= var7; var8++) {
         for (int var9 = -8; var9 <= 8; var9++) {
            for (int var10 = -var7; var10 <= var7; var10++) {
               if (var8 * var8 + var10 * var10 <= var7 * var7) {
                  BlockPos var11 = var1.offset(var8, var9, var10);
                  Block var12 = var0.getBlockState(var11).getBlock();
                  byte var13 = 0;
                  if (var12 == Blocks.ANCIENT_DEBRIS) {
                     var13 = 5;
                  } else if (var12 == Blocks.DIAMOND_ORE || var12 == Blocks.DEEPSLATE_DIAMOND_ORE) {
                     var13 = 4;
                  } else if (var12 == Blocks.EMERALD_ORE || var12 == Blocks.DEEPSLATE_EMERALD_ORE) {
                     var13 = 4;
                  } else if (var12 == Blocks.NETHER_GOLD_ORE || var12 == Blocks.GOLD_ORE || var12 == Blocks.DEEPSLATE_GOLD_ORE) {
                     var13 = 3;
                  } else if (var2 && var12 == Blocks.NETHER_QUARTZ_ORE) {
                     var13 = 2;
                  }

                  if (var13 > 0) {
                     double var14 = var11.distSqr(var1);
                     if (var13 > var4 || var13 == var4 && var14 < var5) {
                        var4 = var13;
                        var5 = var14;
                        var3 = var11;
                     }
                  }
               }
            }
         }
      }

      return var3;
   }

   public static BlockPos findNearestAnyPortal(ServerLevel var0, BlockPos var1, BlockPos var2, int var3) {
      if (var0 != null && var1 != null) {
         BlockPos var4 = var2 != null ? var2 : var1;
         BlockPos var5 = findNearestPortalFast(var0, var1, var4, var3, false);
         BlockPos var6 = findNearestPortalFast(var0, var1, var4, var3, true);
         if (var5 != null && var6 != null) {
            return var1.distSqr(var6) < var1.distSqr(var5) ? var6 : var5;
         } else {
            return var6 != null ? var6 : var5;
         }
      } else {
         return null;
      }
   }

   private static BlockPos findNearestPortalFast(ServerLevel var0, BlockPos var1, BlockPos var2, int var3, boolean var4) {
      if (!var4) {
         try {
            Optional var5 = var0.getPoiManager()
               .findClosest(
                  var0x -> var0x.unwrapKey().map(var0xx -> "nether_portal".equals(var0xx.identifier().getPath())).orElse(false),
                  var1,
                  var3,
                  Occupancy.ANY
               );
            if (var5.isPresent() && var0.getBlockState((BlockPos)var5.get()).getBlock() == Blocks.NETHER_PORTAL) {
               return (BlockPos)var5.get();
            }
         } catch (Throwable var19) {
         }
      }

      int var20 = Math.min(var3, var4 ? 64 : 36);
      Block var6 = var4 ? Blocks.END_PORTAL : Blocks.NETHER_PORTAL;
      BlockPos var7 = null;
      double var8 = Double.MAX_VALUE;
      int var10 = Math.max(var0.getMinY() + 1, var1.getY() - 24);
      int var11 = Math.min(var0.getMaxY() - 2, var1.getY() + 24);

      for (int var12 = -var20; var12 <= var20; var12++) {
         for (int var13 = -var20; var13 <= var20; var13++) {
            for (int var14 = var10; var14 <= var11; var14++) {
               BlockPos var15 = new BlockPos(var1.getX() + var12, var14, var1.getZ() + var13);
               Block var16 = var0.getBlockState(var15).getBlock();
               if (var16 == var6 || var4 && var16 == Blocks.END_GATEWAY) {
                  double var17 = var15.distSqr(var1) * 0.7 + var15.distSqr(var2) * 0.3;
                  if (var17 < var8) {
                     var8 = var17;
                     var7 = var15;
                  }
               }
            }
         }
      }

      return var7;
   }

   private static BlockPos findPortalFeetPos(ServerLevel var0, BlockPos var1, boolean var2) {
      if (var2) {
         return var1;
      }

      BlockPos var3 = var1;

      for (int var4 = 0; var4 < 6; var4++) {
         BlockPos var5 = var3.below();
         if (var0.getBlockState(var5).getBlock() != Blocks.NETHER_PORTAL) {
            break;
         }

         var3 = var5;
      }

      return var3;
   }

   private static boolean isDangerousHotBlock(ServerLevel var0, BlockPos var1) {
      BlockState var2 = var0.getBlockState(var1);
      Block var3 = var2.getBlock();
      return var3 == Blocks.LAVA || var3 == Blocks.FIRE || var3 == Blocks.SOUL_FIRE || var3 == Blocks.MAGMA_BLOCK;
   }

   private static boolean isVoidDrop(ServerLevel var0, BlockPos var1) {
      for (int var2 = 1; var2 <= 7; var2++) {
         BlockPos var3 = var1.below(var2);
         if (var3.getY() < var0.getMinY()) {
            return true;
         }

         if (!var0.getBlockState(var3).getCollisionShape(var0, var3).isEmpty()) {
            return false;
         }
      }

      return true;
   }

   private static boolean isStandingInPortal(ServerLevel var0, BlockPos var1) {
      Block var2 = var0.getBlockState(var1).getBlock();
      Block var3 = var0.getBlockState(var1.above()).getBlock();
      Block var4 = var0.getBlockState(var1.below()).getBlock();
      return var2 == Blocks.NETHER_PORTAL
         || var3 == Blocks.NETHER_PORTAL
         || var2 == Blocks.END_PORTAL
         || var3 == Blocks.END_PORTAL
         || var4 == Blocks.END_PORTAL
         || var2 == Blocks.END_GATEWAY
         || var3 == Blocks.END_GATEWAY
         || var4 == Blocks.END_GATEWAY;
   }

   private static boolean isStandingInEndPortal(ServerLevel var0, BlockPos var1) {
      Block var2 = var0.getBlockState(var1).getBlock();
      Block var3 = var0.getBlockState(var1.above()).getBlock();
      Block var4 = var0.getBlockState(var1.below()).getBlock();
      return var2 == Blocks.END_PORTAL
         || var3 == Blocks.END_PORTAL
         || var4 == Blocks.END_PORTAL
         || var2 == Blocks.END_GATEWAY
         || var3 == Blocks.END_GATEWAY
         || var4 == Blocks.END_GATEWAY;
   }

   private static BlockPos findSafeStandableSpot(ServerLevel var0, BlockPos var1, int var2, boolean var3) {
      BlockPos var4 = null;
      double var5 = Double.MAX_VALUE;

      for (int var7 = var3 ? 1 : 0; var7 <= var2; var7++) {
         for (int var8 = -var7; var8 <= var7; var8++) {
            for (int var9 = -var7; var9 <= var7; var9++) {
               if (Math.abs(var8) == var7 || Math.abs(var9) == var7) {
                  for (int var10 = 0; var10 <= 5; var10++) {
                     for (int var14 : var10 == 0 ? new int[]{0} : new int[]{1, -1}) {
                        BlockPos var15 = var1.offset(var8, var10 * var14, var9);
                        if ((!var3 || !isStandingInPortal(var0, var15)) && isSafeStandable(var0, var15)) {
                           double var16 = var15.distSqr(var1);
                           if (var16 < var5) {
                              var5 = var16;
                              var4 = var15;
                           }
                        }
                     }
                  }
               }
            }
         }

         if (var4 != null) {
            return var4;
         }
      }

      return null;
   }

   private static boolean isSafeStandable(ServerLevel var0, BlockPos var1) {
      BlockPos var2 = var1.below();
      BlockState var3 = var0.getBlockState(var2);
      if (var3.isAir() || !var3.getFluidState().isEmpty() || isDangerousHotBlock(var0, var2)) {
         return false;
      }

      if (var3.getCollisionShape(var0, var2).isEmpty()) {
         return false;
      }

      BlockState var4 = var0.getBlockState(var1);
      BlockState var5 = var0.getBlockState(var1.above());
      return !isDangerousHotBlock(var0, var1)
         && !isDangerousHotBlock(var0, var1.above())
         && var4.getCollisionShape(var0, var1).isEmpty()
         && var4.getFluidState().isEmpty()
         && var5.getCollisionShape(var0, var1.above()).isEmpty()
         && var5.getFluidState().isEmpty();
   }

   private static ServerPlayer findPlayerInOtherDimension(MinecraftServer var0, ServerLevel var1, boolean var2) {
      if (var0 == null) {
         return null;
      }

      ResourceKey var3 = var2
         ? (isEnd(var1) ? Level.OVERWORLD : Level.END)
         : (isNether(var1) ? Level.OVERWORLD : Level.NETHER);
      ServerLevel var4 = var0.method_3847(var3);
      if (var4 == null) {
         return null;
      }

      for (Object var6 : var4.players()) {
         if (!((ServerPlayer)var6).isSpectator()) {
            return (ServerPlayer)var6;
         }
      }

      return null;
   }

   private static ServerPlayer findAnyPlayer(MinecraftServer var0, UUID var1) {
      if (var0 == null) {
         return null;
      }

      List var2 = var0.method_3760().getPlayers();
      if (var1 != null) {
         for (Object var4 : var2) {
            if (((ServerPlayer)var4).getUUID().equals(var1)) {
               return (ServerPlayer)var4;
            }
         }
      }

      return var2.isEmpty() ? null : (ServerPlayer)var2.get(0);
   }

   private static ServerPlayer findPlayerByIdOrNearest(ServerLevel var0, BoryaEntity var1, UUID var2, double var3) {
      if (var2 != null) {
         for (Object var6 : var0.players()) {
            if (((ServerPlayer)var6).getUUID().equals(var2) && !((ServerPlayer)var6).isSpectator()) {
               return (ServerPlayer)var6;
            }
         }
      }

      return findNearestPlayer(var0, var1, var3);
   }

   private static ServerPlayer findNearestPlayer(ServerLevel var0, BoryaEntity var1, double var2) {
      Object var4 = null;
      double var5 = var2 * var2;

      for (Object var8 : var0.players()) {
         if (!((ServerPlayer)var8).isSpectator()) {
            double var9 = var1.distanceToSqr((Entity)var8);
            if (var9 <= var5) {
               var5 = var9;
               var4 = var8;
            }
         }
      }

      return (ServerPlayer)var4;
   }

   private static ServerPlayer findOwnerInSameDimension(ServerLevel var0, BoryaEntity var1) {
      if (var0 != null && var1 != null) {
         UUID var2 = BoryaMultiplayerHelper.getOwnerUuid(var1);
         if (var2 != null) {
            for (ServerPlayer var4 : var0.players()) {
               if (var4 != null && var4.isAlive() && !var4.isSpectator() && var2.equals(var4.getUUID())) {
                  return var4;
               }
            }

            return null;
         } else {
            return findNearestPlayer(var0, var1, 64.0);
         }
      } else {
         return null;
      }
   }

   private static boolean isSurroundedByLava(ServerLevel var0, BlockPos var1) {
      if (var0 != null && var1 != null) {
         int var2 = 0;

         for (Direction var4 : Plane.HORIZONTAL) {
            BlockPos var5 = var1.relative(var4);
            if (isDangerousHotBlock(var0, var5)
               || isDangerousHotBlock(var0, var5.below())
               || var0.getFluidState(var5).is(FluidTags.LAVA)
               || var0.getFluidState(var5.below()).is(FluidTags.LAVA)) {
               var2++;
            }
         }

         return var2 >= 2;
      } else {
         return false;
      }
   }

   public static void stepOutOfPortalToward(BoryaEntity var0, ServerLevel var1, Vec3 var2) {
      if (var0 != null && var1 != null && var2 != null && isStandingInPortal(var1, var0.blockPosition())) {
         BlockPos var3 = var0.blockPosition();
         BlockPos var4 = null;
         double var5 = Double.MAX_VALUE;

         for (int var7 = -2; var7 <= 2; var7++) {
            for (int var8 = -2; var8 <= 2; var8++) {
               if (var7 != 0 || var8 != 0) {
                  for (int var9 = -1; var9 <= 1; var9++) {
                     BlockPos var10 = var3.offset(var7, var9, var8);
                     if (!isStandingInPortal(var1, var10) && isSafeStandable(var1, var10)) {
                        double var11 = var10.distToCenterSqr(var2.x, var2.y, var2.z);
                        if (var11 < var5) {
                           var5 = var11;
                           var4 = var10;
                        }
                     }
                  }
               }
            }
         }

         if (var4 != null) {
            double var15 = var4.getX() + 0.5 - var0.getX();
            double var16 = var4.getZ() + 0.5 - var0.getZ();
            double var17 = Math.max(0.05, Math.hypot(var15, var16));
            double var13 = var4.getY() > var0.getY() + 0.25 && var0.onGround() ? 0.42 : var0.getDeltaMovement().y;
            var0.setDeltaMovement(var15 / var17 * 0.28, var13, var16 / var17 * 0.28);
            var0.hurtMarked = true;
            var0.getNavigation().moveTo(var4.getX() + 0.5, var4.getY(), var4.getZ() + 0.5, 1.25);
         }
      }
   }

   private static final class DimState {
      BlockPos pendingPortalPos;
      boolean pendingEndPortal;
      long pendingPortalStartTick;
      long pendingPortalUntilTick;
      int insidePortalTicks;
      long portalCooldownUntilTick;
      long portalAvoidUntilTick;
      UUID requesterPlayerId;
      BlockPos lastNetherPortalPos;
      BlockPos lastEndPortalPos;
      BlockPos guidePortalPos;
      UUID guidePlayerId;
      long guideUntilTick;
      long nextGuideWaitLineTick;
      long nextGuideStepTick;
      double lastGuideX;
      double lastGuideZ;
      int guideStallCount;
      long pointingUntilTick;
      Vec3 pointingTarget;
      long playerCommandPriorityUntilTick;
      long nextDimXpTick;
      long nextHazardWarnTick;
      long nextOreSenseTick;
      long nextFireAuraSaveTick;
      long nextVoidRescueTick;
      long nextPlayerVoidRescueTick;
      long nextSlowFallTick;
      long nextEndSenseTick;
      final Set<UUID> handledFireballs = ConcurrentHashMap.newKeySet();
   }
}

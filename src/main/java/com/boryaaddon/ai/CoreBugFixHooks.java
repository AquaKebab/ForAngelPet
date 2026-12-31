package com.boryaaddon.ai;

import com.boryaaddon.network.BoryaPetNetwork;
import com.boryaaddon.skills.AddonBranch;
import com.boryaaddon.skills.AddonSkillsData;
import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;
import net.donila.friend.box.Box;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.WalkerEntity;
import net.donila.friend.entity.МешокБори;
import net.donila.friend.face.FacePanel;
import net.donila.friend.food.Food;
import net.donila.friend.meter.Meter;
import net.donila.friend.move.Move;
import net.donila.friend.move.Moves;
import net.donila.friend.skills.MineProgress;
import net.donila.friend.skills.OpenSkills;
import net.donila.friend.talk.Bubble;
import net.donila.friend.talk.Lines;
import net.donila.friend.task.Fight;
import net.donila.friend.task.Task;
import net.donila.friend.task.Wood;
import net.donila.friend.task.Кирка;
import net.donila.friend.task.Постройка;
import net.donila.friend.task.Снаряжение;
import net.donila.friend.wheel.Wheel;
import net.donila.friend.wheel.WheelShow;
import net.donila.friend.wood.Request;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.cow.AbstractCow;
import net.minecraft.world.entity.animal.golem.IronGolem;
import net.minecraft.world.entity.animal.panda.Panda;
import net.minecraft.world.entity.animal.polarbear.PolarBear;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.entity.animal.equine.Llama;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.zombie.ZombifiedPiglin;
import net.minecraft.world.entity.monster.spider.Spider;
import net.minecraft.world.entity.monster.zombie.ZombieVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.throwableitemprojectile.Snowball;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownEgg;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.ShieldItem;
import net.minecraft.world.item.ShearsItem;
import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.TieredItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TridentItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BasePressurePlateBlock;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BrewingStandBlock;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.CraftingTableBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.FlowerPotBlock;
import net.minecraft.world.level.block.AbstractFurnaceBlock;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.block.SignBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.TorchBlock;
import net.minecraft.world.level.block.TrappedChestBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.CarpetBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.block.entity.TheEndPortalBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.server.level.ServerChunkCache;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.entity.animal.bee.Bee;
import net.minecraft.world.entity.monster.piglin.Piglin;
import net.minecraft.world.entity.monster.warden.Warden;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.level.block.TransparentBlock;
import net.minecraft.world.entity.projectile.hurtingprojectile.windcharge.AbstractWindCharge;
import net.minecraft.world.item.component.SuspiciousStewEffects;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.MaceItem;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.Direction.Plane;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.entity.ai.village.poi.PoiManager.Occupancy;
import net.minecraft.world.item.component.SuspiciousStewEffects.Entry;
import net.minecraft.server.MinecraftServer;

public final class CoreBugFixHooks {
   private static final Map<UUID, CoreBugFixHooks.HitThrottle> PLAYER_HIT_THROTTLE = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> REWARDED_KILL_MOBS = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> BUNKER_HOLD_SINCE = new ConcurrentHashMap<>();
   private static final Map<UUID, CoreBugFixHooks.GateTracker> GATE_TRACKERS = new ConcurrentHashMap<>();
   private static final Map<BlockPos, Long> GATE_CLOSE_COOLDOWN = new ConcurrentHashMap<>();
   private static final Map<UUID, long[]> HOUSE_NEAR_CACHE = new ConcurrentHashMap<>();
   private static final Map<UUID, long[]> PEN_GATE_CACHE = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> LAST_GIFT_SPEAK_TICK = new ConcurrentHashMap<>();
   private static final Map<String, Integer> LAST_GIFT_LINE_IDX = new ConcurrentHashMap<>();
   private static final Map<UUID, WeakReference<BoryaEntity>> LIVE_BORYAS = new ConcurrentHashMap<>();
   private static volatile boolean aiChatMuteScriptedSpeech = false;
   private static final ThreadLocal<Boolean> AI_SPEECH_PASS = ThreadLocal.withInitial(() -> Boolean.FALSE);
   private static Field walkerOpenedField;
   private static Method walkerCancelCloseMethod;
   private static boolean walkerGateReflectInit;
   private static Field pingActiveOrdersField;
   private static Field pingOrderBlockPosField;
   private static Field pingOrderActionIdField;
   private static boolean pingReflectInit;
   private static final Set<UUID> EATING_PROP_ACTIVE = ConcurrentHashMap.newKeySet();
   private static volatile Field NATIVE_EQUIP_FIGHT_TICK_FIELD;
   private static volatile boolean NATIVE_EQUIP_FIGHT_TICK_SEARCHED = false;
   private static final Map<UUID, double[]> LAST_TELEPORT_CHECK_POS = new ConcurrentHashMap<>();
   private static final double MAX_BORYA_BREAK_REACH_SQ = 72.25;
   private static final Map<UUID, CoreBugFixHooks.BrainWatch> BRAIN_WATCHDOG = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> HUNGRY_WITH_FOOD_SINCE = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> LAST_FAILSAFE_BITE_TICK = new ConcurrentHashMap<>();
   private static volatile long nextLegacyTorchCheckTick = 0L;
   private static final Map<UUID, CoreBugFixHooks.AnimatedEatSession> ACTIVE_ANIM_EAT = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> LAST_ANIM_EAT_FINISH_TICK = new ConcurrentHashMap<>();
   private static final Map<Block, Boolean> ARCHITECTURAL_BLOCK_CACHE = new ConcurrentHashMap<>();
   private static final Map<UUID, long[]> IGLOO_CURING_CACHE = new ConcurrentHashMap<>();
   private static final Map<UUID, BlockPos> PENDING_MLG_PICKUP_POS = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> PENDING_MLG_PICKUP_TICK = new ConcurrentHashMap<>();
   private static final Map<BlockPos, Long> WALKER_GATE_OPEN_COOLDOWN = new ConcurrentHashMap<>();
   private static final Map<UUID, Map<BlockPos, long[]>> RECENT_OPENED_GATES = new ConcurrentHashMap<>();
   private static final Map<UUID, CoreBugFixHooks.PlayerActivity> PLAYER_ACTIVITY = new ConcurrentHashMap<>();
   private static final Map<UUID, Integer> LAST_CASUAL_IDX = new ConcurrentHashMap<>();
   private static final Random DIALOGUE_RNG = new Random();
   private static final String[] CUTE_STILL_CASUAL_LINES = new String[]{
      "Хорошо тут. Тихо.",
      "Когда ты рядом, мне как-то спокойнее.",
      "Мрр. Просто сижу рядышком.",
      "Рыбки бы сейчас. Просто так, без повода.",
      "Ушки погрел, хвост на месте. Всё в порядке.",
      "Хорошо, что ты есть.",
      "Если устанешь, я тут посижу. Я не спешу.",
      "Моргни медленно. У котов это значит я тебе доверяю.",
      "У меня нос чешется. Наверное, к чему-то хорошему.",
      "Ты молчишь, и я помолчу. Мне так даже нравится.",
      "С тобой даже просто стоять уютно.",
      "Мне показалось, или там облако похоже на рыбку?",
      "Глаза сами щурятся. Хорошо тут.",
      "Не волнуйся, я тут. Никуда не ухожу.",
      "Если станет скучно, погладь меня. Я помурчу.",
      "Я не мурчал! Ну ладно, может чуть-чуть.",
      "Тихо так. Аж на солнышке полежать захотелось.",
      "Интересно, о чём думают овцы, когда просто стоят?",
      "Люблю, когда никто не шипит и не стреляет.",
      "Ты хороший. Просто хотел сказать."
   };
   private static final String[] CUTE_TRAVEL_CASUAL_LINES = new String[]{
      "Куда мы сегодня? Ладно, мне всё равно, я за тобой.",
      "Хорошо идём. Вдвоём дорога короче.",
      "Интересно, что там за следующим холмом?",
      "С тобой хоть на край света. Только не в воду.",
      "Ушки на макушке! Хорошая прогулка.",
      "Вдвоём бегать намного веселее.",
      "Если найдём что-то красивое, остановимся посмотреть?",
      "Лапы размял, можно и дальше идти!"
   };
   private static final String[] CUTE_BUILD_WATCH_LINES = new String[]{
      "О, красиво выходит! Мне тут уже нравится.",
      "Домик строишь? А мне тёплый уголок оставишь?",
      "Ты строишь, я смотрю. Хороший вкус!",
      "Аккуратно ставишь. Уютно получится.",
      "Мне нравится, как ты строишь. Тихо сижу, не мешаю."
   };
   private static final Map<String, Set<Long>> PLAYER_PLACED_BLOCKS = new ConcurrentHashMap<>();
   private static final Map<UUID, CoreBugFixHooks.ComeHereStuckWatch> COME_HERE_WATCH = new ConcurrentHashMap<>();
   private static double friendXpFraction;
   private static long friendXpWindowStartTick = -1L;
   private static int friendXpGrantedInWindow;
   private static volatile boolean slitWeightCleared = false;
   private static final Map<UUID, Long> LAST_PLAYER_CHAT_TICK = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> LAST_AMBIENT_SPEECH_TICK = new ConcurrentHashMap<>();
   private static final Map<UUID, String> LAST_SPEECH_TEXT = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> LAST_SPEECH_TEXT_TICK = new ConcurrentHashMap<>();
   private static final Map<UUID, String> LAST_CHAT_ECHO_TEXT = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> LAST_CHAT_ECHO_TICK = new ConcurrentHashMap<>();

   public static void setAiChatMuteScriptedSpeech(boolean var0) {
      aiChatMuteScriptedSpeech = var0;
   }

   public static boolean isAiChatMuteScriptedSpeech() {
      return aiChatMuteScriptedSpeech;
   }

   public static boolean shouldMuteScriptedSpeech() {
      return aiChatMuteScriptedSpeech && !Boolean.TRUE.equals(AI_SPEECH_PASS.get());
   }

   public static void runWithAiSpeechAllowed(Runnable var0) {
      if (var0 != null) {
         Boolean var1 = AI_SPEECH_PASS.get();
         AI_SPEECH_PASS.set(Boolean.TRUE);

         try {
            var0.run();
         } finally {
            AI_SPEECH_PASS.set(var1);
         }
      }
   }

   private CoreBugFixHooks() {
   }

   public static void clearAll() {
      PLAYER_HIT_THROTTLE.clear();
      REWARDED_KILL_MOBS.clear();
      BUNKER_HOLD_SINCE.clear();
      BRAIN_WATCHDOG.clear();
      EATING_PROP_ACTIVE.clear();
      HUNGRY_WITH_FOOD_SINCE.clear();
      LAST_FAILSAFE_BITE_TICK.clear();
      GATE_TRACKERS.clear();
      GATE_CLOSE_COOLDOWN.clear();
      WALKER_GATE_OPEN_COOLDOWN.clear();
      RECENT_OPENED_GATES.clear();
      HOUSE_NEAR_CACHE.clear();
      PEN_GATE_CACHE.clear();
      LAST_GIFT_SPEAK_TICK.clear();
      LAST_GIFT_LINE_IDX.clear();
      LAST_CHAT_ECHO_TEXT.clear();
      LAST_CHAT_ECHO_TICK.clear();
      LIVE_BORYAS.clear();
      LAST_TELEPORT_CHECK_POS.clear();
      ACTIVE_ANIM_EAT.clear();
      LAST_ANIM_EAT_FINISH_TICK.clear();
      PLAYER_ACTIVITY.clear();
      LAST_CASUAL_IDX.clear();
      PENDING_MLG_PICKUP_POS.clear();
      PENDING_MLG_PICKUP_TICK.clear();
      COME_HERE_WATCH.clear();
      TargetedMineLogic.clearAll();
      nextLegacyTorchCheckTick = 0L;
      resetFriendXpPacing();
      clearStaticMapField(PlayerEmotionAndReactionsHelper.class, "STATES");
      clearStaticMapField(BoryaSmeltHelper.class, "AUTO_SMELT");
      clearStaticMapField(ChatLogicHelper.class, "CONFUSED_BAGS");
   }

   private static void clearStaticMapField(Class<?> var0, String var1) {
      try {
         Field var2 = var0.getDeclaredField(var1);
         var2.setAccessible(true);
         if (var2.get(null) instanceof Map var4) {
            var4.clear();
         }
      } catch (Throwable var5) {
      }
   }

   public static void clearBunkerHold(UUID var0) {
      if (var0 != null) {
         BUNKER_HOLD_SINCE.remove(var0);
      }
   }

   public static boolean checkAndTrackBunkerHold(UUID var0, long var1) {
      if (var0 == null) {
         return false;
      }

      Long var3 = BUNKER_HOLD_SINCE.putIfAbsent(var0, var1);
      if (var3 != null) {
         if (var1 < var3) {
            BUNKER_HOLD_SINCE.put(var0, var1);
            return true;
         }

         if (var1 - var3 >= 160L) {
            return false;
         }
      }

      return true;
   }

   public static boolean shouldProcessPlayerHitReaction(BoryaEntity var0, ServerLevel var1, DamageSource var2) {
      if (var0 == null || var1 == null || var2 == null) {
         return false;
      }

      if (var2.is(DamageTypeTags.IS_FIRE)) {
         return false;
      }

      if (var2.is(DamageTypes.WIND_CHARGE)
         || var2.getDirectEntity() instanceof AbstractWindCharge
         || var2.getDirectEntity() instanceof Snowball
         || var2.getDirectEntity() instanceof ThrownEgg
         || var2.getDirectEntity() instanceof FishingHook) {
         return false;
      }

      if (!(var2.getEntity() instanceof ServerPlayer)) {
         return false;
      }

      long var3 = var1.getGameTime();
      CoreBugFixHooks.HitThrottle var5 = PLAYER_HIT_THROTTLE.computeIfAbsent(var0.getUUID(), var0x -> new CoreBugFixHooks.HitThrottle());
      if (var3 - var5.lastHitTick > 700L) {
         var5.recentHits = 0;
      }

      if (var3 < var5.nextSpeakTick) {
         var5.lastHitTick = var3;
         return false;
      } else {
         var5.lastHitTick = var3;
         var5.recentHits++;
         var5.nextSpeakTick = var3 + (var5.recentHits >= 4 ? 240L : 80L);
         return true;
      }
   }

   public static boolean isPhase8ExclusiveActive(BoryaEntity var0) {
      return var0 == null
         ? false
         : BoryaCookingHelper.isCookingActive(var0)
            || BoryaSmartChestHelper.isActive(var0)
            || BoryaPetHelper.isAnyPetSessionActive(var0)
            || BoryaVehicleHelper.isPendingMinecart(var0)
            || CreeperRepairHelper.isRepairing(var0)
            || BoryaPortalAndSleepHelper.isSleepActive(var0)
            || PortalAndDimensionHelper.isEnteringPortal(var0)
            || PortalAndDimensionHelper.isGuidingToPortal(var0)
            || BoryaCoopSocialHelper.isCoopActivityActive(var0)
            || BoryaCampHelper.isActive(var0)
            || BoryaFoodForageHelper.isActive(var0)
            || BoryaSocialPlayHelper.isFetchActive(var0)
            || BoryaBaseFixesHelper.isJukeboxJobActive(var0)
            || BoryaFriendAnimHelper.isActive(var0)
            || BoryaCareOfferHelper.isActive(var0)
            || BoryaFoodForageHelper.isActive(var0);
   }

   public static boolean shouldSkipStuckRecovery(BoryaEntity var0) {
      return var0 == null
         ? true
         : var0.isPassenger()
            || var0.погиб()
            || var0.вОбмороке()
            || var0.isSleeping()
            || isPhase8ExclusiveActive(var0)
            || BoryaPortalAndSleepHelper.isWaitingWithoutBed(var0)
            || BoryaSocialPlayHelper.isStareActive(var0);
   }

   public static boolean shouldAllowEatWhileFollowing(BoryaEntity var0, Task var1) {
      if (var0 == null || var1 == null) {
         return false;
      }

      if (!BoryaCombatHelper.isIncapacitated(var0)
         && !BoryaCookingHelper.isCookingActive(var0)
         && !BoryaPetHelper.isAnyPetSessionActive(var0)
         && !BoryaFriendAnimHelper.isActive(var0)
         && !BoryaPortalAndSleepHelper.isSleepActive(var0)
         && !var0.isSleeping()) {
         String var2 = var1.getClass().getSimpleName();
         if (!"Поесть".equals(var2) && !"Поесть".equals(var1.name())) {
            return false;
         }

         if (var0.meters() != null) {
            double var3 = var0.meters().value("сытость");
            boolean var5 = isPhase8ExclusiveActive(var0) || BoryaOrderController.isExclusiveAddonMovementActive(var0);
            if (var5) {
               return var3 <= 4.5 && BoryaCookingHelper.hasReadyFoodInBag(var0);
            }

            if (var3 < 7.0 && BoryaCookingHelper.hasReadyFoodInBag(var0)) {
               return true;
            }

            if (var3 <= 4.5 && !BoryaCookingHelper.pickBestFoodToEat(var0, var3).isEmpty()) {
               return true;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   public static boolean shouldAllowFreeRoamNativeTask(BoryaEntity var0, Task var1) {
      if (var0 == null || var1 == null) {
         return false;
      } else {
         return !BoryaCombatHelper.isIncapacitated(var0)
               && !isPhase8ExclusiveActive(var0)
               && !BoryaOrderController.isExclusiveAddonMovementActive(var0)
               && !BoryaFollowHelper.isStayMode(var0)
               && !var0.switched("ходить за мной")
               && !AddonBoryaState.hasAnyOrder(var0)
               && !BoryaOrderController.hasActivePlayerOrder(var0)
            ? !shouldBlockTaskAtBedtime(var0, var1)
            : false;
      }
   }

   public static boolean isNearProtectedVillager(ServerLevel var0, BlockPos var1) {
      if (var0 != null && var1 != null && var0.isLoaded(var1)) {
         AABB var2 = new AABB(
            var1.getX() - 3.5,
            var1.getY() - 2.5,
            var1.getZ() - 3.5,
            var1.getX() + 4.5,
            var1.getY() + 3.5,
            var1.getZ() + 4.5
         );
         return !var0.getEntitiesOfClass(AbstractVillager.class, var2, var0x -> var0x != null && var0x.isAlive()).isEmpty();
      } else {
         return false;
      }
   }

   public static boolean shouldCancelMoveMineForVillager(Object var0, Move var1) {
      if (var0 instanceof BoryaEntity var2 && var1 != null && var2.level() instanceof ServerLevel var3) {
         List var7 = var1.breaks();
         if (var7 != null && !var7.isEmpty()) {
            for (BlockPos var6 : var7) {
               if (isNearProtectedVillager(var3, var6)) {
                  return true;
               }
            }
         } else if (var1.to() != null && isNearProtectedVillager(var3, var1.to())) {
            return true;
         }

         return false;
      } else {
         return false;
      }
   }

   public static void setEatingPropActive(BoryaEntity var0, boolean var1) {
      if (var0 != null) {
         if (var1) {
            EATING_PROP_ACTIVE.add(var0.getUUID());
         } else {
            EATING_PROP_ACTIVE.remove(var0.getUUID());
         }
      }
   }

   public static boolean isEatingPropActive(BoryaEntity var0) {
      return var0 != null && EATING_PROP_ACTIVE.contains(var0.getUUID());
   }

   public static boolean hasCloseActiveCombat(BoryaEntity var0) {
      if (var0 != null && var0.isAlive()) {
         try {
            if (var0.tasks() != null && var0.tasks().current() instanceof Fight) {
               return true;
            }
         } catch (Throwable var2) {
         }

         LivingEntity var1 = var0.getTarget();
         return var1 != null && var1.isAlive() && !var1.isRemoved() && var0.distanceToSqr(var1) <= 196.0 && var0.hasLineOfSight(var1);
      } else {
         return false;
      }
   }

   public static void touchNativeEquipCombatTimestamp(BoryaEntity var0) {
      if (var0 != null && var0.level() != null) {
         try {
            Снаряжение var1 = var0.снаряжение();
            if (var1 == null) {
               return;
            }

            Field var2 = NATIVE_EQUIP_FIGHT_TICK_FIELD;
            if (var2 == null && !NATIVE_EQUIP_FIGHT_TICK_SEARCHED) {
               NATIVE_EQUIP_FIGHT_TICK_SEARCHED = true;

               try {
                  var2 = var1.getClass().getDeclaredField("дракаВ");
                  var2.setAccessible(true);
                  NATIVE_EQUIP_FIGHT_TICK_FIELD = var2;
               } catch (Throwable var4) {
               }
            }

            if (var2 != null) {
               var2.setLong(var1, var0.level().getGameTime());
            }
         } catch (Throwable var5) {
         }
      }
   }

   public static boolean isHoldingEatingProp(BoryaEntity var0) {
      if (var0 == null) {
         return false;
      }

      if (EATING_PROP_ACTIVE.contains(var0.getUUID())) {
         ItemStack var1 = var0.getMainHandItem();
         if (!var1.isEmpty() && var1.has(DataComponents.FOOD)) {
            return true;
         }
      }

      if (var0.isUsingItem()) {
         ItemStack var3 = var0.getMainHandItem();
         if (!var3.isEmpty() && var3.has(DataComponents.FOOD)) {
            return true;
         }
      }

      try {
         if (var0.tasks() != null && var0.tasks().current() != null) {
            Task var4 = var0.tasks().current();
            if ("Поесть".equals(var4.getClass().getSimpleName()) || "Поесть".equals(var4.name())) {
               return true;
            }
         }
      } catch (Throwable var2) {
      }

      return false;
   }

   public static boolean shouldFreezeEquipmentHandSwap(BoryaEntity var0) {
      if (var0 == null) {
         return false;
      }

      if (isHoldingEatingProp(var0)) {
         return true;
      }

      if (!BoryaTaczCompatHelper.isTaczLoaded() || !BoryaTaczCompatHelper.isGun(var0.getMainHandItem()) && !BoryaTaczCompatHelper.isActivelyShootingGun(var0)) {
         try {
            if (var0.tasks() != null && var0.tasks().current() != null) {
               Task var1 = var0.tasks().current();
               String var2 = var1.name();
               String var3 = var1.getClass().getSimpleName();
               if ("инструмент".equals(var2) || "Инструмент".equals(var3)) {
                  return true;
               }
            }
         } catch (Throwable var4) {
         }

         ItemStack var5 = var0.getMainHandItem();
         if (!var5.isEmpty() && scoreMeleeWeapon(var5) > 0.0F && hasCloseActiveCombat(var0)) {
            return true;
         }

         AddonBoryaState.Data var6 = AddonBoryaState.of(var0);
         boolean var7 = var6 != null && var6.holdingVisualProp || BoryaAfkAnimHelper.isPlayingAfkAnim(var0);
         return var7 ? !hasCloseActiveCombat(var0) : false;
      } else {
         return true;
      }
   }

   public static void restoreSaturationAfterSmeltEat(BoryaEntity var0, ItemStack var1) {
      if (var0 != null && var1 != null && !var1.isEmpty() && var0.meters() != null) {
         try {
            Meter var2 = var0.meters().get("сытость");
            if (var2 != null) {
               double var3 = Food.restores(var1);
               if (var3 < 2.5) {
                  var3 = 2.5;
               }

               var2.add(var3);
            }
         } catch (Throwable var5) {
         }
      }
   }

   private static boolean isLocationBoundBreakTask(String var0) {
      return var0 == null
         ? false
         : "Shelter".equals(var0)
            || "BedShelter".equals(var0)
            || "Замурован".equals(var0)
            || "Разобрать".equals(var0)
            || "ПослеСна".equals(var0)
            || "Burrow".equals(var0)
            || "Sleep".equals(var0)
            || "КопаетКамень".equals(var0)
            || "Добывает".equals(var0)
            || "Wood".equals(var0)
            || "Блоки".equals(var0)
            || "Печка".equals(var0)
            || "Pillar".equals(var0)
            || "ДеревянныеВещи".equals(var0)
            || "ЖелезныеВещи".equals(var0)
            || "ЗапасБлоков".equals(var0)
            || "ЗапасДерева".equals(var0);
   }

   public static void onBoryaTeleportedCleanup(BoryaEntity var0, ServerLevel var1) {
      if (var0 != null) {
         ServerLevel var2 = var1 != null ? var1 : (var0.level() instanceof ServerLevel var3 ? var3 : null);
         Vec3 var12 = var0.getEyePosition();

         try {
            List var13 = var0.нораОткрыть();
            if (var13 != null && !var13.isEmpty()) {
               boolean var5 = false;

               for (BlockPos var7 : var13) {
                  if (var7 != null && var12.distanceToSqr(var7.getX() + 0.5, var7.getY() + 0.5, var7.getZ() + 0.5) > 72.25) {
                     var5 = true;
                     break;
                  }
               }

               if (var5) {
                  if (var2 != null) {
                     for (BlockPos var18 : var13) {
                        if (var18 != null) {
                           var2.destroyBlockProgress(var0.getId(), var18, -1);
                        }
                     }
                  }

                  var0.нораОткрыть(List.of());
                  var0.нораВход(List.of());
                  var0.нораСтоя(false);
               }
            }
         } catch (Throwable var11) {
         }

         try {
            BlockPos var14 = var0.замуровал();
            if (var14 != null && var12.distanceToSqr(var14.getX() + 0.5, var14.getY() + 0.5, var14.getZ() + 0.5) > 144.0) {
               if (var2 != null) {
                  var2.destroyBlockProgress(var0.getId(), var14, -1);
               }

               var0.замуровал(null, null);
            }
         } catch (Throwable var10) {
         }

         try {
            if (var0.tasks() != null && var0.tasks().current() != null) {
               String var15 = var0.tasks().current().getClass().getSimpleName();
               if (isLocationBoundBreakTask(var15)) {
                  stopActiveTasksSafely(var0);
               }
            }
         } catch (Throwable var9) {
         }

         try {
            AddonBoryaState.Data var16 = AddonBoryaState.of(var0);
            if (var16 != null) {
               if (var16.activeMineAimPos != null && var2 != null) {
                  var2.destroyBlockProgress(var0.getId(), var16.activeMineAimPos, -1);
               }

               var16.activeMineAimPos = null;
               var16.activeMineAimState = null;
               var16.activeMineAimUntilTick = 0L;
               var16.pendingBreakPos = null;
               var16.pendingBreakState = null;
               var16.pendingBreakUntilTick = 0L;
            }
         } catch (Throwable var8) {
         }

         BoryaCaveEscapeHelper.clearClimbGoal(var0);
      }
   }

   public static void abortStaleRemoteBreakTask(BoryaEntity var0, BlockPos var1) {
      if (var0 != null) {
         ServerLevel var2 = var0.level() instanceof ServerLevel var3 ? var3 : null;
         if (var2 != null && var1 != null) {
            try {
               var2.destroyBlockProgress(var0.getId(), var1, -1);
            } catch (Throwable var10) {
            }
         }

         try {
            List var13 = var0.нораОткрыть();
            if (var13 != null && !var13.isEmpty()) {
               Vec3 var17 = var0.getEyePosition();
               boolean var5 = false;

               for (BlockPos var7 : var13) {
                  if (var7 != null
                     && (var7.equals(var1) || var17.distanceToSqr(var7.getX() + 0.5, var7.getY() + 0.5, var7.getZ() + 0.5) > 72.25)) {
                     var5 = true;
                     break;
                  }
               }

               if (var5) {
                  if (var2 != null) {
                     for (BlockPos var20 : var13) {
                        if (var20 != null) {
                           var2.destroyBlockProgress(var0.getId(), var20, -1);
                        }
                     }
                  }

                  var0.нораОткрыть(List.of());
                  var0.нораВход(List.of());
                  var0.нораСтоя(false);
               }
            }
         } catch (Throwable var12) {
         }

         try {
            if (var1 != null && var0.постройка() != null) {
               Постройка var14 = var0.постройка();
               Method var18 = var14.getClass().getDeclaredMethod("забыть", BlockPos.class);
               var18.setAccessible(true);
               var18.invoke(var14, var1);
            }
         } catch (Throwable var9) {
         }

         try {
            BlockPos var15 = var0.замуровал();
            if (var15 != null
               && (
                  var15.equals(var1)
                     || var0.getEyePosition().distanceToSqr(var15.getX() + 0.5, var15.getY() + 0.5, var15.getZ() + 0.5) > 72.25
               )) {
               var0.замуровал(null, null);
            }
         } catch (Throwable var11) {
         }

         try {
            if (var0.tasks() != null && var0.tasks().current() != null) {
               String var16 = var0.tasks().current().getClass().getSimpleName();
               if (isLocationBoundBreakTask(var16)) {
                  stopActiveTasksSafely(var0);
               }
            }
         } catch (Throwable var8) {
         }
      }
   }

   public static void checkTeleportAndRemoteBreakGuard(BoryaEntity var0, ServerLevel var1) {
      if (var0 != null && var1 != null && var0.isAlive()) {
         UUID var2 = var0.getUUID();
         double var3 = var0.getX();
         double var5 = var0.getY();
         double var7 = var0.getZ();
         double var9 = var1.dimension().identifier().hashCode();
         double[] var11 = LAST_TELEPORT_CHECK_POS.get(var2);
         if (var11 == null) {
            LAST_TELEPORT_CHECK_POS.put(var2, new double[]{var3, var5, var7, var9});
         } else {
            double var12 = var3 - var11[0];
            double var14 = var5 - var11[1];
            double var16 = var7 - var11[2];
            double var18 = var12 * var12 + var14 * var14 + var16 * var16;
            boolean var20 = var11[3] != var9;
            var11[0] = var3;
            var11[1] = var5;
            var11[2] = var7;
            var11[3] = var9;
            if (var20 || var18 >= 144.0) {
               onBoryaTeleportedCleanup(var0, var1);
            }
         }

         try {
            List var23 = var0.нораОткрыть();
            if (var23 != null && !var23.isEmpty()) {
               BlockPos var13 = (BlockPos)var23.get(0);
               if (var13 != null && var0.getEyePosition().distanceToSqr(var13.getX() + 0.5, var13.getY() + 0.5, var13.getZ() + 0.5) > 72.25
                  )
                {
                  abortStaleRemoteBreakTask(var0, var13);
               }
            }
         } catch (Throwable var21) {
         }

         try {
            AddonBoryaState.Data var24 = AddonBoryaState.of(var0);
            if (var24 != null && var24.activeMineAimPos != null) {
               BlockPos var25 = var24.activeMineAimPos;
               boolean var27 = var0.getEyePosition().distanceToSqr(var25.getX() + 0.5, var25.getY() + 0.5, var25.getZ() + 0.5) > 72.25;
               boolean var15 = isForbiddenHardBlockForAutoDig(var1, var0, var25);
               if (var27 || var15) {
                  var1.destroyBlockProgress(var0.getId(), var25, -1);
                  var24.activeMineAimPos = null;
                  var24.activeMineAimState = null;
                  var24.activeMineAimUntilTick = 0L;
                  if (var15) {
                     var0.stop();
                  }

                  abortStaleRemoteBreakTask(var0, var25);
               }
            }

            BlockPos var26 = var0.blockPosition();
            if ((var1.getBlockState(var26).is(Blocks.NETHER_PORTAL) || var1.getBlockState(var26.above()).is(Blocks.NETHER_PORTAL))
               && var0.tasks() != null
               && var0.tasks().current() != null) {
               String var28 = var0.tasks().current().getClass().getSimpleName();
               if ("Burrow".equals(var28) || "Замурован".equals(var28) || "Shelter".equals(var28) || "BedShelter".equals(var28)) {
                  stopActiveTasksSafely(var0);
                  var0.stop();
               }
            }
         } catch (Throwable var22) {
         }
      }
   }

   public static boolean isForbiddenHardBlockForAutoDig(Level var0, BoryaEntity var1, BlockPos var2) {
      if (var0 != null && var2 != null) {
         BlockState var3 = var0.getBlockState(var2);
         if (var3 != null && !var3.isAir()) {
            Block var4 = var3.getBlock();
            if (var4 != Blocks.NETHER_PORTAL
               && var4 != Blocks.END_PORTAL
               && var4 != Blocks.END_PORTAL_FRAME
               && var4 != Blocks.BEDROCK
               && var4 != Blocks.BARRIER
               && var4 != Blocks.REINFORCED_DEEPSLATE
               && var4 != Blocks.CRYING_OBSIDIAN) {
               float var5 = var3.getDestroySpeed(var0, var2);
               if (var5 < 0.0F) {
                  return true;
               }

               if (var4 != Blocks.OBSIDIAN && !(var5 >= 40.0F)) {
                  return false;
               }

               for (Direction var9 : Direction.values()) {
                  if (var0.getBlockState(var2.relative(var9)).is(Blocks.NETHER_PORTAL)) {
                     return true;
                  }
               }

               AddonBoryaState.Data var11 = var1 != null ? AddonBoryaState.of(var1) : null;
               String var12 = var11 != null && var11.statusText != null ? var11.statusText.toLowerCase(Locale.ROOT) : "";
               boolean var13 = var11 != null && (var11.statusIcon == Items.OBSIDIAN || var12.contains("обсидиан") || var12.contains("указанный блок"));
               if (!var13) {
                  return true;
               }

               ItemStack var14 = var1.getMainHandItem();
               boolean var10 = var14.is(Items.DIAMOND_PICKAXE) || var14.is(Items.NETHERITE_PICKAXE);
               return !var10;
            } else {
               return true;
            }
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   public static void stopActiveTasksSafely(BoryaEntity var0) {
      if (var0 != null && var0.tasks() != null) {
         try {
            if (var0.tasks().current() != null) {
               var0.tasks().прервать(var0, "cancel");
            }
         } catch (Throwable var2) {
         }
      }
   }

   public static void cancelAllPhase8Tasks(BoryaEntity var0) {
      if (var0 != null) {
         BoryaCookingHelper.cancelCooking(var0);
         BoryaSmartChestHelper.cancel(var0);
         BoryaPetHelper.cancelForBorya(var0);
         BoryaCareOfferHelper.cancel(var0);
         BoryaVehicleHelper.cancelPendingCart(var0);
         BoryaPortalAndSleepHelper.cancelSleep(var0);
         BoryaAfkAnimHelper.cancel(var0);
         BoryaFriendAnimHelper.cancel(var0);
         CreeperRepairHelper.cancelRepair(var0);
         BoryaCoopSocialHelper.cancelForBorya(var0);
         PiglinBarterHelper.stopBarter(var0);
         CoopHuntHelper.cancelHunt(var0);
         BoryaBaseFixesHelper.cancel(var0);
         BoryaGuardianHelper.cancel(var0);
         BoryaSocialPlayHelper.cancel(var0);
         BoryaCampHelper.cancel(var0);
         BoryaFoodForageHelper.cancel(var0);
         cancelAnimatedEat(var0);

         try {
            BoryaSmeltHelper.cancelSmelt(var0);
            BoryaSmeltHelper.cancelFoodDelivery(var0);
            BoryaXpShareHelper.cancelXpDelivery(var0);
            BoryaPingHelper.cancelPingOrder(var0);
            BoryaSmartBrain.cancelPendingBoat(var0);
            GhastAndCommandFixes.clearComeHereSpot(var0);
            BoryaFollowHelper.cancelComeHereHold(var0);
            BoryaCaveEscapeHelper.clearClimbGoal(var0);
            PortalAndDimensionHelper.cancelActiveOrders(var0);
         } catch (Throwable var2) {
         }

         BUNKER_HOLD_SINCE.remove(var0.getUUID());
         BRAIN_WATCHDOG.remove(var0.getUUID());
         AddonBoryaState.Data var1 = AddonBoryaState.of(var0);
         if (var1 != null && (var1.holdingVisualProp || AddonBoryaState.hasAnyOrder(var0))) {
            var1.holdingVisualProp = false;
            var1.activeMineAimPos = null;
            var1.activeMineAimState = null;
            stopActiveTasksSafely(var0);
         }
      }
   }

   public static boolean isNativeEatTaskActive(BoryaEntity var0) {
      return var0 != null && var0.tasks() != null && var0.tasks().current() != null
         ? "Поесть".equals(var0.tasks().current().getClass().getSimpleName())
         : false;
   }

   public static boolean isAnimatedEating(BoryaEntity var0) {
      return var0 != null && ACTIVE_ANIM_EAT.containsKey(var0.getUUID());
   }

   public static void cancelAnimatedEat(BoryaEntity var0) {
      if (var0 != null) {
         CoreBugFixHooks.AnimatedEatSession var1 = ACTIVE_ANIM_EAT.remove(var0.getUUID());
         if (var1 != null) {
            try {
               var0.stopUsingItem();
            } catch (Throwable var4) {
            }

            setEatingPropActive(var0, false);
            if (!var1.fromMainHand) {
               try {
                  var0.setItemInHand(InteractionHand.MAIN_HAND, var1.savedMainHand != null ? var1.savedMainHand : ItemStack.EMPTY);
                  var0.setDropChance(EquipmentSlot.MAINHAND, 2.0F);
               } catch (Throwable var3) {
               }
            }
         }
      }
   }

   public static boolean startAnimatedEat(BoryaEntity var0, ServerLevel var1, int var2, boolean var3, String var4, Vec3 var5) {
      if (var0 != null && var1 != null && var0.isAlive() && !var0.погиб() && !var0.вОбмороке() && !var0.isSleeping()) {
         UUID var6 = var0.getUUID();
         if (!ACTIVE_ANIM_EAT.containsKey(var6) && !isHoldingEatingProp(var0)) {
            ItemStack var7;
            if (var3) {
               var7 = var0.getMainHandItem();
            } else {
               Container var8 = var0.bag();
               if (var8 == null || var2 < 0 || var2 >= var8.getContainerSize()) {
                  return false;
               }

               var7 = var8.getItem(var2);
            }

            if (var7 != null && !var7.isEmpty() && var7.has(DataComponents.FOOD)) {
               CoreBugFixHooks.AnimatedEatSession var13 = new CoreBugFixHooks.AnimatedEatSession();
               var13.bagSlot = var2;
               var13.fromMainHand = var3;
               var13.propFood = var7.copyWithCount(1);
               var13.speakAfter = var4;
               var13.lookAt = var5;
               int var9 = 32;

               try {
                  FoodProperties var10 = (FoodProperties)var7.get(DataComponents.FOOD);
                  if (var10 != null) {
                     var9 = Math.max(16, Math.round(var10.comp_2494() * 20.0F));
                  }
               } catch (Throwable var12) {
               }

               var13.totalChewTicks = var9;
               if (!var3) {
                  ItemStack var14 = var0.getMainHandItem();
                  var13.savedMainHand = var14 != null && !var14.isEmpty() ? var14.copy() : ItemStack.EMPTY;
                  var0.setItemInHand(InteractionHand.MAIN_HAND, var13.propFood.copy());
                  var0.setDropChance(EquipmentSlot.MAINHAND, 0.0F);
               }

               setEatingPropActive(var0, true);
               ACTIVE_ANIM_EAT.put(var6, var13);

               try {
                  var0.startUsingItem(InteractionHand.MAIN_HAND);
               } catch (Throwable var11) {
               }

               return true;
            } else {
               return false;
            }
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   public static void tickAnimatedEat(BoryaEntity var0, ServerLevel var1) {
      if (var0 != null && var1 != null) {
         UUID var2 = var0.getUUID();
         CoreBugFixHooks.AnimatedEatSession var3 = ACTIVE_ANIM_EAT.get(var2);
         if (var3 != null) {
            if (var0.isAlive() && !var0.погиб() && !var0.вОбмороке() && !var0.isSleeping()) {
               var3.ticksChewed++;
               if (var3.ticksChewed < var3.totalChewTicks) {
                  if (!var0.isUsingItem()) {
                     try {
                        if (!var3.fromMainHand) {
                           var0.setItemInHand(InteractionHand.MAIN_HAND, var3.propFood.copy());
                        }

                        var0.startUsingItem(InteractionHand.MAIN_HAND);
                     } catch (Throwable var14) {
                     }
                  }

                  if (var3.ticksChewed % 4 == 0) {
                     float var18 = 0.92F + var1.getRandom().nextFloat() * 0.2F;
                     var1.playSound(
                        null, var0.getX(), var0.getY(), var0.getZ(), SoundEvents.GENERIC_EAT, SoundSource.NEUTRAL, 0.65F, var18
                     );
                     var1.sendParticles(
                        new ItemParticleOption(ParticleTypes.ITEM, var3.propFood),
                        var0.getX(),
                        var0.getEyeY() - 0.15,
                        var0.getZ(),
                        4,
                        0.16,
                        0.1,
                        0.16,
                        0.05
                     );
                  }
               } else {
                  ACTIVE_ANIM_EAT.remove(var2);
                  LAST_ANIM_EAT_FINISH_TICK.put(var2, var1.getGameTime());

                  try {
                     var0.stopUsingItem();
                  } catch (Throwable var17) {
                  }

                  setEatingPropActive(var0, false);
                  if (!var3.fromMainHand) {
                     try {
                        var0.setItemInHand(InteractionHand.MAIN_HAND, var3.savedMainHand != null ? var3.savedMainHand : ItemStack.EMPTY);
                        var0.setDropChance(EquipmentSlot.MAINHAND, 2.0F);
                     } catch (Throwable var16) {
                     }
                  }

                  ItemStack var4 = ItemStack.EMPTY;
                  int var5 = -1;
                  if (var3.fromMainHand) {
                     ItemStack var6 = var0.getMainHandItem();
                     if (!var6.isEmpty() && var6.is(var3.propFood.getItem())) {
                        var4 = var6;
                     }
                  } else {
                     Container var19 = var0.bag();
                     if (var19 != null) {
                        if (var3.bagSlot >= 0 && var3.bagSlot < var19.getContainerSize()) {
                           ItemStack var7 = var19.getItem(var3.bagSlot);
                           if (!var7.isEmpty() && var7.is(var3.propFood.getItem())) {
                              var4 = var7;
                              var5 = var3.bagSlot;
                           }
                        }

                        if (var4.isEmpty()) {
                           for (int var21 = 0; var21 < var19.getContainerSize(); var21++) {
                              ItemStack var8 = var19.getItem(var21);
                              if (!var8.isEmpty() && var8.is(var3.propFood.getItem())) {
                                 var4 = var8;
                                 var5 = var21;
                                 break;
                              }
                           }
                        }
                     }
                  }

                  if (!var4.isEmpty()) {
                     FoodProperties var20 = (FoodProperties)var4.get(DataComponents.FOOD);
                     int var22 = var20 != null ? Math.max(2, var20.comp_2491()) : 4;
                     double var23 = Food.restores(var4);
                     if (var23 <= 0.0) {
                        var23 = Math.min(6.0, var22 * 0.5);
                     }

                     if (var4.is(Items.SUSPICIOUS_STEW)) {
                        SuspiciousStewEffects var10 = (SuspiciousStewEffects)var4.get(DataComponents.SUSPICIOUS_STEW_EFFECTS);
                        if (var10 != null) {
                           for (Entry var12 : var10.comp_2416()) {
                              MobEffectInstance var13 = var12.createEffectInstance();
                              if (var13.is(MobEffects.SATURATION)) {
                                 var23 = Math.max(var23, 4.5);
                              }

                              var0.addEffect(var13);
                           }
                        }
                     } else if (var4.is(Items.ENCHANTED_GOLDEN_APPLE)) {
                        var23 = Math.max(var23, 6.0);
                        var0.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 400, 1));
                        var0.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, 6000, 0));
                        var0.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 6000, 0));
                        var0.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 2400, 3));
                     } else if (var4.is(Items.GOLDEN_APPLE)) {
                        var23 = Math.max(var23, 4.0);
                        var0.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 100, 1));
                        var0.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 2400, 0));
                     } else if (var4.is(Items.CAKE)) {
                        var23 = Math.max(var23, 6.0);
                        var22 = Math.max(var22, 8);
                     }

                     ItemStack var24 = var20 != null
                        ? var20.comp_2794().<ItemStack>map(ItemStack::copy).orElse(ItemStack.EMPTY)
                        : ItemStack.EMPTY;
                     if (var24.isEmpty() && var4.is(Items.SUSPICIOUS_STEW)) {
                        var24 = new ItemStack(Items.BOWL);
                     }

                     var4.shrink(1);
                     if (var3.fromMainHand) {
                        if (var4.isEmpty()) {
                           var0.setItemInHand(InteractionHand.MAIN_HAND, var24);
                        } else if (!var24.isEmpty()) {
                           AddonBoryaState.stowOrDrop(var0, var24);
                        }
                     } else if (var0.bag() != null && var5 >= 0) {
                        if (var4.isEmpty()) {
                           var0.bag().setItem(var5, var24);
                        } else if (!var24.isEmpty()) {
                           AddonBoryaState.stowOrDrop(var0, var24);
                        }

                        var0.bag().setChanged();
                     }

                     if (var0.meters() != null) {
                        Meter var25 = var0.meters().get("сытость");
                        if (var25 != null) {
                           var25.add(var23);
                        }
                     }

                     try {
                        var0.усталость().поел(var0);
                     } catch (Throwable var15) {
                     }

                     if (var0.getHealth() < var0.getMaxHealth() && var0.hurtTime <= 0) {
                        var0.heal(Math.max(1.5F, var22 * 0.5F));
                     }

                     var1.playSound(
                        null, var0.getX(), var0.getY(), var0.getZ(), SoundEvents.PLAYER_BURP, SoundSource.NEUTRAL, 0.45F, 1.0F
                     );
                     var1.sendParticles(
                        new ItemParticleOption(ParticleTypes.ITEM, var3.propFood),
                        var0.getX(),
                        var0.getEyeY() - 0.15,
                        var0.getZ(),
                        8,
                        0.18,
                        0.12,
                        0.18,
                        0.06
                     );
                     if (var3.speakAfter != null && !var3.speakAfter.isBlank()) {
                        AddonSpeech.speakExact(var0, var3.speakAfter, "радость", 4, "CELEBRATE_HOP", var3.lookAt);
                     }
                  }
               }
            } else {
               cancelAnimatedEat(var0);
            }
         }
      }
   }

   private static void tickHungryAutoEatFailsafe(BoryaEntity var0, ServerLevel var1, long var2) {
      UUID var4 = var0.getUUID();
      if (var0.isAlive()
         && !var0.погиб()
         && !var0.вОбмороке()
         && !var0.isSleeping()
         && var0.meters() != null
         && !BoryaCookingHelper.isCookingActive(var0)
         && !isNativeEatTaskActive(var0)
         && !isAnimatedEating(var0)
         && !isHoldingEatingProp(var0)) {
         long var5 = LAST_ANIM_EAT_FINISH_TICK.getOrDefault(var4, -9999L);
         if (var2 - var5 >= 50L) {
            double var7 = var0.meters().value("сытость");
            boolean var9 = var0.свояШахта() != null && var0.свояШахта().вПоходе();
            double var10 = var9 ? 6.5 : 5.5;
            if (var7 >= var10) {
               HUNGRY_WITH_FOOD_SINCE.remove(var4);
            } else {
               boolean var12 = false;
               int var13 = -1;
               ItemStack var14 = ItemStack.EMPTY;
               if (BoryaCookingHelper.hasReadyFoodInBag(var0)) {
                  var14 = BoryaCookingHelper.pickBestFoodToEat(var0, var7);
               }

               if (var14.isEmpty()) {
                  ItemStack var15 = var0.getMainHandItem();
                  if (!var15.isEmpty() && !EATING_PROP_ACTIVE.contains(var4) && BoryaCookingHelper.isReadyToEatFood(var15)) {
                     var14 = var15;
                     var12 = true;
                  }
               }

               if (var14.isEmpty() && var7 <= 3.5 && !BoryaCookingHelper.canCookNearbyOrField(var0, var1)) {
                  var14 = BoryaCookingHelper.pickBestFoodToEat(var0, var7);
               }

               if (var14.isEmpty()) {
                  HUNGRY_WITH_FOOD_SINCE.remove(var4);
               } else {
                  if (!var12 && var0.bag() != null) {
                     for (int var17 = 0; var17 < var0.bag().getContainerSize(); var17++) {
                        if (var0.bag().getItem(var17) == var14) {
                           var13 = var17;
                           break;
                        }
                     }

                     if (var13 < 0) {
                        for (int var18 = 0; var18 < var0.bag().getContainerSize(); var18++) {
                           ItemStack var16 = var0.bag().getItem(var18);
                           if (!var16.isEmpty() && var16.is(var14.getItem())) {
                              var13 = var18;
                              break;
                           }
                        }
                     }

                     if (var13 < 0) {
                        return;
                     }
                  }

                  Long var19 = HUNGRY_WITH_FOOD_SINCE.putIfAbsent(var4, var2);
                  if (var19 != null && var2 - var19 >= 120L) {
                     Long var20 = LAST_FAILSAFE_BITE_TICK.get(var4);
                     if (var20 == null || var2 - var20 >= 70L) {
                        LAST_FAILSAFE_BITE_TICK.put(var4, var2);
                        startAnimatedEat(var0, var1, var13, var12, null, null);
                     }
                  }
               }
            }
         }
      } else {
         HUNGRY_WITH_FOOD_SINCE.remove(var4);
      }
   }

   public static void tickBrainWatchdog(BoryaEntity var0, ServerLevel var1) {
      if (var0 != null && var1 != null) {
         long var2 = var1.getGameTime();
         BoryaPetHelper.pruneStaleSessions(var1, var2);
         BoryaFriendAnimHelper.pruneStaleSessions(var1, var2);
         tickHungryAutoEatFailsafe(var0, var1, var2);
         if (var2 >= nextLegacyTorchCheckTick) {
            nextLegacyTorchCheckTick = var2 + 40L;
            grantLegacyMaxMineTorchPointIfNeeded();
         }

         LivingEntity var4 = var0.getTarget();
         if (var4 != null
            && (
               !canBoryaFight()
                  || !var4.isAlive()
                  || var4.isRemoved()
                  || var4.level() != var1
                  || var0.distanceToSqr(var4) > 2304.0
                  || isPeacefulNeutralMob(var4)
            )) {
            var0.setTarget(null);
         }

         stowUnauthorizedHeldToolIfIdle(var0);
         UUID var5 = var0.getUUID();
         boolean var6 = BoryaOrderController.isExclusiveAddonMovementActive(var0);
         boolean var7 = AddonBoryaState.hasAnyOrder(var0);
         boolean var8 = var0.tasks() != null && var0.tasks().current() instanceof Wood;
         boolean var9 = var0.isSleeping()
            || var0.isPassenger()
            || var0.swinging
            || BoryaPetHelper.isAnyPetSessionActive(var0)
            || BoryaFriendAnimHelper.isActive(var0)
            || BoryaCampHelper.isResting(var0)
            || BoryaCookingHelper.isCookingActive(var0)
            || BoryaSmeltHelper.isSmeltingActive(var0)
            || BoryaPortalAndSleepHelper.isSleepingSessionSleeping(var0);
         if ((var6 || var7 || var8) && !var9) {
            CoreBugFixHooks.BrainWatch var10 = BRAIN_WATCHDOG.computeIfAbsent(var5, var3 -> {
               CoreBugFixHooks.BrainWatch var4x = new CoreBugFixHooks.BrainWatch();
               var4x.lastX = var0.getX();
               var4x.lastY = var0.getY();
               var4x.lastZ = var0.getZ();
               var4x.stalledSinceTick = var2;
               return var4x;
            });
            double var11 = var0.getX() - var10.lastX;
            double var13 = var0.getY() - var10.lastY;
            double var15 = var0.getZ() - var10.lastZ;
            if (var11 * var11 + var13 * var13 + var15 * var15 >= 0.25) {
               var10.lastX = var0.getX();
               var10.lastY = var0.getY();
               var10.lastZ = var0.getZ();
               var10.stalledSinceTick = var2;
            } else {
               long var17 = var6 || !var7 && !var8 ? 700L : 500L;
               if (var2 - var10.stalledSinceTick >= var17) {
                  cancelAllPhase8Tasks(var0);
                  AddonBoryaState.stopOrder(var0);
                  stopActiveTasksSafely(var0);
                  BRAIN_WATCHDOG.remove(var5);

                  try {
                     var0.stop();
                     var0.getNavigation().stop();
                  } catch (Throwable var20) {
                  }
               }
            }
         } else {
            BRAIN_WATCHDOG.remove(var5);
         }
      }
   }

   public static void cancelCookAndChest(BoryaEntity var0) {
      if (var0 != null) {
         BoryaCookingHelper.cancelCooking(var0);
         BoryaSmartChestHelper.cancel(var0);
      }
   }

   public static boolean shouldSmeltYieldToPhase8(BoryaEntity var0, ServerLevel var1) {
      if (var0 == null || var1 == null) {
         return true;
      } else {
         return isPhase8ExclusiveActive(var0) ? true : BoryaCookingHelper.hasRawFoodInBag(var0) && BoryaCookingHelper.canCookNearbyOrField(var0, var1);
      }
   }

   public static void onLegacyFollowStarted(BoryaEntity var0) {
      if (var0 != null) {
         cancelAllPhase8Tasks(var0);
         BoryaFollowHelper.onFollowStarted(var0);
      }
   }

   public static void safeRestoreFollowFlip(BoryaEntity var0, String var1, boolean var2) {
      if (var0 != null && var1 != null) {
         if (!var2 || !"ходить за мной".equals(var1) || !BoryaSmartBrain.isExplicitStayMode(var0) && !BoryaFollowHelper.isStayMode(var0)) {
            var0.flip(var1, var2);
         }
      }
   }

   public static boolean shouldSkipDuplicateMobDamageHook(LivingEntity var0) {
      if (var0 == null) {
         return true;
      }

      if (var0.isAlive() && var0.getHealth() > 0.01F) {
         return false;
      }

      long var1 = var0.level() != null ? var0.level().getGameTime() : 0L;
      if (REWARDED_KILL_MOBS.size() > 256) {
         Iterator var3 = REWARDED_KILL_MOBS.entrySet().iterator();

         while (var3.hasNext()) {
            if (var1 - (Long)((Entry)var3.next()).getValue() > 200L) {
               var3.remove();
            }
         }
      }

      Long var13 = REWARDED_KILL_MOBS.putIfAbsent(var0.getUUID(), var1);
      boolean var4 = var13 != null && var1 - var13 < 100L;
      if (!var4 && var0 instanceof Enemy && var0.level() instanceof ServerLevel var5) {
         LivingEntity var14 = var0.getLastHurtByMob();
         boolean var7 = var14 instanceof BoryaEntity || var14 instanceof ServerPlayer;
         if (var7) {
            BoryaEntity var8 = null;
            Iterator var9 = var5.getEntitiesOfClass(
                  BoryaEntity.class,
                  var0.getBoundingBox().inflate(16.0, 5.0, 16.0),
                  var1x -> var1x != null
                     && var1x.isAlive()
                     && !var1x.погиб()
                     && !var1x.вОбмороке()
                     && Math.abs(var1x.getY() - var0.getY()) <= 5.0
               )
               .iterator();
            if (var9.hasNext()) {
               BoryaEntity var10 = (BoryaEntity)var9.next();
               var8 = var10;
            }

            if (var8 != null) {
               ServerPlayer var15 = null;
               if (var14 instanceof ServerPlayer var16 && var16.distanceToSqr(var0) <= 324.0 && Math.abs(var16.getY() - var0.getY()) <= 6.0) {
                  var15 = var16;
               } else if (var5.getNearestPlayer(var0, 18.0) instanceof ServerPlayer var11 && Math.abs(var11.getY() - var0.getY()) <= 6.0) {
                  var15 = var11;
               }

               if (var15 != null) {
                  BoryaDiaryData.onMobVictory(var5, var15);
               }
            }
         }
      }

      return var4;
   }

   public static boolean isNonQuestionWoodId(String var0) {
      return "дрова_хватит".equals(var0) || "дрова_не_надо".equals(var0);
   }

   public static void injectMissingAskSubfolders(List<WheelShow.Ответ> var0, List<?> var1) {
      if (var0 != null && !var0.isEmpty() && var1 != null && !var1.isEmpty()) {
         List var2 = null;

         try {
            Method var3 = null;
            Method var4 = null;

            for (Object var6 : var1) {
               if (var6 != null) {
                  if (var3 == null) {
                     var3 = var6.getClass().getMethod("title");
                     var4 = var6.getClass().getMethod("items");
                  }

                  String var7 = String.valueOf(var3.invoke(var6));
                  if (var7.contains("Добыча") || var7.contains("база")) {
                     var2 = (List)var4.invoke(var6);
                     break;
                  }
               }
            }

            if (var2 == null && var1.size() >= 2 && var4 != null) {
               var2 = (List)var4.invoke(var1.get(1));
            }

            if (var2 == null && var4 != null) {
               var2 = (List)var4.invoke(var1.get(0));
            }
         } catch (Throwable var13) {
            return;
         }

         if (var2 != null) {
            for (WheelShow.Ответ var16 : var0) {
               if (var16 != null && var16.папка() != null) {
                  String var18 = var16.папка();
                  if (var18.startsWith("Попросить…/") && var18.length() > "Попросить…/".length()) {
                     String var20 = var18.substring("Попросить…/".length());
                     int var23 = var20.indexOf(47);
                     if (var23 > 0) {
                        var20 = var20.substring(0, var23);
                     }

                     String var8 = "папка:Попросить…/" + var20;
                     boolean var9 = false;

                     for (WheelShow.Ответ var11 : var2) {
                        if (var11 != null && var8.equals(var11.id())) {
                           var9 = true;
                           break;
                        }
                     }

                     if (!var9) {
                        var2.add(0, new WheelShow.Ответ(var8, var20, true, "", ""));
                     }
                  }
               }
            }

            try {
               Method var15 = var1.get(0).getClass().getMethod("title");
               Method var17 = var1.get(0).getClass().getMethod("items");
               List var19 = null;

               for (Object var24 : var1) {
                  if (var24 != null) {
                     String var27 = String.valueOf(var15.invoke(var24));
                     if (var27.contains("Основное")) {
                        var19 = (List)var17.invoke(var24);
                        break;
                     }
                  }
               }

               if (var19 == null) {
                  var19 = (List)var17.invoke(var1.get(0));
               }

               if (var19 != null) {
                  WheelShow.Ответ var22 = null;

                  for (WheelShow.Ответ var28 : var0) {
                     if (var28 != null && "addon_stop_all".equals(var28.id())) {
                        var22 = new WheelShow.Ответ(var28.id(), var28.текст(), var28.можно(), var28.почему() != null ? var28.почему() : "", "");
                        break;
                     }
                  }

                  if (var22 != null) {
                     for (Object var29 : var1) {
                        if (var29 != null) {
                           List var30 = (List)var17.invoke(var29);
                           if (var30 != null) {
                              var30.removeIf(
                                 var0x -> var0x != null
                                    && ("addon_stop_all".equals(var0x.id()) || "дрова_хватит".equals(var0x.id()) || "addon_stop_farm".equals(var0x.id()))
                              );
                           }
                        }
                     }

                     var19.add(0, var22);
                  }
               }
            } catch (Throwable var12) {
            }
         }
      }
   }

   public static boolean rejectImpossiblePingAction(BoryaEntity var0, ServerLevel var1, ServerPlayer var2, String var3, BlockPos var4) {
      if (var0 != null && var1 != null && var3 != null) {
         if ("mine_block".equals(var3) && var4 != null) {
            BlockState var5 = var1.getBlockState(var4);
            if (TargetedMineLogic.isAnyOre(var5) && !canBoryaMineOre()) {
               String var9 = !OpenSkills.шахта()
                  ? "Я ещё не умею добывать руду — открой навык «Шахта» во вкладке Боря (K)!"
                  : "Я ещё не научился работать киркой — сходим в шахту, покажи мне руды!";
               AddonSpeech.speakExact(var0, var9, "вопрос", 6, null, var2 != null ? var2.getEyePosition() : Vec3.atCenterOf(var4));
               return true;
            }

            if (var5.requiresCorrectToolForDrops() && !hasCorrectToolForBlock(var0, var5)) {
               boolean var6 = hasLockedToolForBlock(var0, var5);
               String var7 = var6
                  ? "Я ещё не умею пользоваться такой киркой или инструментом — прокачай навык в дереве (K)!"
                  : "Моя кирка слишком слабая для этого блока, нужна кирка получше!";
               AddonSpeech.speakExact(var0, var7, "вопрос", 6, null, var2 != null ? var2.getEyePosition() : Vec3.atCenterOf(var4));
               return true;
            }
         }

         if ("toggle_block".equals(var3) && var4 != null && var1.isLoaded(var4)) {
            BlockState var8 = var1.getBlockState(var4);
            if (var8.is(Blocks.IRON_TRAPDOOR)) {
               AddonSpeech.speakExact(
                  var0,
                  "Этот люк железный, лапкой не открыть, нужен редстоун!",
                  "вопрос",
                  6,
                  null,
                  var2 != null ? var2.getEyePosition() : Vec3.atCenterOf(var4)
               );
               return true;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   private static boolean hasCorrectToolForBlock(BoryaEntity var0, BlockState var1) {
      ItemStack var2 = var0.getMainHandItem();
      if (!var2.isEmpty() && canBoryaUseToolOrWeapon(var2) && var2.isCorrectToolForDrops(var1)) {
         return true;
      }

      if (var0.bag() != null) {
         for (int var3 = 0; var3 < var0.bag().getContainerSize(); var3++) {
            ItemStack var4 = var0.bag().getItem(var3);
            if (!var4.isEmpty() && canBoryaUseToolOrWeapon(var4) && var4.isCorrectToolForDrops(var1)) {
               return true;
            }
         }
      }

      return false;
   }

   private static boolean hasLockedToolForBlock(BoryaEntity var0, BlockState var1) {
      ItemStack var2 = var0.getMainHandItem();
      if (!var2.isEmpty() && !canBoryaUseToolOrWeapon(var2) && var2.isCorrectToolForDrops(var1)) {
         return true;
      }

      if (var0.bag() != null) {
         for (int var3 = 0; var3 < var0.bag().getContainerSize(); var3++) {
            ItemStack var4 = var0.bag().getItem(var3);
            if (!var4.isEmpty() && !canBoryaUseToolOrWeapon(var4) && var4.isCorrectToolForDrops(var1)) {
               return true;
            }
         }
      }

      return false;
   }

   private static ItemStack findBestToolStack(BoryaEntity var0, BlockState var1) {
      ItemStack var2 = var0.getMainHandItem();
      if (var2.isEmpty() || !canBoryaUseToolOrWeapon(var2) || var1.requiresCorrectToolForDrops() && !var2.isCorrectToolForDrops(var1)) {
         if (var0.bag() != null) {
            for (int var3 = 0; var3 < var0.bag().getContainerSize(); var3++) {
               ItemStack var4 = var0.bag().getItem(var3);
               if (!var4.isEmpty() && canBoryaUseToolOrWeapon(var4) && var4.isCorrectToolForDrops(var1)) {
                  return var4;
               }
            }
         }

         return canBoryaUseToolOrWeapon(var2) ? var2 : ItemStack.EMPTY;
      } else {
         return var2;
      }
   }

   public static boolean breakPingBlockWithRealTool(ServerLevel var0, BlockPos var1, boolean var2, Entity var3) {
      if (var0 == null || var1 == null) {
         return false;
      }

      if (var3 instanceof BoryaEntity var4) {
         BlockState var5 = var0.getBlockState(var1);
         if (var5.isAir()) {
            return false;
         }

         BlockEntity var6 = var0.getBlockEntity(var1);
         ItemStack var7 = findBestToolStack(var4, var5);
         var0.destroyBlockProgress(var4.getId(), var1, -1);
         boolean var8 = var2 && (!var5.requiresCorrectToolForDrops() || !var7.isEmpty() && var7.isCorrectToolForDrops(var5));
         if (var8) {
            Block.dropResources(var5, var0, var1, var6, var4, var7.copy());
         }

         boolean var9 = var0.destroyBlock(var1, false, var4);
         if (var9) {
            if (!var7.isEmpty() && var7.isDamageableItem()) {
               if (var7 == var4.getMainHandItem()) {
                  var7.hurtAndBreak(1, var4, EquipmentSlot.MAINHAND);
               } else {
                  var7.hurtAndBreak(1, var4, EquipmentSlot.MAINHAND);
                  if (var4.bag() != null) {
                     var4.bag().setChanged();
                  }
               }
            }

            try {
               BoryaXpShareHelper.onBoryaMinedBlock(var4, var0, var1, var5);
            } catch (Throwable var11) {
            }
         }

         return var9;
      } else {
         return var0.destroyBlock(var1, var2, var3);
      }
   }

   public static void onPingOrderCancelling(BoryaEntity var0) {
      if (var0 != null && var0.level() instanceof ServerLevel var1) {
         try {
            if (!pingReflectInit) {
               pingReflectInit = true;
               pingActiveOrdersField = BoryaPingHelper.class.getDeclaredField("ACTIVE_ORDERS");
               pingActiveOrdersField.setAccessible(true);
               Class var8 = Class.forName("com.boryaaddon.ai.BoryaPingHelper$PingOrder");
               pingOrderBlockPosField = var8.getDeclaredField("blockPos");
               pingOrderBlockPosField.setAccessible(true);
               pingOrderActionIdField = var8.getDeclaredField("actionId");
               pingOrderActionIdField.setAccessible(true);
            }

            if (pingActiveOrdersField.get(null) instanceof Map var3) {
               Object var4 = var3.get(var0.getUUID());
               if (var4 != null && pingOrderBlockPosField.get(var4) instanceof BlockPos var6) {
                  var1.destroyBlockProgress(var0.getId(), var6, -1);
               }
            }
         } catch (Throwable var7) {
         }
      }
   }

   public static void onStartingPingOrder(BoryaEntity var0, ServerLevel var1, ServerPlayer var2) {
      if (var0 != null) {
         try {
            BoryaPingHelper.cancelPingOrder(var0);
         } catch (Throwable var4) {
         }

         var0.setShiftKeyDown(false);
         cancelAllPhase8Tasks(var0);
         if (var0.isPassenger()) {
            if (BoryaVehicleHelper.isRidingMinecart(var0)) {
               BoryaVehicleHelper.requestDismountMinecart(var0, var1, var2);
            } else if (BoryaSmartBrain.isInBoat(var0)) {
               BoryaSmartBrain.requestDismountBoat(var0, var1, var2);
            } else {
               var0.stopRiding();
            }
         }
      }
   }

   public static void handleComeHerePingDispatch(BoryaEntity var0, ServerLevel var1, ServerPlayer var2, int var3, BlockPos var4) {
      if (var3 == 0 && var4 != null) {
         BlockState var5 = var1.getBlockState(var4);
         if (BoryaCaveEscapeHelper.isAnyClimbable(var5)) {
            cancelAllPhase8Tasks(var0);
            if (var0.isPassenger()) {
               onStartingPingOrder(var0, var1, var2);
            }

            BoryaFollowHelper.onClearedStayMode(var0);
            BoryaCaveEscapeHelper.setExplicitClimbGoal(var0, var1, var4, 280L);
            BlockPos var6 = BoryaCaveEscapeHelper.findClimbApproachPos(var1, var4);
            if (var6 == null) {
               var6 = var4;
            }

            navigateToWorkTarget(var0, var1, var6, 1.22);
            AddonSpeech.speakExact(var0, "Лезу туда!", "радость", 9, null, Vec3.atCenterOf(var4));
         } else {
            BoryaFollowHelper.startComeHereHold(var0, var1, var2, var4, true);
         }
      } else {
         BoryaFollowHelper.startComeHereHold(var0, var1, var2, null, true);
      }
   }

   public static boolean damageShearsInOffhand(BoryaEntity var0) {
      if (var0 == null) {
         return false;
      } else {
         ItemStack var1 = var0.getOffhandItem();
         if (!var1.isEmpty() && var1.getItem() instanceof ShearsItem) {
            var1.hurtAndBreak(1, var0, EquipmentSlot.OFFHAND);
            return true;
         } else {
            return false;
         }
      }
   }

   public static boolean swapEmptyBucketInOffhand(BoryaEntity var0) {
      if (var0 == null) {
         return false;
      }

      ItemStack var1 = var0.getOffhandItem();
      if (!var1.isEmpty() && var1.is(Items.BUCKET)) {
         if (var1.getCount() == 1) {
            var0.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Items.MILK_BUCKET));
         } else {
            var1.shrink(1);
            ItemStack var2 = var0.stow(new ItemStack(Items.MILK_BUCKET));
            if (!var2.isEmpty()) {
               var0.spawnAtLocation(var2);
            }
         }

         return true;
      } else {
         return false;
      }
   }

   public static void safeGhastDodgeVelocity(BoryaEntity var0, double var1, double var3, double var5) {
      if (var0 != null) {
         if (var0.level() instanceof ServerLevel var7) {
            double var14 = Math.hypot(var1, var5);
            if (var14 > 0.05) {
               double var10 = var1 / var14;
               double var12 = var5 / var14;
               if (!isSafeDodgeStep(var7, var0, var10, var12)) {
                  if (!isSafeDodgeStep(var7, var0, -var10, -var12)) {
                     return;
                  }

                  var1 = -var1;
                  var5 = -var5;
               }
            }
         }

         var0.setDeltaMovement(var1, var3, var5);
      }
   }

   private static boolean isSafeDodgeStep(ServerLevel var0, BoryaEntity var1, double var2, double var4) {
      for (double var9 : new double[]{1.2, 2.2}) {
         BlockPos var11 = BlockPos.containing(var1.getX() + var2 * var9, var1.getY(), var1.getZ() + var4 * var9);
         boolean var12 = false;

         for (int var13 = 0; var13 >= -3; var13--) {
            BlockPos var14 = var11.offset(0, var13, 0);
            if (!var0.getFluidState(var14).isEmpty()) {
               return false;
            }

            if (!var0.getBlockState(var14).getCollisionShape(var0, var14).isEmpty()) {
               var12 = true;
               break;
            }
         }

         if (!var12) {
            return false;
         }
      }

      return true;
   }

   public static BlockPos findNearestPortalFastOptimized(ServerLevel var0, BlockPos var1, BlockPos var2, int var3, boolean var4) {
      if (var0 != null && var1 != null) {
         BlockPos var5 = var2 != null ? var2 : var1;
         int var6 = Math.min(Math.max(var3, 8), 64);
         if (var4) {
            int var24 = var5.getX() - var6 >> 4;
            int var25 = var5.getX() + var6 >> 4;
            int var26 = var5.getZ() - var6 >> 4;
            int var27 = var5.getZ() + var6 >> 4;
            double var11 = (double)var6 * var6;
            BlockPos var28 = null;

            for (int var29 = var24; var29 <= var25; var29++) {
               for (int var30 = var26; var30 <= var27; var30++) {
                  LevelChunk var31 = var0.getChunkSource().getChunkNow(var29, var30);
                  if (var31 != null) {
                     for (BlockEntity var33 : var31.getBlockEntities().values()) {
                        if (var33 instanceof TheEndPortalBlockEntity) {
                           BlockPos var19 = var33.getBlockPos();
                           if (Math.abs(var19.getY() - var5.getY()) <= 32) {
                              double var20 = var19.distSqr(var1);
                              if (var20 < var11) {
                                 var11 = var20;
                                 var28 = var19.immutable();
                              }
                           }
                        }
                     }
                  }
               }
            }

            return var28;
         } else {
            try {
               Optional var7 = var0.getPoiManager()
                  .findClosest(
                     var0x -> var0x.is(PoiTypes.NETHER_PORTAL),
                     var1x -> var0.getBlockState(var1x).is(Blocks.NETHER_PORTAL),
                     var1,
                     var6,
                     Occupancy.ANY
                  );
               if (var7.isPresent()) {
                  return ((BlockPos)var7.get()).immutable();
               }
            } catch (Throwable var22) {
            }

            int var23 = Math.min(var6, 20);
            MutableBlockPos var8 = new MutableBlockPos();
            BlockPos var9 = null;
            double var10 = Double.MAX_VALUE;

            for (int var12 = -var23; var12 <= var23; var12++) {
               int var13 = var1.getX() + var12;

               for (int var14 = -var23; var14 <= var23; var14++) {
                  int var15 = var1.getZ() + var14;
                  if (var0.hasChunk(var13 >> 4, var15 >> 4)) {
                     for (int var16 = -12; var16 <= 12; var16++) {
                        int var17 = var1.getY() + var16;
                        var8.set(var13, var17, var15);
                        if (var0.getBlockState(var8).is(Blocks.NETHER_PORTAL)) {
                           double var18 = var8.distSqr(var1);
                           if (var18 < var10) {
                              var10 = var18;
                              var9 = var8.immutable();
                           }
                        }
                     }
                  }
               }
            }

            return var9;
         }
      } else {
         return null;
      }
   }

   public static boolean shouldIgnoreCasualPortalChat(String var0) {
      if (var0 == null || var0.isEmpty()) {
         return true;
      } else if (!var0.contains("портал")) {
         return false;
      } else if (!var0.contains("не трогай")
         && !var0.contains("не лезь")
         && !var0.contains("не ходи")
         && !var0.contains("не заходи")
         && !var0.contains("не входи")
         && !var0.contains("не прыгай")
         && !var0.contains("сломал")
         && !var0.contains("построил")
         && !var0.contains("красивый")
         && !var0.contains("прикольный")
         && !var0.contains("крутой")
         && !var0.contains("большой")) {
         boolean var1 = var0.contains("войд")
            || var0.contains("зайд")
            || var0.contains("вход")
            || var0.contains("заход")
            || var0.contains("прыг")
            || var0.contains("шаг")
            || var0.contains("отвед")
            || var0.contains("покаж")
            || var0.contains("найди")
            || var0.contains("пошли")
            || var0.contains("иди")
            || var0.contains("идем")
            || var0.contains("в портал")
            || var0.contains("к портал")
            || var0.contains("хватит")
            || var0.contains("отмен")
            || var0.contains("стоп");
         return !var1;
      } else {
         return true;
      }
   }

   public static boolean shouldBlockTaskAtBedtime(BoryaEntity var0, Task var1) {
      if (var0 != null && var1 != null) {
         String var2 = var1.getClass().getSimpleName();
         if (!"Fallen".equals(var2) && !"Faint".equals(var2) && !"Тушится".equals(var2) && !"Boom".equals(var2) && !"Замурован".equals(var2)) {
            if (!"Fight".equals(var2) && !"Foe".equals(var2) || var0.getTarget() == null && var0.hurtTime <= 0) {
               return !BoryaPortalAndSleepHelper.isSleepActive(var0)
                     && !BoryaPortalAndSleepHelper.isWaitingWithoutBed(var0)
                     && !var0.isSleeping()
                     && !BoryaPortalAndSleepHelper.isOwnerSleepingNearby(var0)
                  ? false
                  : !BoryaPortalAndSleepHelper.isTaskAllowedAtBedtime(var1);
            } else {
               return false;
            }
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   public static boolean isChestProtectedLevel(Level var0, BlockPos var1) {
      if (!(var0 instanceof ServerLevel var2 && var1 != null)) {
         return false;
      } else {
         if (BoryaSmartChestHelper.isChestProtected(var2, var1)) {
            return true;
         }

         if (var2.isLoaded(var1)) {
            BlockState var3 = var2.getBlockState(var1);
            if (var3.getBlock() instanceof TrappedChestBlock) {
               return true;
            }

            try {
               if (Box.trapped(var2, var1)) {
                  return true;
               }
            } catch (Throwable var5) {
            }
         }

         return false;
      }
   }

   public static Vec3 findAdjacentStandablePos(BoryaEntity var0, BlockPos var1) {
      if (var0 != null && var1 != null && var0.level() instanceof ServerLevel var2) {
         BlockState var24 = var2.isLoaded(var1) ? var2.getBlockState(var1) : null;
         if (var24 != null && var24.getBlock() instanceof BedBlock) {
            Vec3 var4 = findBestStandableBedSpot(var0, var2, var1);
            if (var4 != null) {
               return var4;
            }
         }

         if (isStandableWorkTile(var2, var1)) {
            return Vec3.atBottomCenterOf(var1);
         }

         Direction var25 = null;
         boolean var5 = var24 != null && var24.getBlock() instanceof AbstractFurnaceBlock;
         if (var24 != null && var24.hasProperty(BlockStateProperties.HORIZONTAL_FACING)) {
            var25 = (Direction)var24.getValue(BlockStateProperties.HORIZONTAL_FACING);
         }

         boolean var6 = var5
            && var25 != null
            && var2.isLoaded(var1.relative(var25))
            && var2.getBlockState(var1.relative(var25)).getCollisionShape(var2, var1.relative(var25)).isEmpty();
         Vec3 var7 = null;
         double var8 = Double.MAX_VALUE;

         for (int var10 = -1; var10 <= 1; var10++) {
            for (int var11 = -1; var11 <= 1; var11++) {
               if (var10 != 0 || var11 != 0) {
                  boolean var12 = var10 == 0 || var11 == 0;
                  if (!var6 || var25 == null || var10 != -var25.getStepX() || var11 != -var25.getStepZ()) {
                     for (int var13 = -1; var13 <= 1; var13++) {
                        BlockPos var14 = var1.offset(var10, var13, var11);
                        if (isStandableWorkTile(var2, var14)) {
                           if (!var12) {
                              BlockPos var15 = var1.offset(var10, 0, 0);
                              BlockPos var16 = var1.offset(0, 0, var11);
                              if (!var2.getBlockState(var15).getCollisionShape(var2, var15).isEmpty()
                                 && !var2.getBlockState(var16).getCollisionShape(var2, var16).isEmpty()) {
                                 continue;
                              }
                           }

                           double var31 = var14.getX() + 0.5;
                           double var17 = var14.getY();
                           double var19 = var14.getZ() + 0.5;
                           boolean var21 = hasLineOfSightFromEye(var2, new Vec3(var31, var17 + 1.45, var19), var1, var0);
                           if (var21 || var12) {
                              double var22 = var0.distanceToSqr(var31, var17, var19) + Math.abs(var13) * 3.0 + (var12 ? 0.0 : 2.5) + (var21 ? 0.0 : 60.0);
                              if (var25 != null && var10 == var25.getStepX() && var11 == var25.getStepZ() && var13 == 0) {
                                 var22 -= 6.0;
                              }

                              if (var22 < var8) {
                                 var8 = var22;
                                 var7 = new Vec3(var31, var17, var19);
                              }
                           }
                        }
                     }
                  }
               }
            }
         }

         if (var7 != null) {
            return var7;
         }

         for (int var26 = -2; var26 <= 2; var26++) {
            for (int var27 = -2; var27 <= 2; var27++) {
               if ((Math.abs(var26) > 1 || Math.abs(var27) > 1) && (!var6 || var25 == null || var26 * var25.getStepX() + var27 * var25.getStepZ() >= 0)
                  )
                {
                  for (int var28 = -1; var28 <= 1; var28++) {
                     BlockPos var29 = var1.offset(var26, var28, var27);
                     if (isStandableWorkTile(var2, var29)) {
                        double var30 = var29.getX() + 0.5;
                        double var32 = var29.getY();
                        double var18 = var29.getZ() + 0.5;
                        boolean var20 = hasLineOfSightFromEye(var2, new Vec3(var30, var32 + 1.45, var18), var1, var0);
                        if (var20) {
                           double var33 = var0.distanceToSqr(var30, var32, var18) + Math.abs(var28) * 3.0;
                           if (var33 < var8) {
                              var8 = var33;
                              var7 = new Vec3(var30, var32, var18);
                           }
                        }
                     }
                  }
               }
            }
         }

         return var7 != null ? var7 : Vec3.atBottomCenterOf(var1);
      } else {
         return var1 != null ? Vec3.atCenterOf(var1) : Vec3.ZERO;
      }
   }

   private static boolean isStandableWorkTile(ServerLevel var0, BlockPos var1) {
      if (!var0.isLoaded(var1)) {
         return false;
      } else {
         BlockState var2 = var0.getBlockState(var1);
         BlockState var3 = var0.getBlockState(var1.above());
         BlockState var4 = var0.getBlockState(var1.below());
         if (!var0.getFluidState(var1).isEmpty() || !var0.getFluidState(var1.above()).isEmpty()) {
            return false;
         } else if (!var2.getCollisionShape(var0, var1).isEmpty()) {
            return false;
         } else if (!var3.getCollisionShape(var0, var1.above()).isEmpty()) {
            return false;
         } else if (var4.getCollisionShape(var0, var1.below()).isEmpty()) {
            return false;
         } else {
            return !var4.is(BlockTags.FENCES) && !var4.is(BlockTags.WALLS) && !var4.is(BlockTags.FENCE_GATES)
               ? !var4.is(Blocks.LAVA)
                  && !var4.is(Blocks.MAGMA_BLOCK)
                  && !var4.is(Blocks.FIRE)
                  && !var2.is(Blocks.LAVA)
                  && !var2.is(Blocks.FIRE)
               : false;
         }
      }
   }

   public static boolean hasLineOfSightFromEye(ServerLevel var0, Vec3 var1, BlockPos var2, Entity var3) {
      if (var0 != null && var1 != null && var2 != null && var0.isLoaded(var2)) {
         BlockPos var4 = resolvePairedMultiBlock(var0, var2);
         double var5 = var2.getX() + 0.5;
         double var7 = var2.getY() + 0.5;
         double var9 = var2.getZ() + 0.5;
         Vec3[] var11 = new Vec3[]{
            new Vec3(var5, var7, var9),
            new Vec3(var2.getX() + 0.5, var2.getY() + 0.5, var2.getZ() + 0.04),
            new Vec3(var2.getX() + 0.5, var2.getY() + 0.5, var2.getZ() + 0.96),
            new Vec3(var2.getX() + 0.04, var2.getY() + 0.5, var2.getZ() + 0.5),
            new Vec3(var2.getX() + 0.96, var2.getY() + 0.5, var2.getZ() + 0.5),
            new Vec3(var2.getX() + 0.5, var2.getY() + 0.92, var2.getZ() + 0.5),
            new Vec3(var2.getX() + 0.5, var2.getY() + 0.25, var2.getZ() + 0.5)
         };

         for (Vec3 var15 : var11) {
            BlockHitResult var16 = var0.clip(new ClipContext(var1, var15, Block.COLLIDER, Fluid.NONE, var3));
            if (var16.getType() == Type.MISS) {
               return true;
            }

            BlockPos var17 = var16.getBlockPos();
            if (var17.equals(var2) || var4 != null && var17.equals(var4)) {
               return true;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   private static BlockPos resolvePairedMultiBlock(ServerLevel var0, BlockPos var1) {
      BlockState var2 = var0.getBlockState(var1);
      if (var2.getBlock() instanceof BedBlock) {
         Direction var5 = (Direction)var2.getValue(BedBlock.FACING);
         BedPart var4 = (BedPart)var2.getValue(BedBlock.PART);
         return var4 == BedPart.HEAD ? var1.relative(var5.getOpposite()) : var1.relative(var5);
      }

      if (var2.getBlock() instanceof ChestBlock && var2.hasProperty(ChestBlock.TYPE)) {
         ChestType var3 = (ChestType)var2.getValue(ChestBlock.TYPE);
         if (var3 != ChestType.SINGLE) {
            return var1.relative(ChestBlock.getConnectedDirection(var2));
         }
      }

      return null;
   }

   public static boolean hasLineOfSightToBlock(BoryaEntity var0, ServerLevel var1, BlockPos var2) {
      return var0 != null && var1 != null && var2 != null ? hasLineOfSightFromEye(var1, var0.getEyePosition(), var2, var0) : false;
   }

   public static boolean hasLineOfSightToPoint(BoryaEntity var0, ServerLevel var1, Vec3 var2) {
      if (var0 != null && var1 != null && var2 != null) {
         Vec3 var3 = var0.getEyePosition();
         if (var3.distanceToSqr(var2) < 0.04) {
            return true;
         }

         BlockPos var4 = BlockPos.containing(var2);
         BlockHitResult var5 = var1.clip(new ClipContext(var3, var2, Block.COLLIDER, Fluid.NONE, var0));
         if (var5.getType() == Type.MISS) {
            return true;
         }

         if (var5.getBlockPos().equals(var4)) {
            return true;
         }

         BlockPos var6 = resolvePairedMultiBlock(var1, var4);
         return var6 != null && var5.getBlockPos().equals(var6) ? true : var5.getLocation().distanceToSqr(var2) <= 0.36;
      } else {
         return false;
      }
   }

   public static boolean hasDirectHandLineOfSight(BoryaEntity var0, ServerLevel var1, BlockPos var2) {
      if (var0 != null && var1 != null && var2 != null && var1.isLoaded(var2)) {
         int var3 = var2.getX() - var0.getBlockX();
         int var4 = var2.getZ() - var0.getBlockZ();
         if (Math.abs(var3) == 1 && Math.abs(var4) == 1 && var2.getY() >= var0.getBlockY() && var2.getY() <= var0.getBlockY() + 1) {
            int var5 = Integer.signum(var3);
            int var6 = Integer.signum(var4);
            BlockPos var7 = new BlockPos(var0.getBlockX() + var5, var2.getY(), var0.getBlockZ());
            BlockPos var8 = new BlockPos(var0.getBlockX(), var2.getY(), var0.getBlockZ() + var6);
            if (!var1.getBlockState(var7).getCollisionShape(var1, var7).isEmpty() && !var1.getBlockState(var8).getCollisionShape(var1, var8).isEmpty()) {
               return false;
            }
         }

         BlockState var20 = var1.getBlockState(var2);
         Direction var21 = null;
         if (var20.getBlock() instanceof AbstractFurnaceBlock && var20.hasProperty(BlockStateProperties.HORIZONTAL_FACING)) {
            Direction var22 = (Direction)var20.getValue(BlockStateProperties.HORIZONTAL_FACING);
            BlockPos var24 = var2.relative(var22);
            if (var1.isLoaded(var24) && var1.getBlockState(var24).getCollisionShape(var1, var24).isEmpty()) {
               double var9 = var0.getX() - (var2.getX() + 0.5);
               double var11 = var0.getZ() - (var2.getZ() + 0.5);
               double var13 = var9 * var22.getStepX() + var11 * var22.getStepZ();
               if (var13 < -0.35) {
                  return false;
               }

               var21 = var22.getOpposite();
            }
         }

         BlockPos var23 = resolvePairedMultiBlock(var1, var2);
         double var25 = var0.getEyeY();
         double var10 = var0.getY() + 0.92;
         boolean var12 = var2.getY() < var0.getBlockY();
         boolean var26 = var2.getY() > var0.getBlockY();
         Vec3 var14 = !var12 && !var26
            ? new Vec3(var0.getX(), var10, var0.getZ())
            : new Vec3(var0.getX(), var25, var0.getZ());
         ArrayList var15 = new ArrayList(7);
         var15.add(new Vec3(var2.getX() + 0.5, var2.getY() + 0.5, var2.getZ() + 0.5));
         if (var12) {
            var15.add(new Vec3(var2.getX() + 0.5, var2.getY() + 0.92, var2.getZ() + 0.5));
         } else {
            if (var26) {
               var15.add(new Vec3(var2.getX() + 0.5, var2.getY() + 0.06, var2.getZ() + 0.5));
            }

            if (var21 != Direction.NORTH) {
               var15.add(new Vec3(var2.getX() + 0.5, var2.getY() + 0.5, var2.getZ() + 0.04));
            }

            if (var21 != Direction.SOUTH) {
               var15.add(new Vec3(var2.getX() + 0.5, var2.getY() + 0.5, var2.getZ() + 0.96));
            }

            if (var21 != Direction.WEST) {
               var15.add(new Vec3(var2.getX() + 0.04, var2.getY() + 0.5, var2.getZ() + 0.5));
            }

            if (var21 != Direction.EAST) {
               var15.add(new Vec3(var2.getX() + 0.96, var2.getY() + 0.5, var2.getZ() + 0.5));
            }
         }

         for (Vec3 var17 : var15) {
            BlockHitResult var18 = var1.clip(new ClipContext(var14, var17, Block.COLLIDER, Fluid.NONE, var0));
            if (var18.getType() == Type.MISS) {
               return true;
            }

            BlockPos var19 = var18.getBlockPos();
            if (var19.equals(var2) || var23 != null && var19.equals(var23)) {
               return true;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   public static boolean hasDirectBlockReach(BoryaEntity var0, ServerLevel var1, BlockPos var2, double var3, double var5) {
      if (var0 != null && var1 != null && var2 != null && var1.isLoaded(var2)) {
         double var7 = var0.getX() - (var2.getX() + 0.5);
         double var9 = var0.getZ() - (var2.getZ() + 0.5);
         double var11 = Math.abs(var0.getY() - var2.getY());
         return !(var7 * var7 + var9 * var9 > var3 * var3) && !(var11 > var5) ? hasDirectHandLineOfSight(var0, var1, var2) : false;
      } else {
         return false;
      }
   }

   public static boolean canReachStationWithLOS(BoryaEntity var0, ServerLevel var1, BlockPos var2) {
      return hasDirectBlockReach(var0, var1, var2, 2.05, 1.55);
   }

   public static int handleStationApproach(BoryaEntity var0, ServerLevel var1, BlockPos var2) {
      if (var0 == null || var1 == null || var2 == null) {
         return -1;
      }

      if (canReachStationWithLOS(var0, var1, var2)) {
         return 1;
      }

      double var3 = var0.getX() - (var2.getX() + 0.5);
      double var5 = var0.getZ() - (var2.getZ() + 0.5);
      double var7 = Math.abs(var0.getY() - var2.getY());
      if (var3 * var3 + var5 * var5 <= 9.0 && var7 <= 2.2 && !hasDirectHandLineOfSight(var0, var1, var2)) {
         if (var0.getNavigation().isDone() || var1.getGameTime() % 12L == 0L) {
            navigateToWorkTarget(var0, var1, var2, 1.08);
         }

         return 0;
      } else {
         return -1;
      }
   }

   public static boolean smeltIsWithinReach(BoryaEntity var0, BlockPos var1, double var2) {
      return var0 != null && var1 != null && var0.level() instanceof ServerLevel var4
         ? hasDirectBlockReach(var0, var4, var1, Math.min(var2, 2.05), 1.55)
         : false;
   }

   public static boolean smeltMoveCloser(BoryaEntity var0, BlockPos var1, long var2) {
      if (!(var0 != null && var1 != null && var0.level() instanceof ServerLevel var4)) {
         return false;
      }

      if (hasDirectBlockReach(var0, var4, var1, 2.05, 1.55)) {
         return true;
      }

      Vec3 var6 = Vec3.atCenterOf(var1);
      if (hasDirectHandLineOfSight(var0, var4, var1)) {
         PortalAndDimensionHelper.facePointSmoothly(var0, var6);
      }

      navigateToWorkTarget(var0, var4, var1, 1.08);
      return false;
   }

   public static boolean shouldAllowPeacefulHuntNow(ServerLevel var0, ServerPlayer var1, LivingEntity var2) {
      return BoryaHuntConfirmHelper.shouldAllowPeacefulHuntNow(var0, var1, var2);
   }

   public static boolean isHuntQuestionId(String var0) {
      return BoryaHuntConfirmHelper.isHuntQuestionId(var0);
   }

   public static boolean validatePingPacket(ServerPlayer var0, int var1, BlockPos var2) {
      if (var0 == null || !var0.isAlive() || var0.isSpectator()) {
         return false;
      }

      if (var1 != 0 && var1 != 1) {
         return false;
      }

      if (var1 == 0) {
         ServerLevel var3 = var0.level();
         if (var3 == null || var2 == null || !var3.isLoaded(var2)) {
            return false;
         }

         if (var0.distanceToSqr(Vec3.atCenterOf(var2)) > 676.0) {
            return false;
         }
      }

      return true;
   }

   public static boolean canBoryaFight() {
      return Fight.всегда || OpenSkills.бой();
   }

   public static boolean canBoryaMineOre() {
      return OpenSkills.шахта() && Кирка.умеет();
   }

   public static boolean canBoryaUseSword(ItemStack var0) {
      if (var0 != null && !var0.isEmpty() && canBoryaFight()) {
         int var1 = Снаряжение.ступеньМеча(var0);
         return var1 <= 0 ? false : Снаряжение.умеетНаСтенде >= var1 || OpenSkills.открыт("fight", "м" + var1);
      } else {
         return false;
      }
   }

   public static boolean canBoryaUseShield() {
      return canBoryaFight() && (Снаряжение.щитНаСтенде || OpenSkills.открыт("fight", "щит"));
   }

   public static boolean canBoryaUseBow() {
      return canBoryaFight() && (Снаряжение.лукНаСтенде || OpenSkills.открыт("fight", "лук"));
   }

   public static boolean canBoryaUsePickaxe(ItemStack var0) {
      return var0 != null && !var0.isEmpty() && var0.getItem() instanceof PickaxeItem ? МешокБори.поСилам(var0) : false;
   }

   public static boolean canBoryaUseToolOrWeapon(ItemStack var0) {
      if (var0 != null && !var0.isEmpty()) {
         Item var1 = var0.getItem();
         if (var1 instanceof SwordItem) {
            return canBoryaUseSword(var0);
         } else if (var1 instanceof ShieldItem) {
            return canBoryaUseShield();
         } else if (var1 instanceof BowItem || var1 instanceof CrossbowItem) {
            return canBoryaUseBow();
         } else if (var1 instanceof TridentItem || var1 instanceof MaceItem) {
            return canBoryaFight() && (OpenSkills.открыт("fight", "м3") || OpenSkills.инструменты() >= 3);
         } else {
            return !(var1 instanceof PickaxeItem) && !(var1 instanceof AxeItem) && !(var1 instanceof ShovelItem) && !(var1 instanceof HoeItem)
               ? true
               : МешокБори.поСилам(var0);
         }
      } else {
         return true;
      }
   }

   public static boolean canBoryaUseMeleeWeapon(ItemStack var0) {
      if (var0 != null && !var0.isEmpty() && canBoryaFight()) {
         Item var1 = var0.getItem();
         if (var1 instanceof SwordItem) {
            return canBoryaUseSword(var0);
         } else if (var1 instanceof AxeItem) {
            return МешокБори.поСилам(var0);
         } else {
            return !(var1 instanceof TridentItem) && !(var1 instanceof MaceItem) ? false : canBoryaUseToolOrWeapon(var0);
         }
      } else {
         return false;
      }
   }

   public static void safeSetCombatTarget(BoryaEntity var0, LivingEntity var1) {
      if (var0 != null) {
         if (var1 == null) {
            var0.setTarget(null);
         } else if (canBoryaFight()) {
            var0.setTarget(var1);
         }
      }
   }

   private static void stowUnauthorizedHeldToolIfIdle(BoryaEntity var0) {
      if (var0 != null && var0.bag() != null && !BoryaCombatHelper.isUnavailable(var0) && !var0.isUsingItem()) {
         AddonBoryaState.Data var1 = AddonBoryaState.of(var0);
         if ((var1 == null || !var1.holdingVisualProp)
            && !isHoldingEatingProp(var0)
            && !isPhase8ExclusiveActive(var0)
            && !BoryaAfkAnimHelper.isPlayingAfkAnim(var0)
            && !BoryaFriendAnimHelper.isPlayingScene(var0)) {
            try {
               if (var0.tasks() != null && var0.tasks().current() != null) {
                  Task var2 = var0.tasks().current();
                  String var3 = var2.name();
                  String var4 = var2.getClass().getSimpleName();
                  if ("инструмент".equals(var3) || "Инструмент".equals(var4)) {
                     return;
                  }
               }
            } catch (Throwable var6) {
            }

            ItemStack var7 = var0.getMainHandItem();
            if (!var7.isEmpty() && !canBoryaUseToolOrWeapon(var7) && !bagAlreadyContainsExact(var0.bag(), var7)) {
               ItemStack var8 = var0.stow(var7.copy());
               if (var8.getCount() < var7.getCount()) {
                  var0.setItemInHand(InteractionHand.MAIN_HAND, var8);
               }
            }

            ItemStack var9 = var0.getOffhandItem();
            if (!var9.isEmpty() && !canBoryaUseToolOrWeapon(var9)) {
               boolean var10 = bagAlreadyContainsExact(var0.bag(), var9) || var9.getItem() instanceof BowItem;
               if (!var10) {
                  ItemStack var5 = var0.stow(var9.copy());
                  if (var5.getCount() < var9.getCount()) {
                     var0.setItemInHand(InteractionHand.OFF_HAND, var5);
                  }
               }
            }
         }
      }
   }

   private static boolean bagAlreadyContainsExact(Container var0, ItemStack var1) {
      if (var0 != null && var1 != null && !var1.isEmpty()) {
         for (int var2 = 0; var2 < var0.getContainerSize(); var2++) {
            ItemStack var3 = var0.getItem(var2);
            if (!var3.isEmpty() && ItemStack.isSameItemSameComponents(var3, var1)) {
               return true;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   public static void safeEnsureMeleeWeaponEquipped(BoryaEntity var0) {
      if (var0 != null && var0.bag() != null && canBoryaFight()) {
         if (!BoryaTaczCompatHelper.isTaczLoaded()
            || !BoryaTaczCompatHelper.isGun(var0.getMainHandItem())
               && !BoryaTaczCompatHelper.isActivelyShootingGun(var0)
               && !BoryaTaczCompatHelper.hasReadyGunInBagOrHand(var0)) {
            if (hasCloseActiveCombat(var0)) {
               boolean var1 = isHoldingEatingProp(var0);
               if (var1) {
                  LivingEntity var2 = var0.getTarget();
                  if (var2 == null || !var2.isAlive() || var0.distanceToSqr(var2) > 30.25) {
                     return;
                  }
               }

               AddonBoryaState.Data var12 = AddonBoryaState.of(var0);
               boolean var3 = var1 || var12 != null && var12.holdingVisualProp;
               Container var4 = var0.bag();
               ItemStack var5 = var0.getMainHandItem();
               float var6 = scoreMeleeWeapon(var5);
               int var7 = -1;
               float var8 = var6;

               for (int var9 = 0; var9 < var4.getContainerSize(); var9++) {
                  ItemStack var10 = var4.getItem(var9);
                  float var11 = scoreMeleeWeapon(var10);
                  if (var11 > var8) {
                     var8 = var11;
                     var7 = var9;
                  }
               }

               if (var7 >= 0) {
                  ItemStack var13 = var4.getItem(var7).copy();
                  ItemStack var14 = var3 ? ItemStack.EMPTY : var5.copy();
                  if (var12 != null && var12.holdingVisualProp) {
                     var12.holdingVisualProp = false;
                  }

                  if (var1) {
                     EATING_PROP_ACTIVE.remove(var0.getUUID());
                  }

                  int var15 = AddonBoryaState.mainBagLimit(var4);
                  if (var7 >= var15 && !var14.isEmpty() && !var4.canPlaceItem(var7, var14)) {
                     var4.setItem(var7, ItemStack.EMPTY);
                     AddonBoryaState.stowOrDrop(var0, var14);
                  } else {
                     var4.setItem(var7, var14);
                  }

                  var4.setChanged();
                  var0.setItemInHand(InteractionHand.MAIN_HAND, var13);
                  touchNativeEquipCombatTimestamp(var0);
               } else if (var6 > 0.0F) {
                  touchNativeEquipCombatTimestamp(var0);
               }
            }
         }
      }
   }

   private static float scoreMeleeWeapon(ItemStack var0) {
      if (var0 != null && !var0.isEmpty() && canBoryaUseMeleeWeapon(var0)) {
         if (var0.getItem() instanceof SwordItem var5) {
            try {
               Tier var8 = var5.getTier();
               return 10.0F + (var8 != null ? var8.getAttackDamageBonus() : 3.0F);
            } catch (Throwable var3) {
               return 13.0F;
            }
         } else if (var0.getItem() instanceof AxeItem var1) {
            try {
               Tier var7 = var1.getTier();
               return 7.0F + (var7 != null ? var7.getAttackDamageBonus() : 3.0F);
            } catch (Throwable var4) {
               return 10.0F;
            }
         } else if (var0.is(Items.TRIDENT)) {
            return 12.0F;
         } else {
            return var0.is(Items.MACE) ? 11.5F : 0.0F;
         }
      } else {
         return 0.0F;
      }
   }

   public static void safeEquipPickaxeFromBag(BoryaEntity var0) {
      if (var0 != null && var0.bag() != null && canBoryaMineOre()) {
         boolean var1 = isHoldingEatingProp(var0);
         if (!var1) {
            if (!canBoryaUsePickaxe(var0.getMainHandItem())) {
               AddonBoryaState.Data var2 = AddonBoryaState.of(var0);
               boolean var3 = var2 != null && var2.holdingVisualProp;
               Container var4 = var0.bag();
               int var5 = -1;
               float var6 = -1.0F;

               for (int var7 = 0; var7 < var4.getContainerSize(); var7++) {
                  ItemStack var8 = var4.getItem(var7);
                  if (!var8.isEmpty() && var8.getItem() instanceof PickaxeItem var9 && canBoryaUsePickaxe(var8)) {
                     float var16 = 4.0F;

                     try {
                        Tier var11 = var9.getTier();
                        if (var11 != null) {
                           var16 = var11.getSpeed();
                        }
                     } catch (Throwable var12) {
                     }

                     if (var16 > var6) {
                        var6 = var16;
                        var5 = var7;
                     }
                  }
               }

               if (var5 >= 0) {
                  ItemStack var13 = var4.getItem(var5).copy();
                  ItemStack var14 = var3 ? ItemStack.EMPTY : var0.getMainHandItem().copy();
                  if (var2 != null && var2.holdingVisualProp) {
                     var2.holdingVisualProp = false;
                  }

                  int var15 = AddonBoryaState.mainBagLimit(var4);
                  if (var5 >= var15 && !var14.isEmpty() && !var4.canPlaceItem(var5, var14)) {
                     var4.setItem(var5, ItemStack.EMPTY);
                     AddonBoryaState.stowOrDrop(var0, var14);
                  } else {
                     var4.setItem(var5, var14);
                  }

                  var4.setChanged();
                  var0.setItemInHand(InteractionHand.MAIN_HAND, var13);
               }
            }
         }
      }
   }

   public static int safeDepositSurplusToChest(BoryaEntity var0, Container var1) {
      if (var0 != null && var0.bag() != null && var1 != null) {
         Container var2 = var0.bag();
         int var3 = AddonBoryaState.mainBagLimit(var2);
         int var4 = 0;

         for (int var5 = 0; var5 < var3; var5++) {
            ItemStack var6 = var2.getItem(var5);
            if (!var6.isEmpty()
               && !var6.isDamageableItem()
               && !var6.has(DataComponents.FOOD)
               && !var6.is(Items.TORCH)
               && !var6.is(Items.ARROW)
               && !var6.is(Items.TOTEM_OF_UNDYING)) {
               int var7 = var6.getCount();
               ItemStack var8 = safeSmeltInsertIntoInventory(var1, var6.copy());
               int var9 = var7 - var8.getCount();
               if (var9 > 0) {
                  var2.setItem(var5, var8);
                  var4 += var9;
               }
            }
         }

         if (var4 > 0) {
            var2.setChanged();
            var1.setChanged();
         }

         return var4;
      } else {
         return 0;
      }
   }

   public static boolean safeSmeltHasFreeBagSpace(Container var0) {
      if (var0 == null) {
         return false;
      }

      int var1 = AddonBoryaState.mainBagLimit(var0);

      for (int var2 = 0; var2 < var1; var2++) {
         if (var0.getItem(var2).isEmpty()) {
            return true;
         }
      }

      return false;
   }

   public static ItemStack safeSmeltInsertIntoInventory(Container var0, ItemStack var1) {
      if (var0 != null && var1 != null && !var1.isEmpty()) {
         int var2 = AddonBoryaState.mainBagLimit(var0);
         ItemStack var3 = var1.copy();

         for (int var4 = 0; var4 < var2 && !var3.isEmpty(); var4++) {
            ItemStack var5 = var0.getItem(var4);
            if (!var5.isEmpty() && ItemStack.isSameItemSameComponents(var5, var3)) {
               int var6 = Math.min(var5.getMaxStackSize(), var0.getMaxStackSize());
               int var7 = var6 - var5.getCount();
               if (var7 > 0) {
                  int var8 = Math.min(var7, var3.getCount());
                  var5.grow(var8);
                  var3.shrink(var8);
               }
            }
         }

         for (int var9 = 0; var9 < var2 && !var3.isEmpty(); var9++) {
            if (var0.getItem(var9).isEmpty() && var0.canPlaceItem(var9, var3)) {
               int var10 = Math.min(var3.getCount(), Math.min(var3.getMaxStackSize(), var0.getMaxStackSize()));
               var0.setItem(var9, var3.split(var10));
            }
         }

         var0.setChanged();
         return var3;
      } else {
         return var1 == null ? ItemStack.EMPTY : var1;
      }
   }

   public static boolean safeTryCraftCoalBlock(BoryaEntity var0, ServerLevel var1, List<BlockPos> var2) {
      if (var0 != null && var0.bag() != null && var1 != null) {
         Container var3 = var0.bag();
         int var4 = AddonBoryaState.mainBagLimit(var3);
         int var5 = 0;

         for (int var6 = 0; var6 < var4; var6++) {
            ItemStack var7 = var3.getItem(var6);
            if (var7.is(Items.COAL)) {
               var5 += var7.getCount();
            }
         }

         if (var5 < 9) {
            return false;
         }

         int var10 = 9;

         for (int var11 = 0; var11 < var4 && var10 > 0; var11++) {
            ItemStack var8 = var3.getItem(var11);
            if (var8.is(Items.COAL)) {
               int var9 = Math.min(var10, var8.getCount());
               var8.shrink(var9);
               if (var8.isEmpty()) {
                  var3.setItem(var11, ItemStack.EMPTY);
               }

               var10 -= var9;
            }
         }

         ItemStack var12 = new ItemStack(Items.COAL_BLOCK, 1);
         ItemStack var13 = safeSmeltInsertIntoInventory(var3, var12);
         if (!var13.isEmpty()) {
            AddonBoryaState.stowOrDrop(var0, var13);
         }

         var3.setChanged();
         return true;
      } else {
         return false;
      }
   }

   public static boolean isTrappedInSmallPitSafe(ServerLevel var0, BlockPos var1) {
      if (var0 != null && var1 != null && var0.isLoaded(var1)) {
         BlockState var2 = var0.getBlockState(var1);
         if (var2.isAir() || var2.canBeReplaced() && var0.getFluidState(var1).isEmpty()) {
            int var3 = 0;
            Direction[] var4 = new Direction[]{Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST};

            for (Direction var8 : var4) {
               BlockPos var9 = var1.relative(var8);
               if (var0.isLoaded(var9)
                  && !var0.getBlockState(var9).getCollisionShape(var0, var9).isEmpty()
                  && !var0.getBlockState(var9.above()).getCollisionShape(var0, var9.above()).isEmpty()) {
                  var3++;
               }
            }

            return var3 >= 3;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   public static boolean isAboveNetherRoof(ServerLevel var0, BlockPos var1) {
      return var0 != null && var1 != null && Level.NETHER.equals(var0.dimension()) && var1.getY() >= 122;
   }

   public static boolean safeTryCrossDimensionComeHere(ServerLevel var0, ServerPlayer var1, String var2) {
      if (var0 == null || var1 == null || var2 == null) {
         return false;
      } else {
         return !BoryaPortalAndSleepHelper.isFarRecallChatCommand(var2) ? false : BoryaPortalAndSleepHelper.tryHandleFarRecallChat(var0, var1, var2);
      }
   }

   public static BoryaEntity findOwnedNearBorya(ServerLevel var0, Entity var1, double var2) {
      if (var0 != null && var1 != null) {
         if (var1 instanceof ServerPlayer var11) {
            return BoryaMultiplayerHelper.findOwnedBorya(var0, var11, var2);
         } else {
            BoryaEntity var4 = null;
            double var5 = var2 * var2;

            for (BoryaEntity var8 : var0.getEntitiesOfClass(
               BoryaEntity.class, var1.getBoundingBox().inflate(var2), var0x -> var0x != null && var0x.isAlive() && !var0x.погиб()
            )) {
               double var9 = var8.distanceToSqr(var1);
               if (var9 < var5) {
                  var5 = var9;
                  var4 = var8;
               }
            }

            return var4;
         }
      } else {
         return null;
      }
   }

   public static ServerPlayer findOwnedNearestPlayer(ServerLevel var0, BoryaEntity var1, double var2) {
      if (var0 != null && var1 != null) {
         ServerPlayer var4 = null;
         double var5 = var2 * var2;

         for (ServerPlayer var8 : var0.players()) {
            if (var8 != null && var8.isAlive() && !var8.isSpectator() && BoryaMultiplayerHelper.isOwnedByOrUnowned(var1, var8)) {
               double var9 = var8.distanceToSqr(var1);
               if (var9 < var5) {
                  var5 = var9;
                  var4 = var8;
               }
            }
         }

         return var4;
      } else {
         return null;
      }
   }

   public static ServerPlayer findOwnedHungrySurvivalPlayer(ServerLevel var0, BoryaEntity var1, double var2) {
      if (var0 != null && var1 != null) {
         ServerPlayer var4 = null;
         double var5 = var2 * var2;

         for (ServerPlayer var8 : var0.players()) {
            if (var8 != null
               && var8.isAlive()
               && !var8.isSpectator()
               && !var8.isCreative()
               && var8.getFoodData().getFoodLevel() <= 14
               && BoryaMultiplayerHelper.isOwnedByOrUnowned(var1, var8)) {
               double var9 = var8.distanceToSqr(var1);
               if (var9 < var5) {
                  var5 = var9;
                  var4 = var8;
               }
            }
         }

         return var4;
      } else {
         return null;
      }
   }

   public static boolean shouldSkipEntityReactionTick(BoryaEntity var0) {
      return var0 == null || !var0.isAlive() || var0.погиб() || var0.вОбмороке() || var0.isSleeping();
   }

   public static void clearCrystalMiningCrack(BoryaEntity var0, Object var1) {
      if (var0 != null && var1 != null && var0.level() instanceof ServerLevel var2) {
         try {
            Field var7 = var1.getClass().getDeclaredField("miningPos");
            var7.setAccessible(true);
            if (var7.get(var1) instanceof BlockPos var5) {
               var2.destroyBlockProgress(var0.getId(), var5, -1);
            }
         } catch (Throwable var6) {
         }
      }
   }

   public static Container safeFindChestContaining(Level var0, BlockPos var1, int var2, Predicate<ItemStack> var3) {
      BlockPos var4 = safeFindNearestChestPosContaining(var0, var1, var2, var3);
      return var4 != null ? AddonBoryaState.resolveStorageContainer(var0, var4) : null;
   }

   public static BlockPos safeFindNearestChestPosContaining(Level var0, BlockPos var1, int var2, Predicate<ItemStack> var3) {
      if (var0 != null && var1 != null && var3 != null) {
         BlockPos var4 = null;
         double var5 = Double.MAX_VALUE;
         int var7 = var1.getX() - var2 >> 4;
         int var8 = var1.getX() + var2 >> 4;
         int var9 = var1.getZ() - var2 >> 4;
         int var10 = var1.getZ() + var2 >> 4;

         for (int var11 = var7; var11 <= var8; var11++) {
            for (int var12 = var9; var12 <= var10; var12++) {
               LevelChunk var13 = var0 instanceof ServerLevel var14
                  ? var14.getChunkSource().getChunkNow(var11, var12)
                  : (var0.hasChunk(var11, var12) ? var0.getChunk(var11, var12) : null);
               if (var13 != null) {
                  for (BlockEntity var15 : var13.getBlockEntities().values()) {
                     if (var15 instanceof Container) {
                        BlockPos var16 = var15.getBlockPos();
                        if (Math.abs(var16.getX() - var1.getX()) <= var2
                           && Math.abs(var16.getZ() - var1.getZ()) <= var2
                           && Math.abs(var16.getY() - var1.getY()) <= 4
                           && !isChestProtectedLevel(var0, var16)) {
                           Container var17 = AddonBoryaState.resolveStorageContainer(var0, var16);
                           if (var17 != null) {
                              for (int var18 = 0; var18 < var17.getContainerSize(); var18++) {
                                 ItemStack var19 = var17.getItem(var18);
                                 if (!var19.isEmpty() && var3.test(var19)) {
                                    double var20 = var16.distSqr(var1);
                                    if (var20 < var5) {
                                       var5 = var20;
                                       var4 = var16.immutable();
                                    }
                                    break;
                                 }
                              }
                           }
                        }
                     }
                  }
               }
            }
         }

         return var4;
      } else {
         return null;
      }
   }

   public static BlockPos safeFindNearestChestWithSpace(Level var0, BlockPos var1, int var2) {
      if (var0 != null && var1 != null) {
         BlockPos var3 = null;
         double var4 = Double.MAX_VALUE;
         int var6 = var1.getX() - var2 >> 4;
         int var7 = var1.getX() + var2 >> 4;
         int var8 = var1.getZ() - var2 >> 4;
         int var9 = var1.getZ() + var2 >> 4;

         for (int var10 = var6; var10 <= var7; var10++) {
            for (int var11 = var8; var11 <= var9; var11++) {
               LevelChunk var12 = var0 instanceof ServerLevel var13
                  ? var13.getChunkSource().getChunkNow(var10, var11)
                  : (var0.hasChunk(var10, var11) ? var0.getChunk(var10, var11) : null);
               if (var12 != null) {
                  for (BlockEntity var14 : var12.getBlockEntities().values()) {
                     if (var14 instanceof Container) {
                        BlockPos var15 = var14.getBlockPos();
                        if (Math.abs(var15.getX() - var1.getX()) <= var2
                           && Math.abs(var15.getZ() - var1.getZ()) <= var2
                           && Math.abs(var15.getY() - var1.getY()) <= 4
                           && !isChestProtectedLevel(var0, var15)) {
                           Container var16 = AddonBoryaState.resolveStorageContainer(var0, var15);
                           if (var16 != null) {
                              for (int var17 = 0; var17 < var16.getContainerSize(); var17++) {
                                 if (var16.getItem(var17).isEmpty()) {
                                    double var18 = var15.distSqr(var1);
                                    if (var18 < var4) {
                                       var4 = var18;
                                       var3 = var15.immutable();
                                    }
                                    break;
                                 }
                              }
                           }
                        }
                     }
                  }
               }
            }
         }

         return var3;
      } else {
         return null;
      }
   }

   public static int clampAllowedMarkTierSeen(AddonSkillsData var0, AddonBranch var1, int var2) {
      if (var0 != null && var1 != null) {
         AddonSkillsData.BranchState var3 = var0.state(var1);
         if (var3 != null && var3.discovered) {
            int var4 = var3.computedTier(var1);
            return Math.max(0, Math.min(var2, var4));
         } else {
            return 0;
         }
      } else {
         return 0;
      }
   }

   public static void onSkillsResetAll(AddonSkillsData var0) {
      if (var0 != null) {
         var0.creeperPenalties = 0;
      }

      clearStaticMapField(AddonSkillsData.class, "XP_FRAC_CARRY");
      resetFriendXpPacing();
   }

   public static BoryaEntity resolveWheelOwnedBorya(ServerPlayer var0) {
      if (var0 == null) {
         return null;
      }

      BoryaEntity var1 = BoryaMultiplayerHelper.findOwnedBorya(var0.level(), var0, 32.0);
      if (var1 != null) {
         return var1;
      }

      BoryaEntity var2 = Wheel.ближний(var0);
      return var2 != null && !BoryaMultiplayerHelper.isOwnedByOther(var2, var0) ? var2 : null;
   }

   public static boolean canKeepBagOpen(BoryaEntity var0, Player var1) {
      if (var1 != null && !var1.isSpectator() && var0 != null && var0.isAlive()) {
         return var1.level() == var0.level() && !(var1.distanceToSqr(var0) > 64.0) ? BoryaMultiplayerHelper.canOpenBagForPlayer(var1, var0) : false;
      } else {
         return false;
      }
   }

   public static Predicate<BlockPos> filterFollowSpotNoRoof(BoryaEntity var0, Player var1, Predicate<BlockPos> var2) {
      if (var0 != null && var1 != null && var0.level() instanceof ServerLevel var3) {
         BlockPos var7 = var1.blockPosition();
         boolean var5 = !var3.canSeeSky(var7.above());
         int var6 = var7.getY();
         return var5x -> {
            if (var2 != null && !var2.test(var5x)) {
               return false;
            }

            if (var5x == null) {
               return false;
            }

            if (var5) {
               if (var5x.getY() > var6 + 1) {
                  return false;
               }

               if (var5x.getY() > var6 && var3.canSeeSky(var5x)) {
                  return false;
               }
            } else if (var1.onGround() && var5x.getY() > var6 + 2) {
               return false;
            }

            return true;
         };
      } else {
         return var2;
      }
   }

   public static boolean shouldBlockFollowPillar(BoryaEntity var0, Player var1) {
      if (!(var0 != null && var1 != null && var0.level() instanceof ServerLevel var2)) {
         return false;
      } else if (!var2.canSeeSky(var1.blockPosition().above())) {
         return true;
      } else {
         return var1.getY() <= var0.getY() + 2.2 ? true : isNearHouseStructure(var2, var0.blockPosition());
      }
   }

   public static Moves.Body sanitizeBoryaMoveBody(BoryaEntity var0, Moves.Body var1) {
      if (var0 != null && var1 != null && var0.level() instanceof ServerLevel var2) {
         boolean var15 = var1.laying() != null && var1.laying().allowed();
         boolean var4 = var1.digging() != null && var1.digging().allowed();
         if (!var15 && !var4) {
            return var1;
         }

         Task var5 = var0.tasks() != null ? var0.tasks().current() : null;
         String var6 = var5 != null ? var5.getClass().getSimpleName() : "";
         boolean var7 = "Follow".equals(var6);
         boolean var8 = var0.свояШахта() != null && var0.свояШахта().вПоходе();
         boolean var9 = TargetedMineLogic.isNearHome(var0, var0.blockPosition());
         boolean var10 = var9 || isNearHouseStructureCached(var0, var2);
         Moves.Body var11 = var1;
         if (var4 && !var8) {
            boolean var12 = var10;
            if (!var12 && var7) {
               if (var2.canSeeSky(var0.blockPosition().above())) {
                  var12 = true;
               } else {
                  ServerPlayer var13 = findOwnedNearestPlayer(var2, var0, 48.0);
                  if (var13 != null && isNearHouseStructureCachedFor(var13.getUUID(), var13.blockPosition(), var2)) {
                     var12 = true;
                  }
               }
            }

            if (var12) {
               var11 = var11.digging(Moves.Digging.NO);
            }
         }

         if (var15 && (var7 || var10 || Level.END.equals(var2.dimension()))) {
            if (!var10 && !Level.END.equals(var2.dimension())) {
               ServerPlayer var16 = findOwnedNearestPlayer(var2, var0, 48.0);
               if (var16 != null) {
                  boolean var17 = !var2.canSeeSky(var16.blockPosition().above());
                  boolean var14 = var16.getY() <= var0.getY() + 2.2;
                  if (var17 || var14) {
                     var11 = var11.laying(Moves.Laying.NO);
                  }
               }
            } else {
               var11 = var11.laying(Moves.Laying.NO);
            }
         }

         return var11;
      } else {
         return var1;
      }
   }

   private static boolean isNearHouseStructureCached(BoryaEntity var0, ServerLevel var1) {
      return isNearHouseStructureCachedFor(var0.getUUID(), var0.blockPosition(), var1);
   }

   private static boolean isNearHouseStructureCachedFor(UUID var0, BlockPos var1, ServerLevel var2) {
      long var3 = var2.getGameTime();
      long var5 = BlockPos.asLong(var1.getX() >> 1, var1.getY() >> 1, var1.getZ() >> 1);
      long[] var7 = HOUSE_NEAR_CACHE.get(var0);
      if (var7 != null && var3 < var7[0] && var7[1] == var5) {
         return var7[2] != 0L;
      }

      boolean var8 = isNearHouseStructure(var2, var1);
      if (HOUSE_NEAR_CACHE.size() > 64) {
         HOUSE_NEAR_CACHE.clear();
      }

      HOUSE_NEAR_CACHE.put(var0, new long[]{var3 + 60L, var5, var8 ? 1L : 0L});
      return var8;
   }

   private static boolean isBuiltOrArchitecturalState(ServerLevel var0, BlockPos var1, BlockState var2) {
      if (var2 == null || var2.isAir()) {
         return false;
      }

      if (var0 != null && isPlayerPlacedBlock(var0, var1)) {
         return true;
      }

      Block var3 = var2.getBlock();
      Boolean var4 = ARCHITECTURAL_BLOCK_CACHE.get(var3);
      if (var4 != null) {
         return var4;
      }

      boolean var5 = computeArchitecturalBlock(var3, var2);
      ARCHITECTURAL_BLOCK_CACHE.put(var3, var5);
      return var5;
   }

   private static boolean computeArchitecturalBlock(Block var0, BlockState var1) {
      if (var1.is(BlockTags.PLANKS)
         || var1.is(BlockTags.STAIRS)
         || var1.is(BlockTags.SLABS)
         || var1.is(BlockTags.FENCES)
         || var1.is(BlockTags.FENCE_GATES)
         || var1.is(BlockTags.WALLS)
         || var1.is(BlockTags.TRAPDOORS)
         || var1.is(BlockTags.DOORS)
         || var1.is(BlockTags.BEDS)
         || var1.is(BlockTags.WOOL)
         || var1.is(BlockTags.TERRACOTTA)
         || var1.is(BlockTags.STONE_BRICKS)
         || var1.is(BlockTags.IMPERMEABLE)
         || var1.is(BlockTags.CANDLES)
         || var1.is(BlockTags.BANNERS)
         || var1.is(BlockTags.FLOWER_POTS)
         || var1.is(BlockTags.BUTTONS)
         || var1.is(BlockTags.PRESSURE_PLATES)) {
         return true;
      } else if (!(var0 instanceof ChestBlock)
         && !(var0 instanceof BarrelBlock)
         && !(var0 instanceof TransparentBlock)
         && !(var0 instanceof IronBarsBlock)
         && !(var0 instanceof LanternBlock)
         && !(var0 instanceof TorchBlock)
         && !(var0 instanceof CarpetBlock)
         && !(var0 instanceof SignBlock)
         && !(var0 instanceof CampfireBlock)
         && !(var0 instanceof AbstractFurnaceBlock)
         && !(var0 instanceof CraftingTableBlock)
         && !(var0 instanceof BrewingStandBlock)) {
         String var2 = BuiltInRegistries.BLOCK.getKey(var0).getPath();
         return var2.contains("brick")
            || var2.contains("concrete")
            || var2.contains("terracotta")
            || var2.contains("glass")
            || var2.contains("polished_")
            || var2.contains("smooth_")
            || var2.contains("cut_")
            || var2.contains("chiseled_")
            || var2.contains("quartz")
            || var2.contains("copper")
            || var2.contains("prismarine")
            || var2.contains("bookshelf")
            || var2.contains("stripped_")
            || var2.contains("cobblestone")
            || var2.contains("mossy_")
            || var2.contains("purpur")
            || var2.contains("lantern")
            || var2.contains("lamp")
            || var2.contains("redstone")
            || var2.contains("piston")
            || var2.contains("observer")
            || var2.contains("hopper")
            || var2.contains("dispenser")
            || var2.contains("dropper")
            || var2.contains("repeater")
            || var2.contains("comparator")
            || var2.contains("rail")
            || var2.contains("glazed")
            || var2.contains("snow_block")
            || var2.contains("hay_block")
            || var2.contains("bamboo_")
            || var2.contains("crate");
      } else {
         return true;
      }
   }

   private static boolean isNearHouseStructure(ServerLevel var0, BlockPos var1) {
      int var2 = 0;
      MutableBlockPos var3 = new MutableBlockPos();

      for (byte var4 = -3; var4 <= 3; var4 += 2) {
         for (int var5 = 0; var5 <= 2; var5++) {
            for (byte var6 = -3; var6 <= 3; var6 += 2) {
               var3.set(var1.getX() + var4, var1.getY() + var5, var1.getZ() + var6);
               if (var0.isLoaded(var3)) {
                  BlockState var7 = var0.getBlockState(var3);
                  if (!var7.isAir()) {
                     if (var7.is(BlockTags.DOORS)
                        || var7.is(BlockTags.BEDS)
                        || var7.is(Blocks.CRAFTING_TABLE)
                        || var7.is(Blocks.FURNACE)
                        || var7.is(Blocks.BLAST_FURNACE)
                        || var7.is(Blocks.SMOKER)
                        || var7.is(Blocks.BREWING_STAND)
                        || var7.is(Blocks.ENCHANTING_TABLE)
                        || var7.is(Blocks.IRON_BARS)) {
                        return true;
                     }

                     if (isBuiltOrArchitecturalState(var0, var3, var7)) {
                        if (++var2 >= 3) {
                           return true;
                        }
                     }
                  }
               }
            }
         }
      }

      return false;
   }

   public static boolean isProtectedNonHostileMob(BoryaEntity var0, Mob var1) {
      if (var1 == null || !var1.isAlive() || var1.isRemoved() || var1.isInvulnerable()) {
         return true;
      }

      if (var1 instanceof Warden) {
         return true;
      }

      boolean var2 = var1 instanceof ZombieVillager
         || var1 instanceof ZombifiedPiglin
         || var1 instanceof Piglin
         || var1 instanceof EnderMan
         || var1 instanceof Spider
         || var1 instanceof IronGolem
         || var1 instanceof Wolf
         || var1 instanceof Bee
         || var1 instanceof PolarBear
         || var1 instanceof Panda
         || var1 instanceof Llama;
      if (!var2) {
         return false;
      }

      ServerLevel var3 = var1.level() instanceof ServerLevel var5 ? var5 : (var0 != null && var0.level() instanceof ServerLevel var4 ? var4 : null);
      ServerPlayer var11 = var0 != null && var3 != null ? findOwnedNearestPlayer(var3, var0, 32.0) : null;
      boolean var12 = var11 != null
         && var11.getLastHurtMob() == var1
         && var11.tickCount - var11.getLastHurtMobTimestamp() >= 0
         && var11.tickCount - var11.getLastHurtMobTimestamp() <= 100;
      boolean var14 = var0 != null && (var1.getTarget() == var0 || var0.getLastHurtByMob() == var1);
      boolean var7 = var11 != null && (var1.getTarget() == var11 || var11.getLastHurtByMob() == var11);

      try {
         if (var1 instanceof ZombieVillager var18) {
            if (!var18.isConverting() && !var18.hasCustomName() && !var18.isPassenger()) {
               if (var3 != null && isNearIglooOrCuringStationCached(var3, var18)) {
                  return true;
               }

               boolean var20 = var0 != null && var0.getLastHurtByMob() == var18 && var0.tickCount - var0.getLastHurtByMobTimestamp() <= 60
                  || var11 != null && var11.getLastHurtByMob() == var18 && var11.tickCount - var11.getLastHurtByMobTimestamp() <= 60;
               return !var12 && !var20;
            }

            return true;
         }

         if (var1 instanceof ZombifiedPiglin var17) {
            boolean var19 = var17.isAngry() && (var14 || var7) || var12;
            return !var19;
         }

         if (var1 instanceof Piglin) {
            boolean var16 = var14 || var7 || var12;
            return !var16;
         }

         if (var1 instanceof EnderMan var15) {
            boolean var9 = var15.isCreepy() || var15.isAngry() || var14 || var7 || var12;
            return !var9;
         }

         if (var1 instanceof Spider var8 && var8.getLightLevelDependentMagicValue() >= 0.5F) {
            return !var14 && !var7 && !var12;
         }

         if (var1 instanceof IronGolem
            || var1 instanceof Wolf
            || var1 instanceof Bee
            || var1 instanceof PolarBear
            || var1 instanceof Panda
            || var1 instanceof Llama) {
            return !var14 && (var11 == null || var11.getLastHurtByMob() != var1 || var11.tickCount - var11.getLastHurtByMobTimestamp() > 60);
         }
      } catch (Throwable var10) {
      }

      return false;
   }

   public static boolean isUnsafeDimensionCombatTarget(BoryaEntity var0, Mob var1) {
      if (!(var0 != null && var1 != null && var0.level() instanceof ServerLevel var2)) {
         return false;
      }

      if (!var1.isInLava() && !var2.getFluidState(var1.blockPosition()).is(FluidTags.LAVA)) {
         if (Level.END.equals(var2.dimension())) {
            if (isOverEndVoid(var2, var1.blockPosition())) {
               return true;
            }

            double var6 = var0.distanceToSqr(var1);
            if (var6 > 9.0) {
               BlockPos var5 = BlockPos.containing(
                  (var0.getX() + var1.getX()) * 0.5,
                  Math.min(var0.getY(), var1.getY()),
                  (var0.getZ() + var1.getZ()) * 0.5
               );
               if (isOverEndVoid(var2, var5)) {
                  return true;
               }
            }
         }

         return false;
      } else {
         return true;
      }
   }

   public static boolean isOverEndVoid(ServerLevel var0, BlockPos var1) {
      if (var0 != null && var1 != null && Level.END.equals(var0.dimension())) {
         MutableBlockPos var2 = new MutableBlockPos();
         int var3 = Math.max(var0.getMinY(), var1.getY() - 8);

         for (int var4 = var1.getY(); var4 >= var3; var4--) {
            var2.set(var1.getX(), var4, var1.getZ());
            if (!var0.isLoaded(var2)) {
               return false;
            }

            if (!var0.getBlockState(var2).getCollisionShape(var0, var2).isEmpty()) {
               return false;
            }
         }

         return true;
      } else {
         return false;
      }
   }

   private static boolean isNearIglooOrCuringStationCached(ServerLevel var0, ZombieVillager var1) {
      long var2 = var0.getGameTime();
      UUID var4 = var1.getUUID();
      long[] var5 = IGLOO_CURING_CACHE.get(var4);
      if (var5 != null && var2 < var5[0]) {
         return var5[1] != 0L;
      }

      boolean var6 = isNearIglooOrCuringStation(var0, var1.blockPosition());
      if (IGLOO_CURING_CACHE.size() > 64) {
         IGLOO_CURING_CACHE.clear();
      }

      IGLOO_CURING_CACHE.put(var4, new long[]{var2 + 100L, var6 ? 1L : 0L});
      return var6;
   }

   private static boolean isNearIglooOrCuringStation(ServerLevel var0, BlockPos var1) {
      MutableBlockPos var2 = new MutableBlockPos();

      for (int var3 = -3; var3 <= 3; var3++) {
         for (int var4 = -1; var4 <= 2; var4++) {
            for (int var5 = -3; var5 <= 3; var5++) {
               var2.set(var1.getX() + var3, var1.getY() + var4, var1.getZ() + var5);
               if (var0.isLoaded(var2)) {
                  BlockState var6 = var0.getBlockState(var2);
                  if (var6.is(Blocks.IRON_BARS)
                     || var6.is(Blocks.BREWING_STAND)
                     || var6.is(Blocks.CAULDRON)
                     || var6.is(Blocks.WATER_CAULDRON)
                     || var6.is(Blocks.SNOW_BLOCK)) {
                     return true;
                  }
               }
            }
         }
      }

      return false;
   }

   public static void tickCliffEdgeSafety(BoryaEntity var0, ServerLevel var1) {
      if (var0 != null
         && var1 != null
         && var0.isAlive()
         && !var0.погиб()
         && !var0.вОбмороке()
         && !var0.isPassenger()
         && !var0.isSleeping()
         && !ElytraFlightHelper.isFlying(var0)) {
         if (PENDING_MLG_PICKUP_POS.isEmpty() && var0.onGround()) {
            Vec3 var2 = var0.getDeltaMovement();
            if (var2.x * var2.x + var2.z * var2.z <= 4.0E-4) {
               return;
            }
         }

         UUID var33 = var0.getUUID();
         long var3 = var1.getGameTime();
         BlockPos var5 = PENDING_MLG_PICKUP_POS.get(var33);
         if (var5 != null && var3 >= PENDING_MLG_PICKUP_TICK.getOrDefault(var33, 0L)) {
            PENDING_MLG_PICKUP_POS.remove(var33);
            PENDING_MLG_PICKUP_TICK.remove(var33);
            if (var1.isLoaded(var5) && var1.getBlockState(var5).is(Blocks.WATER)) {
               var1.setBlock(var5, Blocks.AIR.defaultBlockState(), 3);
               var1.playSound(null, var5, SoundEvents.BUCKET_FILL, SoundSource.PLAYERS, 0.7F, 1.0F);
               restoreMlgWaterBucket(var0);
            }
         }

         if (!var0.isInWater() && !var0.isInLava() && !var0.onClimbable()) {
            if (var0.onGround()) {
               if (!BoryaFollowHelper.isParkourHopActive(var0, var3)) {
                  if (!(var0.getMainHandItem().getItem() instanceof BlockItem)) {
                     Vec3 var34 = var0.getDeltaMovement();
                     double var35 = var34.x;
                     double var36 = var34.z;
                     double var11 = var35 * var35 + var36 * var36;
                     if (var11 > 4.0E-4) {
                        double var13 = Math.sqrt(var11);
                        double var15 = var35 / var13;
                        double var17 = var36 / var13;
                        BlockPos var19 = var0.blockPosition();
                        boolean var20 = var1.isLoaded(var19.below())
                           && !var1.getBlockState(var19.below()).getCollisionShape(var1, var19.below()).isEmpty();
                        if (var20) {
                           int var21 = var19.getY();
                           int var22 = Mth.floor(var0.getX() + var15 * 0.85);
                           int var23 = Mth.floor(var0.getZ() + var17 * 0.85);
                           int var24 = Mth.floor(var0.getX() + var15 * 1.35);
                           int var25 = Mth.floor(var0.getZ() + var17 * 1.35);
                           boolean var26 = var22 == var19.getX() && var23 == var19.getZ();
                           boolean var27 = var24 == var19.getX() && var25 == var19.getZ();
                           boolean var28 = !var26 && isDangerousDropColumn(var1, var22, var21, var23)
                              || !var27 && isDangerousDropColumn(var1, var24, var21, var25);
                           if (var28 && !hasParkourLandingAhead(var1, var0.getX(), var21, var0.getZ(), var15, var17)) {
                              double var29 = (var19.getX() + 0.5 - var0.getX()) * 0.35;
                              double var31 = (var19.getZ() + 0.5 - var0.getZ()) * 0.35;
                              var0.setDeltaMovement(var29, Math.min(var34.y, 0.0), var31);
                              var0.hurtMarked = true;
                              var0.getNavigation().stop();
                              return;
                           }
                        }
                     }
                  }
               }
            } else {
               if (var0.fallDistance >= 5.5F && var0.getDeltaMovement().y < -0.35) {
                  BlockPos var6 = var0.blockPosition();
                  boolean var7 = false;

                  for (int var8 = 1; var8 <= 3; var8++) {
                     BlockPos var9 = var6.below(var8);
                     if (!var1.isLoaded(var9)) {
                        break;
                     }

                     if (var1.getFluidState(var9).is(FluidTags.WATER)) {
                        return;
                     }

                     if (!var1.getBlockState(var9).getCollisionShape(var1, var9).isEmpty()) {
                        var7 = true;
                        break;
                     }
                  }

                  if (var7) {
                     if (!Level.NETHER.equals(var1.dimension())
                        && var1.isLoaded(var6)
                        && var1.getBlockState(var6).isAir()
                        && consumeMlgWaterBucket(var0)) {
                        var1.setBlock(var6, Blocks.WATER.defaultBlockState(), 3);
                        var1.playSound(null, var6, SoundEvents.BUCKET_EMPTY, SoundSource.PLAYERS, 0.85F, 1.05F);
                        var0.fallDistance = 0.0F;
                        PENDING_MLG_PICKUP_POS.put(var33, var6.immutable());
                        PENDING_MLG_PICKUP_TICK.put(var33, var3 + 10L);
                        return;
                     }

                     if (var0.fallDistance > 5.0F) {
                        var0.fallDistance = 5.0F;
                     }
                  }
               }
            }
         }
      }
   }

   private static boolean hasParkourLandingAhead(ServerLevel var0, double var1, int var3, double var4, double var6, double var8) {
      MutableBlockPos var10 = new MutableBlockPos();

      for (int var11 = 2; var11 <= 4; var11++) {
         int var12 = Mth.floor(var1 + var6 * var11);
         int var13 = Mth.floor(var4 + var8 * var11);

         for (int var14 = 1; var14 >= -1; var14--) {
            int var15 = var3 + var14;
            var10.set(var12, var15 - 1, var13);
            if (var0.isLoaded(var10)
               && !var0.getFluidState(var10).is(FluidTags.LAVA)
               && !var0.getBlockState(var10).getCollisionShape(var0, var10).isEmpty()) {
               var10.set(var12, var15, var13);
               if (var0.getBlockState(var10).getCollisionShape(var0, var10).isEmpty() && var0.getFluidState(var10).isEmpty()) {
                  var10.set(var12, var15 + 1, var13);
                  if (var0.getBlockState(var10).getCollisionShape(var0, var10).isEmpty()) {
                     return true;
                  }
               }
            }
         }
      }

      return false;
   }

   private static boolean isDangerousDropColumn(ServerLevel var0, int var1, int var2, int var3) {
      MutableBlockPos var4 = new MutableBlockPos();
      var4.set(var1, var2, var3);
      if (!var0.isLoaded(var4)) {
         return false;
      }

      if (!var0.getBlockState(var4).getCollisionShape(var0, var4).isEmpty()) {
         return false;
      }

      if (var0.getFluidState(var4).is(FluidTags.LAVA)) {
         return true;
      }

      for (int var5 = 1; var5 <= 7; var5++) {
         var4.set(var1, var2 - var5, var3);
         if (!var0.isLoaded(var4)) {
            return false;
         }

         if (var0.getFluidState(var4).is(FluidTags.LAVA)) {
            return true;
         }

         if (var0.getFluidState(var4).is(FluidTags.WATER)) {
            return false;
         }

         if (!var0.getBlockState(var4).getCollisionShape(var0, var4).isEmpty()) {
            return var5 >= 7;
         }
      }

      return true;
   }

   private static boolean consumeMlgWaterBucket(BoryaEntity var0) {
      if (var0.bag() == null) {
         return false;
      }

      Container var1 = var0.bag();

      for (int var2 = 0; var2 < var1.getContainerSize(); var2++) {
         ItemStack var3 = var1.getItem(var2);
         if (!var3.isEmpty() && var3.is(Items.WATER_BUCKET)) {
            var1.setItem(var2, new ItemStack(Items.BUCKET));
            var1.setChanged();
            return true;
         }
      }

      return false;
   }

   private static void restoreMlgWaterBucket(BoryaEntity var0) {
      if (var0.bag() != null) {
         Container var1 = var0.bag();

         for (int var2 = 0; var2 < var1.getContainerSize(); var2++) {
            ItemStack var3 = var1.getItem(var2);
            if (!var3.isEmpty() && var3.is(Items.BUCKET)) {
               if (var3.getCount() == 1) {
                  var1.setItem(var2, new ItemStack(Items.WATER_BUCKET));
               } else {
                  var3.shrink(1);
                  var0.stow(new ItemStack(Items.WATER_BUCKET));
               }

               var1.setChanged();
               return;
            }
         }
      }
   }

   public static boolean shouldAllowIntentionalWaterCrossing(BoryaEntity var0) {
      if (var0 != null && var0.isAlive() && var0.isInWater() && !var0.погиб() && !var0.вОбмороке()) {
         if (var0.getAirSupply() < 120) {
            return false;
         }

         if (!var0.вПутиДомой() && !AddonBoryaState.isOrderActive(var0, AddonBoryaState.Order.FISH)) {
            if (BoryaFollowHelper.isFollowingPlayer(var0) && var0.level() instanceof ServerLevel var1) {
               ServerPlayer var3 = findOwnedNearestPlayer(var1, var0, 64.0);
               if (var3 != null && var3.isInWater()) {
                  return true;
               }

               if (BoryaFollowHelper.isIntentionalSwimActive(var0, var1.getGameTime()) && var3 != null && var3.distanceToSqr(var0) > 25.0) {
                  return true;
               }
            }

            return false;
         } else {
            return true;
         }
      } else {
         return false;
      }
   }

   public static void markGiftSpoken(BoryaEntity var0, long var1) {
      if (var0 != null) {
         LAST_GIFT_SPEAK_TICK.put(var0.getUUID(), var1);
      }
   }

   public static boolean wasGiftSpokenRecently(BoryaEntity var0, long var1, long var3) {
      if (var0 == null) {
         return false;
      }

      long var5 = LAST_GIFT_SPEAK_TICK.getOrDefault(var0.getUUID(), -9999L);
      return var1 - var5 < var3;
   }

   public static void onGiftGivenFallback(BoryaEntity var0, ServerLevel var1, Player var2, ItemStack var3, String var4) {
      if (var0 != null && var1 != null && var3 != null && !var3.isEmpty()) {
         if (var0.isAlive() && !var0.погиб() && !var0.вОбмороке() && !var0.isSleeping()) {
            long var5 = var1.getGameTime();
            long var7 = LAST_GIFT_SPEAK_TICK.getOrDefault(var0.getUUID(), -9999L);
            boolean var9 = false;

            try {
               if (var0.bubble() != null) {
                  var9 = var0.bubble().говорит();
               }
            } catch (Throwable var17) {
            }

            if (var5 - var7 >= 90L && (!var9 || !"QUIET".equals(var4))) {
               if (var2 != null) {
                  try {
                     if (var0.eyes() != null) {
                        var0.eyes().смотреть(var2.getEyePosition(), false);
                     }
                  } catch (Throwable var16) {
                  }
               }

               boolean var10 = var3.has(DataComponents.FOOD);
               boolean var11 = var3.is(Items.DIAMOND)
                  || var3.is(Items.EMERALD)
                  || var3.is(Items.GOLD_INGOT)
                  || var3.is(Items.NETHERITE_INGOT)
                  || var3.is(Items.ENCHANTED_GOLDEN_APPLE)
                  || var3.is(Items.GOLDEN_APPLE)
                  || var3.is(Items.TOTEM_OF_UNDYING);
               if (!var10 && !var11) {
                  var1.playSound(null, var0.blockPosition(), SoundEvents.CAT_AMBIENT, SoundSource.NEUTRAL, 0.35F, 1.18F);
               } else {
                  var1.sendParticles(ParticleTypes.HEART, var0.getX(), var0.getY() + 1.55, var0.getZ(), 3, 0.25, 0.18, 0.25, 0.02);
                  var1.playSound(null, var0.blockPosition(), SoundEvents.CAT_PURR, SoundSource.NEUTRAL, 0.45F, 1.08F);
               }

               if (var5 - var7 >= 90L) {
                  LAST_GIFT_SPEAK_TICK.put(var0.getUUID(), var5);
                  String var12;
                  String[] var13;
                  if (var10) {
                     var12 = "gift_food";
                     var13 = new String[]{
                        "О, вкусняшка! Спасибо, припрячу в мешок!",
                        "Ммм, пахнет аппетитно! Спасибо, напарник!",
                        "Ура, еда! Как раз пригодится в дороге!",
                        "Спасибо за перекус, ты лучший!",
                        "О, ням-ням! Аккуратно положу в мешок!"
                     };
                  } else if (var11) {
                     var12 = "gift_valuable";
                     var13 = new String[]{
                        "Ого, вот это сокровище! Буду беречь как зеницу ока!",
                        "Ничего себе подарок! Спасибо, спрятал поглубже в мешок!",
                        "Блестит-то как! Спасибо огромное, друг!",
                        "Вау, доверяешь мне такое добро? Не подведу!"
                     };
                  } else if (var3.getItem() instanceof TieredItem
                     || var3.getItem() instanceof BowItem
                     || var3.getItem() instanceof CrossbowItem
                     || var3.getItem() instanceof ShieldItem) {
                     var12 = "gift_tool";
                     var13 = new String[]{
                        "О, отличная штука! В деле точно пригодится!",
                        "Спасибо за снарягу! Сразу стало спокойнее!",
                        "Хороший инструмент, спасибо! Убрал к себе в мешок.",
                        "Круто, теперь я ещё полезнее буду! Спасибо!"
                     };
                  } else if (var3.getItem() instanceof ArmorItem) {
                     var12 = "gift_armor";
                     var13 = new String[]{
                        "О, броня! Спасибо, теперь криперы не страшны!",
                        "Круто, спасибо за защиту! Примерю с удовольствием!",
                        "Заботишься обо мне? Приятно, спасибо!"
                     };
                  } else if (var3.is(Items.TORCH) || var3.is(Items.SOUL_TORCH)) {
                     var12 = "gift_torch";
                     var13 = new String[]{
                        "Факелы всегда нужны! Спасибо, в пещере пригодятся!",
                        "О, светлячки для шахты! Забрал в мешок, спасибо!",
                        "Спасибо за факелы — теперь в темноте не потеряемся!"
                     };
                  } else if (var3.is(ItemTags.FLOWERS)) {
                     var12 = "gift_flower";
                     var13 = new String[]{
                        "Ой, цветочек? Как мило, спасибо!", "Красивый какой! Прямо настроение поднялось, спасибо!", "Мрр, подарок от души! Сохраню его у себя!"
                     };
                  } else {
                     var12 = "gift_generic";
                     String var14 = var3.getHoverName().getString();
                     var13 = new String[]{
                        "О, спасибо! Приберу «" + var14 + "» к себе в мешок!",
                        "Взял, спасибо! Если понадобится — только скажи!",
                        "Ого, мне? Спасибо, аккуратно сложил в мешок!",
                        "Поймал! Пригодится в хозяйстве, спасибо!",
                        "Спасибо, друг! У меня в мешке всё в сохранности будет!"
                     };
                  }

                  int var18 = LAST_GIFT_LINE_IDX.getOrDefault(var12, -1);
                  int var15 = var1.getRandom().nextInt(var13.length);
                  if (var13.length > 1 && var15 == var18) {
                     var15 = (var15 + 1) % var13.length;
                  }

                  LAST_GIFT_LINE_IDX.put(var12, var15);
                  AddonSpeech.speakExact(var0, var13[var15], "радость", 9, null, var2 != null ? var2.getEyePosition() : null);
               }
            }
         }
      }
   }

   public static boolean isAutoTeleportDisabled(BoryaEntity var0, Player var1) {
      BoryaMultiplayerData var2 = BoryaMultiplayerData.getActive();
      if (var2 == null && var0 != null && var0.level() instanceof ServerLevel var3) {
         var2 = BoryaMultiplayerData.get(var3.getServer());
      }

      if (var2 == null && var1 instanceof ServerPlayer var6) {
         var2 = BoryaMultiplayerData.get(var6.server);
      }

      if (var2 == null) {
         return false;
      }

      if (var1 != null && var2.isNoTeleport(var1.getUUID())) {
         return true;
      }

      if (var0 != null) {
         UUID var7 = BoryaMultiplayerHelper.getOwnerUuid(var0);
         if (var7 != null && var2.isNoTeleport(var7)) {
            return true;
         }

         if (var7 == null && var0.level() instanceof ServerLevel var8 && var8.getServer() != null) {
            List var9 = var8.getServer().method_3760().getPlayers();
            if (var9.size() == 1 && var2.isNoTeleport(((ServerPlayer)var9.get(0)).getUUID())) {
               return true;
            }
         }
      }

      return false;
   }

   public static boolean handleCustomPingAction(ServerPlayer var0, int var1, BlockPos var2, String var3) {
      if (var0 == null || var3 == null) {
         return false;
      }

      if (!"toggle_chest_lock".equals(var3)) {
         return false;
      }

      if (var1 == 0 && var2 != null) {
         ServerLevel var4 = var0.level();
         if (var4 != null && var4.isLoaded(var2)) {
            BlockState var5 = var4.getBlockState(var2);
            BlockEntity var6 = var4.getBlockEntity(var2);
            String var7 = BuiltInRegistries.BLOCK.getKey(var5.getBlock()).getPath();
            boolean var8 = var6 instanceof Container || var7.contains("chest") || var7.equals("barrel") || var7.contains("shulker_box");
            if (!var8) {
               return true;
            }

            BoryaMultiplayerData var9 = BoryaMultiplayerData.get(var4.getServer());
            if (var9 == null) {
               return true;
            }

            List var10 = BoryaSmartChestHelper.getChestBlockPositions(var4, var2);
            if (var10.isEmpty()) {
               var10 = List.of(var2.immutable());
            }

            boolean var11 = false;

            for (BlockPos var13 : var10) {
               if (var9.isChestLocked(var4, var13)) {
                  var11 = true;
                  break;
               }
            }

            if (var11) {
               for (BlockPos var18 : var10) {
                  var9.unlockChest(var4, var18);
               }

               var4.playSound(null, var2, SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.BLOCKS, 0.65F, 1.25F);
               var4.sendParticles(
                  ParticleTypes.HAPPY_VILLAGER, var2.getX() + 0.5, var2.getY() + 1.05, var2.getZ() + 0.5, 8, 0.35, 0.2, 0.35, 0.02
               );
               var0.displayClientMessage(Component.literal("§aСундук снова открыт для Бори"), true);
            } else {
               for (BlockPos var19 : var10) {
                  var9.lockChest(var4, var19);
               }

               var4.playSound(null, var2, SoundEvents.CHEST_LOCKED, SoundSource.BLOCKS, 0.75F, 1.05F);
               var4.sendParticles(
                  ParticleTypes.SMOKE, var2.getX() + 0.5, var2.getY() + 1.05, var2.getZ() + 0.5, 10, 0.3, 0.2, 0.3, 0.02
               );
               var0.displayClientMessage(Component.literal("§cСундук закрыт для Бори — он не будет в него лазить"), true);

               for (BoryaEntity var20 : var4.getEntitiesOfClass(BoryaEntity.class, var0.getBoundingBox().inflate(32.0), var0x -> var0x != null && var0x.isAlive())) {
                  if (BoryaSmartChestHelper.isActive(var20)) {
                     BoryaSmartChestHelper.cancel(var20);
                  }

                  if (BoryaSmeltHelper.isSmeltingActive(var20)) {
                     BoryaSmeltHelper.cancelSmelt(var20);
                  }

                  if (AddonBoryaState.isOrderActive(var20, AddonBoryaState.Order.SORT_CHESTS)) {
                     AddonBoryaState.stopOrder(var20);
                  }
               }
            }

            BoryaPetNetwork.broadcastLockedChests(var4);
            BoryaEntity var17 = BoryaMultiplayerHelper.findOwnedBorya(var4, var0, 24.0);
            if (var17 != null && !BoryaCombatHelper.isUnavailable(var17) && !var17.isSleeping()) {
               AddonSpeech.speakExact(
                  var17,
                  var11 ? "Хорошо, снова могу пользоваться этим сундуком!" : "Понял, этот сундук теперь только твой, в него не полезу!",
                  "спокойно",
                  var11 ? 9 : 4,
                  null,
                  var0.getEyePosition()
               );
            }

            return true;
         } else {
            return true;
         }
      } else {
         return true;
      }
   }

   public static boolean canPhysicallyEnterBed(BoryaEntity var0, ServerLevel var1, BlockPos var2) {
      if (var0 != null && var1 != null && var2 != null && var1.isLoaded(var2)) {
         BlockState var3 = var1.getBlockState(var2);
         if (!(var3.getBlock() instanceof BedBlock)) {
            return false;
         }

         BlockPos var4 = resolvePairedMultiBlock(var1, var2);
         return hasPhysicalAccessToBedFromPoint(var1, var0.getX(), var0.getY(), var0.getZ(), var2, var2, var4, var0)
            ? true
            : var4 != null && hasPhysicalAccessToBedFromPoint(var1, var0.getX(), var0.getY(), var0.getZ(), var4, var2, var4, var0);
      } else {
         return false;
      }
   }

   private static boolean hasPhysicalAccessToBedFromPoint(
      ServerLevel var0, double var1, double var3, double var5, BlockPos var7, BlockPos var8, BlockPos var9, Entity var10
   ) {
      if (var7 != null && var0.isLoaded(var7)) {
         double var11 = var7.getX() + 0.5;
         double var13 = var7.getZ() + 0.5;
         double var15 = var1 - var11;
         double var17 = var5 - var13;
         double var19 = Math.abs(var3 - var7.getY());
         if (!(var15 * var15 + var17 * var17 > 9.9225) && !(var19 > 1.75)) {
            int var21 = (int)Math.floor(var1);
            int var22 = (int)Math.floor(var5);
            if (Math.abs(var21 - var7.getX()) <= 3 && Math.abs(var22 - var7.getZ()) <= 3) {
               if (Math.abs(var21 - var7.getX()) == 1 && Math.abs(var22 - var7.getZ()) == 1) {
                  BlockPos var23 = new BlockPos(var21, var7.getY(), var7.getZ());
                  BlockPos var24 = new BlockPos(var7.getX(), var7.getY(), var22);
                  boolean var25 = isPassableForBedStep(var0, var23, var8, var9);
                  boolean var26 = isPassableForBedStep(var0, var24, var8, var9);
                  if (!var25 && !var26) {
                     return false;
                  }
               }

               Vec3 var29 = new Vec3(var1, var3 + 0.6, var5);
               Vec3 var30 = new Vec3(var11, var7.getY() + 0.55, var13);
               Vec3 var31 = new Vec3(var1, var3 + 1.15, var5);
               Vec3 var32 = new Vec3(var11, var7.getY() + 0.7, var13);
               boolean var27 = rayHitsBedOnly(var0, var29, var30, var8, var9, var10);
               boolean var28 = rayHitsBedOnly(var0, var31, var32, var8, var9, var10);
               return var27 && var28 ? true : var28 && !rayHitsSolidWallBlock(var0, var29, var30, var8, var9, var10);
            } else {
               return false;
            }
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   private static boolean rayHitsSolidWallBlock(ServerLevel var0, Vec3 var1, Vec3 var2, BlockPos var3, BlockPos var4, Entity var5) {
      if (var1.distanceToSqr(var2) < 0.04) {
         return false;
      } else {
         BlockHitResult var6 = var0.clip(new ClipContext(var1, var2, Block.COLLIDER, Fluid.NONE, var5));
         if (var6.getType() == Type.MISS) {
            return false;
         } else {
            BlockPos var7 = var6.getBlockPos();
            if (!var7.equals(var3) && (var4 == null || !var7.equals(var4)) && !isNonBlockingForBedAccess(var0, var7, var3, var4)) {
               BlockState var8 = var0.getBlockState(var7);
               return var8.isCollisionShapeFullBlock(var0, var7)
                  || var8.getBlock() instanceof DoorBlock
                  || var8.getBlock() instanceof FenceBlock
                  || var8.getBlock() instanceof FenceGateBlock
                  || var8.getBlock() instanceof WallBlock;
            } else {
               return false;
            }
         }
      }
   }

   private static boolean isNonBlockingForBedAccess(ServerLevel var0, BlockPos var1, BlockPos var2, BlockPos var3) {
      if (var1 != null && var0.isLoaded(var1)) {
         if (!var1.equals(var2) && (var3 == null || !var1.equals(var3))) {
            BlockState var4 = var0.getBlockState(var1);
            if (!var4.isAir() && !var4.getCollisionShape(var0, var1).isEmpty()) {
               Block var5 = var4.getBlock();
               return var5 instanceof BedBlock
                  || var5 instanceof CarpetBlock
                  || var5 instanceof TrapDoorBlock
                  || var5 instanceof BasePressurePlateBlock
                  || var5 instanceof SlabBlock
                  || var5 instanceof StairBlock
                  || var5 instanceof ChestBlock
                  || var5 instanceof BarrelBlock
                  || var5 instanceof LanternBlock
                  || var5 instanceof TorchBlock
                  || var5 instanceof SignBlock
                  || var5 instanceof SnowLayerBlock
                  || var5 instanceof FlowerPotBlock
                  || var5 instanceof CraftingTableBlock
                  || var5 instanceof DoorBlock && Boolean.TRUE.equals(var4.getValue(DoorBlock.OPEN))
                  || var5 instanceof FenceGateBlock && Boolean.TRUE.equals(var4.getValue(FenceGateBlock.OPEN));
            } else {
               return true;
            }
         } else {
            return true;
         }
      } else {
         return false;
      }
   }

   public static boolean canReachBedCloseFallback(BoryaEntity var0, ServerLevel var1, BlockPos var2) {
      if (var0 != null && var1 != null && var2 != null && var1.isLoaded(var2)) {
         if (Math.abs(var0.getY() - var2.getY()) > 1.75) {
            return false;
         }

         BlockPos var3 = resolvePairedMultiBlock(var1, var2);
         Vec3 var4 = Vec3.atCenterOf(var2);
         Vec3 var5 = var3 != null ? Vec3.atCenterOf(var3) : null;
         double var6 = var0.position().distanceToSqr(var4);
         double var8 = var5 != null ? var0.position().distanceToSqr(var5) : Double.MAX_VALUE;
         if (Math.min(var6, var8) > 10.24) {
            return false;
         }

         Vec3 var10 = new Vec3(var0.getX(), var0.getY() + 1.25, var0.getZ());
         return var6 <= 10.24 && !rayHitsSolidWallBlock(var1, var10, var4.add(0.0, 0.25, 0.0), var2, var3, var0)
            ? true
            : var5 != null && var8 <= 10.24 && !rayHitsSolidWallBlock(var1, var10, var5.add(0.0, 0.25, 0.0), var2, var3, var0);
      } else {
         return false;
      }
   }

   public static boolean isPeacefulNeutralMob(LivingEntity var0) {
      if (var0 == null) {
         return false;
      } else if (var0 instanceof ZombifiedPiglin var3) {
         return !var3.isAngry() && var3.getTarget() == null && var3.getLastHurtByMob() == null;
      } else if (var0 instanceof EnderMan var2) {
         return !var2.isCreepy() && var2.getTarget() == null && var2.getLastHurtByMob() == null;
      } else {
         return !(var0 instanceof Piglin var1) ? false : var1.getTarget() == null && var1.getLastHurtByMob() == null && !var1.isAggressive();
      }
   }

   private static void grantLegacyMaxMineTorchPointIfNeeded() {
      try {
         if (MineProgress.уровень() != 10 || MineProgress.очки() > 0) {
            return;
         }

         String[] var0 = new String[]{"к2", "к3", "к4", "к5", "удача1", "удача2", "удача3", "сам", "находки", "факел"};
         int var1 = 0;

         for (String var5 : var0) {
            if (MineProgress.взят(var5)) {
               var1++;
            }
         }

         if (var1 >= 9 && var1 < var0.length) {
            MineProgress.плюсУровень();
         }
      } catch (Throwable var6) {
      }
   }

   private static boolean isPassableForBedStep(ServerLevel var0, BlockPos var1, BlockPos var2, BlockPos var3) {
      if (!var0.isLoaded(var1)) {
         return false;
      } else {
         return !var1.equals(var2) && (var3 == null || !var1.equals(var3))
            ? isNonBlockingForBedAccess(var0, var1, var2, var3) && isNonBlockingForBedAccess(var0, var1.above(), var2, var3)
            : true;
      }
   }

   private static boolean rayHitsBedOnly(ServerLevel var0, Vec3 var1, Vec3 var2, BlockPos var3, BlockPos var4, Entity var5) {
      if (var1.distanceToSqr(var2) < 0.04) {
         return true;
      }

      BlockHitResult var6 = var0.clip(new ClipContext(var1, var2, Block.COLLIDER, Fluid.NONE, var5));
      if (var6.getType() == Type.MISS) {
         return true;
      }

      BlockPos var7 = var6.getBlockPos();
      if (!var7.equals(var3) && (var4 == null || !var7.equals(var4))) {
         if (!isNonBlockingForBedAccess(var0, var7, var3, var4)) {
            return false;
         }

         Vec3 var8 = var6.getLocation().add(var2.subtract(var1).normalize().scale(0.35));
         if (var8.distanceToSqr(var2) < 0.09) {
            return true;
         }

         BlockHitResult var9 = var0.clip(new ClipContext(var8, var2, Block.COLLIDER, Fluid.NONE, var5));
         if (var9.getType() == Type.MISS) {
            return true;
         }

         BlockPos var10 = var9.getBlockPos();
         return var10.equals(var3) || var4 != null && var10.equals(var4) || isNonBlockingForBedAccess(var0, var10, var3, var4);
      } else {
         return true;
      }
   }

   public static void navigateToBedCleanly(BoryaEntity var0, ServerLevel var1, BlockPos var2, double var3) {
      if (var0 != null && var1 != null && var2 != null) {
         safeTryOpenNearbyDoorOrGate(var0, var1);
         Vec3 var5 = findBestStandableBedSpot(var0, var1, var2);
         if (var5 != null) {
            BlockPos var6 = BlockPos.containing(var5);
            double var7 = var0.distanceToSqr(var5.x, var5.y, var5.z);
            if (var7 <= 16.0) {
               Path var9 = null;

               try {
                  var9 = var0.getNavigation().createPath(var6, 0);
               } catch (Throwable var11) {
               }

               if (var9 != null && var9.canReach()) {
                  var0.stop();
                  var0.getNavigation().moveTo(var9, var3);
                  return;
               }
            }

            navigateToWorkTarget(var0, var1, var6, var3);
         } else {
            navigateToWorkTarget(var0, var1, var2, var3);
         }
      }
   }

   private static Vec3 findBestStandableBedSpot(BoryaEntity var0, ServerLevel var1, BlockPos var2) {
      BlockPos var3 = resolvePairedMultiBlock(var1, var2);
      BlockPos[] var4 = var3 != null ? new BlockPos[]{var2, var3} : new BlockPos[]{var2};
      Vec3 var5 = null;
      double var6 = Double.MAX_VALUE;

      for (BlockPos var11 : var4) {
         for (int var12 = -1; var12 <= 1; var12++) {
            for (int var13 = -1; var13 <= 1; var13++) {
               if (var12 != 0 || var13 != 0) {
                  boolean var14 = var12 == 0 || var13 == 0;

                  for (int var15 = -1; var15 <= 1; var15++) {
                     BlockPos var16 = var11.offset(var12, var15, var13);
                     if (!var16.equals(var2) && (var3 == null || !var16.equals(var3)) && isStandableWorkTile(var1, var16)) {
                        double var17 = var16.getX() + 0.5;
                        double var19 = var16.getY();
                        double var21 = var16.getZ() + 0.5;
                        if (hasPhysicalAccessToBedFromPoint(var1, var17, var19, var21, var11, var2, var3, var0)) {
                           double var23 = var0.distanceToSqr(var17, var19, var21) + Math.abs(var15) * 3.0 + (var14 ? 0.0 : 2.0);
                           if (var23 < var6) {
                              var6 = var23;
                              var5 = new Vec3(var17, var19, var21);
                           }
                        }
                     }
                  }
               }
            }
         }
      }

      return var5;
   }

   private static void initWalkerGateReflection() {
      if (!walkerGateReflectInit) {
         walkerGateReflectInit = true;

         try {
            walkerOpenedField = WalkerEntity.class.getDeclaredField("opened");
            walkerOpenedField.setAccessible(true);
         } catch (Throwable var2) {
         }

         try {
            walkerCancelCloseMethod = WalkerEntity.class.getDeclaredMethod("неЗакрывать", BlockPos.class);
            walkerCancelCloseMethod.setAccessible(true);
         } catch (Throwable var1) {
         }
      }
   }

   private static BlockPos getWalkerOpenedGate(BoryaEntity var0, ServerLevel var1) {
      initWalkerGateReflection();
      if (walkerOpenedField != null && var0 != null && var1 != null) {
         try {
            if (walkerOpenedField.get(var0) instanceof BlockPos var3 && var1.isLoaded(var3)) {
               BlockState var4 = var1.getBlockState(var3);
               if (var4.getBlock() instanceof FenceGateBlock && Boolean.TRUE.equals(var4.getValue(FenceGateBlock.OPEN))) {
                  return var3.immutable();
               }
            }
         } catch (Throwable var5) {
         }

         return null;
      } else {
         return null;
      }
   }

   private static void clearWalkerOpenedGate(BoryaEntity var0, BlockPos var1) {
      initWalkerGateReflection();
      if (var0 != null && var1 != null) {
         if (walkerCancelCloseMethod != null) {
            try {
               walkerCancelCloseMethod.invoke(var0, var1);
            } catch (Throwable var3) {
            }
         }
      }
   }

   private static boolean isOpenFenceGate(ServerLevel var0, BlockPos var1) {
      if (var0 != null && var1 != null && var0.isLoaded(var1)) {
         BlockState var2 = var0.getBlockState(var1);
         return var2.getBlock() instanceof FenceGateBlock && Boolean.TRUE.equals(var2.getValue(FenceGateBlock.OPEN));
      } else {
         return false;
      }
   }

   private static boolean isClosedFenceGate(ServerLevel var0, BlockPos var1) {
      if (var0 != null && var1 != null && var0.isLoaded(var1)) {
         BlockState var2 = var0.getBlockState(var1);
         return var2.getBlock() instanceof FenceGateBlock && !Boolean.TRUE.equals(var2.getValue(FenceGateBlock.OPEN));
      } else {
         return false;
      }
   }

   private static boolean isPlayerInGate(ServerLevel var0, BlockPos var1) {
      if (var0 != null && var1 != null) {
         AABB var2 = new AABB(var1).inflate(0.35, 0.2, 0.35);

         for (ServerPlayer var4 : var0.players()) {
            if (var4 != null && var4.isAlive() && !var4.isSpectator() && var4.getBoundingBox().intersects(var2)) {
               return true;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   private static void keepAnimalsOutOfOpenGate(ServerLevel var0, BlockPos var1, BoryaEntity var2) {
      if (var0 != null && var1 != null) {
         Vec3 var3 = Vec3.atBottomCenterOf(var1);
         AABB var4 = new AABB(var1).inflate(4.5, 2.0, 4.5);

         for (Animal var6 : var0.getEntitiesOfClass(Animal.class, var4, var0x -> var0x != null && var0x.isAlive())) {
            double var7 = var6.position().distanceToSqr(var3);
            if (var7 <= 16.0) {
               if (!var6.getNavigation().isDone()) {
                  Vec3 var9 = var6.getDeltaMovement();
                  Vec3 var10 = var3.subtract(var6.position());
                  double var11 = var9.x * var10.x + var9.z * var10.z;
                  if (var7 <= 4.84 || var11 > 0.0) {
                     var6.getNavigation().stop();
                  }
               }

               if (var7 <= 2.1) {
                  Vec3 var14 = var6.position().subtract(var3);
                  double var15 = Math.hypot(var14.x, var14.z);
                  if (var15 > 0.08) {
                     double var12 = 0.09;
                     double var10001 = var14.x / var15 * var12;
                     double var10003 = var14.z / var15;
                     var6.setDeltaMovement(var10001, var6.getDeltaMovement().y, var10003 * var12);
                  }
               }
            }
         }
      }
   }

   private static boolean isAdjacentHorizontal(BlockPos var0, BlockPos var1) {
      if (var0 != null && var1 != null && var0.getY() == var1.getY()) {
         int var2 = Math.abs(var0.getX() - var1.getX()) + Math.abs(var0.getZ() - var1.getZ());
         return var2 == 1;
      } else {
         return false;
      }
   }

   private static void closeGateAndPair(BoryaEntity var0, ServerLevel var1, BlockPos var2) {
      if (var0 != null && var1 != null && var2 != null) {
         long var3 = var1.getGameTime();
         boolean var5 = false;
         AABB var6 = new AABB(var2).inflate(0.22, 0.05, 0.22);
         if (isOpenFenceGate(var1, var2) && !isPlayerInGate(var1, var2) && !var0.getBoundingBox().intersects(var6)) {
            BlockState var7 = var1.getBlockState(var2);
            var1.setBlock(var2, (BlockState)var7.setValue(FenceGateBlock.OPEN, Boolean.FALSE), 10);
            var1.playSound(null, var2, SoundEvents.FENCE_GATE_CLOSE, SoundSource.BLOCKS, 0.9F, 1.0F);
            clearWalkerOpenedGate(var0, var2);
            GATE_CLOSE_COOLDOWN.put(var2.immutable(), var3 + 45L);
            var5 = true;
         }

         for (Direction var8 : Plane.HORIZONTAL) {
            BlockPos var9 = var2.relative(var8);
            if (isOpenFenceGate(var1, var9) && !isPlayerInGate(var1, var9)) {
               AABB var10 = new AABB(var9).inflate(0.22, 0.05, 0.22);
               if (!var0.getBoundingBox().intersects(var10)) {
                  BlockState var11 = var1.getBlockState(var9);
                  var1.setBlock(var9, (BlockState)var11.setValue(FenceGateBlock.OPEN, Boolean.FALSE), 10);
                  var1.playSound(null, var9, SoundEvents.FENCE_GATE_CLOSE, SoundSource.BLOCKS, 0.85F, 1.0F);
                  clearWalkerOpenedGate(var0, var9);
                  GATE_CLOSE_COOLDOWN.put(var9.immutable(), var3 + 45L);
                  var5 = true;
               }
            }
         }

         if (GATE_CLOSE_COOLDOWN.size() > 64) {
            GATE_CLOSE_COOLDOWN.entrySet().removeIf(var2x -> var3 >= var2x.getValue());
         }

         if (var5) {
            Vec3 var13 = Vec3.atCenterOf(var2);
            var0.getLookControl().setLookAt(var13.x, var13.y, var13.z, 20.0F, 20.0F);
            var0.swing(InteractionHand.MAIN_HAND);
         }
      }
   }

   public static boolean shouldBlockWalkerGateOpen(BoryaEntity var0, ServerLevel var1, BlockPos var2) {
      if (var0 != null && var1 != null && var2 != null && var1.isLoaded(var2)) {
         BlockState var3 = var1.getBlockState(var2);
         if (!(var3.getBlock() instanceof FenceGateBlock)) {
            return false;
         }

         long var4 = var1.getGameTime();
         if (Boolean.TRUE.equals(var3.getValue(FenceGateBlock.OPEN))) {
            return true;
         }

         long var6 = GATE_CLOSE_COOLDOWN.getOrDefault(var2, 0L);
         if (var4 < var6) {
            return true;
         }

         long var8 = WALKER_GATE_OPEN_COOLDOWN.getOrDefault(var2, 0L);
         if (var4 < var8) {
            return true;
         }

         WALKER_GATE_OPEN_COOLDOWN.put(var2.immutable(), var4 + 35L);
         if (WALKER_GATE_OPEN_COOLDOWN.size() > 64) {
            WALKER_GATE_OPEN_COOLDOWN.entrySet().removeIf(var2x -> var4 >= var2x.getValue());
         }

         rememberOpenedGate(var0, var2, var4);
         return false;
      } else {
         return false;
      }
   }

   public static boolean shouldHandoffWalkerGateClose(BoryaEntity var0, ServerLevel var1, BlockPos var2) {
      if (var0 != null && var1 != null && var2 != null && var1.isLoaded(var2)) {
         BlockState var3 = var1.getBlockState(var2);
         if (!(var3.getBlock() instanceof FenceGateBlock)) {
            return false;
         }

         long var4 = var1.getGameTime();
         rememberOpenedGate(var0, var2, var4);
         CoreBugFixHooks.GateTracker var6 = GATE_TRACKERS.get(var0.getUUID());
         if (var6 == null || !var2.equals(var6.gatePos)) {
            CoreBugFixHooks.GateTracker var7 = new CoreBugFixHooks.GateTracker();
            var7.gatePos = var2.immutable();
            var7.entryPos = var0.blockPosition().immutable();
            var7.insideTarget = null;
            var7.openedTick = var4;
            var7.expiresTick = var4 + 110L;
            var7.steppedIntoGate = var0.blockPosition().equals(var2) || var0.getBoundingBox().intersects(new AABB(var2).inflate(0.25));
            var7.herdMode = false;
            GATE_TRACKERS.put(var0.getUUID(), var7);
         }

         return true;
      } else {
         return false;
      }
   }

   public static boolean shouldBlockUnrequestedBreak(BoryaEntity var0, ServerLevel var1, BlockPos var2, BlockState var3) {
      if (var0 == null || var1 == null || var2 == null || var3 == null || var3.isAir()) {
         return false;
      } else if (isPlayerPlacedBlock(var1, var2)) {
         return true;
      } else if (TargetedMineLogic.isProtectedHouseBlock(var1, var0, var2, false)) {
         return true;
      } else if (var1.getBlockEntity(var2) != null) {
         return true;
      } else {
         return isBuiltOrArchitecturalState(var1, var2, var3)
            ? true
            : var3.is(BlockTags.LOGS) && (TargetedMineLogic.isNearHome(var0, var2) || isNearHouseStructureCached(var0, var1));
      }
   }

   private static void rememberOpenedGate(BoryaEntity var0, BlockPos var1, long var2) {
      if (var0 != null && var1 != null) {
         Map var4 = RECENT_OPENED_GATES.computeIfAbsent(var0.getUUID(), var0x -> new ConcurrentHashMap<>());
         var4.put(var1.immutable(), new long[]{var2, var2 + 400L});
         if (var4.size() > 8) {
            var4.entrySet().removeIf(var2x -> var2 > ((long[])var2x.getValue())[1]);
         }
      }
   }

   public static boolean openAndTrackGate(BoryaEntity var0, ServerLevel var1, BlockPos var2, Vec3 var3) {
      if (var0 != null && var1 != null && var2 != null && var1.isLoaded(var2)) {
         BlockState var4 = var1.getBlockState(var2);
         if (!(var4.getBlock() instanceof FenceGateBlock)) {
            return false;
         }

         long var5 = var1.getGameTime();
         boolean var7 = !Boolean.TRUE.equals(var4.getValue(FenceGateBlock.OPEN));
         if (var7 && var3 == null) {
            long var8 = GATE_CLOSE_COOLDOWN.getOrDefault(var2, 0L);
            if (var5 < var8) {
               return false;
            }
         }

         keepAnimalsOutOfOpenGate(var1, var2, var0);
         if (var7) {
            Vec3 var10 = Vec3.atCenterOf(var2);
            var0.getLookControl().setLookAt(var10.x, var10.y, var10.z, 20.0F, 20.0F);
            var0.swing(InteractionHand.MAIN_HAND);
            var1.setBlock(var2, (BlockState)var4.setValue(FenceGateBlock.OPEN, Boolean.TRUE), 10);
            var1.playSound(null, var2, SoundEvents.FENCE_GATE_OPEN, SoundSource.BLOCKS, 0.9F, 1.0F);
         }

         rememberOpenedGate(var0, var2, var5);
         CoreBugFixHooks.GateTracker var11 = new CoreBugFixHooks.GateTracker();
         var11.gatePos = var2.immutable();
         var11.entryPos = var0.blockPosition().immutable();
         var11.insideTarget = var3;
         var11.openedTick = var5;
         var11.expiresTick = var5 + 110L;
         var11.steppedIntoGate = var0.blockPosition().equals(var2);
         var11.herdMode = var3 != null;
         GATE_TRACKERS.put(var0.getUUID(), var11);
         return true;
      } else {
         return false;
      }
   }

   public static boolean safeTryOpenNearbyDoorOrGate(BoryaEntity var0, ServerLevel var1) {
      if (var0 != null && var1 != null && var0.isAlive() && !var0.погиб()) {
         long var2 = var1.getGameTime();
         BlockPos var4 = var0.blockPosition();

         for (int var5 = -1; var5 <= 1; var5++) {
            for (int var6 = -1; var6 <= 1; var6++) {
               for (int var7 = 0; var7 <= 1; var7++) {
                  BlockPos var8 = var4.offset(var5, var7, var6);
                  if (var1.isLoaded(var8)) {
                     BlockState var9 = var1.getBlockState(var8);
                     Block var10 = var9.getBlock();
                     if (var10 instanceof DoorBlock var11) {
                        if (var11.type().comp_1471() && !Boolean.TRUE.equals(var9.getValue(DoorBlock.OPEN))) {
                           var11.setOpen(var0, var1, var9, var8, true);
                           BoryaSmartBrain.forceVisibleSwing(var0, var1, true);
                           return true;
                        }
                     } else if (var10 instanceof FenceGateBlock
                        && !Boolean.TRUE.equals(var9.getValue(FenceGateBlock.OPEN))
                        && var2 >= GATE_CLOSE_COOLDOWN.getOrDefault(var8, 0L)
                        && openAndTrackGate(var0, var1, var8, null)) {
                        return true;
                     }
                  }
               }
            }
         }

         return false;
      } else {
         return false;
      }
   }

   public static boolean safeTryOpenNearbyDoorOnly(BoryaEntity var0, ServerLevel var1) {
      if (var0 != null && var1 != null && var0.isAlive() && !var0.погиб()) {
         BlockPos var2 = var0.blockPosition();

         for (int var3 = -1; var3 <= 1; var3++) {
            for (int var4 = -1; var4 <= 1; var4++) {
               for (int var5 = 0; var5 <= 1; var5++) {
                  BlockPos var6 = var2.offset(var3, var5, var4);
                  if (var1.isLoaded(var6)) {
                     BlockState var7 = var1.getBlockState(var6);
                     if (var7.getBlock() instanceof DoorBlock var8
                        && var8.type().comp_1471()
                        && !Boolean.TRUE.equals(var7.getValue(DoorBlock.OPEN))) {
                        var8.setOpen(var0, var1, var7, var6, true);
                        BoryaSmartBrain.forceVisibleSwing(var0, var1, true);
                        return true;
                     }
                  }
               }
            }
         }

         return false;
      } else {
         return false;
      }
   }

   private static BlockPos findOverlappingOpenGate(BoryaEntity var0, ServerLevel var1) {
      BlockPos var2 = var0.blockPosition();
      if (isOpenFenceGate(var1, var2)) {
         return var2.immutable();
      }

      AABB var3 = var0.getBoundingBox().inflate(0.1, 0.0, 0.1);
      int var4 = Mth.floor(var3.minX);
      int var5 = Mth.floor(var3.maxX);
      int var6 = Mth.floor(var3.minZ);
      int var7 = Mth.floor(var3.maxZ);
      int var8 = var2.getY();
      MutableBlockPos var9 = new MutableBlockPos();

      for (int var10 = var4; var10 <= var5; var10++) {
         for (int var11 = var6; var11 <= var7; var11++) {
            var9.set(var10, var8, var11);
            if (isOpenFenceGate(var1, var9)) {
               return var9.immutable();
            }
         }
      }

      return null;
   }

   public static void tickSmartFenceGateGuard(BoryaEntity var0, ServerLevel var1) {
      if (var0 != null && var1 != null && var0.isAlive() && !var0.погиб() && !var0.isSleeping()) {
         long var2 = var1.getGameTime();
         UUID var4 = var0.getUUID();
         CoreBugFixHooks.GateTracker var5 = GATE_TRACKERS.get(var4);
         boolean var6 = Math.abs(var0.getX() - var0.xo) > 0.01 || Math.abs(var0.getZ() - var0.zo) > 0.01;
         BlockPos var7 = var0.blockPosition();
         BlockPos var8 = null;
         if (var5 != null || (var6 ? var2 % 3L == 0L : var2 % 12L == 0L)) {
            var8 = findOverlappingOpenGate(var0, var1);
            if (var8 == null) {
               BlockPos var9 = getWalkerOpenedGate(var0, var1);
               if (var9 != null) {
                  var8 = var9;
               }
            }
         }

         if (var8 != null && (var5 == null || !var8.equals(var5.gatePos))) {
            if (var5 != null && var5.gatePos != null && isAdjacentHorizontal(var5.gatePos, var8)) {
               rememberOpenedGate(var0, var8, var2);
               var5.steppedIntoGate = true;
               if (var2 + 45L > var5.expiresTick) {
                  var5.expiresTick = var2 + 50L;
               }
            } else {
               if (var5 != null && var5.gatePos != null && isOpenFenceGate(var1, var5.gatePos)) {
                  AABB var28 = new AABB(var5.gatePos).inflate(0.25);
                  if (!var0.getBoundingBox().intersects(var28) && !isPlayerInGate(var1, var5.gatePos)) {
                     closeGateAndPair(var0, var1, var5.gatePos);
                  }
               }

               rememberOpenedGate(var0, var8, var2);
               CoreBugFixHooks.GateTracker var29 = new CoreBugFixHooks.GateTracker();
               var29.gatePos = var8;
               var29.entryPos = var7.immutable();
               var29.insideTarget = null;
               var29.openedTick = var2;
               var29.expiresTick = var2 + 120L;
               var29.steppedIntoGate = var7.equals(var8) || var0.getBoundingBox().intersects(new AABB(var8).inflate(0.12));
               var29.herdMode = false;
               GATE_TRACKERS.put(var4, var29);
               var5 = var29;
            }
         }

         if (var5 != null) {
            if (var5.gatePos != null && isOpenFenceGate(var1, var5.gatePos)) {
               if (var2 % 4L == 0L) {
                  keepAnimalsOutOfOpenGate(var1, var5.gatePos, var0);
               }

               AABB var30 = new AABB(var5.gatePos).inflate(0.18, 0.05, 0.18);
               boolean var10 = var0.getBoundingBox().intersects(var30);
               if (!var10) {
                  for (Direction var12 : Plane.HORIZONTAL) {
                     BlockPos var13 = var5.gatePos.relative(var12);
                     if (isOpenFenceGate(var1, var13) && var0.getBoundingBox().intersects(new AABB(var13).inflate(0.18, 0.05, 0.18))) {
                        var10 = true;
                        break;
                     }
                  }
               }

               if (!var10 && !var7.equals(var5.gatePos)) {
                  double var33 = var5.gatePos.getX() + 0.5;
                  double var36 = var5.gatePos.getZ() + 0.5;
                  double var15 = Math.hypot(var0.getX() - var33, var0.getZ() - var36);
                  long var17 = var2 - var5.openedTick;
                  boolean var19 = false;
                  if (var5.entryPos != null && !var5.entryPos.equals(var5.gatePos)) {
                     double var20 = var5.entryPos.getX() + 0.5 - var33;
                     double var22 = var5.entryPos.getZ() + 0.5 - var36;
                     double var24 = var0.getX() - var33;
                     double var26 = var0.getZ() - var36;
                     var19 = var20 * var24 + var22 * var26 < -0.15;
                  }

                  boolean var41 = var19 && var15 >= 1.45
                     || var5.steppedIntoGate && !var19 && var17 >= 35L && var15 >= 2.05
                     || !var5.steppedIntoGate && !var19 && var17 >= 40L && var15 >= 3.4
                     || var2 >= var5.expiresTick && var15 >= 1.95;
                  if (var41 && !isPlayerInGate(var1, var5.gatePos)) {
                     closeGateAndPair(var0, var1, var5.gatePos);
                     GATE_TRACKERS.remove(var4);
                  }
               } else {
                  var5.steppedIntoGate = true;
                  if (var2 + 35L > var5.expiresTick) {
                     var5.expiresTick = var2 + 45L;
                  }
               }
            } else {
               GATE_TRACKERS.remove(var4);
            }
         }

         if (var2 % 10L == 0L) {
            Map var31 = RECENT_OPENED_GATES.get(var4);
            if (var31 != null && !var31.isEmpty()) {
               BlockPos var32 = GATE_TRACKERS.get(var4) != null ? GATE_TRACKERS.get(var4).gatePos : null;
               Iterator var34 = var31.entrySet().iterator();

               while (var34.hasNext()) {
                  Entry var35 = (Entry)var34.next();
                  BlockPos var37 = (BlockPos)var35.getKey();
                  long[] var14 = (long[])var35.getValue();
                  long var38 = var14[0];
                  long var39 = var14[1];
                  if (var37 == null || var2 > var39 || !var1.isLoaded(var37) || !isOpenFenceGate(var1, var37)) {
                     var34.remove();
                  } else if (!var37.equals(var32) && var2 - var38 >= 30L) {
                     double var40 = Math.hypot(var0.getX() - (var37.getX() + 0.5), var0.getZ() - (var37.getZ() + 0.5));
                     AABB var21 = new AABB(var37).inflate(0.1, 0.05, 0.1);
                     if (var40 >= 1.75 && var40 <= 16.0 && !var0.getBoundingBox().intersects(var21) && !isPlayerInGate(var1, var37)) {
                        closeGateAndPair(var0, var1, var37);
                        var34.remove();
                     }
                  }
               }
            }
         }
      }
   }

   public static void navigateToWorkTarget(BoryaEntity var0, ServerLevel var1, BlockPos var2, double var3) {
      if (var0 != null && var1 != null && var2 != null) {
         long var5 = var1.getGameTime();
         UUID var7 = var0.getUUID();
         Vec3 var8 = findAdjacentStandablePos(var0, var2);
         BlockPos var9 = BlockPos.containing(var8);
         CoreBugFixHooks.GateTracker var10 = GATE_TRACKERS.get(var7);
         if (var10 != null && var10.gatePos != null && isOpenFenceGate(var1, var10.gatePos)) {
            if (var5 % 4L == 0L) {
               keepAnimalsOutOfOpenGate(var1, var10.gatePos, var0);
            }

            if (var10.insideTarget == null) {
               var10.insideTarget = computeGateInsideTarget(var1, var10.gatePos, var8);
            }

            AABB var11 = new AABB(var10.gatePos).inflate(0.08, 0.05, 0.08);
            double var12 = Math.hypot(var0.getX() - (var10.gatePos.getX() + 0.5), var0.getZ() - (var10.gatePos.getZ() + 0.5));
            if (var0.getBoundingBox().intersects(var11) || !(var12 >= 0.88) || !isSameSideAsPoint(var10.gatePos, var0.position(), var10.insideTarget)) {
               var0.stop();
               if (var5 % 4L == 0L || var0.getNavigation().isDone()) {
                  var0.getNavigation()
                     .moveTo(var10.insideTarget.x, var10.insideTarget.y, var10.insideTarget.z, Math.max(var3, 1.15));
               }

               if (var0.getBoundingBox().intersects(var11)) {
                  Vec3 var28 = var10.insideTarget.subtract(var0.position());
                  double var29 = Math.hypot(var28.x, var28.z);
                  if (var29 > 0.1) {
                     double var10001 = var28.x / var29 * 0.22;
                     double var10003 = var28.z / var29;
                     var0.setDeltaMovement(var10001, var0.getDeltaMovement().y, var10003 * 0.22);
                  }
               }

               return;
            }

            if (!isPlayerInGate(var1, var10.gatePos)) {
               closeGateAndPair(var0, var1, var10.gatePos);
               GATE_TRACKERS.remove(var7);
            }
         }

         if (var0.isInWater()) {
            BlockPos var25 = findNearestDryLandSpot(var1, var0.blockPosition(), var8);
            if (var25 != null) {
               var0.stop();
               var0.getNavigation().moveTo(var25.getX() + 0.5, var25.getY(), var25.getZ() + 0.5, Math.max(var3, 1.15));
               return;
            }
         }

         safeTryOpenNearbyDoorOnly(var0, var1);
         Path var26 = null;

         try {
            var26 = var0.getNavigation().createPath(var9, 0);
            if ((var26 == null || !var26.canReach()) && var0.distanceToSqr(var8) > 5.0) {
               var26 = var0.getNavigation().createPath(var9, 1);
            }
         } catch (Throwable var24) {
         }

         boolean var27 = var26 != null && var26.canReach();
         if (var27) {
            var0.stop();
            var0.getNavigation().moveTo(var26, var3);
         } else {
            BlockPos var13 = findBestClosedPenGate(var0, var1, var8);
            if (var13 == null) {
               safeTryOpenNearbyDoorOrGate(var0, var1);
               var0.getNavigation().stop();
               var0.sendTo(var9);
            } else {
               Vec3 var14 = Vec3.atCenterOf(var13);
               double var15 = var0.distanceToSqr(var14);
               double var17 = Math.abs(var0.getY() - var13.getY());
               if (var15 <= 3.6 && var17 <= 1.35) {
                  Vec3 var30 = computeGateInsideTarget(var1, var13, var8);
                  openAndTrackGate(var0, var1, var13, var30);
                  var0.stop();
                  var0.getNavigation().moveTo(var30.x, var30.y, var30.z, Math.max(var3, 1.16));
               } else {
                  Vec3 var19 = computeGateApproachTarget(var1, var13, var0.position());
                  BlockPos var20 = BlockPos.containing(var19);
                  Path var21 = null;

                  try {
                     var21 = var0.getNavigation().createPath(var20, 0);
                     if ((var21 == null || !var21.canReach()) && var0.distanceToSqr(var19) > 5.0) {
                        var21 = var0.getNavigation().createPath(var20, 1);
                     }
                  } catch (Throwable var23) {
                  }

                  if (var21 != null && var21.canReach()) {
                     var0.stop();
                     var0.getNavigation().moveTo(var21, Math.max(var3, 1.14));
                  } else {
                     var0.getNavigation().stop();
                     var0.sendTo(var20);
                  }
               }
            }
         }
      }
   }

   private static BlockPos findBestClosedPenGate(BoryaEntity var0, ServerLevel var1, Vec3 var2) {
      Vec3 var3 = new Vec3(var0.getX(), var0.getY() + 0.55, var0.getZ());
      Vec3 var4 = new Vec3(var2.x, var2.y + 0.55, var2.z);
      BlockHitResult var5 = var1.clip(new ClipContext(var3, var4, Block.COLLIDER, Fluid.NONE, var0));
      boolean var6 = false;
      if (var5.getType() == Type.BLOCK) {
         Block var7 = var1.getBlockState(var5.getBlockPos()).getBlock();
         var6 = var7 instanceof FenceBlock || var7 instanceof FenceGateBlock || var7 instanceof WallBlock;
      }

      if (!var6) {
         return null;
      }

      BlockPos var29 = var0.blockPosition();
      long var8 = var1.getGameTime();
      double var10 = Math.hypot(var2.x - var0.getX(), var2.z - var0.getZ());
      BlockPos var12 = null;
      double var13 = Double.MAX_VALUE;
      MutableBlockPos var15 = new MutableBlockPos();

      for (int var16 = -6; var16 <= 6; var16++) {
         for (int var17 = -6; var17 <= 6; var17++) {
            for (int var18 = -2; var18 <= 2; var18++) {
               var15.set(var29.getX() + var16, var29.getY() + var18, var29.getZ() + var17);
               if (var1.isLoaded(var15) && isClosedFenceGate(var1, var15) && var8 >= GATE_CLOSE_COOLDOWN.getOrDefault(var15, 0L)) {
                  double var19 = var15.getX() + 0.5;
                  double var21 = var15.getZ() + 0.5;
                  double var23 = Math.hypot(var0.getX() - var19, var0.getZ() - var21);
                  double var25 = Math.hypot(var2.x - var19, var2.z - var21);
                  if (!(var23 + var25 > var10 + 10.0)) {
                     double var27 = var23 * 1.15 + var25 * 0.65 + Math.abs(var18) * 2.5;
                     if (var27 < var13) {
                        var13 = var27;
                        var12 = var15.immutable();
                     }
                  }
               }
            }
         }
      }

      return var12;
   }

   private static BlockPos findNearestDryLandSpot(ServerLevel var0, BlockPos var1, Vec3 var2) {
      BlockPos var3 = null;
      double var4 = Double.MAX_VALUE;
      MutableBlockPos var6 = new MutableBlockPos();

      for (int var7 = -5; var7 <= 5; var7++) {
         for (int var8 = -5; var8 <= 5; var8++) {
            for (int var9 = 0; var9 <= 2; var9++) {
               var6.set(var1.getX() + var7, var1.getY() + var9, var1.getZ() + var8);
               if (isStandableWorkTile(var0, var6)) {
                  double var10 = var6.distSqr(var1);
                  double var12 = Math.hypot(var6.getX() + 0.5 - var2.x, var6.getZ() + 0.5 - var2.z);
                  double var14 = var10 * 2.0 + var12 * 0.35;
                  if (var14 < var4) {
                     var4 = var14;
                     var3 = var6.immutable();
                  }
               }
            }
         }
      }

      return var3;
   }

   public static boolean hasClearPenAccessToEntity(BoryaEntity var0, ServerLevel var1, Entity var2) {
      if (var0 != null && var1 != null && var2 != null && var2.isAlive()) {
         BlockPos var3 = var0.blockPosition();
         if (var1.isLoaded(var3) && var1.getBlockState(var3).getBlock() instanceof FenceGateBlock) {
            return false;
         }

         CoreBugFixHooks.GateTracker var4 = GATE_TRACKERS.get(var0.getUUID());
         if (var4 != null && var4.gatePos != null && isOpenFenceGate(var1, var4.gatePos)) {
            return false;
         }

         Vec3 var5 = new Vec3(var0.getX(), var0.getY() + 0.55, var0.getZ());
         Vec3 var6 = new Vec3(var2.getX(), var2.getY() + Math.min(0.55, var2.getBbHeight() * 0.55), var2.getZ());
         if (var5.distanceToSqr(var6) < 0.04) {
            return true;
         }

         BlockHitResult var7 = var1.clip(new ClipContext(var5, var6, Block.COLLIDER, Fluid.NONE, var0));
         return var7.getType() == Type.MISS;
      } else {
         return false;
      }
   }

   public static boolean tickHerdGateEntry(BoryaEntity var0, ServerLevel var1, Entity var2) {
      if (var0 != null && var1 != null && var2 != null && var2.isAlive()) {
         long var3 = var1.getGameTime();
         UUID var5 = var0.getUUID();
         CoreBugFixHooks.GateTracker var6 = GATE_TRACKERS.get(var5);
         if (var6 != null && var6.gatePos != null && isOpenFenceGate(var1, var6.gatePos)) {
            keepAnimalsOutOfOpenGate(var1, var6.gatePos, var0);
            if (var6.insideTarget == null) {
               var6.insideTarget = computeGateInsideTarget(var1, var6.gatePos, var2.position());
            }

            AABB var25 = new AABB(var6.gatePos).inflate(0.08, 0.05, 0.08);
            double var26 = var6.gatePos.getX() + 0.5;
            double var29 = var6.gatePos.getZ() + 0.5;
            double var31 = Math.hypot(var0.getX() - var26, var0.getZ() - var29);
            boolean var32 = !var0.getBoundingBox().intersects(var25) && var31 >= 0.92 && isSameSideAsPoint(var6.gatePos, var0.position(), var6.insideTarget);
            if (var32 && !isPlayerInGate(var1, var6.gatePos)) {
               closeGateAndPair(var0, var1, var6.gatePos);
               GATE_TRACKERS.remove(var5);
               var0.getNavigation().stop();
               return false;
            }

            var0.stop();
            if (var3 % 4L == 0L || var0.getNavigation().isDone()) {
               var0.getNavigation().moveTo(var6.insideTarget.x, var6.insideTarget.y, var6.insideTarget.z, 1.18);
            }

            if (var0.getBoundingBox().intersects(var25)) {
               Vec3 var33 = var6.insideTarget.subtract(var0.position());
               double var34 = Math.hypot(var33.x, var33.z);
               if (var34 > 0.1) {
                  double var10001 = var33.x / var34 * 0.22;
                  double var10003 = var33.z / var34;
                  var0.setDeltaMovement(var10001, var0.getDeltaMovement().y, var10003 * 0.22);
               }
            }

            return true;
         } else {
            BlockPos var7 = var0.blockPosition();
            MutableBlockPos var8 = new MutableBlockPos();

            for (int var9 = -1; var9 <= 1; var9++) {
               for (int var10 = -1; var10 <= 1; var10++) {
                  var8.set(var7.getX() + var9, var7.getY(), var7.getZ() + var10);
                  if (isOpenFenceGate(var1, var8)) {
                     AABB var11 = new AABB(var8).inflate(0.08, 0.05, 0.08);
                     if (!var0.getBoundingBox().intersects(var11)
                        && !isPlayerInGate(var1, var8)
                        && isSameSideAsPoint(var8, var0.position(), var2.position())) {
                        closeGateAndPair(var0, var1, var8.immutable());
                        return true;
                     }
                  }
               }
            }

            Vec3 var27 = new Vec3(var0.getX(), var0.getY() + 0.55, var0.getZ());
            Vec3 var28 = new Vec3(var2.getX(), var2.getY() + Math.min(0.55, var2.getBbHeight() * 0.55), var2.getZ());
            BlockHitResult var30 = var1.clip(new ClipContext(var27, var28, Block.COLLIDER, Fluid.NONE, var0));
            if (var30.getType() == Type.MISS) {
               return false;
            }

            Block var12 = var1.getBlockState(var30.getBlockPos()).getBlock();
            boolean var13 = var12 instanceof FenceBlock || var12 instanceof FenceGateBlock || var12 instanceof WallBlock;
            if (!var13) {
               return false;
            }

            BlockPos var14 = findBestPenGate(var0, var1, var2.position());
            if (var14 == null) {
               return false;
            }

            Vec3 var15 = Vec3.atCenterOf(var14);
            double var16 = var0.distanceToSqr(var15);
            double var18 = Math.abs(var0.getY() - var14.getY());
            if (var16 <= 3.1 && var18 <= 1.25) {
               Vec3 var35 = computeGateInsideTarget(var1, var14, var2.position());
               openAndTrackGate(var0, var1, var14, var35);
               var0.stop();
               var0.getNavigation().moveTo(var35.x, var35.y, var35.z, 1.18);
               return true;
            }

            if (var3 % 8L == 0L || var0.getNavigation().isDone()) {
               Vec3 var20 = computeGateApproachTarget(var1, var14, var0.position());
               BlockPos var21 = BlockPos.containing(var20);
               Path var22 = null;

               try {
                  var22 = var0.getNavigation().createPath(var21, 0);
                  if ((var22 == null || !var22.canReach()) && var0.distanceToSqr(var20) > 5.0) {
                     var22 = var0.getNavigation().createPath(var21, 1);
                  }
               } catch (Throwable var24) {
               }

               if (var22 != null && var22.canReach()) {
                  var0.stop();
                  var0.getNavigation().moveTo(var22, 1.14);
               } else {
                  var0.getNavigation().stop();
                  var0.sendTo(var21);
               }
            }

            return true;
         }
      } else {
         return false;
      }
   }

   private static BlockPos findBestPenGate(BoryaEntity var0, ServerLevel var1, Vec3 var2) {
      BlockPos var3 = var0.blockPosition();
      BlockPos var4 = null;
      double var5 = Double.MAX_VALUE;
      MutableBlockPos var7 = new MutableBlockPos();

      for (int var8 = -10; var8 <= 10; var8++) {
         for (int var9 = -10; var9 <= 10; var9++) {
            for (int var10 = -2; var10 <= 2; var10++) {
               var7.set(var3.getX() + var8, var3.getY() + var10, var3.getZ() + var9);
               if (var1.isLoaded(var7)) {
                  BlockState var11 = var1.getBlockState(var7);
                  if (var11.getBlock() instanceof FenceGateBlock) {
                     double var12 = var7.getX() + 0.5;
                     double var14 = var7.getY();
                     double var16 = var7.getZ() + 0.5;
                     double var18 = Math.hypot(var0.getX() - var12, var0.getZ() - var16);
                     double var20 = Math.hypot(var2.x - var12, var2.z - var16);
                     double var22 = var18 + var20 * 0.75 + Math.abs(var10) * 2.5;
                     if (var22 < var5) {
                        var5 = var22;
                        var4 = var7.immutable();
                     }
                  }
               }
            }
         }
      }

      return var4;
   }

   private static Vec3 computeGateInsideTarget(ServerLevel var0, BlockPos var1, Vec3 var2) {
      BlockState var3 = var0.getBlockState(var1);
      Direction var4 = var3.getBlock() instanceof FenceGateBlock && var3.hasProperty(FenceGateBlock.FACING)
         ? (Direction)var3.getValue(FenceGateBlock.FACING)
         : Direction.NORTH;
      Direction var5 = var4.getOpposite();
      BlockPos var6 = var1.relative(var4);
      BlockPos var7 = var1.relative(var5);
      double var8 = Vec3.atCenterOf(var6).distanceToSqr(var2);
      double var10 = Vec3.atCenterOf(var7).distanceToSqr(var2);
      Direction var12 = var8 <= var10 ? var4 : var5;
      BlockPos var13 = var1.relative(var12, 2);
      if (isStandableWorkTile(var0, var13)) {
         return new Vec3(
            var1.getX() + 0.5 + var12.getStepX() * 1.55, var13.getY(), var1.getZ() + 0.5 + var12.getStepZ() * 1.55
         );
      }

      BlockPos var14 = var1.relative(var12);
      return new Vec3(
         var1.getX() + 0.5 + var12.getStepX() * 1.15, var14.getY(), var1.getZ() + 0.5 + var12.getStepZ() * 1.15
      );
   }

   private static Vec3 computeGateApproachTarget(ServerLevel var0, BlockPos var1, Vec3 var2) {
      BlockState var3 = var0.getBlockState(var1);
      Direction var4 = var3.getBlock() instanceof FenceGateBlock && var3.hasProperty(FenceGateBlock.FACING)
         ? (Direction)var3.getValue(FenceGateBlock.FACING)
         : Direction.NORTH;
      Direction var5 = var4.getOpposite();
      BlockPos var6 = var1.relative(var4);
      BlockPos var7 = var1.relative(var5);
      double var8 = Vec3.atCenterOf(var6).distanceToSqr(var2);
      double var10 = Vec3.atCenterOf(var7).distanceToSqr(var2);
      BlockPos var12 = var8 <= var10 ? var6 : var7;
      if (isStandableWorkTile(var0, var12)) {
         return Vec3.atBottomCenterOf(var12);
      }

      BlockPos var13 = var12 == var6 ? var7 : var6;
      return isStandableWorkTile(var0, var13) ? Vec3.atBottomCenterOf(var13) : Vec3.atBottomCenterOf(var1);
   }

   private static boolean isSameSideAsPoint(BlockPos var0, Vec3 var1, Vec3 var2) {
      if (var0 != null && var1 != null && var2 != null) {
         double var3 = var0.getX() + 0.5;
         double var5 = var0.getZ() + 0.5;
         double var7 = var1.x - var3;
         double var9 = var1.z - var5;
         double var11 = var2.x - var3;
         double var13 = var2.z - var5;
         return var7 * var11 + var9 * var13 > 0.1;
      } else {
         return false;
      }
   }

   public static boolean isPlayerPlacedBlock(ServerLevel var0, BlockPos var1) {
      if (var0 != null && var1 != null) {
         Set var2 = PLAYER_PLACED_BLOCKS.get(var0.dimension().identifier().toString());
         return var2 != null && var2.contains(var1.asLong());
      } else {
         return false;
      }
   }

   public static void recordPlayerBlockPlace(ServerLevel var0, Player var1, BlockPos var2) {
      if (var0 != null && var1 != null) {
         if (var2 != null) {
            String var3 = var0.dimension().identifier().toString();
            Set var4 = PLAYER_PLACED_BLOCKS.computeIfAbsent(var3, var0x -> ConcurrentHashMap.newKeySet());
            if (var4.size() > 8192) {
               var4.clear();
            }

            var4.add(var2.asLong());
         }

         long var9 = var0.getGameTime();
         CoreBugFixHooks.PlayerActivity var5 = PLAYER_ACTIVITY.computeIfAbsent(var1.getUUID(), var0x -> new CoreBugFixHooks.PlayerActivity());
         synchronized (var5) {
            var5.placeTicks.addLast(var9);
            var5.lastPlaceTick = var9;
            pruneActivityWindow(var5, var9);
         }
      }
   }

   public static void recordPlayerBlockBreak(ServerLevel var0, Player var1, BlockPos var2) {
      if (var0 != null && var1 != null) {
         long var3 = var0.getGameTime();
         CoreBugFixHooks.PlayerActivity var5 = PLAYER_ACTIVITY.computeIfAbsent(var1.getUUID(), var0x -> new CoreBugFixHooks.PlayerActivity());
         synchronized (var5) {
            var5.breakTicks.addLast(var3);
            var5.lastBreakTick = var3;
            pruneActivityWindow(var5, var3);
         }
      }
   }

   private static void pruneActivityWindow(CoreBugFixHooks.PlayerActivity var0, long var1) {
      long var3 = var1 - 240L;

      while (!var0.placeTicks.isEmpty() && var0.placeTicks.peekFirst() < var3) {
         var0.placeTicks.removeFirst();
      }

      while (!var0.breakTicks.isEmpty() && var0.breakTicks.peekFirst() < var3) {
         var0.breakTicks.removeFirst();
      }

      while (var0.placeTicks.size() > 64) {
         var0.placeTicks.removeFirst();
      }

      while (var0.breakTicks.size() > 64) {
         var0.breakTicks.removeFirst();
      }
   }

   public static void tickPlayerMotionTracking(BoryaEntity var0, ServerLevel var1) {
      if (var0 != null && var1 != null) {
         long var2 = var1.getGameTime();
         if (var2 % 10L == 0L) {
            for (ServerPlayer var5 : var1.players()) {
               if (var5 != null && !var5.isSpectator() && var5.isAlive()) {
                  CoreBugFixHooks.PlayerActivity var6 = PLAYER_ACTIVITY.computeIfAbsent(var5.getUUID(), var0x -> new CoreBugFixHooks.PlayerActivity());
                  synchronized (var6) {
                     if (var6.lastSampleGameTick != var2) {
                        if (var2 - var6.lastSampleGameTick > 60L) {
                           var6.sampleCount = 0;
                           var6.sampleHead = 0;
                        }

                        var6.lastSampleGameTick = var2;
                        var6.sampleX[var6.sampleHead] = var5.getX();
                        var6.sampleZ[var6.sampleHead] = var5.getZ();
                        var6.sampleTick[var6.sampleHead] = var2;
                        var6.sampleHead = (var6.sampleHead + 1) % var6.sampleX.length;
                        if (var6.sampleCount < var6.sampleX.length) {
                           var6.sampleCount++;
                        }
                     }
                  }
               }
            }
         }
      }
   }

   public static boolean isPlayerActivelyTraveling(Player var0) {
      if (var0 == null || !var0.isAlive() || var0.isSleeping() || var0.isSpectator()) {
         return false;
      }

      if (var0.isShiftKeyDown()) {
         return false;
      }

      CoreBugFixHooks.PlayerActivity var1 = PLAYER_ACTIVITY.get(var0.getUUID());
      if (var1 == null) {
         Vec3 var17 = var0.getDeltaMovement();
         double var3 = var17.x * var17.x + var17.z * var17.z;
         return var0.isSprinting() && var3 > 0.015;
      }

      long var2 = var0.level().getGameTime();
      synchronized (var1) {
         if (var1.sampleCount >= 3 && var2 - var1.lastSampleGameTick <= 40L) {
            int var5 = (var1.sampleHead + var1.sampleX.length - 1) % var1.sampleX.length;
            int var6 = (var1.sampleHead + var1.sampleX.length - 2) % var1.sampleX.length;
            int var7 = var1.sampleCount < var1.sampleX.length ? 0 : var1.sampleHead;
            double var8 = Math.hypot(var0.getX() - var1.sampleX[var6], var0.getZ() - var1.sampleZ[var6]);
            double var10 = Math.hypot(var0.getX() - var1.sampleX[var5], var0.getZ() - var1.sampleZ[var5]);
            double var12 = Math.hypot(var0.getX() - var1.sampleX[var7], var0.getZ() - var1.sampleZ[var7]);
            boolean var14 = var8 >= 1.6 || var10 >= 0.65 || var0.isSprinting();
            return var14 && var12 >= 5.5;
         } else {
            return false;
         }
      }
   }

   public static boolean isPlayerActivelyBreakingBlocks(Player var0, long var1) {
      if (var0 == null) {
         return false;
      }

      CoreBugFixHooks.PlayerActivity var3 = PLAYER_ACTIVITY.get(var0.getUUID());
      if (var3 == null) {
         return false;
      }

      synchronized (var3) {
         pruneActivityWindow(var3, var1);
         int var5 = var3.breakTicks.size();
         int var6 = var3.placeTicks.size();
         if (var5 == 0) {
            return false;
         } else {
            return var1 - var3.lastBreakTick <= 120L && var5 >= var6 ? true : var5 >= 2 && var5 > var6;
         }
      }
   }

   public static boolean isPlayerActivelyBuildingBlocks(Player var0, long var1) {
      if (var0 == null) {
         return false;
      }

      CoreBugFixHooks.PlayerActivity var3 = PLAYER_ACTIVITY.get(var0.getUUID());
      if (var3 == null) {
         return false;
      }

      synchronized (var3) {
         pruneActivityWindow(var3, var1);
         int var5 = var3.placeTicks.size();
         int var6 = var3.breakTicks.size();
         return var5 >= 5 && var1 - var3.lastPlaceTick <= 80L && var5 >= var6 * 2 + 2;
      }
   }

   public static boolean shouldBlockHomeStartWhileBreaking(BoryaEntity var0, ServerLevel var1, long var2) {
      if (var0 != null && var1 != null) {
         ServerPlayer var4 = findOwnedNearestPlayer(var1, var0, 24.0);
         return var4 == null ? false : isPlayerActivelyBreakingBlocks(var4, var2);
      } else {
         return false;
      }
   }

   public static void handleCasualChatterSpeak(BoryaEntity var0, AddonSpeech.Group var1, Vec3 var2, boolean var3, long var4) {
      if (var0 != null && var0.isAlive() && !var0.isSleeping() && !var0.погиб() && !var0.вОбмороке()) {
         if (var0.level() instanceof ServerLevel var6) {
            long var17 = var6.getGameTime();
            AddonBoryaState.Data var9 = AddonBoryaState.of(var0);
            if (!var3) {
               if (var17 < var9.nextBubbleTick) {
                  return;
               }

               if (var0.bubble() != null && var0.bubble().говорит()) {
                  return;
               }
            }

            ServerPlayer var10 = findOwnedNearestPlayer(var6, var0, 16.0);
            if (var10 != null) {
               boolean var11 = isPlayerActivelyTraveling(var10);
               String[] var12 = var11 ? CUTE_TRAVEL_CASUAL_LINES : CUTE_STILL_CASUAL_LINES;
               int var13 = LAST_CASUAL_IDX.getOrDefault(var0.getUUID(), -1);
               int var14 = DIALOGUE_RNG.nextInt(var12.length);
               if (var12.length > 1 && var14 == var13) {
                  var14 = (var14 + 1 + DIALOGUE_RNG.nextInt(var12.length - 1)) % var12.length;
               }

               LAST_CASUAL_IDX.put(var0.getUUID(), var14);
               var9.nextBubbleTick = var17 + Math.max(var4, 360L);
               String var15 = var11 ? "радость" : (var14 % 3 == 0 ? "радость" : "спокойно");
               int var16 = var11 ? 9 : (var14 % 2 == 0 ? 0 : 9);
               AddonSpeech.speakExact(var0, var12[var14], var15, var16, null, var2 != null ? var2 : var10.getEyePosition());
            }
         }
      }
   }

   public static void handleObserverSpeakWithLOS(BoryaEntity var0, AddonSpeech.Group var1, Vec3 var2, boolean var3, long var4) {
      if (var0 != null && var1 != null) {
         if (var2 == null || !(var0.level() instanceof ServerLevel var6 && !hasLineOfSightToPoint(var0, var6, var2))) {
            AddonSpeech.speak(var0, var1, var2, var3, var4);
         }
      }
   }

   public static boolean shouldAbortStuckComeHere(BoryaEntity var0, ServerLevel var1, Vec3 var2, long var3) {
      if (var0 != null && var1 != null && var2 != null) {
         UUID var5 = var0.getUUID();
         double var6 = var0.distanceToSqr(var2.x, var2.y, var2.z);
         if (var6 <= 5.0) {
            COME_HERE_WATCH.remove(var5);
            return false;
         }

         CoreBugFixHooks.ComeHereStuckWatch var8 = COME_HERE_WATCH.computeIfAbsent(var5, var3x -> {
            CoreBugFixHooks.ComeHereStuckWatch var4 = new CoreBugFixHooks.ComeHereStuckWatch();
            var4.lastX = var0.getX();
            var4.lastY = var0.getY();
            var4.lastZ = var0.getZ();
            var4.lastProgressTick = var3;
            return var4;
         });
         double var9 = (var0.getX() - var8.lastX) * (var0.getX() - var8.lastX)
            + (var0.getY() - var8.lastY) * (var0.getY() - var8.lastY)
            + (var0.getZ() - var8.lastZ) * (var0.getZ() - var8.lastZ);
         if (var9 >= 0.36) {
            var8.lastX = var0.getX();
            var8.lastY = var0.getY();
            var8.lastZ = var0.getZ();
            var8.lastProgressTick = var3;
            return false;
         }

         long var11 = var3 - var8.lastProgressTick;
         if (var11 >= 35L && var11 < 85L && var3 - var8.lastSendToTick >= 30L) {
            var8.lastSendToTick = var3;

            try {
               var0.getNavigation().stop();
               var0.sendTo(BlockPos.containing(var2.x, var2.y, var2.z));
            } catch (Throwable var14) {
            }

            return false;
         } else if (var11 >= 90L) {
            COME_HERE_WATCH.remove(var5);

            try {
               var0.stop();
               var0.getNavigation().stop();
            } catch (Throwable var15) {
            }

            return true;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   public static void handleBuddyBuildWatchSpeak(BoryaEntity var0, String var1, String var2, int var3, String var4, Vec3 var5) {
      if (var0 != null && var0.isAlive() && !var0.isSleeping() && !var0.погиб() && !var0.вОбмороке()) {
         if (var0.level() instanceof ServerLevel var6) {
            long var11 = var6.getGameTime();
            ServerPlayer var9 = findOwnedNearestPlayer(var6, var0, 10.0);
            if (var9 != null && isPlayerActivelyBuildingBlocks(var9, var11)) {
               if (var0.bubble() == null || !var0.bubble().говорит()) {
                  String var10 = CUTE_BUILD_WATCH_LINES[DIALOGUE_RNG.nextInt(CUTE_BUILD_WATCH_LINES.length)];
                  AddonSpeech.speakExact(var0, var10, "радость", 9, null, var5 != null ? var5 : var9.getEyePosition());
               }
            }
         }
      }
   }

   public static boolean isSilentIncapacitated(BoryaEntity var0) {
      return var0 == null || !var0.isAlive() || var0.погиб() || var0.вОбмороке();
   }

   public static boolean shouldForceAllowNativeMineOrWoodTask(BoryaEntity var0, Task var1) {
      if (var0 != null
         && var1 != null
         && !isSilentIncapacitated(var0)
         && !isPhase8ExclusiveActive(var0)
         && !BoryaOrderController.isExclusiveAddonMovementActive(var0)) {
         String var2 = var1.getClass().getSimpleName();
         if ("УчитсяКопать".equals(var2)) {
            return !BoryaFollowHelper.isStayMode(var0) && !AddonBoryaState.hasAnyOrder(var0);
         } else if ("СамВШахту".equals(var2)) {
            return var0.свояШахта() != null
               && var0.свояШахта().вПоходе()
               && !var0.switched("ходить за мной")
               && !AddonBoryaState.hasAnyOrder(var0)
               && !BoryaFollowHelper.isStayMode(var0);
         } else if ("ПроситсяВШахту".equals(var2)) {
            return !AddonBoryaState.hasAnyOrder(var0) && !BoryaFollowHelper.isStayMode(var0) && !var0.вПутиДомой();
         } else if ("Добывает".equals(var2) || "ПодбираетРуду".equals(var2) || "ОтдаётРуду".equals(var2) || "РудуТебе".equals(var2)) {
            boolean var4 = var0.шахта() != null && var0.шахта().заперта() || var0.свояШахта() != null && var0.свояШахта().вПоходе();
            return var4 && !AddonBoryaState.hasAnyOrder(var0);
         } else if ("Wood".equals(var2)) {
            Request var3 = var0.дрова();
            return var3 != null && !var3.себе && !AddonBoryaState.hasAnyOrder(var0) && !BoryaFollowHelper.isStayMode(var0);
         } else {
            return "Поесть".equals(var2) && var0.найдиЕды() != null && !AddonBoryaState.hasAnyOrder(var0) && !BoryaFollowHelper.isStayMode(var0);
         }
      } else {
         return false;
      }
   }

   public static boolean hasAnyCancellableTask(BoryaEntity var0) {
      if (var0 != null && !isSilentIncapacitated(var0)) {
         Request var1 = var0.дрова();
         if (var1 == null || !var1.идёт() && (var1.себе || var1.шаг == null)) {
            if (var0.свояШахта() == null || !var0.свояШахта().вПоходе() && !var0.свояШахта().ждётДождя()) {
               if (var0.найдиЕды() != null) {
                  return true;
               } else {
                  return AddonBoryaState.hasAnyOrder(var0)
                     ? true
                     : BoryaCookingHelper.isCookingActive(var0)
                        || BoryaSmartChestHelper.isActive(var0)
                        || BoryaCampHelper.isActive(var0)
                        || BoryaFoodForageHelper.isActive(var0)
                        || CreeperRepairHelper.isRepairing(var0)
                        || BoryaPingHelper.hasActivePingOrder(var0)
                        || CoopHuntHelper.isCoopHunting(var0)
                        || BoryaSmeltHelper.isSmeltingActive(var0)
                        || BoryaSmeltHelper.isDeliveringFood(var0)
                        || PiglinBarterHelper.isBarteringActive(var0)
                        || GhastAndCommandFixes.isWalkingToComeHereSpot(var0)
                        || PortalAndDimensionHelper.hasActivePlayerCommand(var0);
               }
            } else {
               return true;
            }
         } else {
            return true;
         }
      } else {
         return false;
      }
   }

   public static void stopAllCancellableTasks(BoryaEntity var0, ServerLevel var1, ServerPlayer var2) {
      stopAllCancellableTasks(var0, var1, var2, true);
   }

   public static void stopAllCancellableTasks(BoryaEntity var0, ServerLevel var1, ServerPlayer var2, boolean var3) {
      if (var0 != null && var1 != null) {
         try {
            if (var0.дрова() != null) {
               var0.дрова(null);
            }
         } catch (Throwable var9) {
         }

         try {
            if (var0.свояШахта() != null && (var0.свояШахта().вПоходе() || var0.свояШахта().ждётДождя())) {
               var0.свояШахта().кончить(false);
            }
         } catch (Throwable var10) {
         }

         try {
            if (var0.найдиЕды() != null) {
               var0.найдиЕды(null, 0L, false);
            }
         } catch (Throwable var8) {
         }

         try {
            if (var0.запасБлоков() != null) {
               var0.запасБлоков().отпустил();
            }
         } catch (Throwable var7) {
         }

         try {
            var0.flip("ходить за мной", false);
         } catch (Throwable var6) {
         }

         AddonBoryaState.stopOrder(var0);
         cancelAllPhase8Tasks(var0);
         BoryaFoodForageHelper.cancel(var0);
         BoryaPingHelper.cancelPingOrder(var0);
         BoryaSmeltHelper.cancelSmelt(var0);
         BoryaSmeltHelper.cancelFoodDelivery(var0);
         BoryaXpShareHelper.cancelXpDelivery(var0);
         GhastAndCommandFixes.clearComeHereSpot(var0);
         PortalAndDimensionHelper.cancelActiveOrders(var0);
         DragonFightHelper.stopManualFocus(var0);
         BoryaSmartBrain.cancelPendingBoat(var0);

         try {
            var0.setTarget(null);
            var0.stop();
            var0.getNavigation().stop();
         } catch (Throwable var5) {
         }

         stopActiveTasksSafely(var0);
         if (var3) {
            AddonSpeech.speakExact(var0, "Хорошо, хватит! Останавливаюсь, что делаем дальше?", "спокойно", 3, null, var2 != null ? var2.getEyePosition() : null);
         }
      }
   }

   public static void safeTurnSmoothlyToward(BoryaEntity var0, Vec3 var1, float var2) {
      if (!isSilentIncapacitated(var0) && var1 != null) {
         double var3 = var1.x - var0.getX();
         double var5 = var1.z - var0.getZ();
         double var7 = var3 * var3 + var5 * var5;
         if (!(var7 < 0.25)) {
            if (var0.eyes() != null) {
               var0.eyes().смотреть(var1, false);
            }

            float var9 = Math.max(8.0F, Math.min(15.0F, var2 * 0.65F));
            var0.getLookControl().setLookAt(var1.x, var1.y, var1.z, var9, 15.0F);
            float var10 = (float)(Math.toDegrees(Math.atan2(var5, var3)) - 90.0);
            Vec3 var11 = var0.getDeltaMovement();
            double var12 = var11.x * var11.x + var11.z * var11.z;
            if (var0.getNavigation().isDone() && var12 < 0.012) {
               float var14 = Mth.wrapDegrees(var10 - var0.yBodyRot);
               if (Math.abs(var14) > 12.0F) {
                  float var15 = Mth.clamp(var14, -8.0F, 8.0F);
                  var0.yBodyRot += var15;
                  if (Math.abs(var0.yBodyRot - var0.yBodyRotO) > 180.0F) {
                     var0.yBodyRotO = var0.yBodyRot - var15;
                  }
               }

               float var17 = Mth.wrapDegrees(var10 - var0.getYRot());
               if (Math.abs(var17) > 12.0F) {
                  float var16 = Mth.clamp(var17, -9.0F, 9.0F);
                  var0.setYRot(var0.getYRot() + var16);
               }
            }
         }
      }
   }

   public static BlockPos computeSafeCombatFlankPos(BoryaEntity var0, Mob var1, BlockPos var2) {
      if (var0 != null && var1 != null && var2 != null && var0.level() instanceof ServerLevel var3) {
         ServerPlayer var30 = findOwnedNearestPlayer(var3, var0, 8.5);
         if (var30 == null || !var30.isAlive() || var30.isSpectator()) {
            return var2;
         }

         if (var30.distanceToSqr(var1) > 36.0) {
            return var2;
         }

         Vec3 var5 = var30.position();
         Vec3 var6 = var1.position();
         Vec3 var7 = new Vec3(var6.x - var5.x, 0.0, var6.z - var5.z);
         double var8 = var7.length();
         if (var8 < 0.6) {
            return var2;
         }

         Vec3 var10 = var7.scale(1.0 / var8);
         Vec3 var11 = var30.getLookAngle();
         Vec3 var12 = new Vec3(var11.x, 0.0, var11.z);
         double var13 = var12.length();
         if (var13 < 0.05) {
            return var2;
         }

         var12 = var12.scale(1.0 / var13);
         if (var12.dot(var10) < 0.42) {
            return var2;
         }

         Vec3 var15 = new Vec3(-var10.z, 0.0, var10.x);
         Vec3 var16 = new Vec3(var10.z, 0.0, -var10.x);
         Vec3 var17 = var0.position().subtract(var6);
         boolean var18 = var17.x * var15.x + var17.z * var15.z >= 0.0;
         Vec3 var19 = var18 ? var15 : var16;
         Vec3 var20 = var18 ? var16 : var15;
         Vec3[] var21 = new Vec3[]{
            var6.add(var19.scale(2.0)).add(var10.scale(0.6)),
            var6.add(var19.scale(2.2)).add(var10.scale(1.3)),
            var6.add(var20.scale(2.0)).add(var10.scale(0.6)),
            var6.add(var10.scale(2.1))
         };

         for (Vec3 var25 : var21) {
            BlockPos var26 = BlockPos.containing(var25.x, var1.getY(), var25.z);

            for (int var27 = 0; var27 <= 1; var27++) {
               BlockPos var28 = var27 == 0 ? var26 : var26.above();
               if (isSafeCombatFlankStand(var3, var28, var5, var12)) {
                  return var28;
               }

               if (var27 == 1) {
                  BlockPos var29 = var26.below();
                  if (isSafeCombatFlankStand(var3, var29, var5, var12)) {
                     return var29;
                  }
               }
            }
         }

         return var2;
      } else {
         return var2;
      }
   }

   private static boolean isSafeCombatFlankStand(ServerLevel var0, BlockPos var1, Vec3 var2, Vec3 var3) {
      if (!var0.isLoaded(var1)) {
         return false;
      }

      if (var0.getFluidState(var1).isEmpty() && var0.getFluidState(var1.below()).isEmpty()) {
         if (var0.getBlockState(var1).getCollisionShape(var0, var1).isEmpty()
            && var0.getBlockState(var1.above()).getCollisionShape(var0, var1.above()).isEmpty()) {
            BlockState var4 = var0.getBlockState(var1.below());
            if (var4.isFaceSturdy(var0, var1.below(), Direction.UP)
               && !var4.is(Blocks.MAGMA_BLOCK)
               && !var4.is(Blocks.CACTUS)) {
               double var5 = var1.getX() + 0.5 - var2.x;
               double var7 = var1.getZ() + 0.5 - var2.z;
               double var9 = Math.hypot(var5, var7);
               if (var9 < 1.6) {
                  return false;
               }

               if (var9 < 3.6) {
                  double var11 = (var5 * var3.x + var7 * var3.z) / var9;
                  if (var11 > 0.65) {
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
      } else {
         return false;
      }
   }

   public static void tickAntiCrossfireFlank(BoryaEntity var0, ServerLevel var1) {
      if (var0 != null && var1 != null && var0.tickCount % 6 == 0 && !isSilentIncapacitated(var0)) {
         if (var0.tasks() != null && var0.tasks().current() instanceof Fight) {
            ServerPlayer var2 = findOwnedNearestPlayer(var1, var0, 4.2);
            if (var2 != null && var2.isAlive() && !var2.isSpectator()) {
               Vec3 var3 = var2.position();
               Vec3 var4 = var2.getLookAngle();
               Vec3 var5 = new Vec3(var4.x, 0.0, var4.z);
               double var6 = var5.length();
               if (!(var6 < 0.05)) {
                  var5 = var5.scale(1.0 / var6);
                  double var8 = var0.getX() - var3.x;
                  double var10 = var0.getZ() - var3.z;
                  double var12 = Math.hypot(var8, var10);
                  if (!(var12 < 0.4) && !(var12 > 3.5)) {
                     double var14 = (var8 * var5.x + var10 * var5.z) / var12;
                     if (!(var14 < 0.72)) {
                        List var16 = var1.getEntitiesOfClass(
                           Monster.class, var2.getBoundingBox().inflate(6.0), var0x -> var0x != null && var0x.isAlive() && !var0x.isRemoved()
                        );
                        if (!var16.isEmpty()) {
                           Vec3 var17 = new Vec3(-var5.z, 0.0, var5.x);
                           double var18 = var8 * var17.x + var10 * var17.z >= 0.0 ? 1.0 : -1.0;
                           Vec3 var20 = var0.position().add(var17.scale(var18 * 2.1)).add(var5.scale(0.4));
                           BlockPos var21 = BlockPos.containing(var20.x, var0.getY(), var20.z);
                           if (!isSafeCombatFlankStand(var1, var21, var3, var5)) {
                              var20 = var0.position().add(var17.scale(-var18 * 2.1)).add(var5.scale(0.4));
                              var21 = BlockPos.containing(var20.x, var0.getY(), var20.z);
                           }

                           if (isSafeCombatFlankStand(var1, var21, var3, var5)) {
                              var0.sendTo(var21);
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   public static int safeContainerSlotLimit(Container var0) {
      return var0 == null ? 0 : AddonBoryaState.mainBagLimit(var0);
   }

   public static boolean isLivingBoryaFishingHelper(BoryaEntity var0) {
      return var0 != null && var0.isAlive() && !var0.погиб() && !var0.вОбмороке() && !var0.isSleeping();
   }

   public static List<BoryaEntity> filterOwnedBoryaList(List<BoryaEntity> var0, ServerPlayer var1) {
      if (var0 != null && !var0.isEmpty() && var1 != null) {
         ArrayList var2 = new ArrayList(var0.size());

         for (BoryaEntity var4 : var0) {
            if (var4 != null && isLivingBoryaFishingHelper(var4) && BoryaMultiplayerHelper.isOwnedByOrUnowned(var4, var1)) {
               var2.add(var4);
            }
         }

         return var2;
      } else {
         return var0 == null ? List.of() : var0;
      }
   }

   public static boolean isValidBobberOwner(Entity var0) {
      return var0 instanceof BoryaEntity var1 && var1.isAlive() && !var1.погиб() && !var1.вОбмороке();
   }

   public static boolean rejectImpossibleEntityPingAction(BoryaEntity var0, ServerLevel var1, ServerPlayer var2, String var3, Entity var4) {
      if (var0 == null || var1 == null || var3 == null) {
         return false;
      } else if (var0.погиб() || var0.вОбмороке()) {
         return true;
      } else if ("attack".equals(var3) && !canBoryaFight()) {
         AddonSpeech.speakExact(
            var0,
            "Я пока не умею драться — открой навык «Бой» во вкладке Боря (K)!",
            "испуг",
            16,
            null,
            var2 != null ? var2.getEyePosition() : (var4 != null ? var4.getEyePosition() : null)
         );
         return true;
      } else if ("milk".equals(var3) && var4 instanceof AbstractCow var5 && var5.isBaby()) {
         AddonSpeech.speakExact(var0, "это же ещё телёнок, его доить нельзя!", "вопрос", 8, null, var5.getEyePosition());
         return true;
      } else if (!("feed".equals(var3) && var4 instanceof Animal var6) || !var6.isBaby() && var6.getAge() == 0 && var6.canFallInLove()) {
         return false;
      } else {
         AddonSpeech.speakExact(var0, "он сейчас не хочет есть или ещё слишком маленький!", "спокойно", 3, null, var6.getEyePosition());
         return true;
      }
   }

   public static boolean isBlockPosLoaded(ServerLevel var0, BlockPos var1) {
      return var0 != null && var1 != null && var0.isLoaded(var1);
   }

   public static boolean hasDirectPingBlockReach(BoryaEntity var0, ServerLevel var1, BlockPos var2) {
      return var0 != null && var1 != null && var2 != null && var1.isLoaded(var2) ? hasDirectBlockReach(var0, var1, var2, 3.25, 2.8) : false;
   }

   public static void registerLiveBorya(BoryaEntity var0) {
      if (var0 != null && !var0.isRemoved()) {
         UUID var1 = var0.getUUID();
         WeakReference var2 = LIVE_BORYAS.get(var1);
         if (var2 == null || var2.get() != var0) {
            LIVE_BORYAS.put(var1, new WeakReference<>(var0));
         }
      }
   }

   public static void unregisterLiveBorya(BoryaEntity var0) {
      if (var0 != null) {
         LIVE_BORYAS.remove(var0.getUUID());
         PEN_GATE_CACHE.remove(var0.getUUID());
      }
   }

   public static int getLiveBoryaCount() {
      return LIVE_BORYAS.size();
   }

   public static List<BoryaEntity> getLiveBoryasInLevel(ServerLevel var0) {
      if (var0 != null && !LIVE_BORYAS.isEmpty()) {
         ArrayList var1 = new ArrayList(LIVE_BORYAS.size());
         Iterator var2 = LIVE_BORYAS.entrySet().iterator();

         while (var2.hasNext()) {
            Entry var3 = (Entry)var2.next();
            BoryaEntity var4 = var3.getValue() != null ? (BoryaEntity)((WeakReference)var3.getValue()).get() : null;
            if (var4 != null && !var4.isRemoved()) {
               if (var4.level() == var0 && var4.isAlive()) {
                  var1.add(var4);
               }
            } else {
               var2.remove();
            }
         }

         return var1;
      } else {
         return List.of();
      }
   }

   public static List<BoryaEntity> getAllLiveBoryas() {
      if (LIVE_BORYAS.isEmpty()) {
         return List.of();
      }

      ArrayList var0 = new ArrayList(LIVE_BORYAS.size());
      Iterator var1 = LIVE_BORYAS.entrySet().iterator();

      while (var1.hasNext()) {
         Entry var2 = (Entry)var1.next();
         BoryaEntity var3 = var2.getValue() != null ? (BoryaEntity)((WeakReference)var2.getValue()).get() : null;
         if (var3 == null || var3.isRemoved()) {
            var1.remove();
         } else if (var3.isAlive()) {
            var0.add(var3);
         }
      }

      return var0;
   }

   public static BlockPos findBlockEntityNearby(ServerLevel var0, BlockPos var1, int var2, int var3, int var4, Predicate<BlockEntity> var5) {
      if (var0 != null && var1 != null && var5 != null && var2 >= 0) {
         int var6 = var1.getX() - var2 >> 4;
         int var7 = var1.getX() + var2 >> 4;
         int var8 = var1.getZ() - var2 >> 4;
         int var9 = var1.getZ() + var2 >> 4;
         int var10 = var1.getY() - var3;
         int var11 = var1.getY() + var4;
         int var12 = var1.getX() - var2;
         int var13 = var1.getX() + var2;
         int var14 = var1.getZ() - var2;
         int var15 = var1.getZ() + var2;
         BlockPos var16 = null;
         double var17 = Double.MAX_VALUE;
         ServerChunkCache var19 = var0.getChunkSource();

         for (int var20 = var6; var20 <= var7; var20++) {
            for (int var21 = var8; var21 <= var9; var21++) {
               LevelChunk var22 = var19.getChunkNow(var20, var21);
               if (var22 != null) {
                  Map var23 = var22.getBlockEntities();
                  if (!var23.isEmpty()) {
                     for (BlockEntity var25 : var23.values()) {
                        if (var25 != null && !var25.isRemoved()) {
                           BlockPos var26 = var25.getBlockPos();
                           int var27 = var26.getX();
                           int var28 = var26.getY();
                           int var29 = var26.getZ();
                           if (var27 >= var12 && var27 <= var13 && var28 >= var10 && var28 <= var11 && var29 >= var14 && var29 <= var15) {
                              double var30 = var26.distSqr(var1);
                              if (!(var30 >= var17) && var5.test(var25)) {
                                 var17 = var30;
                                 var16 = var26.immutable();
                              }
                           }
                        }
                     }
                  }
               }
            }
         }

         return var16;
      } else {
         return null;
      }
   }

   public static boolean hasBlockEntityNearby(ServerLevel var0, BlockPos var1, int var2, int var3, int var4, Predicate<BlockEntity> var5) {
      if (var0 != null && var1 != null && var5 != null && var2 >= 0) {
         int var6 = var1.getX() - var2 >> 4;
         int var7 = var1.getX() + var2 >> 4;
         int var8 = var1.getZ() - var2 >> 4;
         int var9 = var1.getZ() + var2 >> 4;
         int var10 = var1.getY() - var3;
         int var11 = var1.getY() + var4;
         int var12 = var1.getX() - var2;
         int var13 = var1.getX() + var2;
         int var14 = var1.getZ() - var2;
         int var15 = var1.getZ() + var2;
         ServerChunkCache var16 = var0.getChunkSource();

         for (int var17 = var6; var17 <= var7; var17++) {
            for (int var18 = var8; var18 <= var9; var18++) {
               LevelChunk var19 = var16.getChunkNow(var17, var18);
               if (var19 != null) {
                  Map var20 = var19.getBlockEntities();
                  if (!var20.isEmpty()) {
                     for (BlockEntity var22 : var20.values()) {
                        if (var22 != null && !var22.isRemoved()) {
                           BlockPos var23 = var22.getBlockPos();
                           int var24 = var23.getX();
                           int var25 = var23.getY();
                           int var26 = var23.getZ();
                           if (var24 >= var12 && var24 <= var13 && var25 >= var10 && var25 <= var11 && var26 >= var14 && var26 <= var15 && var5.test(var22)) {
                              return true;
                           }
                        }
                     }
                  }
               }
            }
         }

         return false;
      } else {
         return false;
      }
   }

   public static List<BlockPos> fastScanNearbyFurnaces(ServerLevel var0, BlockPos var1) {
      ArrayList var2 = new ArrayList();
      if (var0 != null && var1 != null) {
         byte var3 = 18;
         int var4 = var1.getX() - var3 >> 4;
         int var5 = var1.getX() + var3 >> 4;
         int var6 = var1.getZ() - var3 >> 4;
         int var7 = var1.getZ() + var3 >> 4;
         int var8 = var1.getY() - 4;
         int var9 = var1.getY() + 6;
         int var10 = var1.getX() - var3;
         int var11 = var1.getX() + var3;
         int var12 = var1.getZ() - var3;
         int var13 = var1.getZ() + var3;
         ServerChunkCache var14 = var0.getChunkSource();

         for (int var15 = var4; var15 <= var5; var15++) {
            for (int var16 = var6; var16 <= var7; var16++) {
               LevelChunk var17 = var14.getChunkNow(var15, var16);
               if (var17 != null) {
                  Map var18 = var17.getBlockEntities();
                  if (!var18.isEmpty()) {
                     for (BlockEntity var20 : var18.values()) {
                        if (var20 instanceof AbstractFurnaceBlockEntity && !var20.isRemoved()) {
                           BlockPos var21 = var20.getBlockPos();
                           int var22 = var21.getX();
                           int var23 = var21.getY();
                           int var24 = var21.getZ();
                           if (var22 >= var10 && var22 <= var11 && var23 >= var8 && var23 <= var9 && var24 >= var12 && var24 <= var13) {
                              var2.add(var21.immutable());
                           }
                        }
                     }
                  }
               }
            }
         }

         var2.sort((var1x, var2x) -> Double.compare(var1x.distSqr(var1), var2x.distSqr(var1)));
         return var2;
      } else {
         return var2;
      }
   }

   public static synchronized int scaleAndThrottleAddonXp(MinecraftServer var0, AddonBranch var1, int var2) {
      if (var2 <= 0 || var1 == null) {
         return var2;
      }

      if (var1 != AddonBranch.FRIEND) {
         return var2;
      }

      long var3 = 0L;

      try {
         if (var0 != null && var0.method_30002() != null) {
            var3 = var0.method_30002().getGameTime();
         }
      } catch (Throwable var8) {
      }

      if (friendXpWindowStartTick < 0L || var3 < friendXpWindowStartTick || var3 - friendXpWindowStartTick >= 2400L) {
         friendXpWindowStartTick = var3;
         friendXpGrantedInWindow = 0;
      }

      int var5 = 10 - friendXpGrantedInWindow;
      if (var5 <= 0) {
         return 0;
      }

      friendXpFraction += var2 * 0.35;
      int var6 = (int)Math.floor(friendXpFraction);
      if (var6 <= 0) {
         return 0;
      }

      int var7 = Math.min(var6, var5);
      friendXpFraction -= var6;
      friendXpGrantedInWindow += var7;
      return var7;
   }

   public static synchronized void resetFriendXpPacing() {
      friendXpFraction = 0.0;
      friendXpWindowStartTick = -1L;
      friendXpGrantedInWindow = 0;
   }

   public static void disableRandomSlitPupilWeight() {
      if (!slitWeightCleared) {
         slitWeightCleared = true;

         try {
            Field var0 = FacePanel.class.getDeclaredField("trickWeights");
            var0.setAccessible(true);
            if (var0.get(null) instanceof float[] var2 && var2.length >= 4) {
               var2[3] = 0.0F;
            }
         } catch (Throwable var3) {
         }

         setStaticFloatField(FacePanel.class, "blinkEvery", 1.85F);
         setStaticFloatField(FacePanel.class, "doubleBlink", 28.0F);
         setStaticFloatField(FacePanel.class, "blinkOnTurn", 11.0F);
      }
   }

   private static void setStaticFloatField(Class<?> var0, String var1, float var2) {
      try {
         Field var3 = var0.getDeclaredField(var1);
         var3.setAccessible(true);
         var3.setFloat(null, var2);
      } catch (Throwable var4) {
      }
   }

   public static int sanitizeEyeTrick(int var0) {
      disableRandomSlitPupilWeight();
      return var0 == 4 ? 0 : var0;
   }

   public static String sanitizeSpeechText(String var0) {
      if (var0 == null || var0.isEmpty()) {
         return var0;
      }

      if (var0.contains("уютная стоянка")) {
         return "О, верстак или печка. Тут можно обустроиться!";
      }

      if (var0.contains("аккуратное место") && var0.contains("Сундук")) {
         return "Сундук! Будет куда лут сложить.";
      }

      if (var0.contains("глаза расширились")) {
         return "Ого, алмаз! Крутая находка, береги его!";
      }

      if (var0.contains("чуть дёргает лапой")) {
         return "О, перо или нитка. Аж лапой потыкать хочется!";
      }

      if (var0.contains("Древние обломки / незерит")) {
         return "Ого, незерит! Вот это редкая штука!";
      }

      if (var0.contains("булава / тяжёлое ядро")) {
         return "Ничего себе, булава! Таким сверху как жахнешь!";
      }

      if (var0.contains("уши встали торчком")) {
         return "О, рыбка! Я ничего не прошу, просто смотрю...";
      }

      if (var0.contains("глаза блестят") && var0.contains("ТОРТ")) {
         return "О, торт! Праздник что ли? Мне хоть кусочек!";
      }

      if (var0.contains("морщит нос")) {
         return "Фу, ну и гадость. Я такое точно есть не буду!";
      }

      if (var0.contains("принюхивается") && var0.contains("цветочек")) {
         return "Прикольный цветок, хорошо пахнет!";
      }

      if (var0.contains("Косточка / костная мука")) {
         return "О, кость! Можно волка приручить или грядки ускорить.";
      }

      if (var0.contains("мох / азалия")) {
         return "Мягкий мох, по такому приятно бегать!";
      }

      if (var0.contains("вечерних посиделок")) {
         return "О, свечка! Неплохо смотрится.";
      }

      if (var0.contains("Самое уютное место на свете")) {
         return "Красивое розовое дерево! Сакура классная.";
      }

      if (var0.contains("аж на душу теплеет")) {
         return "Фонарик! Гораздо красивее обычного факела.";
      }

      if (var0.contains("люблю, когда всё аккуратно")) {
         return "Хороший блок для стройки, ровно ложится.";
      }

      if (var0.contains("Трещит так уютно")) {
         return "О, костёр! Тепло от него и трещит приятно.";
      }

      String var1 = var0;
      if (var1.indexOf(42) >= 0) {
         var1 = var1.replaceAll("\\*[^*]{1,48}\\*", "").replaceAll("\\s+", " ").trim();
      }

      if (var1.contains(" / ")) {
         var1 = var1.replace(" / ", " или ");
      }

      if (var1.contains(" — ")) {
         var1 = var1.replace(" — ", ", ");
      }

      return var1;
   }

   public static void markPlayerChatInteraction(BoryaEntity var0) {
      if (var0 != null && var0.level() != null) {
         LAST_PLAYER_CHAT_TICK.put(var0.getUUID(), var0.level().getGameTime());
      }
   }

   private static boolean isRecentPlayerChat(Mob var0, long var1) {
      if (var0 == null) {
         return false;
      }

      long var3 = LAST_PLAYER_CHAT_TICK.getOrDefault(var0.getUUID(), -9999L);
      return var1 - var3 <= 100L;
   }

   public static boolean shouldBlockBubbleLine(Mob var0, Bubble var1, Lines.Фраза var2, String var3) {
      if (!(var0 != null && var0.level() instanceof ServerLevel var4)) {
         return false;
      }

      if (Boolean.TRUE.equals(AI_SPEECH_PASS.get())) {
         return false;
      }

      long var20 = var4.getGameTime();
      String var7 = null;

      try {
         var7 = var2 != null ? var2.текст() : null;
      } catch (Throwable var19) {
      }

      String var8 = var7 != null ? var7.toLowerCase(Locale.ROOT).replace('ё', 'е').trim() : "";
      if (!var8.isEmpty()
         && var0 instanceof BoryaEntity var9
         && !var8.contains("пойду прямо за тобой")
         && !var8.contains("вместе с тобой")
         && (
            var8.contains("туда нельзя")
               || var8.contains("порталы меня не пускают")
               || var8.contains("я с тобой не смогу")
               || var8.contains("без меня пойдешь")
               || var8.contains("туда мне не пройти")
               || var8.contains("портал") && var8.contains("не работают")
         )) {
         BlockPos var23 = PortalAndDimensionHelper.findNearestAnyPortal(var4, var9.blockPosition(), var9.blockPosition(), 28);
         boolean var25 = var23 != null
            && (var4.getBlockState(var23).is(Blocks.END_PORTAL) || var4.getBlockState(var23).is(Blocks.END_GATEWAY));
         String var26 = var25 ? "Ого, портал в Энд открылся! Прыгай — я пойду прямо за тобой!" : "Портал открыт! Не переживай, я пойду туда вместе с тобой!";
         recordSpoken(var0.getUUID(), var8, var20);
         AddonSpeech.speakExact(var9, var26, "радость", 9, null, null);
         return true;
      } else {
         if (isRecentPlayerChat(var0, var20)) {
            recordSpoken(var0.getUUID(), var8, var20);
            return false;
         }

         boolean var21 = false;
         if (var3 != null) {
            String var10 = var3.toLowerCase(Locale.ROOT);
            var21 = var10.contains("first_meet")
               || var10.contains("chat")
               || var10.contains("reply")
               || var10.contains("wheel")
               || var10.contains("hurt")
               || var10.contains("death")
               || var10.contains("revive")
               || var10.contains("creeper")
               || var10.contains("fight")
               || var10.contains("task")
               || var10.contains("give")
               || var10.contains("gift")
               || var10.contains("item")
               || var10.contains("block")
               || var10.contains("mob")
               || var10.contains("inspect")
               || var10.contains("curios")
               || var10.contains("eat")
               || var10.contains("cook")
               || var10.contains("sleep")
               || var10.contains("home")
               || var10.contains("mine")
               || var10.contains("wood");
         }

         boolean var22 = var21
            || var8.contains("крипер")
            || var8.contains("лава")
            || var8.contains("горю")
            || var8.contains("больно")
            || var8.contains("мало здоров")
            || var8.contains("сердечек почти нет")
            || var8.contains("осторожно")
            || var8.contains("прикрываю")
            || var8.contains("патрон")
            || var8.contains("перезаряж")
            || var8.contains("в атаку")
            || var8.contains("не буду ломать")
            || var8.contains("навык")
            || var8.contains("дневник")
            || var8.contains("подбросил монетку")
            || var8.contains("уже бегу")
            || var8.contains("понял")
            || var8.contains("принято")
            || var8.contains("запрыгиваю")
            || var8.contains("достал пушку")
            || var8.contains("спасибо")
            || var8.contains("вот,")
            || var8.contains("держи")
            || var8.contains("еды")
            || var8.contains("дичь")
            || var8.contains("ягоды")
            || var8.contains("что это")
            || var8.contains("блок")
            || var8.contains("руда")
            || var8.contains("сундук")
            || var8.contains("печк")
            || var8.contains("кроват")
            || var8.contains("дом");
         if (var22) {
            recordSpoken(var0.getUUID(), var8, var20);
            return false;
         }

         if (!var8.isEmpty()) {
            boolean var11 = var4.dimension().equals(Level.OVERWORLD);
            long var12 = var4.getDayTime() % 24000L;
            boolean var14 = var4.canSeeSky(var0.blockPosition().above());
            boolean var15 = var0.isInPowderSnow
               || var0.isFreezing()
               || var4.getBlockState(var0.blockPosition()).is(Blocks.POWDER_SNOW)
               || var4.getBlockState(var0.blockPosition().above()).is(Blocks.POWDER_SNOW);
            if (var15 && (var8.contains("жар") || var8.contains("пекло") || var8.contains("горяч") || var8.contains("подпал"))) {
               return true;
            }

            if (var8.contains("закат") && (!var11 || !var14 || var12 < 11400L || var12 > 13500L)) {
               return true;
            }

            if ((var8.contains("рассвет") || var8.contains("солнце встало") || var8.contains("солнце взошло") || var8.contains("доброе утро"))
               && (!var11 || !var14 || var12 > 2600L && var12 < 22800L)) {
               return true;
            }

            if ((var8.contains("звезд") || var8.contains("луна яркая")) && (!var11 || !var14 || var4.isRaining() || var12 < 13200L || var12 > 22500L)) {
               return true;
            }

            if ((var8.contains("дождь по крыше") || var8.contains("на улице ливень") || var8.contains("гроза началась"))
               && (!var11 || !var4.isRaining() && !var4.isThundering())) {
               return true;
            }

            String var16 = LAST_SPEECH_TEXT.get(var0.getUUID());
            long var17 = LAST_SPEECH_TEXT_TICK.getOrDefault(var0.getUUID(), -9999L);
            if (var8.equals(var16) && var20 - var17 < 700L) {
               return true;
            }
         }

         long var24 = LAST_AMBIENT_SPEECH_TICK.getOrDefault(var0.getUUID(), -9999L);
         if (var20 - var24 < 60L) {
            return true;
         }

         recordSpoken(var0.getUUID(), var8, var20);
         return false;
      }
   }

   private static void recordSpoken(UUID var0, String var1, long var2) {
      LAST_AMBIENT_SPEECH_TICK.put(var0, var2);
      if (var1 != null && !var1.isEmpty()) {
         LAST_SPEECH_TEXT.put(var0, var1);
         LAST_SPEECH_TEXT_TICK.put(var0, var2);
      }
   }

   public static boolean wouldBlockScriptedSpeech(Mob var0, String var1) {
      if (shouldMuteScriptedSpeech()) {
         return true;
      }

      if (var0 != null && var1 != null && !var1.isBlank() && var0.level() instanceof ServerLevel var2) {
         long var9 = var2.getGameTime();
         if (isRecentPlayerChat(var0, var9)) {
            return false;
         }

         String var5 = var1.toLowerCase(Locale.ROOT).replace('ё', 'е').trim();
         String var6 = LAST_SPEECH_TEXT.get(var0.getUUID());
         long var7 = LAST_SPEECH_TEXT_TICK.getOrDefault(var0.getUUID(), -9999L);
         return var5.equals(var6) && var9 - var7 < 700L;
      } else {
         return false;
      }
   }

   public static void echoBubbleLineToChat(Mob var0, String var1) {
   }

   public static boolean shouldBlockContextOrSpamString(Mob var0, Bubble var1, String var2) {
      return false;
   }

   private static final class AnimatedEatSession {
      ItemStack savedMainHand = ItemStack.EMPTY;
      ItemStack propFood = ItemStack.EMPTY;
      int bagSlot = -1;
      boolean fromMainHand = false;
      int ticksChewed = 0;
      int totalChewTicks = 32;
      String speakAfter = null;
      Vec3 lookAt = null;
   }

   private static final class BrainWatch {
      double lastX;
      double lastY;
      double lastZ;
      long stalledSinceTick;
   }

   private static final class ComeHereStuckWatch {
      double lastX;
      double lastY;
      double lastZ;
      long lastProgressTick;
      long lastSendToTick;
   }

   private static final class GateTracker {
      BlockPos gatePos;
      BlockPos entryPos;
      Vec3 insideTarget;
      long openedTick;
      long expiresTick;
      boolean steppedIntoGate;
      boolean herdMode;
   }

   private static final class HitThrottle {
      long lastHitTick = -9999L;
      long nextSpeakTick = -9999L;
      int recentHits = 0;
   }

   private static final class PlayerActivity {
      final ArrayDeque<Long> placeTicks = new ArrayDeque<>();
      final ArrayDeque<Long> breakTicks = new ArrayDeque<>();
      long lastPlaceTick = -9999L;
      long lastBreakTick = -9999L;
      final double[] sampleX = new double[6];
      final double[] sampleZ = new double[6];
      final long[] sampleTick = new long[6];
      int sampleCount = 0;
      int sampleHead = 0;
      long lastSampleGameTick = -9999L;
   }
}

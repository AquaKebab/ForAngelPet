package com.boryaaddon.ai;

import java.util.Map;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.world.Container;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.cow.AbstractCow;
import net.minecraft.world.entity.animal.sheep.Sheep;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ButtonBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.level.block.LeverBlock;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.core.registries.BuiltInRegistries;

public final class BoryaPingHelper {
   public static final int TARGET_BLOCK = 0;
   public static final int TARGET_ENTITY = 1;
   private static final Random RNG = new Random();
   private static final Map<UUID, BoryaPingHelper.PingOrder> ACTIVE_ORDERS = new ConcurrentHashMap<>();
   private static final Map<UUID, BoryaPingHelper.PingMarker> ACTIVE_MARKERS = new ConcurrentHashMap<>();

   private BoryaPingHelper() {
   }

   public static void clearAll() {
      ACTIVE_ORDERS.clear();
      ACTIVE_MARKERS.clear();
   }

   public static boolean hasActivePingOrder(BoryaEntity var0) {
      return var0 != null && ACTIVE_ORDERS.containsKey(var0.getUUID());
   }

   public static boolean isAttackingAny(BoryaEntity var0) {
      if (var0 == null) {
         return false;
      }

      BoryaPingHelper.PingOrder var1 = ACTIVE_ORDERS.get(var0.getUUID());
      return var1 != null && "attack".equals(var1.actionId);
   }

   public static boolean isInCloseCombat(BoryaEntity var0, ServerLevel var1) {
      if (var0 != null && var1 != null) {
         BoryaPingHelper.PingOrder var2 = ACTIVE_ORDERS.get(var0.getUUID());
         if (var2 != null && "attack".equals(var2.actionId) && var2.entityUuid != null) {
            Entity var3 = var1.getEntity(var2.entityUuid);
            return var3 != null && var3.isAlive() && var0.distanceToSqr(var3) <= 12.25;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   public static boolean isAttackingEntity(BoryaEntity var0, Entity var1) {
      if (var0 != null && var1 != null) {
         BoryaPingHelper.PingOrder var2 = ACTIVE_ORDERS.get(var0.getUUID());
         return var2 != null && "attack".equals(var2.actionId) && var2.entityUuid != null && var2.entityUuid.equals(var1.getUUID());
      } else {
         return false;
      }
   }

   public static void cancelPingOrder(BoryaEntity var0) {
      CoreBugFixHooks.onPingOrderCancelling(var0);
      if (var0 != null) {
         BoryaPingHelper.PingOrder var1 = ACTIVE_ORDERS.remove(var0.getUUID());
         if (var1 != null) {
            var0.setSprinting(false);
            if (var1.funStarted) {
               var0.setShiftKeyDown(false);
            }
         }
      }
   }

   public static void performMeleeStrike(BoryaEntity var0, ServerLevel var1, LivingEntity var2) {
      BoryaCombatHelper.tryHumanMeleeStrike(var0, var1, var2, 42.0F);
   }

   public static Vec3 getActivePingTargetVec(BoryaEntity var0, ServerLevel var1) {
      if (var0 != null && var1 != null) {
         BoryaPingHelper.PingOrder var2 = ACTIVE_ORDERS.get(var0.getUUID());
         if (var2 == null) {
            return null;
         } else if (var2.targetKind == 1 && var2.entityUuid != null) {
            Entity var3 = var1.getEntity(var2.entityUuid);
            return var3 != null && var3.isAlive() ? var3.position() : null;
         } else {
            return var2.blockPos != null ? Vec3.atCenterOf(var2.blockPos) : null;
         }
      } else {
         return null;
      }
   }

   public static void handlePingAction(ServerPlayer var0, int var1, int var2, BlockPos var3, String var4) {
      if (CoreBugFixHooks.validatePingPacket(var0, var1, var3)) {
         if (!CoreBugFixHooks.handleCustomPingAction(var0, var1, var3, var4)) {
            if (var0 != null && var4 != null && !var4.isEmpty()) {
               if (var0.level() instanceof ServerLevel var5) {
                  BoryaEntity var15 = findNearbyBorya(var5, var0, 36.0);
                  if (var15 != null) {
                     long var7 = var5.getGameTime();
                     Entity var9 = var1 == 1 ? var5.getEntity(var2) : null;
                     if (var1 != 1 || var9 != null && var9.isAlive()) {
                        if (var1 != 0 || var3 != null && !(var3.distSqr(var0.blockPosition()) > 676.0)) {
                           if (var9 == null || !(var0.distanceToSqr(var9) > 676.0)) {
                              BoryaPingHelper.PingMarker var10 = new BoryaPingHelper.PingMarker();
                              var10.targetKind = var1;
                              var10.entityUuid = var9 != null ? var9.getUUID() : null;
                              var10.blockPos = var3;
                              var10.untilTick = var7 + 70L;
                              ACTIVE_MARKERS.put(var15.getUUID(), var10);
                              Vec3 var11 = var9 != null
                                 ? var9.position().add(0.0, var9.getBbHeight() * 0.65, 0.0)
                                 : Vec3.atCenterOf(var3).add(0.0, 0.55, 0.0);
                              spawnPingParticles(var5, var11, true);
                              var5.playSound(null, BlockPos.containing(var11), SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 0.45F, 1.48F);
                              PortalAndDimensionHelper.facePointSmoothly(var15, var11);
                              var15.eyes().разглядывать(var11, 65);
                              switch (var4) {
                                 case "inspect":
                                    handleInspect(var15, var5, var0, var1, var9, var3);
                                    break;
                                 case "come_here":
                                    cancelPingOrder(var15);
                                    CoreBugFixHooks.handleComeHerePingDispatch(var15, var5, var0, var1, var3);
                                    return;
                                 case "barter":
                                    cancelPingOrder(var15);
                                    PiglinBarterHelper.requestBarter(var15, var5, var0);
                                    break;
                                 case "board_boat":
                                    cancelPingOrder(var15);
                                    BoryaSmartBrain.toggleBoatCommand(var15, var5, var0);
                                    break;
                                 case "enter_portal":
                                    cancelPingOrder(var15);
                                    boolean var16 = var3 != null && var5.getBlockState(var3).getBlock() == Blocks.END_PORTAL;
                                    PortalAndDimensionHelper.requestEnterPortal(var15, var5, var0, !var16, var16);
                                    break;
                                 case "sort_chest":
                                    cancelPingOrder(var15);
                                    if (var3 != null) {
                                       AddonBoryaState.Data var14 = AddonBoryaState.of(var15);
                                       var14.sortSpecificChestPos = var3;
                                       AddonBoryaState.startOrder(var15, AddonBoryaState.Order.SORT_CHESTS, var7 + 2400L);
                                       AddonSpeech.speakExact(var15, "Понял, сейчас наведу порядок в этом сундуке!", "радость", 9, null, var11);
                                    }
                                    break;
                                 case "smelt_ore":
                                    cancelPingOrder(var15);
                                    BoryaSmeltHelper.requestSmeltOrder(var15, var5, var0, var3, "ore");
                                    break;
                                 case "smelt_food":
                                    cancelPingOrder(var15);
                                    BoryaSmeltHelper.requestSmeltOrder(var15, var5, var0, var3, "food");
                                    break;
                                 case "smelt_collect":
                                    cancelPingOrder(var15);
                                    BoryaSmeltHelper.requestSmeltOrder(var15, var5, var0, var3, "collect");
                                    break;
                                 case "smelt_fuel":
                                    cancelPingOrder(var15);
                                    BoryaSmeltHelper.requestSmeltOrder(var15, var5, var0, var3, "fuel");
                                    break;
                                 case "attack":
                                 case "shear":
                                 case "milk":
                                 case "feed":
                                 case "pickup_item":
                                 case "mine_block":
                                 case "toggle_block":
                                 case "stash_chest":
                                 case "fun_bed_jump":
                                 case "fun_ring_bell":
                                 case "fun_play_note":
                                 case "fun_dance":
                                 case "fun_warm_paws":
                                 case "fun_slime_bounce":
                                 case "fun_sniff_cake":
                                 case "fun_chime_amethyst":
                                 case "fun_pumpkin_face":
                                 case "fun_greet_pet":
                                 case "fun_wave_villager":
                                    if (!preCheckActionPossible(var15, var5, var0, var4, var9, var3, var11)) {
                                       return;
                                    }

                                    startTimedPingOrder(var15, var5, var0, var4, var1, var9, var3, var11, var7);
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

   private static void handleInspect(BoryaEntity var0, ServerLevel var1, ServerPlayer var2, int var3, Entity var4, BlockPos var5) {
      BoryaInspectDialogueHelper.handlePingInspect(var0, var1, var2, var3, var4, var5);
   }

   private static boolean preCheckActionPossible(
      BoryaEntity var0, ServerLevel var1, ServerPlayer var2, String var3, Entity var4, BlockPos var5, Vec3 var6
   ) {
      if (CoreBugFixHooks.rejectImpossiblePingAction(var0, var1, var2, var3, var5)) {
         return false;
      }

      if (CoreBugFixHooks.rejectImpossibleEntityPingAction(var0, var1, var2, var3, var4)) {
         return false;
      }

      if ("attack".equals(var3)) {
         if (!(var4 instanceof LivingEntity) || var4 instanceof Player || var4 instanceof BoryaEntity || var4 instanceof ArmorStand) {
            return false;
         }
      } else if ("shear".equals(var3)) {
         if (!(var4 instanceof Sheep var13) || !var13.readyForShearing()) {
            AddonSpeech.speakExact(var0, "Эту овечку сейчас не подстричь — шерсть ещё не отросла!", "вопрос", 8, null, var6);
            return false;
         }

         if (!hasItemInHandOrBag(var0, Items.SHEARS)) {
            AddonSpeech.speakExact(var0, "Рад бы подстричь, но у меня нет ножниц! Кинь ножницы — сразу сделаю!", "вопрос", 8, null, var6);
            return false;
         }
      } else if ("milk".equals(var3)) {
         if (!(var4 instanceof AbstractCow)) {
            return false;
         }

         if (!hasItemInHandOrBag(var0, Items.BUCKET)) {
            AddonSpeech.speakExact(var0, "Чтобы подоить, мне нужно пустое ведро! Кинь ведро — и сразу сделаю!", "вопрос", 8, null, var6);
            return false;
         }
      } else if ("feed".equals(var3)) {
         if (!(var4 instanceof Animal var12)) {
            return false;
         }

         if (!hasBreedingFoodFor(var0, var12)) {
            AddonSpeech.speakExact(var0, "У меня в мешке нет подходящего корма для неё! Поделишься едой для зверушки?", "вопрос", 8, null, var6);
            return false;
         }
      } else if ("mine_block".equals(var3) && var5 != null) {
         BlockState var11 = var1.getBlockState(var5);
         float var14 = var11.getDestroySpeed(var1, var5);
         if (var11.isAir() || var14 < 0.0F) {
            AddonSpeech.speakExact(var0, "Этот блок вообще неразрушимый — даже пытаться бесполезно!", "вопрос", 6, null, var6);
            return false;
         }

         String var15 = BuiltInRegistries.BLOCK.getKey(var11.getBlock()).getPath();
         boolean var10 = var11.requiresCorrectToolForDrops() || var15.contains("ore") || var15.contains("stone") || var15.contains("deepslate") || var15.contains("obsidian");
         if (var10 && !BoryaSmartBrain.hasRealPickaxe(var0)) {
            AddonSpeech.speakExact(var0, "Чтобы добыть это, нужна кирка, а у меня её нет! Кинь кирку — сразу раскопаю!", "вопрос", 8, null, var6);
            return false;
         }
      } else if ("toggle_block".equals(var3) && var5 != null) {
         BlockState var7 = var1.getBlockState(var5);
         if (var7.getBlock() instanceof DoorBlock var8 && !var8.type().comp_1471()) {
            AddonSpeech.speakExact(var0, "Это железная дверь — руками её не открыть, нужен рычаг или кнопка!", "вопрос", 8, null, var6);
            return false;
         }
      }

      return true;
   }

   private static void startTimedPingOrder(
      BoryaEntity var0, ServerLevel var1, ServerPlayer var2, String var3, int var4, Entity var5, BlockPos var6, Vec3 var7, long var8
   ) {
      CoreBugFixHooks.onStartingPingOrder(var0, var1, var2);
      PortalAndDimensionHelper.cancelActiveOrders(var0);
      PiglinBarterHelper.stopBarter(var0, null, false);
      DragonFightHelper.stopManualFocus(var0);
      BoryaSmeltHelper.cancelSmelt(var0);
      CoopHuntHelper.cancelHunt(var0);
      AddonBoryaState.stopOrder(var0);
      GhastAndCommandFixes.clearComeHereSpot(var0);
      PortalAndDimensionHelper.interruptCompetingTasks(var0);
      var0.stop();
      BoryaSmartBrain.setExplicitStayMode(var0, false);
      PortalAndDimensionHelper.markPlayerCommandPriority(var0, var8, 360L);
      BoryaPingHelper.PingOrder var10 = new BoryaPingHelper.PingOrder();
      var10.actionId = var3;
      var10.targetKind = var4;
      var10.entityUuid = var5 != null ? var5.getUUID() : null;
      var10.blockPos = var6;
      var10.playerUuid = var2.getUUID();
      var10.startedTick = var8;
      var10.untilTick = "attack".equals(var3) ? var8 + 480L : var8 + 340L;
      ACTIVE_ORDERS.put(var0.getUUID(), var10);
      String var11;
      byte var12;
      String var13;
      switch (var3) {
         case "attack":
            BoryaCombatHelper.ensureMeleeWeaponEquipped(var0);
            var11 = !(var5 instanceof Monster) && !(var5 instanceof Enemy) ? "Понял, сейчас разберусь с целью!" : "Понял, беру этого врага на себя!";
            var12 = 17;
            var13 = "радость";
            break;
         case "shear":
            var11 = "Бегу стричь овечку! Ножницы наготове!";
            var12 = 4;
            var13 = "радость";
            break;
         case "milk":
            var11 = "Сейчас надою свежего молока!";
            var12 = 9;
            var13 = "радость";
            break;
         case "feed":
            var11 = "Угощу зверушку вкусняшкой, уже иду!";
            var12 = 4;
            var13 = "радость";
            break;
         case "pickup_item":
            var11 = "Вижу добычу — сейчас подберу!";
            var12 = 9;
            var13 = "радость";
            break;
         case "mine_block":
            var11 = "Вижу блок, бегу добывать!";
            var12 = 3;
            var13 = "радость";
            break;
         case "toggle_block":
            var11 = "Сейчас открою / нажму!";
            var12 = 3;
            var13 = "спокойно";
            break;
         case "stash_chest":
            var11 = "Сбегаю скину лишнее в этот сундук!";
            var12 = 9;
            var13 = "спокойно";
            break;
         case "fun_bed_jump":
            var11 = "О, на кровати попрыгать?! Бегу!!";
            var12 = 9;
            var13 = "радость";
            break;
         case "fun_ring_bell":
            var11 = "Сейчас как звякну в колокол!!";
            var12 = 9;
            var13 = "радость";
            break;
         case "fun_play_note":
            var11 = "Сейчас сыграю маленькую песенку!";
            var12 = 4;
            var13 = "радость";
            break;
         case "fun_dance":
            var11 = "О, время танцев!! Бегу к проигрывателю!";
            var12 = 9;
            var13 = "радость";
            break;
         case "fun_warm_paws":
            var11 = "О, у костра погреться — с удовольствием!";
            var12 = 4;
            var13 = "спокойно";
            break;
         case "fun_slime_bounce":
            var11 = "Батут из слизи!! Бегу прыгать!!";
            var12 = 9;
            var13 = "радость";
            break;
         case "fun_sniff_cake":
            var11 = "ТОРТ?! Бегу поближе посмотреть!!";
            var12 = 9;
            var13 = "радость";
            break;
         case "fun_chime_amethyst":
            var11 = "Обожаю, как аметист звенит — сейчас постучу!";
            var12 = 6;
            var13 = "радость";
            break;
         case "fun_pumpkin_face":
            var11 = "Хех, сейчас проверю, кто страшнее — я или тыква!";
            var12 = 4;
            var13 = "радость";
            break;
         case "fun_greet_pet":
         case "fun_wave_villager":
            var11 = "Сейчас подойду поздороваюсь!";
            var12 = 4;
            var13 = "радость";
            break;
         default:
            var11 = "Понял, уже иду!";
            var12 = 9;
            var13 = "радость";
      }

      AddonSpeech.speakExact(var0, var11, var13, var12, null, var7);
      if ("attack".equals(var3) && var5 != null) {
         var10.attackCooldown = 8;
         var10.lastRepathTick = var8;
         var10.lastPathX = var5.getX();
         var10.lastPathZ = var5.getZ();
         var0.setSprinting(false);
         var0.getNavigation().moveTo(var5, 1.05);
      } else {
         var0.getNavigation().moveTo(var7.x, var7.y, var7.z, 1.05);
      }
   }

   public static void tick(BoryaEntity var0, ServerLevel var1, long var2) {
      if (var0 != null && var1 != null) {
         if (BoryaCombatHelper.isIncapacitated(var0)) {
            cancelPingOrder(var0);
         } else {
            UUID var4 = var0.getUUID();
            BoryaPingHelper.PingMarker var5 = ACTIVE_MARKERS.get(var4);
            if (var5 != null) {
               if (var2 > var5.untilTick) {
                  ACTIVE_MARKERS.remove(var4);
               } else if (var2 % 6L == 0L) {
                  Vec3 var6 = null;
                  if (var5.targetKind == 1 && var5.entityUuid != null) {
                     Entity var7 = var1.getEntity(var5.entityUuid);
                     if (var7 != null && var7.isAlive()) {
                        var6 = var7.position().add(0.0, var7.getBbHeight() + 0.35, 0.0);
                     }
                  } else if (var5.blockPos != null) {
                     var6 = Vec3.atCenterOf(var5.blockPos).add(0.0, 0.65, 0.0);
                  }

                  if (var6 != null) {
                     spawnPingParticles(var1, var6, false);
                  }
               }
            }

            BoryaPingHelper.PingOrder var10 = ACTIVE_ORDERS.get(var4);
            if (var10 != null) {
               if (var2 > var10.untilTick) {
                  cancelPingOrder(var0);
                  var0.getNavigation().stop();
                  if (!var10.funStarted) {
                     AddonSpeech.speakExact(var0, "Не успел добраться до метки — покажи ещё раз поближе!", "вопрос", 8, null, null);
                  }
               } else {
                  ServerPlayer var11 = var10.playerUuid != null && var1.getEntity(var10.playerUuid) instanceof ServerPlayer var8 ? var8 : null;
                  if (var10.targetKind == 1) {
                     tickEntityPingOrder(var0, var1, var11, var10, var2);
                  } else {
                     tickBlockPingOrder(var0, var1, var11, var10, var2);
                  }
               }
            }
         }
      }
   }

   private static void tickEntityPingOrder(BoryaEntity var0, ServerLevel var1, ServerPlayer var2, BoryaPingHelper.PingOrder var3, long var4) {
      Entity var6 = var3.entityUuid != null ? var1.getEntity(var3.entityUuid) : null;
      if (var6 != null && var6.isAlive()) {
         double var7 = var0.distanceToSqr(var6);
         if ("attack".equals(var3.actionId)) {
            BoryaCombatHelper.ensureMeleeWeaponEquipped(var0);
            var0.setSprinting(false);
            double var24 = 2.3 + var6.getBbWidth() * 0.45;
            double var26 = Math.max(1.85, var24 - 0.35);
            double var27 = var24 + 0.45;
            double var15 = Math.abs(var0.getY() - var6.getY());
            double var17 = Math.max(2.3, var6.getBbHeight() + 1.0);
            if (var7 <= 25.0) {
               BoryaCombatHelper.turnSmoothlyToward(var0, var6.getEyePosition(), 14.0F);
            }

            if (var3.attackCooldown > 0) {
               var3.attackCooldown--;
            }

            if (var7 <= var24 * var24 && var15 <= var17) {
               if (!var3.enteredMelee) {
                  var3.enteredMelee = true;
                  var3.attackCooldown = Math.max(var3.attackCooldown, 7);
               }

               if (var7 <= var26 * var26) {
                  var0.getNavigation().stop();
               }

               if (var3.attackCooldown <= 0 && var6 instanceof LivingEntity var28 && BoryaCombatHelper.tryHumanMeleeStrike(var0, var1, var28, 36.0F)) {
                  var3.attackCooldown = BoryaCombatHelper.getMeleeCooldownTicks(var0);
                  var3.untilTick = Math.max(var3.untilTick, var4 + 260L);
               }
            } else {
               if (var7 > var27 * var27) {
                  var3.enteredMelee = false;
               }

               double var19 = (var6.getX() - var3.lastPathX) * (var6.getX() - var3.lastPathX)
                  + (var6.getZ() - var3.lastPathZ) * (var6.getZ() - var3.lastPathZ);
               if (var0.getNavigation().isDone() || var19 >= 4.84 || var4 - var3.lastRepathTick >= 18L) {
                  var3.lastRepathTick = var4;
                  var3.lastPathX = var6.getX();
                  var3.lastPathZ = var6.getZ();
                  double var21 = var7 > 25.0 ? 1.08 : 0.98;
                  var0.getNavigation().moveTo(var6, var21);
               }
            }
         } else {
            if (var7 <= 20.25) {
               BoryaCombatHelper.turnSmoothlyToward(var0, var6.getEyePosition(), 18.0F);
            }

            if (var7 > 9.6) {
               if (var0.getNavigation().isDone() || var4 % 12L == 0L) {
                  var0.getNavigation().moveTo(var6, 1.06);
               }
            } else {
               var0.stop();
               var0.getNavigation().stop();
               if (!"fun_greet_pet".equals(var3.actionId) && !"fun_wave_villager".equals(var3.actionId)) {
                  ACTIVE_ORDERS.remove(var0.getUUID());
                  if ("shear".equals(var3.actionId) && var6 instanceof Sheep var23 && var23.readyForShearing()) {
                     if (damageShearsInHandOrBag(var0)) {
                        BoryaSmartBrain.forceVisibleSwing(var0, var1, true);
                        var23.shear(SoundSource.PLAYERS);
                        AddonSpeech.speakExact(var0, "Подстриг овечку! Мягкая шерсть готова!", "радость", 4, null, var23.getEyePosition());
                     }
                  } else if ("milk".equals(var3.actionId) && var6 instanceof AbstractCow var25) {
                     if (swapEmptyBucketForMilk(var0)) {
                        BoryaSmartBrain.forceVisibleSwing(var0, var1, true);
                        var1.playSound(null, var25.blockPosition(), SoundEvents.WOOL_FALL, SoundSource.PLAYERS, 0.9F, 1.0F);
                        AddonSpeech.speakExact(var0, "Надоил ведро молока! Лежит у меня в мешке!", "радость", 9, null, var25.getEyePosition());
                     }
                  } else if ("feed".equals(var3.actionId) && var6 instanceof Animal var11) {
                     if (consumeBreedingFoodFor(var0, var11)) {
                        BoryaSmartBrain.forceVisibleSwing(var0, var1, true);
                        var11.setInLove(var2);
                        AddonSpeech.speakExact(var0, "Покормил зверушку — довольная какая!", "радость", 4, null, var11.getEyePosition());
                     }
                  } else if ("pickup_item".equals(var3.actionId) && var6 instanceof ItemEntity var12) {
                     ItemStack var13 = var12.getItem().copy();
                     if (!var13.isEmpty()) {
                        BoryaSmartBrain.forceVisibleSwing(var0, var1, true);
                        AddonBoryaState.stowOrDrop(var0, var13);
                        var12.discard();
                        AddonSpeech.speakExact(var0, "Подобрал и убрал в мешок!", "радость", 9, null, var2 != null ? var2.getEyePosition() : null);
                     }
                  }
               } else {
                  if (!var3.funStarted) {
                     var3.funStarted = true;
                     var3.funTicks = 0;
                     var3.untilTick = var4 + 50L;
                     String var9 = BuiltInRegistries.ENTITY_TYPE.getKey(var6.getType()).getPath();
                     String var10;
                     if ("fun_wave_villager".equals(var3.actionId)) {
                        var10 = "Хеей, привет! Как торговля, изумруды ещё есть?";
                     } else if ("cat".equals(var9) || "ocelot".equals(var9)) {
                        var10 = "Мяу-привет, пушистый коллега!";
                     } else if ("wolf".equals(var9)) {
                        var10 = "Привет, пёсель! Только за мной не гоняйся, ладно?";
                     } else if ("iron_golem".equals(var9)) {
                        var10 = "Ого, какой здоровяк! Уважаю, начальник!";
                     } else {
                        var10 = "Привет, снежный! Главное не растай тут!";
                     }

                     BoryaSmartBrain.forceVisibleSwing(var0, var1, true);
                     var0.eyes().лицоРеплики(4, 3.0F);
                     var1.sendParticles(ParticleTypes.HEART, var0.getX(), var0.getY() + 1.2, var0.getZ(), 4, 0.25, 0.2, 0.25, 0.01);
                     var1.playSound(null, var0.blockPosition(), SoundEvents.CAT_PURREOW, SoundSource.PLAYERS, 0.55F, 1.15F);
                     AddonSpeech.speakExact(var0, var10, "радость", 4, null, var6.getEyePosition());
                  }

                  var3.funTicks++;
                  if ("fun_greet_pet".equals(var3.actionId)) {
                     var0.setShiftKeyDown(var3.funTicks < 28);
                  } else if (var3.funTicks == 12 || var3.funTicks == 24) {
                     BoryaSmartBrain.forceVisibleSwing(var0, var1, true);
                  }

                  if (var3.funTicks >= 34) {
                     var0.setShiftKeyDown(false);
                     ACTIVE_ORDERS.remove(var0.getUUID());
                  }
               }
            }
         }
      } else {
         ACTIVE_ORDERS.remove(var0.getUUID());
         var0.setSprinting(false);
         if ("attack".equals(var3.actionId)) {
            AddonSpeech.speakExact(var0, "Готово! Разобрался с целью!", "радость", 9, null, var2 != null ? var2.getEyePosition() : null);
         }
      }
   }

   private static void tickBlockPingOrder(BoryaEntity var0, ServerLevel var1, ServerPlayer var2, BoryaPingHelper.PingOrder var3, long var4) {
      if (var3.blockPos == null) {
         ACTIVE_ORDERS.remove(var0.getUUID());
      } else {
         Vec3 var6 = Vec3.atCenterOf(var3.blockPos);
         double var7 = var0.getX() - var6.x;
         double var9 = var0.getZ() - var6.z;
         double var11 = Math.abs(var0.getY() - var3.blockPos.getY());
         double var13 = var7 * var7 + var9 * var9;
         PortalAndDimensionHelper.facePointSmoothly(var0, var6);
         boolean var15 = "fun_bed_jump".equals(var3.actionId) || "fun_slime_bounce".equals(var3.actionId);
         double var16 = var15 ? 5.76 : 11.559999999999999;
         if (var3.funStarted || !(var13 > var16) && !(var11 > 2.6) && CoreBugFixHooks.hasDirectPingBlockReach(var0, var1, var3.blockPos)) {
            var0.stop();
            var0.getNavigation().stop();
            if (var3.actionId != null && var3.actionId.startsWith("fun_")) {
               tickFunBlockOrder(var0, var1, var2, var3, var6, var4);
            } else if ("mine_block".equals(var3.actionId)) {
               BlockState var26 = var1.getBlockState(var3.blockPos);
               if (var26.isAir()) {
                  ACTIVE_ORDERS.remove(var0.getUUID());
               } else {
                  String var28 = BuiltInRegistries.BLOCK.getKey(var26.getBlock()).getPath();
                  if (var26.requiresCorrectToolForDrops() || var28.contains("ore") || var28.contains("stone") || var28.contains("deepslate") || var28.contains("obsidian")) {
                     BoryaSmartBrain.equipPickaxeFromBag(var0);
                  }

                  BoryaSmartBrain.forceVisibleSwing(var0, var1, false);
                  var3.mineProgressTicks++;
                  int var29 = Math.max(8, Math.min(36, (int)(var26.getDestroySpeed(var1, var3.blockPos) * 7.0F) + 6));
                  int var30 = Math.min(9, var3.mineProgressTicks * 9 / var29);
                  var1.destroyBlockProgress(var0.getId(), var3.blockPos, var30);
                  if (var3.mineProgressTicks >= var29) {
                     var1.destroyBlockProgress(var0.getId(), var3.blockPos, -1);
                     CoreBugFixHooks.breakPingBlockWithRealTool(var1, var3.blockPos, true, var0);
                     BoryaSmartBrain.forceVisibleSwing(var0, var1, true);
                     ACTIVE_ORDERS.remove(var0.getUUID());
                     AddonSpeech.speakExact(var0, "Готово, добыл!", "радость", 9, null, var6);
                  }
               }
            } else {
               ACTIVE_ORDERS.remove(var0.getUUID());
               if ("toggle_block".equals(var3.actionId)) {
                  BlockState var24 = var1.getBlockState(var3.blockPos);
                  Block var19 = var24.getBlock();
                  BoryaSmartBrain.forceVisibleSwing(var0, var1, true);
                  if (var19 instanceof DoorBlock var20 && var20.type().comp_1471()) {
                     boolean var32 = Boolean.TRUE.equals(var24.getValue(DoorBlock.OPEN));
                     var20.setOpen(var0, var1, var24, var3.blockPos, !var32);
                     AddonSpeech.speakExact(var0, var32 ? "Закрыл дверь!" : "Открыл дверь!", "спокойно", 9, null, var6);
                  } else if (var19 instanceof TrapDoorBlock) {
                     boolean var23 = Boolean.TRUE.equals(var24.getValue(TrapDoorBlock.OPEN));
                     var1.setBlock(var3.blockPos, (BlockState)var24.setValue(TrapDoorBlock.OPEN, !var23), 10);
                     AddonSpeech.speakExact(var0, var23 ? "Закрыл люк!" : "Открыл люк!", "спокойно", 9, null, var6);
                  } else if (var19 instanceof FenceGateBlock) {
                     boolean var31 = Boolean.TRUE.equals(var24.getValue(FenceGateBlock.OPEN));
                     var1.setBlock(var3.blockPos, (BlockState)var24.setValue(FenceGateBlock.OPEN, !var31), 10);
                     AddonSpeech.speakExact(var0, var31 ? "Закрыл калитку!" : "Открыл калитку!", "спокойно", 9, null, var6);
                  } else if (var19 instanceof LeverBlock var21) {
                     var21.pull(var24, var1, var3.blockPos, var2);
                     AddonSpeech.speakExact(var0, "Щёлкнул рычагом!", "радость", 4, null, var6);
                  } else if (var19 instanceof ButtonBlock var22) {
                     var22.press(var24, var1, var3.blockPos, var2);
                     AddonSpeech.speakExact(var0, "Нажал кнопку!", "радость", 4, null, var6);
                  }
               } else if ("stash_chest".equals(var3.actionId)) {
                  Container var25 = ChestSortLogic.resolveContainer(var1, var3.blockPos);
                  if (var25 != null) {
                     int var27 = depositSurplusToChest(var0, var25);
                     BoryaSmeltHelper.rememberSortedChest(var0, var1, var3.blockPos, var25);
                     BoryaSmartBrain.forceVisibleSwing(var0, var1, true);
                     if (var27 > 0) {
                        AddonSpeech.speakExact(var0, "Сложил " + var27 + " стак(а) в сундук и запомнил его!", "радость", 9, null, var6);
                     } else {
                        AddonSpeech.speakExact(var0, "Лишнего в мешке нет или сундук уже полон!", "вопрос", 8, null, var6);
                     }
                  }
               }
            }
         } else {
            if (var0.getNavigation().isDone() || var4 % 14L == 0L) {
               double var18 = var15 ? var3.blockPos.getY() + 1.0 : var6.y;
               var0.getNavigation().moveTo(var6.x, var18, var6.z, 1.08);
            }
         }
      }
   }

   private static void tickFunBlockOrder(BoryaEntity var0, ServerLevel var1, ServerPlayer var2, BoryaPingHelper.PingOrder var3, Vec3 var4, long var5) {
      if (!var3.funStarted) {
         var3.funStarted = true;
         var3.funTicks = 0;
         var3.untilTick = var5 + 80L;
      }

      var3.funTicks++;
      switch (var3.actionId) {
         case "fun_bed_jump":
            if (var3.funTicks == 1) {
               var0.setPos(var3.blockPos.getX() + 0.5, var3.blockPos.getY() + 0.65, var3.blockPos.getZ() + 0.5);
               var0.eyes().лицоРеплики(9, 3.5F);
               AddonSpeech.speakExact(var0, "Уиии!! Пружинит как настоящий батут!!", "радость", 9, null, var2 != null ? var2.getEyePosition() : var4);
            }

            if (var3.funTicks == 2 || var3.funTicks == 16 || var3.funTicks == 30 || var3.funTicks == 44) {
               var0.setDeltaMovement(0.0, 0.46, 0.0);
               var0.hurtMarked = true;
               BoryaSmartBrain.forceVisibleSwing(var0, var1, true);
               var1.sendParticles(ParticleTypes.END_ROD, var0.getX(), var0.getY() + 0.3, var0.getZ(), 4, 0.25, 0.1, 0.25, 0.02);
            }

            if (var3.funTicks >= 56) {
               ACTIVE_ORDERS.remove(var0.getUUID());
            }
            break;
         case "fun_slime_bounce":
            if (var3.funTicks == 1) {
               var0.setPos(var3.blockPos.getX() + 0.5, var3.blockPos.getY() + 1.05, var3.blockPos.getZ() + 0.5);
               var0.eyes().лицоРеплики(9, 3.5F);
               AddonSpeech.speakExact(var0, "Боинг-боинг!! Липко, но улётно!!", "радость", 9, null, var2 != null ? var2.getEyePosition() : var4);
            }

            if (var3.funTicks == 2 || var3.funTicks == 18 || var3.funTicks == 34) {
               var0.setDeltaMovement(0.0, 0.58, 0.0);
               var0.hurtMarked = true;
               var1.playSound(null, var3.blockPos, SoundEvents.SLIME_BLOCK_FALL, SoundSource.BLOCKS, 0.8F, 1.15F);
               var1.sendParticles(ParticleTypes.ITEM_SLIME, var0.getX(), var0.getY() + 0.2, var0.getZ(), 5, 0.25, 0.1, 0.25, 0.02);
            }

            if (var3.funTicks >= 50) {
               ACTIVE_ORDERS.remove(var0.getUUID());
            }
            break;
         case "fun_ring_bell":
            if (var3.funTicks == 1 || var3.funTicks == 14) {
               BoryaSmartBrain.forceVisibleSwing(var0, var1, true);
               var1.playSound(null, var3.blockPos, SoundEvents.BELL_BLOCK, SoundSource.BLOCKS, 1.3F, var3.funTicks == 1 ? 1.0F : 1.08F);
               var1.sendParticles(ParticleTypes.NOTE, var4.x, var4.y + 0.4, var4.z, 6, 0.25, 0.25, 0.25, 0.02);
            }

            if (var3.funTicks == 15) {
               var0.eyes().лицоРеплики(6, 3.0F);
               AddonSpeech.speakExact(var0, "ДИНЬ-ДОН!! Аж уши зазвенели — но классно!", "радость", 6, null, var4);
               ACTIVE_ORDERS.remove(var0.getUUID());
            }
            break;
         case "fun_play_note":
            if (var3.funTicks == 1 || var3.funTicks == 9 || var3.funTicks == 17) {
               BoryaSmartBrain.forceVisibleSwing(var0, var1, true);
               float var9 = var3.funTicks == 1 ? 0.89F : (var3.funTicks == 9 ? 1.06F : 1.26F);
               var1.playSound(null, var3.blockPos, (SoundEvent)SoundEvents.NOTE_BLOCK_HARP.comp_349(), SoundSource.RECORDS, 1.0F, var9);
               var1.sendParticles(ParticleTypes.NOTE, var4.x, var4.y + 0.8, var4.z, 4, 0.2, 0.15, 0.2, 0.02);
            }

            if (var3.funTicks == 22) {
               var0.eyes().лицоРеплики(4, 3.0F);
               AddonSpeech.speakExact(var0, "Динь-динь-динь! Я почти композитор!", "радость", 4, null, var4);
               ACTIVE_ORDERS.remove(var0.getUUID());
            }
            break;
         case "fun_dance":
            if (var3.funTicks == 1) {
               var0.eyes().лицоРеплики(9, 3.8F);
               AddonSpeech.speakExact(var0, "О, танцуем!! *пританцовывает* Давай со мной!", "радость", 9, null, var2 != null ? var2.getEyePosition() : var4);
            }

            var0.setShiftKeyDown(var3.funTicks / 6 % 2 == 0);
            if (var3.funTicks == 12 || var3.funTicks == 30 || var3.funTicks == 48) {
               if (var0.onGround()) {
                  var0.setDeltaMovement(0.0, 0.36, 0.0);
                  var0.hurtMarked = true;
               }

               BoryaSmartBrain.forceVisibleSwing(var0, var1, true);
               var1.sendParticles(ParticleTypes.HEART, var0.getX(), var0.getY() + 1.3, var0.getZ(), 3, 0.25, 0.2, 0.25, 0.02);
            }

            if (var3.funTicks >= 58) {
               var0.setShiftKeyDown(false);
               ACTIVE_ORDERS.remove(var0.getUUID());
            }
            break;
         case "fun_warm_paws":
            var0.setShiftKeyDown(true);
            if (var3.funTicks == 1) {
               var0.eyes().лицоРеплики(4, 4.0F);
               var1.playSound(null, var0.blockPosition(), SoundEvents.CAT_PURR, SoundSource.PLAYERS, 0.65F, 1.05F);
               var1.sendParticles(ParticleTypes.HEART, var0.getX(), var0.getY() + 1.1, var0.getZ(), 3, 0.25, 0.2, 0.25, 0.01);
               AddonSpeech.speakExact(var0, "Мрр... так тепло лапкам у огня... минутку погреюсь!", "спокойно", 4, null, var4);
            }

            if (var3.funTicks == 30) {
               var1.playSound(null, var0.blockPosition(), SoundEvents.CAT_PURR, SoundSource.PLAYERS, 0.55F, 1.0F);
            }

            if (var3.funTicks >= 56) {
               var0.setShiftKeyDown(false);
               ACTIVE_ORDERS.remove(var0.getUUID());
            }
            break;
         case "fun_sniff_cake":
            var0.setShiftKeyDown(var3.funTicks < 24);
            if (var3.funTicks == 1) {
               var0.eyes().лицоРеплики(9, 3.5F);
               var1.sendParticles(ParticleTypes.HEART, var4.x, var4.y + 0.5, var4.z, 4, 0.2, 0.15, 0.2, 0.01);
               AddonSpeech.speakExact(var0, "Ммм, ягодками пахнет!! Можно я хоть краешек?.. ладно, просто полюбуюсь!", "радость", 9, null, var4);
            }

            if (var3.funTicks == 26 && var0.onGround()) {
               var0.setDeltaMovement(0.0, 0.34, 0.0);
               var0.hurtMarked = true;
            }

            if (var3.funTicks >= 38) {
               var0.setShiftKeyDown(false);
               ACTIVE_ORDERS.remove(var0.getUUID());
            }
            break;
         case "fun_chime_amethyst":
            if (var3.funTicks == 1 || var3.funTicks == 12) {
               BoryaSmartBrain.forceVisibleSwing(var0, var1, true);
               var1.playSound(null, var3.blockPos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 1.0F, var3.funTicks == 1 ? 1.0F : 1.25F);
               var1.sendParticles(ParticleTypes.END_ROD, var4.x, var4.y + 0.5, var4.z, 6, 0.25, 0.25, 0.25, 0.02);
            }

            if (var3.funTicks == 16) {
               var0.eyes().лицоРеплики(6, 3.0F);
               AddonSpeech.speakExact(var0, "Дзинь-дзинь... обожаю этот хрустальный звон!", "радость", 6, null, var4);
               ACTIVE_ORDERS.remove(var0.getUUID());
            }
            break;
         case "fun_pumpkin_face":
            if (var3.funTicks == 1) {
               var0.setShiftKeyDown(true);
               var0.eyes().лицоРеплики(7, 2.0F);
            }

            if (var3.funTicks == 16) {
               var0.setShiftKeyDown(false);
               if (var0.onGround()) {
                  var0.setDeltaMovement(0.0, 0.38, 0.0);
                  var0.hurtMarked = true;
               }

               var0.eyes().лицоРеплики(6, 3.0F);
               AddonSpeech.speakExact(var0, "Бу!! Кто из нас страшнее — я или тыква?!", "радость", 6, null, var4);
            }

            if (var3.funTicks >= 34) {
               var0.setShiftKeyDown(false);
               ACTIVE_ORDERS.remove(var0.getUUID());
            }
            break;
         default:
            var0.setShiftKeyDown(false);
            ACTIVE_ORDERS.remove(var0.getUUID());
      }
   }

   private static void spawnPingParticles(ServerLevel var0, Vec3 var1, boolean var2) {
      int var3 = var2 ? 10 : 3;
      double var4 = var2 ? 0.28 : 0.16;
      var0.sendParticles(ParticleTypes.END_ROD, var1.x, var1.y, var1.z, var3, var4, var4, var4, 0.015);
   }

   private static BoryaEntity findNearbyBorya(ServerLevel var0, ServerPlayer var1, double var2) {
      return BoryaMultiplayerHelper.findOwnedBorya(var0, var1, var2);
   }

   private static boolean hasItemInHandOrBag(BoryaEntity var0, Item var1) {
      if (!var0.getMainHandItem().isEmpty() && var0.getMainHandItem().is(var1)) {
         return true;
      }

      if (!var0.getOffhandItem().isEmpty() && var0.getOffhandItem().is(var1)) {
         return true;
      }

      Container var2 = var0.bag();
      if (var2 == null) {
         return false;
      }

      for (int var3 = 0; var3 < CoreBugFixHooks.safeContainerSlotLimit(var2); var3++) {
         ItemStack var4 = var2.getItem(var3);
         if (!var4.isEmpty() && var4.is(var1)) {
            return true;
         }
      }

      return false;
   }

   private static boolean damageShearsInHandOrBag(BoryaEntity var0) {
      ItemStack var1 = var0.getMainHandItem();
      if (!var1.isEmpty() && var1.is(Items.SHEARS)) {
         var1.setDamageValue(var1.getDamageValue() + 1);
         if (var1.getDamageValue() >= var1.getMaxDamage()) {
            var1.shrink(1);
         }

         return true;
      } else {
         Container var2 = var0.bag();
         if (var2 == null) {
            return CoreBugFixHooks.damageShearsInOffhand(var0);
         }

         for (int var3 = 0; var3 < CoreBugFixHooks.safeContainerSlotLimit(var2); var3++) {
            ItemStack var4 = var2.getItem(var3);
            if (!var4.isEmpty() && var4.is(Items.SHEARS)) {
               var4.setDamageValue(var4.getDamageValue() + 1);
               if (var4.getDamageValue() >= var4.getMaxDamage()) {
                  var2.setItem(var3, ItemStack.EMPTY);
               }

               return true;
            }
         }

         return CoreBugFixHooks.damageShearsInOffhand(var0);
      }
   }

   private static boolean swapEmptyBucketForMilk(BoryaEntity var0) {
      Container var1 = var0.bag();
      if (!var0.getMainHandItem().isEmpty() && var0.getMainHandItem().is(Items.BUCKET)) {
         var0.getMainHandItem().shrink(1);
         AddonBoryaState.stowOrDrop(var0, new ItemStack(Items.MILK_BUCKET, 1));
         return true;
      }

      if (var1 == null) {
         return CoreBugFixHooks.swapEmptyBucketInOffhand(var0);
      }

      for (int var2 = 0; var2 < CoreBugFixHooks.safeContainerSlotLimit(var1); var2++) {
         ItemStack var3 = var1.getItem(var2);
         if (!var3.isEmpty() && var3.is(Items.BUCKET)) {
            var3.shrink(1);
            if (var3.isEmpty()) {
               var1.setItem(var2, ItemStack.EMPTY);
            }

            AddonBoryaState.stowOrDrop(var0, new ItemStack(Items.MILK_BUCKET, 1));
            return true;
         }
      }

      return CoreBugFixHooks.swapEmptyBucketInOffhand(var0);
   }

   private static boolean hasBreedingFoodFor(BoryaEntity var0, Animal var1) {
      if (!var0.getMainHandItem().isEmpty() && var1.isFood(var0.getMainHandItem())) {
         return true;
      }

      Container var2 = var0.bag();
      if (var2 == null) {
         return false;
      }

      for (int var3 = 0; var3 < CoreBugFixHooks.safeContainerSlotLimit(var2); var3++) {
         ItemStack var4 = var2.getItem(var3);
         if (!var4.isEmpty() && var1.isFood(var4)) {
            return true;
         }
      }

      return false;
   }

   private static boolean consumeBreedingFoodFor(BoryaEntity var0, Animal var1) {
      if (!var0.getMainHandItem().isEmpty() && var1.isFood(var0.getMainHandItem())) {
         var0.getMainHandItem().shrink(1);
         return true;
      }

      Container var2 = var0.bag();
      if (var2 == null) {
         return false;
      }

      for (int var3 = 0; var3 < CoreBugFixHooks.safeContainerSlotLimit(var2); var3++) {
         ItemStack var4 = var2.getItem(var3);
         if (!var4.isEmpty() && var1.isFood(var4)) {
            var4.shrink(1);
            if (var4.isEmpty()) {
               var2.setItem(var3, ItemStack.EMPTY);
            }

            return true;
         }
      }

      return false;
   }

   private static int depositSurplusToChest(BoryaEntity var0, Container var1) {
      return CoreBugFixHooks.safeDepositSurplusToChest(var0, var1);
   }

   private static final class PingMarker {
      int targetKind;
      UUID entityUuid;
      BlockPos blockPos;
      long untilTick;
   }

   private static final class PingOrder {
      String actionId;
      int targetKind;
      UUID entityUuid;
      BlockPos blockPos;
      UUID playerUuid;
      long startedTick;
      long untilTick;
      int mineProgressTicks;
      int attackCooldown;
      long lastRepathTick;
      double lastPathX;
      double lastPathZ;
      boolean enteredMelee;
      boolean funStarted;
      int funTicks;
   }
}

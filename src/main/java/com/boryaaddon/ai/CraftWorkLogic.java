package com.boryaaddon.ai;

import com.boryaaddon.skills.AddonSkill;
import com.boryaaddon.skills.AddonSkillsData;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.skills.OpenSkills;
import net.donila.friend.task.Кирка;
import net.donila.friend.task.Снаряжение;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.FishingRodItem;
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
import net.minecraft.world.item.Tiers;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.phys.Vec3;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.core.component.DataComponents;

public final class CraftWorkLogic {
   private CraftWorkLogic.Phase phase = CraftWorkLogic.Phase.DONE;
   private UUID askPlayerId = null;
   private BlockPos readyChestPos = null;
   private BlockPos furnacePos = null;
   private BlockPos tablePos = null;
   private final List<CraftWorkLogic.ReadyPickup> readyQueue = new ArrayList<>();
   private final List<CraftWorkLogic.CraftRecipe> craftQueue = new ArrayList<>();
   private final Set<BlockPos> visitedReadyChests = new HashSet<>();
   private int chestTakeTrips = 0;
   private static final Map<UUID, CraftWorkLogic.AskMemory> ASK_MEMORY = new ConcurrentHashMap<>();
   private final List<String> takenNames = new ArrayList<>();
   private final List<String> craftedNames = new ArrayList<>();
   private boolean smeltedAny = false;
   private boolean hasArmorWork = false;
   private boolean hasToolWork = false;
   private boolean hasReadyWork = false;
   private int phaseTimer = 0;
   private int approachTicks = 0;
   private int repathCooldown = 0;

   public static void clearAskMemory() {
      ASK_MEMORY.clear();
   }

   public boolean canRun(BoryaEntity var1) {
      if (!OpenSkills.добыча() && OpenSkills.инструменты() <= 0 && unlockedPickTier() <= 0) {
         return false;
      } else if (!(var1.level() instanceof ServerLevel var3)) {
         return false;
      } else {
         if (var1.погиб()
            || var1.вОбмороке()
            || var1.isSleeping()
            || var1.неДоРазговоров()
            || ElytraFlightHelper.isFlying(var1)
            || BoryaFollowHelper.isStayMode(var1)
            || BoryaPetHelper.isAnyPetSessionActive(var1)
            || BoryaCookingHelper.isCookingActive(var1)
            || BoryaSmartChestHelper.isActive(var1)
            || PortalAndDimensionHelper.hasActivePlayerCommand(var1)) {
            return false;
         }

         if (AddonBoryaState.hasAnyOrder(var1) || var1.switched("ходить за мной") || var1.ordered()) {
            return false;
         }

         if (var1.getTarget() != null) {
            return false;
         }

         AddonBoryaState.Data var4 = AddonBoryaState.of(var1);
         long var5 = var3.getGameTime();
         long var7 = System.currentTimeMillis();
         if (Boolean.TRUE.equals(var4.craftAskReply)) {
            return true;
         }

         if (var4.craftAskUntilTick > var5) {
            return false;
         }

         if (var7 < var4.nextAutoCraftMs || var7 < var4.nextCraftAskDeniedMs) {
            return false;
         }

         if (var5 < var4.nextCraftCheckTick) {
            return false;
         }

         var4.nextCraftCheckTick = var5 + 400L;
         List var9 = findReadyChestPickups(var1, var3, 14);
         List var10 = buildDesiredRecipes(var1);
         if (var9.isEmpty() && var10.isEmpty()) {
            return false;
         }

         boolean var11 = false;
         boolean var12 = false;
         boolean var13 = false;
         ArrayList var14 = new ArrayList();

         for (CraftWorkLogic.ReadyPickup var16 : var9) {
            var14.add("r:" + var16.slotKey);
         }

         if (!var10.isEmpty()) {
            List var22 = collectSources(var1, var3, 14);
            List var24 = List.of(var1.bag());
            boolean var17 = false;

            for (CraftWorkLogic.CraftRecipe var19 : var10) {
               if (canAfford(var22, var19)) {
                  var17 = true;
                  break;
               }
            }

            BlockPos var27 = var17 ? findNearestCraftingTable(var3, var1.blockPosition(), 16) : null;

            for (CraftWorkLogic.CraftRecipe var20 : var10) {
               boolean var21 = !var20.result.is(Items.TORCH) && !var20.result.is(Items.SHEARS);
               if ((!var21 || var27 != null) && canAfford(var22, var20)) {
                  var11 = true;
                  var14.add("c:" + var20.slotKey + ":" + var20.ruName);
                  if (canAfford(var24, var20)) {
                     var12 = true;
                  }
               }
            }

            if (!var11 && var10.stream().anyMatch(var0 -> var0.iron > 0)) {
               BlockPos var29 = findNearestFurnace(var3, var1.blockPosition(), 14);
               var13 = var29 != null && furnaceHasWork(var1, var3, var29);
               if (var13) {
                  var14.add("smelt");
               }
            }
         }

         if (var9.isEmpty() && !var11 && !var13) {
            return false;
         }

         String var23 = String.join(",", var14);
         CraftWorkLogic.AskMemory var25 = ASK_MEMORY.get(var1.getUUID());
         if (var25 != null && var23.equals(var25.lastSignature) && var7 - var25.lastAskedMs < 1500000L) {
            return false;
         }

         ServerPlayer var26 = findNearestPlayer(var3, var1, 24.0);
         return var26 != null ? true : var12;
      }
   }

   public void begin(BoryaEntity var1) {
      this.askPlayerId = null;
      this.readyChestPos = null;
      this.furnacePos = null;
      this.tablePos = null;
      this.readyQueue.clear();
      this.craftQueue.clear();
      this.visitedReadyChests.clear();
      this.chestTakeTrips = 0;
      this.takenNames.clear();
      this.craftedNames.clear();
      this.smeltedAny = false;
      this.hasArmorWork = false;
      this.hasToolWork = false;
      this.hasReadyWork = false;
      this.phaseTimer = 0;
      this.approachTicks = 0;
      this.repathCooldown = 0;
      if (var1.level() instanceof ServerLevel var3) {
         this.inspectSummary(var1, var3);
         ServerPlayer var4 = findNearestPlayer(var3, var1, 24.0);
         AddonBoryaState.Data var5 = AddonBoryaState.of(var1);
         if (Boolean.TRUE.equals(var5.craftAskReply)) {
            var5.craftAskReply = null;
            var5.craftAskUntilTick = 0L;
            this.askPlayerId = var4 != null ? var4.getUUID() : this.askPlayerId;
            AddonSpeech.speakExact(var1, "ура, спасибо! щас всё себе сделаю!", "радость", 9, "CELEBRATE_HOP", var4 != null ? var4.getEyePosition() : null);
            this.phase = CraftWorkLogic.Phase.PLAN;
            AddonBoryaState.setStatus(var1, "Мастерит снаряжение", Items.CRAFTING_TABLE);
         } else if (var4 != null) {
            this.askPlayerId = var4.getUUID();
            this.phase = CraftWorkLogic.Phase.WALK_TO_ASK;
            AddonBoryaState.setStatus(var1, "Идёт спросить про снаряжение", Items.CRAFTING_TABLE);
         } else {
            this.phase = CraftWorkLogic.Phase.PLAN;
            AddonBoryaState.setStatus(var1, "Мастерит из своих запасов", Items.CRAFTING_TABLE);
         }
      } else {
         this.phase = CraftWorkLogic.Phase.DONE;
      }
   }

   public void end(BoryaEntity var1) {
      var1.stop();
      var1.getNavigation().stop();
      AddonBoryaState.Data var2 = AddonBoryaState.of(var1);
      long var3 = var1.level() != null ? var1.level().getGameTime() : 0L;
      boolean var5 = this.phase == CraftWorkLogic.Phase.WAIT_ANSWER
         && var2.craftAskReply == null
         && var2.craftAskUntilTick > var3
         && var1.isAlive()
         && !var1.погиб()
         && !var1.вОбмороке()
         && !AddonBoryaState.hasAnyOrder(var1);
      if (this.phase == CraftWorkLogic.Phase.WALK_TO_ASK || this.phase == CraftWorkLogic.Phase.WAIT_ANSWER) {
         var2.nextAutoCraftMs = Math.max(var2.nextAutoCraftMs, System.currentTimeMillis() + 300000L);
      }

      if (!var5) {
         var2.craftAskUntilTick = 0L;
         if (!Boolean.TRUE.equals(var2.craftAskReply)) {
            var2.craftAskReply = null;
         }

         var2.craftAskHasReadyChest = false;
         var2.craftAskSummary = null;
      }

      var2.statusText = null;
      this.phase = CraftWorkLogic.Phase.DONE;
      this.readyQueue.clear();
      this.craftQueue.clear();
   }

   public boolean isDone(BoryaEntity var1) {
      if (this.phase == CraftWorkLogic.Phase.DONE) {
         return true;
      } else if (this.phase == CraftWorkLogic.Phase.WAIT_ANSWER) {
         return var1.погиб()
            || var1.вОбмороке()
            || var1.isSleeping()
            || ElytraFlightHelper.isFlying(var1)
            || PortalAndDimensionHelper.hasActivePlayerCommand(var1)
            || AddonBoryaState.hasAnyOrder(var1)
            || var1.getTarget() != null;
      } else {
         return !var1.погиб()
               && !var1.вОбмороке()
               && !var1.isSleeping()
               && !var1.неДоРазговоров()
               && !ElytraFlightHelper.isFlying(var1)
               && !PortalAndDimensionHelper.hasActivePlayerCommand(var1)
            ? AddonBoryaState.hasAnyOrder(var1) || var1.switched("ходить за мной") || var1.getTarget() != null
            : true;
      }
   }

   public void tick(BoryaEntity var1) {
      if (var1.level() instanceof ServerLevel var3) {
         if (this.repathCooldown > 0) {
            this.repathCooldown--;
         }

         switch (this.phase) {
            case WALK_TO_ASK:
               this.tickWalkToAsk(var1, var3);
               break;
            case WAIT_ANSWER:
               this.tickWaitAnswer(var1, var3);
               break;
            case PLAN:
               this.tickPlan(var1, var3);
               break;
            case WALK_CHEST:
               this.tickWalkStation(var1, var3, this.readyChestPos, CraftWorkLogic.Phase.TAKE_READY, 12);
               break;
            case TAKE_READY:
               this.tickTakeReady(var1, var3);
               break;
            case WALK_FURNACE:
               this.tickWalkStation(var1, var3, this.furnacePos, CraftWorkLogic.Phase.USE_FURNACE, 12);
               break;
            case USE_FURNACE:
               this.tickUseFurnace(var1, var3);
               break;
            case WALK_TABLE:
               this.tickWalkStation(var1, var3, this.tablePos, CraftWorkLogic.Phase.CRAFT_WORK, 16);
               break;
            case CRAFT_WORK:
               this.tickCraftWork(var1, var3);
            case DONE:
         }
      }
   }

   private void inspectSummary(BoryaEntity var1, ServerLevel var2) {
      List var3 = findReadyChestPickups(var1, var2, 16);
      this.hasReadyWork = !var3.isEmpty();

      for (CraftWorkLogic.ReadyPickup var5 : var3) {
         if (var5.equipSlot != null) {
            this.hasArmorWork = true;
         } else {
            this.hasToolWork = true;
         }
      }

      List var9 = collectSources(var1, var2, 16);
      BlockPos var10 = findNearestCraftingTable(var2, var1.blockPosition(), 20);

      for (CraftWorkLogic.CraftRecipe var7 : buildDesiredRecipes(var1)) {
         boolean var8 = !var7.result.is(Items.TORCH) && !var7.result.is(Items.SHEARS);
         if ((!var8 || var10 != null) && canAfford(var9, var7)) {
            if (var7.isArmor) {
               this.hasArmorWork = true;
            } else {
               this.hasToolWork = true;
            }
         }
      }
   }

   private void tickWalkToAsk(BoryaEntity var1, ServerLevel var2) {
      ServerPlayer var3 = this.findAskPlayer(var2, var1);
      if (var3 == null || var1.distanceToSqr(var3) > 784.0) {
         AddonBoryaState.of(var1).nextAutoCraftMs = System.currentTimeMillis() + 60000L;
         this.phase = CraftWorkLogic.Phase.DONE;
      } else if (!(var1.distanceToSqr(var3) <= 17.64)) {
         if (++this.approachTicks > 140) {
            var1.stop();
            AddonBoryaState.of(var1).nextAutoCraftMs = System.currentTimeMillis() + 60000L;
            this.phase = CraftWorkLogic.Phase.DONE;
         } else if (this.repathCooldown <= 0) {
            var1.sendTo(var3.blockPosition());
            this.repathCooldown = 12;
         }
      } else {
         var1.stop();
         var1.getLookControl().setLookAt(var3, 20.0F, 20.0F);
         var1.eyes().смотреть(var3.getEyePosition(), true);
         long var4 = var2.getGameTime();
         long var6 = System.currentTimeMillis();
         AddonBoryaState.Data var8 = AddonBoryaState.of(var1);
         var8.nextAutoCraftMs = Math.max(var8.nextAutoCraftMs, var6 + 600000L);
         CraftWorkLogic.AskMemory var9 = ASK_MEMORY.computeIfAbsent(var1.getUUID(), var0 -> new CraftWorkLogic.AskMemory());
         var9.lastAskedMs = var6;
         var9.lastSignature = buildCurrentWantedSignature(var1, var2);
         var8.craftAskUntilTick = var4 + 1200L;
         var8.craftAskReply = null;
         var8.craftAskHasReadyChest = this.hasReadyWork;
         String var10 = describeSpecificNeed(var1, var2, this.hasArmorWork, this.hasToolWork);
         var8.craftAskSummary = var10;
         String var11;
         if (this.hasReadyWork) {
            var11 = "слушай, мне пригодится " + var10 + ", можно взять из сундука или скрафтить?";
         } else {
            var11 = "слушай, а можно мне скрафтить " + var10 + "? ресурсы тут рядом есть";
         }

         AddonSpeech.speakExact(var1, var11, "вопрос", 8, (String)null, var3.getEyePosition());
         var2.playSound((Player)null, var1.blockPosition(), SoundEvents.CAT_AMBIENT, SoundSource.NEUTRAL, 0.7F, 1.15F);
         var3.sendSystemMessage(Component.literal("§6[Боря] §eСпрашивает, можно ли ему сделать §f" + var10 + "§e. Нажми §aR §eи ответь!"));
         AddonBoryaState.setStatus(var1, "Ждёт разрешения (R)", Items.CRAFTING_TABLE);
         this.phase = CraftWorkLogic.Phase.WAIT_ANSWER;
      }
   }

   private void tickWaitAnswer(BoryaEntity var1, ServerLevel var2) {
      long var3 = var2.getGameTime();
      AddonBoryaState.Data var5 = AddonBoryaState.of(var1);
      ServerPlayer var6 = this.findAskPlayer(var2, var1);
      if (var6 != null) {
         var1.getLookControl().setLookAt(var6, 20.0F, 20.0F);
         var1.eyes().смотреть(var6.getEyePosition(), false);
      }

      if (Boolean.TRUE.equals(var5.craftAskReply)) {
         var5.craftAskUntilTick = 0L;
         var5.craftAskReply = null;
         AddonSpeech.speakExact(var1, "ура, спасибо! щас всё себе сделаю!", "радость", 9, "CELEBRATE_HOP", var6 != null ? var6.getEyePosition() : null);
         this.phase = CraftWorkLogic.Phase.PLAN;
      } else if (Boolean.FALSE.equals(var5.craftAskReply)) {
         var5.craftAskUntilTick = 0L;
         var5.craftAskReply = null;
         var5.nextCraftAskDeniedMs = System.currentTimeMillis() + 1800000L;
         AddonSpeech.speakExact(var1, "ладно, понял, ничего брать и крафтить не буду", "спокойно", 12, (String)null, var6 != null ? var6.getEyePosition() : null);
         this.phase = CraftWorkLogic.Phase.DONE;
      } else if (var3 >= var5.craftAskUntilTick || var6 == null || var1.distanceToSqr(var6) > 484.0) {
         var5.craftAskUntilTick = 0L;
         var5.craftAskReply = null;
         var5.nextAutoCraftMs = System.currentTimeMillis() + 900000L;
         AddonSpeech.speakExact(var1, "ладно, спрошу потом как-нибудь", "спокойно", 3, (String)null, (Vec3)null);
         this.phase = CraftWorkLogic.Phase.DONE;
      }
   }

   private void tickPlan(BoryaEntity var1, ServerLevel var2) {
      boolean var3 = this.askPlayerId != null;
      if (var3 && this.readyQueue.isEmpty() && this.chestTakeTrips < 3) {
         List var4 = findReadyChestPickups(var1, var2, 16);
         var4.removeIf(var1x -> var1x == null || var1x.chestPos == null || this.visitedReadyChests.contains(var1x.chestPos));
         if (!var4.isEmpty()) {
            BlockPos var12 = ((CraftWorkLogic.ReadyPickup)var4.get(0)).chestPos;

            for (CraftWorkLogic.ReadyPickup var15 : var4) {
               if (var15.chestPos.equals(var12)) {
                  this.readyQueue.add(var15);
               }
            }

            this.readyChestPos = var12;
            this.approachTicks = 0;
            this.repathCooldown = 0;
            this.phase = CraftWorkLogic.Phase.WALK_CHEST;
            AddonBoryaState.setStatus(var1, "Берёт снаряжение из сундука", Items.CHEST);
            return;
         }
      }

      List var11 = buildDesiredRecipes(var1);
      if (var11.isEmpty()) {
         this.finishAndAnnounce(var1);
         this.phase = CraftWorkLogic.Phase.DONE;
      } else {
         boolean var5 = var11.stream().anyMatch(var0 -> var0.iron > 0);
         if (var3 && var5 && !this.smeltedAny) {
            BlockPos var6 = findNearestFurnace(var2, var1.blockPosition(), 18);
            if (var6 != null && furnaceHasWork(var1, var2, var6)) {
               this.furnacePos = var6;
               this.approachTicks = 0;
               this.repathCooldown = 0;
               this.phase = CraftWorkLogic.Phase.WALK_FURNACE;
               AddonBoryaState.setStatus(var1, "Идёт к печке", Items.FURNACE);
               return;
            }
         }

         List var13 = var3 ? collectSources(var1, var2, 16) : List.of(var1.bag());
         this.tablePos = findNearestCraftingTable(var2, var1.blockPosition(), 20);
         this.craftQueue.clear();
         HashSet var7 = new HashSet();

         for (CraftWorkLogic.CraftRecipe var9 : var11) {
            boolean var10 = !var9.result.is(Items.TORCH) && !var9.result.is(Items.SHEARS);
            if ((!var10 || this.tablePos != null) && !var7.contains(var9.slotKey) && canAfford(var13, var9)) {
               var7.add(var9.slotKey);
               this.craftQueue.add(var9);
               if (this.craftQueue.size() >= 6) {
                  break;
               }
            }
         }

         if (this.craftQueue.isEmpty()) {
            this.finishAndAnnounce(var1);
            this.phase = CraftWorkLogic.Phase.DONE;
         } else if (this.tablePos == null) {
            this.phaseTimer = 12;
            this.phase = CraftWorkLogic.Phase.CRAFT_WORK;
         } else {
            this.approachTicks = 0;
            this.repathCooldown = 0;
            this.phase = CraftWorkLogic.Phase.WALK_TABLE;
            AddonBoryaState.setStatus(var1, "Идёт к верстаку", Items.CRAFTING_TABLE);
         }
      }
   }

   private void tickWalkStation(BoryaEntity var1, ServerLevel var2, BlockPos var3, CraftWorkLogic.Phase var4, int var5) {
      if (var3 == null) {
         this.finishAndAnnounce(var1);
         this.phase = CraftWorkLogic.Phase.DONE;
      } else if (CoreBugFixHooks.hasDirectBlockReach(var1, var2, var3, 2.05, 1.55)) {
         var1.stop();
         Vec3 var6 = Vec3.atCenterOf(var3);
         var1.getLookControl().setLookAt(var6.x, var6.y, var6.z, 20.0F, 20.0F);
         var1.eyes().смотреть(var6, false);
         this.phaseTimer = var5;
         this.phase = var4;
      } else if (++this.approachTicks > 140) {
         var1.stop();
         this.finishAndAnnounce(var1);
         this.phase = CraftWorkLogic.Phase.DONE;
      } else if (this.repathCooldown <= 0 || var1.isInWater()) {
         CoreBugFixHooks.navigateToWorkTarget(var1, var2, var3, 1.12);
         this.repathCooldown = 10;
      }
   }

   private void tickTakeReady(BoryaEntity var1, ServerLevel var2) {
      if (--this.phaseTimer <= 0) {
         if (this.readyChestPos != null) {
            Container var3 = AddonBoryaState.resolveStorageContainer(var2, this.readyChestPos);
            if (var3 != null) {
               var2.playSound((Player)null, this.readyChestPos, SoundEvents.CHEST_OPEN, SoundSource.BLOCKS, 0.55F, 1.05F);
               var1.swing(InteractionHand.MAIN_HAND);

               for (CraftWorkLogic.ReadyPickup var5 : this.readyQueue) {
                  if (var5.containerSlot >= 0 && var5.containerSlot < var3.getContainerSize()) {
                     ItemStack var6 = var3.getItem(var5.containerSlot);
                     if (!var6.isEmpty()
                        && var6.is(var5.expectedItem)
                        && !isNearlyBroken(var6)
                        && (var5.equipSlot == null || var6.getItem() instanceof ArmorItem)
                        && (var5.equipSlot != EquipmentSlot.CHEST || !var1.getItemBySlot(EquipmentSlot.CHEST).is(Items.ELYTRA))) {
                        ItemStack var7 = var6.split(1);
                        if (var6.isEmpty()) {
                           var3.setItem(var5.containerSlot, ItemStack.EMPTY);
                        }

                        var3.setChanged();
                        if (var5.equipSlot != null) {
                           ItemStack var8 = var1.getItemBySlot(var5.equipSlot);
                           var1.setItemSlot(var5.equipSlot, var7);
                           if (!var8.isEmpty()) {
                              AddonBoryaState.stowOrDrop(var1, var8.copy());
                           }
                        } else {
                           AddonBoryaState.stowOrDrop(var1, var7);
                        }

                        this.takenNames.add(var5.ruName);
                     }
                  }
               }

               var2.playSound((Player)null, this.readyChestPos, SoundEvents.CHEST_CLOSE, SoundSource.BLOCKS, 0.55F, 1.0F);
            }

            this.visitedReadyChests.add(this.readyChestPos.immutable());
         }

         this.chestTakeTrips++;
         this.readyQueue.clear();
         this.readyChestPos = null;
         this.phase = CraftWorkLogic.Phase.PLAN;
      }
   }

   private void tickUseFurnace(BoryaEntity var1, ServerLevel var2) {
      if (--this.phaseTimer <= 0) {
         if (this.furnacePos != null && var2.getBlockEntity(this.furnacePos) instanceof AbstractFurnaceBlockEntity var4) {
            var1.swing(InteractionHand.MAIN_HAND);
            ItemStack var5 = var4.getItem(2);
            if (!var5.isEmpty() && var5.is(Items.IRON_INGOT)) {
               AddonBoryaState.stowOrDrop(var1, var5.copy());
               var4.setItem(2, ItemStack.EMPTY);
               var4.setChanged();
               var2.playSound((Player)null, this.furnacePos, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.7F, 1.15F);
            }

            List var6 = collectSources(var1, var2, 16);
            ItemStack var7 = var4.getItem(0);
            int var8 = countMatching(var6, var0 -> var0.is(Items.RAW_IRON));
            if (var8 > 0 && (var7.isEmpty() || var7.is(Items.RAW_IRON) && var7.getCount() < 16)) {
               int var9 = Math.min(var8, 16 - var7.getCount());
               ItemStack var10 = var4.getItem(1);
               boolean var11 = !var10.isEmpty() && !var10.is(Items.BUCKET) && AbstractFurnaceBlockEntity.isFuel(var10);
               boolean var12 = !var10.isEmpty() && !var11;
               int var13 = var11 ? var10.getCount() : 0;
               boolean var14 = !var12 && (var13 > 0 || countMatching(var6, CraftWorkLogic::isGoodFuel) > 0);
               if (var9 > 0 && var14) {
                  int var15 = consumeMatching(var6, var0 -> var0.is(Items.RAW_IRON), var9);
                  if (var15 > 0) {
                     if (var7.isEmpty()) {
                        var4.setItem(0, new ItemStack(Items.RAW_IRON, var15));
                     } else {
                        var7.grow(var15);
                     }

                     if (var13 < 2 && (var10.isEmpty() || var10.getCount() < var10.getMaxStackSize())) {
                        Predicate var16 = var10.isEmpty() ? CraftWorkLogic::isGoodFuel : var1x -> var1x.is(var10.getItem());
                        int var17 = countMatching(var6, var16);
                        if (var17 > 0) {
                           int var18 = Math.min(var17, Math.max(1, (var15 + 7) / 8));
                           if (!var10.isEmpty()) {
                              var18 = Math.min(var18, var10.getMaxStackSize() - var10.getCount());
                           }

                           Item var19 = var10.isEmpty() ? findFirstItem(var6, var16) : var10.getItem();
                           if (var19 != null && var18 > 0) {
                              var18 = Math.min(var18, var19.getDefaultMaxStackSize());
                              int var20 = consumeMatching(var6, var1x -> var1x.is(var19), var18);
                              if (var20 > 0) {
                                 if (var10.isEmpty()) {
                                    var4.setItem(1, new ItemStack(var19, var20));
                                 } else if (var10.is(var19)) {
                                    var10.grow(var20);
                                 }
                              }
                           }
                        }
                     }

                     var4.setChanged();
                     this.smeltedAny = true;
                     var2.playSound((Player)null, this.furnacePos, SoundEvents.FURNACE_FIRE_CRACKLE, SoundSource.BLOCKS, 0.8F, 1.0F);
                     var2.sendParticles(
                        ParticleTypes.FLAME,
                        this.furnacePos.getX() + 0.5,
                        this.furnacePos.getY() + 0.6,
                        this.furnacePos.getZ() + 0.5,
                        6,
                        0.25,
                        0.2,
                        0.25,
                        0.02
                     );
                  }
               }
            }
         }

         this.phase = CraftWorkLogic.Phase.PLAN;
      }
   }

   private void tickCraftWork(BoryaEntity var1, ServerLevel var2) {
      if (--this.phaseTimer <= 0) {
         if (this.craftQueue.isEmpty()) {
            this.finishAndAnnounce(var1);
            this.phase = CraftWorkLogic.Phase.DONE;
         } else {
            CraftWorkLogic.CraftRecipe var3 = this.craftQueue.remove(0);
            boolean var4 = this.askPlayerId != null;
            List var5 = var4 ? collectSources(var1, var2, 16) : List.of(var1.bag());
            if (canAfford(var5, var3) && consumeForRecipe(var1, var5, var3)) {
               var1.swing(InteractionHand.MAIN_HAND);
               ItemStack var6 = var3.result.copy();
               if (var3.equipSlot != null
                  && (var3.equipSlot != EquipmentSlot.CHEST || !var1.getItemBySlot(EquipmentSlot.CHEST).is(Items.ELYTRA))) {
                  ItemStack var7 = var1.getItemBySlot(var3.equipSlot);
                  var1.setItemSlot(var3.equipSlot, var6);
                  if (!var7.isEmpty()) {
                     AddonBoryaState.stowOrDrop(var1, var7.copy());
                  }
               } else {
                  AddonBoryaState.stowOrDrop(var1, var6);
               }

               this.craftedNames.add(var3.ruName);
               BlockPos var8 = this.tablePos != null ? this.tablePos : var1.blockPosition();
               var2.playSound(
                  (Player)null,
                  var8,
                  var3.diamonds <= 0 && var3.iron <= 0 ? SoundEvents.WOOD_HIT : SoundEvents.ANVIL_USE,
                  SoundSource.BLOCKS,
                  0.55F,
                  1.2F
               );
               var2.sendParticles(
                  ParticleTypes.HAPPY_VILLAGER, var8.getX() + 0.5, var8.getY() + 1.05, var8.getZ() + 0.5, 8, 0.3, 0.2, 0.3, 0.04
               );
            }

            if (this.craftQueue.isEmpty()) {
               this.finishAndAnnounce(var1);
               this.phase = CraftWorkLogic.Phase.DONE;
            } else {
               this.phaseTimer = 14;
            }
         }
      }
   }

   private void finishAndAnnounce(BoryaEntity var1) {
      AddonBoryaState.of(var1).nextAutoCraftMs = System.currentTimeMillis() + 600000L;
      if (!this.craftedNames.isEmpty() && !this.takenNames.isEmpty()) {
         AddonSpeech.speakExact(
            var1,
            "готово! взял " + String.join(", ", this.takenNames) + " и скрафтил " + String.join(", ", this.craftedNames) + "!",
            "радость",
            9,
            "CELEBRATE_HOP",
            var1.position()
         );
      } else if (!this.craftedNames.isEmpty()) {
         AddonSpeech.speakExact(
            var1, "готово! скрафтил себе: " + String.join(", ", this.craftedNames) + "!", "радость", 9, "CELEBRATE_HOP", var1.position()
         );
      } else if (!this.takenNames.isEmpty()) {
         AddonSpeech.speakExact(
            var1, "спасибо! взял из сундука: " + String.join(", ", this.takenNames) + "!", "радость", 9, "CELEBRATE_HOP", var1.position()
         );
      } else if (this.smeltedAny) {
         AddonSpeech.speakExact(var1, "закинул руду в печку, как переплавится сразу сделаю вещи!", "спокойно", 9, (String)null, (Vec3)null);
      }
   }

   private static List<CraftWorkLogic.ReadyPickup> findReadyChestPickups(BoryaEntity var0, ServerLevel var1, int var2) {
      ArrayList var3 = new ArrayList();
      HashSet var4 = new HashSet();
      HashSet var5 = new HashSet();
      int var6 = OpenSkills.инструменты();
      int var7 = unlockedArmorTier();
      int var8 = unlockedPickTier();
      BlockPos var9 = var0.blockPosition();

      for (BlockPos var11 : BlockPos.betweenClosed(var9.offset(-var2, -4, -var2), var9.offset(var2, 4, var2))) {
         if (var1.isLoaded(var11)) {
            BlockEntity var12 = var1.getBlockEntity(var11);
            if (AddonBoryaState.isStorageContainer(var12)) {
               BlockPos var13 = ChestSortLogic.canonicalChestPos(var1, var11.immutable());
               if (var5.add(var13) && !BoryaSmartChestHelper.isChestProtected(var1, var13)) {
                  Container var14 = AddonBoryaState.resolveStorageContainer(var1, var13);
                  if (var14 != null) {
                     for (int var15 = 0; var15 < var14.getContainerSize(); var15++) {
                        ItemStack var16 = var14.getItem(var15);
                        if (!var16.isEmpty() && !isNearlyBroken(var16)) {
                           if (var7 >= 1 && var16.getItem() instanceof ArmorItem var18) {
                              EquipmentSlot var19 = var18.getEquipmentSlot();
                              if (var19 == EquipmentSlot.CHEST && var0.getItemBySlot(EquipmentSlot.CHEST).is(Items.ELYTRA)) {
                                 continue;
                              }

                              String var20 = "armor_" + var19.getName();
                              if (!var4.contains(var20)) {
                                 int var21 = armorRank(var16);
                                 if (var21 > 0 && var21 <= var7 && var21 > bestArmorRank(var0, var19)) {
                                    var4.add(var20);
                                    var3.add(new CraftWorkLogic.ReadyPickup(var20, "броню", var13, var15, var19, var16.getItem()));
                                    continue;
                                 }
                              }
                           }

                           if (var8 >= 1 && !var4.contains("pick") && var16.getItem() instanceof PickaxeItem) {
                              int var22 = itemTierRank(var16);
                              if (var22 <= var8 && var22 > bestTierOf(var0, var0x -> var0x.getItem() instanceof PickaxeItem)) {
                                 var4.add("pick");
                                 var3.add(new CraftWorkLogic.ReadyPickup("pick", "кирку", var13, var15, (EquipmentSlot)null, var16.getItem()));
                                 continue;
                              }
                           }

                           if (CoreBugFixHooks.canBoryaFight()
                              && !var4.contains("sword")
                              && var16.getItem() instanceof SwordItem
                              && CoreBugFixHooks.canBoryaUseSword(var16)) {
                              int var23 = itemTierRank(var16);
                              if (var23 > bestTierOf(var0, var0x -> var0x.getItem() instanceof SwordItem)) {
                                 var4.add("sword");
                                 var3.add(new CraftWorkLogic.ReadyPickup("sword", "меч", var13, var15, (EquipmentSlot)null, var16.getItem()));
                                 continue;
                              }
                           }

                           if (var6 >= 1 && !var4.contains("axe") && var16.getItem() instanceof AxeItem) {
                              int var24 = itemTierRank(var16);
                              if (var24 <= var6 && var24 > bestTierOf(var0, var0x -> var0x.getItem() instanceof AxeItem)) {
                                 var4.add("axe");
                                 var3.add(new CraftWorkLogic.ReadyPickup("axe", "топор", var13, var15, (EquipmentSlot)null, var16.getItem()));
                                 continue;
                              }
                           }

                           if ((AddonSkillsData.has(AddonSkill.GARDEN_TILL) || AddonSkillsData.has(AddonSkill.GARDEN_HARVEST))
                              && var6 >= 1
                              && !var4.contains("hoe")
                              && var16.getItem() instanceof HoeItem
                              && !hasGoodItem(var0, var0x -> var0x.getItem() instanceof HoeItem)
                              && itemTierRank(var16) <= var6) {
                              var4.add("hoe");
                              var3.add(new CraftWorkLogic.ReadyPickup("hoe", "мотыгу", var13, var15, (EquipmentSlot)null, var16.getItem()));
                           } else if (AddonSkillsData.has(AddonSkill.HERD_SHEAR)
                              && !var4.contains("shears")
                              && var16.getItem() instanceof ShearsItem
                              && !hasGoodItem(var0, var0x -> var0x.getItem() instanceof ShearsItem)) {
                              var4.add("shears");
                              var3.add(new CraftWorkLogic.ReadyPickup("shears", "ножницы", var13, var15, (EquipmentSlot)null, var16.getItem()));
                           } else if (AddonSkillsData.has(AddonSkill.FISH_CAST)
                              && !var4.contains("rod")
                              && var16.getItem() instanceof FishingRodItem
                              && !hasGoodItem(var0, var0x -> var0x.getItem() instanceof FishingRodItem)) {
                              var4.add("rod");
                              var3.add(new CraftWorkLogic.ReadyPickup("rod", "удочку", var13, var15, (EquipmentSlot)null, var16.getItem()));
                           } else if (CoreBugFixHooks.canBoryaUseShield()
                              && !var4.contains("shield")
                              && var16.getItem() instanceof ShieldItem
                              && !hasGoodItem(var0, var0x -> var0x.getItem() instanceof ShieldItem)) {
                              var4.add("shield");
                              var3.add(new CraftWorkLogic.ReadyPickup("shield", "щит", var13, var15, (EquipmentSlot)null, var16.getItem()));
                           }
                        }
                     }
                  }
               }
            }
         }
      }

      return var3;
   }

   private static List<CraftWorkLogic.CraftRecipe> buildDesiredRecipes(BoryaEntity var0) {
      ArrayList var1 = new ArrayList();
      int var2 = OpenSkills.инструменты();
      int var3 = unlockedArmorTier();
      if (var3 >= 3) {
         int var4 = var3 >= 4 ? 4 : 3;
         addArmorUpgradeIfNeeded(
            var1, var0, "chest", EquipmentSlot.CHEST, var4, Items.DIAMOND_CHESTPLATE, "алмазный нагрудник", Items.IRON_CHESTPLATE, "железный нагрудник", 8
         );
         addArmorUpgradeIfNeeded(
            var1, var0, "legs", EquipmentSlot.LEGS, var4, Items.DIAMOND_LEGGINGS, "алмазные поножи", Items.IRON_LEGGINGS, "железные поножи", 7
         );
         addArmorUpgradeIfNeeded(
            var1, var0, "head", EquipmentSlot.HEAD, var4, Items.DIAMOND_HELMET, "алмазный шлем", Items.IRON_HELMET, "железный шлем", 5
         );
         addArmorUpgradeIfNeeded(
            var1, var0, "feet", EquipmentSlot.FEET, var4, Items.DIAMOND_BOOTS, "алмазные ботинки", Items.IRON_BOOTS, "железные ботинки", 4
         );
      }

      if (CoreBugFixHooks.canBoryaUseShield() && !hasGoodItem(var0, var0x -> var0x.getItem() instanceof ShieldItem)) {
         var1.add(new CraftWorkLogic.CraftRecipe("shield", "щит", true, new ItemStack(Items.SHIELD), (EquipmentSlot)null, 0, 1, 0, 6, 0, 0, 0));
      }

      int var10 = unlockedPickTier();
      int var5 = bestTierOf(var0, var0x -> var0x.getItem() instanceof PickaxeItem);
      if (var10 >= 1 && var5 < var10) {
         addTieredTool(
            var1, "pick", var10, var5, true, "кирку", Items.DIAMOND_PICKAXE, Items.IRON_PICKAXE, Items.STONE_PICKAXE, Items.WOODEN_PICKAXE, 3, 2
         );
      }

      int var6 = unlockedSwordTier();
      if (var6 >= 1) {
         int var7 = bestTierOf(var0, var0x -> var0x.getItem() instanceof SwordItem);
         if (var7 < var6) {
            addTieredTool(
               var1, "sword", var6, var7, false, "меч", Items.DIAMOND_SWORD, Items.IRON_SWORD, Items.STONE_SWORD, Items.WOODEN_SWORD, 2, 1
            );
         }
      }

      if (var2 >= 1) {
         int var11 = Math.min(4, var2);
         int var8 = bestTierOf(var0, var0x -> var0x.getItem() instanceof AxeItem);
         if (var8 < var11) {
            addTieredTool(
               var1, "axe", var11, var8, false, "топор", Items.DIAMOND_AXE, Items.IRON_AXE, Items.STONE_AXE, Items.WOODEN_AXE, 3, 2
            );
         }

         int var9 = bestTierOf(var0, var0x -> var0x.getItem() instanceof ShovelItem);
         if (var9 < var11) {
            addTieredTool(
               var1, "shovel", var11, var9, true, "лопату", Items.DIAMOND_SHOVEL, Items.IRON_SHOVEL, Items.STONE_SHOVEL, Items.WOODEN_SHOVEL, 1, 2
            );
         }
      }

      if (countInBag(var0, var0x -> var0x.has(DataComponents.FOOD) && !var0x.is(Items.ROTTEN_FLESH)) < 8) {
         var1.add(new CraftWorkLogic.CraftRecipe("bread", "хлеб", false, new ItemStack(Items.BREAD, 1), (EquipmentSlot)null, 0, 0, 0, 0, 0, 0, 0, 3));
      }

      if ((AddonSkillsData.has(AddonSkill.GARDEN_TILL) || AddonSkillsData.has(AddonSkill.GARDEN_HARVEST)) && var2 >= 1) {
         int var12 = Math.min(4, var2);
         if (!hasGoodItem(var0, var0x -> var0x.getItem() instanceof HoeItem)) {
            addTieredTool(
               var1, "hoe", var12, 0, true, "мотыгу", Items.DIAMOND_HOE, Items.IRON_HOE, Items.STONE_HOE, Items.WOODEN_HOE, 2, 2
            );
         }
      }

      if (AddonSkillsData.has(AddonSkill.HERD_SHEAR) && !hasGoodItem(var0, var0x -> var0x.getItem() instanceof ShearsItem)) {
         var1.add(new CraftWorkLogic.CraftRecipe("shears", "ножницы", false, new ItemStack(Items.SHEARS), (EquipmentSlot)null, 0, 2, 0, 0, 0, 0, 0));
      }

      if (AddonSkillsData.has(AddonSkill.FISH_CAST) && !hasGoodItem(var0, var0x -> var0x.getItem() instanceof FishingRodItem)) {
         var1.add(new CraftWorkLogic.CraftRecipe("rod", "удочку", false, new ItemStack(Items.FISHING_ROD), (EquipmentSlot)null, 0, 0, 0, 0, 3, 2, 0));
      }

      if (!var1.isEmpty() && OpenSkills.шахта() && countInBag(var0, var0x -> var0x.is(Items.TORCH)) < 8) {
         var1.add(new CraftWorkLogic.CraftRecipe("torch", "факелы", false, new ItemStack(Items.TORCH, 12), (EquipmentSlot)null, 0, 0, 0, 0, 3, 0, 3));
      }

      return var1;
   }

   private static String buildCurrentWantedSignature(BoryaEntity var0, ServerLevel var1) {
      ArrayList var2 = new ArrayList();

      for (CraftWorkLogic.ReadyPickup var4 : findReadyChestPickups(var0, var1, 14)) {
         var2.add("r:" + var4.slotKey);
      }

      List var9 = buildDesiredRecipes(var0);
      if (!var9.isEmpty()) {
         List var10 = collectSources(var0, var1, 14);
         BlockPos var5 = findNearestCraftingTable(var1, var0.blockPosition(), 16);

         for (CraftWorkLogic.CraftRecipe var7 : var9) {
            boolean var8 = !var7.result.is(Items.TORCH) && !var7.result.is(Items.SHEARS);
            if ((!var8 || var5 != null) && canAfford(var10, var7)) {
               var2.add("c:" + var7.slotKey + ":" + var7.ruName);
            }
         }
      }

      return String.join(",", var2);
   }

   private static String describeSpecificNeed(BoryaEntity var0, ServerLevel var1, boolean var2, boolean var3) {
      if (var2 && var3) {
         return "броню и инструменты";
      }

      if (var2) {
         return "броню";
      }

      ArrayList var4 = new ArrayList();

      for (CraftWorkLogic.ReadyPickup var6 : findReadyChestPickups(var0, var1, 14)) {
         if (var6.equipSlot == null && !var4.contains(var6.ruName)) {
            var4.add(var6.ruName);
         }
      }

      List var11 = buildDesiredRecipes(var0);
      if (!var11.isEmpty()) {
         List var12 = collectSources(var0, var1, 14);
         BlockPos var7 = findNearestCraftingTable(var1, var0.blockPosition(), 16);

         for (CraftWorkLogic.CraftRecipe var9 : var11) {
            boolean var10 = !var9.result.is(Items.TORCH) && !var9.result.is(Items.SHEARS);
            if (!var9.isArmor && (!var10 || var7 != null) && canAfford(var12, var9) && !var4.contains(var9.ruName)) {
               var4.add(var9.ruName);
            }
         }
      }

      if (var4.size() == 1) {
         return (String)var4.get(0);
      } else {
         return var4.size() == 2 ? (String)var4.get(0) + " и " + (String)var4.get(1) : "инструменты";
      }
   }

   private static void addArmorUpgradeIfNeeded(
      List<CraftWorkLogic.CraftRecipe> var0,
      BoryaEntity var1,
      String var2,
      EquipmentSlot var3,
      int var4,
      Item var5,
      String var6,
      Item var7,
      String var8,
      int var9
   ) {
      if (var3 != EquipmentSlot.CHEST || !var1.getItemBySlot(EquipmentSlot.CHEST).is(Items.ELYTRA)) {
         int var10 = bestArmorRank(var1, var3);
         if (var10 < var4) {
            if (var4 >= 4) {
               var0.add(new CraftWorkLogic.CraftRecipe(var2, var6, true, new ItemStack(var5), var3, var9, 0, 0, 0, 0, 0, 0));
            }

            if (var10 < 3) {
               var0.add(new CraftWorkLogic.CraftRecipe(var2, var8, true, new ItemStack(var7), var3, 0, var9, 0, 0, 0, 0, 0));
            }
         }
      }
   }

   private static void addTieredTool(
      List<CraftWorkLogic.CraftRecipe> var0,
      String var1,
      int var2,
      int var3,
      boolean var4,
      String var5,
      Item var6,
      Item var7,
      Item var8,
      Item var9,
      int var10,
      int var11
   ) {
      String var12 = var4 ? "алмазную " : "алмазный ";
      String var13 = var4 ? "железную " : "железный ";
      String var14 = var4 ? "каменную " : "каменный ";
      String var15 = var4 ? "деревянную " : "деревянный ";
      if (var2 >= 4 && var3 < 4) {
         var0.add(new CraftWorkLogic.CraftRecipe(var1, var12 + var5, false, new ItemStack(var6), (EquipmentSlot)null, var10, 0, 0, 0, var11, 0, 0));
      }

      if (var2 >= 3 && var3 < 3) {
         var0.add(new CraftWorkLogic.CraftRecipe(var1, var13 + var5, false, new ItemStack(var7), (EquipmentSlot)null, 0, var10, 0, 0, var11, 0, 0));
      }

      if (var2 >= 2 && var3 < 2) {
         var0.add(new CraftWorkLogic.CraftRecipe(var1, var14 + var5, false, new ItemStack(var8), (EquipmentSlot)null, 0, 0, var10, 0, var11, 0, 0));
      }

      if (var3 < 1) {
         var0.add(new CraftWorkLogic.CraftRecipe(var1, var15 + var5, false, new ItemStack(var9), (EquipmentSlot)null, 0, 0, 0, var10, var11, 0, 0));
      }
   }

   private static int unlockedPickTier() {
      return Math.min(4, Кирка.ступеньКирки());
   }

   private static int unlockedArmorTier() {
      if (!CoreBugFixHooks.canBoryaFight()) {
         return 0;
      }

      for (int var0 = 4; var0 >= 1; var0--) {
         if (Снаряжение.умеетНаСтенде >= var0 || OpenSkills.открыт("fight", "б" + var0)) {
            return var0;
         }
      }

      return 0;
   }

   private static int bestArmorRank(BoryaEntity var0, EquipmentSlot var1) {
      int var2 = armorRank(var0.getItemBySlot(var1));
      Container var3 = var0.bag();
      if (var3 != null) {
         for (int var4 = 0; var4 < var3.getContainerSize(); var4++) {
            ItemStack var5 = var3.getItem(var4);
            if (!var5.isEmpty() && !isNearlyBroken(var5) && var5.getItem() instanceof ArmorItem var6 && var6.getEquipmentSlot() == var1) {
               int var8 = armorRank(var5);
               if (var8 > var2) {
                  var2 = var8;
               }
            }
         }
      }

      return var2;
   }

   private static int unlockedSwordTier() {
      if (!CoreBugFixHooks.canBoryaFight()) {
         return 0;
      }

      for (int var0 = 4; var0 >= 1; var0--) {
         if (Снаряжение.умеетНаСтенде >= var0 || OpenSkills.открыт("fight", "м" + var0)) {
            return var0;
         }
      }

      return 0;
   }

   private static int armorRank(ItemStack var0) {
      if (!(!var0.isEmpty() && var0.getItem() instanceof ArmorItem var1)) {
         return 0;
      }

      if (var0.is(Items.NETHERITE_HELMET)
         || var0.is(Items.NETHERITE_CHESTPLATE)
         || var0.is(Items.NETHERITE_LEGGINGS)
         || var0.is(Items.NETHERITE_BOOTS)) {
         return 5;
      }

      if (var0.is(Items.DIAMOND_HELMET)
         || var0.is(Items.DIAMOND_CHESTPLATE)
         || var0.is(Items.DIAMOND_LEGGINGS)
         || var0.is(Items.DIAMOND_BOOTS)) {
         return 4;
      }

      if (var0.is(Items.IRON_HELMET)
         || var0.is(Items.IRON_CHESTPLATE)
         || var0.is(Items.IRON_LEGGINGS)
         || var0.is(Items.IRON_BOOTS)) {
         return 3;
      }

      if (!var0.is(Items.GOLDEN_HELMET)
         && !var0.is(Items.GOLDEN_CHESTPLATE)
         && !var0.is(Items.GOLDEN_LEGGINGS)
         && !var0.is(Items.GOLDEN_BOOTS)
         && !var0.is(Items.CHAINMAIL_HELMET)
         && !var0.is(Items.CHAINMAIL_CHESTPLATE)
         && !var0.is(Items.CHAINMAIL_LEGGINGS)
         && !var0.is(Items.CHAINMAIL_BOOTS)) {
         try {
            float var5 = var1.getToughness();
            int var3 = var1.getDefense();
            if (var5 >= 3.0F || var3 >= 9) {
               return 5;
            }

            if (var5 >= 2.0F || var3 >= 7) {
               return 4;
            }

            if (var5 >= 1.0F || var3 >= 5) {
               return 3;
            }

            if (var3 >= 3) {
               return 2;
            }
         } catch (Throwable var4) {
         }

         return 1;
      } else {
         return 2;
      }
   }

   private static int itemTierRank(ItemStack var0) {
      if (!var0.isEmpty() && !isNearlyBroken(var0)) {
         if (var0.getItem() instanceof TieredItem var2) {
            Tier var3 = var2.getTier();
            if (var3 == Tiers.NETHERITE) {
               return 5;
            } else if (var3 == Tiers.DIAMOND) {
               return 4;
            } else if (var3 == Tiers.IRON) {
               return 3;
            } else {
               return var3 != Tiers.STONE && var3 != Tiers.GOLD ? 1 : 2;
            }
         } else {
            return 1;
         }
      } else {
         return 0;
      }
   }

   private static boolean isNearlyBroken(ItemStack var0) {
      return var0.isDamageableItem() && var0.getMaxDamage() - var0.getDamageValue() <= Math.max(4, var0.getMaxDamage() / 7);
   }

   private static int bestTierOf(BoryaEntity var0, Predicate<ItemStack> var1) {
      int var2 = 0;
      if (var1.test(var0.getMainHandItem())) {
         var2 = Math.max(var2, itemTierRank(var0.getMainHandItem()));
      }

      if (var1.test(var0.getOffhandItem())) {
         var2 = Math.max(var2, itemTierRank(var0.getOffhandItem()));
      }

      Container var3 = var0.bag();

      for (int var4 = 0; var4 < var3.getContainerSize(); var4++) {
         ItemStack var5 = var3.getItem(var4);
         if (!var5.isEmpty() && var1.test(var5)) {
            var2 = Math.max(var2, itemTierRank(var5));
         }
      }

      return var2;
   }

   private static boolean hasGoodItem(BoryaEntity var0, Predicate<ItemStack> var1) {
      if (var1.test(var0.getMainHandItem()) && !isNearlyBroken(var0.getMainHandItem())) {
         return true;
      }

      if (var1.test(var0.getOffhandItem()) && !isNearlyBroken(var0.getOffhandItem())) {
         return true;
      }

      Container var2 = var0.bag();

      for (int var3 = 0; var3 < var2.getContainerSize(); var3++) {
         ItemStack var4 = var2.getItem(var3);
         if (!var4.isEmpty() && var1.test(var4) && !isNearlyBroken(var4)) {
            return true;
         }
      }

      return false;
   }

   private static int countInBag(BoryaEntity var0, Predicate<ItemStack> var1) {
      int var2 = 0;
      Container var3 = var0.bag();

      for (int var4 = 0; var4 < var3.getContainerSize(); var4++) {
         ItemStack var5 = var3.getItem(var4);
         if (!var5.isEmpty() && var1.test(var5)) {
            var2 += var5.getCount();
         }
      }

      return var2;
   }

   private ServerPlayer findAskPlayer(ServerLevel var1, BoryaEntity var2) {
      if (this.askPlayerId != null) {
         for (ServerPlayer var4 : var1.players()) {
            if (var4.getUUID().equals(this.askPlayerId) && !var4.isSpectator()) {
               return var4;
            }
         }
      }

      return findNearestPlayer(var1, var2, 24.0);
   }

   private static ServerPlayer findNearestPlayer(ServerLevel var0, BoryaEntity var1, double var2) {
      ServerPlayer var4 = null;
      double var5 = var2 * var2;

      for (ServerPlayer var8 : var0.players()) {
         if (!var8.isSpectator() && BoryaMultiplayerHelper.isOwnedByOrUnowned(var1, var8)) {
            double var9 = var8.distanceToSqr(var1);
            if (var9 < var5) {
               var5 = var9;
               var4 = var8;
            }
         }
      }

      return var4;
   }

   private static List<Container> collectSources(BoryaEntity var0, ServerLevel var1, int var2) {
      ArrayList var3 = new ArrayList();
      var3.add(var0.bag());
      HashSet var4 = new HashSet();
      BlockPos var5 = var0.blockPosition();

      for (BlockPos var7 : BlockPos.betweenClosed(var5.offset(-var2, -4, -var2), var5.offset(var2, 4, var2))) {
         if (var1.isLoaded(var7)) {
            BlockEntity var8 = var1.getBlockEntity(var7);
            if (AddonBoryaState.isStorageContainer(var8)) {
               BlockPos var9 = ChestSortLogic.canonicalChestPos(var1, var7.immutable());
               if (var4.add(var9) && !BoryaSmartChestHelper.isChestProtected(var1, var9)) {
                  Container var10 = AddonBoryaState.resolveStorageContainer(var1, var9);
                  if (var10 != null) {
                     var3.add(var10);
                  }
               }
            }
         }
      }

      return var3;
   }

   public static boolean tryHandleChatCraft(BoryaEntity var0, ServerLevel var1, ServerPlayer var2, String var3, String[] var4) {
      if (var0 != null && var1 != null && var3 != null && !var3.isEmpty()) {
         boolean var5 = var3.contains("скрафт")
            || var3.contains("крафт")
            || var3.contains("смастер")
            || var3.contains("накрафт")
            || var3.contains("испек")
            || var3.contains("сделай себе")
            || var3.contains("сделай кирк")
            || var3.contains("сделай топор")
            || var3.contains("сделай меч")
            || var3.contains("сделай лопат")
            || var3.contains("сделай мотыг")
            || var3.contains("сделай инструмент")
            || var3.contains("сделай хлеб")
            || var3.contains("сделай факел")
            || var3.contains("сделай щит")
            || var3.contains("сделай брон")
            || var3.contains("сделай удочк")
            || var3.contains("сделай ножниц");
         if (!var5) {
            return false;
         }

         if (!var3.contains("умеешь") && !var3.contains("можешь ли") && !var3.contains("как крафт")) {
            boolean var6 = var3.contains("хлеб") || var3.contains("испек");
            boolean var7 = var3.contains("кирк");
            boolean var8 = var3.contains("топор");
            boolean var9 = var3.contains("меч");
            boolean var10 = var3.contains("лопат");
            boolean var11 = var3.contains("мотыг");
            boolean var12 = var3.contains("щит");
            boolean var13 = var3.contains("удочк");
            boolean var14 = var3.contains("ножниц");
            boolean var15 = var3.contains("факел");
            boolean var16 = var3.contains("брон") || var3.contains("шлем") || var3.contains("нагруд") || var3.contains("понож") || var3.contains("ботин");
            boolean var17 = var3.contains("инструмент")
               || var3.contains("снаряж")
               || var3.contains("себе")
               || !var6 && !var7 && !var8 && !var9 && !var10 && !var11 && !var12 && !var13 && !var14 && !var15 && !var16;
            Vec3 var18 = var2 != null ? var2.getEyePosition() : var0.position();
            BlockPos var19 = findNearestCraftingTable(var1, var0.blockPosition(), 18);
            boolean var20 = (var15 || var14) && !var6 && !var7 && !var8 && !var9 && !var10 && !var11 && !var12 && !var13 && !var16 && !var17;
            if (!var20 && var19 == null) {
               AddonSpeech.speakExact(var0, "рядом нет верстака — поставь верстак поближе и я сразу скрафчу!", "вопрос", 8, (String)null, var18);
               return true;
            }

            List var21 = collectSources(var0, var1, 16);
            int var22 = Math.max(2, Math.max(Math.max(OpenSkills.инструменты(), unlockedPickTier()), Math.max(unlockedSwordTier(), unlockedArmorTier())));
            ArrayList var23 = new ArrayList();
            if (var6) {
               int var24 = Math.min(8, countMatching(var21, var0x -> var0x.is(Items.WHEAT)) / 3);
               if (var24 <= 0) {
                  AddonSpeech.speakExact(
                     var0, "для хлеба нужна пшеница (3 штуки на буханку), а у меня и в сундуках рядом её нет!", "вопрос", 8, (String)null, var18
                  );
                  return true;
               }

               for (int var25 = 0; var25 < var24; var25++) {
                  var23.add(
                     new CraftWorkLogic.CraftRecipe(
                        "bread_" + var25, "хлеб", false, new ItemStack(Items.BREAD, 1), (EquipmentSlot)null, 0, 0, 0, 0, 0, 0, 0, 3
                     )
                  );
               }
            }

            if (var7 || var17) {
               int var30 = var7 ? 0 : bestTierOf(var0, var0x -> var0x.getItem() instanceof PickaxeItem);
               addFirstAffordableTieredTool(
                  var23,
                  var21,
                  "pick",
                  var22,
                  var30,
                  true,
                  "кирку",
                  Items.DIAMOND_PICKAXE,
                  Items.IRON_PICKAXE,
                  Items.STONE_PICKAXE,
                  Items.WOODEN_PICKAXE,
                  3,
                  2
               );
            }

            if (var8 || var17) {
               int var31 = var8 ? 0 : bestTierOf(var0, var0x -> var0x.getItem() instanceof AxeItem);
               addFirstAffordableTieredTool(
                  var23,
                  var21,
                  "axe",
                  var22,
                  var31,
                  false,
                  "топор",
                  Items.DIAMOND_AXE,
                  Items.IRON_AXE,
                  Items.STONE_AXE,
                  Items.WOODEN_AXE,
                  3,
                  2
               );
            }

            if (var9 || var17) {
               int var32 = var9 ? 0 : bestTierOf(var0, var0x -> var0x.getItem() instanceof SwordItem);
               addFirstAffordableTieredTool(
                  var23,
                  var21,
                  "sword",
                  var22,
                  var32,
                  false,
                  "меч",
                  Items.DIAMOND_SWORD,
                  Items.IRON_SWORD,
                  Items.STONE_SWORD,
                  Items.WOODEN_SWORD,
                  2,
                  1
               );
            }

            if (var10 || var17) {
               int var33 = var10 ? 0 : bestTierOf(var0, var0x -> var0x.getItem() instanceof ShovelItem);
               addFirstAffordableTieredTool(
                  var23,
                  var21,
                  "shovel",
                  var22,
                  var33,
                  true,
                  "лопату",
                  Items.DIAMOND_SHOVEL,
                  Items.IRON_SHOVEL,
                  Items.STONE_SHOVEL,
                  Items.WOODEN_SHOVEL,
                  1,
                  2
               );
            }

            if (var11) {
               addFirstAffordableTieredTool(
                  var23,
                  var21,
                  "hoe",
                  var22,
                  0,
                  true,
                  "мотыгу",
                  Items.DIAMOND_HOE,
                  Items.IRON_HOE,
                  Items.STONE_HOE,
                  Items.WOODEN_HOE,
                  2,
                  2
               );
            }

            if (var12) {
               CraftWorkLogic.CraftRecipe var34 = new CraftWorkLogic.CraftRecipe(
                  "shield", "щит", true, new ItemStack(Items.SHIELD), (EquipmentSlot)null, 0, 1, 0, 6, 0, 0, 0
               );
               if (canAfford(var21, var34)) {
                  var23.add(var34);
               }
            }

            if (var13) {
               CraftWorkLogic.CraftRecipe var35 = new CraftWorkLogic.CraftRecipe(
                  "rod", "удочку", false, new ItemStack(Items.FISHING_ROD), (EquipmentSlot)null, 0, 0, 0, 0, 3, 2, 0
               );
               if (canAfford(var21, var35)) {
                  var23.add(var35);
               }
            }

            if (var14) {
               CraftWorkLogic.CraftRecipe var36 = new CraftWorkLogic.CraftRecipe(
                  "shears", "ножницы", false, new ItemStack(Items.SHEARS), (EquipmentSlot)null, 0, 2, 0, 0, 0, 0, 0
               );
               if (canAfford(var21, var36)) {
                  var23.add(var36);
               }
            }

            if (var15) {
               CraftWorkLogic.CraftRecipe var37 = new CraftWorkLogic.CraftRecipe(
                  "torch", "факелы", false, new ItemStack(Items.TORCH, 12), (EquipmentSlot)null, 0, 0, 0, 0, 3, 0, 3
               );
               if (canAfford(var21, var37)) {
                  var23.add(var37);
               }
            }

            if (var16) {
               ArrayList var38 = new ArrayList();
               int var41 = Math.max(3, unlockedArmorTier());
               addArmorUpgradeIfNeeded(
                  var38,
                  var0,
                  "chest",
                  EquipmentSlot.CHEST,
                  var41,
                  Items.DIAMOND_CHESTPLATE,
                  "алмазный нагрудник",
                  Items.IRON_CHESTPLATE,
                  "железный нагрудник",
                  8
               );
               addArmorUpgradeIfNeeded(
                  var38, var0, "legs", EquipmentSlot.LEGS, var41, Items.DIAMOND_LEGGINGS, "алмазные поножи", Items.IRON_LEGGINGS, "железные поножи", 7
               );
               addArmorUpgradeIfNeeded(
                  var38, var0, "head", EquipmentSlot.HEAD, var41, Items.DIAMOND_HELMET, "алмазный шлем", Items.IRON_HELMET, "железный шлем", 5
               );
               addArmorUpgradeIfNeeded(
                  var38, var0, "feet", EquipmentSlot.FEET, var41, Items.DIAMOND_BOOTS, "алмазные ботинки", Items.IRON_BOOTS, "железные ботинки", 4
               );
               HashSet var26 = new HashSet();

               for (CraftWorkLogic.CraftRecipe var28 : var38) {
                  if (!var26.contains(var28.slotKey) && canAfford(var21, var28)) {
                     var26.add(var28.slotKey);
                     var23.add(var28);
                  }
               }
            }

            if (var17 && !var6 && countInBag(var0, var0x -> var0x.has(DataComponents.FOOD) && !var0x.is(Items.ROTTEN_FLESH)) < 6) {
               int var39 = Math.min(3, countMatching(var21, var0x -> var0x.is(Items.WHEAT)) / 3);

               for (int var42 = 0; var42 < var39; var42++) {
                  var23.add(
                     new CraftWorkLogic.CraftRecipe(
                        "bread_auto_" + var42, "хлеб", false, new ItemStack(Items.BREAD, 1), (EquipmentSlot)null, 0, 0, 0, 0, 0, 0, 0, 3
                     )
                  );
               }
            }

            if (var23.isEmpty()) {
               AddonSpeech.speakExact(var0, "у меня либо уже всё есть, либо не хватает ресурсов в мешке и сундуках рядом!", "вопрос", 8, (String)null, var18);
               return true;
            }

            int var40 = 0;
            ArrayList var43 = new ArrayList();

            for (CraftWorkLogic.CraftRecipe var46 : var23) {
               if (canAfford(var21, var46) && consumeForRecipe(var0, var21, var46)) {
                  ItemStack var47 = var46.result.copy();
                  if (var46.equipSlot != null
                     && (var46.equipSlot != EquipmentSlot.CHEST || !var0.getItemBySlot(EquipmentSlot.CHEST).is(Items.ELYTRA))) {
                     ItemStack var29 = var0.getItemBySlot(var46.equipSlot);
                     var0.setItemSlot(var46.equipSlot, var47);
                     if (!var29.isEmpty()) {
                        AddonBoryaState.stowOrDrop(var0, var29.copy());
                     }
                  } else {
                     AddonBoryaState.stowOrDrop(var0, var47);
                  }

                  if (var47.is(Items.BREAD)) {
                     var40 += var47.getCount();
                  } else {
                     var43.add(var46.ruName);
                  }
               }
            }

            if (var40 > 0) {
               var43.add(var40 > 1 ? "хлеб (" + var40 + " шт.)" : "хлеб");
            }

            if (var43.isEmpty()) {
               AddonSpeech.speakExact(
                  var0, "ресурсов чуть-чуть не хватило для крафта — закинь дерева, камня, железа или пшеницы!", "вопрос", 8, (String)null, var18
               );
               return true;
            } else {
               var0.swing(InteractionHand.MAIN_HAND);
               BlockPos var45 = var19 != null ? var19 : var0.blockPosition();
               var1.playSound((Player)null, var45, SoundEvents.ANVIL_USE, SoundSource.BLOCKS, 0.55F, 1.2F);
               var1.sendParticles(
                  ParticleTypes.HAPPY_VILLAGER, var45.getX() + 0.5, var45.getY() + 1.05, var45.getZ() + 0.5, 10, 0.3, 0.2, 0.3, 0.04
               );
               AddonSpeech.speakExact(var0, "готово! скрафтил: " + String.join(", ", var43) + "!", "радость", 9, "CELEBRATE_HOP", var18);
               return true;
            }
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   private static void addFirstAffordableTieredTool(
      List<CraftWorkLogic.CraftRecipe> var0,
      List<Container> var1,
      String var2,
      int var3,
      int var4,
      boolean var5,
      String var6,
      Item var7,
      Item var8,
      Item var9,
      Item var10,
      int var11,
      int var12
   ) {
      ArrayList var13 = new ArrayList();
      addTieredTool(var13, var2, Math.max(1, var3), var4, var5, var6, var7, var8, var9, var10, var11, var12);

      for (CraftWorkLogic.CraftRecipe var15 : var13) {
         if (canAfford(var1, var15)) {
            var0.add(var15);
            return;
         }
      }
   }

   private static boolean canAfford(List<Container> var0, CraftWorkLogic.CraftRecipe var1) {
      if (var1.diamonds > 0 && countMatching(var0, var0x -> var0x.is(Items.DIAMOND)) < var1.diamonds) {
         return false;
      }

      if (var1.iron > 0 && countMatching(var0, var0x -> var0x.is(Items.IRON_INGOT)) < var1.iron) {
         return false;
      }

      if (var1.cobble > 0
         && countMatching(var0, var0x -> var0x.is(Items.COBBLESTONE) || var0x.is(Items.COBBLED_DEEPSLATE)) < var1.cobble) {
         return false;
      }

      if (var1.string > 0 && countMatching(var0, var0x -> var0x.is(Items.STRING)) < var1.string) {
         return false;
      }

      if (var1.coal > 0 && countMatching(var0, CraftWorkLogic::isGoodFuel) < var1.coal) {
         return false;
      }

      if (var1.wheat > 0 && countMatching(var0, var0x -> var0x.is(Items.WHEAT)) < var1.wheat) {
         return false;
      }

      int var2 = countMatching(var0, var0x -> var0x.is(Items.STICK));
      int var3 = Math.max(0, var1.sticks - var2);
      int var4 = var3 > 0 ? (var3 + 3) / 4 * 2 : 0;
      int var5 = var1.planks + var4;
      if (var5 > 0) {
         int var6 = countMatching(var0, var0x -> var0x.is(ItemTags.PLANKS))
            + countMatching(var0, var0x -> var0x.is(ItemTags.LOGS)) * 4;
         if (var6 < var5) {
            return false;
         }
      }

      return true;
   }

   private static boolean consumeForRecipe(BoryaEntity var0, List<Container> var1, CraftWorkLogic.CraftRecipe var2) {
      if (!canAfford(var1, var2)) {
         return false;
      }

      if (var2.diamonds > 0 && consumeMatching(var1, var0x -> var0x.is(Items.DIAMOND), var2.diamonds) < var2.diamonds) {
         return false;
      }

      if (var2.iron > 0 && consumeMatching(var1, var0x -> var0x.is(Items.IRON_INGOT), var2.iron) < var2.iron) {
         return false;
      }

      if (var2.cobble > 0
         && consumeMatching(var1, var0x -> var0x.is(Items.COBBLESTONE) || var0x.is(Items.COBBLED_DEEPSLATE), var2.cobble) < var2.cobble
         )
       {
         return false;
      }

      if (var2.string > 0 && consumeMatching(var1, var0x -> var0x.is(Items.STRING), var2.string) < var2.string) {
         return false;
      }

      if (var2.coal > 0 && consumeMatching(var1, CraftWorkLogic::isGoodFuel, var2.coal) < var2.coal) {
         return false;
      }

      if (var2.wheat > 0 && consumeMatching(var1, var0x -> var0x.is(Items.WHEAT), var2.wheat) < var2.wheat) {
         return false;
      }

      int var3 = 0;
      int var4 = 0;
      if (var2.sticks > 0) {
         int var5 = consumeMatching(var1, var0x -> var0x.is(Items.STICK), var2.sticks);
         int var6 = var2.sticks - var5;
         if (var6 > 0) {
            int var7 = (var6 + 3) / 4;
            var3 = var7 * 2;
            var4 = var7 * 4 - var6;
         }
      }

      int var8 = var2.planks + var3;
      if (var8 > 0 && !consumePlanksOrLogs(var0, var1, var8)) {
         return false;
      }

      if (var4 > 0) {
         AddonBoryaState.stowOrDrop(var0, new ItemStack(Items.STICK, var4));
      }

      return true;
   }

   private static boolean consumePlanksOrLogs(BoryaEntity var0, List<Container> var1, int var2) {
      int var3 = consumeMatching(var1, var0x -> var0x.is(ItemTags.PLANKS), var2);
      int var4 = var2 - var3;
      if (var4 > 0) {
         int var5 = (var4 + 3) / 4;
         int var6 = consumeMatching(var1, var0x -> var0x.is(ItemTags.LOGS), var5);
         if (var6 < var5) {
            return false;
         }

         int var7 = var6 * 4 - var4;
         if (var7 > 0) {
            AddonBoryaState.stowOrDrop(var0, new ItemStack(Items.OAK_PLANKS, var7));
         }
      }

      return true;
   }

   private static int sourceSlotLimit(Container var0) {
      return AddonBoryaState.mainBagLimit(var0);
   }

   private static int countMatching(List<Container> var0, Predicate<ItemStack> var1) {
      int var2 = 0;

      for (Container var4 : var0) {
         int var5 = sourceSlotLimit(var4);

         for (int var6 = 0; var6 < var5; var6++) {
            ItemStack var7 = var4.getItem(var6);
            if (!var7.isEmpty() && var1.test(var7)) {
               var2 += var7.getCount();
            }
         }
      }

      return var2;
   }

   private static int consumeMatching(List<Container> var0, Predicate<ItemStack> var1, int var2) {
      int var3 = var2;

      for (Container var5 : var0) {
         int var6 = sourceSlotLimit(var5);

         for (int var7 = 0; var7 < var6 && var3 > 0; var7++) {
            ItemStack var8 = var5.getItem(var7);
            if (!var8.isEmpty() && var1.test(var8)) {
               int var9 = Math.min(var3, var8.getCount());
               var8.shrink(var9);
               if (var8.isEmpty()) {
                  var5.setItem(var7, ItemStack.EMPTY);
               }

               var5.setChanged();
               var3 -= var9;
            }
         }
      }

      return var2 - var3;
   }

   private static Item findFirstItem(List<Container> var0, Predicate<ItemStack> var1) {
      for (Container var3 : var0) {
         int var4 = sourceSlotLimit(var3);

         for (int var5 = 0; var5 < var4; var5++) {
            ItemStack var6 = var3.getItem(var5);
            if (!var6.isEmpty() && var1.test(var6)) {
               return var6.getItem();
            }
         }
      }

      return Items.COAL;
   }

   private static boolean isGoodFuel(ItemStack var0) {
      return var0.is(Items.COAL) || var0.is(Items.CHARCOAL);
   }

   private static boolean furnaceHasWork(BoryaEntity var0, ServerLevel var1, BlockPos var2) {
      if (var1.getBlockEntity(var2) instanceof AbstractFurnaceBlockEntity var4) {
         if (!var4.getItem(2).isEmpty() && var4.getItem(2).is(Items.IRON_INGOT)) {
            return true;
         }

         List var5 = collectSources(var0, var1, 16);
         int var6 = countMatching(var5, var0x -> var0x.is(Items.RAW_IRON));
         ItemStack var7 = var4.getItem(1);
         boolean var8 = !var7.isEmpty() && !var7.is(Items.BUCKET) && AbstractFurnaceBlockEntity.isFuel(var7);
         boolean var9 = !var7.isEmpty() && !var8;
         boolean var10 = !var9 && (var8 || countMatching(var5, CraftWorkLogic::isGoodFuel) > 0);
         ItemStack var11 = var4.getItem(0);
         return var6 > 0 && var10 && (var11.isEmpty() || var11.is(Items.RAW_IRON) && var11.getCount() < 16);
      } else {
         return false;
      }
   }

   private static BlockPos findNearestCraftingTable(ServerLevel var0, BlockPos var1, int var2) {
      BlockPos var3 = null;
      double var4 = Double.MAX_VALUE;

      for (BlockPos var7 : BlockPos.betweenClosed(var1.offset(-var2, -5, -var2), var1.offset(var2, 5, var2))) {
         if (var0.isLoaded(var7) && var0.getBlockState(var7).is(Blocks.CRAFTING_TABLE)) {
            double var8 = var7.distSqr(var1);
            if (var8 < var4) {
               var4 = var8;
               var3 = var7.immutable();
            }
         }
      }

      return var3;
   }

   private static BlockPos findNearestFurnace(ServerLevel var0, BlockPos var1, int var2) {
      BlockPos var3 = null;
      double var4 = Double.MAX_VALUE;

      for (BlockPos var7 : BlockPos.betweenClosed(var1.offset(-var2, -5, -var2), var1.offset(var2, 5, var2))) {
         if (var0.isLoaded(var7)) {
            BlockState var8 = var0.getBlockState(var7);
            if (var8.is(Blocks.FURNACE) || var8.is(Blocks.BLAST_FURNACE)) {
               double var9 = var7.distSqr(var1);
               if (var9 < var4) {
                  var4 = var9;
                  var3 = var7.immutable();
               }
            }
         }
      }

      return var3;
   }

   private static BlockPos findLenientStandPos(ServerLevel var0, BoryaEntity var1, BlockPos var2) {
      BlockPos var3 = null;
      double var4 = Double.MAX_VALUE;

      for (int var6 = -2; var6 <= 2; var6++) {
         for (int var7 = -2; var7 <= 2; var7++) {
            if (var6 != 0 || var7 != 0) {
               int var8 = var6 * var6 + var7 * var7;
               if (var8 <= 5) {
                  for (int var9 = -1; var9 <= 2; var9++) {
                     BlockPos var10 = var2.offset(var6, var9, var7);
                     if (var0.getFluidState(var10).isEmpty()
                        && var0.getFluidState(var10.above()).isEmpty()
                        && !var0.getBlockState(var10).blocksMotion()
                        && !var0.getBlockState(var10.above()).blocksMotion()
                        && !var0.getBlockState(var10.below()).getCollisionShape(var0, var10.below()).isEmpty()) {
                        double var11 = var8 * 5.0 + var10.distToCenterSqr(var1.position()) * 0.25 + Math.abs(var9) * 2.0;
                        if (var11 < var4) {
                           var4 = var11;
                           var3 = var10.immutable();
                        }
                     }
                  }
               }
            }
         }
      }

      return var3;
   }

   private static final class AskMemory {
      String lastSignature = "";
      long lastAskedMs = 0L;
   }

   private record CraftRecipe(
      String slotKey,
      String ruName,
      boolean isArmor,
      ItemStack result,
      EquipmentSlot equipSlot,
      int diamonds,
      int iron,
      int cobble,
      int planks,
      int sticks,
      int string,
      int coal,
      int wheat
   ) {
      CraftRecipe(
         String var1, String var2, boolean var3, ItemStack var4, EquipmentSlot var5, int var6, int var7, int var8, int var9, int var10, int var11, int var12
      ) {
         this(var1, var2, var3, var4, var5, var6, var7, var8, var9, var10, var11, var12, 0);
      }
   }

   private enum Phase {
      WALK_TO_ASK,
      WAIT_ANSWER,
      PLAN,
      WALK_CHEST,
      TAKE_READY,
      WALK_FURNACE,
      USE_FURNACE,
      WALK_TABLE,
      CRAFT_WORK,
      DONE;
   }

   private record ReadyPickup(String slotKey, String ruName, BlockPos chestPos, int containerSlot, EquipmentSlot equipSlot, Item expectedItem) {
   }
}

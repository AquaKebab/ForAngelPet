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
import net.minecraft.class_1263;
import net.minecraft.class_1268;
import net.minecraft.class_1304;
import net.minecraft.class_1657;
import net.minecraft.class_1738;
import net.minecraft.class_1743;
import net.minecraft.class_1787;
import net.minecraft.class_1792;
import net.minecraft.class_1794;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_1810;
import net.minecraft.class_1819;
import net.minecraft.class_1820;
import net.minecraft.class_1821;
import net.minecraft.class_1829;
import net.minecraft.class_1831;
import net.minecraft.class_1832;
import net.minecraft.class_1834;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_2398;
import net.minecraft.class_243;
import net.minecraft.class_2561;
import net.minecraft.class_2586;
import net.minecraft.class_2609;
import net.minecraft.class_2680;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import net.minecraft.class_3417;
import net.minecraft.class_3419;
import net.minecraft.class_3489;
import net.minecraft.class_9334;

public final class CraftWorkLogic {
   private CraftWorkLogic.Phase phase = CraftWorkLogic.Phase.DONE;
   private UUID askPlayerId = null;
   private class_2338 readyChestPos = null;
   private class_2338 furnacePos = null;
   private class_2338 tablePos = null;
   private final List<CraftWorkLogic.ReadyPickup> readyQueue = new ArrayList<>();
   private final List<CraftWorkLogic.CraftRecipe> craftQueue = new ArrayList<>();
   private final Set<class_2338> visitedReadyChests = new HashSet<>();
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
      } else if (!(var1.method_37908() instanceof class_3218 var3)) {
         return false;
      } else {
         if (var1.погиб()
            || var1.вОбмороке()
            || var1.method_6113()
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

         if (var1.method_5968() != null) {
            return false;
         }

         AddonBoryaState.Data var4 = AddonBoryaState.of(var1);
         long var5 = var3.method_8510();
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

            class_2338 var27 = var17 ? findNearestCraftingTable(var3, var1.method_24515(), 16) : null;

            for (CraftWorkLogic.CraftRecipe var20 : var10) {
               boolean var21 = !var20.result.method_31574(class_1802.field_8810) && !var20.result.method_31574(class_1802.field_8868);
               if ((!var21 || var27 != null) && canAfford(var22, var20)) {
                  var11 = true;
                  var14.add("c:" + var20.slotKey + ":" + var20.ruName);
                  if (canAfford(var24, var20)) {
                     var12 = true;
                  }
               }
            }

            if (!var11 && var10.stream().anyMatch(var0 -> var0.iron > 0)) {
               class_2338 var29 = findNearestFurnace(var3, var1.method_24515(), 14);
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
         CraftWorkLogic.AskMemory var25 = ASK_MEMORY.get(var1.method_5667());
         if (var25 != null && var23.equals(var25.lastSignature) && var7 - var25.lastAskedMs < 1500000L) {
            return false;
         }

         class_3222 var26 = findNearestPlayer(var3, var1, 24.0);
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
      if (var1.method_37908() instanceof class_3218 var3) {
         this.inspectSummary(var1, var3);
         class_3222 var4 = findNearestPlayer(var3, var1, 24.0);
         AddonBoryaState.Data var5 = AddonBoryaState.of(var1);
         if (Boolean.TRUE.equals(var5.craftAskReply)) {
            var5.craftAskReply = null;
            var5.craftAskUntilTick = 0L;
            this.askPlayerId = var4 != null ? var4.method_5667() : this.askPlayerId;
            AddonSpeech.speakExact(var1, "ура, спасибо! щас всё себе сделаю!", "радость", 9, "CELEBRATE_HOP", var4 != null ? var4.method_33571() : null);
            this.phase = CraftWorkLogic.Phase.PLAN;
            AddonBoryaState.setStatus(var1, "Мастерит снаряжение", class_1802.field_8465);
         } else if (var4 != null) {
            this.askPlayerId = var4.method_5667();
            this.phase = CraftWorkLogic.Phase.WALK_TO_ASK;
            AddonBoryaState.setStatus(var1, "Идёт спросить про снаряжение", class_1802.field_8465);
         } else {
            this.phase = CraftWorkLogic.Phase.PLAN;
            AddonBoryaState.setStatus(var1, "Мастерит из своих запасов", class_1802.field_8465);
         }
      } else {
         this.phase = CraftWorkLogic.Phase.DONE;
      }
   }

   public void end(BoryaEntity var1) {
      var1.stop();
      var1.method_5942().method_6340();
      AddonBoryaState.Data var2 = AddonBoryaState.of(var1);
      long var3 = var1.method_37908() != null ? var1.method_37908().method_8510() : 0L;
      boolean var5 = this.phase == CraftWorkLogic.Phase.WAIT_ANSWER
         && var2.craftAskReply == null
         && var2.craftAskUntilTick > var3
         && var1.method_5805()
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
            || var1.method_6113()
            || ElytraFlightHelper.isFlying(var1)
            || PortalAndDimensionHelper.hasActivePlayerCommand(var1)
            || AddonBoryaState.hasAnyOrder(var1)
            || var1.method_5968() != null;
      } else {
         return !var1.погиб()
               && !var1.вОбмороке()
               && !var1.method_6113()
               && !var1.неДоРазговоров()
               && !ElytraFlightHelper.isFlying(var1)
               && !PortalAndDimensionHelper.hasActivePlayerCommand(var1)
            ? AddonBoryaState.hasAnyOrder(var1) || var1.switched("ходить за мной") || var1.method_5968() != null
            : true;
      }
   }

   public void tick(BoryaEntity var1) {
      if (var1.method_37908() instanceof class_3218 var3) {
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

   private void inspectSummary(BoryaEntity var1, class_3218 var2) {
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
      class_2338 var10 = findNearestCraftingTable(var2, var1.method_24515(), 20);

      for (CraftWorkLogic.CraftRecipe var7 : buildDesiredRecipes(var1)) {
         boolean var8 = !var7.result.method_31574(class_1802.field_8810) && !var7.result.method_31574(class_1802.field_8868);
         if ((!var8 || var10 != null) && canAfford(var9, var7)) {
            if (var7.isArmor) {
               this.hasArmorWork = true;
            } else {
               this.hasToolWork = true;
            }
         }
      }
   }

   private void tickWalkToAsk(BoryaEntity var1, class_3218 var2) {
      class_3222 var3 = this.findAskPlayer(var2, var1);
      if (var3 == null || var1.method_5858(var3) > 784.0) {
         AddonBoryaState.of(var1).nextAutoCraftMs = System.currentTimeMillis() + 60000L;
         this.phase = CraftWorkLogic.Phase.DONE;
      } else if (!(var1.method_5858(var3) <= 17.64)) {
         if (++this.approachTicks > 140) {
            var1.stop();
            AddonBoryaState.of(var1).nextAutoCraftMs = System.currentTimeMillis() + 60000L;
            this.phase = CraftWorkLogic.Phase.DONE;
         } else if (this.repathCooldown <= 0) {
            var1.sendTo(var3.method_24515());
            this.repathCooldown = 12;
         }
      } else {
         var1.stop();
         var1.method_5988().method_6226(var3, 20.0F, 20.0F);
         var1.eyes().смотреть(var3.method_33571(), true);
         long var4 = var2.method_8510();
         long var6 = System.currentTimeMillis();
         AddonBoryaState.Data var8 = AddonBoryaState.of(var1);
         var8.nextAutoCraftMs = Math.max(var8.nextAutoCraftMs, var6 + 600000L);
         CraftWorkLogic.AskMemory var9 = ASK_MEMORY.computeIfAbsent(var1.method_5667(), var0 -> new CraftWorkLogic.AskMemory());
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

         AddonSpeech.speakExact(var1, var11, "вопрос", 8, (String)null, var3.method_33571());
         var2.method_8396((class_1657)null, var1.method_24515(), class_3417.field_15051, class_3419.field_15254, 0.7F, 1.15F);
         var3.method_43496(class_2561.method_43470("§6[Боря] §eСпрашивает, можно ли ему сделать §f" + var10 + "§e. Нажми §aR §eи ответь!"));
         AddonBoryaState.setStatus(var1, "Ждёт разрешения (R)", class_1802.field_8465);
         this.phase = CraftWorkLogic.Phase.WAIT_ANSWER;
      }
   }

   private void tickWaitAnswer(BoryaEntity var1, class_3218 var2) {
      long var3 = var2.method_8510();
      AddonBoryaState.Data var5 = AddonBoryaState.of(var1);
      class_3222 var6 = this.findAskPlayer(var2, var1);
      if (var6 != null) {
         var1.method_5988().method_6226(var6, 20.0F, 20.0F);
         var1.eyes().смотреть(var6.method_33571(), false);
      }

      if (Boolean.TRUE.equals(var5.craftAskReply)) {
         var5.craftAskUntilTick = 0L;
         var5.craftAskReply = null;
         AddonSpeech.speakExact(var1, "ура, спасибо! щас всё себе сделаю!", "радость", 9, "CELEBRATE_HOP", var6 != null ? var6.method_33571() : null);
         this.phase = CraftWorkLogic.Phase.PLAN;
      } else if (Boolean.FALSE.equals(var5.craftAskReply)) {
         var5.craftAskUntilTick = 0L;
         var5.craftAskReply = null;
         var5.nextCraftAskDeniedMs = System.currentTimeMillis() + 1800000L;
         AddonSpeech.speakExact(var1, "ладно, понял, ничего брать и крафтить не буду", "спокойно", 12, (String)null, var6 != null ? var6.method_33571() : null);
         this.phase = CraftWorkLogic.Phase.DONE;
      } else if (var3 >= var5.craftAskUntilTick || var6 == null || var1.method_5858(var6) > 484.0) {
         var5.craftAskUntilTick = 0L;
         var5.craftAskReply = null;
         var5.nextAutoCraftMs = System.currentTimeMillis() + 900000L;
         AddonSpeech.speakExact(var1, "ладно, спрошу потом как-нибудь", "спокойно", 3, (String)null, (class_243)null);
         this.phase = CraftWorkLogic.Phase.DONE;
      }
   }

   private void tickPlan(BoryaEntity var1, class_3218 var2) {
      boolean var3 = this.askPlayerId != null;
      if (var3 && this.readyQueue.isEmpty() && this.chestTakeTrips < 3) {
         List var4 = findReadyChestPickups(var1, var2, 16);
         var4.removeIf(var1x -> var1x == null || var1x.chestPos == null || this.visitedReadyChests.contains(var1x.chestPos));
         if (!var4.isEmpty()) {
            class_2338 var12 = ((CraftWorkLogic.ReadyPickup)var4.get(0)).chestPos;

            for (CraftWorkLogic.ReadyPickup var15 : var4) {
               if (var15.chestPos.equals(var12)) {
                  this.readyQueue.add(var15);
               }
            }

            this.readyChestPos = var12;
            this.approachTicks = 0;
            this.repathCooldown = 0;
            this.phase = CraftWorkLogic.Phase.WALK_CHEST;
            AddonBoryaState.setStatus(var1, "Берёт снаряжение из сундука", class_1802.field_8106);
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
            class_2338 var6 = findNearestFurnace(var2, var1.method_24515(), 18);
            if (var6 != null && furnaceHasWork(var1, var2, var6)) {
               this.furnacePos = var6;
               this.approachTicks = 0;
               this.repathCooldown = 0;
               this.phase = CraftWorkLogic.Phase.WALK_FURNACE;
               AddonBoryaState.setStatus(var1, "Идёт к печке", class_1802.field_8732);
               return;
            }
         }

         List var13 = var3 ? collectSources(var1, var2, 16) : List.of(var1.bag());
         this.tablePos = findNearestCraftingTable(var2, var1.method_24515(), 20);
         this.craftQueue.clear();
         HashSet var7 = new HashSet();

         for (CraftWorkLogic.CraftRecipe var9 : var11) {
            boolean var10 = !var9.result.method_31574(class_1802.field_8810) && !var9.result.method_31574(class_1802.field_8868);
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
            AddonBoryaState.setStatus(var1, "Идёт к верстаку", class_1802.field_8465);
         }
      }
   }

   private void tickWalkStation(BoryaEntity var1, class_3218 var2, class_2338 var3, CraftWorkLogic.Phase var4, int var5) {
      if (var3 == null) {
         this.finishAndAnnounce(var1);
         this.phase = CraftWorkLogic.Phase.DONE;
      } else if (CoreBugFixHooks.hasDirectBlockReach(var1, var2, var3, 2.05, 1.55)) {
         var1.stop();
         class_243 var6 = class_243.method_24953(var3);
         var1.method_5988().method_6230(var6.field_1352, var6.field_1351, var6.field_1350, 20.0F, 20.0F);
         var1.eyes().смотреть(var6, false);
         this.phaseTimer = var5;
         this.phase = var4;
      } else if (++this.approachTicks > 140) {
         var1.stop();
         this.finishAndAnnounce(var1);
         this.phase = CraftWorkLogic.Phase.DONE;
      } else if (this.repathCooldown <= 0 || var1.method_5799()) {
         CoreBugFixHooks.navigateToWorkTarget(var1, var2, var3, 1.12);
         this.repathCooldown = 10;
      }
   }

   private void tickTakeReady(BoryaEntity var1, class_3218 var2) {
      if (--this.phaseTimer <= 0) {
         if (this.readyChestPos != null) {
            class_1263 var3 = AddonBoryaState.resolveStorageContainer(var2, this.readyChestPos);
            if (var3 != null) {
               var2.method_8396((class_1657)null, this.readyChestPos, class_3417.field_14982, class_3419.field_15245, 0.55F, 1.05F);
               var1.method_6104(class_1268.field_5808);

               for (CraftWorkLogic.ReadyPickup var5 : this.readyQueue) {
                  if (var5.containerSlot >= 0 && var5.containerSlot < var3.method_5439()) {
                     class_1799 var6 = var3.method_5438(var5.containerSlot);
                     if (!var6.method_7960()
                        && var6.method_31574(var5.expectedItem)
                        && !isNearlyBroken(var6)
                        && (var5.equipSlot == null || var6.method_7909() instanceof class_1738)
                        && (var5.equipSlot != class_1304.field_6174 || !var1.method_6118(class_1304.field_6174).method_31574(class_1802.field_8833))) {
                        class_1799 var7 = var6.method_7971(1);
                        if (var6.method_7960()) {
                           var3.method_5447(var5.containerSlot, class_1799.field_8037);
                        }

                        var3.method_5431();
                        if (var5.equipSlot != null) {
                           class_1799 var8 = var1.method_6118(var5.equipSlot);
                           var1.method_5673(var5.equipSlot, var7);
                           if (!var8.method_7960()) {
                              AddonBoryaState.stowOrDrop(var1, var8.method_7972());
                           }
                        } else {
                           AddonBoryaState.stowOrDrop(var1, var7);
                        }

                        this.takenNames.add(var5.ruName);
                     }
                  }
               }

               var2.method_8396((class_1657)null, this.readyChestPos, class_3417.field_14823, class_3419.field_15245, 0.55F, 1.0F);
            }

            this.visitedReadyChests.add(this.readyChestPos.method_10062());
         }

         this.chestTakeTrips++;
         this.readyQueue.clear();
         this.readyChestPos = null;
         this.phase = CraftWorkLogic.Phase.PLAN;
      }
   }

   private void tickUseFurnace(BoryaEntity var1, class_3218 var2) {
      if (--this.phaseTimer <= 0) {
         if (this.furnacePos != null && var2.method_8321(this.furnacePos) instanceof class_2609 var4) {
            var1.method_6104(class_1268.field_5808);
            class_1799 var5 = var4.method_5438(2);
            if (!var5.method_7960() && var5.method_31574(class_1802.field_8620)) {
               AddonBoryaState.stowOrDrop(var1, var5.method_7972());
               var4.method_5447(2, class_1799.field_8037);
               var4.method_5431();
               var2.method_8396((class_1657)null, this.furnacePos, class_3417.field_15197, class_3419.field_15245, 0.7F, 1.15F);
            }

            List var6 = collectSources(var1, var2, 16);
            class_1799 var7 = var4.method_5438(0);
            int var8 = countMatching(var6, var0 -> var0.method_31574(class_1802.field_33400));
            if (var8 > 0 && (var7.method_7960() || var7.method_31574(class_1802.field_33400) && var7.method_7947() < 16)) {
               int var9 = Math.min(var8, 16 - var7.method_7947());
               class_1799 var10 = var4.method_5438(1);
               boolean var11 = !var10.method_7960() && !var10.method_31574(class_1802.field_8550) && class_2609.method_11195(var10);
               boolean var12 = !var10.method_7960() && !var11;
               int var13 = var11 ? var10.method_7947() : 0;
               boolean var14 = !var12 && (var13 > 0 || countMatching(var6, CraftWorkLogic::isGoodFuel) > 0);
               if (var9 > 0 && var14) {
                  int var15 = consumeMatching(var6, var0 -> var0.method_31574(class_1802.field_33400), var9);
                  if (var15 > 0) {
                     if (var7.method_7960()) {
                        var4.method_5447(0, new class_1799(class_1802.field_33400, var15));
                     } else {
                        var7.method_7933(var15);
                     }

                     if (var13 < 2 && (var10.method_7960() || var10.method_7947() < var10.method_7914())) {
                        Predicate var16 = var10.method_7960() ? CraftWorkLogic::isGoodFuel : var1x -> var1x.method_31574(var10.method_7909());
                        int var17 = countMatching(var6, var16);
                        if (var17 > 0) {
                           int var18 = Math.min(var17, Math.max(1, (var15 + 7) / 8));
                           if (!var10.method_7960()) {
                              var18 = Math.min(var18, var10.method_7914() - var10.method_7947());
                           }

                           class_1792 var19 = var10.method_7960() ? findFirstItem(var6, var16) : var10.method_7909();
                           if (var19 != null && var18 > 0) {
                              var18 = Math.min(var18, var19.method_7882());
                              int var20 = consumeMatching(var6, var1x -> var1x.method_31574(var19), var18);
                              if (var20 > 0) {
                                 if (var10.method_7960()) {
                                    var4.method_5447(1, new class_1799(var19, var20));
                                 } else if (var10.method_31574(var19)) {
                                    var10.method_7933(var20);
                                 }
                              }
                           }
                        }
                     }

                     var4.method_5431();
                     this.smeltedAny = true;
                     var2.method_8396((class_1657)null, this.furnacePos, class_3417.field_15006, class_3419.field_15245, 0.8F, 1.0F);
                     var2.method_14199(
                        class_2398.field_11240,
                        this.furnacePos.method_10263() + 0.5,
                        this.furnacePos.method_10264() + 0.6,
                        this.furnacePos.method_10260() + 0.5,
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

   private void tickCraftWork(BoryaEntity var1, class_3218 var2) {
      if (--this.phaseTimer <= 0) {
         if (this.craftQueue.isEmpty()) {
            this.finishAndAnnounce(var1);
            this.phase = CraftWorkLogic.Phase.DONE;
         } else {
            CraftWorkLogic.CraftRecipe var3 = this.craftQueue.remove(0);
            boolean var4 = this.askPlayerId != null;
            List var5 = var4 ? collectSources(var1, var2, 16) : List.of(var1.bag());
            if (canAfford(var5, var3) && consumeForRecipe(var1, var5, var3)) {
               var1.method_6104(class_1268.field_5808);
               class_1799 var6 = var3.result.method_7972();
               if (var3.equipSlot != null
                  && (var3.equipSlot != class_1304.field_6174 || !var1.method_6118(class_1304.field_6174).method_31574(class_1802.field_8833))) {
                  class_1799 var7 = var1.method_6118(var3.equipSlot);
                  var1.method_5673(var3.equipSlot, var6);
                  if (!var7.method_7960()) {
                     AddonBoryaState.stowOrDrop(var1, var7.method_7972());
                  }
               } else {
                  AddonBoryaState.stowOrDrop(var1, var6);
               }

               this.craftedNames.add(var3.ruName);
               class_2338 var8 = this.tablePos != null ? this.tablePos : var1.method_24515();
               var2.method_8396(
                  (class_1657)null,
                  var8,
                  var3.diamonds <= 0 && var3.iron <= 0 ? class_3417.field_14808 : class_3417.field_14559,
                  class_3419.field_15245,
                  0.55F,
                  1.2F
               );
               var2.method_14199(
                  class_2398.field_11211, var8.method_10263() + 0.5, var8.method_10264() + 1.05, var8.method_10260() + 0.5, 8, 0.3, 0.2, 0.3, 0.04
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
            var1.method_19538()
         );
      } else if (!this.craftedNames.isEmpty()) {
         AddonSpeech.speakExact(
            var1, "готово! скрафтил себе: " + String.join(", ", this.craftedNames) + "!", "радость", 9, "CELEBRATE_HOP", var1.method_19538()
         );
      } else if (!this.takenNames.isEmpty()) {
         AddonSpeech.speakExact(
            var1, "спасибо! взял из сундука: " + String.join(", ", this.takenNames) + "!", "радость", 9, "CELEBRATE_HOP", var1.method_19538()
         );
      } else if (this.smeltedAny) {
         AddonSpeech.speakExact(var1, "закинул руду в печку, как переплавится сразу сделаю вещи!", "спокойно", 9, (String)null, (class_243)null);
      }
   }

   private static List<CraftWorkLogic.ReadyPickup> findReadyChestPickups(BoryaEntity var0, class_3218 var1, int var2) {
      ArrayList var3 = new ArrayList();
      HashSet var4 = new HashSet();
      HashSet var5 = new HashSet();
      int var6 = OpenSkills.инструменты();
      int var7 = unlockedArmorTier();
      int var8 = unlockedPickTier();
      class_2338 var9 = var0.method_24515();

      for (class_2338 var11 : class_2338.method_10097(var9.method_10069(-var2, -4, -var2), var9.method_10069(var2, 4, var2))) {
         if (var1.method_8477(var11)) {
            class_2586 var12 = var1.method_8321(var11);
            if (AddonBoryaState.isStorageContainer(var12)) {
               class_2338 var13 = ChestSortLogic.canonicalChestPos(var1, var11.method_10062());
               if (var5.add(var13) && !BoryaSmartChestHelper.isChestProtected(var1, var13)) {
                  class_1263 var14 = AddonBoryaState.resolveStorageContainer(var1, var13);
                  if (var14 != null) {
                     for (int var15 = 0; var15 < var14.method_5439(); var15++) {
                        class_1799 var16 = var14.method_5438(var15);
                        if (!var16.method_7960() && !isNearlyBroken(var16)) {
                           if (var7 >= 1 && var16.method_7909() instanceof class_1738 var18) {
                              class_1304 var19 = var18.method_7685();
                              if (var19 == class_1304.field_6174 && var0.method_6118(class_1304.field_6174).method_31574(class_1802.field_8833)) {
                                 continue;
                              }

                              String var20 = "armor_" + var19.method_5923();
                              if (!var4.contains(var20)) {
                                 int var21 = armorRank(var16);
                                 if (var21 > 0 && var21 <= var7 && var21 > bestArmorRank(var0, var19)) {
                                    var4.add(var20);
                                    var3.add(new CraftWorkLogic.ReadyPickup(var20, "броню", var13, var15, var19, var16.method_7909()));
                                    continue;
                                 }
                              }
                           }

                           if (var8 >= 1 && !var4.contains("pick") && var16.method_7909() instanceof class_1810) {
                              int var22 = itemTierRank(var16);
                              if (var22 <= var8 && var22 > bestTierOf(var0, var0x -> var0x.method_7909() instanceof class_1810)) {
                                 var4.add("pick");
                                 var3.add(new CraftWorkLogic.ReadyPickup("pick", "кирку", var13, var15, (class_1304)null, var16.method_7909()));
                                 continue;
                              }
                           }

                           if (CoreBugFixHooks.canBoryaFight()
                              && !var4.contains("sword")
                              && var16.method_7909() instanceof class_1829
                              && CoreBugFixHooks.canBoryaUseSword(var16)) {
                              int var23 = itemTierRank(var16);
                              if (var23 > bestTierOf(var0, var0x -> var0x.method_7909() instanceof class_1829)) {
                                 var4.add("sword");
                                 var3.add(new CraftWorkLogic.ReadyPickup("sword", "меч", var13, var15, (class_1304)null, var16.method_7909()));
                                 continue;
                              }
                           }

                           if (var6 >= 1 && !var4.contains("axe") && var16.method_7909() instanceof class_1743) {
                              int var24 = itemTierRank(var16);
                              if (var24 <= var6 && var24 > bestTierOf(var0, var0x -> var0x.method_7909() instanceof class_1743)) {
                                 var4.add("axe");
                                 var3.add(new CraftWorkLogic.ReadyPickup("axe", "топор", var13, var15, (class_1304)null, var16.method_7909()));
                                 continue;
                              }
                           }

                           if ((AddonSkillsData.has(AddonSkill.GARDEN_TILL) || AddonSkillsData.has(AddonSkill.GARDEN_HARVEST))
                              && var6 >= 1
                              && !var4.contains("hoe")
                              && var16.method_7909() instanceof class_1794
                              && !hasGoodItem(var0, var0x -> var0x.method_7909() instanceof class_1794)
                              && itemTierRank(var16) <= var6) {
                              var4.add("hoe");
                              var3.add(new CraftWorkLogic.ReadyPickup("hoe", "мотыгу", var13, var15, (class_1304)null, var16.method_7909()));
                           } else if (AddonSkillsData.has(AddonSkill.HERD_SHEAR)
                              && !var4.contains("shears")
                              && var16.method_7909() instanceof class_1820
                              && !hasGoodItem(var0, var0x -> var0x.method_7909() instanceof class_1820)) {
                              var4.add("shears");
                              var3.add(new CraftWorkLogic.ReadyPickup("shears", "ножницы", var13, var15, (class_1304)null, var16.method_7909()));
                           } else if (AddonSkillsData.has(AddonSkill.FISH_CAST)
                              && !var4.contains("rod")
                              && var16.method_7909() instanceof class_1787
                              && !hasGoodItem(var0, var0x -> var0x.method_7909() instanceof class_1787)) {
                              var4.add("rod");
                              var3.add(new CraftWorkLogic.ReadyPickup("rod", "удочку", var13, var15, (class_1304)null, var16.method_7909()));
                           } else if (CoreBugFixHooks.canBoryaUseShield()
                              && !var4.contains("shield")
                              && var16.method_7909() instanceof class_1819
                              && !hasGoodItem(var0, var0x -> var0x.method_7909() instanceof class_1819)) {
                              var4.add("shield");
                              var3.add(new CraftWorkLogic.ReadyPickup("shield", "щит", var13, var15, (class_1304)null, var16.method_7909()));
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
            var1, var0, "chest", class_1304.field_6174, var4, class_1802.field_8058, "алмазный нагрудник", class_1802.field_8523, "железный нагрудник", 8
         );
         addArmorUpgradeIfNeeded(
            var1, var0, "legs", class_1304.field_6172, var4, class_1802.field_8348, "алмазные поножи", class_1802.field_8396, "железные поножи", 7
         );
         addArmorUpgradeIfNeeded(
            var1, var0, "head", class_1304.field_6169, var4, class_1802.field_8805, "алмазный шлем", class_1802.field_8743, "железный шлем", 5
         );
         addArmorUpgradeIfNeeded(
            var1, var0, "feet", class_1304.field_6166, var4, class_1802.field_8285, "алмазные ботинки", class_1802.field_8660, "железные ботинки", 4
         );
      }

      if (CoreBugFixHooks.canBoryaUseShield() && !hasGoodItem(var0, var0x -> var0x.method_7909() instanceof class_1819)) {
         var1.add(new CraftWorkLogic.CraftRecipe("shield", "щит", true, new class_1799(class_1802.field_8255), (class_1304)null, 0, 1, 0, 6, 0, 0, 0));
      }

      int var10 = unlockedPickTier();
      int var5 = bestTierOf(var0, var0x -> var0x.method_7909() instanceof class_1810);
      if (var10 >= 1 && var5 < var10) {
         addTieredTool(
            var1, "pick", var10, var5, true, "кирку", class_1802.field_8377, class_1802.field_8403, class_1802.field_8387, class_1802.field_8647, 3, 2
         );
      }

      int var6 = unlockedSwordTier();
      if (var6 >= 1) {
         int var7 = bestTierOf(var0, var0x -> var0x.method_7909() instanceof class_1829);
         if (var7 < var6) {
            addTieredTool(
               var1, "sword", var6, var7, false, "меч", class_1802.field_8802, class_1802.field_8371, class_1802.field_8528, class_1802.field_8091, 2, 1
            );
         }
      }

      if (var2 >= 1) {
         int var11 = Math.min(4, var2);
         int var8 = bestTierOf(var0, var0x -> var0x.method_7909() instanceof class_1743);
         if (var8 < var11) {
            addTieredTool(
               var1, "axe", var11, var8, false, "топор", class_1802.field_8556, class_1802.field_8475, class_1802.field_8062, class_1802.field_8406, 3, 2
            );
         }

         int var9 = bestTierOf(var0, var0x -> var0x.method_7909() instanceof class_1821);
         if (var9 < var11) {
            addTieredTool(
               var1, "shovel", var11, var9, true, "лопату", class_1802.field_8250, class_1802.field_8699, class_1802.field_8776, class_1802.field_8876, 1, 2
            );
         }
      }

      if (countInBag(var0, var0x -> var0x.method_57826(class_9334.field_50075) && !var0x.method_31574(class_1802.field_8511)) < 8) {
         var1.add(new CraftWorkLogic.CraftRecipe("bread", "хлеб", false, new class_1799(class_1802.field_8229, 1), (class_1304)null, 0, 0, 0, 0, 0, 0, 0, 3));
      }

      if ((AddonSkillsData.has(AddonSkill.GARDEN_TILL) || AddonSkillsData.has(AddonSkill.GARDEN_HARVEST)) && var2 >= 1) {
         int var12 = Math.min(4, var2);
         if (!hasGoodItem(var0, var0x -> var0x.method_7909() instanceof class_1794)) {
            addTieredTool(
               var1, "hoe", var12, 0, true, "мотыгу", class_1802.field_8527, class_1802.field_8609, class_1802.field_8431, class_1802.field_8167, 2, 2
            );
         }
      }

      if (AddonSkillsData.has(AddonSkill.HERD_SHEAR) && !hasGoodItem(var0, var0x -> var0x.method_7909() instanceof class_1820)) {
         var1.add(new CraftWorkLogic.CraftRecipe("shears", "ножницы", false, new class_1799(class_1802.field_8868), (class_1304)null, 0, 2, 0, 0, 0, 0, 0));
      }

      if (AddonSkillsData.has(AddonSkill.FISH_CAST) && !hasGoodItem(var0, var0x -> var0x.method_7909() instanceof class_1787)) {
         var1.add(new CraftWorkLogic.CraftRecipe("rod", "удочку", false, new class_1799(class_1802.field_8378), (class_1304)null, 0, 0, 0, 0, 3, 2, 0));
      }

      if (!var1.isEmpty() && OpenSkills.шахта() && countInBag(var0, var0x -> var0x.method_31574(class_1802.field_8810)) < 8) {
         var1.add(new CraftWorkLogic.CraftRecipe("torch", "факелы", false, new class_1799(class_1802.field_8810, 12), (class_1304)null, 0, 0, 0, 0, 3, 0, 3));
      }

      return var1;
   }

   private static String buildCurrentWantedSignature(BoryaEntity var0, class_3218 var1) {
      ArrayList var2 = new ArrayList();

      for (CraftWorkLogic.ReadyPickup var4 : findReadyChestPickups(var0, var1, 14)) {
         var2.add("r:" + var4.slotKey);
      }

      List var9 = buildDesiredRecipes(var0);
      if (!var9.isEmpty()) {
         List var10 = collectSources(var0, var1, 14);
         class_2338 var5 = findNearestCraftingTable(var1, var0.method_24515(), 16);

         for (CraftWorkLogic.CraftRecipe var7 : var9) {
            boolean var8 = !var7.result.method_31574(class_1802.field_8810) && !var7.result.method_31574(class_1802.field_8868);
            if ((!var8 || var5 != null) && canAfford(var10, var7)) {
               var2.add("c:" + var7.slotKey + ":" + var7.ruName);
            }
         }
      }

      return String.join(",", var2);
   }

   private static String describeSpecificNeed(BoryaEntity var0, class_3218 var1, boolean var2, boolean var3) {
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
         class_2338 var7 = findNearestCraftingTable(var1, var0.method_24515(), 16);

         for (CraftWorkLogic.CraftRecipe var9 : var11) {
            boolean var10 = !var9.result.method_31574(class_1802.field_8810) && !var9.result.method_31574(class_1802.field_8868);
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
      class_1304 var3,
      int var4,
      class_1792 var5,
      String var6,
      class_1792 var7,
      String var8,
      int var9
   ) {
      if (var3 != class_1304.field_6174 || !var1.method_6118(class_1304.field_6174).method_31574(class_1802.field_8833)) {
         int var10 = bestArmorRank(var1, var3);
         if (var10 < var4) {
            if (var4 >= 4) {
               var0.add(new CraftWorkLogic.CraftRecipe(var2, var6, true, new class_1799(var5), var3, var9, 0, 0, 0, 0, 0, 0));
            }

            if (var10 < 3) {
               var0.add(new CraftWorkLogic.CraftRecipe(var2, var8, true, new class_1799(var7), var3, 0, var9, 0, 0, 0, 0, 0));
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
      class_1792 var6,
      class_1792 var7,
      class_1792 var8,
      class_1792 var9,
      int var10,
      int var11
   ) {
      String var12 = var4 ? "алмазную " : "алмазный ";
      String var13 = var4 ? "железную " : "железный ";
      String var14 = var4 ? "каменную " : "каменный ";
      String var15 = var4 ? "деревянную " : "деревянный ";
      if (var2 >= 4 && var3 < 4) {
         var0.add(new CraftWorkLogic.CraftRecipe(var1, var12 + var5, false, new class_1799(var6), (class_1304)null, var10, 0, 0, 0, var11, 0, 0));
      }

      if (var2 >= 3 && var3 < 3) {
         var0.add(new CraftWorkLogic.CraftRecipe(var1, var13 + var5, false, new class_1799(var7), (class_1304)null, 0, var10, 0, 0, var11, 0, 0));
      }

      if (var2 >= 2 && var3 < 2) {
         var0.add(new CraftWorkLogic.CraftRecipe(var1, var14 + var5, false, new class_1799(var8), (class_1304)null, 0, 0, var10, 0, var11, 0, 0));
      }

      if (var3 < 1) {
         var0.add(new CraftWorkLogic.CraftRecipe(var1, var15 + var5, false, new class_1799(var9), (class_1304)null, 0, 0, 0, var10, var11, 0, 0));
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

   private static int bestArmorRank(BoryaEntity var0, class_1304 var1) {
      int var2 = armorRank(var0.method_6118(var1));
      class_1263 var3 = var0.bag();
      if (var3 != null) {
         for (int var4 = 0; var4 < var3.method_5439(); var4++) {
            class_1799 var5 = var3.method_5438(var4);
            if (!var5.method_7960() && !isNearlyBroken(var5) && var5.method_7909() instanceof class_1738 var6 && var6.method_7685() == var1) {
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

   private static int armorRank(class_1799 var0) {
      if (!(!var0.method_7960() && var0.method_7909() instanceof class_1738 var1)) {
         return 0;
      }

      if (var0.method_31574(class_1802.field_22027)
         || var0.method_31574(class_1802.field_22028)
         || var0.method_31574(class_1802.field_22029)
         || var0.method_31574(class_1802.field_22030)) {
         return 5;
      }

      if (var0.method_31574(class_1802.field_8805)
         || var0.method_31574(class_1802.field_8058)
         || var0.method_31574(class_1802.field_8348)
         || var0.method_31574(class_1802.field_8285)) {
         return 4;
      }

      if (var0.method_31574(class_1802.field_8743)
         || var0.method_31574(class_1802.field_8523)
         || var0.method_31574(class_1802.field_8396)
         || var0.method_31574(class_1802.field_8660)) {
         return 3;
      }

      if (!var0.method_31574(class_1802.field_8862)
         && !var0.method_31574(class_1802.field_8678)
         && !var0.method_31574(class_1802.field_8416)
         && !var0.method_31574(class_1802.field_8753)
         && !var0.method_31574(class_1802.field_8283)
         && !var0.method_31574(class_1802.field_8873)
         && !var0.method_31574(class_1802.field_8218)
         && !var0.method_31574(class_1802.field_8313)) {
         try {
            float var5 = var1.method_26353();
            int var3 = var1.method_7687();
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

   private static int itemTierRank(class_1799 var0) {
      if (!var0.method_7960() && !isNearlyBroken(var0)) {
         if (var0.method_7909() instanceof class_1831 var2) {
            class_1832 var3 = var2.method_8022();
            if (var3 == class_1834.field_22033) {
               return 5;
            } else if (var3 == class_1834.field_8930) {
               return 4;
            } else if (var3 == class_1834.field_8923) {
               return 3;
            } else {
               return var3 != class_1834.field_8927 && var3 != class_1834.field_8929 ? 1 : 2;
            }
         } else {
            return 1;
         }
      } else {
         return 0;
      }
   }

   private static boolean isNearlyBroken(class_1799 var0) {
      return var0.method_7963() && var0.method_7936() - var0.method_7919() <= Math.max(4, var0.method_7936() / 7);
   }

   private static int bestTierOf(BoryaEntity var0, Predicate<class_1799> var1) {
      int var2 = 0;
      if (var1.test(var0.method_6047())) {
         var2 = Math.max(var2, itemTierRank(var0.method_6047()));
      }

      if (var1.test(var0.method_6079())) {
         var2 = Math.max(var2, itemTierRank(var0.method_6079()));
      }

      class_1263 var3 = var0.bag();

      for (int var4 = 0; var4 < var3.method_5439(); var4++) {
         class_1799 var5 = var3.method_5438(var4);
         if (!var5.method_7960() && var1.test(var5)) {
            var2 = Math.max(var2, itemTierRank(var5));
         }
      }

      return var2;
   }

   private static boolean hasGoodItem(BoryaEntity var0, Predicate<class_1799> var1) {
      if (var1.test(var0.method_6047()) && !isNearlyBroken(var0.method_6047())) {
         return true;
      }

      if (var1.test(var0.method_6079()) && !isNearlyBroken(var0.method_6079())) {
         return true;
      }

      class_1263 var2 = var0.bag();

      for (int var3 = 0; var3 < var2.method_5439(); var3++) {
         class_1799 var4 = var2.method_5438(var3);
         if (!var4.method_7960() && var1.test(var4) && !isNearlyBroken(var4)) {
            return true;
         }
      }

      return false;
   }

   private static int countInBag(BoryaEntity var0, Predicate<class_1799> var1) {
      int var2 = 0;
      class_1263 var3 = var0.bag();

      for (int var4 = 0; var4 < var3.method_5439(); var4++) {
         class_1799 var5 = var3.method_5438(var4);
         if (!var5.method_7960() && var1.test(var5)) {
            var2 += var5.method_7947();
         }
      }

      return var2;
   }

   private class_3222 findAskPlayer(class_3218 var1, BoryaEntity var2) {
      if (this.askPlayerId != null) {
         for (class_3222 var4 : var1.method_18456()) {
            if (var4.method_5667().equals(this.askPlayerId) && !var4.method_7325()) {
               return var4;
            }
         }
      }

      return findNearestPlayer(var1, var2, 24.0);
   }

   private static class_3222 findNearestPlayer(class_3218 var0, BoryaEntity var1, double var2) {
      class_3222 var4 = null;
      double var5 = var2 * var2;

      for (class_3222 var8 : var0.method_18456()) {
         if (!var8.method_7325() && BoryaMultiplayerHelper.isOwnedByOrUnowned(var1, var8)) {
            double var9 = var8.method_5858(var1);
            if (var9 < var5) {
               var5 = var9;
               var4 = var8;
            }
         }
      }

      return var4;
   }

   private static List<class_1263> collectSources(BoryaEntity var0, class_3218 var1, int var2) {
      ArrayList var3 = new ArrayList();
      var3.add(var0.bag());
      HashSet var4 = new HashSet();
      class_2338 var5 = var0.method_24515();

      for (class_2338 var7 : class_2338.method_10097(var5.method_10069(-var2, -4, -var2), var5.method_10069(var2, 4, var2))) {
         if (var1.method_8477(var7)) {
            class_2586 var8 = var1.method_8321(var7);
            if (AddonBoryaState.isStorageContainer(var8)) {
               class_2338 var9 = ChestSortLogic.canonicalChestPos(var1, var7.method_10062());
               if (var4.add(var9) && !BoryaSmartChestHelper.isChestProtected(var1, var9)) {
                  class_1263 var10 = AddonBoryaState.resolveStorageContainer(var1, var9);
                  if (var10 != null) {
                     var3.add(var10);
                  }
               }
            }
         }
      }

      return var3;
   }

   public static boolean tryHandleChatCraft(BoryaEntity var0, class_3218 var1, class_3222 var2, String var3, String[] var4) {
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
            class_243 var18 = var2 != null ? var2.method_33571() : var0.method_19538();
            class_2338 var19 = findNearestCraftingTable(var1, var0.method_24515(), 18);
            boolean var20 = (var15 || var14) && !var6 && !var7 && !var8 && !var9 && !var10 && !var11 && !var12 && !var13 && !var16 && !var17;
            if (!var20 && var19 == null) {
               AddonSpeech.speakExact(var0, "рядом нет верстака — поставь верстак поближе и я сразу скрафчу!", "вопрос", 8, (String)null, var18);
               return true;
            }

            List var21 = collectSources(var0, var1, 16);
            int var22 = Math.max(2, Math.max(Math.max(OpenSkills.инструменты(), unlockedPickTier()), Math.max(unlockedSwordTier(), unlockedArmorTier())));
            ArrayList var23 = new ArrayList();
            if (var6) {
               int var24 = Math.min(8, countMatching(var21, var0x -> var0x.method_31574(class_1802.field_8861)) / 3);
               if (var24 <= 0) {
                  AddonSpeech.speakExact(
                     var0, "для хлеба нужна пшеница (3 штуки на буханку), а у меня и в сундуках рядом её нет!", "вопрос", 8, (String)null, var18
                  );
                  return true;
               }

               for (int var25 = 0; var25 < var24; var25++) {
                  var23.add(
                     new CraftWorkLogic.CraftRecipe(
                        "bread_" + var25, "хлеб", false, new class_1799(class_1802.field_8229, 1), (class_1304)null, 0, 0, 0, 0, 0, 0, 0, 3
                     )
                  );
               }
            }

            if (var7 || var17) {
               int var30 = var7 ? 0 : bestTierOf(var0, var0x -> var0x.method_7909() instanceof class_1810);
               addFirstAffordableTieredTool(
                  var23,
                  var21,
                  "pick",
                  var22,
                  var30,
                  true,
                  "кирку",
                  class_1802.field_8377,
                  class_1802.field_8403,
                  class_1802.field_8387,
                  class_1802.field_8647,
                  3,
                  2
               );
            }

            if (var8 || var17) {
               int var31 = var8 ? 0 : bestTierOf(var0, var0x -> var0x.method_7909() instanceof class_1743);
               addFirstAffordableTieredTool(
                  var23,
                  var21,
                  "axe",
                  var22,
                  var31,
                  false,
                  "топор",
                  class_1802.field_8556,
                  class_1802.field_8475,
                  class_1802.field_8062,
                  class_1802.field_8406,
                  3,
                  2
               );
            }

            if (var9 || var17) {
               int var32 = var9 ? 0 : bestTierOf(var0, var0x -> var0x.method_7909() instanceof class_1829);
               addFirstAffordableTieredTool(
                  var23,
                  var21,
                  "sword",
                  var22,
                  var32,
                  false,
                  "меч",
                  class_1802.field_8802,
                  class_1802.field_8371,
                  class_1802.field_8528,
                  class_1802.field_8091,
                  2,
                  1
               );
            }

            if (var10 || var17) {
               int var33 = var10 ? 0 : bestTierOf(var0, var0x -> var0x.method_7909() instanceof class_1821);
               addFirstAffordableTieredTool(
                  var23,
                  var21,
                  "shovel",
                  var22,
                  var33,
                  true,
                  "лопату",
                  class_1802.field_8250,
                  class_1802.field_8699,
                  class_1802.field_8776,
                  class_1802.field_8876,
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
                  class_1802.field_8527,
                  class_1802.field_8609,
                  class_1802.field_8431,
                  class_1802.field_8167,
                  2,
                  2
               );
            }

            if (var12) {
               CraftWorkLogic.CraftRecipe var34 = new CraftWorkLogic.CraftRecipe(
                  "shield", "щит", true, new class_1799(class_1802.field_8255), (class_1304)null, 0, 1, 0, 6, 0, 0, 0
               );
               if (canAfford(var21, var34)) {
                  var23.add(var34);
               }
            }

            if (var13) {
               CraftWorkLogic.CraftRecipe var35 = new CraftWorkLogic.CraftRecipe(
                  "rod", "удочку", false, new class_1799(class_1802.field_8378), (class_1304)null, 0, 0, 0, 0, 3, 2, 0
               );
               if (canAfford(var21, var35)) {
                  var23.add(var35);
               }
            }

            if (var14) {
               CraftWorkLogic.CraftRecipe var36 = new CraftWorkLogic.CraftRecipe(
                  "shears", "ножницы", false, new class_1799(class_1802.field_8868), (class_1304)null, 0, 2, 0, 0, 0, 0, 0
               );
               if (canAfford(var21, var36)) {
                  var23.add(var36);
               }
            }

            if (var15) {
               CraftWorkLogic.CraftRecipe var37 = new CraftWorkLogic.CraftRecipe(
                  "torch", "факелы", false, new class_1799(class_1802.field_8810, 12), (class_1304)null, 0, 0, 0, 0, 3, 0, 3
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
                  class_1304.field_6174,
                  var41,
                  class_1802.field_8058,
                  "алмазный нагрудник",
                  class_1802.field_8523,
                  "железный нагрудник",
                  8
               );
               addArmorUpgradeIfNeeded(
                  var38, var0, "legs", class_1304.field_6172, var41, class_1802.field_8348, "алмазные поножи", class_1802.field_8396, "железные поножи", 7
               );
               addArmorUpgradeIfNeeded(
                  var38, var0, "head", class_1304.field_6169, var41, class_1802.field_8805, "алмазный шлем", class_1802.field_8743, "железный шлем", 5
               );
               addArmorUpgradeIfNeeded(
                  var38, var0, "feet", class_1304.field_6166, var41, class_1802.field_8285, "алмазные ботинки", class_1802.field_8660, "железные ботинки", 4
               );
               HashSet var26 = new HashSet();

               for (CraftWorkLogic.CraftRecipe var28 : var38) {
                  if (!var26.contains(var28.slotKey) && canAfford(var21, var28)) {
                     var26.add(var28.slotKey);
                     var23.add(var28);
                  }
               }
            }

            if (var17 && !var6 && countInBag(var0, var0x -> var0x.method_57826(class_9334.field_50075) && !var0x.method_31574(class_1802.field_8511)) < 6) {
               int var39 = Math.min(3, countMatching(var21, var0x -> var0x.method_31574(class_1802.field_8861)) / 3);

               for (int var42 = 0; var42 < var39; var42++) {
                  var23.add(
                     new CraftWorkLogic.CraftRecipe(
                        "bread_auto_" + var42, "хлеб", false, new class_1799(class_1802.field_8229, 1), (class_1304)null, 0, 0, 0, 0, 0, 0, 0, 3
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
                  class_1799 var47 = var46.result.method_7972();
                  if (var46.equipSlot != null
                     && (var46.equipSlot != class_1304.field_6174 || !var0.method_6118(class_1304.field_6174).method_31574(class_1802.field_8833))) {
                     class_1799 var29 = var0.method_6118(var46.equipSlot);
                     var0.method_5673(var46.equipSlot, var47);
                     if (!var29.method_7960()) {
                        AddonBoryaState.stowOrDrop(var0, var29.method_7972());
                     }
                  } else {
                     AddonBoryaState.stowOrDrop(var0, var47);
                  }

                  if (var47.method_31574(class_1802.field_8229)) {
                     var40 += var47.method_7947();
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
               var0.method_6104(class_1268.field_5808);
               class_2338 var45 = var19 != null ? var19 : var0.method_24515();
               var1.method_8396((class_1657)null, var45, class_3417.field_14559, class_3419.field_15245, 0.55F, 1.2F);
               var1.method_14199(
                  class_2398.field_11211, var45.method_10263() + 0.5, var45.method_10264() + 1.05, var45.method_10260() + 0.5, 10, 0.3, 0.2, 0.3, 0.04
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
      List<class_1263> var1,
      String var2,
      int var3,
      int var4,
      boolean var5,
      String var6,
      class_1792 var7,
      class_1792 var8,
      class_1792 var9,
      class_1792 var10,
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

   private static boolean canAfford(List<class_1263> var0, CraftWorkLogic.CraftRecipe var1) {
      if (var1.diamonds > 0 && countMatching(var0, var0x -> var0x.method_31574(class_1802.field_8477)) < var1.diamonds) {
         return false;
      }

      if (var1.iron > 0 && countMatching(var0, var0x -> var0x.method_31574(class_1802.field_8620)) < var1.iron) {
         return false;
      }

      if (var1.cobble > 0
         && countMatching(var0, var0x -> var0x.method_31574(class_1802.field_20412) || var0x.method_31574(class_1802.field_29025)) < var1.cobble) {
         return false;
      }

      if (var1.string > 0 && countMatching(var0, var0x -> var0x.method_31574(class_1802.field_8276)) < var1.string) {
         return false;
      }

      if (var1.coal > 0 && countMatching(var0, CraftWorkLogic::isGoodFuel) < var1.coal) {
         return false;
      }

      if (var1.wheat > 0 && countMatching(var0, var0x -> var0x.method_31574(class_1802.field_8861)) < var1.wheat) {
         return false;
      }

      int var2 = countMatching(var0, var0x -> var0x.method_31574(class_1802.field_8600));
      int var3 = Math.max(0, var1.sticks - var2);
      int var4 = var3 > 0 ? (var3 + 3) / 4 * 2 : 0;
      int var5 = var1.planks + var4;
      if (var5 > 0) {
         int var6 = countMatching(var0, var0x -> var0x.method_31573(class_3489.field_15537))
            + countMatching(var0, var0x -> var0x.method_31573(class_3489.field_15539)) * 4;
         if (var6 < var5) {
            return false;
         }
      }

      return true;
   }

   private static boolean consumeForRecipe(BoryaEntity var0, List<class_1263> var1, CraftWorkLogic.CraftRecipe var2) {
      if (!canAfford(var1, var2)) {
         return false;
      }

      if (var2.diamonds > 0 && consumeMatching(var1, var0x -> var0x.method_31574(class_1802.field_8477), var2.diamonds) < var2.diamonds) {
         return false;
      }

      if (var2.iron > 0 && consumeMatching(var1, var0x -> var0x.method_31574(class_1802.field_8620), var2.iron) < var2.iron) {
         return false;
      }

      if (var2.cobble > 0
         && consumeMatching(var1, var0x -> var0x.method_31574(class_1802.field_20412) || var0x.method_31574(class_1802.field_29025), var2.cobble) < var2.cobble
         )
       {
         return false;
      }

      if (var2.string > 0 && consumeMatching(var1, var0x -> var0x.method_31574(class_1802.field_8276), var2.string) < var2.string) {
         return false;
      }

      if (var2.coal > 0 && consumeMatching(var1, CraftWorkLogic::isGoodFuel, var2.coal) < var2.coal) {
         return false;
      }

      if (var2.wheat > 0 && consumeMatching(var1, var0x -> var0x.method_31574(class_1802.field_8861), var2.wheat) < var2.wheat) {
         return false;
      }

      int var3 = 0;
      int var4 = 0;
      if (var2.sticks > 0) {
         int var5 = consumeMatching(var1, var0x -> var0x.method_31574(class_1802.field_8600), var2.sticks);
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
         AddonBoryaState.stowOrDrop(var0, new class_1799(class_1802.field_8600, var4));
      }

      return true;
   }

   private static boolean consumePlanksOrLogs(BoryaEntity var0, List<class_1263> var1, int var2) {
      int var3 = consumeMatching(var1, var0x -> var0x.method_31573(class_3489.field_15537), var2);
      int var4 = var2 - var3;
      if (var4 > 0) {
         int var5 = (var4 + 3) / 4;
         int var6 = consumeMatching(var1, var0x -> var0x.method_31573(class_3489.field_15539), var5);
         if (var6 < var5) {
            return false;
         }

         int var7 = var6 * 4 - var4;
         if (var7 > 0) {
            AddonBoryaState.stowOrDrop(var0, new class_1799(class_1802.field_8118, var7));
         }
      }

      return true;
   }

   private static int sourceSlotLimit(class_1263 var0) {
      return AddonBoryaState.mainBagLimit(var0);
   }

   private static int countMatching(List<class_1263> var0, Predicate<class_1799> var1) {
      int var2 = 0;

      for (class_1263 var4 : var0) {
         int var5 = sourceSlotLimit(var4);

         for (int var6 = 0; var6 < var5; var6++) {
            class_1799 var7 = var4.method_5438(var6);
            if (!var7.method_7960() && var1.test(var7)) {
               var2 += var7.method_7947();
            }
         }
      }

      return var2;
   }

   private static int consumeMatching(List<class_1263> var0, Predicate<class_1799> var1, int var2) {
      int var3 = var2;

      for (class_1263 var5 : var0) {
         int var6 = sourceSlotLimit(var5);

         for (int var7 = 0; var7 < var6 && var3 > 0; var7++) {
            class_1799 var8 = var5.method_5438(var7);
            if (!var8.method_7960() && var1.test(var8)) {
               int var9 = Math.min(var3, var8.method_7947());
               var8.method_7934(var9);
               if (var8.method_7960()) {
                  var5.method_5447(var7, class_1799.field_8037);
               }

               var5.method_5431();
               var3 -= var9;
            }
         }
      }

      return var2 - var3;
   }

   private static class_1792 findFirstItem(List<class_1263> var0, Predicate<class_1799> var1) {
      for (class_1263 var3 : var0) {
         int var4 = sourceSlotLimit(var3);

         for (int var5 = 0; var5 < var4; var5++) {
            class_1799 var6 = var3.method_5438(var5);
            if (!var6.method_7960() && var1.test(var6)) {
               return var6.method_7909();
            }
         }
      }

      return class_1802.field_8713;
   }

   private static boolean isGoodFuel(class_1799 var0) {
      return var0.method_31574(class_1802.field_8713) || var0.method_31574(class_1802.field_8665);
   }

   private static boolean furnaceHasWork(BoryaEntity var0, class_3218 var1, class_2338 var2) {
      if (var1.method_8321(var2) instanceof class_2609 var4) {
         if (!var4.method_5438(2).method_7960() && var4.method_5438(2).method_31574(class_1802.field_8620)) {
            return true;
         }

         List var5 = collectSources(var0, var1, 16);
         int var6 = countMatching(var5, var0x -> var0x.method_31574(class_1802.field_33400));
         class_1799 var7 = var4.method_5438(1);
         boolean var8 = !var7.method_7960() && !var7.method_31574(class_1802.field_8550) && class_2609.method_11195(var7);
         boolean var9 = !var7.method_7960() && !var8;
         boolean var10 = !var9 && (var8 || countMatching(var5, CraftWorkLogic::isGoodFuel) > 0);
         class_1799 var11 = var4.method_5438(0);
         return var6 > 0 && var10 && (var11.method_7960() || var11.method_31574(class_1802.field_33400) && var11.method_7947() < 16);
      } else {
         return false;
      }
   }

   private static class_2338 findNearestCraftingTable(class_3218 var0, class_2338 var1, int var2) {
      class_2338 var3 = null;
      double var4 = Double.MAX_VALUE;

      for (class_2338 var7 : class_2338.method_10097(var1.method_10069(-var2, -5, -var2), var1.method_10069(var2, 5, var2))) {
         if (var0.method_8477(var7) && var0.method_8320(var7).method_27852(class_2246.field_9980)) {
            double var8 = var7.method_10262(var1);
            if (var8 < var4) {
               var4 = var8;
               var3 = var7.method_10062();
            }
         }
      }

      return var3;
   }

   private static class_2338 findNearestFurnace(class_3218 var0, class_2338 var1, int var2) {
      class_2338 var3 = null;
      double var4 = Double.MAX_VALUE;

      for (class_2338 var7 : class_2338.method_10097(var1.method_10069(-var2, -5, -var2), var1.method_10069(var2, 5, var2))) {
         if (var0.method_8477(var7)) {
            class_2680 var8 = var0.method_8320(var7);
            if (var8.method_27852(class_2246.field_10181) || var8.method_27852(class_2246.field_16333)) {
               double var9 = var7.method_10262(var1);
               if (var9 < var4) {
                  var4 = var9;
                  var3 = var7.method_10062();
               }
            }
         }
      }

      return var3;
   }

   private static class_2338 findLenientStandPos(class_3218 var0, BoryaEntity var1, class_2338 var2) {
      class_2338 var3 = null;
      double var4 = Double.MAX_VALUE;

      for (int var6 = -2; var6 <= 2; var6++) {
         for (int var7 = -2; var7 <= 2; var7++) {
            if (var6 != 0 || var7 != 0) {
               int var8 = var6 * var6 + var7 * var7;
               if (var8 <= 5) {
                  for (int var9 = -1; var9 <= 2; var9++) {
                     class_2338 var10 = var2.method_10069(var6, var9, var7);
                     if (var0.method_8316(var10).method_15769()
                        && var0.method_8316(var10.method_10084()).method_15769()
                        && !var0.method_8320(var10).method_51366()
                        && !var0.method_8320(var10.method_10084()).method_51366()
                        && !var0.method_8320(var10.method_10074()).method_26220(var0, var10.method_10074()).method_1110()) {
                        double var11 = var8 * 5.0 + var10.method_19770(var1.method_19538()) * 0.25 + Math.abs(var9) * 2.0;
                        if (var11 < var4) {
                           var4 = var11;
                           var3 = var10.method_10062();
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
      class_1799 result,
      class_1304 equipSlot,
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
         String var1, String var2, boolean var3, class_1799 var4, class_1304 var5, int var6, int var7, int var8, int var9, int var10, int var11, int var12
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

   private record ReadyPickup(String slotKey, String ruName, class_2338 chestPos, int containerSlot, class_1304 equipSlot, class_1792 expectedItem) {
   }
}

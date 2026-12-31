package com.boryaaddon.ai;

import com.boryaaddon.skills.AddonBranch;
import com.boryaaddon.skills.AddonSkill;
import com.boryaaddon.skills.AddonSkillsData;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.task.Task;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.phys.Vec3;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;

public final class HerdTasks {
   private HerdTasks() {
   }

   public static final class AutoTask implements Task {
      private final HerdWorkLogic logic = new HerdWorkLogic();

      @Override
      public String name() {
         return "addon_herd_auto";
      }

      @Override
      public int rank() {
         return 9;
      }

      @Override
      public boolean claims(BoryaEntity var1) {
         return this.logic.canRun(var1, false);
      }

      @Override
      public void begin(BoryaEntity var1) {
         this.logic.begin(var1, false);
      }

      @Override
      public void tick(BoryaEntity var1) {
         this.logic.tick(var1, false);
      }

      @Override
      public void end(BoryaEntity var1) {
         this.logic.end(var1);
      }

      @Override
      public boolean done(BoryaEntity var1) {
         return this.logic.isDone(var1, false);
      }

      @Override
      public String doing() {
         return "присматривает за двором";
      }
   }

   public static final class CoopFeedTask implements Task {
      private Animal partner = null;
      private HerdTasks.CoopFeedTask.Step step = HerdTasks.CoopFeedTask.Step.APPROACH;
      private ItemStack savedOffhand = ItemStack.EMPTY;
      private Item heldFoodItem = null;
      private int timer = 0;
      private int approachTicks = 0;
      private int repathCooldown = 0;
      private boolean finished = false;

      @Override
      public String name() {
         return "addon_herd_coop_feed";
      }

      @Override
      public int rank() {
         return 5;
      }

      @Override
      public String doing() {
         return "помогает покормить животное";
      }

      @Override
      public boolean claims(BoryaEntity var1) {
         if (var1.level() instanceof ServerLevel var3) {
            if (!AddonSkillsData.has(AddonSkill.HERD_FEED)) {
               return false;
            }

            if (!var1.погиб()
               && !var1.вОбмороке()
               && !var1.isSleeping()
               && !var1.неДоРазговоров()
               && !ElytraFlightHelper.isFlying(var1)
               && !BoryaFollowHelper.isStayMode(var1)
               && !BoryaPetHelper.isAnyPetSessionActive(var1)
               && !BoryaCookingHelper.isCookingActive(var1)
               && !BoryaSmartChestHelper.isActive(var1)
               && !CoreBugFixHooks.isPhase8ExclusiveActive(var1)
               && !AddonBoryaState.hasAnyOrder(var1)
               && !PortalAndDimensionHelper.hasActivePlayerCommand(var1)) {
               AddonBoryaState.Data var4 = AddonBoryaState.of(var1);
               if (var4.coopFeedPartnerId == null) {
                  return false;
               } else if (var3.getGameTime() > var4.coopFeedExpiresTick) {
                  var4.coopFeedPartnerId = null;
                  return false;
               } else if (!(
                  var3.getEntity(var4.coopFeedPartnerId) instanceof Animal var6
                     && HerdWorkLogic.isSafeFarmAnimal(var6, true)
                     && var6.getAge() == 0
                     && var6.canFallInLove()
               )) {
                  var4.coopFeedPartnerId = null;
                  return false;
               } else if (AddonBoryaState.findInBagOrChest(var1, var1x -> HerdWorkLogic.isSafeAnimalFood(var6, var1x), 0).isEmpty()) {
                  var4.coopFeedPartnerId = null;
                  return false;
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

      @Override
      public void begin(BoryaEntity var1) {
         ServerLevel var2 = (ServerLevel)var1.level();
         AddonBoryaState.Data var3 = AddonBoryaState.of(var1);
         Entity var4 = var3.coopFeedPartnerId != null ? var2.getEntity(var3.coopFeedPartnerId) : null;
         var3.coopFeedPartnerId = null;
         this.finished = false;
         this.step = HerdTasks.CoopFeedTask.Step.APPROACH;
         this.approachTicks = 0;
         this.repathCooldown = 0;
         this.timer = 0;
         this.savedOffhand = ItemStack.EMPTY;
         this.heldFoodItem = null;
         if (var4 instanceof Animal var5 && HerdWorkLogic.isSafeFarmAnimal(var5, true)) {
            ItemStack var6 = AddonBoryaState.findInBagOrChest(var1, var1x -> HerdWorkLogic.isSafeAnimalFood(var5, var1x), 0);
            if (var6.isEmpty()) {
               this.finished = true;
            } else {
               this.partner = var5;
               this.heldFoodItem = var6.getItem();
               var1.показывать(CoreBugFixHooks.hasClearPenAccessToEntity(var1, var2, var5));
               var1.eyes().смотреть(var5);
               AddonBoryaState.setStatus(var1, "Помогает покормить пару", this.heldFoodItem);
               if (var2.getRandom().nextFloat() < 0.7F) {
                  AddonSpeech.speakExact(var1, "о, давай я вторую покормлю!", "радость", 9, (String)null, var5.getEyePosition());
               }
            }
         } else {
            this.finished = true;
         }
      }

      @Override
      public void tick(BoryaEntity var1) {
         if (var1.level() instanceof ServerLevel var3 && this.partner != null && this.partner.isAlive()) {
            if (this.repathCooldown > 0) {
               this.repathCooldown--;
            }

            switch (this.step) {
               case APPROACH:
                  if (this.partner.getAge() != 0 || !this.partner.canFallInLove()) {
                     this.finished = true;
                     return;
                  }

                  if (CoreBugFixHooks.tickHerdGateEntry(var1, var3, this.partner)) {
                     var1.крадётся(false);
                     var1.показывать(false);
                     if (++this.approachTicks > 150) {
                        this.finished = true;
                     }

                     return;
                  }

                  boolean var4 = CoreBugFixHooks.hasClearPenAccessToEntity(var1, var3, this.partner);
                  double var5 = var1.distanceToSqr(this.partner);
                  if (var4) {
                     var1.показывать(true);
                     if (var5 <= 36.0) {
                        this.partner.getLookControl().setLookAt(var1, 30.0F, 30.0F);
                        if (var5 > 3.6 && this.approachTicks % 12 == 0) {
                           this.partner.getNavigation().moveTo(var1, 1.0);
                        }
                     }
                  } else {
                     var1.показывать(false);
                  }

                  if (!(var5 > 4.2) && var4) {
                     var1.крадётся(false);
                     var1.stop();
                     var1.getNavigation().stop();
                     var1.присесть(true);
                     var1.eyes().смотреть(this.partner);
                     var1.eyes().лицоРеплики(4, 2.5F);
                     this.timer = 18;
                     this.step = HerdTasks.CoopFeedTask.Step.CROUCH_FEED;
                     break;
                  }

                  if (++this.approachTicks > 130) {
                     this.finished = true;
                     return;
                  }

                  var1.крадётся(var4 && var5 <= 7.0);
                  if (this.repathCooldown <= 0) {
                     var1.getNavigation().stop();
                     var1.sendTo(this.partner.blockPosition());
                     this.repathCooldown = 10;
                  }

                  var1.eyes().смотреть(this.partner);
                  return;
               case CROUCH_FEED:
                  var1.getLookControl()
                     .setLookAt(
                        this.partner.getEyePosition().x, this.partner.getEyePosition().y, this.partner.getEyePosition().z, 35.0F, 35.0F
                     );
                  this.partner.getLookControl().setLookAt(var1, 30.0F, 30.0F);
                  if (--this.timer > 0) {
                     return;
                  }

                  boolean var7 = AddonSkillsData.has(AddonSkill.HERD_MILK) && var3.getRandom().nextFloat() < 0.3F;
                  if (this.partner.canFallInLove()
                     && (var7 || AddonBoryaState.consumeOneFromBagOrChest(var1, var1x -> HerdWorkLogic.isSafeAnimalFood(this.partner, var1x), 0))) {
                     var1.swing(InteractionHand.OFF_HAND);
                     this.partner.setInLove((Player)null);
                     Vec3 var8 = this.partner.getEyePosition().add(this.partner.getLookAngle().scale(0.35));
                     var3.sendParticles(
                        new ItemParticleOption(ParticleTypes.ITEM, new ItemStack(this.heldFoodItem != null ? this.heldFoodItem : Items.WHEAT)),
                        var8.x,
                        var8.y - 0.1,
                        var8.z,
                        9,
                        0.16,
                        0.12,
                        0.16,
                        0.06
                     );
                     var3.playSound((Player)null, this.partner.blockPosition(), SoundEvents.GENERIC_EAT, SoundSource.NEUTRAL, 0.8F, 1.1F);
                     var3.sendParticles(
                        ParticleTypes.HEART,
                        this.partner.getX(),
                        this.partner.getY() + 0.9,
                        this.partner.getZ(),
                        6,
                        0.3,
                        0.3,
                        0.3,
                        0.05
                     );
                     AddonSkillsData var9 = AddonSkillsData.get(var3.getServer());
                     if (var9 != null) {
                        var9.addXp(var3.getServer(), AddonBranch.HERD, 3);
                     }
                  }

                  var1.присесть(false);
                  var1.показывать(false);
                  this.restoreOffhand(var1);
                  var1.eyes().лицоРеплики(9, 2.5F);
                  this.timer = 22;
                  this.step = HerdTasks.CoopFeedTask.Step.ADMIRE;
                  break;
               case ADMIRE:
                  var1.getLookControl()
                     .setLookAt(
                        this.partner.getEyePosition().x, this.partner.getEyePosition().y, this.partner.getEyePosition().z, 25.0F, 25.0F
                     );
                  if (--this.timer <= 0) {
                     this.finished = true;
                  }
            }
         } else {
            this.finished = true;
         }
      }

      @Override
      public boolean done(BoryaEntity var1) {
         return this.finished
            || !var1.isAlive()
            || var1.погиб()
            || var1.вОбмороке()
            || var1.isSleeping()
            || var1.неДоРазговоров()
            || ElytraFlightHelper.isFlying(var1)
            || CoreBugFixHooks.isPhase8ExclusiveActive(var1)
            || AddonBoryaState.hasAnyOrder(var1)
            || PortalAndDimensionHelper.hasActivePlayerCommand(var1);
      }

      @Override
      public void end(BoryaEntity var1) {
         var1.присесть(false);
         var1.крадётся(false);
         var1.показывать(false);
         this.restoreOffhand(var1);
         var1.stop();
         var1.getNavigation().stop();
         this.partner = null;
         AddonBoryaState.of(var1).statusText = null;
      }

      private void restoreOffhand(BoryaEntity var1) {
         this.heldFoodItem = null;
         this.savedOffhand = ItemStack.EMPTY;
      }

      private enum Step {
         APPROACH,
         CROUCH_FEED,
         ADMIRE;
      }
   }

   public static final class OrderTask implements Task {
      private final HerdWorkLogic logic = new HerdWorkLogic();

      @Override
      public String name() {
         return "addon_herd_order";
      }

      @Override
      public int rank() {
         return 11;
      }

      @Override
      public boolean claims(BoryaEntity var1) {
         return this.logic.canRun(var1, true);
      }

      @Override
      public void begin(BoryaEntity var1) {
         this.logic.begin(var1, true);
      }

      @Override
      public void tick(BoryaEntity var1) {
         this.logic.tick(var1, true);
      }

      @Override
      public void end(BoryaEntity var1) {
         this.logic.end(var1);
      }

      @Override
      public boolean done(BoryaEntity var1) {
         return this.logic.isDone(var1, true);
      }

      @Override
      public String doing() {
         return "ухаживает за животными";
      }
   }
}

package com.boryaaddon.ai;

import com.boryaaddon.skills.AddonBranch;
import com.boryaaddon.skills.AddonSkill;
import com.boryaaddon.skills.AddonSkillsData;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.task.Task;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.phys.Vec3;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;

public final class FriendCareTask implements Task {
   private static final String[] PET_LINES = new String[]{
      "мурр... нормально гладишь, не останавливайся",
      "ой, за ушком вообще классно",
      "ладно, признаю, приятно",
      "хех, спасибо. сразу настроение лучше",
      "мурр... вот так бы и сидел весь день"
   };
   private static final String[] COZY_LINES = new String[]{
      "хорошо просто посидеть вдвоём, тихо так", "передохнём минутку? я рядом посижу", "с тобой тут вообще спокойно", "лапы гудят, посидеть самое то"
   };
   private FriendCareTask.Mode mode = FriendCareTask.Mode.NONE;
   private ServerPlayer targetPlayer = null;
   private BlockPos orePos = null;
   private String oreName = null;
   private boolean oreExplicit = false;
   private boolean isCrouchHangout = false;
   private ItemStack realSnack = ItemStack.EMPTY;
   private ItemStack savedOffhand = ItemStack.EMPTY;
   private Item heldOffhandItem = null;
   private int stage = 0;
   private int timer = 0;
   private int approachTicks = 0;
   private int repathCooldown = 0;
   private boolean finished = false;

   @Override
   public String name() {
      return "addon_friend_care";
   }

   @Override
   public int rank() {
      return 11;
   }

   @Override
   public String doing() {
      return switch (this.mode) {
         case SHARE_FOOD -> "несёт тебе перекусить";
         case ORE_POINT -> "прислушивается к руде";
         case PET_OR_COZY -> this.isCrouchHangout ? "сидит рядом с тобой" : "мурчит от ласки";
         default -> "рядом с другом";
      };
   }

   @Override
   public boolean claims(BoryaEntity var1) {
      if (var1.level() instanceof ServerLevel var3) {
         if (!var1.погиб()
            && !var1.вОбмороке()
            && !var1.isSleeping()
            && !var1.неДоРазговоров()
            && !ElytraFlightHelper.isFlying(var1)
            && !BoryaPetHelper.isAnyPetSessionActive(var1)
            && !BoryaCookingHelper.isCookingActive(var1)
            && !BoryaSmartChestHelper.isActive(var1)
            && !PortalAndDimensionHelper.hasActivePlayerCommand(var1, var3.getGameTime())) {
            long var4 = var3.getGameTime();
            AddonBoryaState.Data var6 = AddonBoryaState.of(var1);
            if (var6.pendingOrePointPos != null) {
               if (var4 <= var6.pendingOreExpiresTick) {
                  return true;
               }

               var6.pendingOrePointPos = null;
            }

            if (var6.pendingSnackPlayerId != null) {
               if (var4 <= var6.pendingSnackExpiresTick
                  && AddonSkillsData.has(AddonSkill.FRIEND_SHARE_FOOD)
                  && var3.getEntity(var6.pendingSnackPlayerId) instanceof ServerPlayer var8
                  && var8.isAlive()
                  && !var8.isSpectator()
                  && BoryaMultiplayerHelper.isOwnedByOrUnowned(var1, var8)
                  && var1.distanceToSqr(var8) <= 484.0) {
                  return true;
               }

               var6.pendingSnackPlayerId = null;
            }

            if (var6.pendingPetPlayerId != null) {
               if (var4 <= var6.pendingPetExpiresTick
                  && var3.getEntity(var6.pendingPetPlayerId) instanceof ServerPlayer var10
                  && var10.isAlive()
                  && !var10.isSpectator()
                  && BoryaMultiplayerHelper.isOwnedByOrUnowned(var1, var10)
                  && var1.distanceToSqr(var10) <= 100.0) {
                  return true;
               }

               var6.pendingPetPlayerId = null;
            }

            return false;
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
      long var4 = var2.getGameTime();
      this.mode = FriendCareTask.Mode.NONE;
      this.targetPlayer = null;
      this.orePos = null;
      this.oreName = null;
      this.oreExplicit = false;
      this.isCrouchHangout = false;
      this.realSnack = ItemStack.EMPTY;
      this.savedOffhand = var1.getOffhandItem().copy();
      this.heldOffhandItem = null;
      this.stage = 0;
      this.timer = 0;
      this.approachTicks = 0;
      this.repathCooldown = 0;
      this.finished = false;
      if (var3.pendingOrePointPos != null && var4 <= var3.pendingOreExpiresTick) {
         this.mode = FriendCareTask.Mode.ORE_POINT;
         this.orePos = var3.pendingOrePointPos;
         this.oreName = var3.pendingOrePointName != null ? var3.pendingOrePointName : "руду";
         this.oreExplicit = var3.pendingOreExplicit;
         var3.pendingOrePointPos = null;
         var1.stop();
         var1.присесть(true);
         var1.осматриваться();
         var1.eyes().лицоРеплики(3, 2.2F);
         AddonBoryaState.setStatus(var1, "Прислушивается к руде", Items.AMETHYST_SHARD);
         this.stage = 0;
         this.timer = 18;
      } else {
         if (var3.pendingSnackPlayerId != null && var4 <= var3.pendingSnackExpiresTick) {
            Entity var6 = var2.getEntity(var3.pendingSnackPlayerId);
            var3.pendingSnackPlayerId = null;
            if (var6 instanceof ServerPlayer var7 && var7.isAlive() && !var7.isSpectator() && BoryaMultiplayerHelper.isOwnedByOrUnowned(var1, var7)) {
               ItemStack var8 = FriendshipPerks.takeSpareFoodFromBag(var1.bag());
               if (!var8.isEmpty()) {
                  this.mode = FriendCareTask.Mode.SHARE_FOOD;
                  this.targetPlayer = var7;
                  this.realSnack = var8;
                  this.heldOffhandItem = null;
                  var1.показывать(true);
                  var1.eyes().смотреть(var7);
                  var1.eyes().лицоРеплики(9, 3.0F);
                  AddonBoryaState.setStatus(var1, "Несёт тебе перекусить", var8.getItem());
                  this.stage = 0;
                  return;
               }
            }
         }

         if (var3.pendingPetPlayerId != null && var4 <= var3.pendingPetExpiresTick) {
            Entity var9 = var2.getEntity(var3.pendingPetPlayerId);
            boolean var10 = var3.pendingPetIsCrouch;
            var3.pendingPetPlayerId = null;
            if (var9 instanceof ServerPlayer var11 && var11.isAlive() && !var11.isSpectator() && BoryaMultiplayerHelper.isOwnedByOrUnowned(var1, var11)) {
               this.mode = FriendCareTask.Mode.PET_OR_COZY;
               this.targetPlayer = var11;
               this.isCrouchHangout = var10;
               this.stage = 0;
               var1.eyes().смотреть(var11);
               AddonBoryaState.setStatus(var1, var10 ? "Сидит рядом с тобой" : "Мурчит от ласки", Items.POPPY);
               return;
            }
         }

         this.finished = true;
      }
   }

   @Override
   public void tick(BoryaEntity var1) {
      if (var1.level() instanceof ServerLevel var3) {
         if (this.repathCooldown > 0) {
            this.repathCooldown--;
         }

         switch (this.mode) {
            case SHARE_FOOD:
               this.tickShareFood(var1, var3);
               break;
            case ORE_POINT:
               this.tickOrePoint(var1, var3);
               break;
            case PET_OR_COZY:
               this.tickPetOrCozy(var1, var3);
               break;
            default:
               this.finished = true;
         }
      } else {
         this.finished = true;
      }
   }

   private void tickShareFood(BoryaEntity var1, ServerLevel var2) {
      if (this.targetPlayer != null
         && this.targetPlayer.isAlive()
         && !this.targetPlayer.isSpectator()
         && this.targetPlayer.level() == var2
         && !this.realSnack.isEmpty()) {
         var1.eyes().смотреть(this.targetPlayer);
         if (this.stage == 0) {
            if (!(var1.distanceToSqr(this.targetPlayer) > 5.0) && var1.hasLineOfSight(this.targetPlayer)) {
               var1.stop();
               var1.присесть(true);
               var1.getLookControl().setLookAt(this.targetPlayer, 20.0F, 20.0F);
               var1.eyes().лицоРеплики(9, 3.0F);
               AddonSpeech.speakExact(
                  var1, "на, перекуси, а то живот у тебя громче крипера урчит", "радость", 9, (String)null, this.targetPlayer.getEyePosition()
               );
               this.timer = 20;
               this.stage = 1;
            } else if (++this.approachTicks > 100) {
               this.finished = true;
            } else if (this.repathCooldown <= 0) {
               var1.sendTo(this.targetPlayer.blockPosition());
               this.repathCooldown = 10;
            }
         } else {
            var1.getLookControl().setLookAt(this.targetPlayer, 20.0F, 20.0F);
            if (--this.timer <= 0) {
               var1.присесть(false);
               var1.swing(InteractionHand.OFF_HAND);
               ItemStack var3 = this.realSnack.copy();
               this.realSnack = ItemStack.EMPTY;
               this.restoreOffhand(var1);
               var1.показывать(false);
               ItemEntity var4 = new ItemEntity(var2, var1.getX(), var1.getEyeY() - 0.15, var1.getZ(), var3);
               Vec3 var5 = this.targetPlayer.position().add(0.0, 0.55, 0.0).subtract(var1.getEyePosition()).normalize().scale(0.24);
               var4.setDeltaMovement(var5.x, Math.max(0.14, var5.y), var5.z);
               var4.setPickUpDelay(6);
               var2.addFreshEntity(var4);
               var2.sendParticles(ParticleTypes.HEART, var1.getX(), var1.getY() + 1.3, var1.getZ(), 5, 0.3, 0.25, 0.3, 0.04);
               var2.playSound((Player)null, var1.blockPosition(), SoundEvents.CAT_PURREOW, SoundSource.NEUTRAL, 0.65F, 1.15F);
               AddonSkillsData var6 = AddonSkillsData.get(var2.getServer());
               if (var6 != null) {
                  var6.addXp(var2.getServer(), AddonBranch.FRIEND, 2);
               }

               this.finished = true;
            }
         }
      } else {
         this.finished = true;
      }
   }

   private void tickOrePoint(BoryaEntity var1, ServerLevel var2) {
      if (this.orePos == null) {
         this.finished = true;
      } else {
         Vec3 var3 = Vec3.atCenterOf(this.orePos);
         if (this.stage == 0) {
            if (--this.timer <= 0) {
               var1.присесть(false);
               var1.getLookControl().setLookAt(var3.x, var3.y, var3.z, 20.0F, 20.0F);
               var1.eyes().разглядывать(var3, 45);
               var1.eyes().лицоРеплики(6, 3.2F);
               var1.показывать(true);
               int var4 = (int)Math.round(Math.sqrt(this.orePos.distSqr(var1.blockPosition())));
               String var5 = FriendshipPerks.describeDirection(var1.blockPosition(), this.orePos);
               String var6 = FriendshipPerks.describeVertical(var1.blockPosition().getY(), this.orePos.getY());
               AddonSpeech.speakExact(var1, "о, чую " + this.oreName + "! " + var5 + ", блоков " + var4 + var6, "радость", 6, (String)null, var3);
               Vec3 var7 = var1.getEyePosition();
               Vec3 var8 = var3.subtract(var7).normalize();

               for (int var9 = 1; var9 <= 9; var9++) {
                  Vec3 var10 = var7.add(var8.scale(var9 * 0.7));
                  var2.sendParticles(ParticleTypes.END_ROD, var10.x, var10.y, var10.z, 1, 0.04, 0.04, 0.04, 0.01);
               }

               var2.playSound((Player)null, var1.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.NEUTRAL, 0.8F, 1.35F);
               if (this.oreExplicit) {
                  AddonSkillsData var15 = AddonSkillsData.get(var2.getServer());
                  if (var15 != null) {
                     var15.addXp(var2.getServer(), AddonBranch.FRIEND, 4);
                  }
               }

               this.timer = 28;
               this.stage = 1;
            }
         } else {
            var1.getLookControl().setLookAt(var3.x, var3.y, var3.z, 20.0F, 20.0F);
            if (this.timer == 14) {
               Vec3 var11 = var1.getEyePosition();
               Vec3 var12 = var3.subtract(var11).normalize();

               for (int var13 = 1; var13 <= 5; var13++) {
                  Vec3 var14 = var11.add(var12.scale(var13 * 0.8));
                  var2.sendParticles(ParticleTypes.END_ROD, var14.x, var14.y, var14.z, 1, 0.03, 0.03, 0.03, 0.01);
               }
            }

            if (--this.timer <= 0) {
               this.finished = true;
            }
         }
      }
   }

   private void tickPetOrCozy(BoryaEntity var1, ServerLevel var2) {
      if (this.targetPlayer != null && this.targetPlayer.isAlive() && !this.targetPlayer.isSpectator() && this.targetPlayer.level() == var2) {
         var1.eyes().смотреть(this.targetPlayer);
         if (this.stage == 0) {
            if (!(var1.distanceToSqr(this.targetPlayer) > 5.8) && var1.hasLineOfSight(this.targetPlayer)) {
               var1.stop();
               var1.getLookControl().setLookAt(this.targetPlayer, 20.0F, 20.0F);
               var1.присесть(true);
               var1.eyes().лицоРеплики(4, 3.2F);
               var2.playSound(
                  (Player)null,
                  var1.blockPosition(),
                  SoundEvents.CAT_PURR,
                  SoundSource.NEUTRAL,
                  0.8F,
                  1.05F + var2.getRandom().nextFloat() * 0.12F
               );
               var2.sendParticles(ParticleTypes.HEART, var1.getX(), var1.getY() + 1.35, var1.getZ(), 6, 0.35, 0.25, 0.35, 0.04);
               double var3 = var1.meters().value("отношения");
               if (var3 < 9.9) {
                  var1.meters().set("отношения", Math.min(10.0, var3 + 0.15));
               }

               if (!var1.bubble().говорит()) {
                  String[] var5 = this.isCrouchHangout ? COZY_LINES : PET_LINES;
                  String var6 = var5[var2.getRandom().nextInt(var5.length)];
                  AddonSpeech.speakExact(var1, var6, "радость", 4, (String)null, this.targetPlayer.getEyePosition());
               }

               this.timer = this.isCrouchHangout ? 46 : 30;
               this.stage = 1;
            } else if (++this.approachTicks > 50) {
               this.finished = true;
            } else if (this.repathCooldown <= 0) {
               var1.sendTo(this.targetPlayer.blockPosition());
               this.repathCooldown = 10;
            }
         } else {
            var1.getLookControl().setLookAt(this.targetPlayer, 20.0F, 20.0F);
            if (this.timer % 16 == 0) {
               var2.sendParticles(ParticleTypes.HEART, var1.getX(), var1.getY() + 1.35, var1.getZ(), 2, 0.25, 0.2, 0.25, 0.03);
            }

            if (this.isCrouchHangout && !this.targetPlayer.isCrouching() && this.timer > 12) {
               this.timer = 10;
            }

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
         || BoryaPetHelper.isAnyPetSessionActive(var1)
         || PortalAndDimensionHelper.hasActivePlayerCommand(var1);
   }

   @Override
   public void end(BoryaEntity var1) {
      var1.присесть(false);
      var1.показывать(false);
      this.restoreOffhand(var1);
      if (!this.realSnack.isEmpty()) {
         AddonBoryaState.stowOrDrop(var1, this.realSnack);
         this.realSnack = ItemStack.EMPTY;
      }

      var1.stop();
      this.mode = FriendCareTask.Mode.NONE;
      this.targetPlayer = null;
      this.orePos = null;
      AddonBoryaState.of(var1).statusText = null;
   }

   private void restoreOffhand(BoryaEntity var1) {
      if (this.heldOffhandItem != null) {
         if (var1.getOffhandItem().is(this.heldOffhandItem)) {
            var1.setItemInHand(InteractionHand.OFF_HAND, this.savedOffhand);
         } else if (!this.savedOffhand.isEmpty()) {
            AddonBoryaState.stowOrDrop(var1, this.savedOffhand);
         }

         this.savedOffhand = ItemStack.EMPTY;
         this.heldOffhandItem = null;
      }
   }

   private enum Mode {
      NONE,
      SHARE_FOOD,
      ORE_POINT,
      PET_OR_COZY;
   }
}

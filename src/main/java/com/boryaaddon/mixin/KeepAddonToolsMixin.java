package com.boryaaddon.mixin;

import com.boryaaddon.skills.AddonBranch;
import com.boryaaddon.skills.AddonSkill;
import com.boryaaddon.skills.AddonSkillsData;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.task.Лишнее;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.FishingRodItem;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Desc;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Лишнее.class)
public final class KeepAddonToolsMixin {
   @Inject(target = @Desc(value = "твоёИлиНужное", args = {BoryaEntity.class, ItemStack.class}, ret = boolean.class), at = @At("HEAD"), cancellable = true)
   private static void boryaaddon$protectAddonTools(BoryaEntity var0, ItemStack var1, CallbackInfoReturnable<Boolean> var2) {
      if (var1 != null && !var1.isEmpty()) {
         if (var1.getItem() instanceof FishingRodItem) {
            var2.setReturnValue(true);
         } else if (var1.getItem() instanceof HoeItem && AddonSkillsData.isDiscovered(AddonBranch.GARDEN)) {
            var2.setReturnValue(true);
         } else if (var1.is(Items.SHEARS) && AddonSkillsData.has(AddonSkill.HERD_SHEAR)) {
            var2.setReturnValue(true);
         } else if (var1.is(Items.ELYTRA)) {
            var2.setReturnValue(true);
         } else if (var1.is(Items.FIREWORK_ROCKET) && AddonSkillsData.has(AddonSkill.END_ELYTRA_FLIGHT)) {
            var2.setReturnValue(true);
         } else if (var1.getItem() instanceof BowItem || var1.is(Items.ARROW)) {
            var2.setReturnValue(true);
         } else if (var1.is(Items.GOLD_INGOT) && AddonSkillsData.has(AddonSkill.NETHER_PIGLIN_BARTER)) {
            var2.setReturnValue(true);
         } else if ((var1.is(Items.SPLASH_POTION) || var1.is(Items.LINGERING_POTION)) && AddonSkillsData.has(AddonSkill.FRIEND_SOULBOUND)) {
            var2.setReturnValue(true);
         }
      }
   }
}

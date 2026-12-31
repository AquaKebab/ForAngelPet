package com.boryaaddon.mixin;

import com.boryaaddon.skills.AddonBranch;
import com.boryaaddon.skills.AddonSkill;
import com.boryaaddon.skills.AddonSkillsData;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.task.Лишнее;
import net.minecraft.class_1753;
import net.minecraft.class_1787;
import net.minecraft.class_1794;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Desc;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Лишнее.class)
public final class KeepAddonToolsMixin {
   @Inject(target = @Desc(value = "твоёИлиНужное", args = {BoryaEntity.class, class_1799.class}, ret = boolean.class), at = @At("HEAD"), cancellable = true)
   private static void boryaaddon$protectAddonTools(BoryaEntity var0, class_1799 var1, CallbackInfoReturnable<Boolean> var2) {
      if (var1 != null && !var1.method_7960()) {
         if (var1.method_7909() instanceof class_1787) {
            var2.setReturnValue(true);
         } else if (var1.method_7909() instanceof class_1794 && AddonSkillsData.isDiscovered(AddonBranch.GARDEN)) {
            var2.setReturnValue(true);
         } else if (var1.method_31574(class_1802.field_8868) && AddonSkillsData.has(AddonSkill.HERD_SHEAR)) {
            var2.setReturnValue(true);
         } else if (var1.method_31574(class_1802.field_8833)) {
            var2.setReturnValue(true);
         } else if (var1.method_31574(class_1802.field_8639) && AddonSkillsData.has(AddonSkill.END_ELYTRA_FLIGHT)) {
            var2.setReturnValue(true);
         } else if (var1.method_7909() instanceof class_1753 || var1.method_31574(class_1802.field_8107)) {
            var2.setReturnValue(true);
         } else if (var1.method_31574(class_1802.field_8695) && AddonSkillsData.has(AddonSkill.NETHER_PIGLIN_BARTER)) {
            var2.setReturnValue(true);
         } else if ((var1.method_31574(class_1802.field_8436) || var1.method_31574(class_1802.field_8150)) && AddonSkillsData.has(AddonSkill.FRIEND_SOULBOUND)) {
            var2.setReturnValue(true);
         }
      }
   }
}

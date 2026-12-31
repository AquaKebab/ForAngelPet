package com.boryaaddon.mixin;

import com.boryaaddon.ai.AddonBoryaState;
import com.boryaaddon.ai.BoryaDiaryData;
import com.boryaaddon.ai.BoryaFriendAnimHelper;
import com.boryaaddon.ai.BoryaMultiplayerHelper;
import com.boryaaddon.ai.BoryaPetHelper;
import com.boryaaddon.skills.AddonSkill;
import com.boryaaddon.skills.AddonSkillsData;
import java.util.List;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.wheel.Wheel;
import net.donila.friend.wheel.WheelPick;
import net.donila.friend.wheel.WheelShow;
import net.minecraft.class_2338;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Desc;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = Wheel.class, priority = 1260, remap = false)
public final class BoryaPetWheelMixin {
   @Inject(
      target = @Desc(value = "ответы", args = {class_3222.class, BoryaEntity.class, class_2338.class}, ret = List.class),
      at = @At("RETURN"),
      remap = false
   )
   private static void boryaaddon$appendPetOption(class_3222 var0, BoryaEntity var1, class_2338 var2, CallbackInfoReturnable<List<WheelShow.Ответ>> var3) {
      if (var0 != null && var1 != null && !var1.погиб() && !var1.вОбмороке() && !var1.method_6113() && !Wheel.ждётОтвета(var1)) {
         AddonBoryaState.Data var4 = AddonBoryaState.of(var1);
         if (var1.method_37908() == null || var4.craftAskUntilTick <= var1.method_37908().method_8510() || var4.craftAskReply != null) {
            List var5 = (List)var3.getReturnValue();
            if (var5 != null && !var5.isEmpty()) {
               for (WheelShow.Ответ var7 : var5) {
                  if (var7 != null && ("addon_pet_borya".equals(var7.id()) || "addon_craft_yes".equals(var7.id()) || "addon_craft_no".equals(var7.id()))) {
                     return;
                  }
               }

               String var27 = null;
               if (var1.method_5765() || var0.method_5765()) {
                  var27 = "Сначала вылезьте из транспорта";
               } else if (var1.method_5799()) {
                  var27 = "Боря сейчас в воде";
               } else if (var1.method_6128() || var0.method_6128()) {
                  var27 = "Сначала приземлитесь";
               }

               boolean var28 = BoryaPetHelper.isPettingActive(var1);
               boolean var8 = var27 == null || var28;
               String var9 = var28 ? "Закончить касание" : "Коснуться";
               WheelShow.Ответ var10 = new WheelShow.Ответ("addon_pet_borya", var9, var8, var28 ? "" : (var27 != null ? var27 : ""), "");
               int var11 = Math.min(2, var5.size());
               var5.add(var11, var10);
               String var12 = "Общение…";
               boolean var13 = AddonSkillsData.has(AddonSkill.FRIEND_PET_BORYA);
               if (var13 && var1.method_37908() != null) {
                  long var14 = var1.method_37908().method_8510();
                  boolean var16 = BoryaFriendAnimHelper.hasHugHighFiveUnlocked();
                  long var17 = var16 ? BoryaFriendAnimHelper.getRemainingCooldownTicks(var1, BoryaFriendAnimHelper.Kind.HIGH_FIVE, var14) : 0L;
                  boolean var19 = var16 && var17 <= 0L && var27 == null;
                  String var20 = var16 && var17 > 0L ? "Дай пять! (" + BoryaFriendAnimHelper.formatCooldown(var17) + ")" : "Дай пять!";
                  String var21 = !var16
                     ? "Открой «Дай пять и обнимашки» в ветке Дружбы (ступень 3)"
                     : (var17 > 0L ? "Подожди ещё " + BoryaFriendAnimHelper.formatCooldown(var17) : (var27 != null ? var27 : ""));
                  var5.add(new WheelShow.Ответ("addon_high_five", var20, var19, var21, var12));
                  long var22 = var16 ? BoryaFriendAnimHelper.getRemainingCooldownTicks(var1, BoryaFriendAnimHelper.Kind.HUG, var14) : 0L;
                  boolean var24 = var16 && var22 <= 0L && var27 == null;
                  String var25 = var16 && var22 > 0L ? "Обнять Борю (" + BoryaFriendAnimHelper.formatCooldown(var22) + ")" : "Обнять Борю";
                  String var26 = !var16
                     ? "Открой «Дай пять и обнимашки» в ветке Дружбы (ступень 3)"
                     : (var22 > 0L ? "Подожди ещё " + BoryaFriendAnimHelper.formatCooldown(var22) : (var27 != null ? var27 : ""));
                  var5.add(new WheelShow.Ответ("addon_hug_borya", var25, var24, var26, var12));
               }

               var5.add(new WheelShow.Ответ("addon_borya_wardrobe", "3D Примерочная", true, "", var12));
               if (var0.method_5682() != null && BoryaDiaryData.isBetaEnabled(var0.method_5682())) {
                  var5.add(new WheelShow.Ответ("addon_borya_diary", "Дневник", true, "", var12));
               }
            }
         }
      }
   }

   @Inject(
      target = @Desc(value = "выбрал", args = {class_3222.class, WheelPick.class}, ret = boolean.class),
      at = @At("HEAD"),
      cancellable = true,
      remap = false
   )
   private static void boryaaddon$handlePetPick(class_3222 var0, WheelPick var1, CallbackInfoReturnable<Boolean> var2) {
      if (var0 != null && var1 != null && var1.id() != null) {
         String var3 = var1.id();
         if (!"addon_borya_diary".equals(var3)) {
            if ("addon_borya_wardrobe".equals(var3)) {
               if (var0.method_5682() != null) {
                  BoryaDiaryData.sendOutfitSyncTo(var0, true);
                  var2.setReturnValue(true);
               } else {
                  var2.setReturnValue(false);
               }
            } else {
               boolean var4 = "addon_pet_borya".equals(var3);
               boolean var5 = "addon_high_five".equals(var3);
               boolean var6 = "addon_hug_borya".equals(var3);
               if (var4 || var5 || var6) {
                  BoryaEntity var7 = BoryaMultiplayerHelper.findOwnedBorya(var0.method_51469(), var0, 32.0);
                  if (var7 == null) {
                     BoryaEntity var8 = Wheel.ближний(var0);
                     if (var8 != null && !BoryaMultiplayerHelper.isOwnedByOther(var8, var0)) {
                        var7 = var8;
                     }
                  }

                  if (var7 != null && var7.method_37908() instanceof class_3218 var10) {
                     boolean var11;
                     if (var4) {
                        var11 = BoryaPetHelper.tryStartPet(var7, var10, var0, true);
                     } else if (var5) {
                        var11 = BoryaFriendAnimHelper.tryStart(var7, var10, var0, BoryaFriendAnimHelper.Kind.HIGH_FIVE, true);
                     } else {
                        var11 = BoryaFriendAnimHelper.tryStart(var7, var10, var0, BoryaFriendAnimHelper.Kind.HUG, true);
                     }

                     var2.setReturnValue(var11);
                  } else {
                     var2.setReturnValue(false);
                  }
               }
            }
         } else {
            if (var0.method_5682() != null && BoryaDiaryData.isBetaEnabled(var0.method_5682())) {
               BoryaDiaryData.sendSyncTo(var0, true);
               var2.setReturnValue(true);
            } else {
               var2.setReturnValue(false);
            }
         }
      }
   }
}

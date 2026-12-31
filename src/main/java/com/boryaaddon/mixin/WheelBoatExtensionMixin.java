package com.boryaaddon.mixin;

import com.boryaaddon.ai.AddonSpeech;
import com.boryaaddon.ai.BoryaCombatHelper;
import com.boryaaddon.ai.BoryaSmartBrain;
import com.boryaaddon.ai.BoryaSmeltHelper;
import com.boryaaddon.ai.BoryaXpShareHelper;
import com.boryaaddon.ai.CoreBugFixHooks;
import com.boryaaddon.ai.GhastAndCommandFixes;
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

@Mixin(value = Wheel.class, priority = 1100, remap = false)
public final class WheelBoatExtensionMixin {
   @Inject(target = @Desc(value = "ответы", args = {class_3222.class, BoryaEntity.class, class_2338.class}, ret = List.class), at = @At("RETURN"))
   private static void boryaaddon$appendBoatToggleOption(class_3222 var0, BoryaEntity var1, class_2338 var2, CallbackInfoReturnable<List<WheelShow.Ответ>> var3) {
      if (!BoryaCombatHelper.isUnavailable(var1) && !Wheel.ждётОтвета(var1)) {
         List var4 = (List)var3.getReturnValue();
         if (var4 != null && !var4.isEmpty()) {
            boolean var5 = false;
            boolean var6 = false;
            boolean var7 = false;
            boolean var8 = false;
            boolean var9 = false;
            boolean var10 = false;
            boolean var11 = false;

            for (WheelShow.Ответ var13 : var4) {
               if (var13 != null && var13.id() != null) {
                  String var14 = var13.id();
                  if ("addon_boat_toggle".equals(var14)) {
                     var5 = true;
                  } else if ("addon_come_here".equals(var14)) {
                     var6 = true;
                  } else if ("иди".equals(var14) || "не_ходи".equals(var14) || "addon_follow_toggle".equals(var14)) {
                     var7 = true;
                  } else if ("addon_smelt_ore".equals(var14)) {
                     var8 = true;
                  } else if ("addon_smelt_food".equals(var14)) {
                     var9 = true;
                  } else if ("addon_toggle_auto_smelt".equals(var14)) {
                     var10 = true;
                  } else if ("addon_drop_xp".equals(var14)) {
                     var11 = true;
                  }
               }
            }

            try {
               if (!var7) {
                  boolean var18 = var1.switched("ходить за мной");
                  var4.add(new WheelShow.Ответ("addon_follow_toggle", var18 ? "Можешь не ходить за мной" : "Иди за мной", true, "", ""));
               }

               if (!var6) {
                  var4.add(new WheelShow.Ответ("addon_come_here", "Иди сюда", true, "", ""));
               }

               boolean var19 = BoryaSmeltHelper.hasFurnaceSkill();
               boolean var20 = BoryaSmeltHelper.isSmeltingActive(var1);
               if (!var8) {
                  var4.add(
                     new WheelShow.Ответ(
                        "addon_smelt_ore",
                        var20 ? "Хватит плавить" : "Переплавь руду",
                        var19 || var20,
                        !var19 && !var20 ? "Открой навык «Печка» в ветке Боря (H)" : "",
                        ""
                     )
                  );
               }

               if (!var9 && !var20) {
                  var4.add(new WheelShow.Ответ("addon_smelt_food", "Пожарь еду", var19, var19 ? "" : "Открой навык «Печка» в ветке Боря (H)", ""));
               }

               if (!var10) {
                  boolean var21 = BoryaSmeltHelper.isAutoSmeltEnabled(var1);
                  var4.add(
                     new WheelShow.Ответ(
                        "addon_toggle_auto_smelt",
                        var21 ? "Печник дома: ВКЛ" : "Печник дома: ВЫКЛ",
                        var19,
                        var19 ? "" : "Открой навык «Печка» в ветке Боря (H)",
                        ""
                     )
                  );
               }

               if (!var11 && BoryaXpShareHelper.hasXpShareSkill()) {
                  int var22 = BoryaXpShareHelper.getStoredXp(var1);
                  int var15 = BoryaXpShareHelper.xpToLevelFromZero(var22);
                  String var16 = var15 > 0
                     ? "Поделись опытом (~" + var15 + " ур.)"
                     : (var22 > 0 ? "Поделись опытом (" + var22 + " ед.)" : "Поделись опытом (0)");
                  var4.add(new WheelShow.Ответ("addon_drop_xp", var16, var22 > 0, var22 > 0 ? "" : "Боря ещё не накопил опыт", ""));
               }

               if (!var5) {
                  boolean var23 = BoryaSmartBrain.isInBoat(var1) || var1.method_5765();
                  String var24 = var23 ? "Слезь с лодки" : "Сядь в лодку";
                  var4.add(new WheelShow.Ответ("addon_boat_toggle", var24, true, "", ""));
               }
            } catch (UnsupportedOperationException var17) {
            }
         }
      }
   }

   @Inject(target = @Desc(value = "выбрал", args = {class_3222.class, WheelPick.class}, ret = boolean.class), at = @At("HEAD"), cancellable = true)
   private static void boryaaddon$handleBoatTogglePick(class_3222 var0, WheelPick var1, CallbackInfoReturnable<Boolean> var2) {
      if (var0 != null && var1 != null && var1.id() != null) {
         String var3 = var1.id();
         if ("не_ходи".equals(var3)) {
            BoryaEntity var14 = CoreBugFixHooks.resolveWheelOwnedBorya(var0);
            if (var14 != null && !BoryaCombatHelper.isIncapacitated(var14)) {
               GhastAndCommandFixes.clearComeHereSpot(var14);
               BoryaSmartBrain.setExplicitStayMode(var14, true);
            }
         } else if ("иди".equals(var3)) {
            BoryaEntity var13 = CoreBugFixHooks.resolveWheelOwnedBorya(var0);
            if (var13 != null && var13.method_37908() instanceof class_3218 var21) {
               GhastAndCommandFixes.onWheelFollowSelected(var13, var21, var0);
            }
         } else if ("addon_follow_toggle".equals(var3)) {
            BoryaEntity var12 = CoreBugFixHooks.resolveWheelOwnedBorya(var0);
            if (var12 != null && !BoryaCombatHelper.isIncapacitated(var12) && var12.method_37908() instanceof class_3218 var20) {
               if (var12.switched("ходить за мной")) {
                  GhastAndCommandFixes.stopFollowingCommand(var12, var20, var0);
               } else {
                  GhastAndCommandFixes.startFollowMeCommand(var12, var20, var0);
               }
            }

            var2.setReturnValue(Boolean.TRUE);
         } else if ("addon_come_here".equals(var3)) {
            BoryaEntity var11 = CoreBugFixHooks.resolveWheelOwnedBorya(var0);
            if (var11 != null && !BoryaCombatHelper.isIncapacitated(var11) && var11.method_37908() instanceof class_3218 var19) {
               GhastAndCommandFixes.startComeHereSpotCommand(var11, var19, var0);
            }

            var2.setReturnValue(Boolean.TRUE);
         } else if ("addon_smelt_ore".equals(var3)) {
            BoryaEntity var10 = CoreBugFixHooks.resolveWheelOwnedBorya(var0);
            if (var10 != null && !BoryaCombatHelper.isIncapacitated(var10) && var10.method_37908() instanceof class_3218 var18) {
               if (BoryaSmeltHelper.isSmeltingActive(var10)) {
                  BoryaSmeltHelper.cancelSmelt(var10);
                  AddonSpeech.speakExact(var10, "Хорошо, откладываю печки! Что делаем дальше?", "спокойно", 3, null, var0.method_33571());
               } else {
                  BoryaSmeltHelper.requestSmeltOrder(var10, var18, var0, null, "ore");
               }
            }

            var2.setReturnValue(Boolean.TRUE);
         } else if ("addon_smelt_food".equals(var3)) {
            BoryaEntity var9 = CoreBugFixHooks.resolveWheelOwnedBorya(var0);
            if (var9 != null && !BoryaCombatHelper.isIncapacitated(var9) && var9.method_37908() instanceof class_3218 var17) {
               BoryaSmeltHelper.requestSmeltOrder(var9, var17, var0, null, "food");
            }

            var2.setReturnValue(Boolean.TRUE);
         } else if ("addon_toggle_auto_smelt".equals(var3)) {
            BoryaEntity var8 = CoreBugFixHooks.resolveWheelOwnedBorya(var0);
            if (var8 != null && !BoryaCombatHelper.isIncapacitated(var8) && var8.method_37908() instanceof class_3218 var16) {
               BoryaSmeltHelper.toggleAutoSmelt(var8, var16, var0);
            }

            var2.setReturnValue(Boolean.TRUE);
         } else if ("addon_drop_xp".equals(var3)) {
            BoryaEntity var7 = CoreBugFixHooks.resolveWheelOwnedBorya(var0);
            if (var7 != null && !BoryaCombatHelper.isIncapacitated(var7) && var7.method_37908() instanceof class_3218 var15) {
               BoryaXpShareHelper.requestDropXp(var7, var15, var0);
            }

            var2.setReturnValue(Boolean.TRUE);
         } else if ("addon_boat_toggle".equals(var3)) {
            BoryaEntity var4 = CoreBugFixHooks.resolveWheelOwnedBorya(var0);
            if (var4 != null && !BoryaCombatHelper.isIncapacitated(var4) && var4.method_37908() instanceof class_3218 var5) {
               BoryaSmartBrain.toggleBoatCommand(var4, var5, var0);
            }

            var2.setReturnValue(Boolean.TRUE);
         }
      }
   }
}

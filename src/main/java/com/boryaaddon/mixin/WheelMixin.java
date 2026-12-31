package com.boryaaddon.mixin;

import com.boryaaddon.ai.AddonBoryaState;
import com.boryaaddon.ai.AddonSpeech;
import com.boryaaddon.ai.BoryaFollowHelper;
import com.boryaaddon.ai.BoryaMultiplayerHelper;
import com.boryaaddon.ai.BoryaSmartChestHelper;
import com.boryaaddon.ai.CoreBugFixHooks;
import com.boryaaddon.ai.FieldOrders;
import com.boryaaddon.ai.FriendshipPerks;
import com.boryaaddon.ai.MineLockAccessor;
import com.boryaaddon.ai.PortalAndDimensionHelper;
import com.boryaaddon.skills.AddonSkill;
import com.boryaaddon.skills.AddonSkillsData;
import java.util.List;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.skills.OpenSkills;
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

@Mixin(Wheel.class)
public final class WheelMixin {
   @Inject(target = @Desc(value = "ответы", args = {class_3222.class, BoryaEntity.class, class_2338.class}, ret = List.class), at = @At("RETURN"))
   private static void boryaaddon$appendWheelOptions(class_3222 var0, BoryaEntity var1, class_2338 var2, CallbackInfoReturnable<List<WheelShow.Ответ>> var3) {
      List var4 = (List)var3.getReturnValue();
      if (var4 != null && var1 != null && !Wheel.ждётОтвета(var1)) {
         boolean var5 = var1.погиб() || var1.method_6113() || var1.вОбмороке() || var1.замуровал() != null;
         String var6 = var1.погиб()
            ? "Боря без сознания"
            : (var1.вОбмороке() ? "Боря без сил" : (var1.method_6113() ? "Боря спит" : (var1.замуровал() != null ? "Боря замурован" : "")));
         AddonBoryaState.Data var7 = AddonBoryaState.of(var1);
         if (var7.craftAskUntilTick > var1.method_37908().method_8510() && var7.craftAskReply == null) {
            String var8 = var7.craftAskHasReadyChest ? "Можно, бери и крафти!" : "Можно, крафти!";
            var4.add(new WheelShow.Ответ("addon_craft_yes", var8, true, "", ""));
            var4.add(new WheelShow.Ответ("addon_craft_no", "Нет, не трогай", true, "", ""));
         }

         if (AddonBoryaState.hasAnyOrder(var1)) {
            String var12 = AddonBoryaState.isOrderActive(var1, AddonBoryaState.Order.FISH)
               ? "Хватит рыбачить"
               : (
                  AddonBoryaState.isOrderActive(var1, AddonBoryaState.Order.SORT_CHESTS)
                     ? "Хватит с сундуками"
                     : (AddonBoryaState.isOrderActive(var1, AddonBoryaState.Order.MINE_TARGET) ? "Хватит копать" : "Хватит с хозяйством")
               );
            var4.add(new WheelShow.Ответ("addon_stop_farm", var12, true, "", ""));
         }

         String var13 = "Попросить…";
         if (AddonSkillsData.has(AddonSkill.HERD_FEED)) {
            boolean var9 = AddonBoryaState.isOrderActive(var1, AddonBoryaState.Order.HERD);
            boolean var10 = !var5 && !var9;
            String var11 = var9 ? "Боря уже ухаживает за животными" : var6;
            var4.add(new WheelShow.Ответ("addon_herd", "Ухаживай за животными", var10, var11, var13));
         }

         if (AddonSkillsData.has(AddonSkill.HERD_AUTO)) {
            boolean var14 = AddonSkillsData.isAutoHerdEnabled();
            var4.add(new WheelShow.Ответ("addon_toggle_auto_herd", var14 ? "Авто-ферма: ВКЛ" : "Авто-ферма: ВЫКЛ", !var5, var6, var13));
         }

         if (AddonSkillsData.has(AddonSkill.GARDEN_HARVEST)) {
            boolean var15 = AddonBoryaState.isOrderActive(var1, AddonBoryaState.Order.GARDEN);
            boolean var18 = !var5 && !var15;
            String var20 = var15 ? "Боря уже занимается огородом" : var6;
            var4.add(new WheelShow.Ответ("addon_garden", "Займись огородом", var18, var20, var13));
         }

         if (AddonSkillsData.has(AddonSkill.FISH_CAST)) {
            boolean var16 = AddonBoryaState.isOrderActive(var1, AddonBoryaState.Order.FISH);
            boolean var19 = !var5 && !var16;
            String var21 = var16 ? "Боря уже рыбачит у воды" : var6;
            var4.add(new WheelShow.Ответ("addon_fish", "Порыбачь у воды", var19, var21, var13));
         }

         if (AddonSkillsData.has(AddonSkill.FRIEND_ORE_SENSE)) {
            var4.add(new WheelShow.Ответ("addon_ore_sense", "Поищи руды рядом", !var5, var6, var13));
         }

         if (OpenSkills.шахта() && !var1.switched("ходить за мной")) {
            var4.add(new WheelShow.Ответ("addon_mine_together", "Идём в шахту со мной", !var5, var6, var13));
         }

         boolean var17 = AddonBoryaState.isOrderActive(var1, AddonBoryaState.Order.SORT_CHESTS) || BoryaSmartChestHelper.isActive(var1);
         var4.add(new WheelShow.Ответ("addon_sort_chests", "Наведи порядок в сундуках", !var5 && !var17, var17 ? "Боря уже сортирует сундуки" : var6, var13));
         var4.add(new WheelShow.Ответ("addon_ping_borya", "Подсвети себя", !var5, var6, var13));
      }
   }

   @Inject(target = @Desc(value = "выбрал", args = {class_3222.class, WheelPick.class}, ret = boolean.class), at = @At("HEAD"), cancellable = true)
   private static void boryaaddon$handleWheelPick(class_3222 var0, WheelPick var1, CallbackInfoReturnable<Boolean> var2) {
      if (var1 != null && var1.id() != null) {
         String var3 = var1.id();
         BoryaEntity var4 = BoryaMultiplayerHelper.findOwnedBorya(var0.method_51469(), var0, 32.0);
         if (var4 == null) {
            BoryaEntity var5 = Wheel.ближний(var0);
            if (var5 != null && !BoryaMultiplayerHelper.isOwnedByOther(var5, var0)) {
               var4 = var5;
            }
         }

         if (var4 != null) {
            if (FieldOrders.handleWheelStop(var4, var0, var3)) {
               var2.setReturnValue(true);
               return;
            }

            if (!"иди".equals(var3) && !"домой".equals(var3) && !"дрова_хватит".equals(var3)) {
               if (var3.startsWith("addon_")) {
                  boolean var22 = "addon_herd".equals(var3)
                     || "addon_garden".equals(var3)
                     || "addon_fish".equals(var3)
                     || "addon_sort_chests".equals(var3)
                     || "addon_mine_together".equals(var3);
                  if (var22 && (var4.погиб() || var4.вОбмороке() || var4.method_6113() || var4.замуровал() != null)) {
                     var2.setReturnValue(false);
                     return;
                  }

                  byte var6 = -1;
                  switch (var3.hashCode()) {
                     case -1280429217:
                        if (var3.equals("addon_craft_no")) {
                           var6 = 9;
                        }
                        break;
                     case -1082641161:
                        if (var3.equals("addon_fish")) {
                           var6 = 3;
                        }
                        break;
                     case -1082585458:
                        if (var3.equals("addon_herd")) {
                           boolean var31 = false;
                        }
                        break;
                     case -1038589687:
                        if (var3.equals("addon_craft_yes")) {
                           var6 = 8;
                        }
                        break;
                     case -1014859500:
                        if (var3.equals("addon_garden")) {
                           var6 = 2;
                        }
                        break;
                     case -895203564:
                        if (var3.equals("addon_stop_farm")) {
                           var6 = 4;
                        }
                        break;
                     case -52902541:
                        if (var3.equals("addon_toggle_auto_herd")) {
                           boolean var27 = true;
                        }
                        break;
                     case 166478303:
                        if (var3.equals("addon_ping_borya")) {
                           var6 = 6;
                        }
                        break;
                     case 1114226919:
                        if (var3.equals("addon_mine_together")) {
                           var6 = 10;
                        }
                        break;
                     case 1154479060:
                        if (var3.equals("addon_sort_chests")) {
                           var6 = 7;
                        }
                        break;
                     case 2095648978:
                        if (var3.equals("addon_ore_sense")) {
                           var6 = 5;
                        }
                  }

                  switch (var3) {
                     case "addon_herd":
                        if (!AddonSkillsData.has(AddonSkill.HERD_FEED)) {
                           var2.setReturnValue(false);
                           return;
                        }

                        CoreBugFixHooks.cancelAllPhase8Tasks(var4);
                        PortalAndDimensionHelper.cancelActiveOrders(var4);
                        CoreBugFixHooks.stopActiveTasksSafely(var4);
                        if (var4.method_5765()) {
                           var4.method_5848();
                        }

                        var4.flip("ходить за мной", false);
                        BoryaFollowHelper.onSentHome(var4);
                        BoryaFollowHelper.onClearedStayMode(var4);
                        AddonBoryaState.startOrder(var4, AddonBoryaState.Order.HERD, 4800L);
                        AddonSpeech.speakExact(var4, "ладно, щас пойду гляну как там звери", "спокойно", 9, (String)null, var0.method_33571());
                        var2.setReturnValue(true);
                        return;
                     case "addon_toggle_auto_herd":
                        AddonSkillsData var9 = AddonSkillsData.get(var0.method_5682());
                        if (var9 == null || !AddonSkillsData.has(AddonSkill.HERD_AUTO)) {
                           var2.setReturnValue(false);
                           return;
                        }

                        boolean var10 = FieldOrders.toggleFarm(var9, var4);
                        AddonSpeech.speakExact(
                           var4,
                           var10
                              ? "Авто-ферма включена. Днём осмотрю животных в 12 блоках. Для кормления положи подходящий корм в мою сумку."
                              : "понял, без твоей команды к скоту не полезу",
                           "спокойно",
                           9,
                           (String)null,
                           var0.method_33571()
                        );
                        var2.setReturnValue(true);
                        return;
                     case "addon_garden":
                        if (!AddonSkillsData.has(AddonSkill.GARDEN_HARVEST)) {
                           var2.setReturnValue(false);
                           return;
                        }

                        CoreBugFixHooks.cancelAllPhase8Tasks(var4);
                        PortalAndDimensionHelper.cancelActiveOrders(var4);
                        CoreBugFixHooks.stopActiveTasksSafely(var4);
                        if (var4.method_5765()) {
                           var4.method_5848();
                        }

                        var4.flip("ходить за мной", false);
                        BoryaFollowHelper.onSentHome(var4);
                        BoryaFollowHelper.onClearedStayMode(var4);
                        AddonBoryaState.startOrder(var4, AddonBoryaState.Order.GARDEN, 4800L);
                        AddonSpeech.speakExact(var4, "окей, схожу на грядки", "спокойно", 9, (String)null, var0.method_33571());
                        var2.setReturnValue(true);
                        return;
                     case "addon_fish":
                        if (!AddonSkillsData.has(AddonSkill.FISH_CAST)) {
                           var2.setReturnValue(false);
                           return;
                        }

                        CoreBugFixHooks.cancelAllPhase8Tasks(var4);
                        PortalAndDimensionHelper.cancelActiveOrders(var4);
                        CoreBugFixHooks.stopActiveTasksSafely(var4);
                        if (var4.method_5765()) {
                           var4.method_5848();
                        }

                        var4.flip("ходить за мной", false);
                        BoryaFollowHelper.onSentHome(var4);
                        BoryaFollowHelper.onClearedStayMode(var4);
                        AddonBoryaState.startOrder(var4, AddonBoryaState.Order.FISH, 9600L);
                        AddonSpeech.speakExact(var4, "ура, рыбалка! щас найду бережок получше", "радость", 9, (String)null, var0.method_33571());
                        var2.setReturnValue(true);
                        return;
                     case "addon_stop_farm":
                        AddonBoryaState.stopOrder(var4);
                        FieldOrders.clearStaleCoreOrders(var4);
                        AddonSpeech.speakExact(var4, "ага, всё, бросаю это дело", "спокойно", 9, (String)null, var0.method_33571());
                        var2.setReturnValue(true);
                        return;
                     case "addon_ore_sense":
                        if (AddonSkillsData.has(AddonSkill.FRIEND_ORE_SENSE) && var4.method_37908() instanceof class_3218 var12) {
                           FriendshipPerks.scanAndAnnounceOre(var4, var12, true);
                           var2.setReturnValue(true);
                           return;
                        }

                        var2.setReturnValue(false);
                        break;
                     case "addon_ping_borya":
                        FriendshipPerks.pingAndHighlightBorya(var0, 100.0);
                        var2.setReturnValue(true);
                        return;
                     case "addon_sort_chests":
                        if (var4.method_37908() instanceof class_3218 var34) {
                           BoryaSmartChestHelper.requestSmartStashOrder(var4, var34, var0, true);
                        }

                        var2.setReturnValue(true);
                        return;
                     case "addon_craft_yes":
                        AddonBoryaState.Data var14 = AddonBoryaState.of(var4);
                        var14.craftAskReply = Boolean.TRUE;
                        var14.craftAskUntilTick = 0L;
                        var14.nextAutoCraftMs = Math.max(var14.nextAutoCraftMs, System.currentTimeMillis() + 600000L);
                        var2.setReturnValue(true);
                        return;
                     case "addon_craft_no":
                        AddonBoryaState.Data var15 = AddonBoryaState.of(var4);
                        var15.craftAskReply = Boolean.FALSE;
                        var15.craftAskUntilTick = 0L;
                        long var16 = System.currentTimeMillis() + 1200000L;
                        var15.nextAutoCraftMs = Math.max(var15.nextAutoCraftMs, var16);
                        var15.nextCraftAskDeniedMs = Math.max(var15.nextCraftAskDeniedMs, var16);
                        var2.setReturnValue(true);
                        return;
                     case "addon_mine_together":
                        if (!OpenSkills.шахта()) {
                           var2.setReturnValue(false);
                           return;
                        }

                        CoreBugFixHooks.cancelAllPhase8Tasks(var4);
                        if (var4.method_5765()) {
                           var4.method_5848();
                        }

                        AddonBoryaState.stopOrder(var4);
                        FieldOrders.clearStaleCoreOrders(var4);
                        if (var4.шахта() instanceof MineLockAccessor var19
                           && var4.method_37908() instanceof class_3218 var21
                           && var21.method_8311(var4.method_24515().method_10084())) {
                           var19.boryaaddon$clearStuckMineLock();
                        }

                        var4.flip("ходить за мной", true);
                        BoryaFollowHelper.onFollowStarted(var4);
                        AddonSpeech.speakExact(var4, "ура, в шахту! кирку наготове держу, веди!", "радость", 9, "CELEBRATE_HOP", var0.method_33571());
                        var2.setReturnValue(true);
                        return;
                     default:
                        return;
                  }
               }
            } else {
               AddonBoryaState.stopOrder(var4);
               FieldOrders.clearStaleCoreOrders(var4);
               if ("иди".equals(var3) || "домой".equals(var3)) {
                  CoreBugFixHooks.cancelAllPhase8Tasks(var4);
               }
            }
         }
      }
   }
}

package com.boryaaddon.mixin;

import com.boryaaddon.ai.AddonBoryaState;
import com.boryaaddon.ai.BoryaMultiplayerHelper;
import com.boryaaddon.ai.DragonFightHelper;
import com.boryaaddon.ai.ElytraFlightHelper;
import com.boryaaddon.ai.PiglinBarterHelper;
import com.boryaaddon.ai.PortalAndDimensionHelper;
import com.boryaaddon.skills.AddonSkill;
import com.boryaaddon.skills.AddonSkillsData;
import java.util.List;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.wheel.Wheel;
import net.donila.friend.wheel.WheelPick;
import net.donila.friend.wheel.WheelShow;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Desc;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = Wheel.class, priority = 1200, remap = false)
public final class WheelDimensionExtensionMixin {
   @Inject(
      target = @Desc(value = "ответы", args = {ServerPlayer.class, BoryaEntity.class, BlockPos.class}, ret = List.class),
      at = @At("RETURN"),
      remap = false
   )
   private static void boryaaddon$appendPortalAndDimOptions(
      ServerPlayer var0, BoryaEntity var1, BlockPos var2, CallbackInfoReturnable<List<WheelShow.Ответ>> var3
   ) {
      if (var0 != null && var1 != null && !var1.погиб() && !var1.вОбмороке() && !var1.isSleeping() && !Wheel.ждётОтвета(var1)) {
         AddonBoryaState.Data var4 = AddonBoryaState.of(var1);
         if (var1.level() == null || var4.craftAskUntilTick <= var1.level().getGameTime() || var4.craftAskReply != null) {
            List var5 = (List)var3.getReturnValue();
            if (var5 != null && var5.size() > 2) {
               boolean var6 = AddonSkillsData.has(AddonSkill.NETHER_PORTAL_COURAGE) || AddonSkillsData.has(AddonSkill.END_PORTAL_STEP);
               boolean var7 = PortalAndDimensionHelper.isGuidingToPortal(var1);
               var5.add(
                  new WheelShow.Ответ(
                     "addon_guide_portal",
                     var7 ? "Хватит вести к порталу" : "Отведи к порталу",
                     var7 || var6,
                     !var7 && !var6 ? "Открой «Смелость портала» (Ад) или «Шаг в Край» (Энд)" : "",
                     ""
                  )
               );
               boolean var8 = PortalAndDimensionHelper.isEnteringPortal(var1);
               var5.add(new WheelShow.Ответ("addon_enter_portal", var8 ? "Отмени вход в портал" : "Зайди в портал", true, "", ""));
               boolean var9 = AddonSkillsData.has(AddonSkill.NETHER_PIGLIN_BARTER);
               boolean var10 = PiglinBarterHelper.isBarteringActive(var1);
               var5.add(
                  new WheelShow.Ответ(
                     "addon_piglin_barter",
                     var10 ? "Хватит торговать" : "Торгуй с пиглинами",
                     var10 || var9,
                     !var10 && !var9 ? "Открой «Торговец с пиглинами» (Ад, 4 ступень)" : "",
                     ""
                  )
               );
               boolean var11 = AddonSkillsData.has(AddonSkill.NETHER_QUARTZ_NOSE);
               var5.add(new WheelShow.Ответ("addon_nether_sniff", "Принюхайся к породе", var11, var11 ? "" : "Открой «Нюх на обломки» (Ад, 4 ступень)", ""));
               boolean var12 = var0.level() != null && PortalAndDimensionHelper.isEnd(var0.level());
               boolean var13 = DragonFightHelper.isManualFocusActive(var1);
               var5.add(
                  new WheelShow.Ответ(
                     "addon_dragon_help",
                     var13 ? "Хватит бить Дракона" : "Бей кристаллы / Дракона",
                     var13 || var12,
                     !var13 && !var12 ? "Доступно в Энде во время боя с Драконом" : "",
                     ""
                  )
               );
               boolean var14 = AddonSkillsData.has(AddonSkill.END_ELYTRA_FLIGHT);
               boolean var15 = ElytraFlightHelper.isElytraEnabled(var1);
               var5.add(
                  new WheelShow.Ответ(
                     "addon_toggle_elytra", var15 ? "Элитры: ВКЛ" : "Элитры: ВЫКЛ", var14, var14 ? "" : "Открой «Крылатый кот» (Энд, 4 ступень)", ""
                  )
               );
               var5.add(
                  new WheelShow.Ответ("addon_elytra_fireworks", "Поделись фейерверками", var14, var14 ? "" : "Открой «Крылатый кот» (Энд, 4 ступень)", "")
               );
            }
         }
      }
   }

   @Inject(
      target = @Desc(value = "выбрал", args = {ServerPlayer.class, WheelPick.class}, ret = boolean.class),
      at = @At("HEAD"),
      cancellable = true,
      remap = false
   )
   private static void boryaaddon$handlePortalAndDimPick(ServerPlayer var0, WheelPick var1, CallbackInfoReturnable<Boolean> var2) {
      if (var0 != null && var1 != null && var1.id() != null) {
         String var3 = var1.id();
         BoryaEntity var4 = BoryaMultiplayerHelper.findOwnedBorya(var0.level(), var0, 32.0);
         if (var4 == null) {
            BoryaEntity var5 = Wheel.ближний(var0);
            if (var5 != null && !BoryaMultiplayerHelper.isOwnedByOther(var5, var0)) {
               var4 = var5;
            }
         }

         if (var4 == null
            || !var3.equals("иди") && !var3.equals("домой") && !var3.equals("не_ходи") && !var3.equals("addon_stop_follow") && !var3.equals("addon_stop_farm")) {
            if (var3.equals("addon_guide_portal")
               || var3.equals("addon_enter_portal")
               || var3.equals("addon_piglin_barter")
               || var3.equals("addon_nether_sniff")
               || var3.equals("addon_dragon_help")
               || var3.equals("addon_toggle_elytra")
               || var3.equals("addon_elytra_fireworks")) {
               if (var4 != null && !var4.погиб() && !var4.вОбмороке() && !var4.isSleeping() && var4.level() instanceof ServerLevel var6) {
                  boolean var7 = switch (var3) {
                     case "addon_guide_portal" -> PortalAndDimensionHelper.togglePortalGuide(var4, var6, var0);
                     case "addon_enter_portal" -> PortalAndDimensionHelper.toggleEnterPortal(var4, var6, var0);
                     case "addon_piglin_barter" -> PiglinBarterHelper.toggleBarter(var4, var6, var0);
                     case "addon_nether_sniff" -> PortalAndDimensionHelper.triggerNetherSniffNow(var4, var6, var0);
                     case "addon_dragon_help" -> DragonFightHelper.toggleDragonHelp(var4, var6, var0);
                     case "addon_toggle_elytra" -> ElytraFlightHelper.toggleElytraEnabled(var4, var6, var0);
                     case "addon_elytra_fireworks" -> ElytraFlightHelper.shareOrCraftFireworks(var4, var6, var0);
                     default -> false;
                  };
                  var2.setReturnValue(var7);
                  return;
               }

               var2.setReturnValue(false);
            }
         } else {
            PortalAndDimensionHelper.cancelActiveOrders(var4);
            PiglinBarterHelper.stopBarter(var4, null, false);
            DragonFightHelper.stopManualFocus(var4);
            if (!var3.equals("иди")) {
               ElytraFlightHelper.forceLandIfFlying(var4);
            }
         }
      }
   }
}

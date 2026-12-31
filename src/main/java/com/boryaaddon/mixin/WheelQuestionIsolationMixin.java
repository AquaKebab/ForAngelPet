package com.boryaaddon.mixin;

import com.boryaaddon.ai.AddonBoryaState;
import com.boryaaddon.ai.BoryaCombatHelper;
import com.boryaaddon.ai.CoreBugFixHooks;
import java.util.ArrayList;
import java.util.List;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.wheel.Wheel;
import net.donila.friend.wheel.WheelPick;
import net.donila.friend.wheel.WheelShow;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Desc;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = Wheel.class, priority = 1500, remap = false)
public final class WheelQuestionIsolationMixin {
   private static boolean isNativeQuestionAnswerId(String var0) {
      if (CoreBugFixHooks.isNonQuestionWoodId(var0)) {
         return false;
      } else {
         return var0 != null && !var0.isEmpty()
            ? "провожу".equals(var0)
               || "не_провожу".equals(var0)
               || "шахта_пошли".equals(var0)
               || "шахта_нет".equals(var0)
               || "верстак_покажу".equals(var0)
               || "верстак_где_хочешь".equals(var0)
               || "снаряжение_пока".equals(var0)
               || "еда_нет".equals(var0)
               || var0.startsWith("дрова_")
            : false;
      }
   }

   @Inject(
      target = @Desc(value = "ответы", args = {ServerPlayer.class, BoryaEntity.class, BlockPos.class}, ret = List.class),
      at = @At("RETURN"),
      cancellable = true
   )
   private static void boryaaddon$isolateActiveQuestionWheel(
      ServerPlayer var0, BoryaEntity var1, BlockPos var2, CallbackInfoReturnable<List<WheelShow.Ответ>> var3
   ) {
      if (!BoryaCombatHelper.isUnavailable(var1) && var1.level() != null) {
         if (!Wheel.ждётОтвета(var1)) {
            AddonBoryaState.Data var9 = AddonBoryaState.of(var1);
            long var10 = var1.level().getGameTime();
            if (var9.craftAskUntilTick > var10 && var9.craftAskReply == null) {
               String var11 = var9.craftAskHasReadyChest ? "Можно, бери и крафти!" : "Можно, крафти!";
               ArrayList var8 = new ArrayList(2);
               var8.add(new WheelShow.Ответ("addon_craft_yes", var11, true, "", ""));
               var8.add(new WheelShow.Ответ("addon_craft_no", "Нет, не трогай", true, "", ""));
               var3.setReturnValue(var8);
            }
         } else {
            List var4 = (List)var3.getReturnValue();
            if (var4 != null && !var4.isEmpty()) {
               ArrayList var5 = new ArrayList(4);

               for (WheelShow.Ответ var7 : var4) {
                  if (var7 != null && isNativeQuestionAnswerId(var7.id())) {
                     var5.add(var7);
                  }
               }

               if (!var5.isEmpty()) {
                  var3.setReturnValue(var5);
               }
            }
         }
      }
   }

   @Inject(target = @Desc(value = "выбрал", args = {ServerPlayer.class, WheelPick.class}, ret = boolean.class), at = @At("HEAD"))
   private static void boryaaddon$lockCooldownOnQuestionAnswer(ServerPlayer var0, WheelPick var1, CallbackInfoReturnable<Boolean> var2) {
      if (var0 != null && var1 != null && var1.id() != null) {
         String var3 = var1.id();
         if ("addon_craft_yes".equals(var3) || "addon_craft_no".equals(var3)) {
            BoryaEntity var4 = Wheel.ближний(var0);
            if (var4 != null) {
               AddonBoryaState.Data var5 = AddonBoryaState.of(var4);
               long var6 = System.currentTimeMillis();
               var5.craftAskUntilTick = 0L;
               if ("addon_craft_no".equals(var3)) {
                  var5.craftAskReply = Boolean.FALSE;
                  var5.nextAutoCraftMs = Math.max(var5.nextAutoCraftMs, var6 + 1200000L);
                  var5.nextCraftAskDeniedMs = Math.max(var5.nextCraftAskDeniedMs, var6 + 1200000L);
               } else {
                  var5.craftAskReply = Boolean.TRUE;
                  var5.nextAutoCraftMs = Math.max(var5.nextAutoCraftMs, var6 + 600000L);
               }
            }
         }
      }
   }
}

package com.boryaaddon.mixin;

import com.boryaaddon.ai.HumanCombatAndCreeper;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.class_1308;
import net.minecraft.class_1548;
import net.minecraft.class_1621;
import net.minecraft.class_7923;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Desc;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = "net.donila.friend.task.Уверенность", remap = false)
public abstract class ConfidenceAndNetherCombatMixin {
   @Shadow(remap = false)
   static double сумма(BoryaEntity var0, class_1308 var1) {
      return 0.0;
   }

   @Shadow(remap = false)
   static double запас(BoryaEntity var0, boolean var1, class_1308 var2) {
      return 0.0;
   }

   @Inject(target = @Desc(value = "вес", args = {class_1308.class, boolean.class}, ret = double.class), at = @At("RETURN"), cancellable = true)
   private static void boryaaddon$netherAndEndMobWeights(class_1308 var0, boolean var1, CallbackInfoReturnable<Double> var2) {
      if (var0 != null) {
         String var3 = class_7923.field_41177.method_10221(var0.method_5864()).method_12832();
         if (var3 != null) {
            switch (var3) {
               case "magma_cube":
                  if (var0 instanceof class_1621 var6 && var6.method_7152() >= 4) {
                     var2.setReturnValue(7.0);
                     break;
                  }

                  var2.setReturnValue(2.5);
                  break;
               case "endermite":
                  var2.setReturnValue(2.0);
                  break;
               case "piglin":
               case "zombified_piglin":
                  var2.setReturnValue(6.0);
                  break;
               case "wither_skeleton":
                  var2.setReturnValue(10.0);
                  break;
               case "shulker":
                  var2.setReturnValue(10.0);
                  break;
               case "blaze":
                  var2.setReturnValue(11.0);
                  break;
               case "hoglin":
               case "zoglin":
                  var2.setReturnValue(12.5);
                  break;
               case "ghast":
                  var2.setReturnValue(13.0);
                  break;
               case "enderman":
                  var2.setReturnValue(13.0);
                  break;
               case "piglin_brute":
                  var2.setReturnValue(16.0);
                  break;
               default:
                  if (var0 instanceof class_1548 && var2.getReturnValueD() == 12.0) {
                     var2.setReturnValue(10.0);
                  }
            }
         }
      }
   }

   @Inject(target = @Desc(value = "осилит", args = {BoryaEntity.class, class_1308.class}, ret = boolean.class), at = @At("RETURN"), cancellable = true)
   private static void boryaaddon$standGroundIfArmed(BoryaEntity var0, class_1308 var1, CallbackInfoReturnable<Boolean> var2) {
      if (!var2.getReturnValueZ() && var0 != null && var1 != null) {
         String var3 = class_7923.field_41177.method_10221(var1.method_5864()).method_12832();
         if (!"warden".equals(var3) && !"wither".equals(var3) && !"ender_dragon".equals(var3) && !"elder_guardian".equals(var3)) {
            if (!(var0.method_6032() < var0.method_6063() * 0.3F)) {
               if (HumanCombatAndCreeper.hasMeleeWeaponInHandOrBag(var0)) {
                  double var4 = сумма(var0, var1);
                  double var6 = запас(var0, false, var1);
                  if (var4 <= var6 * 1.45 && var4 < 200.0) {
                     var2.setReturnValue(true);
                  }
               }
            }
         }
      }
   }
}

package com.boryaaddon.mixin;

import com.boryaaddon.ai.DragonFightHelper;
import java.util.List;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.class_1282;
import net.minecraft.class_1297;
import net.minecraft.class_1510;
import net.minecraft.class_1521;
import net.minecraft.class_1527;
import net.minecraft.class_3218;
import net.minecraft.class_6862;
import net.minecraft.class_8110;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = class_1510.class, remap = false)
public abstract class EnderDragonBoryaDamageMixin {
   @Redirect(
      method = "method_6816(Lnet/minecraft/class_1508;Lnet/minecraft/class_1282;F)Z",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/class_1282;method_48789(Lnet/minecraft/class_6862;)Z"),
      remap = false
   )
   private boolean boryaaddon$allowBoryaDamage(class_1282 var1, class_6862<class_8110> var2) {
      return var1 != null && var1.method_5529() instanceof BoryaEntity ? true : var1.method_48789(var2);
   }

   @Inject(method = "method_6825(Lnet/minecraft/class_3218;Ljava/util/List;)V", at = @At("HEAD"), remap = false)
   private void boryaaddon$protectPortalBasinStance(class_3218 var1, List<class_1297> var2, CallbackInfo var3) {
      if (var2 != null && !var2.isEmpty()) {
         class_1510 var4 = (class_1510)this;
         class_1521 var5 = var4.method_6831().method_6864();
         boolean var6 = var5 != null && (var5.method_6848() || var5.method_6849() == class_1527.field_7067 || var5.method_6849() == class_1527.field_7071);
         if (var6) {
            try {
               var2.removeIf(var0 -> var0 instanceof BoryaEntity var1x && DragonFightHelper.isHoldingPortalCritStance(var1x));
            } catch (UnsupportedOperationException var8) {
            }
         }
      }
   }
}

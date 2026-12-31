package com.boryaaddon.mixin.client;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import net.donila.friend.skills.MineProgress;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Desc;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = "net.donila.friend.client.skills.MineScreen", priority = 1200, remap = false)
public abstract class MineTorchSkillMixin {
   @Shadow
   @Final
   @Mutable
   private static List<Object> УЗЛЫ;
   private static List<?> boryaaddon$prunedListRef;
   private static Class<?> boryaaddon$linkCls;
   private static Method boryaaddon$getA;
   private static Method boryaaddon$getB;
   private static Method boryaaddon$getId;
   private static boolean boryaaddon$linkReflectInit;

   @Inject(method = "<clinit>()V", at = @At("TAIL"), remap = false)
   private static void boryaaddon$addTorchNodeToMineTree(CallbackInfo var0) {
      try {
         List var1 = УЗЛЫ;
         if (var1 == null) {
            return;
         }

         Class var2 = Class.forName("net.donila.friend.client.skills.MineScreen");
         Class var3 = Class.forName("net.donila.friend.client.skills.MineScreen$Узел");
         Method var4 = var3.getDeclaredMethod("id");
         var4.setAccessible(true);

         for (Object var6 : var1) {
            if ("факел".equals(var4.invoke(var6))) {
               return;
            }
         }

         Method var9 = var2.getDeclaredMethod("вещь", String.class, int.class, int.class, String.class, String.class, String.class, String.class, String.class);
         var9.setAccessible(true);
         Object var10 = var9.invoke(
            null,
            "факел",
            2,
            2,
            "torch",
            "к2",
            "Факел в лапе",
            "В темноте даже кошачьи глаза не всё видят! Боря научился держать факел во второй лапе и освещать пещеры.",
            "В темноте Боря держит реальный факел из мешка во второй руке и сам ставит факелы в тёмных шахтах."
         );
         ArrayList var7 = new ArrayList(var1);
         var7.add(var10);
         УЗЛЫ = List.copyOf(var7);
      } catch (Throwable var8) {
      }
   }

   @Inject(target = @Desc(value = "связи", args = {}, ret = List.class), at = @At("RETURN"), remap = false)
   private static void boryaaddon$pruneStrayTorchToSamLink(CallbackInfoReturnable<List<?>> var0) {
      List var1 = (List)var0.getReturnValue();
      if (var1 != null && !var1.isEmpty() && var1 != boryaaddon$prunedListRef) {
         try {
            if (!boryaaddon$linkReflectInit) {
               boryaaddon$linkReflectInit = true;
               boryaaddon$linkCls = Class.forName("net.donila.friend.client.skills.MineScreen$Связь");
               Class var2 = Class.forName("net.donila.friend.client.skills.MineScreen$Узел");
               boryaaddon$getA = boryaaddon$linkCls.getDeclaredMethod("a");
               boryaaddon$getB = boryaaddon$linkCls.getDeclaredMethod("b");
               boryaaddon$getId = var2.getDeclaredMethod("id");
               boryaaddon$getA.setAccessible(true);
               boryaaddon$getB.setAccessible(true);
               boryaaddon$getId.setAccessible(true);
            }

            if (boryaaddon$linkCls == null) {
               return;
            }

            var1.removeIf(var0x -> {
               try {
                  if (var0x != null && boryaaddon$linkCls.isInstance(var0x)) {
                     Object var1x = boryaaddon$getA.invoke(var0x);
                     Object var2x = boryaaddon$getB.invoke(var0x);
                     return "факел".equals(boryaaddon$getId.invoke(var1x)) && "сам".equals(boryaaddon$getId.invoke(var2x));
                  } else {
                     return false;
                  }
               } catch (Throwable var3x) {
                  return false;
               }
            });
            boryaaddon$prunedListRef = var1;
         } catch (Throwable var3) {
         }
      }
   }

   @Inject(method = "<init>(Lnet/donila/friend/client/skills/SkillsScreen;)V", at = @At("TAIL"), remap = false)
   private void boryaaddon$revealNewlyUnlockableMineNodes(CallbackInfo var1) {
      try {
         List var2 = УЗЛЫ;
         if (var2 == null || var2.isEmpty()) {
            return;
         }

         Class var3 = this.getClass();
         Class var4 = Class.forName("net.donila.friend.client.skills.MineScreen$Узел");
         Field var5 = var3.getDeclaredField("показУзлы");
         var5.setAccessible(true);
         Set var6 = (Set)var5.get(this);
         if (var6 == null) {
            return;
         }

         Method var7 = var4.getDeclaredMethod("id");
         Method var8 = var4.getDeclaredMethod("ст");
         Method var9 = var3.getDeclaredMethod("доступен", var4);
         Method var10 = var3.getDeclaredMethod("заСтенкой", int.class);
         Method var11 = var3.getDeclaredMethod("запомнитьПоказ");
         var7.setAccessible(true);
         var8.setAccessible(true);
         var9.setAccessible(true);
         var10.setAccessible(true);
         var11.setAccessible(true);
         boolean var12 = false;

         for (Object var14 : var2) {
            String var15 = (String)var7.invoke(var14);
            if (var15 != null
               && !var6.contains(var15)
               && !MineProgress.взят(var15)
               && !MineProgress.скоро(var15)
               && (!"факел".equals(var15) || MineProgress.взят("к2"))) {
               int var16 = (Integer)var8.invoke(var14);
               boolean var17 = Boolean.TRUE.equals(var10.invoke(this, var16));
               boolean var18 = Boolean.TRUE.equals(var9.invoke(null, var14));
               if (!var17 && var18) {
                  var6.add(var15);
                  var12 = true;
               }
            }
         }

         if (var12) {
            var11.invoke(this);
         }
      } catch (Throwable var19) {
      }
   }
}

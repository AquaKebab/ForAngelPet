package com.boryaaddon.mixin;

import com.boryaaddon.ai.BoryaTaczCompatHelper;
import com.boryaaddon.ai.CoreBugFixHooks;
import com.boryaaddon.ai.HumanCombatAndCreeper;
import java.lang.reflect.Method;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.skills.FightProgress;
import net.donila.friend.skills.OpenSkills;
import net.donila.friend.task.Fight;
import net.donila.friend.task.Снаряжение;
import net.minecraft.class_1263;
import net.minecraft.class_1268;
import net.minecraft.class_1308;
import net.minecraft.class_1548;
import net.minecraft.class_1603;
import net.minecraft.class_1744;
import net.minecraft.class_1753;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_2338;
import net.minecraft.class_3218;
import net.minecraft.class_3486;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Desc;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = Fight.class, remap = false)
public abstract class BoryaCombatPositionMixin {
   @Unique
   private static final Map<UUID, Long> boryaaddon$bowWindowUntil = new ConcurrentHashMap<>();
   @Unique
   private static final Map<UUID, Long> boryaaddon$shieldStartTick = new ConcurrentHashMap<>();
   @Unique
   private static final Map<UUID, Long> boryaaddon$chargeFallbackTick = new ConcurrentHashMap<>();
   @Unique
   private static Method boryaaddon$mUmeetLuk;
   @Unique
   private static Method boryaaddon$mDostatLuk;
   @Unique
   private static boolean boryaaddon$bowReflectInit;
   @Shadow(remap = false)
   private long готовВ;
   @Shadow(remap = false)
   private long натягиваетС;

   @Unique
   private static boolean boryaaddon$canUseBow(BoryaEntity var0) {
      try {
         if (!boryaaddon$bowReflectInit) {
            boryaaddon$bowReflectInit = true;
            Class<Снаряжение> var1 = Снаряжение.class;
            boryaaddon$mUmeetLuk = var1.getDeclaredMethod("умеетЛук", BoryaEntity.class);
            boryaaddon$mUmeetLuk.setAccessible(true);
            boryaaddon$mDostatLuk = var1.getDeclaredMethod("достатьЛук", BoryaEntity.class);
            boryaaddon$mDostatLuk.setAccessible(true);
         }

         if (boryaaddon$mUmeetLuk != null && Boolean.TRUE.equals(boryaaddon$mUmeetLuk.invoke(null, var0))) {
            return true;
         }
      } catch (Throwable var6) {
      }

      try {
         if (!FightProgress.взят("лук") && !OpenSkills.открыт("fight", "лук")) {
            return false;
         }

         boolean var8 = var0.method_6047().method_7909() instanceof class_1753;
         boolean var2 = var0.method_6079().method_7909() instanceof class_1744;
         class_1263 var3 = var0.bag();
         if (var3 != null) {
            for (int var4 = 0; var4 < var3.method_5439(); var4++) {
               class_1799 var5 = var3.method_5438(var4);
               if (!var5.method_7960()) {
                  if (!var8 && var5.method_7909() instanceof class_1753) {
                     var8 = true;
                  }

                  if (!var2 && var5.method_7909() instanceof class_1744) {
                     var2 = true;
                  }

                  if (var8 && var2) {
                     return true;
                  }
               }
            }
         }

         return var8 && var2;
      } catch (Throwable var7) {
         return false;
      }
   }

   @Unique
   private static void boryaaddon$equipBow(BoryaEntity var0) {
      try {
         if (var0.method_6047().method_7909() instanceof class_1753) {
            return;
         }

         if (boryaaddon$mDostatLuk != null && var0.снаряжение() != null) {
            boryaaddon$mDostatLuk.invoke(var0.снаряжение(), var0);
         }

         if (var0.method_6047().method_7909() instanceof class_1753) {
            return;
         }

         class_1263 var1 = var0.bag();
         if (var1 != null) {
            int var2 = -1;

            for (int var3 = 0; var3 < var1.method_5439(); var3++) {
               class_1799 var4 = var1.method_5438(var3);
               if (!var4.method_7960() && var4.method_7909() instanceof class_1753) {
                  var2 = var3;
                  break;
               }
            }

            if (var2 >= 0) {
               class_1799 var6 = var1.method_5438(var2).method_7972();
               class_1799 var7 = var0.method_6047().method_7972();
               var1.method_5447(var2, var7);
               var1.method_5431();
               var0.method_6122(class_1268.field_5808, var6);
            }
         }
      } catch (Throwable var5) {
      }
   }

   @Shadow(remap = false)
   private void выстрел(BoryaEntity var1, class_1308 var2, long var3) {
   }

   @Inject(method = "claims(Lnet/donila/friend/entity/BoryaEntity;)Z", at = @At("HEAD"), cancellable = true, remap = false)
   private void boryaaddon$yieldFightClaimsToTaczGun(BoryaEntity var1, CallbackInfoReturnable<Boolean> var2) {
      try {
         if (BoryaTaczCompatHelper.hasReadyGunInBagOrHand(var1)) {
            var2.setReturnValue(false);
         }
      } catch (Throwable var4) {
      }
   }

   @Inject(method = "done(Lnet/donila/friend/entity/BoryaEntity;)Z", at = @At("HEAD"), cancellable = true, remap = false)
   private void boryaaddon$yieldFightDoneToTaczGun(BoryaEntity var1, CallbackInfoReturnable<Boolean> var2) {
      try {
         if (BoryaTaczCompatHelper.hasReadyGunInBagOrHand(var1)) {
            var2.setReturnValue(true);
         }
      } catch (Throwable var4) {
      }
   }

   @Inject(
      target = @Desc(value = "возьмётся", args = {BoryaEntity.class, class_1308.class}, ret = boolean.class),
      at = @At("HEAD"),
      cancellable = true,
      remap = false
   )
   private static void boryaaddon$protectNeutralAndSafeTargets(BoryaEntity var0, class_1308 var1, CallbackInfoReturnable<Boolean> var2) {
      try {
         if (CoreBugFixHooks.isProtectedNonHostileMob(var0, var1)
            || CoreBugFixHooks.isUnsafeDimensionCombatTarget(var0, var1)
            || BoryaTaczCompatHelper.hasReadyGunInBagOrHand(var0)) {
            var2.setReturnValue(false);
         }
      } catch (Throwable var4) {
      }
   }

   @Inject(
      target = @Desc(value = "бьёт", args = {BoryaEntity.class, class_1308.class}, ret = boolean.class),
      at = @At("HEAD"),
      cancellable = true,
      remap = false
   )
   private static void boryaaddon$protectNeutralStrike(BoryaEntity var0, class_1308 var1, CallbackInfoReturnable<Boolean> var2) {
      try {
         if (CoreBugFixHooks.isProtectedNonHostileMob(var0, var1) || BoryaTaczCompatHelper.isHoldingReadyGun(var0)) {
            var2.setReturnValue(false);
         }
      } catch (Throwable var4) {
      }
   }

   @Inject(
      target = @Desc(value = "сКрипером", args = {BoryaEntity.class, class_1548.class, double.class, long.class}, ret = boolean.class),
      at = @At("HEAD"),
      cancellable = true,
      remap = false
   )
   private void boryaaddon$fleeCreeperInsteadOfShieldCamping(BoryaEntity var1, class_1548 var2, double var3, long var5, CallbackInfoReturnable<Boolean> var7) {
      try {
         if (!(var1 != null && var2 != null && var2.method_5805() && var1.method_37908() instanceof class_3218 var8)) {
            return;
         }

         boolean var12 = var2.method_7007() > 0 || var2.method_7000();
         if (!var12) {
            return;
         }

         float var10 = var2.method_7003(1.0F);
         if (var10 >= 0.85F && var3 < 4.5) {
            return;
         }

         if (var3 < 8.5) {
            HumanCombatAndCreeper.fleeFromCreeperFast(var1, var8, var2, var5);
            var7.setReturnValue(true);
         }
      } catch (Throwable var11) {
      }
   }

   @Inject(
      target = @Desc(value = "луком", args = {BoryaEntity.class, class_1308.class, double.class, long.class}, ret = boolean.class),
      at = @At("HEAD"),
      cancellable = true,
      remap = false
   )
   private void boryaaddon$fixBowVsRangedStupor(BoryaEntity var1, class_1308 var2, double var3, long var5, CallbackInfoReturnable<Boolean> var7) {
      try {
         if (var1 == null || var2 == null || !var2.method_5805() || BoryaTaczCompatHelper.hasReadyGunInBagOrHand(var1)) {
            return;
         }

         if (var2 instanceof class_1548 && var3 < 6.0) {
            return;
         }

         boolean var8 = var2 instanceof class_1603;
         boolean var9 = var3 >= (var8 ? 3.5 : 4.5) && var3 <= 24.0 && var1.method_6057(var2);
         if (!var9) {
            return;
         }

         if (!boryaaddon$canUseBow(var1)) {
            if (var8 && var3 >= 2.8) {
               UUID var17 = var1.method_5667();
               long var18 = boryaaddon$chargeFallbackTick.getOrDefault(var17, 0L);
               if (var5 >= var18 && var1.method_18798().method_37268() < 0.01) {
                  boryaaddon$chargeFallbackTick.put(var17, var5 + 8L);
                  var1.опуститьЩит();
                  var1.method_6021();
                  var1.sendTo(var2.method_24515());
                  var1.method_5942().method_6335(var2, 1.32);
               }
            }

            return;
         }

         UUID var10 = var1.method_5667();
         boolean var11 = var1.method_6115() && var1.method_6030().method_31574(class_1802.field_8255);
         long var12 = boryaaddon$bowWindowUntil.getOrDefault(var10, 0L);
         if (var8 && var11) {
            long var14 = boryaaddon$shieldStartTick.computeIfAbsent(var10, var2x -> var5);
            if (var5 - var14 >= 14L) {
               boryaaddon$shieldStartTick.remove(var10);
               boryaaddon$bowWindowUntil.put(var10, var5 + 36L);
               var12 = var5 + 36L;
            }
         } else if (!var11) {
            boryaaddon$shieldStartTick.remove(var10);
         }

         if (var5 < var12 || var3 > 16.0 || var8 && !var11) {
            boryaaddon$equipBow(var1);
            if (!(var1.method_6047().method_7909() instanceof class_1753)) {
               return;
            }

            var1.опуститьЩит();
            if (var1.getRoute() != null && !var1.getRoute().moves().isEmpty()) {
               var1.stop();
            }

            var1.method_5988().method_6226(var2, 35.0F, 35.0F);
            if (!var1.method_6115()) {
               if (var5 >= this.готовВ) {
                  var1.method_6019(class_1268.field_5808);
                  this.натягиваетС = var5;
               }
            } else if (var1.method_6030().method_7909() instanceof class_1753) {
               if (var5 - this.натягиваетС >= 16L) {
                  this.выстрел(var1, var2, var5);
                  boryaaddon$bowWindowUntil.remove(var10);
               }
            } else {
               var1.method_6021();
            }

            var7.setReturnValue(true);
         }
      } catch (Throwable var16) {
      }
   }

   @Redirect(
      target = @Desc(value = "подойти", args = {BoryaEntity.class, class_1308.class, long.class}, ret = void.class),
      at = @At(value = "INVOKE", target = "Lnet/donila/friend/entity/BoryaEntity;sendTo(Lnet/minecraft/class_2338;)Z"),
      remap = false
   )
   private boolean boryaaddon$flankOutsidePlayerSwingCone(BoryaEntity var1, class_2338 var2, BoryaEntity var3, class_1308 var4, long var5) {
      if (var1 != null && var2 != null) {
         try {
            if (BoryaTaczCompatHelper.isActivelyShootingGun(var1)) {
               return false;
            }

            class_2338 var7 = CoreBugFixHooks.computeSafeCombatFlankPos(var1, var4, var2);
            class_2338 var8 = var7 != null ? var7 : var2;
            return var8 == null
                  || !(
                     var1.method_37908() instanceof class_3218 var9
                        && (
                           CoreBugFixHooks.isOverEndVoid(var9, var8)
                              || var9.method_8316(var8).method_15767(class_3486.field_15518)
                              || var9.method_8316(var8.method_10074()).method_15767(class_3486.field_15518)
                        )
                  )
               ? var8 != null && var1.sendTo(var8)
               : false;
         } catch (Throwable var11) {
            return var1.sendTo(var2);
         }
      } else {
         return false;
      }
   }
}

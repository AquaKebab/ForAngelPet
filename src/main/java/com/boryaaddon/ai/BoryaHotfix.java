package com.boryaaddon.ai;

import java.lang.ref.Reference;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.Map.Entry;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.MinecraftServer;

public final class BoryaHotfix {
   private static final ThreadLocal<Set<LivingEntity>> IN_HIT = new ThreadLocal<>();

   private BoryaHotfix() {
   }

   static boolean canRecall(ServerPlayer var0) {
      if (var0 == null) {
         return false;
      }

      if (PortalAndDimensionHelper.isAllowedDimension(var0.level())) {
         return true;
      }

      BoryaTrail.tell(var0, "§7Здесь Боря не может остаться. Вернись в обычный мир, Незер или Энд и повтори команду.");
      return false;
   }

   static boolean registered(BoryaEntity var0) {
      return var0 != null
         && !var0.isRemoved()
         && var0.isAlive()
         && var0.level() instanceof ServerLevel var1
         && var1.getEntity(var0.getUUID()) == var0;
   }

   static boolean mayBring(ServerPlayer var0, BoryaEntity var1) {
      return canRecall(var0) && BoryaTrail.belongs(var0, var1);
   }

   static boolean canReachPlayer(ServerLevel var0, BoryaEntity var1, ServerPlayer var2) {
      return var0 == var2.level() && var1.level() == var0 && var1.distanceToSqr(var2) <= 144.0;
   }

   static boolean spawn(ServerLevel var0, BoryaEntity var1, ServerPlayer var2) {
      if (PortalAndDimensionHelper.isAllowedDimension(var0) && canReachPlayer(var0, var1, var2)) {
         var1.setPersistenceRequired();
         return var0.addFreshEntity(var1) && registered(var1);
      } else {
         return false;
      }
   }

   static boolean arrived(ServerLevel var0, ServerPlayer var1, BoryaEntity var2) {
      if (canReachPlayer(var0, var2, var1) && BoryaTrail.belongs(var1, var2)) {
         MinecraftServer var3 = var0.getServer();
         BoryaMultiplayerData var4 = BoryaMultiplayerData.get(var3);
         if (var4 == null) {
            return false;
         }

         UUID var5 = var1.getUUID();
         UUID var6 = var4.getOwnerForBorya(var2.getUUID());
         if (var6 != null && !var5.equals(var6)) {
            return false;
         }

         if (!var5.equals(BoryaMultiplayerHelper.getOwnerUuidFromTag(var2)) || !var2.getUUID().equals(BoryaTrail.boundId(var3, var5))) {
            BoryaMultiplayerHelper.bindEntityToOwner(var2, var5, var1.getScoreboardName(), var4, var4.profileCount() > 1);
         }

         var2.setPersistenceRequired();
         CoreBugFixHooks.registerLiveBorya(var2);
         return registered(var2) && var2.getUUID().equals(BoryaTrail.boundId(var3, var5));
      } else {
         return false;
      }
   }

   static boolean needsWake(BoryaEntity var0) {
      return var0.вОбмороке() || var0.обморокСохранён();
   }

   static void wake(BoryaEntity var0) {
      if (var0.погиб()) {
         var0.очнуться();
      }

      if (needsWake(var0)) {
         if (var0.meters().value("энергия") < 3.0) {
            var0.meters().set("энергия", 3.0);
         }

         var0.обморокСохранён(false);
         if (var0.вОбмороке()) {
            var0.tasks().прервать(var0, "возврат к хозяину");
         }
      }
   }

   static boolean currentOrMissing(Map<?, ?> var0, BoryaEntity var1) {
      if (var1 == null) {
         return false;
      } else if (!(var0.get(var1.getUUID()) instanceof Reference var3)) {
         return true;
      } else {
         Object var4 = var3.get();
         return var4 == null || var4 == var1;
      }
   }

   static boolean hasBoundMember(List<BoryaEntity> var0, UUID var1) {
      if (var1 == null) {
         return true;
      }

      for (BoryaEntity var3 : var0) {
         if (var1.equals(var3.getUUID()) && registered(var3)) {
            return true;
         }
      }

      return false;
   }

   static int preferBound(int var0, BoryaEntity var1, UUID var2) {
      return var2 != null && var2.equals(var1.getUUID()) ? Integer.MAX_VALUE : var0;
   }

   public static boolean validTarget(BoryaEntity var0, LivingEntity var1) {
      if (var0 != null
         && var1 != null
         && var0 != var1
         && !(var1 instanceof BoryaEntity)
         && !var0.isRemoved()
         && var0.isAlive()
         && !var0.погиб()
         && !var0.вОбмороке()
         && var0.level() instanceof ServerLevel var2
         && CombatArbiter.validStrike(var1, var0, var2)) {
         Set var4 = IN_HIT.get();
         return var4 == null || !var4.contains(var1);
      } else {
         return false;
      }
   }

   public static float baseDamage(ItemStack var0) {
      if (!var0.isEmpty() && var0.getItem() instanceof AxeItem) {
         float var1 = BoryaCombatHelper.estimateAxeDamage(var0);
         if (Float.isFinite(var1) && var1 > 0.0F) {
            return var1;
         }
      }

      return 2.0F;
   }

   public static void wearAxe(BoryaEntity var0, ItemStack var1, boolean var2) {
      if (!var2 && !var1.isEmpty() && var1.getItem() instanceof AxeItem && var0.getMainHandItem() == var1) {
         var1.hurtAndBreak(1, var0, EquipmentSlot.MAINHAND);
      }
   }

   public static boolean hit(LivingEntity var0, DamageSource var1, float var2, BoryaEntity var3, Map<UUID, BoryaEntity> var4) {
      if (Float.isFinite(var2) && !(var2 <= 0.0F) && validTarget(var3, var0)) {
         Set var5 = IN_HIT.get();
         if (var5 == null) {
            var5 = Collections.newSetFromMap(new IdentityHashMap());
            IN_HIT.set(var5);
         }

         if (!var5.add(var0)) {
            return false;
         }

         try {
            UUID var6 = var0.getUUID();
            BoryaEntity var7 = var4 == null ? null : var4.put(var6, var3);
            boolean var8 = false;

            try {
               return var0.hurtClient(var1, var2);
            } finally {
               if (!var8 && var4 != null) {
                  if (var7 == null) {
                     var4.remove(var6, var3);
                  } else {
                     var4.replace(var6, var3, var7);
                  }
               }
            }
         } finally {
            var5.remove(var0);
            if (var5.isEmpty()) {
               IN_HIT.remove();
            }
         }
      } else {
         return false;
      }
   }

   public static Map<UUID, BoryaEntity> newCreditMap() {
      return Collections.synchronizedMap(new LinkedHashMap<UUID, BoryaEntity>(128, 0.75F, true) {
         @Override
         protected boolean removeEldestEntry(Entry<UUID, BoryaEntity> var1) {
            return this.size() > 4096;
         }
      });
   }
}

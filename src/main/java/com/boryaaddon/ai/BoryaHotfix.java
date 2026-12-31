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
import net.minecraft.class_1282;
import net.minecraft.class_1304;
import net.minecraft.class_1309;
import net.minecraft.class_1743;
import net.minecraft.class_1799;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import net.minecraft.server.MinecraftServer;

public final class BoryaHotfix {
   private static final ThreadLocal<Set<class_1309>> IN_HIT = new ThreadLocal<>();

   private BoryaHotfix() {
   }

   static boolean canRecall(class_3222 var0) {
      if (var0 == null) {
         return false;
      }

      if (PortalAndDimensionHelper.isAllowedDimension(var0.method_51469())) {
         return true;
      }

      BoryaTrail.tell(var0, "§7Здесь Боря не может остаться. Вернись в обычный мир, Незер или Энд и повтори команду.");
      return false;
   }

   static boolean registered(BoryaEntity var0) {
      return var0 != null
         && !var0.method_31481()
         && var0.method_5805()
         && var0.method_37908() instanceof class_3218 var1
         && var1.method_14190(var0.method_5667()) == var0;
   }

   static boolean mayBring(class_3222 var0, BoryaEntity var1) {
      return canRecall(var0) && BoryaTrail.belongs(var0, var1);
   }

   static boolean canReachPlayer(class_3218 var0, BoryaEntity var1, class_3222 var2) {
      return var0 == var2.method_51469() && var1.method_37908() == var0 && var1.method_5858(var2) <= 144.0;
   }

   static boolean spawn(class_3218 var0, BoryaEntity var1, class_3222 var2) {
      if (PortalAndDimensionHelper.isAllowedDimension(var0) && canReachPlayer(var0, var1, var2)) {
         var1.method_5971();
         return var0.method_8649(var1) && registered(var1);
      } else {
         return false;
      }
   }

   static boolean arrived(class_3218 var0, class_3222 var1, BoryaEntity var2) {
      if (canReachPlayer(var0, var2, var1) && BoryaTrail.belongs(var1, var2)) {
         MinecraftServer var3 = var0.method_8503();
         BoryaMultiplayerData var4 = BoryaMultiplayerData.get(var3);
         if (var4 == null) {
            return false;
         }

         UUID var5 = var1.method_5667();
         UUID var6 = var4.getOwnerForBorya(var2.method_5667());
         if (var6 != null && !var5.equals(var6)) {
            return false;
         }

         if (!var5.equals(BoryaMultiplayerHelper.getOwnerUuidFromTag(var2)) || !var2.method_5667().equals(BoryaTrail.boundId(var3, var5))) {
            BoryaMultiplayerHelper.bindEntityToOwner(var2, var5, var1.method_5820(), var4, var4.profileCount() > 1);
         }

         var2.method_5971();
         CoreBugFixHooks.registerLiveBorya(var2);
         return registered(var2) && var2.method_5667().equals(BoryaTrail.boundId(var3, var5));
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
      } else if (!(var0.get(var1.method_5667()) instanceof Reference var3)) {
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
         if (var1.equals(var3.method_5667()) && registered(var3)) {
            return true;
         }
      }

      return false;
   }

   static int preferBound(int var0, BoryaEntity var1, UUID var2) {
      return var2 != null && var2.equals(var1.method_5667()) ? Integer.MAX_VALUE : var0;
   }

   public static boolean validTarget(BoryaEntity var0, class_1309 var1) {
      if (var0 != null
         && var1 != null
         && var0 != var1
         && !(var1 instanceof BoryaEntity)
         && !var0.method_31481()
         && var0.method_5805()
         && !var0.погиб()
         && !var0.вОбмороке()
         && var0.method_37908() instanceof class_3218 var2
         && CombatArbiter.validStrike(var1, var0, var2)) {
         Set var4 = IN_HIT.get();
         return var4 == null || !var4.contains(var1);
      } else {
         return false;
      }
   }

   public static float baseDamage(class_1799 var0) {
      if (!var0.method_7960() && var0.method_7909() instanceof class_1743) {
         float var1 = BoryaCombatHelper.estimateAxeDamage(var0);
         if (Float.isFinite(var1) && var1 > 0.0F) {
            return var1;
         }
      }

      return 2.0F;
   }

   public static void wearAxe(BoryaEntity var0, class_1799 var1, boolean var2) {
      if (!var2 && !var1.method_7960() && var1.method_7909() instanceof class_1743 && var0.method_6047() == var1) {
         var1.method_7970(1, var0, class_1304.field_6173);
      }
   }

   public static boolean hit(class_1309 var0, class_1282 var1, float var2, BoryaEntity var3, Map<UUID, BoryaEntity> var4) {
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
            UUID var6 = var0.method_5667();
            BoryaEntity var7 = var4 == null ? null : var4.put(var6, var3);
            boolean var8 = false;

            try {
               return var0.method_5643(var1, var2);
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

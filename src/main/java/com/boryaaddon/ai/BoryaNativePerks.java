package com.boryaaddon.ai;

import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.МешокБори;
import net.donila.friend.skills.OpenSkills;
import net.donila.friend.task.ЗапасБлоков;
import net.minecraft.class_1263;
import net.minecraft.class_1303;
import net.minecraft.class_1322;
import net.minecraft.class_1324;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_2246;
import net.minecraft.class_2248;
import net.minecraft.class_2281;
import net.minecraft.class_2338;
import net.minecraft.class_2398;
import net.minecraft.class_243;
import net.minecraft.class_2680;
import net.minecraft.class_2960;
import net.minecraft.class_3218;
import net.minecraft.class_3417;
import net.minecraft.class_3419;
import net.minecraft.class_5134;
import net.minecraft.class_1322.class_1323;

public final class BoryaNativePerks {
   public static final String AGILITY_5 = "ловк5";
   public static final String STAMINA_1 = "вын1";
   public static final String STAMINA_3 = "вын3";
   public static final String STAMINA_5 = "вын5";
   public static final String BAG_2 = "меш2";
   public static final String BAG_3 = "меш3";
   public static final String BAG_5 = "меш5";
   private static final class_2960 MOD_STAMINA_HP = class_2960.method_60655("boryaaddon", "borya_stamina_hp");
   private static final class_2960 MOD_AGILITY_SPEED = class_2960.method_60655("boryaaddon", "borya_agility_speed");

   private BoryaNativePerks() {
   }

   public static boolean has(String skillId) {
      return OpenSkills.открыт("borya", skillId);
   }

   public static void tickSecond(BoryaEntity borya, class_3218 sl, AddonBoryaState.Data st, long now) {
      double bonusHp = has("вын5") ? 24.0 : (has("вын3") ? 14.0 : (has("вын1") ? 6.0 : 0.0));
      applyModifier(borya.method_5996(class_5134.field_23716), MOD_STAMINA_HP, bonusHp, class_1323.field_6328);
      applyModifier(borya.method_5996(class_5134.field_23719), MOD_AGILITY_SPEED, 0.0, class_1323.field_6331);
      compactReserveBlockSlots(borya);
      if (has("вын1")) {
         double ene = borya.meters().value("энергия");
         if (ene < 0.96) {
            borya.meters().set("энергия", Math.min(1.0, ene + (has("вын3") ? 0.012 : 0.006)));
         }
      }

      if (has("вын3") && borya.method_6032() < borya.method_6063() && borya.field_6012 % 60 == 0) {
         double sat = borya.meters().value("сытость");
         if (sat > 0.25) {
            borya.method_6025(1.5F);
         }
      }

      if (has("меш3") && borya.field_6012 % 160 == 0) {
         class_1799 main = borya.method_6047();
         if (main.method_7963() && main.method_7919() > 0 && sl.method_8409().method_43057() < 0.35F) {
            main.method_7974(main.method_7919() - 1);
         }

         double sat = borya.meters().value("сытость");
         if (sat < 0.9) {
            borya.meters().set("сытость", Math.min(1.0, sat + 0.008));
         }
      }

      if (has("меш5") && borya.field_6012 % 200 == 0 && !borya.method_6113() && AddonBoryaState.countOccupiedSlots(borya.bag()) >= 21) {
         boolean reserveBlocksFull = borya.bag() instanceof МешокБори mb && mb.блоковВЯчейке() >= 128 && ЗапасБлоков.всего(borya) >= 128;
         class_2338 store = AddonBoryaState.findNearestStorageWithSpace(sl, borya.method_24515(), 16);
         if (store != null) {
            class_1263 cont = resolveContainer(sl, store);
            if (cont != null) {
               int moved = AddonBoryaState.depositMatchingToContainer(borya.bag(), cont, stack -> isOverflowMaterial(stack, reserveBlocksFull), 0);
               if (moved > 0) {
                  sl.method_14199(
                     class_2398.field_11214, store.method_10263() + 0.5, store.method_10264() + 0.9, store.method_10260() + 0.5, 6, 0.25, 0.2, 0.25, 0.05
                  );
               }
            }
         }
      }
   }

   private static void compactReserveBlockSlots(BoryaEntity borya) {
      if (borya.bag() instanceof МешокБори bag && bag.method_5439() > 36) {
         class_1799 s35 = bag.method_5438(35);
         class_1799 s36 = bag.method_5438(36);
         if (!s35.method_7960() && !s36.method_7960()) {
            if (class_1799.method_31577(s35, s36)) {
               int space = s35.method_7914() - s35.method_7947();
               if (space > 0) {
                  int move = Math.min(space, s36.method_7947());
                  s35.method_7933(move);
                  s36.method_7934(move);
                  if (s36.method_7960()) {
                     bag.method_5447(36, class_1799.field_8037);
                  }

                  bag.method_5431();
               }
            }
         }
      }
   }

   private static class_1263 resolveContainer(class_3218 sl, class_2338 pos) {
      class_2680 bs = sl.method_8320(pos);
      if (bs.method_26204() instanceof class_2281 cb) {
         class_1263 c = class_2281.method_17458(cb, bs, sl, pos, true);
         if (c != null) {
            return c;
         }
      }

      return sl.method_8321(pos) instanceof class_1263 cont ? cont : null;
   }

   public static void onBoryaMinedBlock(BoryaEntity borya, class_3218 sl, class_2338 pos, class_2680 minedState) {
      if (has("меш2") && borya != null && sl != null && pos != null && minedState != null) {
         class_1799 bonus = bonusDropForOre(minedState.method_26204());
         if (!bonus.method_7960()) {
            if (sl.method_8409().method_43057() < 0.4F) {
               class_1799 rem = borya.stow(bonus);
               if (!rem.method_7960()) {
                  class_2248.method_9577(sl, pos, rem);
               }

               class_1303.method_31493(sl, class_243.method_24953(pos), 2 + sl.method_8409().method_43048(3));
               sl.method_14199(class_2398.field_11211, pos.method_10263() + 0.5, pos.method_10264() + 0.5, pos.method_10260() + 0.5, 7, 0.3, 0.3, 0.3, 0.05);
               sl.method_8396(null, pos, class_3417.field_26980, class_3419.field_15245, 0.55F, 1.35F);
            }
         }
      }
   }

   private static class_1799 bonusDropForOre(class_2248 b) {
      if (b == class_2246.field_10418 || b == class_2246.field_29219) {
         return new class_1799(class_1802.field_8713);
      } else if (b == class_2246.field_10212 || b == class_2246.field_29027) {
         return new class_1799(class_1802.field_33400);
      } else if (b == class_2246.field_10571 || b == class_2246.field_29026) {
         return new class_1799(class_1802.field_33402);
      } else if (b == class_2246.field_27120 || b == class_2246.field_29221) {
         return new class_1799(class_1802.field_33401);
      } else if (b == class_2246.field_10442 || b == class_2246.field_29029) {
         return new class_1799(class_1802.field_8477);
      } else if (b == class_2246.field_10013 || b == class_2246.field_29220) {
         return new class_1799(class_1802.field_8687);
      } else if (b == class_2246.field_10090 || b == class_2246.field_29028) {
         return new class_1799(class_1802.field_8759, 2);
      } else if (b == class_2246.field_10080 || b == class_2246.field_29030) {
         return new class_1799(class_1802.field_8725, 2);
      } else if (b == class_2246.field_10213) {
         return new class_1799(class_1802.field_8155);
      } else {
         return b == class_2246.field_23077 ? new class_1799(class_1802.field_8397, 3) : class_1799.field_8037;
      }
   }

   private static boolean isOverflowMaterial(class_1799 st, boolean allowBuildingBlocks) {
      if (st.method_7960() || st.method_7963()) {
         return false;
      } else {
         return МешокБори.блок(st)
            ? allowBuildingBlocks
            : st.method_31574(class_1802.field_29025)
               || st.method_31574(class_1802.field_8110)
               || st.method_31574(class_1802.field_20407)
               || st.method_31574(class_1802.field_20401)
               || st.method_31574(class_1802.field_20394)
               || st.method_31574(class_1802.field_27021)
               || st.method_31574(class_1802.field_8328)
               || st.method_31574(class_1802.field_33401)
               || st.method_31574(class_1802.field_8511);
      }
   }

   private static void applyModifier(class_1324 inst, class_2960 id, double value, class_1323 op) {
      if (inst != null) {
         class_1322 existing = inst.method_6199(id);
         if (value <= 0.0) {
            if (existing != null) {
               inst.method_6200(id);
            }
         } else if (existing == null || !(Math.abs(existing.comp_2449() - value) < 1.0E-4)) {
            if (existing != null) {
               inst.method_6200(id);
            }

            inst.method_26837(new class_1322(id, value, op));
         }
      }
   }
}

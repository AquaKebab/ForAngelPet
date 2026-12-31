package com.boryaaddon.compat;

import com.boryaaddon.ai.AddonBoryaState;
import com.boryaaddon.skills.AddonBranch;
import com.boryaaddon.skills.AddonSkillsData;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.class_124;
import net.minecraft.class_1263;
import net.minecraft.class_2487;
import net.minecraft.class_2561;
import net.minecraft.class_2960;
import snownee.jade.api.EntityAccessor;
import snownee.jade.api.IEntityComponentProvider;
import snownee.jade.api.IServerDataProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaCommonRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.config.IPluginConfig;

public final class BoryaJadeCompat implements IWailaPlugin {
   private static final class_2960 UID = class_2960.method_60655("boryaaddon", "borya_status");

   public void register(IWailaCommonRegistration var1) {
      var1.registerEntityDataProvider(BoryaJadeCompat.BoryaServerProvider.INSTANCE, BoryaEntity.class);
   }

   public void registerClient(IWailaClientRegistration var1) {
      var1.registerEntityComponent(BoryaJadeCompat.BoryaClientProvider.INSTANCE, BoryaEntity.class);
   }

   private enum BoryaClientProvider implements IEntityComponentProvider {
      INSTANCE;

      public void appendTooltip(ITooltip var1, EntityAccessor var2, IPluginConfig var3) {
         class_2487 var4 = var2.getServerData();
         if (var4.method_10577("borya_valid")) {
            String var5;
            if (var4.method_10577("downed")) {
               var5 = "Без сил (нужна помощь)";
            } else if (var4.method_10577("fainted")) {
               var5 = "В обмороке";
            } else if (var4.method_10577("sleeping")) {
               var5 = "Спит";
            } else {
               String var6 = var4.method_10558("order");
               var5 = var6 != null && !var6.isEmpty() ? mapOrderLabel(var6) : "Свободен";
            }

            var1.add(
               class_2561.method_43470("Статус: ")
                  .method_27692(class_124.field_1080)
                  .method_10852(class_2561.method_43470(var5).method_27692(class_124.field_1065))
            );
            int var13 = (int)Math.round(var4.method_10574("food"));
            int var7 = (int)Math.round(var4.method_10574("energy"));
            int var8 = (int)Math.round(var4.method_10574("rel"));
            var1.add(class_2561.method_43470(String.format("Сытость: %d%%  Энергия: %d%%  Дружба: %d%%", var13, var7, var8)).method_27692(class_124.field_1054));
            if (var4.method_10545("bag_total")) {
               int var9 = var4.method_10550("bag_used");
               int var10 = var4.method_10550("bag_total");
               int var11 = var4.method_10550("nether_lvl");
               String var12 = String.format("Мешок: %d/%d", var9, var10) + (var11 > 0 ? String.format("  |  Ад ур. %d", var11) : "");
               var1.add(class_2561.method_43470(var12).method_27692(class_124.field_1075));
            }
         }
      }

      private static String mapOrderLabel(String var0) {
         return switch (var0) {
            case "HERD" -> "Уход за фермой";
            case "GARDEN" -> "Уход за огородом";
            case "FISH" -> "Рыбалка";
            case "CRAFT" -> "Крафт / плавка";
            case "MINE_TARGET" -> "Добыча руды";
            case "SORT_CHESTS" -> "Сортировка сундуков";
            default -> var0;
         };
      }

      public class_2960 getUid() {
         return BoryaJadeCompat.UID;
      }
   }

   private enum BoryaServerProvider implements IServerDataProvider<EntityAccessor> {
      INSTANCE;

      public void appendServerData(class_2487 var1, EntityAccessor var2) {
         if (var2.getEntity() instanceof BoryaEntity var3) {
            var1.method_10556("borya_valid", true);
            var1.method_10548("hp", var3.method_6032());
            var1.method_10548("max_hp", var3.method_6063());
            var1.method_10556("fainted", var3.вОбмороке());
            var1.method_10556("downed", var3.погиб());
            var1.method_10556("sleeping", var3.method_6113());

            try {
               var1.method_10549("food", var3.meters().value("сытость"));
               var1.method_10549("energy", var3.meters().value("энергия"));
               var1.method_10549("rel", var3.meters().value("отношения"));
            } catch (Throwable var8) {
            }

            try {
               class_1263 var11 = var3.bag();
               if (var11 != null) {
                  int var5 = 0;

                  for (int var6 = 0; var6 < var11.method_5439(); var6++) {
                     if (!var11.method_5438(var6).method_7960()) {
                        var5++;
                     }
                  }

                  var1.method_10569("bag_used", var5);
                  var1.method_10569("bag_total", var11.method_5439());
               }
            } catch (Throwable var10) {
            }

            try {
               AddonBoryaState.Data var12 = AddonBoryaState.of(var3);
               if (var12 != null && var12.activeOrder != AddonBoryaState.Order.NONE) {
                  var1.method_10582("order", var12.activeOrder.name());
               } else if (var3.tasks() != null && var3.tasks().now() != null) {
                  var1.method_10582("order", var3.tasks().now());
               }
            } catch (Throwable var9) {
            }

            try {
               AddonSkillsData var13 = AddonSkillsData.getActive();
               if (var13 != null && AddonSkillsData.isDiscovered(AddonBranch.NETHER)) {
                  var1.method_10569("nether_lvl", var13.state(AddonBranch.NETHER).level);
               }
            } catch (Throwable var7) {
            }
         }
      }

      public class_2960 getUid() {
         return BoryaJadeCompat.UID;
      }
   }
}

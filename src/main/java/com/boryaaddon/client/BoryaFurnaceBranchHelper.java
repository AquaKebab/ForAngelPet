package com.boryaaddon.client;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.resources.Identifier;
import net.minecraft.core.registries.BuiltInRegistries;

public final class BoryaFurnaceBranchHelper {
   private BoryaFurnaceBranchHelper() {
   }

   public static List<?> applyFurnaceNode(List<?> var0) {
      if (var0 != null && !var0.isEmpty()) {
         try {
            Class var1 = Class.forName("net.donila.friend.client.skills.Branches$Узел");
            Method var2 = var1.getDeclaredMethod("id");
            var2.setAccessible(true);
            boolean var3 = false;
            boolean var4 = false;

            for (Object var6 : var0) {
               if (var6 != null && var1.isInstance(var6)) {
                  String var7 = (String)var2.invoke(var6);
                  if ("добыча".equals(var7)) {
                     var3 = true;
                  } else if ("печка".equals(var7)) {
                     var4 = true;
                  }
               }
            }

            if (!var3) {
               return var0;
            }

            Class var32 = Class.forName("net.donila.friend.client.skills.Branches$Вид");
            Class var33 = Class.forName("net.donila.friend.client.skills.Branches$Знак");
            Method var34 = var1.getDeclaredMethod("ряд");
            Method var8 = var1.getDeclaredMethod("ст");
            Method var9 = var1.getDeclaredMethod("вид");
            Method var10 = var1.getDeclaredMethod("значок");
            Method var11 = var1.getDeclaredMethod("sx");
            Method var12 = var1.getDeclaredMethod("sy");
            Method var13 = var1.getDeclaredMethod("рукX");
            Method var14 = var1.getDeclaredMethod("рукY");
            Method var15 = var1.getDeclaredMethod("веер");
            Method var16 = var1.getDeclaredMethod("место");
            Method var17 = var1.getDeclaredMethod("знак");
            Method var18 = var1.getDeclaredMethod("имя");
            Method var19 = var1.getDeclaredMethod("что");

            for (Method var23 : new Method[]{var34, var8, var9, var10, var11, var12, var13, var14, var15, var16, var17, var18, var19}) {
               var23.setAccessible(true);
            }

            Constructor var35 = var1.getDeclaredConstructors()[0];
            var35.setAccessible(true);
            ArrayList var36 = new ArrayList(var0.size() + 1);
            Object var37 = null;

            for (Object var24 : var0) {
               if (var24 != null && var1.isInstance(var24)) {
                  String var25 = (String)var2.invoke(var24);
                  if ("добыча".equals(var25)) {
                     Object var26 = var35.newInstance(
                        var25,
                        var34.invoke(var24),
                        3,
                        var9.invoke(var24),
                        var10.invoke(var24),
                        var11.invoke(var24),
                        var12.invoke(var24),
                        var13.invoke(var24),
                        var14.invoke(var24),
                        var15.invoke(var24),
                        var16.invoke(var24),
                        var17.invoke(var24),
                        var18.invoke(var24),
                        var19.invoke(var24)
                     );
                     var36.add(var26);
                     if (!var4) {
                        Item var27 = (Item)BuiltInRegistries.ITEM.get(Identifier.withDefaultNamespace("furnace"));
                        Enum var28 = Enum.valueOf(var32, "МОЖНО");
                        Enum var29 = Enum.valueOf(var33, "НИЧЕГО");
                        Object var30 = var35.newInstance(
                           "печка",
                           var34.invoke(var24),
                           4,
                           var28,
                           new ItemStack(var27),
                           var11.invoke(var24),
                           var12.invoke(var24),
                           var13.invoke(var24),
                           var14.invoke(var24),
                           List.of(),
                           Boolean.TRUE,
                           var29,
                           "Печка",
                           "Умеет плавить руду и жарить еду в печке, плавильне и коптильне; делает угольные блоки, использует лаву, носит запас жареной еды и делится с тобой."
                        );
                        var36.add(var30);
                        var4 = true;
                     }
                  } else {
                     var36.add(var24);
                  }
               } else {
                  var36.add(var24);
               }
            }

            return List.copyOf(var36);
         } catch (Throwable var31) {
            return var0;
         }
      } else {
         return var0;
      }
   }
}

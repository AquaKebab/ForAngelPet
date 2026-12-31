package com.boryaaddon.mixin.client;

import com.boryaaddon.client.BoryaFurnaceBranchHelper;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(targets = "net.donila.friend.client.skills.Branches")
public final class BoryaBranchesMixin {
   @Redirect(method = "<clinit>", at = @At(value = "INVOKE", target = "Ljava/util/List;copyOf(Ljava/util/Collection;)Ljava/util/List;"), remap = false)
   private static List boryaaddon$fillPlaceholderNodes(Collection original) {
      List var16;
      try {
         Class<?> uzelCls = Class.forName("net.donila.friend.client.skills.Branches$Узел");
         Class<?> vidCls = Class.forName("net.donila.friend.client.skills.Branches$Вид");
         Class<?> znakCls = Class.forName("net.donila.friend.client.skills.Branches$Знак");
         Object vidMozhno = Enum.valueOf(vidCls, "МОЖНО");
         Object znakNichego = Enum.valueOf(znakCls, "НИЧЕГО");
         Method uId = uzelCls.getDeclaredMethod("id");
         uId.setAccessible(true);
         Constructor<?> uzelCtor = uzelCls.getDeclaredConstructor(
            String.class,
            int.class,
            int.class,
            vidCls,
            class_1799.class,
            float.class,
            float.class,
            float.class,
            float.class,
            List.class,
            boolean.class,
            znakCls,
            String.class,
            String.class
         );
         uzelCtor.setAccessible(true);
         List<Object> rebuilt = new ArrayList<>(original.size());

         for (Object node : original) {
            String id = String.valueOf(uId.invoke(node));

            Object replacement = switch (id) {
               case "?15" -> uzelCtor.newInstance(
                  "ловк5",
                  1,
                  5,
                  vidMozhno,
                  new class_1799(class_1802.field_8153),
                  -1.0F,
                  -2.0F,
                  -11.0F,
                  13.0F,
                  List.of(),
                  true,
                  znakNichego,
                  "Неуловимый кот",
                  "-60% урона от падений и\n5% шанс уклониться от моба."
               );
               case "?21" -> uzelCtor.newInstance(
                  "вын1",
                  2,
                  1,
                  vidMozhno,
                  new class_1799(class_1802.field_8463),
                  -1.0F,
                  -2.0F,
                  -11.0F,
                  13.0F,
                  List.of(),
                  true,
                  znakNichego,
                  "Крепкие лапы",
                  "+3 сердца здоровья Боре\nи медленнее тратит силы."
               );
               case "?23" -> uzelCtor.newInstance(
                  "вын3",
                  2,
                  3,
                  vidMozhno,
                  new class_1799(class_1802.field_8597),
                  -1.0F,
                  -2.0F,
                  -11.0F,
                  13.0F,
                  List.of(),
                  true,
                  znakNichego,
                  "Второе дыхание",
                  "Всего +7 сердец здоровья\nи быстрая регенерация сил."
               );
               case "?25" -> uzelCtor.newInstance(
                  "вын5",
                  2,
                  5,
                  vidMozhno,
                  new class_1799(class_1802.field_8288),
                  -1.0F,
                  -2.0F,
                  -11.0F,
                  13.0F,
                  List.of(),
                  true,
                  znakNichego,
                  "Девять жизней",
                  "Всего +12 сердец здоровья\n(максимум 44 HP)."
               );
               case "?32" -> uzelCtor.newInstance(
                  "меш2",
                  3,
                  2,
                  vidMozhno,
                  new class_1799(class_1802.field_8687),
                  -1.0F,
                  -2.0F,
                  -11.0F,
                  13.0F,
                  List.of(),
                  true,
                  znakNichego,
                  "Счастливая лапа",
                  "Удача при добыче руды:\n40% шанс на лишний дроп\nи бонус опыта."
               );
               case "?33" -> uzelCtor.newInstance(
                  "меш3",
                  3,
                  3,
                  vidMozhno,
                  new class_1799(class_1802.field_20417),
                  -1.0F,
                  -2.0F,
                  -11.0F,
                  13.0F,
                  List.of(),
                  true,
                  znakNichego,
                  "Бережливый мешок",
                  "Еда лучше насыщает Борю,\nинструменты реже ломаются."
               );
               case "?35" -> uzelCtor.newInstance(
                  "меш5",
                  3,
                  5,
                  vidMozhno,
                  new class_1799(class_1802.field_8466),
                  -1.0F,
                  -2.0F,
                  -11.0F,
                  13.0F,
                  List.of(),
                  true,
                  znakNichego,
                  "Бездонный рюкзак",
                  "При полном мешке сам носит\nлишний камень в сундук."
               );
               default -> node;
            };
            rebuilt.add(replacement);
         }

         var16 = List.copyOf(rebuilt);
      } catch (Throwable t) {
         return BoryaFurnaceBranchHelper.applyFurnaceNode(List.copyOf(original));
      }

      return BoryaFurnaceBranchHelper.applyFurnaceNode(var16);
   }
}

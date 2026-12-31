package com.boryaaddon.mixin;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import net.donila.friend.talk.Lines;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Desc;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = Lines.class, remap = false)
public abstract class LinesExtraMixin {
   @Inject(target = @Desc(value = "прочитать", args = String.class, ret = List.class), at = @At("RETURN"), cancellable = true)
   private static void boryaaddon$appendExtraLines(String var0, CallbackInfoReturnable<List<String>> var1) {
      List var2 = (List)var1.getReturnValue();
      if (var2 != null && var0 != null && !var0.isEmpty()) {
         String var3 = "assets/boryaaddon/extra_lines/" + var0 + ".md";

         try (InputStream var4 = LinesExtraMixin.class.getClassLoader().getResourceAsStream(var3)) {
            if (var4 != null) {
               List var5 = new BufferedReader(new InputStreamReader(var4, StandardCharsets.UTF_8))
                  .lines()
                  .map(String::trim)
                  .filter(var0x -> !var0x.isEmpty() && !var0x.startsWith("#"))
                  .toList();
               if (!var5.isEmpty()) {
                  ArrayList var6 = new ArrayList(var2.size() + var5.size());
                  var6.addAll(var2);
                  var6.addAll(var5);
                  var1.setReturnValue(var6);
               }
            }
         } catch (Exception var9) {
         }
      }
   }
}

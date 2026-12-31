package com.boryaaddon.client;

import com.boryaaddon.ai.CoreBugFixHooks;
import com.boryaaddon.network.BoryaPetNetwork;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.EndTick;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents.Disconnect;
import net.minecraft.client.KeyMapping;
import com.mojang.blaze3d.platform.InputConstants.Type;

public final class BoryaPhase8ClientEntry implements ClientModInitializer {
   private static KeyMapping noTeleportToggleKey;
   private static boolean branchPrereqReflectInit;
   private static Field branchPrereqFVetka;
   private static Method branchPrereqMNodes;
   private static Method branchPrereqMRow;
   private static Method branchPrereqMCol;
   private static Method branchPrereqMName;
   private static Field branchPrereqFLineT;
   private static Field branchPrereqFLineC;
   private static Constructor<?> branchPrereqLineCtor;

   public void onInitializeClient() {
      CoreBugFixHooks.disableRandomSlitPupilWeight();
      noTeleportToggleKey = KeyBindingHelper.registerKeyBinding(new KeyMapping("Запретить телепорт Бори (вкл/выкл)", Type.KEYSYM, 78, "Боря: Навыки"));
      ClientPlayNetworking.registerGlobalReceiver(
         BoryaPetNetwork.PetScenePayload.TYPE, (var0, var1) -> var1.client().execute(() -> BoryaPetClient.onScenePacket(var0))
      );
      ClientPlayNetworking.registerGlobalReceiver(
         BoryaPetNetwork.SocialScenePayload.TYPE, (var0, var1) -> var1.client().execute(() -> BoryaPetClient.onSocialScenePacket(var0))
      );
      ClientPlayNetworking.registerGlobalReceiver(
         BoryaPetNetwork.EmotePayload.TYPE, (var0, var1) -> var1.client().execute(() -> BoryaEmoteClient.onEmotePacket(var0))
      );
      ClientPlayNetworking.registerGlobalReceiver(
         BoryaPetNetwork.FurColorPayload.TYPE, (var0, var1) -> var1.client().execute(() -> BoryaEmoteClient.onFurColorPacket(var0))
      );
      ClientPlayNetworking.registerGlobalReceiver(
         BoryaPetNetwork.LockedChestsSyncPayload.TYPE, (var0, var1) -> var1.client().execute(() -> BoryaEmoteClient.onLockedChestsPacket(var0))
      );
      ClientPlayNetworking.registerGlobalReceiver(
         BoryaPetNetwork.CareOfferPayload.TYPE, (var0, var1) -> var1.client().execute(() -> BoryaPetClient.onCareOfferPacket(var0))
      );
      ClientPlayNetworking.registerGlobalReceiver(
         BoryaPetNetwork.BetaPromptPayload.TYPE, (var0, var1) -> var1.client().execute(BoryaDiaryClient::onBetaPromptPacket)
      );
      ClientPlayNetworking.registerGlobalReceiver(
         BoryaPetNetwork.DiarySyncPayload.TYPE, (var0, var1) -> var1.client().execute(() -> BoryaDiaryClient.onDiarySyncPacket(var0))
      );
      ClientPlayNetworking.registerGlobalReceiver(
         BoryaPetNetwork.OutfitSyncPayload.TYPE, (var0, var1) -> var1.client().execute(() -> BoryaWardrobeClient.onOutfitSyncPacket(var0))
      );
      ClientPlayNetworking.registerGlobalReceiver(BoryaPetNetwork.WorldSkillsSyncPayload.TYPE, (var0, var1) -> SkillMirror.receive(var0, var1));
      ClientTickEvents.END_CLIENT_TICK
         .register(
            (EndTick)var0 -> {
               BoryaPetClient.tickClient(var0);
               BoryaEmoteClient.tickClient(var0);
               BoryaDiaryClient.tickClient(var0);
               if (noTeleportToggleKey != null) {
                  while (noTeleportToggleKey.consumeClick()) {
                     if (var0 != null
                        && var0.player != null
                        && var0.level != null
                        && var0.screen == null
                        && ClientPlayNetworking.canSend(BoryaPetNetwork.ToggleNoTeleportPayload.TYPE)) {
                        ClientPlayNetworking.send(new BoryaPetNetwork.ToggleNoTeleportPayload());
                     }
                  }
               }
            }
         );
      ClientPlayConnectionEvents.DISCONNECT.register((Disconnect)(var0, var1) -> {
         BoryaPetClient.clearAll();
         BoryaEmoteClient.clearAll();
         BoryaAnimContinuityClient.clearAll();
         BoryaDiaryClient.clearAll();
         BoryaWardrobeClient.clearAll();
         BoryaCoopBranchClient.reset();
         SkillMirror.disconnect(var0, var1);
      });
   }

   private static void ensureBranchPrereqReflect() {
      if (!branchPrereqReflectInit) {
         branchPrereqReflectInit = true;

         try {
            Class var0 = Class.forName("net.donila.friend.client.skills.BranchScreen");
            Class var1 = Class.forName("net.donila.friend.client.skills.Branches$Ветка");
            Class var2 = Class.forName("net.donila.friend.client.skills.Branches$Узел");
            Class var3 = Class.forName("net.donila.friend.client.skills.FightScreen$Строка");
            branchPrereqFVetka = var0.getDeclaredField("ветка");
            branchPrereqFVetka.setAccessible(true);
            branchPrereqMNodes = var1.getDeclaredMethod("узлы");
            branchPrereqMNodes.setAccessible(true);
            branchPrereqMRow = var2.getDeclaredMethod("ряд");
            branchPrereqMRow.setAccessible(true);
            branchPrereqMCol = var2.getDeclaredMethod("ст");
            branchPrereqMCol.setAccessible(true);
            branchPrereqMName = var2.getDeclaredMethod("имя");
            branchPrereqMName.setAccessible(true);
            branchPrereqFLineT = var3.getDeclaredField("t");
            branchPrereqFLineT.setAccessible(true);
            branchPrereqFLineC = var3.getDeclaredField("c");
            branchPrereqFLineC.setAccessible(true);
            branchPrereqLineCtor = var3.getDeclaredConstructor(String.class, int.class);
            branchPrereqLineCtor.setAccessible(true);
         } catch (Throwable var4) {
            branchPrereqFVetka = null;
         }
      }
   }

   public static List<Object> fixBranchScreenSparsePrereqLines(Object var0, Object var1, List<Object> var2) {
      if (var0 != null && var1 != null && var2 != null && !var2.isEmpty()) {
         ensureBranchPrereqReflect();
         if (branchPrereqFVetka != null && branchPrereqFLineT != null && branchPrereqLineCtor != null) {
            try {
               int var3 = -1;
               int var4 = 9079434;

               for (int var5 = 0; var5 < var2.size(); var5++) {
                  Object var6 = var2.get(var5);
                  if (var6 != null && branchPrereqFLineT.get(var6) instanceof String var8 && "Сначала:".equals(var8.trim())) {
                     var3 = var5;
                     var4 = branchPrereqFLineC.getInt(var6);
                     break;
                  }
               }

               if (var3 < 0) {
                  return var2;
               }

               Object var16 = branchPrereqFVetka.get(var0);
               if (var16 == null) {
                  return var2;
               }

               List var17 = (List)branchPrereqMNodes.invoke(var16);
               if (var17 == null) {
                  return var2;
               }

               int var18 = (Integer)branchPrereqMRow.invoke(var1);
               int var19 = (Integer)branchPrereqMCol.invoke(var1);
               Object var9 = null;
               int var10 = -1;

               for (Object var12 : var17) {
                  if (var12 != null) {
                     int var13 = (Integer)branchPrereqMRow.invoke(var12);
                     int var14 = (Integer)branchPrereqMCol.invoke(var12);
                     if (var13 == var18 && var14 < var19 && var14 > var10) {
                        var10 = var14;
                        var9 = var12;
                     }
                  }
               }

               if (var9 == null) {
                  return var2;
               } else {
                  String var20 = (String)branchPrereqMName.invoke(var9);
                  if (var20 != null && !var20.isEmpty()) {
                     Object var21 = branchPrereqLineCtor.newInstance("Сначала: " + var20.toLowerCase(Locale.ROOT), var4);
                     ArrayList var22 = new ArrayList(var2);
                     var22.set(var3, var21);
                     return var22;
                  } else {
                     return var2;
                  }
               }
            } catch (Throwable var15) {
               return var2;
            }
         } else {
            return var2;
         }
      } else {
         return var2;
      }
   }
}

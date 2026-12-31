package com.boryaaddon.ai;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;
import net.donila.friend.entity.BoryaEntity;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.class_1263;
import net.minecraft.class_1268;
import net.minecraft.class_1297;
import net.minecraft.class_1299;
import net.minecraft.class_1308;
import net.minecraft.class_1309;
import net.minecraft.class_1569;
import net.minecraft.class_1657;
import net.minecraft.class_1743;
import net.minecraft.class_1799;
import net.minecraft.class_1829;
import net.minecraft.class_2338;
import net.minecraft.class_238;
import net.minecraft.class_243;
import net.minecraft.class_2960;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import net.minecraft.class_3414;
import net.minecraft.class_3417;
import net.minecraft.class_3419;
import net.minecraft.class_3486;
import net.minecraft.class_3532;
import net.minecraft.class_7923;

public final class BoryaTaczCompatHelper {
   private static final boolean TACZ_LOADED = FabricLoader.getInstance().isModLoaded("tacz");
   private static volatile boolean reflectionInitAttempted = false;
   private static volatile boolean reflectionReady = false;
   private static Method mFromLivingEntity;
   private static Method mInitialData;
   private static Method mDraw;
   private static Method mAim;
   private static Method mBolt;
   private static Method mCancelReload;
   private static Method mShoot2;
   private static Method mGetDataHolder;
   private static Method mGetCacheProperty;
   private static Method mPostChangeEvent;
   private static Field fSprintTimeS;
   private static Field fReloadStateType;
   private static Field fReloadTimestamp;
   private static Field fIsBolting;
   private static Field fCurrentGunItem;
   private static Object eNotReloading;
   private static Method mGetIGunOrNull;
   private static Method mGetCurrentAmmoCount;
   private static Method mSetCurrentAmmoCount;
   private static Method mHasBulletInBarrel;
   private static Method mSetBulletInBarrel;
   private static Method mUseInventoryAmmo;
   private static Method mUseDummyAmmo;
   private static Method mGetDummyAmmoAmount;
   private static Method mSetDummyAmmoAmount;
   private static Method mGetGunId;
   private static Method mGetFireMode;
   private static Method mGetIAmmoOrNull;
   private static Method mIsAmmoOfGun;
   private static Class<?> cIAmmoBox;
   private static Method mIsAmmoBoxOfGun;
   private static Method mGetBoxAmmoCount;
   private static Method mSetBoxAmmoCount;
   private static Method mIsBoxCreative;
   private static Method mIsBoxAllTypeCreative;
   private static Method mGetCommonGunIndex;
   private static Method mGetGunData;
   private static Method mGetAmmoCountWithAttachment;
   private static final String[] BATTLE_CRIES = new String[]{
      "Вижу монстра! Огонь на поражение!", "Лови свинец, гадина!", "Щас разнесу тебя в щепки!", "На, получай! Не подходи!", "Прикрываю! Мочу тварь!"
   };
   private static final Map<UUID, BoryaTaczCompatHelper.GunState> STATES = new ConcurrentHashMap<>();

   private BoryaTaczCompatHelper() {
   }

   public static boolean isTaczLoaded() {
      return TACZ_LOADED;
   }

   private static synchronized boolean ensureReflection() {
      if (!TACZ_LOADED) {
         return false;
      }

      if (reflectionInitAttempted) {
         return reflectionReady;
      }

      reflectionInitAttempted = true;

      try {
         Class var0 = Class.forName("com.tacz.guns.api.entity.IGunOperator");
         mFromLivingEntity = var0.getMethod("fromLivingEntity", class_1309.class);
         mInitialData = var0.getMethod("initialData");
         mDraw = var0.getMethod("draw", Supplier.class);
         mAim = var0.getMethod("aim", boolean.class);
         mBolt = var0.getMethod("bolt");
         mShoot2 = var0.getMethod("shoot", Supplier.class, Supplier.class);

         try {
            mCancelReload = var0.getMethod("cancelReload");
         } catch (Throwable var13) {
         }

         try {
            mGetDataHolder = var0.getMethod("getDataHolder");
            mGetCacheProperty = var0.getMethod("getCacheProperty");
         } catch (Throwable var12) {
         }

         try {
            Class var1 = Class.forName("com.tacz.guns.resource.modifier.AttachmentPropertyManager");
            mPostChangeEvent = var1.getMethod("postChangeEvent", class_1309.class, class_1799.class);
         } catch (Throwable var11) {
         }

         try {
            Class var15 = Class.forName("com.tacz.guns.entity.shooter.ShooterDataHolder");
            fSprintTimeS = var15.getField("sprintTimeS");
            fReloadStateType = var15.getField("reloadStateType");
            fReloadTimestamp = var15.getField("reloadTimestamp");
            fIsBolting = var15.getField("isBolting");
            fCurrentGunItem = var15.getField("currentGunItem");
            Class var2 = Class.forName("com.tacz.guns.api.entity.ReloadState$StateType");
            eNotReloading = var2.getField("NOT_RELOADING").get(null);
         } catch (Throwable var10) {
         }

         Class var16 = Class.forName("com.tacz.guns.api.item.IGun");
         mGetIGunOrNull = var16.getMethod("getIGunOrNull", class_1799.class);
         mGetCurrentAmmoCount = var16.getMethod("getCurrentAmmoCount", class_1799.class);
         mSetCurrentAmmoCount = var16.getMethod("setCurrentAmmoCount", class_1799.class, int.class);
         mHasBulletInBarrel = var16.getMethod("hasBulletInBarrel", class_1799.class);
         mSetBulletInBarrel = var16.getMethod("setBulletInBarrel", class_1799.class, boolean.class);

         try {
            mUseInventoryAmmo = var16.getMethod("useInventoryAmmo", class_1799.class);
         } catch (Throwable var9) {
         }

         mUseDummyAmmo = var16.getMethod("useDummyAmmo", class_1799.class);
         mGetDummyAmmoAmount = var16.getMethod("getDummyAmmoAmount", class_1799.class);
         mSetDummyAmmoAmount = var16.getMethod("setDummyAmmoAmount", class_1799.class, int.class);
         mGetGunId = var16.getMethod("getGunId", class_1799.class);
         mGetFireMode = var16.getMethod("getFireMode", class_1799.class);
         Class var17 = Class.forName("com.tacz.guns.api.item.IAmmo");
         mGetIAmmoOrNull = var17.getMethod("getIAmmoOrNull", class_1799.class);
         mIsAmmoOfGun = var17.getMethod("isAmmoOfGun", class_1799.class, class_1799.class);

         try {
            cIAmmoBox = Class.forName("com.tacz.guns.api.item.IAmmoBox");
            mIsAmmoBoxOfGun = cIAmmoBox.getMethod("isAmmoBoxOfGun", class_1799.class, class_1799.class);
            mGetBoxAmmoCount = cIAmmoBox.getMethod("getAmmoCount", class_1799.class);
            mSetBoxAmmoCount = cIAmmoBox.getMethod("setAmmoCount", class_1799.class, int.class);
            mIsBoxCreative = cIAmmoBox.getMethod("isCreative", class_1799.class);
            mIsBoxAllTypeCreative = cIAmmoBox.getMethod("isAllTypeCreative", class_1799.class);
         } catch (Throwable var8) {
            cIAmmoBox = null;
         }

         try {
            Class var3 = Class.forName("com.tacz.guns.api.TimelessAPI");
            mGetCommonGunIndex = var3.getMethod("getCommonGunIndex", class_2960.class);
            Class var4 = Class.forName("com.tacz.guns.resource.index.CommonGunIndex");
            mGetGunData = var4.getMethod("getGunData");
            Class var5 = Class.forName("com.tacz.guns.resource.pojo.data.gun.GunData");
            Class var6 = Class.forName("com.tacz.guns.util.AttachmentDataUtils");
            mGetAmmoCountWithAttachment = var6.getMethod("getAmmoCountWithAttachment", class_1799.class, var5);
         } catch (Throwable var7) {
         }

         reflectionReady = true;
         System.out
            .println(
               "[BoryaTaCZ] Reflection ready! invAmmo="
                  + (mUseInventoryAmmo != null)
                  + " holder="
                  + (fSprintTimeS != null)
                  + " apm="
                  + (mPostChangeEvent != null)
            );
      } catch (Throwable var14) {
         reflectionReady = false;
         System.out.println("[BoryaTaCZ] Reflection FAILED: " + var14);
         var14.printStackTrace(System.out);
      }

      return reflectionReady;
   }

   public static boolean isGun(class_1799 var0) {
      if (var0 == null || var0.method_7960() || !TACZ_LOADED) {
         return false;
      }

      if (ensureReflection()) {
         try {
            return mGetIGunOrNull.invoke(null, var0) != null;
         } catch (Throwable var2) {
         }
      }

      class_2960 var1 = class_7923.field_41178.method_10221(var0.method_7909());
      return var1 != null && "tacz".equals(var1.method_12836()) && var1.method_12832().contains("gun");
   }

   public static boolean isHeavyHipGun(class_1799 var0) {
      if (!isGun(var0)) {
         return false;
      }

      String var1 = "";
      if (ensureReflection()) {
         try {
            Object var2 = mGetIGunOrNull.invoke(null, var0);
            if (var2 != null) {
               class_2960 var3 = (class_2960)mGetGunId.invoke(var2, var0);
               if (var3 != null) {
                  var1 = var3.method_12832().toLowerCase(Locale.ROOT);
               }
            }
         } catch (Throwable var5) {
         }
      }

      if (var1.isEmpty()) {
         try {
            var1 = var0.method_7964().getString().toLowerCase(Locale.ROOT);
         } catch (Throwable var4) {
         }
      }

      return var1.contains("m134")
         || var1.contains("minigun")
         || var1.contains("миниган")
         || var1.contains("rpg")
         || var1.contains("bazooka")
         || var1.contains("m320");
   }

   public static boolean isTaczGear(class_1799 var0) {
      if (var0 == null || var0.method_7960() || !TACZ_LOADED) {
         return false;
      }

      if (isGun(var0)) {
         return true;
      }

      class_2960 var1 = class_7923.field_41178.method_10221(var0.method_7909());
      if (var1 != null && "tacz".equals(var1.method_12836())) {
         return true;
      }

      if (ensureReflection()) {
         try {
            if (mGetIAmmoOrNull.invoke(null, var0) != null) {
               return true;
            }

            if (cIAmmoBox != null && cIAmmoBox.isInstance(var0.method_7909())) {
               return true;
            }
         } catch (Throwable var3) {
         }
      }

      return false;
   }

   public static boolean isAmmoItem(class_1799 var0) {
      if (var0 != null && !var0.method_7960() && TACZ_LOADED) {
         if (ensureReflection()) {
            try {
               if (mGetIAmmoOrNull.invoke(null, var0) != null) {
                  return true;
               }

               if (cIAmmoBox != null && cIAmmoBox.isInstance(var0.method_7909())) {
                  return true;
               }
            } catch (Throwable var2) {
            }
         }

         class_2960 var1 = class_7923.field_41178.method_10221(var0.method_7909());
         return var1 != null && "tacz".equals(var1.method_12836()) && var1.method_12832().contains("ammo");
      } else {
         return false;
      }
   }

   public static boolean isHoldingReadyGun(BoryaEntity var0) {
      if (TACZ_LOADED && var0 != null && ensureReflection()) {
         class_1799 var1 = var0.method_6047();
         return isGun(var1) && hasAnyAmmoForGun(var0, var1);
      } else {
         return false;
      }
   }

   public static boolean hasReadyGunInBagOrHand(BoryaEntity var0) {
      if (TACZ_LOADED && var0 != null && ensureReflection()) {
         if (isHoldingReadyGun(var0)) {
            return true;
         }

         class_1263 var1 = var0.bag();
         if (var1 == null) {
            return false;
         }

         int var2 = var1.method_5439();

         for (int var3 = 0; var3 < var2; var3++) {
            class_1799 var4 = var1.method_5438(var3);
            if (isGun(var4) && hasAnyAmmoForGun(var0, var4)) {
               return true;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   public static boolean isActivelyShootingGun(BoryaEntity var0) {
      if (TACZ_LOADED && var0 != null) {
         BoryaTaczCompatHelper.GunState var1 = STATES.get(var0.method_5667());
         if (var1 != null && var0.method_37908() != null) {
            long var2 = var0.method_37908().method_8510();
            boolean var4 = var2 - var1.lastActiveCombatTick <= 45L;
            boolean var5 = var1.testFireRemaining > 0;
            boolean var6 = var1.reloadDoneTick > var2;
            return (var4 || var5 || var6) && (isGun(var0.method_6047()) || hasReadyGunInBagOrHand(var0));
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   public static boolean tryHandleChat(BoryaEntity var0, class_3218 var1, class_3222 var2, String var3, String[] var4) {
      if (var0 != null && var1 != null && var2 != null && var3 != null) {
         boolean var5 = (var3.contains("садис") || var3.contains("сядь") || var3.contains("залез") || var3.contains("прыгай"))
            && (
               var3.contains("танк")
                  || var3.contains("машин")
                  || var3.contains("тачк")
                  || var3.contains("вертол")
                  || var3.contains("самолет")
                  || var3.contains("техник")
                  || var3.contains("турел")
                  || var3.contains("бтр")
                  || var3.contains("ко мне")
                  || var3.contains("сюда")
            );
         if (var5) {
            if (tryBoardModdedVehicle(var0, var1, var2)) {
               AddonSpeech.speakExact(var0, "Запрыгиваю! Погнали кататься!", "радость", 9, null, var2.method_33571());
               return true;
            }

            if (var3.contains("танк") || var3.contains("вертол") || var3.contains("самолет") || var3.contains("машин") || var3.contains("техник")) {
               AddonSpeech.speakExact(var0, "Не вижу рядом свободной техники — сядь в неё сам или подведи поближе!", "вопрос", 8, null, var2.method_33571());
               return true;
            }
         }

         if (!TACZ_LOADED) {
            return false;
         }

         boolean var6 = containsAny(var3, "пушк", "автомат", "пистолет", "винтовк", "дробовик", "снайперк", "ствол", "ружь", "калаш", "глок", "оружи", "tacz");
         boolean var7 = containsAny(var3, "возьми", "достан", "экипир", "в руку", "в лапу", "надевай", "бери");
         if (var6 && var7 && !var3.contains("убери") && !var3.contains("спряч")) {
            if (isGun(var0.method_6047())) {
               ensureDrawn(var0, var0.method_6047(), var1.method_8510());
               AddonSpeech.speakExact(var0, "Уже держу ствол наготове! Покажи цель!", "радость", 9, null, var2.method_33571());
               return true;
            } else if (equipBestGunFromBag(var0, var1)) {
               AddonSpeech.speakExact(var0, "Ого, достал пушку! Теперь мобам точно не поздоровится!", "радость", 9, null, var2.method_33571());
               return true;
            } else {
               AddonSpeech.speakExact(var0, "У меня в мешке нет пушки — кинь мне или положи в мешок!", "вопрос", 8, null, var2.method_33571());
               return true;
            }
         } else if ((var3.contains("перезаряд") || var3.contains("заряди")) && isGun(var0.method_6047())) {
            class_1799 var12 = var0.method_6047();
            if (canReloadGun(var0, var1, var12)) {
               BoryaTaczCompatHelper.GunState var13 = STATES.computeIfAbsent(var0.method_5667(), var0x -> new BoryaTaczCompatHelper.GunState());
               ensureDrawn(var0, var12, var1.method_8510());
               startReloadSequence(var0, var1, var13, var1.method_8510(), true);
            } else {
               AddonSpeech.speakExact(var0, "В мешке нет подходящих патронов для этого ствола!", "ворчит", 13, null, var2.method_33571());
            }

            return true;
         } else if (containsAny(var3, "стреляй", "огонь", "постреляй", "пали", "открой огонь")) {
            class_1799 var8 = var0.method_6047();
            if (!isGun(var8)) {
               if (!equipBestGunFromBag(var0, var1)) {
                  AddonSpeech.speakExact(var0, "У меня нет пушки в мешке — дай мне ствол!", "вопрос", 8, null, var2.method_33571());
                  return true;
               }

               var8 = var0.method_6047();
            }

            BoryaTaczCompatHelper.GunState var9 = STATES.computeIfAbsent(var0.method_5667(), var0x -> new BoryaTaczCompatHelper.GunState());
            ensureDrawn(var0, var8, var1.method_8510());
            if (getMagAndBarrelAmmo(var8) <= 0) {
               if (!canReloadGun(var0, var1, var8)) {
                  AddonSpeech.speakExact(var0, "Магазин пустой, дай патроны в мешок!", "ворчит", 13, null, var2.method_33571());
                  return true;
               }

               startReloadSequence(var0, var1, var9, var1.method_8510(), true);
            }

            class_1308 var10 = resolveCombatTarget(var0, var1);
            if (var10 != null) {
               var0.method_5980(var10);
               AddonSpeech.speakExact(var0, "Открываю огонь по цели!", "злой", 11, null, var10.method_33571());
            } else {
               class_243 var11 = var2.method_5720().method_1029();
               var9.testFireAimPoint = var2.method_33571().method_1019(var11.method_1021(22.0));
               var9.testFireRemaining = isHeavyHipGun(var8) ? 10 : 6;
               AddonSpeech.speakExact(var0, "Огонь! Даю очередь!", "радость", 9, null, var9.testFireAimPoint);
            }

            return true;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   public static boolean tryBoardModdedVehicle(BoryaEntity var0, class_3218 var1, class_3222 var2) {
      if (var0 != null && var1 != null && var2 != null) {
         class_1297 var3 = var2.method_5854();
         if (var3 != null && var3 != var0 && !(var3 instanceof class_1657)) {
            if (var0.method_5854() == var3) {
               return true;
            }

            var0.stop();
            var0.method_5942().method_6340();
            if (var0.method_5873(var3, false)) {
               return true;
            }
         }

         class_238 var4 = var0.method_5829().method_1014(10.0);
         List var5 = var1.method_8333(
            var0,
            var4,
            var0x -> var0x != null
               && var0x.method_5805()
               && !(var0x instanceof class_1309)
               && var0x.method_5864() != class_1299.field_6052
               && var0x.method_17681() >= 0.9F
         );
         class_1297 var6 = null;
         double var7 = Double.MAX_VALUE;

         for (class_1297 var10 : var5) {
            class_2960 var11 = class_7923.field_41177.method_10221(var10.method_5864());
            if (var11 != null && !"minecraft".equals(var11.method_12836())) {
               double var12 = var10.method_5858(var2);
               if (var12 < var7) {
                  var7 = var12;
                  var6 = var10;
               }
            }
         }

         if (var6 != null) {
            var0.stop();
            var0.method_5942().method_6340();
            return var0.method_5873(var6, false);
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   public static void tickTaczCombat(BoryaEntity var0, class_3218 var1) {
      if (TACZ_LOADED && var0 != null && var1 != null && ensureReflection()) {
         try {
            tickTaczCombatInternal(var0, var1);
         } catch (Throwable var6) {
            BoryaTaczCompatHelper.GunState var3 = STATES.computeIfAbsent(var0.method_5667(), var0x -> new BoryaTaczCompatHelper.GunState());
            long var4 = var1.method_8510();
            if (var4 - var3.lastDiagLogTick >= 100L) {
               var3.lastDiagLogTick = var4;
               System.out.println("[BoryaTaCZ] tickTaczCombat exception: " + var6);
            }
         }
      }
   }

   private static void tickTaczCombatInternal(BoryaEntity var0, class_3218 var1) {
      if (var0.method_5805()
         && !var0.погиб()
         && !var0.вОбмороке()
         && !var0.method_6113()
         && !ElytraFlightHelper.isFlying(var0)
         && !BoryaPetHelper.isAnyPetSessionActive(var0)
         && !BoryaFriendAnimHelper.isActive(var0)
         && !BoryaCareOfferHelper.isActive(var0)) {
         long var2 = var1.method_8510();
         BoryaTaczCompatHelper.GunState var4 = STATES.computeIfAbsent(var0.method_5667(), var0x -> new BoryaTaczCompatHelper.GunState());
         class_1799 var5 = var0.method_6047();
         boolean var6 = isGun(var5);
         if (!var6) {
            if (var0.method_5968() == null && (var0.field_6012 + var0.method_5628()) % 4 != 0) {
               return;
            }

            if (!hasReadyGunInBagOrHand(var0)) {
               return;
            }
         } else {
            ensureDrawn(var0, var5, var2);
         }

         if (var6 && var4.reloadDoneTick > 0L) {
            if (var2 < var4.reloadDoneTick) {
               if (!var4.reloadMidClickPlayed && var2 >= var4.reloadDoneTick - 14L) {
                  var4.reloadMidClickPlayed = true;
                  var1.method_8396(null, var0.method_24515(), class_3417.field_14611, class_3419.field_15254, 0.55F, 1.65F);
               }

               class_1308 var32 = resolveCombatTarget(var0, var1);
               if (var32 != null) {
                  faceTarget(var0, var32);
                  maintainTacticalDistance(var0, var1, var32, var4, var2, true);
               }

               return;
            }

            var4.reloadDoneTick = 0L;
            var4.reloadMidClickPlayed = false;
            int var7 = reloadGunFromBagNow(var0, var1, var5);
            if (var7 <= 0 && resolveCombatTarget(var0, var1) != null) {
               handleOutOfAmmoFallback(var0, var1, var4, var2);
               return;
            }
         }

         if (var6 && var4.testFireRemaining > 0 && var4.testFireAimPoint != null) {
            ensureDrawn(var0, var5, var2);
            if (getMagAndBarrelAmmo(var5) <= 0) {
               if (canReloadGun(var0, var1, var5)) {
                  startReloadSequence(var0, var1, var4, var2, false);
               } else {
                  var4.testFireRemaining = 0;
                  var4.testFireAimPoint = null;
                  AddonSpeech.speakExact(var0, "Патроны кончились!", "ворчит", 13, null, var0.method_33571());
               }
            } else {
               if (var2 >= var4.drawReadyTick && var2 >= var4.nextShotTick) {
                  class_243 var31 = var4.testFireAimPoint.method_1020(var0.method_33571());
                  double var36 = Math.sqrt(var31.field_1352 * var31.field_1352 + var31.field_1350 * var31.field_1350);
                  float var39 = (float)(class_3532.method_15349(var31.field_1350, var31.field_1352) * (180.0 / Math.PI))
                     - 90.0F
                     + (var1.method_8409().method_43057() - 0.5F) * 2.0F;
                  float var11 = (float)(-(class_3532.method_15349(var31.field_1351, Math.max(0.01, var36)) * (180.0 / Math.PI)))
                     + (var1.method_8409().method_43057() - 0.5F) * 1.5F;
                  var0.method_5728(false);
                  var0.method_36456(var39);
                  var0.field_6241 = var39;
                  var0.field_6283 = var39;
                  var0.method_36457(var11);

                  try {
                     Object var41 = mFromLivingEntity.invoke(null, var0);
                     if (var41 != null) {
                        prepareOperatorForShot(var0, var5, var41);
                        Object var43 = mShoot2.invoke(var41, (Supplier<Float>)() -> var11, (Supplier<Float>)() -> var39);
                        String var45 = var43 != null ? var43.toString() : "";
                        if ("SUCCESS".equals(var45)) {
                           var0.method_6104(class_1268.field_5808);
                           var4.testFireRemaining--;
                           var4.nextShotTick = var2 + (isHeavyHipGun(var5) ? 1L : 3L);
                        } else if ("NEED_BOLT".equals(var45)) {
                           mBolt.invoke(var41);
                           var4.nextShotTick = var2 + 8L;
                        } else if ("NO_AMMO".equals(var45)) {
                           if (canReloadGun(var0, var1, var5)) {
                              startReloadSequence(var0, var1, var4, var2, false);
                           } else {
                              var4.testFireRemaining = 0;
                           }
                        } else if ("NOT_DRAW".equals(var45)) {
                           var4.lastDrawnRef = class_1799.field_8037;
                           ensureDrawn(var0, var5, var2);
                        } else if ("IS_SPRINTING".equals(var45) || "IS_RELOADING".equals(var45)) {
                           clearBlockingOperatorStates(var0, var41);
                           var4.nextShotTick = var2 + 1L;
                        } else if (!"IS_DRAWING".equals(var45) && !"COOL_DOWN".equals(var45) && !"IS_BOLTING".equals(var45)) {
                           logUnexpectedShootResult(var4, var2, var45, var5);
                           var4.nextShotTick = var2 + 3L;
                        } else {
                           var4.nextShotTick = var2 + 1L;
                        }
                     }
                  } catch (Throwable var29) {
                     logUnexpectedShootResult(var4, var2, "EXC:" + var29, var5);
                     var4.testFireRemaining = 0;
                  }

                  if (var4.testFireRemaining <= 0) {
                     var4.testFireAimPoint = null;
                  }
               }
            }
         } else {
            class_1308 var30 = resolveCombatTarget(var0, var1);
            if (var30 == null) {
               if (var4.aiming) {
                  setAiming(var0, false);
               }

               if (var6 && var4.reloadDoneTick <= 0L && canReloadGun(var0, var1, var5)) {
                  int var35 = getMagAndBarrelAmmo(var5);
                  int var37 = getEffectiveMagCapacity(var5);
                  boolean var38 = var35 <= 0
                     || var35 < Math.max(1, var37 / 2) && var2 - var4.lastActiveCombatTick > 60L && var2 - var4.lastActiveCombatTick < 200L;
                  if (var38) {
                     ensureDrawn(var0, var5, var2);
                     startReloadSequence(var0, var1, var4, var2, false);
                  }
               }
            } else {
               if (!var6) {
                  if (!equipBestGunFromBag(var0, var1)) {
                     return;
                  }

                  var5 = var0.method_6047();
                  if (!isGun(var5)) {
                     return;
                  }
               }

               ensureDrawn(var0, var5, var2);
               var4.lastActiveCombatTick = var2;
               var0.method_5980(var30);
               var0.method_5728(false);
               if (var0.tasks() != null && var0.tasks().current() != null) {
                  String var8 = var0.tasks().current().name();
                  if ("nothing to do".equals(var8) || "враг атакует".equals(var8) || "дерётся".equals(var8)) {
                     var0.stop();
                  }
               }

               if (!var30.method_5667().equals(var4.lastBattleCryTarget) && var2 - var4.lastBattleCryTick >= 200L) {
                  var4.lastBattleCryTarget = var30.method_5667();
                  var4.lastBattleCryTick = var2;
                  String var33 = BATTLE_CRIES[var1.method_8409().method_43048(BATTLE_CRIES.length)];
                  AddonSpeech.speakExact(var0, var33, "злой", 11, null, var30.method_33571());
                  System.out
                     .println(
                        "[BoryaTaCZ] Engaging "
                           + var30.method_5864()
                           + " dist="
                           + String.format(Locale.ROOT, "%.1f", Math.sqrt(var0.method_5858(var30)))
                           + " mag="
                           + getMagAndBarrelAmmo(var5)
                           + " invFed="
                           + isInventoryAmmoGun(var5)
                     );
               }

               int var34 = getMagAndBarrelAmmo(var5);
               if (var34 > 0) {
                  faceTarget(var0, var30);
                  boolean var9 = var0.method_6057(var30);
                  double var10 = var0.method_5858(var30);
                  maintainTacticalDistance(var0, var1, var30, var4, var2, !var9);
                  if (var2 >= var4.drawReadyTick && var9 && !(var10 > 1600.0)) {
                     setAiming(var0, true);
                     if (var2 >= var4.nextShotTick && var2 >= var4.burstPauseUntilTick) {
                        if (isAllyInLineOfFire(var0, var1, var30)) {
                           class_243 var40 = var30.method_19538().method_1020(var0.method_19538());
                           class_243 var42 = new class_243(-var40.field_1350, 0.0, var40.field_1352).method_1029().method_1021(var4.strafeSign * 2.8);
                           class_2338 var44 = class_2338.method_49637(
                              var0.method_23317() + var42.field_1352, var0.method_23318(), var0.method_23321() + var42.field_1350
                           );
                           if (!CoreBugFixHooks.isOverEndVoid(var1, var44)) {
                              var0.method_5942().method_6337(var44.method_10263() + 0.5, var44.method_10264(), var44.method_10260() + 0.5, 1.22);
                           }
                        } else {
                           class_243 var12 = var0.method_33571();
                           class_243 var13 = new class_243(
                              var30.method_23317() + var30.method_18798().field_1352 * 1.8,
                              var30.method_23318() + var30.method_17682() * 0.68,
                              var30.method_23321() + var30.method_18798().field_1350 * 1.8
                           );
                           class_243 var14 = var13.method_1020(var12);
                           double var15 = Math.sqrt(var14.field_1352 * var14.field_1352 + var14.field_1350 * var14.field_1350);
                           float var17 = (var1.method_8409().method_43057() - 0.5F) * 1.4F;
                           float var18 = (var1.method_8409().method_43057() - 0.5F) * 1.1F;
                           float var19 = (float)(class_3532.method_15349(var14.field_1350, var14.field_1352) * (180.0 / Math.PI)) - 90.0F + var17;
                           float var20 = (float)(-(class_3532.method_15349(var14.field_1351, Math.max(0.01, var15)) * (180.0 / Math.PI))) + var18;
                           var0.method_36456(var19);
                           var0.field_6241 = var19;
                           var0.field_6283 = var19;
                           var0.method_36457(var20);

                           try {
                              Object var21 = mFromLivingEntity.invoke(null, var0);
                              if (var21 == null) {
                                 return;
                              }

                              prepareOperatorForShot(var0, var5, var21);
                              Object var22 = mShoot2.invoke(var21, (Supplier<Float>)() -> var20, (Supplier<Float>)() -> var19);
                              String var23 = var22 != null ? var22.toString() : "UNKNOWN_FAIL";
                              switch (var23) {
                                 case "SUCCESS":
                                    var0.method_6104(class_1268.field_5808);
                                    boolean var26 = isHeavyHipGun(var5);
                                    String var27 = getFireModeName(var5);
                                    if (var26) {
                                       var4.nextShotTick = var2 + 1L;
                                    } else if ("AUTO".equals(var27)) {
                                       var4.nextShotTick = var2 + 2L;
                                       var4.burstCount++;
                                       if (var4.burstCount >= 8) {
                                          var4.burstCount = 0;
                                          var4.burstPauseUntilTick = var2 + 4L;
                                       }
                                    } else if ("BURST".equals(var27)) {
                                       var4.nextShotTick = var2 + 2L;
                                       var4.burstCount++;
                                       if (var4.burstCount >= 3) {
                                          var4.burstCount = 0;
                                          var4.burstPauseUntilTick = var2 + 5L;
                                       }
                                    } else {
                                       var4.nextShotTick = var2 + 6L;
                                    }
                                    break;
                                 case "NOT_DRAW":
                                    var4.lastDrawnRef = class_1799.field_8037;
                                    ensureDrawn(var0, var5, var2);
                                    break;
                                 case "NEED_BOLT":
                                    mBolt.invoke(var21);
                                    var4.nextShotTick = var2 + 8L;
                                    break;
                                 case "NO_AMMO":
                                    if (canReloadGun(var0, var1, var5)) {
                                       startReloadSequence(var0, var1, var4, var2, false);
                                    } else {
                                       handleOutOfAmmoFallback(var0, var1, var4, var2);
                                    }
                                    break;
                                 case "OVERHEATED":
                                    var4.nextShotTick = var2 + 16L;
                                    break;
                                 case "IS_SPRINTING":
                                 case "IS_RELOADING":
                                    clearBlockingOperatorStates(var0, var21);
                                    var4.nextShotTick = var2 + 1L;
                                    break;
                                 case "IS_DRAWING":
                                 case "IS_BOLTING":
                                 case "COOL_DOWN":
                                    var4.nextShotTick = var2 + 1L;
                                    break;
                                 default:
                                    logUnexpectedShootResult(var4, var2, var23, var5);
                                    var4.nextShotTick = var2 + 4L;
                              }
                           } catch (Throwable var28) {
                              logUnexpectedShootResult(var4, var2, "EXC:" + var28, var5);
                              var4.nextShotTick = var2 + 6L;
                           }
                        }
                     }
                  } else {
                     setAiming(var0, false);
                  }
               } else if (canReloadGun(var0, var1, var5)) {
                  startReloadSequence(var0, var1, var4, var2, false);
               } else {
                  handleOutOfAmmoFallback(var0, var1, var4, var2);
               }
            }
         }
      } else {
         setAiming(var0, false);
      }
   }

   private static void prepareOperatorForShot(BoryaEntity var0, class_1799 var1, Object var2) {
      var0.method_5728(false);

      try {
         if (mGetCacheProperty != null && mPostChangeEvent != null && mGetCacheProperty.invoke(var2) == null) {
            mPostChangeEvent.invoke(null, var0, var1);
         }

         if (mGetDataHolder != null) {
            Object var3 = mGetDataHolder.invoke(var2);
            if (var3 != null) {
               if (fSprintTimeS != null) {
                  fSprintTimeS.setFloat(var3, 0.0F);
               }

               if (fReloadStateType != null && eNotReloading != null && fReloadStateType.get(var3) != eNotReloading) {
                  fReloadStateType.set(var3, eNotReloading);
                  if (fReloadTimestamp != null) {
                     fReloadTimestamp.setLong(var3, -1L);
                  }

                  if (mCancelReload != null) {
                     mCancelReload.invoke(var2);
                  }
               }

               if (fCurrentGunItem != null && fCurrentGunItem.get(var3) == null) {
                  mDraw.invoke(var2, var0::method_6047);
               }
            }
         }
      } catch (Throwable var4) {
      }
   }

   private static void clearBlockingOperatorStates(BoryaEntity var0, Object var1) {
      var0.method_5728(false);

      try {
         if (mCancelReload != null) {
            mCancelReload.invoke(var1);
         }

         if (mGetDataHolder != null) {
            Object var2 = mGetDataHolder.invoke(var1);
            if (var2 != null) {
               if (fSprintTimeS != null) {
                  fSprintTimeS.setFloat(var2, 0.0F);
               }

               if (fReloadStateType != null && eNotReloading != null) {
                  fReloadStateType.set(var2, eNotReloading);
               }

               if (fReloadTimestamp != null) {
                  fReloadTimestamp.setLong(var2, -1L);
               }

               if (fIsBolting != null) {
                  fIsBolting.setBoolean(var2, false);
               }
            }
         }
      } catch (Throwable var3) {
      }
   }

   private static void logUnexpectedShootResult(BoryaTaczCompatHelper.GunState var0, long var1, String var3, class_1799 var4) {
      if (var1 - var0.lastDiagLogTick >= 100L) {
         var0.lastDiagLogTick = var1;
         System.out
            .println(
               "[BoryaTaCZ] shoot result=" + var3 + " gun=" + var4.method_7909() + " mag=" + getMagAndBarrelAmmo(var4) + " invAmmo=" + isInventoryAmmoGun(var4)
            );
      }
   }

   private static void ensureDrawn(BoryaEntity var0, class_1799 var1, long var2) {
      if (ensureReflection() && var0 != null && isGun(var1)) {
         BoryaTaczCompatHelper.GunState var4 = STATES.computeIfAbsent(var0.method_5667(), var0x -> new BoryaTaczCompatHelper.GunState());
         if (var4.lastDrawnRef != var1) {
            try {
               Object var5 = mFromLivingEntity.invoke(null, var0);
               if (var5 == null) {
                  return;
               }

               mInitialData.invoke(var5);
               mDraw.invoke(var5, var0::method_6047);
               if (mPostChangeEvent != null) {
                  mPostChangeEvent.invoke(null, var0, var1);
               }

               var4.lastDrawnRef = var1;
               var4.drawReadyTick = var2 + 8L;
               var4.burstCount = 0;
            } catch (Throwable var6) {
            }
         }
      }
   }

   private static void setAiming(BoryaEntity var0, boolean var1) {
      if (ensureReflection() && var0 != null) {
         BoryaTaczCompatHelper.GunState var2 = STATES.get(var0.method_5667());
         if (var2 == null || var2.aiming != var1) {
            try {
               Object var3 = mFromLivingEntity.invoke(null, var0);
               if (var3 != null) {
                  mAim.invoke(var3, var1);
               }

               if (var2 != null) {
                  var2.aiming = var1;
               }
            } catch (Throwable var4) {
            }
         }
      }
   }

   private static void startReloadSequence(BoryaEntity var0, class_3218 var1, BoryaTaczCompatHelper.GunState var2, long var3, boolean var5) {
      setAiming(var0, false);
      var2.reloadDoneTick = var3 + 26L;
      var2.reloadMidClickPlayed = false;
      var2.burstCount = 0;
      BoryaReactionAnimHelper.playEmote(var0, var1, 27, 26);

      try {
         Object var6 = mFromLivingEntity.invoke(null, var0);
         if (var6 != null) {
            clearBlockingOperatorStates(var0, var6);
         }
      } catch (Throwable var7) {
      }

      var1.method_8396(null, var0.method_24515(), class_3417.field_15082, class_3419.field_15254, 0.55F, 1.45F);
      if (var5 || var3 - var2.lastReloadSpeakTick >= 240L) {
         var2.lastReloadSpeakTick = var3;
         AddonSpeech.speakExact(var0, "Перезаряжаюсь!", "испуг", 10, null, var0.method_33571());
      }
   }

   private static void handleOutOfAmmoFallback(BoryaEntity var0, class_3218 var1, BoryaTaczCompatHelper.GunState var2, long var3) {
      setAiming(var0, false);
      var2.reloadDoneTick = 0L;
      if (var3 - var2.lastNoAmmoSpeakTick >= 600L) {
         var2.lastNoAmmoSpeakTick = var3;
         AddonSpeech.speakExact(var0, "Патроны кончились! Перехожу в ближний бой!", "ворчит", 13, null, var0.method_33571());
      }

      class_1263 var5 = var0.bag();
      class_1799 var6 = var0.method_6047();
      if (var5 != null && isGun(var6)) {
         int var7 = -1;
         int var8 = -1;
         int var9 = var5.method_5439();

         for (int var10 = 0; var10 < var9; var10++) {
            class_1799 var11 = var5.method_5438(var10);
            if (var11.method_7960() && var8 < 0) {
               var8 = var10;
            } else if (var7 < 0 && (var11.method_7909() instanceof class_1829 || var11.method_7909() instanceof class_1743)) {
               var7 = var10;
            }
         }

         if (var7 >= 0) {
            class_1799 var12 = var5.method_5438(var7).method_7972();
            var5.method_5447(var7, var6.method_7972());
            var0.method_6122(class_1268.field_5808, var12);
            var2.lastDrawnRef = class_1799.field_8037;
         } else if (var8 >= 0) {
            var5.method_5447(var8, var6.method_7972());
            var0.method_6122(class_1268.field_5808, class_1799.field_8037);
            var2.lastDrawnRef = class_1799.field_8037;
         }
      }
   }

   private static class_1308 resolveCombatTarget(BoryaEntity var0, class_3218 var1) {
      if (var0.method_6065() instanceof class_1308 var3 && isValidGunTarget(var0, var3) && var0.method_5858(var3) <= 1296.0) {
         return var3;
      } else {
         class_1309 var18 = var0.method_5968();
         if (var18 instanceof class_1308 var4 && isValidGunTarget(var0, var4)) {
            return var4;
         } else {
            if (var18 != null && (!(var18 instanceof class_1308) || !isValidGunTarget(var0, (class_1308)var18))) {
               var0.method_5980(null);
            }

            if ((var0.field_6012 + var0.method_5628()) % 2 != 0) {
               return null;
            }

            class_238 var19 = var0.method_5829().method_1009(36.0, 14.0, 36.0);
            List var5 = var1.method_8390(class_1308.class, var19, var1x -> isValidGunTarget(var0, var1x));
            class_1308 var6 = null;
            double var7 = Double.MAX_VALUE;
            class_1308 var9 = null;
            double var10 = Double.MAX_VALUE;

            for (class_1308 var13 : var5) {
               double var14 = var0.method_5858(var13);
               double var16 = var14;
               if (var13.method_5968() instanceof class_1657 || var13.method_5968() == var0) {
                  var16 *= 0.55;
               }

               if (var0.method_6057(var13)) {
                  if (var16 < var7) {
                     var7 = var16;
                     var6 = var13;
                  }
               } else if (var14 <= 576.0 && var16 < var10) {
                  var10 = var16;
                  var9 = var13;
               }
            }

            return var6 != null ? var6 : var9;
         }
      }
   }

   private static boolean isValidGunTarget(BoryaEntity var0, class_1308 var1) {
      if (var1 == null || !var1.method_5805() || var1 == var0 || var1 instanceof BoryaEntity) {
         return false;
      } else if (!(var1 instanceof class_1569)) {
         return false;
      } else {
         return CoreBugFixHooks.isProtectedNonHostileMob(var0, var1) ? false : !(var0.method_5858(var1) > 1600.0);
      }
   }

   private static void faceTarget(BoryaEntity var0, class_1308 var1) {
      var0.method_5988().method_6230(var1.method_23317(), var1.method_23318() + var1.method_17682() * 0.68, var1.method_23321(), 70.0F, 70.0F);
   }

   private static void maintainTacticalDistance(
      BoryaEntity var0, class_3218 var1, class_1308 var2, BoryaTaczCompatHelper.GunState var3, long var4, boolean var6
   ) {
      if (!var0.method_5765()) {
         double var7 = var0.method_5858(var2);
         if (var4 >= var3.nextStrafeFlipTick) {
            var3.strafeSign = var1.method_8409().method_43056() ? 1 : -1;
            var3.nextStrafeFlipTick = var4 + 24L + var1.method_8409().method_43048(24);
         }

         if (var6 || var7 > 324.0) {
            var0.method_5942().method_6335(var2, 1.22);
         } else if (var7 < 30.25) {
            class_243 var9 = var0.method_19538().method_1020(var2.method_19538());
            double var10 = Math.sqrt(var9.field_1352 * var9.field_1352 + var9.field_1350 * var9.field_1350);
            if (var10 > 0.05) {
               double var12 = var9.field_1352 / var10;
               double var14 = var9.field_1350 / var10;
               double var16 = var0.method_23317() + var12 * 4.5 - var14 * var3.strafeSign * 2.5;
               double var18 = var0.method_23321() + var14 * 4.5 + var12 * var3.strafeSign * 2.5;
               class_2338 var20 = class_2338.method_49637(var16, var0.method_23318(), var18);
               if (!CoreBugFixHooks.isOverEndVoid(var1, var20) && !var1.method_8316(var20.method_10074()).method_15767(class_3486.field_15518)) {
                  var0.method_5942().method_6337(var16, var0.method_23318(), var18, 1.2);
               }
            }
         } else if (var0.field_6012 % 12 == 0) {
            class_243 var21 = var2.method_19538().method_1020(var0.method_19538());
            double var22 = Math.sqrt(var21.field_1352 * var21.field_1352 + var21.field_1350 * var21.field_1350);
            if (var22 > 0.5) {
               double var23 = -var21.field_1350 / var22 * var3.strafeSign * 3.0;
               double var24 = var21.field_1352 / var22 * var3.strafeSign * 3.0;
               double var25 = var0.method_23317() + var23;
               double var26 = var0.method_23321() + var24;
               class_2338 var27 = class_2338.method_49637(var25, var0.method_23318(), var26);
               if (!CoreBugFixHooks.isOverEndVoid(var1, var27) && !var1.method_8316(var27.method_10074()).method_15767(class_3486.field_15518)) {
                  var0.method_5942().method_6337(var25, var0.method_23318(), var26, 1.08);
               }
            }
         }
      }
   }

   private static boolean isAllyInLineOfFire(BoryaEntity var0, class_3218 var1, class_1308 var2) {
      class_243 var3 = var0.method_33571();
      class_243 var4 = var2.method_33571();
      class_243 var5 = var4.method_1020(var3);
      double var6 = var5.method_1027();
      if (var6 < 1.0) {
         return false;
      }

      class_238 var8 = new class_238(var3, var4).method_1014(1.5);

      for (class_1309 var11 : var1.method_8390(
         class_1309.class,
         var8,
         var1x -> var1x != null && var1x.method_5805() && var1x != var0 && (var1x instanceof class_1657 || var1x instanceof BoryaEntity)
      )) {
         class_243 var12 = var11.method_33571().method_1020(var3);
         double var13 = class_3532.method_15350(var12.method_1026(var5) / var6, 0.0, 1.0);
         if (!(var13 <= 0.02) && !(var13 >= 0.98)) {
            class_243 var15 = var3.method_1019(var5.method_1021(var13));
            if (var15.method_1025(var11.method_33571()) < 2.1) {
               return true;
            }
         }
      }

      return false;
   }

   public static boolean equipBestGunFromBag(BoryaEntity var0, class_3218 var1) {
      if (TACZ_LOADED && var0 != null && ensureReflection()) {
         class_1263 var2 = var0.bag();
         if (var2 == null) {
            return false;
         }

         int var3 = -1;
         int var4 = -1;
         int var5 = var2.method_5439();

         for (int var6 = 0; var6 < var5; var6++) {
            class_1799 var7 = var2.method_5438(var6);
            if (isGun(var7)) {
               int var8 = 1;
               int var9 = getMagAndBarrelAmmo(var7);
               if (var9 > 0) {
                  var8 += 100 + Math.min(var9, 60);
               }

               if (hasMatchingAmmoInBag(var0, var7)) {
                  var8 += 50;
               }

               if (var8 > var4) {
                  var4 = var8;
                  var3 = var6;
               }
            }
         }

         if (var3 < 0) {
            return false;
         }

         class_1799 var10 = var2.method_5438(var3).method_7972();
         class_1799 var11 = var0.method_6047().method_7972();
         var2.method_5447(var3, var11);
         var0.method_6122(class_1268.field_5808, var10);
         ensureDrawn(var0, var10, var1.method_8510());
         return true;
      } else {
         return false;
      }
   }

   private static boolean isInventoryAmmoGun(class_1799 var0) {
      if (ensureReflection() && mUseInventoryAmmo != null && isGun(var0)) {
         try {
            Object var1 = mGetIGunOrNull.invoke(null, var0);
            return var1 != null && (Boolean)mUseInventoryAmmo.invoke(var1, var0);
         } catch (Throwable var2) {
            return false;
         }
      } else {
         return false;
      }
   }

   private static int getEffectiveMagCapacity(class_1799 var0) {
      return isInventoryAmmoGun(var0) ? 80 : getMaxMagCapacity(var0);
   }

   private static int getMagAndBarrelAmmo(class_1799 var0) {
      if (ensureReflection() && isGun(var0)) {
         try {
            Object var1 = mGetIGunOrNull.invoke(null, var0);
            if (var1 == null) {
               return 0;
            }

            if (isInventoryAmmoGun(var0)) {
               return mUseDummyAmmo.invoke(var1, var0) ? (Integer)mGetDummyAmmoAmount.invoke(var1, var0) : 0;
            }

            int var2 = (Integer)mGetCurrentAmmoCount.invoke(var1, var0);
            boolean var3 = (Boolean)mHasBulletInBarrel.invoke(var1, var0);
            if ((Boolean)mUseDummyAmmo.invoke(var1, var0)) {
               var2 += mGetDummyAmmoAmount.invoke(var1, var0);
            }

            return var2 + (var3 ? 1 : 0);
         } catch (Throwable var4) {
            return 0;
         }
      } else {
         return 0;
      }
   }

   private static int getMaxMagCapacity(class_1799 var0) {
      if (ensureReflection() && mGetCommonGunIndex != null && mGetGunData != null && mGetAmmoCountWithAttachment != null) {
         try {
            Object var1 = mGetIGunOrNull.invoke(null, var0);
            if (var1 == null) {
               return 30;
            }

            class_2960 var2 = (class_2960)mGetGunId.invoke(var1, var0);
            if (var2 == null) {
               return 30;
            }

            Optional var3 = (Optional)mGetCommonGunIndex.invoke(null, var2);
            if (var3 != null && !var3.isEmpty()) {
               Object var4 = mGetGunData.invoke(var3.get());
               if (var4 == null) {
                  return 30;
               }

               int var5 = (Integer)mGetAmmoCountWithAttachment.invoke(null, var0, var4);
               return Math.max(1, Math.min(var5, 200));
            } else {
               return 30;
            }
         } catch (Throwable var6) {
            return 30;
         }
      } else {
         return 30;
      }
   }

   private static String getFireModeName(class_1799 var0) {
      if (ensureReflection() && isGun(var0)) {
         try {
            Object var1 = mGetIGunOrNull.invoke(null, var0);
            if (var1 == null) {
               return "SEMI";
            }

            Object var2 = mGetFireMode.invoke(var1, var0);
            return var2 != null ? var2.toString() : "SEMI";
         } catch (Throwable var3) {
            return "SEMI";
         }
      } else {
         return "SEMI";
      }
   }

   private static boolean isOwnerCreative(BoryaEntity var0, class_3218 var1) {
      if (var0 != null && var1 != null) {
         class_1657 var2 = var1.method_18460(var0, 96.0);
         return var2 != null && var2.method_7337();
      } else {
         return false;
      }
   }

   private static boolean canReloadGun(BoryaEntity var0, class_3218 var1, class_1799 var2) {
      return !isGun(var2) ? false : hasMatchingAmmoInBag(var0, var2) || isOwnerCreative(var0, var1);
   }

   private static boolean hasAnyAmmoForGun(BoryaEntity var0, class_1799 var1) {
      if (getMagAndBarrelAmmo(var1) <= 0 && !hasMatchingAmmoInBag(var0, var1)) {
         return var0 != null && var0.method_37908() instanceof class_3218 var2 ? isOwnerCreative(var0, var2) : false;
      } else {
         return true;
      }
   }

   private static boolean stackMatchesGunAmmo(class_1799 var0, class_1799 var1) {
      if (var1 != null && !var1.method_7960()) {
         try {
            Object var2 = mGetIAmmoOrNull.invoke(null, var1);
            if (var2 != null && (Boolean)mIsAmmoOfGun.invoke(var2, var0, var1)) {
               return true;
            }

            if (cIAmmoBox != null && cIAmmoBox.isInstance(var1.method_7909())) {
               boolean var3 = (Boolean)mIsBoxAllTypeCreative.invoke(var1.method_7909(), var1);
               boolean var4 = (Boolean)mIsBoxCreative.invoke(var1.method_7909(), var1);
               boolean var5 = var3 || (Boolean)mIsAmmoBoxOfGun.invoke(var1.method_7909(), var0, var1);
               if (var5 && (var3 || var4 || (Integer)mGetBoxAmmoCount.invoke(var1.method_7909(), var1) > 0)) {
                  return true;
               }
            }
         } catch (Throwable var6) {
         }

         return false;
      } else {
         return false;
      }
   }

   private static boolean hasMatchingAmmoInBag(BoryaEntity var0, class_1799 var1) {
      if (ensureReflection() && var0 != null && isGun(var1)) {
         if (stackMatchesGunAmmo(var1, var0.method_6079())) {
            return true;
         }

         class_1263 var2 = var0.bag();
         if (var2 == null) {
            return false;
         }

         int var3 = var2.method_5439();

         for (int var4 = 0; var4 < var3; var4++) {
            if (stackMatchesGunAmmo(var1, var2.method_5438(var4))) {
               return true;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   private static int pullAmmoFromStack(class_1799 var0, class_1799 var1, int var2) {
      if (var1 != null && !var1.method_7960() && var2 > 0) {
         try {
            if (cIAmmoBox != null && cIAmmoBox.isInstance(var1.method_7909())) {
               boolean var9 = (Boolean)mIsBoxAllTypeCreative.invoke(var1.method_7909(), var1);
               boolean var10 = (Boolean)mIsBoxCreative.invoke(var1.method_7909(), var1);
               boolean var5 = var9 || (Boolean)mIsAmmoBoxOfGun.invoke(var1.method_7909(), var0, var1);
               if (var5) {
                  if (var9 || var10) {
                     return var2;
                  }

                  int var6 = (Integer)mGetBoxAmmoCount.invoke(var1.method_7909(), var1);
                  if (var6 > 0) {
                     int var7 = Math.min(var6, var2);
                     mSetBoxAmmoCount.invoke(var1.method_7909(), var1, var6 - var7);
                     return var7;
                  }
               }

               return 0;
            }

            Object var3 = mGetIAmmoOrNull.invoke(null, var1);
            if (var3 != null && (Boolean)mIsAmmoOfGun.invoke(var3, var0, var1)) {
               int var4 = Math.min(var1.method_7947(), var2);
               var1.method_7934(var4);
               return var4;
            }
         } catch (Throwable var8) {
         }

         return 0;
      } else {
         return 0;
      }
   }

   private static int reloadGunFromBagNow(BoryaEntity var0, class_3218 var1, class_1799 var2) {
      if (ensureReflection() && var0 != null && isGun(var2)) {
         try {
            Object var3 = mGetIGunOrNull.invoke(null, var2);
            if (var3 == null) {
               return 0;
            }

            boolean var4 = isInventoryAmmoGun(var2);
            int var5 = getEffectiveMagCapacity(var2);
            int var6 = var4
               ? (mUseDummyAmmo.invoke(var3, var2) ? (Integer)mGetDummyAmmoAmount.invoke(var3, var2) : 0)
               : (Integer)mGetCurrentAmmoCount.invoke(var3, var2);
            int var7 = Math.max(0, var5 - var6);
            if (var7 <= 0) {
               return var6;
            }

            int var8 = 0;
            class_1799 var9 = var0.method_6079();
            if (!var9.method_7960()) {
               int var10 = pullAmmoFromStack(var2, var9, var7 - var8);
               if (var10 > 0) {
                  var8 += var10;
                  if (var9.method_7960()) {
                     var0.method_6122(class_1268.field_5810, class_1799.field_8037);
                  }
               }
            }

            class_1263 var17 = var0.bag();
            if (var17 != null) {
               int var11 = var17.method_5439();

               for (int var12 = 0; var12 < var11 && var8 < var7; var12++) {
                  class_1799 var13 = var17.method_5438(var12);
                  if (!var13.method_7960()) {
                     int var14 = pullAmmoFromStack(var2, var13, var7 - var8);
                     if (var14 > 0) {
                        var8 += var14;
                        if (var13.method_7960()) {
                           var17.method_5447(var12, class_1799.field_8037);
                        }

                        var17.method_5431();
                     }
                  }
               }
            }

            if (var8 <= 0 && isOwnerCreative(var0, var1)) {
               var8 = var7;
            }

            if (var8 > 0) {
               int var18 = Math.min(var5, var6 + var8);
               if (var4) {
                  mSetDummyAmmoAmount.invoke(var3, var2, var18);
               } else {
                  mSetCurrentAmmoCount.invoke(var3, var2, var18);

                  try {
                     if ((Boolean)mUseDummyAmmo.invoke(var3, var2)) {
                        mSetDummyAmmoAmount.invoke(var3, var2, var5);
                     }

                     mSetBulletInBarrel.invoke(var3, var2, true);
                  } catch (Throwable var15) {
                  }
               }

               System.out.println("[BoryaTaCZ] Reloaded " + mGetGunId.invoke(var3, var2) + " +" + var8 + " -> " + var18 + " (invFed=" + var4 + ")");
               var1.method_8396(null, var0.method_24515(), (class_3414)class_3417.field_14862.comp_349(), class_3419.field_15254, 0.7F, 1.3F);
               return var18;
            }
         } catch (Throwable var16) {
            System.out.println("[BoryaTaCZ] reloadGunFromBagNow error: " + var16);
         }

         return 0;
      } else {
         return 0;
      }
   }

   private static boolean containsAny(String var0, String... var1) {
      String var2 = var0.toLowerCase(Locale.ROOT).replace('ё', 'е');

      for (String var6 : var1) {
         if (var2.contains(var6)) {
            return true;
         }
      }

      return false;
   }

   private static final class GunState {
      class_1799 lastDrawnRef = class_1799.field_8037;
      long drawReadyTick = 0L;
      long reloadDoneTick = 0L;
      boolean reloadMidClickPlayed = false;
      long nextShotTick = 0L;
      int burstCount = 0;
      long burstPauseUntilTick = 0L;
      int testFireRemaining = 0;
      class_243 testFireAimPoint = null;
      long lastNoAmmoSpeakTick = -9999L;
      long lastReloadSpeakTick = -9999L;
      long lastBattleCryTick = -9999L;
      long lastDiagLogTick = -9999L;
      UUID lastBattleCryTarget = null;
      long lastActiveCombatTick = -9999L;
      boolean aiming = false;
      int strafeSign = 1;
      long nextStrafeFlipTick = 0L;
   }
}

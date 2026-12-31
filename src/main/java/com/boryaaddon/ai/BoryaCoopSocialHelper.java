package com.boryaaddon.ai;

import com.boryaaddon.skills.AddonBranch;
import com.boryaaddon.skills.AddonSkill;
import com.boryaaddon.skills.AddonSkillsData;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.phys.Vec3;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.level.block.SmokerBlock;
import net.minecraft.world.level.block.FurnaceBlock;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.entity.CampfireBlockEntity;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.MinecraftServer;

public final class BoryaCoopSocialHelper {
   private static final Random RNG = new Random();
   private static final Map<UUID, BoryaCoopSocialHelper.CourierJob> COURIER_JOBS = new ConcurrentHashMap<>();
   private static final Map<String, BoryaCoopSocialHelper.GiftJob> GIFT_JOBS = new ConcurrentHashMap<>();
   private static final Map<String, BoryaCoopSocialHelper.TagGame> TAG_GAMES = new ConcurrentHashMap<>();
   private static final Map<String, Long> GIFT_COOLDOWN = new ConcurrentHashMap<>();
   private static final Map<String, Long> PLAY_COOLDOWN = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> PVP_DEFEND_COOLDOWN = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> SECOND_WIND_COOLDOWN = new ConcurrentHashMap<>();
   private static final Map<UUID, BoryaCoopSocialHelper.HitRecord> RECENT_BORYA_HITS = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> TEAM_LOOT_COOLDOWN = new ConcurrentHashMap<>();
   private static final String[] PVP_DEFEND_LINES = new String[]{
      "Эй, %s, не трогай моего хозяина %s!! Я тут вообще-то на страже!",
      "Руки прочь от %s, а то поцарапаю, фыр-фыр!",
      "Эй! За %s я кому угодно усы накручу, даже не думай!",
      "Хмф! Тронешь %s еще раз, и я на тебя обижусь!",
      "Не обижай моего хозяина %s! Он самый лучший, я его в обиду не дам!",
      "А ну отойди от %s! У меня между прочим когти острые!",
      "Эй, %s, полегче! %s под моей пушистой охраной!",
      "Фыр-фыр! Кто разрешил толкать %s?! Я все вижу!",
      "Не смей бить %s! Лучше давай дружить, а то напугаю своим шипением!",
      "Ой-ой, %s, зря ты задел %s! Сейчас получишь мягкий кошачий тычок!",
      "Я хоть и милый кот, но за %s горой стою! Не трогай!",
      "Хей, %s! %s мой лучший друг, его обижать строго запрещено!"
   };

   private BoryaCoopSocialHelper() {
   }

   public static void clearAll() {
      for (BoryaCoopSocialHelper.CourierJob var1 : COURIER_JOBS.values()) {
         if (var1 != null && var1.parcel != null && !var1.parcel.isEmpty() && var1.level != null) {
            if (var1.level.getEntity(var1.boryaUuid) instanceof BoryaEntity var3) {
               returnParcelSafely(var1.level, var3, var1);
            } else {
               returnParcelWithoutBorya(var1.level, var1);
            }
         }
      }

      COURIER_JOBS.clear();
      GIFT_JOBS.clear();
      TAG_GAMES.clear();
      GIFT_COOLDOWN.clear();
      PLAY_COOLDOWN.clear();
      PVP_DEFEND_COOLDOWN.clear();
      SECOND_WIND_COOLDOWN.clear();
      RECENT_BORYA_HITS.clear();
      TEAM_LOOT_COOLDOWN.clear();
   }

   private static void returnParcelWithoutBorya(ServerLevel var0, BoryaCoopSocialHelper.CourierJob var1) {
      if (var1 != null && var1.parcel != null && !var1.parcel.isEmpty() && var0 != null && var0.getServer() != null) {
         ItemStack var2 = var1.parcel.copy();
         var1.parcel = ItemStack.EMPTY;
         ServerPlayer var3 = var0.getServer().getPlayerList().getPlayer(var1.senderUuid);
         if (var3 != null) {
            if (!var3.getInventory().add(var2) && !var2.isEmpty()) {
               var3.drop(var2, false);
            }
         } else {
            ServerPlayer var4 = var1.targetUuid != null ? var0.getServer().getPlayerList().getPlayer(var1.targetUuid) : null;
            if (var4 != null) {
               if (!var4.getInventory().add(var2) && !var2.isEmpty()) {
                  var4.drop(var2, false);
               }
            } else {
               BlockPos var5 = var0.getSharedSpawnPos();
               var0.addFreshEntity(new ItemEntity(var0, var5.getX() + 0.5, var5.getY() + 0.5, var5.getZ() + 0.5, var2));
            }
         }
      }
   }

   public static boolean isCoopActivityActive(BoryaEntity var0) {
      if (var0 == null) {
         return false;
      }

      UUID var1 = var0.getUUID();
      if (COURIER_JOBS.containsKey(var1)) {
         return true;
      }

      for (BoryaCoopSocialHelper.GiftJob var3 : GIFT_JOBS.values()) {
         if (var1.equals(var3.giverUuid) || var1.equals(var3.receiverUuid)) {
            return true;
         }
      }

      for (BoryaCoopSocialHelper.TagGame var5 : TAG_GAMES.values()) {
         if (var1.equals(var5.runnerUuid) || var1.equals(var5.chaserUuid)) {
            return true;
         }
      }

      return false;
   }

   public static void cancelForBorya(BoryaEntity var0) {
      if (var0 != null) {
         UUID var1 = var0.getUUID();
         BoryaCoopSocialHelper.CourierJob var2 = COURIER_JOBS.remove(var1);
         if (var2 != null && var2.parcel != null && !var2.parcel.isEmpty() && var0.level() instanceof ServerLevel var3) {
            returnParcelSafely(var3, var0, var2);
         }

         GIFT_JOBS.values().removeIf(var1x -> var1.equals(var1x.giverUuid) || var1.equals(var1x.receiverUuid));
         TAG_GAMES.values().removeIf(var1x -> var1.equals(var1x.runnerUuid) || var1.equals(var1x.chaserUuid));
      }
   }

   public static void cancelPlayAndGiftForBorya(BoryaEntity var0) {
      if (var0 != null) {
         UUID var1 = var0.getUUID();
         GIFT_JOBS.values().removeIf(var1x -> var1.equals(var1x.giverUuid) || var1.equals(var1x.receiverUuid));
         TAG_GAMES.values().removeIf(var1x -> var1.equals(var1x.runnerUuid) || var1.equals(var1x.chaserUuid));
      }
   }

   public static InteractionResult handleNameTagUse(Player var0, ServerLevel var1, InteractionHand var2, Entity var3) {
      if (var3 instanceof BoryaEntity var4 && var0 != null && var1 != null && !var4.погиб() && !var4.вОбмороке()) {
         ItemStack var5 = var0.getItemInHand(var2);
         if (!var5.is(Items.NAME_TAG)) {
            return InteractionResult.PASS;
         }

         Component var6 = (Component)var5.get(DataComponents.CUSTOM_NAME);
         if (var6 == null) {
            return InteractionResult.PASS;
         }

         String var7 = var6.getString().trim();
         if (var7.isEmpty()) {
            return InteractionResult.PASS;
         }

         if (BoryaMultiplayerHelper.isOwnedByOther(var4, var0)) {
            String var13 = BoryaMultiplayerHelper.getOwnerName(var4, var1.getServer());
            String var14 = var13 != null ? var13 : "мой хозяин";
            BoryaReactionAnimHelper.playEmote(var4, var1, 7, 45);
            AddonSpeech.speakExact(
               var4,
               "Эй, " + var0.getName().getString() + ", имя мне может менять только мой хозяин " + var14 + "!",
               "ворчит",
               14,
               null,
               var0.getEyePosition()
            );
            return InteractionResult.SUCCESS;
         }

         BoryaMultiplayerData var8 = BoryaMultiplayerData.get(var1.getServer());
         if (var8 != null) {
            UUID var9 = BoryaMultiplayerHelper.getOwnerUuid(var4);
            if (var9 == null && var0 instanceof ServerPlayer var10) {
               BoryaMultiplayerData.Profile var11 = var8.getByOwner(var10.getUUID());
               boolean var12 = var11 != null && var11.boryaUuid != null
                  || BoryaMultiplayerHelper.findOwnedBoryaAcrossServer(var1.getServer(), var10.getUUID()) != null;
               if (!var12) {
                  BoryaMultiplayerHelper.bindEntityToOwner(var4, var10.getUUID(), var10.getName().getString(), var8, false);
                  var9 = var10.getUUID();
               }
            }

            if (var9 != null && var9.equals(var0.getUUID())) {
               var8.setCustomNick(var0.getUUID(), var7);
               BoryaMultiplayerHelper.applyNameplateFor(var4, var1.getServer(), var8);
            } else {
               var4.setCustomName(Component.literal(var7));
               var4.setCustomNameVisible(false);
            }
         } else {
            var4.setCustomName(Component.literal(var7));
            var4.setCustomNameVisible(false);
         }

         if (!var0.getAbilities().instabuild) {
            var5.shrink(1);
         }

         var1.sendParticles(ParticleTypes.HEART, var4.getX(), var4.getY() + 1.4, var4.getZ(), 10, 0.4, 0.3, 0.4, 0.04);
         var1.playSound(null, var4.blockPosition(), SoundEvents.CAT_PURREOW, SoundSource.PLAYERS, 0.9F, 1.15F);
         BoryaReactionAnimHelper.playEmote(var4, var1, 4, 65);
         AddonSpeech.speakExact(
            var4,
            "Ого, теперь меня зовут " + var7 + "! Обожаю это имя, спасибо, " + var0.getName().getString() + "!",
            "радость",
            9,
            null,
            var0.getEyePosition()
         );
         return InteractionResult.SUCCESS;
      } else {
         return InteractionResult.PASS;
      }
   }

   public static void checkDiscoverCoopBranch(MinecraftServer var0) {
      if (var0 != null) {
         AddonSkillsData var1 = AddonSkillsData.get(var0);
         if (var1 != null && !var1.state(AddonBranch.COOP).discovered) {
            BoryaMultiplayerData var2 = BoryaMultiplayerData.get(var0);
            boolean var3 = var0.isPublished() || var0.isDedicatedServer() || var0.getPlayerList().getPlayerCount() >= 2 || var2 != null && var2.profileCount() >= 2;
            if (var3) {
               var1.discoverBranch(var0, AddonBranch.COOP);
            }
         }
      }
   }

   public static void awardCoopXp(MinecraftServer var0, ServerLevel var1, BoryaEntity var2, BoryaEntity var3, int var4) {
      if (var0 != null && var4 > 0) {
         checkDiscoverCoopBranch(var0);
         AddonSkillsData var5 = AddonSkillsData.get(var0);
         if (var5 != null && var5.state(AddonBranch.COOP).discovered) {
            var5.addXp(var0, AddonBranch.COOP, var4);
         }
      }
   }

   public static void onLivingDamaged(LivingEntity var0, DamageSource var1, float var2) {
      if (var0 != null && !(var2 <= 0.0F) && var0.level() instanceof ServerLevel var3) {
         try {
            onLivingDamagedInternal(var0, var1, var2, var3);
         } catch (Throwable var5) {
         }
      }
   }

   private static void onLivingDamagedInternal(LivingEntity var0, DamageSource var1, float var2, ServerLevel var3) {
      MinecraftServer var4 = var3.getServer();
      if (var4 != null) {
         long var5 = var3.getGameTime();
         Entity var7 = var1 != null ? var1.getEntity() : null;
         if (var0 instanceof ServerPlayer var8 && var7 instanceof ServerPlayer var9 && !var8.getUUID().equals(var9.getUUID())) {
            BoryaEntity var27 = BoryaMultiplayerHelper.findOwnedBorya(var3, var8, 14.0);
            if (var27 != null && var27.isAlive() && !var27.погиб() && !var27.вОбмороке() && !var27.isSleeping()) {
               long var30 = PVP_DEFEND_COOLDOWN.getOrDefault(var27.getUUID(), 0L);
               if (var5 >= var30) {
                  PVP_DEFEND_COOLDOWN.put(var27.getUUID(), var5 + 160L);
                  var27.getLookControl().setLookAt(var9, 45.0F, 45.0F);
                  var27.swing(InteractionHand.MAIN_HAND);
                  Vec3 var32 = var9.position().subtract(var27.position());
                  double var14 = Math.max(0.1, Math.hypot(var32.x, var32.z));
                  var9.push(var32.x / var14 * 0.45, 0.22, var32.z / var14 * 0.45);
                  var9.hurtMarked = true;
                  var3.playSound(null, var27.blockPosition(), SoundEvents.CAT_HISS, SoundSource.NEUTRAL, 0.75F, 1.15F);
                  var3.sendParticles(ParticleTypes.ANGRY_VILLAGER, var27.getX(), var27.getY() + 1.45, var27.getZ(), 4, 0.3, 0.2, 0.3, 0.02);
                  BoryaReactionAnimHelper.playEmote(var27, var3, 15, 45);
                  String var16 = PVP_DEFEND_LINES[RNG.nextInt(PVP_DEFEND_LINES.length)];
                  String var17 = var8.getName().getString();
                  String var18 = var9.getName().getString();
                  String var19 = var16.contains("%s") ? formatDefenseLine(var16, var18, var17) : var16;
                  AddonSpeech.speakExact(var27, var19, "злой", 11, null, var9.getEyePosition());
               }
            }
         } else if (CoreBugFixHooks.canBoryaFight() && var0 instanceof BoryaEntity var20 && var7 instanceof LivingEntity var23 && var23 instanceof Enemy) {
            for (BoryaEntity var29 : var3.getEntitiesOfClass(
               BoryaEntity.class,
               var20.getBoundingBox().inflate(16.0),
               var1x -> CombatArbiter.availableBackup(
                  var1x != null
                     && var1x != var20
                     && var1x.isAlive()
                     && !var1x.погиб()
                     && !var1x.вОбмороке()
                     && !var1x.isSleeping()
                     && var1x.getTarget() == null,
                  var1x
               )
            )) {
               if (!BoryaSocialChatHelper.isPairInGrudge(var20.getUUID(), var29.getUUID())) {
                  CombatArbiter.propose(var29, var23);
                  if (AddonSkillsData.has(AddonSkill.COOP_GUARD_BUDDY)) {
                     var29.addEffect(new MobEffectInstance(MobEffects.SPEED, 100, 0, false, true));
                     var29.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, 100, 0, false, true));
                  }

                  String var31 = BoryaMultiplayerHelper.getDisplayNick(var20, var4);
                  BoryaReactionAnimHelper.playEmote(var29, var3, 15, 45);
                  AddonSpeech.speakExact(var29, "Держись, " + var31 + ", я бегу на подмогу! Наших не трогать!", "злой", 10, null, var23.getEyePosition());
                  awardCoopXp(var4, var3, var20, var29, 12);
                  break;
               }
            }
         } else if (var0 instanceof Enemy && var7 instanceof BoryaEntity var22) {
            if (var0.isAlive() && !(var0.getHealth() <= 0.01F)) {
               if (RECENT_BORYA_HITS.size() > 256) {
                  RECENT_BORYA_HITS.entrySet().removeIf(var2x -> var5 - var2x.getValue().tick > 200L);
               }

               BoryaCoopSocialHelper.HitRecord var25 = RECENT_BORYA_HITS.put(var0.getUUID(), new BoryaCoopSocialHelper.HitRecord(var22.getUUID(), var5));
               if (var25 != null && !var25.boryaUuid.equals(var22.getUUID()) && var5 - var25.tick <= 80L) {
                  awardCoopXp(var4, var3, var22, null, 14);
                  if (var0.isAlive() && var0.getHealth() > 0.5F && AddonSkillsData.has(AddonSkill.COOP_COMBO_CRIT)) {
                     float var10 = Math.max(2.0F, var2 * 0.4F);
                     var0.setHealth(Math.max(0.5F, var0.getHealth() - var10));
                     var3.sendParticles(ParticleTypes.CRIT, var0.getX(), var0.getY() + 1.0, var0.getZ(), 14, 0.45, 0.45, 0.45, 0.15);
                     var3.playSound(null, var0.blockPosition(), SoundEvents.PLAYER_ATTACK_CRIT, SoundSource.PLAYERS, 0.9F, 1.25F);
                     String var12 = var3.getEntity(var25.boryaUuid) instanceof BoryaEntity var13
                        ? BoryaMultiplayerHelper.getDisplayNick(var13, var4)
                        : "братишка";
                     AddonSpeech.speakExact(var22, "КОМБО!! Отличный двойной удар, " + var12 + "!", "радость", 9, null, var0.getEyePosition());
                  }
               }
            } else {
               RECENT_BORYA_HITS.remove(var0.getUUID());
            }
         } else {
            if (var0 instanceof ServerPlayer var21
               && var21.isAlive()
               && var21.getHealth() <= var21.getMaxHealth() * 0.3F
               && AddonSkillsData.has(AddonSkill.COOP_SECOND_WIND)) {
               long var24 = SECOND_WIND_COOLDOWN.getOrDefault(var21.getUUID(), 0L);
               if (var5 >= var24) {
                  List var11 = var3.getEntitiesOfClass(
                     BoryaEntity.class,
                     var21.getBoundingBox().inflate(14.0),
                     var0x -> var0x != null && var0x.isAlive() && !var0x.погиб() && !var0x.вОбмороке()
                  );
                  if (var11.size() >= 2) {
                     SECOND_WIND_COOLDOWN.put(var21.getUUID(), var5 + 1800L);
                     var21.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 120, 1, false, true));
                     var21.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, 120, 0, false, true));
                     var3.sendParticles(ParticleTypes.HEART, var21.getX(), var21.getY() + 1.2, var21.getZ(), 10, 0.5, 0.4, 0.5, 0.04);
                     var3.playSound(null, var21.blockPosition(), SoundEvents.CAT_PURREOW, SoundSource.PLAYERS, 0.95F, 1.12F);
                     AddonSpeech.speakExact(
                        (BoryaEntity)var11.get(0),
                        "Держись, " + var21.getName().getString() + "! Наш кошачий отряд делится вторым дыханием!",
                        "радость",
                        10,
                        null,
                        var21.getEyePosition()
                     );
                  }
               }
            }
         }
      }
   }

   private static String formatDefenseLine(String var0, String var1, String var2) {
      int var3 = 0;
      int var4 = 0;

      while ((var4 = var0.indexOf("%s", var4)) >= 0) {
         var3++;
         var4 += 2;
      }

      return var3 >= 2 ? String.format(var0, var1, var2) : String.format(var0, var2);
   }

   public static boolean isCoopChatCommand(String var0) {
      return var0 != null && !var0.isBlank()
         ? var0.startsWith("отнеси ")
            || var0.startsWith("передай ")
            || var0.contains("поиграйте")
            || var0.contains("играйте в салки")
            || var0.contains("уровень команды")
            || var0.contains("дружба борь")
            || var0.contains("навыки мультиплеера")
            || var0.contains("прокачка команды")
         : false;
   }

   public static boolean tryHandleChat(ServerLevel var0, ServerPlayer var1, String var2) {
      if (var0 != null && var1 != null && var2 != null) {
         MinecraftServer var3 = var0.getServer();
         if (var3 == null) {
            return false;
         }

         if (var2.contains("уровень команды") || var2.contains("дружба борь") || var2.contains("навыки мультиплеера") || var2.contains("прокачка команды")) {
            AddonSkillsData var11 = AddonSkillsData.get(var3);
            AddonSkillsData.BranchState var13 = var11 != null ? var11.state(AddonBranch.COOP) : null;
            BoryaEntity var14 = BoryaMultiplayerHelper.findOwnedBorya(var0, var1, 24.0);
            if (var13 != null && var13.discovered) {
               var1.sendSystemMessage(
                  Component.literal(
                     "§6[Ветка Друзья]§r Уровень: §a"
                        + var13.level
                        + "/7§r | Свободных очков: §e"
                        + var13.availablePoints()
                        + "§r | Открыто навыков: §b"
                        + var13.unlocked.size()
                        + "/7§r (§7нажми K -> Друзья§r)"
                  )
               );
               if (var14 != null) {
                  BoryaReactionAnimHelper.playEmote(var14, var0, 15, 50);
                  AddonSpeech.speakExact(
                     var14, "Нажми K и открой вкладку Друзья, чтобы прокачать наши командные навыки!", "радость", 9, null, var1.getEyePosition()
                  );
               }

               return true;
            } else {
               var1.sendSystemMessage(Component.literal("§6[Друзья]§r Ветка откроется автоматически, когда в мир зайдут настоящие друзья по сети!"));
               if (var14 != null) {
                  AddonSpeech.speakExact(
                     var14, "Позови друзей в мир по сети, и в меню навыков (K) откроется ветка Друзья!", "радость", 4, null, var1.getEyePosition()
                  );
               }

               return true;
            }
         } else if (var2.contains("поиграйте") || var2.contains("играйте в салки")) {
            List var10 = var0.getEntitiesOfClass(BoryaEntity.class, var1.getBoundingBox().inflate(18.0), BoryaCoopSocialHelper::isFreeForCuteSocial);
            if (var10.size() < 2) {
               BoryaEntity var12 = BoryaMultiplayerHelper.findOwnedBorya(var0, var1, 18.0);
               if (var12 != null) {
                  AddonSpeech.speakExact(var12, "Для игры в салки нужен еще один Боря рядышком!", "вопрос", 8, null, var1.getEyePosition());
               }

               return true;
            } else {
               startTagGame(var3, var0, (BoryaEntity)var10.get(0), (BoryaEntity)var10.get(1), var0.getGameTime());
               return true;
            }
         } else if (!var2.startsWith("отнеси ") && !var2.startsWith("передай ")) {
            return false;
         } else {
            BoryaEntity var4 = BoryaMultiplayerHelper.findOwnedBorya(var0, var1, 24.0);
            if (var4 == null) {
               return false;
            } else if (!AddonSkillsData.has(AddonSkill.COOP_MAIL)) {
               BoryaReactionAnimHelper.playEmote(var4, var0, 7, 45);
               AddonSpeech.speakExact(
                  var4,
                  "Открой навык «Пушистая почта» во вкладке Друзья (K), и я с радостью буду носить посылки друзьям!",
                  "вопрос",
                  8,
                  null,
                  var1.getEyePosition()
               );
               return true;
            } else {
               ItemStack var5 = var1.getMainHandItem();
               if (var5.isEmpty()) {
                  AddonSpeech.speakExact(var4, "Возьми в руку предмет, который нужно отнести другу, и напиши снова!", "вопрос", 8, null, var1.getEyePosition());
                  return true;
               } else {
                  String[] var6 = var2.split(" ");
                  String var7 = var6.length >= 2 ? var6[1] : "";
                  ServerPlayer var8 = findTargetPlayer(var3, var0, var1, var7);
                  if (var8 == null) {
                     AddonSpeech.speakExact(
                        var4, "Не вижу игрока «" + var7 + "» рядом в этом мире! Он должен быть в пределах 90 блоков!", "грусть", 12, null, var1.getEyePosition()
                     );
                     return true;
                  } else if (COURIER_JOBS.containsKey(var4.getUUID())) {
                     AddonSpeech.speakExact(var4, "Я уже бегу с другой посылкой, подожди секундочку!", "вопрос", 8, null, var1.getEyePosition());
                     return true;
                  } else {
                     ItemStack var9 = var5.copy();
                     var1.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
                     CoreBugFixHooks.cancelAllPhase8Tasks(var4);
                     BoryaFollowHelper.onClearedStayMode(var4);
                     COURIER_JOBS.put(
                        var4.getUUID(),
                        new BoryaCoopSocialHelper.CourierJob(
                           var0,
                           var4.getUUID(),
                           var1.getUUID(),
                           var1.getName().getString(),
                           var8.getUUID(),
                           var8.getName().getString(),
                           var9,
                           var0.getGameTime()
                        )
                     );
                     BoryaReactionAnimHelper.playEmote(var4, var0, 15, 50);
                     AddonSpeech.speakExact(
                        var4, "Принял посылку! Бегу бегом относить для " + var8.getName().getString() + "!", "радость", 9, null, var8.getEyePosition()
                     );
                     return true;
                  }
               }
            }
         }
      } else {
         return false;
      }
   }

   private static ServerPlayer findTargetPlayer(MinecraftServer var0, ServerLevel var1, ServerPlayer var2, String var3) {
      if (var3 != null && !var3.isBlank()) {
         String var4 = var3.toLowerCase(Locale.ROOT);

         for (ServerPlayer var6 : var1.players()) {
            if (var6 != null && var6.isAlive() && !var6.getUUID().equals(var2.getUUID()) && !(var6.distanceToSqr(var2) > 8100.0)) {
               String var7 = var6.getName().getString().toLowerCase(Locale.ROOT);
               if (var7.equals(var4) || var7.startsWith(var4)) {
                  return var6;
               }
            }
         }

         return null;
      } else {
         return null;
      }
   }

   public static void onServerTick(MinecraftServer var0, long var1) {
      if (var0 != null) {
         if (var1 % 100L == 0L) {
            checkDiscoverCoopBranch(var0);
         }

         tickCourierJobs(var0, var1);
         tickGiftJobs(var0, var1);
         tickTagGames(var0, var1);
         if (var1 % 40L == 17L && CoreBugFixHooks.getLiveBoryaCount() >= 2) {
            scanForGiftOrPlay(var0, var1);
            tickCoopPerks(var0, var1);
         }
      }
   }

   private static void tickCourierJobs(MinecraftServer var0, long var1) {
      if (!COURIER_JOBS.isEmpty()) {
         Iterator var3 = COURIER_JOBS.entrySet().iterator();

         while (var3.hasNext()) {
            BoryaCoopSocialHelper.CourierJob var4 = (BoryaCoopSocialHelper.CourierJob)((Entry)var3.next()).getValue();
            Entity var5 = var4.level.getEntity(var4.boryaUuid);
            if (var5 instanceof BoryaEntity var6 && var6.isAlive() && !var6.погиб() && !var6.вОбмороке()) {
               if (!var4.returning) {
                  ServerPlayer var12 = var0.getPlayerList().getPlayer(var4.targetUuid);
                  if (var12 != null && var12.isAlive() && var12.level() == var4.level && var1 <= var4.expireTick) {
                     double var8 = var6.distanceToSqr(var12);
                     if (var8 <= 6.76) {
                        ItemStack var10 = var4.parcel.copy();
                        var4.parcel = ItemStack.EMPTY;
                        if (!var12.getInventory().add(var10) && !var10.isEmpty()) {
                           var12.drop(var10, false);
                        }

                        var6.swing(InteractionHand.MAIN_HAND);
                        var4.level.playSound(null, var12.blockPosition(), SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.85F, 1.15F);
                        var4.level
                           .sendParticles(ParticleTypes.HEART, var6.getX(), var6.getY() + 1.4, var6.getZ(), 5, 0.3, 0.2, 0.3, 0.02);
                        AddonSpeech.speakExact(
                           var6, "Мяу, " + var4.targetName + "! Тебе посылка от " + var4.senderName + "!", "радость", 9, null, var12.getEyePosition()
                        );
                        awardCoopXp(var0, var4.level, var6, null, 15);
                        var4.returning = true;
                        var4.expireTick = var1 + 500L;
                     } else if (var1 % 6L == 0L) {
                        var6.getNavigation().moveTo(var12, 1.28);
                     }
                  } else {
                     returnParcelSafely(var4.level, var6, var4);
                     AddonSpeech.speakExact(var6, "Не смог догнать " + var4.targetName + ", вернул посылку обратно!", "грусть", 12, null, var6.getEyePosition());
                     var3.remove();
                  }
               } else {
                  ServerPlayer var11 = var0.getPlayerList().getPlayer(var4.senderUuid);
                  if (var11 == null || !var11.isAlive() || var11.level() != var4.level || var1 > var4.expireTick) {
                     var3.remove();
                  } else if (var6.distanceToSqr(var11) <= 9.0) {
                     BoryaReactionAnimHelper.playEmote(var6, var4.level, 6, 45);
                     AddonSpeech.speakExact(
                        var6, "Посылка для " + var4.targetName + " доставлена в целости и сохранности!", "радость", 4, null, var11.getEyePosition()
                     );
                     var3.remove();
                  } else if (var1 % 8L == 0L) {
                     var6.getNavigation().moveTo(var11, 1.22);
                  }
               }
            } else {
               if (var5 instanceof BoryaEntity var7) {
                  returnParcelSafely(var4.level, var7, var4);
               } else {
                  returnParcelWithoutBorya(var4.level, var4);
               }

               var3.remove();
            }
         }
      }
   }

   private static void returnParcelSafely(ServerLevel var0, BoryaEntity var1, BoryaCoopSocialHelper.CourierJob var2) {
      if (var2.parcel != null && !var2.parcel.isEmpty()) {
         ItemStack var3 = var2.parcel.copy();
         var2.parcel = ItemStack.EMPTY;
         ServerPlayer var4 = var0.getServer().getPlayerList().getPlayer(var2.senderUuid);
         if (var4 == null || !var4.isAlive() || var4.level() != var0 || !var4.getInventory().add(var3) && !var3.isEmpty()) {
            Container var5 = var1.bag();
            if (var5 == null || !insertIntoContainer(var5, var3)) {
               if (!var3.isEmpty()) {
                  var1.spawnAtLocation(var3);
               }
            }
         }
      }
   }

   private static void tickGiftJobs(MinecraftServer var0, long var1) {
      if (!GIFT_JOBS.isEmpty()) {
         Iterator var3 = GIFT_JOBS.entrySet().iterator();

         while (var3.hasNext()) {
            BoryaCoopSocialHelper.GiftJob var4 = (BoryaCoopSocialHelper.GiftJob)((Entry)var3.next()).getValue();
            Entity var5 = var4.level.getEntity(var4.giverUuid);
            Entity var6 = var4.level.getEntity(var4.receiverUuid);
            if (!(
               var5 instanceof BoryaEntity var7
                  && var6 instanceof BoryaEntity var8
                  && var7.isAlive()
                  && var8.isAlive()
                  && !var7.погиб()
                  && !var7.вОбмороке()
                  && !var8.погиб()
                  && !var8.вОбмороке()
                  && var1 <= var4.expireTick
            )) {
               var3.remove();
            } else if (var7.distanceToSqr(var8) <= 5.2) {
               Container var9 = var7.bag();
               Container var10 = var8.bag();
               if (var9 != null && var4.giverBagSlot >= 0 && var4.giverBagSlot < var9.getContainerSize()) {
                  ItemStack var11 = var9.getItem(var4.giverBagSlot);
                  if (!var11.isEmpty() && (var4.expectedItem == null || var11.is(var4.expectedItem))) {
                     ItemStack var12 = var11.copyWithCount(1);
                     var11.shrink(1);
                     var9.setItem(var4.giverBagSlot, var11.isEmpty() ? ItemStack.EMPTY : var11);
                     if (var10 == null || !insertIntoContainer(var10, var12)) {
                        var8.spawnAtLocation(var12);
                     }

                     var7.stop();
                     var8.stop();
                     PortalAndDimensionHelper.facePointSmoothly(var7, var8.getEyePosition());
                     PortalAndDimensionHelper.facePointSmoothly(var8, var7.getEyePosition());
                     var7.swing(InteractionHand.MAIN_HAND);
                     var4.level
                        .sendParticles(
                           ParticleTypes.HEART,
                           (var7.getX() + var8.getX()) * 0.5,
                           Math.max(var7.getY(), var8.getY()) + 1.45,
                           (var7.getZ() + var8.getZ()) * 0.5,
                           8,
                           0.4,
                           0.25,
                           0.4,
                           0.03
                        );
                     var4.level.playSound(null, var8.blockPosition(), SoundEvents.CAT_PURREOW, SoundSource.NEUTRAL, 0.75F, 1.12F);
                     BoryaReactionAnimHelper.playEmote(var7, var4.level, 6, 50);
                     BoryaReactionAnimHelper.playEmote(var8, var4.level, 4, 55);
                     String var13 = BoryaMultiplayerHelper.getDisplayNick(var7, var0);
                     String var14 = BoryaMultiplayerHelper.getDisplayNick(var8, var0);
                     BoryaMultiplayerData.Profile var15 = BoryaMultiplayerHelper.getProfile(var8, var0);
                     Identifier var16 = BuiltInRegistries.ITEM.getKey(var12.getItem());
                     boolean var17 = var15 != null && var16 != null && var16.getPath().equals(var15.favoriteFoodId);
                     String var18 = var17
                        ? "Держи, " + var14 + "! Я приберег для тебя " + var15.foodDisplayNom() + ", знал что ты обожаешь!"
                        : "Держи подарочек, " + var14 + "! Делюсь от всей кошачьей души!";
                     AddonSpeech.speakExact(var7, var18, "радость", 9, null, var8.getEyePosition());
                     BoryaSocialChatHelper.scheduleOneOffReply(
                        var4.level,
                        var8.getUUID(),
                        var7.getUUID(),
                        var17 ? "ВАУ, " + var13 + "!! Моя любимая вкуснятина, ты самый лучший друг!" : "Ой, спасибо, " + var13 + "!! Так приятно, мурр!",
                        "радость",
                        4,
                        4,
                        true,
                        var1 + 64L
                     );
                     awardCoopXp(var0, var4.level, var7, var8, 18);
                  }
               }

               var3.remove();
            } else if (var1 % 6L == 0L) {
               var7.getNavigation().moveTo(var8, 1.18);
            }
         }
      }
   }

   private static void startTagGame(MinecraftServer var0, ServerLevel var1, BoryaEntity var2, BoryaEntity var3, long var4) {
      String var6 = makePairKey(var2.getUUID(), var3.getUUID());
      PLAY_COOLDOWN.put(var6, var4 + 6600L + RNG.nextInt(3000));
      var2.stop();
      var3.stop();
      BoryaCoopSocialHelper.TagGame var7 = new BoryaCoopSocialHelper.TagGame(var6, var1, var2.getUUID(), var3.getUUID(), var4);
      var7.runTarget = findSafeTagSpot(var1, var2, var3);
      TAG_GAMES.put(var6, var7);
      if (var7.runTarget != null) {
         var2.getNavigation().moveTo(var7.runTarget.x, var7.runTarget.y, var7.runTarget.z, 1.32);
      }

      var3.getNavigation().moveTo(var2, 1.35);
      String var8 = BoryaMultiplayerHelper.getDisplayNick(var3, var0);
      BoryaReactionAnimHelper.playEmote(var2, var1, 4, 45);
      AddonSpeech.speakExact(var2, "Эй, " + var8 + ", давай в салки! Догоняй, ты водишь!", "радость", 9, null, var3.getEyePosition());
      BoryaSocialChatHelper.scheduleOneOffReply(
         var1, var3.getUUID(), var2.getUUID(), "Ах так?! Держись, сейчас поймаю!", "радость", 17, 15, false, var4 + 35L
      );
   }

   private static void tickTagGames(MinecraftServer var0, long var1) {
      if (!TAG_GAMES.isEmpty()) {
         Iterator var3 = TAG_GAMES.entrySet().iterator();

         while (var3.hasNext()) {
            BoryaCoopSocialHelper.TagGame var4 = (BoryaCoopSocialHelper.TagGame)((Entry)var3.next()).getValue();
            Entity var5 = var4.level.getEntity(var4.runnerUuid);
            Entity var6 = var4.level.getEntity(var4.chaserUuid);
            if (!(
               var5 instanceof BoryaEntity var7
                  && var6 instanceof BoryaEntity var8
                  && var7.isAlive()
                  && var8.isAlive()
                  && !var7.погиб()
                  && !var8.погиб()
                  && !var7.вОбмороке()
                  && !var8.вОбмороке()
                  && !var7.isPassenger()
                  && !var8.isPassenger()
                  && var7.getTarget() == null
                  && var8.getTarget() == null
                  && !var7.isSleeping()
                  && !var8.isSleeping()
            )) {
               var3.remove();
            } else if (var1 >= var4.endTick) {
               var7.stop();
               var8.stop();
               var4.level
                  .sendParticles(
                     ParticleTypes.HEART,
                     (var7.getX() + var8.getX()) * 0.5,
                     var7.getY() + 1.4,
                     (var7.getZ() + var8.getZ()) * 0.5,
                     6,
                     0.4,
                     0.25,
                     0.4,
                     0.03
                  );
               AddonSpeech.speakExact(var7, "Фух, отлично побегали в салки! Лапки аж горят, хехе!", "радость", 4, null, var8.getEyePosition());
               awardCoopXp(var0, var4.level, var7, var8, 12);
               var3.remove();
            } else if (var7.distanceToSqr(var8) <= 2.9 && var1 - var4.lastSwapTick >= 45L) {
               UUID var9 = var4.runnerUuid;
               var4.runnerUuid = var4.chaserUuid;
               var4.chaserUuid = var9;
               var4.swaps++;
               var4.lastSwapTick = var1;
               var4.nextRunPickTick = var1;
               var4.runTarget = findSafeTagSpot(var4.level, var8, var7);
               var4.level.playSound(null, var7.blockPosition(), SoundEvents.CAT_PURREOW, SoundSource.NEUTRAL, 0.65F, 1.25F);
               var4.level.sendParticles(ParticleTypes.HAPPY_VILLAGER, var7.getX(), var7.getY() + 1.3, var7.getZ(), 5, 0.3, 0.3, 0.3, 0.05);
               if (var4.swaps <= 2) {
                  AddonSpeech.speakExact(var8, "Поймал! Хехе, теперь ты водишь, догоняй!", "радость", 9, null, var7.getEyePosition());
               }
            } else {
               if (var1 >= var4.nextRunPickTick || var4.runTarget == null || var7.position().distanceToSqr(var4.runTarget) <= 3.5) {
                  var4.runTarget = findSafeTagSpot(var4.level, var7, var8);
                  var4.nextRunPickTick = var1 + 42L;
               }

               if (var1 % 4L == 0L) {
                  if (var4.runTarget != null) {
                     var7.getNavigation().moveTo(var4.runTarget.x, var4.runTarget.y, var4.runTarget.z, 1.32);
                  }

                  var8.getNavigation().moveTo(var7, 1.35);
               }
            }
         }
      }
   }

   private static Vec3 findSafeTagSpot(ServerLevel var0, BoryaEntity var1, BoryaEntity var2) {
      double var3 = Math.atan2(var1.getZ() - var2.getZ(), var1.getX() - var2.getX());

      for (int var5 = 0; var5 < 10; var5++) {
         double var6 = var5 < 5 ? (RNG.nextDouble() - 0.5) * 1.6 : RNG.nextDouble() * Math.PI * 2.0;
         double var8 = var3 + var6;
         double var10 = 5.5 + RNG.nextDouble() * 3.5;
         int var12 = (int)Math.floor(var1.getX() + Math.cos(var8) * var10);
         int var13 = (int)Math.floor(var1.getZ() + Math.sin(var8) * var10);
         int var14 = var1.blockPosition().getY();

         for (int var15 = 2; var15 >= -2; var15--) {
            BlockPos var16 = new BlockPos(var12, var14 + var15, var13);
            if (var0.isLoaded(var16)) {
               BlockState var17 = var0.getBlockState(var16.below());
               BlockState var18 = var0.getBlockState(var16);
               BlockState var19 = var0.getBlockState(var16.above());
               if (!var17.getCollisionShape(var0, var16.below()).isEmpty()
                  && var0.getFluidState(var16.below()).isEmpty()
                  && var18.getCollisionShape(var0, var16).isEmpty()
                  && var0.getFluidState(var16).isEmpty()
                  && var19.getCollisionShape(var0, var16.above()).isEmpty()) {
                  return new Vec3(var16.getX() + 0.5, var16.getY(), var16.getZ() + 0.5);
               }
            }
         }
      }

      return var1.position().add(Math.cos(var3) * 5.0, 0.0, Math.sin(var3) * 5.0);
   }

   private static void scanForGiftOrPlay(MinecraftServer var0, long var1) {
      for (ServerLevel var4 : var0.getAllLevels()) {
         List var5 = CoreBugFixHooks.getLiveBoryasInLevel(var4);
         if (var5.size() >= 2) {
            ArrayList var6 = new ArrayList(var5.size());

            for (BoryaEntity var8 : var5) {
               if (isFreeForCuteSocial(var8)) {
                  var6.add(var8);
               }
            }

            if (var6.size() >= 2) {
               for (int var14 = 0; var14 < var6.size(); var14++) {
                  BoryaEntity var15 = (BoryaEntity)var6.get(var14);

                  for (int var9 = var14 + 1; var9 < var6.size(); var9++) {
                     BoryaEntity var10 = (BoryaEntity)var6.get(var9);
                     if (!(var15.distanceToSqr(var10) > 81.0)
                        && var15.onGround()
                        && var10.onGround()
                        && !(Math.abs(var15.getY() - var10.getY()) > 2.5)) {
                        String var11 = makePairKey(var15.getUUID(), var10.getUUID());
                        if (!BoryaSocialChatHelper.isPairInGrudge(var15.getUUID(), var10.getUUID())) {
                           if (AddonSkillsData.has(AddonSkill.COOP_GIFTS) && var1 >= GIFT_COOLDOWN.getOrDefault(var11, 0L) && !GIFT_JOBS.containsKey(var11)) {
                              int var12 = findGiftableSlot(var15);
                              if (var12 >= 0 && RNG.nextFloat() < 0.35F) {
                                 Item var17 = var15.bag().getItem(var12).getItem();
                                 GIFT_COOLDOWN.put(var11, var1 + 5400L + RNG.nextInt(3000));
                                 GIFT_JOBS.put(
                                    var11, new BoryaCoopSocialHelper.GiftJob(var11, var4, var15.getUUID(), var10.getUUID(), var12, var17, var1)
                                 );
                                 return;
                              }
                           }

                           if (var1 >= PLAY_COOLDOWN.getOrDefault(var11, 0L) && !TAG_GAMES.containsKey(var11)) {
                              BlockPos var16 = findNearbyWarmFire(var4, var15.blockPosition(), 6);
                              if (var16 != null && RNG.nextFloat() < 0.45F) {
                                 PLAY_COOLDOWN.put(var11, var1 + 6200L + RNG.nextInt(2800));
                                 Vec3 var13 = Vec3.atCenterOf(var16);
                                 var15.getNavigation().moveTo(var13.x + 1.2, var13.y, var13.z, 1.05);
                                 var10.getNavigation().moveTo(var13.x - 1.2, var13.y, var13.z, 1.05);
                                 var4.sendParticles(ParticleTypes.HEART, var13.x, var13.y + 1.2, var13.z, 5, 0.4, 0.3, 0.4, 0.02);
                                 AddonSpeech.speakExact(var15, "О, давай у костра погреемся вдвоём!", "радость", 9, null, var10.getEyePosition());
                                 BoryaSocialChatHelper.scheduleOneOffReply(
                                    var4,
                                    var10.getUUID(),
                                    var15.getUUID(),
                                    "Ага, тепло тут, самое то после беготни!",
                                    "радость",
                                    9,
                                    15,
                                    true,
                                    var1 + 60L
                                 );
                                 awardCoopXp(var0, var4, var15, var10, 10);
                                 return;
                              }

                              if (RNG.nextFloat() < 0.28F) {
                                 startTagGame(var0, var4, var15, var10, var1);
                                 return;
                              }
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private static void tickCoopPerks(MinecraftServer var0, long var1) {
      boolean var3 = AddonSkillsData.has(AddonSkill.COOP_LOOT_ASSIST);
      boolean var4 = AddonSkillsData.has(AddonSkill.COOP_TEAM_AURA);
      boolean var5 = AddonSkillsData.isDiscovered(AddonBranch.COOP);
      Iterator var6 = var0.getAllLevels().iterator();

      while (true) {
         ServerLevel var7;
         ArrayList var9;
         label173:
         while (true) {
            if (!var6.hasNext()) {
               return;
            }

            var7 = (ServerLevel)var6.next();
            List var8 = CoreBugFixHooks.getLiveBoryasInLevel(var7);
            if (var8.size() >= 2) {
               var9 = new ArrayList(var8.size());

               for (BoryaEntity var11 : var8) {
                  if (var11.isAlive() && !var11.погиб()) {
                     var9.add(var11);
                  }
               }

               if (var9.size() >= 2) {
                  if (var5 && var1 % 400L == 17L && var7.players().size() >= 2 && ((BoryaEntity)var9.get(0)).distanceToSqr((Entity)var9.get(1)) <= 256.0
                     )
                   {
                     awardCoopXp(var0, var7, (BoryaEntity)var9.get(0), (BoryaEntity)var9.get(1), 4);
                  }

                  if (var3) {
                     for (BoryaEntity var22 : var9) {
                        if (isFreeForCuteSocial(var22) && var22.bag() != null && var1 >= TEAM_LOOT_COOLDOWN.getOrDefault(var22.getUUID(), 0L)) {
                           boolean var12 = false;

                           for (BoryaEntity var14 : var9) {
                              if (var14 != var22 && var14.distanceToSqr(var22) <= 144.0) {
                                 AddonBoryaState.Data var15 = AddonBoryaState.of(var14);
                                 boolean var16 = var15 != null && var15.activeOrder != null && var15.activeOrder != AddonBoryaState.Order.NONE;
                                 if (var16 || var14.getTarget() != null || CreeperRepairHelper.isRepairing(var14)) {
                                    var12 = true;
                                    break;
                                 }
                              }
                           }

                           if (var12) {
                              List var25 = var7.getEntitiesOfClass(
                                 ItemEntity.class,
                                 var22.getBoundingBox().inflate(7.0),
                                 var0x -> var0x != null && var0x.isAlive() && !var0x.getItem().isEmpty() && var0x.getAge() >= 10
                              );
                              int var27 = 0;

                              for (ItemEntity var31 : var25) {
                                 ItemStack var17 = var31.getItem().copy();
                                 int var18 = var17.getCount();
                                 insertIntoContainer(var22.bag(), var17);
                                 int var19 = var18 - var17.getCount();
                                 if (var19 > 0) {
                                    var27 += var19;
                                    if (var17.isEmpty()) {
                                       var31.discard();
                                    } else {
                                       var31.setItem(var17);
                                    }

                                    if (var27 >= 8) {
                                       break;
                                    }
                                 }
                              }

                              if (var27 > 0) {
                                 TEAM_LOOT_COOLDOWN.put(var22.getUUID(), var1 + 300L);
                                 var22.swing(InteractionHand.MAIN_HAND);
                                 var7.playSound(null, var22.blockPosition(), SoundEvents.ITEM_PICKUP, SoundSource.NEUTRAL, 0.7F, 1.2F);
                                 AddonSpeech.speakExact(
                                    var22, "Ты добываешь, я собираю (" + var27 + " шт.)! Идеальная команда!", "радость", 9, null, var22.getEyePosition()
                                 );
                                 awardCoopXp(var0, var7, var22, null, 10);
                              }
                           }
                        }
                     }
                  }

                  if (var4 && var1 % 160L == 17L) {
                     break;
                  }
               }
            }
         }

         for (int var21 = 0; var21 < var9.size(); var21++) {
            for (int var23 = var21 + 1; var23 < var9.size(); var23++) {
               BoryaEntity var24 = (BoryaEntity)var9.get(var21);
               BoryaEntity var26 = (BoryaEntity)var9.get(var23);
               if (var24.distanceToSqr(var26) <= 100.0) {
                  boolean var28 = findNearbyWarmFire(var7, var24.blockPosition(), 7) != null;

                  for (ServerPlayer var32 : var7.players()) {
                     if (var32.distanceToSqr(var24) <= 144.0) {
                        if (var28) {
                           var32.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 120, 0, true, false));
                        } else {
                           var32.addEffect(new MobEffectInstance(MobEffects.SPEED, 160, 0, true, false));
                        }
                     }
                  }
                  break label173;
               }
            }
         }
      }
   }

   private static boolean isFreeForCuteSocial(BoryaEntity var0) {
      if (var0 == null || !var0.isAlive() || var0.isRemoved() || var0.погиб() || var0.вОбмороке()) {
         return false;
      } else if (var0.isSleeping() || var0.isPassenger() || var0.isInWater() || var0.getTarget() != null) {
         return false;
      } else {
         return PortalAndDimensionHelper.isEnteringPortal(var0) || BoryaPortalAndSleepHelper.isSleepActive(var0)
            ? false
            : !CoreBugFixHooks.isPhase8ExclusiveActive(var0) && !BoryaSocialChatHelper.isInConversation(var0) && !isCoopActivityActive(var0);
      }
   }

   private static int findGiftableSlot(BoryaEntity var0) {
      Container var1 = var0.bag();
      if (var1 == null) {
         return -1;
      }

      int var2 = 0;
      int var3 = -1;
      int var4 = -1;

      for (int var5 = 0; var5 < var1.getContainerSize(); var5++) {
         ItemStack var6 = var1.getItem(var5);
         if (!var6.isEmpty()) {
            Item var7 = var6.getItem();
            if (var6.is(ItemTags.FLOWERS)) {
               var3 = var5;
            }

            if (var7 == Items.COOKED_SALMON
               || var7 == Items.COOKED_COD
               || var7 == Items.COOKIE
               || var7 == Items.SWEET_BERRIES
               || var7 == Items.PUMPKIN_PIE
               || var7 == Items.APPLE
               || var7 == Items.BREAD) {
               var2 += var6.getCount();
               if (var4 < 0) {
                  var4 = var5;
               }
            }
         }
      }

      return var4 >= 0 && var2 >= 3 ? var4 : var3;
   }

   private static boolean insertIntoContainer(Container var0, ItemStack var1) {
      if (var0 != null && var1 != null && !var1.isEmpty()) {
         int var2 = AddonBoryaState.mainBagLimit(var0);

         for (int var3 = 0; var3 < var2; var3++) {
            ItemStack var4 = var0.getItem(var3);
            int var5 = Math.min(var4.getMaxStackSize(), var0.getMaxStackSize());
            if (!var4.isEmpty() && ItemStack.isSameItemSameComponents(var4, var1) && var4.getCount() < var5) {
               int var6 = var5 - var4.getCount();
               int var7 = Math.min(var6, var1.getCount());
               var4.grow(var7);
               var1.shrink(var7);
               var0.setItem(var3, var4);
               var0.setChanged();
               if (var1.isEmpty()) {
                  return true;
               }
            }
         }

         for (int var8 = 0; var8 < var2; var8++) {
            if (var0.getItem(var8).isEmpty() && var0.canPlaceItem(var8, var1)) {
               int var9 = Math.min(var1.getCount(), Math.min(var1.getMaxStackSize(), var0.getMaxStackSize()));
               var0.setItem(var8, var1.split(var9));
               var0.setChanged();
               if (var1.isEmpty()) {
                  return true;
               }
            }
         }

         return var1.isEmpty();
      } else {
         return false;
      }
   }

   private static BlockPos findNearbyWarmFire(ServerLevel var0, BlockPos var1, int var2) {
      return CoreBugFixHooks.findBlockEntityNearby(
         var0,
         var1,
         var2,
         2,
         2,
         var0x -> {
            if (!(var0x instanceof CampfireBlockEntity) && !(var0x instanceof AbstractFurnaceBlockEntity)) {
               return false;
            }

            BlockState var1x = var0x.getBlockState();
            return var1x.getBlock() instanceof CampfireBlock && Boolean.TRUE.equals(var1x.getValue(CampfireBlock.LIT))
               || (var1x.getBlock() instanceof FurnaceBlock || var1x.getBlock() instanceof SmokerBlock)
                  && Boolean.TRUE.equals(var1x.getValue(FurnaceBlock.LIT));
         }
      );
   }

   private static String makePairKey(UUID var0, UUID var1) {
      String var2 = var0.toString();
      String var3 = var1.toString();
      return var2.compareTo(var3) <= 0 ? var2 + "|" + var3 : var3 + "|" + var2;
   }

   private static final class CourierJob {
      final ServerLevel level;
      final UUID boryaUuid;
      final UUID senderUuid;
      final String senderName;
      final UUID targetUuid;
      final String targetName;
      ItemStack parcel;
      boolean returning;
      long startTick;
      long expireTick;

      CourierJob(ServerLevel var1, UUID var2, UUID var3, String var4, UUID var5, String var6, ItemStack var7, long var8) {
         this.level = var1;
         this.boryaUuid = var2;
         this.senderUuid = var3;
         this.senderName = var4;
         this.targetUuid = var5;
         this.targetName = var6;
         this.parcel = var7;
         this.returning = false;
         this.startTick = var8;
         this.expireTick = var8 + 900L;
      }
   }

   private static final class GiftJob {
      final String pairKey;
      final ServerLevel level;
      final UUID giverUuid;
      final UUID receiverUuid;
      final int giverBagSlot;
      final Item expectedItem;
      long expireTick;

      GiftJob(String var1, ServerLevel var2, UUID var3, UUID var4, int var5, Item var6, long var7) {
         this.pairKey = var1;
         this.level = var2;
         this.giverUuid = var3;
         this.receiverUuid = var4;
         this.giverBagSlot = var5;
         this.expectedItem = var6;
         this.expireTick = var7 + 220L;
      }
   }

   private static final class HitRecord {
      final UUID boryaUuid;
      final long tick;

      HitRecord(UUID var1, long var2) {
         this.boryaUuid = var1;
         this.tick = var2;
      }
   }

   private static final class TagGame {
      final String pairKey;
      final ServerLevel level;
      UUID runnerUuid;
      UUID chaserUuid;
      Vec3 runTarget;
      int swaps;
      long lastSwapTick;
      long nextRunPickTick;
      long endTick;

      TagGame(String var1, ServerLevel var2, UUID var3, UUID var4, long var5) {
         this.pairKey = var1;
         this.level = var2;
         this.runnerUuid = var3;
         this.chaserUuid = var4;
         this.swaps = 0;
         this.lastSwapTick = var5;
         this.nextRunPickTick = var5;
         this.endTick = var5 + 260L;
      }
   }
}

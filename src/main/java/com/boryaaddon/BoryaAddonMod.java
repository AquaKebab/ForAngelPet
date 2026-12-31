package com.boryaaddon;

import com.boryaaddon.ai.AddonBoryaState;
import com.boryaaddon.ai.AddonObserver;
import com.boryaaddon.ai.AddonSpeech;
import com.boryaaddon.ai.BoryaChatTriggers;
import com.boryaaddon.ai.BuddyLifeHelper;
import com.boryaaddon.ai.CoreBugFixHooks;
import com.boryaaddon.ai.DragonFightHelper;
import com.boryaaddon.ai.ElytraFlightHelper;
import com.boryaaddon.ai.FriendshipPerks;
import com.boryaaddon.ai.GardenWorkLogic;
import com.boryaaddon.ai.HumanCombatAndCreeper;
import com.boryaaddon.ai.PiglinBarterHelper;
import com.boryaaddon.ai.PortalAndDimensionHelper;
import com.boryaaddon.ai.RainWaterHelper;
import com.boryaaddon.ai.SpeechFormatHelper;
import com.boryaaddon.command.AddonCommands;
import com.boryaaddon.network.AddonNetworking;
import com.boryaaddon.skills.AddonBranch;
import com.boryaaddon.skills.AddonSkill;
import com.boryaaddon.skills.AddonSkillsData;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.stream.Stream;
import net.donila.friend.entity.BoryaEntity;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents.AfterDamage;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents.AfterDeath;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents.AllowDeath;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents.ServerStopped;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents.After;
import net.fabricmc.fabric.api.message.v1.ServerMessageEvents;
import net.fabricmc.fabric.api.message.v1.ServerMessageEvents.ChatMessage;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents.Join;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.cow.AbstractCow;
import net.minecraft.world.entity.animal.sheep.Sheep;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.SweetBerryBushBlock;
import net.minecraft.world.entity.animal.goat.Goat;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class BoryaAddonMod implements ModInitializer {
   public static final String MOD_ID = "boryaaddon";
   public static final Logger LOGGER = LoggerFactory.getLogger("boryaaddon");
   public static volatile BiConsumer<AddonBranch, Integer> clientTierSeenSender = null;

   public static Identifier id(String var0) {
      return Identifier.fromNamespaceAndPath("boryaaddon", var0);
   }

   public void onInitialize() {
      AddonNetworking.registerCommon();
      CommandRegistrationCallback.EVENT.register((CommandRegistrationCallback)(var0, var1, var2) -> AddonCommands.register(var0));
      ServerLifecycleEvents.SERVER_STARTED.register(AddonSkillsData::loadForServer);
      ServerLifecycleEvents.SERVER_STOPPED.register((ServerStopped)var0 -> {
         AddonSkillsData.clearOnServerStop();
         AddonBoryaState.clearAll();
         AddonSpeech.clearAll();
         BoryaChatTriggers.clearAll();
         ElytraFlightHelper.clearAll();
         PortalAndDimensionHelper.clearAll();
         DragonFightHelper.clearAll();
         PiglinBarterHelper.clearAll();
         HumanCombatAndCreeper.clearAll();
         RainWaterHelper.clearAll();
         SpeechFormatHelper.clearAll();
      });
      ServerMessageEvents.CHAT_MESSAGE.register((ChatMessage)(var0, var1, var2) -> {
         String var3 = var0.signedContent();
         if (var3 == null || var3.isBlank()) {
            var3 = var0.decoratedContent().getString();
         }

         BoryaChatTriggers.onPlayerChat(var1, var3);
      });
      ServerPlayConnectionEvents.JOIN.register((Join)(var0, var1, var2) -> {
         AddonSkillsData var3 = AddonSkillsData.get(var2);
         if (var3 != null) {
            AddonNetworking.syncTo(var0.player, var3);
         }
      });
      this.registerGameplayHooks();
      preloadModClasses(false);
      LOGGER.info("Боря: 6 Веток (Дополнение) загружен! Ветки: Животноводство, Садовничество, Рыбалка, Дружба, Ад и Энд.");
   }

   public static void preloadModClasses(boolean var0) {
      FabricLoader.getInstance().getModContainer("boryaaddon").ifPresent(var1 -> {
         ClassLoader var2 = BoryaAddonMod.class.getClassLoader();
         int var3 = 0;

         for (Path var5 : var1.getRootPaths()) {
            Path var6 = var5.resolve("com").resolve("boryaaddon");
            if (Files.isDirectory(var6)) {
               try (Stream var7 = Files.walk(var6)) {
                  for (Path var9 : var7.toList()) {
                     if (Files.isRegularFile(var9)) {
                        String var10 = var5.relativize(var9).toString().replace('\\', '/');
                        if (var10.endsWith(".class")) {
                           String var11 = var10.substring(0, var10.length() - 6).replace('/', '.');
                           if (!var11.startsWith("com.boryaaddon.mixin.") && (var0 || !var11.startsWith("com.boryaaddon.client."))) {
                              try {
                                 Class.forName(var11, false, var2);
                                 var3++;
                              } catch (Throwable var14) {
                              }
                           }
                        }
                     }
                  }
               } catch (Throwable var16) {
               }
            }
         }

         LOGGER.info("boryaaddon: предзагружено {} классов (client={})", var3, var0);
      });
   }

   private void registerGameplayHooks() {
      UseEntityCallback.EVENT
         .register(
            (UseEntityCallback)(var0, var1, var2, var3, var4) -> {
               if (var1 instanceof ServerLevel var5 && var0 instanceof ServerPlayer var6) {
                  if (var3 instanceof BoryaEntity var7 && var2 == InteractionHand.MAIN_HAND && !var7.вОбмороке() && !var7.isSleeping() && !var7.неДоРазговоров()) {
                     ItemStack var8 = var6.getMainHandItem();
                     if (!var6.isShiftKeyDown()
                        && (
                           var8.is(Items.COD)
                              || var8.is(Items.COOKED_COD)
                              || var8.is(Items.SALMON)
                              || var8.is(Items.COOKED_SALMON)
                              || var8.is(Items.TROPICAL_FISH)
                        )) {
                        AddonObserver.onPlayerFedFish(var7, var5, var6);
                     }

                     if (!var6.isShiftKeyDown() && var8.isEmpty()) {
                        long var14 = var5.getGameTime();
                        AddonBoryaState.Data var11 = AddonBoryaState.of(var7);
                        if (var14 >= var11.nextPetReactTick) {
                           var11.nextPetReactTick = var14 + 80L;
                           var11.pendingPetPlayerId = var6.getUUID();
                           var11.pendingPetIsCrouch = false;
                           var11.pendingPetExpiresTick = var14 + 40L;
                           AddonObserver.onFriendshipMoment(var7, var5, 1, false);
                        }

                        return InteractionResult.PASS;
                     }
                  }

                  BoryaEntity var12 = findNearBorya(var5, var0, 24.0);
                  if (var3 instanceof Animal var13 && var12 != null) {
                     ItemStack var9 = var0.getItemInHand(var2);
                     String var10 = null;
                     if (var13 instanceof Sheep && var9.is(Items.SHEARS)) {
                        var10 = "shear";
                     } else if ((var13 instanceof AbstractCow || var13 instanceof Goat) && var9.is(Items.BUCKET)) {
                        var10 = "milk";
                     } else if (var13.isFood(var9)) {
                        var10 = "feed";
                     }

                     if (var10 != null) {
                        AddonObserver.onPlayerHerdAction(var12, var5, var13, var10);
                     }
                  }

                  return InteractionResult.PASS;
               } else {
                  return InteractionResult.PASS;
               }
            }
         );
      UseBlockCallback.EVENT
         .register(
            (UseBlockCallback)(var0, var1, var2, var3) -> {
               if (var1 instanceof ServerLevel var4) {
                  BoryaEntity var5 = findNearBorya(var4, var0, 24.0);
                  if (var5 == null) {
                     return InteractionResult.PASS;
                  }

                  ItemStack var6 = var0.getItemInHand(var2);
                  BlockPos var7 = var3.getBlockPos();
                  BlockState var8 = var4.getBlockState(var7);
                  String var9 = null;
                  if (!var6.is(Items.BONE_MEAL) || !(var8.getBlock() instanceof CropBlock) && !(var8.getBlock() instanceof SweetBerryBushBlock)
                     )
                   {
                     if (GardenWorkLogic.isPlantableSeed(var6)
                        && var8.is(Blocks.FARMLAND)
                        && var4.getBlockState(var7.above()).isAir()) {
                        var9 = "plant";
                     } else if (var6.getItem() instanceof HoeItem
                        && (var8.is(Blocks.DIRT) || var8.is(Blocks.GRASS_BLOCK))
                        && var4.getBlockState(var7.above()).isAir()) {
                        var9 = "till";
                     } else if (var8.getBlock() instanceof SweetBerryBushBlock && (Integer)var8.getValue(SweetBerryBushBlock.AGE) >= 2) {
                        var9 = "harvest";
                     }
                  } else {
                     var9 = "bonemeal";
                  }

                  if (var9 != null) {
                     AddonObserver.onPlayerGardenAction(var5, var4, var7, var9);
                  }

                  return InteractionResult.PASS;
               } else {
                  return InteractionResult.PASS;
               }
            }
         );
      PlayerBlockBreakEvents.AFTER.register((After)(var0, var1, var2, var3, var4) -> {
         if (var0 instanceof ServerLevel var5) {
            BoryaEntity var6 = findNearBorya(var5, var1, 24.0);
            if (GardenWorkLogic.isMatureCrop(var3) && var6 != null) {
               AddonObserver.onPlayerGardenAction(var6, var5, var2, "harvest");
            }
         }
      });
      ServerLivingEntityEvents.ALLOW_DEATH
         .register((AllowDeath)(var0, var1, var2) -> !(var0 instanceof ServerPlayer var3 && FriendshipPerks.trySoulboundSave(var3, var1)));
      ServerLivingEntityEvents.AFTER_DEATH.register((AfterDeath)(var0, var1) -> {
         BuddyLifeHelper.onAfterMobDeath(var0, var1);
         if (var0.level() instanceof ServerLevel var3) {
            if (var0 instanceof ServerPlayer var4 && AddonSkillsData.has(AddonSkill.FRIEND_SOULBOUND)) {
               BoryaEntity var10 = findNearBorya(var3, var4, 36.0);
               if (var10 != null && !var10.isSleeping()) {
                  AddonBoryaState.Data var12 = AddonBoryaState.of(var10);
                  var12.rescueDeathPos = var4.blockPosition().immutable();
                  var12.rescueDeathDim = var3.dimension();
                  var12.rescueOwnerUuid = var4.getUUID();
                  var12.rescueUntilTick = var3.getGameTime() + 6000L;
                  AddonSpeech.speakExact(var10, "НЕЕЕТ! держись, я твои вещи соберу и посторожу!", "урон", 5, (String)null, var4.position());
               }

               return;
            }

            if (var0 instanceof Monster) {
               if (var1.getEntity() instanceof ServerPlayer var5) {
                  BoryaEntity var6 = findNearBorya(var3, var5, 16.0);
                  if (var6 != null) {
                     AddonObserver.onFriendshipMoment(var6, var3, 2, true);
                     if (AddonSkillsData.has(AddonSkill.FRIEND_SOULBOUND)) {
                        var5.giveExperiencePoints(3);
                     }
                  }
               } else if (var1.getEntity() instanceof BoryaEntity var9) {
                  List var11 = var3.getEntitiesOfClass(ServerPlayer.class, var9.getBoundingBox().inflate(16.0));
                  if (!var11.isEmpty()) {
                     AddonObserver.onFriendshipMoment(var9, var3, 2, true);
                  }
               }
            }
         }
      });
      ServerLivingEntityEvents.AFTER_DAMAGE
         .register((AfterDamage)(var0, var1, var2, var3, var4) -> HumanCombatAndCreeper.onAfterMobDamage(var0, var1, var2, var3, var4));
   }

   private static void triggerComboCrit(ServerLevel var0, Monster var1, Vec3 var2, float var3, AddonBoryaState.Data var4, long var5) {
      var4.nextComboTick = var5 + 30L;
      float var7 = Math.max(2.5F, var3 * 0.35F);
      if (var1.isAlive() && var1.getHealth() > var7) {
         var1.setHealth(var1.getHealth() - var7);
      }

      Vec3 var8 = var1.position().subtract(var2);
      double var9 = Math.hypot(var8.x, var8.z);
      if (var9 > 0.01) {
         var1.setDeltaMovement(var8.x / var9 * 0.75, 0.28, var8.z / var9 * 0.75);
         var1.hurtMarked = true;
      }

      var0.sendParticles(ParticleTypes.SWEEP_ATTACK, var1.getX(), var1.getY() + 0.9, var1.getZ(), 1, 0.0, 0.0, 0.0, 0.0);
      var0.sendParticles(ParticleTypes.CRIT, var1.getX(), var1.getY() + 0.9, var1.getZ(), 12, 0.35, 0.35, 0.35, 0.15);
      var0.playSound((Player)null, var1.blockPosition(), SoundEvents.PLAYER_ATTACK_CRIT, SoundSource.PLAYERS, 0.9F, 1.15F);
   }

   private static BoryaEntity findNearBorya(ServerLevel var0, Entity var1, double var2) {
      return CoreBugFixHooks.findOwnedNearBorya(var0, var1, var2);
   }

   private static boolean isBoryaNearby(ServerLevel var0, Entity var1, double var2) {
      return findNearBorya(var0, var1, var2) != null;
   }
}

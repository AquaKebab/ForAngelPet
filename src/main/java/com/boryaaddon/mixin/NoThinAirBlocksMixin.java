package com.boryaaddon.mixin;

import com.boryaaddon.ai.AddonBoryaState;
import com.boryaaddon.ai.BoryaSmartBrain;
import com.boryaaddon.ai.CoreBugFixHooks;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.WalkerEntity;
import net.donila.friend.move.Move;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.ItemTags;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = WalkerEntity.class, priority = 1100, remap = false)
public abstract class NoThinAirBlocksMixin {
   private static final Map<UUID, Long> WALK_DIG_WINDOW_START = new ConcurrentHashMap<>();
   private static final Map<UUID, Integer> WALK_DIG_COUNT = new ConcurrentHashMap<>();
   private static final Map<UUID, BlockPos> LAST_WALK_DIG_POS = new ConcurrentHashMap<>();

   @Inject(method = "mine(Lnet/donila/friend/move/Move;)Z", at = @At("HEAD"), cancellable = true)
   private void boryaaddon$capUncommandedRouteTunneling(Move var1, CallbackInfoReturnable<Boolean> var2) {
      if (CoreBugFixHooks.shouldCancelMoveMineForVillager(this, var1)) {
         var2.setReturnValue(Boolean.FALSE);
      } else if (this instanceof BoryaEntity var3 && var1 != null) {
         if (!AddonBoryaState.hasAnyOrder(var3) && (var3.свояШахта() == null || !var3.свояШахта().вПоходе())) {
            if (var3.level() instanceof ServerLevel var13) {
               long var14 = var13.getGameTime();
               UUID var7 = var3.getUUID();
               long var8 = WALK_DIG_WINDOW_START.getOrDefault(var7, 0L);
               if (var14 - var8 > 200L) {
                  WALK_DIG_WINDOW_START.put(var7, var14);
                  WALK_DIG_COUNT.put(var7, 0);
                  LAST_WALK_DIG_POS.remove(var7);
               }

               BlockPos var10 = var1.to();
               BlockPos var11 = LAST_WALK_DIG_POS.get(var7);
               int var12 = WALK_DIG_COUNT.getOrDefault(var7, 0);
               if (var10 != null && !var10.equals(var11)) {
                  WALK_DIG_COUNT.put(var7, ++var12);
                  LAST_WALK_DIG_POS.put(var7, var10);
               }

               if (var12 > 3) {
                  var3.getNavigation().stop();
                  var2.setReturnValue(false);
               }
            }
         }
      }
   }

   @Inject(method = "dryShaft(Lnet/donila/friend/move/Move;)Z", at = @At("HEAD"), cancellable = true)
   private void boryaaddon$requireRealBlockForDryShaft(Move var1, CallbackInfoReturnable<Boolean> var2) {
      if (this instanceof BoryaEntity var3 && BoryaSmartBrain.countRealBuildingBlocks(var3) <= 0) {
         if (var3.level() instanceof ServerLevel var6) {
            BoryaSmartBrain.warnNoBlocks(var3, var6, "Хотел засыпать воду, но в мешке нет блоков!");
         }

         var2.setReturnValue(false);
      }
   }

   @Redirect(
      method = "dryShaft(Lnet/donila/friend/move/Move;)Z",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;setBlock(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;I)Z")
   )
   private boolean boryaaddon$consumeRealBlockInDryShaft(Level var1, BlockPos var2, BlockState var3, int var4) {
      if (this instanceof BoryaEntity var5 && !var3.isAir()) {
         BlockState var8 = BoryaSmartBrain.consumeRealBuildingBlock(var5);
         if (var8 == null) {
            if (var1 instanceof ServerLevel var7) {
               BoryaSmartBrain.warnNoBlocks(var5, var7, "Блоки в мешке кончились — нечем засыпать!");
            }

            return false;
         } else {
            return var1.setBlock(var2, var8, var4);
         }
      } else {
         return var1.setBlock(var2, var3, var4);
      }
   }

   @Inject(method = "brick()Lnet/minecraft/world/item/ItemStack;", at = @At("RETURN"), cancellable = true)
   private void boryaaddon$preferSoftBrickOverLogs(CallbackInfoReturnable<ItemStack> var1) {
      if (this instanceof BoryaEntity var2) {
         ItemStack var5 = (ItemStack)var1.getReturnValue();
         if (var5 != null && !var5.isEmpty()) {
            if (var5.is(ItemTags.LOGS)) {
               ItemStack var4 = BoryaSmartBrain.pickBestScaffoldStack(var2, false);
               if (var4 != null && !var4.isEmpty()) {
                  var1.setReturnValue(var4);
               }
            }
         }
      }
   }
}

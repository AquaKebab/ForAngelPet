package com.boryaaddon.ai;

import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.МешокБори;
import net.donila.friend.skills.OpenSkills;
import net.donila.friend.task.ЗапасБлоков;
import net.minecraft.world.Container;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;

public final class BoryaNativePerks {
   public static final String AGILITY_5 = "ловк5";
   public static final String STAMINA_1 = "вын1";
   public static final String STAMINA_3 = "вын3";
   public static final String STAMINA_5 = "вын5";
   public static final String BAG_2 = "меш2";
   public static final String BAG_3 = "меш3";
   public static final String BAG_5 = "меш5";
   private static final Identifier MOD_STAMINA_HP = Identifier.fromNamespaceAndPath("boryaaddon", "borya_stamina_hp");
   private static final Identifier MOD_AGILITY_SPEED = Identifier.fromNamespaceAndPath("boryaaddon", "borya_agility_speed");

   private BoryaNativePerks() {
   }

   public static boolean has(String skillId) {
      return OpenSkills.открыт("borya", skillId);
   }

   public static void tickSecond(BoryaEntity borya, ServerLevel sl, AddonBoryaState.Data st, long now) {
      double bonusHp = has("вын5") ? 24.0 : (has("вын3") ? 14.0 : (has("вын1") ? 6.0 : 0.0));
      applyModifier(borya.getAttribute(Attributes.MAX_HEALTH), MOD_STAMINA_HP, bonusHp, Operation.ADD_VALUE);
      applyModifier(borya.getAttribute(Attributes.MOVEMENT_SPEED), MOD_AGILITY_SPEED, 0.0, Operation.ADD_MULTIPLIED_TOTAL);
      compactReserveBlockSlots(borya);
      if (has("вын1")) {
         double ene = borya.meters().value("энергия");
         if (ene < 0.96) {
            borya.meters().set("энергия", Math.min(1.0, ene + (has("вын3") ? 0.012 : 0.006)));
         }
      }

      if (has("вын3") && borya.getHealth() < borya.getMaxHealth() && borya.tickCount % 60 == 0) {
         double sat = borya.meters().value("сытость");
         if (sat > 0.25) {
            borya.heal(1.5F);
         }
      }

      if (has("меш3") && borya.tickCount % 160 == 0) {
         ItemStack main = borya.getMainHandItem();
         if (main.isDamageableItem() && main.getDamageValue() > 0 && sl.getRandom().nextFloat() < 0.35F) {
            main.setDamageValue(main.getDamageValue() - 1);
         }

         double sat = borya.meters().value("сытость");
         if (sat < 0.9) {
            borya.meters().set("сытость", Math.min(1.0, sat + 0.008));
         }
      }

      if (has("меш5") && borya.tickCount % 200 == 0 && !borya.isSleeping() && AddonBoryaState.countOccupiedSlots(borya.bag()) >= 21) {
         boolean reserveBlocksFull = borya.bag() instanceof МешокБори mb && mb.блоковВЯчейке() >= 128 && ЗапасБлоков.всего(borya) >= 128;
         BlockPos store = AddonBoryaState.findNearestStorageWithSpace(sl, borya.blockPosition(), 16);
         if (store != null) {
            Container cont = resolveContainer(sl, store);
            if (cont != null) {
               int moved = AddonBoryaState.depositMatchingToContainer(borya.bag(), cont, stack -> isOverflowMaterial(stack, reserveBlocksFull), 0);
               if (moved > 0) {
                  sl.sendParticles(
                     ParticleTypes.PORTAL, store.getX() + 0.5, store.getY() + 0.9, store.getZ() + 0.5, 6, 0.25, 0.2, 0.25, 0.05
                  );
               }
            }
         }
      }
   }

   private static void compactReserveBlockSlots(BoryaEntity borya) {
      if (borya.bag() instanceof МешокБори bag && bag.getContainerSize() > 36) {
         ItemStack s35 = bag.getItem(35);
         ItemStack s36 = bag.getItem(36);
         if (!s35.isEmpty() && !s36.isEmpty()) {
            if (ItemStack.isSameItemSameComponents(s35, s36)) {
               int space = s35.getMaxStackSize() - s35.getCount();
               if (space > 0) {
                  int move = Math.min(space, s36.getCount());
                  s35.grow(move);
                  s36.shrink(move);
                  if (s36.isEmpty()) {
                     bag.setItem(36, ItemStack.EMPTY);
                  }

                  bag.setChanged();
               }
            }
         }
      }
   }

   private static Container resolveContainer(ServerLevel sl, BlockPos pos) {
      BlockState bs = sl.getBlockState(pos);
      if (bs.getBlock() instanceof ChestBlock cb) {
         Container c = ChestBlock.getContainer(cb, bs, sl, pos, true);
         if (c != null) {
            return c;
         }
      }

      return sl.getBlockEntity(pos) instanceof Container cont ? cont : null;
   }

   public static void onBoryaMinedBlock(BoryaEntity borya, ServerLevel sl, BlockPos pos, BlockState minedState) {
      if (has("меш2") && borya != null && sl != null && pos != null && minedState != null) {
         ItemStack bonus = bonusDropForOre(minedState.getBlock());
         if (!bonus.isEmpty()) {
            if (sl.getRandom().nextFloat() < 0.4F) {
               ItemStack rem = borya.stow(bonus);
               if (!rem.isEmpty()) {
                  Block.popResource(sl, pos, rem);
               }

               ExperienceOrb.award(sl, Vec3.atCenterOf(pos), 2 + sl.getRandom().nextInt(3));
               sl.sendParticles(ParticleTypes.HAPPY_VILLAGER, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 7, 0.3, 0.3, 0.3, 0.05);
               sl.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 0.55F, 1.35F);
            }
         }
      }
   }

   private static ItemStack bonusDropForOre(Block b) {
      if (b == Blocks.COAL_ORE || b == Blocks.DEEPSLATE_COAL_ORE) {
         return new ItemStack(Items.COAL);
      } else if (b == Blocks.IRON_ORE || b == Blocks.DEEPSLATE_IRON_ORE) {
         return new ItemStack(Items.RAW_IRON);
      } else if (b == Blocks.GOLD_ORE || b == Blocks.DEEPSLATE_GOLD_ORE) {
         return new ItemStack(Items.RAW_GOLD);
      } else if (b == Blocks.COPPER_ORE || b == Blocks.DEEPSLATE_COPPER_ORE) {
         return new ItemStack(Items.RAW_COPPER);
      } else if (b == Blocks.DIAMOND_ORE || b == Blocks.DEEPSLATE_DIAMOND_ORE) {
         return new ItemStack(Items.DIAMOND);
      } else if (b == Blocks.EMERALD_ORE || b == Blocks.DEEPSLATE_EMERALD_ORE) {
         return new ItemStack(Items.EMERALD);
      } else if (b == Blocks.LAPIS_ORE || b == Blocks.DEEPSLATE_LAPIS_ORE) {
         return new ItemStack(Items.LAPIS_LAZULI, 2);
      } else if (b == Blocks.REDSTONE_ORE || b == Blocks.DEEPSLATE_REDSTONE_ORE) {
         return new ItemStack(Items.REDSTONE, 2);
      } else if (b == Blocks.NETHER_QUARTZ_ORE) {
         return new ItemStack(Items.QUARTZ);
      } else {
         return b == Blocks.NETHER_GOLD_ORE ? new ItemStack(Items.GOLD_NUGGET, 3) : ItemStack.EMPTY;
      }
   }

   private static boolean isOverflowMaterial(ItemStack st, boolean allowBuildingBlocks) {
      if (st.isEmpty() || st.isDamageableItem()) {
         return false;
      } else {
         return МешокБори.блок(st)
            ? allowBuildingBlocks
            : st.is(Items.COBBLED_DEEPSLATE)
               || st.is(Items.GRAVEL)
               || st.is(Items.ANDESITE)
               || st.is(Items.DIORITE)
               || st.is(Items.GRANITE)
               || st.is(Items.TUFF)
               || st.is(Items.NETHERRACK)
               || st.is(Items.RAW_COPPER)
               || st.is(Items.ROTTEN_FLESH);
      }
   }

   private static void applyModifier(AttributeInstance inst, Identifier id, double value, Operation op) {
      if (inst != null) {
         AttributeModifier existing = inst.getModifier(id);
         if (value <= 0.0) {
            if (existing != null) {
               inst.removeModifier(id);
            }
         } else if (existing == null || !(Math.abs(existing.comp_2449() - value) < 1.0E-4)) {
            if (existing != null) {
               inst.removeModifier(id);
            }

            inst.addPermanentModifier(new AttributeModifier(id, value, op));
         }
      }
   }
}

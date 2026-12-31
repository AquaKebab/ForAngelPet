package com.boryaaddon.ai;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.boat.Boat;
import net.minecraft.world.level.Level;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.server.MinecraftServer;

public final class DiaryEvents {
   private DiaryEvents() {
   }

   public static Player nearby(ServerLevel world, Entity source, double range) {
      if (source instanceof BoryaEntity borya) {
         UUID id = BoryaMultiplayerHelper.getOwnerUuid(borya);
         if (id != null) {
            ServerPlayer owner = world.getServer().method_3760().getPlayer(id);
            return owner != null
                  && owner.level() == world
                  && !owner.hasDisconnected()
                  && owner.isAlive()
                  && !owner.isSpectator()
                  && owner.distanceToSqr(source) <= range * range
               ? owner
               : null;
         }
      }

      return world.getNearestPlayer(source, range);
   }

   public static void record(BoryaEntity borya, ServerLevel world, ServerPlayer player, BoryaDiaryData data, Map<String, Long> chapters) {
      if (player != null && player.isAlive() && !player.isSpectator() && !player.hasDisconnected() && !player.isSleeping() && data.isBetaEnabled()) {
         MinecraftServer server = world.getServer();
         if (server != null && server.method_30002() != null) {
            long day = Math.max(1L, server.method_30002().getDayTime() / 24000L + 1L);
            boolean overworld = Level.OVERWORLD.equals(world.dimension());
            BlockPos here = borya.blockPosition();
            BlockPos there = player.blockPosition();
            boolean skyA = overworld && world.canSeeSky(here.above());
            boolean skyB = overworld && world.canSeeSky(there.above());
            Entity boat = borya.getRootVehicle();
            List<BoryaDiaryData.ChapterDef> added;
            synchronized (data) {
               boolean nearHome = overworld
                  && !chapters.containsKey("path_home")
                  && chapters.containsKey("nether_trip")
                  && chapters.containsKey("our_home")
                  && borya.дом() != null
                  && TargetedMineLogic.isNearHome(borya, here)
                  && TargetedMineLogic.isNearHome(borya, there);
               DiaryJourney.Scene scene = new DiaryJourney.Scene(
                  overworld,
                  Math.floorMod(world.getDayTime(), 24000),
                  Math.min(here.getY(), there.getY()),
                  Math.max(here.getY(), there.getY()),
                  skyA && skyB,
                  !world.isRaining(),
                  !skyA && !skyB,
                  boat instanceof Boat && player.getRootVehicle() == boat,
                  overworld && world.isThundering() && world.isRainingAt(here) && world.isRainingAt(there),
                  nearHome
               );
               DiaryJourney.Progress stats = new DiaryJourney.Progress(
                  DiaryJourney.Progress.daysTogether(day, data.getFirstMeetDay()),
                  data.getTotalPets(),
                  data.getTotalGifts(),
                  data.getMobsDefeated(),
                  data.getDiamondsFound(),
                  data.snapshotLiked().size(),
                  DiaryJourney.coreCount(chapters)
               );
               added = DiaryJourney.discover(stats, scene, chapters, day);
               if (added.isEmpty()) {
                  return;
               }

               data.setDirty();
            }

            String result = added.size() == 1 ? "«" + added.getFirst().title() + "»" : "Новых историй: " + added.size();
            world.playSound(null, here, SoundEvents.BOOK_PAGE_TURN, SoundSource.PLAYERS, 0.55F, 1.12F);
            player.sendSystemMessage(Component.literal("§6✦ §eДневник Бори §8» §f" + result + " §7(/boryadiary)"));
            BoryaDiaryData.sendSyncTo(player, false);
         }
      }
   }
}

package com.boryaaddon.ai;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.class_1297;
import net.minecraft.class_1657;
import net.minecraft.class_1690;
import net.minecraft.class_1937;
import net.minecraft.class_2338;
import net.minecraft.class_2561;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import net.minecraft.class_3417;
import net.minecraft.class_3419;
import net.minecraft.server.MinecraftServer;

public final class DiaryEvents {
   private DiaryEvents() {
   }

   public static class_1657 nearby(class_3218 world, class_1297 source, double range) {
      if (source instanceof BoryaEntity borya) {
         UUID id = BoryaMultiplayerHelper.getOwnerUuid(borya);
         if (id != null) {
            class_3222 owner = world.method_8503().method_3760().method_14602(id);
            return owner != null
                  && owner.method_37908() == world
                  && !owner.method_14239()
                  && owner.method_5805()
                  && !owner.method_7325()
                  && owner.method_5858(source) <= range * range
               ? owner
               : null;
         }
      }

      return world.method_18460(source, range);
   }

   public static void record(BoryaEntity borya, class_3218 world, class_3222 player, BoryaDiaryData data, Map<String, Long> chapters) {
      if (player != null && player.method_5805() && !player.method_7325() && !player.method_14239() && !player.method_6113() && data.isBetaEnabled()) {
         MinecraftServer server = world.method_8503();
         if (server != null && server.method_30002() != null) {
            long day = Math.max(1L, server.method_30002().method_8532() / 24000L + 1L);
            boolean overworld = class_1937.field_25179.equals(world.method_27983());
            class_2338 here = borya.method_24515();
            class_2338 there = player.method_24515();
            boolean skyA = overworld && world.method_8311(here.method_10084());
            boolean skyB = overworld && world.method_8311(there.method_10084());
            class_1297 boat = borya.method_5668();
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
                  Math.floorMod(world.method_8532(), 24000),
                  Math.min(here.method_10264(), there.method_10264()),
                  Math.max(here.method_10264(), there.method_10264()),
                  skyA && skyB,
                  !world.method_8419(),
                  !skyA && !skyB,
                  boat instanceof class_1690 && player.method_5668() == boat,
                  overworld && world.method_8546() && world.method_8520(here) && world.method_8520(there),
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

               data.method_80();
            }

            String result = added.size() == 1 ? "«" + added.getFirst().title() + "»" : "Новых историй: " + added.size();
            world.method_8396(null, here, class_3417.field_17481, class_3419.field_15248, 0.55F, 1.12F);
            player.method_43496(class_2561.method_43470("§6✦ §eДневник Бори §8» §f" + result + " §7(/boryadiary)"));
            BoryaDiaryData.sendSyncTo(player, false);
         }
      }
   }
}

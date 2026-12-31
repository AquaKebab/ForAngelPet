package com.boryaaddon.ai;

import com.mojang.authlib.GameProfile;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.Map.Entry;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.class_18;
import net.minecraft.class_2338;
import net.minecraft.class_2487;
import net.minecraft.class_2499;
import net.minecraft.class_2561;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import net.minecraft.class_3230;
import net.minecraft.class_18.class_8645;
import net.minecraft.class_7225.class_7874;
import net.minecraft.server.MinecraftServer;

public final class BoryaTrail extends class_18 {
   static final String DATA_ID = "borya_rescue_trail";
   static final class_8645<BoryaTrail> TYPE = new class_8645(BoryaTrail::new, BoryaTrail::read, null);
   static final class_3230<UUID> TICKET = class_3230.method_20628("borya_rescue", Comparator.naturalOrder(), 100);
   final Map<UUID, BoryaTrail.Point> points = new HashMap<>();
   private final Map<UUID, BoryaTrail.Confirmation> confirmations = new HashMap<>();

   static BoryaTrail get(MinecraftServer server) {
      return (BoryaTrail)server.method_30002().method_17983().method_17924(TYPE, "borya_rescue_trail");
   }

   static BoryaTrail read(class_2487 tag, class_7874 lookup) {
      BoryaTrail result = new BoryaTrail();
      class_2499 rows = tag.method_10554("trails", 10);

      for (int i = 0; i < rows.size(); i++) {
         class_2487 row = rows.method_10602(i);
         if (row.method_25928("owner")
            && row.method_25928("entity")
            && row.method_10573("x", 3)
            && row.method_10573("y", 3)
            && row.method_10573("z", 3)
            && row.method_10573("tick", 4)) {
            String dim = row.method_10558("dimension");
            int x = row.method_10550("x");
            int y = row.method_10550("y");
            int z = row.method_10550("z");
            if (!dim.isBlank() && dim.length() <= 512 && bounded(x, z) && y >= -2048 && y < 2048) {
               result.points.put(row.method_25926("owner"), new BoryaTrail.Point(row.method_25926("entity"), dim, x, y, z, row.method_10537("tick")));
            }
         }
      }

      return result;
   }

   static boolean bounded(int x, int z) {
      return x >= -30000000 && x < 30000000 && z >= -30000000 && z < 30000000;
   }

   public class_2487 method_75(class_2487 tag, class_7874 lookup) {
      class_2499 rows = new class_2499();

      for (Entry<UUID, BoryaTrail.Point> entry : this.points.entrySet()) {
         BoryaTrail.Point p = entry.getValue();
         class_2487 row = new class_2487();
         row.method_25927("owner", entry.getKey());
         row.method_25927("entity", p.entity());
         row.method_10582("dimension", p.dimension());
         row.method_10569("x", p.x());
         row.method_10569("y", p.y());
         row.method_10569("z", p.z());
         row.method_10544("tick", p.tick());
         rows.add(row);
      }

      tag.method_10566("trails", rows);
      return tag;
   }

   static String key(class_3218 world) {
      return world.method_27983().method_29177().toString();
   }

   static class_3218 world(MinecraftServer server, BoryaTrail.Point point) {
      for (class_3218 w : server.method_3738()) {
         if (key(w).equals(point.dimension())) {
            return w;
         }
      }

      return null;
   }

   static boolean soloHost(MinecraftServer server, UUID owner) {
      GameProfile host = server.method_43824();
      return !server.method_3816() && host != null && owner.equals(host.getId()) && server.method_3760().method_14574() == 1;
   }

   static UUID boundId(MinecraftServer server, UUID owner) {
      BoryaMultiplayerData data = BoryaMultiplayerData.get(server);
      BoryaMultiplayerData.Profile profile = data == null ? null : data.getByOwner(owner);
      return profile == null ? null : profile.boryaUuid;
   }

   static boolean matchesBinding(UUID player, UUID entity, UUID ownerTag, UUID accountEntity, boolean solo) {
      if (ownerTag != null && !player.equals(ownerTag)) {
         return false;
      } else {
         return accountEntity != null ? accountEntity.equals(entity) : ownerTag != null || solo;
      }
   }

   static boolean belongs(class_3222 player, BoryaEntity b) {
      if (!BoryaHotfix.registered(b)) {
         return false;
      } else {
         MinecraftServer server = player.method_51469().method_8503();
         if (b != null && !b.method_31481() && b.method_5805() && b.method_37908().method_8503() == server) {
            UUID owner = player.method_5667();
            return matchesBinding(owner, b.method_5667(), BoryaMultiplayerHelper.getOwnerUuid(b), boundId(server, owner), soloHost(server, owner));
         } else {
            return false;
         }
      }
   }

   static BoryaTrail.Point last(class_3222 player) {
      MinecraftServer server = player.method_51469().method_8503();
      UUID owner = player.method_5667();
      BoryaTrail.Point point = get(server).points.get(owner);
      if (point == null) {
         return null;
      }

      BoryaMultiplayerData data = BoryaMultiplayerData.get(server);
      UUID mapped = data == null ? null : data.getOwnerForBorya(point.entity());
      return !matchesBinding(owner, point.entity(), mapped, boundId(server, owner), soloHost(server, owner)) ? null : point;
   }

   static BoryaTrail.Point current(BoryaEntity b, class_3218 w) {
      class_2338 pos = b.method_24515();
      return new BoryaTrail.Point(
         b.method_5667(), key(w), pos.method_10263(), pos.method_10264(), pos.method_10260(), w.method_8503().method_30002().method_8510()
      );
   }

   static void observe(BoryaEntity b, class_3218 world) {
      if (b != null && world != null && world == b.method_37908() && !b.method_31481() && b.method_5805()) {
         MinecraftServer server = world.method_8503();
         if (server != null && server.method_30002() != null) {
            UUID owner = BoryaMultiplayerHelper.getOwnerUuid(b);
            if (owner == null) {
               GameProfile host = server.method_43824();
               if (host == null || !soloHost(server, host.getId())) {
                  return;
               }

               owner = host.getId();
            }

            UUID bound = boundId(server, owner);
            if (bound == null || bound.equals(b.method_5667())) {
               BoryaTrail state = get(server);
               state.remember(owner, current(b, world));
            }
         }
      }
   }

   void remember(UUID owner, BoryaTrail.Point now) {
      if (bounded(now.x(), now.z())) {
         this.confirmations.remove(owner);
         BoryaTrail.Point prev = this.points.get(owner);
         if (prev == null
            || !prev.entity().equals(now.entity())
            || !prev.dimension().equals(now.dimension())
            || prev.x() != now.x()
            || prev.y() != now.y()
            || prev.z() != now.z()
            || now.tick() < prev.tick()
            || now.tick() - prev.tick() >= 1200L) {
            this.points.put(owner, now);
            this.method_80();
         }
      }
   }

   boolean consume(UUID owner, UUID previous, long now) {
      BoryaTrail.Confirmation confirmation = this.confirmations.remove(owner);
      return confirmation != null
         && Objects.equals(previous, confirmation.previous())
         && now <= confirmation.deadline()
         && now >= confirmation.deadline() - 600L;
   }

   void arm(UUID owner, UUID previous, long now) {
      this.confirmations.put(owner, new BoryaTrail.Confirmation(previous, now + 600L));
   }

   static void offerReplacement(class_3222 player) {
      MinecraftServer server = player.method_51469().method_8503();
      get(server).arm(player.method_5667(), boundId(server, player.method_5667()), server.method_30002().method_8510());
      tell(player, "§eНапарник пока не найден. §7Чтобы создать нового Борю, повтори §f/boryareturn §7в течение 30 с. Вещи из старой сумки не перенесутся.");
   }

   static void tell(class_3222 player, String text) {
      player.method_43496(class_2561.method_43470("§6✦ §eБоря §8» §r" + text));
   }

   static boolean beacon(String text) {
      return "боря маяк".equals(text) || "маяк бори".equals(text) || "боря координаты".equals(text);
   }

   static String dimName(String key) {
      switch (key) {
         case "minecraft:the_nether":
            return "Незер";
         case "minecraft:overworld":
            return "Верхний мир";
         case "minecraft:the_end":
            return "Энд";
      }

      return key;
   }

   static String compass(long dx, long dz) {
      if (dx == 0L && dz == 0L) {
         return "на той же вертикали";
      }

      int octant = Math.floorMod((int)Math.round(Math.atan2(dx, -dz) * 4.0 / Math.PI), 8);

      return switch (octant) {
         case 0 -> "север";
         case 1 -> "северо-восток";
         case 2 -> "восток";
         case 3 -> "юго-восток";
         case 4 -> "юг";
         case 5 -> "юго-запад";
         case 6 -> "запад";
         default -> "северо-запад";
      };
   }

   static String describe(BoryaTrail.Point p, boolean live, String here, int px, int py, int pz, long now) {
      long dt = Math.max(0L, now - p.tick()) / 20L;
      String age = dt < 60L ? dt + " с" : (dt < 3600L ? dt / 60L + " мин" : dt / 3600L + " ч");
      String start = live ? "§aСейчас" : "§eПоследний след §7(" + age + " игрового времени назад)";
      String coords = " §8· §b" + dimName(p.dimension()) + " §8· §f" + p.x() + " " + p.y() + " " + p.z();
      if (!here.equals(p.dimension())) {
         return start + coords;
      }

      long dx = (long)p.x() - px;
      long dz = (long)p.z() - pz;
      long dy = (long)p.y() - py;
      String side = dy == 0L ? "" : (dy > 0L ? ", выше на " : ", ниже на ") + Math.abs(dy);
      String route = dx == 0L && dz == 0L && dy == 0L
         ? "рядом"
         : Math.round(Math.sqrt((double)dx * dx + (double)dz * dz + (double)dy * dy)) + " бл. · " + compass(dx, dz) + side;
      return start + coords + " §8· §7" + route;
   }

   static void show(class_3222 player, BoryaEntity b) {
      class_3218 w = player.method_51469();
      boolean live = b != null && belongs(player, b) && b.method_37908() instanceof class_3218;
      BoryaTrail.Point p = live ? current(b, (class_3218)b.method_37908()) : last(player);
      if (p == null) {
         tell(player, "§7Следов пока нет. Маяк запомнит Борю, когда вы встретитесь.");
      } else {
         class_2338 pos = player.method_24515();
         tell(player, describe(p, live, key(w), pos.method_10263(), pos.method_10264(), pos.method_10260(), w.method_8503().method_30002().method_8510()));
      }
   }

   private record Confirmation(UUID previous, long deadline) {
   }

   record Point(UUID entity, String dimension, int x, int y, int z, long tick) {
      int cx() {
         return this.x >> 4;
      }

      int cz() {
         return this.z >> 4;
      }
   }
}

package com.boryaaddon.ai;

import com.mojang.authlib.GameProfile;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.Map.Entry;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.TicketType;
import net.minecraft.world.level.saveddata.SavedData.Factory;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.server.MinecraftServer;

public final class BoryaTrail extends SavedData {
   static final String DATA_ID = "borya_rescue_trail";
   static final Factory<BoryaTrail> TYPE = new Factory(BoryaTrail::new, BoryaTrail::read, null);
   static final TicketType<UUID> TICKET = TicketType.create("borya_rescue", Comparator.naturalOrder(), 100);
   final Map<UUID, BoryaTrail.Point> points = new HashMap<>();
   private final Map<UUID, BoryaTrail.Confirmation> confirmations = new HashMap<>();

   static BoryaTrail get(MinecraftServer server) {
      return (BoryaTrail)server.overworld().getDataStorage().computeIfAbsent(TYPE, "borya_rescue_trail");
   }

   static BoryaTrail read(CompoundTag tag, Provider lookup) {
      BoryaTrail result = new BoryaTrail();
      ListTag rows = tag.getListOrEmpty("trails");

      for (int i = 0; i < rows.size(); i++) {
         CompoundTag row = rows.getCompoundOrEmpty(i);
         if (row.contains("owner")
            && row.contains("entity")
            && row.contains("x")
            && row.contains("y")
            && row.contains("z")
            && row.contains("tick")) {
            String dim = row.getStringOr("dimension", "");
            int x = row.getIntOr("x", 0);
            int y = row.getIntOr("y", 0);
            int z = row.getIntOr("z", 0);
            if (!dim.isBlank() && dim.length() <= 512 && bounded(x, z) && y >= -2048 && y < 2048) {
               result.points.put(row.read("owner", net.minecraft.core.UUIDUtil.CODEC).orElse(null), new BoryaTrail.Point(row.read("entity", net.minecraft.core.UUIDUtil.CODEC).orElse(null), dim, x, y, z, row.getLong("tick")));
            }
         }
      }

      return result;
   }

   static boolean bounded(int x, int z) {
      return x >= -30000000 && x < 30000000 && z >= -30000000 && z < 30000000;
   }

   public CompoundTag save(CompoundTag tag, Provider lookup) {
      ListTag rows = new ListTag();

      for (Entry<UUID, BoryaTrail.Point> entry : this.points.entrySet()) {
         BoryaTrail.Point p = entry.getValue();
         CompoundTag row = new CompoundTag();
         row.store("owner", net.minecraft.core.UUIDUtil.CODEC, entry.getKey());
         row.store("entity", net.minecraft.core.UUIDUtil.CODEC, p.entity());
         row.putString("dimension", p.dimension());
         row.putInt("x", p.x());
         row.putInt("y", p.y());
         row.putInt("z", p.z());
         row.putLong("tick", p.tick());
         rows.add(row);
      }

      tag.put("trails", rows);
      return tag;
   }

   static String key(ServerLevel world) {
      return world.dimension().identifier().toString();
   }

   static ServerLevel world(MinecraftServer server, BoryaTrail.Point point) {
      for (ServerLevel w : server.getAllLevels()) {
         if (key(w).equals(point.dimension())) {
            return w;
         }
      }

      return null;
   }

   static boolean soloHost(MinecraftServer server, UUID owner) {
      GameProfile host = server.getSingleplayerProfile();
      return !server.isDedicatedServer() && host != null && owner.equals(host.getId()) && server.getPlayerList().getPlayerCount() == 1;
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

   static boolean belongs(ServerPlayer player, BoryaEntity b) {
      if (!BoryaHotfix.registered(b)) {
         return false;
      } else {
         MinecraftServer server = player.level().getServer();
         if (b != null && !b.isRemoved() && b.isAlive() && b.level().getServer() == server) {
            UUID owner = player.getUUID();
            return matchesBinding(owner, b.getUUID(), BoryaMultiplayerHelper.getOwnerUuid(b), boundId(server, owner), soloHost(server, owner));
         } else {
            return false;
         }
      }
   }

   static BoryaTrail.Point last(ServerPlayer player) {
      MinecraftServer server = player.level().getServer();
      UUID owner = player.getUUID();
      BoryaTrail.Point point = get(server).points.get(owner);
      if (point == null) {
         return null;
      }

      BoryaMultiplayerData data = BoryaMultiplayerData.get(server);
      UUID mapped = data == null ? null : data.getOwnerForBorya(point.entity());
      return !matchesBinding(owner, point.entity(), mapped, boundId(server, owner), soloHost(server, owner)) ? null : point;
   }

   static BoryaTrail.Point current(BoryaEntity b, ServerLevel w) {
      BlockPos pos = b.blockPosition();
      return new BoryaTrail.Point(
         b.getUUID(), key(w), pos.getX(), pos.getY(), pos.getZ(), w.getServer().overworld().getGameTime()
      );
   }

   static void observe(BoryaEntity b, ServerLevel world) {
      if (b != null && world != null && world == b.level() && !b.isRemoved() && b.isAlive()) {
         MinecraftServer server = world.getServer();
         if (server != null && server.overworld() != null) {
            UUID owner = BoryaMultiplayerHelper.getOwnerUuid(b);
            if (owner == null) {
               GameProfile host = server.getSingleplayerProfile();
               if (host == null || !soloHost(server, host.getId())) {
                  return;
               }

               owner = host.getId();
            }

            UUID bound = boundId(server, owner);
            if (bound == null || bound.equals(b.getUUID())) {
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
            this.setDirty();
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

   static void offerReplacement(ServerPlayer player) {
      MinecraftServer server = player.level().getServer();
      get(server).arm(player.getUUID(), boundId(server, player.getUUID()), server.overworld().getGameTime());
      tell(player, "§eНапарник пока не найден. §7Чтобы создать нового Борю, повтори §f/boryareturn §7в течение 30 с. Вещи из старой сумки не перенесутся.");
   }

   static void tell(ServerPlayer player, String text) {
      player.sendSystemMessage(Component.literal("§6✦ §eБоря §8» §r" + text));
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

   static void show(ServerPlayer player, BoryaEntity b) {
      ServerLevel w = player.level();
      boolean live = b != null && belongs(player, b) && b.level() instanceof ServerLevel;
      BoryaTrail.Point p = live ? current(b, (ServerLevel)b.level()) : last(player);
      if (p == null) {
         tell(player, "§7Следов пока нет. Маяк запомнит Борю, когда вы встретитесь.");
      } else {
         BlockPos pos = player.blockPosition();
         tell(player, describe(p, live, key(w), pos.getX(), pos.getY(), pos.getZ(), w.getServer().overworld().getGameTime()));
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

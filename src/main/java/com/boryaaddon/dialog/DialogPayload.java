package com.boryaaddon.dialog;

import java.util.Objects;
import java.util.UUID;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.Identifier;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;

public record DialogPayload(int id, UUID uuid, int sequence, String dimension, String line) implements CustomPacketPayload {
   public static final int MAX_LINE = 512;
   public static final int MAX_DIM = 256;
   public static final Type<DialogPayload> TYPE = new Type(Identifier.fromNamespaceAndPath("boryaaddon", "coop_dialog_v1"));
   public static final StreamCodec<FriendlyByteBuf, DialogPayload> CODEC = StreamCodec.of((buf, packet) -> {
      buf.writeVarInt(packet.id());
      buf.writeUUID(packet.uuid());
      buf.writeVarInt(packet.sequence());
      buf.writeUtf(packet.dimension(), 256);
      buf.writeUtf(packet.line(), 512);
   }, buf -> new DialogPayload(buf.readVarInt(), buf.readUUID(), buf.readVarInt(), buf.readUtf(256), buf.readUtf(512)));

   public DialogPayload {
      Objects.requireNonNull(uuid);
      if (dimension.isBlank() || dimension.length() > 256) {
         throw new IllegalArgumentException("Invalid world");
      }

      if (line.length() > 512) {
         throw new IllegalArgumentException("Oversize dialogue");
      }
   }

   public static String limit(String line) {
      if (line != null && !line.isBlank()) {
         if (line.length() <= 512) {
            return line;
         }

         int end = 511;
         if (Character.isHighSurrogate(line.charAt(end - 1))) {
            end--;
         }

         return line.substring(0, end) + "…";
      } else {
         return "";
      }
   }

   public Type<DialogPayload> type() {
      return TYPE;
   }
}

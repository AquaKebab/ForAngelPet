package com.boryaaddon.dialog;

import java.util.Objects;
import java.util.UUID;
import net.minecraft.class_2540;
import net.minecraft.class_2960;
import net.minecraft.class_8710;
import net.minecraft.class_9139;
import net.minecraft.class_8710.class_9154;

public record DialogPayload(int id, UUID uuid, int sequence, String dimension, String line) implements class_8710 {
   public static final int MAX_LINE = 512;
   public static final int MAX_DIM = 256;
   public static final class_9154<DialogPayload> TYPE = new class_9154(class_2960.method_60655("boryaaddon", "coop_dialog_v1"));
   public static final class_9139<class_2540, DialogPayload> CODEC = class_9139.method_56437((buf, packet) -> {
      buf.method_10804(packet.id());
      buf.method_10797(packet.uuid());
      buf.method_10804(packet.sequence());
      buf.method_10788(packet.dimension(), 256);
      buf.method_10788(packet.line(), 512);
   }, buf -> new DialogPayload(buf.method_10816(), buf.method_10790(), buf.method_10816(), buf.method_10800(256), buf.method_10800(512)));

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

   public class_9154<DialogPayload> method_56479() {
      return TYPE;
   }
}

package com.boryaaddon.client;

import com.boryaaddon.dialog.DialogPayload;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

final class CoopDialogCache {
   private static final int TTL = 42;
   private static final int MAX_ENTRIES = 64;
   private final Map<Integer, CoopDialogCache.Entry> lines = new LinkedHashMap<>();
   private Object world;
   private int now;

   void changeWorld(Object next) {
      if (this.world != next) {
         this.world = next;
         this.lines.clear();
         this.now = 0;
      }
   }

   void tick(Object current) {
      this.changeWorld(current);
      this.now++;
      if (!this.lines.isEmpty()) {
         this.lines.values().removeIf(entry -> this.now - entry.seen() >= 42);
      }
   }

   void receive(Object current, DialogPayload packet) {
      if (current != null && current == this.world) {
         CoopDialogCache.Entry old = this.lines.get(packet.id());
         if (old != null && old.packet().uuid().equals(packet.uuid())) {
            int diff = packet.sequence() - old.packet().sequence();
            if (diff < 0 || diff == 0 && old.packet().line().isEmpty()) {
               return;
            }
         }

         this.lines.remove(packet.id());
         if (this.lines.size() >= 64) {
            this.lines.remove(this.lines.keySet().iterator().next());
         }

         this.lines.put(packet.id(), new CoopDialogCache.Entry(packet, this.now));
      }
   }

   String missing(Object current, int id, UUID uuid, int nativeSequence) {
      if (current != null && this.world == current) {
         CoopDialogCache.Entry entry = this.lines.get(id);
         if (entry != null && this.now - entry.seen() < 42) {
            DialogPayload packet = entry.packet();
            return packet.uuid().equals(uuid) && packet.sequence() - nativeSequence > 0 ? packet.line() : "";
         } else {
            return "";
         }
      } else {
         return "";
      }
   }

   private record Entry(DialogPayload packet, int seen) {
   }
}

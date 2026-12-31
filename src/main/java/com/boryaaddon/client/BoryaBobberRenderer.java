package com.boryaaddon.client;

import com.boryaaddon.ai.CoreBugFixHooks;
import java.util.Iterator;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.class_1309;
import net.minecraft.class_1921;
import net.minecraft.class_2338;
import net.minecraft.class_243;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_3532;
import net.minecraft.class_4587;
import net.minecraft.class_4588;
import net.minecraft.class_4597;
import net.minecraft.class_4608;
import net.minecraft.class_638;
import net.minecraft.class_761;
import net.minecraft.class_4587.class_4665;

public final class BoryaBobberRenderer {
   private static final class_2960 HOOK_TEX = class_2960.method_60656("textures/entity/fishing_hook.png");
   private static final class_1921 HOOK_RENDER_TYPE = class_1921.method_23578(HOOK_TEX);
   private static final Map<Integer, BoryaBobberRenderer.BobberState> ACTIVE = new ConcurrentHashMap<>();

   private BoryaBobberRenderer() {
   }

   public static void register() {
      WorldRenderEvents.AFTER_ENTITIES.register(BoryaBobberRenderer::renderAll);
   }

   public static void recordRodTip(int entityId, class_243 worldTip) {
      BoryaBobberRenderer.BobberState st = ACTIVE.get(entityId);
      if (st != null && worldTip != null) {
         st.lastRenderedTip = worldTip;
         st.lastRenderedTipMs = System.currentTimeMillis();
      }
   }

   public static void update(int entityId, boolean active, double x, double y, double z, boolean dipped) {
      if (!active) {
         ACTIVE.remove(entityId);
      } else {
         long now = System.currentTimeMillis();
         BoryaBobberRenderer.BobberState st = ACTIVE.computeIfAbsent(entityId, id -> {
            BoryaBobberRenderer.BobberState s = new BoryaBobberRenderer.BobberState();
            s.castTimeMs = now;
            return s;
         });
         st.targetX = x;
         st.targetY = y;
         st.targetZ = z;
         st.dipped = dipped;
         st.lastUpdateMs = now;
      }
   }

   public static boolean isBoryaCasting(int entityId) {
      return ACTIVE.containsKey(entityId);
   }

   public static void clear() {
      ACTIVE.clear();
   }

   private static void renderAll(WorldRenderContext ctx) {
      if (!ACTIVE.isEmpty()) {
         class_310 mc = class_310.method_1551();
         class_638 level = ctx.world();
         class_4597 consumers = ctx.consumers();
         class_4587 poseStack = ctx.matrixStack();
         if (level != null && consumers != null && poseStack != null) {
            class_243 camPos = ctx.camera().method_19326();
            float partialTick = ctx.tickCounter().method_60637(true);
            long now = System.currentTimeMillis();
            Iterator<Entry<Integer, BoryaBobberRenderer.BobberState>> it = ACTIVE.entrySet().iterator();

            while (it.hasNext()) {
               Entry<Integer, BoryaBobberRenderer.BobberState> entry = it.next();
               BoryaBobberRenderer.BobberState st = entry.getValue();
               if (now - st.lastUpdateMs > 30000L) {
                  it.remove();
               } else if (level.method_8469(entry.getKey()) instanceof class_1309 borya && CoreBugFixHooks.isValidBobberOwner(borya)) {
                  class_243 handPos = st.lastRenderedTip != null && now - st.lastRenderedTipMs < 120L
                     ? st.lastRenderedTip
                     : computeRodTipPos(borya, partialTick);
                  float flightT = class_3532.method_15363((float)(now - st.castTimeMs) / 220.0F, 0.0F, 1.0F);
                  double waveBob = st.dipped ? -0.17 : Math.sin(now / 260.0) * 0.032;
                  double bx = class_3532.method_16436(flightT, handPos.field_1352, st.targetX);
                  double by = class_3532.method_16436(flightT, handPos.field_1351, st.targetY + waveBob) + Math.sin(flightT * Math.PI) * 0.65 * (1.0 - flightT);
                  double bz = class_3532.method_16436(flightT, handPos.field_1350, st.targetZ);
                  int packedLight = class_761.method_23794(level, class_2338.method_49637(bx, by + 0.15, bz));
                  poseStack.method_22903();
                  poseStack.method_22904(bx - camPos.field_1352, by - camPos.field_1351, bz - camPos.field_1350);
                  poseStack.method_22903();
                  poseStack.method_22905(0.5F, 0.5F, 0.5F);
                  poseStack.method_22907(mc.method_1561().method_24197());
                  class_4665 quadPose = poseStack.method_23760();
                  class_4588 quadConsumer = consumers.getBuffer(HOOK_RENDER_TYPE);
                  bobberVertex(quadConsumer, quadPose, packedLight, 0.0F, 0, 0, 1);
                  bobberVertex(quadConsumer, quadPose, packedLight, 1.0F, 0, 1, 1);
                  bobberVertex(quadConsumer, quadPose, packedLight, 1.0F, 1, 1, 0);
                  bobberVertex(quadConsumer, quadPose, packedLight, 0.0F, 1, 0, 0);
                  poseStack.method_22909();
                  float dx = (float)(handPos.field_1352 - bx);
                  float dy = (float)(handPos.field_1351 - by);
                  float dz = (float)(handPos.field_1350 - bz);
                  class_4588 lineConsumer = consumers.getBuffer(class_1921.method_23594());
                  class_4665 linePose = poseStack.method_23760();
                  int segments = 16;

                  for (int i = 0; i < 16; i++) {
                     float t0 = i / 16.0F;
                     float t1 = (i + 1) / 16.0F;
                     emitStringSegment(dx, dy, dz, lineConsumer, linePose, t0, t1);
                  }

                  poseStack.method_22909();
               } else {
                  it.remove();
               }
            }
         }
      }
   }

   private static class_243 computeRodTipPos(class_1309 borya, float partialTick) {
      float bodyRotRad = class_3532.method_16439(partialTick, borya.field_6220, borya.field_6283) * (float) (Math.PI / 180.0);
      double sin = class_3532.method_15374(bodyRotRad);
      double cos = class_3532.method_15362(bodyRotRad);
      float scale = borya.method_55693();
      double sideOff = 0.34 * scale;
      double fwdOff = 0.78 * scale;
      float crouchOff = borya.method_18276() ? -0.1875F : 0.0F;
      double ex = class_3532.method_16436(partialTick, borya.field_6014, borya.method_23317());
      double ey = class_3532.method_16436(partialTick, borya.field_6036, borya.method_23318());
      double ez = class_3532.method_16436(partialTick, borya.field_5969, borya.method_23321());
      float swing = class_3532.method_15374(class_3532.method_15355(borya.method_6055(partialTick)) * (float) Math.PI);
      return new class_243(
         ex - cos * sideOff - sin * (fwdOff + swing * 0.25),
         ey + borya.method_5751() + crouchOff - 0.28 * scale + swing * 0.25,
         ez - sin * sideOff + cos * (fwdOff + swing * 0.25)
      );
   }

   private static void bobberVertex(class_4588 consumer, class_4665 pose, int light, float x, int y, int u, int v) {
      consumer.method_56824(pose, x - 0.5F, y - 0.5F, 0.0F)
         .method_39415(-1)
         .method_22913(u, v)
         .method_22922(class_4608.field_21444)
         .method_60803(light)
         .method_60831(pose, 0.0F, 1.0F, 0.0F);
   }

   private static void emitStringSegment(float dx, float dy, float dz, class_4588 consumer, class_4665 pose, float t0, float t1) {
      float x0 = dx * t0;
      float y0 = 0.18F + (dy - 0.18F) * (t0 * t0 + t0) * 0.5F;
      float z0 = dz * t0;
      float x1 = dx * t1;
      float y1 = 0.18F + (dy - 0.18F) * (t1 * t1 + t1) * 0.5F;
      float z1 = dz * t1;
      float nx = x1 - x0;
      float ny = y1 - y0;
      float nz = z1 - z0;
      float len = class_3532.method_15355(nx * nx + ny * ny + nz * nz);
      if (len > 1.0E-5F) {
         nx /= len;
         ny /= len;
         nz /= len;
         consumer.method_56824(pose, x0, y0, z0).method_39415(-16777216).method_60831(pose, nx, ny, nz);
         consumer.method_56824(pose, x1, y1, z1).method_39415(-16777216).method_60831(pose, nx, ny, nz);
      }
   }

   private static final class BobberState {
      double targetX;
      double targetY;
      double targetZ;
      boolean dipped;
      long castTimeMs;
      long lastUpdateMs;
      class_243 lastRenderedTip;
      long lastRenderedTipMs;
   }
}

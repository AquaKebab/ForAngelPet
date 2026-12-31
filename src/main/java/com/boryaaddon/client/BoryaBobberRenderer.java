package com.boryaaddon.client;

import com.boryaaddon.ai.CoreBugFixHooks;
import java.util.Iterator;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import net.minecraft.resources.Identifier;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import com.mojang.blaze3d.vertex.PoseStack.Pose;

public final class BoryaBobberRenderer {
   private static final Identifier HOOK_TEX = Identifier.withDefaultNamespace("textures/entity/fishing_hook.png");
   private static final RenderType HOOK_RENDER_TYPE = RenderType.entityCutoutNoCull(HOOK_TEX);
   private static final Map<Integer, BoryaBobberRenderer.BobberState> ACTIVE = new ConcurrentHashMap<>();

   private BoryaBobberRenderer() {
   }

   public static void register() {
      WorldRenderEvents.AFTER_ENTITIES.register(BoryaBobberRenderer::renderAll);
   }

   public static void recordRodTip(int entityId, Vec3 worldTip) {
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
         Minecraft mc = Minecraft.getInstance();
         ClientLevel level = ctx.world();
         MultiBufferSource consumers = ctx.consumers();
         PoseStack poseStack = ctx.matrixStack();
         if (level != null && consumers != null && poseStack != null) {
            Vec3 camPos = ctx.camera().getPosition();
            float partialTick = ctx.tickCounter().getGameTimeDeltaPartialTick(true);
            long now = System.currentTimeMillis();
            Iterator<Entry<Integer, BoryaBobberRenderer.BobberState>> it = ACTIVE.entrySet().iterator();

            while (it.hasNext()) {
               Entry<Integer, BoryaBobberRenderer.BobberState> entry = it.next();
               BoryaBobberRenderer.BobberState st = entry.getValue();
               if (now - st.lastUpdateMs > 30000L) {
                  it.remove();
               } else if (level.getEntity(entry.getKey()) instanceof LivingEntity borya && CoreBugFixHooks.isValidBobberOwner(borya)) {
                  Vec3 handPos = st.lastRenderedTip != null && now - st.lastRenderedTipMs < 120L
                     ? st.lastRenderedTip
                     : computeRodTipPos(borya, partialTick);
                  float flightT = Mth.clamp((float)(now - st.castTimeMs) / 220.0F, 0.0F, 1.0F);
                  double waveBob = st.dipped ? -0.17 : Math.sin(now / 260.0) * 0.032;
                  double bx = Mth.lerp(flightT, handPos.x, st.targetX);
                  double by = Mth.lerp(flightT, handPos.y, st.targetY + waveBob) + Math.sin(flightT * Math.PI) * 0.65 * (1.0 - flightT);
                  double bz = Mth.lerp(flightT, handPos.z, st.targetZ);
                  int packedLight = LevelRenderer.getLightColor(level, BlockPos.containing(bx, by + 0.15, bz));
                  poseStack.pushPose();
                  poseStack.translate(bx - camPos.x, by - camPos.y, bz - camPos.z);
                  poseStack.pushPose();
                  poseStack.scale(0.5F, 0.5F, 0.5F);
                  poseStack.mulPose(mc.getEntityRenderDispatcher().cameraOrientation());
                  Pose quadPose = poseStack.last();
                  VertexConsumer quadConsumer = consumers.getBuffer(HOOK_RENDER_TYPE);
                  bobberVertex(quadConsumer, quadPose, packedLight, 0.0F, 0, 0, 1);
                  bobberVertex(quadConsumer, quadPose, packedLight, 1.0F, 0, 1, 1);
                  bobberVertex(quadConsumer, quadPose, packedLight, 1.0F, 1, 1, 0);
                  bobberVertex(quadConsumer, quadPose, packedLight, 0.0F, 1, 0, 0);
                  poseStack.popPose();
                  float dx = (float)(handPos.x - bx);
                  float dy = (float)(handPos.y - by);
                  float dz = (float)(handPos.z - bz);
                  VertexConsumer lineConsumer = consumers.getBuffer(RenderType.lines());
                  Pose linePose = poseStack.last();
                  int segments = 16;

                  for (int i = 0; i < 16; i++) {
                     float t0 = i / 16.0F;
                     float t1 = (i + 1) / 16.0F;
                     emitStringSegment(dx, dy, dz, lineConsumer, linePose, t0, t1);
                  }

                  poseStack.popPose();
               } else {
                  it.remove();
               }
            }
         }
      }
   }

   private static Vec3 computeRodTipPos(LivingEntity borya, float partialTick) {
      float bodyRotRad = Mth.lerp(partialTick, borya.yBodyRotO, borya.yBodyRot) * (float) (Math.PI / 180.0);
      double sin = Mth.sin(bodyRotRad);
      double cos = Mth.cos(bodyRotRad);
      float scale = borya.getScale();
      double sideOff = 0.34 * scale;
      double fwdOff = 0.78 * scale;
      float crouchOff = borya.isCrouching() ? -0.1875F : 0.0F;
      double ex = Mth.lerp(partialTick, borya.xo, borya.getX());
      double ey = Mth.lerp(partialTick, borya.yo, borya.getY());
      double ez = Mth.lerp(partialTick, borya.zo, borya.getZ());
      float swing = Mth.sin(Mth.sqrt(borya.getAttackAnim(partialTick)) * (float) Math.PI);
      return new Vec3(
         ex - cos * sideOff - sin * (fwdOff + swing * 0.25),
         ey + borya.getEyeHeight() + crouchOff - 0.28 * scale + swing * 0.25,
         ez - sin * sideOff + cos * (fwdOff + swing * 0.25)
      );
   }

   private static void bobberVertex(VertexConsumer consumer, Pose pose, int light, float x, int y, int u, int v) {
      consumer.addVertex(pose, x - 0.5F, y - 0.5F, 0.0F)
         .setColor(-1)
         .setUv(u, v)
         .setOverlay(OverlayTexture.NO_OVERLAY)
         .setLight(light)
         .setNormal(pose, 0.0F, 1.0F, 0.0F);
   }

   private static void emitStringSegment(float dx, float dy, float dz, VertexConsumer consumer, Pose pose, float t0, float t1) {
      float x0 = dx * t0;
      float y0 = 0.18F + (dy - 0.18F) * (t0 * t0 + t0) * 0.5F;
      float z0 = dz * t0;
      float x1 = dx * t1;
      float y1 = 0.18F + (dy - 0.18F) * (t1 * t1 + t1) * 0.5F;
      float z1 = dz * t1;
      float nx = x1 - x0;
      float ny = y1 - y0;
      float nz = z1 - z0;
      float len = Mth.sqrt(nx * nx + ny * ny + nz * nz);
      if (len > 1.0E-5F) {
         nx /= len;
         ny /= len;
         nz /= len;
         consumer.addVertex(pose, x0, y0, z0).setColor(-16777216).setNormal(pose, nx, ny, nz);
         consumer.addVertex(pose, x1, y1, z1).setColor(-16777216).setNormal(pose, nx, ny, nz);
      }
   }

   private static final class BobberState {
      double targetX;
      double targetY;
      double targetZ;
      boolean dipped;
      long castTimeMs;
      long lastUpdateMs;
      Vec3 lastRenderedTip;
      long lastRenderedTipMs;
   }
}

package com.boryaaddon.client.gui;

import com.boryaaddon.BoryaAddonMod;
import com.boryaaddon.client.AddonClientState;
import com.boryaaddon.client.BoryaAddonClient;
import com.boryaaddon.skills.AddonBranch;
import com.boryaaddon.skills.AddonSkill;
import com.boryaaddon.skills.AddonSkillsData;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import net.donila.friend.client.skills.SkillsScreen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.ChatFormatting;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.util.FormattedCharSequence;
import com.mojang.math.Axis;

public final class AddonBranchScreen extends Screen {
   private static final Identifier STEPS_TEX = Identifier.fromNamespaceAndPath("mcfriend", "textures/gui/skills/fight/steps.png");
   private static final Identifier WINDOW_SHADOW_TEX = Identifier.fromNamespaceAndPath("mcfriend", "textures/gui/skills/fight/window_shadow.png");
   private static final Identifier CHAIN_TEX = Identifier.fromNamespaceAndPath("mcfriend", "textures/gui/skills/fight/chain.png");
   private static final Identifier WALL_LOCK_TEX = Identifier.fromNamespaceAndPath("mcfriend", "textures/gui/skills/fight/lock_wall_0.png");
   private static final Identifier MINE_LANTERN_LIGHT = Identifier.fromNamespaceAndPath("mcfriend", "textures/gui/skills/mine/lantern_light.png");
   private static final Identifier MINE_HOOK_LEFT = Identifier.fromNamespaceAndPath("mcfriend", "textures/gui/skills/mine/hook_left.png");
   private static final Identifier MINE_HOOK_RIGHT = Identifier.fromNamespaceAndPath("mcfriend", "textures/gui/skills/mine/hook_right.png");
   private static final Identifier MINE_CHAIN_LINK = Identifier.fromNamespaceAndPath("mcfriend", "textures/gui/skills/mine/chain_link.png");
   private static final Identifier MINE_CHAIN_EDGE = Identifier.fromNamespaceAndPath("mcfriend", "textures/gui/skills/mine/chain_edge.png");
   private final Identifier themeFrameTex;
   private final Identifier themeHeaderTex;
   private final Identifier themeHangingTex;
   private final Identifier themePlaqueIconTex;
   private final Identifier themePropBlTex;
   private final Identifier themePropBrTex;
   private final Identifier themeCornerTlTex;
   private final Identifier themeCornerTrTex;
   private final Identifier themeCornerBlTex;
   private final Identifier themeCornerBrTex;
   private static final Identifier MEDAL_SHADOW = Identifier.fromNamespaceAndPath("mcfriend", "skills/branch_shadow");
   private static final Identifier MEDAL_GOLD = Identifier.fromNamespaceAndPath("mcfriend", "skills/branch_gold_0");
   private static final Identifier MEDAL_GOLD_HOVER = Identifier.fromNamespaceAndPath("mcfriend", "skills/branch_gold_1");
   private static final Identifier MEDAL_EMPTY = Identifier.fromNamespaceAndPath("mcfriend", "skills/branch_empty_0");
   private static final Identifier MEDAL_EMPTY_HOVER = Identifier.fromNamespaceAndPath("mcfriend", "skills/branch_empty_1");
   private static final Identifier MEDAL_LOCKED = Identifier.fromNamespaceAndPath("mcfriend", "skills/branch_locked_0");
   private static final Identifier MEDAL_LOCKED_HOVER = Identifier.fromNamespaceAndPath("mcfriend", "skills/branch_locked_1");
   private static final Identifier GLOW_SPRITE = Identifier.fromNamespaceAndPath("mcfriend", "skills/glow");
   private static final Identifier PLUS_SPRITE = Identifier.fromNamespaceAndPath("mcfriend", "skills/plus");
   private static final Identifier SMALL_LOCK_SPRITE = Identifier.withDefaultNamespace("container/cartography_table/locked");
   private static final Identifier XP_BG = Identifier.withDefaultNamespace("hud/experience_bar_background");
   private static final Identifier XP_FILL = Identifier.withDefaultNamespace("hud/experience_bar_progress");
   private static final SoundEvent SND_RISER = SoundEvent.createVariableRangeEvent(Identifier.fromNamespaceAndPath("mcfriend", "skills.riser"));
   private static final SoundEvent SND_AMETHYST = SoundEvent.createVariableRangeEvent(Identifier.fromNamespaceAndPath("mcfriend", "skills.amethyst"));
   private static final SoundEvent SND_STONE_HIT = SoundEvent.createVariableRangeEvent(Identifier.fromNamespaceAndPath("mcfriend", "skills.stone_hit"));
   private static final SoundEvent SND_PURR = SoundEvent.createVariableRangeEvent(Identifier.fromNamespaceAndPath("mcfriend", "skills.purr"));
   private static final int BOARD_W = 370;
   private static final int BOARD_H = 244;
   private static final float CX = 185.0F;
   private static final float CY = 122.0F;
   private static final int INNER_TOP = 49;
   private static final int INNER_BOTTOM = 235;
   private static final int INNER_H = 186;
   private static final int CHAIN_STUB_PX = 16;
   private static final int[] COL_LEFT = new int[]{9, 80, 150, 220, 290};
   private static final int[] COL_RIGHT = new int[]{80, 150, 220, 290, 361};
   private static final int[] COL_X = new int[]{45, 115, 185, 255, 325};
   private static final int[] ROW_Y = new int[]{84, 142, 200};
   private static final int WALL_LOCK_Y = 142;
   private static final int MEDAL_SIZE = 38;
   private static final int MEDAL_HALF = 19;
   private static final float[] COL_DARKNESS = new float[]{0.0F, 0.34F, 0.48F, 0.6F, 0.72F};
   private static final double OPEN_HORIZ_MS = 192.0;
   private static final double OPEN_VERT_START = 128.0;
   private static final double OPEN_VERT_END = 320.0;
   private static final double OPEN_PLAQUE_START = 250.0;
   private static final double OPEN_PLAQUE_MS = 420.0;
   private static final double OPEN_COL_START = 330.0;
   private static final double OPEN_COL_STAGGER = 70.0;
   private static final double OPEN_COL_MS = 180.0;
   private static final double OPEN_NODE_START = 420.0;
   private static final double OPEN_NODE_COL_STAGGER = 80.0;
   private static final double OPEN_NODE_ROW_STAGGER = 30.0;
   private static final double OPEN_NODE_MS = 600.0;
   private static final double OPEN_TOTAL_MS = 1100.0;
   private static final double WALL_SHAKE_MS = 450.0;
   private static final double CHAIN_LIFT_START = 530.0;
   private static final double CHAIN_LIFT_MS = 900.0;
   private static final double VEIL_LIFT_START = 750.0;
   private static final double VEIL_LIFT_MS = 400.0;
   private static final double NODE_LOCK_START = 1150.0;
   private static final double NODE_LOCK_SHAKE_MS = 250.0;
   private static final double NODE_LOCK_STAGGER = 300.0;
   private static final double GRAVITY = 900.0;
   private static final double TAKE_FLASH_MS = 760.0;
   private static final Map<AddonSkill, Item[]> FAN_ITEMS = new EnumMap<>(AddonSkill.class);
   private final SkillsScreen parent;
   private final AddonBranch branch;
   private final List<AddonSkill> skills;
   private final Map<String, int[]> nodeCenters = new HashMap<>();
   private final Map<String, AddonBranchScreen.HoverSpring> springs = new HashMap<>();
   private final Set<String> locallyUnlocked = new HashSet<>();
   private final List<AddonBranchScreen.Spark> sparks = new ArrayList<>();
   private final List<AddonBranchScreen.Shard> shards = new ArrayList<>();
   private final List<AddonBranchScreen.PipePulse> pipePulses = new ArrayList<>();
   private final List<AddonBranchScreen.AmbientMote> ambientMotes = new ArrayList<>();
   private final List<AddonBranchScreen.Butterfly> butterflies = new ArrayList<>();
   private final List<AddonBranchScreen.FloatingHeart> floatingHearts = new ArrayList<>();
   private final AddonBranchScreen.VerletLantern leftLantern = new AddonBranchScreen.VerletLantern(-1, -11.0, 155.0);
   private final AddonBranchScreen.VerletLantern rightLantern = new AddonBranchScreen.VerletLantern(1, 381.0, 155.0);
   private final Random rng = new Random();
   private double prevBoardMouseX = Double.NaN;
   private double prevBoardMouseY = Double.NaN;
   private long nextBlinkMs = 0L;
   private long blinkUntilMs = 0L;
   private long petHappyUntilMs = 0L;
   private AddonBranchScreen.TakeAnim activeTake = null;
   private AddonBranchScreen.WallUnlockAnim activeWall = null;
   private int shownWallTier = 1;
   private AddonSkill hoveredSkill = null;
   private int hoveredWallCol = -1;
   private boolean hoveredXpBar = false;
   private float boardScale = 1.0F;
   private float boardOx = 0.0F;
   private float boardOy = 0.0F;
   private long openTimeMs = 0L;
   private long lastFrameMs = 0L;
   private final Set<String> openSoundsFired = new HashSet<>();
   private long shakeLockUntil = 0L;
   private String shakeSkillId = null;
   private int shakeWallCol = -1;

   public AddonBranchScreen(SkillsScreen var1, AddonBranch var2) {
      super(Component.literal(var2.ruTitle));
      this.parent = var1;
      this.branch = var2;
      String var3 = var2.id;
      this.themeFrameTex = BoryaAddonMod.id("textures/gui/branches/" + var3 + "_frame.png");
      this.themeHeaderTex = BoryaAddonMod.id("textures/gui/branches/" + var3 + "_header.png");
      this.themeHangingTex = BoryaAddonMod.id("textures/gui/branches/" + var3 + "_hanging.png");
      this.themePlaqueIconTex = BoryaAddonMod.id("textures/gui/branches/" + var3 + "_plaque_icon.png");
      this.themePropBlTex = BoryaAddonMod.id("textures/gui/branches/" + var3 + "_prop_bl.png");
      this.themePropBrTex = BoryaAddonMod.id("textures/gui/branches/" + var3 + "_prop_br.png");
      this.themeCornerTlTex = BoryaAddonMod.id("textures/gui/branches/" + var3 + "_corner_tl.png");
      this.themeCornerTrTex = BoryaAddonMod.id("textures/gui/branches/" + var3 + "_corner_tr.png");
      this.themeCornerBlTex = BoryaAddonMod.id("textures/gui/branches/" + var3 + "_corner_bl.png");
      this.themeCornerBrTex = BoryaAddonMod.id("textures/gui/branches/" + var3 + "_corner_br.png");
      this.skills = AddonSkill.forBranch(var2);

      for (AddonSkill var5 : this.skills) {
         int var6 = COL_X[Mth.clamp(var5.gridX, 0, COL_X.length - 1)];
         int var7 = ROW_Y[Mth.clamp(var5.gridY, 0, ROW_Y.length - 1)];
         this.nodeCenters.put(var5.id, new int[]{var6, var7});
         this.springs.put(var5.id, new AddonBranchScreen.HoverSpring());
      }

      AddonClientState.ClientBranch var8 = AddonClientState.get(var2);
      this.locallyUnlocked.addAll(var8.unlocked);
      this.shownWallTier = Mth.clamp(Math.max(var8.shownTier, var8.tier(var2)), 1, 5);
      this.initAmbientMotes();
      this.initButterflies();
   }

   private void initButterflies() {
      this.butterflies.clear();
      if (this.branch == AddonBranch.GARDEN) {
         int[][] var1 = new int[][]{{-25044, -9753336}, {-10692865, -15119494}};

         for (int var2 = 0; var2 < 2; var2++) {
            AddonBranchScreen.Butterfly var3 = new AddonBranchScreen.Butterfly();
            var3.x = 50 + var2 * 210 + this.rng.nextFloat() * 40.0F;
            var3.y = 75.0F + this.rng.nextFloat() * 110.0F;
            var3.vx = var2 == 0 ? 18.0F : -16.0F;
            var3.vy = (this.rng.nextFloat() - 0.5F) * 10.0F;
            var3.phase = this.rng.nextFloat() * 6.28F;
            var3.wingMain = var1[var2][0];
            var3.wingEdge = var1[var2][1];
            this.butterflies.add(var3);
         }
      }
   }

   private void initAmbientMotes() {
      this.ambientMotes.clear();

      for (int var1 = 0; var1 < 16; var1++) {
         AddonBranchScreen.AmbientMote var2 = new AddonBranchScreen.AmbientMote();
         var2.x = 16.0F + this.rng.nextFloat() * 338.0F;
         var2.y = 53.0F + this.rng.nextFloat() * 178.0F;
         var2.phase = this.rng.nextFloat() * 6.28F;
         var2.size = this.rng.nextFloat() < 0.35F ? 3 : 2;
         switch (this.branch) {
            case HERD:
               var2.vx = (this.rng.nextFloat() - 0.5F) * 6.0F;
               var2.vy = -4.0F - this.rng.nextFloat() * 5.0F;
               var2.rgb = this.rng.nextBoolean() ? -536214 : -19768;
               break;
            case GARDEN:
               var2.vx = 4.0F + this.rng.nextFloat() * 6.0F;
               var2.vy = 5.0F + this.rng.nextFloat() * 6.0F;
               var2.rgb = this.rng.nextBoolean() ? -8656770 : -4472;
               break;
            case COOP:
               var2.vx = (this.rng.nextFloat() - 0.5F) * 5.0F;
               var2.vy = -7.0F - this.rng.nextFloat() * 6.0F;
               var2.rgb = this.rng.nextBoolean() ? -29264 : -8333;
               break;
            case FISH:
               var2.vx = (this.rng.nextFloat() - 0.5F) * 4.0F;
               var2.vy = -8.0F - this.rng.nextFloat() * 7.0F;
               var2.rgb = this.rng.nextBoolean() ? -8589569 : -3146753;
               break;
            case NETHER:
               var2.vx = (this.rng.nextFloat() - 0.5F) * 7.0F;
               var2.vy = -9.0F - this.rng.nextFloat() * 8.0F;
               var2.rgb = this.rng.nextBoolean() ? -38374 : -16069;
               break;
            case END:
               var2.vx = (this.rng.nextFloat() - 0.5F) * 5.0F;
               var2.vy = -5.0F - this.rng.nextFloat() * 6.0F;
               var2.rgb = this.rng.nextBoolean() ? -3117313 : -8591105;
         }

         this.ambientMotes.add(var2);
      }
   }

   protected void init() {
      super.init();
      this.openTimeMs = System.currentTimeMillis();
      this.lastFrameMs = this.openTimeMs;
      this.openSoundsFired.clear();
      this.leftLantern.reset(-11.0, 155.0);
      this.rightLantern.reset(381.0, 155.0);
      this.leftLantern.impulse(-4.6, 0.0);
      this.rightLantern.impulse(4.6, 0.0);
      this.prevBoardMouseX = Double.NaN;
      this.prevBoardMouseY = Double.NaN;
      this.nextBlinkMs = this.openTimeMs + 1800L + this.rng.nextInt(1800);
      this.computeLayout();
   }

   private void computeLayout() {
      float var1 = (this.width - 78.0F) / 370.0F;
      float var2 = (this.height - 36.0F) / 244.0F;
      this.boardScale = Mth.clamp(Math.min(var1, var2), 0.5F, 1.15F);
      this.boardOx = (this.width - 370.0F * this.boardScale) * 0.5F;
      this.boardOy = (this.height - 244.0F * this.boardScale) * 0.5F + 4.0F * this.boardScale;
   }

   public boolean isPauseScreen() {
      return false;
   }

   private void skipAllBranchAnimations() {
      this.openTimeMs = System.currentTimeMillis() - 5000L;
      this.openSoundsFired.add("corners");
      this.openSoundsFired.add("plaque");

      for (int var1 = 0; var1 < 5; var1++) {
         this.openSoundsFired.add("col_" + var1);
      }

      this.activeTake = null;
      this.activeWall = null;
      int var5 = this.shownWallTier;
      AddonClientState.ClientBranch var2 = AddonClientState.get(this.branch);
      var5 = Math.max(var5, var2.tier(this.branch));

      for (int var3 = 1; var3 <= 4; var3++) {
         int var4 = var3 + 1;
         if (AddonSkillsData.remainingForTier(this.branch, this.locallyUnlocked, var4) == 0) {
            var5 = Math.max(var5, var4);
         }
      }

      var5 = Mth.clamp(var5, 1, 5);
      if (var5 > this.shownWallTier) {
         this.shownWallTier = var5;
         AddonClientState.markLocalTierSeen(this.branch, this.shownWallTier);
         BoryaAddonClient.sendMarkTierSeen(this.branch, this.shownWallTier);
      }
   }

   public void onClose() {
      if (this.activeWall != null || this.activeTake != null) {
         this.skipAllBranchAnimations();
      }

      if (this.minecraft != null) {
         this.playUiSound(SND_STONE_HIT, 0.25F, 0.9F);
         this.minecraft.setScreen(this.parent);
      }
   }

   public boolean keyPressed(int var1, int var2, int var3) {
      if (var1 != 32 && var1 != 257 && var1 != 335
         || this.activeWall == null && this.activeTake == null && !(System.currentTimeMillis() - this.openTimeMs < 1100.0)) {
         if (SkillsScreen.клавиша != null && SkillsScreen.клавиша.matches(var1, var2)) {
            this.onClose();
            return true;
         } else {
            return super.keyPressed(var1, var2, var3);
         }
      } else {
         this.skipAllBranchAnimations();
         return true;
      }
   }

   private void playUiSound(SoundEvent var1, float var2, float var3) {
      if (this.minecraft != null) {
         this.minecraft.getSoundManager().play(SimpleSoundInstance.forUI(var1, var3, var2));
      }
   }

   private void fireOpenSoundOnce(String var1, double var2, double var4, Runnable var6) {
      if (var4 >= var2 && this.openSoundsFired.add(var1)) {
         var6.run();
      }
   }

   public void render(GuiGraphics var1, int var2, int var3, float var4) {
      this.renderBackground(var1, var2, var3, var4);
      this.computeLayout();
      long var5 = System.currentTimeMillis();
      float var7 = Mth.clamp((float)(var5 - this.lastFrameMs) / 1000.0F, 0.001F, 0.05F);
      this.lastFrameMs = var5;
      double var8 = var5 - this.openTimeMs;
      this.fireOpenSoundOnce("corners", 35.0, var8, () -> this.playUiSound(SND_STONE_HIT, 0.25F, 0.95F));
      this.fireOpenSoundOnce("plaque", 290.0, var8, () -> this.playUiSound(SND_STONE_HIT, 0.25F, 1.12F));

      for (int var10 = 0; var10 < 5; var10++) {
         int var11 = var10;
         this.fireOpenSoundOnce("col_" + var11, 420.0 + var11 * 80.0, var8, () -> this.playUiSound(SND_STONE_HIT, 0.1F, 1.18F + var11 * 0.05F));
      }

      AddonClientState.ClientBranch var47 = AddonClientState.get(this.branch);

      for (String var12 : var47.unlocked) {
         this.locallyUnlocked.add(var12);
      }

      this.tickTakeAnim(var5);
      this.tickWallAnim(var5);
      if (var8 >= 1100.0 && this.activeTake == null && this.activeWall == null) {
         this.tryTriggerNextWallUnlock(var5);
      }

      double var49 = (var2 - this.boardOx) / this.boardScale;
      double var13 = (var3 - this.boardOy) / this.boardScale;
      double var15 = Double.isNaN(this.prevBoardMouseX) ? 0.0 : var49 - this.prevBoardMouseX;
      double var17 = Double.isNaN(this.prevBoardMouseY) ? 0.0 : var13 - this.prevBoardMouseY;
      this.prevBoardMouseX = var49;
      this.prevBoardMouseY = var13;
      if (var8 >= 320.0) {
         double var19 = var5 / 1000.0;
         this.leftLantern.step(var7, var19, var49, var13, var15, var17);
         this.rightLantern.step(var7, var19, var49, var13, var15, var17);
         this.checkLanternBrushSparkle(this.leftLantern, var49, var13, var15, var17, var5);
         this.checkLanternBrushSparkle(this.rightLantern, var49, var13, var15, var17, var5);
      }

      if (var5 >= this.nextBlinkMs) {
         this.blinkUntilMs = var5 + 135L;
         this.nextBlinkMs = var5 + 2400L + this.rng.nextInt(2600);
      }

      this.hoveredSkill = null;
      this.hoveredWallCol = -1;
      this.hoveredXpBar = var8 >= 320.0 && var49 >= 92.0 && var49 <= 278.0 && var13 >= 22.0 && var13 <= 46.0;
      if (var8 >= 320.0) {
         for (int var50 = 1; var50 <= 4; var50++) {
            if (this.isWallClosedVisual(var50) && (this.activeWall == null || this.activeWall.col != var50)) {
               int var20 = COL_LEFT[var50];
               if (Math.abs(var49 - var20) <= 13.0 && Math.abs(var13 - 142.0) <= 16.0) {
                  this.hoveredWallCol = var50;
                  break;
               }
            }
         }
      }

      double[] var51 = windowHalfSize(var8);
      double var52 = var51[0];
      double var22 = var51[1];
      boolean var24 = var8 < 360.0;
      var1.pose().pushPose();
      var1.pose().translate(this.boardOx, this.boardOy, 0.0F);
      var1.pose().scale(this.boardScale, this.boardScale, 1.0F);
      RenderSystem.enableBlend();
      RenderSystem.defaultBlendFunc();
      var1.pose().pushPose();
      var1.pose().translate(185.0F, 122.0F, 0.0F);
      var1.pose().scale((float)(var52 / 185.0), (float)(var22 / 122.0), 1.0F);
      var1.blit(WINDOW_SHADOW_TEX, -205, -142, 410, 284, 0.0F, 0.0F, 820, 568, 820, 568);
      var1.pose().popPose();
      double var25 = 185.0 - var52 + 9.0;
      double var27 = 122.0 - var22 + 9.0;
      double var29 = 185.0 + var52 - 9.0;
      double var31 = 122.0 + var22 - 9.0;
      if (var29 > var25 && var31 > var27) {
         var1.fill(Math.round((float)var25), Math.round((float)var27), Math.round((float)var29), Math.round((float)var31), -15856112);
         int var33 = Math.round(this.boardOx + (float)var25 * this.boardScale);
         int var34 = Math.round(this.boardOy + (float)var27 * this.boardScale);
         int var35 = Math.round(this.boardOx + (float)var29 * this.boardScale);
         int var36 = Math.round(this.boardOy + (float)var31 * this.boardScale);
         var1.enableScissor(var33, var34, var35, var36);
         int var37 = Math.round((float)var27);
         var1.blit(this.themeHeaderTex, 9, var37, 0.0F, 0.0F, 352, 40, 352, 40);
         if (!var24) {
            float var38;
            float var39;
            float var40;
            switch (this.branch) {
               case HERD:
                  var38 = 1.0F;
                  var39 = 0.72F;
                  var40 = 0.24F;
                  break;
               case GARDEN:
                  var38 = 0.62F;
                  var39 = 1.0F;
                  var40 = 0.38F;
                  break;
               case COOP:
               default:
                  var38 = 1.0F;
                  var39 = 0.52F;
                  var40 = 0.76F;
                  break;
               case FISH:
                  var38 = 0.36F;
                  var39 = 0.9F;
                  var40 = 1.0F;
                  break;
               case NETHER:
                  var38 = 1.0F;
                  var39 = 0.42F;
                  var40 = 0.16F;
                  break;
               case END:
                  var38 = 0.78F;
                  var39 = 0.36F;
                  var40 = 1.0F;
            }

            float var41 = 0.42F + 0.1F * Mth.sin((float)var5 / 280.0F);
            float var42 = 0.42F + 0.1F * Mth.sin((float)var5 / 280.0F + 1.9F);
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            RenderSystem.setShaderColor(var38, var39, var40, var41);
            var1.blit(MINE_LANTERN_LIGHT, 4, var37 + 23 - 26, 52, 52, 0.0F, 0.0F, 208, 208, 208, 208);
            RenderSystem.setShaderColor(var38, var39, var40, var42);
            var1.blit(MINE_LANTERN_LIGHT, 314, var37 + 23 - 26, 52, 52, 0.0F, 0.0F, 208, 208, 208, 208);
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
         }

         for (int var57 = 0; var57 < 5; var57++) {
            double var60 = clamp01((var8 - (330.0 + var57 * 70.0)) / 180.0);
            if (!(var60 <= 0.0)) {
               int var65 = var57 == 0 ? 0 : 1 + var57 * 70;
               int var67 = var57 == 4 ? 352 : 1 + (var57 + 1) * 70;
               int var43 = var67 - var65;
               RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, (float)smoothstep(var60));
               var1.blit(STEPS_TEX, 9 + var65, 49, var43, 186, var65 * 4, 0.0F, var43 * 4, 744, 1408, 744);
            }
         }

         RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
         this.renderCornerProps(var1, var5, var8, var49, var13);
         if (!var24) {
            this.renderAmbientMotes(var1, var7, var5);
            this.renderButterflies(var1, var7, var5);
         }

         if (var8 >= 250.0) {
            this.drawXpBar(var1, var47);
         }

         if (var8 >= 360.0) {
            for (AddonSkill var61 : this.skills) {
               int[] var63 = this.nodeCenters.get(var61.id);
               if (var63 != null) {
                  for (String var44 : var61.parents) {
                     int[] var45 = this.nodeCenters.get(var44);
                     if (var45 != null) {
                        boolean var46 = this.locallyUnlocked.contains(var44) && this.locallyUnlocked.contains(var61.id);
                        drawPipe(var1, var45[0], var45[1], var63[0], var63[1], var46);
                     }
                  }
               }
            }

            this.renderPipePulses(var1, var5);
         }

         for (int var59 = 0; var59 < this.skills.size(); var59++) {
            AddonSkill var62 = this.skills.get(var59);
            int[] var64 = this.nodeCenters.get(var62.id);
            if (var64 != null) {
               this.renderSkillNode(var1, var62, var59, var64[0], var64[1], var49, var13, var47, var5, var8);
            }
         }

         this.renderColumnVeils(var1, var5, var8);
         var1.disableScissor();
      }

      if (var8 >= 330.0) {
         int var53 = Math.round(this.boardOx + 9.0F * this.boardScale);
         int var54 = Math.round(this.boardOy + 49.0F * this.boardScale);
         int var55 = Math.round(this.boardOx + 361.0F * this.boardScale);
         int var56 = Math.round(this.boardOy + 235.0F * this.boardScale);
         var1.enableScissor(var53, var54, var55, var56);
         this.renderWallChains(var1, var5, var8);
         var1.disableScissor();
      }

      if (!var24) {
         var1.pose().pushPose();
         var1.pose().translate(0.0F, 0.0F, 250.0F);
         RenderSystem.enableBlend();
         RenderSystem.defaultBlendFunc();
         var1.blit(this.themeFrameTex, -2, -2, 0.0F, 0.0F, 374, 248, 374, 248);
         var1.pose().popPose();
         this.renderSwingingLanterns(var1, var5, var8);
      } else {
         this.drawUnfoldingFrameAndCorners(var1, var52, var22);
      }

      if (var8 >= 250.0) {
         this.drawTitlePlaque(var1, this.branch.ruTitle, var8);
      }

      if (var8 >= 400.0) {
         this.renderWallPadlocks(var1, var5, var8);
      }

      var1.pose().pushPose();
      var1.pose().translate(0.0F, 0.0F, 300.0F);
      this.renderShardsAndSparks(var1, var5);
      this.renderFloatingHearts(var1, var5);
      var1.pose().popPose();
      var1.pose().popPose();
      if (this.hoveredWallCol >= 1) {
         this.renderWallLockTooltip(var1, this.hoveredWallCol, var2, var3);
      } else if (this.hoveredSkill != null) {
         this.renderSkillTooltip(var1, this.hoveredSkill, var47, var2, var3);
      } else if (this.hoveredXpBar) {
         this.renderXpTooltip(var1, var47, var2, var3);
      }
   }

   private void drawUnfoldingFrameAndCorners(GuiGraphics var1, double var2, double var4) {
      int var6 = Math.round((float)(185.0 - var2));
      int var7 = Math.round((float)(122.0 - var4));
      int var8 = Math.round((float)(185.0 + var2));
      int var9 = Math.round((float)(122.0 + var4));
      var1.pose().pushPose();
      var1.pose().translate(0.0F, 0.0F, 224.0F);

      int var11 = switch (this.branch) {
         case HERD -> -8696789;
         case GARDEN -> -9744594;
         default -> -11586762;
         case NETHER -> -8705498;
         case END -> -11717522;
      };

      int var12 = switch (this.branch) {
         case HERD -> -11784935;
         case GARDEN -> -12439524;
         default -> -13689314;
         case NETHER -> -11790827;
         case END -> -13952190;
      };
      int var13 = Math.max(0, var8 - var6);
      int var14 = Math.max(0, var9 - var7);
      if (var13 > 18) {
         var1.fill(var6 + 8, var7, var8 - 8, var7 + 9, var12);
         var1.fill(var6 + 8, var7, var8 - 8, var7 + 1, -16119284);
         var1.fill(var6 + 8, var7 + 2, var8 - 8, var7 + 7, var11);
         var1.fill(var6 + 8, var7 + 8, var8 - 8, var7 + 9, -16119284);
         var1.fill(var6 + 8, var9 - 9, var8 - 8, var9, var12);
         var1.fill(var6 + 8, var9 - 9, var8 - 8, var9 - 8, -16119284);
         var1.fill(var6 + 8, var9 - 7, var8 - 8, var9 - 2, var11);
         var1.fill(var6 + 8, var9 - 1, var8 - 8, var9, -16119284);
      }

      if (var14 > 18) {
         var1.fill(var6, var7 + 8, var6 + 9, var9 - 8, var12);
         var1.fill(var6, var7 + 8, var6 + 1, var9 - 8, -16119284);
         var1.fill(var6 + 2, var7 + 8, var6 + 7, var9 - 8, var11);
         var1.fill(var6 + 8, var7 + 8, var6 + 9, var9 - 8, -16119284);
         var1.fill(var8 - 9, var7 + 8, var8, var9 - 8, var12);
         var1.fill(var8 - 9, var7 + 8, var8 - 8, var9 - 8, -16119284);
         var1.fill(var8 - 7, var7 + 8, var8 - 2, var9 - 8, var11);
         var1.fill(var8 - 1, var7 + 8, var8, var9 - 8, -16119284);
      }

      RenderSystem.enableBlend();
      RenderSystem.defaultBlendFunc();
      var1.blit(this.themeCornerTlTex, var6 - 2, var7 - 2, 0.0F, 0.0F, 24, 24, 24, 24);
      var1.blit(this.themeCornerTrTex, var8 - 22, var7 - 2, 0.0F, 0.0F, 24, 24, 24, 24);
      var1.blit(this.themeCornerBlTex, var6 - 2, var9 - 22, 0.0F, 0.0F, 24, 24, 24, 24);
      var1.blit(this.themeCornerBrTex, var8 - 22, var9 - 22, 0.0F, 0.0F, 24, 24, 24, 24);
      var1.pose().popPose();
   }

   private void renderCornerProps(GuiGraphics var1, long var2, double var4, double var6, double var8) {
      boolean var10 = var2 < this.blinkUntilMs;
      double var11 = clamp01((var4 - 330.0) / 180.0);
      double var13 = clamp01((var4 - 610.0) / 180.0);
      if (var11 > 0.0) {
         float var15 = (float)smoothstep(var11);
         byte var16 = 10;
         short var17 = 179;
         if (this.branch == AddonBranch.FRIEND && var11 >= 0.7) {
            float var18 = 0.56F + 0.14F * Mth.sin((float)var2 / 90.0F) + 0.08F * Mth.cos((float)var2 / 55.0F);
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            RenderSystem.setShaderColor(1.0F, 0.58F, 0.2F, var18 * var15);
            var1.blit(MINE_LANTERN_LIGHT, var16 - 24, var17 - 18, 108, 108, 0.0F, 0.0F, 208, 208, 208, 208);
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
         }

         RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, var15);
         var1.blit(this.themePropBlTex, var16, var17, 0.0F, 0.0F, 68, 56, 68, 56);
         RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
         if (this.branch == AddonBranch.FRIEND && var11 >= 0.85) {
            float var40 = Mth.sin((float)var2 / 85.0F);
            float var19 = Mth.cos((float)var2 / 58.0F);
            int var20 = var16 + 27;
            int var21 = var17 + 36;
            int var22 = 11 + Math.round(var40 * 2.5F);
            int var23 = 7 + Math.round(var19 * 2.0F);
            var1.fill(var20 - 5, var21 - var23, var20 + 1, var21 + 2, -570468078);
            var1.fill(var20 + 5, var21 - var23 + 1, var20 + 11, var21 + 2, -570468078);
            var1.fill(var20 - 3, var21 - var22 + 2, var20 + 9, var21 + 2, -285243876);
            var1.fill(var20 - 1, var21 - var22 + 1, var20 + 7, var21 + 1, -167785926);
            var1.fill(var20 + 1, var21 - var22 + 5 + Math.round(var19), var20 + 5, var21, -1844);

            for (int var24 = 0; var24 < 4; var24++) {
               float var25 = (float)((var2 + var24 * 340L) % 1360L) / 1360.0F;
               int var26 = var20 + 3 + Math.round(Mth.sin(var25 * 6.28F + var24 * 1.7F) * 6.5F);
               int var27 = var21 - 6 - Math.round(var25 * 30.0F);
               int var28 = (int)((1.0F - var25) * 235.0F) << 24;
               var1.fill(var26, var27, var26 + 2, var27 + 2, var28 | (var24 % 2 == 0 ? 16769882 : 16747556));
            }
         }
      }

      if (var13 > 0.0) {
         float var37 = (float)smoothstep(var13);
         short var38 = 291;
         short var39 = 179;
         RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, var37);
         var1.blit(this.themePropBrTex, var38, var39, 0.0F, 0.0F, 68, 56, 68, 56);
         RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
         if (this.branch == AddonBranch.FRIEND && var13 >= 0.85) {
            int var41 = var38 + 46;
            int var42 = var39 + 29;
            boolean var43 = var2 < this.petHappyUntilMs;
            if (var43) {
               for (int var49 : new int[]{-8, 2}) {
                  int var50 = var41 + var49;
                  int var52 = var42 - 1;
                  var1.fill(var50, var52 + 1, var50 + 6, var52 + 2, -862150);
                  var1.fill(var50 + 1, var52 - 1, var50 + 5, var52 + 1, -862150);
                  var1.fill(var50 + 2, var52 - 2, var50 + 4, var52, -2919);
               }
            } else if (var10) {
               var1.fill(var41 - 8, var42 + 1, var41 - 2, var42 + 2, -3559900);
               var1.fill(var41 + 2, var42 + 1, var41 + 8, var42 + 2, -3559900);
            } else {
               double var45 = var6 - var41;
               double var48 = var8 - var42;
               double var51 = Math.max(1.0, Math.hypot(var45, var48));
               int var53 = Mth.clamp((int)Math.round(var45 / var51 * 1.4), -1, 1);
               int var54 = Mth.clamp((int)Math.round(var48 / var51 * 1.4), -1, 1);

               for (int var32 : new int[]{-8, 2}) {
                  int var33 = var41 + var32;
                  int var34 = var42 - 3;
                  var1.fill(var33, var34, var33 + 6, var34 + 6, -862150);
                  var1.fill(var33, var34, var33 + 6, var34 + 1, -3446);
                  int var35 = var33 + 2 + var53;
                  int var36 = var34 + 1 + var54;
                  var1.fill(var35, var36, var35 + 2, var36 + 4, -15856110);
                  var1.fill(var33 + 1, var34 + 1, var33 + 2, var34 + 2, -810);
               }
            }
         }
      }
   }

   private void renderSwingingLanterns(GuiGraphics var1, long var2, double var4) {
      double var6 = clamp01((var4 - 320.0) / 260.0);
      if (!(var6 <= 0.0)) {
         float var8 = (float)overshoot(var6, 1.3);
         float var9;
         float var10;
         float var11;
         switch (this.branch) {
            case HERD:
               var9 = 1.0F;
               var10 = 0.72F;
               var11 = 0.24F;
               break;
            case GARDEN:
               var9 = 0.62F;
               var10 = 1.0F;
               var11 = 0.38F;
               break;
            case COOP:
            default:
               var9 = 1.0F;
               var10 = 0.5F;
               var11 = 0.74F;
               break;
            case FISH:
               var9 = 0.36F;
               var10 = 0.9F;
               var11 = 1.0F;
               break;
            case NETHER:
               var9 = 1.0F;
               var10 = 0.44F;
               var11 = 0.18F;
               break;
            case END:
               var9 = 0.8F;
               var10 = 0.38F;
               var11 = 1.0F;
         }

         double var12 = var2 / 1000.0;

         for (AddonBranchScreen.VerletLantern var17 : new AddonBranchScreen.VerletLantern[]{this.leftLantern, this.rightLantern}) {
            var1.pose().pushPose();
            var1.pose().translate(0.0F, 0.0F, 260.0F);
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            if (var17.side < 0) {
               var1.blit(MINE_HOOK_LEFT, -11, 150, 0.0F, 0.0F, 11, 8, 11, 8);
            } else {
               var1.blit(MINE_HOOK_RIGHT, 370, 150, 0.0F, 0.0F, 11, 8, 11, 8);
            }

            for (int var18 = 0; var18 < 3; var18++) {
               double var19 = (var17.x[var18] + var17.x[var18 + 1]) * 0.5;
               double var21 = (var17.y[var18] + var17.y[var18 + 1]) * 0.5;
               float var23 = (float)(Math.atan2(var17.y[var18 + 1] - var17.y[var18], var17.x[var18 + 1] - var17.x[var18]) - (Math.PI / 2));
               var1.pose().pushPose();
               var1.pose().translate((float)var19, (float)var21, 0.0F);
               var1.pose().mulPose(Axis.ZP.rotation(var23));
               var1.pose().scale(var8, var8, 1.0F);
               Identifier var24 = var18 % 2 == 0 ? MINE_CHAIN_LINK : MINE_CHAIN_EDGE;
               int var25 = var18 % 2 == 0 ? 8 : 4;
               var1.blit(var24, -3, -var25 / 2, 0.0F, 0.0F, 6, var25, 6, var25);
               var1.pose().popPose();
            }

            byte var26 = 4;
            float var27 = (float)(Math.atan2(var17.y[var26] - var17.y[var26 - 1], var17.x[var26] - var17.x[var26 - 1]) - (Math.PI / 2));
            var1.pose().pushPose();
            var1.pose().translate((float)var17.x[var26 - 1], (float)var17.y[var26 - 1], 0.0F);
            var1.pose().mulPose(Axis.ZP.rotation(var27));
            var1.pose().scale(var8, var8, 1.0F);
            float var20 = 0.55F + 0.14F * Mth.sin((float)(var12 * 3.6 + (var17.side < 0 ? 0.0 : 2.1)));
            RenderSystem.setShaderColor(var9, var10, var11, var20);
            var1.blit(MINE_LANTERN_LIGHT, -46, -26, 92, 92, 0.0F, 0.0F, 208, 208, 208, 208);
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
            var1.blit(this.themeHangingTex, -13, -2, 0.0F, 0.0F, 26, 34, 26, 34);
            var1.pose().popPose();
            var1.pose().popPose();
         }
      }
   }

   private void checkLanternBrushSparkle(AddonBranchScreen.VerletLantern var1, double var2, double var4, double var6, double var8, long var10) {
      double var12 = Math.hypot(var6, var8);
      if (!(var12 < 4.5) && var10 - var1.lastChimeMs >= 420L) {
         double var14 = var1.x[4];
         double var16 = var1.y[4] + 6.0;
         if (Math.hypot(var2 - var14, var4 - var16) < 18.0) {
            var1.lastChimeMs = var10;
            this.emitLanternInteraction((float)var14, (float)var16, var10, false);
         }
      }
   }

   private void emitLanternInteraction(float var1, float var2, long var3, boolean var5) {
      switch (this.branch) {
         case HERD:
            this.playUiSound(SoundEvents.BELL_BLOCK, var5 ? 0.3F : 0.16F, 1.55F + this.rng.nextFloat() * 0.18F);

            for (int var9 = 0; var9 < (var5 ? 10 : 5); var9++) {
               this.sparks
                  .add(
                     new AddonBranchScreen.Spark(
                        var1,
                        var2,
                        (this.rng.nextFloat() - 0.5F) * 50.0F,
                        -10.0F - this.rng.nextFloat() * 25.0F,
                        0.55F + this.rng.nextFloat() * 0.3F,
                        2,
                        var9 % 2 == 0 ? -8341 : -20926,
                        var3
                     )
                  );
            }
            break;
         case GARDEN:
            this.playUiSound(SoundEvents.AZALEA_LEAVES_HIT, var5 ? 0.45F : 0.25F, 1.15F + this.rng.nextFloat() * 0.2F);
            int[] var6 = new int[]{-6357146, -4488, -34136, -1};

            for (int var13 = 0; var13 < (var5 ? 12 : 6); var13++) {
               this.sparks
                  .add(
                     new AddonBranchScreen.Spark(
                        var1,
                        var2,
                        (this.rng.nextFloat() - 0.5F) * 55.0F,
                        -15.0F - this.rng.nextFloat() * 30.0F,
                        0.75F + this.rng.nextFloat() * 0.4F,
                        2,
                        var6[this.rng.nextInt(var6.length)],
                        var3
                     )
                  );
            }
            break;
         case COOP:
         default:
            this.playUiSound(SND_AMETHYST, var5 ? 0.38F : 0.2F, 1.25F + this.rng.nextFloat() * 0.22F);

            for (int var12 = 0; var12 < (var5 ? 5 : 2); var12++) {
               this.floatingHearts
                  .add(
                     new AddonBranchScreen.FloatingHeart(
                        var1 + (this.rng.nextFloat() - 0.5F) * 14.0F,
                        var2,
                        (this.rng.nextFloat() - 0.5F) * 18.0F,
                        -26.0F - this.rng.nextFloat() * 18.0F,
                        var3,
                        var12 % 2 == 0 ? -41325 : -10133
                     )
                  );
            }
            break;
         case FISH:
            this.playUiSound(SoundEvents.BUBBLE_COLUMN_BUBBLE_POP, var5 ? 0.55F : 0.3F, 1.05F + this.rng.nextFloat() * 0.25F);

            for (int var11 = 0; var11 < (var5 ? 12 : 6); var11++) {
               this.sparks
                  .add(
                     new AddonBranchScreen.Spark(
                        var1,
                        var2,
                        (this.rng.nextFloat() - 0.5F) * 48.0F,
                        -18.0F - this.rng.nextFloat() * 28.0F,
                        0.7F + this.rng.nextFloat() * 0.35F,
                        2,
                        var11 % 2 == 0 ? -8589569 : -1,
                        var3
                     )
                  );
            }
            break;
         case NETHER:
            this.playUiSound(SoundEvents.FIRECHARGE_USE, var5 ? 0.28F : 0.15F, 1.35F + this.rng.nextFloat() * 0.25F);

            for (int var10 = 0; var10 < (var5 ? 14 : 7); var10++) {
               this.sparks
                  .add(
                     new AddonBranchScreen.Spark(
                        var1,
                        var2,
                        (this.rng.nextFloat() - 0.5F) * 58.0F,
                        -20.0F - this.rng.nextFloat() * 32.0F,
                        0.65F + this.rng.nextFloat() * 0.35F,
                        2,
                        var10 % 2 == 0 ? -37346 : -11960,
                        var3
                     )
                  );
            }
            break;
         case END:
            this.playUiSound(SND_AMETHYST, var5 ? 0.42F : 0.22F, 1.15F + this.rng.nextFloat() * 0.25F);

            for (int var7 = 0; var7 < (var5 ? 12 : 6); var7++) {
               int var8 = var7 % 3 == 0 ? -2851841 : (var7 % 3 == 1 ? -6425857 : -1);
               this.sparks
                  .add(
                     new AddonBranchScreen.Spark(
                        var1,
                        var2,
                        (this.rng.nextFloat() - 0.5F) * 52.0F,
                        -16.0F - this.rng.nextFloat() * 26.0F,
                        0.75F + this.rng.nextFloat() * 0.35F,
                        2,
                        var8,
                        var3
                     )
                  );
            }
      }
   }

   private void renderButterflies(GuiGraphics var1, float var2, long var3) {
      if (!this.butterflies.isEmpty()) {
         for (AddonBranchScreen.Butterfly var6 : this.butterflies) {
            var6.x = var6.x + var6.vx * var2;
            var6.y = var6.y + (var6.vy + Mth.sin((float)var3 / 320.0F + var6.phase) * 16.0F) * var2;
            if (var6.x < 22.0F) {
               var6.x = 22.0F;
               var6.vx = Math.abs(var6.vx);
            }

            if (var6.x > 348.0F) {
               var6.x = 348.0F;
               var6.vx = -Math.abs(var6.vx);
            }

            if (var6.y < 59.0F) {
               var6.y = 59.0F;
               var6.vy = Math.abs(var6.vy) + 4.0F;
            }

            if (var6.y > 213.0F) {
               var6.y = 213.0F;
               var6.vy = -Math.abs(var6.vy) - 4.0F;
            }

            int var7 = Math.round(var6.x);
            int var8 = Math.round(var6.y);
            boolean var9 = Mth.sin((float)var3 / 68.0F + var6.phase) > 0.0F;
            int var10 = var9 ? -2 : 0;
            var1.fill(var7 - 3, var8 + var10, var7 - 1, var8 + var10 + 3, var6.wingEdge);
            var1.fill(var7 - 2, var8 + var10, var7 - 1, var8 + var10 + 2, var6.wingMain);
            var1.fill(var7 + 1, var8 + var10, var7 + 3, var8 + var10 + 3, var6.wingEdge);
            var1.fill(var7 + 1, var8 + var10, var7 + 2, var8 + var10 + 2, var6.wingMain);
            var1.fill(var7 - 1, var8, var7 + 1, var8 + 2, -15068142);
         }
      }
   }

   private void renderFloatingHearts(GuiGraphics var1, long var2) {
      Iterator var4 = this.floatingHearts.iterator();

      while (var4.hasNext()) {
         AddonBranchScreen.FloatingHeart var5 = (AddonBranchScreen.FloatingHeart)var4.next();
         float var6 = (float)(var2 - var5.t0) / 1000.0F;
         if (var6 > 1.15F) {
            var4.remove();
         } else {
            float var7 = var5.x0 + var5.vx * var6 + Mth.sin(var6 * 7.0F) * 3.0F;
            float var8 = var5.y0 + var5.vy * var6;
            float var9 = 1.0F - Mth.clamp((var6 - 0.65F) / 0.5F, 0.0F, 1.0F);
            int var10 = (int)(var9 * 255.0F) << 24;
            int var11 = var10 | var5.col & 16777215;
            int var12 = Math.round(var7);
            int var13 = Math.round(var8);
            var1.fill(var12 - 2, var13 - 1, var12, var13 + 1, var11);
            var1.fill(var12 + 1, var13 - 1, var12 + 3, var13 + 1, var11);
            var1.fill(var12 - 1, var13, var12 + 2, var13 + 2, var11);
            var1.fill(var12, var13 + 2, var12 + 1, var13 + 3, var11);
         }
      }
   }

   private void renderSkillNode(
      GuiGraphics var1, AddonSkill var2, int var3, int var4, int var5, double var6, double var8, AddonClientState.ClientBranch var10, long var11, double var13
   ) {
      double var15 = 420.0 + var2.gridX * 80.0 + var2.gridY * 30.0;
      if (!(var13 < var15)) {
         double var17 = clamp01((var13 - var15) / 600.0);
         float var19 = (float)elasticOut(var17, 1.25, 0.8);
         if (!(var19 <= 0.01F)) {
            double var20 = var6 - var4;
            double var22 = var8 - var5;
            boolean var24 = var13 >= 320.0 && this.hoveredWallCol < 0 && var20 * var20 + var22 * var22 <= 361.0;
            if (var24) {
               this.hoveredSkill = var2;
            }

            float var25 = this.springs.get(var2.id).evaluate(var11, var24);
            float var26 = var19 * (1.0F + 0.13F * Math.min(var25, 1.15F));
            boolean var27 = this.locallyUnlocked.contains(var2.id);
            boolean var28 = this.isWallClosedVisual(var2.gridX);
            boolean var29 = var28 || this.isNodeLockStillIntact(var2);
            boolean var30 = this.parentsUnlockedVisual(var2);
            boolean var31 = AddonSkillsData.remainingForTier(this.branch, this.locallyUnlocked, var2.tier) == 0;
            boolean var32 = !var27 && !var29 && var30 && var31 && this.availablePointsVisual(var10) > 0 && this.activeTake == null && this.activeWall == null;
            float var33 = 0.0F;
            float var34 = 0.0F;
            AddonBranchScreen.NodeBreak var35 = this.findNodeBreak(var2.id);
            if (var35 != null && !var35.shattered) {
               double var36 = var11 - var35.t0;
               if (var36 >= 0.0 && var36 < 250.0) {
                  double var38 = var36 / 250.0;
                  float var40 = (float)(1.3 + 2.0 * var38);
                  var33 += Mth.sin((float)(var36 * 0.16)) * var40;
                  var34 += Mth.cos((float)(var36 * 0.21)) * var40 * 0.65F;
               }
            }

            if (var2.id.equals(this.shakeSkillId) && var11 < this.shakeLockUntil) {
               float var44 = (float)(this.shakeLockUntil - var11) / 240.0F;
               var33 += Mth.sin(var44 * 30.0F) * 3.0F * var44;
            }

            float var45 = 0.0F;
            if (this.activeTake != null && this.activeTake.skill.id.equals(var2.id)) {
               double var37 = var11 - this.activeTake.t0;
               double var39;
               if (var37 < 70.0) {
                  double var41 = 1.0 - var37 / 70.0;
                  var39 = 1.0 + 0.16 * (1.0 - var41 * var41);
               } else {
                  double var57 = (var37 - 70.0) / 1000.0;
                  var39 = 1.0 + swingDamped(var57, 0.16, 9.0, 24.1660973353061);
                  if (Math.abs(var39 - 1.0) < 0.004) {
                     var39 = 1.0;
                  }
               }

               var26 *= (float)var39;
               double var58 = clamp01(var37 / 760.0);
               if (var58 < 0.72) {
                  var45 = (float)(1.0 - var58 / 0.72);
               }

               if (var58 < 0.88) {
                  float var43 = (float)(var58 / 0.88);
                  drawShockwaveRing(var1, var4, var5, 18.0F + var43 * 44.0F, 1.0F - var43, this.branch.accentColor);
                  drawShockwaveRing(var1, var4, var5, 12.0F + var43 * 28.0F, (1.0F - var43) * 0.85F, -1854);
               }
            }

            var1.pose().pushPose();
            var1.pose().translate(var4 + var33, var5 + var34, 0.0F);
            var1.pose().scale(var26, var26, 1.0F);
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            if (var32) {
               float var46 = 0.45F + 0.35F * Mth.sin((float)(var13 / 260.0 + var3));
               RenderSystem.setShaderColor(1.0F, 0.94F, 0.62F, var46);
               var1.blitSprite(GLOW_SPRITE, -26, -26, 52, 52);
               RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
            }

            var1.blitSprite(MEDAL_SHADOW, -21, -19, 42, 42);
            if (var27) {
               Identifier var48 = var24 ? MEDAL_GOLD_HOVER : MEDAL_GOLD;
               float[] var50 = tierMedalTint(var2.gridX);
               RenderSystem.setShaderColor(var50[0], var50[1], var50[2], 1.0F);
               var1.blitSprite(var48, -19, -19, 38, 38);
               RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
            } else {
               Identifier var47 = !var29 && var30 ? (var24 ? MEDAL_EMPTY_HOVER : MEDAL_EMPTY) : (var24 ? MEDAL_LOCKED_HOVER : MEDAL_LOCKED);
               var1.blitSprite(var47, -19, -19, 38, 38);
            }

            boolean var49 = var29 || !var27 && !var30;
            if (!var49 && var25 > 0.01F) {
               Item[] var51 = FAN_ITEMS.get(var2);
               if (var51 != null && var51.length >= 2) {
                  float var55 = Mth.clamp(var25, 0.0F, 1.15F);
                  var1.pose().pushPose();
                  var1.pose().translate(-10.5F * var55, -3.5F * var55, 0.0F);
                  var1.pose().mulPose(Axis.ZP.rotationDegrees(-24.0F * var55));
                  var1.pose().scale(0.76F * var55, 0.76F * var55, 1.0F);
                  var1.renderItem(new ItemStack(var51[0]), -8, -8);
                  var1.pose().popPose();
                  var1.pose().pushPose();
                  var1.pose().translate(10.5F * var55, -3.5F * var55, 0.0F);
                  var1.pose().mulPose(Axis.ZP.rotationDegrees(24.0F * var55));
                  var1.pose().scale(0.76F * var55, 0.76F * var55, 1.0F);
                  var1.renderItem(new ItemStack(var51[1]), -8, -8);
                  var1.pose().popPose();
               }
            }

            var1.pose().pushPose();
            var1.pose().translate(0.0F, 0.0F, 10.0F);
            var1.pose().scale(1.16F, 1.16F, 1.0F);
            var1.renderItem(new ItemStack(var2.iconItem), -8, -8);
            var1.pose().popPose();
            if (var49) {
               var1.pose().pushPose();
               var1.pose().translate(0.0F, 0.0F, 200.0F);
               var1.fill(-14, -14, 14, 14, -1727197932);
               if (var29) {
                  RenderSystem.enableBlend();
                  RenderSystem.defaultBlendFunc();
                  var1.blitSprite(SMALL_LOCK_SPRITE, -5, -7, 10, 14);
               }

               var1.pose().popPose();
            }

            if (var27) {
               long var52 = (var11 + var3 * 670L) % 4200L;
               if (var52 < 380L) {
                  float var56 = (float)var52 / 380.0F;
                  int var59 = Math.round(Mth.lerp(var56, -14.0F, 14.0F));
                  var1.pose().pushPose();
                  var1.pose().translate(0.0F, 0.0F, 205.0F);
                  var1.fill(var59 - 2, -13, var59 + 2, 13, 1157626056);
                  var1.pose().popPose();
               }
            }

            if (var32) {
               float var53 = Mth.sin((float)(var13 / 210.0 + var3)) * 1.8F;
               var1.pose().pushPose();
               var1.pose().translate(0.0F, var53, 210.0F);
               RenderSystem.enableBlend();
               RenderSystem.defaultBlendFunc();
               var1.blitSprite(PLUS_SPRITE, 8, -19, 11, 11);
               var1.pose().popPose();
            }

            if (var45 > 0.02F) {
               int var54 = (int)(var45 * 215.0F) << 24;
               var1.pose().pushPose();
               var1.pose().translate(0.0F, 0.0F, 215.0F);
               var1.fill(-16, -16, 16, 16, var54 | 16775372);
               var1.pose().popPose();
            }

            var1.pose().popPose();
         }
      }
   }

   private void renderColumnVeils(GuiGraphics var1, long var2, double var4) {
      for (int var6 = 1; var6 <= 4; var6++) {
         double var7 = clamp01((var4 - (330.0 + var6 * 70.0)) / 180.0);
         if (!(var7 <= 0.0)) {
            float var9 = 0.0F;
            if (this.activeWall != null && this.activeWall.col == var6) {
               double var10 = var2 - this.activeWall.t0;
               if (var10 < 750.0) {
                  var9 = COL_DARKNESS[var6];
               } else {
                  double var12 = clamp01((var10 - 750.0) / 400.0);
                  var9 = (float)(COL_DARKNESS[var6] * (1.0 - smoothstep(var12)));
               }
            } else if (this.isWallClosedVisual(var6)) {
               var9 = COL_DARKNESS[var6];
            }

            var9 *= (float)smoothstep(var7);
            if (var9 > 0.01F) {
               int var15 = (int)(var9 * 255.0F) << 24 | 394762;
               var1.pose().pushPose();
               var1.pose().translate(0.0F, 0.0F, 225.0F);
               var1.fill(COL_LEFT[var6], 49, COL_RIGHT[var6], 235, var15);
               var1.pose().popPose();
            }
         }
      }
   }

   private void renderWallChains(GuiGraphics var1, long var2, double var4) {
      var1.pose().pushPose();
      var1.pose().translate(0.0F, 0.0F, 240.0F);
      RenderSystem.enableBlend();
      RenderSystem.defaultBlendFunc();

      for (int var6 = 1; var6 <= 4; var6++) {
         double var7 = clamp01((var4 - (330.0 + var6 * 70.0)) / 180.0);
         if (!(var7 <= 0.0)) {
            double var9;
            if (this.activeWall != null && this.activeWall.col == var6) {
               double var11 = var2 - this.activeWall.t0;
               if (var11 < 530.0) {
                  var9 = 235.0;
               } else {
                  double var13 = clamp01((var11 - 530.0) / 900.0);
                  double var15 = chainLiftCurve(var13);
                  var9 = 235.0 - 170.0 * var15;
               }
            } else if (this.isWallClosedVisual(var6)) {
               var9 = 235.0;
            } else {
               var9 = 65.0;
            }

            float var17 = (float)smoothstep(var7);
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, var17);
            int var12 = COL_LEFT[var6] - 3;
            int var18 = Math.round((float)var9);

            for (int var14 = var18 - 12; var14 > 37; var14 -= 12) {
               var1.blit(CHAIN_TEX, var12, var14, 0.0F, 0.0F, 6, 12, 6, 12);
            }
         }
      }

      RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
      var1.pose().popPose();
   }

   private void renderWallPadlocks(GuiGraphics var1, long var2, double var4) {
      var1.pose().pushPose();
      var1.pose().translate(0.0F, 0.0F, 275.0F);

      for (int var6 = 1; var6 <= 4; var6++) {
         double var7 = clamp01((var4 - (330.0 + var6 * 70.0)) / 180.0);
         if (!(var7 <= 0.0)) {
            boolean var9 = false;
            float var10 = 0.0F;
            float var11 = 0.0F;
            if (this.activeWall != null && this.activeWall.col == var6) {
               double var12 = var2 - this.activeWall.t0;
               if (var12 < 450.0) {
                  var9 = true;
                  double var14 = var12 / 450.0;
                  float var16 = (float)(1.5 + 2.4 * var14);
                  var10 = Mth.sin((float)(var12 * 0.19)) * var16;
                  var11 = Mth.cos((float)(var12 * 0.25)) * var16 * 0.7F;
               }
            } else if (this.isWallClosedVisual(var6)) {
               var9 = true;
            }

            if (var9) {
               int var22 = var6 + 1;
               int var13 = AddonSkillsData.remainingForTier(this.branch, this.locallyUnlocked, var22);
               boolean var23 = this.hoveredWallCol == var6;
               if (this.shakeWallCol == var6 && var2 < this.shakeLockUntil) {
                  float var15 = (float)(this.shakeLockUntil - var2) / 240.0F;
                  var10 += Mth.sin(var15 * 30.0F) * 3.0F * var15;
               }

               int var24 = COL_LEFT[var6];
               float var25 = (float)smoothstep(var7) * (var23 ? 1.12F : 1.0F);
               var1.pose().pushPose();
               var1.pose().translate(var24 + var10, 142.0F + var11, 0.0F);
               var1.pose().scale(var25, var25, 1.0F);
               RenderSystem.enableBlend();
               RenderSystem.defaultBlendFunc();
               if (var13 == 0) {
                  float var17 = 0.55F + 0.35F * Mth.sin((float)var2 / 180.0F);
                  RenderSystem.setShaderColor(1.0F, 0.9F, 0.45F, var17);
                  var1.blitSprite(GLOW_SPRITE, -22, -22, 44, 44);
                  RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
               }

               var1.blit(WALL_LOCK_TEX, -10, -14, 0.0F, 0.0F, 20, 28, 20, 28);
               var1.fill(-7, -1, 7, 11, -6380113);
               var1.fill(-6, 0, 6, 10, -5195838);
               String var26 = String.valueOf(var13);
               int var18 = this.font.width(var26);
               int var19 = -var18 / 2;
               byte var20 = 1;
               int var21 = var13 == 0 ? -8323296 : -1;
               var1.drawString(this.font, var26, var19 - 1, var20, -16777216, false);
               var1.drawString(this.font, var26, var19 + 1, var20, -16777216, false);
               var1.drawString(this.font, var26, var19, var20 - 1, -16777216, false);
               var1.drawString(this.font, var26, var19, var20 + 1, -16777216, false);
               var1.drawString(this.font, var26, var19, var20, var21, false);
               var1.pose().popPose();
            }
         }
      }

      var1.pose().popPose();
   }

   private void tickTakeAnim(long var1) {
      if (this.activeTake != null) {
         double var3 = var1 - this.activeTake.t0;
         if (!this.activeTake.chimePlayed && var3 >= 30.0) {
            this.activeTake.chimePlayed = true;
            this.playUiSound(SoundEvents.EXPERIENCE_ORB_PICKUP, 0.24F, 1.12F);
         }

         if (var3 >= 760.0) {
            this.activeTake = null;
            this.tryTriggerNextWallUnlock(var1);
         }
      }
   }

   private void tickWallAnim(long var1) {
      if (this.activeWall != null) {
         double var3 = var1 - this.activeWall.t0;
         if (var3 < 450.0 && (int)(var3 / 110.0) > this.activeWall.rattleStep) {
            this.activeWall.rattleStep = (int)(var3 / 110.0);
            this.playUiSound(SND_STONE_HIT, 0.25F, 1.22F + this.activeWall.rattleStep * 0.08F);
         }

         if (!this.activeWall.lockShattered && var3 >= 450.0) {
            this.activeWall.lockShattered = true;
            this.spawnSteelShatter(COL_LEFT[this.activeWall.col], 142.0F, 24, var1);
            this.leftLantern.impulse(-5.8, -1.2);
            this.rightLantern.impulse(5.8, -1.2);
            this.playUiSound(SND_STONE_HIT, 0.65F, 0.78F);
            this.playUiSound(SND_AMETHYST, 0.55F, 0.96F);
         }

         if (!this.activeWall.chainSoundPlayed && var3 >= 530.0) {
            this.activeWall.chainSoundPlayed = true;
            this.playUiSound(SoundEvents.CHAIN_BREAK, 0.68F, 1.12F);
         }

         boolean var5 = var3 > 1530.0;

         for (AddonBranchScreen.NodeBreak var7 : this.activeWall.nodeBreaks) {
            double var8 = var1 - var7.t0;
            if (!var7.shattered && var8 >= 250.0) {
               var7.shattered = true;
               int[] var10 = this.nodeCenters.get(var7.skill.id);
               if (var10 != null) {
                  this.spawnSteelShatter(var10[0], var10[1], 16, var1);
               }

               this.playUiSound(SND_STONE_HIT, 0.36F, 1.24F + this.rng.nextFloat() * 0.16F);
               this.playUiSound(SND_AMETHYST, 0.34F, 1.22F + this.rng.nextFloat() * 0.14F);
            }

            if (!var7.shattered || var8 < 430.0) {
               var5 = false;
            }
         }

         if (var5) {
            this.activeWall = null;
            this.tryTriggerNextWallUnlock(var1);
         }
      }
   }

   private void tryTriggerNextWallUnlock(long var1) {
      if (this.activeWall == null && this.activeTake == null) {
         for (int var3 = 1; var3 <= 4; var3++) {
            int var4 = var3 + 1;
            if (this.isWallClosedVisual(var3) && AddonSkillsData.remainingForTier(this.branch, this.locallyUnlocked, var4) == 0) {
               ArrayList var5 = new ArrayList();

               for (AddonSkill var7 : this.skills) {
                  if (var7.gridX == var3) {
                     var5.add(var7);
                  }
               }

               this.activeWall = new AddonBranchScreen.WallUnlockAnim(var3, var1, var5);
               this.shownWallTier = Math.max(this.shownWallTier, var4);
               AddonClientState.markLocalTierSeen(this.branch, this.shownWallTier);
               BoryaAddonClient.sendMarkTierSeen(this.branch, this.shownWallTier);
               this.playUiSound(SND_RISER, 0.35F, 1.15F);
               return;
            }
         }
      }
   }

   public boolean mouseClicked(double var1, double var3, int var5) {
      if (this.activeWall != null || this.activeTake != null) {
         this.skipAllBranchAnimations();
         return true;
      }

      if (var5 != 0) {
         return super.mouseClicked(var1, var3, var5);
      }

      long var6 = System.currentTimeMillis();
      if (var6 - this.openTimeMs < 320.0) {
         return true;
      }

      double var8 = (var1 - this.boardOx) / this.boardScale;
      double var10 = (var3 - this.boardOy) / this.boardScale;

      for (AddonBranchScreen.VerletLantern var15 : new AddonBranchScreen.VerletLantern[]{this.leftLantern, this.rightLantern}) {
         double var16 = var15.x[4];
         double var18 = var15.y[4] + 6.0;
         if (Math.hypot(var8 - var16, var10 - var18) < 22.0) {
            var15.impulse(var15.side * (5.5 + this.rng.nextDouble() * 3.0), -1.5);
            this.emitLanternInteraction((float)var16, (float)var18, var6, true);
            return true;
         }
      }

      if (this.branch == AddonBranch.FRIEND && var8 >= 322.0 && var8 <= 356.0 && var10 >= 189.0 && var10 <= 235.0) {
         this.petHappyUntilMs = var6 + 1500L;
         this.playUiSound(SND_PURR, 0.55F, 1.0F + this.rng.nextFloat() * 0.12F);

         for (int var28 = 0; var28 < 6; var28++) {
            this.floatingHearts
               .add(
                  new AddonBranchScreen.FloatingHeart(
                     337.0F + (this.rng.nextFloat() - 0.5F) * 18.0F,
                     203.0F,
                     (this.rng.nextFloat() - 0.5F) * 22.0F,
                     -24.0F - this.rng.nextFloat() * 18.0F,
                     var6 + var28 * 70L,
                     var28 % 2 == 0 ? -41842 : -19511
                  )
               );
         }

         return true;
      } else if (this.branch == AddonBranch.HERD && var8 >= 12.0 && var8 <= 76.0 && var10 >= 183.0 && var10 <= 235.0) {
         this.playUiSound(SoundEvents.GRASS_HIT, 0.35F, 1.15F);

         for (int var27 = 0; var27 < 10; var27++) {
            this.sparks
               .add(
                  new AddonBranchScreen.Spark(
                     (float)var8,
                     (float)var10 - 6.0F,
                     (this.rng.nextFloat() - 0.5F) * 55.0F,
                     -22.0F - this.rng.nextFloat() * 30.0F,
                     0.65F,
                     2,
                     var27 % 2 == 0 ? -667045 : -2841551,
                     var6
                  )
               );
         }

         return true;
      } else if (this.branch == AddonBranch.GARDEN && var8 >= 12.0 && var8 <= 76.0 && var10 >= 183.0 && var10 <= 235.0) {
         this.playUiSound(SoundEvents.AZALEA_LEAVES_HIT, 0.4F, 1.1F);
         int[] var26 = new int[]{-8656770, -7335, -36712, -10303233};

         for (int var31 = 0; var31 < 12; var31++) {
            this.sparks
               .add(
                  new AddonBranchScreen.Spark(
                     (float)var8,
                     (float)var10 - 6.0F,
                     (this.rng.nextFloat() - 0.5F) * 65.0F,
                     -25.0F - this.rng.nextFloat() * 35.0F,
                     0.75F,
                     2,
                     var26[this.rng.nextInt(var26.length)],
                     var6
                  )
               );
         }

         return true;
      } else if (this.activeTake == null && this.activeWall == null) {
         AddonClientState.ClientBranch var25 = AddonClientState.get(this.branch);
         if (this.hoveredWallCol >= 1) {
            int var30 = this.hoveredWallCol;
            int var33 = var30 + 1;
            if (AddonSkillsData.remainingForTier(this.branch, this.locallyUnlocked, var33) == 0) {
               this.tryTriggerNextWallUnlock(var6);
            } else {
               this.shakeWallCol = var30;
               this.shakeSkillId = null;
               this.shakeLockUntil = var6 + 240L;
               this.playUiSound(SND_STONE_HIT, 0.35F, 0.62F);
            }

            return true;
         } else {
            if (this.hoveredSkill != null) {
               AddonSkill var29 = this.hoveredSkill;
               boolean var32 = this.locallyUnlocked.contains(var29.id);
               boolean var34 = !this.isWallClosedVisual(var29.gridX) && AddonSkillsData.remainingForTier(this.branch, this.locallyUnlocked, var29.tier) == 0;
               boolean var35 = !var32 && var34 && this.parentsUnlockedVisual(var29) && this.availablePointsVisual(var25) > 0;
               if (var35) {
                  this.locallyUnlocked.add(var29.id);
                  BoryaAddonClient.requestUnlock(var29.id);
                  this.activeTake = new AddonBranchScreen.TakeAnim(var29, var6);
                  int[] var17 = this.nodeCenters.get(var29.id);
                  if (var17 != null) {
                     this.spawnUnlockSparks(var17[0], var17[1], var6);

                     for (AddonSkill var19 : this.skills) {
                        for (String var23 : var19.parents) {
                           if (var23.equals(var29.id)) {
                              int[] var24 = this.nodeCenters.get(var19.id);
                              if (var24 != null) {
                                 this.pipePulses.add(new AddonBranchScreen.PipePulse(var17[0], var17[1], var24[0], var24[1], var6 + 30L, 320L));
                              }
                           }
                        }
                     }
                  }

                  this.playUiSound(SND_AMETHYST, 0.65F, 1.02F + this.rng.nextFloat() * 0.12F);
                  this.playUiSound(SND_STONE_HIT, 0.35F, 1.15F);
                  this.leftLantern.impulse(-3.2, -0.5);
                  this.rightLantern.impulse(3.2, -0.5);
                  return true;
               }

               if (!var32) {
                  this.shakeSkillId = var29.id;
                  this.shakeWallCol = this.isWallClosedVisual(var29.gridX) ? var29.gridX : -1;
                  this.shakeLockUntil = var6 + 240L;
                  this.playUiSound(SND_STONE_HIT, 0.32F, 0.65F);
                  return true;
               }
            }

            return super.mouseClicked(var1, var3, var5);
         }
      } else {
         return true;
      }
   }

   private boolean isWallClosedVisual(int var1) {
      return var1 <= 0 ? false : this.shownWallTier < var1 + 1;
   }

   private boolean isNodeLockStillIntact(AddonSkill var1) {
      AddonBranchScreen.NodeBreak var2 = this.findNodeBreak(var1.id);
      return var2 != null && !var2.shattered;
   }

   private boolean parentsUnlockedVisual(AddonSkill var1) {
      for (String var5 : var1.parents) {
         if (!this.locallyUnlocked.contains(var5)) {
            return false;
         }
      }

      return true;
   }

   private int availablePointsVisual(AddonClientState.ClientBranch var1) {
      return Math.max(0, var1.level - this.locallyUnlocked.size());
   }

   private AddonBranchScreen.NodeBreak findNodeBreak(String var1) {
      if (this.activeWall == null) {
         return null;
      }

      for (AddonBranchScreen.NodeBreak var3 : this.activeWall.nodeBreaks) {
         if (var3.skill.id.equals(var1)) {
            return var3;
         }
      }

      return null;
   }

   private void spawnUnlockSparks(float var1, float var2, long var3) {
      int[] var5 = new int[]{-2904, -11193, this.branch.accentColor, -1};

      for (int var6 = 0; var6 < 32; var6++) {
         float var7 = (float)(var6 * (Math.PI / 16) + (this.rng.nextFloat() - 0.5F) * 0.22F);
         float var8 = 46.0F + this.rng.nextFloat() * 88.0F;
         float var9 = Mth.cos(var7) * var8;
         float var10 = Mth.sin(var7) * var8 - 22.0F;
         float var11 = 0.45F + this.rng.nextFloat() * 0.38F;
         int var12 = this.rng.nextFloat() < 0.45F ? 3 : 2;
         this.sparks.add(new AddonBranchScreen.Spark(var1, var2, var9, var10, var11, var12, var5[this.rng.nextInt(var5.length)], var3));
      }
   }

   private void spawnSteelShatter(float var1, float var2, int var3, long var4) {
      int[] var6 = new int[]{-4669240, -7695716, -10656401, -2498330, -12959672};

      for (int var7 = 0; var7 < var3; var7++) {
         float var8 = (this.rng.nextFloat() - 0.5F) * 18.0F;
         float var9 = (this.rng.nextFloat() - 0.5F) * 20.0F;
         float var10 = var8 * 4.6F + (this.rng.nextFloat() - 0.5F) * 80.0F;
         float var11 = var9 * 2.5F - 85.0F - this.rng.nextFloat() * 95.0F;
         int var12 = 2 + this.rng.nextInt(3);
         int var13 = 2 + this.rng.nextInt(3);
         this.shards.add(new AddonBranchScreen.Shard(var1 + var8, var2 + var9, var10, var11, var12, var13, var6[this.rng.nextInt(var6.length)], var4));
      }

      for (int var14 = 0; var14 < 14; var14++) {
         float var15 = this.rng.nextFloat() * 6.283F;
         float var16 = 35.0F + this.rng.nextFloat() * 70.0F;
         this.sparks
            .add(
               new AddonBranchScreen.Spark(
                  var1,
                  var2,
                  Mth.cos(var15) * var16,
                  Mth.sin(var15) * var16 - 16.0F,
                  0.45F,
                  2,
                  var14 % 2 == 0 ? -2904 : this.branch.accentColor,
                  var4
               )
            );
      }
   }

   private void renderAmbientMotes(GuiGraphics var1, float var2, long var3) {
      for (AddonBranchScreen.AmbientMote var6 : this.ambientMotes) {
         var6.x = var6.x + (var6.vx + Mth.sin((float)var3 / 900.0F + var6.phase) * 4.0F) * var2;
         var6.y = var6.y + var6.vy * var2;
         if (var6.x < 14.0F) {
            var6.x = 354.0F;
         }

         if (var6.x > 356.0F) {
            var6.x = 16.0F;
         }

         if (var6.y < 51.0F) {
            var6.y = 231.0F;
         }

         if (var6.y > 233.0F) {
            var6.y = 53.0F;
         }

         float var7 = 0.24F + 0.2F * Mth.sin((float)var3 / 500.0F + var6.phase);
         int var8 = (int)(var7 * 255.0F) << 24 | var6.rgb & 16777215;
         int var9 = Math.round(var6.x);
         int var10 = Math.round(var6.y);
         var1.fill(var9, var10, var9 + var6.size, var10 + var6.size, var8);
      }
   }

   private void renderPipePulses(GuiGraphics var1, long var2) {
      Iterator var4 = this.pipePulses.iterator();

      while (var4.hasNext()) {
         AddonBranchScreen.PipePulse var5 = (AddonBranchScreen.PipePulse)var4.next();
         if (var2 >= var5.t0) {
            float var6 = (float)(var2 - var5.t0) / (float)var5.durationMs;
            if (var6 >= 1.0F) {
               var4.remove();
            } else {
               float[] var7 = samplePipePoint(var5.x1, var5.y1, var5.x2, var5.y2, var6);
               int var8 = Math.round(var7[0]);
               int var9 = Math.round(var7[1]);
               var1.fill(var8 - 4, var9 - 4, var8 + 5, var9 + 5, 1996488704 | this.branch.accentColor & 16777215);
               var1.fill(var8 - 2, var9 - 2, var8 + 3, var9 + 3, -1854);
            }
         }
      }
   }

   private void renderShardsAndSparks(GuiGraphics var1, long var2) {
      Iterator var4 = this.shards.iterator();

      while (var4.hasNext()) {
         AddonBranchScreen.Shard var5 = (AddonBranchScreen.Shard)var4.next();
         float var6 = (float)(var2 - var5.t0) / 1000.0F;
         if (var6 > 0.85F) {
            var4.remove();
         } else {
            float var7 = var5.x0 + var5.vx * var6;
            float var8 = var5.y0 + var5.vy * var6 + 450.0F * var6 * var6;
            float var9 = 1.0F - Mth.clamp((var6 - 0.48F) / 0.37F, 0.0F, 1.0F);
            int var10 = (int)(var9 * 255.0F) << 24 | var5.rgb & 16777215;
            int var11 = Math.round(var7);
            int var12 = Math.round(var8);
            var1.fill(var11, var12, var11 + var5.w, var12 + var5.h, var10);
            var1.fill(var11, var12, var11 + var5.w, var12 + 1, (int)(var9 * 180.0F) << 24 | 1381656);
         }
      }

      Iterator var14 = this.sparks.iterator();

      while (var14.hasNext()) {
         AddonBranchScreen.Spark var15 = (AddonBranchScreen.Spark)var14.next();
         float var16 = (float)(var2 - var15.t0) / 1000.0F;
         if (var16 > var15.lifeSec) {
            var14.remove();
         } else {
            float var17 = var15.x0 + var15.vx * var16;
            float var18 = var15.y0 + var15.vy * var16 + 90.0F * var16 * var16;
            float var19 = 1.0F - var16 / var15.lifeSec;
            int var20 = (int)(var19 * 255.0F) << 24 | var15.rgb & 16777215;
            int var21 = Math.round(var17);
            int var13 = Math.round(var18);
            var1.fill(var21, var13, var21 + var15.size, var13 + var15.size, var20);
         }
      }
   }

   private static void drawShockwaveRing(GuiGraphics var0, int var1, int var2, float var3, float var4, int var5) {
      int var6 = (int)(Mth.clamp(var4, 0.0F, 1.0F) * 215.0F) << 24 | var5 & 16777215;
      byte var7 = 28;

      for (int var8 = 0; var8 < var7; var8++) {
         float var9 = (float)(var8 * ((Math.PI * 2) / var7));
         int var10 = var1 + Math.round(Mth.cos(var9) * var3);
         int var11 = var2 + Math.round(Mth.sin(var9) * var3);
         var0.fill(var10 - 1, var11 - 1, var10 + 1, var11 + 1, var6);
      }
   }

   private static float[] samplePipePoint(int var0, int var1, int var2, int var3, float var4) {
      if (var1 == var3) {
         return new float[]{Mth.lerp(var4, var0, var2), var1};
      }

      int var5 = (var0 + var2) / 2;
      float var6 = Math.abs(var5 - var0);
      float var7 = Math.abs(var3 - var1);
      float var8 = Math.abs(var2 - var5);
      float var9 = Math.max(1.0F, var6 + var7 + var8);
      float var10 = var4 * var9;
      if (var10 <= var6) {
         return new float[]{Mth.lerp(var10 / Math.max(1.0F, var6), var0, var5), var1};
      }

      var10 -= var6;
      if (var10 <= var7) {
         return new float[]{var5, Mth.lerp(var10 / Math.max(1.0F, var7), var1, var3)};
      }

      var10 -= var7;
      return new float[]{Mth.lerp(var10 / Math.max(1.0F, var8), var5, var2), var3};
   }

   private static double clamp01(double var0) {
      return Math.max(0.0, Math.min(1.0, var0));
   }

   private static double smoothstep(double var0) {
      double var2 = clamp01(var0);
      return var2 * var2 * (3.0 - 2.0 * var2);
   }

   private static double overshoot(double var0, double var2) {
      double var4 = clamp01(var0) - 1.0;
      return 1.0 + (var2 + 1.0) * var4 * var4 * var4 + var2 * var4 * var4;
   }

   private static double[] windowHalfSize(double var0) {
      double var2 = overshoot(clamp01(var0 / 192.0), 1.4);
      double var4 = overshoot(clamp01((var0 - 128.0) / 192.0), 1.4);
      return new double[]{14.0 + 171.0 * var2, 14.0 + 108.0 * var4};
   }

   private static double elasticOut(double var0, double var2, double var4) {
      double var6 = clamp01(var0);
      if (var6 <= 0.0) {
         return 0.0;
      } else {
         return var6 >= 1.0 ? 1.0 : 1.0 + Math.pow(2.0, -9.0 * var6) * Math.sin((var6 - var4 / 4.0) * (Math.PI * 2) / var4) * var2 * 0.28;
      }
   }

   private static double swingDamped(double var0, double var2, double var4, double var6) {
      return var2 * Math.exp(-var4 * var0) * Math.cos(var6 * var0);
   }

   private static double chainLiftCurve(double var0) {
      if (var0 <= 0.0) {
         return 0.0;
      } else if (var0 >= 1.0) {
         return 1.0;
      } else {
         double var2 = 0.45;
         if (var0 < var2) {
            double var10 = var0 / var2;
            return var10 * var10;
         } else {
            double var4 = (var0 - var2) / (1.0 - var2);
            double var6 = 13.962634015954636;
            double var8 = 2.0 * (1.0 - var2) / var2;
            return 1.0 + var8 / var6 * Math.exp(-5.0 * var4) * Math.sin(var6 * var4);
         }
      }
   }

   private static float[] tierMedalTint(int var0) {
      return switch (var0) {
         case 0 -> new float[]{1.0F, 1.0F, 1.0F};
         case 1 -> new float[]{1.0F, 0.78F, 0.56F};
         case 2 -> new float[]{0.76F, 0.92F, 1.0F};
         case 3 -> new float[]{0.92F, 0.74F, 1.0F};
         default -> new float[]{1.0F, 0.9F, 0.48F};
      };
   }

   private void drawTitlePlaque(GuiGraphics var1, String var2, double var3) {
      double var5 = clamp01((var3 - 250.0) / 420.0);
      float var7 = (float)Mth.lerp(overshoot(var5, 1.4), -32.0, -10.0);
      int var8 = this.font.width(var2);
      float var9 = 1.25F;
      int var10 = Math.round(var8 * var9);
      int var11 = Math.max(114, var10 + 48);
      int var12 = 185 - var11 / 2;
      int var13 = var12 + var11;
      int var14;
      int var15;
      int var16;
      int var17;
      switch (this.branch) {
         case HERD:
            var14 = -2504797;
            var15 = -8558780;
            var16 = -9748969;
            var17 = -11391730;
            break;
         case GARDEN:
            var14 = -3221307;
            var15 = -10653611;
            var16 = -14460633;
            var17 = -15121892;
            break;
         case COOP:
         default:
            var14 = -1521550;
            var15 = -7049694;
            var16 = -8773062;
            var17 = -10610902;
            break;
         case FISH:
            var14 = -6362891;
            var15 = -12681580;
            var16 = -15447184;
            var17 = -15845548;
            break;
         case NETHER:
            var14 = -30142;
            var15 = -7590629;
            var16 = -11135468;
            var17 = -13038324;
            break;
         case END:
            var14 = -3109633;
            var15 = -9882218;
            var16 = -13363122;
            var17 = -14545354;
      }

      var1.pose().pushPose();
      var1.pose().translate(0.0F, var7, 275.0F);
      var1.fill(var12, 0, var13, 26, -16777216);
      var1.fill(var12 + 1, 1, var13 - 1, 25, var14);
      var1.fill(var12 + 2, 2, var13 - 2, 24, var15);
      var1.fill(var12 + 3, 3, var13 - 3, 23, var16);
      var1.fill(var12 + 4, 4, var13 - 4, 22, var17);
      RenderSystem.enableBlend();
      RenderSystem.defaultBlendFunc();
      var1.blit(this.themePlaqueIconTex, var12 + 6, 6, 0.0F, 0.0F, 14, 14, 14, 14);
      var1.blit(this.themePlaqueIconTex, var13 - 20, 6, 0.0F, 0.0F, 14, 14, 14, 14);
      var1.pose().pushPose();
      var1.pose().translate(185.0F, 8.0F, 0.0F);
      var1.pose().scale(var9, var9, 1.0F);
      var1.drawCenteredString(this.font, var2, 0, 0, -1);
      var1.pose().popPose();
      var1.pose().popPose();
   }

   private void drawXpBar(GuiGraphics var1, AddonClientState.ClientBranch var2) {
      byte var3 = 94;
      byte var4 = 38;
      var1.blitSprite(XP_BG, var3, var4, 182, 5);
      int var5 = Math.round(182.0F * var2.xpFraction(this.branch));
      if (var5 > 0) {
         var1.blitSprite(XP_FILL, 182, 5, 0, 0, var3, var4, var5, 5);
      }

      String var6 = String.valueOf(var2.level);
      int var7 = 185 - this.font.width(var6) / 2;
      byte var8 = 26;
      var1.drawString(this.font, var6, var7 - 1, var8, -16777216, false);
      var1.drawString(this.font, var6, var7 + 1, var8, -16777216, false);
      var1.drawString(this.font, var6, var7, var8 - 1, -16777216, false);
      var1.drawString(this.font, var6, var7, var8 + 1, -16777216, false);
      var1.drawString(this.font, var6, var7, var8, -8323296, false);
      int var9 = this.availablePointsVisual(var2);
      if (var9 > 0) {
         String var10 = "Очки: " + var9;
         int var11 = 264 - this.font.width(var10);
         byte var12 = 24;
         var1.drawString(this.font, var10, var11 - 1, var12, -16777216, false);
         var1.drawString(this.font, var10, var11 + 1, var12, -16777216, false);
         var1.drawString(this.font, var10, var11, var12 - 1, -16777216, false);
         var1.drawString(this.font, var10, var11, var12 + 1, -16777216, false);
         var1.drawString(this.font, var10, var11, var12, -8323296, false);
      }
   }

   private static void drawPipe(GuiGraphics var0, int var1, int var2, int var3, int var4, boolean var5) {
      int var6 = -435681270;
      int var7 = var5 ? -657928 : -10921630;
      if (var2 == var4) {
         int var8 = Math.min(var1, var3);
         int var9 = Math.max(var1, var3);
         var0.fill(var8, var2 - 2, var9, var2 + 3, var6);
         var0.fill(var8, var2 - 1, var9, var2 + 2, var7);
      } else {
         int var10 = (var1 + var3) / 2;
         var0.fill(Math.min(var1, var10) - 2, var2 - 2, Math.max(var1, var10) + 3, var2 + 3, var6);
         var0.fill(var10 - 2, Math.min(var2, var4) - 2, var10 + 3, Math.max(var2, var4) + 3, var6);
         var0.fill(Math.min(var10, var3) - 2, var4 - 2, Math.max(var10, var3) + 3, var4 + 3, var6);
         var0.fill(Math.min(var1, var10) - 1, var2 - 1, Math.max(var1, var10) + 2, var2 + 2, var7);
         var0.fill(var10 - 1, Math.min(var2, var4) - 1, var10 + 2, Math.max(var2, var4) + 2, var7);
         var0.fill(Math.min(var10, var3) - 1, var4 - 1, Math.max(var10, var3) + 2, var4 + 2, var7);
      }
   }

   private void renderWallLockTooltip(GuiGraphics var1, int var2, int var3, int var4) {
      int var5 = var2 + 1;
      int var6 = AddonSkillsData.remainingForTier(this.branch, this.locallyUnlocked, var5);
      ArrayList var7 = new ArrayList();
      short var8 = 210;
      if (var6 == 0) {
         var7.addAll(
            this.font
               .split(
                  Component.literal("Ступень " + var5 + " готова!").withStyle(new ChatFormatting[]{ChatFormatting.GOLD, ChatFormatting.BOLD}), var8
               )
         );
         var7.addAll(this.font.split(Component.literal("Нажми, чтобы сломать замок").withStyle(ChatFormatting.GREEN), var8));
      } else {
         var7.addAll(
            this.font
               .split(
                  Component.literal("Ступень " + var5 + " заперта").withStyle(new ChatFormatting[]{ChatFormatting.GRAY, ChatFormatting.BOLD}), var8
               )
         );
         var7.addAll(
            this.font.split(Component.literal("Открой ещё навыков до этой стены: " + var6).withStyle(ChatFormatting.RED), var8)
         );
      }

      var1.setTooltipForNextFrame(this.font, var7, var3, var4);
   }

   private void renderSkillTooltip(GuiGraphics var1, AddonSkill var2, AddonClientState.ClientBranch var3, int var4, int var5) {
      boolean var6 = this.locallyUnlocked.contains(var2.id);
      boolean var7 = this.isWallClosedVisual(var2.gridX);
      int var8 = AddonSkillsData.remainingForTier(this.branch, this.locallyUnlocked, var2.tier);
      boolean var9 = this.parentsUnlockedVisual(var2);
      int var10 = this.availablePointsVisual(var3);
      ArrayList var11 = new ArrayList();
      short var12 = 215;
      var11.addAll(
         this.font
            .split(
               Component.literal(var2.title).withStyle(new ChatFormatting[]{var7 ? ChatFormatting.GRAY : ChatFormatting.WHITE, ChatFormatting.BOLD}),
               var12
            )
      );
      if (var6) {
         var11.addAll(this.font.split(Component.literal("Открыт").withStyle(ChatFormatting.GREEN), var12));
      } else if (var7) {
         var11.addAll(
            this.font
               .split(Component.literal("Заперто цепью (осталось открыть навыков: " + var8 + ")").withStyle(ChatFormatting.RED), var12)
         );
      } else if (!var9) {
         var11.addAll(
            this.font.split(Component.literal("Сначала открой: " + this.joinParentNames(var2)).withStyle(ChatFormatting.RED), var12)
         );
      } else if (var10 > 0) {
         var11.addAll(this.font.split(Component.literal("Нажми, чтобы открыть (1 очко)").withStyle(ChatFormatting.GOLD), var12));
      } else {
         var11.addAll(
            this.font.split(Component.literal("Нет свободных очков. Прокачай уровень ветки!").withStyle(ChatFormatting.RED), var12)
         );
      }

      var11.add(FormattedCharSequence.EMPTY);
      var11.addAll(this.font.split(Component.literal(var2.effect).withStyle(var7 ? ChatFormatting.DARK_GRAY : ChatFormatting.GRAY), var12));
      if (!var7) {
         var11.add(FormattedCharSequence.EMPTY);
         var11.addAll(
            this.font.split(Component.literal(var2.story).withStyle(new ChatFormatting[]{ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC}), var12)
         );
      }

      var1.setTooltipForNextFrame(this.font, var11, var4, var5);
   }

   private void renderXpTooltip(GuiGraphics var1, AddonClientState.ClientBranch var2, int var3, int var4) {
      ArrayList var5 = new ArrayList();
      short var6 = 220;
      int var7 = AddonSkillsData.maxLevelFor(this.branch);
      var5.addAll(
         this.font
            .split(
               Component.literal(this.branch.ruTitle + " · Уровень " + var2.level + "/" + var7)
                  .withStyle(new ChatFormatting[]{ChatFormatting.GREEN, ChatFormatting.BOLD}),
               var6
            )
      );
      if (var2.level < var7) {
         var5.addAll(
            this.font
               .split(Component.literal("Опыт: " + var2.xp + " / " + var2.xpNeeded(this.branch)).withStyle(ChatFormatting.YELLOW), var6)
         );
      } else {
         var5.addAll(this.font.split(Component.literal("Максимальный уровень!").withStyle(ChatFormatting.GOLD), var6));
      }

      var5.add(FormattedCharSequence.EMPTY);
      var5.addAll(this.font.split(Component.literal(this.branch.xpHint).withStyle(ChatFormatting.GRAY), var6));
      var1.setTooltipForNextFrame(this.font, var5, var3, var4);
   }

   private String joinParentNames(AddonSkill var1) {
      StringBuilder var2 = new StringBuilder();

      for (int var3 = 0; var3 < var1.parents.length; var3++) {
         AddonSkill var4 = AddonSkill.byId(var1.parents[var3]);
         if (var3 > 0) {
            var2.append(", ");
         }

         var2.append(var4 != null ? var4.title : var1.parents[var3]);
      }

      return var2.toString();
   }

   static {
      FAN_ITEMS.put(AddonSkill.HERD_FEED, new Item[]{Items.CARROT, Items.WHEAT_SEEDS});
      FAN_ITEMS.put(AddonSkill.HERD_EGGS, new Item[]{Items.FEATHER, Items.WHITE_WOOL});
      FAN_ITEMS.put(AddonSkill.HERD_SHEAR, new Item[]{Items.WHITE_WOOL, Items.PINK_WOOL});
      FAN_ITEMS.put(AddonSkill.HERD_AUTO, new Item[]{Items.WHEAT, Items.CHEST});
      FAN_ITEMS.put(AddonSkill.HERD_MILK, new Item[]{Items.WHEAT, Items.BEETROOT});
      FAN_ITEMS.put(AddonSkill.HERD_CARE, new Item[]{Items.APPLE, Items.SUGAR});
      FAN_ITEMS.put(AddonSkill.HERD_BOUNTY, new Item[]{Items.GOLDEN_APPLE, Items.WHITE_WOOL});
      FAN_ITEMS.put(AddonSkill.GARDEN_HARVEST, new Item[]{Items.WHEAT, Items.CARROT});
      FAN_ITEMS.put(AddonSkill.GARDEN_REPLANT, new Item[]{Items.BEETROOT_SEEDS, Items.POTATO});
      FAN_ITEMS.put(AddonSkill.GARDEN_BERRIES, new Item[]{Items.GLOW_BERRIES, Items.MELON_SLICE});
      FAN_ITEMS.put(AddonSkill.GARDEN_BONEMEAL, new Item[]{Items.BONE, Items.WHEAT});
      FAN_ITEMS.put(AddonSkill.GARDEN_AUTO, new Item[]{Items.WHEAT, Items.IRON_HOE});
      FAN_ITEMS.put(AddonSkill.GARDEN_TILL, new Item[]{Items.WHEAT_SEEDS, Items.WATER_BUCKET});
      FAN_ITEMS.put(AddonSkill.GARDEN_GREEN_THUMB, new Item[]{Items.OAK_SAPLING, Items.POPPY});
      FAN_ITEMS.put(AddonSkill.GARDEN_GOLDEN, new Item[]{Items.WHEAT, Items.BONE_MEAL});
      FAN_ITEMS.put(AddonSkill.FRIEND_WARMTH, new Item[]{Items.TORCH, Items.COOKED_BEEF});
      FAN_ITEMS.put(AddonSkill.FRIEND_TEAMWORK, new Item[]{Items.SHIELD, Items.DIAMOND_SWORD});
      FAN_ITEMS.put(AddonSkill.FRIEND_ORE_SENSE, new Item[]{Items.DIAMOND, Items.GOLD_INGOT});
      FAN_ITEMS.put(AddonSkill.FRIEND_SHIELD, new Item[]{Items.GOLDEN_APPLE, Items.IRON_CHESTPLATE});
      FAN_ITEMS.put(AddonSkill.FRIEND_GIFT, new Item[]{Items.POPPY, Items.SWEET_BERRIES});
      FAN_ITEMS.put(AddonSkill.FRIEND_SHARE_FOOD, new Item[]{Items.APPLE, Items.COOKED_PORKCHOP});
      FAN_ITEMS.put(AddonSkill.FRIEND_LUCK, new Item[]{Items.DIAMOND_SWORD, Items.SHIELD});
      FAN_ITEMS.put(AddonSkill.FRIEND_SOULBOUND, new Item[]{Items.TOTEM_OF_UNDYING, Items.EMERALD});
      FAN_ITEMS.put(AddonSkill.FISH_CAST, new Item[]{Items.COD, Items.SALMON});
      FAN_ITEMS.put(AddonSkill.FISH_QUICK, new Item[]{Items.COD, Items.CLOCK});
      FAN_ITEMS.put(AddonSkill.FISH_COOK, new Item[]{Items.COOKED_COD, Items.CAMPFIRE});
      FAN_ITEMS.put(AddonSkill.FISH_TREASURE, new Item[]{Items.NAME_TAG, Items.SADDLE});
      FAN_ITEMS.put(AddonSkill.FISH_STASH, new Item[]{Items.CHEST, Items.FISHING_ROD});
      FAN_ITEMS.put(AddonSkill.FISH_COOP, new Item[]{Items.FISHING_ROD, Items.PUFFERFISH});
      FAN_ITEMS.put(AddonSkill.FISH_MASTER, new Item[]{Items.ENCHANTED_BOOK, Items.TRIDENT});
      FAN_ITEMS.put(AddonSkill.NETHER_PORTAL_COURAGE, new Item[]{Items.OBSIDIAN, Items.FLINT_AND_STEEL});
      FAN_ITEMS.put(AddonSkill.NETHER_HEAT_FUR, new Item[]{Items.MAGMA_BLOCK, Items.BLAZE_POWDER});
      FAN_ITEMS.put(AddonSkill.NETHER_GHAST_SENSE, new Item[]{Items.FIRE_CHARGE, Items.GHAST_TEAR});
      FAN_ITEMS.put(AddonSkill.NETHER_GOLD_FRIEND, new Item[]{Items.LAVA_BUCKET, Items.MAGMA_CREAM});
      FAN_ITEMS.put(AddonSkill.NETHER_QUARTZ_NOSE, new Item[]{Items.QUARTZ, Items.ANCIENT_DEBRIS});
      FAN_ITEMS.put(AddonSkill.NETHER_PIGLIN_BARTER, new Item[]{Items.GOLD_INGOT, Items.ENDER_PEARL});
      FAN_ITEMS.put(AddonSkill.NETHER_LORD, new Item[]{Items.NETHERITE_INGOT, Items.BLAZE_ROD});
      FAN_ITEMS.put(AddonSkill.END_PORTAL_STEP, new Item[]{Items.ENDER_PEARL, Items.END_STONE});
      FAN_ITEMS.put(AddonSkill.END_VOID_BALANCE, new Item[]{Items.CHORUS_FRUIT, Items.ENDER_EYE});
      FAN_ITEMS.put(AddonSkill.END_SHULKER_DODGE, new Item[]{Items.SHULKER_SHELL, Items.PURPUR_BLOCK});
      FAN_ITEMS.put(AddonSkill.END_SLOW_FALL, new Item[]{Items.FEATHER, Items.PHANTOM_MEMBRANE});
      FAN_ITEMS.put(AddonSkill.END_TREASURE_SENSE, new Item[]{Items.END_ROD, Items.CHEST});
      FAN_ITEMS.put(AddonSkill.END_ELYTRA_FLIGHT, new Item[]{Items.FIREWORK_ROCKET, Items.ELYTRA});
      FAN_ITEMS.put(AddonSkill.END_CHAMPION, new Item[]{Items.DRAGON_HEAD, Items.END_CRYSTAL});
   }

   private static final class AmbientMote {
      float x;
      float y;
      float vx;
      float vy;
      float phase;
      int size;
      int rgb;
   }

   private static final class Butterfly {
      float x;
      float y;
      float vx;
      float vy;
      float phase;
      int wingMain;
      int wingEdge;
   }

   private static final class FloatingHeart {
      final float x0;
      final float y0;
      final float vx;
      final float vy;
      final long t0;
      final int col;

      FloatingHeart(float var1, float var2, float var3, float var4, long var5, int var7) {
         this.x0 = var1;
         this.y0 = var2;
         this.vx = var3;
         this.vy = var4;
         this.t0 = var5;
         this.col = var7;
      }
   }

   private static final class HoverSpring {
      float progress = 0.0F;
      boolean hovered = false;
      long changeMs = 0L;
      float from = 0.0F;

      float evaluate(long var1, boolean var3) {
         if (var3 != this.hovered) {
            this.from = this.progress;
            this.hovered = var3;
            this.changeMs = var1;
         }

         float var4 = this.hovered ? 210.0F : 160.0F;
         float var5 = Mth.clamp((float)(var1 - this.changeMs) / var4, 0.0F, 1.0F);
         float var6 = this.hovered ? (float)AddonBranchScreen.overshoot(var5, 1.35) : 1.0F - (1.0F - var5) * (1.0F - var5);
         this.progress = Mth.lerp(var6, this.from, this.hovered ? 1.0F : 0.0F);
         return Mth.clamp(this.progress, 0.0F, 1.35F);
      }
   }

   private static final class NodeBreak {
      final AddonSkill skill;
      final long t0;
      boolean shattered = false;

      NodeBreak(AddonSkill var1, long var2) {
         this.skill = var1;
         this.t0 = var2;
      }
   }

   private static final class PipePulse {
      final int x1;
      final int y1;
      final int x2;
      final int y2;
      final long t0;
      final long durationMs;

      PipePulse(int var1, int var2, int var3, int var4, long var5, long var7) {
         this.x1 = var1;
         this.y1 = var2;
         this.x2 = var3;
         this.y2 = var4;
         this.t0 = var5;
         this.durationMs = var7;
      }
   }

   private static final class Shard {
      final float x0;
      final float y0;
      final float vx;
      final float vy;
      final int w;
      final int h;
      final int rgb;
      final long t0;

      Shard(float var1, float var2, float var3, float var4, int var5, int var6, int var7, long var8) {
         this.x0 = var1;
         this.y0 = var2;
         this.vx = var3;
         this.vy = var4;
         this.w = var5;
         this.h = var6;
         this.rgb = var7;
         this.t0 = var8;
      }
   }

   private static final class Spark {
      final float x0;
      final float y0;
      final float vx;
      final float vy;
      final float lifeSec;
      final int size;
      final int rgb;
      final long t0;

      Spark(float var1, float var2, float var3, float var4, float var5, int var6, int var7, long var8) {
         this.x0 = var1;
         this.y0 = var2;
         this.vx = var3;
         this.vy = var4;
         this.lifeSec = var5;
         this.size = var6;
         this.rgb = var7;
         this.t0 = var8;
      }
   }

   private static final class TakeAnim {
      final AddonSkill skill;
      final long t0;
      boolean chimePlayed = false;

      TakeAnim(AddonSkill var1, long var2) {
         this.skill = var1;
         this.t0 = var2;
      }
   }

   private static final class VerletLantern {
      static final int N = 5;
      static final double[] LINK_LEN = new double[]{6.2, 6.2, 6.2, 13.5};
      final double[] x = new double[5];
      final double[] y = new double[5];
      final double[] px = new double[5];
      final double[] py = new double[5];
      final int side;
      double anchorX;
      double anchorY;
      long lastChimeMs = 0L;

      VerletLantern(int var1, double var2, double var4) {
         this.side = var1;
         this.reset(var2, var4);
      }

      void reset(double var1, double var3) {
         this.anchorX = var1;
         this.anchorY = var3;
         double var5 = var3;

         for (int var7 = 0; var7 < 5; var7++) {
            this.x[var7] = var1;
            this.y[var7] = var5;
            this.px[var7] = var1;
            this.py[var7] = var5;
            if (var7 < 4) {
               var5 += LINK_LEN[var7];
            }
         }
      }

      void impulse(double var1, double var3) {
         for (int var5 = 1; var5 < 5; var5++) {
            double var6 = var5 / 4.0;
            this.px[var5] = this.px[var5] - var1 * var6;
            this.py[var5] = this.py[var5] - var3 * var6;
         }
      }

      void step(double var1, double var3, double var5, double var7, double var9, double var11) {
         double var13 = Math.min(var1, 0.033);
         double var15 = 0.986;
         double var17 = 460.0 * var13 * var13;
         double var19 = (Math.sin(var3 * 1.55 + (this.side < 0 ? 0.0 : 2.3)) * 18.0 + Math.sin(var3 * 3.1 + (this.side < 0 ? 0.7 : 1.1)) * 6.5) * var13 * var13;
         this.x[0] = this.anchorX;
         this.y[0] = this.anchorY;

         for (int var21 = 1; var21 < 5; var21++) {
            double var22 = (this.x[var21] - this.px[var21]) * var15;
            double var24 = (this.y[var21] - this.py[var21]) * var15;
            this.px[var21] = this.x[var21];
            this.py[var21] = this.y[var21];
            this.x[var21] = this.x[var21] + (var22 + var19 * (var21 == 4 ? 1.4 : 0.7));
            this.y[var21] = this.y[var21] + (var24 + var17);
         }

         double var37 = this.x[4];
         double var23 = this.y[4] + 5.0;
         double var25 = Math.hypot(var5 - var37, var7 - var23);
         if (var25 < 20.0 && Math.hypot(var9, var11) > 0.6) {
            double var27 = (1.0 - var25 / 20.0) * 0.42;
            double var29 = Mth.clamp(var9 * var27, -7.5, 7.5);
            double var31 = Mth.clamp(var11 * var27 * 0.4, -3.5, 3.5);
            this.px[4] = this.px[4] - var29;
            this.py[4] = this.py[4] - var31;
            this.px[3] = this.px[3] - var29 * 0.5;
         }

         for (int var38 = 0; var38 < 8; var38++) {
            this.x[0] = this.anchorX;
            this.y[0] = this.anchorY;

            for (int var28 = 0; var28 < 4; var28++) {
               double var39 = this.x[var28 + 1] - this.x[var28];
               double var40 = this.y[var28 + 1] - this.y[var28];
               double var33 = Math.hypot(var39, var40);
               if (var33 < 1.0E-5) {
                  var39 = 0.0;
                  var40 = 1.0;
                  var33 = 1.0;
               }

               double var35 = (var33 - LINK_LEN[var28]) / var33;
               if (var28 == 0) {
                  this.x[1] = this.x[1] - var39 * var35;
                  this.y[1] = this.y[1] - var40 * var35;
               } else {
                  this.x[var28] = this.x[var28] + var39 * var35 * 0.42;
                  this.y[var28] = this.y[var28] + var40 * var35 * 0.42;
                  this.x[var28 + 1] = this.x[var28 + 1] - var39 * var35 * 0.58;
                  this.y[var28 + 1] = this.y[var28 + 1] - var40 * var35 * 0.58;
               }
            }
         }
      }
   }

   private static final class WallUnlockAnim {
      final int col;
      final long t0;
      boolean lockShattered = false;
      boolean chainSoundPlayed = false;
      int rattleStep = 0;
      final List<AddonBranchScreen.NodeBreak> nodeBreaks = new ArrayList<>();

      WallUnlockAnim(int var1, long var2, List<AddonSkill> var4) {
         this.col = var1;
         this.t0 = var2;

         for (int var5 = 0; var5 < var4.size(); var5++) {
            this.nodeBreaks.add(new AddonBranchScreen.NodeBreak((AddonSkill)var4.get(var5), var2 + (long)(1150.0 + var5 * 300.0)));
         }
      }
   }
}

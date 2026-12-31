package com.boryaaddon.ai;

public final class BoryaEmoteId {
   public static final int NONE = 0;
   public static final int LAVA_PANIC = 1;
   public static final int FREEZE_SHIVER = 2;
   public static final int SPLASH_SWIM = 3;
   public static final int VICTORY_CHEER = 4;
   public static final int SCARED_FLINCH = 5;
   public static final int WAVE_HELLO = 6;
   public static final int THINK_CURIOUS = 7;
   public static final int POINT_EXCITED = 8;
   public static final int STRETCH_CAT = 9;
   public static final int HUNGRY_BELLY = 10;
   public static final int SLEEPY_YAWN = 11;
   public static final int DANCE_GROOVE = 12;
   public static final int FALL_FLAIL = 13;
   public static final int HURT_OUCH = 14;
   public static final int PROUD_NOD = 15;
   public static final int DIZZY_STUN = 16;
   public static final int AFK_SWORD_TRAIN = 17;
   public static final int AFK_CAT_STRETCH = 18;
   public static final int AFK_PAW_GROOM = 19;
   public static final int AFK_LOOK_AROUND = 20;
   public static final int SOCIAL_HIGH_FIVE = 21;
   public static final int SOCIAL_HUG = 22;
   public static final int MOOD_CUTE = 23;
   public static final int MOOD_SAD = 24;
   public static final int MOOD_ANGRY = 25;
   public static final int PLAYER_WAVE_HI = 26;
   public static final int TACZ_RELOAD = 27;

   public static boolean isAfkAnim(int var0) {
      return var0 >= 17 && var0 <= 20;
   }

   public static boolean isFullBodyAnim(int var0) {
      return var0 >= 17 && var0 <= 22;
   }

   public static boolean isMoodPose(int var0) {
      return var0 >= 23 && var0 <= 25;
   }

   private BoryaEmoteId() {
   }
}

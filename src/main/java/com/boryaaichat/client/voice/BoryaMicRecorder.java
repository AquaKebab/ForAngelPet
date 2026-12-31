package com.boryaaichat.client.voice;

import com.boryaaichat.BoryaAiConfig;
import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Mixer;
import javax.sound.sampled.TargetDataLine;
import javax.sound.sampled.Mixer.Info;

public final class BoryaMicRecorder {
   public static final AudioFormat FORMAT_48K = new AudioFormat(48000.0F, 16, 1, true, false);
   public static final AudioFormat FORMAT_44K = new AudioFormat(44100.0F, 16, 1, true, false);
   public static final AudioFormat FORMAT_16K = new AudioFormat(16000.0F, 16, 1, true, false);
   private static final AudioFormat[] PREFERRED_FORMATS = new AudioFormat[]{FORMAT_48K, FORMAT_44K, FORMAT_16K};
   private static final int OUTPUT_RATE = 16000;
   private static final long DEFAULT_POST_ROLL_MS = 220L;
   private static final ExecutorService FINISH_EXEC = Executors.newSingleThreadExecutor(var0 -> {
      Thread var1 = new Thread(var0, "BoryaVoice-Finish");
      var1.setDaemon(true);
      return var1;
   });
   private TargetDataLine line;
   private Thread workerThread;
   private ByteArrayOutputStream pcmBuffer;
   private volatile boolean capturing = false;
   private volatile boolean maxReached = false;
   private volatile float currentRms = 0.0F;
   private volatile float peakRms = 0.0F;
   private volatile long startMs = 0L;
   private volatile int activeSampleRate = 16000;
   private volatile int maxBytes = 384000;
   private volatile String captureError = null;

   public static List<String> listInputDevices() {
      LinkedHashSet var0 = new LinkedHashSet();

      try {
         Info[] var1 = AudioSystem.getMixerInfo();
         if (var1 != null) {
            for (Info var5 : var1) {
               if (var5 != null && var5.getName() != null) {
                  try {
                     Mixer var6 = AudioSystem.getMixer(var5);
                     if (var6 != null) {
                        boolean var7 = false;

                        for (AudioFormat var11 : PREFERRED_FORMATS) {
                           if (var6.isLineSupported(new javax.sound.sampled.DataLine.Info(TargetDataLine.class, var11))) {
                              var7 = true;
                              break;
                           }
                        }

                        if (var7) {
                           String var14 = var5.getName().trim();
                           if (!var14.isEmpty()) {
                              var0.add(var14);
                           }
                        }
                     }
                  } catch (Throwable var12) {
                  }
               }
            }
         }
      } catch (Throwable var13) {
      }

      return new ArrayList<>(var0);
   }

   public synchronized String start(String var1, int var2) {
      this.cancel();
      BoryaMicRecorder.OpenedLine var3 = openTargetLine(var1);
      if (var3 == null) {
         return "Микрофон не найден или занят";
      }

      int var4 = (int)var3.format().getSampleRate();
      int var5 = Math.max(3, Math.min(20, var2));
      this.activeSampleRate = var4;
      this.maxBytes = (var5 * var4 + var4 / 2) * 2;
      this.maxReached = false;
      this.currentRms = 0.0F;
      this.peakRms = 0.0F;
      this.captureError = null;
      this.pcmBuffer = new ByteArrayOutputStream(var5 * var4);
      this.line = var3.line();
      this.capturing = true;
      this.startMs = System.currentTimeMillis();

      try {
         var3.line().start();
      } catch (Throwable var7) {
         closeLineQuietly(var3.line());
         this.line = null;
         this.capturing = false;
         BoryaAiConfig.LOGGER.warn("[BoryaAI-Voice] Failed to start TargetDataLine: {}", var7.toString());
         return "Не удалось запустить микрофон";
      }

      Thread var6 = new Thread(this::captureLoop, "BoryaVoice-Capture");
      var6.setDaemon(true);
      this.workerThread = var6;
      var6.start();
      return null;
   }

   private void captureLoop() {
      int var1 = Math.max(640, this.activeSampleRate / 50 * 2);
      byte[] var2 = new byte[var1];
      TargetDataLine var3 = this.line;
      ByteArrayOutputStream var4 = this.pcmBuffer;

      while (this.capturing && var3 != null && var4 != null) {
         int var5;
         try {
            var5 = var3.read(var2, 0, var2.length);
         } catch (Throwable var9) {
            if (this.capturing) {
               this.captureError = "Ошибка чтения микрофона";
            }
            break;
         }

         if (var5 > 0) {
            var4.write(var2, 0, var5);
            float var6 = computeRms(var2, var5);
            float var7 = this.currentRms;
            float var8 = var6 >= var7 ? var7 * 0.35F + var6 * 0.65F : var7 * 0.65F + var6 * 0.35F;
            this.currentRms = Math.min(1.0F, var8);
            if (var6 > this.peakRms) {
               this.peakRms = var6;
            }

            if (var4.size() >= this.maxBytes) {
               this.maxReached = true;
               this.capturing = false;
               break;
            }
         }
      }
   }

   public boolean isMaxDurationReached() {
      return this.maxReached;
   }

   public float getCurrentRms() {
      return this.currentRms;
   }

   public long getElapsedMs() {
      return this.startMs <= 0L ? 0L : Math.max(0L, System.currentTimeMillis() - this.startMs);
   }

   public CompletableFuture<BoryaMicRecorder.RecordingResult> stopAndBuildWavAsync(long var1) {
      long var3 = Math.max(0L, Math.min(400L, var1));
      return CompletableFuture.supplyAsync(() -> {
         if (var3 > 0L && this.capturing && !this.maxReached) {
            try {
               Thread.sleep(var3);
            } catch (InterruptedException var4) {
               Thread.currentThread().interrupt();
            }
         }

         return this.stopAndBuildWav();
      }, FINISH_EXEC);
   }

   public CompletableFuture<BoryaMicRecorder.RecordingResult> stopAndBuildWavAsync() {
      return this.stopAndBuildWavAsync(220L);
   }

   public synchronized BoryaMicRecorder.RecordingResult stopAndBuildWav() {
      long var1 = this.getElapsedMs();
      int var3 = this.activeSampleRate;
      this.capturing = false;
      TargetDataLine var4 = this.line;
      this.line = null;
      if (var4 != null) {
         try {
            var4.stop();
         } catch (Throwable var11) {
         }

         closeLineQuietly(var4);
      }

      Thread var5 = this.workerThread;
      this.workerThread = null;
      if (var5 != null && var5 != Thread.currentThread()) {
         try {
            var5.join(350L);
         } catch (InterruptedException var10) {
            Thread.currentThread().interrupt();
         }
      }

      ByteArrayOutputStream var6 = this.pcmBuffer;
      this.pcmBuffer = null;
      this.currentRms = 0.0F;
      if (this.captureError != null) {
         return new BoryaMicRecorder.RecordingResult(null, var1, this.peakRms, this.captureError);
      } else if (var6 != null && var6.size() > 0) {
         byte[] var7 = var6.toByteArray();
         byte[] var8 = preprocessAndDownsampleTo16k(var7, var3);
         byte[] var9 = wrapWav(var8, 16000, 1, 16);
         BoryaAiConfig.LOGGER
            .info(
               "[BoryaAI-Voice] Captured {}ms @{}Hz (peakRms={}, wav={}B)",
               new Object[]{var1, var3, String.format(Locale.ROOT, "%.4f", this.peakRms), var9.length}
            );
         return new BoryaMicRecorder.RecordingResult(var9, var1, this.peakRms, null);
      } else {
         return new BoryaMicRecorder.RecordingResult(null, var1, this.peakRms, "Пустая запись");
      }
   }

   public static byte[] preprocessAndDownsampleTo16k(byte[] var0, int var1) {
      int var2 = var0.length & -2;
      int var3 = var2 / 2;
      if (var3 <= 0) {
         return var0;
      }

      int var4 = var1 > 0 ? var1 : 16000;
      float[] var5 = new float[var3];
      double var6 = 0.0019894367886486917;
      double var8 = 1.0 / var4;
      float var10 = (float)(var6 / (var6 + var8));
      float var11 = 0.0F;
      float var12 = 0.0F;
      float var13 = 0.0F;
      float var14 = 0.0F;

      for (int var15 = 0; var15 < var3; var15++) {
         short var16 = (short)(var0[var15 * 2 + 1] << 8 | var0[var15 * 2] & 0xFF);
         float var17 = var16 / 32768.0F;
         float var18 = var10 * (var12 + var17 - var11);
         var11 = var17;
         var12 = var18;
         float var19 = var10 * (var14 + var18 - var13);
         var13 = var18;
         var14 = var19;
         var5[var15] = var19;
      }

      float[] var36;
      if (var4 == 16000) {
         var36 = var5;
      } else {
         float[] var37 = buildWindowedSincKernel(var4, 7200.0, 21);
         int var39 = var37.length / 2;
         if (var4 == 48000) {
            int var41 = Math.max(1, var3 / 3);
            var36 = new float[var41];

            for (int var44 = 0; var44 < var41; var44++) {
               int var20 = var44 * 3;
               float var21 = 0.0F;

               for (int var22 = -var39; var22 <= var39; var22++) {
                  int var23 = var20 + var22;
                  if (var23 < 0) {
                     var23 = 0;
                  } else if (var23 >= var3) {
                     var23 = var3 - 1;
                  }

                  var21 += var5[var23] * var37[var22 + var39];
               }

               var36[var44] = var21;
            }
         } else {
            float[] var42 = new float[var3];

            for (int var45 = 0; var45 < var3; var45++) {
               float var49 = 0.0F;

               for (int var52 = -var39; var52 <= var39; var52++) {
                  int var56 = var45 + var52;
                  if (var56 < 0) {
                     var56 = 0;
                  } else if (var56 >= var3) {
                     var56 = var3 - 1;
                  }

                  var49 += var5[var56] * var37[var52 + var39];
               }

               var42[var45] = var49;
            }

            double var46 = var4 / 16000.0;
            int var53 = Math.max(1, (int)Math.floor(var3 / var46));
            var36 = new float[var53];

            for (int var57 = 0; var57 < var53; var57++) {
               double var62 = var57 * var46;
               int var25 = (int)var62;
               float var26 = (float)(var62 - var25);
               float var27 = var42[Math.min(var25, var3 - 1)];
               float var28 = var42[Math.min(var25 + 1, var3 - 1)];
               var36[var57] = var27 + (var28 - var27) * var26;
            }
         }
      }

      short var38 = 320;
      int var40 = Math.max(1, (var36.length + var38 - 1) / var38);
      float[] var43 = new float[var40];

      for (int var47 = 0; var47 < var40; var47++) {
         int var50 = var47 * var38;
         int var54 = Math.min(var36.length, var50 + var38);
         double var58 = 0.0;

         for (int var24 = var50; var24 < var54; var24++) {
            double var68 = var36[var24];
            var58 += var68 * var68;
         }

         var43[var47] = (float)Math.sqrt(var58 / Math.max(1, var54 - var50));
      }

      float[] var48 = new float[var40];
      int var51 = 0;
      float var55 = 0.0F;

      for (int var59 = 0; var59 < var40; var59++) {
         float var63 = var43[var59];
         if (var63 > var55) {
            var55 = var63;
         }

         float var66 = var59 > 0 ? var43[var59 - 1] : 0.0F;
         float var69 = var59 + 1 < var40 ? var43[var59 + 1] : 0.0F;
         float var72 = Math.max(var66, var69);
         boolean var75 = var40 >= 4 && var63 > 0.03F && var72 < var63 * 0.28F;
         if (!var75 && var63 >= 0.005F) {
            var48[var51++] = var63;
         }
      }

      float var60 = 0.0F;
      if (var51 > 0) {
         Arrays.sort(var48, 0, var51);
         int var64 = Math.min(var51 - 1, (int)Math.floor(var51 * 0.85));
         var60 = var48[var64];
      } else {
         var60 = var55;
      }

      int var65 = 0;
      int var67 = var36.length;
      if (var60 >= 0.006F && var40 > 35) {
         float var70 = Math.max(0.004F, Math.min(0.02F, var60 * 0.09F));
         int var73 = -1;
         int var76 = -1;

         for (int var78 = 0; var78 < var40; var78++) {
            float var29 = var43[var78];
            float var30 = var78 > 0 ? var43[var78 - 1] : 0.0F;
            float var31 = var78 + 1 < var40 ? var43[var78 + 1] : 0.0F;
            boolean var32 = var29 >= var70 && (var30 >= var70 * 0.5F || var31 >= var70 * 0.5F || var29 >= var60 * 0.4F);
            if (var32) {
               if (var73 < 0) {
                  var73 = var78;
               }

               var76 = var78;
            }
         }

         if (var73 >= 0 && var76 >= var73) {
            short var79 = 3840;
            var65 = Math.max(0, var73 * var38 - var79);
            var67 = Math.min(var36.length, (var76 + 1) * var38 + var79);
         }
      }

      int var71 = Math.max(1, var67 - var65);
      float var74 = 1.0F;
      if (var60 >= 0.003F && var60 < 0.16F) {
         var74 = Math.min(12.0F, 0.16F / var60);
      } else if (var60 > 0.35F) {
         var74 = Math.max(0.45F, 0.22F / var60);
      }

      short var77 = 7040;
      short var80 = 7040;
      int var81 = Math.min(160, var71 / 4);
      byte[] var82 = new byte[var77 + var71 * 2 + var80];

      for (int var83 = 0; var83 < var71; var83++) {
         float var84 = 1.0F;
         if (var83 < var81) {
            var84 = (float)var83 / var81;
         } else if (var83 >= var71 - var81) {
            var84 = (float)(var71 - 1 - var83) / var81;
         }

         float var33 = var36[var65 + var83] * var74 * var84;
         if (var33 > 0.78F) {
            var33 = 0.78F + 0.2F * (float)Math.tanh((var33 - 0.78F) * 4.5);
         } else if (var33 < -0.78F) {
            var33 = -0.78F - 0.2F * (float)Math.tanh((-var33 - 0.78F) * 4.5);
         }

         int var34 = Math.round(var33 * 32767.0F);
         if (var34 > 32767) {
            var34 = 32767;
         } else if (var34 < -32768) {
            var34 = -32768;
         }

         int var35 = var77 + var83 * 2;
         var82[var35] = (byte)(var34 & 0xFF);
         var82[var35 + 1] = (byte)(var34 >>> 8 & 0xFF);
      }

      return var82;
   }

   private static float[] buildWindowedSincKernel(int var0, double var1, int var3) {
      int var4 = var3 | 1;
      int var5 = var4 / 2;
      double var6 = Math.min(0.46, var1 / var0);
      float[] var8 = new float[var4];
      double var9 = 0.0;

      for (int var11 = 0; var11 < var4; var11++) {
         int var12 = var11 - var5;
         double var13 = var12 == 0 ? 2.0 * var6 : Math.sin((Math.PI * 2) * var6 * var12) / (Math.PI * var12);
         double var15 = 0.54 - 0.46 * Math.cos((Math.PI * 2) * var11 / (var4 - 1));
         double var17 = var13 * var15;
         var8[var11] = (float)var17;
         var9 += var17;
      }

      if (var9 != 0.0) {
         for (int var19 = 0; var19 < var4; var19++) {
            var8[var19] = (float)(var8[var19] / var9);
         }
      }

      return var8;
   }

   public synchronized void cancel() {
      this.capturing = false;
      TargetDataLine var1 = this.line;
      this.line = null;
      if (var1 != null) {
         try {
            var1.stop();
         } catch (Throwable var3) {
         }

         closeLineQuietly(var1);
      }

      this.workerThread = null;
      this.pcmBuffer = null;
      this.currentRms = 0.0F;
      this.startMs = 0L;
   }

   private static int lowLatencyBufferBytes(AudioFormat var0) {
      int var1 = (int)(var0.getSampleRate() / 5.0F) * 2;
      return Math.max(4096, var1 / 4 * 4);
   }

   private static BoryaMicRecorder.OpenedLine tryOpenMixer(Mixer var0) {
      if (var0 == null) {
         return null;
      }

      for (AudioFormat var4 : PREFERRED_FORMATS) {
         javax.sound.sampled.DataLine.Info var5 = new javax.sound.sampled.DataLine.Info(TargetDataLine.class, var4);

         try {
            if (var0.isLineSupported(var5)) {
               TargetDataLine var6 = (TargetDataLine)var0.getLine(var5);
               var6.open(var4, lowLatencyBufferBytes(var4));
               return new BoryaMicRecorder.OpenedLine(var6, var4);
            }
         } catch (Throwable var7) {
         }
      }

      return null;
   }

   private static BoryaMicRecorder.OpenedLine openTargetLine(String var0) {
      if (var0 != null && !var0.isBlank()) {
         String var1 = var0.trim();

         try {
            Info[] var2 = AudioSystem.getMixerInfo();
            if (var2 != null) {
               for (Info var6 : var2) {
                  if (var6 != null && var6.getName() != null && var6.getName().trim().equalsIgnoreCase(var1)) {
                     BoryaMicRecorder.OpenedLine var7 = tryOpenMixer(AudioSystem.getMixer(var6));
                     if (var7 != null) {
                        return var7;
                     }
                  }
               }
            }
         } catch (Throwable var10) {
            BoryaAiConfig.LOGGER.warn("[BoryaAI-Voice] Preferred mic '{}' failed, falling back to default: {}", var1, var10.toString());
         }
      }

      for (AudioFormat var17 : PREFERRED_FORMATS) {
         javax.sound.sampled.DataLine.Info var19 = new javax.sound.sampled.DataLine.Info(TargetDataLine.class, var17);

         try {
            if (AudioSystem.isLineSupported(var19)) {
               TargetDataLine var21 = (TargetDataLine)AudioSystem.getLine(var19);
               var21.open(var17, lowLatencyBufferBytes(var17));
               return new BoryaMicRecorder.OpenedLine(var21, var17);
            }
         } catch (Throwable var8) {
         }
      }

      try {
         Info[] var12 = AudioSystem.getMixerInfo();
         if (var12 != null) {
            for (Info var20 : var12) {
               if (var20 != null) {
                  BoryaMicRecorder.OpenedLine var22 = tryOpenMixer(AudioSystem.getMixer(var20));
                  if (var22 != null) {
                     return var22;
                  }
               }
            }
         }
      } catch (Throwable var9) {
      }

      return null;
   }

   private static void closeLineQuietly(TargetDataLine var0) {
      try {
         var0.flush();
      } catch (Throwable var3) {
      }

      try {
         var0.close();
      } catch (Throwable var2) {
      }
   }

   private static float computeRms(byte[] var0, int var1) {
      int var2 = var1 / 2;
      if (var2 <= 0) {
         return 0.0F;
      }

      double var3 = 0.0;

      for (byte var5 = 0; var5 + 1 < var1; var5 += 2) {
         int var6 = var0[var5 + 1] << 8 | var0[var5] & 255;
         double var7 = var6 / 32768.0;
         var3 += var7 * var7;
      }

      return (float)Math.sqrt(var3 / var2);
   }

   private static byte[] wrapWav(byte[] var0, int var1, int var2, int var3) {
      int var4 = var1 * var2 * (var3 / 8);
      int var5 = var2 * (var3 / 8);
      int var6 = var0.length;
      int var7 = 36 + var6;
      byte[] var8 = new byte[44 + var6];
      var8[0] = 82;
      var8[1] = 73;
      var8[2] = 70;
      var8[3] = 70;
      writeIntLE(var8, 4, var7);
      var8[8] = 87;
      var8[9] = 65;
      var8[10] = 86;
      var8[11] = 69;
      var8[12] = 102;
      var8[13] = 109;
      var8[14] = 116;
      var8[15] = 32;
      writeIntLE(var8, 16, 16);
      writeShortLE(var8, 20, 1);
      writeShortLE(var8, 22, var2);
      writeIntLE(var8, 24, var1);
      writeIntLE(var8, 28, var4);
      writeShortLE(var8, 32, var5);
      writeShortLE(var8, 34, var3);
      var8[36] = 100;
      var8[37] = 97;
      var8[38] = 116;
      var8[39] = 97;
      writeIntLE(var8, 40, var6);
      System.arraycopy(var0, 0, var8, 44, var6);
      return var8;
   }

   private static void writeIntLE(byte[] var0, int var1, int var2) {
      var0[var1] = (byte)(var2 & 0xFF);
      var0[var1 + 1] = (byte)(var2 >>> 8 & 0xFF);
      var0[var1 + 2] = (byte)(var2 >>> 16 & 0xFF);
      var0[var1 + 3] = (byte)(var2 >>> 24 & 0xFF);
   }

   private static void writeShortLE(byte[] var0, int var1, int var2) {
      var0[var1] = (byte)(var2 & 0xFF);
      var0[var1 + 1] = (byte)(var2 >>> 8 & 0xFF);
   }

   private record OpenedLine(TargetDataLine line, AudioFormat format) {
   }

   public record RecordingResult(byte[] wavBytes, long durationMs, float peakRms, String error) {
      public boolean ok() {
         return this.error == null && this.wavBytes != null && this.wavBytes.length > 44;
      }
   }
}

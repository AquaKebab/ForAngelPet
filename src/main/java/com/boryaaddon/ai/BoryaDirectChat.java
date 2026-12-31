package com.boryaaddon.ai;

import com.boryaaddon.skills.AddonSkill;
import com.boryaaddon.skills.AddonSkillsData;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.WeakHashMap;
import java.util.regex.Pattern;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.talk.Bubble;
import net.minecraft.world.entity.Entity;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

public final class BoryaDirectChat {
   static final int OTHER = 0;
   static final int COME = 1;
   static final int FOLLOW = 2;
   static final int GARDEN = 3;
   static final int WHO = 4;
   static final int REPEAT = 5;
   static final int CHECK = 6;
   static final int STAY = 7;
   static final int IGNORE = 8;
   private static final Pattern SEP = Pattern.compile("[\\p{Z}\\s,.:;!?…—–-]+");
   private static final Pattern NAME = Pattern.compile("[\\p{L}\\p{N}_]{1,16}");
   private static final Pattern QUOTED = Pattern.compile("[«»“”„\"'\\x60<>]");
   private static final Pattern INDIRECT = Pattern.compile(
      "(?:^| )(не|нет|если|нельзя|никогда|зачем|когда|почему|сказал|сказала|напиши|повтори|например|команда|команды|фраза)(?: |$)"
   );
   private static final Pattern EMBEDDED = Pattern.compile("(?:^| )(иди сюда|ко мне|за мной|за мною|подойди|займись (?:грядками|огородом))(?: |$)");
   private static final WeakHashMap<BoryaEntity, long[]> RECENT = new WeakHashMap<>();

   private BoryaDirectChat() {
   }

   static int intent(String raw) {
      if (raw != null && raw.length() <= 256 && !raw.isBlank()) {
         String s = SEP.matcher(raw.toLowerCase(Locale.ROOT).replace('ё', 'е')).replaceAll(" ").trim();
         if (QUOTED.matcher(s).find()) {
            String plain = QUOTED.matcher(s).replaceAll(" ").trim();
            return EMBEDDED.matcher(plain).find() ? 8 : 0;
         }

         boolean addressed = false;

         for (int i = 0; i < 4; i++) {
            int k = s.indexOf(32);
            int j = s.lastIndexOf(32);
            if (k < 0) {
               break;
            }

            String first = s.substring(0, k);
            String last = s.substring(j + 1);
            if (!vocative(first) && !polite(first)) {
               if (!vocative(last) && !polite(last)) {
                  break;
               }

               addressed |= vocative(last);
               s = s.substring(0, j);
            } else {
               addressed |= vocative(first);
               s = s.substring(k + 1);
            }
         }

         String var9 = s;
         switch (s.hashCode()) {
            case -2136978486:
               if (var9.equals("ты тут")) {
                  return addressed ? 6 : 0;
               }
               break;
            case -2050328449:
               if (var9.equals("иди за мной")) {
                  return 2;
               }
               break;
            case -2050328428:
               if (var9.equals("иди за мною")) {
                  return 2;
               }
               break;
            case -1982963543:
               if (var9.equals("скажи что нибудь")) {
                  return addressed ? 6 : 0;
               }
               break;
            case -1951276827:
               if (var9.equals("собери урожай")) {
                  return 3;
               }
               break;
            case -1484798343:
               if (var9.equals("иди на грядки")) {
                  return 3;
               }
               break;
            case -1370468057:
               if (var9.equals("ты меня слышишь")) {
                  return addressed ? 6 : 0;
               }
               break;
            case -1364418117:
               if (var9.equals("иди со мной")) {
                  return 2;
               }
               break;
            case -1360822761:
               if (var9.equals("повтори реплику")) {
                  return addressed ? 5 : 0;
               }
               break;
            case -1238191416:
               if (var9.equals("какой у меня ник")) {
                  return addressed ? 4 : 0;
               }
               break;
            case -1107224792:
               if (var9.equals("не ходи за мной")) {
                  return 7;
               }
               break;
            case -959950995:
               if (var9.equals("можешь подойти ко мне")) {
                  return 1;
               }
               break;
            case -927876107:
               if (var9.equals("обработай грядки")) {
                  return 3;
               }
               break;
            case -902419382:
               if (var9.equals("займись садом")) {
                  return 3;
               }
               break;
            case -866459571:
               if (var9.equals("иди сюда")) {
                  return 1;
               }
               break;
            case -601210268:
               if (var9.equals("подойди ко мне")) {
                  return 1;
               }
               break;
            case -593643616:
               if (var9.equals("ходи за мной")) {
                  return 2;
               }
               break;
            case -468982999:
               if (var9.equals("пошли за мной")) {
                  return 2;
               }
               break;
            case -422665963:
               if (var9.equals("проверка связи")) {
                  return addressed ? 6 : 0;
               }
               break;
            case -417137894:
               if (var9.equals("подбеги ко мне")) {
                  return 1;
               }
               break;
            case -204705324:
               if (var9.equals("не беги за мной")) {
                  return 7;
               }
               break;
            case -172410324:
               if (var9.equals("повтори последнюю фразу")) {
                  return addressed ? 5 : 0;
               }
               break;
            case -97975456:
               if (var9.equals("пойдем со мной")) {
                  return 2;
               }
               break;
            case 33535849:
               if (var9.equals("сюда")) {
                  return 1;
               }
               break;
            case 53658501:
               if (var9.equals("сюда иди")) {
                  return 1;
               }
               break;
            case 130415691:
               if (var9.equals("можешь подойти")) {
                  return 1;
               }
               break;
            case 216927333:
               if (var9.equals("пошли со мной")) {
                  return 2;
               }
               break;
            case 242810756:
               if (var9.equals("займись огородом")) {
                  return 3;
               }
               break;
            case 308875852:
               if (var9.equals("беги за мной")) {
                  return 2;
               }
               break;
            case 309771740:
               if (var9.equals("иди ко мне")) {
                  return 1;
               }
               break;
            case 367439010:
               if (var9.equals("идем со мной")) {
                  return 2;
               }
               break;
            case 400758759:
               if (var9.equals("повтори")) {
                  return addressed ? 5 : 0;
               }
               break;
            case 402481460:
               if (var9.equals("подойди")) {
                  return 1;
               }
               break;
            case 527367139:
               if (var9.equals("за мной")) {
                  return 2;
               }
               break;
            case 527367160:
               if (var9.equals("за мною")) {
                  return 2;
               }
               break;
            case 561334930:
               if (var9.equals("что ты говорил")) {
                  return addressed ? 5 : 0;
               }
               break;
            case 612347567:
               if (var9.equals("иди ка сюда")) {
                  return 1;
               }
               break;
            case 842598391:
               if (var9.equals("не иди за мной")) {
                  return 7;
               }
               break;
            case 845334185:
               if (var9.equals("поработай в огороде")) {
                  return 3;
               }
               break;
            case 1036394179:
               if (var9.equals("ты помнишь мое имя")) {
                  return addressed ? 4 : 0;
               }
               break;
            case 1085662933:
               if (var9.equals("подойди сюда")) {
                  return 1;
               }
               break;
            case 1092637380:
               if (var9.equals("проверь грядки")) {
                  return 3;
               }
               break;
            case 1111671041:
               if (var9.equals("поработай на грядках")) {
                  return 3;
               }
               break;
            case 1175745581:
               if (var9.equals("как меня зовут в игре")) {
                  return addressed ? 4 : 0;
               }
               break;
            case 1240049426:
               if (var9.equals("следуй за мной")) {
                  return 2;
               }
               break;
            case 1240049447:
               if (var9.equals("следуй за мною")) {
                  return 2;
               }
               break;
            case 1256426175:
               if (var9.equals("иди в огород")) {
                  return 3;
               }
               break;
            case 1300954442:
               if (var9.equals("займись грядкой")) {
                  return 3;
               }
               break;
            case 1484911900:
               if (var9.equals("отзовись")) {
                  return addressed ? 6 : 0;
               }
               break;
            case 1504789041:
               if (var9.equals("как меня зовут")) {
                  return addressed ? 4 : 0;
               }
               break;
            case 1609778330:
               if (var9.equals("не следуй за мной")) {
                  return 7;
               }
               break;
            case 1674869757:
               if (var9.equals("займись грядками")) {
                  return 3;
               }
               break;
            case 1916943864:
               if (var9.equals("ко мне")) {
                  return 1;
               }
               break;
            case 1924531120:
               if (var9.equals("можешь идти за мной")) {
                  return 2;
               }
               break;
            case 2077722757:
               if (var9.equals("что ты сказал")) {
                  return addressed ? 5 : 0;
               }
               break;
            case 2125012742:
               if (var9.equals("можешь заняться грядками")) {
                  return 3;
               }
         }

         return INDIRECT.matcher(s).find() && EMBEDDED.matcher(s).find() ? 8 : 0;
      } else {
         return 0;
      }
   }

   static boolean vocative(String s) {
      return s.equals("боря") || s.equals("борь") || s.equals("борис");
   }

   static boolean polite(String s) {
      return s.equals("пожалуйста") || s.equals("плиз") || s.equals("давай");
   }

   static String identity(String name) {
      return name != null && NAME.matcher(name).matches() ? "Твой ник в этом мире: " + name + "." : "Не вижу твой ник. Не буду угадывать!";
   }

   static String replay(List<Bubble.Прозвучала> recent, long now) {
      if (recent != null && !recent.isEmpty()) {
         Bubble.Прозвучала line = recent.getFirst();
         if (line != null && line.когда() <= now && line.когда() >= now - 1200L && line.текст() != null) {
            String s = line.текст().replaceAll("§.|\\p{Cf}", "").replaceAll("[\\p{Cntrl}\\p{Z}]+", " ").trim();
            if (!s.isBlank()) {
               return s.codePointCount(0, s.length()) > 220 ? s.substring(0, s.offsetByCodePoints(0, 219)) + "…" : s;
            }
         }
      }

      return "За последнюю минуту мне нечего повторить.";
   }

   private static void reply(ServerPlayer p, String text) {
      p.sendSystemMessage(Component.literal("§6[Боря] §r" + text));
   }

   static boolean nearOwner(UUID id, UUID owner, boolean sameWorld, double distance2) {
      return id != null && id.equals(owner) && sameWorld && distance2 >= 0.0 && distance2 < 1024.0;
   }

   static boolean accept(long[] last, int action, long now) {
      if (last[1] == action && now >= last[0] && now - last[0] < 10L) {
         return false;
      }

      last[0] = now;
      last[1] = action;
      return true;
   }

   public static boolean handle(ServerPlayer player, String raw) {
      int action = intent(raw);
      if (action == 0) {
         return false;
      }

      if (action != 8 && player != null && player.isAlive() && !player.hasDisconnected() && !player.isSpectator()) {
         ServerLevel world = player.level();
         if (world != null && world.getServer() != null && world.getServer().isSameThread()) {
            UUID id = player.getUUID();
            BoryaMultiplayerData data = BoryaMultiplayerData.get(world.getServer());
            BoryaMultiplayerData.Profile profile = data == null ? null : data.getByOwner(id);
            if (profile != null && profile.boryaUuid != null && id.equals(profile.ownerUuid)) {
               Entity var8;
               if ((var8 = world.getEntity(profile.boryaUuid)) instanceof BoryaEntity) {
                  BoryaEntity pet = (BoryaEntity)var8;
                  if (!pet.isRemoved() && nearOwner(id, BoryaMultiplayerHelper.getOwnerUuid(pet), pet.level() == world, pet.distanceToSqr(player))) {
                     long now = world.getGameTime();
                     if (!accept(RECENT.computeIfAbsent(pet, k -> new long[2]), action, now)) {
                        return true;
                     }

                     if (BoryaCombatHelper.isUnavailable(pet)) {
                        reply(player, pet.isSleeping() ? "Сейчас спит." : "Сейчас не может ответить.");
                        return true;
                     }

                     if (action == 4) {
                        reply(player, identity(player.getGameProfile() == null ? null : player.getGameProfile().getName()));
                        return true;
                     }

                     if (action == 5) {
                        reply(player, replay(pet.bubble().прозвучали(), now));
                        return true;
                     }

                     CoreBugFixHooks.markPlayerChatInteraction(pet);
                     Bubble.Прозвучала before = BoryaSpeechGate.latest(pet.bubble());
                     String fallback;
                     switch (action) {
                        case 1:
                           GhastAndCommandFixes.startComeHereSpotCommand(pet, world, player);
                           fallback = "Команда принята: подойти.";
                           break;
                        case 2:
                           GhastAndCommandFixes.startFollowMeCommand(pet, world, player);
                           fallback = "Команда принята: следовать за тобой.";
                           break;
                        case 3:
                           String phrase = "займись огородом";
                           boolean handled = BoryaChatCommands.tryExecute(pet, world, player, phrase, phrase.split(" "));
                           fallback = !handled
                              ? "Не удалось начать работу на грядках."
                              : (
                                 AddonSkillsData.has(AddonSkill.GARDEN_HARVEST)
                                    ? "Команда принята: заняться грядками."
                                    : "Сначала открой первый навык садовничества (K)."
                              );
                           break;
                        case 4:
                        case 5:
                        default:
                           return true;
                        case 6:
                           AddonSpeech.speakExact(pet, "Слышу тебя! Оба уха на месте.", "радость", 9, null, player.getEyePosition());
                           fallback = "Связь есть. Оба уха на месте!";
                           break;
                        case 7:
                           GhastAndCommandFixes.stopFollowingCommand(pet, world, player);
                           fallback = "Команда принята: остаться на месте.";
                     }

                     if (action == 6 || BoryaSpeechGate.latest(pet.bubble()) == before) {
                        reply(player, fallback);
                     }

                     return true;
                  }
               }

               return true;
            } else {
               return true;
            }
         } else {
            return true;
         }
      } else {
         return true;
      }
   }
}

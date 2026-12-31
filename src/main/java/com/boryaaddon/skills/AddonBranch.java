package com.boryaaddon.skills;

public enum AddonBranch {
   HERD(
      "herd",
      "Животноводство",
      "Уход за фермой, разведение, стрижка, дойка и сбор двора",
      "Опыт: корми, разводи, стриги или дои животных рядом с Борей, или поручи это ему через R.",
      -1530806,
      -10863852
   ),
   GARDEN(
      "garden",
      "Садовничество",
      "Урожай, автопосев, ягоды, компост, вспашка и золотой урожай",
      "Опыт: сажай и собирай урожай, удобряй костной мукой рядом с Борей, или попроси его через R.",
      -10038929,
      -15054044
   ),
   FRIEND(
      "friend",
      "Дружба",
      "Командный бой, чутьё руд, забота, гостинцы и спасение в беде",
      "Опыт: путешествуй и сражайся рядом с Борей, угощай его едой и подарками, ночуй рядом.",
      -684888,
      -10937037
   ),
   FISH(
      "fish",
      "Рыбалка",
      "Ловля рыбы с берега, сокровища, костёр, порядок в бочках и рыбалка вдвоём",
      "Опыт: рыбачь у воды рядом с Борей, корми его рыбой или попроси порыбачить через R.",
      -12867329,
      -15451044
   ),
   NETHER(
      "nether",
      "Ад",
      "Порталы Ада, защита от огня и лавы, гасты, пиглины и поиск древних обломков",
      "Опыт: путешествуй с Борей в Аду, заходи вместе в портал, сражайся с адскими мобами и добывай ресурсы.",
      -1683200,
      -12970997
   ),
   END(
      "end",
      "Энд",
      "Порталы Края, защита от Бездны, шалкеры, эндермены, плавное падение и города Края",
      "Опыт: путешествуй с Борей в Энде, заходи вместе в энд-портал, сражайся с эндерменами, шалкерами и драконом.",
      -5618433,
      -14479818
   ),
   COOP(
      "coop",
      "Друзья",
      "Командные навыки нескольких Борь: почта, гостинцы, сбор лута, аура, комбо и спасение",
      "Опыт: играйте с друзьями по сети, пусть Бори общаются, играют в салки, носят посылки и сражаются вместе.",
      -11608354,
      -15386048
   );

   public final String id;
   public final String ruTitle;
   public final String subtitle;
   public final String xpHint;
   public final int accentColor;
   public final int darkBgColor;

   AddonBranch(String nullxx, String nullxxx, String nullxxxx, String nullxxxxx, int nullxxxxxx, int nullxxxxxxx) {
      this.id = nullxx;
      this.ruTitle = nullxxx;
      this.subtitle = nullxxxx;
      this.xpHint = nullxxxxx;
      this.accentColor = nullxxxxxx;
      this.darkBgColor = nullxxxxxxx;
   }

   public static AddonBranch byId(String var0) {
      if (var0 == null) {
         return null;
      }

      for (AddonBranch var4 : values()) {
         if (var4.id.equals(var0)) {
            return var4;
         }
      }

      return null;
   }

   public static boolean isAddonBranch(String var0) {
      return byId(var0) != null;
   }
}

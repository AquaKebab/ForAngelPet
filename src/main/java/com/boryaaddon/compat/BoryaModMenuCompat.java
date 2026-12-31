package com.boryaaddon.compat;

import com.boryaaddon.client.SettingsHub;
import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;

public final class BoryaModMenuCompat implements ModMenuApi {
   public ConfigScreenFactory<?> getModConfigScreenFactory() {
      return SettingsHub::new;
   }
}

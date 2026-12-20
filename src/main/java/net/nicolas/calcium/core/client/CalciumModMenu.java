package net.nicolas.calcium.core.client;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;

public class CalciumModMenu implements ModMenuApi {

    @Override public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return CalciumConfigScreen::new;
    }

}
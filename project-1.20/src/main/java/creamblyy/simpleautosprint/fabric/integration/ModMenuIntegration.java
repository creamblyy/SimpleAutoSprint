package creamblyy.simpleautosprint.fabric.integration;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import creamblyy.simpleautosprint.config.SimpleAutoSprintConfig;

public class ModMenuIntegration implements ModMenuApi {
    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return SimpleAutoSprintConfig::createScreen;
    }
}

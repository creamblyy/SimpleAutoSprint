package creamblyy.simpleautosprint.fabric;

import creamblyy.simpleautosprint.config.SimpleAutoSprintConfig;
import net.fabricmc.api.ClientModInitializer;

public class SimpleAutoSprintClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        SimpleAutoSprintConfig.register();
    }
}

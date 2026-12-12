package io.github.waldas1981.pvpwarmup;

import io.github.waldas1981.pvpwarmup.bot.BotManager;
import net.fabricmc.api.ModInitializer;

/** Common entry point: the AI player opponent runs on the integrated server. */
public final class Bots implements ModInitializer {
    @Override
    public void onInitialize() {
        BotManager.register();
    }
}

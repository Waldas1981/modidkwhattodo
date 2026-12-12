package io.github.waldas1981.pvpwarmup;

import net.fabricmc.api.ClientModInitializer;

/** Minimal test observer with no Fabric API dependencies alongside the actual release JAR. */
public final class InstalledModTest implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        VanillaWorldTest.observe(client -> AcademyLink.current(client) != null);
    }
}

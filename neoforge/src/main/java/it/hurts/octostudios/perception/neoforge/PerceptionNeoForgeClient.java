package it.hurts.octostudios.perception.neoforge;

import it.hurts.octostudios.perception.common.PerceptionClient;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;

public final class PerceptionNeoForgeClient {
    public PerceptionNeoForgeClient(IEventBus modBus) {
        modBus.addListener(PerceptionNeoForgeClient::onClientSetup);
    }

    public static void onClientSetup(FMLClientSetupEvent event) {
        PerceptionClient.init();
    }
}

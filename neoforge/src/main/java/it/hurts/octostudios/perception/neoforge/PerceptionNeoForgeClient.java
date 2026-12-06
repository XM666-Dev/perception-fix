package it.hurts.octostudios.perception.neoforge;

import dev.architectury.event.events.common.LifecycleEvent;
import it.hurts.octostudios.perception.common.PerceptionClient;
import net.neoforged.bus.api.IEventBus;

public final class PerceptionNeoForgeClient {
    public PerceptionNeoForgeClient(IEventBus modBus) {
        LifecycleEvent.SETUP.register(PerceptionNeoForgeClient::onClientSetup);
    }

    public static void onClientSetup() {
        PerceptionClient.init();
    }
}

package com.example.adminmod.network;

import com.example.adminmod.AdminMod;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

@EventBusSubscriber(modid = AdminMod.MOD_ID, bus = EventBusSubscriber.Bus.MOD)
public class AdminModNetwork {
    @SubscribeEvent
    public static void registerPayloads(final RegisterPayloadHandlersEvent event) {
        final PayloadRegistrar registrar = event.registrar("1");
        registrar.playToClient(
                SyncProtectionPayload.TYPE,
                SyncProtectionPayload.STREAM_CODEC,
                SyncProtectionPayload::handleClient
        );
    }
}

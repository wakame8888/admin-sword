package com.example.adminmod.network;

import com.example.adminmod.AdminMod;
import com.example.adminmod.client.ClientProtectionCache;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record SyncProtectionPayload(int entityId, boolean isProtected) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<SyncProtectionPayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(AdminMod.MOD_ID, "sync_protection"));

    public static final StreamCodec<ByteBuf, SyncProtectionPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT,
            SyncProtectionPayload::entityId,
            ByteBufCodecs.BOOL,
            SyncProtectionPayload::isProtected,
            SyncProtectionPayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handleClient(final SyncProtectionPayload payload, final IPayloadContext context) {
        context.enqueueWork(() -> ClientProtectionCache.set(payload.entityId(), payload.isProtected()));
    }
}

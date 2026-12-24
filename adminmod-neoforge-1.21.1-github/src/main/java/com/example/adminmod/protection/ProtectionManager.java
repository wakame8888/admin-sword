package com.example.adminmod.protection;

import com.example.adminmod.network.SyncProtectionPayload;
import com.example.adminmod.registry.ModAttachments;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.neoforged.neoforge.network.PacketDistributor;

public class ProtectionManager {
    private static final String LEGACY_NBT_KEY = "adminmod_protected";

    public static boolean isProtected(Entity entity) {
        if (entity == null) return false;
        if (entity.getData(ModAttachments.PROTECTED)) return true;
        return entity.getPersistentData().getBoolean(LEGACY_NBT_KEY);
    }

    public static boolean toggleProtection(Entity entity) {
        boolean next = !isProtected(entity);
        setProtected(entity, next);
        return next;
    }

    public static void setProtected(Entity entity, boolean value) {
        entity.setData(ModAttachments.PROTECTED, value);
        entity.getPersistentData().putBoolean(LEGACY_NBT_KEY, value);

        if (entity.level() instanceof ServerLevel) {
            PacketDistributor.sendToPlayersTrackingEntity(
                    entity,
                    new SyncProtectionPayload(entity.getId(), value)
            );
        }
    }
}

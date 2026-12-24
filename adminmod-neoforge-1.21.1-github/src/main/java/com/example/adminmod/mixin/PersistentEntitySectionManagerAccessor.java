package com.example.adminmod.mixin;

import net.minecraft.world.level.entity.EntityLookup;
import net.minecraft.world.level.entity.EntitySectionStorage;
import net.minecraft.world.level.entity.PersistentEntitySectionManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

import java.util.Set;
import java.util.UUID;

@Mixin(PersistentEntitySectionManager.class)
public interface PersistentEntitySectionManagerAccessor<T> {
    @Accessor("knownUuids")
    Set<UUID> adminmod$getKnownUuids();

    @Accessor("visibleEntityStorage")
    EntityLookup<T> adminmod$getVisibleEntityStorage();

    @Accessor("sectionStorage")
    EntitySectionStorage<T> adminmod$getSectionStorage();

    @Invoker("stopTracking")
    void adminmod$stopTracking(T entity);

    @Invoker("stopTicking")
    void adminmod$stopTicking(T entity);
}

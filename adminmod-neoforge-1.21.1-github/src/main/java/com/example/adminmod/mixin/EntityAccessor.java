package com.example.adminmod.mixin;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.entity.EntityInLevelCallback;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(Entity.class)
public interface EntityAccessor {
    @Accessor("levelCallback")
    void adminmod$setLevelCallback(EntityInLevelCallback callback);

    @Accessor("removalReason")
    void adminmod$setRemovalReason(@Nullable Entity.RemovalReason reason);
}

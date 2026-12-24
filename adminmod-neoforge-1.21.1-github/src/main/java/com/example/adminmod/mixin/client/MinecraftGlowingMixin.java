package com.example.adminmod.mixin.client;

import com.example.adminmod.client.ClientProtectionCache;
import com.example.adminmod.registry.ModItems;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Minecraft.class)
public class MinecraftGlowingMixin {
    @Shadow
    public Player player;

    @Shadow
    public Entity crosshairPickEntity;

    @Inject(method = "shouldEntityAppearGlowing", at = @At("HEAD"), cancellable = true)
    private void adminmod$glowProtectedTarget(Entity entity, CallbackInfoReturnable<Boolean> cir) {
        if (this.player == null || this.crosshairPickEntity != entity) return;

        boolean holdingSword = this.player.getMainHandItem().is(ModItems.ADMIN_SWORD.get())
                || this.player.getOffhandItem().is(ModItems.ADMIN_SWORD.get());

        if (holdingSword && ClientProtectionCache.isProtected(entity.getId())) {
            cir.setReturnValue(true);
        }
    }
}

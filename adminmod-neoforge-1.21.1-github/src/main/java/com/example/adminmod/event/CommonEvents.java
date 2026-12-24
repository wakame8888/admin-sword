package com.example.adminmod.event;

import com.example.adminmod.AdminMod;
import com.example.adminmod.command.AdminModCommands;
import com.example.adminmod.network.SyncProtectionPayload;
import com.example.adminmod.protection.ProtectionManager;
import com.example.adminmod.registry.ModItems;
import com.example.adminmod.util.ObliterationEngine;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.living.LivingUseTotemEvent;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.network.PacketDistributor;

@EventBusSubscriber(modid = AdminMod.MOD_ID, bus = EventBusSubscriber.Bus.GAME)
public class CommonEvents {
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onAttackEntity(AttackEntityEvent event) {
        Player player = event.getEntity();
        if (!player.getMainHandItem().is(ModItems.ADMIN_SWORD.get())) return;

        Entity target = event.getTarget();
        event.setCanceled(true);

        if (ProtectionManager.isProtected(target)) {
            return;
        }

        if (player.level() instanceof ServerLevel serverLevel) {
            ObliterationEngine.execute(serverLevel, player, target);
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onEntityInteract(PlayerInteractEvent.EntityInteract event) {
        Player player = event.getEntity();
        if (!event.getItemStack().is(ModItems.ADMIN_SWORD.get())) return;

        event.setCancellationResult(InteractionResult.SUCCESS);
        event.setCanceled(true);

        if (player.level().isClientSide()) return;

        Entity target = event.getTarget();
        boolean nowProtected = ProtectionManager.toggleProtection(target);
        String status = nowProtected ? "[Protected: ON]" : "[Protected: OFF]";
        player.displayClientMessage(
                Component.literal(status + " ").append(target.getDisplayName()),
                true
        );
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onUseTotem(LivingUseTotemEvent event) {
        if (ObliterationEngine.shouldCancelTotem(event.getEntity())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onStartTracking(PlayerEvent.StartTracking event) {
        if (event.getEntity() instanceof ServerPlayer serverPlayer) {
            Entity target = event.getTarget();
            boolean isProtected = ProtectionManager.isProtected(target);
            if (isProtected) {
                PacketDistributor.sendToPlayer(
                        serverPlayer,
                        new SyncProtectionPayload(target.getId(), true)
                );
            }
        }
    }

    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        AdminModCommands.register(event.getDispatcher());
    }
}

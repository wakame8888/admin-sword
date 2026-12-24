package com.example.adminmod.command;

import com.example.adminmod.registry.ModItems;
import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

public class AdminModCommands {
    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(
                Commands.literal("adminmod")
                        .requires(source -> source.hasPermission(4))
                        .then(Commands.literal("give")
                                .executes(ctx -> {
                                    ServerPlayer player = ctx.getSource().getPlayerOrException();
                                    ItemStack stack = new ItemStack(ModItems.ADMIN_SWORD.get());
                                    if (!player.getInventory().add(stack)) {
                                        player.drop(stack, false);
                                    }
                                    return 1;
                                }))
        );
    }
}

package com.example.adminmod.registry;

import com.example.adminmod.AdminMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, AdminMod.MOD_ID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> ADMIN_TAB =
            CREATIVE_MODE_TABS.register("admin_tab", () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.adminmod"))
                    .icon(() -> new ItemStack(ModItems.ADMIN_SWORD.get()))
                    .displayItems((parameters, output) -> output.accept(ModItems.ADMIN_SWORD.get()))
                    .build());
}

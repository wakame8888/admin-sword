package com.example.adminmod;

import com.example.adminmod.registry.ModAttachments;
import com.example.adminmod.registry.ModCreativeTabs;
import com.example.adminmod.registry.ModItems;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

@Mod(AdminMod.MOD_ID)
public class AdminMod {
    public static final String MOD_ID = "adminmod";

    public AdminMod(IEventBus modEventBus) {
        ModItems.ITEMS.register(modEventBus);
        ModCreativeTabs.CREATIVE_MODE_TABS.register(modEventBus);
        ModAttachments.ATTACHMENTS.register(modEventBus);
    }
}

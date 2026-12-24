package com.example.adminmod.registry;

import com.example.adminmod.AdminMod;
import com.example.adminmod.item.AdminSwordItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tiers;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(AdminMod.MOD_ID);

    public static final DeferredItem<AdminSwordItem> ADMIN_SWORD = ITEMS.register(
            "admin_sword",
            () -> new AdminSwordItem(
                    Tiers.NETHERITE,
                    new Item.Properties()
                            .stacksTo(1)
                            .fireResistant()
                            .rarity(Rarity.EPIC)
                            .attributes(SwordItem.createAttributes(Tiers.NETHERITE, 3, -2.4F))
            )
    );
}

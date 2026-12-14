package com.example.orbitalportalcannon;

import net.fabricmc.api.ModInitializer;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;

public final class OrbitalPortalCannonMod implements ModInitializer {
    public static final String MOD_ID = "orbital_portal_cannon";
    public static final Item ORBITAL_PORTAL_CANNON = new OrbitalPortalCannonItem(
            new Item.Properties().stacksTo(1).durability(1).rarity(Rarity.EPIC));

    @Override
    public void onInitialize() {
        Registry.register(BuiltInRegistries.ITEM,
                Identifier.fromNamespaceAndPath(MOD_ID, "orbital_portal_cannon"),
                ORBITAL_PORTAL_CANNON);
    }
}

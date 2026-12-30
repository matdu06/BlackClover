package com.blackclover.grimoire.registry;

import java.util.function.Function;

import com.blackclover.BlackCloverMod;
import com.blackclover.grimoire.item.GrimoireItem;
import com.blackclover.registry.BlackCloverCreativeTabs;

import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;

/**
 * Objets du module Grimoire.
 *
 * <p>Chaque module garde son propre registre : ne déplacez pas ces objets dans un
 * registre central, pour éviter les conflits entre agents.</p>
 */
public final class GrimoireItems {
    public static final Item GRIMOIRE = register(
            "grimoire",
            GrimoireItem::new,
            new Item.Properties()
                    .stacksTo(1)
                    .rarity(Rarity.UNCOMMON)
    );

    private GrimoireItems() {
    }

    public static void initialize() {
        ItemGroupEvents.modifyEntriesEvent(BlackCloverCreativeTabs.BLACK_CLOVER_KEY)
                .register(entries -> entries.accept(GRIMOIRE));
    }

    private static Item register(String name, Function<Item.Properties, Item> itemFactory, Item.Properties properties) {
        ResourceKey<Item> itemKey = ResourceKey.create(Registries.ITEM, BlackCloverMod.id(name));
        Item item = itemFactory.apply(properties.setId(itemKey));
        Registry.register(BuiltInRegistries.ITEM, itemKey, item);
        return item;
    }
}

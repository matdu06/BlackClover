package com.blackclover.registry;

import com.blackclover.BlackCloverMod;
import com.blackclover.grimoire.registry.GrimoireItems;

import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;

/**
 * Onglet créatif du mod.
 *
 * <p>Fichier partagé (zone Intégration). Les modules ajoutent leurs items à cet
 * onglet depuis leur propre initialiseur, sans modifier ce fichier.</p>
 */
public final class BlackCloverCreativeTabs {
    public static final ResourceKey<CreativeModeTab> BLACK_CLOVER_KEY = ResourceKey.create(
            BuiltInRegistries.CREATIVE_MODE_TAB.key(),
            BlackCloverMod.id("blackclover")
    );

    public static final CreativeModeTab BLACK_CLOVER_TAB = FabricItemGroup.builder()
            .icon(() -> new ItemStack(GrimoireItems.GRIMOIRE))
            .title(Component.translatable("itemGroup.blackclover"))
            .build();

    private BlackCloverCreativeTabs() {
    }

    public static void initialize() {
        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, BLACK_CLOVER_KEY, BLACK_CLOVER_TAB);
    }
}

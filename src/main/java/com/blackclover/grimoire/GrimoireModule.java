package com.blackclover.grimoire;

import com.blackclover.grimoire.registry.GrimoireItems;

import net.fabricmc.api.ModInitializer;

/**
 * Module des grimoires : enregistrement des objets et logique d'attribution.
 */
public final class GrimoireModule implements ModInitializer {
    @Override
    public void onInitialize() {
        GrimoireItems.initialize();
    }
}

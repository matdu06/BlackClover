package com.blackclover.client;

import com.blackclover.BlackCloverMod;

import net.fabricmc.api.ClientModInitializer;

/**
 * Point d'entrée client : rendu, interfaces et touches.
 */
public final class BlackCloverClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        BlackCloverMod.LOGGER.info("Client Black Clover initialisé");
    }
}

package com.blackclover;

import com.blackclover.registry.BlackCloverCreativeTabs;

import net.fabricmc.api.ModInitializer;

import net.minecraft.resources.ResourceLocation;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Point d'entrée commun du mod (serveur et client).
 *
 * <p>Fichier partagé (zone Intégration) : ne le modifier que pour les constantes
 * globales ou l'initialisation du socle. Chaque fonctionnalité vit dans son module.</p>
 */
public final class BlackCloverMod implements ModInitializer {
    public static final String MOD_ID = "blackclover";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        BlackCloverCreativeTabs.initialize();
        LOGGER.info("Socle Black Clover initialisé");
    }

    /**
     * Crée un identifiant dans l'espace de noms du mod.
     */
    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }
}

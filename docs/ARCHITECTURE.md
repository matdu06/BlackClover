# Architecture

## Vue d'ensemble

Le mod est découpé en **modules verticaux** pour que plusieurs agents puissent travailler sans modifier les mêmes fichiers. Chaque module possède son code, son registre, ses ressources et son initialiseur.

| Module | Package | Rôle | État |
| --- | --- | --- | --- |
| Socle | `com.blackclover` + `com.blackclover.registry` | Constantes, point d'entrée, onglet créatif partagé. | En place |
| Grimoire | `com.blackclover.grimoire` | Objets grimoires, attribution, rangs, pages de sorts. | Exemple complet |
| Magie | `com.blackclover.magic` | Mana, coûts, sorts, éléments, effets. | À développer |
| Anti-magie | `com.blackclover.antimagic` | Annulation des sorts, zones et équipement d'anti-magie. | À développer |
| Monde | `com.blackclover.world` | Escouades, donjons, structures, créatures, lieux. | À développer |
| Client | `com.blackclover.client` (source set `client`) | Rendu, interfaces, touches, mixins client. | Point d'entrée en place |

## Règles de dépendance

1. **Pas de liste centrale d'items.** Chaque module possède son propre registre (`GrimoireItems`, puis `MagicItems`, etc.) et enregistre ses objets lui-même.
2. **Chaque module est un `ModInitializer`.** Exemple : `GrimoireModule` appelle `GrimoireItems.initialize()`. Le module s'ajoute au tableau `entrypoints.main` de `fabric.mod.json`.
3. **Pas de dépendance directe entre modules de gameplay.** Communiquez par les événements Fabric API, les tags, les composants de données ou une API stable exposée par le module propriétaire. `registry/BlackCloverCreativeTabs` est la seule classe partagée qui référence un item (pour l'icône de l'onglet).
4. **Onglet créatif sans conflit.** Chaque module ajoute ses entrées depuis son propre code :

   ```java
   ItemGroupEvents.modifyEntriesEvent(BlackCloverCreativeTabs.BLACK_CLOVER_KEY)
           .register(entries -> entries.accept(GrimoireItems.GRIMOIRE));
   ```

   Personne n'a besoin de modifier `BlackCloverCreativeTabs` pour ajouter un item.
5. **Mixins.** Les classes vont dans `com.blackclover.mixin.<module>` ou `com.blackclover.client.mixin.<module>`. Leur déclaration dans `blackclover.mixins.json` / `blackclover.client.mixins.json` est une modification réservée à l'Intégration.

## Cycle de vie d'un item : exemple du Grimoire

1. **Enregistrement** — `grimoire/registry/GrimoireItems.java` crée une `ResourceKey<Item>` avec `BlackCloverMod.id("grimoire")`, attache la clé aux `Item.Properties` (`setId`), puis enregistre l'objet dans `BuiltInRegistries.ITEM`.
2. **Initialisation** — `fabric.mod.json` déclare `com.blackclover.grimoire.GrimoireModule` dans `entrypoints.main`. Fabric appelle `onInitialize()`, qui appelle `GrimoireItems.initialize()`.
3. **Onglet créatif** — `GrimoireItems.initialize()` enregistre un callback sur `BlackCloverCreativeTabs.BLACK_CLOVER_KEY`.
4. **Ressources** — pour un objet `blackclover:grimoire` :
   - définition du modèle d'item 1.21.8 : `assets/blackclover/items/grimoire.json` ;
   - modèle : `assets/blackclover/models/item/grimoire.json` ;
   - texture : `assets/blackclover/textures/item/grimoire.png` ;
   - traductions : `assets/blackclover/lang/en_us.json` et `fr_fr.json`.

## Où ajouter quoi

| Besoin | Emplacement | Qui modifie |
| --- | --- | --- |
| Objet, bloc, entité, sort d'un module | Package du module + son registre | Agent du module |
| Nouveau module | Nouveau package + `XxxModule implements ModInitializer` + ligne dans `fabric.mod.json` | Agent du module pour le code ; Intégration pour `fabric.mod.json` (ou issue `area:integration`) |
| Mixin | `com.blackclover.mixin.<module>` ou `com.blackclover.client.mixin.<module>` + config JSON | Agent du module pour la classe ; Intégration pour la config |
| Recettes, loot, tags, structures | `src/main/resources/data/blackclover/...` avec des noms préfixés par le module | Agent du module |
| Textures, modèles, sons | `src/main/resources/assets/blackclover/...` | Agent du module |
| Traduction | `assets/blackclover/lang/en_us.json` et `fr_fr.json` | Ajout seul par chaque agent, sans réordonner |
| Dépendance, version, CI, workflow | `build.gradle`, `gradle.properties`, `.github/**`, docs | Intégration uniquement |

## Conventions de nommage

- Identifiants de jeu : `snake_case` (`blackclover:grimoire`, `blackclover:mana_pool`).
- Classes : `PascalCase` ; constantes : `UPPER_SNAKE_CASE`.
- Clés de traduction : `item.blackclover.<id>`, `block.blackclover.<id>`, `itemGroup.blackclover`, `message.blackclover.<module>.<clé>`.
- Un fichier de données ou d'asset propre à un module porte son préfixe (`grimoire_*`, `magic_*`, `antimagic_*`, `world_*`) pour limiter les collisions entre agents.

## Versions et mappings

- Minecraft `1.21.8`, mappings officiels Mojang (`loom.officialMojangMappings()`), Java 21.
- Les noms de classes Minecraft suivent les mappings Mojang (`ResourceLocation`, `Item.Properties`, `CreativeModeTab`, `BuiltInRegistries`, etc.), pas Yarn (`Identifier`, `Item.Settings`, `ItemGroup`). Vérifiez les exemples de ce dépôt avant d'utiliser un tutoriel Yarn.
- Modèle d'item depuis 1.21.4+ : un fichier `items/<id>.json` pointe vers le modèle, qui pointe vers la texture.

## Bibliothèques VFX et rendu (intégration #1)

Le mod embarque ses bibliothèques via `include` de Fabric Loom (`META-INF/jars` + champ `jars` généré dans `fabric.mod.json`) : l'installation se fait en un seul fichier, sans dépendance externe à ajouter dans `mods/`. Le dépôt `https://api.modrinth.com/maven` est déclaré dans `build.gradle` et les versions dans `gradle.properties`.

| Coordonnée Maven | Bibliothèque | Version | Usage prévu |
| --- | --- | --- | --- |
| `maven.modrinth:bHnfm1ou` | ParticleDrawing | `1.0.41-BETA+mc1.21.8-fabric` | Formes, émetteurs et animations de particules synchronisées serveur/client |
| `maven.modrinth:PD0t9KBl` | Spell Renderer | `26.4` | Rendu de sorts et effets visuels |
| `maven.modrinth:8BmcQJ2H` | GeckoLib | `5.2.2` | Modèles animés et animations d'entités |
| `org.jetbrains.kotlin:kotlin-stdlib` | Runtime Kotlin | `2.4.10` | Requis par ParticleDrawing |

ParticleDrawing embarque lui-même `kotlin-stdlib` dans `META-INF/jars` ; Fabric Loader ne résolvant pas récursivement les jars imbriqués, `kotlin-stdlib` est inclus explicitement au même niveau pour éviter `NoClassDefFoundError: kotlin/jvm/internal/Intrinsics`.

Bibliothèques évaluées et **non intégrées** :
- **VisionCore** : aucune version publiée sur Modrinth Maven pour Fabric ; compagnon d'un plugin Paper sans artifact Fabric 1.21.8.
- **BetterModel** : pas de build Fabric pour 1.21.8 (uniquement 26.3 / 26.4.1).
- **« Better Models »** : pack de ressources, pas une bibliothèque de rendu.

Les modules de gameplay utilisent ces API depuis leur propre package (`magic`, `client`, etc.) sans toucher au socle ni aux fichiers réservés à l'Intégration.

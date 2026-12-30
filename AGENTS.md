# AGENTS.md — Règles obligatoires pour les agents

Ce dépôt est développé par plusieurs agents en parallèle. Le projet est un mod Fabric 1.21.8 inspiré de l'anime *Black Clover* (projet fan non officiel). Ces règles passent avant toute préférence personnelle : elles servent à éviter les conflits de fichiers et les régressions.

## 1. Un agent = une issue = une branche = un worktree = une PR

1. Ne travaille jamais directement sur `main` et ne pousse jamais sur `main`.
2. Avant de coder, vérifie qu'une issue décrit la tâche. Si elle n'existe pas, crée-la avec le formulaire « Tâche de développement ».
3. Vérifie que l'issue est libre : pas d'assigné, pas de label `status:in-progress`, pas de PR ouverte qui la référence, et aucun worktree existant (`git worktree list`). Si elle est déjà prise, choisis une autre issue.
4. Prends l'issue : assigne-toi et remplace `status:ready` par `status:in-progress`.
5. Crée un worktree dédié depuis `main` (ou `origin/main` s'il existe) :

   ```bash
   ./scripts/new-agent-worktree.sh <agent> <numéro-issue> [slug]
   # Exemple : ./scripts/new-agent-worktree.sh grimoire 12 rarity-grimoire
   ```

6. Travaille uniquement dans le dossier `.worktrees/...` affiché par le script. Ne modifie pas le checkout principal.
7. Une PR = une issue. Pas de mélange de fonctionnalités, pas de refactorisation globale, pas de formatage massif.
8. Avant la PR : rebase sur `origin/main` (ou `main` s'il n'y a pas encore de remote), lance `./gradlew build`, remplis le modèle de PR et lie l'issue avec `Closes #<numéro>`.
9. Ne merge jamais ta propre PR sans demande explicite. La revue et le merge reviennent à l'agent d'intégration ou à un humain.

## 2. Propriété des fichiers

### Fichiers réservés à l'Intégration

Ne modifie ces fichiers que si ton issue porte le label `area:integration` (ou si l'issue demande explicitement la modification) :

- `build.gradle`, `settings.gradle`, `gradle.properties`, `gradle/**`
- `src/main/resources/fabric.mod.json`
- `src/main/resources/blackclover.mixins.json` et `src/main/resources/blackclover.client.mixins.json`
- `src/main/java/com/blackclover/BlackCloverMod.java`
- `src/main/java/com/blackclover/registry/**`
- `.github/**`, `AGENTS.md`, `README.md`, `docs/**`, `scripts/**`, `LICENSE`
- `gradlew`, `gradlew.bat`, `.gitignore`, `.gitattributes`, `.editorconfig`

**Un seul PR ouvert à la fois peut modifier un même fichier réservé.** Si un autre PR touche déjà ce fichier, attends son merge ou demande à l'Intégration de séquencer les PR.

### Fichiers partagés en ajout seul

- `src/main/resources/assets/blackclover/lang/en_us.json`
- `src/main/resources/assets/blackclover/lang/fr_fr.json`
- Fichiers de tags communs sous `data/blackclover/tags/**`

Tu peux y ajouter les clés ou entrées de ton module, mais sans reformater, trier ni déplacer le contenu existant. Regroupe tes ajouts dans un bloc identifiable (préfixe de ton module) et rebase avant la PR. En cas de conflit, garde les blocs des deux côtés.

### Zones par module

| Domaine | Code | Ressources et données | Agent |
| --- | --- | --- | --- |
| Socle et intégration | `BlackCloverMod.java`, `registry/**`, build, `fabric.mod.json`, configs mixin | `assets/blackclover/lang/*` (partagé), `icon.png`, CI et docs | Intégration |
| Grimoire | `src/main/java/com/blackclover/grimoire/**` | `assets/blackclover/{items,models/item,textures/item}/grimoire*`, fichiers `grimoire*` dans `data/` | Grimoire |
| Magie | `src/main/java/com/blackclover/magic/**` | fichiers `magic*` / `*_spell*` / `*_mana*` dans `assets/` et `data/` | Magie |
| Anti-magie | `src/main/java/com/blackclover/antimagic/**` | fichiers préfixés `antimagic` | Anti-magie |
| Monde et escouades | `src/main/java/com/blackclover/world/**` | fichiers préfixés `world`, `squad`, `dungeon` dans `data/` | Monde |
| Client et interface | `src/client/java/com/blackclover/client/**` | `textures/gui/**`, `sounds/**`, modèles propres au client | Client |

Les fichiers de code hors de ton package, les assets portant l'identifiant d'un autre module et les fichiers de configuration ne t'appartiennent pas. Si tu dois les toucher, ouvre ou fais ouvrir une issue `area:integration` avant de coder.

## 3. Architecture à respecter

- Un module = un package de premier niveau : `grimoire`, `magic`, `antimagic`, `world`, plus `client` dans le source set client.
- Chaque module déclare son propre `ModInitializer` (exemple : `GrimoireModule`). Pour un nouveau module, l'ajout dans `fabric.mod.json` est fait par l'Intégration (ou par l'agent dont l'issue porte `area:integration`).
- Chaque module enregistre ses propres objets dans son propre registre et ajoute ses entrées à l'onglet du mod depuis son initialiseur :

  ```java
  ItemGroupEvents.modifyEntriesEvent(BlackCloverCreativeTabs.BLACK_CLOVER_KEY)
          .register(entries -> entries.accept(GrimoireItems.GRIMOIRE));
  ```

- Pas de registre central d'items. Pas d'import direct d'un autre module de gameplay sans accord dans l'issue : passe par les événements Fabric, les tags, les composants de données ou une API stable exposée par le module propriétaire.
- `BlackCloverMod.MOD_ID`, `BlackCloverMod.LOGGER` et `BlackCloverMod.id(...)` sont en lecture seule pour les modules.
- Un mixin se place dans `com.blackclover.mixin.<module>` (ou `com.blackclover.client.mixin.<module>` côté client) et doit être déclaré dans le JSON de mixins, qui est réservé à l'Intégration.
- Détails et exemple complet : [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md).

## 4. Commandes et environnement

| Commande | Rôle |
| --- | --- |
| `./gradlew build` | Compile, remappe et lance les tests ; jar dans `build/libs/`. |
| `./gradlew runClient` | Lance un client Minecraft de test. |
| `./gradlew runServer` | Lance un serveur Minecraft de test. |
| `./scripts/new-agent-worktree.sh <agent> <issue> [slug]` | Crée une branche et un worktree isolés. |

- Le mod compile en **Java 21**. Le daemon Gradle tourne en **Java 25** : Gradle le télécharge automatiquement via `gradle/gradle-daemon-jvm.properties` (connexion réseau requise au premier lancement). Si le téléchargement est bloqué, installe un JDK 25 et pointe `JAVA_HOME` dessus.
- Ne commite jamais `build/`, `run/`, `.gradle/`, `.worktrees/`, `.idea/`, ni aucun secret (`.env`, token).
- Ne change pas les versions de Minecraft, Fabric, Loom, Gradle, Java ou des actions GitHub sans issue `area:integration`.

## 5. Conventions de code et de ressources

- Code, classes, méthodes et identifiants en **anglais** ; documentation, Javadoc et échanges en **français**. Logs courts.
- Format : UTF-8, fins de ligne LF, 4 espaces en Java/Gradle, 2 espaces en JSON/YAML (voir `.editorconfig`).
- IDs en `snake_case`, classes en `PascalCase`.
- Pour un nouvel item en 1.21.8, fournis : `assets/blackclover/items/<id>.json`, `assets/blackclover/models/item/<id>.json`, `assets/blackclover/textures/item/<id>.png`, et les clés dans `en_us.json` + `fr_fr.json`. Exemple complet : `grimoire`.
- Assets uniquement originaux. N'ajoute aucune image, musique, police, texte ou autre ressource officielle de l'anime/manga *Black Clover*.
- N'ajoute une dépendance ou une tâche Gradle qu'avec l'accord de l'Intégration (issue `area:integration`).

## 6. Fin de tâche

- [ ] `./gradlew build` passe.
- [ ] La PR contient `Closes #<issue>` et une seule issue.
- [ ] Seuls les fichiers du périmètre sont modifiés (`git diff --stat origin/main...HEAD`).
- [ ] Aucun fichier réservé modifié sans `area:integration`.
- [ ] Traductions `en_us` et `fr_fr` ajoutées pour toute nouvelle clé.
- [ ] Ce qui n'a pas été testé en jeu est indiqué clairement dans la PR.

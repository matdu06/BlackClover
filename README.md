# Black Clover — mod Fabric 1.21.8

Mod Minecraft Fabric **non officiel** inspiré de l'anime *Black Clover* : grimoires, mana, magie, anti-magie, escouades et monde. Le dépôt contient le socle technique, la chaîne CI GitHub et un premier contenu de démonstration : un objet **Grimoire** et l'onglet créatif **Black Clover**.

> Projet fan, sans affiliation avec Yuki Tabata, Shueisha ou les ayants droit de la licence. N'ajoutez aucun asset officiel (image, son, police, texte) : toutes les ressources doivent être originales.

## État du projet

| Élément | Version / choix |
| --- | --- |
| Minecraft | `1.21.8` |
| Fabric Loader | `0.20.1` |
| Fabric API | `0.136.1+1.21.8` |
| Fabric Loom | `1.20.2` (plugin `net.fabricmc.fabric-loom-remap`) |
| Mappings | Mojang officiels |
| Java du mod | Java 21 |
| Gradle | `9.9.4` via le wrapper (checksum vérifié) |
| Daemon Gradle | Java 25, téléchargé automatiquement si absent |
| Dépôt distant | `https://github.com/matdu06/BlackClover` (public, `main` protégée par PR + CI) |

## Bibliothèques VFX embarquées

Les jars sont inclus dans le mod (`META-INF/jars`, déclarés dans `jars` du `fabric.mod.json`) : une seule installation suffit, sans ajouter ces mods à côté.

| Bibliothèque | Version | Rôle |
| --- | --- | --- |
| ParticleDrawing (`bHnfm1ou`) | `1.0.41-BETA+mc1.21.8-fabric` | Particules procédurales, formes, émetteurs et animations synchronisées |
| Spell Renderer (`PD0t9KBl`) | `26.4` | Rendu de sorts et effets visuels |
| GeckoLib (`8BmcQJ2H`) | `5.2.2` | Animations d'entités et modèles animés (3D) |
| `kotlin-stdlib` | `2.4.10` | Runtime requis par ParticleDrawing (jars imbriqués non résolus récursivement par Fabric Loader) |

Détails et bibliothèques écartées : [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md).

## Démarrage rapide

Prérequis : Git, un JDK 21 (ou plus récent) installé, et un accès réseau au premier lancement.

```bash
# Git Bash, macOS ou Linux
./gradlew build
./gradlew runClient
./gradlew runServer
```

Sous `cmd.exe` ou PowerShell, utilisez `gradlew.bat build`, `gradlew.bat runClient`, etc.

- Le premier lancement télécharge Gradle, Minecraft, Fabric et le **JDK 25 du daemon** (décrit dans `gradle/gradle-daemon-jvm.properties`). Le mod continue d'être compilé pour Java 21.
- Si le téléchargement automatique du JDK est bloqué, installez un JDK 25 et pointez `JAVA_HOME` dessus.
- Le jar généré se trouve dans `build/libs/` (`blackclover-0.1.0.jar`). Pour jouer, installez Fabric Loader sur Minecraft 1.21.8 avec la même version de Fabric API.

## Structure du projet

```text
.
├── src/main/java/com/blackclover/
│   ├── BlackCloverMod.java            # point d'entrée commun + constantes
│   ├── registry/                      # onglet créatif partagé
│   ├── grimoire/                      # module Grimoire (exemple complet)
│   ├── magic/                         # mana et sorts (à développer)
│   ├── antimagic/                     # anti-magie (à développer)
│   ├── world/                         # escouades, donjons, monde (à développer)
│   └── mixin/                         # mixins communs
├── src/client/java/com/blackclover/client/   # rendu, UI, touches, mixins client
├── src/main/resources/
│   ├── fabric.mod.json
│   ├── blackclover.mixins.json
│   ├── blackclover.client.mixins.json
│   └── assets/blackclover/            # icône, langues, modèles, textures
├── .github/                           # CI, modèle de PR, formulaire d'issue, CODEOWNERS
├── docs/                              # architecture, workflow multi-agents, mise en place GitHub
├── scripts/new-agent-worktree.sh      # worktree isolé pour chaque agent
├── AGENTS.md                          # règles obligatoires pour les agents
├── build.gradle / settings.gradle / gradle.properties
└── gradle/                            # wrapper + critères du daemon Java 25
```

Chaque module possède son propre registre et son propre initialiseur. Un module ajoute ses items à l'onglet du mod depuis son code, sans modifier le socle. Voir [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md).

## Travail à plusieurs agents

Le dépôt est conçu pour que plusieurs agents travaillent en parallèle sans se marcher dessus :

1. **Une issue = un agent = une branche = un worktree = une PR.** Ne travaillez jamais sur `main`.
2. Lisez [AGENTS.md](AGENTS.md) avant toute intervention : il décrit les fichiers réservés à l'Intégration, les fichiers partagés en ajout seul et les zones de chaque module.
3. Créez votre espace isolé depuis le checkout principal :

   ```bash
   ./scripts/new-agent-worktree.sh grimoire 12 rarity-grimoire
   cd .worktrees/grimoire-12-rarity-grimoire
   ```

4. Ouvrez la PR avec le modèle fourni et liez l'issue (`Closes #12`). La CI vérifie la compilation et le lien vers l'issue. Le merge est réservé à l'agent d'intégration ou à un humain.

Guide complet : [docs/AGENT_WORKFLOW.md](docs/AGENT_WORKFLOW.md).

## Documentation

- [AGENTS.md](AGENTS.md) — règles obligatoires pour les agents.
- [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md) — modules, dépendances, cycle de vie d'un item.
- [docs/AGENT_WORKFLOW.md](docs/AGENT_WORKFLOW.md) — cycle issue → worktree → PR → merge.
- [docs/GITHUB_SETUP.md](docs/GITHUB_SETUP.md) — création du dépôt distant, labels, protection de `main`.

## Licence

Code sous licence [MIT](LICENSE). *Black Clover* et ses personnages appartiennent à leurs ayants droit ; ce projet est un projet fan non officiel et n'inclut aucune ressource officielle.

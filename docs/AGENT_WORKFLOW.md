# Workflow multi-agents

Objectif : plusieurs agents travaillent en parallèle sans écraser le travail d'un autre. Le principe est simple : **une issue = un agent = une branche = un worktree = une PR**. Les règles de propriété des fichiers sont dans [AGENTS.md](../AGENTS.md).

## Labels GitHub

| Label | Usage |
| --- | --- |
| `type:feature` | Nouvelle fonctionnalité. |
| `type:bug` | Correction de bug. |
| `type:docs` | Documentation seule. |
| `type:chore` | Maintenance, outillage, nettoyage. |
| `area:integration` | Touche le socle, les fichiers réservés, le build, la CI ou les docs. Prioritaire pour séquencer les PR. |
| `area:grimoire` | Module Grimoire. |
| `area:magic` | Module Magie. |
| `area:antimagie` | Module Anti-magie. |
| `area:monde` | Module Monde et escouades. |
| `area:client` | Rendu, interface, touches. |
| `status:ready` | Prête à être prise. |
| `status:in-progress` | Prise par un agent. |
| `status:blocked` | Bloquée par une dépendance ou une question. |

Un agent peut cumuler un label `type:*`, un label `area:*` et `status:in-progress`.

## 1. Prendre une issue

1. Choisir une issue `status:ready` sans assigné.
2. Vérifier qu'aucune PR ouverte ne la référence et qu'aucun worktree ne travaille déjà dessus :

   ```bash
   git worktree list
   git branch --all
   ```

3. S'assigner l'issue, remplacer `status:ready` par `status:in-progress`.
4. Si l'issue est floue ou touche plusieurs zones, la découper en plusieurs issues avant de coder.

## 2. Créer son worktree

Depuis le checkout principal (là où se trouve `.git`), lancer :

```bash
./scripts/new-agent-worktree.sh <agent> <numéro-issue> [slug]
```

Exemple :

```bash
./scripts/new-agent-worktree.sh grimoire 12 rarity-grimoire
```

Le script :

- récupère `origin/main` s'il existe, sinon utilise `main` local ;
- crée la branche `agent/grimoire/12-rarity-grimoire` sans upstream (pour éviter un push accidentel sur `main`) ;
- crée le dossier `.worktrees/grimoire-12-rarity-grimoire`, ignoré par Git.

Travaillez ensuite **uniquement** dans ce dossier :

```bash
cd .worktrees/grimoire-12-rarity-grimoire
```

> Ne lancez pas deux agents dans le même worktree. Ne travaillez pas dans le checkout principal pendant qu'un autre agent y est.

## 3. Développer et commiter

- Respectez le périmètre de l'issue (`git status`, `git diff --stat`).
- Commits petits, un sujet par commit, style Conventional Commits :

  ```text
  feat(grimoire): ajoute la rareté des grimoires
  fix(magic): corrige le coût de mana négatif
  docs(workflow): précise la règle des tags partagés
  ```

- Ne commitez jamais `build/`, `run/`, `.gradle/`, `.worktrees/`, `.idea/`, ni de secret.
- Avant chaque push, mettez-vous à jour et compilez :

  ```bash
  git fetch origin
  git rebase origin/main
  ./gradlew build
  ```

  S'il n'y a pas encore de remote, remplacez `origin/main` par `main`.

## 4. Ouvrir la PR

```bash
git push -u origin agent/grimoire/12-rarity-grimoire
```

- Ouvrir la PR vers `main` avec le modèle fourni.
- Le corps doit contenir `Closes #12` (la CI `pr-linked-issue` le vérifie).
- Ajouter les labels `type:*` et `area:*`.
- Demander la revue à l'agent d'intégration / au propriétaire CODEOWNERS.
- **Ne pas merger soi-même.** Ne pas pousser directement sur `main`.

La CI GitHub (`CI / build` et `CI / pr-linked-issue`) doit être verte. Un check rouge se corrige, il ne se contourne pas.

## 5. Revue et merge

Le relecteur (agent d'intégration ou humain) vérifie :

- une seule issue, un seul agent, un périmètre respecté ;
- aucun fichier réservé modifié sans `area:integration` ;
- aucun autre PR ouvert ne modifie le même fichier réservé ;
- `./gradlew build` passe et la CI est verte ;
- les traductions `en_us` et `fr_fr` sont présentes ;
- aucun asset officiel de l'anime/manga n'a été ajouté ;
- ce qui n'a pas été testé en jeu est signalé.

Le merge se fait en **squash and merge** (un commit par issue), puis la branche est supprimée. Seul l'agent d'intégration ou un humain merge sur `main`.

## 6. Mettre à jour une PR ou résoudre un conflit

```bash
git fetch origin
git rebase origin/main
# Résoudre les conflits fichier par fichier, puis :
git add <fichiers résolus>
git rebase --continue
./gradlew build
git push --force-with-lease
```

- Utilisez `--force-with-lease`, jamais `--force` seul, et uniquement sur votre branche `agent/...`.
- En cas de conflit dans un fichier réservé ou un fichier partagé (langues, tags), ne réécrivez pas le travail de l'autre agent : gardez les deux blocs si possible, sinon signalez-le dans l'issue et attendez l'Intégration.
- Ne résolvez jamais un conflit en supprimant du code hors de votre périmètre.

## 7. Après le merge

```bash
git switch main
git pull --ff-only
git worktree remove .worktrees/grimoire-12-rarity-grimoire
git branch -D agent/grimoire/12-rarity-grimoire
```

`git branch -D` est normal après un squash merge (le commit n'est pas ancêtre direct de `main`). Vérifiez d'abord que la PR est bien fusionnée.

## 8. Règles pour l'agent d'intégration

- Séquencer les PR qui touchent un même fichier réservé : une seule à la fois.
- Refuser ou découper une PR hors périmètre.
- Mettre à jour `fabric.mod.json`, les configs de mixins, les versions et les workflows.
- Garder `main` toujours compilable.
- Ne jamais merger une PR dont la CI est rouge ou sans issue liée.
- Après un merge, prévenir les agents concernés qu'ils doivent rebaser leur worktree.

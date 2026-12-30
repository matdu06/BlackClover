# Mise en place de GitHub

Le dépôt local est prêt : branche `main`, commit initial, CI, modèles d'issue et de PR, CODEOWNERS et script de worktree. Il reste à créer le dépôt distant et à activer les protections. Cette étape demande un compte GitHub et ne peut pas être faite sans identifiants.

## 1. Créer le dépôt distant

Sur GitHub : **New repository**.

- Nom conseillé : `BlackClover` (ou `blackclover`).
- Visibilité : public ou privée selon votre choix. Les rulesets de protection de branche sont disponibles gratuitement sur les dépôts publics.
- **Ne cochez pas** « Add a README », « Add .gitignore » ni « Choose a license » : ces fichiers existent déjà.
- Créez le dépôt vide.

## 2. Envoyer le dépôt local

Remplacez `<OWNER>` par votre compte ou votre organisation GitHub :

```bash
git remote add origin https://github.com/<OWNER>/BlackClover.git
git push -u origin main
```

Vérifiez ensuite que le workflow **CI** démarre dans l'onglet **Actions**.

## 3. Vérifier CODEOWNERS

`.github/CODEOWNERS` contient `* @matdu06` (d'après la configuration Git locale). Si votre compte ou votre équipe GitHub est différent, modifiez ce fichier et poussez le changement :

```bash
git switch main
git pull --ff-only
# modifier .github/CODEOWNERS
git add .github/CODEOWNERS
git commit -m "chore(github): met à jour le propriétaire CODEOWNERS"
git push
```

## 4. Créer les labels

Les modèles d'issue et le workflow utilisent les labels suivants. Le plus simple est de les créer avec GitHub CLI (`gh auth login` nécessaire), sinon via **Issues → Labels** sur GitHub.

```bash
gh label create "type:feature" --color "1d76db" --description "Nouvelle fonctionnalité" --force
gh label create "type:bug" --color "d73a4a" --description "Correction de bug" --force
gh label create "type:docs" --color "0075ca" --description "Documentation" --force
gh label create "type:chore" --color "cfd3d7" --description "Maintenance et outillage" --force

gh label create "area:integration" --color "000000" --description "Socle, build, CI, docs, fichiers réservés" --force
gh label create "area:grimoire" --color "6f42c1" --description "Module Grimoire" --force
gh label create "area:magic" --color "0e8a16" --description "Module Magie" --force
gh label create "area:antimagie" --color "b60205" --description "Module Anti-magie" --force
gh label create "area:monde" --color "006b75" --description "Module Monde et escouades" --force
gh label create "area:client" --color "fbca04" --description "Client, rendu et interface" --force

gh label create "status:ready" --color "c2e0c6" --description "Prête à être prise" --force
gh label create "status:in-progress" --color "fbca04" --description "Prise par un agent" --force
gh label create "status:blocked" --color "b60201" --description "Bloquée" --force
```

## 5. Protéger `main`

Dans **Settings → Rules → Rulesets → New ruleset → New branch ruleset** (ou l'équivalent dans **Branches** selon votre offre) :

- **Nom** : `Protéger main`
- **Enforcement** : `Active`
- **Target branches** : ajouter la branche par défaut `main`
- Activer :
  - **Restrict deletions** (interdire la suppression de `main`)
  - **Block force pushes** (interdire les poussées forcées sur `main`)
  - **Require a pull request before merging** (aucun push direct sur `main`)
  - **Require status checks to pass** : ajouter `build` et `pr-linked-issue` (ils apparaissent après le premier lancement de la CI sur une PR)
  - **Require branches to be up to date before merging** : recommandé avec plusieurs agents pour éviter les merges sur une base ancienne
  - **Require conversation resolution before merging** : recommandé
- **Approvals** : choisissez `1` si un autre compte GitHub peut relire (humain ou agent avec son propre compte). Si tous les agents partagent un seul compte GitHub, laissez `0` approbation obligatoire : GitHub interdit d'approuver sa propre PR. Dans ce cas, la revue se fait dans le fil de la PR par l'agent d'intégration, et `main` reste protégé par la PR obligatoire et les checks CI.
- **Require review from Code Owners** : optionnel, à activer seulement si le compte dans `.github/CODEOWNERS` est correct.

> Sans checks disponibles au moment de la configuration, créez d'abord une PR de test ou faites tourner la CI, puis revenez ajouter `build` et `pr-linked-issue`.

## 6. Vérifier le fonctionnement

1. Ouvrir une issue avec le formulaire « Tâche de développement ». Le label `status:ready` doit être appliqué (sinon le créer d'abord, étape 4).
2. Depuis le checkout principal, créer un worktree de test :

   ```bash
   ./scripts/new-agent-worktree.sh test 1 verification-workflow
   cd .worktrees/test-1-verification-workflow
   ```

3. Faire une petite modification, commiter, pousser la branche et ouvrir une PR avec `Closes #1`.
4. Vérifier que `build` et `pr-linked-issue` passent, puis merger en **Squash and merge**.
5. Nettoyer le worktree de test :

   ```bash
   cd ../..
   git worktree remove .worktrees/test-1-verification-workflow
   git branch -D agent/test/1-verification-workflow
   ```

## Dépannage

- **Le daemon Gradle ne trouve pas Java 25** : vérifiez l'accès à `api.foojay.io` et à `github.com`, ou installez un JDK 25 et définissez `JAVA_HOME` dessus. Le fichier `gradle/gradle-daemon-jvm.properties` est versionné et ne doit pas être supprimé.
- **`gh` n'est pas installé** : créez les labels à la main dans l'interface GitHub ; le workflow CI n'a pas besoin de `gh`.
- **Le check `pr-linked-issue` échoue** : ajoutez `Closes #<numéro>` dans la description de la PR (pas seulement dans le titre), puis laissez le workflow se relancer (il écoute aussi l'événement `edited`).
- **Un agent a poussé sur `main` par erreur** : ne forcez pas. Prévenez l'Intégration pour revert ou corriger via une PR.

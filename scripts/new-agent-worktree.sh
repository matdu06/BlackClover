#!/usr/bin/env bash
# Crée une branche et un worktree isolés pour un agent.
# Usage : ./scripts/new-agent-worktree.sh <agent> <numéro-issue> [slug]

set -euo pipefail

usage() {
    echo "Usage : $0 <agent> <numéro-issue> [slug]"
    echo "Exemple : $0 grimoire 12 rarity-grimoire"
}

if [ "$#" -lt 2 ] || [ "$#" -gt 3 ]; then
    usage
    exit 1
fi

sanitize() {
    printf '%s' "$1" \
        | tr '[:upper:]' '[:lower:]' \
        | sed -E 's/[^a-z0-9-]+/-/g; s/^-+//; s/-+$//'
}

agent="$(sanitize "$1")"
issue="$2"
slug="$(sanitize "${3:-task}")"

case "$issue" in
    ''|*[!0-9]*)
        echo "Erreur : le numéro d'issue doit être un nombre." >&2
        exit 1
        ;;
esac

if [ -z "$agent" ]; then
    echo "Erreur : nom d'agent invalide (lettres, chiffres et tirets attendus)." >&2
    exit 1
fi

if [ -z "$slug" ]; then
    slug="task"
fi

if ! common_dir="$(git rev-parse --git-common-dir 2>/dev/null)"; then
    echo "Erreur : ce script doit être lancé depuis un dépôt Git." >&2
    exit 1
fi
common_dir="$(cd "$common_dir" && pwd)"
repo_root="$(dirname "$common_dir")"

if git remote get-url origin >/dev/null 2>&1; then
    git fetch origin
    if git show-ref --verify --quiet refs/remotes/origin/main; then
        base_ref="origin/main"
    else
        echo "Erreur : impossible de trouver origin/main après git fetch." >&2
        exit 1
    fi
else
    base_ref="main"
fi

if ! git rev-parse --verify --quiet "${base_ref}^{commit}" >/dev/null; then
    echo "Erreur : la branche de base $base_ref est introuvable." >&2
    exit 1
fi

branch="agent/${agent}/${issue}-${slug}"
worktree="${repo_root}/.worktrees/${agent}-${issue}-${slug}"

if git show-ref --verify --quiet "refs/heads/${branch}"; then
    echo "Erreur : la branche $branch existe déjà." >&2
    exit 1
fi

if git show-ref --verify --quiet "refs/remotes/origin/${branch}"; then
    echo "Erreur : la branche distante origin/$branch existe déjà." >&2
    exit 1
fi

if [ -e "$worktree" ]; then
    echo "Erreur : le dossier $worktree existe déjà." >&2
    exit 1
fi

mkdir -p "${repo_root}/.worktrees"
git branch --no-track "$branch" "$base_ref"
git worktree add "$worktree" "$branch"

echo
echo "Worktree créé : $worktree"
echo "Branche       : $branch (depuis $base_ref)"
echo "Travaillez dans : cd \"$worktree\""

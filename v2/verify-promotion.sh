#!/usr/bin/env bash
set -euo pipefail
mode=${1:?check or advance}
branch=${2:?branch}
base=${3:?expected head}
target=${4:?target}
[[ "$branch" == main || "$branch" =~ ^qa-ref-[0-9]+-[0-9]+$ ]]
[[ "$base" =~ ^[0-9a-f]{40}$ && "$target" =~ ^[0-9a-f]{40}$ ]]
ref="repos/${GITHUB_REPOSITORY:?}/git"
head_sha(){ gh api "$ref/ref/heads/$branch" --jq .object.sha; }
current=$(head_sha)
if [[ "$current" == "$target" && "$mode" == advance ]]; then exit 0; fi
[[ "$current" == "$base" ]] || { echo "::error::Branch moved. Revalidate before publishing."; exit 1; }
git merge-base --is-ancestor "$base" "$target" || { echo "::error::Not a fast-forward"; exit 1; }
git diff --quiet "$base" "$target" -- .github/workflows || {
  echo "::error::Land workflow changes on main separately before releasing. Rebase the candidate on the updated main."
  exit 1
}
if [[ "$mode" == check ]]; then exit 0; fi
[[ "$mode" == advance ]]
if ! gh api -X PATCH "$ref/refs/heads/$branch" -f sha="$target" -F force=false >/dev/null; then
  echo "::error::Update refused. Check branch rules and Actions token permissions. Verify the public tag before retrying."
  exit 1
fi
[[ "$(head_sha)" == "$target" ]]

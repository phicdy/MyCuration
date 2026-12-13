#!/usr/bin/env bash
# Compares the screenshots generated for the PR with the ones generated for its
# base commit, pushes the new and changed PNGs to the orphan "screenshots"
# branch, and writes a markdown comment body that embeds them via
# raw.githubusercontent.com. Unchanged screenshots are not shown.
#
# Required env:
#   SRC_DIR       directory that contains the PNGs generated for the PR
#   BASE_DIR      directory that contains the PNGs generated for the base commit
#                 (may be missing or empty when the base could not be generated)
#   PR_NUMBER     pull request number
#   RUN_ID        workflow run id (makes the destination unique per run)
#   HEAD_SHA      head commit sha of the pull request
#   BASE_SHA      base commit sha of the pull request
#   REPOSITORY    owner/repo
#   GITHUB_TOKEN  token with contents: write
#   RUN_URL       URL of the workflow run
#   BODY_FILE     path to write the comment body to
set -euo pipefail

BRANCH=screenshots
SHORT_SHA=${HEAD_SHA:0:7}
SHORT_BASE_SHA=${BASE_SHA:0:7}
DEST="pr-${PR_NUMBER}/${RUN_ID}"
WORK_DIR=$(mktemp -d)

list_pngs() {
  if [ -d "$1" ]; then
    (cd "$1" && find . -type f -name '*.png' | sed 's|^\./||' | LC_ALL=C sort)
  fi
}

mapfile -t HEAD_PNGS < <(list_pngs "$SRC_DIR")
mapfile -t BASE_PNGS < <(list_pngs "$BASE_DIR")
base_available=$([ "${#BASE_PNGS[@]}" -gt 0 ] && echo true || echo false)

# --- Classify the screenshots ------------------------------------------------
# The file names are derived from the preview, so the same preview has the same
# path on both sides.
declare -A STATUS
SHOWN=()
for png in "${HEAD_PNGS[@]}"; do
  if [ ! -f "$BASE_DIR/$png" ]; then
    STATUS[$png]=new
    SHOWN+=("$png")
  elif ! cmp -s "$SRC_DIR/$png" "$BASE_DIR/$png"; then
    STATUS[$png]=changed
    SHOWN+=("$png")
  fi
done
REMOVED=()
for png in "${BASE_PNGS[@]}"; do
  if [ ! -f "$SRC_DIR/$png" ]; then REMOVED+=("$png"); fi
done

# --- Push to the screenshots branch in a separate, sparse clone -------------
if [ "${#SHOWN[@]}" -gt 0 ]; then
  git -C "$WORK_DIR" init -q
  git -C "$WORK_DIR" remote add origin "https://x-access-token:${GITHUB_TOKEN}@github.com/${REPOSITORY}.git"
  git -C "$WORK_DIR" config user.name 'github-actions[bot]'
  git -C "$WORK_DIR" config user.email '41898283+github-actions[bot]@users.noreply.github.com'
  git -C "$WORK_DIR" sparse-checkout set --no-cone "/${DEST}/"

  pushed=false
  for attempt in 1 2 3 4 5; do
    if git -C "$WORK_DIR" fetch -q --depth=1 --filter=blob:none origin "$BRANCH" 2>/dev/null; then
      git -C "$WORK_DIR" checkout -q -B "$BRANCH" FETCH_HEAD
    else
      echo "Branch $BRANCH does not exist yet; creating an orphan branch"
      git -C "$WORK_DIR" checkout -q --orphan "orphan-${attempt}"
    fi
    mkdir -p "$WORK_DIR/$DEST/head" "$WORK_DIR/$DEST/base"
    for png in "${SHOWN[@]}"; do
      (cd "$SRC_DIR" && cp --parents "$png" "$WORK_DIR/$DEST/head/")
      if [ "${STATUS[$png]}" = changed ]; then
        (cd "$BASE_DIR" && cp --parents "$png" "$WORK_DIR/$DEST/base/")
      fi
    done
    git -C "$WORK_DIR" add --sparse "$DEST"
    git -C "$WORK_DIR" commit -q -m "Add screenshots for PR #${PR_NUMBER} (${SHORT_SHA}, run ${RUN_ID})"
    if git -C "$WORK_DIR" push -q origin "HEAD:refs/heads/$BRANCH"; then
      pushed=true
      break
    fi
    echo "Push rejected (attempt $attempt); retrying on top of the latest $BRANCH"
    sleep $((attempt * 2))
  done
  if [ "$pushed" != true ]; then
    echo "Failed to push screenshots after retries" >&2
    exit 1
  fi
fi

# --- Build the comment body ---------------------------------------------------
RAW_BASE="https://raw.githubusercontent.com/${REPOSITORY}/${BRANCH}/${DEST}"
img() { printf '<img src="%s/%s/%s" width="300">' "$RAW_BASE" "$1" "${2// /%20}"; }

# File names look like <Preview>_<Variant>_<hash>_<index>.png, e.g.
# ArticleRowComposePreview_Dark_1a2b3c_0.png. Group the variants of the same
# preview under "<test class>/<Preview>".
group_key() {
  local name
  name=$(basename "$1")
  if [[ "$name" =~ ^(.+)_(Light|Dark)_.*\.png$ ]]; then
    echo "$(basename "$(dirname "$1")")/${BASH_REMATCH[1]}"
  else
    echo "$(basename "$(dirname "$1")")/${name%.png}"
  fi
}

variant_name() {
  local name
  name=$(basename "$1")
  if [[ "$name" =~ ^.+_(Light|Dark)_.*\.png$ ]]; then echo "${BASH_REMATCH[1]}"; else echo "-"; fi
}

{
  echo '<!-- screenshot-comment -->'
  echo '## 📸 Screenshots'
  echo
  echo "Head: \`${SHORT_SHA}\` · Base: \`${SHORT_BASE_SHA}\` · [Workflow run](${RUN_URL}) · The zip artifact \`screenshots-feature_article_list\` on that run contains all screenshots and the HTML report."
  echo
  if [ "$base_available" != true ]; then
    echo '> [!NOTE]'
    echo '> Screenshots of the base commit could not be generated, so every screenshot is shown as new.'
    echo
  fi
  if [ "${#SHOWN[@]}" -eq 0 ] && [ "${#REMOVED[@]}" -eq 0 ]; then
    echo "No visual changes in ${#HEAD_PNGS[@]} screenshot(s)."
  else
    echo "${#SHOWN[@]} new or changed and ${#REMOVED[@]} removed out of ${#HEAD_PNGS[@]} screenshot(s). Unchanged ones are not shown."
    echo
    previous_key=
    for png in "${SHOWN[@]}"; do
      key=$(group_key "$png")
      if [ "$key" != "$previous_key" ]; then
        echo
        echo "### \`${key}\`"
        echo
        echo '| Variant | Before | After |'
        echo '| --- | --- | --- |'
        previous_key=$key
      fi
      if [ "${STATUS[$png]}" = changed ]; then
        before=$(img base "$png")
      else
        before='🆕 New'
      fi
      echo "| $(variant_name "$png") | ${before} | $(img head "$png") |"
    done
    if [ "${#REMOVED[@]}" -gt 0 ]; then
      echo
      echo '### Removed'
      echo
      for png in "${REMOVED[@]}"; do echo "- \`${png}\`"; done
    fi
  fi
} > "$BODY_FILE"

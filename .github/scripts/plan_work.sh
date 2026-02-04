#!/usr/bin/env bash
set -euo pipefail

# Resolve repository root directory (two levels up from this script)
REPO_ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/../.." && pwd)"
cd "$REPO_ROOT"

echo "Repository root: ${REPO_ROOT}"

# Verify that spec directory and SPEC.md exist (same logic as in plan.yml)
if [ ! -d spec ]; then
  echo "::error::spec directory missing"
  exit 1
fi

if [ ! -f spec/SPEC.md ]; then
  echo "::warning::spec/SPEC.md not found; listing files for diagnostics"
  find spec -maxdepth 2 -type f -print
fi

# Ensure that required labels exist in GitHub (frontend, backend)
echo "Ensuring labels \`frontend\` and \`backend\` exist..."
gh label create frontend --description "Frontend development tasks" --color "1D76DB" 2>/dev/null || true
gh label create backend  --description "Backend development tasks"  --color "0E8A16" 2>/dev/null || true

# Ensure directory for generated issue markdown files exists
mkdir -p issues

# Build Copilot planning prompt, similar to plan.yml
PROMPT="Read all files under ./spec starting from ./spec/SPEC.md for current repository.
Break the required work into small, developer-friendly chunks.
For each chunk produce ONE markdown file inside ./issues named issue_<n>.md (starting at 1, continuous numbering).
FILE FORMAT:
labels: comma-separated labels from set {frontend,backend}
title: <concise issue title without quotes>
body:
<rich markdown body, may contain headings, bullet lists, blank lines>

Body MUST include:
- Description paragraph.
- '## Acceptance Criteria' heading with bullet list (- item).
- '## References' heading with bullet list (- item) of references to relevant specification sections in the spec directory which are realized within this issue.

Rules:
- Do NOT output anything else outside the issue_*.md files.
- Ensure every SPEC requirement (including responsiveness) is covered by at least one issue.
- Maintain ordering so dependencies have lower numbers.

Print files while creating them for logging."

# Log prompt for debugging and reproducibility
echo "--- PROMPT START ---"
printf '%s\n' "$PROMPT"
echo
echo "--- PROMPT END ---"

# Show which auth-related environment variables are present (masked)
echo "Auth-related environment variables:"
for key in COPILOT_GITHUB_TOKEN GH_TOKEN GITHUB_TOKEN; do
  if [ -n "${!key-}" ]; then
    echo "$key=***"
  fi
done

# Verify GitHub CLI authentication (same idea as gh api user | head in plan.yml)
echo "Verifying GitHub CLI auth..."
if ! gh api user | head; then
  echo "Warning: \`gh api user\` failed (continuing anyway)" >&2
fi

# Run Copilot CLI with live output in this terminal
echo "Running Copilot planner..."
set -x
copilot \
  -p "${PROMPT}" \
  --allow-all-tools \
  --deny-tool 'shell(rm)' \
  --deny-tool 'shell(sudo)' \
  --model "claude-sonnet-4.5"
set +x

# Check if any issue_*.md files were generated and print a short preview
COUNT=$(ls issues/issue_*.md 2>/dev/null | wc -l | tr -d ' ')
if [ "${COUNT}" -eq 0 ]; then
  echo "::error::No issue_*.md files generated"
  ls -al issues
  exit 1
fi

echo "Generated ${COUNT} issue files."
echo "==== Issue files preview ===="
for f in $(ls issues/issue_*.md | sort -V); do
  echo "--- ${f} ---"
  sed -n '1,40p' "${f}"
  echo
done

echo "Planning finished. Review and modify content in the '/issues' directory. If you are ready run \`./.github/scripts/create_github_issues.sh\` to create Github issues."

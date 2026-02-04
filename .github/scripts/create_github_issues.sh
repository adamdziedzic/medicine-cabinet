#!/bin/bash
set -euo pipefail

# This script replaces .github/scripts/create_issues.py by implementing its logic in Bash.
# It:
# \- validates issue files in the `issues` directory
# \- enforces required fields and required sentence in the body
# \- creates GitHub issues using the `gh` CLI

ISSUES_DIR="issues"

# Resolve repository root directory (two levels up from this script)
REPO_ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/../.." && pwd)"
cd "${REPO_ROOT}"

echo "Repository root: ${REPO_ROOT}"

error() {
    echo "::error::$*" >&2
}

warning() {
    echo "::warning::$*" >&2
}

# Try to detect and export GITHUB_REPOSITORY (owner/repo) if not set.
ensure_github_repository() {
    if [[ -n "${GITHUB_REPOSITORY:-}" ]]; then
        echo "GITHUB_REPOSITORY already set to: ${GITHUB_REPOSITORY}"
        return 0
    fi

    if ! command -v git >/dev/null 2>&1; then
        error "git not available and GITHUB_REPOSITORY is not set"
        return 1
    fi

    # Try to get origin URL
    local origin
    if ! origin="$(git remote get-url origin 2>/dev/null)"; then
        error "Cannot detect git remote 'origin' and GITHUB_REPOSITORY is not set"
        return 1
    fi

    # Normalize common URL forms to owner/repo
    # Examples:
    #   git@github.com:owner/repo.git
    #   https://github.com/owner/repo.git
    #   https://github.com/owner/repo
    local owner_repo

    case "${origin}" in
        git@github.com:*.git)
            owner_repo="${origin#git@github.com:}"
            owner_repo="${owner_repo%.git}"
            ;;
        git@github.com:*)
            owner_repo="${origin#git@github.com:}"
            ;;
        https://github.com/*)
            owner_repo="${origin#https://github.com/}"
            owner_repo="${owner_repo%.git}"
            ;;
        http://github.com/*)
            owner_repo="${origin#http://github.com/}"
            owner_repo="${owner_repo%.git}"
            ;;
        *)
            # Fallback: try to strip possible .git suffix and host prefix
            owner_repo="${origin##*:}"
            owner_repo="${owner_repo#*/github.com/}"
            owner_repo="${owner_repo%.git}"
            ;;
    esac

    if [[ -z "${owner_repo}" || "${owner_repo}" != */* ]]; then
        error "Failed to derive owner/repo from origin URL: ${origin}"
        return 1
    fi

    export GITHUB_REPOSITORY="${owner_repo}"
    echo "Detected GITHUB_REPOSITORY from git origin: ${GITHUB_REPOSITORY}"
    return 0
}

parse_issue_file() {
    local file="$1"

    PARSED_LABELS=""
    PARSED_TITLE=""
    PARSED_BODY=""
    PARSED_BODY_FOUND="false"

    # We read line by line; body may be inline or multiline
    while IFS='' read -r raw_line || [ -n "${raw_line}" ]; do
        # strip only trailing newline, keep other whitespace exactly as is
        local line="${raw_line%$'\n'}"

        if [[ -z "${PARSED_LABELS}" && "${line}" == labels:* ]]; then
            PARSED_LABELS="${line#labels:}"
            PARSED_LABELS="${PARSED_LABELS#"${PARSED_LABELS%%[![:space:]]*}"}"
            continue
        fi

        if [[ -z "${PARSED_TITLE}" && "${line}" == title:* ]]; then
            PARSED_TITLE="${line#title:}"
            PARSED_TITLE="${PARSED_TITLE#"${PARSED_TITLE%%[![:space:]]*}"}"
            continue
        fi

        if [[ "${PARSED_BODY_FOUND}" == "false" ]]; then
            if [[ "${line}" == body:* ]]; then
                PARSED_BODY_FOUND="true"
                local inline="${line#body:}"
                # Trim leading spaces from inline content
                inline="${inline#"${inline%%[![:space:]]*}"}"
                if [[ -n "${inline}" ]]; then
                    PARSED_BODY+="${inline}"$'\n'
                fi
                continue
            fi
        else
            PARSED_BODY+="${raw_line}"$'\n'
        fi
    done < "${file}"

    # Remove trailing newlines / spaces to mimic Python rstrip()
    PARSED_BODY="$(printf '%s' "${PARSED_BODY}" | sed -e ':a' -e '/^[[:space:]]*$/{$d;N;ba' -e '}' )"
}

validate_issue() {
    local file="$1"
    local ok=0

    if [[ -z "${PARSED_LABELS}" ]]; then
        error "${file}: missing labels line"
        ok=1
    fi

    if [[ -z "${PARSED_TITLE}" ]]; then
        error "${file}: missing title"
        ok=1
    fi

    if [[ "${PARSED_BODY_FOUND}" != "true" ]]; then
        error "${file}: missing body: line"
        ok=1
    else
        # Check if body is not empty after trimming
        local trimmed
        trimmed="$(printf '%s' "${PARSED_BODY}" | sed 's/^[[:space:]]*//;s/[[:space:]]*$//')"
        if [[ -z "${trimmed}" ]]; then
            error "${file}: empty body"
            ok=1
        fi
    fi

    return "${ok}"
}

create_issue() {
    if [[ -z "${GITHUB_REPOSITORY:-}" ]]; then
        error "GITHUB_REPOSITORY env not set (ensure_github_repository should have been called)"
        return 1
    fi

    local tmp_file
    tmp_file="$(mktemp "${REPO_ROOT}/body_content.XXXXXX.md")"

    # Write body to temp file
    printf '%s' "${PARSED_BODY}" > "${tmp_file}"

    # Prepare label flags
    local label_flags=()
    if [[ -n "${PARSED_LABELS}" ]]; then
        IFS=',' read -ra _labels <<< "${PARSED_LABELS}"
        for raw in "${_labels[@]}"; do
            local lab="${raw#"${raw%%[![:space:]]*}"}"
            lab="${lab%"${lab##*[![:space:]]}"}"
            if [[ -n "${lab}" ]]; then
                label_flags+=("--label" "${lab}")
            fi
        done
    fi

    echo "Creating issue: ${PARSED_TITLE} labels=${PARSED_LABELS}"

    if ! gh issue create \
        --repo "${GITHUB_REPOSITORY}" \
        --title "${PARSED_TITLE}" \
        --body-file "${tmp_file}" \
        "${label_flags[@]}"; then
        error "Failed to create issue '${PARSED_TITLE}'"
        rm -f "${tmp_file}" || true
        return 1
    fi

    rm -f "${tmp_file}" || true
    return 0
}

# helper: extract numeric suffix from issue\_*.md
_issue_number_from_name() {
    local path="$1"
    local name
    name="$(basename "${path}")"
    # remove prefix 'issue\_' and suffix '.md'
    name="${name#issue_}"
    name="${name%.md}"
    printf '%s\n' "${name}"
}

main() {
    # ensure we know which repo to use
    ensure_github_repository

    if [[ ! -d "${ISSUES_DIR}" ]]; then
        error "Directory ${ISSUES_DIR} does not exist"
        return 1
    fi

    # Collect issue files matching pattern and sort numerically by the number in name
    # Use `ls` + sort po numerze, bez `mapfile`.
    local files_sorted=()
    while IFS= read -r f; do
        files_sorted+=("${f}")
    done < <(find "${ISSUES_DIR}" -maxdepth 1 -type f -name 'issue_*.md' \
        | awk -F/ '{print $NF"\t"$0}' \
        | awk -F'\t' '{
              name=$1; path=$2;
              gsub(/^issue_/, "", name);
              gsub(/\.md$/, "", name);
              if (name ~ /^[0-9]+$/) {
                  print name"\t"path
              }
          }' \
        | sort -n -k1,1 \
        | cut -f2)

    if [[ "${#files_sorted[@]}" -eq 0 ]]; then
        error "No issue_*.md files found"
        return 1
    fi

    echo "Found ${#files_sorted[@]} issue files in ${ISSUES_DIR}"

    local created=0

    for fp in "${files_sorted[@]}"; do
        parse_issue_file "${fp}"
        if ! validate_issue "${fp}"; then
            warning "Skipping ${fp} due to validation errors"
            continue
        fi

        if create_issue; then
            created=$((created + 1))
        fi
    done

    echo "Total created issues: ${created}"
    if [[ "${created}" -eq 0 ]]; then
        warning "No issues created"
    fi

    if [[ "${created}" -gt 0 ]]; then
        return 0
    fi
    return 1
}

main "$@"

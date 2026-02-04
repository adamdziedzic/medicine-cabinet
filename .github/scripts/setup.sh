#!/bin/bash

# Copies repository agents to ~/.copilot/agents/ for global Copilot CLI access.

set -e

REPO_ROOT=$(git rev-parse --show-toplevel)
AGENTS_SOURCE_DIR="$REPO_ROOT/.github/agents"
CONFIG_DIR="$HOME/.copilot"
AGENTS_TARGET_DIR="$CONFIG_DIR/agents"

if [ ! -d "$AGENTS_SOURCE_DIR" ]; then
  echo -e "\033[0;31mError: Agents directory not found at $AGENTS_SOURCE_DIR\033[0m"
  exit 1
fi

mkdir -p "$AGENTS_TARGET_DIR"

echo "Copying Copilot agents to global configuration..."

AGENT_COUNT=$(find "$AGENTS_SOURCE_DIR" -name "*.agent.md" | wc -l | tr -d ' ')

if [ "$AGENT_COUNT" -eq 0 ]; then
  echo -e "\033[0;33mNo agent files found in $AGENTS_SOURCE_DIR\033[0m"
  exit 1
fi

for agent_file in "$AGENTS_SOURCE_DIR"/*.agent.md; do
  if [ -f "$agent_file" ]; then
    agent_name=$(basename "$agent_file")
    target_file="$AGENTS_TARGET_DIR/$agent_name"
    
    if [ -f "$target_file" ]; then
      echo "  Updating: $agent_name"
    else
      echo "  Installing: $agent_name"
    fi
    
    cp "$agent_file" "$target_file"
  fi
done

echo ""
echo -e "\033[0;32mCopilot agents installed successfully!\033[0m"
echo ""
echo "Installed agents:"
for agent_file in "$AGENTS_TARGET_DIR"/*.agent.md; do
  if [ -f "$agent_file" ]; then
    agent_name=$(basename "$agent_file" .agent.md)
    echo "  - $agent_name"
  fi
done
echo ""
echo "You can now use these agents with the 'copilot' CLI."
echo "See scripts/run-*.sh for usage examples."

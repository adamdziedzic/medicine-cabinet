#!/bin/bash
set -e

copilot --agent database-expert --allow-tool 'database-expert-github-gateway' "$@"

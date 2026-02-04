#!/bin/bash
set -e

copilot --agent developer-expert --allow-tool 'developer-expert-github-gateway' "$@"

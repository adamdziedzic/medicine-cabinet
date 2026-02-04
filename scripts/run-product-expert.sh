#!/bin/bash
set -e

copilot --agent product-expert --allow-tool 'product-expert-github-gateway' "$@"

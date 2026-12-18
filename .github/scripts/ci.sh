#!/usr/bin/env bash
#
# Esquire pacman -- CI build + test.
# Called by .github/workflows/ci.yml from the pacman folder. The framework comes from GitHub Packages.
# Also runnable locally (needs JDK 24 and Maven).
#
set -euo pipefail

echo "--- mvn clean verify (pacman's modules; esquire-parent and esquire-common from GitHub Packages)"
mvn -B -ntp clean verify

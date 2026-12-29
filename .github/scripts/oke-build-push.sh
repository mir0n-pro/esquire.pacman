#!/usr/bin/env bash
# ===========================================================================
# Esquire pacman -- build + push the SUPER-COMPACT app images to GHCR for OKE.
#
# SEVEN images, OKE runs super-compact and nothing else:
#   mesnie, gateward                  the domain on top of the services2 image esquire.<svc>-mock
#   pacman, paacman, pacpack, blinky-postern   the domain services, built here
#   backend                           the BFF with the SPA, built from explorer2
# postgres, keycloak and activemq are not built here: services2 publishes them, and deploy-oke.sh takes
# them at esquire.version.
#
# Mirrors k8s-oci-compact/ghcr-push.bat, but for a GitHub-HOSTED Linux runner. MULTI-ARCH
# (linux/amd64,linux/arm64): OKE runs on Ampere A1.Flex (arm64) nodes; amd64 is kept so the same tags pull
# on an x86 box too.
#
# Pre (done by the workflow before calling this):
#   - QEMU + docker buildx set up, `docker login ghcr.io` done
#   - Maven can read the Esquire, Armoury and Herald jars from GitHub Packages
#   - the repos checked out as SIBLINGS in the runner workspace:
#       <ws>/pacman     (this repo)
#       <ws>/explorer2  (the backend / BFF image)
#
# Env:
#   IMAGE_TAG   the stamp to push, e.g. v2.0.6-2612.2718  (computed by the workflow)
#   OWNER       GHCR owner / namespace (default: mir0n-pro)
# ===========================================================================
set -euo pipefail

IMAGE_TAG="${IMAGE_TAG:?IMAGE_TAG not set}"
OWNER="${OWNER:-mir0n-pro}"
REG="ghcr.io/${OWNER}"
PLATFORMS="linux/amd64,linux/arm64"

HERE="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PACMAN="$(cd "${HERE}/../.." && pwd)"       # <ws>/pacman
WS="$(cd "${PACMAN}/.." && pwd)"            # <ws> (pacman + explorer2 siblings)

# The Esquire version pacman is built on: esquire.version in its pom.
ESQVER="v$(sed -n 's:.*<esquire.version>\(.*\)</esquire.version>.*:\1:p' "${PACMAN}/pom.xml" | head -1)"
if [ "${ESQVER}" = "v" ]; then
  echo "ERROR: could not read esquire.version from ${PACMAN}/pom.xml" >&2
  exit 1
fi

echo "=== pacman=${PACMAN}  tag=${IMAGE_TAG}  on Esquire ${ESQVER} ==="

# --- What services2 has to publish first. Checked before the build; the digests say which publish was used. ---
for image in esquire.mesnie-mock esquire.gateward-mock esquire-postgres esquire-keycloak esquire-activemq; do
  if ! digest="$(docker buildx imagetools inspect "${REG}/${image}:${ESQVER}" --format '{{.Manifest.Digest}}')"; then
    echo "ERROR: ${REG}/${image}:${ESQVER} is not on GHCR -- services2 publishes it (its release tag, or ghcr-publish.bat)" >&2
    exit 1
  fi
  echo "    ${image}:${ESQVER}  ${digest}"
done

# --- Java build: every jar the Dockerfiles COPY. The tests ran in CI, on the PR. ---
echo "=== mvn package -DskipTests ==="
mvn -B -ntp -f "${PACMAN}/pom.xml" clean package -DskipTests -pl pacMan.lib,pacMan,paacMan,pacPack,blinkyPostern -am

bx() {  # image  context  dockerfile  [buildx args...]
  local image="$1" context="$2" dockerfile="$3"; shift 3
  echo "--- buildx push ${REG}/${image}:${IMAGE_TAG}  (${PLATFORMS})"
  docker buildx build --platform "${PLATFORMS}" \
    -t "${REG}/${image}:${IMAGE_TAG}" --push "$@" \
    -f "${dockerfile}" "${context}"
}

native() {  # service
  bx "esquire.$1" "${PACMAN}/pacMan.lib" "${PACMAN}/pacMan.lib/Dockerfile.domain" \
    --build-arg BASE_IMAGE="${REG}/esquire.$1-mock:${ESQVER}"
}

# Mesnie is the one image for enyMan, keySmith and the identity work, gateWard the one for the gate and the
# bizTree cache.
native mesnie
native gateward

bx esquire.pacman         "${PACMAN}/pacMan"        "${PACMAN}/pacMan/Dockerfile"
bx esquire.paacman        "${PACMAN}/paacMan"       "${PACMAN}/paacMan/Dockerfile"
bx esquire.pacpack        "${PACMAN}/pacPack"       "${PACMAN}/pacPack/Dockerfile"
bx esquire.blinky-postern "${PACMAN}/blinkyPostern" "${PACMAN}/blinkyPostern/Dockerfile"

# backend / BFF -- multi-stage; context = explorer2/ so it reaches backend/ + frontend/
bx esquire.backend        "${WS}/explorer2"         "${WS}/explorer2/backend/Dockerfile"

echo "=== pushed 6 images to ${REG} at ${IMAGE_TAG} ==="

#!/bin/sh
# build-manager job runs with working-directory ./manager, so
# `sh scripts/restore-binaries.sh` lands here. Go to repo root and
# run the real restore script.
set -e
cd "$(dirname "$0")/../.."
exec sh scripts/restore-binaries.sh

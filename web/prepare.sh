#!/usr/bin/env bash
# Rebuild the file tree locally. No app install, private data or network required.
set -euo pipefail
cd "$(dirname "$0")"
(cd assets && sha256sum -c SHA256SUMS)
while read -r digest archive; do
  unzip -qo "assets/$archive" -d dist
done < assets/SHA256SUMS
node verify-release.mjs

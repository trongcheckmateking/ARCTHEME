#!/usr/bin/env bash
set -euo pipefail
# The comparison only uses output of already-built releases. Neither tree is modified.
cd "$(dirname "$0")"/../..
export SDK=$(realpath "${SDK:-../tools}")
old=$(realpath "${1:-../arc41}")
for dir in "$old" "$PWD"; do
  test -d "$dir/build/main-classes"
  temp=$(mktemp -d)
  trap 'rm -rf -- "$temp"' EXIT
  cp -R "$dir/tests" "$temp/"
  cp tests/FavoriteSpec.java "$temp/tests/"
  for name in build app dist device-review.tsv; do ln -s "$dir/$name" "$temp/$name"; done
  if [[ "$dir" == "$old" ]]; then export JAVA_TOOL_OPTIONS="-Darc.baseline=true"
  else unset JAVA_TOOL_OPTIONS; fi
  bash "$temp/tests/run.sh" vn.luuly.arcplus.FavoriteSpec
  rm -rf -- "$temp"; trap - EXIT
done

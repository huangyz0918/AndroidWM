#!/usr/bin/env bash
# Sign an existing Maven repository, preserving the exact binaries tested by CI.
set -euo pipefail
: "${SIGNING_KEY:?Set SIGNING_KEY to the full fingerprint of your publishing key}"
cd "$(dirname "$0")/.."
version=$(sed -n 's/^VERSION_NAME=//p' gradle.properties)
[[ $version =~ ^[0-9]+\.[0-9]+\.[0-9]+$ ]]
repo=${1:-build/repo}
mkdir -p build
stage=$(mktemp -d "$PWD/build/central.XXXXXXXX")
trap 'rm -rf "$stage"' EXIT

for module in androidwm androidwm-light; do
    dir="io/github/huangyz0918/$module/$version"
    mkdir -p "$stage/$dir"
    for suffix in .aar .pom .module -sources.jar -javadoc.jar; do
        file="$dir/$module-$version$suffix"
        test -s "$repo/$file"
        cp "$repo/$file" "$stage/$file"
        for algorithm in md5 sha1 sha256 sha512; do
            cp "$repo/$file.$algorithm" "$stage/$file.$algorithm"
        done
        (cd "$stage" && printf '%s  %s\n' "$(cat "$file.sha256")" "$file" | shasum -a 256 --check)
        gpg --local-user "$SIGNING_KEY" --armor --detach-sign "$stage/$file"
        gpg --verify "$stage/$file.asc" "$stage/$file"
    done
done

(cd "$stage" && zip -q -r bundle.zip io)
mv "$stage/bundle.zip" "build/androidwm-$version-central.zip"

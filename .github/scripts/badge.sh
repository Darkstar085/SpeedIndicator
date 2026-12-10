#!/usr/bin/env bash
set -euo pipefail

releases_url="https://api.github.com/repos/Darkstar085/SpeedIndicator/releases"
response_file="$(mktemp)"
trap 'rm -f "$response_file"' EXIT

page=1
total=0

auth_header=()
if [[ -n "${GITHUB_TOKEN:-}" ]]; then
  auth_header=(-H "Authorization: Bearer ${GITHUB_TOKEN}")
fi

while true; do
  curl --fail --silent --show-error \
    -H "Accept: application/vnd.github+json" \
    -H "X-GitHub-Api-Version: 2022-11-28" \
    ${auth_header[@]+"${auth_header[@]}"} \
    "${releases_url}?per_page=100&page=${page}" \
    -o "$response_file"

  jq -e 'type == "array"' "$response_file" >/dev/null
  release_count="$(jq 'length' "$response_file")"
  page_total="$(
    jq '[.[] | .assets[]? | select((.name | ascii_downcase) | endswith(".apk")) | (.download_count // 0)] | add // 0' \
      "$response_file"
  )"

  total=$((total + page_total))
  (( release_count < 100 )) && break
  page=$((page + 1))
done

kotlin_version=$(
  awk '
    /^\[versions\]$/ { in_versions=1; next }
    /^\[/ { in_versions=0 }
    in_versions && $1 == "kotlin" && $2 == "=" {
      gsub(/"/, "", $3)
      print $3
      exit
    }
  ' gradle/libs.versions.toml
)

if [[ ! "$kotlin_version" =~ ^[0-9]+(\.[0-9]+){1,3}([.-][A-Za-z0-9.-]+)?$ ]]; then
  echo "Could not read a valid Kotlin version from gradle/libs.versions.toml" >&2
  exit 1
fi

mkdir -p .github/badges

jq -n --arg version "$kotlin_version" '{
  schemaVersion: 1,
  label: "Kotlin",
  message: $version,
  color: "7F52FF"
}' > .github/badges/kotlin.json

jq -n --arg total "$total" '{
  schemaVersion: 1,
  label: "APK Downloads",
  message: $total,
  color: "00ACC1"
}' > .github/badges/downloads.json

echo "Updated Kotlin version badge: $kotlin_version"
echo "Updated APK-only download count: $total"

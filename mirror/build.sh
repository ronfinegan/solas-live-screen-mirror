#!/usr/bin/env bash
set -euo pipefail
ptv_brand_dir="$(cd "$(dirname "$0")" && pwd)"
ptv_receiver_dir="${PTV_MIRROR_RECEIVER:-$ptv_brand_dir/receiver-source}"
if [[ ! -f "$ptv_receiver_dir/app/build.gradle.kts" ]]; then
  echo "Prepared receiver source not found; set PTV_MIRROR_RECEIVER to the existing receiver directory." >&2
  exit 1
fi
(cd "$ptv_brand_dir" && npm ci --ignore-scripts --no-audit --no-fund && npm run render)
python3 "$ptv_brand_dir/scripts/apply-brand.py" --receiver "$ptv_receiver_dir"
ptv_variant="${PTV_BUILD_VARIANT:-debug}"
case "$ptv_variant" in debug) ptv_task=assembleDebug ;; release) ptv_task=assembleRelease ;; *) echo 'PTV_BUILD_VARIANT must be debug or release' >&2; exit 1 ;; esac
if [[ -n "${PTV_NATIVE_LIBRARIES:-}" ]]; then
  (cd "$ptv_receiver_dir" && ./gradlew ":app:$ptv_task" --console=plain "-PptvNativeLibraries=$PTV_NATIVE_LIBRARIES")
else
  (cd "$ptv_receiver_dir" && ./gradlew ":app:$ptv_task" --console=plain)
fi
mkdir -p "$ptv_brand_dir/../dist"
if [[ "$ptv_variant" == debug ]]; then
  cp "$ptv_receiver_dir/app/build/outputs/apk/debug/app-debug.apk" "$ptv_brand_dir/../dist/Screen-Mirror-debug.apk"
else
  cp "$ptv_receiver_dir/app/build/outputs/apk/release/app-release-unsigned.apk" "$ptv_brand_dir/../dist/Screen-Mirror-release-unsigned.apk"
fi

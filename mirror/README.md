# Screen Mirror — Solas Live presentation

## Appstore release preparation

The current build now defaults to the complete tracked `receiver-source/`
directory. See [SOURCE.md](SOURCE.md) for provenance, pinned native source,
licensing and fresh-machine preparation. Earlier prepared-cache instructions
below describe the previous presentation-only workflow. Release builds preserve
code without shrinking, use the same verified ARM native libraries when the
optional cache path is selected, and require separate private APK signing.

Store descriptions and privacy information are in `../store/`. Generated
screenshots and signed APKs stay ignored; signing keys must remain outside Git.

Screen Mirror 0.8.4 uses the supplied Solas Live gold mark, outlined wordmark and deep-navy palette. The app ID remains `com.ptv.mirror`, so installing it with `adb install -r` upgrades the existing app and retains its settings. Launcher labels, notifications and the default AirPlay receiver name now say **Screen Mirror**. Custom receiver names can still be set separately.

This directory contains a focused presentation update for the existing prepared receiver at `~/.cache/ptv-fire-tv/mirror-source/receiver` (the PTV Mirror 0.8.2 build with Windows + K support). It does not replace the receiver engine or the separate IPTV decoder. `apply-brand.py` checks the package/version before applying, keeps private rollback copies of the manifest, theme, Overview and version file, and accepts an explicit `--receiver` directory.

## Build

Use JDK 17, Android SDK 36 and build tools 35.0.0. Install the pinned renderer with `npm ci`; brand PNGs are rendered from the supplied vector masters. No font downloads are needed: the Solas wordmark is outlined.

```bash
export JAVA_HOME=/opt/homebrew/opt/openjdk@17/libexec/openjdk.jdk/Contents/Home
export ANDROID_HOME="$HOME/Library/Android/sdk"
# Optional UI-only build using the unchanged, previously verified native libraries:
export PTV_NATIVE_LIBRARIES="$HOME/.cache/ptv-fire-tv/native-0.8.1"
./fire-tv/mirror/build.sh
```

Without `PTV_NATIVE_LIBRARIES`, the prepared receiver compiles its native engine and needs NDK 27.0.12077973 plus CMake 3.22.1. A fresh machine first needs the previously prepared receiver source; this branding module deliberately does not fetch or replace it.

Output: `fire-tv/dist/Screen-Mirror-debug.apk`. Rendered artwork lives in `generated/`; generated images, node_modules and APKs are ignored by Git. Brand masters in `branding/assets` are the supplied Solas Live SVG files, preserved unchanged. The active Fire TV icon is a named square bitmap containing the Solas Live wordmark and SCREEN / MIRROR text. Adaptive artwork is also generated, but the explicit bitmap is used for the launcher icon so its text is included. Both the application and main activity point to the new 16:9 TV banner.

## Install on one Fire Stick

Enable ADB Debugging, authorize the development computer, then use the selected Fire Stick's address:

```bash
adb connect FIRE_STICK_IP:5555
adb -s FIRE_STICK_IP:5555 install -r fire-tv/dist/Screen-Mirror-debug.apk
```

Check the launcher tile, app name and navy/gold Overview screen. Mac AirPlay and **Windows · Win + K** keep their existing controls. The latter opens Fire OS's built-in Miracast receiver; actual Windows support depends on that receiver and the PC. A presentation update is not a new streaming-engine validation.

## Checks and boundaries

The build checks SVG rendering, resource/manifest compilation and Kotlin/Java compilation. Verify the APK with Android `apksigner`; for UI-only builds compare all packaged native libraries with the known prior APK. Inspect the installed version and the live app screen on the explicitly selected Fire Stick.

The inherited receiver previously reported 29 upstream lint errors (service superclass call, picture-in-picture API guards and Media3 opt-in annotations). They are not suppressed here. This change does not claim that those existing issues are resolved, nor that Mac/Windows streaming has been retested on every device.


## Branding update verification

Version 0.8.3 compiled and packaged successfully. APK metadata confirms the visible name **Screen Mirror**, version code 16, adaptive Solas icon and both ARM architectures. Signature verification passed. All twelve packaged native libraries compare byte-for-byte equal to the prior 0.8.2 APK. SVG renders were inspected at 512px square and 1280×720; generated resources also passed Android compilation. Streaming engines were not modified or newly endurance-tested by this visual update.

The selected Fire Stick was upgraded in place to version code 16 and the app opened successfully. A device screenshot confirmed the Screen Mirror name, navy/gold controls and existing Windows button. The app reported one connected sender during inspection; that status is not a new verification of video pixels, audio or sustained casting quality. The existing session was not deliberately disconnected.


The SVG renderer is shared with IPTV Decoder 0.2.1. Its `--decoder-res` option supplies generated Android resources to the decoder's Gradle build. See `../decoder/README.md` for the focused styling update and checks. Screen Mirror was explicitly removed and reinstalled on the selected Fire Stick to refresh launcher artwork; existing app-owned files were privately backed up, restored under the new installation identity and verified byte-for-byte. The new Solas icon and Screen Mirror 0.8.3 label were confirmed in Fire TV's native application-details screen. No paired decoder was uninstalled.


## Named icons and Fire TV launcher follow-up

Version 0.8.4 replaces the plain mark with a named square **Solas Live / Screen / Mirror** icon. Both the application and main activity point to that same bitmap; the 16:9 banner remains available. The shared decoder artwork similarly reads **Solas Live / IPTV / Decoder**, and the decoder label is Solas Live IPTV Decoder.

The selected Fire Stick's Apps grid retained the original orange Screen Mirror tile even after a fresh reinstall, while Settings showed the updated icon. Updating APK resources is therefore not sufficient proof that the Apps grid refreshed. A targeted Appstore cache-only clear removed stale images but left placeholders. Both apps were reapplied in place; the protected launcher refused an independent process restart. A normal restart of the explicitly selected Fire Stick is the next pending verification step and has not been performed without user confirmation. Do not clear launcher/Appstore data, change accounts or reset the device for this issue.

The 0.8.4 package compiled and its signature verified. Casting libraries were not modified. The Apps-grid artwork is not yet verified after a restart; do not report the Home-icon issue as resolved based only on package metadata or Settings.


### Apps-grid verification completed

After the user performed a normal restart, the grid initially still showed placeholders. Screen Mirror was privately backed up and removed once more; its old Apps-grid record disappeared asynchronously rather than immediately. Only after that removal was observed was the current 0.8.4 APK installed fresh, with saved files restored under the new installation UID and verified byte-for-byte. The subsequent actual **Your Apps & Channels** screen displayed both named Solas icons: IPTV DECODER and SCREEN MIRROR. No decoder uninstall, factory reset, global data clear, account change or unsupported protected-launcher workaround was used. The decoder remained installed with its data intact. This is observed success on the selected Fire Stick, not a guarantee of how every Fire OS release invalidates artwork.

The earlier pending restart/placeholder notes above are historical; this selected-device launcher check is now complete. Leave the labelled bitmap icon references in place. Do not equate Settings showing a new icon with Home/Apps having refreshed it; verify the grid itself.

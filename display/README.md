# Solas Live Display

A separate native Fire OS signage app inside the existing Solas source repository. It does not change or share the screen-mirroring application's package ID.

**0.1.0 is a Free preview.** Local playback is implemented. Pro purchase, account authorisation and automatic folder sync are not yet enabled. Microsoft/Google provider adapters are preparatory code only. See [product scope and gates](docs/PRODUCT.md) and [Amazon draft](docs/AMAZON-SUBMISSION.md).

## Build
Use JDK 17+ with Android SDK platform 35/build-tools 35.0.0. `./gradlew assembleDebug` builds the preview; `./test.sh` runs dependency-free core tests. `./scripts/build-preview.sh` is a minimal alternative using only official Android build tools. Android credentials/secrets and signing keys must remain outside source control. Optional future client configuration uses `SOLAS_MICROSOFT_CLIENT_ID` and `SOLAS_CLOUD_BASE_URL`; those settings do not enable paid features by themselves.

## Run
Sideload the debug APK on a compatible Fire OS device. Launch **Solas Live Display**, then choose the sample playlist or add your own JPG/PNG/MP4 file. A device file picker may be absent on Fire TV: a manual HTTPS download is available as a fallback. Only direct HTTPS file URLs are accepted; redirects deliberately fail. H.264/AAC MP4 is a sensible test format. No content generation/transcoding is performed.

Remote: Up/Down/Select navigates, Left/Right changes media during playback, Menu/Back returns. Image duration 5–60 seconds; video audio defaults muted. Media remains local; 200 MiB per file, 500 MiB total cache limit. Offline playback needs the app to be opened; automatic boot launch is not claimed.

## Validation
Core tests cover format restrictions, ordering, duration clamps, entitlement expiry and cache deletion planning. Physical Fire TV testing, live cloud accounts and purchases are separate release gates. Build success is not device compatibility certification.

## Source and licence
GPL-3.0 under the root repository licence. Solas branding remains publisher identification. Samples are original silent graphics. The mirroring source and privacy notice stay unchanged.

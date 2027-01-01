# Amazon developer draft: Solas Live Display

Status: package prepared locally; not uploaded. The available cloud browser was refused at Amazon sign-in. A screenshot supplied by Ron confirms that his separate Chrome session has an approved developer account and three unrelated existing apps. Do not report the new app as uploaded without console evidence.

## Initial listing
- Title: Solas Live Display
- Package: ie.solaslive.display
- Version: 0.1.0-preview (1)
- Platform: Android / Fire OS, TV only; exclude Vega OS until separately ported.
- Price: Free for the initial build. Paid Pro integration is not active.
- Category suggestion: Productivity (confirm available TV categories in console).
- Support: info@solaslive.ie
- Website: https://solaslive.ie
- Licence: GPL-3.0, following the source repository. Use a publisher-controlled privacy URL containing display/PRIVACY.md after publication.

## Short description
Simple image and video playlists for your TV, from Solas Live.

## Full description for initial Free release
Turn a compatible Fire TV into a straightforward digital display. Build a local playlist of JPG/PNG images and compatible MP4 videos, choose how long images appear and play your content in a continuous loop. Imported files are stored on the player for offline playback. Give each screen its own name and control the app with your Fire TV remote.

Add content through an available device file picker or a direct HTTPS media-file download. A file picker is not available on every Fire TV model. Video playback depends on the device's supported codecs. This preview does not automatically launch after a reboot.

Microsoft 365 and Google Drive sync are planned for a future paid Pro release and are not active in this version. No purchases are available in this preview.

## Reviewer instructions
Launch the app. Select “Play a sample playlist”; three original, silent sample slides are included. Use Right/Left to advance, Menu/Back to return. Settings provides image duration, screen name and video audio. No account is needed. Explore Pro explains the future feature set without charging or requesting account access.

## Manual console upload
1. Create a new Android app; do not update Screen Mirror or IPTV Decoder.
2. Establish the publisher-controlled production signing identity and build a release APK.
3. Upload the APK, select supported devices, complete all listing and privacy fields.
4. Use physical-device screenshots and confirm content rating from actual application behaviour.
5. Start with draft/internal testing; submit only after the release gates in PRODUCT.md pass.

The built `solas-live-display-0.1.0-preview-debug.apk` is an installable sideload test build, NOT a production-signed store binary. Never publish test keys or secrets.

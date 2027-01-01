# Solas Live Display

## Agreed product direction
- Solas Live brand: navy #0B1424, gold #E0AE2A, white #F4F7FC and the circuit S mark.
- Free: manual local image/video playlists, image duration, offline playback and screen name.
- Pro (paid): Microsoft 365 / OneDrive / SharePoint and Google Drive folder synchronisation.
- One selected folder per screen; different screens can use different folders.
- No dependency on Yodeck. Existing Screen Mirror apps retain their current identities.

## Preview 0.1.0 delivered
Native Android/Fire OS app, `ie.solaslive.display`. Free playback works; the Pro UI accurately says it is in development and cannot take payment or access accounts. Provider listing/download adapters are included as unconnected foundations, not released integrations.

No pricing, renewal terms, per-user/per-screen billing policy, paid SKU, or source-code ownership change has been approved. The current repository licence remains GPL-3.0. Paid distribution does not remove source obligations.

## Release gates
1. Test the APK on a real Fire OS Stick and at least one TV remote; exercise file chooser fallback, media downloads, playback, Back/Home, memory and offline restart. Vega OS devices need a separate port, not this APK.
2. Production signing key must be generated and held by Solas. Preview debug signing is for sideload testing only; do not use it to establish the store release identity.
3. Create a separate Amazon app, Solas Live Display. Leave the existing Screen Mirror/Decoder listings unchanged.
4. Free store release requires actual screenshots, raster icon/banner, content rating, device compatibility confirmation, privacy policy URL and successful Amazon review. Do not list the paid integrations as active in the preview.
5. Pro requires approved commercial terms, Amazon SKU and purchase/restore with Amazon receipt verification, revoke/refund handling, expiry/offline grace policy. Never use a preferences toggle as entitlement.
6. Microsoft: Solas-owned multitenant Entra public-client registration, delegated least-privilege permissions, consent UX, verified publisher work as appropriate, device-code policy testing and refresh-token storage in Android Keystore.
7. Google: Solas-owned Cloud project, Drive API, consent screen, separate-device folder selection and verified authorisation flow. TV device-code flow only permits drive.file / drive.appdata, not arbitrary drive.readonly folder access. Do not promise that device-code alone watches existing collaborative folders. Use a reviewed browser authorisation + secure pairing service; broad Drive scopes may require Google verification/security assessment.
8. Build atomic cache sync: stage all pages/downloads, checksum/size budget, commit manifest only after a successful sync, preserve last-good content on error, remove revoked/deleted content after successful reconciliation, expose sync and sign-in errors.
9. Paid end-to-end testing with real accounts, admin consent, multi-author files, pagination, expired/revoked tokens, subscription lapse and receipts.

## Security boundaries
No passwords, client secrets, receipt-verifier secrets, production signing material, telemetry or automatic cloud connections are included. Network requests use HTTPS; bearer tokens are restricted to provider hosts, and Microsoft preauthenticated download URLs receive no bearer. A playback folder selection is not itself an OAuth permission boundary.

## References checked 2027-01-01
- https://developer.amazon.com/docs/fire-tv/get-started-with-fire-tv
- https://developer.amazon.com/docs/in-app-purchasing/iap-implement-iap
- https://developers.google.com/identity/protocols/oauth2/limited-input-device
- https://learn.microsoft.com/en-us/entra/identity-platform/v2-oauth2-device-code

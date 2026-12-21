# VStream Lab — 0.1.0

A standalone, local Android test application for explicitly selected media fixtures.
It does not hook third-party applications, alter APK signatures, replace a system
camera, or hide emulator/root state. The existing VCAM module remains unchanged
on this branch.

## First milestone
- Android 7.1 (API 25) or newer.
- Pick an image/video via Android's document picker.
- Preview a local video or image; sample a decoded video frame.
- Encode that frame as JPEG and export to a destination chosen by the user.
- Build a separately signed debug APK in GitHub Actions.

## Validation
Unit tests cover MIME classification and timestamp bounds. The first device
smoke test checks playback, sample-frame JPEG decoding, export, and switching
between media. Unit tests do not prove device codec compatibility. Frame
sampling depends on device decoder behavior; exact frame timing is not guaranteed.

## Next architectural milestone
Separate fixture ingestion, frame decoding, output format conversion, and
surface lifecycle inside an app or emulator that we control. Test YUV and JPEG
outputs separately; add recording tests on a controlled encoder pipeline.
Keep synthetic media identifiable as test data.

## Licensing
The lab uses the Android SDK. Other projects are references for architectural
comparison, not copied code; check each project's license before reuse.

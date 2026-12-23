# Beyond Mars — Completion and QA Checklist

This checklist separates source-code work from validation that requires a real Android build or device.

## Implemented in the completion branch
- [x] Clamp energy between zero and the colony's current maximum.
- [x] Saturate resource additions to prevent long integer overflow.
- [x] Reset daily missions when the local calendar day changes.
- [x] Preserve story mission progress when daily missions reset.
- [x] Clamp mission progress to its goal and prevent negative progress.
- [x] Add a reusable sound-effect manager that respects the Sound setting.
- [x] Release the sound-effect pool when gameplay closes.
- [x] Ask before replacing an existing colony save with a new game.
- [x] Replace the placeholder unit test with focused game-rule tests.
- [x] Add GitHub Actions checks for unit tests and a debug APK build.

## Must be verified in Android Studio / emulator
- [ ] Run `./gradlew testDebugUnitTest` and confirm all tests pass.
- [ ] Run `./gradlew assembleDebug` and install the APK.
- [ ] Verify a save survives force-stop and relaunch.
- [ ] Verify PLAY asks before overwriting an existing save; CONTINUE restores it.
- [ ] Verify energy never exceeds maximum during long idle sessions and after upgrades.
- [ ] Verify daily missions reset after local midnight and story missions do not reset.
- [ ] Verify mission rewards can be claimed once only.
- [ ] Verify sound and vibration toggles on supported devices.
- [ ] Verify screen layout on small and large landscape displays.
- [ ] Test all navigation routes and back-button behavior.
- [ ] Inspect Logcat for crashes, leaked callbacks, and resource errors.

## Release readiness
- [ ] Confirm app name, launcher icon, versionCode and versionName.
- [ ] Confirm privacy policy URL is public and accurate for the app's actual data handling.
- [ ] Add release signing configuration outside source control.
- [ ] Build and install a signed release APK/AAB.
- [ ] Test release build on at least one physical device.
- [ ] Prepare store screenshots, feature graphic, description and content rating.

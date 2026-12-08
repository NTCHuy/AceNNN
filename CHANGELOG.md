# Changelog

All notable changes to **AceNNN** will be documented in this file.

## [0.4.4] - 2026-12-08

### Added
- **F-Droid Distribution Readiness:**
  - Added complete Fastlane metadata (`fastlane/metadata/android/en-US/` and `vi/`) including titles, descriptions, changelogs, 512×512 icon, and 1024×500 feature graphic.
  - Added ready-to-submit F-Droid recipe in [`android/fdroid/org.acennn.android.yml`](android/fdroid/org.acennn.android.yml).
- **Vietnamese README:** Added [`README.vi.md`](README.vi.md) and language switcher at the top of [`README.md`](README.md).

### Changed
- **F-Droid Compliant Gradle & Release Workflow:**
  - Disabled `dependenciesInfo` (`includeInApk = false`, `includeInBundle = false`) in `android/app/build.gradle.kts` to remove proprietary Google Play metadata.
  - Removed the `debug` keystore fallback from the `release` build type so F-Droid produces clean unsigned APKs (`app-release-unsigned.apk`) when no release keystore env vars are set.
  - Updated `.github/workflows/release.yml` to support optional base64 release keystore secrets (`ACENNN_KEYSTORE_*`) with clean unsigned APK fallback.

## [0.4.3] - 2026-12-08

### Added
- **Multi-Profile Reason-Matched If–Then Plans:** Configure multiple If–Then profiles matched to specific lapse reasons (Stressed, Bored, Lonely, etc.) on both Android and Browser Extension, auto-loaded from Step 3 check-ins into Step 4.
- **Primary Widget & Control Center Tile Triggers (Android):** Set the Home Screen Widget (with proactive pin prompt) and Quick Settings / Control Center Tile as default 1-tap triggers; moved Volume-key Accessibility combos into collapsible **Panic → Advanced Settings**.
- **Block-Fit Drag-and-Drop & Board Shadows:** Upgraded 5×5 Mini Block-Fit on both Android and Extension to tactile drag-and-drop with live board shadows, line-clear anticipation glow, and upgraded step/reward animations.

### Fixed
- **Dashboard Button Wrapping:** Stacked **Re-toggle Accessibility** and setting action buttons at full width (`min = 48.dp`) so long labels never truncate.
- **Audio & Haptics Reliability:** Defaulted `soundEnabled = true`, switched Android chimes to Media audio cues + `VibrationAttributes`, added an in-app **Test Sound & Vibration** button, and guarded web vibration behind user activation.
- **Panic Screen Focus:** Removed the top-bar `✕` close button from Android Rescue screens to protect recovery flow momentum.

## [0.4.2] - 2026-12-07

### Added
- **Accessible, Zero-Rush UX:** Relaxed breathing (`24s`) and Mini Block-Fit (`60s`) timers with pause/resume controls, interactive Block-Fit guide overlay, Smart Snap valid-placement hints, and keyboard/screen-reader accessibility upgrades across Web and Android.

### Removed
- **Removed Deep Urge Surf:** Removed the standalone urge-surfing stage to keep the 4-step Rescue Pipeline concise and effortless.

## [0.4.1] - 2026-12-07

### Fixed
- **AccessibilityService Persistence (Android):** Added `stopWithTask="false"` and `specialUse` foreground service handling plus battery-unrestricted guidance so the optional Volume-key shortcut stays alive after closing the app.

## [0.4.0] - 2026-12-07

### Added
- **Scientific 4-Step Rescue Pipeline & Anti-Shame Gamification:** Replaced static drawers with the guided 4-step pipeline (Double-Inhale Sigh, 5×5 Mini Block-Fit, 1-Tap Check-In, If–Then Action), **Living Sanctuary** progression, **Cute Animal Mystery Gifts**, and soothing audio cues across Web and Android.

## [0.3.0] - 2026-12-07

### Added
- **Native Android Panic Rescue App (`android/`):** Added the Jetpack Compose Kotlin companion app (`org.acennn.android`) featuring hardware Volume-combo shortcuts, Quick Settings Tile, Home Screen Widget, stealth icon switching (**AceNNN** ↔ **Focus Note**), Hobby App Launcher, and bidirectional `acennn_state_v1` JSON backup interop.

## [0.2.0] - 2026-12-06

### Added
- **Mobile Browser Extension Support (Android & iOS):**
  - Added `browser_specific_settings.gecko_android` (`strict_min_version: "121.0"`) to Firefox builds for **Firefox for Android** compatibility.
  - Added dedicated **Safari Web Extension (`dist/safari/`)** build target and `acennn-safari-v*.zip` release archive for iOS/iPadOS & macOS via `xcrun safari-web-extension-converter`.
  - Added mobile-aware runtime guards in `browser-api.js` and `background.js` (`isMobileBrowser()`, `safeSetBadge()`, mobile dynamic DNR rule budget).
- **Mobile-First Responsive UI Polish:** Updated `popup.css`, `redirect.css`, `onboarding.css`, and `dashboard.css` with fluid mobile layouts (`360px`–`430px`), `≥ 44px` touch targets, `16px` inputs (preventing iOS zoom), and safe-area padding.
- **Tabbed Browser & Mobile README:** Reorganized `README.md` with expandable platform install tabs right at the top covering Desktop (Chrome/Brave/Edge, Firefox) and Mobile (Firefox Android, Lemur/Quetta/Edge Android, Orion & Safari iOS).

## [0.1.1] - 2026-12-06

### Fixed
- **Redirect Image Cropping & Laptop Viewport Fit (`redirect.css`):** Replaced fixed grid height with flex-contained sizing (`max-width: 100%; max-height: 100%; object-fit: contain`) so tall and wide community memes never crop vertically and the full stage fits cleanly on compact laptop viewports (`1366×650`).
- **"Close this tab" Button (`background.js`, `redirect.js`):** Added `CLOSE_CURRENT_TAB` runtime message using `tabs.remove(sender.tab.id)` (with `tabs.getCurrent()` and `history.back()` fallbacks), fixing tabs opened via `declarativeNetRequest` redirects where `window.close()` is blocked by browsers.
- **Noisy Community Meme Prefixes (`meme-sources.js`):** Automatically strips leading Reddit bracket tags such as `[Image]`, `[Text]`, `[OC]`, `[Meme]`, `[Photo]` from synced headlines.

### Changed
- **User-Centered UI Redesign:**
  - Dual warm palette (**Warm Daylight** + **Warm Cinema Dusk**) across all pages with instant theme & EN/VI switching.
  - Progressive **4-step Onboarding Wizard** with conversational If–Then builder and live preview.
  - Fullscreen centered Meme Cinema Stage on the redirect page with slide-over modal drawers for 60s box breathing, 10-min urge surfing, and 1-tap CBT trigger check-ins.
  - Upgraded all 8 built-in SVG memes to full-bleed `640×360` editorial scenes.
  - Redesigned Popup momentum card and pill-tabbed Dashboard.
- **Public Repository Readiness:** Put Chrome & Firefox installation instructions at the top of `README.md`, added `npm run package` (`.zip`/`.xpi` archives), `CONTRIBUTING.md`, `PRIVACY.md`, `SECURITY.md`, issue templates, and GitHub Actions CI & Release workflows.

## [0.1.0] - 2026-12-06

### Added
- **First-Class Firefox + Chromium Support:** Cross-browser WebExtension wrapper (`extension/lib/browser-api.js`) and zero-dependency `scripts/build.mjs` outputting `dist/chrome/` and `dist/firefox/`.
- **Self-Sufficient Multi-Source Blocklist Engine (`extension/lib/blocklist-sources.js`):** Auto-syncs from StevenBlack, HaGeZi, and OISD (with failover mirror) plus custom URLs.
- **Self-Sufficient Multi-Source Meme Engine (`extension/lib/meme-sources.js`):** Periodic SFW community feeds + open JSON packs + offline custom memes with SVG fallback.
- **Dashboard Upgrades:** Added **Memes & Feeds** tab, **Community Blocklist Sources** manager, and 1-click **Enable Site Access** banner for Firefox.

## [0.0.1] - 2026-12-06

### Added
- Initial Manifest V3 Desktop MVP with local `declarativeNetRequest` interception, onboarding, pattern-interrupt meme/hobby redirect page, CBT trigger logging, breathing/cooldown timers, anti-shame dashboard, and bilingual EN/VI UI.

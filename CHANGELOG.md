# Changelog

All notable changes to **AceNNN** will be documented in this file.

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

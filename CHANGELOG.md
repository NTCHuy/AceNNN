# Changelog

All notable changes to **AceNNN** will be documented in this file.

## [0.1.0] - 2026-12-06

### Added
- **First-Class Firefox + Chromium Support:**
  - Cross-browser WebExtension wrapper (`extension/lib/browser-api.js`) handling `browser` / `chrome`, dynamic rule limits (`5,000` on Firefox vs `30,000` on Chrome), and Firefox MV3 optional host permission prompts.
  - Zero-dependency build script (`scripts/build.mjs`) outputting clean `dist/chrome/` and `dist/firefox/` builds (`npm run build`).
- **Self-Sufficient Multi-Source Blocklist Engine (`extension/lib/blocklist-sources.js`):**
  - Auto-syncs directly from **StevenBlack Porn Hosts**, **HaGeZi NSFW Domains**, and **OISD NSFW** (with automatic mirror failover).
  - Supports Hosts (`0.0.0.0`), Adblock (`||domain^`), Wildcard (`*.domain`), and plain domain lists, plus user-added custom blocklist URLs in the Dashboard.
  - Packs thousands of synced domains into chunked `declarativeNetRequest` `requestDomains` rules (`buildChunkedBlockRules`) while keeping stale cache intact on network errors.
- **Self-Sufficient Multi-Source Meme Engine (`extension/lib/meme-sources.js`):**
  - Separates memes into built-in offline SVGs, periodic SFW community feeds (`meme-api.com` wholesome/motivation/cats with strict `nsfw`/`spoiler` filtering), custom JSON pack URLs, and offline user-created custom memes (with local image resize).
  - Redirect page automatically falls back to offline SVG memes if a remote image fails to load.
- **Dashboard Upgrades (`dashboard.html`):** Added **Memes & Feeds** tab, **Community Blocklist Sources** manager, and 1-click **Enable Site Access** banner for Firefox.
- **Expanded Test Suite (`tests/`):** Added unit tests for blocklist parsing/failover, meme feed safety filtering, chunked DNR rule sizing, and `dist/` manifest outputs.

## [0.0.1] - 2026-12-06

### Added
- Initial Manifest V3 Desktop MVP with local `declarativeNetRequest` interception, onboarding, pattern-interrupt meme/hobby redirect page, CBT trigger logging, breathing/cooldown timers, anti-shame dashboard, and bilingual EN/VI UI.

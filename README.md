# AceNNN

[![License: MIT](https://img.shields.io/badge/License-MIT-2a855e.svg)](LICENSE)
[![Manifest V3](https://img.shields.io/badge/Manifest-V3-2a855e.svg)](#quick-install)
[![Desktop & Mobile](https://img.shields.io/badge/Platforms-Desktop%20%7C%20Android%20%7C%20iOS-2a855e.svg)](#quick-install)
[![Privacy](https://img.shields.io/badge/Privacy-100%25%20Local--First-2a855e.svg)](PRIVACY.md)

**Free, open-source, 100% local-first anti-shame browser extension** for **Desktop & Mobile** that breaks autopilot urges with humor and nudges you toward a 30-second positive habit.

Zero accounts. Zero central servers. Zero tracking. Zero fragile "Day 0" guilt resets.

---

## Quick Install

Pick your browser or mobile platform below (click any tab to expand):

> **Quick jump:**
> [🌐 Chrome / Brave / Edge](#tab-chrome) · [🦊 Firefox Desktop](#tab-firefox) · [📱 Firefox Android](#tab-firefox-android) · [🤖 Android Chromium](#tab-android-chromium) · [⚡ Android Panic App (APK)](#tab-android-apk) · [🍎 iOS (Orion & Safari)](#tab-ios)

<a id="tab-chrome"></a>
<details open>
<summary><strong>🌐 Chrome / Brave / Edge (Desktop)</strong></summary>

1. Download **`acennn-chrome-v*.zip`** from [GitHub Releases](https://github.com/NTCHuy/AceNNN/releases) and unzip it — **or** build from source:
   ```bash
   git clone https://github.com/NTCHuy/AceNNN.git && cd AceNNN && npm run build
   ```
   *(Use the generated `dist/chrome/` folder.)*
2. Open `chrome://extensions` (or `brave://extensions` / `edge://extensions`).
3. Toggle on **Developer mode** (top-right).
4. Click **Load unpacked** and select `dist/chrome/` (or the unzipped release folder).
5. *(Recommended)* Click **Details** → enable **Allow in Incognito**, and pin **AceNNN** to your toolbar.

</details>

<a id="tab-firefox"></a>
<details>
<summary><strong>🦊 Firefox (Desktop 140+)</strong></summary>

1. Build from source (`npm run build` → `dist/firefox/`) **or** download **`acennn-firefox-v*.xpi`** from [GitHub Releases](https://github.com/NTCHuy/AceNNN/releases).
2. For temporary testing: open `about:debugging#/runtime/this-firefox` → click **Load Temporary Add-on...** → select `dist/firefox/manifest.json`.
   *(For permanent installation, install a signed `.xpi` via `about:addons` → gear icon → **Install Add-on From File...**.)*
3. **Important on Firefox:** Firefox MV3 treats site access as optional on install. Click **Enable Site Access** once in the AceNNN popup, onboarding wizard, or Dashboard banner so AceNNN can intercept and redirect blocked sites locally.
4. *(Recommended)* Open `about:addons` → **AceNNN** → set **Run in Private Windows** to **Allow**.

</details>

<a id="tab-firefox-android"></a>
<details>
<summary><strong>📱 Firefox for Android (142+)</strong></summary>

AceNNN includes native `gecko_android` support, mobile-sized DNR rule budgets, and responsive phone layouts.

1. **Method 1 — Install `.xpi` directly (Firefox Nightly / Beta / Fennec F-Droid):**
   - Open Firefox Settings → **About Firefox** → tap the Firefox logo 5 times to unlock **Debug menu** (or enable **Custom Add-on collection**).
   - Enable **Install extension from file** in Settings, or sideload `acennn-firefox-v*.xpi` from [GitHub Releases](https://github.com/NTCHuy/AceNNN/releases).
2. **Method 2 — USB Debugging from Desktop (`web-ext`):**
   ```bash
   npm run build
   npx web-ext run -t firefox-android --adb-device <YOUR_DEVICE_ID> -s dist/firefox
   ```
3. **First-run step on Android:** Open the AceNNN extension menu → tap **Enable Site Access** once (required by Firefox MV3), and optionally allow **Run in Private Windows** in **Add-ons Manager**.

</details>

<a id="tab-android-chromium"></a>
<details>
<summary><strong>🤖 Android Chromium (Lemur Browser, Quetta, Edge Mobile)</strong></summary>

Chromium-based Android browsers with extension support run the same Manifest V3 build (`acennn-chrome-v*.zip` / `dist/chrome/`):

- **Lemur Browser (supports direct `.zip` sideload):**
  1. Download **`acennn-chrome-v*.zip`** from [GitHub Releases](https://github.com/NTCHuy/AceNNN/releases) onto your phone.
  2. Open **Extensions** → toggle **Developer mode** → tap **`+ (from .zip/.crx)`** and select `acennn-chrome-v*.zip`.
  3. Enable **Allow in Incognito** in AceNNN extension details.
- **Quetta Browser:**
  1. Open Quetta **Extensions** → enable **Developer mode** → load the unzipped `dist/chrome/` folder (or `.zip` if supported by your Quetta build).
- **Microsoft Edge (Android):**
  - Supports MV3 extensions via the mobile Extensions menu (once published to Edge Add-ons, or via Developer options on Canary/Edge Android builds).

</details>

<a id="tab-android-apk"></a>
<details>
<summary><strong>⚡ Android Panic Rescue App (Native APK — Hardware Panic Shortcut)</strong></summary>

Need an instant hardware Panic Button outside the browser (anywhere on your phone)? Install the native Kotlin/Compose **AceNNN Android** app in [`android/`](android/):

- **Hardware Shortcuts (everywhere on your phone):** Press **Vol Up + Vol Down** together (or switch to **3× Vol Down** in settings). Single volume taps keep working normally.
- **Extra 1-Tap Triggers:** **Quick Settings Tile** (*"Focus Reset"*), **Home Widget**, and a bindable **Side Key / Double-Tap Power** shortcut activity (*"Focus Reset"*).
- **Instant Pattern Interrupt (<100ms):** Pauses playing video/audio via transient `AudioFocus`, fires a double tactile vibration, sends the triggering app to background, and shows a centered meme + 30s micro-action + optional **Open Hobby App** launcher button.
- **Stealth & Privacy:** Switchable launcher icon/name (**AceNNN** ↔ **Focus Note**), `excludeFromRecents="true"`, `FLAG_SECURE` toggle, and `canRetrieveWindowContent="false"` (physically cannot read screen text).
- **100% Compatible Backups:** Import/export the same `acennn_state_v1` JSON file with the desktop/mobile Browser Extension.

#### Install Steps
1. Download **`acennn-android-v*.apk`** from [GitHub Releases](https://github.com/NTCHuy/AceNNN/releases) (or build locally with Java 17 + Gradle 8.2.1: `cd android && gradle assembleRelease`).
2. Install the APK on your Android 8.0+ phone.
3. Follow the 4-step Onboarding wizard:
   - **Android 13+ Sideload Note:** If *Accessibility* shows *"Restricted setting"*, tap **Open App Info** → **⋮ (top-right)** → **Allow restricted settings** → return and enable **AceNNN Focus Shortcut**.
4. Test **Vol Up + Vol Down** directly inside Onboarding Step 4!

</details>

<a id="tab-ios"></a>
<details>
<summary><strong>🍎 iOS &amp; iPadOS (Orion Browser &amp; Safari Web Extension)</strong></summary>

- **Option 1 — Orion Browser by Kagi (Easiest, no Mac/Xcode needed):**
  1. Install **Orion Browser** from the iOS App Store and enable **Chrome/Firefox Extensions** in Orion Settings → **Advanced**.
  2. Download **`acennn-chrome-v*.zip`** (or `acennn-firefox-v*.xpi`) from [GitHub Releases](https://github.com/NTCHuy/AceNNN/releases) to the Files app.
  3. Open Orion → **Extensions** → **Install from File** (or load unpacked) and select the archive.
  4. Grant site permissions when prompted.

- **Option 2 — Safari Web Extension (via Xcode on macOS):**
  1. Build the dedicated Safari MV3 bundle (`dist/safari/`):
     ```bash
     npm run build
     xcrun safari-web-extension-converter dist/safari --project-location ./safari-xcode --app-name AceNNN --bundle-identifier org.acennn.safari
     ```
  2. Open the generated Xcode project, select your iOS device (or simulator), and build/run onto your iPhone/iPad.
  3. On iOS, open **Settings → Safari → Extensions → AceNNN** → turn **On**, allow **All Websites**, and optionally allow **Private Browsing**.

</details>

### Browser & Mobile Compatibility Matrix

| Platform / Browser | Target Bundle | Blocklist (`declarativeNetRequest`) | Mobile Responsive UI | Notes |
| :--- | :--- | :--- | :--- | :--- |
| **Chrome / Brave / Edge (Desktop)** | `dist/chrome/` | Up to 30,000 dynamic rules | Yes | Load unpacked or `.zip` |
| **Firefox (Desktop 140+)** | `dist/firefox/` | Up to 5,000 dynamic rules | Yes | Click **Enable Site Access** once |
| **Firefox for Android (142+)** | `dist/firefox/` | Up to 5,000 (`gecko_android`) | Yes | Mobile rule budget & touch UI |
| **Lemur / Quetta / Edge (Android)** | `dist/chrome/` | Chromium DNR | Yes | Sideload `.zip` in Developer mode |
| **Native Android Panic App (APK)** | `android/` | System-wide Hardware Panic | Native Compose | Vol Up+Down / Quick Tile / Stealth Icon |
| **Orion Browser (iOS)** | `dist/chrome/` or `.xpi` | WebKit DNR compatibility | Yes | Install archive in Orion settings |
| **Safari (iOS / macOS)** | `dist/safari/` | Safari Web Extension MV3 | Yes | Convert via `xcrun safari-web-extension-converter` |

### Safe 10-Second Test (Without Visiting Any Adult Site)
1. Open the AceNNN **Dashboard → Blocklist & Friction**.
2. Add `example.com` under **Custom Domains**.
3. Open a new tab and visit `https://example.com` — AceNNN immediately redirects you to the Pattern-Interrupt page.
4. Tap **I did it!** or **Close this tab**, then remove `example.com` when done testing.

---

## Why AceNNN?

Instead of treating urges as moral failures or resetting your progress to "Day 0" after one slip, AceNNN combines behavioral psychology with zero-shame design:

- **4-Step Guided Onboarding:** Pick 1–3 hobbies you are proud of, pair each with an effortless 30-second starter action, and pre-commit an **If–Then Implementation Intention**.
- **Fullscreen Pattern-Interrupt Stage:** Displays a centered, light-hearted meme alongside your 30-second micro-action and a 1-tap **"I did it!"** celebration.
- **Urge Surfing & CBT Tools:** Built-in **60-second Box Breathing**, **10-minute Urge Surf timer**, and optional **1-tap private trigger check-ins** (*Bored, Stressed, Lonely, Tired, Autopilot, Anxious*).
- **Anti-Shame Resilience Metrics:** Tracks cumulative wins (*Urges Redirected*, *Micro-Actions Done*, *Waves Surfed*, *Active Resilient Days*) locally—never resets you to zero.
- **Graduated Friction & Strict Windows:** Scheduled late-night lock windows + mindful 15-second cooldown before pausing.
- **Bilingual UI & Dual Warm Themes:** Instant **English (`EN`) / Vietnamese (`VI`)** and **Warm Daylight / Warm Cinema Dusk** switching.

---

## Self-Sufficient Multi-Source Architecture

AceNNN separates the extension engine from blocklists and meme feeds so it stays effective **without developer maintenance**:

1. **Multi-Source Community Blocklists (Auto-Updating):**
   - Syncs on a user-chosen schedule (`24h` / `3d` / `7d`) directly from **StevenBlack Porn Hosts**, **HaGeZi NSFW Domains**, and **OISD NSFW** (with automatic GitHub mirror failover).
   - Supports adding **any custom blocklist URL** in Hosts (`0.0.0.0`), Adblock (`||domain^`), Wildcard (`*.domain`), or plain domain formats.
   - Packs domains into compact `declarativeNetRequest` `requestDomains` chunks (automatically tuning rule budgets for Desktop vs. Mobile browsers) and preserves cached lists if offline.
2. **Multi-Source SFW Meme Engine:**
   - **8 Built-in Offline SVG Memes:** Always work with zero internet connection.
   - **Community SFW Feeds:** Periodically fetches wholesome/motivation memes via `meme-api.com` (strictly filtering out `nsfw` / `spoiler` posts and non-HTTPS links), falling back automatically to offline SVGs if an image fails to load.
   - **Open JSON Meme Packs & Offline Custom Memes:** Subscribe to any `https://` JSON pack URL or upload your own images/notes stored locally.

### Custom JSON Meme Pack Schema

Host a static `.json` file anywhere over `https://` (e.g., GitHub Raw or Gist):

```json
{
  "memes": [
    {
      "id": "walk-break",
      "tag": "COMMUNITY PACK",
      "headline": "Go look at a tree for 30 seconds.",
      "punchline": "Your eyes and brain both deserve the break.",
      "imageUrl": "https://example.com/optional-image.png",
      "nsfw": false
    }
  ]
}
```
(`imageUrl` is optional—text-only cards render cleanly too.)

---

## Privacy Guarantee

Read the full policy in [PRIVACY.md](PRIVACY.md). In short:
- **Zero telemetry, zero analytics, zero accounts, zero AceNNN servers.**
- All domain matching runs locally inside your browser's `declarativeNetRequest` engine.
- AceNNN never logs or transmits your browsing history—not even blocked URLs are saved locally.

---

## Development & Packaging

```bash
npm run build     # Build unpacked targets into dist/chrome/, dist/firefox/, dist/safari/
npm run package   # Build unpacked targets + .zip (Chrome/Safari) and .xpi (Firefox) archives
npm test          # Run Node built-in unit & manifest integrity tests
```

Contributions are welcome! See [CONTRIBUTING.md](CONTRIBUTING.md) and [SECURITY.md](SECURITY.md).

## License

[MIT](LICENSE)

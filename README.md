# AceNNN — Coding Meets Behavioral Science

**English** | [Tiếng Việt](README.vi.md)

[![License: MIT](https://img.shields.io/badge/License-MIT-2a855e.svg)](LICENSE)
[![F-Droid Repo](https://img.shields.io/badge/F--Droid-Repo-2a855e.svg)](https://ntchuy.github.io/AceNNN/)
[![Manifest V3](https://img.shields.io/badge/Manifest-V3-2a855e.svg)](#quick-install)
[![Desktop & Mobile](https://img.shields.io/badge/Platforms-Desktop%20%7C%20Android%20%7C%20iOS-2a855e.svg)](#quick-install)
[![Privacy](https://img.shields.io/badge/Privacy-100%25%20Local--First-2a855e.svg)](PRIVACY.md)
[![Evidence-Based](https://img.shields.io/badge/Design-Peer--Reviewed%20Science-2a855e.svg)](#coding-meets-science-the-4-step-rescue-pipeline)

**Free, open-source, 100% local-first anti-shame suite** (Desktop & Mobile Browser Extension + Native Android Panic App) that translates peer-reviewed behavioral neuroscience into an effortless, continuous 4-step pattern interrupt.

Zero accounts. Zero telemetry. Zero central servers. Zero fragile "Day 0" streak resets.

<p align="center">
  <img src="docs/media/rescue-flow-demo.gif" alt="AceNNN 4-Step Rescue Pipeline Demo: Breathe, Mini Block-Fit, 1-Tap Check-In, If–Then Action, and Living Sanctuary" width="840" />
</p>

<details>
<summary><strong>📸 Screenshots — Full 4-Step Rescue Flow &amp; Private Resilience Dashboard</strong></summary>

| 1. Unhurried Calm (2× Double-Inhale Sigh) | 2. Mini Block-Fit (5×5 Visuospatial Reset) |
| :---: | :---: |
| ![Step 1 Breathe](docs/media/step1-breathe.png) | ![Step 2 Mini Block-Fit](docs/media/step2-blockfit.png) |

| 3. Quick 1-Tap Check-In (Affect Labeling) | 4. Reason-Matched If–Then Micro-Action |
| :---: | :---: |
| ![Step 3 Check-In](docs/media/step3-checkin.png) | ![Step 4 If-Then Action](docs/media/step4-ifthen.png) |

| 5. Anti-Shame Victory &amp; Mystery Gift | Private Resilience Hub &amp; Living Sanctuary |
| :---: | :---: |
| ![Step 5 Victory](docs/media/step5-victory.png) | ![Dashboard Overview](docs/media/dashboard-overview.png) |

</details>

---

## Quick Install

Pick your browser or mobile platform below (click any tab to expand):

> **Quick jump:**
> [🌐 Chrome / Brave / Edge](#tab-chrome) · [🦊 Firefox Desktop](#tab-firefox) · [📱 Firefox Android](#tab-firefox-android) · [🤖 Android Chromium](#tab-android-chromium) · [⚡ Android App (F-Droid / APK)](#tab-android-apk) · [🍎 iOS (Orion & Safari)](#tab-ios)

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
  - Supports MV3 extensions via the mobile Extensions menu (or Developer options on Canary/Edge Android builds).

</details>

<a id="tab-android-apk"></a>
<details>
<summary><strong>⚡ Android Panic Rescue App (F-Droid &amp; APK — Hardware Panic Shortcut)</strong></summary>

Need an instant hardware Panic Button outside the browser (anywhere on your phone)? Install the native Kotlin/Compose **AceNNN Android** app in [`android/`](android/):

- **Primary 1-Tap Triggers (Most Reliable, Never Battery-Killed):** Built-in **Home Screen Widget** (`"Focus Reset"` with proactive pin prompt) and **Control Center / Quick Settings Tile** (*"Focus Reset"*), plus a bindable **Side Key / Double-Tap Power** launcher activity.
- **Advanced Hardware Combos (Optional):** **Vol Up + Vol Down** together (or **3× Vol Down**) live under **Panic → Advanced Settings**. Single volume taps keep working normally.
- **Instant Pattern Interrupt (<100ms):** Pauses playing video/audio via transient `AudioFocus`, fires `VibrationAttributes` pattern-interrupt haptics + clear Media audio cues, and opens the calm **Unhurried 4-Step Rescue Pipeline** (with top-bar close removed to protect recovery momentum) + optional **Open Hobby App** launcher button.
- **Stealth & Privacy:** Switchable launcher icon/name (**AceNNN** ↔ **Focus Note**), `excludeFromRecents="true"`, `FLAG_SECURE` toggle, and `canRetrieveWindowContent="false"` (physically cannot read screen text).
- **100% Compatible Backups:** Import/export the same `acennn_state_v1` JSON file (including Living Sanctuary XP, unlocked cute animals, and multiple reason-matched If–Then profiles) with the Browser Extension.

#### Install Steps

**Option 1 — F-Droid / Droid-ify / Neo Store (Recommended — Auto-Updates):**
1. Open **[https://ntchuy.github.io/AceNNN/](https://ntchuy.github.io/AceNNN/)** on your Android phone and tap **Add to F-Droid** to import the repository in one tap.
2. *(Or add manually in F-Droid → **Settings → Repositories → `+`**)*:
   - **Repository URL:** `https://ntchuy.github.io/AceNNN/fdroid/repo`
   - **SHA-256 Fingerprint:** `D4:59:6F:5A:EB:AA:89:47:0B:01:E9:9E:5C:51:0E:7E:67:FF:5D:6B:D3:16:09:E2:CA:CF:AE:89:4D:DB:38:E9`
3. Refresh repositories, search **AceNNN**, and tap **Install**. Future releases update automatically through your F-Droid client.

**Option 2 — Obtainium (Auto-Updates from GitHub Releases):**
- Add `https://github.com/NTCHuy/AceNNN` in **Obtainium**.

**Option 3 — Direct APK (Manual Install):**
- Download **`acennn-android-v*.apk`** from [GitHub Releases](https://github.com/NTCHuy/AceNNN/releases) (or build locally with Java 17 + Gradle 8.2.1: `cd android && gradle assembleRelease`) and install on Android 8.0+.

**First-Run Setup (4-Step Onboarding):**
- Pin the **Home Screen Widget** and add the **Focus Reset** tile to your **Control Center / Quick Settings** (works cleanly inside every app!).
- *(Optional)* Enable **Vol Up + Vol Down** inside **Panic → Advanced Settings** (on Android 13+, grant *"Allow restricted settings"* in App Info first and set Battery to **Unrestricted**).

</details>

<a id="tab-ios"></a>
<details>
<summary><strong>🍎 iOS &amp; iPadOS (Orion Browser &amp; Safari Web Extension)</strong></summary>

- **Option 1 — Orion Browser by Kagi (Easiest, no Mac/Xcode needed):**
  1. Install **Orion Browser** from the iOS App Store and enable **Chrome/Firefox Extensions** in Orion Settings → **Advanced**.
  2. Download **`acennn-chrome-v*.zip`** (or `acennn-firefox-v*.xpi`) from [GitHub Releases](https://github.com/NTCHuy/AceNNN/releases) to the Files app.
  3. Open Orion → **Extensions** → **Install from File** and select the archive.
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

| Platform / Browser | Target Bundle | Blocklist / Trigger Engine | Mobile Responsive UI | Notes |
| :--- | :--- | :--- | :--- | :--- |
| **Chrome / Brave / Edge (Desktop)** | `dist/chrome/` | MV3 `declarativeNetRequest` (30k rules) | Yes | Load unpacked or `.zip` |
| **Firefox (Desktop 140+)** | `dist/firefox/` | MV3 DNR (5k rules) | Yes | Click **Enable Site Access** once |
| **Firefox for Android (142+)** | `dist/firefox/` | MV3 DNR (`gecko_android`, 5k rules) | Yes | Mobile rule budget & touch UI |
| **Lemur / Quetta / Edge (Android)** | `dist/chrome/` | Chromium DNR | Yes | Sideload `.zip` in Developer mode |
| **Native Android Panic App** | [F-Droid Repo](https://ntchuy.github.io/AceNNN/) / APK (`android/`) | System-wide Widget, Tile & Hardware Panic | Native Compose | Auto-updates via F-Droid, Haptics & Stealth Icon |
| **Orion Browser (iOS)** | `dist/chrome/` or `.xpi` | WebKit DNR compatibility | Yes | Install archive in Orion settings |
| **Safari (iOS / macOS)** | `dist/safari/` | Safari Web Extension MV3 | Yes | Convert via `xcrun safari-web-extension-converter` |

### Safe 10-Second Test (Without Visiting Any Adult Site)
1. Open the AceNNN **Dashboard → Blocklist & Friction**.
2. Add `example.com` under **Custom Domains**.
3. Open a new tab and visit `https://example.com` — AceNNN immediately opens the **Unhurried 4-Step Guided Rescue Pipeline** (awards preview XP toast, starts 2× Double-Inhale Sigh with pause control, transitions cleanly through Mini Block-Fit with its step-by-step guide overlay, 1-Tap Check-In, 30s Real-Life Reset, and the Cute Animal Mystery Gift).
4. Remove `example.com` when done testing.

---

## Coding Meets Science: The Unhurried 4-Step Rescue Pipeline

Most blockers fail under acute urge spikes for two reasons:
1. **Interaction friction & rush:** Static or rushed screens force an overwhelmed user to stare at tiny buttons or race against strict countdowns.
2. **Shame-driven attrition:** Punitive "Day 0" streak resets trigger the *abstinence violation effect*, turning a minor slip into binge relapse.

AceNNN replaces rushed, static buttons with an **accessible, zero-rush 4-step behavioral protocol** (WCAG AA+ contrast, ≥44px / 48dp touch targets, full keyboard/screen-reader support, and `prefers-reduced-motion` support) engineered directly around empirical neuroscience:

```mermaid
flowchart LR
    T["Domain Redirect / Hardware Panic (&lt;100ms)"] --> W["Instant Pull: +15 XP Pause Caught (+15 Late-Night Bonus)"]
    W --> S1["1. Unhurried Calm: 2× Double-Inhale Sigh + Meme (24s, Pauseable)"]
    S1 --> S2["2. Brain Reset: 5×5 Mini Block-Fit (60s Relaxed + Guide Overlay + Smart Snap)"]
    S2 --> S3["3. 1-Tap Check-In: Name What You Feel (Amygdala Downregulation)"]
    S3 --> S4["4. If–Then Micro-Action (30s Hobby Pivot + Optional Timer / App Launch)"]
    S4 --> V["Victory: Cute Animal Mystery Gift + Living Sanctuary (Zero Day-0 Reset)"]
```

### Empirical Science-to-Code Mapping

| Behavioral / Neural Mechanism | Empirical Evidence | How AceNNN Engineers It | Implementation Files |
| :--- | :--- | :--- | :--- |
| **Autonomic Down-Regulation (Cyclic / Physiological Sigh)** | Double nasal inhale + extended exhale reduces autonomic arousal & beats mindfulness/box-breathing for daily mood gain (*Balban et al., 2023*). | **Zero-click auto-start** upon arrival: `3.5s` primary inhale → `1.5s` top-up inhale → `7.0s` slow exhale × 2 (`24s` unhurried), with `Pause / Resume`, synchronized haptics, and skip control. | [`extension/pages/redirect.js`](extension/pages/redirect.js)<br>[`android/.../PanicRescueScreen.kt`](android/app/src/main/java/org/acennn/android/ui/rescue/PanicRescueScreen.kt)<br>[`android/.../RescueAudioCue.kt`](android/app/src/main/java/org/acennn/android/panic/RescueAudioCue.kt) |
| **Visuospatial Working-Memory Interference (`Mini Block-Fit`)** | Playing ~3–15s of spatial block-fitting (`Tetris`) competes for visuospatial working-memory bandwidth, starving intrusive craving imagery (*Skorka-Brown et al., 2015*). | Solvable **5×5 tactile grid** with **drag-and-drop shapes & live board shadow** (including row/column clear glow), interactive first-play tutorial overlay, Smart Snap & keyboard fallback, valid-spot hints, and a **60s pauseable timer**. | [`extension/lib/block-fit.js`](extension/lib/block-fit.js)<br>[`android/.../BlockFitEngine.kt`](android/app/src/main/java/org/acennn/android/data/BlockFitEngine.kt)<br>[`android/.../MiniBlockFitBoard.kt`](android/app/src/main/java/org/acennn/android/ui/components/MiniBlockFitBoard.kt) |
| **Affect Labeling (`Quick 1-Tap Check-In`)** | Putting feelings/triggers into concrete words reduces amygdala reactivity via right ventrolateral prefrontal recruitment (*Lieberman et al., 2007*). | 6 large 1-tap trigger tiles (*Bored, Stressed, Lonely, Tired, Autopilot, Anxious*) that log privately on-device and **load your matching If–Then profile in Step 4**. | [`extension/lib/presets.js`](extension/lib/presets.js)<br>[`extension/pages/redirect.js`](extension/pages/redirect.js)<br>[`android/.../PanicRescueScreen.kt`](android/app/src/main/java/org/acennn/android/ui/rescue/PanicRescueScreen.kt) |
| **Implementation Intentions (`Multi-Profile If–Then`)** | Pre-committed *If–Then* stimulus-response cues automate action initiation when willpower is depleted (*Gollwitzer, 1999*). | Create tailored **If–Then profiles per lapse reason** (Stressed, Bored, Lonely, etc.) paired with your hobbies, an **optional 30s helper timer**, and a 1-tap **Open Hobby App** launcher on Android. | [`extension/pages/dashboard.js`](extension/pages/dashboard.js)<br>[`extension/lib/storage.js`](extension/lib/storage.js)<br>[`android/.../AceModels.kt`](android/app/src/main/java/org/acennn/android/data/AceModels.kt) |
| **The Power of Kawaii (`Cute Animal Rewards`)** | Viewing cute animal images narrows attentional focus and promotes careful behavioral control (*Nittono et al., 2012*). | Completing Step 4 unlocks collectible **Cute Animal Reward Cards** (*Sunny Shiba, Cozy Red Panda, Floating Sea Otter, Raincoat Duckling, Mochi Bunny, Matcha Cat Loaf*) that also join your meme deck. | [`extension/lib/cute-animals.js`](extension/lib/cute-animals.js)<br>[`android/.../CuteAnimalArt.kt`](android/app/src/main/java/org/acennn/android/ui/components/CuteAnimalArt.kt) |
| **Anti-Shame SDT Gamification (`Living Sanctuary`)** | Intrinsic motivation (Autonomy, Competence, Relatedness; *Deci & Ryan, 2000*) and White-Hat gamified resilience lower dropout vs. static tools (*Litvin et al., 2020*). | **6 cumulative Ranks** and a **7-stage Living Sanctuary** (*Moss Stone → Starry Aurora*) + guilt-free Daily Quests & unlockable Palettes. **XP never resets to zero.** | [`extension/lib/gamification.js`](extension/lib/gamification.js)<br>[`extension/lib/sanctuary-art.js`](extension/lib/sanctuary-art.js)<br>[`android/.../Gamification.kt`](android/app/src/main/java/org/acennn/android/data/Gamification.kt)<br>[`android/.../LivingSanctuaryArt.kt`](android/app/src/main/java/org/acennn/android/ui/components/LivingSanctuaryArt.kt) |

---

## Software Engineering & Privacy Architecture

AceNNN guarantees **100% local-first privacy** by design—no accounts, no analytics SDKs, no remote logging:

- **Zero HTML Sink Policy (Extension):** Strict CSP/AMO compliance enforced by unit tests—zero `innerHTML`, `outerHTML`, or `insertAdjacentHTML` anywhere in [`extension/`](extension/). All SVGs load safely via sanitized DOM builders ([`extension/lib/dom.js`](extension/lib/dom.js)).
- **Hardware Interrupt Without Spying (Android):** [`accessibility_service_config.xml`](android/app/src/main/res/xml/accessibility_service_config.xml) explicitly sets `android:canRetrieveWindowContent="false"`—AceNNN physically cannot read text, chats, notifications, or passwords. Only `Vol Up + Vol Down` / `3× Vol Down` key events are observed.
- **Bidirectional `acennn_state_v1` JSON Interop:** Extension and Android share an identical JSON backup schema (validated cleanly across Node & JVM JUnit tests) so your hobbies, triggers, Sanctuary XP, cute animals, and palettes move seamlessly between laptop and phone.
- **Self-Sufficient Community Feeds:** Multi-source open blocklists (StevenBlack, HaGeZi, OISD) + SFW meme feeds (`meme-api.com` / open HTTPS JSON packs with strict `!nsfw && !spoiler` filtering and offline SVG fallback).

### Build & Verify Locally

```bash
# 1. Build Extension bundles (dist/chrome, dist/firefox, dist/safari) & run all JS tests
npm run build
npm test

# 2. Package release zips / .xpi archives
npm run package

# 3. Android JVM Unit Tests & Debug APK (requires Java 17 + Android SDK 34)
cd android && gradle testDebugUnitTest assembleDebug
```

Read the full privacy specification in [PRIVACY.md](PRIVACY.md).

---

## Peer-Reviewed References

1. **Balban, M. Y., Neri, E., Kogon, M. M., Weed, L., Nouriani, B., Jo, B., Holl, G., Zeitzer, J. M., Spiegel, D., & Huberman, A. D. (2023).** Brief structured respiration practices enhance mood and reduce physiological arousal. *Cell Reports Medicine*, *4*(1), 100895. https://doi.org/10.1016/j.xcrm.2022.100895
2. **Gollwitzer, P. M. (1999).** Implementation intentions: Strong effects of simple plans. *American Psychologist*, *54*(7), 493–503. https://doi.org/10.1037/0003-066X.54.7.493
3. **Lieberman, M. D., Eisenberger, N. I., Crockett, M. J., Tom, S. M., Pfeifer, J. H., & Way, B. M. (2007).** Putting feelings into words: Affect labeling disrupts amygdala activity in response to affective stimuli. *Psychological Science*, *18*(5), 421–428. https://doi.org/10.1111/j.1467-9280.2007.01916.x
4. **Litvin, S., Saunders, R., Maier, M. A., & Lüttke, S. (2020).** Gamification as an approach to improve resilience and reduce attrition in mobile mental health interventions: A randomized controlled trial. *PLOS ONE*, *15*(9), e0237220. https://doi.org/10.1371/journal.pone.0237220
5. **Nittono, H., Fukushima, M., Yano, A., & Moriya, H. (2012).** The power of kawaii: Viewing cute images promotes a careful behavior and narrows attentional focus. *PLOS ONE*, *7*(9), e46362. https://doi.org/10.1371/journal.pone.0046362
6. **Ryan, R. M., & Deci, E. L. (2000).** Self-determination theory and the facilitation of intrinsic motivation, social development, and well-being. *American Psychologist*, *55*(1), 68–78. https://doi.org/10.1037/0003-066X.55.1.68
7. **Skorka-Brown, J., Andrade, J., Whalley, B., & May, J. (2015).** Playing Tetris decreases drug and other cravings in real world settings. *Addictive Behaviors*, *51*, 165–170. https://doi.org/10.1016/j.addbeh.2015.07.020

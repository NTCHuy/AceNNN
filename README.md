# AceNNN

[![License: MIT](https://img.shields.io/badge/License-MIT-2a855e.svg)](LICENSE)
[![Manifest V3](https://img.shields.io/badge/Manifest-V3-2a855e.svg)](#quick-install)
[![Browsers](https://img.shields.io/badge/Browsers-Chrome%20%7C%20Brave%20%7C%20Edge%20%7C%20Firefox-2a855e.svg)](#quick-install)
[![Privacy](https://img.shields.io/badge/Privacy-100%25%20Local--First-2a855e.svg)](PRIVACY.md)

**Free, open-source, 100% local-first anti-shame browser extension** that breaks autopilot urges with humor and nudges you toward a 30-second positive habit.

Zero accounts. Zero central servers. Zero tracking. Zero fragile "Day 0" guilt resets.

---

## Quick Install

### Option A — Install from Source (Chrome, Brave, Edge & Firefox)

Requires **Node.js ≥ 18** (zero external npm dependencies):

```bash
git clone https://github.com/NTCHuy/AceNNN.git
cd AceNNN
npm run build
```

This generates clean browser-specific Manifest V3 builds in `dist/chrome/` and `dist/firefox/`.

#### Chrome / Brave / Edge
1. Open `chrome://extensions` (or `brave://extensions` / `edge://extensions`).
2. Toggle on **Developer mode** (top-right).
3. Click **Load unpacked** and select `AceNNN/dist/chrome/`.
4. *(Recommended)* Click **Details** → enable **Allow in Incognito**, and pin **AceNNN** to your toolbar.

#### Firefox (121+)
1. Open `about:debugging#/runtime/this-firefox`.
2. Click **Load Temporary Add-on...** and select `AceNNN/dist/firefox/manifest.json`.
   *(Temporary add-ons unload when Firefox closes. For permanent installs, grab the `.xpi` from [GitHub Releases](https://github.com/NTCHuy/AceNNN/releases) or run `npm run package` to build `dist/acennn-firefox-v*.xpi`.)*
3. **Important on Firefox:** Firefox MV3 treats site access as optional on install. Click **Enable Site Access** in the AceNNN popup, onboarding wizard, or Dashboard banner once so AceNNN can intercept and redirect blocked sites locally.
4. *(Recommended)* Open `about:addons` → **AceNNN** → set **Run in Private Windows** to **Allow**.

### Option B — Install Prebuilt Package (GitHub Releases)
1. Download the latest archive from **[Releases](https://github.com/NTCHuy/AceNNN/releases)**:
   - Chromium (`acennn-chrome-v*.zip`): unzip it, then follow **Chrome / Brave / Edge** above pointing to the unzipped folder.
   - Firefox (`acennn-firefox-v*.xpi`): open `about:addons` → gear icon → **Install Add-on From File...** (or load via `about:debugging` if unsigned).

### Safe 10-Second Test (Without Visiting Any Adult Site)
1. Open the AceNNN **Dashboard → Blocklist & Friction**.
2. Add `example.com` under **Custom Domains**.
3. Open a new tab and visit `https://example.com` — AceNNN immediately redirects you to the Pattern-Interrupt page.
4. Click **I did it!** or **Close this tab**, then remove `example.com` when done testing.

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
   - Packs domains into compact `declarativeNetRequest` `requestDomains` chunks (adapting automatically to Firefox's 5,000 and Chrome's 30,000 dynamic rule limits) and preserves cached lists if offline.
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
npm run build     # Build unpacked targets into dist/chrome/ and dist/firefox/
npm run package   # Build unpacked targets + .zip (Chrome) and .xpi (Firefox) archives
npm test          # Run Node built-in unit & manifest integrity tests
```

Contributions are welcome! See [CONTRIBUTING.md](CONTRIBUTING.md) and [SECURITY.md](SECURITY.md).

## License

[MIT](LICENSE)

# AceNNN (v0.1.0)

**Free, open-source, 100% local-first anti-shame browser extension** for **Chrome, Brave, Edge, and Firefox** that breaks autopilot urges with light-hearted humor and nudges you toward a 30-second positive habit.

Zero accounts. Zero central servers. Zero tracking. **Zero developer maintenance required.**

---

## Self-Sufficient Architecture (No Developer Maintenance Needed)

AceNNN v0.1.0 separates the extension engine from content & blocklists so the tool stays fresh forever even without app updates:

1. **Multi-Source Community Blocklists (Auto-Updating):**
   - Automatically syncs on a configurable schedule (24h / 3d / 7d) directly from open community lists:
     - **StevenBlack Porn Hosts** (`raw.githubusercontent.com`)
     - **HaGeZi NSFW Domains** (`raw.githubusercontent.com`)
     - **OISD NSFW List** (`nsfw.oisd.nl` with automatic GitHub mirror failover)
   - Users can add or toggle **any custom blocklist URL** (Hosts `0.0.0.0`, Adblock `||domain^`, Wildcard `*.domain`, or plain domain lists) directly in the Dashboard.
   - Packs tens of thousands of domains into compact `declarativeNetRequest` `requestDomains` chunks, automatically adapting to **Firefox (5,000 dynamic rules)** and **Chrome (30,000 dynamic rules)**, while preserving stale cache if offline.
2. **Multi-Source SFW Meme Engine:**
   - **Built-in Offline SVG Pack:** 8 original illustrated anti-shame memes that always work offline.
   - **Community SFW Feeds:** Auto-syncs safe-for-work wholesome/motivation/cat memes via `meme-api.com` (strictly filtering out `nsfw` / `spoiler` posts and non-HTTPS links), with automatic offline SVG fallback if an image fails to load.
   - **Open JSON Meme Packs & Offline Custom Memes:** Subscribe to any public JSON meme pack URL or add your own reminders/images locally inside your browser.

---

## Build & Install (Chrome, Brave, Edge & Firefox)

Requires Node.js >= 18 (zero external npm dependencies):

```bash
npm run build
```

This generates clean browser-specific Manifest V3 builds in `dist/`:
- `dist/chrome/` — Chromium browsers (Chrome, Brave, Edge)
- `dist/firefox/` — Firefox (121+)

### Chrome / Brave / Edge
1. Open `chrome://extensions` (or `brave://extensions` / `edge://extensions`).
2. Enable **Developer mode** (top-right).
3. Click **Load unpacked** and select `dist/chrome/` (or `extension/` directly).
4. Click **Details** → enable **Allow in Incognito** (recommended).

### Firefox (Temporary or Self-Signed)
1. Open `about:debugging#/runtime/this-firefox`.
2. Click **Load Temporary Add-on...** and select `dist/firefox/manifest.json`.
   *(Note: Temporary add-ons unload when Firefox closes. For permanent installation, package `dist/firefox/` as an `.xpi` and sign it via Mozilla AMO or use Firefox Developer Edition / Nightly with `xpinstall.signatures.required`.)*
3. **Important on Firefox:** Firefox MV3 treats `<all_urls>` host permissions as optional on install. Click **Enable Site Access** in the AceNNN popup, onboarding page, or Dashboard banner once so AceNNN can intercept and redirect blocked sites.
4. *(Recommended)* In `about:addons` → **AceNNN**, allow **Run in Private Windows**.

---

## Custom JSON Meme Pack Format

Any static JSON file hosted on GitHub Raw, Gist, or any `https://` endpoint works:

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

## Automated Tests

```bash
npm run build
npm test
```

---

## License

[MIT](LICENSE)

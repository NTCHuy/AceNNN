# Contributing to AceNNN

Thank you for helping make **AceNNN** better! Whether you're fixing a bug, improving accessibility, adding translations, or crafting new anti-shame SVG memes, every contribution is welcome.

## Guiding Principles

1. **100% Local-First Privacy:** Never introduce analytics, external fonts/CDNs, telemetry, or remote tracking.
2. **Zero External Runtime Dependencies:** Keep the extension dependency-free (`npm test` and `npm run build` rely only on Node.js ≥ 18).
3. **Anti-Shame Tone:** Copy, illustrations, and metrics must always be encouraging, light-hearted, and free of guilt or judgment.
4. **Cross-Browser Parity:** Features must work on both Chromium (`dist/chrome/`) and Firefox (`dist/firefox/`) using [browser-api.js](extension/lib/browser-api.js).

## Local Development Setup

```bash
git clone https://github.com/NTCHuy/AceNNN.git
cd AceNNN
npm run build
npm test
```

- Load `dist/chrome/` via `chrome://extensions` (**Load unpacked**) or `dist/firefox/manifest.json` via `about:debugging`.
- Run syntax checks across all JS files before committing:
  ```bash
  for f in scripts/*.mjs extension/*.js extension/lib/*.js extension/pages/*.js; do node --check "$f"; done
  ```

## Adding Translations or Built-in SVG Memes

- **Languages:** Add or refine keys in [extension/lib/i18n.js](extension/lib/i18n.js) and presets in [extension/lib/presets.js](extension/lib/presets.js).
- **SVG Memes:** Keep built-in SVGs self-contained (no external `<image>` links), use `viewBox="0 0 640 360"`, and provide both `en` and `vi` text in [extension/lib/memes.js](extension/lib/memes.js).

## Submitting a Pull Request

1. Fork the repository and create a topic branch from `main`.
2. Ensure `npm run build` and `npm test` pass with zero failures.
3. Open a Pull Request describing what changed and why.

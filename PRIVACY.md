# Privacy Policy

**AceNNN collects zero personal data.**

## Browser Extension (`extension/`)

All of the following are stored exclusively inside your browser's `storage.local` and never leave your machine:
- Selected hobbies, 30-second micro-actions, and If–Then plans
- Language, theme, strict-window hours, and custom domain entries
- Cumulative resilience counters and optional 1-tap CBT trigger check-ins
- User-created custom memes and locally cached blocklist/meme feeds

You can inspect, export (`JSON`), import, or permanently delete all local data anytime in **Dashboard → Backup & Privacy**.

### What the Extension Never Collects or Stores
- **No browsing history:** Domain matching runs inside the browser's built-in `declarativeNetRequest` engine. AceNNN never reads, logs, or stores the URLs you visit—even when a block triggers.
- **No accounts or telemetry:** There is no AceNNN backend server, analytics SDK, or crash reporter.

### Optional Network Requests (Community Sync)
When enabled by you (or configured via default community sources), the extension's background worker makes direct `GET` requests solely to fetch:
1. Public community blocklist text files (e.g., StevenBlack, HaGeZi, OISD, or URLs you add)
2. Public SFW meme JSON feeds (e.g., `meme-api.com` or JSON pack URLs you add)

These requests contain no user identifiers, cookies, or browsing history, and can be disabled individually or globally at any time in the Dashboard.

---

## Android Panic Rescue App (`android/`)

- **100% Local-First JSON Storage:** All stats, hobbies, trigger check-ins, and custom gallery images are stored privately inside the app's sandboxed `filesDir` (never backed up to cloud via `android:allowBackup="false"`).
- **Strict Hardware-Key-Only Accessibility:** `PanicAccessibilityService` declares `android:canRetrieveWindowContent="false"` and only listens to `flagRequestFilterKeyEvents` (Volume Up / Volume Down). It **cannot** read screen text, keystrokes in text boxes, notifications, or passwords.
- **Privacy-Scoped Hobby App Picker:** Uses `<queries>` with `ACTION_MAIN` / `CATEGORY_LAUNCHER` instead of `QUERY_ALL_PACKAGES`.
- **Optional Internet Usage:** Online SFW meme feeds default to **OFF** on Android and only make `GET` requests when explicitly enabled and synced by you.

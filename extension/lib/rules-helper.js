export const REDIRECT_EXTENSION_PATH = "/pages/redirect.html";
export const CUSTOM_RULE_ID_START = 10001;
export const SYNCED_RULE_ID_START = 20001;
export const MAX_CUSTOM_DOMAINS = 500;

const HOSTNAME_REGEX = /^(?:[a-z0-9](?:[a-z0-9-]{0,61}[a-z0-9])?\.)+[a-z]{2,63}$/;
const textEncoder = new TextEncoder();

/**
 * Normalizes a user-entered URL or hostname into a clean lowercase domain.
 * Returns null if the input is invalid or unsafe to block (e.g. localhost).
 */
export function normalizeDomain(rawInput) {
  if (typeof rawInput !== "string") return null;
  let trimmed = rawInput.trim().toLowerCase();
  if (!trimmed) return null;

  // Strip protocol if present
  trimmed = trimmed.replace(/^[a-z][a-z0-9+.-]*:\/\//, "");
  // Strip path, query, hash
  trimmed = trimmed.split(/[/?#]/)[0];
  // Strip port
  trimmed = trimmed.split(":")[0];
  // Strip leading dots or www.
  trimmed = trimmed.replace(/^\.+/, "").replace(/^www\./, "").replace(/\.+$/, "");

  if (!trimmed || trimmed === "localhost" || trimmed.endsWith(".local")) {
    return null;
  }

  if (!HOSTNAME_REGEX.test(trimmed)) {
    return null;
  }

  return trimmed;
}

/**
 * Builds Chrome/Firefox Manifest V3 declarativeNetRequest dynamic rules
 * that redirect top-level navigations on custom domains to AceNNN's local page.
 */
export function buildCustomBlockRules(domains = [], startId = CUSTOM_RULE_ID_START) {
  const unique = [];
  const seen = new Set();

  for (const entry of domains) {
    const normalized = normalizeDomain(entry);
    if (normalized && !seen.has(normalized)) {
      seen.add(normalized);
      unique.push(normalized);
      if (unique.length >= MAX_CUSTOM_DOMAINS) break;
    }
  }

  return unique.map((domain, index) => ({
    id: startId + index,
    priority: 1,
    action: {
      type: "redirect",
      redirect: {
        extensionPath: REDIRECT_EXTENSION_PATH,
      },
    },
    condition: {
      urlFilter: `||${domain}^`,
      resourceTypes: ["main_frame"],
    },
  }));
}

/**
 * Packs a large list of synced domains into chunked `requestDomains` rules,
 * staying well under Chrome's 2KB-per-rule limit and Firefox/Chrome dynamic rule quotas.
 */
export function buildChunkedBlockRules(domains = [], options = {}) {
  const {
    startId = SYNCED_RULE_ID_START,
    maxRules = 2000,
    maxRuleBytes = 1500,
    maxDomainsPerRule = 45,
    excludeSet = null,
  } = options;

  if (!Array.isArray(domains) || domains.length === 0 || maxRules <= 0) {
    return [];
  }

  const rules = [];
  const seen = new Set();
  let currentChunk = [];

  const createRule = (id, chunk) => ({
    id,
    priority: 1,
    action: {
      type: "redirect",
      redirect: {
        extensionPath: REDIRECT_EXTENSION_PATH,
      },
    },
    condition: {
      requestDomains: chunk,
      resourceTypes: ["main_frame"],
    },
  });

  const flushChunk = () => {
    if (currentChunk.length === 0 || rules.length >= maxRules) return;
    rules.push(createRule(startId + rules.length, currentChunk));
    currentChunk = [];
  };

  for (let i = 0; i < domains.length; i += 1) {
    if (rules.length >= maxRules) break;

    const domain = normalizeDomain(domains[i]);
    if (!domain || seen.has(domain) || (excludeSet && excludeSet.has(domain))) {
      continue;
    }
    seen.add(domain);

    const candidateChunk = [...currentChunk, domain];
    const candidateRule = createRule(startId + rules.length, candidateChunk);
    const byteSize = textEncoder.encode(JSON.stringify(candidateRule)).length;

    if (
      currentChunk.length > 0 &&
      (candidateChunk.length > maxDomainsPerRule || byteSize > maxRuleBytes)
    ) {
      flushChunk();
      if (rules.length >= maxRules) break;
      currentChunk = [domain];
    } else {
      currentChunk = candidateChunk;
    }
  }

  flushChunk();
  return rules;
}

/**
 * Checks whether the current local time falls inside the user's strict window.
 * Supports both overnight windows (e.g., 22 -> 6) and daytime windows (e.g., 9 -> 17).
 */
export function isInStrictWindow(strictWindow, now = new Date()) {
  if (!strictWindow || !strictWindow.enabled) return false;
  const start = Number(strictWindow.startHour);
  const end = Number(strictWindow.endHour);
  if (!Number.isFinite(start) || !Number.isFinite(end)) return false;
  if (start === end) return true; // 24-hour strict window

  const hour = now.getHours();
  if (start < end) {
    return hour >= start && hour < end;
  }
  // Overnight window (e.g., 22 to 6)
  return hour >= start || hour < end;
}

/**
 * Checks whether a temporary mindful pause is currently active.
 */
export function isPauseActive(pausedUntil, nowMs = Date.now()) {
  if (!pausedUntil || typeof pausedUntil !== "number") return false;
  return pausedUntil > nowMs;
}

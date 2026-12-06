import { normalizeDomain } from "./rules-helper.js";

export const DEFAULT_BLOCKLIST_SOURCES = [
  {
    id: "stevenblack-porn",
    name: "StevenBlack Porn Hosts",
    url: "https://raw.githubusercontent.com/StevenBlack/hosts/master/alternates/porn/hosts",
    enabled: true,
    builtIn: true,
  },
  {
    id: "hagezi-nsfw",
    name: "HaGeZi NSFW Domains",
    url: "https://raw.githubusercontent.com/hagezi/dns-blocklists/main/domains/nsfw.txt",
    enabled: true,
    builtIn: true,
  },
  {
    id: "oisd-nsfw",
    name: "OISD NSFW List",
    url: "https://nsfw.oisd.nl/domainswild2",
    fallbackUrl:
      "https://raw.githubusercontent.com/sjhgvr/oisd/refs/heads/main/domainswild2_nsfw.txt",
    enabled: true,
    builtIn: true,
  },
];

const HOSTS_PREFIXES = new Set(["0.0.0.0", "127.0.0.1", "::1", "::"]);

/**
 * Parses hosts files, Adblock/AdGuard rules (||domain^), wildcard (*.domain),
 * and plain domain lists into deduplicated normalized domains.
 */
export function parseBlocklistText(rawText, maxDomains = 60000) {
  if (typeof rawText !== "string" || !rawText) return [];

  const seen = new Set();
  const result = [];
  const lines = rawText.split(/\r?\n/);

  for (let i = 0; i < lines.length; i += 1) {
    if (result.length >= maxDomains) break;

    let line = lines[i].trim();
    if (!line) continue;

    // Skip comment or metadata lines
    const firstChar = line[0];
    if (
      firstChar === "#" ||
      firstChar === "!" ||
      firstChar === ";" ||
      firstChar === "[" ||
      line.startsWith("@@")
    ) {
      continue;
    }

    // Strip inline comments
    const hashIdx = line.indexOf("#");
    if (hashIdx >= 0) {
      line = line.slice(0, hashIdx).trim();
      if (!line) continue;
    }

    let candidate = line;

    // Hosts format: e.g. "0.0.0.0 example.com" or "127.0.0.1 example.com"
    const parts = line.split(/\s+/);
    if (parts.length >= 2 && HOSTS_PREFIXES.has(parts[0])) {
      candidate = parts[1];
    } else if (line.startsWith("||")) {
      // Adblock / AdGuard format: "||example.com^" or "||example.com^$all"
      candidate = line.slice(2).split(/[\^$/|]/)[0];
    } else {
      // Wildcard / plain domain format: "*.example.com" or ".example.com"
      if (candidate.startsWith("*.")) {
        candidate = candidate.slice(2);
      }
      candidate = candidate.split(/[\^$/\s]/)[0];
    }

    const domain = normalizeDomain(candidate);
    if (!domain || seen.has(domain)) continue;

    seen.add(domain);
    result.push(domain);
  }

  return result;
}

async function fetchTextWithTimeout(url, fetchImpl, timeoutMs = 20000) {
  const controller =
    typeof AbortController !== "undefined" ? new AbortController() : null;
  const timer =
    controller && typeof setTimeout === "function"
      ? setTimeout(() => controller.abort(), timeoutMs)
      : null;

  try {
    const res = await fetchImpl(
      url,
      controller ? { signal: controller.signal, cache: "no-store" } : { cache: "no-store" }
    );
    if (!res || !res.ok) {
      throw new Error(`HTTP ${res?.status ?? "error"}`);
    }
    return await res.text();
  } finally {
    if (timer) clearTimeout(timer);
  }
}

export async function fetchBlocklistSource(source, fetchImpl = globalThis.fetch) {
  if (!source?.url) {
    return { ok: false, domains: [], count: 0, usedUrl: null, error: "Missing URL" };
  }
  if (typeof fetchImpl !== "function") {
    return {
      ok: false,
      domains: [],
      count: 0,
      usedUrl: source.url,
      error: "Fetch unavailable",
    };
  }

  const urls = [source.url];
  if (source.fallbackUrl && source.fallbackUrl !== source.url) {
    urls.push(source.fallbackUrl);
  }

  let lastError = null;
  for (const url of urls) {
    try {
      const text = await fetchTextWithTimeout(url, fetchImpl);
      const domains = parseBlocklistText(text);
      if (domains.length === 0) {
        throw new Error("Empty or unrecognized domain list");
      }
      return {
        ok: true,
        domains,
        count: domains.length,
        usedUrl: url,
        error: null,
      };
    } catch (err) {
      lastError = err?.message || "Fetch failed";
    }
  }

  return {
    ok: false,
    domains: [],
    count: 0,
    usedUrl: source.url,
    error: lastError || "Fetch failed",
  };
}

export async function syncAllBlocklistSources(sources = [], options = {}) {
  const {
    previousCache = {},
    maxTotalDomains = 50000,
    fetchImpl = globalThis.fetch,
  } = options;

  const prevPerSource = previousCache?.perSourceDomains || {};
  const enabledSources = (sources || []).filter((s) => s && s.enabled !== false);

  const settled = await Promise.allSettled(
    enabledSources.map((src) => fetchBlocklistSource(src, fetchImpl))
  );

  const perSourceDomains = {};
  const sourceStatuses = {};
  const nowIso = new Date().toISOString();

  for (let i = 0; i < enabledSources.length; i += 1) {
    const src = enabledSources[i];
    const outcome = settled[i];
    const res =
      outcome.status === "fulfilled"
        ? outcome.value
        : { ok: false, domains: [], error: outcome.reason?.message || "Sync error" };

    if (res.ok) {
      perSourceDomains[src.id] = res.domains;
      sourceStatuses[src.id] = {
        ok: true,
        count: res.domains.length,
        usedUrl: res.usedUrl,
        syncedAt: nowIso,
        error: null,
      };
    } else {
      const fallbackDomains = Array.isArray(prevPerSource[src.id])
        ? prevPerSource[src.id]
        : [];
      perSourceDomains[src.id] = fallbackDomains;
      sourceStatuses[src.id] = {
        ok: false,
        count: fallbackDomains.length,
        usedUrl: src.url,
        syncedAt: previousCache?.sourceStatuses?.[src.id]?.syncedAt || null,
        error: res.error || "Sync failed",
      };
    }
  }

  // Merge and deduplicate in source order
  const merged = [];
  const seen = new Set();
  for (const src of enabledSources) {
    const list = perSourceDomains[src.id] || [];
    for (const domain of list) {
      if (merged.length >= maxTotalDomains) break;
      if (!seen.has(domain)) {
        seen.add(domain);
        merged.push(domain);
      }
    }
    if (merged.length >= maxTotalDomains) break;
  }

  return {
    domains: merged,
    perSourceDomains,
    sourceStatuses,
    totalCount: merged.length,
    syncedAt: nowIso,
  };
}

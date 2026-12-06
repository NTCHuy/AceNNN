import { describe, it } from "node:test";
import assert from "node:assert/strict";
import {
  DEFAULT_BLOCKLIST_SOURCES,
  parseBlocklistText,
  fetchBlocklistSource,
  syncAllBlocklistSources,
} from "../extension/lib/blocklist-sources.js";

describe("parseBlocklistText", () => {
  it("parses hosts, adblock, wildcard, and plain domain formats while ignoring comments and exceptions", () => {
    const sample = `
      # Comment line
      ! Adblock header
      [Adblock Plus 2.0]
      0.0.0.0 www.BadSite.com # inline comment
      127.0.0.1 another-site.org
      ||adblock-domain.net^
      ||with-options.io^$all
      @@||whitelisted.com^
      *.wildcard-site.co
      plain-domain.xyz
      localhost
      0.0.0.0 BadSite.com
    `;
    const domains = parseBlocklistText(sample);
    assert.deepEqual(domains, [
      "badsite.com",
      "another-site.org",
      "adblock-domain.net",
      "with-options.io",
      "wildcard-site.co",
      "plain-domain.xyz",
    ]);
  });

  it("respects maxDomains cap", () => {
    const sample = "a.com\nb.com\nc.com\nd.com";
    assert.deepEqual(parseBlocklistText(sample, 2), ["a.com", "b.com"]);
  });
});

describe("fetchBlocklistSource failover", () => {
  it("falls back to fallbackUrl when primary fails", async () => {
    const calls = [];
    const mockFetch = async (url) => {
      calls.push(url);
      if (url === "https://primary.test/list.txt") {
        return { ok: false, status: 503, text: async () => "" };
      }
      return { ok: true, status: 200, text: async () => "alpha.com\nbeta.com\n" };
    };

    const res = await fetchBlocklistSource(
      {
        id: "test",
        url: "https://primary.test/list.txt",
        fallbackUrl: "https://mirror.test/list.txt",
      },
      mockFetch
    );

    assert.equal(res.ok, true);
    assert.equal(res.usedUrl, "https://mirror.test/list.txt");
    assert.deepEqual(res.domains, ["alpha.com", "beta.com"]);
    assert.equal(calls.length, 2);
  });
});

describe("syncAllBlocklistSources", () => {
  it("merges multi-source domains and preserves stale cache when a source fails", async () => {
    assert.ok(DEFAULT_BLOCKLIST_SOURCES.length >= 3);

    const sources = [
      { id: "s1", url: "https://ok.test/list.txt", enabled: true },
      { id: "s2", url: "https://fail.test/list.txt", enabled: true },
    ];

    const mockFetch = async (url) => {
      if (url.includes("ok.test")) {
        return { ok: true, status: 200, text: async () => "one.com\ntwo.com" };
      }
      throw new Error("Network down");
    };

    const result = await syncAllBlocklistSources(sources, {
      previousCache: {
        perSourceDomains: {
          s2: ["cached-two.com", "two.com"],
        },
        sourceStatuses: {
          s2: { syncedAt: "2026-12-01T00:00:00.000Z" },
        },
      },
      fetchImpl: mockFetch,
    });

    assert.deepEqual(result.domains, ["one.com", "two.com", "cached-two.com"]);
    assert.equal(result.sourceStatuses.s1.ok, true);
    assert.equal(result.sourceStatuses.s2.ok, false);
    assert.equal(result.sourceStatuses.s2.count, 2);
    assert.equal(result.sourceStatuses.s2.syncedAt, "2026-12-01T00:00:00.000Z");
  });
});

import { describe, it } from "node:test";
import assert from "node:assert/strict";
import {
  normalizeDomain,
  buildCustomBlockRules,
  buildChunkedBlockRules,
  isInStrictWindow,
  isPauseActive,
  REDIRECT_EXTENSION_PATH,
  SYNCED_RULE_ID_START,
} from "../extension/lib/rules-helper.js";

describe("normalizeDomain", () => {
  it("normalizes full URLs, www prefixes, ports, and paths", () => {
    assert.equal(normalizeDomain("https://www.Example.COM:443/foo?bar=1"), "example.com");
    assert.equal(normalizeDomain("http://sub.reddit.com/r/test"), "sub.reddit.com");
    assert.equal(normalizeDomain("  x.com  "), "x.com");
  });

  it("rejects invalid inputs and local addresses", () => {
    assert.equal(normalizeDomain(""), null);
    assert.equal(normalizeDomain("localhost"), null);
    assert.equal(normalizeDomain("mybox.local"), null);
    assert.equal(normalizeDomain("not a domain"), null);
    assert.equal(normalizeDomain(null), null);
  });
});

describe("buildCustomBlockRules", () => {
  it("deduplicates domains and builds valid MV3 redirect rules", () => {
    const rules = buildCustomBlockRules(
      ["https://www.example.com/a", "example.com", "invalid", "x.com"],
      10001
    );
    assert.equal(rules.length, 2);
    assert.equal(rules[0].id, 10001);
    assert.equal(rules[0].condition.urlFilter, "||example.com^");
    assert.deepEqual(rules[0].condition.resourceTypes, ["main_frame"]);
    assert.equal(rules[0].action.type, "redirect");
    assert.equal(rules[0].action.redirect.extensionPath, REDIRECT_EXTENSION_PATH);
    assert.equal(rules[1].id, 10002);
    assert.equal(rules[1].condition.urlFilter, "||x.com^");
  });
});

describe("buildChunkedBlockRules", () => {
  it("packs domains into requestDomains chunks under Chrome 2KB rule limit and respects maxRules", () => {
    const domains = Array.from({ length: 120 }, (_, i) => `domain-number-${i}.example.com`);
    domains.push("excluded.com");

    const rules = buildChunkedBlockRules(domains, {
      startId: SYNCED_RULE_ID_START,
      maxRules: 10,
      maxRuleBytes: 1500,
      maxDomainsPerRule: 45,
      excludeSet: new Set(["excluded.com"]),
    });

    assert.ok(rules.length >= 3 && rules.length <= 10);
    assert.equal(rules[0].id, SYNCED_RULE_ID_START);

    const allPacked = rules.flatMap((r) => r.condition.requestDomains);
    assert.equal(allPacked.includes("excluded.com"), false);
    assert.equal(allPacked.length, 120);

    for (const rule of rules) {
      const byteSize = Buffer.byteLength(JSON.stringify(rule), "utf8");
      assert.ok(byteSize < 2048, `Rule too large: ${byteSize} bytes`);
      assert.ok(rule.condition.requestDomains.length > 0);
      assert.equal(rule.action.redirect.extensionPath, REDIRECT_EXTENSION_PATH);
    }
  });
});

describe("isInStrictWindow", () => {
  it("handles overnight windows correctly (22:00 - 06:00)", () => {
    const sw = { enabled: true, startHour: 22, endHour: 6 };
    assert.equal(isInStrictWindow(sw, new Date("2026-12-06T23:30:00")), true);
    assert.equal(isInStrictWindow(sw, new Date("2026-12-06T03:00:00")), true);
    assert.equal(isInStrictWindow(sw, new Date("2026-12-06T06:00:00")), false);
    assert.equal(isInStrictWindow(sw, new Date("2026-12-06T14:00:00")), false);
  });

  it("handles daytime windows correctly (09:00 - 17:00)", () => {
    const sw = { enabled: true, startHour: 9, endHour: 17 };
    assert.equal(isInStrictWindow(sw, new Date("2026-12-06T10:15:00")), true);
    assert.equal(isInStrictWindow(sw, new Date("2026-12-06T18:00:00")), false);
  });

  it("returns false when disabled", () => {
    const sw = { enabled: false, startHour: 22, endHour: 6 };
    assert.equal(isInStrictWindow(sw, new Date("2026-12-06T23:00:00")), false);
  });
});

describe("isPauseActive", () => {
  it("correctly evaluates pause expiry", () => {
    assert.equal(isPauseActive(null, 1000), false);
    assert.equal(isPauseActive(900, 1000), false);
    assert.equal(isPauseActive(2000, 1000), true);
  });
});

import { describe, it } from "node:test";
import assert from "node:assert/strict";
import fs from "node:fs";
import path from "node:path";

const EXT_DIR = path.resolve("extension");
const CHROME_DIST = path.resolve("dist/chrome");
const FIREFOX_DIST = path.resolve("dist/firefox");
const SAFARI_DIST = path.resolve("dist/safari");

describe("Manifest V3 & Static Blocklist Integrity", () => {
  const manifestPath = path.join(EXT_DIR, "manifest.json");
  const manifest = JSON.parse(fs.readFileSync(manifestPath, "utf8"));

  it("defines valid Manifest V3 metadata for v0.4.4", () => {
    assert.equal(manifest.manifest_version, 3);
    assert.equal(manifest.name, "AceNNN");
    assert.equal(manifest.version, "0.4.4");
    assert.ok(manifest.permissions.includes("declarativeNetRequest"));
    assert.ok(manifest.permissions.includes("storage"));
    assert.ok(manifest.permissions.includes("alarms"));
  });

  it("references existing icons, pages, service worker, and rulesets", () => {
    for (const iconPath of Object.values(manifest.icons)) {
      assert.ok(
        fs.existsSync(path.join(EXT_DIR, iconPath)),
        `Missing icon: ${iconPath}`
      );
    }
    assert.ok(fs.existsSync(path.join(EXT_DIR, manifest.action.default_popup)));
    assert.ok(fs.existsSync(path.join(EXT_DIR, manifest.background.service_worker)));
    assert.ok(fs.existsSync(path.join(EXT_DIR, manifest.options_page)));

    for (const resource of manifest.web_accessible_resources[0].resources) {
      assert.ok(
        fs.existsSync(path.join(EXT_DIR, resource)),
        `Missing web_accessible_resource: ${resource}`
      );
    }

    for (const rs of manifest.declarative_net_request.rule_resources) {
      assert.ok(
        fs.existsSync(path.join(EXT_DIR, rs.path)),
        `Missing ruleset: ${rs.path}`
      );
    }
  });

  it("contains valid static DNR rules with unique positive integer IDs", () => {
    const rulesPath = path.join(EXT_DIR, "rules/default-blocklist.json");
    const rules = JSON.parse(fs.readFileSync(rulesPath, "utf8"));
    assert.ok(Array.isArray(rules) && rules.length >= 20);

    const ids = new Set();
    for (const rule of rules) {
      assert.ok(Number.isInteger(rule.id) && rule.id > 0);
      assert.ok(!ids.has(rule.id), `Duplicate rule ID: ${rule.id}`);
      ids.add(rule.id);
      assert.equal(rule.action.type, "redirect");
      assert.equal(rule.action.redirect.extensionPath, "/pages/redirect.html");
      assert.deepEqual(rule.condition.resourceTypes, ["main_frame"]);
      assert.match(rule.condition.urlFilter, /^\|\|[a-z0-9.-]+\^$/);
    }
  });

  it("produces clean Chrome, Firefox (Desktop & Android), and Safari manifests in dist/", () => {
    assert.ok(fs.existsSync(path.join(CHROME_DIST, "manifest.json")), "Run npm run build first");
    assert.ok(fs.existsSync(path.join(FIREFOX_DIST, "manifest.json")), "Run npm run build first");
    assert.ok(fs.existsSync(path.join(SAFARI_DIST, "manifest.json")), "Run npm run build first");

    const chromeManifest = JSON.parse(
      fs.readFileSync(path.join(CHROME_DIST, "manifest.json"), "utf8")
    );
    assert.equal(chromeManifest.background.service_worker, "background.js");
    assert.equal(chromeManifest.background.scripts, undefined);
    assert.equal(chromeManifest.browser_specific_settings, undefined);

    const firefoxManifest = JSON.parse(
      fs.readFileSync(path.join(FIREFOX_DIST, "manifest.json"), "utf8")
    );
    assert.deepEqual(firefoxManifest.background.scripts, ["background.js"]);
    assert.equal(firefoxManifest.background.type, "module");
    assert.equal(firefoxManifest.background.service_worker, undefined);
    assert.equal(firefoxManifest.browser_specific_settings?.gecko?.id, "acennn@acennn.org");
    assert.equal(
      firefoxManifest.browser_specific_settings?.gecko?.strict_min_version,
      "140.0"
    );
    assert.deepEqual(
      firefoxManifest.browser_specific_settings?.gecko?.data_collection_permissions,
      { required: ["none"] }
    );
    assert.equal(
      firefoxManifest.browser_specific_settings?.gecko_android?.strict_min_version,
      "142.0"
    );
    assert.equal(firefoxManifest.options_ui?.page, "pages/dashboard.html");

    const safariManifest = JSON.parse(
      fs.readFileSync(path.join(SAFARI_DIST, "manifest.json"), "utf8")
    );
    assert.equal(safariManifest.background.service_worker, "background.js");
    assert.equal(safariManifest.background.type, "module");
    assert.equal(safariManifest.options_ui?.page, "pages/dashboard.html");
    assert.equal(safariManifest.options_page, undefined);
    assert.equal(safariManifest.browser_specific_settings, undefined);
  });

  it("contains zero unsafe innerHTML/outerHTML/insertAdjacentHTML usages in extension JS", () => {
    const jsFiles = [];
    const walk = (dir) => {
      for (const entry of fs.readdirSync(dir, { withFileTypes: true })) {
        const full = path.join(dir, entry.name);
        if (entry.isDirectory()) walk(full);
        else if (entry.name.endsWith(".js")) jsFiles.push(full);
      }
    };
    walk(EXT_DIR);

    for (const file of jsFiles) {
      const content = fs.readFileSync(file, "utf8");
      assert.equal(
        /\b(innerHTML|outerHTML|insertAdjacentHTML)\b/.test(content),
        false,
        `Unsafe HTML sink found in ${path.relative(EXT_DIR, file)}`
      );
    }
  });
});

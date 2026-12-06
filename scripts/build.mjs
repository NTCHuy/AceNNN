import fs from "node:fs";
import path from "node:path";
import { spawnSync } from "node:child_process";

const ROOT = process.cwd();
const SRC_DIR = path.join(ROOT, "extension");
const DIST_DIR = path.join(ROOT, "dist");
const CHROME_DIR = path.join(DIST_DIR, "chrome");
const FIREFOX_DIR = path.join(DIST_DIR, "firefox");
const SAFARI_DIR = path.join(DIST_DIR, "safari");
const shouldZip = process.argv.includes("--zip");

const baseManifest = JSON.parse(
  fs.readFileSync(path.join(SRC_DIR, "manifest.json"), "utf8")
);

function resetDir(dir) {
  fs.rmSync(dir, { recursive: true, force: true });
  fs.mkdirSync(dir, { recursive: true });
}

function copyTree(src, dest) {
  fs.cpSync(src, dest, { recursive: true });
}

function buildChromeManifest(manifest) {
  const out = structuredClone(manifest);
  out.background = {
    service_worker: "background.js",
    type: "module",
  };
  out.options_page = "pages/dashboard.html";
  delete out.options_ui;
  delete out.browser_specific_settings;
  return out;
}

function buildFirefoxManifest(manifest) {
  const out = structuredClone(manifest);
  out.background = {
    scripts: ["background.js"],
    type: "module",
  };
  delete out.options_page;
  out.options_ui = {
    page: "pages/dashboard.html",
    open_in_tab: true,
  };
  out.browser_specific_settings = {
    gecko: {
      id: "acennn@acennn.org",
      strict_min_version: "140.0",
      data_collection_permissions: {
        required: ["none"],
      },
    },
    gecko_android: {
      strict_min_version: "142.0",
    },
  };
  return out;
}

function buildSafariManifest(manifest) {
  const out = structuredClone(manifest);
  out.background = {
    service_worker: "background.js",
    type: "module",
  };
  delete out.options_page;
  out.options_ui = {
    page: "pages/dashboard.html",
    open_in_tab: true,
  };
  delete out.browser_specific_settings;
  return out;
}

function createZipArchive(sourceDir, outArchivePath) {
  const pyScript = `
import os, sys, zipfile
src, out_path = sys.argv[1], sys.argv[2]
with zipfile.ZipFile(out_path, "w", zipfile.ZIP_DEFLATED) as zf:
    for root, _, files in os.walk(src):
        for name in sorted(files):
            full = os.path.join(root, name)
            rel = os.path.relpath(full, src).replace(os.sep, "/")
            zf.write(full, rel)
`;
  const res = spawnSync("python3", ["-c", pyScript, sourceDir, outArchivePath], {
    encoding: "utf8",
  });
  if (res.status === 0) return;

  const zipRes = spawnSync("zip", ["-rq", outArchivePath, "."], {
    cwd: sourceDir,
    encoding: "utf8",
  });
  if (zipRes.status !== 0) {
    throw new Error(
      `Failed to create archive ${outArchivePath}: ${res.stderr || zipRes.stderr}`
    );
  }
}

resetDir(CHROME_DIR);
resetDir(FIREFOX_DIR);
resetDir(SAFARI_DIR);

copyTree(SRC_DIR, CHROME_DIR);
copyTree(SRC_DIR, FIREFOX_DIR);
copyTree(SRC_DIR, SAFARI_DIR);

fs.writeFileSync(
  path.join(CHROME_DIR, "manifest.json"),
  JSON.stringify(buildChromeManifest(baseManifest), null, 2) + "\n",
  "utf8"
);

fs.writeFileSync(
  path.join(FIREFOX_DIR, "manifest.json"),
  JSON.stringify(buildFirefoxManifest(baseManifest), null, 2) + "\n",
  "utf8"
);

fs.writeFileSync(
  path.join(SAFARI_DIR, "manifest.json"),
  JSON.stringify(buildSafariManifest(baseManifest), null, 2) + "\n",
  "utf8"
);

console.log("Built AceNNN targets:");
console.log(` - Chrome/Edge/Brave & Android Chromium: ${CHROME_DIR}`);
console.log(` - Firefox (Desktop & Android):          ${FIREFOX_DIR}`);
console.log(` - Safari (macOS & iOS Web Extension):   ${SAFARI_DIR}`);

if (shouldZip) {
  const version = baseManifest.version || "0.2.0";
  const chromeZip = path.join(DIST_DIR, `acennn-chrome-v${version}.zip`);
  const firefoxXpi = path.join(DIST_DIR, `acennn-firefox-v${version}.xpi`);
  const safariZip = path.join(DIST_DIR, `acennn-safari-v${version}.zip`);
  createZipArchive(CHROME_DIR, chromeZip);
  createZipArchive(FIREFOX_DIR, firefoxXpi);
  createZipArchive(SAFARI_DIR, safariZip);
  console.log("Packaged release archives:");
  console.log(` - ${chromeZip}`);
  console.log(` - ${firefoxXpi}`);
  console.log(` - ${safariZip}`);
}

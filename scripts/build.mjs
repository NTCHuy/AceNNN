import fs from "node:fs";
import path from "node:path";

const ROOT = process.cwd();
const SRC_DIR = path.join(ROOT, "extension");
const DIST_DIR = path.join(ROOT, "dist");
const CHROME_DIR = path.join(DIST_DIR, "chrome");
const FIREFOX_DIR = path.join(DIST_DIR, "firefox");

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
      strict_min_version: "121.0",
    },
  };
  return out;
}

resetDir(CHROME_DIR);
resetDir(FIREFOX_DIR);

copyTree(SRC_DIR, CHROME_DIR);
copyTree(SRC_DIR, FIREFOX_DIR);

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

console.log("Built AceNNN targets:");
console.log(` - Chrome/Edge/Brave: ${CHROME_DIR}`);
console.log(` - Firefox:           ${FIREFOX_DIR}`);

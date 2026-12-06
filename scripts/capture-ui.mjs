import http from "node:http";
import fs from "node:fs";
import path from "node:path";
import os from "node:os";
import { spawn } from "node:child_process";

const ROOT = process.cwd();
const EXT_DIR = path.join(ROOT, "extension");
const SCRATCH_BASE =
  process.env.CAPTURE_OUT_DIR || path.join(ROOT, "tmp-screenshots");

const MIME_TYPES = {
  ".html": "text/html; charset=utf-8",
  ".css": "text/css; charset=utf-8",
  ".js": "application/javascript; charset=utf-8",
  ".json": "application/json; charset=utf-8",
  ".png": "image/png",
  ".svg": "image/svg+xml",
};

const TARGETS = {
  "redirect": { size: "1280,820", path: "pages/redirect.html?preview=1" },
  "redirect-laptop": { size: "1366,650", path: "pages/redirect.html?preview=1" },
  "redirect-tall-img": { size: "1366,650", path: "pages/redirect.html?preview=1&demoTallImg=1" },
  "redirect-light": { size: "1280,820", path: "pages/redirect.html?preview=1&theme=light" },
  "redirect-mobile": { size: "760,900", path: "pages/redirect.html?preview=1" },
  "redirect-vi": { size: "1280,820", path: "pages/redirect.html?preview=1&lang=vi" },
  "onboarding-step1": { size: "1280,820", path: "pages/onboarding.html?step=1" },
  "onboarding-step2": { size: "1280,820", path: "pages/onboarding.html?step=2" },
  "onboarding-step3": { size: "1280,820", path: "pages/onboarding.html?step=3" },
  "onboarding-step4": { size: "1280,820", path: "pages/onboarding.html?step=4" },
  "onboarding-step1-vi": { size: "1280,820", path: "pages/onboarding.html?step=1&lang=vi" },
  "onboarding-step2-vi": { size: "1280,820", path: "pages/onboarding.html?step=2&lang=vi" },
  "popup": { size: "360,540", path: "pages/popup.html" },
  "popup-vi": { size: "360,540", path: "pages/popup.html?lang=vi" },
  "dashboard": { size: "1280,820", path: "pages/dashboard.html" },
  "dashboard-memes": { size: "1280,820", path: "pages/dashboard.html?tab=memes" },
  "dashboard-protection": { size: "1280,820", path: "pages/dashboard.html?tab=protection" },
  "dashboard-vi": { size: "1280,820", path: "pages/dashboard.html?lang=vi" },
  "mobile-redirect": { size: "390,844", path: "pages/redirect.html?preview=1" },
  "mobile-redirect-tall": { size: "390,844", path: "pages/redirect.html?preview=1&demoTallImg=1" },
  "mobile-onboarding-1": { size: "390,844", path: "pages/onboarding.html?step=1" },
  "mobile-onboarding-2": { size: "390,844", path: "pages/onboarding.html?step=2" },
  "mobile-popup": { size: "390,680", path: "pages/popup.html" },
  "mobile-dashboard": { size: "390,844", path: "pages/dashboard.html" },
};

const ITER_PRESETS = {
  "1": ["redirect", "redirect-mobile", "onboarding-step1", "dashboard"],
  "2": ["onboarding-step1", "onboarding-step2", "onboarding-step3", "onboarding-step4", "redirect"],
  "3": ["popup", "dashboard", "dashboard-memes", "dashboard-protection", "redirect"],
  "4": ["redirect", "redirect-mobile", "redirect-vi", "onboarding-step1-vi", "onboarding-step2-vi", "popup-vi", "dashboard-vi"],
  "5": ["onboarding-step1", "onboarding-step2", "redirect", "redirect-light", "redirect-vi", "popup", "dashboard", "dashboard-vi"],
  "mobile": ["mobile-redirect", "mobile-redirect-tall", "mobile-onboarding-1", "mobile-onboarding-2", "mobile-popup", "mobile-dashboard"],
};

const iterNum = process.argv[2] || "1";
const filterArg = process.argv[3];
const targetNames = filterArg
  ? filterArg.split(",")
  : ITER_PRESETS[iterNum] || ["redirect", "onboarding-step1", "popup", "dashboard"];

const outDir = path.join(SCRATCH_BASE, `iter-${iterNum}`);
fs.mkdirSync(outDir, { recursive: true });

const server = http.createServer((req, res) => {
  const urlPath = (req.url || "/").split("?")[0];
  const safePath = path.normalize(urlPath).replace(/^(\.\.[/\\])+/, "");
  let filePath = path.join(EXT_DIR, safePath === "/" ? "pages/dashboard.html" : safePath);
  if (!fs.existsSync(filePath) || fs.statSync(filePath).isDirectory()) {
    res.writeHead(404);
    res.end("Not found");
    return;
  }
  const ext = path.extname(filePath).toLowerCase();
  res.writeHead(200, { "Content-Type": MIME_TYPES[ext] || "application/octet-stream" });
  fs.createReadStream(filePath).pipe(res);
});

await new Promise((resolve) => server.listen(0, "127.0.0.1", resolve));
const { port } = server.address();

const tempHome = fs.mkdtempSync(path.join(os.tmpdir(), "acennn_ff_"));
const profDir = path.join(tempHome, "profile");
fs.mkdirSync(profDir, { recursive: true });

const env = {
  ...process.env,
  HOME: tempHome,
  XDG_CONFIG_HOME: path.join(tempHome, ".config"),
  XDG_CACHE_HOME: path.join(tempHome, ".cache"),
};

function runFirefoxScreenshot(args, env, timeoutMs = 30000) {
  return new Promise((resolve) => {
    const child = spawn("firefox", args, { env, stdio: ["ignore", "pipe", "pipe"] });
    let stderr = "";
    child.stderr.on("data", (d) => {
      stderr += d.toString();
    });
    const timer = setTimeout(() => {
      child.kill("SIGKILL");
      resolve({ status: "timeout", stderr });
    }, timeoutMs);
    child.on("close", (code) => {
      clearTimeout(timer);
      resolve({ status: code, stderr });
    });
  });
}

try {
  for (const name of targetNames) {
    const spec = TARGETS[name];
    if (!spec) {
      console.warn(`Unknown target: ${name}`);
      continue;
    }
    const outFile = path.join(outDir, `${name}.png`);
    const url = `http://127.0.0.1:${port}/${spec.path}`;
    const res = await runFirefoxScreenshot(
      [
        "--headless",
        "--no-remote",
        "--profile",
        profDir,
        `--window-size=${spec.size}`,
        `--screenshot=${outFile}`,
        url,
      ],
      env
    );
    const size = fs.existsSync(outFile) ? fs.statSync(outFile).size : 0;
    console.log(`[iter-${iterNum}] ${name}.png -> rc=${res.status}, bytes=${size}`);
    if (size === 0 && res.stderr) {
      console.error(res.stderr.slice(-300));
    }
  }
} finally {
  server.close();
  fs.rmSync(tempHome, { recursive: true, force: true });
}

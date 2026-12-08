import { describe, it } from "node:test";
import assert from "node:assert/strict";
import fs from "node:fs";
import path from "node:path";
import { validateImportPayload } from "../extension/lib/storage.js";

const ANDROID_DIR = path.resolve("android");
const APP_DIR = path.join(ANDROID_DIR, "app");
const RES_DIR = path.join(APP_DIR, "src/main/res");

describe("Android Panic Rescue Project Integrity & Extension Interop", () => {
  it("contains Gradle scaffold, AndroidManifest, and resource configs", () => {
    const requiredFiles = [
      "settings.gradle.kts",
      "build.gradle.kts",
      "gradle.properties",
      "gradle/wrapper/gradle-wrapper.properties",
      "app/build.gradle.kts",
      "app/proguard-rules.pro",
      "app/src/main/AndroidManifest.xml",
      "app/src/main/res/xml/accessibility_service_config.xml",
      "app/src/main/res/xml/panic_widget_info.xml",
      "app/src/main/res/layout/widget_panic.xml",
      "app/src/main/res/values/strings.xml",
      "app/src/main/res/values/themes.xml",
      "app/src/main/res/values/colors.xml",
    ];

    for (const rel of requiredFiles) {
      assert.ok(
        fs.existsSync(path.join(ANDROID_DIR, rel)),
        `Missing Android project file: android/${rel}`
      );
    }
  });

  it("enforces strict privacy & stealth properties in AndroidManifest and accessibility XML", () => {
    const manifest = fs.readFileSync(
      path.join(APP_DIR, "src/main/AndroidManifest.xml"),
      "utf8"
    );
    const a11yXml = fs.readFileSync(
      path.join(RES_DIR, "xml/accessibility_service_config.xml"),
      "utf8"
    );

    assert.equal(
      manifest.includes("android.permission.QUERY_ALL_PACKAGES"),
      false,
      "Must not request broad QUERY_ALL_PACKAGES permission"
    );
    assert.ok(manifest.includes('android:name=".LauncherDefaultAlias"'));
    assert.ok(manifest.includes('android:name=".LauncherStealthAlias"'));
    assert.ok(manifest.includes('android:name=".PanicRescueActivity"'));
    assert.ok(manifest.includes('android:excludeFromRecents="true"'));
    assert.ok(manifest.includes('android:name=".PanicLauncherActivity"'));
    assert.ok(manifest.includes("android.permission.BIND_ACCESSIBILITY_SERVICE"));
    assert.ok(manifest.includes('android:stopWithTask="false"'));
    assert.ok(manifest.includes('android:foregroundServiceType="specialUse"'));
    assert.ok(manifest.includes("android.app.PROPERTY_SPECIAL_USE_FGS_SUBTYPE"));
    assert.ok(manifest.includes("android.permission.FOREGROUND_SERVICE_SPECIAL_USE"));
    assert.ok(manifest.includes("android.permission.BIND_QUICK_SETTINGS_TILE"));
    assert.ok(manifest.includes("android.appwidget.action.APPWIDGET_UPDATE"));

    assert.ok(
      a11yXml.includes('android:canRetrieveWindowContent="false"'),
      "Accessibility service must forbid reading screen content"
    );
    assert.ok(a11yXml.includes('android:canRequestFilterKeyEvents="true"'));
    assert.ok(a11yXml.includes("flagRequestFilterKeyEvents"));
  });

  it("ensures every @drawable, @mipmap, @xml, @layout, and @style reference exists", () => {
    const manifest = fs.readFileSync(
      path.join(APP_DIR, "src/main/AndroidManifest.xml"),
      "utf8"
    );
    const refs = [...manifest.matchAll(/@(drawable|mipmap|xml|layout)\/([a-z0-9_]+)/g)];
    for (const [, kind, name] of refs) {
      const folder = kind === "mipmap" ? "mipmap-anydpi-v26" : kind;
      assert.ok(
        fs.existsSync(path.join(RES_DIR, folder, `${name}.xml`)),
        `Missing resource referenced in manifest: @${kind}/${name}`
      );
    }

    const stringsXml = fs.readFileSync(path.join(RES_DIR, "values/strings.xml"), "utf8");
    const stringRefs = [...manifest.matchAll(/@string\/([a-z0-9_]+)/g)];
    for (const [, key] of stringRefs) {
      assert.ok(
        stringsXml.includes(`name="${key}"`),
        `Missing string key referenced in manifest: ${key}`
      );
    }
  });

  it("enforces Gradle build versions, F-Droid compliance, and v0.4.4 Android upgrades", () => {
    const appGradle = fs.readFileSync(path.join(APP_DIR, "build.gradle.kts"), "utf8");
    assert.ok(appGradle.includes("compileSdk = 34"));
    assert.ok(appGradle.includes("versionCode = 6"));
    assert.ok(appGradle.includes('versionName = "0.4.4"'));
    assert.ok(appGradle.includes("includeInApk = false"));
    assert.ok(appGradle.includes("includeInBundle = false"));
    assert.equal(
      appGradle.includes('signingConfigs.getByName("debug")'),
      false,
      "Release build must not fallback to debug keystore for F-Droid compliance"
    );
    assert.ok(appGradle.includes('kotlinCompilerExtensionVersion = "1.5.14"'));
    assert.ok(appGradle.includes("androidx.compose:compose-bom:2024.05.00"));
    assert.ok(appGradle.includes("androidx.core:core-ktx:1.13.1"));
    assert.ok(appGradle.includes("androidx.activity:activity-compose:1.9.0"));

    const rescueScreen = fs.readFileSync(
      path.join(APP_DIR, "src/main/java/org/acennn/android/ui/rescue/PanicRescueScreen.kt"),
      "utf8"
    );
    assert.equal(rescueScreen.includes("deepSurfToggleBtn"), false);
    assert.equal(rescueScreen.includes("onUrgeSurfed"), false);
    assert.equal(rescueScreen.includes('"✕"'), false, "Top-bar X close button must remain removed");
    assert.ok(rescueScreen.includes("resolveIfThenProfile"));

    const blockFitBoard = fs.readFileSync(
      path.join(APP_DIR, "src/main/java/org/acennn/android/ui/components/MiniBlockFitBoard.kt"),
      "utf8"
    );
    assert.ok(blockFitBoard.includes("tutorialOpen"));
    assert.ok(blockFitBoard.includes("findNearestValidPlacement"));
    assert.ok(blockFitBoard.includes("computeDragShadowPreview"));
    assert.ok(blockFitBoard.includes("awaitEachGesture"));

    const widgetProvider = fs.readFileSync(
      path.join(APP_DIR, "src/main/java/org/acennn/android/widget/PanicWidgetProvider.kt"),
      "utf8"
    );
    assert.ok(widgetProvider.includes("requestPinAppWidget"));

    const tileService = fs.readFileSync(
      path.join(APP_DIR, "src/main/java/org/acennn/android/service/PanicTileService.kt"),
      "utf8"
    );
    assert.ok(tileService.includes("requestAddTileService"));

    const audioCue = fs.readFileSync(
      path.join(APP_DIR, "src/main/java/org/acennn/android/panic/RescueAudioCue.kt"),
      "utf8"
    );
    assert.ok(audioCue.includes("USAGE_MEDIA"));
    assert.ok(audioCue.includes("VibrationAttributes"));

    const models = fs.readFileSync(
      path.join(APP_DIR, "src/main/java/org/acennn/android/data/AceModels.kt"),
      "utf8"
    );
    assert.ok(models.includes("IfThenProfile"));
    assert.ok(models.includes("resolveIfThenProfile"));

    const dashboard = fs.readFileSync(
      path.join(APP_DIR, "src/main/java/org/acennn/android/ui/dashboard/DashboardScreen.kt"),
      "utf8"
    );
    assert.ok(dashboard.includes("advancedExpanded"));
    assert.ok(dashboard.includes("widgetPromptDismissed"));
  });

  it("includes F-Droid recipe, valid Fastlane metadata (EN + VI), and Vietnamese README", () => {
    const fastlaneRoot = path.resolve("fastlane/metadata/android");
    for (const locale of ["en-US", "vi"]) {
      const dir = path.join(fastlaneRoot, locale);
      const title = fs.readFileSync(path.join(dir, "title.txt"), "utf8").trim();
      const shortDesc = fs.readFileSync(path.join(dir, "short_description.txt"), "utf8").trim();
      const fullDesc = fs.readFileSync(path.join(dir, "full_description.txt"), "utf8").trim();
      const changelog5 = fs.readFileSync(path.join(dir, "changelogs/5.txt"), "utf8").trim();
      const changelog6 = fs.readFileSync(path.join(dir, "changelogs/6.txt"), "utf8").trim();

      assert.ok(title.length > 0 && title.length <= 30, `${locale} title exceeds 30 chars`);
      assert.ok(
        shortDesc.length > 0 && shortDesc.length <= 80,
        `${locale} short_description exceeds 80 chars (${shortDesc.length})`
      );
      assert.ok(
        fullDesc.length > 0 && fullDesc.length <= 4000,
        `${locale} full_description exceeds 4000 chars`
      );
      assert.ok(changelog5.length > 0 && changelog5.length <= 500, `${locale} changelog 5 exceeds 500 chars`);
      assert.ok(changelog6.length > 0 && changelog6.length <= 500, `${locale} changelog 6 exceeds 500 chars`);
    }

    assert.ok(fs.existsSync(path.join(fastlaneRoot, "en-US/images/icon.png")));
    assert.ok(fs.existsSync(path.join(fastlaneRoot, "en-US/images/featureGraphic.png")));

    const fdroidYml = fs.readFileSync(path.resolve("android/fdroid/org.acennn.android.yml"), "utf8");
    assert.ok(fdroidYml.includes("Sports & Health"));
    assert.ok(fdroidYml.includes("Habit Tracker"));
    assert.ok(fdroidYml.includes("subdir: android/app"));
    assert.ok(fdroidYml.includes("commit: v0.4.4"));
    assert.ok(fdroidYml.includes("AutoUpdateMode: Version v%v"));
    assert.ok(fdroidYml.includes("scanignore:"));
    assert.ok(fdroidYml.includes("- package.json"));

    const readmeVi = fs.readFileSync(path.resolve("README.vi.md"), "utf8");
    assert.ok(readmeVi.includes("[English](README.md)"));

    const fdroidCheckWorkflow = fs.readFileSync(
      path.resolve(".github/workflows/fdroid-check.yml"),
      "utf8"
    );
    assert.ok(fdroidCheckWorkflow.includes("git+https://gitlab.com/fdroid/fdroidserver.git"));
    assert.ok(fdroidCheckWorkflow.includes("antiFeatures.yml"));
    assert.ok(fdroidCheckWorkflow.includes('entry.pop("icon", None)'));
    assert.ok(fdroidCheckWorkflow.includes("fdroid lint"));
    assert.ok(fdroidCheckWorkflow.includes("fdroid build --no-tarball --verbose --stop"));
    assert.ok(fdroidCheckWorkflow.includes("fdroid scanner"));

    const fdroidRepoWorkflow = fs.readFileSync(
      path.resolve(".github/workflows/fdroid-repo.yml"),
      "utf8"
    );
    assert.ok(fdroidRepoWorkflow.includes("git+https://gitlab.com/fdroid/fdroidserver.git"));
    assert.ok(fdroidRepoWorkflow.includes("antiFeatures.yml"));
    assert.ok(fdroidRepoWorkflow.includes("/tmp/fdroid-pages/repo/icons/icon.png"));
    assert.ok(fdroidRepoWorkflow.includes("fdroid update"));
    assert.ok(fdroidRepoWorkflow.includes("actions/deploy-pages"));
  });

  it("ensures all Kotlin sources & test files exist cleanly with zero personal paths", () => {
    const requiredKotlin = [
      "src/main/java/org/acennn/android/data/Gamification.kt",
      "src/main/java/org/acennn/android/data/BlockFitEngine.kt",
      "src/main/java/org/acennn/android/panic/RescueAudioCue.kt",
      "src/main/java/org/acennn/android/ui/components/CuteAnimalArt.kt",
      "src/main/java/org/acennn/android/ui/components/LivingSanctuaryArt.kt",
      "src/main/java/org/acennn/android/ui/components/MiniBlockFitBoard.kt",
      "src/test/java/org/acennn/android/data/GamificationTest.kt",
      "src/test/java/org/acennn/android/data/BlockFitEngineTest.kt",
    ];
    for (const rel of requiredKotlin) {
      assert.ok(fs.existsSync(path.join(APP_DIR, rel)), `Missing Kotlin file: ${rel}`);
    }

    const ktFiles = [];
    const walk = (dir) => {
      for (const entry of fs.readdirSync(dir, { withFileTypes: true })) {
        const full = path.join(dir, entry.name);
        if (entry.isDirectory()) walk(full);
        else if (entry.name.endsWith(".kt")) ktFiles.push(full);
      }
    };
    walk(path.join(APP_DIR, "src"));
    assert.ok(ktFiles.length >= 16, `Expected >= 16 Kotlin files, found ${ktFiles.length}`);

    for (const file of ktFiles) {
      const content = fs.readFileSync(file, "utf8");
      assert.equal(
        /\/home\/|\/Users\/|\.gemini/.test(content),
        false,
        `Personal path found in ${path.relative(ANDROID_DIR, file)}`
      );
    }
  });

  it("exports JSON backup format accepted directly by extension validateImportPayload", () => {
    const androidExportedSample = {
      version: "0.2.0",
      language: "vi",
      theme: "dark",
      onboardingCompleted: true,
      hobbies: [
        {
          id: "language",
          emoji: "🗣️",
          name: "Luyện ngoại ngữ",
          microAction: "Nói to 3 câu",
          completions: 3,
          linkedAppPackage: "com.duolingo",
          linkedAppLabel: "Duolingo",
        },
      ],
      ifThenPlan: {
        triggerContext: "khuya bấm điện thoại",
        hobbyId: "language",
      },
      settings: {
        memeSync: { enabled: false, includeBuiltin: true, autoSyncHours: 24, sources: [] },
        strictWindow: { enabled: false, startHour: 22, endHour: 6 },
        pauseCooldownSeconds: 15,
        pauseDurationMinutes: 15,
      },
      customMemes: [],
      stats: {
        totalRedirects: 4,
        totalActionsDone: 3,
        totalUrgesSurfed: 1,
        activeDays: ["2026-12-07"],
      },
      events: [],
      gamification: {
        xp: 185,
        completedRescues: 2,
        blockFitClears: 1,
        blockFitBestScore: 140,
        unlockedRewards: ["palette_sage_forest", "animal_shiba"],
        activePalette: "sage_forest",
        soundEnabled: false,
      },
      androidSettings: {
        triggerMode: "VOLUME_COMBO",
        stealthIconEnabled: true,
      },
    };

    const res = validateImportPayload(androidExportedSample);
    assert.equal(res.valid, true, res.error || "");
    assert.equal(res.data.language, "vi");
    assert.equal(res.data.hobbies[0].linkedAppPackage, "com.duolingo");
    assert.equal(res.data.stats.totalRedirects, 4);
    assert.equal(res.data.gamification.xp, 185);
    assert.ok(res.data.gamification.unlockedRewards.includes("animal_shiba"));
  });
});

export const extApi = globalThis.browser || globalThis.chrome || null;

export const REQUIRED_ORIGINS = ["http://*/*", "https://*/*"];

export function isFirefox() {
  try {
    if (globalThis.browser?.runtime?.getBrowserInfo) {
      return true;
    }
    const ua = globalThis.navigator?.userAgent || "";
    return ua.includes("Firefox");
  } catch {
    return false;
  }
}

export function isMobileBrowser() {
  try {
    const ua = globalThis.navigator?.userAgent || "";
    return /Android|iPhone|iPad|iPod|Mobile/i.test(ua);
  } catch {
    return false;
  }
}

export async function safeSetBadge(text, color = null) {
  try {
    if (extApi?.action?.setBadgeText) {
      await extApi.action.setBadgeText({ text });
    }
    if (color && extApi?.action?.setBadgeBackgroundColor) {
      await extApi.action.setBadgeBackgroundColor({ color });
    }
  } catch {
    // Some mobile browsers (e.g. Firefox for Android, Orion iOS) do not support action badges
  }
}

export function getDynamicRuleLimit() {
  const apiLimit = Number(extApi?.declarativeNetRequest?.MAX_NUMBER_OF_DYNAMIC_RULES);
  if (Number.isFinite(apiLimit) && apiLimit > 0) {
    return apiLimit;
  }
  return isFirefox() ? 5000 : 30000;
}

export async function hasRequiredHostPermissions() {
  if (!extApi?.permissions?.contains) {
    return true;
  }
  try {
    const res = extApi.permissions.contains({ origins: REQUIRED_ORIGINS });
    if (res && typeof res.then === "function") {
      return Boolean(await res);
    }
    return await new Promise((resolve) => {
      extApi.permissions.contains({ origins: REQUIRED_ORIGINS }, (granted) => {
        resolve(Boolean(granted));
      });
    });
  } catch {
    return false;
  }
}

export async function requestRequiredHostPermissions() {
  if (!extApi?.permissions?.request) {
    return true;
  }
  try {
    const res = extApi.permissions.request({ origins: REQUIRED_ORIGINS });
    if (res && typeof res.then === "function") {
      return Boolean(await res);
    }
    return await new Promise((resolve) => {
      extApi.permissions.request({ origins: REQUIRED_ORIGINS }, (granted) => {
        resolve(Boolean(granted));
      });
    });
  } catch {
    return false;
  }
}

export async function isAllowedIncognitoAccess() {
  if (!extApi?.extension?.isAllowedIncognitoAccess) {
    return null;
  }
  try {
    const res = extApi.extension.isAllowedIncognitoAccess();
    if (res && typeof res.then === "function") {
      return Boolean(await res);
    }
    return await new Promise((resolve) => {
      extApi.extension.isAllowedIncognitoAccess((allowed) => {
        resolve(Boolean(allowed));
      });
    });
  } catch {
    return null;
  }
}

export async function sendRuntimeMessage(message) {
  if (!extApi?.runtime?.sendMessage) {
    return null;
  }
  try {
    return await extApi.runtime.sendMessage(message);
  } catch {
    return null;
  }
}

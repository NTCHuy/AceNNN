let sharedCtx = null;

function getAudioContext() {
  try {
    const AudioCtx = globalThis.AudioContext || globalThis.webkitAudioContext;
    if (!AudioCtx) return null;
    if (!sharedCtx) sharedCtx = new AudioCtx();
    if (sharedCtx.state === "suspended") {
      sharedCtx.resume().catch(() => {});
    }
    return sharedCtx;
  } catch {
    return null;
  }
}

function playTone(freq, durationSec = 0.14, type = "sine", gainPeak = 0.06, delaySec = 0) {
  try {
    const ctx = getAudioContext();
    if (!ctx) return;
    const now = ctx.currentTime + delaySec;
    const osc = ctx.createOscillator();
    const gain = ctx.createGain();
    osc.type = type;
    osc.frequency.setValueAtTime(freq, now);
    gain.gain.setValueAtTime(0.0001, now);
    gain.gain.exponentialRampToValueAtTime(gainPeak, now + 0.02);
    gain.gain.exponentialRampToValueAtTime(0.0001, now + durationSec);
    osc.connect(gain);
    gain.connect(ctx.destination);
    osc.start(now);
    osc.stop(now + durationSec + 0.02);
  } catch {
    // No-op in headless or restricted contexts
  }
}

export function playBreathCue(enabled, phase) {
  if (!enabled) return;
  if (phase === "inhale1") {
    playTone(329.63, 0.25, "sine", 0.045);
  } else if (phase === "inhale2") {
    playTone(440.0, 0.18, "sine", 0.05);
  } else if (phase === "exhale") {
    playTone(261.63, 0.36, "triangle", 0.04);
  }
}

export function playBlockSnap(enabled, linesCleared = 0) {
  if (!enabled) return;
  playTone(523.25, 0.09, "triangle", 0.06);
  if (linesCleared > 0) {
    playTone(659.25, 0.14, "sine", 0.06, 0.06);
    playTone(783.99, 0.18, "sine", 0.06, 0.12);
  }
}

export function playTapChime(enabled) {
  if (!enabled) return;
  playTone(587.33, 0.12, "sine", 0.05);
}

export function playVictoryChord(enabled) {
  if (!enabled) return;
  const notes = [392.0, 493.88, 587.33, 739.99];
  notes.forEach((n, idx) => {
    playTone(n, 0.28, "sine", 0.05, idx * 0.07);
  });
}

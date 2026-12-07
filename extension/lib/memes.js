import { CUTE_ANIMAL_CARDS, RARE_SECRET_MEMES } from "./cute-animals.js";

export const MEMES = [
  {
    id: "autopilot-caught",
    tag: { en: "AUTOPILOT DISENGAGED", vi: "ĐÃ NGẮT CHẾ ĐỘ VÔ THỨC" },
    headline: {
      en: "Whoa there, Captain Autopilot!",
      vi: "Ấy khoan nào, Cơ trưởng Vô Thức!",
    },
    punchline: {
      en: "Your thumb typed that before your prefrontal cortex even loaded. Good catch—no shame, just a quick plot twist.",
      vi: "Ngón tay bạn gõ nhanh hơn cả lúc não kịp nghĩ. Bắt bài kịp rồi—không có gì phải áy náy, đổi kịch bản thôi!",
    },
    svg: `<svg viewBox="0 0 640 360" preserveAspectRatio="xMidYMid meet" fill="none" xmlns="http://www.w3.org/2000/svg" aria-hidden="true">
      <defs>
        <linearGradient id="bg-auto" x1="0" y1="0" x2="640" y2="360" gradientUnits="userSpaceOnUse">
          <stop offset="0%" stop-color="#0D2624"/>
          <stop offset="100%" stop-color="#173D38"/>
        </linearGradient>
        <radialGradient id="glow-auto" cx="50%" cy="45%" r="55%">
          <stop offset="0%" stop-color="#5CC995" stop-opacity="0.28"/>
          <stop offset="100%" stop-color="#5CC995" stop-opacity="0"/>
        </radialGradient>
      </defs>
      <rect width="640" height="360" fill="url(#bg-auto)"/>
      <circle cx="320" cy="165" r="190" fill="url(#glow-auto)"/>
      <circle cx="96" cy="76" r="46" fill="#2A855E" opacity="0.2"/>
      <circle cx="548" cy="288" r="64" fill="#F2B872" opacity="0.12"/>
      <!-- Steering / cockpit arc -->
      <path d="M120 310 Q320 245 520 310" stroke="#5CC995" stroke-width="3" stroke-dasharray="8 8" opacity="0.35"/>
      <!-- Friendly Bot -->
      <line x1="320" y1="100" x2="320" y2="66" stroke="#74D9A8" stroke-width="6" stroke-linecap="round"/>
      <circle cx="320" cy="58" r="10" fill="#F2B872"/>
      <rect x="212" y="142" width="22" height="54" rx="11" fill="#39A874"/>
      <rect x="406" y="142" width="22" height="54" rx="11" fill="#39A874"/>
      <rect x="238" y="100" width="164" height="134" rx="36" fill="#2A855E" stroke="#74D9A8" stroke-width="3"/>
      <rect x="260" y="124" width="120" height="62" rx="18" fill="#0B1F1C"/>
      <circle cx="296" cy="155" r="9.5" fill="#F2B872"/>
      <circle cx="344" cy="155" r="9.5" fill="#F2B872"/>
      <circle cx="299" cy="152" r="3" fill="#FFFDF9"/>
      <circle cx="347" cy="152" r="3" fill="#FFFDF9"/>
      <path d="M298 206 Q320 220 342 206" stroke="#0B1F1C" stroke-width="6" stroke-linecap="round"/>
      <!-- Status badge -->
      <rect x="195" y="258" width="250" height="36" rx="18" fill="#0B1F1C" stroke="#5CC995" stroke-opacity="0.5"/>
      <text x="320" y="281" text-anchor="middle" fill="#A7F3D0" font-size="14" font-family="system-ui, sans-serif" font-weight="800" letter-spacing="1.4">MANUAL CONTROL RESTORED</text>
    </svg>`,
  },
  {
    id: "capybara-surf",
    tag: { en: "URGE SURFING 101", vi: "LƯỚT SÓNG CẢM XÚC" },
    headline: {
      en: "Be like the zen capybara.",
      vi: "Bình tĩnh như chú Capybara này nhé.",
    },
    punchline: {
      en: "Cravings are just ocean waves: they peak in ~10 minutes and crash on their own if you don't feed them.",
      vi: "Cơn thôi thúc chỉ giống một con sóng thôi: lên đỉnh khoảng 10 phút rồi tự tan nếu mình không chạy theo nó.",
    },
    svg: `<svg viewBox="0 0 640 360" preserveAspectRatio="xMidYMid meet" fill="none" xmlns="http://www.w3.org/2000/svg" aria-hidden="true">
      <defs>
        <linearGradient id="bg-capy" x1="0" y1="0" x2="0" y2="360" gradientUnits="userSpaceOnUse">
          <stop offset="0%" stop-color="#1A2639"/>
          <stop offset="65%" stop-color="#22435E"/>
          <stop offset="100%" stop-color="#1E5F74"/>
        </linearGradient>
      </defs>
      <rect width="640" height="360" fill="url(#bg-capy)"/>
      <!-- Warm sunset -->
      <circle cx="496" cy="84" r="54" fill="#F2B872" opacity="0.22"/>
      <circle cx="496" cy="84" r="36" fill="#F2B872" opacity="0.9"/>
      <!-- Soft clouds -->
      <ellipse cx="148" cy="88" rx="54" ry="16" fill="#F6F1E9" opacity="0.1"/>
      <ellipse cx="290" cy="64" rx="44" ry="12" fill="#F6F1E9" opacity="0.08"/>
      <!-- Rolling waves -->
      <path d="M0 248 Q90 212 180 246 T360 242 T540 246 T640 238 V360 H0 Z" fill="#2A7B9B" opacity="0.7"/>
      <path d="M0 280 Q110 248 220 278 T440 276 T640 274 V360 H0 Z" fill="#46A6C4" opacity="0.85"/>
      <!-- Surfboard -->
      <ellipse cx="320" cy="242" rx="116" ry="18" fill="#E9B44C"/>
      <ellipse cx="320" cy="242" rx="92" ry="9" fill="#D97757" opacity="0.45"/>
      <!-- Capybara -->
      <ellipse cx="304" cy="192" rx="76" ry="52" fill="#A86523"/>
      <rect x="336" y="138" width="76" height="62" rx="28" fill="#C47D34"/>
      <circle cx="348" cy="136" r="12" fill="#8C5119"/>
      <path d="M366 164 H386" stroke="#1E1B18" stroke-width="5" stroke-linecap="round"/>
      <circle cx="400" cy="172" r="5" fill="#1E1B18"/>
      <!-- Yuzu orange on head -->
      <circle cx="372" cy="112" r="18" fill="#F59E0B"/>
      <path d="M372 94 C378 84 388 86 386 96" stroke="#5CC995" stroke-width="4" stroke-linecap="round"/>
    </svg>`,
  },
  {
    id: "cat-on-keyboard",
    tag: { en: "EMERGENCY INTERVENTION", vi: "CAN THIỆP KHẨN CẤP" },
    headline: {
      en: "The council of cats has closed this tab.",
      vi: "Hội đồng Mèo đã tạm giữ tab này.",
    },
    punchline: {
      en: "You're probably just tired, bored, or needing a 30-second reset. Stand up, stretch, and claim an easy win.",
      vi: "Khả năng cao là bạn chỉ đang hơi mệt, hơi chán, hoặc cần đổi không khí 30 giây thôi. Đứng dậy vươn vai làm 1 bước nhỏ nhé!",
    },
    svg: `<svg viewBox="0 0 640 360" preserveAspectRatio="xMidYMid meet" fill="none" xmlns="http://www.w3.org/2000/svg" aria-hidden="true">
      <defs>
        <linearGradient id="bg-cat" x1="0" y1="0" x2="640" y2="360" gradientUnits="userSpaceOnUse">
          <stop offset="0%" stop-color="#22192E"/>
          <stop offset="100%" stop-color="#352547"/>
        </linearGradient>
      </defs>
      <rect width="640" height="360" fill="url(#bg-cat)"/>
      <circle cx="320" cy="175" r="150" fill="#EA9072" opacity="0.1"/>
      <!-- Desk & Keyboard -->
      <rect x="0" y="276" width="640" height="84" fill="#1B1424"/>
      <rect x="130" y="246" width="380" height="44" rx="12" fill="#473360" stroke="#6B508E" stroke-width="2"/>
      <rect x="154" y="258" width="42" height="16" rx="4" fill="#A78BFA"/>
      <rect x="206" y="258" width="42" height="16" rx="4" fill="#A78BFA"/>
      <rect x="258" y="258" width="124" height="16" rx="4" fill="#DDD6FE"/>
      <rect x="392" y="258" width="42" height="16" rx="4" fill="#A78BFA"/>
      <rect x="444" y="258" width="42" height="16" rx="4" fill="#A78BFA"/>
      <!-- Cat -->
      <path d="M238 118 L262 66 L296 112 Z" fill="#FDBA74"/>
      <path d="M402 118 L378 66 L344 112 Z" fill="#FDBA74"/>
      <ellipse cx="320" cy="182" rx="88" ry="70" fill="#FB923C"/>
      <ellipse cx="320" cy="196" rx="58" ry="44" fill="#FED7AA" opacity="0.45"/>
      <circle cx="286" cy="162" r="10" fill="#1E1B18"/>
      <circle cx="354" cy="162" r="10" fill="#1E1B18"/>
      <circle cx="289" cy="158" r="3" fill="#FFFFFF"/>
      <circle cx="357" cy="158" r="3" fill="#FFFFFF"/>
      <polygon points="320,178 310,190 330,190" fill="#F43F5E"/>
      <path d="M302 198 Q320 212 338 198" stroke="#1E1B18" stroke-width="5" stroke-linecap="round"/>
      <!-- Paws firmly on keyboard -->
      <ellipse cx="264" cy="242" rx="26" ry="15" fill="#FED7AA"/>
      <ellipse cx="376" cy="242" rx="26" ry="15" fill="#FED7AA"/>
    </svg>`,
  },
  {
    id: "dopamine-upgrade",
    tag: { en: "BRAIN TRADE OFFER", vi: "KÈO ĐỔI DOPAMINE" },
    headline: {
      en: "Trade cheap dopamine for the good stuff?",
      vi: "Đổi dopamine rẻ tiền lấy cảm giác tự hào thật không?",
    },
    punchline: {
      en: "5 minutes from now, Future You is going to feel SO much better knowing you spent 30 seconds on your actual hobby.",
      vi: "Chỉ 5 phút nữa thôi, phiên bản tương lai của bạn sẽ cực kỳ vui vì bạn đã chọn dành 30 giây cho sở thích của chính mình.",
    },
    svg: `<svg viewBox="0 0 640 360" preserveAspectRatio="xMidYMid meet" fill="none" xmlns="http://www.w3.org/2000/svg" aria-hidden="true">
      <defs>
        <linearGradient id="bg-dopa" x1="0" y1="0" x2="640" y2="360" gradientUnits="userSpaceOnUse">
          <stop offset="0%" stop-color="#191B24"/>
          <stop offset="100%" stop-color="#1B2A29"/>
        </linearGradient>
      </defs>
      <rect width="640" height="360" fill="url(#bg-dopa)"/>
      <!-- Left meh card -->
      <rect x="68" y="88" width="192" height="184" rx="26" fill="#262936" stroke="#52586E" stroke-width="3" stroke-dasharray="10 8"/>
      <text x="164" y="148" text-anchor="middle" fill="#9CA3AF" font-size="18" font-family="system-ui, sans-serif" font-weight="700">Empty Loop</text>
      <circle cx="164" cy="204" r="28" fill="#373B4D"/>
      <path d="M150 202 H160 M168 202 H178" stroke="#9CA3AF" stroke-width="4" stroke-linecap="round"/>
      <ellipse cx="164" cy="216" rx="6" ry="8" fill="#9CA3AF"/>
      <!-- Arrow -->
      <path d="M286 180 H348 M332 162 L352 180 L332 198" stroke="#5CC995" stroke-width="8" stroke-linecap="round" stroke-linejoin="round"/>
      <!-- Right real spark card -->
      <rect x="378" y="64" width="198" height="232" rx="28" fill="#174938" stroke="#5CC995" stroke-width="4"/>
      <circle cx="477" cy="196" r="56" fill="#5CC995" opacity="0.16"/>
      <text x="477" y="122" text-anchor="middle" fill="#ECFDF5" font-size="20" font-family="system-ui, sans-serif" font-weight="800">Real Spark</text>
      <polygon points="486,144 452,202 478,202 468,252 508,190 480,190" fill="#F2B872"/>
    </svg>`,
  },
  {
    id: "side-quest",
    tag: { en: "NEW SIDE QUEST", vi: "NHIỆM VỤ PHỤ MỚI" },
    headline: {
      en: "Plot twist: a 30-second side quest appeared!",
      vi: "Bẻ lái nhẹ: Một nhiệm vụ phụ 30 giây vừa xuất hiện!",
    },
    punchline: {
      en: "You don't need to be a monk today. Just do one tiny 30-second micro-action and collect +100 Resilience XP.",
      vi: "Không cần phải gồng làm thánh nhân đâu. Chỉ cần làm đúng 1 hành động tí hon trong 30 giây để nhận +100 XP bản lĩnh.",
    },
    svg: `<svg viewBox="0 0 640 360" preserveAspectRatio="xMidYMid meet" fill="none" xmlns="http://www.w3.org/2000/svg" aria-hidden="true">
      <defs>
        <linearGradient id="bg-quest" x1="0" y1="0" x2="640" y2="360" gradientUnits="userSpaceOnUse">
          <stop offset="0%" stop-color="#1B1F2E"/>
          <stop offset="100%" stop-color="#272D45"/>
        </linearGradient>
      </defs>
      <rect width="640" height="360" fill="url(#bg-quest)"/>
      <circle cx="320" cy="180" r="185" fill="#F2B872" opacity="0.08"/>
      <rect x="96" y="54" width="448" height="252" rx="28" fill="#22283B" stroke="#F2B872" stroke-width="3.5"/>
      <circle cx="320" cy="126" r="36" fill="#F2B872"/>
      <text x="320" y="140" text-anchor="middle" fill="#1B1F2E" font-size="42" font-weight="900" font-family="system-ui, sans-serif">!</text>
      <text x="320" y="202" text-anchor="middle" fill="#F6F1E9" font-size="22" font-weight="800" font-family="system-ui, sans-serif" letter-spacing="1">30-SECOND MICRO QUEST</text>
      <text x="320" y="230" text-anchor="middle" fill="#A89F94" font-size="14" font-weight="600" font-family="system-ui, sans-serif">Reward: +100 Resilience XP · Zero Guilt</text>
      <rect x="180" y="252" width="280" height="20" rx="10" fill="#141824"/>
      <rect x="180" y="252" width="212" height="20" rx="10" fill="#5CC995"/>
    </svg>`,
  },
  {
    id: "sleepy-owl",
    tag: { en: "HALT CHECK-IN", vi: "KIỂM TRA NHANH" },
    headline: {
      en: "Quick check: Are you actually just HALT?",
      vi: "Khoan đã: Bạn có đang Đói, Giận, Cô đơn hay Mệt không?",
    },
    punchline: {
      en: "Hungry, Angry, Lonely, or Tired—9 out of 10 urges are just a disguised signal asking for water, rest, or fresh air.",
      vi: "9 trên 10 cơn thôi thúc thật ra chỉ là tín hiệu ngụy trang cho việc bạn đang cần một cốc nước, nghỉ ngơi, hoặc hít thở.",
    },
    svg: `<svg viewBox="0 0 640 360" preserveAspectRatio="xMidYMid meet" fill="none" xmlns="http://www.w3.org/2000/svg" aria-hidden="true">
      <defs>
        <linearGradient id="bg-owl" x1="0" y1="0" x2="640" y2="360" gradientUnits="userSpaceOnUse">
          <stop offset="0%" stop-color="#14192B"/>
          <stop offset="100%" stop-color="#1E2744"/>
        </linearGradient>
      </defs>
      <rect width="640" height="360" fill="url(#bg-owl)"/>
      <!-- Stars & crescent moon -->
      <circle cx="110" cy="76" r="5" fill="#F6F1E9" opacity="0.8"/>
      <circle cx="180" cy="134" r="3" fill="#A89F94"/>
      <circle cx="514" cy="72" r="28" fill="#F2B872" opacity="0.85"/>
      <circle cx="526" cy="64" r="24" fill="#1A223B"/>
      <circle cx="478" cy="148" r="3.5" fill="#F6F1E9" opacity="0.7"/>
      <!-- Cozy branch -->
      <path d="M130 290 Q320 264 510 290" stroke="#6B4F3B" stroke-width="14" stroke-linecap="round"/>
      <!-- Owl -->
      <path d="M240 118 L266 84 L282 118 Z" fill="#4F46E5"/>
      <path d="M400 118 L374 84 L358 118 Z" fill="#4F46E5"/>
      <ellipse cx="320" cy="188" rx="80" ry="92" fill="#6366F1"/>
      <ellipse cx="320" cy="212" rx="52" ry="60" fill="#C7D2FE"/>
      <circle cx="288" cy="150" r="26" fill="#FFFFFF"/>
      <circle cx="352" cy="150" r="26" fill="#FFFFFF"/>
      <circle cx="288" cy="150" r="11" fill="#14192B"/>
      <circle cx="352" cy="150" r="11" fill="#14192B"/>
      <polygon points="320,164 308,186 332,186" fill="#F59E0B"/>
      <!-- Water glass beside owl -->
      <rect x="438" y="198" width="50" height="68" rx="9" fill="#38BDF8" opacity="0.85"/>
      <rect x="438" y="192" width="50" height="12" rx="5" fill="#BAE6FD"/>
    </svg>`,
  },
  {
    id: "sprout-win",
    tag: { en: "TINY HABIT SCIENCE", vi: "KHOA HỌC THÓI QUEN NHỎ" },
    headline: {
      en: "Every redirect rewires the path.",
      vi: "Mỗi lần rẽ hướng là một lần não tạo đường mòn mới.",
    },
    punchline: {
      en: "Perfection is overrated. Redirecting right now—even for 30 seconds—counts as a real win in your corner.",
      vi: "Không cần hoàn hảo 100%. Chỉ riêng việc dừng lại và rẽ hướng 30 giây ngay lúc này đã là một chiến thắng thật sự rồi.",
    },
    svg: `<svg viewBox="0 0 640 360" preserveAspectRatio="xMidYMid meet" fill="none" xmlns="http://www.w3.org/2000/svg" aria-hidden="true">
      <defs>
        <linearGradient id="bg-sprout" x1="0" y1="0" x2="640" y2="360" gradientUnits="userSpaceOnUse">
          <stop offset="0%" stop-color="#112A22"/>
          <stop offset="100%" stop-color="#194435"/>
        </linearGradient>
      </defs>
      <rect width="640" height="360" fill="url(#bg-sprout)"/>
      <circle cx="320" cy="176" r="145" fill="#5CC995" opacity="0.14"/>
      <circle cx="320" cy="176" r="92" fill="#F2B872" opacity="0.1"/>
      <ellipse cx="320" cy="284" rx="146" ry="26" fill="#2A855E" opacity="0.65"/>
      <path d="M320 280 V148" stroke="#5CC995" stroke-width="12" stroke-linecap="round"/>
      <path d="M320 198 C254 190 236 140 262 110 C296 112 320 148 320 198 Z" fill="#74D9A8"/>
      <path d="M320 176 C386 168 404 118 378 88 C344 90 320 126 320 176 Z" fill="#A7F3D0"/>
      <circle cx="320" cy="76" r="14" fill="#F2B872"/>
      <circle cx="222" cy="96" r="6" fill="#F2B872" opacity="0.7"/>
      <circle cx="418" cy="84" r="6" fill="#F2B872" opacity="0.7"/>
    </svg>`,
  },
  {
    id: "friendly-bouncer",
    tag: { en: "VIP HOBBY CLUB", vi: "CLB SỞ THÍCH XỊN" },
    headline: {
      en: "Wrong door! Your cool hobby is right over here.",
      vi: "Nhầm cửa rồi bạn ơi! Góc sở thích xịn của bạn ở ngay đây.",
    },
    punchline: {
      en: "Zero lectures, zero guilt trips. Just a friendly nudge back to the person you're proud of becoming.",
      vi: "Không giáo điều, không phán xét. Chỉ là một cú huých nhẹ nhàng đưa bạn về với phiên bản mà bạn tự hào.",
    },
    svg: `<svg viewBox="0 0 640 360" preserveAspectRatio="xMidYMid meet" fill="none" xmlns="http://www.w3.org/2000/svg" aria-hidden="true">
      <defs>
        <linearGradient id="bg-door" x1="0" y1="0" x2="640" y2="360" gradientUnits="userSpaceOnUse">
          <stop offset="0%" stop-color="#1E1A2E"/>
          <stop offset="100%" stop-color="#162928"/>
        </linearGradient>
      </defs>
      <rect width="640" height="360" fill="url(#bg-door)"/>
      <!-- Wrong door -->
      <rect x="136" y="74" width="132" height="212" rx="18" fill="#2A243F" stroke="#6366F1" stroke-width="3" opacity="0.75"/>
      <line x1="172" y1="138" x2="232" y2="198" stroke="#F2798B" stroke-width="8" stroke-linecap="round"/>
      <line x1="232" y1="138" x2="172" y2="198" stroke="#F2798B" stroke-width="8" stroke-linecap="round"/>
      <!-- Arrow -->
      <path d="M292 180 H340 M326 164 L344 180 L326 196" stroke="#F2B872" stroke-width="7" stroke-linecap="round" stroke-linejoin="round"/>
      <!-- VIP Hobby door -->
      <rect x="366" y="56" width="148" height="248" rx="22" fill="#1F6B50" stroke="#74D9A8" stroke-width="4"/>
      <circle cx="486" cy="180" r="9" fill="#F2B872"/>
      <path d="M406 172 L430 196 L468 144" stroke="#FFFFFF" stroke-width="10" stroke-linecap="round" stroke-linejoin="round"/>
    </svg>`,
  },
].map((m) => ({ ...m, kind: "svg", sourceId: "builtin" }));

export function buildMemePool(state, cache) {
  const pool = [];
  const includeBuiltin = state?.settings?.memeSync?.includeBuiltin !== false;
  const syncEnabled = state?.settings?.memeSync?.enabled !== false;

  if (includeBuiltin) {
    pool.push(...MEMES);
  }

  const unlocked = new Set(
    Array.isArray(state?.gamification?.unlockedRewards) ? state.gamification.unlockedRewards : []
  );
  for (const rare of RARE_SECRET_MEMES) {
    if (unlocked.has(rare.id)) {
      pool.push({ ...rare, kind: "svg", sourceId: "unlocked_rare" });
    }
  }
  for (const animal of CUTE_ANIMAL_CARDS) {
    if (unlocked.has(animal.id)) {
      pool.push({ ...animal, kind: "svg", sourceId: "unlocked_animal" });
    }
  }

  const customMemes = Array.isArray(state?.customMemes) ? state.customMemes : [];
  for (const item of customMemes) {
    if (!item || !item.headline) continue;
    pool.push({
      id: item.id,
      sourceId: "custom",
      kind: item.imageDataUrl ? "image" : "text",
      tag: item.tag || { en: "YOUR CUSTOM MEME", vi: "MEME TỰ TẠO" },
      headline: item.headline,
      punchline: item.punchline || "",
      imageUrl: item.imageDataUrl || null,
      creditUrl: null,
    });
  }

  if (syncEnabled && Array.isArray(cache?.memes?.items)) {
    pool.push(...cache.memes.items);
  }

  return pool.length > 0 ? pool : MEMES;
}

export function pickRandomMeme(excludeId = null, rng = Math.random, pool = MEMES) {
  const sourcePool = Array.isArray(pool) && pool.length > 0 ? pool : MEMES;
  const filtered = excludeId && sourcePool.length > 1
    ? sourcePool.filter((m) => m.id !== excludeId)
    : sourcePool;
  const idx = Math.floor(rng() * filtered.length);
  return filtered[Math.min(idx, filtered.length - 1)];
}

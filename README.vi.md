# AceNNN — Khi Lập Trình Gặp Khoa Học Hành Vi

[English](README.md) | **Tiếng Việt**

[![License: MIT](https://img.shields.io/badge/License-MIT-2a855e.svg)](LICENSE)
[![F-Droid Repo](https://img.shields.io/badge/F--Droid-Repo-2a855e.svg)](https://ntchuy.github.io/AceNNN/)
[![Manifest V3](https://img.shields.io/badge/Manifest-V3-2a855e.svg)](#cài-đặt-nhanh)
[![Desktop & Mobile](https://img.shields.io/badge/Nền%20tảng-Desktop%20%7C%20Android%20%7C%20iOS-2a855e.svg)](#cài-đặt-nhanh)
[![Privacy](https://img.shields.io/badge/Quyền%20riêng%20tư-100%25%20Nội%20bộ-2a855e.svg)](PRIVACY.md)
[![Evidence-Based](https://img.shields.io/badge/Thiết%20kế-Khoa%20học%20thực%20nghiệm-2a855e.svg)](#khi-lập-trình-gặp-khoa-học-quy-trình-giải-cứu-4-bước-thư-thả)

**Bộ công cụ mã nguồn mở, miễn phí và 100% chạy nội bộ trên thiết bị** (Tiện ích Trình duyệt Desktop & Mobile + Ứng dụng Android Native) giúp chuyển hóa khoa học thần kinh hành vi thành quy trình ngắt nhịp 4 bước nhẹ nhàng, không đổ lỗi.

Không tài khoản. Không telemetry. Không máy chủ trung tâm. Không xóa sạch chuỗi về "Ngày 0".

<p align="center">
  <img src="docs/media/rescue-flow-demo.gif" alt="Demo Quy trình Giải cứu 4 bước của AceNNN: Thở hai nhịp, Mini Block-Fit, Điểm danh 1 chạm, Hành động Nếu–Thì và Khu bảo tồn sống" width="840" />
</p>

<details>
<summary><strong>📸 Ảnh chụp màn hình — Trọn bộ 4 bước giải cứu &amp; Bảng điều khiển Khu bảo tồn</strong></summary>

| 1. Dịu lại thư thả (2× Thở hai nhịp) | 2. Mini Block-Fit (Nhiễu trí nhớ không gian 5×5) |
| :---: | :---: |
| ![Bước 1 Thở](docs/media/step1-breathe.png) | ![Bước 2 Mini Block-Fit](docs/media/step2-blockfit.png) |

| 3. Điểm danh 1 chạm (Định danh cảm xúc) | 4. Hành động Nếu–Thì khớp theo lý do |
| :---: | :---: |
| ![Bước 3 Điểm danh](docs/media/step3-checkin.png) | ![Bước 4 Nếu–Thì](docs/media/step4-ifthen.png) |

| 5. Chiến thắng không đổ lỗi &amp; Hộp quà | Bảng điều khiển riêng tư &amp; Khu bảo tồn sống |
| :---: | :---: |
| ![Bước 5 Chiến thắng](docs/media/step5-victory.png) | ![Dashboard tổng quan](docs/media/dashboard-overview.png) |

</details>

---

## Cài đặt nhanh

Chọn trình duyệt hoặc nền tảng di động của bạn bên dưới (nhấn từng mục để mở rộng):

> **Đi nhanh:**
> [🌐 Chrome / Brave / Edge](#tab-chrome) · [🦊 Firefox Desktop](#tab-firefox) · [📱 Firefox Android](#tab-firefox-android) · [🤖 Android Chromium](#tab-android-chromium) · [⚡ Ứng dụng Android (F-Droid / APK)](#tab-android-apk) · [🍎 iOS (Orion & Safari)](#tab-ios)

<a id="tab-chrome"></a>
<details open>
<summary><strong>🌐 Chrome / Brave / Edge (Desktop)</strong></summary>

1. Tải **`acennn-chrome-v*.zip`** từ [GitHub Releases](https://github.com/NTCHuy/AceNNN/releases) rồi giải nén — **hoặc** tự build từ mã nguồn:
   ```bash
   git clone https://github.com/NTCHuy/AceNNN.git && cd AceNNN && npm run build
   ```
   *(Dùng thư mục `dist/chrome/` được tạo ra.)*
2. Mở `chrome://extensions` (hoặc `brave://extensions` / `edge://extensions`).
3. Bật **Chế độ dành cho nhà phát triển (Developer mode)** ở góc trên bên phải.
4. Nhấn **Tải tiện ích đã giải nén (Load unpacked)** và chọn `dist/chrome/` (hoặc thư mục vừa giải nén).
5. *(Khuyên dùng)* Nhấn **Chi tiết (Details)** → bật **Cho phép ở chế độ ẩn danh (Allow in Incognito)** và ghim **AceNNN** lên thanh công cụ.

</details>

<a id="tab-firefox"></a>
<details>
<summary><strong>🦊 Firefox (Desktop 140+)</strong></summary>

1. Build từ mã nguồn (`npm run build` → `dist/firefox/`) **hoặc** tải **`acennn-firefox-v*.xpi`** từ [GitHub Releases](https://github.com/NTCHuy/AceNNN/releases).
2. Để dùng thử tạm thời: mở `about:debugging#/runtime/this-firefox` → nhấn **Load Temporary Add-on...** → chọn `dist/firefox/manifest.json`.
   *(Để cài cố định, cài file `.xpi` đã ký qua `about:addons` → biểu tượng bánh răng → **Install Add-on From File...**.)*
3. **Lưu ý quan trọng trên Firefox:** Firefox MV3 mặc định coi quyền truy cập trang web là tùy chọn. Hãy nhấn **Enable Site Access** một lần trong popup của AceNNN, màn hình chào mừng hoặc banner ở Dashboard để AceNNN chuyển hướng trang bị chặn ngay trên máy.
4. *(Khuyên dùng)* Mở `about:addons` → **AceNNN** → đặt **Run in Private Windows** thành **Allow**.

</details>

<a id="tab-firefox-android"></a>
<details>
<summary><strong>📱 Firefox cho Android (142+)</strong></summary>

AceNNN hỗ trợ sẵn `gecko_android`, giới hạn rule DNR tối ưu cho di động và giao diện cảm ứng phản hồi tốt.

1. **Cách 1 — Cài trực tiếp `.xpi` (Firefox Nightly / Beta / Fennec F-Droid):**
   - Mở Cài đặt Firefox → **Giới thiệu về Firefox** → chạm vào logo Firefox 5 lần để mở **Debug menu** (hoặc bật **Custom Add-on collection**).
   - Bật **Install extension from file** trong Cài đặt, hoặc tải `acennn-firefox-v*.xpi` từ [GitHub Releases](https://github.com/NTCHuy/AceNNN/releases).
2. **Cách 2 — Debug qua USB từ máy tính (`web-ext`):**
   ```bash
   npm run build
   npx web-ext run -t firefox-android --adb-device <YOUR_DEVICE_ID> -s dist/firefox
   ```
3. **Bước chạy lần đầu trên Android:** Mở menu tiện ích AceNNN → chạm **Enable Site Access** một lần (yêu cầu của Firefox MV3), và có thể bật thêm **Run in Private Windows** trong **Add-ons Manager**.

</details>

<a id="tab-android-chromium"></a>
<details>
<summary><strong>🤖 Android Chromium (Lemur Browser, Quetta, Edge Mobile)</strong></summary>

Các trình duyệt Chromium trên Android có hỗ trợ tiện ích đều chạy chung bản Manifest V3 (`acennn-chrome-v*.zip` / `dist/chrome/`):

- **Lemur Browser (hỗ trợ cài trực tiếp `.zip`):**
  1. Tải **`acennn-chrome-v*.zip`** từ [GitHub Releases](https://github.com/NTCHuy/AceNNN/releases) về điện thoại.
  2. Mở **Extensions** → bật **Developer mode** → chạm **`+ (from .zip/.crx)`** và chọn `acennn-chrome-v*.zip`.
  3. Bật **Allow in Incognito** trong chi tiết tiện ích AceNNN.
- **Quetta Browser:**
  1. Mở **Extensions** trong Quetta → bật **Developer mode** → nạp thư mục `dist/chrome/` đã giải nén (hoặc file `.zip`).
- **Microsoft Edge (Android):**
  - Hỗ trợ tiện ích MV3 qua menu Extensions trên di động (hoặc Developer options ở bản Edge Canary/Android).

</details>

<a id="tab-android-apk"></a>
<details>
<summary><strong>⚡ Ứng dụng Android Panic Rescue (F-Droid &amp; APK — Phím tắt giải cứu toàn hệ thống)</strong></summary>

Cần nút giải cứu tức thì bên ngoài trình duyệt (dù đang mở bất kỳ ứng dụng nào)? Hãy cài ứng dụng Kotlin/Compose **AceNNN Android** tại [`android/`](android/):

- **Kích hoạt 1 chạm mặc định (Tin cậy nhất, không bị hệ điều hành tắt nền):** Tích hợp sẵn **Widget màn hình chính** (`"Focus Reset"` kèm gợi ý ghim chủ động) và ô **Control Center / Cài đặt nhanh** (*"Focus Reset"*), cùng hoạt động phím tắt có thể gán cho **Phím nguồn / Double-Tap Power**.
- **Tổ hợp phím cứng nâng cao (Tùy chọn):** Tổ hợp **Tăng + Giảm âm lượng** cùng lúc (hoặc **3× Giảm âm lượng**) nằm trong mục **Giải cứu → Cài đặt nâng cao**. Nhấn âm lượng đơn lẻ vẫn hoạt động bình thường.
- **Ngắt nhịp tức thì (<100ms):** Tự động tạm dừng video/âm thanh đang phát qua `AudioFocus`, phát rung `VibrationAttributes` + âm thanh Media dịu nhẹ, mở **Quy trình giải cứu 4 bước thư thả** (đã bỏ nút đóng ở thanh trên để giữ nhịp hồi phục) + nút **Mở ứng dụng sở thích** tùy chọn.
- **Ngụy trang & Quyền riêng tư:** Đổi qua lại tên/biểu tượng launcher (**AceNNN** ↔ **Focus Note**), `excludeFromRecents="true"`, công tắc `FLAG_SECURE`, và `canRetrieveWindowContent="false"` (về mặt kỹ thuật hoàn toàn không thể đọc chữ trên màn hình).
- **Sao lưu tương thích 100%:** Nhập/xuất cùng một định dạng JSON `acennn_state_v1` (gồm cả XP Khu bảo tồn, thẻ thú đã mở và nhiều hồ sơ Nếu–Thì theo lý do) giữa trình duyệt và điện thoại.

#### Các bước cài đặt

**Cách 1 — F-Droid / Droid-ify / Neo Store (Khuyên dùng — Tự động cập nhật):**
1. Mở **[https://ntchuy.github.io/AceNNN/](https://ntchuy.github.io/AceNNN/)** trên điện thoại Android và chạm **Add to F-Droid** để thêm kho chỉ với một chạm.
2. *(Hoặc thêm thủ công trong F-Droid → **Cài đặt → Kho lưu trữ → `+`**)*:
   - **URL kho (Repository URL):** `https://ntchuy.github.io/AceNNN/fdroid/repo`
   - **Dấu vân tay SHA-256:** `D4:59:6F:5A:EB:AA:89:47:0B:01:E9:9E:5C:51:0E:7E:67:FF:5D:6B:D3:16:09:E2:CA:CF:AE:89:4D:DB:38:E9`
3. Làm mới danh sách kho, tìm **AceNNN** và nhấn **Cài đặt**. Các bản phát hành mới sẽ tự động cập nhật qua F-Droid.

**Cách 2 — Obtainium (Tự cập nhật trực tiếp từ GitHub Releases):**
- Thêm `https://github.com/NTCHuy/AceNNN` vào **Obtainium**.

**Cách 3 — Cài APK thủ công:**
- Tải **`acennn-android-v*.apk`** từ [GitHub Releases](https://github.com/NTCHuy/AceNNN/releases) (hoặc tự build bằng Java 17 + Gradle 8.2.1: `cd android && gradle assembleRelease`) rồi cài trên Android 8.0+.

**Thiết lập lần đầu (Hướng dẫn 4 bước):**
- Ghim **Widget màn hình chính** và thêm ô **Focus Reset** vào **Control Center / Cài đặt nhanh** (mở mượt trong mọi app!).
- *(Tùy chọn)* Bật **Tăng + Giảm âm lượng** trong **Giải cứu → Cài đặt nâng cao** (trên Android 13+, cấp quyền *"Cho phép cài đặt bị hạn chế"* trong Thông tin ứng dụng trước và đặt Pin ở mức **Không hạn chế**).

</details>

<a id="tab-ios"></a>
<details>
<summary><strong>🍎 iOS &amp; iPadOS (Trình duyệt Orion &amp; Safari Web Extension)</strong></summary>

- **Cách 1 — Orion Browser của Kagi (Dễ nhất, không cần Mac/Xcode):**
  1. Cài **Orion Browser** từ App Store và bật **Chrome/Firefox Extensions** trong Orion Settings → **Advanced**.
  2. Tải **`acennn-chrome-v*.zip`** (hoặc `acennn-firefox-v*.xpi`) từ [GitHub Releases](https://github.com/NTCHuy/AceNNN/releases) về ứng dụng Tệp (Files).
  3. Mở Orion → **Extensions** → **Install from File** và chọn file nén vừa tải.
  4. Cấp quyền trang web khi được hỏi.

- **Cách 2 — Safari Web Extension (qua Xcode trên macOS):**
  1. Build gói Safari MV3 riêng (`dist/safari/`):
     ```bash
     npm run build
     xcrun safari-web-extension-converter dist/safari --project-location ./safari-xcode --app-name AceNNN --bundle-identifier org.acennn.safari
     ```
  2. Mở project Xcode vừa tạo, chọn iPhone/iPad (hoặc simulator) rồi chạy.
  3. Trên iOS, vào **Cài đặt → Safari → Phần mở rộng → AceNNN** → **Bật**, cho phép **Tất cả trang web**, và tùy chọn bật **Duyệt web riêng tư**.

</details>

### Bảng tương thích trình duyệt & di động

| Nền tảng / Trình duyệt | Gói build | Bộ chặn / Kích hoạt | Giao diện di động | Ghi chú |
| :--- | :--- | :--- | :--- | :--- |
| **Chrome / Brave / Edge (Desktop)** | `dist/chrome/` | MV3 `declarativeNetRequest` (30k rules) | Có | Nạp unpacked hoặc `.zip` |
| **Firefox (Desktop 140+)** | `dist/firefox/` | MV3 DNR (5k rules) | Có | Nhấn **Enable Site Access** 1 lần |
| **Firefox cho Android (142+)** | `dist/firefox/` | MV3 DNR (`gecko_android`, 5k rules) | Có | Tối ưu rule mobile & cảm ứng |
| **Lemur / Quetta / Edge (Android)** | `dist/chrome/` | Chromium DNR | Có | Sideload `.zip` ở Developer mode |
| **Ứng dụng Android Native** | [F-Droid Repo](https://ntchuy.github.io/AceNNN/) / APK (`android/`) | Widget / Quick Tile / Phím âm lượng | Native Compose | Tự cập nhật qua F-Droid, Rung & Icon ngụy trang |
| **Orion Browser (iOS)** | `dist/chrome/` hoặc `.xpi` | WebKit DNR | Có | Cài file nén trong cài đặt Orion |
| **Safari (iOS / macOS)** | `dist/safari/` | Safari Web Extension MV3 | Có | Đóng gói qua `xcrun safari-web-extension-converter` |

### Kiểm tra an toàn trong 10 giây (Không cần vào web nhạy cảm)
1. Mở **Dashboard → Danh sách chặn & Độ trễ (Blocklist & Friction)** của AceNNN.
2. Thêm `example.com` vào mục **Tên miền tùy chỉnh (Custom Domains)**.
3. Mở tab mới và truy cập `https://example.com` — AceNNN sẽ lập tức mở **Quy trình giải cứu 4 bước thư thả** (cộng điểm XP xem trước, tự chạy 2 nhịp Thở hai nhịp có nút tạm dừng, chuyển sang Mini Block-Fit kèm màn hướng dẫn từng bước, Điểm danh 1 chạm, Kế hoạch 30 giây ngoài đời thực và Hộp quà Thú dễ thương).
4. Xóa `example.com` khi kiểm tra xong.

---

## Khi Lập Trình Gặp Khoa Học: Quy trình giải cứu 4 bước thư thả

Phần lớn trình chặn thất bại khi cơn bốc đồng lên cao vì hai lý do:
1. **Ma sát thao tác & vội vã:** Giao diện tĩnh hoặc đồng hồ quá gấp ép người đang quá tải phải bấm nút nhỏ hoặc chạy đua thời gian.
2. **Kiệt sức vì cảm giác tội lỗi:** Việc xóa sạch chuỗi về "Ngày 0" kích hoạt *hiệu ứng vi phạm kiêng khem (abstinence violation effect)*, biến một lần lỡ nhịp thành buông xuôi.

AceNNN thay thế các nút bấm tĩnh vội vã bằng **quy trình hành vi 4 bước dễ tiếp cận, không thúc ép** (độ tương phản WCAG AA+, vùng chạm ≥44px / 48dp, hỗ trợ bàn phím / trình đọc màn hình đầy đủ và tôn trọng `prefers-reduced-motion`) dựa trực tiếp trên nghiên cứu thực nghiệm:

```mermaid
flowchart LR
    T["Chuyển hướng tên miền / Phím giải cứu (&lt;100ms)"] --> W["Kéo nhịp tức thì: +15 XP Kịp dừng (+15 Thưởng đêm khuya)"]
    W --> S1["1. Dịu lại thư thả: 2× Thở hai nhịp + Meme (24s, Tạm dừng được)"]
    S1 --> S2["2. Làm mới trí não: 5×5 Mini Block-Fit (60s Thoải mái + Hướng dẫn + Smart Snap)"]
    S2 --> S3["3. Điểm danh 1 chạm: Gọi tên cảm xúc (Giảm phản ứng hạch hạnh nhân)"]
    S3 --> S4["4. Hành động Nếu–Thì (Chuyển sang sở thích 30s + Đồng hồ / Mở app)"]
    S4 --> V["Chiến thắng: Hộp quà Thú dễ thương + Khu bảo tồn sống (Không bao giờ về Ngày 0)"]
```

### Ánh xạ từ Khoa học Thực nghiệm sang Mã nguồn

| Cơ chế hành vi / thần kinh | Bằng chứng thực nghiệm | Cách AceNNN hiện thực trong code | Tệp mã nguồn |
| :--- | :--- | :--- | :--- |
| **Điều hòa tự chủ (Thở hai nhịp / Physiological Sigh)** | Hít mũi hai lần + thở ra kéo dài giúp giảm kích thích hệ tự chủ và cải thiện tâm trạng tốt hơn thiền chánh niệm / thở hộp (*Balban et al., 2023*). | **Tự chạy không cần bấm** ngay khi vào trang: `3.5s` hít chính → `1.5s` hít bồi → `7.0s` thở ra chậm × 2 (`24s` thư thả), có nút `Tạm dừng / Tiếp tục`, rung đồng bộ và nút bỏ qua. | [`extension/pages/redirect.js`](extension/pages/redirect.js)<br>[`android/.../PanicRescueScreen.kt`](android/app/src/main/java/org/acennn/android/ui/rescue/PanicRescueScreen.kt)<br>[`android/.../RescueAudioCue.kt`](android/app/src/main/java/org/acennn/android/panic/RescueAudioCue.kt) |
| **Nhiễu trí nhớ không gian-thị giác (`Mini Block-Fit`)** | Chơi xếp khối không gian (`Tetris`) khoảng ~3–15s cạnh tranh băng thông trí nhớ làm việc thị giác-không gian, làm mờ hình ảnh thôi thúc (*Skorka-Brown et al., 2015*). | **Bảng 5×5 kéo-thả** có **bóng xem trước trên bảng** (tự phát sáng hàng/cột sắp xóa), lớp phủ hướng dẫn lần đầu, Smart Snap & điều khiển bàn phím, gợi ý ô hợp lệ và **đồng hồ 60s tạm dừng được**. | [`extension/lib/block-fit.js`](extension/lib/block-fit.js)<br>[`android/.../BlockFitEngine.kt`](android/app/src/main/java/org/acennn/android/data/BlockFitEngine.kt)<br>[`android/.../MiniBlockFitBoard.kt`](android/app/src/main/java/org/acennn/android/ui/components/MiniBlockFitBoard.kt) |
| **Định danh cảm xúc (`Điểm danh 1 chạm`)** | Gọi tên cảm xúc/tác nhân thành lời cụ thể làm giảm hoạt động hạch hạnh nhân thông qua vùng vỏ não trước trán bên phải (*Lieberman et al., 2007*). | 6 ô lớn 1 chạm (*Chán, Căng thẳng, Cô đơn, Mệt, Vô thức, Lo âu*) lưu riêng tư trên máy và **nạp đúng hồ sơ Nếu–Thì tương ứng ở Bước 4**. | [`extension/lib/presets.js`](extension/lib/presets.js)<br>[`extension/pages/redirect.js`](extension/pages/redirect.js)<br>[`android/.../PanicRescueScreen.kt`](android/app/src/main/java/org/acennn/android/ui/rescue/PanicRescueScreen.kt) |
| **Ý định thực thi (`Nhiều hồ sơ Nếu–Thì`)** | Cấu trúc *Nếu–Thì* cam kết trước giúp tự động khởi phát hành động ngay cả khi ý chí đang cạn kiệt (*Gollwitzer, 1999*). | Tạo riêng **hồ sơ Nếu–Thì cho từng lý do** (Căng thẳng, Chán, Cô đơn, v.v.) gắn với sở thích, **đồng hồ 30s tùy chọn** và nút 1 chạm **Mở ứng dụng sở thích** trên Android. | [`extension/pages/dashboard.js`](extension/pages/dashboard.js)<br>[`extension/lib/storage.js`](extension/lib/storage.js)<br>[`android/.../AceModels.kt`](android/app/src/main/java/org/acennn/android/data/AceModels.kt) |
| **Sức mạnh của sự dễ thương (`Thẻ Thú dễ thương`)** | Xem hình ảnh động vật dễ thương giúp thu hẹp sự chú ý và tăng độ cẩn trọng trong hành vi (*Nittono et al., 2012*). | Hoàn thành Bước 4 mở khóa bộ sưu tập **Thẻ Thú dễ thương** (*Shiba Nắng Mai, Gấu Trúc Đỏ Ấm Áp, Rái Cá Nổi Bềnh Bồng, Vịt Con Áo Mưa, Thỏ Mochi, Mèo Matcha Cuộn Tròn*) đồng thời thêm vào bộ meme. | [`extension/lib/cute-animals.js`](extension/lib/cute-animals.js)<br>[`android/.../CuteAnimalArt.kt`](android/app/src/main/java/org/acennn/android/ui/components/CuteAnimalArt.kt) |
| **Gamification SDT không đổ lỗi (`Khu bảo tồn sống`)** | Động lực nội tại (Tự chủ, Năng lực, Gắn kết; *Deci & Ryan, 2000*) và gamification White-Hat giúp giảm tỷ lệ bỏ cuộc so với công cụ tĩnh (*Litvin et al., 2020*). | **6 Cấp bậc tích lũy** và **Khu bảo tồn sống 7 giai đoạn** (*Đá Rêu → Cực Quang Đầy Sao*) + Nhiệm vụ ngày không áp lực & Bảng màu mở khóa. **XP không bao giờ reset về 0.** | [`extension/lib/gamification.js`](extension/lib/gamification.js)<br>[`extension/lib/sanctuary-art.js`](extension/lib/sanctuary-art.js)<br>[`android/.../Gamification.kt`](android/app/src/main/java/org/acennn/android/data/Gamification.kt)<br>[`android/.../LivingSanctuaryArt.kt`](android/app/src/main/java/org/acennn/android/ui/components/LivingSanctuaryArt.kt) |

---

## Kiến trúc Kỹ thuật Phần mềm & Quyền riêng tư

AceNNN đảm bảo **100% quyền riêng tư nội bộ** ngay từ thiết kế — không tài khoản, không SDK phân tích, không ghi log từ xa:

- **Chính sách Không HTML Sink (Extension):** Tuân thủ nghiêm ngặt CSP/AMO được kiểm tra bằng unit test — không có bất kỳ `innerHTML`, `outerHTML`, hay `insertAdjacentHTML` nào trong [`extension/`](extension/). Toàn bộ SVG được tạo qua DOM an toàn ([`extension/lib/dom.js`](extension/lib/dom.js)).
- **Ngắt phím cứng không theo dõi (Android):** [`accessibility_service_config.xml`](android/app/src/main/res/xml/accessibility_service_config.xml) đặt rõ `android:canRetrieveWindowContent="false"` — AceNNN về mặt vật lý không thể đọc nội dung màn hình, tin nhắn, thông báo hay mật khẩu. Chỉ sự kiện phím âm lượng tùy chọn mới được lắng nghe.
- **Tương thích JSON hai chiều `acennn_state_v1`:** Extension và Android dùng chung lược đồ sao lưu JSON (được kiểm tra chéo qua Node & JVM JUnit tests) để bạn chuyển toàn bộ sở thích, lý do, XP Khu bảo tồn, thẻ thú và bảng màu mượt mà giữa laptop và điện thoại.
- **Nguồn cộng đồng tự chủ:** Danh sách chặn mở đa nguồn (StevenBlack, HaGeZi, OISD) + nguồn meme an toàn (`meme-api.com` / gói JSON HTTPS mở có lọc chặt `!nsfw && !spoiler` và SVG offline dự phòng).

### Build & Kiểm tra cục bộ

```bash
# 1. Build gói Extension (dist/chrome, dist/firefox, dist/safari) & chạy toàn bộ JS test
npm run build
npm test

# 2. Đóng gói file nén .zip / .xpi phát hành
npm run package

# 3. Unit Test JVM & Debug APK Android (cần Java 17 + Android SDK 34)
cd android && gradle testDebugUnitTest assembleDebug
```

Xem đầy đủ đặc tả quyền riêng tư tại [PRIVACY.md](PRIVACY.md).

---

## Tài liệu tham khảo bình duyệt (Peer-Reviewed)

1. **Balban, M. Y., Neri, E., Kogon, M. M., Weed, L., Nouriani, B., Jo, B., Holl, G., Zeitzer, J. M., Spiegel, D., & Huberman, A. D. (2023).** Brief structured respiration practices enhance mood and reduce physiological arousal. *Cell Reports Medicine*, *4*(1), 100895. https://doi.org/10.1016/j.xcrm.2022.100895
2. **Gollwitzer, P. M. (1999).** Implementation intentions: Strong effects of simple plans. *American Psychologist*, *54*(7), 493–503. https://doi.org/10.1037/0003-066X.54.7.493
3. **Lieberman, M. D., Eisenberger, N. I., Crockett, M. J., Tom, S. M., Pfeifer, J. H., & Way, B. M. (2007).** Putting feelings into words: Affect labeling disrupts amygdala activity in response to affective stimuli. *Psychological Science*, *18*(5), 421–428. https://doi.org/10.1111/j.1467-9280.2007.01916.x
4. **Litvin, S., Saunders, R., Maier, M. A., & Lüttke, S. (2020).** Gamification as an approach to improve resilience and reduce attrition in mobile mental health interventions: A randomized controlled trial. *PLOS ONE*, *15*(9), e0237220. https://doi.org/10.1371/journal.pone.0237220
5. **Nittono, H., Fukushima, M., Yano, A., & Moriya, H. (2012).** The power of kawaii: Viewing cute images promotes a careful behavior and narrows attentional focus. *PLOS ONE*, *7*(9), e46362. https://doi.org/10.1371/journal.pone.0046362
6. **Ryan, R. M., & Deci, E. L. (2000).** Self-determination theory and the facilitation of intrinsic motivation, social development, and well-being. *American Psychologist*, *55*(1), 68–78. https://doi.org/10.1037/0003-066X.55.1.68
7. **Skorka-Brown, J., Andrade, J., Whalley, B., & May, J. (2015).** Playing Tetris decreases drug and other cravings in real world settings. *Addictive Behaviors*, *51*, 165–170. https://doi.org/10.1016/j.addbeh.2015.07.020

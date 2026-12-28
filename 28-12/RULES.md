# Rules — Tháng 2: Basic Technique

> Quy tắc tạo nội dung cho toàn bộ T2 (Bit Manipulation, Two Pointers, Sàng Nguyên Tố, Binary Search, Ternary Search).

---

## 1. Cấu trúc thư mục mỗi buổi

```
T2/<N>-<TenChuDe>/
├── ly-thuyet.md          # Lý thuyết chi tiết — bám sát 100% bài giảng
├── lythuyet.html         # HTML minh họa tương tác cho lý thuyết
├── README.md             # Đúc kết cô đọng + bảng bài tập
├── solution/
│   ├── <NN>-<TenBai>/
│   │   ├── <TenBai>.md   # Lời giải chi tiết theo phong cách giảng viên
│   │   └── index.html    # HTML minh họa tương tác cho lời giải
│   └── ...
└── src-Java/
    ├── P<NN>_<TenBai>.java
    └── ...
```

---

## 2. File `ly-thuyet.md` — Lý thuyết

### Nguyên tắc vàng
- **Bám sát 100% transcript bài giảng** — không bỏ sót bất kỳ chi tiết nào
- Dùng **tiếng Việt có dấu** đầy đủ xuyên suốt

### Cấu trúc bắt buộc
1. **Mở đầu**: Giảng viên dẫn dắt vào bài
2. **Từng bài toán**: Đề bài → Phân tích brute force → Nhận xét đơn điệu/tính chất → Thuật toán tối ưu
3. **Mã giả** đầy đủ cho mỗi bài (ưu tiên Java)
4. **Trace minh họa** chi tiết — từng bước với giá trị cụ thể (dạng code block, mỗi bước 1 dòng)
5. **Phân tích độ phức tạp** chi tiết — bảng thành phần + tổng
6. **Trích dẫn giảng viên**: Dùng blockquote với icon
   - `> 👨‍🏫 **Giảng viên:**` — lời giảng viên nguyên văn
   - `> 💡 **Tại sao?**` — giải thích sâu
   - `> 🎯 **Nhận xét:**` — nhận xét mấu chốt
   - `> ⚠️ **Sai lầm thường gặp:**` — cảnh báo bẫy
7. **Đúc kết** — bảng tổng kết + mindmap (Mermaid hoặc text)
8. **Lời khuyên từ giảng viên** — kết thúc bằng các trích dẫn lời khuyên

### Quy tắc Mermaid (GitHub rendering)
- **KHÔNG** dùng `()`, `²`, `→` trong node text
- Dùng `[]` cho tất cả node (root và con)
- Chỉ dùng ký tự ASCII thuần trong mindmap

---

## 3. File `lythuyet.html` — Minh họa lý thuyết

### Nguyên tắc
- **Bám sát 100% nội dung ly-thuyet.md** — HTML là phiên bản giàu hơn, không phải bản rút gọn
- Self-contained: **TẤT CẢ CSS/JS inline**, không có file riêng
- CDN cho phép: `cdnjs.cloudflare.com` (marked.js 12.0.1, highlight.js 11.9.0)

### Cấu trúc tab
- Mỗi bài toán / chủ đề chính = **1 tab riêng**
- Tab cuối = **Đúc kết + Lời khuyên**
- Mỗi tab phải có **ĐẦY ĐỦ**:
  - Nội dung lý thuyết (render từ markdown)
  - Lời giảng viên (blockquote)
  - Mã giả chi tiết
  - Trace minh họa
  - Phân tích độ phức tạp
  - **Minh họa tương tác** (canvas/DOM) — phần bổ sung, không thay thế nội dung

### Minh họa tương tác bắt buộc
- Dùng **canvas** hoặc **DOM** để vẽ
- Có slider, button step/auto, reset
- Có **log nhật ký** từng bước
- Phù hợp với bài toán:
  - Mảng → bar chart / trục số
  - Đồ thị hàm → canvas curve
  - Ma trận/grid → table grid
  - Heap/Stack → khối màu có animation
  - Thuật toán → step-by-step trace với highlight

### Giao diện
- Dark theme mặc định (`--bg:#0f172a`)
- Color tokens trên `:root`
- Gradient title, tab system, shadow cards
- CSS classes chuẩn: `.wrap`, `.tabs`/`.tab`/`.tc`, `.viz`, `.btn`, `.log`, `.stat`, `.md`
- Responsive: hoạt động trên mobile

---

## 4. File `solution/<NN>-<TenBai>/<TenBai>.md` — Lời giải

### Phong cách Socratic (bắt buộc)
Theo đúng cách tư duy của giảng viên Đinh Nguyên Khôi:

1. **Đề bài** — tóm tắt rõ ràng
2. **Phân tích Brute Force** — cách đơn giản nhất, tính độ phức tạp, giải thích tại sao chậm
3. **Nhận xét mấu chốt** — phát hiện tính chất (đơn điệu, unimodal, greedy...)
4. **Thuật toán tối ưu** — xây dựng từng bước, giải thích tại sao mỗi bước
5. **Mã giả** đầy đủ
6. **Trace minh họa** — TEXT format trong code block, mỗi bước 1 dòng với giá trị cụ thể
7. **Phân tích độ phức tạp** chi tiết — bảng thành phần
8. **Bảng so sánh tốc độ** — Brute Force vs Tối ưu
9. **Liên hệ** — tham chiếu bài đã học liên quan

### Quy tắc format
- Dùng blockquote `>` cho lời giảng viên và insight
- Trace phải ở dạng **TEXT** (code block), không chỉ trong mermaid
- Có section **"3. Minh họa ý tưởng"** với 3–5 Mermaid diagrams đa dạng

---

## 5. File `solution/<NN>-<TenBai>/index.html` — Minh họa lời giải

### Cấu trúc 3 tab bắt buộc
1. **🎮 Mô phỏng** — Minh họa tương tác với 5 giai đoạn Socratic:
   - Phase 1: Đề bài (input visualization)
   - Phase 2: Brute Force (animate naive approach)
   - Phase 3: Nhận xét / Tính chất (highlight pattern)
   - Phase 4: Thuật toán tối ưu (step-by-step animation)
   - Phase 5: Độ phức tạp (comparison chart)
2. **📝 Mã giả** — Pseudocode với comment tiếng Việt, highlight dòng đang chạy
3. **📖 Lời giải** — Render toàn bộ nội dung file `.md` bằng marked.js

### Kỹ thuật
- Self-contained: **TẤT CẢ CSS/JS inline**
- CDN: marked.js 12.0.1, highlight.js 11.9.0, mermaid 10.9.0 (từ cdnjs.cloudflare.com)
- Tab switch: `switchTab(i)` với mảng `['sim','pseudo','sol']`
- Dùng **canvas** cho visualization
- "Why boxes" pattern: `💡 Tại sao?` / `👨‍🏫 Giảng viên` / `🎯 Nhận xét`

### CSS reference (class chuẩn)
```
:root        — color tokens + dark mode
.wrap        — container
.title       — gradient text
.subtitle    — muted subtitle
.badge       — topic badge
.tabs/.tab/.tc — tab system
.p           — phase panel (shadow + border)
.pt          — phase title (icon + gap)
.why         — 3 variants (yellow/blue/purple) with ::before
.phases/.phase-btn(.num)/.phase-panel — 5-phase navigation
.arr-vis/.arr-bar — array visualization
.btn/.btn.primary — buttons
.ctrls       — control group
.stats/.stat — stat badges
.log/.log-e  — log entries (.ok/.fail/.info/.warn)
.cx-table    — complexity table
.cx-chart    — complexity bar chart
.sol         — markdown render (h1-h4, blockquote, pre, code, table)
```

---

## 6. File `src-Java/P<NN>_<TenBai>.java`

- Ngôn ngữ chính: **Java** (không tạo C++)
- Đặt tên: `P<NN>_<TenBai>.java` (NN = số thứ tự 2 chữ số)
- Comment tiếng Việt giải thích ý tưởng + độ phức tạp ở đầu file
- Dùng `Scanner` / `BufferedReader` cho input

---

## 7. File `README.md` — Đúc kết buổi học

- Tóm tắt kỹ thuật chính
- Template / mẫu code chuẩn (Java)
- Bảng bài tập: `#`, Tên bài, Kỹ thuật, Độ phức tạp, Link solution
- Nhận xét từ giảng viên (trích dẫn ngắn)

---

## 8. Checklist trước khi push

- [ ] `ly-thuyet.md` bám sát 100% transcript — không bỏ sót chi tiết
- [ ] `lythuyet.html` có đủ tab cho mỗi chủ đề + tab Đúc kết
- [ ] Mỗi tab HTML có: lý thuyết + mã giả + trace + minh họa tương tác
- [ ] Mỗi solution `.md` theo phong cách Socratic đầy đủ
- [ ] Mỗi solution `index.html` có 3 tab (Mô phỏng / Mã giả / Lời giải)
- [ ] Mô phỏng có 5 phase + step/auto + log
- [ ] `src-Java` đủ file cho mỗi bài
- [ ] Tiếng Việt có dấu xuyên suốt
- [ ] Mermaid mindmap không dùng `()`, `²`, `→`
- [ ] HTML self-contained (không file CSS/JS riêng)

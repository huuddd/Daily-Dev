# Tháng 2 — Basic Technique

> CP17 · TopAlgo · Phase 1 · Giảng viên: Đinh Nguyên Khôi

---

## Tổng quan

Tháng 2 tập trung vào **5 kỹ thuật nền tảng** của Competitive Programming:

| Buổi | Chủ đề | Kỹ thuật chính | Trạng thái |
|:----:|--------|---------------|:----------:|
| 1 | [Bit Manipulation](1-BitManipulation/) | AND, OR, XOR, bitmask, bit tricks | ✅ |
| 2 | [Two Pointers](2-TwoPointers/) | Hai con trỏ, cửa sổ trượt, merge | ✅ |
| 3 | [Sàng Nguyên Tố](3-SangNguyenTo/) | Sieve of Eratosthenes, phân tích thừa số | ✅ |
| 4 | [Binary Search](4-BinarySearch/) | BS trên mảng, BS trên kết quả, Interactive | ✅ |
| 5 | [Ternary Search](5-TernarySearch/) | Chặt tam phân, hàm unimodal | 🔄 |

---

## Quy tắc nội dung

> 📋 Xem chi tiết tại [`rules/RULES.md`](rules/RULES.md)

### Mỗi buổi bao gồm

```
<N>-<TenChuDe>/
├── ly-thuyet.md      ← Lý thuyết bám sát 100% bài giảng
├── lythuyet.html     ← Minh họa tương tác cho lý thuyết (đầy đủ nội dung + viz)
├── README.md         ← Đúc kết cô đọng
├── solution/         ← Lời giải từng bài
│   └── <NN>-<Bai>/
│       ├── <Bai>.md      ← Lời giải phong cách Socratic
│       └── index.html    ← 3 tab: Mô phỏng · Mã giả · Lời giải
└── src-Java/         ← Code Java
```

### Nguyên tắc cốt lõi

1. **Bám sát 100% bài giảng** — không bỏ sót bất kỳ chi tiết nào trong transcript
2. **Phong cách Socratic** — Brute force → Nhận xét → Phát hiện thuật toán → Tối ưu
3. **Minh họa tương tác** — mỗi file HTML phải có visualization đa dạng, dễ hiểu
4. **HTML self-contained** — tất cả CSS/JS inline, không file riêng
5. **Ngôn ngữ chính: Java** — không tạo file C++

### File HTML lý thuyết (`lythuyet.html`)

- Mỗi chủ đề/bài toán = **1 tab riêng** + tab Đúc kết cuối
- Mỗi tab có **ĐẦY ĐỦ**: nội dung lý thuyết + mã giả + trace + lời giảng viên + minh họa tương tác
- Không phải bản rút gọn — là **phiên bản giàu hơn** của ly-thuyet.md

### File HTML lời giải (`index.html`)

- **3 tab**: 🎮 Mô phỏng · 📝 Mã giả · 📖 Lời giải
- Mô phỏng có **5 giai đoạn** Socratic: Đề bài → Brute Force → Nhận xét → Thuật toán → Độ phức tạp
- Step-by-step + Auto play + Log nhật ký

---

## Tiến độ chi tiết

### Buổi 1 — Bit Manipulation
- [x] ly-thuyet.md
- [ ] lythuyet.html
- [x] README.md
- [x] solution/*.md + index.html (10 bài)
- [x] src-Java (10 file)

### Buổi 2 — Two Pointers
- [x] ly-thuyet.md
- [ ] lythuyet.html
- [x] README.md
- [x] solution/*.md + index.html (11 bài)
- [x] src-Java (11 file)

### Buổi 3 — Sàng Nguyên Tố
- [x] ly-thuyet.md
- [ ] lythuyet.html
- [x] README.md
- [ ] solution/*.md + index.html
- [ ] src-Java

### Buổi 4 — Binary Search
- [x] ly-thuyet.md
- [ ] lythuyet.html
- [x] README.md
- [x] solution/*.md + index.html (15 bài)
- [x] src-Java (15 file)

### Buổi 5 — Ternary Search
- [x] ly-thuyet.md
- [x] lythuyet.html ✨
- [ ] README.md
- [ ] solution/*.md + index.html
- [ ] src-Java

# Buổi 5 — Chặt tam phân (Ternary Search) · 9 Bài tập

> **CP17 · TopAlgo · Tháng 2 · Buổi 5**
> Giảng viên: Đinh Nguyên Khôi

---

## Tổng quan

Ternary Search (chặt tam phân) là kỹ thuật tìm cực trị (min/max) của hàm **unimodal** — hàm có dạng giảm rồi tăng (tìm min) hoặc tăng rồi giảm (tìm max). Mỗi bước chia đoạn thành 3 phần, so sánh f(u) và f(v) để loại 1/3 miền tìm kiếm.

**9 bài tập** dưới đây bao phủ mọi biến thể quan trọng của Ternary Search.

---

## Danh sách bài tập

| # | Bài | Dạng TS | Ý tưởng chính | Độ phức tạp |
|:-:|-----|:-------:|----------------|:-----------:|
| 01 | [Race Time](01-RaceTime/) | Số thực · Tìm min | f(t) = max\_pos - min\_pos là unimodal (hội tụ rồi phân tán) | O(100 × N) |
| 02 | [Devu and his Brother](02-DevuAndHisBrother/) | Số nguyên · Tìm min | Chi phí đưa min(a) ≥ max(b) theo ngưỡng x là hàm lồi | O(60 × (N+M)) |
| 03 | [Martian Programmer](03-MartianProgrammer/) | Số thực · **Tìm max** | work = time × performance, hàm unimodal ngược (tăng rồi giảm) | O(200 × 1) |
| 04 | [G2. Ruler](04-Ruler/) | Interactive · Ternary info | Mỗi query cho 3 kết quả → 3⁷ = 2187 > 998 → đủ 7 query | O(7) |
| 05 | [Consecutive Snakes](05-ConsecutiveSnakes/) | Số nguyên · Tìm min | f(X) = Σ\|s[i] - X - i×L\| là tổng trị tuyệt đối → unimodal | O(60 × N log N) |
| 06 | [Chia luồng mạng](06-ChiaLuongMang/) | Số thực · Tìm min | f(x) = a/(x+1) + b/(c-x+1) là tổng hai hàm lồi → lồi | O(100) |
| 07 | [Vùng phủ sóng](07-VungPhuSong/) | Số nguyên · Tìm min | TS + Two Pointers: tổng k khoảng cách lớn nhất là unimodal | O(60 × N) |
| 08 | [Chia tải](08-ChiaTai/) | Số nguyên · Tìm min | f(x) = ax² + b(n-x)² là parabol lồi, cực tiểu tại x\* = bn/(a+b) | O(60) |
| 09 | [Mức nguyên tố](09-MucNguyenTo/) | Số nguyên · Tìm min | Sàng Eratosthenes + TS trên chỉ số mảng primes[], chi phí bất đối xứng | O(M log log M + 60 × N) |

---

## Chi tiết từng bài

### Bài 1 — Race Time

> **Ternary Search trên số thực — Template chuẩn**

- **Đề bài:** N VĐV, vị trí tại thời điểm t: `P(t) = S[i]×t + D[i]`. Tìm min f(t) = max(P) - min(P) trong [0, K].
- **Nhận xét:** Ban đầu VĐV nhanh đuổi kịp → khoảng cách giảm. Sau đó VĐV nhanh vượt xa → khoảng cách tăng. Hàm giảm rồi tăng → unimodal.
- **Thuật toán:** Lặp 100 lần, chia [lo, hi] thành 3 phần, so sánh f(u) vs f(v).
- **Mẹo:** Với TS trên số thực, lặp 100 lần là đủ vì `(2/3)^100 ≈ 10⁻¹⁸`.

### Bài 2 — Devu and his Brother

> **Ternary Search trên số nguyên — Hàm chi phí ngưỡng**

- **Đề bài:** Hai dãy a, b. Tìm số thao tác ít nhất để min(a) ≥ max(b).
- **Nhận xét:** Chọn ngưỡng x, chi phí = Σmax(0, x-a[i]) + Σmax(0, b[j]-x). Hàm cost(x) là tổng các hàm lồi → lồi.
- **Thuật toán:** TS trên số nguyên. Khi hi - lo < 5 → brute force đoạn còn lại.
- **Mẹo:** Với TS trên số nguyên, **không dùng `hi - lo < EPS`** mà dùng `hi - lo > 3` rồi duyệt nốt. Dùng `long` tránh tràn số!

### Bài 3 — Martian Programmer

> **Ternary Search tìm CỰC ĐẠI — So sánh ngược**

- **Đề bài:** Lập trình viên trên sao Hỏa, chọn thời gian t (0 ≤ t ≤ H). Hiệu suất phụ thuộc t theo hàm bậc hai từng đoạn. Tối đa hóa work = t × perf(t).
- **Nhận xét:** Hàm work(t) tăng rồi giảm (tăng thời gian nhưng hiệu suất giảm) → unimodal ngược.
- **Thuật toán:** TS nhưng **so sánh ngược**: `if f(u) < f(v): lo = u` (thay vì `lo = u` khi `f(u) > f(v)`).
- **Mẹo:** Khi tìm **max** thay vì min, chỉ cần **đảo dấu so sánh**. Lặp 200 lần cho chắc.

### Bài 4 — G2. Ruler (hard version)

> **Interactive — Khai thác thông tin ternary**

- **Đề bài:** Thước kẻ thiếu số x (2 ≤ x ≤ 999). Query `? a b` → diện tích đo được. Tìm x trong ≤ 7 query.
- **Nhận xét:** Binary Search cho 1 bit/query → cần log₂(998) ≈ 10 query > 7. Nhưng mỗi query cho **3 trường hợp** (cả hai < x, một ≥ x, cả hai ≥ x) → 1.58 bit/query → 3⁷ = 2187 > 998.
- **Thuật toán:** Chia [lo, hi] thành 3 phần bằng nhau bằng 2 mốc a, b. Query `? a b`, dựa vào kết quả loại 2/3 miền.
- **Mẹo:** Khi mỗi query/phép đo cho **3 kết quả phân biệt** → nghĩ đến ternary. Nhớ `flush()` khi interactive!

### Bài 5 — Consecutive Snakes

> **Ternary Search trên tổng trị tuyệt đối**

- **Đề bài:** N rắn ở vị trí S[i], xếp liên tiếp cách nhau L bắt đầu từ X trong [A, B]. Tối thiểu tổng di chuyển.
- **Nhận xét:** Sort rắn → biến đổi c[i] = S[i] - i×L. Hàm f(X) = Σ|c[i] - X| là tổng khoảng cách tuyệt đối → lồi (cực tiểu tại trung vị).
- **Thuật toán:** Sort + TS trên X trong [A, B-N×L].
- **Mẹo:** Khi thấy **tổng |a[i] - x|**, đây luôn là hàm lồi → TS được. Biến đổi đại số trước để đơn giản hóa.

### Bài 6 — Chia luồng mạng

> **Ternary Search trên số thực — Hàm phân thức lồi**

- **Đề bài:** Chia băng thông c cho 2 máy chủ. Chi phí f(x) = a/(x+1) + b/(c-x+1). Tìm min, làm tròn.
- **Nhận xét:** f''(x) = 2a/(x+1)³ + 2b/(c-x+1)³ > 0 → f lồi chặt. Tổng hai hàm lồi luôn lồi.
- **Thuật toán:** TS trên [0, c] với 100 lần lặp, kết quả `round()`.
- **Mẹo:** Nếu chứng minh được **f'' > 0** → hàm lồi chặt → TS chắc chắn đúng. Nhớ **làm tròn** kết quả nếu đề yêu cầu!

### Bài 7 — Vùng phủ sóng

> **Ternary Search + Two Pointers**

- **Đề bài:** N thiết bị trên đường thẳng. Đặt trạm tại x, chi phí = tổng k khoảng cách lớn nhất. Tìm min.
- **Nhận xét:** Khi trạm ở quá trái hoặc quá phải → chi phí lớn. Ở giữa → chi phí nhỏ nhất → unimodal.
- **Thuật toán:** TS trên x. Tính f(x) bằng **two pointers** từ hai đầu mảng đã sort: so sánh khoảng cách trái và phải, lấy k cái lớn nhất.
- **Mẹo:** Khi cần tính "tổng k phần tử lớn nhất" trong dãy khoảng cách → **hai con trỏ** từ hai đầu mảng sorted hiệu quả hơn sort lại mỗi lần.

### Bài 8 — Chia tải

> **Ternary Search trên số nguyên — Hàm bậc hai**

- **Đề bài:** Chia n kiện hàng cho 2 máy, chi phí f(x) = ax² + b(n-x)². Tìm min.
- **Nhận xét:** f(x) là parabol hướng lên (hệ số bậc 2 = a+b > 0) → lồi, cực tiểu tại x* = bn/(a+b).
- **Thuật toán:** TS trên số nguyên [0, n]. Khi hi - lo ≤ 3 → brute force.
- **Mẹo:** Hàm bậc hai dương luôn lồi → luôn TS được. Có thể **tính trực tiếp** x* = bn/(a+b) rồi kiểm tra ⌊x*⌋ và ⌈x*⌉, nhưng TS an toàn hơn (tránh lỗi làm tròn).

### Bài 9 — Mức nguyên tố

> **Sàng Eratosthenes + Ternary Search trên chỉ số**

- **Đề bài:** N pin, đưa về cùng mức năng lượng p (p nguyên tố ≤ m). Chi phí giảm **gấp đôi** chi phí tăng.
- **Nhận xét:** Sàng nguyên tố → mảng primes[]. Chi phí theo index i trong primes[] là hàm lồi (do chi phí bất đối xứng, tối ưu lệch về phía tăng).
- **Thuật toán:** 1) Sàng Eratosthenes. 2) TS trên chỉ số i của mảng primes[]. 3) cost(i) = Σ chi phí mỗi pin.
- **Mẹo:** TS không nhất thiết trên giá trị — có thể TS trên **chỉ số** của mảng đã sort. Khi cost bất đối xứng, cực tiểu **lệch** về phía chi phí thấp hơn.

---

## Tổng hợp kỹ thuật

### 1. Hai dạng Ternary Search

| Dạng | Miền | Điều kiện dừng | Bài áp dụng |
|:-----|:----:|:--------------:|:-----------:|
| **Số thực** | lo, hi ∈ ℝ | Lặp 100-200 lần cố định | 01, 03, 06 |
| **Số nguyên** | lo, hi ∈ ℤ | `hi - lo > 3` rồi brute force | 02, 05, 07, 08, 09 |

### 2. Tìm min vs Tìm max

| Mục tiêu | So sánh | Loại bỏ | Bài |
|:--------:|:-------:|:-------:|:---:|
| **Tìm min** | f(u) > f(v) → lo = u | Loại phần trái | 01, 02, 05, 06, 07, 08, 09 |
| **Tìm max** | f(u) < f(v) → lo = u | **Đảo ngược** | 03 |

### 3. Nhận biết hàm unimodal

| Dấu hiệu | Giải thích | Ví dụ |
|:---------:|:----------:|:-----:|
| Tổng trị tuyệt đối Σ\|a[i] - x\| | Luôn lồi, min tại trung vị | Bài 02, 05 |
| Hàm bậc hai dương ax² + bx + c (a>0) | Parabol hướng lên → lồi | Bài 08, 09 |
| Tổng hàm lồi | Tổng các hàm lồi vẫn lồi | Bài 02, 06 |
| f'' > 0 trên toàn miền | Định nghĩa toán học của lồi | Bài 06 |
| Trực giác: "quá ít → tệ, quá nhiều → tệ" | Có điểm cân bằng ở giữa | Bài 01, 07, 08 |

### 4. Kỹ thuật kết hợp

| Kỹ thuật | Kết hợp với TS | Bài |
|:--------:|:--------------:|:---:|
| Two Pointers | Tính f(x) hiệu quả | 07 |
| Sàng Eratosthenes | Tiền xử lý miền TS | 09 |
| Interactive I/O | TS trên truy vấn | 04 |
| Sort + biến đổi đại số | Đơn giản hóa f(x) | 05 |

---

## Template chuẩn

### Ternary Search trên số thực (tìm min)

```java
double lo = LEFT, hi = RIGHT;
for (int i = 0; i < 100; i++) {
    double u = (2.0 * lo + hi) / 3.0;
    double v = (lo + 2.0 * hi) / 3.0;
    if (f(u) > f(v)) lo = u;
    else hi = v;
}
System.out.printf("%.6f%n", f(lo));
```

### Ternary Search trên số nguyên (tìm min)

```java
long lo = LEFT, hi = RIGHT;
while (hi - lo > 3) {
    long u = lo + (hi - lo) / 3;
    long v = hi - (hi - lo) / 3;
    if (f(u) > f(v)) lo = u + 1;
    else hi = v - 1;
}
long ans = Long.MAX_VALUE;
for (long x = lo; x <= hi; x++)
    ans = Math.min(ans, f(x));
```

### Ternary Search tìm max (đảo so sánh)

```java
// Chỉ thay dấu so sánh
if (f(u) < f(v)) lo = u;  // ngược lại!
else hi = v;
```

---

## Mẹo & Lưu ý quan trọng

### Từ giảng viên

> 👨‍🏫 "Chặt tam phân giống chặt nhị phân, nhưng thay vì hàm đơn điệu thì nó xử lý hàm lồi — hàm giảm rồi tăng. Mỗi bước loại 1/3 thay vì 1/2."

> 👨‍🏫 "Trên số thực, lặp 100 lần là đủ chính xác. Trên số nguyên, khi đoạn còn nhỏ (< 5 phần tử) thì brute force nốt."

> 👨‍🏫 "Muốn tìm max thì chỉ cần đảo dấu so sánh — logic hoàn toàn tương tự."

> 👨‍🏫 "Khi thấy bài yêu cầu tối ưu một đại lượng mà hàm mục tiêu không đơn điệu nhưng có dạng lồi → nghĩ ngay Ternary Search."

### Bẫy thường gặp

| Bẫy | Hậu quả | Cách tránh |
|:----|:--------|:-----------|
| Dùng `int` thay `long` | Tràn số khi a[i] ≤ 10⁹ | Luôn dùng `long` cho chi phí |
| TS số nguyên dừng sai | WA do bỏ sót cực trị | Khi `hi-lo ≤ 3` → brute force |
| Quên `flush()` trong interactive | TLE/RE | `System.out.flush()` sau mỗi query |
| Nhầm min/max → sai so sánh | WA | Tìm min: `f(u) > f(v) → lo = u`. Tìm max: đảo. |
| Quên sort trước TS | Hàm f(x) không còn unimodal | Sort đầu vào khi cần (bài 05, 07) |
| Quên làm tròn kết quả | WA | Đọc kỹ output format, dùng `Math.round()` |

---

## Cấu trúc thư mục

```
solution/
├── README.md           ← file này
├── 01-RaceTime/
│   ├── RaceTime.md     ← lời giải chi tiết
│   └── index.html      ← minh họa tương tác
├── 02-DevuAndHisBrother/
│   ├── DevuAndHisBrother.md
│   └── index.html
├── 03-MartianProgrammer/
│   ├── MartianProgrammer.md
│   └── index.html
├── 04-Ruler/
│   ├── Ruler.md
│   └── index.html
├── 05-ConsecutiveSnakes/
│   ├── ConsecutiveSnakes.md
│   └── index.html
├── 06-ChiaLuongMang/
│   ├── ChiaLuongMang.md
│   └── index.html
├── 07-VungPhuSong/
│   ├── VungPhuSong.md
│   └── index.html
├── 08-ChiaTai/
│   ├── ChiaTai.md
│   └── index.html
└── 09-MucNguyenTo/
    ├── MucNguyenTo.md
    └── index.html
```

Mỗi bài gồm:
- **`.md`** — Lời giải chi tiết theo phong cách giảng viên (Socratic flow)
- **`index.html`** — Minh họa tương tác 3 tab (Mô phỏng 5 phase / Mã giả / Lời giải)

Code Java tương ứng: `../src-Java/P01_RaceTime.java` → `P09_MucNguyenTo.java`

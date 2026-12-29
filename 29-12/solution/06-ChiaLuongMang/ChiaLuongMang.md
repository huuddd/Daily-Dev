# Chia luồng mạng — Chặt tam phân trên số thực

> CP17 · T2 · Buổi 5 · Bài 6

---

## 1. Đề bài

Hai máy chủ chia sẻ một lượng băng thông `c`. Nếu cấp cho máy thứ nhất lượng `x` và máy thứ hai lượng `c - x`, tổng độ trễ là:

```
f(x) = a / (x + 1) + b / (c - x + 1)
```

Băng thông `x` có thể là **số thực** bất kỳ trong đoạn `[0, c]`.

**Hỏi:** Tổng độ trễ nhỏ nhất, **làm tròn** đến số nguyên gần nhất (tức `⌊V + 0.5⌋`).

### Ví dụ

| Input (a, b, c) | Output |
|:----------------:|:------:|
| 3, 7, 10 | 2 |
| 1, 1, 0 | 2 |
| 100, 1, 3 | 26 |

---

## 2. Phân tích Brute Force

### 2.1. Duyệt tất cả giá trị x

Vì `x` là số thực → không thể duyệt hết. Nhưng ta có thể rời rạc hóa:

```
ans = INF
for x: 0.000 → c, bước 0.001:
    ans = min(ans, f(x))
print(round(ans))
```

Với `c ≤ 10⁶` và bước 0.001 → 10⁹ bước → **TLE!**

---

## 3. Nhận xét mấu chốt — Hàm lồi

### 3.1. Phân tích đạo hàm

```
f(x) = a / (x+1) + b / (c-x+1)

f'(x) = -a / (x+1)² + b / (c-x+1)²

f''(x) = 2a / (x+1)³ + 2b / (c-x+1)³
```

> 🎯 **Nhận xét:** `f''(x) > 0` với mọi `x ∈ [0, c]` (vì `a, b ≥ 1`) → hàm **strictly convex** (lồi chặt) → có **đúng 1 cực tiểu** → unimodal!

> 👨‍🏫 **Giảng viên:** "Khi tăng `x`, phần độ trễ của máy thứ nhất giảm nhưng mức giảm ngày càng nhỏ; phần độ trễ của máy thứ hai tăng và mức tăng ngày càng lớn. Vì vậy tổng độ trễ giảm rồi tăng — dùng chặt tam phân."

### 3.2. Minh họa trực quan

```
f(x)
  |  \                    /
  |   \                  /
  |    \                /
  |     \              /
  |      \            /
  |       \          /
  |        \________/
  |            ↑
  |         cực tiểu
  |_________________________→ x
  0                         c
```

Giải thích:
- **x ≈ 0:** Máy 1 gần như không có băng thông → `a/(0+1)` lớn → tổng trễ cao
- **x ≈ c:** Máy 2 gần như không có băng thông → `b/(0+1)` lớn → tổng trễ cao
- **x ở giữa:** Cân bằng tải → tổng trễ nhỏ nhất

---

## 4. Thuật toán — Ternary Search trên số thực

### 4.1. Mã giả

```
function f(x, a, b, c):
    return a / (x + 1) + b / (c - x + 1)

lo = 0.0
hi = c

for step: 1 → 100:
    u = (2 * lo + hi) / 3           // tương đương lo + (hi-lo)/3
    v = (lo + 2 * hi) / 3           // tương đương hi - (hi-lo)/3

    if f(u) > f(v):
        lo = u                      // cực tiểu ở [u, hi]
    else:
        hi = v                      // cực tiểu ở [lo, v]

ans = f(lo)
print(floor(ans + 0.5))             // làm tròn
```

> 💡 **Tại sao 100 bước là đủ?** Sau mỗi bước, khoảng `[lo, hi]` giảm còn `2/3`. Sau 100 bước: `(2/3)¹⁰⁰ ≈ 2.5 × 10⁻¹⁸` → sai số nhỏ hơn `10⁻¹²` — dư sức cho 6 chữ số thập phân.

> 💡 **Tại sao dùng `(2*lo + hi) / 3` thay vì `lo + (hi-lo) / 3`?** Hai cách viết tương đương về toán học. Dạng `(2*lo + hi) / 3` hay được dùng trong code C++ vì ngắn gọn hơn.

---

## 5. Trace minh họa — a=3, b=7, c=10

```
f(x) = 3/(x+1) + 7/(10-x+1) = 3/(x+1) + 7/(11-x)

lo = 0, hi = 10

--- Bước 1 ---
u = (0+10)/3 = 3.333
v = (0+20)/3 = 6.667
f(u) = 3/4.333 + 7/7.667 = 0.692 + 0.913 = 1.605
f(v) = 3/7.667 + 7/4.333 = 0.391 + 1.616 = 2.007
f(u) < f(v) → hi = 6.667

--- Bước 2 ---
lo=0, hi=6.667
u = 2.222, v = 4.444
f(u) = 3/3.222 + 7/8.778 = 0.931 + 0.797 = 1.729
f(v) = 3/5.444 + 7/6.556 = 0.551 + 1.068 = 1.619
f(u) > f(v) → lo = 2.222

--- Bước 3 ---
lo=2.222, hi=6.667
u = 3.704, v = 5.185
f(u) = 3/4.704 + 7/7.296 = 0.638 + 0.959 = 1.597
f(v) = 3/6.185 + 7/5.815 = 0.485 + 1.204 = 1.689
f(u) < f(v) → hi = 5.185

...sau 100 bước...
lo ≈ 3.529, f(lo) ≈ 1.590

floor(1.590 + 0.5) = floor(2.090) = 2 ✓
```

### Kiểm tra bằng đạo hàm

```
f'(x) = 0 → -3/(x+1)² + 7/(11-x)² = 0
→ 7(x+1)² = 3(11-x)²
→ √7 × (x+1) = √3 × (11-x)
→ x(√7 + √3) = 11√3 - √7
→ x = (11√3 - √7) / (√7 + √3) ≈ 3.529 ✓
```

---

## 6. Xử lý trường hợp đặc biệt — c = 0

```
c = 0 → x chỉ có thể = 0
f(0) = a/(0+1) + b/(0-0+1) = a + b

Ví dụ: a=1, b=1, c=0 → f(0) = 2 ✓
```

> ⚠️ **Sai lầm thường gặp:** Quên trường hợp `c = 0`. Khi `c = 0`, đoạn `[lo, hi] = [0, 0]`, ternary search vẫn chạy đúng nhưng cần đảm bảo không chia cho 0 trong hàm `f`.

---

## 7. Phân tích độ phức tạp

| Thành phần | Chi phí |
|:----------:|:-------:|
| Ternary Search | 100 lần lặp |
| Hàm f(x) | O(1) |
| **Tổng mỗi test** | **O(100)** |
| Tổng T test | O(100 × T) ≈ 2400 |

---

## 8. Bảng so sánh tốc độ

| Phương pháp | Độ phức tạp | c=10⁶ |
|:-----------:|:-----------:|:-----:|
| Brute Force (bước 0.001) | O(c / ε) | ~10⁹ — TLE |
| Ternary Search | O(100) | 100 ✓ |

---

## 9. Liên hệ

- **Race Time** (Bài 1): Cùng pattern ternary search trên số thực, hàm unimodal.
- **Chia tải** (Bài 8): Tương tự — chia tải giữa 2 máy, hàm bậc 2 convex.
- Nhận xét: Khi hàm mục tiêu là **tổng 2 hàm ngược chiều** (một giảm, một tăng) trên cùng biến → thường tạo ra hàm unimodal → ternary search.

> 👨‍🏫 **Giảng viên:** "Mọi người để ý: bài này hàm f(x) liên tục trên số thực, nên dùng vòng lặp cố định 100 lần thay vì `while`. Nhớ công thức chia 3: `u = (2*lo + hi) / 3` và `v = (lo + 2*hi) / 3`."

> 💡 **Mẹo làm tròn:** Đề bài đảm bảo giá trị tối ưu cách mọi số dạng `z + 0.5` ít nhất `0.001`, nên `floor(V + 0.5)` luôn cho kết quả đúng.

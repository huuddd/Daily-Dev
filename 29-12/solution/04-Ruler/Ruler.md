# G2. Ruler (hard version) — Lập trình tương tác + Chặt tam phân

> CP17 · T2 · Buổi 5 · Bài 4

---

## 1. Đề bài

Có một thước kẻ bí mật bị **thiếu số `x`** (2 ≤ x ≤ 999). Khi đo một vật có chiều dài `y`:
- Nếu `y < x` → thước đo đúng: trả về `y`
- Nếu `y ≥ x` → thước đo sai: trả về `y + 1`

Ta được phép hỏi: `? a b` → hệ thống đo hai cạnh của hình chữ nhật `a × b` bằng thước bí mật rồi trả về **diện tích đo được**.

**Hỏi:** Tìm `x` với **không quá 7 câu hỏi**.

---

## 2. Phân tích — Cách tiếp cận đơn giản

### 2.1. Ý tưởng ban đầu — Binary Search với `? 1 mid`

Nếu hỏi `? 1 mid`:
- Cạnh `a = 1` luôn đo đúng (vì `1 < x` với `x ≥ 2`)
- Cạnh `b = mid`: nếu `mid < x` → kết quả = `1 × mid = mid`; nếu `mid ≥ x` → kết quả = `1 × (mid+1) = mid + 1`

```
Nếu kết quả == mid     → x > mid   → lo = mid + 1
Nếu kết quả == mid + 1 → x ≤ mid   → hi = mid
```

> 💡 **Tại sao cách này chưa đủ?** Miền tìm kiếm [2, 999] có 998 giá trị. Binary search cần `log₂(998) ≈ 10` câu hỏi — vượt giới hạn 7!

### 2.2. Tính số câu hỏi cần thiết

| Phương pháp | Mỗi câu hỏi loại | Số câu hỏi cần | Giới hạn |
|:-----------:|:-----------------:|:--------------:|:--------:|
| Binary Search (`? 1 mid`) | 1/2 miền | ~10 | ✗ |
| Ternary Search (`? m1 m2`) | 1/3 miền | ~7 | ✓ |

> 🎯 **Nhận xét:** Mỗi câu hỏi `? a b` với `a ≠ b` cho ta **nhiều hơn 1 bit** thông tin! Ta có thể chia miền thành 3 phần → `3⁷ = 2187 > 998` → đủ!

---

## 3. Nhận xét mấu chốt — Truy vấn hình chữ nhật cho 3 trường hợp

> 👨‍🏫 **Giảng viên:** "Mỗi lần hỏi `? a b`, hệ thống đo 2 cạnh. Nếu chọn `a` và `b` khéo léo, kết quả cho ta biết `x` nằm trong đoạn nào trong 3 đoạn."

Khi hỏi `? a b` với `a < b`, kết quả phụ thuộc vào vị trí của `x`:

```
Trường hợp 1: x > b      → cả hai cạnh đo đúng     → kết quả = a × b
Trường hợp 2: a < x ≤ b  → chỉ cạnh b đo sai       → kết quả = a × (b+1)
Trường hợp 3: x ≤ a      → cả hai cạnh đo sai       → kết quả = (a+1) × (b+1)
```

> 💡 **Tại sao 3 trường hợp cho ra 3 kết quả khác nhau?** Vì `a × b < a × (b+1) < (a+1) × (b+1)` (với `a, b > 0`). Ba giá trị này **luôn phân biệt** → ta biết chính xác `x` thuộc đoạn nào!

**Mỗi câu hỏi chia miền thành 3 phần** → đây chính là **Ternary Search trên bài tương tác**!

---

## 4. Thuật toán — Ternary Search tương tác

### 4.1. Mã giả

```
lo = 2, hi = 999

for step: 1 → 7:
    if lo == hi:
        break                           // đã tìm được

    // Chia [lo, hi] thành 3 phần
    a = lo + (hi - lo) / 3              // điểm chia 1/3
    b = hi - (hi - lo) / 3              // điểm chia 2/3

    if a == b:
        b = a + 1                       // đảm bảo a < b

    Hỏi: ? a b
    Nhận kết quả result

    if result == a * b:
        // x > b → tìm trong [b+1, hi]
        lo = b + 1
    else if result == a * (b + 1):
        // a < x ≤ b → tìm trong [a+1, b]
        lo = a + 1
        hi = b
    else:
        // x ≤ a → tìm trong [lo, a]
        hi = a

In ra: ! lo
```

### 4.2. Tại sao 7 lần là đủ?

```
Miền ban đầu: 998 giá trị
Sau 1 lần: 998 / 3 ≈ 333
Sau 2 lần: 333 / 3 ≈ 111
Sau 3 lần: 111 / 3 ≈ 37
Sau 4 lần: 37 / 3 ≈ 13
Sau 5 lần: 13 / 3 ≈ 5
Sau 6 lần: 5 / 3 ≈ 2
Sau 7 lần: 2 / 3 ≈ 1  ✓ → tìm được!
```

> 🎯 **Nhận xét:** `3⁷ = 2187 > 998` → 7 bước ternary search đủ để tìm chính xác `x`.

---

## 5. Trace minh họa — x = 100

```
lo = 2, hi = 999

--- Bước 1 ---
a = 2 + (999-2)/3 = 334
b = 999 - (999-2)/3 = 666
Hỏi: ? 334 666
x=100 ≤ 334 → result = 335 × 667 = 223445
So sánh: 334×666=222444, 334×667=222878, 335×667=223445
→ result == (a+1)×(b+1) → x ≤ a → hi = 334

--- Bước 2 ---
lo=2, hi=334
a = 2 + (334-2)/3 = 112
b = 334 - (334-2)/3 = 224
Hỏi: ? 112 224
x=100 ≤ 112 → result = 113 × 225 = 25425
→ x ≤ a → hi = 112

--- Bước 3 ---
lo=2, hi=112
a = 2 + (112-2)/3 = 38
b = 112 - (112-2)/3 = 76
Hỏi: ? 38 76
x=100 > 76 → result = 38 × 76 = 2888
→ x > b → lo = 77

--- Bước 4 ---
lo=77, hi=112
a = 77 + (112-77)/3 = 88
b = 112 - (112-77)/3 = 101
Hỏi: ? 88 101
x=100 → 88 < 100 ≤ 101 → result = 88 × 102 = 8976
So sánh: 88×101=8888, 88×102=8976
→ result == a×(b+1) → lo=89, hi=101

--- Bước 5 ---
lo=89, hi=101
a = 89 + (101-89)/3 = 93
b = 101 - (101-89)/3 = 97
Hỏi: ? 93 97
x=100 > 97 → result = 93 × 97 = 9021
→ x > b → lo = 98

--- Bước 6 ---
lo=98, hi=101
a = 98 + (101-98)/3 = 99
b = 101 - (101-98)/3 = 100
Hỏi: ? 99 100
x=100 → 99 < 100 ≤ 100 → result = 99 × 101 = 9999
→ lo=100, hi=100

--- Bước 7 ---
lo == hi == 100 → break

→ In: ! 100 ✓ (dùng 6 câu hỏi)
```

---

## 6. Phân tích độ phức tạp

| Thành phần | Chi phí |
|:----------:|:-------:|
| Số câu hỏi | Tối đa 7 (≤ log₃(998)) |
| Mỗi câu hỏi | O(1) — chỉ tính toán so sánh |
| **Tổng mỗi test** | **O(7)** |

---

## 7. Bảng so sánh

| Phương pháp | Số câu hỏi | Đủ cho [2, 999]? |
|:-----------:|:----------:|:-----------------:|
| BS với `? 1 mid` | ~10 | ✗ |
| TS với `? a b` | ≤ 7 | ✓ |

---

## 8. Liên hệ

- **Hidden Number** (Buổi 4): Cũng là bài tương tác, nhưng dùng BS đơn giản vì giới hạn 30 câu hỏi rộng rãi.
- **Hidden Integer** (Buổi 4): Tương tự, BS tương tác cơ bản.
- Bài này nâng cấp: **mỗi truy vấn cho nhiều thông tin hơn** → chuyển từ BS sang TS, giảm số câu hỏi từ 10 xuống 7.

> 👨‍🏫 **Giảng viên:** "Khi giới hạn số câu hỏi quá chặt cho binary search, hãy nghĩ cách khai thác thêm thông tin từ mỗi câu hỏi. Ở đây, truy vấn hình chữ nhật `? a b` với `a ≠ b` cho 3 trường hợp phân biệt — chính là ternary search."

> ⚠️ **Sai lầm thường gặp:** Quên xử lý trường hợp `a == b` khi miền tìm kiếm nhỏ. Khi `a == b`, chỉ có 2 trường hợp (đo đúng hoặc đo sai cả hai) → phải đảm bảo `a < b`.

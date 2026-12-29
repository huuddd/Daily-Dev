# Bài 8 — Chia tải

> Ternary Search trên số nguyên · Hàm bậc hai lồi

---

## 1. Đề bài

Có `n` kiện hàng cần chia cho **hai máy**. Nếu máy thứ nhất xử lý `x` kiện và máy thứ hai xử lý `n - x` kiện, tổng điện năng tiêu thụ là:

```
f(x) = a·x² + b·(n-x)²
```

Hãy tìm tổng điện năng **nhỏ nhất**. Mỗi máy có thể không xử lý kiện nào (`x` nguyên trong `[0, n]`).

### Ví dụ

```
Test 1: n=10, a=2, b=3
  f(0) = 2·0 + 3·100 = 300
  f(4) = 2·16 + 3·36 = 32 + 108 = 140
  f(6) = 2·36 + 3·16 = 72 + 48 = 120 ← min
  f(10) = 2·100 + 3·0 = 200
  → Đáp án: 120

Test 2: n=0, a=8, b=5
  f(0) = 0 → Đáp án: 0

Test 3: n=1, a=7, b=2
  f(0) = 7·0 + 2·1 = 2 ← min
  f(1) = 7·1 + 2·0 = 7
  → Đáp án: 2
```

---

## 2. Phân tích Brute Force

Duyệt tất cả `x` từ `0` đến `n`:

```
ans = INF
for x: 0 → n:
    cost = a * x * x + b * (n - x) * (n - x)
    ans = min(ans, cost)
```

| Thành phần | Chi phí |
|:----------:|:-------:|
| Duyệt x | O(n) |
| **Tổng** | **O(n)** |

Với `n` lên tới `10⁶` → O(n) vẫn chạy được, nhưng bài này là **bài mẫu** để luyện Ternary Search. Và nếu `n` lên tới `10¹⁸` thì brute force sẽ TLE.

---

## 3. Nhận xét mấu chốt — Hàm lồi

> 🎯 **Nhận xét:** `f(x) = ax² + b(n-x)²` là hàm bậc hai với hệ số dương → **parabol mở lên** → hàm **lồi** (giảm rồi tăng).

Chứng minh bằng hiệu liên tiếp:

```
f(x+1) - f(x) = a·(2x+1) - b·(2(n-x) - 1)
              = (2a + 2b)·x + (a + b - 2bn)
```

> 💡 **Tại sao?** Biểu thức `f(x+1) - f(x)` là hàm **tuyến tính tăng** theo `x` (vì hệ số `2a + 2b > 0`). Nghĩa là:
> - Lúc đầu `f(x+1) - f(x) < 0` → `f` đang **giảm**
> - Đến một lúc `f(x+1) - f(x) > 0` → `f` bắt đầu **tăng**
>
> → Hàm **giảm rồi tăng** → dùng **Ternary Search**!

> 👨‍🏫 **Giảng viên:** "Khi mà hiệu liên tiếp tăng dần, có nghĩa là chi phí ban đầu giảm rồi tăng. Nếu có hai điểm tối ưu liền nhau thì cả hai đều hợp lệ."

---

## 4. Thuật toán — Ternary Search trên số nguyên

```
lo = 0, hi = n

while hi - lo > 3:
    u = lo + (hi - lo) / 3
    v = hi - (hi - lo) / 3

    if f(u) <= f(v):
        hi = v - 1          // cực tiểu không nằm bên phải v
    else:
        lo = u + 1           // cực tiểu không nằm bên trái u

// Duyệt brute force đoạn nhỏ còn lại
ans = f(lo)
for x = lo+1 → hi:
    ans = min(ans, f(x))
```

> ⚠️ **Lưu ý trên số nguyên:** Khi `hi - lo ≤ 3`, ta duyệt hết thay vì tiếp tục chia. Nếu không, có thể bỏ sót đáp án do làm tròn.

---

## 5. Mã giả Java

```java
long f(long x, long n, long a, long b) {
    return a * x * x + b * (n - x) * (n - x);
}

// Main
long lo = 0, hi = n;
while (hi - lo > 3) {
    long u = lo + (hi - lo) / 3;
    long v = hi - (hi - lo) / 3;
    if (f(u, n, a, b) <= f(v, n, a, b))
        hi = v - 1;
    else
        lo = u + 1;
}
long ans = f(lo, n, a, b);
for (long x = lo + 1; x <= hi; x++)
    ans = Math.min(ans, f(x, n, a, b));
```

---

## 6. Trace minh họa

```
n=10, a=2, b=3
f(x) = 2x² + 3(10-x)²

lo=0, hi=10

--- Bước 1 ---
  u = 0 + (10-0)/3 = 3
  v = 10 - (10-0)/3 = 7
  f(3) = 2·9 + 3·49 = 18 + 147 = 165
  f(7) = 2·49 + 3·9 = 98 + 27 = 125
  f(3)=165 > f(7)=125 → lo = 4

--- Bước 2 ---
  lo=4, hi=10
  u = 4 + (10-4)/3 = 6
  v = 10 - (10-4)/3 = 8
  f(6) = 2·36 + 3·16 = 72 + 48 = 120
  f(8) = 2·64 + 3·4 = 128 + 12 = 140
  f(6)=120 < f(8)=140 → hi = 7

--- hi - lo = 3 → brute force [4,5,6,7] ---
  f(4) = 2·16 + 3·36 = 32 + 108 = 140
  f(5) = 2·25 + 3·25 = 50 + 75 = 125
  f(6) = 72 + 48 = 120 ← min
  f(7) = 98 + 27 = 125

→ ans = 120 ✓
```

---

## 7. Phân tích độ phức tạp

| Thành phần | Chi phí |
|:----------:|:-------:|
| Ternary Search | O(log n) |
| Tính f(x) | O(1) |
| Brute force cuối | O(1) (≤ 4 phần tử) |
| **Tổng** | **O(log n)** |

---

## 8. So sánh tốc độ

| Phương pháp | Độ phức tạp | n = 10⁶ |
|:-----------:|:-----------:|:-------:|
| Brute Force | O(n) | 10⁶ ✓ (nhưng chậm) |
| Đạo hàm (công thức) | O(1) | Nhanh nhất |
| **Ternary Search** | **O(log n)** | ~ 20 bước ✓ |

> 💡 **Bonus — Giải bằng công thức:** Đạo hàm `f'(x) = 2ax - 2b(n-x) = 0` → `x* = bn/(a+b)`. Nhưng Ternary Search tổng quát hơn — dùng được cho mọi hàm lồi, kể cả khi không có công thức đạo hàm.

---

## 9. Liên hệ

- **Devu and his Brother** (Bài 2): Cùng pattern ternary search trên số nguyên, duyệt brute force khi đoạn nhỏ.
- **Chia luồng mạng** (Bài 6): Cùng bản chất chia tải cho 2 thành phần, nhưng bài đó trên số thực.
- **Race Time** (Bài 1): Ternary search tìm cực tiểu trên hàm unimodal — cùng ý tưởng, khác ở kiểu dữ liệu (thực vs nguyên).

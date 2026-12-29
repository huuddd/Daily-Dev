# Bài 2 — Devu and his Brother

## 1. Đề bài

Cho 2 dãy số:
- Dãy `a` gồm `N` phần tử (của Devu)
- Dãy `b` gồm `M` phần tử (của em trai)

Mỗi thao tác: chọn một phần tử bất kỳ trong `a` hoặc `b`, **tăng 1** hoặc **giảm 1**.

**Hỏi:** Số thao tác ít nhất để `min(a) ≥ max(b)`?

**Giới hạn:** `1 ≤ N, M ≤ 10⁵`, `1 ≤ a[i], b[j] ≤ 10⁹`

### Ví dụ

```
Test 1: N=2, M=2, a=[2,3], b=[3,5] → 3
Test 2: N=3, M=2, a=[1,2,3], b=[3,4] → 4
Test 3: N=3, M=2, a=[4,5,6], b=[1,2] → 0
```

---

## 2. Phân tích Brute Force

Thử mọi giá trị ngưỡng `x` từ `1` đến `10⁹`, tính chi phí để đưa tất cả `a[i] ≥ x` và tất cả `b[j] ≤ x`.

```
minCost = INF
for x: 1 → 10^9:
    cost = 0
    for mỗi a[i]: cost += max(0, x - a[i])    // kéo lên
    for mỗi b[j]: cost += max(0, b[j] - x)    // kéo xuống
    minCost = min(minCost, cost)
```

| Thành phần | Chi phí |
|:----------:|:-------:|
| Duyệt x | O(10⁹) |
| Tính cost | O(N + M) |
| **Tổng** | **O(10⁹ × (N + M)) ≈ 10¹⁴** |

> 💡 **Tại sao chậm?** Duyệt 10⁹ giá trị x, mỗi giá trị tính O(N+M) → quá chậm.

---

## 3. Nhận xét mấu chốt — Hàm lồi (unimodal)

> 👨‍🏫 **Giảng viên:** "Mọi người tưởng tượng mấy cái số trong dãy A là những cái điểm màu đỏ, mấy cái số trong dãy B là điểm màu xanh. Giả sử mọi người vẽ một đường xanh lá cây — cái ranh giới. Những thằng xanh nào ở trên phải kéo xuống, những thằng đỏ nào ở dưới phải kéo lên."

Gọi `x` là **vạch mức** (ngưỡng):

```
cost(x) = Σ max(0, x - a[i])    // chi phí kéo các a[i] < x lên
        + Σ max(0, b[j] - x)    // chi phí kéo các b[j] > x xuống
```

Phân tích khi di chuyển vạch mức:

> 🎯 **Nhận xét:**
> - **Vạch mức quá cao (x lớn):** Mọi xanh OK nhưng nhiều đỏ phải kéo lên xa → chi phí lớn
> - **Vạch mức vừa phải:** Chỉ vài đỏ kéo lên + vài xanh kéo xuống → **chi phí nhỏ nhất**
> - **Vạch mức quá thấp (x nhỏ):** Mọi đỏ OK nhưng nhiều xanh phải kéo xuống xa → chi phí lớn

> 👨‍🏫 **Giảng viên:** "Nếu cái đường vạch mức càng cao thì khoảng cách di chuyển của mấy cái điểm đỏ sẽ càng lớn. Mà kéo vạch mức xuống thì tổng khoảng cách nhỏ lại. Nhưng kéo xuống nữa thì tổng khoảng cách lại to lên."

→ Hàm `cost(x)` có dạng **lồi** (giảm rồi tăng) → dùng **Ternary Search**!

> 💡 **Tại sao hàm cost(x) lồi?**
> - Phần `Σ max(0, x - a[i])` là tổng các hàm lồi (mỗi `max(0, x-a[i])` lồi)
> - Phần `Σ max(0, b[j] - x)` cũng là tổng các hàm lồi (mỗi `max(0, b[j]-x)` lồi)
> - Tổng các hàm lồi vẫn lồi → `cost(x)` lồi!

---

## 4. Thuật toán tối ưu — Ternary Search trên số nguyên

### 4.1. Hàm cost(x)

```java
long cost(long x) {
    long ret = 0;
    for (int i = 0; i < n; i++)
        if (a[i] < x) ret += x - a[i];     // kéo lên
    for (int i = 0; i < m; i++)
        if (b[i] > x) ret += b[i] - x;     // kéo xuống
    return ret;
}
```

### 4.2. Ternary Search trên số nguyên

```
lo = 1, hi = 10^9
ans = INF

while lo <= hi:
    if hi - lo < 5:                     // đoạn nhỏ → brute force
        for i: lo → hi:
            ans = min(ans, cost(i))
        break

    u = (2 * lo + hi) / 3
    v = (lo + 2 * hi) / 3
    fu = cost(u)
    fv = cost(v)

    if fu > fv:
        ans = min(ans, fv)
        lo = u + 1                      // loại phần trái
    else:
        ans = min(ans, fu)
        hi = v - 1                      // loại phần phải

return ans
```

> 💡 **Tại sao cần brute force đoạn nhỏ?** Trên số nguyên, khi chia 3 phần, `u` và `v` có thể trùng nhau hoặc bỏ sót giá trị. Khi đoạn `[lo, hi]` còn ≤ 4 phần tử, ta thử hết cho chắc.

> ⚠️ **Khác biệt so với Ternary Search số thực:**
> - Số thực: lặp cố định 100-200 lần, `lo = u` hoặc `hi = v`
> - Số nguyên: `lo = u + 1` hoặc `hi = v - 1`, brute force đoạn nhỏ cuối

---

## 5. Trace minh họa

```
Input: N=2, M=2, a=[2,3], b=[3,5]

--- lo=1, hi=10^9, hi-lo > 4 ---
  u = 333333334, v = 666666667
  cost(333333334): a kéo lên 333333332+333333331 = rất lớn
  cost(666666667): còn lớn hơn
  fu < fv → hi = v - 1 = 666666666

... (nhiều bước thu hẹp nhanh)

--- lo=2, hi=5 (hi-lo=3 < 5 → brute force) ---
  cost(2) = max(0,2-2) + max(0,2-3)     // a OK
           + max(0,3-2) + max(0,5-2)     // b kéo
         = 0 + 0 + 1 + 3 = 4
  cost(3) = max(0,3-2) + max(0,3-3)
           + max(0,3-3) + max(0,5-3)
         = 1 + 0 + 0 + 2 = 3           ← MIN
  cost(4) = max(0,4-2) + max(0,4-3)
           + max(0,3-4) + max(0,5-4)
         = 2 + 1 + 0 + 1 = 4
  cost(5) = max(0,5-2) + max(0,5-3)
           + max(0,3-5) + max(0,5-5)
         = 3 + 2 + 0 + 0 = 5

→ ans = 3 ✓
```

### Trace test 3: a=[4,5,6], b=[1,2]

```
cost(bất_kỳ_x ∈ [2,4]):
  x=2: a OK (đều ≥ 2), b OK (đều ≤ 2) → cost = 0
  x=3: a kéo 0, b OK → cost = 0
  x=4: a OK, b OK → cost = 0

min(a) = 4 ≥ max(b) = 2 → đã thỏa mãn → ans = 0 ✓
```

---

## 6. Phân tích độ phức tạp

| Thành phần | Chi phí |
|:----------:|:-------:|
| Ternary Search | O(log₃(10⁹)) ≈ 60 lần |
| Hàm cost | O(N + M) |
| Brute force cuối | O(5 × (N + M)) |
| **Tổng** | **O((N + M) × log(maxVal))** |

Với N, M = 10⁵, maxVal = 10⁹ → tổng ≈ 10⁵ × 60 = 6 × 10⁶ — rất nhanh.

---

## 7. Bảng so sánh tốc độ

| Phương pháp | Độ phức tạp | N=M=10⁵ | Kết quả |
|:-----------:|:-----------:|:--------:|:-------:|
| Brute Force (duyệt x) | O(10⁹ × (N+M)) | ~10¹⁴ | ❌ TLE |
| Ternary Search | O((N+M) × log(maxVal)) | ~6×10⁶ | ✅ AC |

---

## 8. Liên hệ

- Hàm `cost(x)` lồi vì là **tổng các hàm lồi** `max(0, c-x)` và `max(0, x-c)` — đây là tính chất quan trọng cần nhớ.
- So sánh với **Race Time** (bài 1): cùng ternary search nhưng Race Time trên **số thực**, Devu trên **số nguyên** → cần xử lý đoạn nhỏ cuối bằng brute force.
- Liên hệ với **Chia tải** (bài 8): cùng pattern hàm bậc 2 lồi trên số nguyên.
- Bài này cũng có thể giải bằng **sắp xếp + tham lam**: sort cả 2 dãy, chọn x = median tối ưu. Nhưng ternary search đơn giản hơn và tổng quát hơn.

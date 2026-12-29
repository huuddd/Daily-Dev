# Bài 1 — Race Time

## 1. Đề bài

Có `N` lập trình viên tham gia đua xe. VĐV thứ `i` xuất phát tại vị trí `D[i]` với vận tốc `S[i]`.

Vị trí tại thời điểm `t`: `P(t) = S[i] × t + D[i]`

Định nghĩa: `f(t) = max(P[i](t)) - min(P[i](t))` — khoảng cách giữa người đầu và người cuối.

Cuộc đua kéo dài đến thời điểm `t = K`.

**Hỏi:** Giá trị nhỏ nhất của `f(t)` trong suốt cuộc đua (`0 ≤ t ≤ K`)?

**Giới hạn:** `1 ≤ N ≤ 10⁵`, `1 ≤ K ≤ 10⁵`, `1 ≤ S[i] ≤ 10⁵`, `0 ≤ D[i] ≤ 10⁵`

### Ví dụ

```
Input:  N=2, K=10, S=[20,10], D=[0,10]
Output: 0.000000

Giải thích: Tại t=1, VĐV 1 ở vị trí 20, VĐV 2 ở vị trí 20 → f(1)=0
```

---

## 2. Phân tích Brute Force

Cách đơn giản nhất: thử mọi thời điểm `t` từ `0` đến `K` với bước nhảy nhỏ (ví dụ `0.001`), tính `f(t)` và lấy min.

```
minF = INF
for t = 0 → K, step 0.001:
    maxP = -INF, minP = INF
    for i: 1 → N:
        pos = S[i] * t + D[i]
        maxP = max(maxP, pos)
        minP = min(minP, pos)
    minF = min(minF, maxP - minP)
```

| Thành phần | Chi phí |
|:----------:|:-------:|
| Duyệt t | O(K / step) = O(K × 10³) |
| Tính f(t) | O(N) |
| **Tổng** | **O(K × 10³ × N) ≈ 10¹³** |

> 💡 **Tại sao chậm?** Với K = 10⁵ và step = 0.001, ta có 10⁸ giá trị t. Mỗi giá trị tính O(N) = 10⁵. Tổng 10¹³ — quá chậm! Hơn nữa, bước nhảy 0.001 chưa chắc đủ chính xác.

---

## 3. Nhận xét mấu chốt — Hàm unimodal

> 👨‍🏫 **Giảng viên:** "Có những thằng xuất phát tuy bị sâu nhưng vì vận tốc nhanh thì dẫn tới nó lại có thể chạy nhanh hơn. Ban đầu khoảng cách có thể lớn, nhưng vì vận tốc chênh lệch, những thằng nhanh sẽ đuổi kịp — khoảng cách nhỏ lại. Nhưng tới lúc nào đó, thằng nhanh nhất vượt qua rồi, tụi này xa nhau ra — khoảng cách tăng lên."

Phân tích trực quan:

```
f(t)
  |\
  | \
  |  \        /
  |   \      /
  |    \    /
  |     \  /
  |      \/  ← cực tiểu
  |___________→ t
  0           K
```

> 🎯 **Nhận xét:** Hàm `f(t)` có hai giai đoạn:
> 1. **Giai đoạn hội tụ:** Các VĐV nhanh đuổi kịp → khoảng cách **giảm dần**
> 2. **Giai đoạn phân tán:** Các VĐV nhanh vượt xa → khoảng cách **tăng lại**
>
> → Hàm `f(t)` có dạng **giảm rồi tăng** (unimodal) → dùng **Ternary Search**!

> 💡 **Tại sao không dùng Binary Search?** Binary Search yêu cầu hàm đơn điệu (cứ tăng hoặc cứ giảm). Hàm `f(t)` giảm rồi tăng — không đơn điệu. Nhưng nó có dạng unimodal → Ternary Search!

---

## 4. Thuật toán tối ưu — Ternary Search trên số thực

### 4.1. Hàm f(t)

```java
double f(double t) {
    double maxPos = -1e18, minPos = 1e18;
    for (int i = 0; i < n; i++) {
        double pos = s[i] * t + d[i];
        maxPos = Math.max(maxPos, pos);
        minPos = Math.min(minPos, pos);
    }
    return maxPos - minPos;
}
```

### 4.2. Ternary Search

```
lo = 0, hi = K

for step: 1 → 100:
    u = (2 * lo + hi) / 3        // điểm 1/3
    v = (lo + 2 * hi) / 3        // điểm 2/3

    if f(u) > f(v):              // tìm cực tiểu
        lo = u                   // loại phần trái
    else:
        hi = v                   // loại phần phải

return f(lo)
```

> 💡 **Tại sao lặp 100 lần là đủ?** Sau mỗi lần lặp, đoạn `[lo, hi]` giảm còn `2/3`. Sau 100 lần: `(2/3)^100 ≈ 2.5 × 10⁻¹⁸` — sai số nhỏ hơn `10⁻⁶` rất nhiều.

> ⚠️ **Lưu ý:** Công thức tính `u` và `v`:
> - `u = (2*lo + hi) / 3` tương đương `lo + (hi - lo) / 3`
> - `v = (lo + 2*hi) / 3` tương đương `hi - (hi - lo) / 3`

---

## 5. Trace minh họa

```
Input: N=2, K=10, S=[20,10], D=[0,10]

--- Bước 1: lo=0.000, hi=10.000 ---
  u = (0+10)/3 = 3.333
  v = (0+20)/3 = 6.667
  f(u): VĐV1=66.67, VĐV2=43.33 → f=23.33
  f(v): VĐV1=133.33, VĐV2=76.67 → f=56.67
  f(u) < f(v) → hi = v = 6.667

--- Bước 2: lo=0.000, hi=6.667 ---
  u = 2.222
  v = 4.444
  f(u): VĐV1=44.44, VĐV2=32.22 → f=12.22
  f(v): VĐV1=88.89, VĐV2=54.44 → f=34.44
  f(u) < f(v) → hi = v = 4.444

--- Bước 3: lo=0.000, hi=4.444 ---
  u = 1.481
  v = 2.963
  f(u): VĐV1=29.63, VĐV2=24.81 → f=4.81
  f(v): VĐV1=59.26, VĐV2=39.63 → f=19.63
  f(u) < f(v) → hi = v = 2.963

--- Bước 4: lo=0.000, hi=2.963 ---
  u = 0.988
  v = 1.975
  f(u): VĐV1=19.75, VĐV2=19.88 → f=0.12
  f(v): VĐV1=39.51, VĐV2=29.75 → f=9.75
  f(u) < f(v) → hi = v = 1.975

...tiếp tục hội tụ về t ≈ 1.000

→ Kết quả: f(1) = |20 - 20| = 0.000000 ✓
```

---

## 6. Phân tích độ phức tạp

| Thành phần | Chi phí |
|:----------:|:-------:|
| Ternary Search | 100 lần lặp (cố định) |
| Hàm f(t) | O(N) |
| **Tổng** | **O(100 × N)** |

Với N = 10⁵ → tổng ≈ 10⁷ — rất nhanh, chạy trong < 1 giây.

---

## 7. Bảng so sánh tốc độ

| Phương pháp | Độ phức tạp | N=10⁵, K=10⁵ | Kết quả |
|:-----------:|:-----------:|:-------------:|:-------:|
| Brute Force (step=0.001) | O(K × 10³ × N) | ~10¹³ | ❌ TLE |
| Ternary Search | O(100 × N) | ~10⁷ | ✅ AC |

---

## 8. Liên hệ

- Đây là bài **Ternary Search trên số thực** kinh điển — template chuẩn.
- So sánh với **Devu and his Brother** (bài 2): cùng ternary search nhưng trên **số nguyên** (cần brute force đoạn nhỏ cuối).
- Liên hệ với **Binary Search trên kết quả** (Buổi 4): khác ở chỗ hàm mục tiêu ở đây không đơn điệu mà unimodal.
- Kỹ thuật tính `f(t)` = max - min tương tự cách tính khoảng cách trong nhiều bài hình học.

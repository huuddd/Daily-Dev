# Bài 7 — Vùng phủ sóng

> Ternary Search trên số nguyên · Tham lam hai con trỏ

---

## 1. Đề bài

Có `n` thiết bị tại các tọa độ nguyên `a[i]` trên một đường thẳng. Đặt trạm phát sóng ở tọa độ nguyên `x`.

Sắp xếp khoảng cách từ trạm đến các thiết bị theo thứ tự **không tăng**. **Chi phí** = tổng của `k` khoảng cách **lớn nhất**.

**Hỏi:** Chi phí nhỏ nhất có thể?

### Ví dụ

```
Test 1: n=4, k=2, a = [0, 2, 7, 10]
  Đặt x=5: khoảng cách = [5, 3, 2, 5] → sort giảm: [5, 5, 3, 2]
  Chi phí = 5 + 5 = 10 ✓

Test 2: n=2, k=1, a = [-5, 8]
  Đặt x=8: khoảng cách = [13, 0] → chi phí = 13
  Đặt x=-5: khoảng cách = [0, 13] → chi phí = 13
  Đặt x=1: khoảng cách = [6, 7] → chi phí = 7 ✓

Test 3: n=3, k=3, a = [4, 4, 4]
  Đặt x=4: khoảng cách = [0, 0, 0] → chi phí = 0 ✓
```

---

## 2. Phân tích Brute Force

Duyệt mọi vị trí `x` từ `min(a)` đến `max(a)`:
- Với mỗi `x`, tính khoảng cách `|a[i] - x|` cho tất cả `i`
- Sắp xếp giảm dần, lấy tổng `k` phần tử đầu

```
for x: min(a) → max(a):
    dist = []
    for i: 0 → n-1:
        dist.add(|a[i] - x|)
    sort(dist, giảm dần)
    cost = sum(dist[0..k-1])
    ans = min(ans, cost)
```

| Thành phần | Chi phí |
|:----------:|:-------:|
| Duyệt x | O(max_a - min_a) |
| Mỗi x: sort + tổng | O(N log N) |
| **Tổng** | **O((max_a - min_a) × N log N)** |

Với `a[i]` lên tới `10⁹` → **TLE hoàn toàn**.

---

## 3. Nhận xét mấu chốt — Hàm unimodal

> 🎯 **Nhận xét:** Khi `x` di chuyển từ trái sang phải, hàm `f(x)` = tổng `k` khoảng cách lớn nhất **giảm xuống** rồi **tăng lên**.

> 💡 **Tại sao?** Hãy tưởng tượng: đặt trạm ở rất xa bên trái — tất cả thiết bị đều xa → chi phí lớn. Di chuyển trạm vào giữa cụm thiết bị → khoảng cách giảm → chi phí giảm. Tiếp tục di chuyển sang phải quá xa → chi phí lại tăng. Vì hàm tổng các giá trị tuyệt đối là **lồi**, nên nó có dạng **giảm rồi tăng** → **Ternary Search**!

> 👨‍🏫 **Giảng viên:** "Mỗi hàm `|a[i] - x|` là một hàm chữ V. Tổng của nhiều hàm chữ V vẫn là hàm lồi. Mà tổng k phần tử lớn nhất cũng giữ tính lồi."

---

## 4. Tính f(x) hiệu quả — Two Pointers

Sau khi sắp xếp `a[]` tăng dần, với một vị trí `x` cho trước, `k` khoảng cách lớn nhất nằm ở **hai đầu** mảng (xa nhất bên trái hoặc xa nhất bên phải).

> 💡 **Tại sao?** Vì mảng đã sort, thiết bị xa `x` nhất chắc chắn nằm ở đầu hoặc cuối mảng. Ta dùng **hai con trỏ** từ hai đầu, mỗi lần chọn đầu nào xa hơn.

```
Sắp xếp a[] tăng dần

function f(x):
    lo_ptr = 0, hi_ptr = n-1
    total = 0
    for step: 1 → k:
        dist_lo = |a[lo_ptr] - x|
        dist_hi = |a[hi_ptr] - x|
        if dist_lo >= dist_hi:
            total += dist_lo
            lo_ptr++
        else:
            total += dist_hi
            hi_ptr--
    return total
```

---

## 5. Thuật toán — Ternary Search trên số nguyên

```
Sắp xếp a[] tăng dần
lo = a[0], hi = a[n-1]

while hi - lo > 2:
    u = lo + (hi - lo) / 3
    v = hi - (hi - lo) / 3

    if f(u) <= f(v):
        hi = v
    else:
        lo = u

ans = INF
for x = lo → hi:
    ans = min(ans, f(x))

return ans
```

---

## 6. Trace minh họa

```
a = [0, 2, 7, 10], k = 2 (đã sort)

--- Ternary Search ---
lo=0, hi=10

Bước 1: u=3, v=7
  f(3): lo_ptr=0,hi_ptr=3 → |0-3|=3, |10-3|=7 → chọn hi(7) → |0-3|=3, |7-3|=4 → chọn lo_ptr(dùng hết)
        Thực tế: dist=[3,1,4,7] → top 2 = 7+4 = 11
  f(7): dist=[7,5,0,3] → top 2 = 7+5 = 12
  f(3)=11 < f(7)=12 → hi=7

Bước 2: lo=0, hi=7, u=2, v=5
  f(2): dist=[2,0,5,8] → top 2 = 8+5 = 13
  f(5): dist=[5,3,2,5] → top 2 = 5+5 = 10
  f(2)=13 > f(5)=10 → lo=2

Bước 3: lo=2, hi=7, u=3, v=5
  f(3)=11, f(5)=10
  f(3)=11 > f(5)=10 → lo=3

Bước 4: lo=3, hi=7, u=4, v=6
  f(4): dist=[4,2,3,6] → top 2 = 6+4 = 10
  f(6): dist=[6,4,1,4] → top 2 = 6+4 = 10
  f(4)=10 <= f(6)=10 → hi=6

lo=3, hi=6, hi-lo=3 ≤ 2? No → continue

Bước 5: lo=3, hi=6, u=4, v=5
  f(4)=10, f(5)=10
  f(4) <= f(5) → hi=5

lo=3, hi=5, hi-lo=2 → brute force [3,4,5]
  f(3)=11, f(4)=10, f(5)=10
  → ans = 10 ✓
```

---

## 7. Phân tích độ phức tạp

| Thành phần | Chi phí |
|:----------:|:-------:|
| Sắp xếp mảng | O(N log N) |
| Ternary Search | O(log(max_a - min_a)) |
| Mỗi lần tính f(x) | O(k) |
| **Tổng** | **O(N log N + k · log(max_a - min_a))** |

---

## 8. So sánh tốc độ

| Phương pháp | Độ phức tạp | N=2×10⁵, k=10⁵, range=2×10⁹ |
|:-----------:|:-----------:|:---:|
| Brute Force | O(range × N log N) | ~ 10⁹ × 10⁵ → TLE |
| **Ternary Search** | **O(N log N + k · log(range))** | ~ 10⁵ × 31 ≈ 3×10⁶ ✓ |

---

## 9. Liên hệ

- **Devu and his Brother** (Bài 2): Cùng pattern ternary search trên số nguyên với hàm lồi dạng tổng giá trị tuyệt đối.
- **Two Pointers** (T2 Buổi 2): Kỹ thuật hai con trỏ từ hai đầu mảng đã sort — ứng dụng trực tiếp để tính `f(x)` hiệu quả.
- **Consecutive Snakes** (Bài 5): Cùng bản chất — minimize tổng khoảng cách tuyệt đối, hàm lồi trên trục số.

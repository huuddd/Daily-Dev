# Consecutive Snakes — Chặt tam phân trên tổng khoảng cách

> CP17 · T2 · Buổi 5 · Bài 5

---

## 1. Đề bài

Có `N` con rắn, mỗi con dài `L`. Con rắn thứ `i` đang ở đoạn `[S[i], S[i] + L]`.

Cần xếp lại tất cả rắn thành **hàng liên tiếp không có khoảng trống**: `[X, X+L], [X+L, X+2L], ..., [X+(N-1)L, X+NL]`, sao cho toàn bộ nằm trong đoạn `[A, B]` (vùng nhìn thấy được từ khán đài).

**Hỏi:** Tổng quãng đường di chuyển nhỏ nhất?

### Ví dụ

```
N = 3, L = 4, A = 11, B = 23
S = [10, 11, 30]

Ban đầu: [10,14], [11,15], [30,34]

Xếp lại (X = 11): [11,15], [15,19], [19,23]
  Rắn 1: |10 → 11| = 1? Không — cần sort trước!
  
Sort S: [10, 11, 30]
  Rắn ở S=10 → vị trí X=11:    di chuyển |10-11| = 1? 
  
Thực tế (phương án tối ưu):
  Rắn S=11 → ở yên [11,15]:    0
  Rắn S=10 → đến [15,19]:      |10-15| = 5
  Rắn S=30 → đến [19,23]:      |30-19| = 11
  Tổng = 0 + 5 + 11 = 16 ✓
```

---

## 2. Phân tích Brute Force

### 2.1. Duyệt tất cả vị trí X

Giá trị `X` phải thỏa: `A ≤ X` và `X + N×L ≤ B` → `X ∈ [A, B - N×L]`.

```
sort(S)
ans = INF
for X: A → B - N*L:
    cost = 0
    for i: 0 → N-1:
        cost += |S[i] - (X + i*L)|
    ans = min(ans, cost)
```

> 💡 **Tại sao phải sort?** Sau khi sort, rắn nhỏ nhất nên ở vị trí trái nhất, rắn lớn nhất ở phải nhất — đây là cách gán tối ưu (nếu hoán đổi 2 rắn, tổng khoảng cách không giảm, theo bất đẳng thức sắp xếp).

### 2.2. Độ phức tạp Brute Force

| Thành phần | Chi phí |
|:----------:|:-------:|
| Sort | O(N log N) |
| Duyệt X | O(B - A) |
| Tính cost | O(N) |
| **Tổng** | **O(N × (B - A))** |

Với `B - A` lên tới `10⁹` → **TLE!**

---

## 3. Nhận xét mấu chốt — Hàm unimodal

### 3.1. Chuyển đổi bài toán

Sau khi sort `S`, rắn thứ `i` (0-indexed) sẽ đến vị trí `X + i×L`. Chi phí:

```
f(X) = Σ |S[i] - (X + i×L)|
     = Σ |(S[i] - i×L) - X|
```

Đặt `c[i] = S[i] - i×L`. Bài toán trở thành:

> **Cho N số `c[0], c[1], ..., c[N-1]`. Tìm `X` trong `[A, B-N×L]` sao cho `Σ|c[i] - X|` nhỏ nhất.**

> 🎯 **Nhận xét:** Hàm `f(X) = Σ|c[i] - X|` là **hàm lồi** (convex) — tổng các hàm giá trị tuyệt đối:
> - Mỗi `|c[i] - X|` là hàm chữ V (lồi)
> - Tổng của các hàm lồi vẫn là hàm lồi
> - Hàm lồi → **giảm rồi tăng** → unimodal → **Ternary Search**!

> 👨‍🏫 **Giảng viên:** "Bài toán tìm min tổng khoảng cách tuyệt đối — cái hàm này nó giảm xuống rồi tăng lên. Cực tiểu nằm tại trung vị. Nhưng ta có ràng buộc X phải nằm trong `[A, B-NL]`, nên dùng ternary search cho an toàn."

### 3.2. Minh họa hàm f(X)

```
f(X)
  |  \
  |   \
  |    \___
  |        \__/
  |           ↑
  |        cực tiểu
  |_______________→ X
  A             B-NL
```

---

## 4. Thuật toán — Ternary Search trên số nguyên

### 4.1. Mã giả

```
sort(S)

function f(X):
    cost = 0
    pos = X
    for i: 0 → N-1:
        cost += |S[i] - pos|
        pos += L
    return cost

lo = A
hi = B - N * L
ans = INF

while lo <= hi:
    if hi - lo < 5:
        // Brute force đoạn nhỏ
        for X: lo → hi:
            ans = min(ans, f(X))
        break

    u = lo + (hi - lo) / 3
    v = hi - (hi - lo) / 3
    fu = f(u)
    fv = f(v)

    if fu > fv:
        ans = min(ans, fv)
        lo = u + 1
    else:
        ans = min(ans, fu)
        hi = v - 1

print(ans)
```

---

## 5. Trace minh họa

```
N=3, L=4, A=11, B=23
S = [10, 11, 30] (đã sort)

lo = 11, hi = 23 - 12 = 11
→ lo == hi == 11 → f(11) = |10-11| + |11-15| + |30-19| = 1 + 4 + 11 = 16

→ Kết quả: 16 ✓
```

Ví dụ phức tạp hơn — `N=3, L=4, A=11, B=40`:

```
S = [10, 11, 30], lo = 11, hi = 40 - 12 = 28

--- u = 11 + (28-11)/3 = 16, v = 28 - (28-11)/3 = 22 ---
f(16) = |10-16| + |11-20| + |30-24| = 6 + 9 + 6 = 21
f(22) = |10-22| + |11-26| + |30-30| = 12 + 15 + 0 = 27
fu=21 < fv=27 → hi = 22 - 1 = 21, ans = 21

--- lo=11, hi=21, u=14, v=18 ---
f(14) = |10-14| + |11-18| + |30-22| = 4 + 7 + 8 = 19
f(18) = |10-18| + |11-22| + |30-26| = 8 + 11 + 4 = 23
fu=19 < fv=23 → hi = 17, ans = 19

--- lo=11, hi=17, u=13, v=15 ---
f(13) = |10-13| + |11-17| + |30-21| = 3 + 6 + 9 = 18
f(15) = |10-15| + |11-19| + |30-23| = 5 + 8 + 7 = 20
fu=18 < fv=20 → hi = 14, ans = 18

--- lo=11, hi=14 → hi - lo < 5, brute force ---
f(11) = 1+4+11 = 16
f(12) = 2+5+10 = 17
f(13) = 3+6+9  = 18
f(14) = 4+7+8  = 19
→ min = 16 tại X = 11

→ Kết quả: 16 ✓
```

---

## 6. Phân tích độ phức tạp

| Thành phần | Chi phí |
|:----------:|:-------:|
| Sort | O(N log N) |
| Ternary Search | O(log(B - A - N×L)) |
| Hàm f(X) | O(N) |
| **Tổng** | **O(N log N + N × log(B - A))** |

---

## 7. Bảng so sánh tốc độ

| Phương pháp | Độ phức tạp | N=10⁵, B-A=10⁹ |
|:-----------:|:-----------:|:---------------:|
| Brute Force | O(N × (B-A)) | ~10¹⁴ — TLE |
| Ternary Search | O(N log N + N log(B-A)) | ~10⁵ × 30 ≈ 3×10⁶ ✓ |

---

## 8. Liên hệ

- **Devu and his Brother** (Bài 2): Cùng pattern — hàm tổng giá trị tuyệt đối là hàm lồi → ternary search.
- **MOVE12** (Buổi 4): Cùng bài toán "xếp N đối tượng vào N vị trí" nhưng dùng greedy + heap thay vì ternary search.
- Nhận xét chung: khi hàm mục tiêu là **tổng `|c[i] - X|`** → luôn lồi → ternary search hoặc tìm trung vị.

> 👨‍🏫 **Giảng viên:** "Khi thấy bài toán minimize tổng khoảng cách tuyệt đối, nhớ: hàm lồi, dùng ternary search. Cực tiểu lý thuyết nằm tại trung vị, nhưng khi có ràng buộc miền, ternary search là cách an toàn nhất."

# Bước nhảy xa nhất — Greedy Two Pointers

> **Nguồn:** Bài tập lớp TopAlgo
> **Kỹ thuật:** Greedy + Two Pointers
> **Độ khó ước lượng:** ~1300 Codeforces

---

## 1. Đề bài

Cho `N` vị trí có tọa độ nguyên `x[1] < x[2] < ... < x[N]` (tăng nghiêm ngặt). Từ vị trí `i`, mỗi bước được nhảy đến vị trí `j` thỏa:
- `x[j] > x[i]` (nhảy sang phải)
- `x[j] - x[i] ≤ D` (khoảng cách ≤ D)

Cho vị trí xuất phát `s` và đích `t`.

**Hỏi:** Số bước ít nhất để đến `t`? In `-1` nếu không thể.

**Giới hạn:** `N ≤ 2×10⁵`, `D ≤ 10⁹`, `x[i] ≤ 10¹⁸`

---

## 2. Phân tích — Tại sao tham lam?

> 🎯 **Nhận xét:** Mỗi bước nên nhảy **xa nhất có thể** (trong giới hạn D). Vì:
> - Nhảy xa → ít bước hơn
> - Nhảy ngắn không có lợi gì — không giúp nhảy xa hơn ở bước sau

> 💡 **Tại sao tham lam đúng?** Giả sử có 2 phương án:
> - Phương án A: nhảy đến vị trí `j` (xa nhất có thể)
> - Phương án B: nhảy đến vị trí `k < j`
> 
> Từ `j`, ta nhảy được đến mọi nơi mà từ `k` nhảy được (vì `j ≥ k`), **thậm chí xa hơn**. Nên phương án A luôn ≥ tốt bằng phương án B → tham lam "nhảy xa nhất" là tối ưu.

---

## 3. Thuật toán — Two Pointers

```
p = s       // con trỏ tìm vị trí xa nhất
ans = 0     // số bước

while x[t] - x[s] > D:         // chưa nhảy 1 bước đến t được
    // Tìm j xa nhất mà x[j] - x[s] ≤ D
    while p < N && x[p] - x[s] <= D:
        p++
    p--                         // p là vị trí xa nhất trong tầm

    if p > s && x[p] - x[s] <= D:
        ans++
        s = p                   // nhảy đến p
    else:
        break                   // không nhảy được → kẹt

if x[t] - x[s] > D:
    print(-1)                   // không đến được t
else:
    print(ans + 1)              // +1 cho bước nhảy cuối đến t
```

> 💡 **Tại sao Two Pointers?** Con trỏ `p` chỉ đi sang phải, không bao giờ quay lại. Mỗi lần nhảy, `s` tiến lên vị trí `p`, rồi `p` tiếp tục đi phải tìm vị trí xa nhất từ `s` mới. Tổng cộng `p` duyệt qua mỗi vị trí tối đa 1 lần → O(N).

---

## 4. Trace minh họa

```
Input: N=6, D=4, s=1, t=6
  x = [0, 2, 4, 5, 8, 10]
  (index 1-based, s=1 → x[1]=0, t=6 → x[6]=10)

Bước 1: s=1 (x=0), tìm j xa nhất mà x[j]-0 ≤ 4
  p đi: x[2]=2 ✓, x[3]=4 ✓, x[4]=5 ✗ → p=3 (x=4)
  Nhảy đến p=3 → ans=1, s=3

Bước 2: s=3 (x=4), tìm j xa nhất mà x[j]-4 ≤ 4
  p đi: x[4]=5 ✓, x[5]=8 ✓, x[6]=10 ✗ → p=5 (x=8)
  Nhảy đến p=5 → ans=2, s=5

Kiểm tra: x[6]-x[5] = 10-8 = 2 ≤ 4 → nhảy 1 bước đến t

→ Kết quả: ans + 1 = 3
```

| Bước | s | x[s] | p (xa nhất) | x[p] | x[p]-x[s] | ans |
|:----:|:-:|:----:|:-----------:|:----:|:---------:|:---:|
| 1 | 1 | 0 | 3 | 4 | 4 ≤ 4 ✓ | 1 |
| 2 | 3 | 4 | 5 | 8 | 4 ≤ 4 ✓ | 2 |
| cuối | 5 | 8 | → t=6 | 10 | 2 ≤ 4 ✓ | 3 |

---

## 5. Trường hợp không đến được

```
Input: N=5, D=3, s=1, t=5
  x = [0, 1, 4, 8, 9]

Bước 1: s=1 (x=0), tìm xa nhất ≤ 3
  p=3 (x=4) → ✗ (4-0=4 > 3), p=2 (x=1) → ✓
  Nhảy đến p=2 → ans=1, s=2

Bước 2: s=2 (x=1), tìm xa nhất ≤ 3
  p=3 (x=4) → ✓ (4-1=3 ≤ 3)
  Nhảy đến p=3 → ans=2, s=3

Bước 3: s=3 (x=4), tìm xa nhất ≤ 3
  x[4]=8 → 8-4=4 > 3 → p vẫn ở 3
  p ≤ s → KHÔNG NHẢY ĐƯỢC → kẹt!

→ Kết quả: -1 (khoảng trống 4→8 quá xa)
```

---

## 6. Phân tích độ phức tạp

| Thành phần | Chi phí |
|:----------:|:-------:|
| Two Pointers | O(N) — p duyệt mỗi phần tử ≤ 1 lần |
| **Tổng** | **O(N)** |

**Bộ nhớ:** O(N) — lưu mảng tọa độ.

---

## 7. Bài học rút ra

> 🎯 **Mẫu "Nhảy xa nhất":** Khi mỗi bước nhảy có ràng buộc khoảng cách → nhảy xa nhất có thể mỗi bước. Chứng minh: vị trí xa hơn luôn "tốt hơn hoặc bằng" vị trí gần hơn.

> 🎯 **Two Pointers tuyến tính:** Dù bài có N lớn, con trỏ `p` chỉ đi sang phải → tổng O(N). Đây là mẫu kinh điển: s tiến → p tiếp tục từ chỗ cũ, không quay lại.

> ⚠️ **Bẫy `long long`:** Tọa độ lên đến 10¹⁸ → `x[j] - x[i]` có thể tràn `int`. Phải dùng `long long`.

> ⚠️ **Bẫy index:** Đề cho s, t là index 1-based. Nhớ trừ 1 nếu code dùng 0-based.

---

## 📎 Code tham khảo

- [BuocNhayXaNhat.cpp](../../../src/T2-B6/BuocNhayXaNhat.cpp) *(C++ — Two Pointers O(N))*

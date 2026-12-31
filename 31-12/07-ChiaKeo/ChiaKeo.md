# Chia kẹo — Greedy với ràng buộc tần suất màu

> **Nguồn:** Bài tập lớp TopAlgo
> **Kỹ thuật:** Greedy + Sort theo giá trị
> **Độ khó ước lượng:** ~1500 Codeforces

---

## 1. Đề bài

Có `N` viên kẹo và `K` bạn học sinh. Viên kẹo thứ `i` có màu `c[i]` và độ ngon `v[i]`.

Chọn đúng `2K` viên kẹo chia cho `K` bạn, mỗi bạn nhận đúng **2 viên khác màu**.

**Hỏi:** Tổng độ ngon lớn nhất? In `-1` nếu không thể.

**Giới hạn:** `N ≤ 2×10⁵`, `K ≤ 10⁵`

**Ví dụ:**
```
Input:  N=6, K=2, kẹo = [(1,10),(1,9),(1,8),(2,7),(3,6),(2,5)]
Output: 32
  → Chọn 4 viên: (1,10), (1,9), (2,7), (3,6) → tổng = 32
  → Bạn 1: (1,10) + (2,7) = 17
  → Bạn 2: (1,9) + (3,6) = 15
```

---

## 2. Phân tích — Nhận xét quan trọng

> 🎯 **Nhận xét:** Để `2K` viên kẹo chia được cho `K` bạn (mỗi bạn 2 viên khác màu), **mỗi màu không được xuất hiện quá K lần** trong 2K viên được chọn.

**Tại sao?** Nếu 1 màu xuất hiện > K lần trong 2K viên, thì theo nguyên lý Pigeonhole, ít nhất 1 bạn phải nhận 2 viên cùng màu đó → vi phạm.

> 💡 **Điều kiện đủ:** Nếu mỗi màu ≤ K lần, luôn tồn tại cách chia hợp lệ (chứng minh bằng thuật toán ghép).

---

## 3. Thuật toán — Tham lam lấy ngon nhất

```
Sort tất cả kẹo giảm dần theo độ ngon
cnt[c] = 0 cho mọi màu c
total = 0, ans = 0

Duyệt từ ngon nhất đến dở nhất:
    if cnt[kẹo[i].color] < K:    // màu này chưa đầy K
        ans += kẹo[i].value
        cnt[kẹo[i].color]++
        total++
    
    if total == 2*K:
        break

if total == 2*K:
    print(ans)
else:
    print(-1)
```

> 💡 **Tại sao lấy ngon nhất trước?** Vì ta muốn tổng độ ngon lớn nhất. Ràng buộc duy nhất là mỗi màu ≤ K → cứ lấy viên ngon nhất mà màu đó chưa vượt K.

> ⚠️ **Khi nào in -1?** Khi sau khi duyệt hết N viên mà vẫn chưa chọn đủ 2K viên → không có cách chia.

---

## 4. Trace minh họa

```
Input: N=6, K=2
  Kẹo: (1,10), (1,9), (1,8), (2,7), (3,6), (2,5)

Sort giảm dần theo v: (1,10), (1,9), (1,8), (2,7), (3,6), (2,5)

Cần chọn 2K = 4 viên, mỗi màu ≤ K = 2

i=0: (1,10) → cnt[1]=0 < 2 → lấy! ans=10, cnt[1]=1, total=1
i=1: (1,9)  → cnt[1]=1 < 2 → lấy! ans=19, cnt[1]=2, total=2
i=2: (1,8)  → cnt[1]=2 = K → BỎ QUA (đã đủ K viên màu 1)
i=3: (2,7)  → cnt[2]=0 < 2 → lấy! ans=26, cnt[2]=1, total=3
i=4: (3,6)  → cnt[3]=0 < 2 → lấy! ans=32, cnt[3]=1, total=4 = 2K → DỪNG

→ Kết quả: 32
```

| i | Kẹo | cnt trước | Hành động | ans | total |
|:-:|:---:|:---------:|:---------:|:---:|:-----:|
| 0 | (1,10) | cnt[1]=0 | Lấy | 10 | 1 |
| 1 | (1,9) | cnt[1]=1 | Lấy | 19 | 2 |
| 2 | (1,8) | cnt[1]=2 | **Bỏ** (đủ K) | 19 | 2 |
| 3 | (2,7) | cnt[2]=0 | Lấy | 26 | 3 |
| 4 | (3,6) | cnt[3]=0 | Lấy | 32 | 4 ✓ |

---

## 5. Phân tích độ phức tạp

| Thành phần | Chi phí |
|:----------:|:-------:|
| Sort | O(N log N) |
| Duyệt | O(N) |
| **Tổng** | **O(N log N)** |

---

## 6. Bài học rút ra

> 🎯 **Mẫu "Tham lam có ràng buộc":** Khi muốn tối đa tổng + có ràng buộc tần suất → sort giảm dần, lấy tham lam nhưng kiểm tra ràng buộc trước khi lấy.

> 🎯 **Pigeonhole trong Greedy:** Ràng buộc "mỗi bạn 2 viên khác màu" → "mỗi màu ≤ K". Chuyển ràng buộc phức tạp thành ràng buộc đếm đơn giản.

> ⚠️ **Bẫy:** Code mẫu luôn in "YES" — nhưng thực tế cần kiểm tra `total == 2*K`. Nếu N < 2K hoặc không đủ đa dạng màu → in -1.

---

## 📎 Code tham khảo

- [ChiaKeo.cpp](../../../src/T2-B6/ChiaKeo.cpp) *(C++ — Sort + Greedy)*

# Friend and Restaurant — Tham lam ghép giàu-nghèo

> **Nguồn:** Codeforces — D. Friends and the Restaurant
> **Kỹ thuật:** Greedy + Two Pointers
> **Độ khó ước lượng:** ~1200 Codeforces

---

## 1. Đề bài

Cho `N` người bạn. Người thứ `i` muốn ăn món giá `x[i]` đồng nhưng chỉ có `y[i]` đồng. Lập nhóm **từ 2 người trở lên**, mỗi nhóm hợp lệ nếu tổng tiền có ≥ tổng tiền muốn ăn. Cho phép một số người ở nhà.

**Hỏi:** Lập được **tối đa bao nhiêu nhóm**?

**Giới hạn:** `2 ≤ N ≤ 10⁵`

---

## 2. Phân tích — Hai nhận xét then chốt

### Nhận xét 1: Mỗi nhóm chỉ cần 2 người

> 👨‍🏫 **Giảng viên:** "Cái bài này kêu mọi người được phép lập nhóm có 2, 3, 4, 5, 6, 7 người cũng được. Nhưng có nhất thiết phải lập những nhóm từ 3 người trở lên hay không?"

**Trả lời: KHÔNG.** Nếu có nhóm 3 người tối ưu, đuổi đứa nghèo nhất (ăn nhiều có ít) ở nhà — nhóm 2 người còn lại vẫn thỏa mãn, số nhóm không giảm.

> 💡 **Tại sao đuổi đứa nghèo nhất?** Vì đứa nghèo nhất có `d[i] = y[i] - x[i]` nhỏ nhất → đóng góp ít nhất (hoặc gây lỗ). Bỏ nó ra, tổng chênh lệch của nhóm chỉ tốt hơn hoặc bằng.

### Nhận xét 2: Phân định giàu nghèo bằng d[i]

> 👨‍🏫 **Giảng viên:** "Những đứa nghèo chưa chắc là đứa mà có ít tiền nha. Có thể đứa nghèo vẫn là đứa có nhiều tiền — nhưng vấn đề là ví dụ nó đang có 100 đồng nhưng muốn ăn 200 đồng, thì bản chất đây vẫn là đứa làm lỗ nhóm đi tận 100 đồng."

Đặt `d[i] = y[i] - x[i]`:
- `d[i] > 0`: **Giàu** — dư tiền, đóng góp cho nhóm
- `d[i] < 0`: **Nghèo** — thiếu tiền, nhóm phải bù
- Hai người ghép được khi `d[i] + d[j] ≥ 0`

---

## 3. Thuật toán tối ưu — Giàu bao nghèo

> 👨‍🏫 **Giảng viên:** "Đứa giàu nhất xem có ghép được với đứa nghèo nhất hay không — chỉ đơn giản như vậy thôi. Bao được thì đi ăn, bao không được thì đuổi đứa nghèo ở nhà."

```
Tính d[i] = y[i] - x[i] cho mọi i
Sắp xếp d tăng dần

l = 0, r = N-1    // l = nghèo nhất, r = giàu nhất
ans = 0

while l < r:
    if d[l] + d[r] >= 0:   // giàu bao được nghèo
        ans++
        l++
        r--
    else:                   // nghèo quá, không ai bao nổi
        l++                 // đuổi ở nhà
```

> 💡 **Tại sao chỉ đuổi đứa nghèo?** Nếu đứa giàu nhất còn không bao nổi đứa nghèo nhất → không ai bao nổi nó → phải ở nhà. Ngược lại, đứa giàu nhất luôn có cơ hội ghép với đứa ít nghèo hơn → không nên đuổi.

---

## 4. Trace minh họa

```
Input: N=6, x=[8,3,9,2,4,5], y=[5,3,1,4,5,10]

Tính d[i] = y[i] - x[i]:
  d = [-3, 0, -8, 2, 1, 5]

Sắp xếp d: [-8, -3, 0, 1, 2, 5]

Bước 1: l=0, r=5 → d[0]+d[5] = -8+5 = -3 < 0  → đuổi -8, l=1
Bước 2: l=1, r=5 → d[1]+d[5] = -3+5 = 2 ≥ 0   → ghép! ans=1, l=2, r=4
Bước 3: l=2, r=4 → d[2]+d[4] = 0+2 = 2 ≥ 0     → ghép! ans=2, l=3, r=3
Bước 4: l=3, r=3 → l ≥ r → dừng

→ Kết quả: 2 nhóm
```

| Bước | l | r | d[l] + d[r] | Hành động | ans |
|:----:|:-:|:-:|:-----------:|:---------:|:---:|
| 1 | 0 | 5 | -8 + 5 = -3 | Đuổi nghèo nhất | 0 |
| 2 | 1 | 5 | -3 + 5 = 2 | Ghép! | 1 |
| 3 | 2 | 4 | 0 + 2 = 2 | Ghép! | 2 |

---

## 5. Phân tích độ phức tạp

| Thành phần | Chi phí |
|:----------:|:-------:|
| Tính d[i] | O(N) |
| Sort | O(N log N) |
| Two Pointers | O(N) |
| **Tổng** | **O(N log N)** |

---

## 6. Bài học rút ra

> 🎯 **Quy gọn bài toán:** Hai thuộc tính `(x[i], y[i])` → một số duy nhất `d[i] = y[i] - x[i]`. Đây là kỹ thuật rất phổ biến — biến bài toán 2 chiều thành 1 chiều.

> 🎯 **Mẫu "Giàu bao nghèo":** Sort → giàu nhất thử bao nghèo nhất → bao được thì ghép, không được thì đuổi nghèo. Giống hệt Ferris Wheel nhưng thay "mập/ốm" bằng "giàu/nghèo".

> ⚠️ **Bẫy:** Nhớ `l < r` chứ không phải `l <= r` — vì mỗi nhóm cần **ít nhất 2 người**, không ai được ghép với chính mình!

---

## 📎 Code tham khảo

- [FriendAndRestaurant.cpp](../../../src/T2-B6/FriendAndRestaurant.cpp) *(C++ — Two Pointers)*

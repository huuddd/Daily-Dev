# BWPoints — Nối điểm đen trắng (VOI 2011)

> **Nguồn:** VOI 2011 — Bài 4 (Bài dễ nhất kỳ thi)
> **Kỹ thuật:** Greedy + Sort
> **Độ khó ước lượng:** ~1400 Codeforces

---

## 1. Đề bài

Cho `N` điểm đen và `N` điểm trắng trên trục số. Nối điểm đen với điểm trắng sao cho:
- Mỗi điểm chỉ nối 1 lần
- Các đoạn nối **không giao nhau**

**Hỏi:** Ghép được **tối đa bao nhiêu cặp**?

**Giới hạn:** `N ≤ 10⁵`

**Ví dụ:**
```
Input:  N=3, Đen=[0,3,1], Trắng=[-3,5,-1]
Output: 2
```

---

## 2. Phân tích — Tại sao sort?

> 👨‍🏫 **Giảng viên:** "Thật ra đề nó cho tọa độ những cái điểm đen trắng bị lộn xộn. Cho nên cái đầu tiên mọi người cần làm là sắp xếp tăng dần theo tọa độ."

Khi sort tất cả 2N điểm theo tọa độ, hai điểm **kề nhau khác màu** có thể ghép mà **chắc chắn không giao** với bất kỳ cặp nào khác.

> 💡 **Tại sao không giao?** Sau khi ghép 2 điểm kề nhau, ta nhảy qua 2 vị trí → cặp tiếp theo nằm phía sau trên trục số → không thể giao nhau.

---

## 3. Thuật toán — Quét và nối

> 👨‍🏫 **Giảng viên:** "Mọi người duyệt từ trái sang phải. Trắng-trắng thì bỏ qua. Trắng-đen thì nối lại — đơn giản vậy thôi. Xong nhảy cốc 2 điểm rồi xét tiếp."

```
Gom tất cả 2N điểm (mang theo thông tin màu)
Sắp xếp tăng dần theo tọa độ

ans = 0, i = 0

while i < 2N - 1:
    if color[i] ≠ color[i+1]:    // khác màu → nối
        ans++
        i += 2                    // nhảy qua cặp vừa nối
    else:                         // cùng màu → bỏ qua
        i += 1
```

---

## 4. Trace minh họa

```
Input: N=3, Đen=[0,3,1], Trắng=[-3,5,-1]

Gom và sort theo tọa độ:
  -3(T)  -1(T)  0(Đ)  1(Đ)  3(Đ)  5(T)

i=0: T-T → cùng màu → bỏ, i=1
i=1: T-Đ → khác màu → nối! ans=1, i=3
i=3: Đ-Đ → cùng màu → bỏ, i=4
i=4: Đ-T → khác màu → nối! ans=2, i=6
i=6: hết → dừng

→ Kết quả: 2 cặp
```

| Bước | i | Điểm[i] | Điểm[i+1] | Hành động | ans |
|:----:|:-:|:-------:|:---------:|:---------:|:---:|
| 1 | 0 | -3(T) | -1(T) | Cùng màu, bỏ | 0 |
| 2 | 1 | -1(T) | 0(Đ) | Khác màu, nối! | 1 |
| 3 | 3 | 1(Đ) | 3(Đ) | Cùng màu, bỏ | 1 |
| 4 | 4 | 3(Đ) | 5(T) | Khác màu, nối! | 2 |

---

## 5. Phân tích độ phức tạp

| Thành phần | Chi phí |
|:----------:|:-------:|
| Sort | O(N log N) |
| Duyệt | O(N) |
| **Tổng** | **O(N log N)** |

---

## 6. Bài học rút ra

> 🎯 **Mẫu "Sort rồi quét kề":** Khi bài yêu cầu ghép cặp + không giao nhau trên trục số → sort theo tọa độ → quét từ trái sang phải, ghép kề nhau.

> 💡 **Tại sao tham lam đúng?** Ghép 2 điểm kề nhau khác màu luôn an toàn — bỏ qua để ghép sau không lợi gì vì ghép kề nhau đã tối ưu về mặt không giao nhau.

> 👨‍🏫 **Giảng viên:** "BWPoints — bài số 4 trong đề thi học sinh giỏi quốc gia 2011 — đây là bài dễ nhất của kỳ thi năm đó."

---

## 📎 Code tham khảo

- [BWPoints.cpp](../../../src/T2-B6/BWPoints.cpp) *(C++ — Sort + Greedy)*

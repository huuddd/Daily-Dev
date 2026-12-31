# Dãy con xen kẽ — Greedy thay phần tử cùng dấu

> **Nguồn:** Bài tập lớp TopAlgo
> **Kỹ thuật:** Greedy — duy trì dãy xen kẽ tối ưu
> **Độ khó ước lượng:** ~1400 Codeforces

---

## 1. Đề bài

Cho dãy `a[1..N]` gồm các số nguyên **khác 0**. Dãy con **xen kẽ** nếu hai phần tử liên tiếp luôn trái dấu.

**Hỏi:** Trong số các dãy con xen kẽ có **độ dài lớn nhất**, tìm **tổng phần tử lớn nhất**.

**Giới hạn:** `N ≤ 2×10⁵`, `|a[i]| ≤ 10⁹`

**Ví dụ:**
```
Input:  N=4, a = [-2, 1, -3, 2]
Output: -2
  → Dãy con xen kẽ dài nhất có 4 phần tử: [-2, 1, -3, 2]
  → Tổng = -2 + 1 + (-3) + 2 = -2
```

---

## 2. Phân tích — Dãy xen kẽ dài nhất

> 🎯 **Nhận xét 1:** Dãy xen kẽ dài nhất = chia dãy thành các "khối cùng dấu" liên tiếp. Từ mỗi khối chọn 1 phần tử → được dãy xen kẽ dài nhất.

```
Ví dụ: [-2, 1, -3, 2]
  Khối 1: [-2]       → chọn 1 phần tử âm
  Khối 2: [1]        → chọn 1 phần tử dương
  Khối 3: [-3]       → chọn 1 phần tử âm
  Khối 4: [2]        → chọn 1 phần tử dương
  → Dài nhất = 4
```

> 🎯 **Nhận xét 2:** Để tổng lớn nhất, trong mỗi khối cùng dấu ta chọn phần tử **lớn nhất**:
- Khối dương: lấy số dương lớn nhất (đóng góp lớn nhất)
- Khối âm: lấy số âm **gần 0 nhất** (mất ít nhất)

---

## 3. Thuật toán — Duyệt online

```
last = 0       // giá trị phần tử cuối đã chọn (0 = chưa chọn gì)
ans = 0

for i = 0 → N-1:
    if last == 0:            // chưa chọn phần tử nào
        ans += a[i]
        last = a[i]
    
    else if cùng dấu(last, a[i]):
        if a[i] > last:      // a[i] "tốt hơn" last
            ans -= last      // bỏ last ra
            ans += a[i]      // thay bằng a[i]
            last = a[i]
    
    else:                    // trái dấu → thêm vào dãy
        ans += a[i]
        last = a[i]
```

> 💡 **Tại sao "thay" khi cùng dấu?** Nếu `a[i]` cùng dấu với `last` nhưng `a[i] > last`, nghĩa là:
> - Nếu cả hai dương: `a[i]` lớn hơn → đóng góp nhiều hơn
> - Nếu cả hai âm: `a[i]` gần 0 hơn → mất ít hơn
> 
> Trong cả hai trường hợp, `a[i]` tốt hơn → thay `last` bằng `a[i]`.

> 💡 **Tại sao O(N)?** Mỗi phần tử chỉ xét 1 lần, không cần sort, không cần quay lui.

---

## 4. Trace minh họa

```
Input: N=6, a = [-5, -4, 2, 3, -9, -1]

i=0: last=0  → chọn -5 → ans=-5, last=-5
i=1: last=-5, a[1]=-4 → cùng âm, -4 > -5 → THAY!
     ans = -5 - (-5) + (-4) = -4, last=-4
i=2: last=-4, a[2]=2  → trái dấu → thêm → ans=-4+2=-2, last=2
i=3: last=2,  a[3]=3  → cùng dương, 3 > 2 → THAY!
     ans = -2 - 2 + 3 = -1, last=3
i=4: last=3,  a[4]=-9 → trái dấu → thêm → ans=-1+(-9)=-10, last=-9
i=5: last=-9, a[5]=-1 → cùng âm, -1 > -9 → THAY!
     ans = -10 - (-9) + (-1) = -2, last=-1

→ Kết quả: -2
  Dãy đã chọn thực tế: [-4, 3, -1] (dài 3? Không — dài nhất là 3 vì có 3 khối cùng dấu)
```

Kiểm chứng: Dãy gốc `[-5, -4, 2, 3, -9, -1]` có 3 khối: `[-5,-4]`, `[2,3]`, `[-9,-1]`. Chọn tốt nhất mỗi khối: `[-4, 3, -1]`, tổng = -4 + 3 + (-1) = **-2** ✓

---

## 5. Phân tích độ phức tạp

| Thành phần | Chi phí |
|:----------:|:-------:|
| Duyệt 1 lần | O(N) |
| **Tổng** | **O(N)** |

**Bộ nhớ:** O(1) — chỉ cần `last` và `ans`.

---

## 6. Bài học rút ra

> 🎯 **Mẫu "Duy trì + thay thế":** Khi gặp phần tử cùng loại (cùng dấu) mà tốt hơn → thay phần tử cũ. Không cần lưu toàn bộ dãy.

> 🎯 **Chia khối cùng dấu:** Dãy xen kẽ dài nhất = số khối cùng dấu liên tiếp. Từ mỗi khối chọn phần tử tốt nhất.

> ⚠️ **Bẫy "cùng dấu":** Hai số cùng dấu khi `last < 0 && a[i] < 0` hoặc `last > 0 && a[i] > 0`. Nhớ xét riêng trường hợp `last == 0` (chưa chọn gì).

---

## 📎 Code tham khảo

- [DayConXenKe.cpp](../../../src/T2-B6/DayConXenKe.cpp) *(C++ — Greedy O(N))*

# Câu chuyện thú vị — Greedy chọn từ theo chênh lệch

> **Nguồn:** Bài tập lớp TopAlgo
> **Kỹ thuật:** Greedy + Sort theo chênh lệch
> **Độ khó ước lượng:** ~1400 Codeforces

---

## 1. Đề bài

Cho `N` từ, mỗi từ chỉ gồm ký tự `{a, b, c, d, e}`. Chọn một số từ nối thành câu chuyện. Câu chuyện **thú vị** nếu tồn tại 1 ký tự xuất hiện **nhiều hơn** tổng số lần xuất hiện của tất cả ký tự còn lại.

**Hỏi:** Số từ **nhiều nhất** có thể chọn để được câu chuyện thú vị? (0 nếu không thể)

**Giới hạn:** `N ≤ 2×10⁵`, tổng độ dài từ ≤ `2×10⁵`

**Ví dụ:**
```
Input:  N=3, từ = ["bac", "aaada", "e"]
Output: 3
  → Chọn cả 3 từ: "bacaaadae" → ký tự 'a' xuất hiện 5 lần,
    các ký tự khác tổng cộng 4 lần → 5 > 4 → thú vị!
```

---

## 2. Phân tích — Cố định ký tự

> 🎯 **Nhận xét:** Chỉ có 5 ký tự → thử cả 5. Với mỗi ký tự `ch`, tìm cách chọn nhiều từ nhất sao cho `count(ch) > count(others)`.

Với ký tự `ch` cố định, mỗi từ `w` có:
- `numb1` = số ký tự `ch` trong `w`
- `numb0` = số ký tự khác `ch` trong `w`
- **Chênh lệch** = `numb1 - numb0`

> 💡 **Tại sao tính chênh lệch?** Điều kiện "thú vị" = `Σ numb1 > Σ numb0` tương đương `Σ(numb1 - numb0) > 0`. Vậy ta cần chọn tập từ có **tổng chênh lệch > 0** và **số lượng từ tối đa**.

---

## 3. Thuật toán — Tham lam sort chênh lệch

```
function calc(ch):
    Với mỗi từ i, tính save[i] = count(ch, từ[i]) - count(khác ch, từ[i])
    
    Sort save giảm dần
    
    total = 0, ret = 0
    Duyệt từ lớn đến nhỏ:
        if total + save[top] > 0:
            total += save[top]
            ret++
        else:
            break          // các từ sau còn nhỏ hơn → vô vọng
    
    return ret

ans = max(calc('a'), calc('b'), calc('c'), calc('d'), calc('e'))
```

> 💡 **Tại sao lấy từ chênh lệch lớn nhất trước?** Vì mỗi từ "tốt" (chênh lệch dương) đóng góp vào tổng. Từ "xấu" (chênh lệch âm) làm giảm tổng. Ta muốn lấy càng nhiều từ càng tốt mà tổng vẫn > 0 → lấy từ tốt nhất trước.

> 🎯 **Điều kiện dừng:** Nếu thêm từ tiếp mà `total` không còn > 0 → dừng. Vì các từ sau còn nhỏ hơn, thêm vào cũng không giúp gì.

---

## 4. Trace minh họa

```
Input: N=3, từ = ["bac", "aaada", "e"]

Thử ch = 'a':
  "bac":   a=1, khác=2 → save = -1
  "aaada": a=4, khác=1 → save = +3
  "e":     a=0, khác=1 → save = -1
  
  Sort giảm dần: [3, -1, -1]
  
  Bước 1: total = 0 + 3 = 3 > 0 → lấy! ret=1
  Bước 2: total = 3 + (-1) = 2 > 0 → lấy! ret=2
  Bước 3: total = 2 + (-1) = 1 > 0 → lấy! ret=3
  
  → calc('a') = 3

Thử ch = 'b': calc('b') = 1 (chỉ "bac" có b=1, khác=2 → save=-1, không được)
  Thực ra "bac" có b=1, khác=2 → -1. Không từ nào có save > 0 → calc('b') = 0

→ ans = max(3, 0, 0, 0, 1) = 3
```

---

## 5. Phân tích độ phức tạp

| Thành phần | Chi phí |
|:----------:|:-------:|
| Thử 5 ký tự | O(5) |
| Mỗi ký tự: tính chênh lệch | O(tổng độ dài) |
| Sort | O(N log N) |
| **Tổng** | **O(5 × N log N)** |

---

## 6. Bài học rút ra

> 🎯 **Mẫu "Cố định + Tham lam":** Khi có ít lựa chọn (5 ký tự), thử tất cả. Với mỗi lựa chọn, biến bài toán thành dạng đơn giản hơn.

> 🎯 **Biến đổi "chênh lệch":** Giống bài Friend and Restaurant (d[i] = y[i] - x[i]), ở đây chênh lệch = count(ch) - count(khác). Quy 2 đại lượng thành 1 số duy nhất.

> ⚠️ **Bẫy:** Phải thử tất cả 5 ký tự — không thể chỉ chọn ký tự xuất hiện nhiều nhất tổng thể, vì phân bố trong từng từ mới quan trọng.

---

## 📎 Code tham khảo

- [CauChuyenThuVi.cpp](../../../src/T2-B6/CauChuyenThuVi.cpp) *(C++ — Greedy)*

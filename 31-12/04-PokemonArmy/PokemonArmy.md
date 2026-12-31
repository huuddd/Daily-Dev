# Pokémon Army (C2 — Hard Version) — Tham lam cực trị cục bộ

> **Nguồn:** Codeforces — C2. Pokémon Army (hard version)
> **Kỹ thuật:** Greedy + Observation (Local Extrema)
> **Độ khó ước lượng:** ~1800 Codeforces

---

## 1. Đề bài

Cho dãy `a[1..N]`. Chọn dãy con (giữ nguyên thứ tự) `a[p1], a[p2], ..., a[pk]`, sức mạnh được tính:

```
strength = a[p1] - a[p2] + a[p3] - a[p4] + ...
         = Σ (-1)^(j+1) × a[pj]
```

**Hỏi:** Sức mạnh lớn nhất có thể? Ngoài ra có `Q` truy vấn swap — sau mỗi swap, tính lại kết quả.

**Giới hạn:** `N ≤ 3×10⁵`, `Q ≤ 3×10⁵`

---

## 2. Phân tích — Nhận xét quan trọng

### Nhận xét 1: Chọn các đỉnh và đáy cục bộ

Với dãy `[1, 5, 4, 3, 6, 7]`:

```
Nếu chọn toàn bộ: 1 - 5 + 4 - 3 + 6 - 7 = -4  ← tệ
Nếu chọn [5, 3, 7]: 5 - 3 + 7 = 9               ← tốt!
```

> 🎯 **Nhận xét:** Kết quả tối ưu = **tổng các đỉnh cực đại cục bộ** − **tổng các đáy cực tiểu cục bộ**.

### Nhận xét 2: Tại sao đúng?

Xem dãy `a` như một đồ thị. Sức mạnh tối đa = tổng "độ cao" của tất cả các "ngọn đồi":

```
        5           7
       / \         /
      /   4       6
     /     \     /
    1       3---
    
Đỉnh: 5, 7
Đáy:  3
Strength = (5 - 3) + 7 = 5 + 7 - 3 = 9
```

> 💡 **Tại sao?** Mỗi phần tử ở vị trí lẻ trong dãy con được cộng, vị trí chẵn bị trừ. Để tối đa, ta muốn cộng các **đỉnh** (cực đại cục bộ) và trừ các **đáy** (cực tiểu cục bộ). Các phần tử ở giữa sườn đồi triệt tiêu nhau.

---

## 3. Thuật toán

### Phần 1: Tính kết quả ban đầu

```
a[0] = -1, a[N+1] = -1    // sentinel

ans = 0
for i = 1 → N:
    if a[i-1] < a[i] && a[i] > a[i+1]:    // đỉnh cực đại
        ans += a[i]
    if a[i-1] > a[i] && a[i] < a[i+1]:    // đáy cực tiểu
        ans -= a[i]
```

### Phần 2: Xử lý swap

Khi swap `a[i]` và `a[j]`, chỉ cần cập nhật trạng thái cực trị cho các vị trí bị ảnh hưởng: `{i-1, i, i+1, j-1, j, j+1}`.

```
function del(pos):        // xóa đóng góp cũ
    if isLocalMax(pos): ans -= a[pos]
    if isLocalMin(pos): ans += a[pos]

function add(pos):        // thêm đóng góp mới
    if isLocalMax(pos): ans += a[pos]
    if isLocalMin(pos): ans -= a[pos]

Với mỗi swap(i, j):
    del(i), del(i-1), del(i+1)
    del(j), del(j-1), del(j+1)
    swap(a[i], a[j])
    add(i), add(i-1), add(i+1)
    add(j), add(j-1), add(j+1)
```

> 💡 **Tại sao chỉ cần 6 vị trí?** Mỗi phần tử chỉ phụ thuộc vào 2 láng giềng để xác định cực trị. Swap 2 phần tử → ảnh hưởng tối đa 6 vị trí.

---

## 4. Trace minh họa

```
Input: a = [1, 5, 4, 3, 7, 6]

Thêm sentinel: a = [-1, 1, 5, 4, 3, 7, 6, -1]

Duyệt i=1: a[0]=-1 < a[1]=1, a[1]=1 < a[2]=5 → không phải cực trị
Duyệt i=2: a[1]=1 < a[2]=5, a[2]=5 > a[3]=4 → ĐỈnh! ans += 5 → ans=5
Duyệt i=3: a[2]=5 > a[3]=4, a[3]=4 > a[4]=3 → không phải cực trị
Duyệt i=4: a[3]=4 > a[4]=3, a[4]=3 < a[5]=7 → ĐÁY! ans -= 3 → ans=2
Duyệt i=5: a[4]=3 < a[5]=7, a[5]=7 > a[6]=6 → ĐỈnh! ans += 7 → ans=9
Duyệt i=6: a[5]=7 > a[6]=6, a[6]=6 > a[7]=-1 → không phải cực trị

→ Kết quả: ans = 9
  (Đỉnh: 5, 7. Đáy: 3. Tổng = 5 + 7 - 3 = 9)
```

---

## 5. Phân tích độ phức tạp

| Thành phần | Chi phí |
|:----------:|:-------:|
| Tính ban đầu | O(N) |
| Mỗi swap | O(1) — cập nhật 6 vị trí |
| Q swap | O(Q) |
| **Tổng** | **O(N + Q)** |

---

## 6. Bài học rút ra

> 🎯 **Nhận dạng cực trị cục bộ:** Khi bài toán yêu cầu chọn dãy con xen kẽ cộng-trừ, kết quả tối ưu thường liên quan đến tổng đỉnh − tổng đáy cục bộ.

> 🎯 **Cập nhật cục bộ:** Khi có truy vấn thay đổi, chỉ cần xóa đóng góp cũ → thay đổi → thêm đóng góp mới cho các vị trí bị ảnh hưởng.

> ⚠️ **Bẫy sentinel:** Nhớ đặt `a[0] = a[N+1] = -1` để phần tử đầu và cuối có thể là cực trị. Nếu quên sentinel, `a[1]` luôn thỏa `a[0] < a[1]` nhưng thiếu điều kiện bên trái.

---

## 📎 Code tham khảo

- [PokemonArmy.cpp](../../../src/T2-B6/PokemonArmy.cpp) *(C++ — Local Extrema + Swap Update)*

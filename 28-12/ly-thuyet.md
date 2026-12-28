# Buổi 5 — Chặt tam phân (Ternary Search) & Sửa bài Binary Search nâng cao

> **Tháng 2 — Basic Technique**
> Giảng viên: Đinh Nguyên Khôi
> Buổi sửa bài BS nâng cao (Hidden Number, Workout, MOVE12) + giới thiệu Chặt tam phân — kỹ thuật tìm cực trị trên hàm lồi/lõm

---

## Phần 1: Sửa bài về nhà (Buổi 4 — Binary Search)

---

### 1. Hidden Number — Lập trình tương tác cơ bản

#### 1.1. Đề bài

Cho một con số `x` đang được ẩn, biết `1 ≤ x ≤ 10⁹`.

Ta được phép hỏi hệ thống: hỏi một số `y`:
- Nếu `x > y` → hệ thống trả lời **YES**
- Nếu `x ≤ y` → hệ thống trả lời **NO**

**Hỏi:** Số `x` là số nào? Biết ta được phép hỏi **không quá 30 câu hỏi**.

#### 1.2. Phân tích — Tại sao dùng Binary Search?

> 👨‍🏫 **Giảng viên:** "Thật ra mọi người lúc mới học về lập trình tương tác thì bài để khởi động nên là bài toán này — đây thường là bài dễ nhất khi mới bắt đầu học lập trình tương tác."

Nhận xét quan trọng: **30 câu hỏi** → `log₂(10⁹) ≈ 28` → vừa đủ dùng Binary Search!

> 🎯 **Nhận xét:** Mỗi lần hỏi, ta chia đôi không gian tìm kiếm. Sau 30 lần hỏi, không gian từ `10⁹` thu hẹp xuống còn `10⁹ / 2³⁰ < 1` → chắc chắn tìm được.

#### 1.3. Ý tưởng

```
Đặt lo = 1, hi = 10^9

while lo <= hi:
    mid = (lo + hi) / 2
    Hỏi số mid

    Nếu câu trả lời là YES (x > mid):
        lo = mid + 1
    Nếu câu trả lời là NO (x <= mid):
        ans = mid          // ghi nhận — có thể x = mid
        hi = mid - 1
```

> 💡 **Tại sao gán `ans = mid` khi nhận NO?** Vì NO nghĩa là `x ≤ mid` — bao gồm cả trường hợp `x = mid`. Cho nên khi thấy NO, ta ghi nhận `ans = mid` rồi tiếp tục tìm trên miền nhỏ hơn.

#### 1.4. Độ phức tạp

| Thành phần | Chi phí |
|:----------:|:-------:|
| Số câu hỏi | O(log₂(10⁹)) ≈ 30 |

#### 1.5. Liên hệ

Bài này là phiên bản đơn giản nhất của **lập trình tương tác** (Interactive Programming). So với bài Hidden Integer ở buổi trước (cùng ý tưởng), bài này là bài khởi động lý tưởng cho người mới làm quen với tương tác.

---

### 2. Workout — BS trên kết quả + Greedy đếm

#### 2.1. Đề bài

Có một khóa học với `N` bài thể dục, các bài đã được sắp xếp **tăng dần** theo độ khó:

```
a[1] < a[2] < ... < a[N]
```

**Độ khó của khóa học** = `max(a[i+1] - a[i])` — chênh lệch lớn nhất giữa 2 bài liên tiếp.

Ta được phép **thêm tối đa K bài** thể dục nữa (độ khó tùy chọn, nhưng vẫn phải giữ dãy tăng dần).

**Hỏi:** Độ khó nhỏ nhất có thể của khóa học sau khi thêm?

#### 2.2. Ví dụ minh họa

```
a = [20, 40, 80, 95, 104]
K = 2
```

Độ khó ban đầu = `max(20, 40, 15, 9) = 40` (khoảng cách 40→80).

Chèn thêm 2 bài: `[20, 40, 60, 80, 81, 95, 104]`

```
Chênh lệch: 20, 20, 20, 1, 14, 9
Độ khó mới = max = 20
```

#### 2.3. Nhận xét mấu chốt — Tại sao dùng BS trên kết quả?

> 👨‍🏫 **Giảng viên:** "Mọi người thấy: ta càng muốn giảm độ khó → càng khó để chèn. Muốn độ khó bằng 10 thì khó hơn rất nhiều so với muốn độ khó bằng 20."

> 🎯 **Nhận xét:** Hàm `check(D)` = "liệu có thể đạt độ khó ≤ D bằng cách chèn ≤ K bài?" có tính chất **đơn điệu**:
> - D lớn → dễ thỏa mãn (ít bài cần chèn)
> - D nhỏ → khó thỏa mãn (nhiều bài cần chèn)
>
> → **Chặt nhị phân kết quả** trên D!

#### 2.4. Hàm check(D) — Đếm số bài cần chèn

Giả sử muốn độ khó của khóa học là D. Ta đếm **ít nhất** bao nhiêu bài cần chèn:

```
num = 0
for i: 0 -> N-2:
    gap = a[i+1] - a[i]
    num += gap / D
    nếu gap chia hết cho D:
        num--      // ⚠️ BẪY: trường hợp đặc biệt
```

So sánh: `num ≤ K` → thỏa mãn.

#### 2.5. Minh họa — Thử D = 18

> 👨‍🏫 **Giảng viên:** "Ví dụ bây giờ mọi người muốn độ khó là bằng 18..."

```
a = [20, 40, 80, 95, 104], D = 18

Khoảng 20 → 40 (gap = 20):
  20 ÷ 18 = 1 → chèn 1 bài: [20, 38, 40]
  Khoảng cách: 18, 2 ✓

Khoảng 40 → 80 (gap = 40):
  40 ÷ 18 = 2 → chèn 2 bài: [40, 58, 76, 80]
  Khoảng cách: 18, 18, 4 ✓

Khoảng 80 → 95 (gap = 15):
  15 < 18 → không cần chèn ✓

Khoảng 95 → 104 (gap = 9):
  9 < 18 → không cần chèn ✓

Tổng bài cần chèn: 1 + 2 + 0 + 0 = 3 bài
Nhưng K = 2 → không đủ! → D = 18 KHÔNG thỏa mãn ✗
```

> 💡 **Tại sao?** Ta cần ít nhất 3 bài để đạt được độ khó ≤ 18, trong khi chỉ được phép chèn tối đa 2 bài.

#### 2.6. Cái bẫy — Trường hợp chia hết

> 👨‍🏫 **Giảng viên:** "Ở đây có một cái bẫy cho mọi người. Ví dụ D = 20, khoảng cách 40 đến 80 là 40. Lấy 40 ÷ 20 = 2, nhưng thật ra chỉ cần chèn 1 bài là 60 vào. Tại sao? Vì 60 cách 40 đúng 20, và 60 cách 80 cũng đúng 20."

Giải thích chi tiết:

```
a[i] = 40, a[i+1] = 80, D = 20

Nếu tính: (80 - 40) / 20 = 2 → tưởng cần chèn 2 bài
Thực tế: chỉ cần chèn 60 → [40, 60, 80]
         Khoảng cách: 20, 20 ✓

Lý do: khi gap chia hết cho D, bài cuối cùng được chèn
       sẽ cách bài a[i+1] đúng D → không cần chèn thêm.
```

> 💡 **Công thức đúng:** Với mỗi cặp `(a[i], a[i+1])`:
> ```
> cần_chèn = (a[i+1] - a[i]) / D
> nếu (a[i+1] - a[i]) % D == 0:
>     cần_chèn -= 1
> ```
> Hoặc gọn hơn: `cần_chèn = ceil(gap / D) - 1 = (gap - 1) / D`

#### 2.7. Trace minh họa

```
a = [20, 40, 80, 95, 104], K = 2
BS: lo = 1, hi = 84 (gap lớn nhất ban đầu)

--- mid = 42 ---
  gap(20,40) = 20: (20-1)/42 = 0 bài
  gap(40,80) = 40: (40-1)/42 = 0 bài
  gap(80,95) = 15: (15-1)/42 = 0 bài
  gap(95,104) = 9: (9-1)/42 = 0 bài
  num = 0 ≤ 2 ✓ → ans = 42, hi = 41

--- mid = 21 ---
  gap(20,40) = 20: (20-1)/21 = 0 bài
  gap(40,80) = 40: (40-1)/21 = 1 bài
  gap(80,95) = 15: (15-1)/21 = 0 bài
  gap(95,104) = 9: (9-1)/21 = 0 bài
  num = 1 ≤ 2 ✓ → ans = 21, hi = 20

--- mid = 10 ---
  gap(20,40) = 20: (20-1)/10 = 1 bài
  gap(40,80) = 40: (40-1)/10 = 3 bài
  gap(80,95) = 15: (15-1)/10 = 1 bài
  gap(95,104) = 9: (9-1)/10 = 0 bài
  num = 5 > 2 ✗ → lo = 11

--- mid = 15 ---
  gap(20,40) = 20: (20-1)/15 = 1 bài
  gap(40,80) = 40: (40-1)/15 = 2 bài
  gap(80,95) = 15: (15-1)/15 = 0 bài
  gap(95,104) = 9: (9-1)/15 = 0 bài
  num = 3 > 2 ✗ → lo = 16

--- mid = 18 ---
  gap(20,40) = 20: (20-1)/18 = 1 bài
  gap(40,80) = 40: (40-1)/18 = 2 bài
  gap(80,95) = 15: (15-1)/18 = 0 bài
  gap(95,104) = 9: (9-1)/18 = 0 bài
  num = 3 > 2 ✗ → lo = 19

--- mid = 20 ---
  gap(20,40) = 20: (20-1)/20 = 0 bài
  gap(40,80) = 40: (40-1)/20 = 1 bài
  gap(80,95) = 15: (15-1)/20 = 0 bài
  gap(95,104) = 9: (9-1)/20 = 0 bài
  num = 1 ≤ 2 ✓ → ans = 20, hi = 19

→ Kết quả: ans = 20 ✓
```

#### 2.8. Mã giả tổng hợp

```
sort(a)                     // dãy đã tăng (đề cho sẵn)
lo = 1
hi = max(a[i+1] - a[i])    // gap lớn nhất ban đầu

while lo <= hi:
    mid = (lo + hi) / 2
    num = 0
    for i: 0 -> N-2:
        num += (a[i+1] - a[i] - 1) / mid
    
    if num <= K:
        ans = mid
        hi = mid - 1
    else:
        lo = mid + 1

return ans
```

#### 2.9. Phân tích độ phức tạp

| Thành phần | Chi phí |
|:----------:|:-------:|
| Binary Search | O(log(maxGap)) |
| Hàm check | O(N) |
| **Tổng** | **O(N · log(maxGap))** |

---

### 3. MOVE12 — VOI 2012 Bài 3 (Trùm cuối)

#### 3.1. Đề bài

Có một bản đồ thành phố là một hình vuông **N hàng N cột**.

Có `N` ông cảnh sát:
- Ông thứ `i` ở **cột `a[i]`** và ở **hàng `i`**
- Có vận tốc di chuyển là `t[i]` **phút/cột** (chỉ di chuyển theo hàng)

Có một vụ cướp xảy ra → cần điều động sao cho **mỗi cột phải được thống trị bởi đúng 1 ông** cảnh sát.

**Hỏi:** Thời gian nhỏ nhất để tất cả cảnh sát hoàn thành di chuyển là bao nhiêu?

> ⚠️ **Lưu ý:** Thời gian = thời gian của ông **chậm nhất** (không phải tổng thời gian).

#### 3.2. Ví dụ minh họa

```
N = 6
Cảnh sát:  1    2    3    4    5    6
Cột a[i]:  2    2    1    2    5    1
Tốc t[i]:  3    6   10    1    2    7
```

Một phương án điều động:
```
Ông 1: cột 2 → cột 4 (di chuyển 2 cột × 3 phút = 6 phút)
Ông 2: cột 2 → cột 3 (di chuyển 1 cột × 6 phút = 6 phút)
Ông 3: cột 1 → cột 1 (đứng yên = 0 phút)
Ông 4: cột 2 → cột 6 (di chuyển 4 cột × 1 phút = 4 phút)
Ông 5: cột 5 → cột 5 (đứng yên = 0 phút)
Ông 6: cột 1 → cột 2 (di chuyển 1 cột × 7 phút = 7 phút)
```

Thời gian = max(6, 6, 0, 4, 0, 7) = **7 phút**

#### 3.3. Nhận xét mấu chốt — Đảo ngược bài toán

> 👨‍🏫 **Giảng viên:** "Thật ra mọi người mà đi giải bài toán này theo kiểu tìm chiến thuật để thời gian lớn nhất nhỏ nhất có thể — rất khó. Nhưng mọi người hãy nhìn ở một góc độ khác."

> 🎯 **Nhận xét máu chốt:** Giả sử ta có một **đồng hồ bấm giờ** với thời gian T. Yêu cầu: trong T phút, N ông cảnh sát phải hoàn thành công việc.
>
> - T càng nhỏ → càng **khó** hoàn thành
> - T càng lớn → càng **dễ** hoàn thành
>
> → **Chặt nhị phân trên thời gian T!**

> 👨‍🏫 **Giảng viên:** "Thay vì tìm chiến thuật để thời gian lớn nhất nhỏ nhất, hãy đặt cái thời gian T rồi hỏi: liệu trong T phút mấy ông này có hoàn thành được không?"

#### 3.4. Chuyển đổi — Với thời gian T, mỗi ông thống trị được đoạn nào?

Với mỗi ông cảnh sát `i`:
- Lượng cột tối đa có thể chạy: `x = T / t[i]` (chia lấy phần nguyên)
- Ông `i` có thể thống trị từ cột `max(1, a[i] - x)` đến cột `min(N, a[i] + x)`

**Bài toán con:** Cho `N` đoạn `[L[i], R[i]]`. Mỗi đoạn chọn ra **1 phần tử** sao cho các phần tử **đôi một khác nhau**. Liệu có thể chọn được không?

> 👨‍🏫 **Giảng viên:** "Cái bài toán này nè, mọi người có thấy quen không? Thật ra trong danh sách bài làm thêm buổi tutor, mình có cho mọi người bài 'Chọn số phân biệt' — chính là bài toán con này đó!"

#### 3.5. Giải bài toán con — Greedy + Min Heap

**Bước 1 — Nhận xét: không cần bảo toàn thứ tự cảnh sát**

> 👨‍🏫 **Giảng viên:** "Thật ra mấy ông cảnh sát đâu có cần bảo toàn thứ tự — ông số 1, ông số 2 làm gì đâu. Cái chúng ta cần xác định là mỗi cột có được một ông thống trị hay không. Cho nên mọi người có quyền đảo thứ tự lại."

→ Ta được phép **sắp xếp lại** các đoạn thoải mái.

**Bước 2 — Ý tưởng Greedy: chọn đoạn tiết kiệm nhất**

Duyệt từ cột 1 đến cột N, với mỗi cột chọn đoạn **có đầu R nhỏ nhất** (tiết kiệm nhất).

> 👨‍🏫 **Giảng viên:** "Mình đang có 5 cái ứng cử viên để bốc ra một số dành cho cột 1. Theo mọi người mình nên chọn ứng cử viên nào? — [1,1] đúng rồi! Tại sao? Hổng lẽ mọi người đi chọn đoạn [1, 6] — nếu chọn đoạn [1, 6] thì cực kỳ phí phạm, bởi vì đoạn [1, 6] còn thống trị được tới cột 2, 3, 4, 5, 6 ở đằng sau. Cho nên mọi người nên chọn tiết kiệm càng tốt."

> 🎯 **Nguyên tắc:** Trong các ứng cử viên, luôn chọn đoạn có **đầu R nhỏ nhất** → ưu tiên tiết kiệm nhất có thể.

**Bước 3 — Kỹ thuật Two Pointer + Min Heap**

> 👨‍🏫 **Giảng viên:** "Mọi người sắp xếp lại các đoạn tăng dần theo đầu L. Với mỗi cột, cái pointer không phải duyệt lại từ đầu mà nó cứ tăng dần tăng dần — giống kiểu two pointer."

```
Sắp xếp các đoạn tăng dần theo đầu L

Đặt con trỏ p = 1          // two pointer: chỉ tăng, không duyệt lại
Tạo Min Heap (kho)

for c: 1 → N:                      // duyệt từng cột
    // Đưa tất cả đoạn có L ≤ c vào kho (p chỉ tăng!)
    while p ≤ N và L[p] ≤ c:
        Đưa R[p] vào Min Heap      // chỉ cần lưu đầu right
        p++

    if kho rỗng hoặc kho.top() < c:
        → Kết luận: KHÔNG làm được
        break
    else:
        kho.pop()                   // lấy đoạn có R nhỏ nhất
```

> 💡 **Tại sao kiểm tra `kho.top() < c`?** Nếu lấy ra thằng nhỏ nhất mà nó nhỏ hơn cột hiện tại `c`, nghĩa là có một đoạn không kéo được tới cột `c`. Mà ta có N đoạn và N cột — toàn bộ đoạn đều phải được sử dụng. Nếu chỉ cần 1 đoạn không sử dụng được → chắc chắn không thể chọn đủ N số phân biệt.

> 👨‍🏫 **Giảng viên:** "Mọi người phải hiểu: ở đây chỉ có N đoạn và muốn thống trị N cột — toàn bộ các đoạn đều phải được sử dụng. Cho nên nếu chỉ cần một đoạn không sử dụng được, coi như chắc chắn không thể nào chọn được luôn."

#### 3.6. Trace bài toán con "Chọn số phân biệt"

Giả sử sau khi tính đoạn, ta có 6 đoạn (ví dụ T = 7):

```
Đoạn 1: [1, 4]    (R = 4)
Đoạn 2: [1, 3]    (R = 3)
Đoạn 3: [1, 1]    (R = 1)
Đoạn 4: [1, 6]    (R = 6)
Đoạn 5: [2, 6]    (R = 6)
Đoạn 6: [1, 2]    (R = 2)

Sắp xếp theo L: [1,1], [1,2], [1,3], [1,4], [1,6], [2,6]
```

> 👨‍🏫 **Giảng viên:** "Bây giờ tôi muốn thống trị cột 1. Những đoạn nào có thể thống trị? — [1,4], [1,3], [1,1], [1,6], [1,2]. Có 5 ứng cử viên. Mình nên chọn cái nào? — [1,1]! Vì nó tiết kiệm nhất."

```
Cột c = 1:
  Đưa vào heap: 5 đoạn có L ≤ 1 → R = {1, 2, 3, 4, 6}
  top() = 1 ≥ 1 ✓ → pop 1 (dùng đoạn [1,1] cho cột 1)
  heap = {2, 3, 4, 6}

Cột c = 2:
  Đưa vào heap: đoạn [2,6] → R = 6 → heap = {2, 3, 4, 6, 6}
  top() = 2 ≥ 2 ✓ → pop 2 (dùng đoạn [1,2] cho cột 2)
  heap = {3, 4, 6, 6}

Cột c = 3:
  Không có đoạn mới (p đã qua hết)
  top() = 3 ≥ 3 ✓ → pop 3 (dùng đoạn [1,3] cho cột 3)
  heap = {4, 6, 6}

Cột c = 4:
  top() = 4 ≥ 4 ✓ → pop 4 (dùng đoạn [1,4] cho cột 4)
  heap = {6, 6}

Cột c = 5:
  top() = 6 ≥ 5 ✓ → pop 6 (dùng đoạn [1,6] cho cột 5)
  heap = {6}

Cột c = 6:
  top() = 6 ≥ 6 ✓ → pop 6 (dùng đoạn [2,6] cho cột 6)
  heap = {}

→ Tất cả cột đều có ông thống trị! → check(7) = true ✓
```

> 💡 **Quan sát:** Con trỏ `p` chỉ đi từ trái sang phải, không bao giờ duyệt lại — tổng cộng `p` tăng đúng N lần trong cả vòng lặp. Mỗi đoạn chỉ được đưa vào heap 1 lần và lấy ra 1 lần → O(N log N).

#### 3.7. Trace minh họa — check(T = 6)

```
N = 6
Cảnh sát: a = [2, 2, 1, 2, 5, 1], t = [3, 6, 10, 1, 2, 7]

Với T = 6:
  Ông 1: x = 6/3 = 2 → đoạn [max(1,2-2), min(6,2+2)] = [1, 4]
  Ông 2: x = 6/6 = 1 → đoạn [max(1,2-1), min(6,2+1)] = [1, 3]
  Ông 3: x = 6/10 = 0 → đoạn [1, 1]
  Ông 4: x = 6/1 = 6 → đoạn [max(1,2-6), min(6,2+6)] = [1, 6]
  Ông 5: x = 6/2 = 3 → đoạn [max(1,5-3), min(6,5+3)] = [2, 6]
  Ông 6: x = 6/7 = 0 → đoạn [1, 1]

Sắp xếp theo L:
  [1,4], [1,3], [1,1], [1,6], [1,1], [2,6]

Duyệt cột c = 1:
  Đưa vào heap: R = {4, 3, 1, 6, 1}  (5 đoạn có L ≤ 1)
  top() = 1 ≥ 1 ✓ → pop 1 → heap = {1, 3, 4, 6}

Duyệt cột c = 2:
  Đưa vào heap: R = 6  (đoạn [2,6]) → heap = {1, 3, 4, 6, 6}
  top() = 1 < 2 ✗ → KHÔNG LÀM ĐƯỢC!

→ check(6) = false
```

Lý do thất bại: có 2 ông (ông 3 và ông 6) chỉ thống trị được cột 1 — nhưng cột 1 chỉ cần 1 ông.

```
Với T = 7:
  Ông 6: x = 7/7 = 1 → đoạn [1, 2]  (mở rộng thêm cột 2!)
  ... (tương tự trace ở trên nhưng bây giờ ông 6 phủ được cột 2)
  → check(7) = true ✓
```

#### 3.8. Cận chặt nhị phân

> 👨‍🏫 **Giảng viên:** "Nhiều bạn không giải được bài toán này là bởi vì đặt cận dưới `lo = 1`. Thật ra `lo = 0`! Tại sao? Vì có thể đề cố tình cho ngay từ đầu N ông cảnh sát đã ở các cột khác nhau rồi — không cần chạy, thời gian = 0."

```
lo = 0                    // ⚠️ Không phải lo = 1!
hi = N × max(t[i])        // N ≤ 10⁴, t[i] ≤ 10⁴ → hi ≤ 10⁸

while lo <= hi:
    mid = (lo + hi) / 2
    if check(mid):        // dùng thuật toán greedy + min heap
        ans = mid
        hi = mid - 1
    else:
        lo = mid + 1
```

#### 3.9. Phân tích độ phức tạp

| Thành phần | Chi phí |
|:----------:|:-------:|
| Binary Search | O(log(N · maxT)) |
| Hàm check: sắp xếp + heap | O(N · log N) |
| **Tổng** | **O(N · log N · log(N · maxT))** |

Với N ≤ 10⁴, maxT ≤ 10⁴ → tổng ≈ 10⁴ × 14 × 27 ≈ 3.8 × 10⁶ → rất nhanh.

#### 3.10. Lời khuyên từ giảng viên

> 👨‍🏫 **Giảng viên:** "Thường thì mỗi buổi mình đều sẽ có một bài trùm cuối. Mình mong là mọi người có mở đề, có đọc, có tốn nơ-ron thần kinh để suy nghĩ. Không làm được không sao cả — nếu mọi người mà mình cho bài nào cũng làm được hết thì mọi người đã không học mình rồi."

> 👨‍🏫 **Giảng viên:** "Cái nhận xét máu chốt — thay vì tìm chiến thuật để thời gian bự nhất nhỏ nhất, hãy đặt cái thời gian rồi đi quay ngược lại tìm chiến thuật — cái này cũng phải dựa vào kinh nghiệm. Kinh nghiệm là phải trải qua những lần bí, rồi mới đọc lời giải, mới phát hiện ra: à thì ra người ta tư duy như vậy."

---

## Phần 2: Chặt tam phân (Ternary Search)

---

### 4. Giới thiệu Ternary Search

#### 4.1. Khi nào dùng Ternary Search?

> 👨‍🏫 **Giảng viên:** "Mọi người lưu ý: chúng ta chỉ có chặt 2 phân hay chặt 3 phân là hết rồi. Không có chuyện đi chặt 4 phân hay chặt 5 phân."

**Binary Search** dùng khi: hàm mục tiêu **đơn điệu** — cứ tăng hoặc cứ giảm.

**Ternary Search** dùng khi: hàm mục tiêu có dạng **lồi** hoặc **lõm** — tức là:
- **Giảm rồi tăng** (hàm lồi — tìm cực tiểu) ∪
- **Tăng rồi giảm** (hàm lõm — tìm cực đại)

> 🎯 **Nhận xét:** Ternary Search không phải tìm zero-crossing như Binary Search, mà là tìm **điểm cực trị** trên một hàm unimodal.

#### 4.2. Nguyên lý hoạt động

Cho đoạn `[lo, hi]`, chia thành **3 phần bằng nhau**:

```
lo -------- u -------- v -------- hi
       1/3       1/3       1/3
```

Với:
- `u = lo + (hi - lo) / 3`
- `v = hi - (hi - lo) / 3`

Tính `f(u)` và `f(v)`:

**Trường hợp tìm cực tiểu (hàm giảm rồi tăng):**
- Nếu `f(v) > f(u)` → cực tiểu nằm trong `[lo, v]` → gán `hi = v`
- Nếu `f(u) > f(v)` → cực tiểu nằm trong `[u, hi]` → gán `lo = u`
- Nếu `f(u) = f(v)` → cực tiểu nằm trong `[u, v]` → gán `lo = u` hoặc `hi = v`

> 💡 **Tại sao loại bỏ phía có giá trị lớn hơn?** Vì chúng ta đang tìm cực tiểu. Nếu `f(v) > f(u)`, thì cực tiểu chắc chắn không nằm bên phải `v` (vì từ `u` đến `v` đã đi lên), nên ta thu hẹp thành `[lo, v]`.

> ⚠️ **Sai lầm thường gặp:** Nhiều bạn lấy từ thằng nhỏ hơn sang thằng bên kia (ví dụ `f(u) < f(v)` thì lấy `[u, hi]`). Điều này SAI! Mọi người phải lấy từ thằng **lớn hơn** qua bên kia.

#### 4.3. So sánh với Binary Search

| Tiêu chí | Binary Search | Ternary Search |
|----------|:------------:|:--------------:|
| Hàm mục tiêu | Đơn điệu | Unimodal (lồi/lõm) |
| Mỗi lần chặt | Giảm 1/2 đoạn | Giảm 1/3 đoạn |
| Tốc độ hội tụ | log₂(N) | log₃/₂(N) ≈ 1.71 × log₂(N) |
| Số lần chặt cần | Ít hơn | **Nhiều hơn** (~1.71 lần) |
| Trên số thực | ~ 50 lần | ~ 200 lần |

> 👨‍🏫 **Giảng viên:** "Thằng chặt 3 phân sau một lần chặt đoạn đường nó chỉ giảm 1/3 thôi, tức là vẫn còn 2/3. Cho nên số lần chặt nó sẽ hơi nhiều hơn so với chặt 2 phân một xíu."

#### 4.4. Template — Ternary Search trên số thực

```
lo = <cận_dưới>
hi = <cận_trên>

for step: 1 → 200:                   // đủ chính xác cho số thực
    u = lo + (hi - lo) / 3
    v = hi - (hi - lo) / 3

    if f(u) < f(v):                   // tìm cực tiểu
        hi = v
    else:
        lo = u

return f(lo)                          // hoặc f(hi) — gần bằng nhau
```

> 💡 **Tại sao dùng vòng lặp cố định 200 lần thay vì `while`?** Vì trên số thực, ta không thể dùng `while (lo < hi)` như số nguyên. Sau 200 lần chặt, khoảng cách `hi - lo` giảm còn `(2/3)²⁰⁰ ≈ 10⁻³⁵` — đủ chính xác.

---

### 5. Race Time — Ternary Search tìm khoảng cách nhỏ nhất

#### 5.1. Đề bài

Có `N` vận động viên. Vận động viên thứ `i` có:
- Điểm xuất phát: `S[i]`
- Vận tốc: `V[i]`

Với thời gian `t`, vận động viên `i` ở vị trí: `S[i] + t × V[i]`

Với thời gian `t`, ban tổ chức đo **khoảng cách** giữa người xa nhất và người gần nhất.

**Hỏi:** Khoảng cách **nhỏ nhất** có thể là bao nhiêu, biết các vận động viên chỉ chạy tới thời gian `D`?

#### 5.2. Nhận xét mấu chốt — Hàm unimodal

> 👨‍🏫 **Giảng viên:** "Có những thằng xuất phát tuy bị sâu nhưng vì vận tốc nhanh thì dẫn tới nó lại có thể chạy nhanh hơn."

Gọi `f(t)` = khoảng cách giữa người xa nhất và gần nhất tại thời điểm `t`:

```
f(t) = max(S[i] + t × V[i]) - min(S[i] + t × V[i])
```

> 👨‍🏫 **Giảng viên:** "Ban đầu, ngay từ lúc đầu tiên, khoảng cách giữa 2 thằng xa nhất và gần nhất nó sẽ có thể lớn. Nhưng vì vận tốc chênh lệch nhau, những thằng nhanh sẽ đuổi kịp — khoảng cách càng ngày càng nhỏ lại. Nhưng tới một lúc nào đó, thằng nhanh nhất nó đã vượt qua rồi, tụi này sẽ xa nhau ra lại — khoảng cách tăng lên."

> 🎯 **Nhận xét:** Hàm `f(t)` thay đổi theo 2 giai đoạn:
> 1. **Giai đoạn hội tụ:** Các vận động viên nhanh đuổi kịp → khoảng cách **giảm dần**
> 2. **Giai đoạn phân tán:** Các vận động viên nhanh vượt xa → khoảng cách **tăng lại**

```
f(t)
  |
  |\
  | \
  |  \
  |   \___/
  |      ↑
  |   cực tiểu
  |___________→ t
  0           D
```

→ Hàm `f(t)` có dạng **giảm rồi tăng** (unimodal) → dùng **Ternary Search** tìm cực tiểu!

> 👨‍🏫 **Giảng viên:** "Mọi người thấy cái này không dùng chặt 2 phân được, tại vì dùng chặt 2 phân phải là nó đi xuống luôn hoặc đi lên luôn. Còn cái này xuống rồi lên thì chặt 3 phân."

#### 5.3. Hàm f(t) — Tính khoảng cách

```java
double f(double t) {
    double maxPos = -INF, minPos = INF;
    for (int i = 0; i < n; i++) {
        double pos = s[i] + t * v[i];
        maxPos = Math.max(maxPos, pos);
        minPos = Math.min(minPos, pos);
    }
    return maxPos - minPos;
}
```

#### 5.4. Giải thuật

```
lo = 0, hi = D

for step: 1 → 200:
    u = lo + (hi - lo) / 3
    v = hi - (hi - lo) / 3

    if f(v) > f(u):         // f(v) lớn hơn → cực tiểu ở [lo, v]
        hi = v
    else:                   // f(u) lớn hơn → cực tiểu ở [u, hi]
        lo = u

print(f(lo))
```

#### 5.5. Phân tích độ phức tạp

| Thành phần | Chi phí |
|:----------:|:-------:|
| Ternary Search | 200 lần lặp |
| Hàm f(t) | O(N) |
| **Tổng** | **O(200 × N)** |

---

### 6. Devu and his Brother — Ternary Search trên ngưỡng

#### 6.1. Đề bài

Cho 2 dãy số `a` (N số) và `b` (M số).

Với mỗi thao tác, ta được phép chọn một số `a[i]` hoặc `b[j]` và **tăng lên 1** hoặc **giảm đi 1**.

**Hỏi:** Số thao tác ít nhất để toàn bộ các số trong dãy `a` đều **≥** toàn bộ các số trong dãy `b`?

(Tức là: `min(a) ≥ max(b)` sau khi biến đổi)

#### 6.2. Chuyển đổi — Vạch mức

> 👨‍🏫 **Giảng viên:** "Mọi người tưởng tượng mấy cái số trong dãy A là những cái điểm màu đỏ, mấy cái số trong dãy B là điểm màu xanh. Giả sử mọi người vẽ một đường xanh lá cây — cái ranh giới. Những thằng xanh nào ở trên phải kéo xuống, những thằng đỏ nào ở dưới phải kéo lên."

Gọi `x` là giá trị **ngưỡng** (vạch mức):
- Mọi số trong `a` phải `≥ x` → kéo lên
- Mọi số trong `b` phải `≤ x` → kéo xuống

Chi phí = tổng khoảng cách kéo:

```
cost(x) = Σ max(0, x - a[i])    // kéo các a[i] < x lên
         + Σ max(0, b[j] - x)   // kéo các b[j] > x xuống
```

#### 6.3. Nhận xét — Hàm unimodal

> 👨‍🏫 **Giảng viên:** "Nếu cái đường vạch mức càng cao — ví dụ nó cao lên tận đây luôn — thì khoảng cách di chuyển của mấy cái điểm đỏ sẽ càng lớn. Mà kéo vạch mức xuống thì tổng khoảng cách di chuyển nó sẽ càng nhỏ lại. Nhưng mà kéo xuống, kéo xuống ra xuống bên dưới nữa, thì cái tổng khoảng cách nó sẽ càng to lên lại."

Giải thích trực quan:
- **Vạch mức quá cao:** Mọi điểm đỏ (dãy a) đều OK nhưng mọi điểm xanh (dãy b) phải kéo xuống rất xa → chi phí xanh rất lớn
- **Vạch mức vừa phải:** Chỉ vài điểm đỏ cần kéo lên + vài điểm xanh cần kéo xuống → chi phí nhỏ nhất
- **Vạch mức quá thấp:** Mọi điểm xanh đều OK nhưng mọi điểm đỏ phải kéo lên rất xa → chi phí đỏ rất lớn

```
cost(x)
  |\           /
  | \         /
  |  \       /
  |   \_____/
  |      ↑
  |   cực tiểu
  |___________→ x
```

→ Hàm `cost(x)` có dạng **lồi** (giảm rồi tăng) → dùng **Ternary Search**!

#### 6.4. Hàm tính chi phí

```java
long cost(int x, int[] a, int[] b) {
    long total = 0;
    for (int ai : a)
        total += Math.max(0, x - ai);     // kéo lên
    for (int bj : b)
        total += Math.max(0, bj - x);     // kéo xuống
    return total;
}
```

#### 6.5. Giải thuật

```
lo = min(min(a), min(b))
hi = max(max(a), max(b))

// Trên số nguyên — dùng ternary search cho số nguyên
while hi - lo > 2:
    u = lo + (hi - lo) / 3
    v = hi - (hi - lo) / 3

    if cost(u) < cost(v):
        hi = v
    else:
        lo = u

// Duyệt brute force đoạn nhỏ còn lại
ans = INF
for x = lo → hi:
    ans = min(ans, cost(x))
```

#### 6.6. Phân tích độ phức tạp

| Thành phần | Chi phí |
|:----------:|:-------:|
| Ternary Search | O(log(maxVal)) |
| Hàm cost | O(N + M) |
| **Tổng** | **O((N + M) · log(maxVal))** |

---

## Đúc kết

### Tổng kết kỹ thuật

| Kỹ thuật | Điều kiện | Mục đích | Độ hội tụ |
|----------|-----------|----------|:---------:|
| **Binary Search** | Hàm đơn điệu | Tìm biên: giá trị nhỏ/lớn nhất thỏa mãn | 1/2 mỗi bước |
| **Ternary Search** | Hàm unimodal (lồi/lõm) | Tìm cực trị: giá trị min/max | 1/3 mỗi bước |

### Bảng bài tập

| # | Tên bài | Kỹ thuật chính | Hàm check / f(x) | Độ phức tạp |
|:-:|---------|---------------|-------------------|:-----------:|
| 01 | Hidden Number | BS Interactive | Hỏi hệ thống | O(log N) |
| 02 | Workout | BS trên kết quả | Greedy đếm chèn | O(N · log maxGap) |
| 03 | MOVE12 | BS trên kết quả | Sort + MinHeap greedy | O(N·logN·log(N·maxT)) |
| 04 | Race Time | Ternary Search | f(t) = max - min vị trí | O(200N) |
| 05 | Devu & Brother | Ternary Search | cost(x) = tổng kéo lên/xuống | O((N+M)·log maxVal) |

### Mindmap

```
[Buoi 5 - Chat tam phan]
  [Sua bai BS nang cao]
    [Hidden Number - Interactive BS co ban]
    [Workout - BS ket qua + Greedy dem chen]
      [Bay: gap chia het cho D thi tru 1]
      [Cong thuc gon: ceil gap/D - 1]
    [MOVE12 - VOI 2012 Bai 3]
      [Nhan xet: dat thoi gian T roi kiem tra]
      [Bai toan con: chon so phan biet tu N doan]
      [Greedy: sort theo L + MinHeap theo R]
      [Can duoi lo = 0 chu khong phai 1]
  [Ternary Search - Chat tam phan]
    [Dieu kien: ham unimodal - loi hoac lom]
    [Chia 3 phan bang nhau: u va v]
    [So sanh f u va f v de loai 1/3 doan]
    [Hoi tu cham hon BS: 2/3 moi buoc]
    [Tren so thuc: lap 200 lan]
    [Race Time]
      [f t = max vi tri - min vi tri]
      [Giam roi tang -> tim cuc tieu]
    [Devu and his Brother]
      [cost x = tong keo len + keo xuong]
      [Ham loi -> Ternary Search tren nguong]
```

---

## Lời khuyên từ giảng viên

> 👨‍🏫 **Về bài trùm cuối (MOVE12):**
> "Qua những bài trùm cuối thì mình muốn nâng tư duy. Cái nhận xét máu chốt — thay vì đi tìm chiến thuật để thời gian bự nhất nhỏ nhất, hãy đặt cái thời gian rồi đi quay ngược lại — cái này cũng phải dựa vào kinh nghiệm. Kinh nghiệm là phải trải qua những lần bí, rồi mới đọc lời giải, mới phát hiện ra: à thì ra người ta tư duy như vậy."

> 👨‍🏫 **Về Ternary Search:**
> "Chỉ có chặt 2 phân và chặt 3 phân là hết rồi. Không có chuyện đi chặt 4 phân hay chặt 5 phân. Chặt 2 phân khi hàm đơn điệu, chặt 3 phân khi hàm đi xuống rồi đi lên hoặc đi lên rồi đi xuống."

> 👨‍🏫 **Về cách nhận diện:**
> "Sẽ có những lúc tui không phải cứ đi làm xuôi là ra, mà phải làm ngược lại. Ví dụ trong bài MOVE12: đặt cái thời gian rồi mới đi quay ngược lại tìm chiến thuật. Không phải lúc nào mọi người cũng nghĩ được điều đó — phải dựa vào kinh nghiệm."

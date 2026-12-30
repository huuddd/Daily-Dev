# Buổi 6 — Sửa bài Ternary Search & Tham lam (Greedy)

> **Tháng 2 — Basic Technique**
> Giảng viên: Đinh Nguyên Khôi
> Buổi sửa bài chặt tam phân (Martian Programmer, Ruler, Consecutive Snakes) + giới thiệu kỹ thuật Tham lam (Greedy) — nguyên tắc "cứ thấy lợi là lấy"

---

## Phần 1: Sửa bài về nhà (Buổi 5 — Chặt tam phân)

---

### 1. Martian Programmer — Chặt tam phân tìm cực đại

#### 1.1. Đề bài

Có một công nhân, tổng thời gian trong ngày là `H` giờ. Công nhân chọn thời gian ngủ `t` (0 ≤ t ≤ H).

**Quy tắc năng suất theo thời gian ngủ:**
- Ngủ từ `0 → H/6`: năng suất tăng đều từ `0 → A`
- Ngủ từ `H/6 → H/3`: năng suất tăng đều từ `A → 100`
- Ngủ từ `H/3 → H`: năng suất giữ nguyên `= 100`

**Độ hiệu quả công việc** = năng suất × số giờ thức = `f(t) × (H - t)`

**Hỏi:** Chọn `t` như thế nào để độ hiệu quả công việc lớn nhất có thể?

#### 1.2. Phân tích — Tại sao dùng Chặt tam phân?

> 👨‍🏫 **Giảng viên:** "Ban đầu khi t bằng 0 tức là anh này không ngủ được thì năng suất làm việc bằng 0. Nếu anh này được ngủ nhiều hơn thì độ hiệu quả bắt đầu tăng lên. Nhưng khi chạm tới một cái đỉnh nào đó, nếu ngủ nhiều quá thì khoảng thời gian thức bị ít lại, dẫn tới độ hiệu quả bắt đầu giảm xuống."

> 🎯 **Nhận xét:** Khi `t` tăng từ `0 → H`, độ hiệu quả làm việc sẽ **tăng lên đến cực đại** rồi sau đó **giảm xuống** → dạng unimodal ngược (tìm max).

Đây là bài áp dụng **chặt tam phân tìm cực đại** — so sánh ngược so với tìm cực tiểu.

#### 1.3. Ý tưởng — Áp dụng chặt tam phân

```
lo = 0, hi = H

Lặp 100-200 lần:
    u = lo + (hi - lo) / 3
    v = hi - (hi - lo) / 3

    Tính: val_u = f(u) × (H - u)
           val_v = f(v) × (H - v)

    Nếu val_u < val_v:     ← so sánh ngược (tìm MAX)
        lo = u              ← cực đại nằm phía v
    Ngược lại:
        hi = v
```

> 💡 **Tại sao so sánh ngược?** Khi tìm **cực tiểu**, ta loại phần có giá trị **lớn hơn**. Khi tìm **cực đại**, ta loại phần có giá trị **nhỏ hơn** — chỉ cần đảo dấu so sánh, tất cả phần còn lại giống hệt.

#### 1.4. Tính hàm năng suất f(t)

> 👨‍🏫 **Giảng viên:** "Mọi người coi cái việc tăng năng suất giống như chạy bộ vậy. Chạy quãng đường 10km trong 2 giờ thì vận tốc là 5km/h. Bây giờ nếu chỉ chạy 1 giờ thì được 5km. Bài này cũng vậy — tăng năng suất từ 0 tới A giống như chạy quãng đường A trong thời gian H/6."

**Trường hợp 1:** `t ≥ H/3` → `f(t) = 100`

**Trường hợp 2:** `t ≤ H/6`

```
Vận tốc tăng = A / (H/6) = 6A/H
→ Năng suất = t × 6A/H
```

> 💡 **Tại sao tính vận tốc?** Giống như chạy bộ: quãng đường = vận tốc × thời gian. Ở đây "quãng đường" là năng suất, "vận tốc" là tốc độ tăng năng suất = `A / (H/6) = 6A/H`, "thời gian" là `t`. Nên năng suất = `t × 6A/H`.

**Trường hợp 3:** `H/6 < t ≤ H/3`

```
Vận tốc tăng lần 2 = (100 - A) / (H/6) = 6(100 - A)/H
→ Năng suất = A + (t - H/6) × 6(100 - A)/H
```

> 💡 **Tại sao cộng thêm A?** Vì đoạn 2 bắt đầu từ mốc H/6 — lúc đó đã đạt năng suất A rồi. Phần `(t - H/6)` là thời gian ngủ **thêm** so với mốc H/6, nhân với vận tốc tăng lần 2 ra phần năng suất tăng thêm.

> 👨‍🏫 **Giảng viên:** "Giống như chạy bộ: 2 tiếng đầu tiên chạy 10km (vận tốc 5km/h), sau đó 8 tiếng tiếp theo chạy từ 10km lên 30km (vận tốc 2,5km/h). Nếu hỏi sau 3 tiếng chạy được bao nhiêu? 2 tiếng đầu = 10km, 1 tiếng còn lại × 2,5km/h = 2,5km → tổng 12,5km."

#### 1.5. Mã giả hoàn chỉnh

```
function perf(t, H, A):
    if t >= H/3:
        return 100
    if t <= H/6:
        return t * 6 * A / H
    // H/6 < t <= H/3
    v2 = 6.0 * (100 - A) / H
    return A + (t - H/6) * v2

function work(t, H, A):
    return perf(t, H, A) * (H - t)

// Chặt tam phân tìm MAX
lo = 0, hi = H
for i = 1 to 200:
    u = lo + (hi - lo) / 3
    v = hi - (hi - lo) / 3
    if work(u) < work(v):   // so sánh ngược
        lo = u
    else:
        hi = v

answer = work((lo + hi) / 2)
```

#### 1.6. Độ phức tạp

| Thành phần | Chi phí |
|:----------:|:-------:|
| Hàm perf(t) | O(1) — chỉ if-else |
| Ternary Search | O(200) lần lặp |
| **Tổng** | **O(200)** |

> 💡 **Tại sao lặp 200 lần?** Vì hàm có nhiều đoạn (3 đoạn tuyến tính), cần chính xác hơn. Với 200 lần lặp, sai số còn `H × (2/3)^200 ≈ 10⁻³⁵`, dư sức chính xác.

---

### 2. Ruler (G2 — Hard Version) — Lập trình tương tác ternary

#### 2.1. Đề bài

Có một cây thước với các vạch từ `1 → 1000`. Do lỗi thiết kế, cây thước mất đi vạch `x` (2 ≤ x ≤ 999).

**Quy tắc đo:** Khi đo chiều dài `y`:
- Nếu `y < x`: đo đúng = `y`
- Nếu `y ≥ x`: đo sai = `y + 1` (vì thiếu vạch x, nhảy qua 1 đơn vị)

**Query:** Hỏi `? a b` → hệ thống trả về diện tích hình chữ nhật `a × b` đo bằng cây thước.

**Hỏi:** Tìm vạch `x` bị mất trong **≤ 7 câu hỏi**. Đây là bài **lập trình tương tác**.

#### 2.2. Phân tích — Tại sao Binary Search không đủ?

> 👨‍🏫 **Giảng viên:** "Mọi người có 7 câu hỏi. Nếu dùng Binary Search thì mỗi query cho 1 bit thông tin, cần log₂(998) ≈ 10 query — nhiều hơn 7, không đủ."

Nhưng mỗi query `? a b` cho **3 trường hợp phân biệt**:

| Điều kiện | Diện tích trả về | Ý nghĩa |
|:---------:|:----------------:|:-------:|
| Cả `a, b < x` | `a × b` | x > b → vạch nằm **sau** cả a lẫn b |
| Đúng một `≥ x` | `a × (b+1)` hoặc `(a+1) × b` | x nằm **giữa** a và b |
| Cả `a, b ≥ x` | `(a+1) × (b+1)` | x ≤ a → vạch nằm **trước** cả a lẫn b |

> 🎯 **Nhận xét:** 3 trường hợp → mỗi query cho ~1.58 bit thông tin → `3^7 = 2187 > 998` → 7 query đủ!

#### 2.3. Ý tưởng — Chia 3 phần

> 👨‍🏫 **Giảng viên:** "Nguyên cái khúc mọi người có, chia thành 3 khúc. Khúc số 1, khúc số 2, và khúc số 3. Cái vạch X nó có thể nằm trong khúc 1, hoặc khúc 2, hoặc khúc 3. Mỗi lần hỏi loại được 2/3."

```
lo = 2, hi = 999

while lo < hi:
    u = lo + (hi - lo) / 3
    v = hi - (hi - lo) / 3
    
    Đặt a = u, b = v
    Hỏi: ? a b → nhận diện tích S

    Nếu S == (a+1) × (b+1):       // cả hai bị ảnh hưởng
        → x ≤ a → gán ans = a, hi = u - 1
    
    Nếu S == a × b:                // cả hai KHÔNG bị ảnh hưởng
        → x > b → gán lo = v + 1
    
    Nếu S == a × (b+1):           // chỉ b bị ảnh hưởng
        → a < x ≤ b → gán ans = b, lo = u + 1, hi = v - 1
```

> 💡 **Tại sao gán `ans = a` khi S = (a+1)(b+1)?** Vì cả `a` và `b` đều bị cộng 1, nghĩa là `x ≤ a`. Ta ghi nhận tạm `ans = a` (vạch có thể là a hoặc nhỏ hơn) rồi tiếp tục thu hẹp.

> 💡 **Tại sao gán `ans = b` khi S = a(b+1)?** Vì chỉ `b` bị cộng 1, nghĩa là `a < x ≤ b`. Ta ghi nhận `ans = b` rồi thu hẹp miền tìm vào đoạn `[u+1, v-1]`.

#### 2.4. Quá trình thu hẹp

```
Ban đầu: 998 phần tử (2 → 999)
Sau query 1: ≈ 333
Sau query 2: ≈ 111
Sau query 3: ≈ 37
Sau query 4: ≈ 12
Sau query 5: ≈ 4
Sau query 6: ≈ 1
```

> 👨‍🏫 **Giảng viên:** "Mỗi lần hỏi, đoạn thu hẹp chỉ còn 1/3. Từ 1000 → 333 → 111 → 37 → 12 → 4 → 1. Hỏi 6 câu hỏi là ra kết quả."

#### 2.5. Độ phức tạp

| Thành phần | Chi phí |
|:----------:|:-------:|
| Số query | ≤ 7 (thực tế ≤ 6 đủ) |
| Mỗi query | O(1) — so sánh tích |

> ⚠️ **Lưu ý:** Bài lập trình tương tác phải nhớ `flush()` sau mỗi query! Trong Java: `System.out.flush()`.

---

### 3. Consecutive Snakes — Chặt tam phân trên tổng trị tuyệt đối

#### 3.1. Đề bài

Có N con rắn, mỗi con dài L, hiện ở vị trí `S[i]`. Chọn địa điểm `y` để lùa rắn vào chuồng:
- Con đầu tiên bắt đầu tại `y`
- Con tiếp theo nối đuôi sau con trước (liên tiếp, không khoảng trống)
- Toàn bộ nằm trong đoạn `[A, B]`

**Hỏi:** Tổng quãng đường di chuyển nhỏ nhất là bao nhiêu?

#### 3.2. Phân tích — Thứ tự xếp rắn

> 👨‍🏫 **Giảng viên:** "Mình vẽ thì vẽ vậy thôi chứ hổng lẽ bắt mấy con rắn đi chéo chéo chéo? Mọi người đang muốn tổng quãng đường nhỏ nhất mà — thì con rắn đầu tiên nên chui vào đây, con tiếp theo chui vào đây... Mọi người xếp theo thứ tự!"

> 🎯 **Nhận xét quan trọng:** Phải **sort rắn theo vị trí** trước khi xếp. Con ở gần nhất slot đầu thì vào slot đầu, con ở gần slot sau thì vào slot sau.

Khi chọn địa điểm `y`, rắn thứ `i` (sau khi sort) cần di chuyển đến vị trí `y + i × L`.

#### 3.3. Ý tưởng — Hàm unimodal

> 👨‍🏫 **Giảng viên:** "Khi cái địa điểm y ở xa xong nó lại gần lại — quãng đường xa hơn. Khi chạy tới chỗ tối ưu thì tổng quãng đường rắn sẽ gần lại. Nhưng nếu y chạy ra đằng xa nữa thì quãng đường lại xa trở lại. Nó đi xuống xong đi lên!"

Tổng chi phí = `Σ|S[i] - (y + i × L)|`

Biến đổi: đặt `c[i] = S[i] - i × L` → chi phí = `Σ|c[i] - y|`

Đây là **tổng khoảng cách tuyệt đối** — hàm lồi → dùng **Chặt tam phân**.

```
Sort rắn theo vị trí
Tính c[i] = S[i] - i × L

Chặt tam phân y trong [A, B - N×L]:
    u = lo + (hi - lo) / 3
    v = hi - (hi - lo) / 3
    
    cost_u = Σ|c[i] - u|
    cost_v = Σ|c[i] - v|
    
    if cost_u > cost_v:
        lo = u
    else:
        hi = v
```

#### 3.4. Độ phức tạp

| Thành phần | Chi phí |
|:----------:|:-------:|
| Sort | O(N log N) |
| Ternary Search | O(60 × N) |
| **Tổng** | **O(N log N)** |

---

## Phần 2: Tham lam (Greedy)

---

### Giới thiệu kỹ thuật Tham lam

> 👨‍🏫 **Giảng viên:** "Hôm nay chúng ta học một buổi mà cũng dễ thôi. Hôm nay chúng ta nói về tham lam."

> 👨‍🏫 **Giảng viên:** "Thật ra tham lam nếu mà nói về lý thuyết thì sẽ rất là khó hiểu. Mình sẽ minh họa tham lam qua bài tập."

#### Nguyên tắc Tham lam

> 🎯 **Định nghĩa:** Kỹ thuật Tham lam dựa trên nguyên tắc: **"Cứ thấy lợi là lấy"** — tại mỗi bước, ta chọn phương án **tốt nhất hiện tại** mà không cần lo nghĩ về tương lai.

> 👨‍🏫 **Giảng viên:** "Cứ thấy lợi trước mắt là lấy. Đơn giản như vậy thôi."

#### Khi nào Tham lam đúng? Khi nào sai?

> 👨‍🏫 **Giảng viên:** "Nghe thì đơn giản, nhưng sẽ có một số bài toán mà mọi người áp dụng tham lam nó sẽ không ra được lời giải đúng. Giống như trong cuộc sống — nhiều khi phải hi sinh cái lợi trước mắt để lấy được kết quả tốt nhất."

> ⚠️ **Lưu ý quan trọng:** Tham lam **không đúng cho mọi bài toán**. Nó đúng khi lựa chọn tối ưu cục bộ cũng dẫn tới tối ưu toàn cục. Khi tham lam sai, ta cần dùng các kỹ thuật khác (quy hoạch động, quay lui...).

---

### 4. Ferris Wheel — Ghép cặp tham lam cơ bản

#### 4.1. Đề bài

Một đu quay có tải trọng là `X` và chỉ có thể chứa được **tối đa 2 người**. Có N bạn muốn chơi đu quay, bạn thứ `i` có cân nặng là `W[i]`.

**Hỏi:** Sử dụng **tối thiểu bao nhiêu đu quay** để chứa hết N bạn?

> 👨‍🏫 **Giảng viên:** "Càng cố gắng sử dụng càng ít cái đu quay càng tốt mà vẫn phải chứa được hết N bạn."

#### 4.2. Phân tích — Ai quyết định?

> 👨‍🏫 **Giảng viên:** "Gợi ý cho mọi người: quyết định ở trong đây hay không là những đứa mập chứ không phải những đứa ốm."

Ý tưởng: **sắp xếp tăng dần** theo cân nặng. Xét từ đứa mập nhất:

> 👨‍🏫 **Giảng viên:** "Đứa 10 nè — xem coi liệu nó có ghép được với đứa nào hay không. Mọi người xét đứa 10 là đứa mập nhất và nhìn nè: đứa ốm nhất là đứa 1. 1 ghép với 10 ra 11 — bị lớn hơn cả X rồi. Chứng tỏ thằng 10 nên ở riêng."

**Ví dụ minh họa:** N = 7, X = 10, cân nặng: `4 8 2 10 4 2 3`

```
Sắp xếp tăng dần: 1 2 2 3 4 8 10

Bước 1: Xét 10 (mập nhất) + 1 (ốm nhất) = 11 > 10 → 10 ở riêng
Bước 2: Xét 8 + 1 = 9 ≤ 10 → ghép 8 và 1
Bước 3: Xét 4 + 2 = 6 ≤ 10 → ghép 4 và 2
Bước 4: Xét 3 + 2 = 5 ≤ 10 → ghép 3 và 2

→ Tổng: 4 đu quay (1 riêng + 3 đôi)
```

#### 4.3. Tại sao ghép ốm nhất với mập nhất chứ không ghép lớn nhất có thể?

> 👨‍🏫 **Giảng viên:** "Có thể phản xạ của một số bạn sẽ bảo: 8 ghép với 1 cũng được, ghép với 2 cũng được, thì thôi tui cứ cho 8 ghép với lại thằng lớn nhất có thể (tức là 2). Nhưng mọi người hãy nhìn nha — nếu để dành thằng 1 thì cũng ghép với mấy thằng nhỏ hơn 8 thôi. Thật ra để dành thằng 1 cho mấy thằng kia cũng như không!"

> 🎯 **Nhận xét:** Thằng ốm nhất nếu không ghép với thằng mập nhất thì cũng chỉ ghép được với thằng **bé hơn** mập nhất → không tiết kiệm thêm gì. Cho nên **cứ mạnh dạn ghép ốm nhất với mập nhất** là tối ưu.

#### 4.4. Thuật toán — Hai con trỏ

```
Sắp xếp dãy W tăng dần

l = 1, r = N
ans = 0

while l <= r:
    if W[l] + W[r] > X:   // ghép không được
        ans++              // mập nhất ở riêng
        r--
    else:                  // ghép được
        ans++              // dùng 1 đu quay cho cả hai
        l++
        r--
```

> 💡 **Tại sao dùng hai con trỏ?** `l` luôn chỉ vào đứa ốm nhất chưa xếp, `r` chỉ vào đứa mập nhất chưa xếp. Mỗi bước hoặc ghép 2 đứa (l++, r--) hoặc mập nhất ở riêng (r--). Khi `l > r` → tất cả đã được xếp.

#### 4.5. Độ phức tạp

| Thành phần | Chi phí |
|:----------:|:-------:|
| Sort | O(N log N) |
| Hai con trỏ | O(N) |
| **Tổng** | **O(N log N)** |

---

### 5. Friend and Restaurant — Tham lam ghép nhóm đi ăn

#### 5.1. Đề bài

Cho N người bạn. Người bạn thứ `i` muốn đi ăn món có giá tiền `x[i]` nhưng trong túi chỉ có `y[i]` đồng.

Những người bạn này muốn lập thành các **nhóm** (mỗi nhóm **từ 2 người trở lên**). Một nhóm hợp lệ nếu:

> **Tổng tiền đang có ≥ Tổng tiền muốn ăn**

Cho phép một vài người **ở nhà** (không phải ai cũng phải đi).

**Hỏi:** Lập được **tối đa bao nhiêu nhóm**?

#### 5.2. Nhận xét 1 — Mỗi nhóm chỉ cần 2 người

> 👨‍🏫 **Giảng viên:** "Cái bài này kêu mọi người được phép lập nhóm có 2 người cũng được, 3 người cũng được, 4, 5, 6, 7 người cũng được. Nhưng có nhất thiết phải lập những nhóm từ 3 người trở lên hay không?"

**Trả lời: KHÔNG.** Mỗi nhóm chỉ cần đúng 2 người là đủ. Lý do:

> 👨‍🏫 **Giảng viên:** "Nếu ta có phương án tối ưu mà có nhóm 3 người, thì đuổi cái đứa nghèo nhất ở nhà đi — đuổi cái đứa mà ăn thì nhiều mà có thì ít. Nhóm 3 người vẫn biến được thành nhóm 2 người mà số nhóm không giảm."

**Ví dụ:** Nhóm 3 người:
```
Người 1: ăn 10, có 5  → d = -5 (nghèo)
Người 2: ăn 2,  có 3  → d = +1
Người 3: ăn 1,  có 5  → d = +4

Tổng ăn = 13, Tổng có = 13 → thỏa mãn

Đuổi Người 1 (nghèo nhất):
Người 2: ăn 2, có 3
Người 3: ăn 1, có 5
Tổng ăn = 3, Tổng có = 8 → vẫn thỏa mãn!
```

> 🎯 **Kết luận:** Bài toán quy về: chia N người thành các **cặp 2 người**, tối đa hóa số cặp.

#### 5.3. Nhận xét 2 — Phân định giàu nghèo

> 👨‍🏫 **Giảng viên:** "Những đứa nghèo chưa chắc là đứa mà có ít tiền nha. Có thể đứa nghèo vẫn là đứa có nhiều tiền — nhưng vấn đề là ví dụ nó đang có 100 đồng nhưng muốn ăn 200 đồng, thì bản chất đây vẫn là đứa làm lỗ nhóm đi tận 100 đồng."

Đặt `d[i] = y[i] - x[i]` cho mỗi người bạn:
- `d[i] > 0`: **Giàu** — có dư tiền, đóng góp cho nhóm
- `d[i] < 0`: **Nghèo** — thiếu tiền, nhóm phải bù
- `d[i] = 0`: Vừa đủ

**Điều kiện ghép cặp:** `d[i] + d[j] ≥ 0` (tổng tiền có ≥ tổng tiền ăn)

> 💡 **Tại sao dùng d[i]?** Thay vì so sánh 2 cặp số (x, y) cho mỗi người, ta rút gọn thành 1 số `d[i]`. Hai người ghép được khi `d[i] + d[j] ≥ 0` — đơn giản hóa bài toán.

#### 5.4. Thuật toán — Tham lam giàu bao nghèo

> 👨‍🏫 **Giảng viên:** "Đứa giàu nhất xem có ghép được với đứa nghèo nhất hay không — chỉ đơn giản như vậy thôi. Bao được thì đi ăn, bao không được thì đuổi đứa nghèo ở nhà."

```
Tính d[i] = y[i] - x[i] cho tất cả i
Sắp xếp d tăng dần

l = 1, r = N    // l = nghèo nhất, r = giàu nhất
ans = 0

while l < r:
    if d[l] + d[r] >= 0:   // ghép được
        ans++
        l++
        r--
    else:                   // nghèo quá, đuổi ở nhà
        l++
```

**Ví dụ minh họa:**

```
d sắp xếp: -100  -50  -25  10  30  90  95

l = 0, r = 6:  d[0] + d[6] = -100 + 95 = -5 < 0  → đuổi -100 ở nhà, l++
l = 1, r = 6:  d[1] + d[6] = -50 + 95 = 45 ≥ 0   → ghép! ans=1, l++, r--
l = 2, r = 5:  d[2] + d[5] = -25 + 90 = 65 ≥ 0   → ghép! ans=2, l++, r--
l = 3, r = 4:  d[3] + d[4] = 10 + 30 = 40 ≥ 0    → ghép! ans=3, l++, r--
l = 4, r = 3:  l > r → dừng

→ Kết quả: 3 nhóm
```

> 💡 **Tại sao chỉ đuổi đứa nghèo?** Nếu đứa nghèo nhất mà đứa giàu nhất còn không bao nổi, thì không ai bao nổi nó → phải ở nhà. Ngược lại, đứa giàu nhất luôn có cơ hội ghép với đứa khác (ít nghèo hơn) → không nên đuổi.

#### 5.5. Độ phức tạp

| Thành phần | Chi phí |
|:----------:|:-------:|
| Tính d[i] | O(N) |
| Sort | O(N log N) |
| Hai con trỏ | O(N) |
| **Tổng** | **O(N log N)** |

---

### 6. BWPoints (Nối điểm đen trắng) — Tham lam trên dãy sắp xếp

#### 6.1. Đề bài

> 👨‍🏫 **Giảng viên:** "Đây là bài số 4 trong đề thi học sinh giỏi quốc gia 2011 — và đây là bài dễ nhất của kỳ thi năm đó."

Cho N điểm màu đen và N điểm màu trắng trên trục số. Nối các điểm theo nguyên tắc:
- Chỉ nối **điểm đen với điểm trắng**
- Mỗi điểm chỉ được nối **1 lần**
- Các đoạn nối **không được giao nhau**

**Hỏi:** Ghép được **tối đa bao nhiêu cặp**?

#### 6.2. Phân tích — Sắp xếp rồi quét

> 👨‍🏫 **Giảng viên:** "Thật ra đề nó cho tọa độ những cái điểm đen trắng bị lộn xộn. Cho nên cái đầu tiên mọi người cần làm là sắp xếp tăng dần theo tọa độ."

> 🎯 **Nhận xét quan trọng:** Nếu sắp xếp tất cả điểm theo tọa độ, thì khi quét từ trái sang phải, hai điểm **kề nhau khác màu** có thể ghép với nhau mà **chắc chắn không giao** với bất kỳ cặp nào khác.

> 💡 **Tại sao không giao?** Vì sau khi ghép 2 điểm kề nhau, ta nhảy qua 2 vị trí → cặp tiếp theo chắc chắn nằm phía sau cặp hiện tại trên trục số → không thể giao nhau.

#### 6.3. Thuật toán

> 👨‍🏫 **Giảng viên:** "Mọi người duyệt từ trái sang phải. Trắng-trắng thì bỏ qua. Trắng-đen thì nối lại — đơn giản vậy thôi. Xong nhảy cốc 2 điểm rồi xét tiếp."

```
Sắp xếp tất cả 2N điểm tăng dần theo tọa độ
(mỗi điểm mang theo thông tin màu: đen/trắng)

ans = 0
i = 0

while i < 2N - 1:
    if color[i] ≠ color[i+1]:    // khác màu → nối
        ans++
        i += 2                    // nhảy qua 2 điểm
    else:                         // cùng màu → bỏ qua
        i += 1                    // xét điểm tiếp theo
```

**Ví dụ minh họa:**

```
Sau khi sort:  T  T  Đ  T  Đ  T  Đ  Đ  T  Đ

i=0: T-T → cùng màu → bỏ, i=1
i=1: T-Đ → khác màu → nối! ans=1, i=3
i=3: T-Đ → khác màu → nối! ans=2, i=5
i=5: T-Đ → khác màu → nối! ans=3, i=7
i=7: Đ-T → khác màu → nối! ans=4, i=9
i=9: hết → dừng

→ Kết quả: 4 cặp
```

> 💡 **Tại sao tham lam ở đây đúng?** Khi thấy 2 điểm kề nhau khác màu, nối ngay luôn. Nếu bỏ qua, hi vọng ghép sau tốt hơn thì thật ra không có lợi gì — vì ghép kề nhau đã tối ưu về mặt không giao nhau.

#### 6.4. Độ phức tạp

| Thành phần | Chi phí |
|:----------:|:-------:|
| Sort | O(N log N) |
| Duyệt | O(N) |
| **Tổng** | **O(N log N)** |

---

## Đúc kết

### Mindmap tổng hợp

```mermaid
mindmap
  root[Buoi 6 - Greedy va Sua bai]
    [Sua bai Ternary Search]
      [Martian Programmer]
        [Tim cuc dai - so sanh nguoc]
        [Ham nang suat 3 doan]
        [Lap 200 lan]
      [Ruler - Interactive]
        [3 ket qua moi query]
        [Chia 3 phan moi lan]
        [7 query du - 3^7 = 2187]
      [Consecutive Snakes]
        [Sort + bien doi c_i]
        [Tong tri tuyet doi - ham loi]
        [TS tren vi tri y]
    [Tham lam - Greedy]
      [Nguyen tac: cu thay loi la lay]
      [Khong dung cho moi bai]
      [Ferris Wheel]
        [Sort + hai con tro]
        [Map nhat ghep om nhat]
        [Khong duoc thi o rieng]
      [Friend and Restaurant]
        [d_i = y_i - x_i]
        [Giau bao ngheo]
        [Nhom 2 nguoi la du]
      [BWPoints - HSG QG 2011]
        [Sort theo toa do]
        [Ke nhau khac mau thi noi]
        [Nhay coc 2 diem]
```

### Bảng kỹ thuật

| Bài | Kỹ thuật | Trick chính | Độ phức tạp |
|:---:|:--------:|:-----------:|:-----------:|
| Martian Programmer | TS tìm max | Đảo dấu so sánh | O(200) |
| Ruler | Interactive ternary | 3 kết quả/query → chia 3 | O(7) |
| Consecutive Snakes | TS + biến đổi | c[i] = S[i] - i×L | O(N log N) |
| Ferris Wheel | Greedy + hai con trỏ | Mập + ốm | O(N log N) |
| Friend and Restaurant | Greedy + hai con trỏ | d[i] = y[i] - x[i] | O(N log N) |
| BWPoints | Greedy + sort | Kề nhau khác màu → nối | O(N log N) |

### Mẫu tham lam (Greedy Template)

```
// Mẫu chung cho bài tham lam dạng ghép cặp
sort(a)                     // sắp xếp theo tiêu chí phù hợp
l = 0, r = n - 1            // hai con trỏ
ans = 0

while l < r:                // hoặc l <= r tùy bài
    if can_pair(a[l], a[r]):
        ans++
        l++
        r--
    else:
        // loại phần tử không ghép được
        l++   // hoặc r-- tùy bài
```

> 🎯 **Khi nào dùng Greedy?** Khi bài toán có tính chất: lựa chọn tối ưu cục bộ (mỗi bước) dẫn tới tối ưu toàn cục. Thường xuất hiện khi: sắp xếp + ghép cặp, chọn theo thứ tự ưu tiên, hoặc bài có cấu trúc matroid.

---

## Lời khuyên từ giảng viên

> 👨‍🏫 "Kỹ thuật tham lam dựa trên nguyên tắc: cứ thấy lợi là lấy. Nghe thì đơn giản nhưng sẽ có một số bài toán mà áp dụng tham lam nó sẽ không ra được lời giải đúng."

> 👨‍🏫 "Giống như trong cuộc sống — nhiều khi phải hi sinh cái lợi trước mắt để lấy được kết quả tốt nhất."

> 👨‍🏫 "Tham lam nó đúng cho bài đu quay này bởi vì cứ đơn giản thấy lợi ghép thì ghép. Nhưng có một số bài toán mọi người tham lam sẽ ra kết quả trật lốc. Lúc đó phải sử dụng những ý tưởng gì đó khác."

> 👨‍🏫 "BWPoints — bài số 4 trong đề thi học sinh giỏi quốc gia 2011 — đây là bài dễ nhất của kỳ thi năm đó."

> 👨‍🏫 "Buổi sau — buổi thứ 7 — chúng ta sẽ học về Deque và bài check-in."

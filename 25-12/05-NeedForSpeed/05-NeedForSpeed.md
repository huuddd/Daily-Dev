# Bài 05 — Need for Speed (ICPC World Finals 2017)

> **Nguồn:** ICPC World Finals 2017 — Bài dễ nhất của đề
> **Kiến thức liên quan:** Binary Search trên kết quả (số thực) · [Bài 04 — Eko](04-Eko.md) (BS số nguyên) · [Bài 03 — Binary Search](03-BinarySearch.md) (BS cơ bản)

---

## 1. Đề bài

Một đoàn xe đua gồm `N` chiếc. Xe thứ `i` chạy quãng đường `D[i]` với vận tốc `S[i]`.

Huấn luyện viên yêu cầu **toàn bộ** các xe phải thay đổi vận tốc **thêm C đơn vị** (C có thể âm, là số thực). Sau khi thay đổi, tổng thời gian của N chiếc xe phải **bằng đúng T**.

Tìm C.

```
Ví dụ:
D = [5, 10, 7]
S = [4, 8, 3]
T = ...

Tổng thời gian = D[1]/(S[1]+C) + D[2]/(S[2]+C) + D[3]/(S[3]+C)
Tìm C sao cho tổng = T
```

> Giảng viên: "Đây là bài dễ nhất của đề ICPC World Finals năm 2017. Tất nhiên bài khó nhất thì quá quá cha ông nội rồi, nhưng cũng phải có bài dễ nhất cho thí sinh."

**Lưu ý:** Đáp án C là **số thực**, sai lệch so với đáp án ban giám khảo không vượt quá 0.000001.

---

## 2. Thử sức với Brute Force

Không thể brute force vì C là số thực — không thể duyệt hết giá trị.

Tuy nhiên ta thử vài giá trị C:

```
D = [5, 10, 7], S = [4, 8, 3]

C = 0:    tổng = 5/4 + 10/8 + 7/3 = 1.25 + 1.25 + 2.33 = 4.83
C = -2.5: tổng = 5/1.5 + 10/5.5 + 7/0.5 = 3.33 + 1.82 + 14.0 = 19.15
C = 2:    tổng = 5/6 + 10/10 + 7/5 = 0.83 + 1.0 + 1.4 = 3.23
```

Nhận xét: C tăng → tổng thời gian giảm.

---

## 3. Hành trình tìm lời giải

### Bước 1 — Nhận xét: C tăng → mẫu số tăng → tổng thời gian giảm

> Giảng viên: "C tăng thì mẫu số tăng, mà mẫu số tăng thì tổng thời gian sẽ giảm. Cái số chia nó tăng lên thì cái kết quả phép chia nó sẽ bị giảm xuống."

```
Tổng thời gian = D[1]/(S[1]+C) + D[2]/(S[2]+C) + ... + D[N]/(S[N]+C)

C tăng → (S[i]+C) tăng → D[i]/(S[i]+C) giảm → TỔNG giảm
C giảm → (S[i]+C) giảm → D[i]/(S[i]+C) tăng → TỔNG tăng
```

**Tính đơn điệu!** → Binary Search trên kết quả.

```mermaid
flowchart LR
    A["C nho → mau so nho → tong TANG"] --> B["C vua → tong = T"]
    B --> C["C lon → mau so lon → tong GIAM"]
```

### Bước 2 — Xác định cận lo và hi

> Giảng viên: "Vận tốc không được phép âm! S[i] + C phải lớn hơn bằng 0. Do đó C >= -min(S[1], S[2], ..., S[N])."

**Cận dưới (lo):** `lo = -min(S)` — nếu C nhỏ hơn thì vận tốc bị âm.

**Cận trên (hi):** `hi = 2.000.000` — đề bài cho giá trị tối đa.

### Bước 3 — Điểm khác biệt: Số thực → không dùng while lo <= hi

> Giảng viên: "C là số thực chứ không phải số nguyên! Hãy nhớ cho mình cái điều đó."

> Giảng viên: "Ví dụ số C bằng 2.5. Nếu mọi người chặt số nguyên, ví dụ 2 mà kêu 'hông tui không muốn' thì mọi người lên 3 — thì nó chết. Tại vì cái khoảng mà độ dài bằng 1 như thế này là nó rất lớn."

Nếu dùng `lo = mid + 1` hoặc `hi = mid - 1` như số nguyên → nhảy quá xa → **bỏ qua đáp án!**

### Bước 4 — Giải pháp: for cố định 100 bước, lo = mid / hi = mid

> Giảng viên: "Nếu mọi người cho cái vòng while thì tụi nó sẽ chạy vô hạn. Cho nên mọi người có thể for cố định luôn, ví dụ for step chạy 100 bước."

```
lo = -min(S), hi = 2.000.000

for step: 1 → 100:
    mid = (lo + hi) / 2
    tính sumT = tổng D[i] / (S[i] + mid)

    nếu sumT > T:
        lo = mid      // cần tăng C → tổng giảm
    else:
        hi = mid      // cần giảm C → tổng tăng

đáp án = lo
```

> Giảng viên: "Sau 100 lần chặt thì lo và hi nó sẽ sát rạt lại với nhau luôn. Ban đầu lo và hi cách nhau 1 tỷ đơn vị, sau khoảng 30 lần chặt là 2 thằng gần như sát rạt với nhau rồi, huống chi là 100 lần chặt."

> Giảng viên: "Lô và hi càng ngày càng thu hẹp về thằng C. Cho tới khi tụi này sát rạt lại — sau khoảng 100 lần chặt 2 thằng này gần như là giống nhau và mọi người lấy thằng lo hay thằng hi gì đó thì cũng là đáp án bài toán thôi."

```mermaid
flowchart TD
    A["lo.......................hi"] --> B["lo..........mid..........hi"]
    B --> C["lo....mid....hi"]
    C --> D["lo.mid.hi"]
    D --> E["lo=hi → dap an!"]
    E --> F["Sau 100 lan chat: lo va hi gan nhu bang nhau"]
```

### Bước 5 — Tại sao đáp án = lo?

> Giảng viên: "Tụi lo và hi càng ngày càng sẽ tiến lại gần thằng C với nhau. Cho tới khi 2 thằng lo hi sát rạt lại với nhau luôn — mọi người lấy thằng lo hay thằng hi gì cũng là đáp án."

Sau 100 lần chặt, khoảng cách lo-hi:
```
Ban đầu: 2.000.000
Sau 30 lần: 2.000.000 / 2^30 ≈ 0.002
Sau 50 lần: 2.000.000 / 2^50 ≈ 0.000000002
Sau 100 lần: gần như = 0
```

→ lo ≈ hi ≈ C → lấy lo làm đáp án.

```mermaid
flowchart TD
    subgraph SoSanh["BS so nguyen vs BS so thuc"]
        A["So nguyen: while lo <= hi"] --> B["lo = mid + 1 / hi = mid - 1"]
        C["So thuc: for step 1→100"] --> D["lo = mid / hi = mid"]
    end
    B --> E["Nhan cong/tru 1 de buoc qua"]
    D --> F["Khong cong/tru 1 — thu hep dan"]
```

---

## 4. Minh họa tổng quan

```mermaid
flowchart TD
    A["Bai toan: Tim C sao cho tong thoi gian = T"] --> B["C tang → tong giam → don dieu"]
    B --> C["Binary Search tren C"]
    C --> D["lo = -min-S, hi = 2 trieu"]
    D --> E["for 100 buoc: mid = lo+hi / 2"]
    E --> F{"sumT > T?"}
    F -- "Co" --> G["lo = mid → tang C"]
    F -- "Khong" --> H["hi = mid → giam C"]
    G --> I["Sau 100 lan: lo = hi = dap an"]
    H --> I
```

---

## 5. Phân tích độ phức tạp

### Binary Search số thực

```
Miền tìm kiếm: [-min(S) .. 2.000.000]
Chạy for cố định 100 bước → chính xác 100 lần chặt
Mỗi bước chia đôi miền → sai số sau 100 bước:
  2 × 10^6 / 2^100 ≈ 10^{-24} → thừa đủ 10^{-9}
```

### Hàm check

```
Mỗi lần: duyệt n đoạn đường, tính tổng d[i] / (s[i] + C) → O(N)
```

### Tổng hợp

| Thành phần | Chi phí | Giải thích |
|---|---|---|
| Binary Search | O(100) | For cố định 100 bước |
| Hàm check | O(N) | Duyệt n đoạn, tính tổng thời gian |
| **Tổng** | **O(100 × N)** | ≈ 10^4, rất nhanh |

> **So với BS số nguyên:** BS số nguyên chạy O(log(maxH)) lần — phụ thuộc miền giá trị. BS số thực chạy đúng 100 lần — cố định, không phụ thuộc miền.

---

## 6. So sánh tốc độ

| Phương pháp | Chi phí | Kết quả |
|---|---|---|
| Thử từng giá trị C (không thể) | Vô hạn | ❌ Không khả thi |
| Binary Search số thực, 100 bước | O(100 × N) | ✅ AC |

> **Mấu chốt:** Với số thực, dùng **for cố định** thay cho while, và `lo = mid / hi = mid` thay cho `mid ± 1`.

---

## 7. Liên hệ

- **Bài 04 — Eko:** Cùng BS trên kết quả, nhưng Eko là **số nguyên** (while lo <= hi, mid ± 1). Need for Speed là **số thực** (for cố định, lo/hi = mid).
- **Bài 03 — Binary Search:** BS cơ bản trên dãy sắp xếp.
- **T2B2 — Books:** Giảng viên nhắc: bài Books cũng có thể giải bằng Binary Search (tệ hơn Two Pointers nhưng luyện BS).

---

## 8. Bài học rút ra

1. **BS số thực ≠ BS số nguyên:** Không dùng `mid ± 1` vì khoảng cách 1 là quá lớn cho số thực. Dùng `lo = mid` / `hi = mid`.
2. **For cố định thay while:** `for step: 1 → 100` đảm bảo thuật toán kết thúc. Sau 100 lần chặt, lo và hi sát rạt → đáp án.
3. **Cận dưới = -min(S):** Vận tốc S[i] + C không được phép âm.
4. **ICPC World Finals:** Dù là bài dễ nhất, cốt lõi vẫn là nhận ra tính đơn điệu → BS trên kết quả.

---

## 9. Code

```java
import java.util.*;
import java.io.*;

public class P05_NeedForSpeed {
    public static void main(String[] args) throws IOException {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        StringTokenizer st = new StringTokenizer(br.readLine().trim());
        int n = Integer.parseInt(st.nextToken());
        double T = Double.parseDouble(st.nextToken());

        double[] d = new double[n];
        double[] s = new double[n];
        double minS = Double.MAX_VALUE;

        for (int i = 0; i < n; i++) {
            st = new StringTokenizer(br.readLine().trim());
            d[i] = Double.parseDouble(st.nextToken());
            s[i] = Double.parseDouble(st.nextToken());
            minS = Math.min(minS, s[i]);
        }

        // Binary Search trên C (số thực)
        // lo = -min(S), hi = 2.000.000
        double lo = -minS;
        double hi = 2_000_000;

        // For cố định 100 bước (không dùng while — tránh vô hạn)
        for (int step = 0; step < 100; step++) {
            double mid = (lo + hi) / 2;

            // Tính tổng thời gian với C = mid
            double sumT = 0;
            for (int i = 0; i < n; i++) {
                sumT += d[i] / (s[i] + mid);
            }

            if (sumT > T) {
                lo = mid;   // tổng lớn quá → tăng C → mẫu tăng → tổng giảm
            } else {
                hi = mid;   // tổng nhỏ quá → giảm C → mẫu giảm → tổng tăng
            }
        }

        // Sau 100 lần chặt, lo ≈ hi ≈ đáp án
        System.out.printf("%.9f%n", lo);
    }
}
```

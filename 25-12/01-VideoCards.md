# Bài 01 — Video Cards (Codeforces 731F)

> **Nguồn:** Codeforces — Bài về nhà sửa Buổi 3 T2
> **Kiến thức liên quan:** Duyệt bội · Đếm phân phối · Prefix Sum · [T2B3 — Sàng nguyên tố](../../3-SangNguyenTo/ly-thuyet.md)

---

## 1. Đề bài

Cho dãy `a` gồm `N` số nguyên dương (`a[i] >= 2`). Ta chọn `a[i]` làm **"mốc"**, với mỗi số `a[j]` trong dãy, biến đổi `a[j]` thành số `x` **gần nhất** sao cho `x <= a[j]` và `x` chia hết cho `a[i]`.

**Hỏi:** Chọn mốc như nào để **tổng các số sau khi biến đổi là lớn nhất**?

**Ràng buộc:** `1 <= N, a[i] <= 200.000`

```
Ví dụ:
a = [2, 8, 4, 3, 3, 6, 2, 9, 7, 5]

Chọn mốc = 2: a → [2, 8, 4, 2, 2, 6, 2, 8, 6, 4]   tổng = 44
Chọn mốc = 3: a → [0, 6, 3, 3, 3, 6, 0, 9, 6, 3]   tổng = 39
```

---

## 2. Thử sức với Brute Force

Với mỗi `a[i]` làm mốc, duyệt toàn bộ dãy biến đổi rồi lấy tổng:

```
for i: 1 → n:        // chọn a[i] làm mốc
    for j: 1 → n:    // biến đổi a[j]
        biến đổi a[j] thành bội lớn nhất của a[i] mà ≤ a[j]
    lấy tổng
```

**Trace với a = [2, 8, 4, 3, 3, 6, 2, 9, 7, 5], chọn mốc x = 3:**

```
  a[1] = 2: bội lớn nhất của 3 mà ≤ 2 → 0  (không có bội nào)
  a[2] = 8: bội lớn nhất của 3 mà ≤ 8 → 6  (2×3)
  a[3] = 4: bội lớn nhất của 3 mà ≤ 4 → 3  (1×3)
  a[4] = 3: bội lớn nhất của 3 mà ≤ 3 → 3  (1×3)
  a[5] = 3: → 3
  a[6] = 6: bội lớn nhất của 3 mà ≤ 6 → 6  (2×3)
  a[7] = 2: → 0
  a[8] = 9: bội lớn nhất của 3 mà ≤ 9 → 9  (3×3)
  a[9] = 7: bội lớn nhất của 3 mà ≤ 7 → 6  (2×3)
  a[10] = 5: bội lớn nhất của 3 mà ≤ 5 → 3  (1×3)
  Tổng = 0 + 6 + 3 + 3 + 3 + 6 + 0 + 9 + 6 + 3 = 39
```

**Chi phí:** O(N²) ≈ 4 × 10^10 → **TLE!**

---

## 3. Hành trình tìm lời giải

### Bước 1 — Nhận ra: Những số biến thành cùng một bội tạo thành đoạn liên tục

> Giảng viên: "Khi ta có một số x làm mốc, những số mà biến đổi thành k * x thì sẽ là những số nằm trong đoạn [k * x ... (k + 1) * x - 1] — tức là chúng tụ tập lại thành một đoạn liên tục."

Với mốc `x = 5`:
- Số từ `[5..9]` → biến đổi thành 5
- Số từ `[10..14]` → biến đổi thành 10
- Số từ `[15..19]` → biến đổi thành 15

→ Thay vì duyệt từng số, ta **duyệt bội** và **đếm số lượng** trong mỗi đoạn!

### Bước 2 — Bài toán đếm phân phối: Xây dựng bảng count

> Giảng viên: "Mục đích của cái bảng count này là để đếm số lượng thằng trong đoạn [L..R] — nó giống như nguyên tắc của thằng prefix sum vậy."

**Giai đoạn 1:** `count[x]` = số lượng số bằng `x`

```
for i: 1 → n: count[a[i]]++

Với a = [2, 8, 4, 3, 3, 6, 2, 9, 7, 5]:
count[2]=2, count[3]=2, count[4]=1, count[5]=1
count[6]=1, count[7]=1, count[8]=1, count[9]=1
```

**Giai đoạn 2:** Đổi vai trò — `count[x]` = số lượng số ≤ x (prefix sum)

```
for x: 1 → 200000: count[x] = count[x] + count[x-1]

c[1] = 0,  c[2] = 2,  c[3] = 4,  c[4] = 5,  c[5] = 6
c[6] = 7,  c[7] = 8,  c[8] = 9,  c[9] = 10
```

**Giai đoạn 3:** Đếm O(1) — `num = count[R] - count[L-1]`

```mermaid
flowchart LR
    A["count[x] = so luong so bang x"] --> B["Prefix sum: count[x] += count[x-1]"]
    B --> C["num trong [L..R] = count[R] - count[L-1]"]
    C --> D["Dem O-1 cho moi doan"]
```

### Bước 3 — Ghép lại: Duyệt bội + Đếm

Với mỗi mốc `x`, duyệt bội `j = x, 2x, 3x, ...`:
- Đoạn `[j .. min(j+x-1, 200000)]`
- Đếm `num` = số lượng số trong đoạn → `count[R] - count[L-1]`
- `sum += num × j` (tất cả `num` số đều biến thành `j`)

### Bước 4 — Tối ưu visited: Tránh duyệt bội trùng

> Giảng viên: "Kỹ thuật duyệt bội chỉ thật sự chạy nhanh nếu như những giá trị x sẽ là khác nhau. Nếu gặp 2 rồi lại gặp 2 rồi lại duyệt bội nữa thì chi phí nó cao."

Thêm `visited[x]`: nếu đã duyệt bội cho x rồi → bỏ qua.

### Bước 5 — Trace chi tiết x = 3

```
a = [2, 8, 4, 3, 3, 6, 2, 9, 7, 5]
Bảng count (prefix sum): c[1]=0, c[2]=2, c[3]=4, c[4]=5, c[5]=6, c[6]=7, c[7]=8, c[8]=9, c[9]=10

Chọn x = 3, duyệt bội:

j = 3:  L=3, R=min(5, 200000)=5
        num = c[5] - c[2] = 6 - 2 = 4 số  (gồm: 3, 3, 4, 5)
        sum += 4 × 3 = 12

j = 6:  L=6, R=min(8, 200000)=8
        num = c[8] - c[5] = 9 - 6 = 3 số  (gồm: 6, 7, 8)
        sum += 3 × 6 = 18

j = 9:  L=9, R=min(11, 200000)=11
        num = c[9] - c[8] = 10 - 9 = 1 số  (gồm: 9)
        sum += 1 × 9 = 9

Tổng sum = 12 + 18 + 9 = 39
```

```mermaid
flowchart LR
    subgraph TrucSo["Truc so voi x = 3"]
        A["[3..5]: 4 so → 4x3=12"] --> B["[6..8]: 3 so → 3x6=18"]
        B --> C["[9..11]: 1 so → 1x9=9"]
    end
    C --> D["Tong = 12+18+9 = 39"]
```

---

## 4. Minh họa tổng quan

```mermaid
flowchart TD
    A["Bai toan: chon moc x, toi da tong"] --> B{"Brute Force: O-N^2?"}
    B -- "4 x 10^10 → TLE" --> C["Nhan xet: so bien thanh k*x nam trong doan lien tuc"]
    C --> D["Xay dung bang count - prefix sum"]
    D --> E["Duyet boi x, dem nhanh num trong moi doan"]
    E --> F["sum += num x j"]
    F --> G["Them visited tranh trung lap"]
    G --> H["O-N ln N ~ 2.4 x 10^6 → AC"]
```

```mermaid
flowchart TD
    subgraph Combo["3 ky thuat ket hop"]
        A1["Dem phan phoi: count[x] = so luong so bang x"]
        A2["Prefix Sum: count[x] += count[x-1]"]
        A3["Duyet boi: for j = x, 2x, 3x..."]
        A1 --> A2
        A2 --> A4["Dem nhanh O-1: count[R] - count[L-1]"]
        A3 --> A4
    end
```

---

## 5. Phân tích độ phức tạp

### Giai đoạn 1: Xây bảng count

```
Duyệt dãy a: O(N)
```

### Giai đoạn 2: Prefix sum

```
Duyệt count[1..maxV]: O(maxV)
```

### Giai đoạn 3: Duyệt bội cho mỗi giá trị x

```
Với mỗi x, số bội = maxV / x
Tổng tất cả x: maxV/1 + maxV/2 + maxV/3 + ... + maxV/maxV
             = maxV × (1 + 1/2 + 1/3 + ... + 1/maxV)
             = maxV × ln(maxV)      ← chuỗi điều hòa!

Với maxV = 200.000:
  200.000 × ln(200.000) ≈ 200.000 × 12.2 ≈ 2.4 × 10^6
```

> Giảng viên: "Cái này chính là tổng chuỗi điều hòa — giống hệt phân tích sàng Eratosthenes ở buổi trước."

### Tổng hợp

| Thành phần | Chi phí | Giải thích |
|---|---|---|
| Xây bảng count | O(N) | Đếm tần suất |
| Prefix sum | O(maxV) | Chuyển thành đếm tích lũy |
| Duyệt bội | O(maxV × ln(maxV)) | Chuỗi điều hòa |
| Đếm trong đoạn | O(1) mỗi lần | count[R] - count[L-1] |
| **Tổng** | **O(N + maxV × ln(maxV))** | ≈ 2.4 × 10^6 |

---

## 6. So sánh tốc độ

| Phương pháp | Chi phí | Kết quả |
|---|---|---|
| Brute Force: thử mốc, duyệt n số | O(N²) ≈ 4 × 10^10 | ❌ TLE |
| Duyệt bội + Đếm phân phối + Prefix Sum | O(N + maxV × ln(maxV)) ≈ 2.4 × 10^6 | ✅ AC |

> **Nhanh hơn hàng nghìn lần!** Combo "duyệt bội + prefix sum trên bảng count" giải quyết gọn gàng.

---

## 7. Liên hệ

- **T2B3 — Counting Divisors:** Cùng pattern duyệt bội `for j = i, 2i, 3i, ...`
- **T2B3 — Sàng Eratosthenes:** Mô típ chuẩn bị bảng trước, truy vấn O(1) sau
- **Prefix Sum (T1):** Đếm phần tử trong đoạn `[L..R]` nhanh O(1)
- **Bài 02 — Maximum Value:** Cùng buổi, cùng duyệt bội nhưng thay vì đếm thì tìm số lớn nhất

---

## 8. Bài học rút ra

1. **Combo "Duyệt bội + Đếm phân phối + Prefix Sum"** là pattern rất mạnh: gom theo nhóm bội, đếm nhanh O(1) bằng prefix sum.
2. **Luôn thêm `visited[]`** khi duyệt bội theo giá trị trong dãy — tránh duyệt bội trùng lặp, đảm bảo O(N ln N).
3. **"Đổi vai trò" count:** từ "số lượng bằng x" sang "số lượng ≤ x" chỉ bằng 1 vòng for — nguyên tắc giống prefix sum.

---

## 9. Code

```java
import java.util.*;
import java.io.*;

public class P01_VideoCards {
    public static void main(String[] args) throws IOException {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        int n = Integer.parseInt(br.readLine().trim());
        StringTokenizer st = new StringTokenizer(br.readLine().trim());

        int MAX = 200001;
        long[] count = new long[MAX];
        boolean[] visited = new boolean[MAX];

        for (int i = 0; i < n; i++) {
            int x = Integer.parseInt(st.nextToken());
            count[x]++;
            visited[x] = true;
        }

        // Prefix sum: count[x] = số lượng số <= x
        for (int x = 1; x < MAX; x++) {
            count[x] += count[x - 1];
        }

        long ans = 0;
        for (int x = 1; x < MAX; x++) {
            if (!visited[x]) continue;
            long sum = 0;
            for (int j = x; j < MAX; j += x) {
                int L = j;
                int R = Math.min(j + x - 1, MAX - 1);
                long num = count[R] - count[L - 1];
                sum += num * j;
            }
            ans = Math.max(ans, sum);
        }

        System.out.println(ans);
    }
}
```

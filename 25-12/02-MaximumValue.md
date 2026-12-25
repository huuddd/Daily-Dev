# Bài 02 — Maximum Value (Codeforces 484B)

> **Nguồn:** Codeforces — Bài về nhà sửa Buổi 3 T2 (bài kinh điển, từng xuất hiện trong phỏng vấn)
> **Kiến thức liên quan:** Duyệt bội · Mảng nearest · [Bài 01 — Video Cards](01-VideoCards.md) (cùng pattern duyệt bội)

---

## 1. Đề bài

Cho dãy số `a` gồm `N` số nguyên dương. Xét tất cả các cặp `a[i] >= a[j]`, hãy cho biết `a[i] mod a[j]` **lớn nhất** là bao nhiêu?

**Ràng buộc:** `1 <= N <= 200.000`, `1 <= a[i] <= 1.000.000`

```
Ví dụ:
a = [5, 2, 8, 4, 6]

5 mod 2 = 1
8 mod 5 = 3
8 mod 4 = 0
6 mod 5 = 1
...
→ Đáp án = 3 (8 mod 5)
```

> Giảng viên: "Bài này là một cái bài khá là kinh điển nha mọi người nha, và hình như mình nhớ là đã từng xuất hiện trong phỏng vấn rồi. Cái vụ duyệt bội này cũng có xuất hiện trong phỏng vấn nha."

---

## 2. Thử sức với Brute Force

Duyệt tất cả cặp `(i, j)` với `a[i] >= a[j]`, tính `a[i] mod a[j]`:

```
for i: 1 → n:
    for j: 1 → n:
        nếu a[i] >= a[j]:
            ans = max(ans, a[i] mod a[j])
```

**Trace với a = [5, 2, 8, 4, 6]:**

```
  5 mod 2 = 1       8 mod 2 = 0       6 mod 2 = 0
  5 mod 4 = 1       8 mod 5 = 3       6 mod 4 = 2
  8 mod 4 = 0       8 mod 6 = 2       6 mod 5 = 1
  ...               ...               ...

  ans = max(1, 0, 0, 1, 3, 0, 2, 2, 1, ...) = 3
```

**Chi phí:** O(N²) ≈ 4 × 10^10 → **TLE!**

---

## 3. Hành trình tìm lời giải

### Bước 1 — Nhận xét cốt lõi: Phép mod thực chất là phép trừ

> Giảng viên: "Bài toán kêu a[i] mod gì đó nhưng thật ra lời giải lại **không liên quan gì tới phép mod**."

```
x mod y = x - k*y
         (tìm bội k*y lớn nhất có thể sao cho k*y <= x)
```

**Ví dụ:** `23 mod 6`

```
Tìm bội lớn nhất của 6 mà ≤ 23:
  3 × 6 = 18 ← bội lớn nhất

23 mod 6 = 23 - 18 = 5
```

> Giảng viên: "Đưa 23 về bội lớn nhất của 6 là 18, cái phần dư có phải là ta lấy 23 trừ cho cái bội này."

**Vậy bài toán trở thành:** Với mỗi y (có trong dãy), tìm x (có trong dãy) nằm trong đoạn `[k*y .. (k+1)*y - 1]` sao cho `x - k*y` lớn nhất → chọn **x lớn nhất** trong đoạn.

### Bước 2 — Duyệt bội, mỗi đoạn chỉ cần số lớn nhất

> Giảng viên: "Chúng ta chỉ quan tâm số lớn nhất trong đoạn này thôi — tại vì cùng trừ cho cận dưới thì số lớn nhất cho số dư lớn nhất."

Với mốc `x = 6`:

```
Đoạn [6..11]:  tìm số lớn nhất → giả sử 8  → dư = 8 - 6 = 2
Đoạn [12..17]: tìm số lớn nhất → giả sử 16 → dư = 16 - 12 = 4
Đoạn [18..23]: tìm số lớn nhất → giả sử 23 → dư = 23 - 18 = 5
```

```mermaid
flowchart LR
    subgraph TrucSo["Truc so voi x = 6"]
        A["[6..11]: max = 8 → du 2"] --> B["[12..17]: max = 16 → du 4"]
        B --> C["[18..23]: max = 23 → du 5"]
    end
    C --> D["ans = max-2, 4, 5 = 5"]
```

### Bước 3 — Xây dựng mảng nearest: "Cho tôi biết thằng lớn nhất ≤ x"

> Giảng viên: "Gọi nearest[x] là giá trị y lớn nhất mà y ≤ x và y có trong dãy a. Nếu y không có thì nearest[x] = -1."

**Cách xây dựng:** Quét từ trái sang phải, giữ biến `last` = giá trị gần nhất đã thấy.

```
đặt last = -1
for x: 1 → 1.000.000:
    nếu visited[x] == true: last = x
    nearest[x] = last
```

**Trace chi tiết:**

Giả sử dãy a chứa: {3, 5, 9}

```
x = 1: visited[1]=F, last=-1  → nearest[1] = -1
x = 2: visited[2]=F, last=-1  → nearest[2] = -1
x = 3: visited[3]=T, last=3   → nearest[3] = 3
x = 4: visited[4]=F, last=3   → nearest[4] = 3
x = 5: visited[5]=T, last=5   → nearest[5] = 5
x = 6: visited[6]=F, last=5   → nearest[6] = 5
x = 7: visited[7]=F, last=5   → nearest[7] = 5
x = 8: visited[8]=F, last=5   → nearest[8] = 5
x = 9: visited[9]=T, last=9   → nearest[9] = 9
x = 10: visited[10]=F, last=9 → nearest[10] = 9
x = 11: visited[11]=F, last=9 → nearest[11] = 9
```

> Giảng viên: "nearest[4] bằng 3 — tức là thằng 3 là thằng gần nhất bé hơn bằng 4 mà nó có tồn tại."

```mermaid
flowchart LR
    A["Duyet x: 1 → 1 trieu"] --> B{"visited[x] = true?"}
    B -- "Co" --> C["last = x"]
    B -- "Khong" --> D["Giu last"]
    C --> E["nearest[x] = last"]
    D --> E
    E --> F["Ket qua: nearest[x] = gia tri lon nhat co mat <= x"]
```

### Bước 4 — Điều kiện quan trọng: y phải >= L

> Giảng viên: "Mọi người mà lập tức gán answer vào maximum như thế này là **chết** nha!"

Ví dụ: `nearest[11] = 5`, nhưng đoạn đang xét là `[6..11]`. Thằng 5 bị **nhỏ hơn** cận dưới 6 → có nghĩa là **từ 6 tới 11 không có số nào** xuất hiện trong dãy a.

> Giảng viên: "y khác -1 và y lớn bằng L có nghĩa là: có tồn tại một thằng lớn nhất bé hơn hoặc bằng R, và thằng đó phải nằm trong đoạn [L..R]."

### Bước 5 — Ghép lại hoàn chỉnh

```
// Bước 1: Đánh dấu visited
for i: 1 → n: visited[a[i]] = true

// Bước 2: Xây dựng nearest
last = -1
for x: 1 → 1.000.000:
    nếu visited[x]: last = x
    nearest[x] = last

// Bước 3: Duyệt bội, tìm số dư lớn nhất
for x: 1 → 1.000.000:
    nếu visited[x]:
        for j: x → 1.000.000, j += x:
            L = j, R = min(j + x - 1, 1.000.000)
            y = nearest[R]
            nếu y != -1 và y >= L:
                ans = max(ans, y - j)
```

---

## 4. Minh họa tổng quan

```mermaid
flowchart TD
    A["Bai toan: a[i] mod a[j] lon nhat"] --> B["Nhan xet: x mod y = x - k*y"]
    B --> C["Duyet boi y, moi doan tim so lon nhat"]
    C --> D["Xay dung nearest[x] bang 1 vong for"]
    D --> E["y = nearest[R]"]
    E --> F{"y != -1 va y >= L?"}
    F -- "Co" --> G["ans = max-ans, y - j"]
    F -- "Khong" --> H["Bo qua doan nay"]
```

```mermaid
flowchart TD
    subgraph Pattern["Pattern: Duyet boi + nearest"]
        A1["Duyet boi: chia truc so thanh doan"]
        A2["nearest: tim gia tri lon nhat <= x co mat trong day"]
        A1 --> A3["Moi doan: y = nearest[R], du = y - L"]
        A2 --> A3
    end
```

---

## 5. Phân tích độ phức tạp

### Xây bảng visited

```
Duyệt dãy a: O(N)
```

### Xây mảng nearest

```
Duyệt từ 1 → maxV: O(maxV)
```

### Duyệt bội

```
Giống bài 01 — chuỗi điều hòa:
  maxV/1 + maxV/2 + ... + maxV/maxV = maxV × ln(maxV)

Với maxV = 1.000.000:
  10^6 × ln(10^6) ≈ 10^6 × 13.8 ≈ 1.4 × 10^7
```

### Tổng hợp

| Thành phần | Chi phí | Giải thích |
|---|---|---|
| Xây visited | O(N) | Đánh dấu giá trị có mặt |
| Xây nearest | O(maxV) | 1 vòng for giữ biến last |
| Duyệt bội | O(maxV × ln(maxV)) | Chuỗi điều hòa |
| Truy vấn nearest | O(1) mỗi lần | Truy cập mảng |
| **Tổng** | **O(N + maxV × ln(maxV))** | ≈ 1.4 × 10^7 |

---

## 6. So sánh tốc độ

| Phương pháp | Chi phí | Kết quả |
|---|---|---|
| Brute Force: duyệt mọi cặp | O(N²) ≈ 4 × 10^10 | ❌ TLE |
| Duyệt bội + nearest | O(maxV × ln(maxV)) ≈ 1.4 × 10^7 | ✅ AC |

> **Mấu chốt:** "Bài toán kêu mod nhưng thật ra lời giải không liên quan gì tới phép mod" — biến mod thành phép trừ, rồi duyệt bội tìm max.

---

## 7. Liên hệ

- **Bài 01 — Video Cards:** Cùng buổi, cùng duyệt bội. Video Cards **đếm** số lượng, Maximum Value **tìm max** trong mỗi đoạn.
- **T2B3 — Counting Divisors:** Cùng pattern duyệt bội `for j = i, 2i, 3i, ...`.
- **Prefix Sum (T1):** Mảng nearest cũng có tính chất tương tự prefix — xây dựng bảng trước, truy vấn O(1) sau.

---

## 8. Bài học rút ra

1. **"Mod thực chất là trừ"**: `x mod y = x - k*y`. Nhận xét này biến bài toán phức tạp thành duyệt bội + tìm max đơn giản.
2. **Mảng nearest:** Quét 1 vòng for giữ biến `last` → xây dựng bảng "giá trị lớn nhất ≤ x có trong dãy" trong O(maxV). Kỹ thuật rất hay.
3. **Điều kiện y >= L:** Phải kiểm tra cẩn thận — nearest[R] có thể trả về giá trị nằm ngoài đoạn [L..R].
4. **Bài phỏng vấn:** Duyệt bội + nearest đã từng xuất hiện trong phỏng vấn thực tế.

---

## 9. Code

```java
import java.util.*;
import java.io.*;

public class P02_MaximumValue {
    public static void main(String[] args) throws IOException {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        int n = Integer.parseInt(br.readLine().trim());
        StringTokenizer st = new StringTokenizer(br.readLine().trim());

        int MAX = 1_000_001;
        boolean[] visited = new boolean[MAX];

        for (int i = 0; i < n; i++) {
            int x = Integer.parseInt(st.nextToken());
            visited[x] = true;
        }

        // Xây dựng nearest[x] = giá trị lớn nhất <= x có trong dãy a
        int[] nearest = new int[MAX];
        int last = -1;
        for (int x = 1; x < MAX; x++) {
            if (visited[x]) last = x;
            nearest[x] = last;
        }

        // Duyệt bội, tìm số dư lớn nhất
        int ans = 0;
        for (int x = 1; x < MAX; x++) {
            if (!visited[x]) continue;
            for (int j = x + x; j < MAX; j += x) {
                // Đoạn [j .. min(j + x - 1, MAX-1)]
                int R = Math.min(j + x - 1, MAX - 1);
                int y = nearest[R];
                if (y != -1 && y >= j) {
                    ans = Math.max(ans, y - j);
                }
            }
        }

        System.out.println(ans);
    }
}
```

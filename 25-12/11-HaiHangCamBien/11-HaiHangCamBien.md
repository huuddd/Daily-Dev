# Bài 11 — Hai hàng cảm biến

> **Nguồn:** Bài tập trên lớp
> **Kiến thức liên quan:** Binary Search trên kết quả · Two Pointers · Greedy matching · [Bài 08 — MOVE12](08-MOVE12.md)

---

## 1. Đề bài

Hai hàng cảm biến trên trục số:
- Hàng 1: `n` cảm biến tại `a[1] <= a[2] <= ... <= a[n]`
- Hàng 2: `m` cảm biến tại `b[1] <= b[2] <= ... <= b[m]` (`m >= n`)

Chọn `n` cảm biến từ hàng 2 (giữ thứ tự tăng), ghép cảm biến `i` hàng 1 với cảm biến `j[i]` hàng 2.

**Tối thiểu hóa** khoảng cách lớn nhất: `max|a[i] - b[j[i]]|`.

**Ràng buộc:** `1 <= n <= m <= 200.000`, `-10^9 <= giá trị <= 10^9`.

```
Ví dụ:
a = [1, 5, 8]
b = [0, 2, 4, 7, 10]

Ghép: 1↔2, 5↔4, 8↔7 → khoảng cách max = max(1, 1, 1) = 1
```

---

## 2. Thử sức với Brute Force

Thử tất cả cách chọn n phần tử từ m phần tử → C(m, n) cách → quá lớn.

---

## 3. Hành trình tìm lời giải

### Bước 1 — Nhận xét: D lớn → dễ ghép, D nhỏ → khó ghép

> Giảng viên: "Lại thấy dấu hiệu quen thuộc — tìm giá trị nhỏ nhất thỏa mãn. Kiểm tra tính đơn điệu xem."

```
D = ∞: mọi cảm biến đều ghép được → luôn khả thi
D = 0: chỉ ghép a[i] = b[j] → chưa chắc đủ
```

```mermaid
flowchart LR
    A["D nho → kho ghep"] --> B["D tang → de ghep hon"]
    B --> C["D du lon → luon ghep dc"]
    C --> D["Tinh don dieu → BS!"]
```

**Tính đơn điệu!** → Binary Search trên D (khoảng cách tối đa).

### Bước 2 — Hàm kiểm tra: Với D cho trước, ghép được không?

> Giảng viên: "Bây giờ giả sử D cho trước — làm sao check? Với mỗi a[i], cảm biến b[j] ghép được nếu nằm trong đoạn [a[i]-D, a[i]+D]. Cả hai dãy đều sắp xếp rồi → dùng two pointers!"

Với mỗi `a[i]`, cảm biến `b[j]` ghép được nếu `|a[i] - b[j]| <= D`, tức `a[i] - D <= b[j] <= a[i] + D`.

**Greedy bằng Two Pointers:**
- Duyệt `a[i]` từ trái sang phải
- Con trỏ `j` trên hàng b cũng đi từ trái sang phải
- Bỏ qua `b[j] < a[i] - D` (quá xa bên trái)
- Nếu `b[j] <= a[i] + D` → ghép được, tăng j
- Nếu không → không khả thi

> Tại sao greedy đúng? Cả a và b đều sắp xếp. Nếu `b[j]` ghép được cho `a[i]`, thì chọn `b[j]` nhỏ nhất là tối ưu — giữ `b[j']` lớn hơn cho `a[i']` lớn hơn phía sau.

```mermaid
flowchart TD
    A["Duyet a[i] tu trai sang phai"] --> B["Bo qua b[j] < a[i] - D"]
    B --> C{"b[j] <= a[i] + D?"}
    C -- "Co" --> D["Ghep a[i] voi b[j], tang j"]
    C -- "Khong" --> E["Khong kha thi → return false"]
    D --> F["Tiep tuc a[i+1]"]
```

### Bước 3 — Trace chi tiết

```
a = [1, 5, 8], b = [0, 2, 4, 7, 10], D = 1

i=0, a[0]=1:
  j=0, b[0]=0: 0 >= 1-1=0 ✓ và 0 <= 1+1=2 ✓ → ghép! j=1

i=1, a[1]=5:
  j=1, b[1]=2: 2 >= 5-1=4? ✗ → bỏ qua, j=2
  j=2, b[2]=4: 4 >= 4 ✓ và 4 <= 6 ✓ → ghép! j=3

i=2, a[2]=8:
  j=3, b[3]=7: 7 >= 8-1=7 ✓ và 7 <= 8+1=9 ✓ → ghép! j=4

Ghép được tất cả → D=1 khả thi ✓
```

```mermaid
flowchart TD
    subgraph Trace["Trace D=1"]
        A["a[0]=1 ↔ b[0]=0: |1-0|=1<=1 OK"] --> B["a[1]=5 ↔ b[2]=4: |5-4|=1<=1 OK"]
        B --> C["a[2]=8 ↔ b[3]=7: |8-7|=1<=1 OK"]
        C --> D["Tat ca ghep dc → D=1 kha thi!"]
    end
```

---

## 4. Phân tích độ phức tạp

### Vòng ngoài: Binary Search

```
Miền tìm kiếm: [0 .. 2 × 10^9]
Số lần chặt = log₂(2 × 10^9 + 1) ≈ 31
```

### Vòng trong: Hàm kiểm tra

```
Two pointers duyệt qua a (n phần tử) và b (m phần tử):
  Mỗi con trỏ chỉ tăng, không bao giờ giảm
  Tổng bước: O(N + M) mỗi lần check
```

### Tổng hợp

```
O((N + M) × log(2 × 10^9))
= O((N + M) × 31)
≈ O(400.000 × 31) ≈ 1.2 × 10^7 thao tác
```

| Thành phần | Chi phí | Giải thích |
|---|---|---|
| Binary Search | O(log(2 × 10^9)) ≈ 31 | Chặt trên [0..2×10^9] |
| Hàm check | O(N + M) | Two pointers |
| **Tổng** | **O((N+M) × log(2×10^9))** | ≈ 1.2 × 10^7 |

---

## 5. So sánh tốc độ

| Phương pháp | Chi phí | Kết quả |
|---|---|---|
| Brute force: thử tất cả cách chọn | C(m,n) | ❌ TLE |
| BS + Two Pointers | O((N+M) log(2×10^9)) | ✅ AC |

---

## 6. Liên hệ

- **Bài 08 — MOVE12:** Cùng BS trên khoảng cách + greedy matching. MOVE12 dùng priority queue, bài này dùng two pointers (đơn giản hơn vì cả hai dãy đã sắp xếp).
- **T2B2 — Two Pointers:** Kỹ thuật hai con trỏ ứng dụng trong hàm check.

---

## 7. Bài học rút ra

1. **BS trên khoảng cách + greedy check:** Pattern kinh điển cho bài minimax.
2. **Two pointers trong hàm check:** Khi cả hai dãy đã sắp xếp, greedy bằng hai con trỏ chạy O(N+M).
3. **Greedy: chọn nhỏ nhất có thể:** Giữ phần tử lớn hơn cho các bước sau.

---

## 8. Code

```java
import java.util.*;
import java.io.*;

public class P11_HaiHangCamBien {
    public static void main(String[] args) throws IOException {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        PrintWriter pw = new PrintWriter(new BufferedOutputStream(System.out));

        int numTest = Integer.parseInt(br.readLine().trim());
        for (int testCase = 0; testCase < numTest; testCase++) {
            StringTokenizer st = new StringTokenizer(br.readLine().trim());
            int n = Integer.parseInt(st.nextToken());
            int m = Integer.parseInt(st.nextToken());

            long[] a = new long[n];
            st = new StringTokenizer(br.readLine().trim());
            for (int i = 0; i < n; i++) a[i] = Long.parseLong(st.nextToken());

            long[] b = new long[m];
            st = new StringTokenizer(br.readLine().trim());
            for (int i = 0; i < m; i++) b[i] = Long.parseLong(st.nextToken());

            // Binary Search trên D (khoảng cách max)
            long lo = 0, hi = 2_000_000_000L;
            long ans = hi;

            while (lo <= hi) {
                long mid = (lo + hi) / 2;

                // Check: với D = mid, ghép được n cặp không?
                // Two pointers greedy
                int j = 0;
                boolean ok = true;
                for (int i = 0; i < n; i++) {
                    // Bỏ qua b[j] < a[i] - mid
                    while (j < m && b[j] < a[i] - mid) {
                        j++;
                    }
                    // Kiểm tra b[j] <= a[i] + mid
                    if (j == m || b[j] > a[i] + mid) {
                        ok = false;
                        break;
                    }
                    j++; // ghép xong, chuyển sang b tiếp theo
                }

                if (ok) {
                    ans = mid;
                    hi = mid - 1;
                } else {
                    lo = mid + 1;
                }
            }

            pw.println(ans);
        }

        pw.flush();
    }
}
```

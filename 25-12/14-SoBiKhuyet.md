# Bài 14 — Số bị khuyết

> **Nguồn:** Bài tập trên lớp
> **Kiến thức liên quan:** Binary Search trên mảng · Tính chất đơn điệu · [Bài 03 — Binary Search](03-BinarySearch.md)

---

## 1. Đề bài

Cho dãy **tăng nghiêm ngặt** `a[1] < a[2] < ... < a[n]` gồm `n` số nguyên dương.

**Số bị khuyết** = số nguyên dương KHÔNG có trong dãy.

Trả lời `q` truy vấn: Với mỗi `k`, tìm **số bị khuyết thứ k** (theo thứ tự tăng).

**Ràng buộc:** `1 <= n, q <= 200.000`, `1 <= a[i], k <= 2 × 10^9`.

```
Ví dụ:
a = [2, 3, 7, 10]

Các số bị khuyết: 1, 4, 5, 6, 8, 9, 11, 12, ...

k=1 → 1
k=2 → 4
k=5 → 8
```

---

## 2. Thử sức với Brute Force

Duyệt từ 1, 2, 3, ... đếm số bị khuyết tới khi đếm đủ k → O(a[n] + k) cho mỗi truy vấn → **TLE!**

---

## 3. Hành trình tìm lời giải

### Bước 1 — Nhận xét then chốt: Đếm số bị khuyết trước vị trí i

> Giảng viên: "Bài này trick là: thay vì liệt kê từng số bị khuyết, ta đếm gián tiếp. Trước vị trí a[i], có bao nhiêu số bị khuyết? Chính là a[i] - i!"

Trong đoạn `[1 .. a[i]]`:
- Có tổng cộng `a[i]` số nguyên dương
- Có `i` số thuộc dãy a (vì dãy tăng nghiêm ngặt)
- Vậy số bị khuyết = `a[i] - i`

```
a = [2, 3, 7, 10]

a[1]-1 = 2-1 = 1 (trước 2: có 1 số bị khuyết: {1})
a[2]-2 = 3-2 = 1 (trước 3: có 1 số bị khuyết: {1})
a[3]-3 = 7-3 = 4 (trước 7: có 4 số bị khuyết: {1,4,5,6})
a[4]-4 = 10-4 = 6 (trước 10: có 6 số bị khuyết: {1,4,5,6,8,9})
```

### Bước 2 — Tính chất đơn điệu

> Giảng viên: "Dãy f(i) = a[i] - i có tính chất gì? Vì a tăng nghiêm ngặt, a[i+1] >= a[i] + 1, nên f(i+1) >= f(i). Tức f không giảm → BS được!"

Dãy `f(i) = a[i] - i` **không giảm** (vì a tăng nghiêm ngặt: `a[i+1] >= a[i] + 1` → `f(i+1) >= f(i)`).

```mermaid
flowchart LR
    A["a tang nghiem ngat"] --> B["f-i = a[i] - i"]
    B --> C["f khong giam"]
    C --> D["BS tim i dau tien f[i] >= k"]
```

### Bước 3 — Binary Search tìm vị trí

Tìm vị trí `i` **đầu tiên** sao cho `a[i] - i >= k`.

- Nếu tìm được vị trí `i`: số bị khuyết thứ k nằm **trước** `a[i]`, đáp án = `k + (i - 1)`.
  - Giải thích: Có `i - 1` số trong dãy a nằm trước các số bị khuyết, nên số bị khuyết thứ k = k + (i-1).
- Nếu không tìm được (k > a[n] - n): đáp án = `k + n` (tất cả n số đều nhỏ hơn đáp án).

### Bước 4 — Trace chi tiết

```
a = [2, 3, 7, 10], k=5

f = [1, 1, 4, 6]

BS tìm i đầu tiên f[i] >= 5:
  lo=1, hi=4

  mid=2: f[2]=1 < 5 → lo=3
  mid=3: f[3]=4 < 5 → lo=4
  mid=4: f[4]=6 >= 5 → ans=4, hi=3

  lo=4 > hi=3 → dừng
  i = 4

Đáp án = k + (i-1) = 5 + 3 = 8

Kiểm tra: Số bị khuyết = {1, 4, 5, 6, 8, 9, ...}
Phần tử thứ 5 = 8 ✓
```

```mermaid
flowchart TD
    A["Tinh f[i] = a[i] - i"] --> B["f[i] khong giam"]
    B --> C["BS tim i dau tien f[i] >= k"]
    C --> D{"Tim duoc i?"}
    D -- "Co" --> E["Dap an = k + i - 1"]
    D -- "Khong" --> F["Dap an = k + n"]
```

---

## 4. Phân tích độ phức tạp

### Đọc input

```
Đọc dãy a: O(N)
```

### Mỗi truy vấn

```
Binary Search trên mảng f[1..n]: O(log N)
```

### Tổng

```
O(N + Q × log N)

Với N = Q = 200.000:
  200.000 + 200.000 × 18 ≈ 3.8 × 10^6 thao tác
```

| Thành phần | Chi phí | Giải thích |
|---|---|---|
| Đọc input | O(N) | 1 lần |
| Mỗi truy vấn | O(log N) | BS trên mảng f |
| **Tổng** | **O(N + Q log N)** | ≈ 3.8 × 10^6 |

---

## 5. So sánh tốc độ

| Phương pháp | Chi phí | Kết quả |
|---|---|---|
| Duyệt đếm mỗi truy vấn | O(Q × (a[n] + k)) | ❌ TLE |
| BS trên mảng f[i] | O(N + Q log N) | ✅ AC |

> Nhanh hơn **hàng nghìn lần**.

---

## 6. Liên hệ

- **Bài 03 — Binary Search:** BS trên mảng đã sort — cùng pattern.
- **Nhận xét `a[i] - i`:** Kỹ thuật biến đổi mảng để tạo tính đơn điệu rồi BS — rất quan trọng.

---

## 7. Bài học rút ra

1. **Biến đổi mảng:** `f(i) = a[i] - i` tạo dãy không giảm → BS được.
2. **Đếm gián tiếp:** Thay vì liệt kê số bị khuyết → đếm bao nhiêu trước vị trí i.
3. **BS trên mảng có tính đơn điệu:** Không nhất thiết phải sort — chỉ cần đơn điệu là BS được.

---

## 8. Code

```java
import java.util.*;
import java.io.*;

public class P14_SoBiKhuyet {
    public static void main(String[] args) throws IOException {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        PrintWriter pw = new PrintWriter(new BufferedOutputStream(System.out));

        int numTest = Integer.parseInt(br.readLine().trim());
        for (int testCase = 0; testCase < numTest; testCase++) {
            StringTokenizer st = new StringTokenizer(br.readLine().trim());
            int n = Integer.parseInt(st.nextToken());
            int q = Integer.parseInt(st.nextToken());

            long[] a = new long[n + 1]; // 1-indexed
            st = new StringTokenizer(br.readLine().trim());
            for (int i = 1; i <= n; i++) {
                a[i] = Long.parseLong(st.nextToken());
            }

            StringBuilder sb = new StringBuilder();
            for (int query = 0; query < q; query++) {
                long k = Long.parseLong(br.readLine().trim());

                // BS: tìm i đầu tiên a[i] - i >= k
                int lo = 1, hi = n;
                int pos = n + 1; // mặc định: không tìm thấy

                while (lo <= hi) {
                    int mid = (lo + hi) / 2;
                    if (a[mid] - mid >= k) {
                        pos = mid;
                        hi = mid - 1;
                    } else {
                        lo = mid + 1;
                    }
                }

                // Đáp án = k + (pos - 1)
                long ans = k + (pos - 1);
                sb.append(ans).append('\n');
            }

            pw.print(sb);
        }

        pw.flush();
    }
}
```

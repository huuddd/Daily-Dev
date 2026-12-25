# Bài 15 — Tìm kiếm trên dãy không tăng

> **Nguồn:** Bài tập trên lớp
> **Kiến thức liên quan:** Binary Search biến thể · [Bài 03 — Binary Search](03-BinarySearch.md)

---

## 1. Đề bài

Cho dãy **không tăng** `a[1] >= a[2] >= ... >= a[n]`.

Trả lời `q` truy vấn: Với mỗi `x`, tìm **vị trí đầu tiên** `i` sao cho `a[i] = x`. Nếu không tồn tại, in `-1`.

**Ràng buộc:** `1 <= n, q <= 200.000`, `1 <= a[i], x <= 10^9`.

```
Ví dụ:
a = [10, 8, 8, 5, 3, 3, 1]

x=8 → vị trí 2 (đầu tiên)
x=3 → vị trí 5
x=6 → -1
```

---

## 2. Thử sức với Brute Force

Duyệt tuần tự tìm x → O(N) mỗi truy vấn → Q × N ≈ 4 × 10^10 → **TLE!**

---

## 3. Hành trình tìm lời giải

### Bước 1 — Giống BS cơ bản nhưng dãy GIẢM

> Giảng viên: "Binary Search không nhất thiết phải trên dãy tăng. Dãy giảm cũng BS được — chỉ cần đảo chiều so sánh."

Binary Search cơ bản hoạt động trên dãy **không giảm** (tăng). Dãy này **không tăng** (giảm) → **đảo ngược điều kiện**.

### Bước 2 — Quy tắc điều hướng trên dãy giảm

> Giảng viên: "Trên dãy giảm, số lớn ở bên trái, số nhỏ ở bên phải — ngược với dãy tăng!"

```
Dãy tăng: a[mid] < x → tìm bên phải (lo = mid+1)
Dãy giảm: a[mid] < x → tìm bên trái (hi = mid-1)
           a[mid] > x → tìm bên phải (lo = mid+1)
           a[mid] = x → ghi nhận, tìm bên trái (hi = mid-1)
                        (vì cần vị trí ĐẦU TIÊN)
```

```mermaid
flowchart LR
    subgraph SoSanh["Day tang vs Day giam"]
        A["Day tang: nho ← lon"] --> B["a[mid] < x → di phai"]
        C["Day giam: lon ← nho"] --> D["a[mid] < x → di trai"]
    end
```

### Bước 3 — Trace chi tiết

```
a = [10, 8, 8, 5, 3, 3, 1], tìm x=8

lo=1, hi=7

mid=4: a[4]=5 < 8 → số 8 nằm bên trái (lớn hơn)
  hi=3

mid=2: a[2]=8 = 8 ✓ → ghi nhận ans=2, tìm sớm hơn
  hi=1

mid=1: a[1]=10 > 8 → số 8 nằm bên phải (nhỏ hơn)
  lo=2

lo=2 > hi=1 → dừng
ans = 2 ✓
```

```
a = [10, 8, 8, 5, 3, 3, 1], tìm x=3

lo=1, hi=7

mid=4: a[4]=5 > 3 → lo=5
mid=6: a[6]=3 = 3 ✓ → ans=6, hi=5
mid=5: a[5]=3 = 3 ✓ → ans=5, hi=4

lo=5 > hi=4 → dừng
ans = 5 ✓
```

```mermaid
flowchart TD
    A["BS tren day giam"] --> B{"a[mid] vs x?"}
    B -- "a[mid] > x" --> C["Tim ben phai: lo=mid+1"]
    B -- "a[mid] < x" --> D["Tim ben trai: hi=mid-1"]
    B -- "a[mid] = x" --> E["Ghi nhan, tim som hon: hi=mid-1"]
```

---

## 4. Phân tích độ phức tạp

### Đọc input

```
Đọc dãy a: O(N)
```

### Mỗi truy vấn

```
Binary Search trên a[1..n]: O(log N)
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
| Mỗi truy vấn | O(log N) ≈ 18 | BS trên mảng n phần tử |
| **Tổng** | **O(N + Q log N)** | ≈ 3.8 × 10^6 |

---

## 5. So sánh tốc độ

| Phương pháp | Chi phí | Kết quả |
|---|---|---|
| Duyệt tuần tự mỗi truy vấn | O(Q × N) ≈ 4 × 10^10 | ❌ TLE |
| BS trên dãy giảm | O(N + Q log N) ≈ 10^6 | ✅ AC |

> Nhanh hơn **~10.000 lần**.

---

## 6. Liên hệ

- **Bài 03 — Binary Search (BSEARCH1):** Cùng bài BS cơ bản nhưng trên dãy TĂNG. Bài này đảo chiều.
- **Quy tắc chung:** Khi dãy giảm, **đảo** điều kiện so với dãy tăng.

---

## 7. Bài học rút ra

1. **BS trên dãy giảm:** Chỉ cần đảo chiều so sánh — không cần đảo dãy.
2. **Tìm vị trí đầu tiên:** Khi `a[mid] = x`, ghi nhận rồi tiếp tục tìm phía có thể sớm hơn.
3. **Linh hoạt:** BS hoạt động trên bất kỳ dãy đơn điệu nào — tăng hay giảm đều được, chỉ thay đổi chiều tìm.

---

## 8. Code

```java
import java.util.*;
import java.io.*;

public class P15_TimKiemDayKhongTang {
    public static void main(String[] args) throws IOException {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        PrintWriter pw = new PrintWriter(new BufferedOutputStream(System.out));

        int numTest = Integer.parseInt(br.readLine().trim());
        for (int testCase = 0; testCase < numTest; testCase++) {
            StringTokenizer st = new StringTokenizer(br.readLine().trim());
            int n = Integer.parseInt(st.nextToken());
            int q = Integer.parseInt(st.nextToken());

            int[] a = new int[n + 1]; // 1-indexed
            st = new StringTokenizer(br.readLine().trim());
            for (int i = 1; i <= n; i++) {
                a[i] = Integer.parseInt(st.nextToken());
            }

            StringBuilder sb = new StringBuilder();
            for (int query = 0; query < q; query++) {
                int x = Integer.parseInt(br.readLine().trim());

                // BS trên dãy giảm: tìm vị trí đầu tiên a[i] = x
                int lo = 1, hi = n;
                int ans = -1;

                while (lo <= hi) {
                    int mid = (lo + hi) / 2;
                    if (a[mid] == x) {
                        ans = mid;
                        hi = mid - 1; // tìm sớm hơn
                    } else if (a[mid] > x) {
                        lo = mid + 1; // dãy giảm: số nhỏ hơn ở bên phải
                    } else {
                        hi = mid - 1; // dãy giảm: số lớn hơn ở bên trái
                    }
                }

                sb.append(ans).append('\n');
            }

            pw.print(sb);
        }

        pw.flush();
    }
}
```

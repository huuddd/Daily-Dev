# Bài 09 — Vùng lân cận

> **Nguồn:** Bài tập trên lớp
> **Kiến thức liên quan:** Binary Search (lower_bound) · Đếm phần tử trong đoạn · [Bài 03 — Binary Search](03-BinarySearch.md)

---

## 1. Đề bài

Cho dãy **không giảm** `a` gồm `n` số nguyên. Có `q` truy vấn, mỗi truy vấn cho `(x, d)`.

Đếm số phần tử `a[i]` thỏa mãn `|a[i] - x| <= d`.

**Ràng buộc:** `1 <= n, q <= 200.000`, `-10^9 <= a[i], x <= 10^9`, `0 <= d <= 10^9`.

```
Ví dụ:
a = [-3, -1, -1, 5, 8]
Truy vấn (x=0, d=1): |a[i]| <= 1 → a[i] trong [-1, 1] → {-1, -1} → đáp án = 2
Truy vấn (x=7, d=2): a[i] trong [5, 9] → {5, 8} → đáp án = 2
```

---

## 2. Thử sức với Brute Force

Duyệt tất cả phần tử, kiểm tra `|a[i] - x| <= d`:

```
for mỗi truy vấn (x, d):
    count = 0
    for i: 1 → n:
        nếu |a[i] - x| <= d: count++
    in count
```

**Chi phí:** O(Q × N) ≈ 4 × 10^10 → **TLE!**

---

## 3. Hành trình tìm lời giải

### Bước 1 — Biến đổi điều kiện

> Giảng viên: "Thấy trị tuyệt đối thì mở ra — đây là phản xạ quan trọng."

```
|a[i] - x| <= d
⟺ -d <= a[i] - x <= d
⟺ x - d <= a[i] <= x + d
```

> Bài toán trở thành: Đếm số phần tử `a[i]` nằm trong đoạn `[x-d, x+d]`. Mà dãy đã sắp xếp → dùng BS tìm biên!

### Bước 2 — Dãy đã sắp xếp → Binary Search tìm biên

> Giảng viên: "Dãy đã sắp xếp sẵn rồi — chỉ cần tìm 2 biên là xong. Viết 1 hàm findFirst, gọi 2 lần."

Tìm 2 vị trí:
- `L` = vị trí đầu tiên có `a[L] >= x - d` (lower_bound của `x-d`)
- `R` = vị trí đầu tiên có `a[R] >= x + d + 1` (lower_bound của `x+d+1`)

**Đáp án = R - L** (số phần tử trong đoạn `[L, R-1]`).

> Vì các giá trị là số nguyên, `a[i] > x+d` tương đương `a[i] >= x+d+1`. Do đó chỉ cần viết **một hàm findFirst** và gọi hai lần.

```mermaid
flowchart LR
    A["Day sap xep: ... x-d ... x+d ..."] --> B["L = findFirst >= x-d"]
    A --> C["R = findFirst >= x+d+1"]
    B --> D["Dap an = R - L"]
    C --> D
```

### Bước 3 — Hàm findFirst (lower_bound)

```
findFirst(x):
    lo = 0, hi = n - 1, ans = n
    while lo <= hi:
        mid = (lo + hi) / 2
        nếu a[mid] >= x:
            ans = mid
            hi = mid - 1
        else:
            lo = mid + 1
    return ans
```

> Nếu không tìm thấy (tất cả < x), trả về `n` → đếm = 0.

### Bước 4 — Trace chi tiết

```
a = [-3, -1, -1, 5, 8]  (n=5)
Truy vấn: x=0, d=1

x-d = -1, x+d+1 = 2

findFirst(-1):
  lo=0, hi=4, mid=2, a[2]=-1 >= -1 ✓ → ans=2, hi=1
  lo=0, hi=1, mid=0, a[0]=-3 >= -1? ✗ → lo=1
  lo=1, hi=1, mid=1, a[1]=-1 >= -1 ✓ → ans=1, hi=0
  lo=1 > hi=0 → return 1

findFirst(2):
  lo=0, hi=4, mid=2, a[2]=-1 >= 2? ✗ → lo=3
  lo=3, hi=4, mid=3, a[3]=5 >= 2 ✓ → ans=3, hi=2
  lo=3 > hi=2 → return 3

Đáp án = 3 - 1 = 2 ✓ (phần tử a[1]=-1 và a[2]=-1)
```

```mermaid
flowchart TD
    subgraph Trace["Trace x=0, d=1"]
        A["x-d = -1, x+d+1 = 2"] --> B["findFirst(-1) = 1"]
        A --> C["findFirst(2) = 3"]
        B --> D["Dap an = 3 - 1 = 2"]
        C --> D
    end
```

---

## 4. Phân tích độ phức tạp

### Tiền xử lý

```
Đọc dãy: O(N)
(Dãy đã sắp xếp sẵn — không cần sort)
```

### Mỗi truy vấn

```
findFirst gọi 2 lần, mỗi lần O(log N)
→ O(2 × log N) = O(log N) mỗi truy vấn
```

### Tổng hợp

```
O(N + Q × log N)
= O(N + Q × log(N+1))
= O(200.000 + 200.000 × 18)
≈ 3.8 × 10^6 thao tác
```

| Thành phần | Chi phí | Giải thích |
|---|---|---|
| Đọc dãy | O(N) | 1 lần |
| Mỗi truy vấn | O(log N) | 2 lần BS |
| Q truy vấn | O(Q log N) | Q × O(log N) |
| **Tổng** | **O(N + Q log N)** | ≈ 3.8 × 10^6 |

---

## 5. So sánh tốc độ

| Phương pháp | Chi phí | Kết quả |
|---|---|---|
| Brute Force: duyệt mỗi truy vấn | O(Q × N) ≈ 4 × 10^10 | ❌ TLE |
| Binary Search: findFirst 2 lần | O(N + Q log N) ≈ 4 × 10^6 | ✅ AC |

> Nhanh hơn **~10.000 lần** nhờ BS.

---

## 6. Liên hệ

- **Bài 03 — Binary Search:** Cùng BS cơ bản trên dãy sắp xếp. Bài 03 tìm vị trí, bài 09 đếm số lượng.
- **Bài 10 — Điểm tách:** Cùng dùng BS trên prefix sum.
- **Lower Bound / Upper Bound:** Hàm `findFirst` chính là lower_bound trong thư viện chuẩn.

---

## 7. Bài học rút ra

1. **Biến đổi |a[i] - x| <= d → x-d <= a[i] <= x+d:** Đưa về bài đếm phần tử trong đoạn.
2. **Trick "1 hàm gọi 2 lần":** findFirst(x-d) và findFirst(x+d+1) — vì số nguyên nên `> x+d` tương đương `>= x+d+1`.
3. **ans = n khi không tìm thấy:** Nếu tất cả < x, findFirst trả về n → đếm đúng = 0.

---

## 8. Code

```java
import java.util.*;
import java.io.*;

public class P09_VungLanCan {
    static long[] a;
    static int n;

    // Tìm vị trí đầu tiên có a[i] >= x
    static int findFirst(long x) {
        int lo = 0, hi = n - 1, ans = n;
        while (lo <= hi) {
            int mid = (lo + hi) / 2;
            if (a[mid] >= x) {
                ans = mid;
                hi = mid - 1;
            } else {
                lo = mid + 1;
            }
        }
        return ans;
    }

    public static void main(String[] args) throws IOException {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        PrintWriter pw = new PrintWriter(new BufferedOutputStream(System.out));

        int numTest = Integer.parseInt(br.readLine().trim());
        for (int testCase = 0; testCase < numTest; testCase++) {
            StringTokenizer st = new StringTokenizer(br.readLine().trim());
            n = Integer.parseInt(st.nextToken());
            int q = Integer.parseInt(st.nextToken());

            a = new long[n];
            st = new StringTokenizer(br.readLine().trim());
            for (int i = 0; i < n; i++) {
                a[i] = Long.parseLong(st.nextToken());
            }

            for (int query = 0; query < q; query++) {
                st = new StringTokenizer(br.readLine().trim());
                long x = Long.parseLong(st.nextToken());
                long d = Long.parseLong(st.nextToken());

                // Đếm a[i] trong [x-d, x+d]
                int l = findFirst(x - d);
                int r = findFirst(x + d + 1);
                pw.println(r - l);
            }
        }

        pw.flush();
    }
}
```

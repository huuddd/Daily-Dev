# Bài 12 — Chuyến nhận hàng

> **Nguồn:** Bài tập trên lớp
> **Kiến thức liên quan:** Binary Search trên kết quả · Greedy · Sort · [Bài 07 — Tambourine](07-Tambourine.md)

---

## 1. Đề bài

Có `n` đơn hàng với thời điểm nhận `a[1], a[2], ..., a[n]`. Chia thành **không quá k chuyến**, mỗi chuyến nhận ít nhất 1 và không quá `c` đơn hàng.

**Chi phí 1 chuyến** = `max(thời điểm) - min(thời điểm)` trong chuyến đó.

Tìm giá trị nhỏ nhất có thể của **chi phí lớn nhất** trong các chuyến. Nếu không chia được, in `-1`.

**Ràng buộc:** `1 <= n <= 200.000`, `1 <= k, c <= n`, `0 <= a[i] <= 10^9`.

```
Ví dụ: n=5, k=2, c=3
a = [0, 3, 4, 10, 11]

Chuyến 1: [0, 3, 4] → chi phí = 4-0 = 4
Chuyến 2: [10, 11] → chi phí = 11-10 = 1
Chi phí max = 4
```

---

## 2. Thử sức với Brute Force

Thử tất cả cách chia n phần tử thành k nhóm → tổ hợp rất lớn.

**Nhận xét:** Nếu không thể chia (k × c < n), in `-1`.

---

## 3. Hành trình tìm lời giải

### Bước 1 — Sắp xếp: Giảm bài toán

> Giảng viên: "Khi cần nhóm các phần tử 'gần nhau', phản xạ đầu tiên là sort. Sau sort, các đơn hàng gần nhau nằm liền kề → chỉ cần chia đoạn liên tiếp."

Sau khi sắp xếp, các đơn hàng "gần nhau" nên ở cùng chuyến → chia thành các **đoạn liên tiếp** trên dãy đã sort.

### Bước 2 — Nhận xét: D lớn → ít chuyến, D nhỏ → nhiều chuyến

> Giảng viên: "Tìm giá trị nhỏ nhất → lại thấy dấu hiệu BS trên kết quả. Kiểm tra đơn điệu."

```
D = ∞: gom tất cả vào 1 chuyến (nếu n <= c)
D = 0: mỗi phần tử 1 chuyến → cần n chuyến
```

```mermaid
flowchart LR
    A["D nho → nhieu chuyen"] --> B["D tang → it chuyen hon"]
    B --> C["D du lon → 1 chuyen"]
    C --> D["Tinh don dieu → BS!"]
```

**Tính đơn điệu!** → Binary Search trên D (chi phí tối đa).

### Bước 3 — Hàm kiểm tra Greedy

> Giảng viên: "Với D cho trước, greedy đơn giản: mỗi chuyến lấy nhiều nhất có thể, hai điều kiện — không quá c đơn và chênh lệch không quá D."

Duyệt dãy đã sort từ trái sang phải. Mở chuyến mới, lấy nhiều nhất có thể:

```
l = 0, cnt = 0
while l < n:
    r = l
    while r < n AND r - l < c AND a[r] - a[l] <= D:
        r++
    cnt++      // thêm 1 chuyến
    l = r      // chuyến tiếp từ r
return cnt <= k
```

> Greedy: mỗi chuyến lấy **nhiều nhất** các đơn hàng liên tiếp thỏa mãn → ít chuyến nhất.

### Bước 4 — Trace chi tiết

```
a = [0, 3, 4, 10, 11], k=2, c=3, D=4

Sau sort: [0, 3, 4, 10, 11]

Chuyến 1: l=0
  r=0: a[0]-a[0]=0 <= 4 ✓, r-l=0 < 3 ✓ → r=1
  r=1: a[1]-a[0]=3 <= 4 ✓, r-l=1 < 3 ✓ → r=2
  r=2: a[2]-a[0]=4 <= 4 ✓, r-l=2 < 3 ✓ → r=3
  r=3: a[3]-a[0]=10 > 4 ✗ → dừng
  → chuyến [0,3,4], cnt=1, l=3

Chuyến 2: l=3
  r=3: a[3]-a[3]=0 <= 4 ✓, r-l=0 < 3 ✓ → r=4
  r=4: a[4]-a[3]=1 <= 4 ✓, r-l=1 < 3 ✓ → r=5
  r=5: hết → dừng
  → chuyến [10,11], cnt=2, l=5

cnt=2 <= k=2 ✓ → D=4 khả thi!
```

```mermaid
flowchart TD
    A["Sort day a"] --> B["BS tren D = chi phi max"]
    B --> C["Greedy: moi chuyen lay nhieu nhat"]
    C --> D{"cnt <= k?"}
    D -- "Co" --> E["ans=D, hi=D-1"]
    D -- "Khong" --> F["lo=D+1"]
```

---

## 4. Phân tích độ phức tạp

### Tiền xử lý

```
Sắp xếp: O(N log N)
```

### Binary Search

```
Miền: [0 .. a[n-1] - a[0]] <= 10^9
Số lần chặt: log₂(10^9) ≈ 30
```

### Hàm check

```
Duyệt dãy 1 lần: O(N) mỗi lần check
(r chỉ tăng, không bao giờ quay lại → tổng O(N))
```

### Tổng hợp

```
O(N log N + N × log(10^9))
= O(N log N + N × 30)
= O(N log N + 30N)
Thành phần lớn: O(N log N) [do sort]
```

| Thành phần | Chi phí | Giải thích |
|---|---|---|
| Sort | O(N log N) | 1 lần sắp xếp |
| Binary Search | O(log(10^9)) ≈ 30 | Chặt trên [0..maxDiff] |
| Hàm check | O(N) | Greedy duyệt 1 lần |
| **Tổng** | **O(N log N + N log(10^9))** | ≈ O(N log N) |

---

## 5. So sánh tốc độ

| Phương pháp | Chi phí | Kết quả |
|---|---|---|
| Brute force: thử tất cả cách chia | Tổ hợp | ❌ TLE |
| Sort + BS + Greedy | O(N log N) | ✅ AC |

---

## 6. Liên hệ

- **Bài 07 — Tambourine:** Cùng BS trên kết quả + greedy check. Tambourine chia khoảng, bài này chia chuyến.
- **Bài 08 — MOVE12:** Cùng BS + greedy, nhưng hàm check phức tạp hơn (priority queue).
- **Sort + BS:** Pattern rất phổ biến trong competitive programming.

---

## 7. Bài học rút ra

1. **Sort trước → chia đoạn liên tiếp:** Khi cần nhóm phần tử "gần nhau", sort trước rồi chia đoạn.
2. **Greedy: lấy nhiều nhất có thể:** Mỗi chuyến lấy max đơn hàng thỏa mãn → ít chuyến nhất.
3. **Kiểm tra `-1`:** Nếu `k × c < n` thì chắc chắn không thể chia → in `-1` ngay.

---

## 8. Code

```java
import java.util.*;
import java.io.*;

public class P12_ChuyenNhanHang {
    public static void main(String[] args) throws IOException {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        PrintWriter pw = new PrintWriter(new BufferedOutputStream(System.out));

        int numTest = Integer.parseInt(br.readLine().trim());
        for (int testCase = 0; testCase < numTest; testCase++) {
            StringTokenizer st = new StringTokenizer(br.readLine().trim());
            int n = Integer.parseInt(st.nextToken());
            int k = Integer.parseInt(st.nextToken());
            int c = Integer.parseInt(st.nextToken());

            int[] a = new int[n];
            st = new StringTokenizer(br.readLine().trim());
            for (int i = 0; i < n; i++) {
                a[i] = Integer.parseInt(st.nextToken());
            }

            // Kiểm tra không thể chia
            if (1L * k * c < n) {
                pw.println(-1);
                continue;
            }

            Arrays.sort(a);

            // Binary Search trên D (chi phí max)
            int lo = 0, hi = a[n - 1] - a[0];
            int ans = hi;

            while (lo <= hi) {
                int mid = (lo + hi) / 2;

                // Greedy: mỗi chuyến lấy nhiều nhất
                int cnt = 0;
                int l = 0;
                while (l < n) {
                    int r = l;
                    while (r < n && r - l < c && a[r] - a[l] <= mid) {
                        r++;
                    }
                    cnt++;
                    l = r;
                }

                if (cnt <= k) {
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

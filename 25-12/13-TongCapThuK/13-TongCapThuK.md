# Bài 13 — Tổng cặp thứ k

> **Nguồn:** Bài tập trên lớp
> **Kiến thức liên quan:** Binary Search trên kết quả · Two Pointers đếm · [Bài 11 — Hai hàng cảm biến](11-HaiHangCamBien.md)

---

## 1. Đề bài

Cho dãy `a` gồm `n` số nguyên. Với mỗi cặp `1 <= i < j <= n`, tạo số `a[i] + a[j]`.

Sắp xếp tất cả `n(n-1)/2` số theo thứ tự không giảm. Tìm số ở vị trí thứ `k`.

**Ràng buộc:** `2 <= n <= 200.000`, `-10^9 <= a[i] <= 10^9`.

```
Ví dụ:
a = [-2, 1, 1, 4]
Các cặp: -2+1=-1, -2+1=-1, -2+4=2, 1+1=2, 1+4=5, 1+4=5
Sắp xếp: [-1, -1, 2, 2, 5, 5]
k=4 → đáp án = 2
```

---

## 2. Thử sức với Brute Force

Tạo tất cả `n(n-1)/2` cặp, sort, lấy phần tử thứ k.

**Chi phí:** O(N² log N) → N = 200.000 thì N² ≈ 4 × 10^10 → **TLE + MLE!**

---

## 3. Hành trình tìm lời giải

### Bước 1 — Nhận xét: Không tìm trực tiếp, chặt nhị phân chặn trên

> Giảng viên: "Bài này N² cặp quá lớn — không thể liệt kê. Nhưng thay vì tìm phần tử thứ k, ta hỏi ngược: 'Có bao nhiêu cặp có tổng <= D?' — nếu đếm nhanh được thì BS trên D."

Thay vì tìm phần tử thứ k trực tiếp, ta **chặt nhị phân theo giá trị D**:

> "Có bao nhiêu cặp `a[i] + a[j] <= D`?"

```mermaid
flowchart TD
    A["Tim phan tu thu k"] --> B["Khong the liet ke N^2 cap"]
    B --> C["Hoi nguoc: bao nhieu cap <= D?"]
    C --> D["Dem nhanh bang Two Pointers O-N"]
    D --> E["BS tren D!"]
```

Nếu số lượng cặp `>= k` → D có thể là đáp án hoặc lớn hơn → ghi nhận, tìm D nhỏ hơn.

### Bước 2 — Hàm đếm: Bao nhiêu cặp có tổng <= D?

> Giảng viên: "Sort dãy rồi dùng two pointers — l đi từ trái, r đi từ phải. Nếu a[l] + a[r] <= D thì tất cả j từ l+1 tới r đều thỏa — đếm nguyên khối!"

**Sắp xếp dãy a.** Dùng **two pointers**:

```
l = 0, r = n-1, cnt = 0

while l < r:
    nếu a[l] + a[r] <= D:
        cnt += r - l      // tất cả j từ l+1 tới r đều thỏa
        l++
    else:
        r--

return cnt
```

**Tại sao đúng?**
- Dãy đã sort: `a[0] <= a[1] <= ... <= a[n-1]`
- Nếu `a[l] + a[r] <= D`: thì `a[l] + a[l+1], a[l] + a[l+2], ..., a[l] + a[r]` đều `<= D` → đếm `r - l` cặp
- Nếu `a[l] + a[r] > D`: cần giảm tổng → giảm r

### Bước 3 — Trace chi tiết

```
a = [-2, 1, 1, 4] → sort: [-2, 1, 1, 4]
k = 4, thử D = 2

l=0, r=3: a[0]+a[3] = -2+4 = 2 <= 2 ✓
  cnt += 3-0 = 3 → cnt=3, l=1

l=1, r=3: a[1]+a[3] = 1+4 = 5 > 2 ✗
  r=2

l=1, r=2: a[1]+a[2] = 1+1 = 2 <= 2 ✓
  cnt += 2-1 = 1 → cnt=4, l=2

l=2 >= r=2 → dừng
cnt = 4 >= k=4 ✓ → D=2 khả thi

Thử D=1:
l=0, r=3: -2+4=2 > 1 ✗ → r=2
l=0, r=2: -2+1=-1 <= 1 ✓ → cnt+=2 → cnt=2, l=1
l=1, r=2: 1+1=2 > 1 ✗ → r=1
l=1 >= r=1 → dừng
cnt = 2 < k=4 ✗ → cần D lớn hơn

→ ans = 2 ✓
```

```mermaid
flowchart TD
    A["Sort day a"] --> B["BS tren D = gia tri chan tren"]
    B --> C["Dem: bao nhieu cap a[i]+a[j] <= D?"]
    C --> D["Two pointers: l tu trai, r tu phai"]
    D --> E{"cnt >= k?"}
    E -- "Co" --> F["ans=D, hi=D-1"]
    E -- "Khong" --> G["lo=D+1"]
```

---

## 4. Phân tích độ phức tạp

### Tiền xử lý

```
Sắp xếp: O(N log N)
```

### Binary Search

```
Miền: [a[0]+a[1] .. a[n-2]+a[n-1]]
      ≈ [-2×10^9 .. 2×10^9]
Số lần chặt: log₂(4 × 10^9 + 1) ≈ 32
```

### Hàm đếm (Two Pointers)

```
l tăng từ 0, r giảm từ n-1
Mỗi bước: l tăng 1 hoặc r giảm 1
Tổng bước: O(N) mỗi lần
```

### Tổng hợp

```
O(N log N + N × log(4 × 10^9))
= O(N log N + N × 32)
= O(N log N + 32N)

Với N = 200.000:
  Sort: 200.000 × 18 ≈ 3.6 × 10^6
  BS × check: 200.000 × 32 ≈ 6.4 × 10^6
  Tổng ≈ 10^7 thao tác
```

| Thành phần | Chi phí | Giải thích |
|---|---|---|
| Sort | O(N log N) | 1 lần |
| Binary Search | O(log(4×10^9)) ≈ 32 | Chặt trên miền giá trị |
| Hàm đếm | O(N) | Two pointers |
| **Tổng** | **O(N log N + N log(4×10^9))** | ≈ 10^7 |

---

## 5. So sánh tốc độ

| Phương pháp | Chi phí | Kết quả |
|---|---|---|
| Tạo tất cả cặp + sort | O(N² log N) ≈ 10^{11} | ❌ TLE + MLE |
| Sort + BS + Two Pointers | O(N log N + N log V) ≈ 10^7 | ✅ AC |

> Nhanh hơn **~10.000 lần** và không cần lưu N² cặp.

---

## 6. Liên hệ

- **Bài 11 — Hai hàng cảm biến:** Cùng BS + two pointers check.
- **T2B2 — Two Pointers:** Kỹ thuật hai con trỏ cho hàm đếm.
- **"Phần tử thứ k":** Pattern kinh điển — không tìm trực tiếp mà BS trên giá trị + đếm.

---

## 7. Bài học rút ra

1. **Pattern "phần tử thứ k":** Thay vì liệt kê → BS trên giá trị D, đếm bao nhiêu phần tử <= D.
2. **Two Pointers đếm cặp:** Sort dãy, l tăng / r giảm → đếm O(N).
3. **Tiết kiệm bộ nhớ:** Không cần tạo N² cặp — chỉ cần đếm.

---

## 8. Code

```java
import java.util.*;
import java.io.*;

public class P13_TongCapThuK {
    public static void main(String[] args) throws IOException {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        PrintWriter pw = new PrintWriter(new BufferedOutputStream(System.out));

        int numTest = Integer.parseInt(br.readLine().trim());
        for (int testCase = 0; testCase < numTest; testCase++) {
            StringTokenizer st = new StringTokenizer(br.readLine().trim());
            int n = Integer.parseInt(st.nextToken());
            long k = Long.parseLong(st.nextToken());

            long[] a = new long[n];
            st = new StringTokenizer(br.readLine().trim());
            for (int i = 0; i < n; i++) {
                a[i] = Long.parseLong(st.nextToken());
            }

            Arrays.sort(a);

            // Binary Search trên D (giá trị chặn trên)
            long lo = a[0] + a[1];
            long hi = a[n - 2] + a[n - 1];
            long ans = hi;

            while (lo <= hi) {
                long mid = (lo + hi) / 2;

                // Đếm: bao nhiêu cặp a[i]+a[j] <= mid? (two pointers)
                int l = 0, r = n - 1;
                long cnt = 0;
                while (l < r) {
                    if (a[l] + a[r] <= mid) {
                        cnt += r - l;
                        l++;
                    } else {
                        r--;
                    }
                }

                if (cnt >= k) {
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

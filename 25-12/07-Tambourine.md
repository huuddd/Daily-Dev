# Bài 07 — Tambourine (Google Code Jam)

> **Nguồn:** Google Code Jam
> **Kiến thức liên quan:** Binary Search trên kết quả · Hàm kiểm tra Greedy · [Bài 04 — Eko](04-Eko.md)

---

## 1. Đề bài

Tambourine có chương trình tập luyện gồm `N` buổi. Buổi thứ `i` tập `M[i]` phút. Số phút **tăng nghiêm ngặt** (`M[i] < M[i+1]`).

**Độ khó** = chênh lệch lớn nhất giữa hai buổi liên tiếp = `max(M[i+1] - M[i])`.

Tambourine được phép **thêm tối đa K buổi** vào bất kỳ vị trí nào. Sau khi thêm, dãy vẫn phải tăng nghiêm ngặt.

Tìm **độ khó nhỏ nhất** có thể.

```
Ví dụ: N=3, K=1
M = [100, 200, 230]

Chênh lệch: 200-100=100, 230-200=30 → Độ khó = 100

Thêm 1 buổi: [100, 150, 200, 230]
Chênh lệch: 50, 50, 30 → Độ khó = 50 ✓
```

---

## 2. Thử sức với Brute Force

Thử tất cả cách chèn K buổi vào N-1 khoảng trống → tổ hợp quá lớn → không khả thi.

**Nhận xét đơn giản hơn:** Nếu ta biết trước **độ khó mục tiêu là D**, thì mỗi khoảng `diff = M[i+1] - M[i]`, ta cần chèn bao nhiêu buổi?

```
diff = 100, D = 50:
  Chia 100 thành các đoạn ≤ 50 → cần 2 đoạn → chèn 1 buổi
  Số buổi chèn = ceil(100/50) - 1 = 2 - 1 = 1
```

---

## 3. Hành trình tìm lời giải

### Bước 1 — Nhận xét: D nhỏ → cần nhiều buổi, D lớn → cần ít buổi

> Giảng viên: "Bài này kêu tìm giá trị nhỏ nhất — dấu hiệu đầu tiên của BS trên kết quả. Tại sao? Nếu độ khó D nhỏ thì phải chèn rất nhiều, D lớn thì chẳng cần chèn — có tính đơn điệu!"

```
D nhỏ (ví dụ D=1): mỗi khoảng diff=100 cần chèn 99 buổi → tổng rất lớn
D lớn (ví dụ D=100): không cần chèn gì cả → tổng = 0

D tăng → số buổi cần chèn GIẢM → tính đơn điệu!
```

```mermaid
flowchart LR
    A["D nho → chen nhieu"] --> B["D vua → chen vua du"]
    B --> C["D lon → khong can chen"]
    C --> D["Tinh don dieu!"]
```

→ **Binary Search trên kết quả D** (độ khó mục tiêu).

### Bước 2 — Hàm kiểm tra: Với D cho trước, cần bao nhiêu buổi?

> Giảng viên: "Bây giờ giả sử ai đó cho ta D rồi — làm sao kiểm tra D có khả thi không? Duyệt từng khoảng, chia ra xem cần chèn bao nhiêu buổi."

Với mỗi khoảng `diff = M[i+1] - M[i]`:

```
Số buổi cần chèn = diff / D (chia nguyên)
Nếu diff chia hết cho D: trừ đi 1 (vì ranh giới trùng)

Tức là: numbAdd = diff / D
        nếu diff % D == 0: numbAdd--
```

**Tại sao?** Chia `diff` thành các đoạn dài ≤ D:
- `diff = 100, D = 50`: 100/50 = 2 đoạn → chèn 2-1 = 1 buổi ✓
- `diff = 100, D = 30`: 100/30 = 3 dư 10 → 4 đoạn → chèn 3 buổi
  - Kiểm: `ceil(100/30) - 1 = 4-1 = 3` ✓
- `diff = 100, D = 100`: 100/100 = 1, chia hết → 1-1 = 0 buổi ✓

> Code giảng viên dùng `diff / mid` rồi kiểm tra `diff % mid == 0` thì trừ 1 — đây chính là `ceil(diff / mid) - 1`.

### Bước 3 — Thuật toán hoàn chỉnh

```
lo = 1, hi = max(diff), ans = -1

while lo <= hi:
    mid = (lo + hi) / 2
    
    numbAdd = 0
    for i: 1 → n-1:
        diff = M[i+1] - M[i]
        numbAdd += diff / mid
        nếu diff % mid == 0: numbAdd--
    
    nếu numbAdd <= K:    // đủ quota → D = mid khả thi
        ans = mid
        hi = mid - 1     // tìm D nhỏ hơn
    else:
        lo = mid + 1     // cần D lớn hơn
```

### Bước 4 — Trace chi tiết

> Giảng viên: "Lấy ví dụ nhỏ trace qua cho dễ hiểu."

```
N=5, K=2
M = [10, 13, 15, 16, 17]
Diffs: 3, 2, 1, 1
```

```mermaid
flowchart TD
    subgraph Trace["Trace voi mid=2"]
        A["diff=3: 3/2=1, 3%2!=0 → +1"] --> B["diff=2: 2/2=1, 2%2=0 → 1-1=0"]
        B --> C["diff=1: 1/2=0 → +0"]
        C --> D["diff=1: 1/2=0 → +0"]
        D --> E["numbAdd=1 <= K=2 → OK"]
    end
```

**lo=1, hi=3:**

```
mid = 2:
  diff=3: 3/2=1, 3%2≠0 → numbAdd=1
  diff=2: 2/2=1, 2%2=0 → 1-1=0 → numbAdd=1
  diff=1: 1/2=0 → numbAdd=1
  diff=1: 1/2=0 → numbAdd=1
  numbAdd=1 <= K=2 ✓ → ans=2, hi=1

mid = 1:
  diff=3: 3/1=3, 3%1=0 → 3-1=2 → numbAdd=2
  diff=2: 2/1=2, 2%1=0 → 2-1=1 → numbAdd=3
  diff=1: 1/1=1, 1%1=0 → 1-1=0 → numbAdd=3
  diff=1: 1/1=1, 1%1=0 → 1-1=0 → numbAdd=3
  numbAdd=3 > K=2 ✗ → lo=2

lo=2 > hi=1 → DỪNG → ans = 2 ✓
```

```mermaid
flowchart TD
    A["BS tren do kho D"] --> B["mid = lo+hi / 2"]
    B --> C["Dem so buoi can chen voi D = mid"]
    C --> D{"numbAdd <= K?"}
    D -- "Co" --> E["ans=mid, hi=mid-1 → tim D nho hon"]
    D -- "Khong" --> F["lo=mid+1 → can D lon hon"]
```

---

## 4. Phân tích độ phức tạp

### Vòng ngoài: Binary Search

```
Miền tìm kiếm: [1 .. max(diff)]
max(diff) <= max(M[i]) <= 10^9

Số lần chặt = log₂(10^9) ≈ 30
```

### Vòng trong: Hàm kiểm tra

```
Duyệt N-1 khoảng, mỗi khoảng tính diff/mid và diff%mid → O(1)
Tổng: O(N) mỗi lần kiểm tra
```

### Tổng hợp

```
O(N × log(maxDiff))
= O(N × log(10^9))
= O(N × 30)
≈ O(10^5 × 30) = 3 × 10^6 thao tác
```

| Thành phần | Chi phí | Giải thích |
|---|---|---|
| Binary Search | O(log(10^9)) ≈ 30 lần | Chặt trên miền [1..maxDiff] |
| Hàm kiểm tra | O(N) mỗi lần | Duyệt N-1 khoảng |
| **Tổng** | **O(N log(maxDiff))** | ≈ 3 × 10^6 |

---

## 5. So sánh tốc độ

| Phương pháp | Chi phí | Kết quả |
|---|---|---|
| Thử tất cả cách chèn | Tổ hợp → quá lớn | ❌ Không khả thi |
| Binary Search trên kết quả | O(N × log(10^9)) ≈ 3 × 10^6 | ✅ AC |

---

## 6. Liên hệ

- **Bài 04 — Eko:** Cùng BS trên kết quả. Eko tìm **H lớn nhất** (gỗ ≥ M), Tambourine tìm **D nhỏ nhất** (buổi chèn ≤ K).
- **Bài 08 — MOVE12:** Cùng pattern BS trên kết quả + hàm check.
- **Google Code Jam:** Dạng bài thường gặp — BS trên kết quả + greedy check.

---

## 7. Bài học rút ra

1. **Nhận diện BS trên kết quả:** "Tìm giá trị nhỏ nhất/lớn nhất thỏa mãn điều kiện" + tính đơn điệu → BS.
2. **Hàm kiểm tra greedy:** Với D cho trước, tham lam chia mỗi khoảng thành đoạn ≤ D → `ceil(diff/D) - 1` buổi.
3. **Trick chia ceil:** `ceil(a/b) - 1 = a/b` (chia nguyên), trừ 1 nếu chia hết — cách giảng viên code rất gọn.

---

## 8. Code

```java
import java.util.*;
import java.io.*;

public class P07_Tambourine {
    public static void main(String[] args) throws IOException {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        PrintWriter pw = new PrintWriter(new BufferedOutputStream(System.out));

        int numTest = Integer.parseInt(br.readLine().trim());
        for (int testCase = 1; testCase <= numTest; testCase++) {
            StringTokenizer st = new StringTokenizer(br.readLine().trim());
            int n = Integer.parseInt(st.nextToken());
            int k = Integer.parseInt(st.nextToken());

            int[] a = new int[n];
            st = new StringTokenizer(br.readLine().trim());
            for (int i = 0; i < n; i++) {
                a[i] = Integer.parseInt(st.nextToken());
            }

            // Binary Search trên D (độ khó mục tiêu)
            int lo = 1, hi = 1_000_000_007;
            int ans = -1;

            while (lo <= hi) {
                int mid = (lo + hi) / 2;

                // Đếm số buổi cần thêm nếu độ khó tối đa = mid
                int numbAdd = 0;
                for (int i = 0; i < n - 1; i++) {
                    int diff = a[i + 1] - a[i];
                    numbAdd += diff / mid;
                    if (diff % mid == 0) {
                        numbAdd--; // ranh giới trùng, không cần thêm
                    }
                }

                if (numbAdd <= k) {
                    ans = mid;
                    hi = mid - 1; // tìm D nhỏ hơn
                } else {
                    lo = mid + 1; // cần D lớn hơn
                }
            }

            pw.println("Case #" + testCase + ": " + ans);
        }

        pw.flush();
    }
}
```

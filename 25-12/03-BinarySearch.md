# Bài 03 — Binary Search (Tìm kiếm nhị phân cơ bản)

> **Nguồn:** Bài giảng trên lớp — Buổi 4 T2
> **Kiến thức liên quan:** Tìm kiếm nhị phân · [Bài 04 — Eko](04-Eko.md) (mở rộng BS trên kết quả)

---

## 1. Đề bài

Cho dãy `a` gồm `N` số nguyên đã được **sắp xếp không giảm** (`a[i] >= a[i-1]`), đánh số từ 0.

Cho `Q` truy vấn, mỗi truy vấn cho số `x`, hãy tìm **vị trí đầu tiên** của `x` trong dãy. Nếu `x` không có, in `-1`.

```
Dãy a (đánh số từ 0):
vị trí:  0  1  2  3  4  5  6  7  8  9  10
giá trị: 2  4  5  6  7  8  9  9  9  7  12

Truy vấn x = 7 → vị trí đầu tiên = 2 (sic: vị trí 4)
Truy vấn x = 10 → không có → -1
Truy vấn x = 4 → vị trí 1
```

---

## 2. Thử sức với Brute Force

**Tìm kiếm tuần tự:** Duyệt từ đầu tới cuối, gặp `a[i] == x` thì dừng.

```
a = [7, 2, 9, 1, 6, 5, 4, 8, 2, 7]     x = 5

a[0] = 7 → khác 5
a[1] = 2 → khác 5
a[2] = 9 → khác 5
a[3] = 1 → khác 5
a[4] = 6 → khác 5
a[5] = 5 → BẰNG! → ghi nhận vị trí 5, dừng
```

> Giảng viên: "Hiện tại thế giới **không tìm ra được** một cái ý tưởng nào tìm ra được thằng x tốt hơn thuật toán tìm kiếm tuần tự cả." (cho dãy không sắp xếp)

> Giảng viên: "Mọi người bảo ủa sao mình hông đưa vào Binary Search Tree rồi đi tìm? Thì đưa N phần tử vào BST mất O(N log N) — nó còn tệ hơn cả tìm kiếm tuần tự O(N)."

**Chi phí:** O(N) mỗi truy vấn → O(Q × N) tổng → **TLE** khi Q và N lớn.

---

## 3. Hành trình tìm lời giải

### Bước 1 — Nhận xét: Dãy đã sắp xếp → Loại bỏ được một nửa

> Giảng viên: "Dãy a đã là dãy được sắp xếp không giảm — số sau lớn hơn hoặc bằng số trước."

Nếu ta chọn thằng **chính giữa** `a[mid]`:
- `x > a[mid]` → x **không thể nằm bên trái** (vì bên trái toàn số ≤ a[mid]) → tìm bên phải
- `x < a[mid]` → x **không thể nằm bên phải** → tìm bên trái
- `x == a[mid]` → tìm thấy, nhưng chưa chắc là **đầu tiên** → ghi nhận, tìm tiếp bên trái

> Giảng viên: "Sau một lần chặt thì nó mất 50% cái dãy số a."

### Bước 2 — Thuật toán Binary Search tìm vị trí đầu tiên

```
lo = 0, hi = n - 1
while lo <= hi:
    mid = (lo + hi) / 2
    nếu a[mid] < x:
        lo = mid + 1       // x nằm bên phải
    else nếu a[mid] > x:
        hi = mid - 1       // x nằm bên trái
    else:
        ans = mid           // ghi nhận
        hi = mid - 1        // tìm tiếp bên trái cho vị trí đầu tiên
```

> Giảng viên: "Nếu mà mọi người lập tức đi kết luận thì không có đúng — tại vì người ta đang cần là vị trí **đầu tiên**. Biết đâu bên trái còn thằng bằng x nữa thì sao."

### Bước 3 — Trace chi tiết

```
Dãy a (đánh số từ 0):
vị trí:  0  1  2  3  4  5  6  7  8  9  10
giá trị: 2  4  5  6  7  8  9  9  9  7  12

x = 9, tìm vị trí đầu tiên
ans = -1
```

**Bước 1:** `lo=0, hi=10`

```
mid = (0+10)/2 = 5
a[5] = 8
9 > 8 → x lớn hơn → tìm bên phải
lo = 5+1 = 6
```

> Giảng viên: "Số 9 nó lớn hơn thằng 8, vậy thì 9 không thể nào xuất hiện bên trái được — ta thu hẹp phạm vi tìm kiếm."

**Bước 2:** `lo=6, hi=10`

```
mid = (6+10)/2 = 8
a[8] = 9
9 == 9 → BẰNG!
ans = 8 (ghi nhận vị trí 8)
hi = 8-1 = 7 (tìm tiếp bên trái)
```

> Giảng viên: "Mọi người thấy là khi 9 bằng 9, mọi người ghi nhận cho mình answer, nhưng biết đâu bên trái còn thằng bằng 9 nữa."

**Bước 3:** `lo=6, hi=7`

```
mid = (6+7)/2 = 6
a[6] = 9
9 == 9 → BẰNG!
ans = 6 (cập nhật — sớm hơn 8!)
hi = 6-1 = 5 (tìm tiếp bên trái)
```

**Bước 4:** `lo=6, hi=5`

```
lo > hi → DỪNG
Kết quả: ans = 6
```

> Giảng viên: "Khi lo đã bị lớn hơn hi thì chúng ta dừng thuật toán tìm kiếm."

```mermaid
flowchart TD
    A["lo=0, hi=10, mid=5"] --> B["a[5]=8 < 9 → di phai"]
    B --> C["lo=6, hi=10, mid=8"]
    C --> D["a[8]=9 == 9 → ans=8, di trai"]
    D --> E["lo=6, hi=7, mid=6"]
    E --> F["a[6]=9 == 9 → ans=6, di trai"]
    F --> G["lo=6, hi=5 → lo > hi → DUNG"]
    G --> H["Ket qua: ans = 6"]
```

### Bước 4 — Phân tích độ phức tạp

> Giảng viên: "Mọi người tưởng tượng dãy a ban đầu có 1.000.000 phần tử. Sau lần chặt đầu tiên nó mất 500.000, sau lần chặt nữa mất 250.000..."

```
1.000.000 → 500.000 → 250.000 → 125.000 → ... → 1
Số lần chặt ≈ log₂(1.000.000) ≈ 18-20 thao tác
```

| Thành phần | Chi phí | Giải thích |
|---|---|---|
| Sắp xếp dãy | O(N log N) | Tiền xử lý 1 lần |
| Mỗi truy vấn | O(log N) | Chặt đôi mỗi bước → log₂(N) bước |
| Tổng Q truy vấn | O(N log N + Q log N) | Sắp xếp + Q lần BS |

**Độ phức tạp mỗi truy vấn:** O(log N).

```mermaid
flowchart LR
    A["1 trieu phan tu"] --> B["500K"]
    B --> C["250K"]
    C --> D["125K"]
    D --> E["..."]
    E --> F["1 phan tu"]
    F --> G["Chi 18-20 buoc!"]
```

---

## 4. Minh họa tổng quan

```mermaid
flowchart TD
    A["Bai toan: Tim vi tri x trong day sap xep"] --> B{"a[mid] vs x?"}
    B -- "a[mid] < x" --> C["Tim ben phai: lo = mid + 1"]
    B -- "a[mid] > x" --> D["Tim ben trai: hi = mid - 1"]
    B -- "a[mid] == x" --> E["Ghi nhan ans = mid"]
    E --> F["Tim tiep trai: hi = mid - 1"]
    C --> G["Lap lai cho den lo > hi"]
    D --> G
    F --> G
```

```mermaid
flowchart LR
    subgraph SoSanh["Tim kiem tuan tu vs Nhi phan"]
        A["Tuan tu: duyet tung so O-N"] --> B["1 trieu phan tu → 1 trieu buoc"]
        C["Nhi phan: chat doi moi lan O-log N"] --> D["1 trieu phan tu → 20 buoc"]
    end
```

---

## 5. So sánh tốc độ

| Phương pháp | Chi phí mỗi truy vấn | 1.000.000 phần tử | Kết quả |
|---|---|---|---|
| Tìm kiếm tuần tự | O(N) | ~1.000.000 thao tác | ❌ Chậm |
| Binary Search | O(log N) | ~20 thao tác | ✅ Siêu nhanh |

> **Nhanh hơn 50.000 lần!** Điều kiện: dãy phải đã sắp xếp.

---

## 6. Liên hệ

- **Bài 04 — Eko:** Binary Search trên **kết quả** (số nguyên) — mở rộng từ BS cơ bản.
- **Bài 05 — Need for Speed:** Binary Search trên **kết quả** (số thực) — kỹ thuật chặt cố định.
- **T2B2 — Books:** Có thể giải bằng Binary Search (tệ hơn Two Pointers nhưng luyện BS).
- **Lower Bound / Upper Bound:** Biến thể thường gặp trong thư viện chuẩn.

---

## 7. Bài học rút ra

1. **Binary Search = "chia để trị" trên dãy sắp xếp.** Mỗi lần chặt loại 50% → O(log N).
2. **Tìm vị trí đầu tiên:** Khi `a[mid] == x`, ghi nhận `ans` rồi tiếp tục tìm bên trái (`hi = mid - 1`), không dừng ngay.
3. **Dãy không sắp xếp → không dùng BS được.** Tìm kiếm tuần tự O(N) là tốt nhất cho dãy lộn xộn.
4. **Điều kiện dừng `while lo <= hi`:** Khi `lo > hi` thì hết phạm vi tìm kiếm, dừng.

---

## 8. Code

```java
import java.util.*;
import java.io.*;

public class P03_BinarySearch {
    // Tìm vị trí đầu tiên của x trong dãy a đã sắp xếp
    static int bsearch(int[] a, int n, int x) {
        int lo = 0, hi = n - 1;
        int ans = -1;
        while (lo <= hi) {
            int mid = (lo + hi) / 2;
            if (a[mid] < x) {
                lo = mid + 1;        // tìm bên phải
            } else if (a[mid] > x) {
                hi = mid - 1;        // tìm bên trái
            } else {
                ans = mid;           // ghi nhận
                hi = mid - 1;        // tìm tiếp bên trái cho vị trí đầu tiên
            }
        }
        return ans;
    }

    public static void main(String[] args) throws IOException {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        PrintWriter pw = new PrintWriter(new BufferedOutputStream(System.out));

        StringTokenizer st = new StringTokenizer(br.readLine().trim());
        int n = Integer.parseInt(st.nextToken());
        int q = Integer.parseInt(st.nextToken());

        int[] a = new int[n];
        st = new StringTokenizer(br.readLine().trim());
        for (int i = 0; i < n; i++) {
            a[i] = Integer.parseInt(st.nextToken());
        }

        for (int i = 0; i < q; i++) {
            int x = Integer.parseInt(br.readLine().trim());
            pw.println(bsearch(a, n, x));
        }

        pw.flush();
    }
}
```

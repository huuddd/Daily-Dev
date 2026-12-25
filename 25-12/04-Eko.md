# Bài 04 — Eko (SPOJ EKO)

> **Nguồn:** SPOJ — Buổi 4 T2
> **Kiến thức liên quan:** Binary Search trên kết quả · [Bài 03 — Binary Search](03-BinarySearch.md) (BS cơ bản) · [Bài 05 — Need for Speed](05-NeedForSpeed.md) (BS số thực)

---

## 1. Đề bài

Có `N` cây với chiều cao khác nhau. Chọn một mức cưa `H`, cây nào cao hơn `H` thì lấy phần trên (phần vượt quá `H`). Những cây lùn hơn mức cưa thì coi như không cưa.

Yêu cầu: **Tổng lượng gỗ thu được ≥ M**. Tìm `H` **cao nhất** có thể.

```
Ví dụ:
N = 4, M = 7
Chiều cao cây: [20, 15, 10, 17]

H = 15: lượng gỗ = (20-15) + 0 + 0 + (17-15) = 5+0+0+2 = 7 ≥ 7 ✓
H = 16: lượng gỗ = (20-16) + 0 + 0 + (17-16) = 4+0+0+1 = 5 < 7 ✗

→ H cao nhất = 15
```

---

## 2. Thử sức với Brute Force

Thử từng mức cưa `H` từ 0 đến max chiều cao:

```
for H: maxHeight → 0:    // thử từ cao xuống
    tổng = 0
    for i: 1 → n:
        nếu a[i] > H: tổng += a[i] - H
    nếu tổng >= M:
        in ra H và dừng
```

**Trace với cây = [20, 15, 10, 17], M = 7:**

```
H = 20: gỗ = 0+0+0+0 = 0 < 7  ✗
H = 19: gỗ = 1+0+0+0 = 1 < 7  ✗
H = 18: gỗ = 2+0+0+0 = 2 < 7  ✗
H = 17: gỗ = 3+0+0+0 = 3 < 7  ✗
H = 16: gỗ = 4+0+0+1 = 5 < 7  ✗
H = 15: gỗ = 5+0+0+2 = 7 ≥ 7  ✓ → ans = 15
```

**Chi phí:** O(maxHeight × N) — maxHeight có thể tới 10^9 → **TLE!**

---

## 3. Hành trình tìm lời giải

### Bước 1 — Nhận xét mấu chốt: Tính đơn điệu

> Giảng viên: "Gợi ý cho mọi người: mức cưa càng lên cao thì tổng lượng gỗ càng giảm."

```
Mức cưa thấp → lấy được NHIỀU gỗ (thuận lợi)
Mức cưa cao  → lấy được ÍT gỗ (khó khăn)
```

**Đây là tính chất đơn điệu!** Khi kết quả (mức cưa) tăng → lượng gỗ giảm.

```mermaid
flowchart LR
    A["Muc cua thap"] -- "Nhieu go" --> B["Muc cua vua"] -- "Vua du go" --> C["Muc cua cao"]
    C -- "Thieu go" --> D["Khong du!"]
    B --> E["DAY la dap an!"]
```

### Bước 2 — Nhận ra: Binary Search trên kết quả

> Giảng viên: "Bài này mọi người sẽ thấy là nhìn thì có vẻ hông liên quan gì tới tìm kiếm nhị phân — bài này không hề hỏi vị trí của cây, cũng không cho cây tăng dần theo chiều cao. Nhưng mà nó là binary search đó!"

> Giảng viên: "Tìm kiếm nhị phân **không chỉ đơn giản gói gọn** trong cái tìm vị trí phần tử ở một cái dãy số tăng dần — mà nó có thể **mở rộng ra**: sử dụng tìm kiếm nhị phân **trên kết quả**."

Mức cưa `H` nằm trong đoạn `[0..maxHeight]`. Thay vì thử từng H, ta **chặt nhị phân** trên H.

### Bước 3 — Thuật toán

```
lo = 0, hi = maxHeight

while lo <= hi:
    mid = (lo + hi) / 2
    tính tổng lượng gỗ với mức cưa mid

    nếu tổng >= M:
        ans = mid           // mức cưa mid dùng được
        lo = mid + 1        // thử mức CAO hơn (tìm mức cao nhất)
    else:
        hi = mid - 1        // cao quá rồi, phải HẠ mức cưa xuống
```

> Giảng viên: "Tui chỉ tạm thời tui ghi nhận answer bằng mid thôi, nhưng biết đâu bên trên vẫn còn một mức cưa khác tốt hơn thì sao. Cho nên ta ghi nhận answer bằng mid nhưng ta sẽ đi tìm một mức cưa mới cao hơn."

### Bước 4 — Trace chi tiết

```
Cây = [20, 15, 10, 17], M = 7
lo = 0, hi = 20
```

**Lần 1:** `lo=0, hi=20`

```
mid = (0+20)/2 = 10
Gỗ = (20-10) + (15-10) + 0 + (17-10) = 10+5+0+7 = 22
22 >= 7 → ans=10, lo=11
```

**Lần 2:** `lo=11, hi=20`

```
mid = (11+20)/2 = 15
Gỗ = (20-15) + 0 + 0 + (17-15) = 5+0+0+2 = 7
7 >= 7 → ans=15, lo=16
```

**Lần 3:** `lo=16, hi=20`

```
mid = (16+20)/2 = 18
Gỗ = (20-18) + 0 + 0 + 0 = 2
2 < 7 → hi=17
```

**Lần 4:** `lo=16, hi=17`

```
mid = (16+17)/2 = 16
Gỗ = (20-16) + 0 + 0 + (17-16) = 4+0+0+1 = 5
5 < 7 → hi=15
```

**Lần 5:** `lo=16, hi=15`

```
lo > hi → DỪNG
Kết quả: ans = 15 ✓
```

```mermaid
flowchart TD
    A["lo=0, hi=20, mid=10"] --> B["Go=22 >= 7 → ans=10, lo=11"]
    B --> C["lo=11, hi=20, mid=15"]
    C --> D["Go=7 >= 7 → ans=15, lo=16"]
    D --> E["lo=16, hi=20, mid=18"]
    E --> F["Go=2 < 7 → hi=17"]
    F --> G["lo=16, hi=17, mid=16"]
    G --> H["Go=5 < 7 → hi=15"]
    H --> I["lo=16 > hi=15 → DUNG, ans=15"]
```

### Bước 5 — Nguyên tắc tổng quát

> Giảng viên: "Kết quả là một con số nào đó chúng ta không biết, nhưng nếu chúng ta đưa ra được nhận xét: khi kết quả càng tăng thì công việc thuận lợi hơn hay khó khăn hơn — nếu phát hiện ra tính chất này thì hoàn toàn có thể dùng binary search."

```mermaid
flowchart TD
    A["Binary Search tren ket qua"] --> B["Buoc 1: Xac dinh khoang ket qua [lo..hi]"]
    B --> C["Buoc 2: Thu mid = lo+hi / 2"]
    C --> D{"Ket qua mid oke?"}
    D -- "Oke" --> E["Ghi nhan, tim muc tot hon"]
    D -- "Khong oke" --> F["Thu muc khac"]
    E --> G["Lap lai cho den lo > hi"]
    F --> G
```

---

## 4. Minh họa tổng quan

```mermaid
flowchart TD
    A["Bai toan: Tim muc cua H cao nhat, go >= M"] --> B["Nhan xet: H cao → go giam → don dieu"]
    B --> C["Binary Search tren H"]
    C --> D["mid = lo+hi / 2"]
    D --> E["Tinh tong go voi muc cua mid"]
    E --> F{"tong >= M?"}
    F -- "Co" --> G["ans=mid, lo=mid+1 → tim cao hon"]
    F -- "Khong" --> H["hi=mid-1 → ha muc cua"]
```

---

## 5. Phân tích độ phức tạp

### Binary Search

```
Miền tìm kiếm: [0 .. maxH], maxH <= 10^9
Số lần chặt = log₂(10^9) ≈ 30
```

### Hàm check

```
Mỗi lần: duyệt n cây, tính tổng gỗ → O(N)
```

### Tổng hợp

| Thành phần | Chi phí | Giải thích |
|---|---|---|
| Binary Search | O(log(maxH)) ≈ 30 | Chặt trên [0..10^9] |
| Hàm check | O(N) | Duyệt n cây, cộng gỗ |
| **Tổng** | **O(N × log(maxH))** | ≈ 10^5 × 30 = 3 × 10^6 |

---

## 6. So sánh tốc độ

| Phương pháp | Chi phí | Kết quả |
|---|---|---|
| Brute Force: thử từng H | O(maxH × N) ≈ 10^9 × 10^5 | ❌ TLE |
| Binary Search trên kết quả | O(N × log(maxH)) ≈ 10^5 × 30 | ✅ AC |

> **Nhanh hơn hàng triệu lần!** Binary search giảm số lần thử từ 10^9 xuống ~30.

---

## 7. Liên hệ

- **Bài 03 — Binary Search:** BS cơ bản trên dãy sắp xếp. Eko mở rộng sang BS trên kết quả.
- **Bài 05 — Need for Speed:** Cùng BS trên kết quả nhưng với **số thực** — kỹ thuật khác.
- **T2B2 — Books:** Cũng có thể giải bằng Binary Search (tệ hơn Two Pointers).
- **Mấy bạn phỏng vấn:** Giảng viên nhắc chặt nhị phân cũng quan trọng cho phỏng vấn.

---

## 8. Bài học rút ra

1. **Binary Search trên kết quả:** Không cần dãy sắp xếp — chỉ cần **tính đơn điệu** giữa kết quả và "mức độ khó/dễ" của bài toán.
2. **Nhận diện:** "Khi kết quả tăng thì công việc thuận lợi hơn hay khó khăn hơn?" — nếu có tính chất này → BS trên kết quả.
3. **Template:** `nếu oke → ghi nhận + tìm tốt hơn`, `nếu không oke → quay lại`.
4. **Phỏng vấn:** Chặt nhị phân trên kết quả rất hay xuất hiện trong phỏng vấn thực tế.

---

## 9. Code

```java
import java.util.*;
import java.io.*;

public class P04_Eko {
    public static void main(String[] args) throws IOException {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        StringTokenizer st = new StringTokenizer(br.readLine().trim());
        int n = Integer.parseInt(st.nextToken());
        long m = Long.parseLong(st.nextToken());

        int[] a = new int[n];
        int maxH = 0;
        st = new StringTokenizer(br.readLine().trim());
        for (int i = 0; i < n; i++) {
            a[i] = Integer.parseInt(st.nextToken());
            maxH = Math.max(maxH, a[i]);
        }

        // Binary Search trên mức cưa H
        long lo = 0, hi = maxH;
        long ans = 0;
        while (lo <= hi) {
            long mid = (lo + hi) / 2;
            // Tính tổng lượng gỗ với mức cưa mid
            long totalWood = 0;
            for (int i = 0; i < n; i++) {
                if (a[i] > mid) {
                    totalWood += a[i] - mid;
                }
            }
            if (totalWood >= m) {
                ans = mid;       // mức cưa mid dùng được
                lo = mid + 1;    // thử mức cao hơn
            } else {
                hi = mid - 1;    // cao quá, phải hạ
            }
        }

        System.out.println(ans);
    }
}
```

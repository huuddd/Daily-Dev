# Bài 10 — Điểm tách

> **Nguồn:** Bài tập trên lớp
> **Kiến thức liên quan:** Binary Search trên Prefix Sum · [Bài 09 — Vùng lân cận](09-VungLanCan.md)

---

## 1. Đề bài

Cho dãy `a` gồm `n` số nguyên dương. Mỗi truy vấn cho hai chỉ số `l, r`.

Chọn chỉ số `p` sao cho `l <= p < r`, chia đoạn `[l, r]` thành `[l, p]` và `[p+1, r]`.

Tìm giá trị nhỏ nhất của `|sum(l..p) - sum(p+1..r)|`.

**Ràng buộc:** `2 <= n <= 200.000`, `1 <= q <= 200.000`.

```
Ví dụ:
a = [1, 6, 2, 8, 3]
Truy vấn l=1, r=5: tổng = 20
  p=3: |1+6+2 - 8+3| = |9 - 11| = 2 ← nhỏ nhất
```

---

## 2. Thử sức với Brute Force

Duyệt tất cả p từ l tới r-1, tính tổng hai phần:

```
for mỗi truy vấn (l, r):
    ans = ∞
    for p: l → r-1:
        left = sum(l..p)
        right = sum(p+1..r)
        ans = min(ans, |left - right|)
```

**Chi phí:** O(Q × N²) → **TLE!**

---

## 3. Hành trình tìm lời giải

### Bước 1 — Dùng Prefix Sum tính nhanh

> Giảng viên: "Muốn tính tổng đoạn nhanh thì dùng prefix sum — kiến thức T1 rồi."

Đặt `S[i] = a[1] + a[2] + ... + a[i]`, `S[0] = 0`.

```
sum(l..p) = S[p] - S[l-1]
sum(p+1..r) = S[r] - S[p]
Tổng toàn đoạn W = S[r] - S[l-1]
```

Hiệu hai phần:
```
F(p) = sum(l..p) - sum(p+1..r)
     = (S[p] - S[l-1]) - (S[r] - S[p])
     = 2 × (S[p] - S[l-1]) - W
```

**Cần tìm p** sao cho `|F(p)|` nhỏ nhất.

### Bước 2 — Nhận xét: F(p) tăng nghiêm ngặt theo p

> Giảng viên: "Vì a[i] toàn dương, nên S[p] tăng nghiêm ngặt. Mà F(p) = 2×S[p] trừ hằng số → F(p) cũng tăng nghiêm ngặt theo p. Tăng nghiêm ngặt → BS được!"

Vì `a[i] > 0` (số nguyên dương), nên `S[p]` tăng nghiêm ngặt → `F(p) = 2(S[p] - S[l-1]) - W` cũng **tăng nghiêm ngặt** theo p.

```mermaid
flowchart LR
    A["a[i] > 0"] --> B["S[p] tang nghiem ngat"]
    B --> C["F-p = 2*S[p] - const"]
    C --> D["F-p tang nghiem ngat"]
    D --> E["Tim diem chuyen dau bang BS!"]
```

```
F(l) = 2×a[l] - W  (thường < 0, phần trái ít hơn)
F(r-1) = W - 2×a[r] (thường > 0, phần trái nhiều hơn)
```

> Hàm F(p) tăng nghiêm ngặt → tìm |F(p)| nhỏ nhất bằng BS!

### Bước 3 — Binary Search tìm điểm chuyển dấu

Tìm vị trí `p` đầu tiên mà `F(p) >= 0` bằng BS. Đáp án nằm ở `p` hoặc `p-1`:

```mermaid
flowchart LR
    A["F-l < 0"] --> B["F-p-1 < 0"]
    B --> C["F-p >= 0 ← diem chuyen"]
    C --> D["F-r-1 > 0"]
    E["Dap an = min-|F-p|, |F-p-1|"]
```

```
lo = l, hi = r-1, p = r  (mặc định nếu không tìm thấy)

while lo <= hi:
    mid = (lo + hi) / 2
    nếu 2 × (S[mid] - S[l-1]) >= W:
        p = mid
        hi = mid - 1
    else:
        lo = mid + 1

Thử p và p-1 (nếu thuộc [l, r-1]):
ans = min(|F(p)|, |F(p-1)|)
```

### Bước 4 — Trace chi tiết

> Giảng viên: "Lưu ý luôn thử cả 2 ứng viên — p và p-1 — vì đáp án có thể nằm ở bên trái hoặc bên phải điểm chuyển dấu."

```
a = [1, 6, 2, 8, 3]
S = [0, 1, 7, 9, 17, 20]
Truy vấn: l=1, r=5

W = S[5] - S[0] = 20

F(p) = 2 × (S[p] - S[0]) - 20
F(1) = 2×1 - 20 = -18
F(2) = 2×7 - 20 = -6
F(3) = 2×9 - 20 = -2    ← gần 0 nhất
F(4) = 2×17 - 20 = 14

BS tìm F(p) >= 0 đầu tiên:
  lo=1, hi=4, mid=2: F(2)=-6 < 0 → lo=3
  lo=3, hi=4, mid=3: F(3)=-2 < 0 → lo=4
  lo=4, hi=4, mid=4: F(4)=14 >= 0 → p=4, hi=3
  → p = 4

Thử p=4: |F(4)| = |14| = 14
Thử p-1=3: |F(3)| = |-2| = 2
ans = min(14, 2) = 2 ✓
```

---

## 4. Phân tích độ phức tạp

### Tiền xử lý

```
Xây dựng prefix sum S[0..n]: O(N)
```

### Mỗi truy vấn

```
Binary Search trên đoạn [l, r-1]:
  Kích thước đoạn tối đa = N
  Số bước = O(log N)

Sau BS, so sánh 2 ứng viên: O(1)

→ O(log N) mỗi truy vấn
```

### Tổng hợp

```
O(N + Q × log N)
= O(200.000 + 200.000 × 18)
≈ 3.8 × 10^6 thao tác
```

| Thành phần | Chi phí | Giải thích |
|---|---|---|
| Prefix Sum | O(N) | 1 lần |
| Mỗi truy vấn | O(log N) | BS + so sánh 2 ứng viên |
| Q truy vấn | O(Q log N) | Q lần |
| **Tổng** | **O(N + Q log N)** | ≈ 3.8 × 10^6 |

---

## 5. So sánh tốc độ

| Phương pháp | Chi phí | Kết quả |
|---|---|---|
| Brute Force: duyệt mọi p | O(Q × N) ≈ 4 × 10^10 | ❌ TLE |
| Prefix Sum + BS | O(N + Q log N) ≈ 4 × 10^6 | ✅ AC |

---

## 6. Liên hệ

- **Bài 09 — Vùng lân cận:** Cùng BS trên dãy sắp xếp. Bài 09 tìm biên, bài 10 tìm điểm chuyển dấu.
- **Prefix Sum (T1):** Nền tảng — xây dựng S[] để truy vấn tổng O(1).
- **F(p) tăng nghiêm ngặt:** Nhờ a[i] > 0 → S[p] tăng nghiêm ngặt → BS được.

---

## 7. Bài học rút ra

1. **Biến đổi đại số:** `|sumL - sumR|` → `|2(S[p] - S[l-1]) - W|` → tìm điểm chuyển dấu.
2. **F(p) tăng → BS tìm F(p) >= 0 đầu tiên:** Đáp án chỉ có thể ở p hoặc p-1.
3. **Luôn thử cả 2 ứng viên:** Điểm gần 0 nhất có thể ở bên trái hoặc bên phải điểm chuyển dấu.

---

## 8. Code

```java
import java.util.*;
import java.io.*;

public class P10_DiemTach {
    public static void main(String[] args) throws IOException {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        PrintWriter pw = new PrintWriter(new BufferedOutputStream(System.out));

        int numTest = Integer.parseInt(br.readLine().trim());
        for (int testCase = 0; testCase < numTest; testCase++) {
            StringTokenizer st = new StringTokenizer(br.readLine().trim());
            int n = Integer.parseInt(st.nextToken());
            int q = Integer.parseInt(st.nextToken());

            long[] sum = new long[n + 1];
            st = new StringTokenizer(br.readLine().trim());
            for (int i = 0; i < n; i++) {
                int x = Integer.parseInt(st.nextToken());
                sum[i + 1] = sum[i] + x;
            }

            for (int query = 0; query < q; query++) {
                st = new StringTokenizer(br.readLine().trim());
                int l = Integer.parseInt(st.nextToken()) - 1; // 0-indexed
                int r = Integer.parseInt(st.nextToken()) - 1;

                long w = sum[r + 1] - sum[l];

                // BS tìm p đầu tiên mà F(p) = 2(S[p+1] - S[l]) - W >= 0
                int lo = l, hi = r - 1;
                int p = r; // mặc định
                while (lo <= hi) {
                    int mid = (lo + hi) / 2;
                    if (2 * (sum[mid + 1] - sum[l]) >= w) {
                        p = mid;
                        hi = mid - 1;
                    } else {
                        lo = mid + 1;
                    }
                }

                long ans = w; // giá trị tối đa có thể
                if (p < r) {
                    ans = Math.min(ans, Math.abs(2 * (sum[p + 1] - sum[l]) - w));
                }
                if (p > l) {
                    ans = Math.min(ans, Math.abs(2 * (sum[p] - sum[l]) - w));
                }
                pw.println(ans);
            }
        }

        pw.flush();
    }
}
```

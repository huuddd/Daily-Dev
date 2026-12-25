# Bài 06 — Hidden Integer (CSES)

> **Nguồn:** CSES Problem Set — Bài tập Interactive
> **Kiến thức liên quan:** Binary Search cơ bản · Interactive Problem · [Bài 03 — Binary Search](03-BinarySearch.md)

---

## 1. Đề bài

Có một số nguyên ẩn `x` (`1 <= x <= 10^9`). Bạn được phép **hỏi tối đa 30 câu**.

Mỗi câu hỏi: chọn số `y`, hệ thống trả lời `YES` nếu `y < x`, `NO` nếu `y >= x`.

Hãy tìm ra `x`.

```
Ví dụ: x = 7

? 3  → YES  (3 < 7)
? 6  → YES  (6 < 7)
? 7  → NO   (7 >= 7, tức 7 = 7)
! 7
```

> Đây là bài **interactive** — chương trình giao tiếp trực tiếp với hệ thống chấm bài.

---

## 2. Thử sức với Brute Force

Hỏi lần lượt: `y = 1, 2, 3, ...` cho tới khi nhận `NO`.

```
? 1 → YES
? 2 → YES
...
? 7 → NO → x = 7
```

**Chi phí:** Tệ nhất hỏi 10^9 câu → **vượt giới hạn 30 câu!**

---

## 3. Hành trình tìm lời giải

### Bước 1 — Nhận xét: Tính đơn điệu của câu trả lời

> Giảng viên: "Nhìn kỹ cấu trúc câu trả lời — khi y còn nhỏ hơn x thì luôn YES, vừa chạm x trở đi thì NO hết. Dãy câu trả lời có tính đơn điệu!"

```
y < x  → YES
y >= x → NO

Khi y tăng dần:
  y = 1: YES  (nếu x > 1)
  y = 2: YES
  ...
  y = x-1: YES
  y = x:   NO   ← điểm chuyển!
  y = x+1: NO
  ...
```

Dãy câu trả lời: `YES YES YES ... YES NO NO NO ...`

Có tính **đơn điệu**: tìm vị trí đầu tiên nhận `NO` → đó chính là `x`.

```mermaid
flowchart LR
    A["y=1 YES"] --> B["y=2 YES"]
    B --> C["... YES"]
    C --> D["y=x-1 YES"]
    D --> E["y=x NO"]
    E --> F["y=x+1 NO"]
    F --> G["... NO"]
    style E fill:#f96,stroke:#333
```

### Bước 2 — Binary Search: Chặt nhị phân trên y

> Giảng viên: "Giống hệt bài Binary Search cơ bản — nhưng thay vì truy cập mảng `a[mid]`, ta **hỏi hệ thống** 'y < x không?'. Bản chất hoàn toàn giống, chỉ khác nguồn thông tin."

```
lo = 1, hi = 10^9, ans = -1

while lo <= hi:
    mid = (lo + hi) / 2
    hỏi "? mid"
    
    nếu trả lời "YES":   // mid < x → x nằm bên phải
        lo = mid + 1
    else:                  // mid >= x → ghi nhận, tìm tiếp bên trái
        ans = mid
        hi = mid - 1

in "! ans"
```

### Bước 3 — Trace chi tiết

```
x = 7 (ẩn), lo = 1, hi = 1.000.000.000
```

**Lần 1:** `lo=1, hi=1.000.000.000`
```
mid = 500.000.000
? 500000000 → YES (500M < 7? Không — nhưng 500M < x? Phải nhìn từ phía hệ thống)
Thực tế: 500.000.000 >= 7 → NO
ans = 500.000.000, hi = 499.999.999
```

**Lần 2:** `lo=1, hi=499.999.999`
```
mid = 250.000.000
? 250000000 → NO
ans = 250.000.000, hi = 249.999.999
```

(Tiếp tục thu hẹp...)

**Sau ~30 lần chặt:**
```
lo=7, hi=7
mid = 7
? 7 → NO
ans = 7, hi = 6
lo > hi → DỪNG
! 7
```

```mermaid
flowchart TD
    A["lo=1, hi=10^9"] --> B["Hoi ? mid"]
    B --> C{"Tra loi?"}
    C -- "YES: mid < x" --> D["lo = mid + 1"]
    C -- "NO: mid >= x" --> E["ans = mid, hi = mid - 1"]
    D --> F["Lap lai"]
    E --> F
    F --> G["lo > hi → In ! ans"]
```

---

## 4. Phân tích độ phức tạp

### Số câu hỏi (quan trọng nhất!)

> Giảng viên: "Mỗi lần chặt, khoảng [lo, hi] giảm đi một nửa. Nên log₂(10^9) ≈ 30 — đúng bằng giới hạn đề bài cho. Đây không phải trùng hợp!"

Mỗi lần chặt, khoảng `[lo, hi]` giảm đi một nửa:

```mermaid
flowchart LR
    A["10^9 phan tu"] --> B["5 x 10^8"]
    B --> C["2.5 x 10^8"]
    C --> D["..."]
    D --> E["1 phan tu"]
    E --> F["Chi 30 buoc!"]
```

```
Ban đầu: hi - lo + 1 = 10^9
Sau 1 lần: 5 × 10^8
Sau 2 lần: 2.5 × 10^8
...
Sau k lần: 10^9 / 2^k

Cần 10^9 / 2^k <= 1
→ 2^k >= 10^9
→ k >= log₂(10^9) ≈ 29.9
→ k = 30
```

**Tối đa 30 câu hỏi** — vừa khít giới hạn đề bài!

> Đây không phải trùng hợp — đề bài cho 30 câu chính vì `log₂(10^9) ≈ 30`. Thấy giới hạn 30 câu hỏi với miền `10^9` → chắc chắn Binary Search.

### Tổng thể

| Thành phần | Chi phí | Giải thích |
|---|---|---|
| Mỗi câu hỏi | O(1) | Hỏi + nhận trả lời |
| Số câu hỏi | log₂(10^9) ≈ 30 | Chặt nhị phân |
| **Tổng** | **O(log(10^9)) = O(30)** | Luôn trong giới hạn |

---

## 5. So sánh tốc độ

| Phương pháp | Số câu hỏi | Kết quả |
|---|---|---|
| Hỏi tuần tự 1, 2, 3, ... | Tối đa 10^9 | ❌ Vượt 30 |
| Binary Search | Tối đa 30 | ✅ Vừa khít |

---

## 6. Liên hệ

- **Bài 03 — Binary Search:** Cùng thuật toán, nhưng bài 03 truy cập mảng, bài này hỏi hệ thống.
- **Interactive Problem:** Dạng bài đặc biệt — cần `flush` output sau mỗi câu hỏi.
- **Nhận diện:** Thấy giới hạn `30 câu hỏi` với miền `10^9` → ngay lập tức nghĩ tới Binary Search.

---

## 7. Bài học rút ra

1. **Interactive + Binary Search:** Thay vì truy cập mảng, ta "hỏi" hệ thống → vẫn áp dụng BS.
2. **Nhận diện từ giới hạn:** `log₂(10^9) ≈ 30` — khi đề cho đúng 30 câu hỏi → gợi ý rõ ràng dùng BS.
3. **Flush output:** Bài interactive bắt buộc phải flush stdout sau mỗi lần in, nếu không hệ thống không nhận được câu hỏi.

---

## 8. Code

```java
import java.util.*;
import java.io.*;

public class P06_HiddenInteger {
    public static void main(String[] args) throws IOException {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        PrintWriter pw = new PrintWriter(new BufferedOutputStream(System.out));

        int lo = 1, hi = 1_000_000_000;
        int ans = -1;

        while (lo <= hi) {
            int mid = lo + (hi - lo) / 2; // tránh overflow
            // Hỏi hệ thống: mid < x ?
            pw.println("? " + mid);
            pw.flush(); // BẮT BUỘC flush cho interactive

            String reply = br.readLine().trim();
            if (reply.equals("YES")) {
                // mid < x → x nằm bên phải
                lo = mid + 1;
            } else {
                // mid >= x → ghi nhận, tìm tiếp bên trái
                ans = mid;
                hi = mid - 1;
            }
        }

        // In đáp án
        pw.println("! " + ans);
        pw.flush();
    }
}
```

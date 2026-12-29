# Buổi 5 — Chặt tam phân (Ternary Search) · 9 Bài tập

> **CP17 · TopAlgo · Tháng 2 · Buổi 5**
> Giảng viên: Đinh Nguyên Khôi

---

## Tổng quan

Ternary Search (chặt tam phân) là kỹ thuật tìm cực trị (min/max) của hàm **unimodal** — hàm có dạng giảm rồi tăng (tìm min) hoặc tăng rồi giảm (tìm max). Mỗi bước chia đoạn thành 3 phần, so sánh f(u) và f(v) để loại 1/3 miền tìm kiếm.

**9 bài tập** dưới đây bao phủ mọi biến thể quan trọng của Ternary Search.

---

## Danh sách bài tập

| # | Bài | Dạng TS | Ý tưởng chính | Độ phức tạp |
|:-:|-----|:-------:|----------------|:-----------:|
| 01 | [Race Time](01-RaceTime/) | Số thực · Tìm min | f(t) = max\_pos - min\_pos là unimodal (hội tụ rồi phân tán) | O(100 × N) |
| 02 | [Devu and his Brother](02-DevuAndHisBrother/) | Số nguyên · Tìm min | Chi phí đưa min(a) ≥ max(b) theo ngưỡng x là hàm lồi | O(60 × (N+M)) |
| 03 | [Martian Programmer](03-MartianProgrammer/) | Số thực · **Tìm max** | work = time × performance, hàm unimodal ngược (tăng rồi giảm) | O(200 × 1) |
| 04 | [G2. Ruler](04-Ruler/) | Interactive · Ternary info | Mỗi query cho 3 kết quả → 3⁷ = 2187 > 998 → đủ 7 query | O(7) |
| 05 | [Consecutive Snakes](05-ConsecutiveSnakes/) | Số nguyên · Tìm min | f(X) = Σ\|s[i] - X - i×L\| là tổng trị tuyệt đối → unimodal | O(60 × N log N) |
| 06 | [Chia luồng mạng](06-ChiaLuongMang/) | Số thực · Tìm min | f(x) = a/(x+1) + b/(c-x+1) là tổng hai hàm lồi → lồi | O(100) |
| 07 | [Vùng phủ sóng](07-VungPhuSong/) | Số nguyên · Tìm min | TS + Two Pointers: tổng k khoảng cách lớn nhất là unimodal | O(60 × N) |
| 08 | [Chia tải](08-ChiaTai/) | Số nguyên · Tìm min | f(x) = ax² + b(n-x)² là parabol lồi, cực tiểu tại x\* = bn/(a+b) | O(60) |
| 09 | [Mức nguyên tố](09-MucNguyenTo/) | Số nguyên · Tìm min | Sàng Eratosthenes + TS trên chỉ số mảng primes[], chi phí bất đối xứng | O(M log log M + 60 × N) |

---

## Chi tiết từng bài

### Bài 1 — Race Time

> **Ternary Search trên số thực — Template chuẩn**

**Đề bài:** Có N vận động viên. VĐV thứ `i` xuất phát tại vị trí `D[i]`, vận tốc `S[i]`. Vị trí tại thời điểm `t`: `P(t) = S[i]×t + D[i]`. Đặt `f(t) = max(P_i(t)) - min(P_i(t))` — khoảng cách giữa người đầu và người cuối. Cuộc đua kéo dài đến `t = K`. Tìm **min f(t)** trong `[0, K]`.

**Lời giải:** Mỗi VĐV di chuyển theo đường thẳng. Ban đầu khoảng cách có thể lớn, nhưng vì vận tốc chênh lệch, những VĐV nhanh đuổi kịp — khoảng cách nhỏ lại (giai đoạn hội tụ). Tới lúc nào đó, VĐV nhanh nhất vượt qua rồi, khoảng cách tăng lên (giai đoạn phân tán). Vì vậy `f(t)` **giảm rồi tăng** — dạng unimodal.

Ta chặt tam phân trên số thực trong `[0, K]`: tính `u = (2lo+hi)/3`, `v = (lo+2hi)/3`, nếu `f(u) > f(v)` thì cực tiểu nằm ở nửa phải → `lo = u`; ngược lại `hi = v`. Lặp 100 lần — sai số còn `K × (2/3)^100 ≈ K × 10⁻¹⁸`, dư sức chính xác cho 6 chữ số thập phân.

**Ví dụ:** N=2, K=10, S=[20,10], D=[0,10]. Tại t=1: VĐV1 ở 20, VĐV2 ở 20 → f(1)=0. Ternary Search hội tụ về t≈1.

**Độ phức tạp:** O(100 × N). Với N=10⁵ → ~10⁷, so với Brute Force O(K/step × N) ≈ 10¹³.

---

### Bài 2 — Devu and his Brother

> **Ternary Search trên số nguyên — Hàm chi phí ngưỡng**

**Đề bài:** Cho hai dãy `a` (N phần tử) và `b` (M phần tử). Mỗi thao tác: chọn một phần tử bất kỳ, tăng 1 hoặc giảm 1. Tìm số thao tác ít nhất để `min(a) ≥ max(b)`.

**Lời giải:** Chọn một ngưỡng `x`: đưa tất cả `a[i] ≥ x` (tăng những cái nhỏ hơn x) và `b[j] ≤ x` (giảm những cái lớn hơn x). Chi phí = `Σmax(0, x - a[i]) + Σmax(0, b[j] - x)`. Mỗi thành phần `max(0, x - a[i])` là hàm lồi (nửa đường thẳng), tổng các hàm lồi vẫn lồi. Khi `x` quá nhỏ, phải kéo nhiều `b[j]` xuống; khi `x` quá lớn, phải đẩy nhiều `a[i]` lên. Điểm cân bằng ở giữa cho chi phí thấp nhất.

Ta chặt tam phân trên số nguyên trong `[0, 10⁹]`. Khác với số thực, trên số nguyên khi `hi - lo ≤ 3` thì brute force duyệt hết các giá trị còn lại (vì chia 3 đoạn nhỏ hơn 1 không có nghĩa).

**Ví dụ:** a=[2,3], b=[3,5]. Với x=3: cost\_a = max(0,3-2)+max(0,3-3) = 1, cost\_b = max(0,3-3)+max(0,5-3) = 2. Tổng = 3 ✓.

**Độ phức tạp:** O(60 × (N+M)). Lưu ý dùng `long` vì chi phí có thể rất lớn.

---

### Bài 3 — Martian Programmer

> **Ternary Search tìm CỰC ĐẠI — So sánh ngược**

**Đề bài:** Lập trình viên trên sao Hỏa, tổng thời gian `H` giờ, chọn ngủ `s` giờ (0 ≤ s ≤ H). Hiệu suất `perf(s)` tăng theo `s` qua 3 đoạn (hàm bậc nhất từng đoạn, đạt 100% khi s ≥ H/3). Khối lượng công việc `work(s) = (H - s) × perf(s) / 100`. Tối đa hóa `work`.

**Lời giải:** Đây là bài toán cân bằng: ngủ nhiều thì hiệu suất cao nhưng ít thời gian làm, ngủ ít thì nhiều thời gian nhưng hiệu suất thấp. Trên mỗi đoạn, `work(s)` là tích hai hàm tuyến tính → hàm bậc 2 (parabol úp). Toàn bộ hàm `work(s)` trên `[0, H]` có dạng **tăng rồi giảm** → dùng Ternary Search tìm **cực đại**.

Khi tìm cực đại, **đảo dấu so sánh**: nếu `work(u) < work(v)` thì cực đại ở phía v → `lo = u`; ngược lại `hi = v`. Đây là điểm khác biệt duy nhất so với tìm cực tiểu.

Lặp 200 lần cho chắc (hàm có nhiều đoạn, cần chính xác hơn).

**Ví dụ:** H=24, A=75. Tại s=0: work=0. Tại s=4 (H/6): perf=75%, work=20×0.75=15. Tại s=8 (H/3): perf=100%, work=16×1=16. TS tìm ra s≈7.2 cho work≈16.8.

**Độ phức tạp:** O(200 × 1) — hàm perf tính O(1).

---

### Bài 4 — G2. Ruler (hard version)

> **Interactive — Khai thác thông tin ternary**

**Đề bài:** Thước kẻ bí mật thiếu số `x` (2 ≤ x ≤ 999). Khi đo chiều dài `y`: nếu `y < x` trả đúng `y`, nếu `y ≥ x` trả `y+1`. Query `? a b` → diện tích đo được = `measure(a) × measure(b)`. Tìm `x` trong **≤ 7 query**.

**Lời giải:** Binary Search mỗi query cho 1 bit (đúng/sai), cần `log₂(998) ≈ 10` query > 7, không đủ. Nhưng query `? a b` cho **3 kết quả phân biệt**:
- Cả `a, b < x`: diện tích = `a × b`
- Đúng một trong `a, b ≥ x`: diện tích = `a × (b+1)` hoặc `(a+1) × b`
- Cả `a, b ≥ x`: diện tích = `(a+1) × (b+1)`

Ba kết quả luôn phân biệt vì `a×b < a×(b+1) < (a+1)×(b+1)`. Mỗi query cho ~1.58 bit thông tin → `3⁷ = 2187 > 998` → đủ 7 query.

Thuật toán: chia `[lo, hi]` thành 3 phần bằng 2 mốc `a = lo + (hi-lo)/3`, `b = hi - (hi-lo)/3`. Query `? a b`, dựa vào kết quả: nếu = `a×b` → x > b → `lo = b+1`; nếu = `(a+1)×(b+1)` → x ≤ a → `hi = a`; còn lại → `a < x ≤ b` → `lo = a+1, hi = b`. Miền giảm từ 998 → 333 → 111 → 37 → 13 → 5 → 2 → 1.

**Độ phức tạp:** O(7) query. Nhớ `System.out.flush()` sau mỗi query!

---

### Bài 5 — Consecutive Snakes

> **Ternary Search trên tổng trị tuyệt đối**

**Đề bài:** Có N con rắn, mỗi con dài L, hiện ở vị trí `S[i]`. Xếp lại thành hàng liên tiếp không khoảng trống: `[X, X+L], [X+L, X+2L], ...`, toàn bộ nằm trong đoạn `[A, B]`. Tìm tổng quãng đường di chuyển nhỏ nhất.

**Lời giải:** Phải gán rắn nào vào slot nào? Theo bất đẳng thức sắp xếp lại (rearrangement inequality), thứ tự tối ưu là **sort rồi gán theo thứ tự**. Sau khi sort, rắn thứ `i` cần di chuyển đến vị trí `X + i×L`. Chi phí = `Σ|S[i] - (X + i×L)|`.

Biến đổi đại số: đặt `c[i] = S[i] - i×L`, thì chi phí = `Σ|c[i] - X|`. Đây là **tổng khoảng cách tuyệt đối** — luôn lồi, cực tiểu tại trung vị của `c[]`. Nhưng X bị ràng buộc trong `[A, B - N×L]` nên cực tiểu có thể không tại trung vị → Ternary Search trên X trong miền hợp lệ.

**Ví dụ:** N=3, L=4, A=11, B=23, S=[10,11,30]. Sort → S=[10,11,30]. c = [10-0, 11-4, 30-8] = [10, 7, 22]. X ∈ [11, 23-12] = [11, 11]. Chỉ có X=11 → cost = |10-11|+|7-11|+|22-11| = 1+4+11 = 16.

**Độ phức tạp:** O(N log N) sort + O(60 × N) ternary search.

---

### Bài 6 — Chia luồng mạng

> **Ternary Search trên số thực — Hàm phân thức lồi**

**Đề bài:** Hai máy chủ chia sẻ băng thông `c`. Cấp `x` cho máy 1, `c-x` cho máy 2. Tổng độ trễ `f(x) = a/(x+1) + b/(c-x+1)`. Tìm min, làm tròn đến số nguyên gần nhất.

**Lời giải:** Gọi `f(x) = a/(x+1) + b/(c-x+1)`. Khi tăng `x` một lượng dương cố định, phần độ trễ của máy thứ nhất giảm nhưng mức giảm ngày càng nhỏ (vì `a/(x+1)` giảm chậm dần — đạo hàm `-a/(x+1)²` có trị tuyệt đối giảm); phần độ trễ của máy thứ hai tăng và mức tăng ngày càng lớn (vì `b/(c-x+1)` tăng nhanh dần). Vì vậy mức thay đổi của tổng độ trễ tăng dần, hàm giảm rồi tăng trên đoạn.

Chứng minh chặt: `f''(x) = 2a/(x+1)³ + 2b/(c-x+1)³ > 0` ∀x ∈ [0,c] → f **lồi chặt**.

Ta chặt tam phân trên số thực trong `[0, c]`: nếu `f(m₁) ≤ f(m₂)` thì giữ `[lo, m₂]`; ngược lại giữ `[m₁, hi]`. Lặp 100-120 lần. Tính giá trị tại trung điểm cuối cùng và làm tròn bằng `Math.round()`. Ràng buộc cách ngưỡng làm tròn giúp kết quả nguyên ổn định.

**Ví dụ:** a=1, b=1, c=2. f(x)=1/(x+1)+1/(3-x). f'(x)=0 → x=1 (đối xứng). f(1)=1/2+1/2=1 → output 1.

**Độ phức tạp:** O(100) mỗi test — hàm f tính O(1).

---

### Bài 7 — Vùng phủ sóng

> **Ternary Search + Two Pointers**

**Đề bài:** Có `n` thiết bị tại tọa độ `a[i]`. Đặt trạm phát sóng tại `x`. Sắp xếp khoảng cách `|a[i]-x|` giảm dần, chi phí = tổng `k` khoảng cách lớn nhất. Tìm chi phí nhỏ nhất.

**Lời giải:** Đặt trạm ở rất xa bên trái — tất cả thiết bị đều xa → chi phí lớn. Di chuyển trạm vào giữa cụm → khoảng cách giảm → chi phí giảm. Tiếp tục di chuyển sang phải quá xa → chi phí lại tăng. Mỗi hàm `|a[i]-x|` là hàm chữ V (lồi), tổng các hàm chữ V vẫn lồi, và tổng `k` phần tử lớn nhất cũng giữ tính lồi → **Ternary Search**.

Tính `f(x)` hiệu quả: sau khi sort `a[]` tăng dần, `k` khoảng cách lớn nhất nằm ở **hai đầu mảng** (xa nhất bên trái hoặc bên phải). Dùng **two pointers**: `lo_ptr = 0, hi_ptr = n-1`, mỗi lần so sánh `|a[lo_ptr]-x|` và `|a[hi_ptr]-x|`, lấy cái lớn hơn, lặp `k` lần. Mỗi lần tính f(x) chỉ O(k) thay vì O(N log N) nếu sort lại.

**Ví dụ:** n=4, k=2, a=[0,2,7,10]. Đặt x=5: khoảng cách = [5,3,2,5] → hai lớn nhất = 5+5 = 10. TS tìm ra x=5 tối ưu.

**Độ phức tạp:** O(N log N) sort + O(60 × k) ternary search.

---

### Bài 8 — Chia tải

> **Ternary Search trên số nguyên — Hàm bậc hai**

**Đề bài:** Có `n` kiện hàng chia cho hai máy. Máy 1 xử lý `x` kiện (chi phí `a×x²`), máy 2 xử lý `n-x` kiện (chi phí `b×(n-x)²`). Tìm tổng điện năng nhỏ nhất.

**Lời giải:** `f(x) = ax² + b(n-x)²` là hàm bậc hai với hệ số bậc 2 = `a+b > 0` → parabol hướng lên → **lồi chặt**. Cực tiểu liên tục tại `x* = bn/(a+b)` (đạo hàm = 0). Nhưng `x` phải nguyên nên cần kiểm tra `⌊x*⌋` và `⌈x*⌉`.

Thay vì tính trực tiếp (dễ sai do chia số nguyên), dùng Ternary Search trên số nguyên `[0, n]` an toàn hơn. Khi `hi - lo ≤ 3` → brute force duyệt nốt.

Phân tích hiệu quả hơn: `f(x+1) - f(x) = (2a+2b)×x + (a+b-2bn)` tăng dần theo x (vì hệ số `2(a+b) > 0`) → chênh lệch liên tiếp đơn điệu tăng → hàm unimodal.

**Ví dụ:** n=10, a=2, b=3. x*=3×10/(2+3)=6. f(6)=2×36+3×16=120. f(5)=2×25+3×25=125. f(7)=2×49+3×9=125. → min tại x=6.

**Độ phức tạp:** O(60) — hàm f tính O(1). Chú ý dùng `long` vì n lên tới 10¹⁸.

---

### Bài 9 — Mức nguyên tố

> **Sàng Eratosthenes + Ternary Search trên chỉ số**

**Đề bài:** Có `n` viên pin, mức năng lượng `a[i]`. Đưa tất cả về cùng mức `p` (p nguyên tố ≤ m). Chi phí: tăng năng lượng tốn `(p-a[i])²`, **giảm năng lượng tốn gấp đôi**: `2×(a[i]-p)²`.

**Lời giải:** Nếu `p` là số thực, chi phí của mỗi viên pin là hai nửa parabol ghép tại `a[i]` — phần bên trái dốc gấp đôi (hệ số 2). Mỗi hàm thành phần **lồi**, tổng các hàm lồi vẫn **lồi**. Do chi phí giảm gấp đôi chi phí tăng, cực tiểu **lệch về bên phải** so với trung bình (nghiêng về phía tăng vì tăng rẻ hơn).

Vì dãy nguyên tố **tăng dần**, nếu hàm liên tục `g(x)` lồi trên số thực, thì dãy `g(prime[0]), g(prime[1]), ...` cũng giảm rồi tăng (unimodal trên chỉ số). Ta **chặt tam phân trên chỉ số** của mảng primes[] — không phải trên giá trị!

Thuật toán 3 bước: (1) Sàng Eratosthenes tìm mọi prime ≤ m. (2) Với mỗi chỉ số `id`, tính `cost(id) = Σ chi_phí(a[i], primes[id])`. (3) TS trên chỉ số `[0, numPrime-1]`.

**Ví dụ:** n=3, m=20, a=[4,10,15]. Primes=[2,3,5,7,11,13,17,19]. cost(p=7)=9+18+128=155, cost(p=11)=49+1+32=82 (min), cost(p=13)=81+9+8=98. TS hội tụ về index 4 (p=11).

**Độ phức tạp:** O(M log log M) sàng + O(60 × N) ternary search mỗi test. Với M=10⁶ → sàng ~10⁶, π(10⁶)=78498 primes nhưng TS chỉ kiểm tra ~60 cái.

---

## Tổng hợp kỹ thuật

### 1. Hai dạng Ternary Search

| Dạng | Miền | Điều kiện dừng | Bài áp dụng |
|:-----|:----:|:--------------:|:-----------:|
| **Số thực** | lo, hi ∈ ℝ | Lặp 100-200 lần cố định | 01, 03, 06 |
| **Số nguyên** | lo, hi ∈ ℤ | `hi - lo > 3` rồi brute force | 02, 05, 07, 08, 09 |

### 2. Tìm min vs Tìm max

| Mục tiêu | So sánh | Loại bỏ | Bài |
|:--------:|:-------:|:-------:|:---:|
| **Tìm min** | f(u) > f(v) → lo = u | Loại phần trái | 01, 02, 05, 06, 07, 08, 09 |
| **Tìm max** | f(u) < f(v) → lo = u | **Đảo ngược** | 03 |

### 3. Nhận biết hàm unimodal

| Dấu hiệu | Giải thích | Ví dụ |
|:---------:|:----------:|:-----:|
| Tổng trị tuyệt đối Σ\|a[i] - x\| | Luôn lồi, min tại trung vị | Bài 02, 05 |
| Hàm bậc hai dương ax² + bx + c (a>0) | Parabol hướng lên → lồi | Bài 08, 09 |
| Tổng hàm lồi | Tổng các hàm lồi vẫn lồi | Bài 02, 06 |
| f'' > 0 trên toàn miền | Định nghĩa toán học của lồi | Bài 06 |
| Trực giác: "quá ít → tệ, quá nhiều → tệ" | Có điểm cân bằng ở giữa | Bài 01, 07, 08 |

### 4. Kỹ thuật kết hợp

| Kỹ thuật | Kết hợp với TS | Bài |
|:--------:|:--------------:|:---:|
| Two Pointers | Tính f(x) hiệu quả | 07 |
| Sàng Eratosthenes | Tiền xử lý miền TS | 09 |
| Interactive I/O | TS trên truy vấn | 04 |
| Sort + biến đổi đại số | Đơn giản hóa f(x) | 05 |

---

## Template chuẩn

### Ternary Search trên số thực (tìm min)

```java
double lo = LEFT, hi = RIGHT;
for (int i = 0; i < 100; i++) {
    double u = (2.0 * lo + hi) / 3.0;
    double v = (lo + 2.0 * hi) / 3.0;
    if (f(u) > f(v)) lo = u;
    else hi = v;
}
System.out.printf("%.6f%n", f(lo));
```

### Ternary Search trên số nguyên (tìm min)

```java
long lo = LEFT, hi = RIGHT;
while (hi - lo > 3) {
    long u = lo + (hi - lo) / 3;
    long v = hi - (hi - lo) / 3;
    if (f(u) > f(v)) lo = u + 1;
    else hi = v - 1;
}
long ans = Long.MAX_VALUE;
for (long x = lo; x <= hi; x++)
    ans = Math.min(ans, f(x));
```

### Ternary Search tìm max (đảo so sánh)

```java
// Chỉ thay dấu so sánh
if (f(u) < f(v)) lo = u;  // ngược lại!
else hi = v;
```

---

## Mẹo & Lưu ý quan trọng

### Từ giảng viên

> 👨‍🏫 "Chặt tam phân giống chặt nhị phân, nhưng thay vì hàm đơn điệu thì nó xử lý hàm lồi — hàm giảm rồi tăng. Mỗi bước loại 1/3 thay vì 1/2."

> 👨‍🏫 "Trên số thực, lặp 100 lần là đủ chính xác. Trên số nguyên, khi đoạn còn nhỏ (< 5 phần tử) thì brute force nốt."

> 👨‍🏫 "Muốn tìm max thì chỉ cần đảo dấu so sánh — logic hoàn toàn tương tự."

> 👨‍🏫 "Khi thấy bài yêu cầu tối ưu một đại lượng mà hàm mục tiêu không đơn điệu nhưng có dạng lồi → nghĩ ngay Ternary Search."

### Bẫy thường gặp

| Bẫy | Hậu quả | Cách tránh |
|:----|:--------|:-----------|
| Dùng `int` thay `long` | Tràn số khi a[i] ≤ 10⁹ | Luôn dùng `long` cho chi phí |
| TS số nguyên dừng sai | WA do bỏ sót cực trị | Khi `hi-lo ≤ 3` → brute force |
| Quên `flush()` trong interactive | TLE/RE | `System.out.flush()` sau mỗi query |
| Nhầm min/max → sai so sánh | WA | Tìm min: `f(u) > f(v) → lo = u`. Tìm max: đảo. |
| Quên sort trước TS | Hàm f(x) không còn unimodal | Sort đầu vào khi cần (bài 05, 07) |
| Quên làm tròn kết quả | WA | Đọc kỹ output format, dùng `Math.round()` |

---

## Cấu trúc thư mục

```
solution/
├── README.md           ← file này
├── 01-RaceTime/
│   ├── RaceTime.md     ← lời giải chi tiết
│   └── index.html      ← minh họa tương tác
├── 02-DevuAndHisBrother/
│   ├── DevuAndHisBrother.md
│   └── index.html
├── 03-MartianProgrammer/
│   ├── MartianProgrammer.md
│   └── index.html
├── 04-Ruler/
│   ├── Ruler.md
│   └── index.html
├── 05-ConsecutiveSnakes/
│   ├── ConsecutiveSnakes.md
│   └── index.html
├── 06-ChiaLuongMang/
│   ├── ChiaLuongMang.md
│   └── index.html
├── 07-VungPhuSong/
│   ├── VungPhuSong.md
│   └── index.html
├── 08-ChiaTai/
│   ├── ChiaTai.md
│   └── index.html
└── 09-MucNguyenTo/
    ├── MucNguyenTo.md
    └── index.html
```

Mỗi bài gồm:
- **`.md`** — Lời giải chi tiết theo phong cách giảng viên (Socratic flow)
- **`index.html`** — Minh họa tương tác 3 tab (Mô phỏng 5 phase / Mã giả / Lời giải)

Code Java tương ứng: `../src-Java/P01_RaceTime.java` → `P09_MucNguyenTo.java`

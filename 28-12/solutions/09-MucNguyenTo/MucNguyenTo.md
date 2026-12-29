# Bài 9 — Mức nguyên tố

> Sàng Eratosthenes + Ternary Search trên chỉ số nguyên tố

---

## 1. Đề bài

Có `n` viên pin, viên thứ `i` có mức năng lượng `a[i]`. Tất cả pin cần đưa về **cùng mức năng lượng** `p`, trong đó `p` phải là một **số nguyên tố** không vượt quá `m`.

Chi phí của mỗi viên pin:
- Nếu `p < a[i]` (giảm năng lượng — **lãng phí**): chi phí = `2 × (a[i] - p)²`
- Nếu `p ≥ a[i]` (tăng năng lượng — **nạp thêm**): chi phí = `(p - a[i])²`

**Hỏi:** Tổng chi phí nhỏ nhất?

> ⚠️ **Lưu ý:** Giảm năng lượng tốn **gấp đôi** so với tăng! Đây là điểm bất đối xứng quan trọng.

### Ví dụ

```
Test 1: n=3, m=20, a = [4, 10, 15]
  Primes ≤ 20: [2, 3, 5, 7, 11, 13, 17, 19]

  p=7:  cost = (7-4)² + 2·(10-7)² + 2·(15-7)² = 9 + 18 + 128 = 155
  p=11: cost = (11-4)² + (11-10)² + 2·(15-11)² = 49 + 1 + 32 = 82 ← min
  p=13: cost = (13-4)² + (13-10)² + 2·(15-13)² = 81 + 9 + 8 = 98

  → Đáp án: 82

Test 2: n=1, m=2, a = [100]
  Primes ≤ 2: [2]
  p=2: cost = 2·(100-2)² = 2·9604 = 19208
  → Đáp án: 19208

Test 3: n=3, m=13, a = [7, 7, 7]
  p=7: cost = 0 + 0 + 0 = 0
  → Đáp án: 0
```

---

## 2. Phân tích Brute Force

Duyệt tất cả số nguyên tố `p ≤ m`, tính tổng chi phí:

```
sàng nguyên tố → danh sách primes[]
ans = INF
for each p in primes (p ≤ m):
    cost = 0
    for i: 0 → n-1:
        d = a[i] - p
        if d > 0:
            cost += 2 * d * d    // giảm → x2
        else:
            cost += d * d        // tăng
    ans = min(ans, cost)
```

| Thành phần | Chi phí |
|:----------:|:-------:|
| Sàng nguyên tố | O(M log log M) |
| Duyệt mọi prime × n | O(π(M) × N) |
| **Tổng** | **O(M log log M + π(M) × N)** |

Với M = 10⁶ → π(M) ≈ 78498 số nguyên tố, N = 2×10⁵ → 78498 × 200000 ≈ 1.6 × 10¹⁰ → **TLE**.

---

## 3. Nhận xét mấu chốt — Hàm lồi trên dãy nguyên tố

> 🎯 **Nhận xét:** Nếu cho phép `p` là số thực, chi phí của mỗi viên pin là **hai nửa parabol ghép tại `a[i]`** — phần bên trái dốc gấp đôi (vì hệ số 2). Mỗi hàm thành phần **lồi**, tổng các hàm lồi vẫn **lồi**.

> 💡 **Tại sao lấy mẫu trên nguyên tố vẫn giữ tính lồi?** Vì dãy nguyên tố **tăng dần**, nếu hàm liên tục `g(x)` lồi trên số thực, thì dãy `g(prime[0]), g(prime[1]), ...` cũng giảm rồi tăng (unimodal). Ta **chặt tam phân trên chỉ số** của dãy nguyên tố!

> 👨‍🏫 **Giảng viên:** "Chú ý ở đây ta chặt tam phân trên chỉ số, không phải trên giá trị. Mỗi lần tính hàm phải lấy giá trị nguyên tố tương ứng ra."

---

## 4. Thuật toán

### Bước 1 — Sàng Eratosthenes

```
isPrime[0..M] = true
isPrime[0] = isPrime[1] = false
for i: 2 → √M:
    if isPrime[i]:
        for j: i*i → M step i:
            isPrime[j] = false

primes = [i for i: 2→M if isPrime[i]]
```

### Bước 2 — Xác định phạm vi

```
numPrime = upper_bound(primes, m) - primes.begin()
// Chỉ dùng primes[0..numPrime-1]
```

### Bước 3 — Ternary Search trên chỉ số

```
function calc(id):
    p = primes[id]
    cost = 0
    for i: 0 → n-1:
        d = a[i] - p
        if d > 0:
            cost += 2 * d * d
        else:
            cost += d * d
    return cost

lo = 0, hi = numPrime - 1

while hi - lo > 3:
    u = lo + (hi - lo) / 3
    v = hi - (hi - lo) / 3

    if calc(u) <= calc(v):
        hi = v - 1
    else:
        lo = u + 1

ans = calc(lo)
for id = lo+1 → hi:
    ans = min(ans, calc(id))
```

> ⚠️ **Sai lầm thường gặp:** Chặt tam phân trên **giá trị** của p thay vì **chỉ số**. Điều này sai vì các số nguyên tố không phân bố đều — ta cần chặt trên index trong mảng primes[].

---

## 5. Mã giả Java

```java
// Sàng Eratosthenes
boolean[] isPrime = new boolean[MAX + 1];
Arrays.fill(isPrime, true);
isPrime[0] = isPrime[1] = false;
for (int i = 2; i * i <= MAX; i++)
    if (isPrime[i])
        for (int j = i * i; j <= MAX; j += i)
            isPrime[j] = false;

List<Integer> primes = new ArrayList<>();
for (int i = 2; i <= MAX; i++)
    if (isPrime[i]) primes.add(i);

// Mỗi test
int numPrime = upperBound(primes, m);

long calc(int id) {
    long p = primes.get(id), cost = 0;
    for (int i = 0; i < n; i++) {
        long d = a[i] - p;
        cost += d > 0 ? 2 * d * d : d * d;
    }
    return cost;
}

// Ternary search trên chỉ số
long lo = 0, hi = numPrime - 1;
while (hi - lo > 3) {
    long u = lo + (hi - lo) / 3;
    long v = hi - (hi - lo) / 3;
    if (calc(u) <= calc(v)) hi = v - 1;
    else lo = u + 1;
}
long ans = calc(lo);
for (long x = lo + 1; x <= hi; x++)
    ans = Math.min(ans, calc(x));
```

---

## 6. Trace minh họa

```
n=3, m=20, a = [4, 10, 15]
Primes ≤ 20: [2, 3, 5, 7, 11, 13, 17, 19]  (numPrime = 8)
Indices:      [0, 1, 2, 3,  4,  5,  6,  7]

lo=0, hi=7

--- Bước 1 ---
  u = 0 + (7-0)/3 = 2  → p=5
  v = 7 - (7-0)/3 = 5  → p=13

  calc(2): p=5
    pin 4: d=-1 → 1
    pin 10: d=5 → 2·25 = 50
    pin 15: d=10 → 2·100 = 200
    cost = 251

  calc(5): p=13
    pin 4: d=-9 → 81
    pin 10: d=-3 → 9
    pin 15: d=2 → 2·4 = 8
    cost = 98

  calc(2)=251 > calc(5)=98 → lo = 3

--- Bước 2 ---
  lo=3, hi=7
  u = 3 + (7-3)/3 = 4  → p=11
  v = 7 - (7-3)/3 = 6  → p=17

  calc(4): p=11
    pin 4: d=-7 → 49
    pin 10: d=-1 → 1
    pin 15: d=4 → 2·16 = 32
    cost = 82

  calc(6): p=17
    pin 4: d=-13 → 169
    pin 10: d=-7 → 49
    pin 15: d=2 → 2·4 = 8  (Sai! d=-2 → 4)
    Sửa: pin 15: d=15-17=-2 → 4
    cost = 169 + 49 + 4 = 222

  calc(4)=82 < calc(6)=222 → hi = 5

--- hi - lo = 2 → brute force [3,4,5] ---
  calc(3): p=7 → 9 + 18 + 128 = 155
  calc(4): p=11 → 49 + 1 + 32 = 82 ← min
  calc(5): p=13 → 81 + 9 + 8 = 98

→ ans = 82 ✓ (tại p = 11)
```

---

## 7. Phân tích độ phức tạp

| Thành phần | Chi phí |
|:----------:|:-------:|
| Sàng Eratosthenes | O(M log log M) — chạy 1 lần |
| upper_bound | O(log π(M)) |
| Ternary Search | O(log π(M)) lần lặp |
| Mỗi lần tính calc | O(N) |
| **Tổng mỗi test** | **O(N · log π(M))** |
| **Tổng chung** | **O(M log log M + T · N · log π(M))** |

Với M = 10⁶, π(M) ≈ 78498 → log ≈ 17, N = 2×10⁵ → mỗi test ≈ 3.4 × 10⁶ → rất nhanh.

---

## 8. So sánh tốc độ

| Phương pháp | Độ phức tạp mỗi test | N=2×10⁵, M=10⁶ |
|:-----------:|:--------------------:|:---:|
| Brute Force | O(π(M) × N) | ~ 1.6 × 10¹⁰ → TLE |
| **Ternary Search** | **O(N · log π(M))** | ~ 3.4 × 10⁶ ✓ |

---

## 9. Liên hệ

- **Sàng Nguyên Tố** (T2 Buổi 3): Sàng Eratosthenes — kỹ thuật tiên quyết cho bài này.
- **Chia tải** (Bài 8): Cùng pattern ternary search trên số nguyên với hàm bậc hai lồi, brute force đoạn nhỏ cuối.
- **Devu and his Brother** (Bài 2): Cùng ý tưởng "vạch mức" — ở đây mức năng lượng `p` đóng vai trò tương tự ngưỡng `x` trong bài Devu, nhưng bị ràng buộc phải là **số nguyên tố**.

> 💡 **Bài học:** Khi hàm mục tiêu lồi trên số thực, lấy mẫu trên một dãy con **tăng dần** (như dãy nguyên tố) vẫn giữ tính unimodal → vẫn dùng được Ternary Search trên **chỉ số** của dãy con đó.

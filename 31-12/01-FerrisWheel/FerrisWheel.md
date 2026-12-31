# Ferris Wheel — Ghép cặp tham lam

> **Nguồn:** CSES Problem Set
> **Kỹ thuật:** Greedy + Two Pointers
> **Độ khó ước lượng:** ~1200 Codeforces

---

## 1. Đề bài

Có `N` trẻ em muốn chơi đu quay. Mỗi gondola chứa **tối đa 2 trẻ** và tổng cân nặng không vượt quá `X`. Cho cân nặng `W[i]` của từng trẻ.

**Hỏi:** Số gondola tối thiểu cần dùng?

**Giới hạn:** `1 ≤ N ≤ 2×10⁵`, `1 ≤ X ≤ 10⁹`

**Ví dụ:**
```
Input:  N=4, X=10, W = [7, 2, 3, 9]
Output: 3
```

---

## 2. Phân tích — Brute Force

Cách đơn giản: thử mọi cách ghép cặp 2 trẻ, chọn cách dùng ít gondola nhất.

| Thành phần | Chi phí |
|:----------:|:-------:|
| Thử mọi cách ghép | O(N!) |
| **Tổng** | **O(N!)** |

> 💡 **Tại sao chậm?** N = 200,000 → N! là con số thiên văn. Phải có cách ghép thông minh hơn.

---

## 3. Nhận xét mấu chốt

> 👨‍🏫 **Giảng viên:** "Gợi ý cho mọi người: quyết định ở trong đây hay không là những đứa mập chứ không phải những đứa ốm."

> 🎯 **Nhận xét 1:** Nếu sắp xếp tăng dần theo cân nặng, đứa **mập nhất** quyết định — nếu nó không ghép được với **đứa ốm nhất**, thì nó không ghép được với bất kỳ ai → phải ở riêng.

> 🎯 **Nhận xét 2:** Tại sao ghép ốm nhất với mập nhất chứ không ghép "lớn nhất có thể"?

> 👨‍🏫 **Giảng viên:** "Có thể phản xạ của một số bạn sẽ bảo: 8 ghép với 1 cũng được, ghép với 2 cũng được, thì thôi tui cứ cho 8 ghép với lại thằng lớn nhất có thể (tức là 2). Nhưng mọi người hãy nhìn nha — nếu để dành thằng 1 thì cũng ghép với mấy thằng nhỏ hơn 8 thôi. Thật ra để dành thằng 1 cho mấy thằng kia cũng như không!"

> 💡 **Tại sao tham lam đúng?** Đứa ốm nhất nếu không ghép với đứa mập nhất thì cũng chỉ ghép được với đứa **bé hơn** mập nhất → không tiết kiệm thêm gì. Cho nên **cứ mạnh dạn ghép ốm nhất với mập nhất**.

---

## 4. Thuật toán tối ưu — Two Pointers

```
Sắp xếp W tăng dần

l = 0, r = N-1    // l = ốm nhất, r = mập nhất
ans = 0

while l <= r:
    ans++                    // dùng 1 gondola
    if W[l] + W[r] <= X:     // ghép được 2 đứa
        l++                  // ốm nhất đã xếp
    r--                      // mập nhất đã xếp (dù ghép hay ở riêng)
```

> 💡 **Tại sao dùng hai con trỏ?** `l` luôn chỉ vào đứa ốm nhất chưa xếp, `r` chỉ vào đứa mập nhất chưa xếp. Mỗi bước hoặc ghép 2 đứa (l++, r--) hoặc mập nhất ở riêng (r--). Khi `l > r` → tất cả đã được xếp.

---

## 5. Trace minh họa

```
Input: N=4, X=10, W = [7, 2, 3, 9]
Sắp xếp: [2, 3, 7, 9]

Bước 1: l=0, r=3 → W[0]+W[3] = 2+9 = 11 > 10 → 9 ở riêng → ans=1, r=2
Bước 2: l=0, r=2 → W[0]+W[2] = 2+7 = 9 ≤ 10  → ghép (2,7) → ans=2, l=1, r=1
Bước 3: l=1, r=1 → l==r → 3 ở riêng → ans=3, r=0
Bước 4: l=1, r=0 → l > r → dừng

→ Kết quả: 3 gondola
```

| Bước | l | r | W[l] + W[r] | So sánh | Hành động | ans |
|:----:|:-:|:-:|:-----------:|:-------:|:---------:|:---:|
| 1 | 0 | 3 | 2 + 9 = 11 | > 10 | 9 ở riêng | 1 |
| 2 | 0 | 2 | 2 + 7 = 9 | ≤ 10 | Ghép (2,7) | 2 |
| 3 | 1 | 1 | 3 (một mình) | — | 3 ở riêng | 3 |

---

## 6. Phân tích độ phức tạp

| Thành phần | Chi phí |
|:----------:|:-------:|
| Sort | O(N log N) |
| Two Pointers | O(N) |
| **Tổng** | **O(N log N)** |

**Bộ nhớ:** O(N) — chỉ lưu mảng cân nặng.

---

## 7. Bảng so sánh

| Tiêu chí | Brute Force | Two Pointers |
|:--------:|:-----------:|:------------:|
| Thời gian | O(N!) | O(N log N) |
| Ý tưởng | Thử mọi cách ghép | Mập + ốm |
| Triển khai | Phức tạp | Đơn giản |

---

## 8. Bài học rút ra

> 🎯 **Mẫu "Ghép cặp hai đầu":** Sort → hai con trỏ l, r → thử ghép hai đầu → nếu được thì cả hai tiến, không được thì đầu "khó" bị loại.

> 💡 **Liên hệ:** Dạng bài này xuất hiện lại ở Friend and Restaurant (ghép giàu-nghèo) và nhiều bài Greedy khác trên Codeforces.

---

## 📎 Code tham khảo

- [FerrisWheel.cpp](../../../src/T2-B6/FerrisWheel.cpp) *(C++ — Two Pointers)*

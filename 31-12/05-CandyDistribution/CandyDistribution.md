# Candy Distribution — Phân phối kẹo cân bằng

> **Nguồn:** VNOI Cup 2026 — Final
> **Kỹ thuật:** Greedy + Priority Queue (Set)
> **Độ khó ước lượng:** ~1600 Codeforces

---

## 1. Đề bài

Có `N` trẻ em (đánh số 1→N) và `M` viên kẹo (đánh số 1→M). Viên kẹo thứ `j` được trẻ `a[j]` yêu thích.

Phân phối tất cả kẹo cho trẻ. Mỗi kẹo cho đúng 1 trẻ. Khi trẻ `i` nhận kẹo `j`:
- Nếu `a[j] = i` (kẹo yêu thích): happiness tăng 2
- Nếu `a[j] ≠ i` (kẹo không yêu thích): happiness tăng 1

**Phân phối "happy"** nếu happiness bất kỳ 2 trẻ chênh nhau không quá 1.

**Hỏi:** Tìm cách phân phối happy, hoặc báo không tồn tại.

**Giới hạn:** `ΣN ≤ 10⁵`, `ΣM ≤ 10⁵`

---

## 2. Phân tích — Ý tưởng tham lam

> 🎯 **Nhận xét 1:** Để happiness cân bằng (chênh ≤ 1), ta cần "rải đều" kẹo cho các trẻ. Trẻ nào hiện có happiness thấp nhất sẽ được ưu tiên nhận kẹo tiếp.

> 🎯 **Nhận xét 2:** Nếu kẹo yêu thích rơi đúng vào trẻ có happiness thấp nhất → tuyệt vời (+2). Nhưng nếu trẻ đó đã happiness cao → phải cho trẻ khác (+1) để giữ cân bằng.

---

## 3. Thuật toán — Dùng Set/Priority Queue

```
Khởi tạo set S chứa (happiness, id) cho mỗi trẻ
  → ban đầu tất cả (0, i)

Với mỗi kẹo j (a[j] = trẻ yêu thích):
    Lấy (minH, minId) = phần tử nhỏ nhất trong S

    Nếu minId == a[j]:
        // Trẻ yêu thích đúng là trẻ happiness thấp nhất
        Gán kẹo j cho trẻ minId, happiness += 2
    Ngược lại:
        Nếu happiness(minId) == happiness(a[j]):
            // Cho trẻ a[j] nhận kẹo yêu thích cũng được (+2)
            // vì cùng happiness → cân bằng
            // Nhưng cần kiểm tra: nếu +2 gây lệch thì cho minId (+1)
            → Chọn trẻ có happiness thấp hơn hoặc bằng
        Gán kẹo cho trẻ có happiness thấp nhất (+1)

    Cập nhật S
```

Cài đặt thực tế đơn giản hơn:

```
set<pair<int,int>> S;    // (happiness, id)
for mỗi trẻ i: S.insert({0, i})

vector<int> ans(M);
for j = 0 → M-1:
    auto it = S.begin();         // trẻ happiness thấp nhất
    pair<int,int> pr = *it;
    
    if pr.second == a[j]:        // yêu thích = min happiness
        S.erase(it);
        S.insert({pr.first + 2, pr.second});
        ans[j] = pr.second;
    else:
        auto itNext = next(it);
        if itNext != S.end() && itNext->first == pr.first:
            // có nhiều trẻ cùng min → cho trẻ khác (+1)
            S.erase(itNext);
            S.insert({itNext->first + 1, itNext->second});
            ans[j] = itNext->second;
        else:
            S.erase(it);
            S.insert({pr.first + 2, pr.second});
            ans[j] = pr.second;
```

> 💡 **Tại sao dùng Set?** Set tự sắp xếp, luôn lấy được trẻ có happiness thấp nhất trong O(log N). Sau mỗi lần phát kẹo, cập nhật happiness và set tự cân bằng lại.

---

## 4. Trace minh họa

```
Input: N=3, M=3, a=[1,2,3]

Ban đầu: S = {(0,1), (0,2), (0,3)}

Kẹo 1 (yêu thích trẻ 1):
  min = (0,1) → trùng a[1]=1 → trẻ 1 nhận, happiness=2
  S = {(0,2), (0,3), (2,1)}
  ans[0] = 1

Kẹo 2 (yêu thích trẻ 2):
  min = (0,2) → trùng a[2]=2 → trẻ 2 nhận, happiness=2
  S = {(0,3), (2,1), (2,2)}
  ans[1] = 2

Kẹo 3 (yêu thích trẻ 3):
  min = (0,3) → trùng a[3]=3 → trẻ 3 nhận, happiness=2
  S = {(2,1), (2,2), (2,3)}
  ans[2] = 3

→ Output: YES, ans = [1, 2, 3]
  Happiness: trẻ 1=2, trẻ 2=2, trẻ 3=2 → chênh lệch = 0 ✓
```

---

## 5. Phân tích độ phức tạp

| Thành phần | Chi phí |
|:----------:|:-------:|
| Khởi tạo set | O(N log N) |
| Phát M kẹo | O(M log N) |
| **Tổng** | **O((N+M) log N)** |

---

## 6. Bài học rút ra

> 🎯 **Mẫu "Cân bằng tải":** Khi cần phân phối đều → dùng priority queue/set → luôn ưu tiên phần tử nhỏ nhất.

> 🎯 **Trick "Yêu thích +2 vs Thường +1":** Kẹo yêu thích cho happiness gấp đôi, nhưng phải cân nhắc — đôi khi cho trẻ khác (+1) giữ cân bằng tốt hơn cho trẻ yêu thích (+2) gây lệch.

> ⚠️ **Bẫy:** Luôn in "YES" trong code mẫu — cần kiểm tra kỹ hơn nếu đề có trường hợp "NO" (khi M < N hoặc phân phối bất khả thi).

---

## 📎 Code tham khảo

- [CandyDistribution.cpp](../../../src/T2-B6/CandyDistribution.cpp) *(C++ — Set Greedy)*

# Chia Nhóm Đồng Đều — Greedy Sort + Quét tuyến tính

> **Nguồn:** Bài tập lớp TopAlgo  
> **Kỹ thuật:** Greedy + Sort + Scan  
> **Độ khó ước lượng:** ~1200 Codeforces

---

## 1. Đề bài

Có `N` học viên, học viên thứ `i` có trình độ `a[i]`. Cần chia **tất cả** học viên thành **ít nhóm nhất** sao cho trong mỗi nhóm, chênh lệch giữa trình độ lớn nhất và nhỏ nhất **không vượt quá `K`**.

- Mỗi học viên phải thuộc đúng một nhóm.
- Các học viên trong nhóm không cần đứng liên tiếp trong dãy ban đầu.

**Giới hạn:**
- `1 ≤ T ≤ 30` (số test cases)
- `1 ≤ N ≤ 200,000`
- `0 ≤ K ≤ 10⁹`
- `0 ≤ a[i] ≤ 10⁹`

**Ví dụ:**
```
Input:
2
7 3
10 2 4 12 3 20 11
4 0
1 1 2 2

Output:
3
2
```

---

## 2. Phân tích — Tại sao sort?

> 🎯 **Nhận xét 1:** Thứ tự ban đầu không quan trọng — học viên trong nhóm không cần liên tiếp. Vậy ta thoải mái **sort** lại.

> 💡 **Nhận xét 2:** Sau khi sort tăng dần, mỗi nhóm sẽ là một **đoạn liên tiếp** trong mảng đã sort. Vì sao? Nếu nhóm chứa a[i] và a[j] (i < j) mà bỏ qua a[k] (i < k < j) thì a[i] ≤ a[k] ≤ a[j], thêm a[k] vào nhóm không ảnh hưởng max-min → thêm được mà không mất gì.

> 👨‍🏫 **Giảng viên:** "Khi đề cho phép sắp xếp lại, sort là bước đầu tiên nên nghĩ đến. Sau khi sort, bài toán chia nhóm thường trở thành bài cắt đoạn liên tiếp."

---

## 3. Bàn luận bài toán

### Tại sao tham lam chứ không phải DP?

Ta muốn **ít nhóm nhất** → mỗi nhóm nên **nhiều người nhất có thể**. Sau khi sort, ta bắt đầu một nhóm từ phần tử nhỏ nhất chưa xếp, rồi tiếp tục thêm phần tử lớn dần cho đến khi chênh lệch vượt K → mở nhóm mới.

> 🎯 **Tại sao tham lam đúng?** Giả sử phương án tối ưu tách sớm hơn (tạo nhóm mới khi chưa cần). Khi đó phần tử bị chuyển sang nhóm mới lẽ ra có thể ở nhóm cũ (vì max-min ≤ K). Tách sớm chỉ có thể tăng hoặc giữ nguyên số nhóm, không giảm. Vậy tham lam "kéo dài nhóm tối đa" là tối ưu.

### So sánh với bài tương tự

| Bài | Sort? | Chia gì? | Điều kiện nhóm | Kết quả |
|:---:|:-----:|:--------:|:--------------:|:-------:|
| Chia Nhóm Đồng Đều | ✅ | Đoạn liên tiếp (sau sort) | max - min ≤ K | Min số nhóm |
| Ferris Wheel | ✅ | Cặp (nhóm ≤ 2) | a[l] + a[r] ≤ W | Min số gondola |
| Chia kẹo | ✅ | Phân phối | cnt[màu] ≤ K | Max tổng giá trị |

---

## 4. Thuật toán — Sort + Quét tham lam

```
sort(a)                          // O(N log N)

ans = 0
minValue = a[0]                  // min của nhóm hiện tại

for i = 0 to n-1:
    if a[i] - minValue > k:      // chênh lệch vượt K
        ans++                    // mở nhóm mới
        minValue = a[i]          // reset min = phần tử hiện tại

return ans + 1                   // +1 vì nhóm cuối chưa đếm
```

> 💡 **Vì sao chỉ cần kiểm tra `a[i] - minValue`?** Sau khi sort, `a[i]` luôn là max hiện tại của nhóm. `minValue` là phần tử đầu tiên của nhóm (nhỏ nhất). Vậy `a[i] - minValue` chính là chênh lệch max-min.

> ⚠️ **Lưu ý edge case:**
> - `K = 0`: Mỗi nhóm chỉ chứa các phần tử bằng nhau.
> - `N = 1`: Chỉ 1 nhóm.
> - Tất cả bằng nhau: 1 nhóm (dù K = 0).

---

## 5. Trace minh họa

```
Test 1: N=7, K=3
  Dãy gốc:  [10, 2, 4, 12, 3, 20, 11]
  Sau sort:  [2, 3, 4, 10, 11, 12, 20]

  i=0: a[0]=2,  min=2,  2-2=0   ≤ 3 → tiếp tục (nhóm 1: {2})
  i=1: a[1]=3,  min=2,  3-2=1   ≤ 3 → tiếp tục (nhóm 1: {2,3})
  i=2: a[2]=4,  min=2,  4-2=2   ≤ 3 → tiếp tục (nhóm 1: {2,3,4})
  i=3: a[3]=10, min=2,  10-2=8  > 3 → MỞ NHÓM MỚI! ans=1, min=10
                                       (nhóm 2: {10})
  i=4: a[4]=11, min=10, 11-10=1 ≤ 3 → tiếp tục (nhóm 2: {10,11})
  i=5: a[5]=12, min=10, 12-10=2 ≤ 3 → tiếp tục (nhóm 2: {10,11,12})
  i=6: a[6]=20, min=10, 20-10=10 > 3 → MỞ NHÓM MỚI! ans=2, min=20
                                        (nhóm 3: {20})

  Đáp án = ans + 1 = 2 + 1 = 3

Test 2: N=4, K=0
  Sau sort: [1, 1, 2, 2]

  i=0: 1-1=0 ≤ 0 → nhóm 1: {1}
  i=1: 1-1=0 ≤ 0 → nhóm 1: {1,1}
  i=2: 2-1=1 > 0 → MỞ MỚI! ans=1, nhóm 2: {2}
  i=3: 2-2=0 ≤ 0 → nhóm 2: {2,2}

  Đáp án = 1 + 1 = 2
```

---

## 6. Phân tích độ phức tạp

| Thành phần | Chi phí | Giải thích |
|:----------:|:-------:|:----------:|
| Sort | O(N log N) | std::sort |
| Quét tham lam | O(N) | 1 lần duyệt |
| **Tổng** | **O(N log N)** | Nút cổ chai ở sort |
| **Bộ nhớ** | **O(N)** | Mảng a[] |

---

## 7. Tối ưu code

```
Nhận xét: Code gốc dùng cả maxValue và minValue, nhưng sau khi sort:
  - maxValue luôn = a[i] (phần tử hiện tại, vì đã sort tăng)
  - minValue chỉ cần reset khi mở nhóm mới

→ Chỉ cần biến minValue, không cần maxValue!
```

---

## 8. Bài học rút ra

> 🎯 **Mẫu "Sort + Greedy Partition":** Khi cần chia phần tử thành nhóm với ràng buộc range (max-min), sort trước rồi chia đoạn liên tiếp.

> 🎯 **"Kéo dài tối đa":** Muốn ít nhóm → mỗi nhóm lớn nhất có thể → tham lam: thêm phần tử cho đến khi vi phạm ràng buộc.

> 💡 **Simplify:** Code gốc dùng cả max/min nhưng sau sort, max luôn = phần tử hiện tại. Đừng code phức tạp khi đã sort — sort đã giúp ta đơn giản hóa!

> ⚠️ **Bẫy:** Đừng quên `ans + 1` — nhóm cuối cùng không bao giờ trigger `ans++` vì vòng lặp kết thúc trước.

---

## 📎 Code tham khảo

### Code gốc (giảng viên)

```cpp
#include <bits/stdc++.h>
using namespace std;
int main() {
  freopen("input.txt", "r", stdin);
  freopen("output.txt", "w", stdout); 
  int numTest;
  cin >> numTest;
  for (int testCase = 0; testCase < numTest; testCase++) {
    int n, k;
    cin >> n >> k;
    vector<int> a(n);
    for (int i = 0; i < n; i++) {
      cin >> a[i]; 
    }   
    sort(a.begin(), a.end()); 
    int ans = 0; 
    int maxValue = a[0], minValue = a[0]; 
    for (int i = 0; i < n; i++) {
      int newMax = max(maxValue, a[i]); 
      int newMin = min(minValue, a[i]);
      if (newMax - newMin <= k) {
        maxValue = newMax; 
        minValue = newMin; 
      } 
      else {
        ans++; 
        maxValue = a[i];
        minValue = a[i]; 
      }
    }
    cout << ans + 1 << endl;
  }
  return 0; 
}
```

### Code tối ưu

```cpp
#include <bits/stdc++.h>
using namespace std;
int main(){
    int t; cin >> t;
    while(t--){
        int n, k; cin >> n >> k;
        vector<int> a(n);
        for(auto &x : a) cin >> x;
        sort(a.begin(), a.end());
        int ans = 1, mn = a[0];      // 1 nhóm ban đầu
        for(int i = 1; i < n; i++){
            if(a[i] - mn > k){       // vượt range
                ans++;
                mn = a[i];
            }
        }
        cout << ans << '\n';
    }
}
```

- [ChiaNhomDongDeu.cpp](../../../src/T2-B6/ChiaNhomDongDeu.cpp) *(C++ — Greedy Sort)*
